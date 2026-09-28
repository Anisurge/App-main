package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.PlaybackHandoff
import com.r3ap3redit.anisurgex.data.services.ViewingProfileContext
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.AppLockController
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

@Composable
fun HandoffReceiver(enabled: Boolean, onAccept: (PlaybackHandoff) -> Unit) {
    val strings = LocalAppStrings.current.viewing
    val context by ViewingProfileContext.state.collectAsState()
    val appLocked by AppLockController.needsUnlock.collectAsState()
    val expected = remember(context.generation) { ViewingProfileContext.snapshotExpectation() }
    val scope = rememberCoroutineScope()
    val acceptLatest by rememberUpdatedState(onAccept)
    var pending by remember(context.generation) { mutableStateOf<PlaybackHandoff?>(null) }
    var busy by remember(context.generation) { mutableStateOf(false) }
    var error by remember(context.generation) { mutableStateOf<String?>(null) }
    val dismissed = remember(context.generation) { mutableSetOf<String>() }
    val service = AppComponent.viewingFeaturesService
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(expected, enabled, appLocked, lifecycle) {
        if (expected == null || !enabled || appLocked) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (isActive && ViewingProfileContext.isCurrent(expected)) {
                service.getHandoffInbox(expected).onSuccess { inbox ->
                    if (ViewingProfileContext.isCurrent(expected)) {
                        val now = Clock.System.now()
                        pending = inbox.firstOrNull { it.id !in dismissed && isHandoffCurrent(it, now) }
                    }
                }
                delay(10_000)
            }
        }
    }
    val handoff = pending
    if (handoff == null || !enabled || appLocked || expected == null) return

    fun decline() {
        if (busy) return
        dismissed += handoff.id
        pending = null
        error = null
        scope.launch { service.declineHandoff(handoff.id, expected) }
    }
    AlertDialog(
        onDismissRequest = ::decline,
        title = { Text(strings.handoffIncoming) },
        text = {
            androidx.compose.foundation.layout.Column {
                Text(strings.handoffIncomingDescription(handoff.title, handoff.episodeId.removePrefix("ep-")))
                error?.let { Text(it) }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (busy) return@Button
                busy = true
                scope.launch {
                    try {
                        service.acceptHandoff(handoff.id, expected).fold(
                            onSuccess = { accepted ->
                                if (ViewingProfileContext.isCurrent(expected) && isHandoffCurrent(accepted, Clock.System.now())) {
                                    dismissed += accepted.id
                                    pending = null
                                    acceptLatest(accepted)
                                }
                            },
                            onFailure = { error = it.message ?: strings.handoffFailed },
                        )
                    } finally {
                        busy = false
                    }
                }
            }, enabled = !busy) { Text(strings.handoffAccept) }
        },
        dismissButton = { TextButton(onClick = ::decline, enabled = !busy) { Text(strings.handoffDecline) } },
    )
}

internal fun isHandoffCurrent(handoff: PlaybackHandoff, now: Instant): Boolean =
    runCatching { Instant.parse(handoff.expiresAt) > now }.getOrDefault(false) &&
        handoff.currentTime.isFinite() && handoff.currentTime >= 0.0 &&
        handoff.episodeId.removePrefix("ep-").toIntOrNull()?.let { it > 0 } == true
