package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.services.ViewingProfileContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive

@Composable
fun ViewingRuntime() {
    val context by ViewingProfileContext.state.collectAsState()
    val service = AppComponent.viewingFeaturesService
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(Unit) {
        AppComponent.sessionStore.sessionFlow.collect { session ->
            ViewingProfileContext.onSessionChanged(session)
        }
    }
    LaunchedEffect(context.accountId, context.sessionId, context.apiOrigin, lifecycle) {
        if (context.accountId == null) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (isActive) {
                service.refreshProfiles()
                if (!ViewingProfileContext.state.value.offlineMode) service.refreshFeatures()
                AppComponent.sessionStore.verifiedOfflineProfiles.enforceExpiry()
                delay(30_000)
            }
        }
    }
    LaunchedEffect(context.generation) {
        val expected = ViewingProfileContext.snapshotExpectation() ?: return@LaunchedEffect
        if (context.offlineMode) return@LaunchedEffect
        service.refreshFeatures()
        if (expected.isPrimary) {
            runCatching { AppComponent.authService.refreshPrimaryCatalogSession(expected) }
            if (ViewingProfileContext.isCurrent(expected)) {
                AppComponent.integrationsSyncService.restoreFromServer()
            }
        }
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (isActive && ViewingProfileContext.isCurrent(expected)) {
                service.heartbeat(expected)
                delay(30_000)
            }
        }
    }
}
