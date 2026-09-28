package com.r3ap3redit.anisurgex.screens.profiles

import com.r3ap3redit.anisurgex.data.models.ViewingProfile
import com.r3ap3redit.anisurgex.data.services.ViewingContextState
import com.r3ap3redit.anisurgex.data.services.ViewingProfileContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** UI choice only: this never grants a viewing scope or stores a PIN/server unlock. */
internal data class ProfileLaunchKey(val apiOrigin: String, val accountId: String, val sessionId: String)

internal fun profileLaunchKey(context: ViewingContextState): ProfileLaunchKey? {
    val origin = context.apiOrigin.takeIf(String::isNotBlank) ?: return null
    val account = context.accountId?.takeIf(String::isNotBlank) ?: return null
    val session = context.sessionId?.takeIf(String::isNotBlank) ?: return null
    return ProfileLaunchKey(origin, account, session)
}

internal data class ProfileLaunchSnapshot(
    val key: ProfileLaunchKey? = null,
    val completed: Boolean = false,
    val pickerRequested: Boolean = false,
    val automaticSelectionAttempted: Boolean = false,
    val automaticSelectionInFlight: Boolean = false,
) {
    fun forContext(context: ViewingContextState): ProfileLaunchSnapshot {
        val next = profileLaunchKey(context)
        return if (key == next) this else ProfileLaunchSnapshot(key = next)
    }
}

internal sealed interface ProfileLaunchDecision {
    data object Waiting : ProfileLaunchDecision
    data object PickProfile : ProfileLaunchDecision
    data object Ready : ProfileLaunchDecision
    data object CompleteSoleProfile : ProfileLaunchDecision
    data class SelectSoleProfile(val profileId: String) : ProfileLaunchDecision
}

private fun hasConfirmedProfile(context: ViewingContextState): Boolean =
    profileLaunchKey(context) != null && context.error == null && context.toScope() != null

private fun requiresProfilePin(profile: ViewingProfile, context: ViewingContextState): Boolean =
    profile.hasPin || (context.familyEnabled == true && !profile.isChild)

/** Pure launch policy. An unlocked multi-profile server session is not a choice this launch. */
internal fun profileLaunchDecision(
    context: ViewingContextState,
    snapshot: ProfileLaunchSnapshot,
): ProfileLaunchDecision {
    val launch = snapshot.forContext(context)
    if (launch.key == null) return ProfileLaunchDecision.Waiting

    val sole = context.profiles.singleOrNull()
    if (context.offlineMode) {
        // Only the existing, server-confirmed non-family offline lease may bypass online selection.
        val offlinePrimary = context.familyEnabled == false && sole?.isPrimary == true &&
            !sole.isChild && hasConfirmedProfile(context)
        return when {
            !offlinePrimary -> ProfileLaunchDecision.Waiting
            launch.completed && !launch.pickerRequested -> ProfileLaunchDecision.Ready
            else -> ProfileLaunchDecision.CompleteSoleProfile
        }
    }

    // Keep the same picker mounted while selectProfile locks/loads/fails, including a wrong PIN.
    if (launch.pickerRequested) return ProfileLaunchDecision.PickProfile
    if (launch.automaticSelectionInFlight) return ProfileLaunchDecision.Waiting
    if (context.loading || context.error != null || context.familyEnabled == null || context.profiles.isEmpty()) {
        return ProfileLaunchDecision.Waiting
    }

    if (hasConfirmedProfile(context) && launch.completed) return ProfileLaunchDecision.Ready
    if (sole == null) return ProfileLaunchDecision.PickProfile
    if (hasConfirmedProfile(context)) return ProfileLaunchDecision.CompleteSoleProfile
    if (!requiresProfilePin(sole, context) && !launch.automaticSelectionAttempted) {
        return ProfileLaunchDecision.SelectSoleProfile(sole.id)
    }
    return ProfileLaunchDecision.PickProfile
}

