package com.r3ap3redit.anisurgex.screens.watch

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.HandoffDevice
import com.r3ap3redit.anisurgex.data.services.ViewingProfileContext
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.randomInstallUuid
import com.r3ap3redit.anisurgex.player.VideoPlayerState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlin.time.TimeSource

@Composable
fun NativeViewingObserver(player: VideoPlayerState, snapshot: WatchPlaybackSnapshot?, viewModel: WatchViewModel, seeking: Boolean) {
    val service = AppComponent.viewingFeaturesService
    val feature by service.features.collectAsState()
    val context by ViewingProfileContext.state.collectAsState()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val latestSeeking by rememberUpdatedState(seeking)
    val enabled = snapshot != null && snapshot.isOnlineCatalog && !context.offlineMode && service.insightsEnabledFor(snapshot.scope)
    LaunchedEffect(player, snapshot, enabled, feature.generation) {
        val captured = snapshot ?: return@LaunchedEffect
        if (!enabled) return@LaunchedEffect
        val recorder = WatchTimeRecorder(WatchTimeIdentity(
            captured.scope, captured.playbackGeneration, feature.generation, randomInstallUuid(),
            captured.animeId, captured.episodeId, captured.title, captured.genres,
        ), ::randomInstallUuid)
        val started = TimeSource.Monotonic.markNow()
        fun permission() = WatchTimePermission(
            enabled = service.insightsEnabledFor(captured.scope) && !ViewingProfileContext.state.value.offlineMode,
            scope = ViewingProfileContext.snapshotExpectation(), featureGeneration = service.features.value.generation,
        )
        fun observation() = NativePlaybackObservation(
            knownPlaying = player.isPlaying && lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED),
            loaded = player.hasLoadedMedia,
            paused = player.isPaused, pauseRequested = player.pauseRequested,
            buffering = player.isBuffering,
            seeking = latestSeeking || player.seekTarget != null || Clock.System.now().toEpochMilliseconds() - player.lastUserSeekAtMs < 750,
            remoteCasting = player.isRemoteCasting, hasError = player.error != null,
            positionSeconds = player.position, playbackSpeed = player.playbackSpeed,
        )
        try {
            val ticks = flow { while (true) { emit(Unit); delay(1000) } }
            combine(snapshotFlow { observation() }, ticks) { _, _ -> observation() }.collect { observed ->
                if (!viewModel.isCurrentPlayback(captured)) return@collect
                recorder.observe(observed, started.elapsedNow().inWholeMilliseconds, Clock.System.now().toString(), permission())
                val pending = recorder.pendingEvents(permission())
                if (pending.isNotEmpty()) {
                    service.submitViewingEvents(pending, captured.scope).onSuccess { recorder.acknowledge(pending.map { it.eventId }.toSet()) }
                }
            }
        } finally {
            val pending = recorder.finish(Clock.System.now().toString(), permission())
            if (pending.isNotEmpty() && permission().enabled && ViewingProfileContext.isCurrent(captured.scope)) {
                AppComponent.appScope.launch { service.submitViewingEvents(pending, captured.scope) }
            }
        }
    }
}

@Composable
fun HandoffSenderDialog(player: VideoPlayerState, snapshot: WatchPlaybackSnapshot, onDismiss: () -> Unit) {
    val strings = LocalAppStrings.current.viewing
    val service = AppComponent.viewingFeaturesService
    val scope = rememberCoroutineScope()
    var devices by remember { mutableStateOf(emptyList<HandoffDevice>()) }
    var busy by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var sent by remember { mutableStateOf(false) }
    var refresh by remember { mutableStateOf(0) }
    val requestIds = remember(snapshot) { mutableMapOf<String, String>() }
    val handoffPosition = remember(snapshot) { player.position }
    val handoffDuration = remember(snapshot) { player.duration }
    LaunchedEffect(snapshot.scope, refresh) {
        busy = true
        error = null
        service.heartbeat(snapshot.scope)
        service.getDevices(snapshot.scope).fold(
            onSuccess = { devices = it.filter { device -> device.available && !device.current } },
            onFailure = { error = it.message ?: strings.handoffFailed },
        )
        busy = false
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.handoffTitle) },
        text = {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(strings.handoffSameProfileHint)
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                error?.let { Text(it) }
                if (sent) Text(strings.handoffSent)
                else {
                    if (!busy && devices.isEmpty()) Text(strings.handoffNoDevices)
                    devices.forEach { device ->
                        OutlinedButton(onClick = {
                            val requestId = requestIds.getOrPut(device.id) { randomInstallUuid() }
                            val request = snapshot.handoffRequest(device.id, requestId, handoffPosition, handoffDuration)
                            if (request == null) { error = strings.handoffUnavailable; return@OutlinedButton }
                            busy = true
                            scope.launch {
                                try {
                                    service.sendHandoff(request, snapshot.scope).fold(
                                        onSuccess = { sent = true },
                                        onFailure = { error = it.message ?: strings.handoffFailed },
                                    )
                                } finally { busy = false }
                            }
                        }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                            Text("${device.deviceName} · ${device.platform}")
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(strings.close) } },
        dismissButton = { if (!sent) TextButton(onClick = { refresh++ }, enabled = !busy) { Text(strings.retry) } },
    )
}
