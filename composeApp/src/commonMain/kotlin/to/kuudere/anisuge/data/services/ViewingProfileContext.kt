package com.r3ap3redit.anisurgex.data.services

import com.r3ap3redit.anisurgex.data.models.ProfileState
import com.r3ap3redit.anisurgex.data.models.SessionInfo
import com.r3ap3redit.anisurgex.data.models.ViewingProfile
import io.ktor.http.encodeURLParameter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlin.io.encoding.Base64

/** An expectation, NOT authority. Only the server's authenticated JWT sid selects a profile. */
data class ViewingScope(
    val accountId: String,
    val sessionId: String,
    val profileId: String,
    val generation: Long,
    val isPrimary: Boolean,
    val isChild: Boolean,
    val apiOrigin: String,
)

data class ViewingContextState(
    val accountId: String? = null,
    val sessionId: String? = null,
    val profileId: String? = null,
    val isPrimary: Boolean = false,
    val isChild: Boolean = false,
    val familyEnabled: Boolean? = null,
    val locked: Boolean = true,
    val loading: Boolean = true,
    val generation: Long = 0L,
    val profiles: List<ViewingProfile> = emptyList(),
    val error: String? = null,
    val apiOrigin: String = "",
    val offlineMode: Boolean = false,
) {
    val activeProfile: ViewingProfile? get() = profiles.firstOrNull { it.id == profileId }
    val scopeKey: String? get() = toScope()?.let(ViewingProfileContext::storageKey)

    internal fun toScope(): ViewingScope? {
        if (loading || locked || familyEnabled == null) return null
        val account = accountId?.takeIf(String::isNotBlank) ?: return null
        val sid = sessionId?.takeIf(String::isNotBlank) ?: return null
        val profile = activeProfile ?: return null
        return ViewingScope(account, sid, profile.id, generation, isPrimary, isChild, apiOrigin)
    }
}

/**
 * Process-local, fail-closed profile selection. There is deliberately no persisted "primary"
 * fallback: a fresh login/restart must receive a valid ProfileState from this API server.
 */
object ViewingProfileContext {
    private val lock = Any()
    private val json = Json { ignoreUnknownKeys = true }
    private val _state = MutableStateFlow(ViewingContextState())
    val state: StateFlow<ViewingContextState> = _state.asStateFlow()
    val generation: Long get() = _state.value.generation

    private fun currentOrigin(): String = AnisurgeApi.resolvedBaseUrl.trim().trimEnd('/')

    fun snapshotExpectation(): ViewingScope? = _state.value.toScope()?.takeIf { it.apiOrigin == currentOrigin() }
    fun isCurrent(scope: ViewingScope): Boolean = snapshotExpectation() == scope
    fun isPrimary(): Boolean = snapshotExpectation()?.isPrimary == true
    fun isChild(): Boolean = snapshotExpectation()?.isChild == true

    /** Persistent namespace does not change during a JWT renewal or routine server refresh. */
    fun storageKey(scope: ViewingScope): String = listOf(scope.apiOrigin, scope.accountId, scope.profileId)
        .joinToString("|") { it.encodeURLParameter() }

    fun matchesSession(scope: ViewingScope, session: SessionInfo): Boolean {
        val identity = identityOf(session)
        return scope.accountId == identity.accountId && scope.sessionId == identity.sessionId &&
            scope.apiOrigin == currentOrigin()
    }

    /** Call synchronously for logout/login; token renewal with the same sub/sid preserves generation. */
    fun onSessionChanged(session: SessionInfo?) = synchronized(lock) {
        val identity = identityOf(session)
        val origin = currentOrigin()
        val before = _state.value
        if (before.accountId == identity.accountId && before.sessionId == identity.sessionId && before.apiOrigin == origin) {
            return@synchronized
        }
        _state.value = ViewingContextState(
            accountId = identity.accountId,
            sessionId = identity.sessionId,
            loading = identity.accountId != null && identity.sessionId != null,
            generation = before.generation + 1,
            apiOrigin = origin,
        )
    }

    internal fun beginProfileChange(): Long = synchronized(lock) {
        val before = _state.value
        _state.value = before.copy(
            locked = true,
            loading = true,
            isPrimary = false,
            isChild = false,
            generation = before.generation + 1,
            error = null,
            offlineMode = false,
        )
        _state.value.generation
    }