/** Stale callbacks, loading, errors and locked profiles can never acknowledge a choice. */
internal fun completeProfileLaunch(
    snapshot: ProfileLaunchSnapshot,
    context: ViewingContextState,
    expectedKey: ProfileLaunchKey?,
): ProfileLaunchSnapshot {
    val launch = snapshot.forContext(context)
    if (expectedKey == null || launch.key != expectedKey || !hasConfirmedProfile(context)) return launch
    return launch.copy(completed = true, pickerRequested = false, automaticSelectionInFlight = false)
}

/**
 * Process-local rather than rememberSaveable: survives Activity recreation, not a new process.
 * Only sub/sid/origin changes reset it; JWT renewal and profile generations do not.
 */
internal object ProfileLaunchState {
    private val lock = Any()
    private val _state = MutableStateFlow(ProfileLaunchSnapshot())
    val state: StateFlow<ProfileLaunchSnapshot> = _state.asStateFlow()
    private val observer = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    init {
        observer.launch(start = CoroutineStart.UNDISPATCHED) {
            ViewingProfileContext.state.collect { context ->
                synchronized(lock) { _state.value = _state.value.forContext(context) }
            }
        }
    }

    fun requestPicker(expectedKey: ProfileLaunchKey?) = synchronized(lock) {
        val context = ViewingProfileContext.state.value
        val launch = _state.value.forContext(context)
        _state.value = if (expectedKey != null && launch.key == expectedKey &&
            !context.offlineMode && !launch.automaticSelectionInFlight) {
            launch.copy(pickerRequested = true)
        } else launch
    }

    fun dismissPicker(expectedKey: ProfileLaunchKey?) = synchronized(lock) {
        val context = ViewingProfileContext.state.value
        val launch = _state.value.forContext(context)
        _state.value = if (expectedKey != null && launch.key == expectedKey && launch.completed && hasConfirmedProfile(context)) {
            launch.copy(pickerRequested = false)
        } else launch
    }

    fun completeSelection(expectedKey: ProfileLaunchKey?): Boolean = synchronized(lock) {
        val context = ViewingProfileContext.state.value
        val next = completeProfileLaunch(_state.value, context, expectedKey)
        _state.value = next
        next.key == expectedKey && next.completed && !next.pickerRequested && hasConfirmedProfile(context)
    }

    fun completeSoleProfile(expectedKey: ProfileLaunchKey?) = synchronized(lock) {
        val context = ViewingProfileContext.state.value
        val launch = _state.value.forContext(context)
        _state.value = if (launch.key == expectedKey && profileLaunchDecision(context, launch) == ProfileLaunchDecision.CompleteSoleProfile) {
            completeProfileLaunch(launch, context, expectedKey)
        } else launch
    }

    fun beginAutomaticSelection(expectedKey: ProfileLaunchKey?, profileId: String): Boolean = synchronized(lock) {
        val context = ViewingProfileContext.state.value
        val launch = _state.value.forContext(context)
        if (launch.key != expectedKey || profileLaunchDecision(context, launch) != ProfileLaunchDecision.SelectSoleProfile(profileId)) {
            _state.value = launch
            return@synchronized false
        }
        _state.value = launch.copy(automaticSelectionAttempted = true, automaticSelectionInFlight = true)
        true
    }

    fun finishAutomaticSelection(expectedKey: ProfileLaunchKey?, profileId: String, success: Boolean) = synchronized(lock) {
        val context = ViewingProfileContext.state.value
        val launch = _state.value.forContext(context)
        if (launch.key != expectedKey) {
            _state.value = launch
            return@synchronized
        }
        val finished = launch.copy(automaticSelectionInFlight = false)
        _state.value = if (success && context.profileId == profileId) {
            completeProfileLaunch(finished, context, expectedKey)
        } else finished
    }

    fun allowsContent(context: ViewingContextState = ViewingProfileContext.state.value): Boolean =
        profileLaunchDecision(context, _state.value) == ProfileLaunchDecision.Ready
}
