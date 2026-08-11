package com.r3ap3redit.anisurgex.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import com.r3ap3redit.anisurgex.data.services.AnalyticsPingService
import com.r3ap3redit.anisurgex.data.services.AuthService
import com.r3ap3redit.anisurgex.data.models.SessionCheckResult
import com.r3ap3redit.anisurgex.data.services.HomeService
import com.r3ap3redit.anisurgex.data.services.SessionStore
import com.r3ap3redit.anisurgex.data.services.UpdateService

sealed interface SplashDestination {
    data object Waiting : SplashDestination
    data object GoAuth  : SplashDestination
    data object GoHome  : SplashDestination
    /** We have a stored session but no internet – go home in offline mode */
    data object GoHomeOffline : SplashDestination
}

class SplashViewModel(
    private val authService: AuthService,
    private val updateService: UpdateService,
    private val homeService: HomeService,
    private val analyticsPingService: AnalyticsPingService,
    private val sessionStore: SessionStore = com.r3ap3redit.anisurgex.AppComponent.sessionStore,
) : ViewModel() {
    private val _destination = MutableStateFlow<SplashDestination>(SplashDestination.Waiting)
    val destination: StateFlow<SplashDestination> = _destination.asStateFlow()

    private val _status = MutableStateFlow("Initializing...")
    val status: StateFlow<String> = _status.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching { analyticsPingService.sendPingIfDue() }
        }
        performInitialChecks()
    }

    private fun performInitialChecks() = viewModelScope.launch {
        _status.value = "Starting…"

        // Warm / returning users: valid local tokens → leave splash immediately.
        // Network verify + update check continue in the background (do not block UI).
        val stored = runCatching { sessionStore.get() }.getOrNull()
        if (stored != null &&
            sessionStore.isValid(stored) &&
            !sessionStore.requiresBffRelogin(stored)
        ) {
            _status.value = "Welcome back"
            _destination.value = SplashDestination.GoHome
            viewModelScope.launch {
                runCatching { withTimeout(12_000) { authService.checkSession() } }
            }
            viewModelScope.launch {
                runCatching { withTimeout(12_000) { updateService.checkUpdate() } }
            }
            return@launch
        }

        // First open / expired / no session: verify quickly, never wait on updates.
        _status.value = "Checking session…"
        val authResult = runCatching {
            withTimeout(10_000) { authService.checkSession() }
        }.getOrElse { authService.authState.value }

        // Update check is non-blocking — forced update UI can open after home if needed.
        viewModelScope.launch {
            runCatching { withTimeout(12_000) { updateService.checkUpdate() } }
        }

        _status.value = "Ready"
        _destination.value = when (authResult) {
            is SessionCheckResult.Valid -> SplashDestination.GoHome
            is SessionCheckResult.NetworkError -> SplashDestination.GoHomeOffline
            else -> SplashDestination.GoAuth
        }
    }
}