    internal fun applyProfiles(session: SessionInfo, response: ProfileState, expectedGeneration: Long): Boolean = synchronized(lock) {
        validateProfileState(response)
        val before = _state.value
        if (!matchesAccount(before, session) || before.generation != expectedGeneration) return@synchronized false
        val selected = response.profiles.firstOrNull { it.id == response.activeProfileId }
        val oldProfile = before.activeProfile
        val changed = before.profileId != response.activeProfileId || before.locked != response.locked ||
            before.familyEnabled != response.familyEnabled || before.loading || before.offlineMode ||
            oldProfile?.isPrimary != selected?.isPrimary || oldProfile?.isChild != selected?.isChild ||
            oldProfile?.maxAgeRating != selected?.maxAgeRating || oldProfile?.blockUnrated != selected?.blockUnrated
        _state.value = before.copy(
            profileId = response.activeProfileId,
            familyEnabled = response.familyEnabled,
            profiles = response.profiles.toList(),
            isPrimary = !response.locked && selected?.isPrimary == true,
            isChild = !response.locked && selected?.isChild == true,
            locked = response.locked,
            loading = false,
            generation = before.generation + if (changed) 1 else 0,
            error = null,
            offlineMode = false,
        )
        true
    }

    internal fun applyOfflinePrimary(session: SessionInfo, response: ProfileState, expectedGeneration: Long): Boolean = synchronized(lock) {
        validateProfileState(response)
        val before = _state.value
        if (!matchesAccount(before, session) || before.generation != expectedGeneration || response.familyEnabled || response.locked) return@synchronized false
        val profile = response.profiles.singleOrNull()?.takeIf { it.isPrimary && !it.isChild && it.id == response.activeProfileId }
            ?: return@synchronized false
        val changed = !before.offlineMode || before.profileId != profile.id || before.loading || before.locked
        _state.value = before.copy(
            profileId = profile.id, profiles = response.profiles, familyEnabled = false,
            isPrimary = true, isChild = false, locked = false, loading = false, error = null,
            offlineMode = true, generation = before.generation + if (changed) 1 else 0,
        )
        true
    }

    internal fun failClosed(message: String?, expectedGeneration: Long? = null) = synchronized(lock) {
        val before = _state.value
        if (expectedGeneration != null && before.generation != expectedGeneration) return@synchronized
        val changed = !before.locked || before.loading || before.isPrimary || before.isChild
        _state.value = before.copy(
            locked = true,
            loading = false,
            isPrimary = false,
            isChild = false,
            generation = before.generation + if (changed) 1 else 0,
            error = message,
            offlineMode = false,
        )
    }

    private fun matchesAccount(state: ViewingContextState, session: SessionInfo): Boolean {
        val identity = identityOf(session)
        return state.accountId != null && state.sessionId != null && state.accountId == identity.accountId &&
            state.sessionId == identity.sessionId && state.apiOrigin == currentOrigin()
    }

    internal data class SessionIdentity(val accountId: String?, val sessionId: String?)

    /** Unverified decoding is used only as an ownership hint. It cannot unlock a profile or authorize a call. */
    internal fun identityOf(session: SessionInfo?): SessionIdentity {
        if (session?.anisurgeToken.isNullOrBlank()) return SessionIdentity(null, null)
        val claims = try {
            val token = session!!.anisurgeToken!!
            val segments = token.split('.')
            require(segments.size == 3 && segments[1].length in 1..32_768)
            val payload = segments[1].trimEnd('=')
            val padded = payload + "=".repeat((4 - payload.length % 4) % 4)
            json.parseToJsonElement(Base64.UrlSafe.decode(padded).decodeToString()) as? JsonObject
        } catch (_: Exception) {
            null
        }
        fun claim(name: String): String? = (claims?.get(name) as? kotlinx.serialization.json.JsonPrimitive)
            ?.takeIf { it.isString }?.contentOrNull?.takeIf(String::isNotBlank)
        // anisurgeUserId is the persisted BFF id, not Project-R's unrelated catalog user id.
        val fallback = session?.anisurgeUserId?.takeIf(String::isNotBlank)
        return SessionIdentity(claim("sub") ?: fallback, claim("sid"))
    }
}

internal fun validateProfileState(value: ProfileState) {
    require(value.profiles.isNotEmpty() && value.profiles.size <= 6) { "Invalid viewing profiles response" }
    require(value.profiles.map { it.id }.toSet().size == value.profiles.size) { "Duplicate viewing profiles" }
    require(value.profiles.count { it.isPrimary } == 1) { "Missing primary viewing profile" }
    require(value.profiles.all {
        it.id.isNotBlank() && it.name.isNotBlank() && !(it.isPrimary && it.isChild) &&
            (it.maxAgeRating == null || it.maxAgeRating in setOf(0, 13, 16, 18))
    }) { "Invalid viewing profile" }
    val selected = value.profiles.firstOrNull { it.id == value.activeProfileId }
    require(value.locked || selected != null) { "Missing active viewing profile" }
    require(value.activeProfileId == null || selected != null) { "Unknown active viewing profile" }
    require(value.familyEnabled || (!value.locked && selected?.isPrimary == true)) { "Invalid non-family viewing state" }
}
