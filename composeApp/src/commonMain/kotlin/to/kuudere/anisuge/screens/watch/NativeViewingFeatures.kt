package com.r3ap3redit.anisurgex.screens.watch
import com.r3ap3redit.anisurgex.theme.MizukiTheme

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.composables.icons.lucide.CircleAlert
import com.composables.icons.lucide.CircleCheck
import com.composables.icons.lucide.Info
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Monitor
import com.composables.icons.lucide.MonitorSmartphone
import com.composables.icons.lucide.RefreshCw
import com.composables.icons.lucide.Smartphone
import com.composables.icons.lucide.Tablet
import com.composables.icons.lucide.Tv
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.LinearProgressIndicator
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.HandoffDevice
import com.r3ap3redit.anisurgex.data.models.ViewingEvent
import com.r3ap3redit.anisurgex.data.services.ViewingFeaturesException
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.AppLockController
import com.r3ap3redit.anisurgex.platform.randomInstallUuid
import com.r3ap3redit.anisurgex.player.VideoPlayerState
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.TimeSource

private const val LOCAL_WATCH_TIME_GENERATION = 0L

@Composable
fun NativeViewingObserver(player: VideoPlayerState, snapshot: WatchPlaybackSnapshot?, viewModel: WatchViewModel, seeking: Boolean) {
    val service = AppComponent.viewingFeaturesService
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val latestSeeking by rememberUpdatedState(seeking)
    val canRecord = snapshot != null && snapshot.isOnlineCatalog
    LaunchedEffect(player, snapshot, canRecord, lifecycle, viewModel) {
        val captured = snapshot ?: return@LaunchedEffect
        if (!canRecord) return@LaunchedEffect
        val recorder = WatchTimeRecorder(WatchTimeIdentity(
            captured.ownerKey, captured.playbackGeneration, LOCAL_WATCH_TIME_GENERATION, randomInstallUuid(),
            captured.animeId, captured.episodeId, captured.title, captured.genres,
        ), ::randomInstallUuid)
        val started = TimeSource.Monotonic.markNow()
        fun permission() = WatchTimePermission(
            enabled = true, featureGeneration = LOCAL_WATCH_TIME_GENERATION,
        )
        fun observation() = nativePlaybackObservation(player, latestSeeking, Clock.System.now().toEpochMilliseconds())
        val foreground = combine(lifecycle.currentStateFlow, AppLockController.needsUnlock) { state, locked ->
            state.isAtLeast(Lifecycle.State.RESUMED) && !locked
        }
        val ticks = flow { while (true) { emit(Unit); delay(1000) } }
        collectNativeViewingSession(
            recorder = recorder,
            samples = nativeViewingSamples(
                observations = snapshotFlow { observation() }, foreground = foreground, ticks = ticks,
                monotonicMillis = { started.elapsedNow().inWholeMilliseconds },
                occurredAt = { Clock.System.now().toString() },
            ),
            permission = ::permission,
            isCurrentPlayback = { viewModel.isCurrentPlayback(captured) },
            submit = { events ->
                com.r3ap3redit.anisurgex.data.services.WatchTimeStore.record(events)
                if (service.insightsEnabledFor()) {
                    service.submitViewingEvents(events, expectedFeatureGeneration = service.features.value.generation)
                } else {
                    Result.success(events.size)
                }
            },
            onFinish = { pending ->
                // Only already observed intervals survive disposal. Local totals keep the
                // same event ids, and the service rechecks policy before any upload.
                com.r3ap3redit.anisurgex.data.services.WatchTimeStore.record(pending)
                if (service.insightsEnabledFor()) {
                    AppComponent.appScope.launch {
                        service.submitViewingEvents(pending, expectedFeatureGeneration = service.features.value.generation)
                    }
                }
            },
        )
    }
}

internal fun nativePlaybackObservation(player: VideoPlayerState, seeking: Boolean, nowMillis: Long): NativePlaybackObservation = NativePlaybackObservation(
    knownPlaying = player.isPlaying,
    loaded = player.hasLoadedMedia,
    paused = player.isPaused,
    pauseRequested = player.pauseRequested,
    buffering = player.isBuffering,
    seeking = seeking || player.seekTarget != null || nowMillis - player.lastUserSeekAtMs < 750,
    remoteCasting = player.isRemoteCasting,
    hasError = player.error != null,
    positionSeconds = player.position,
    playbackSpeed = player.playbackSpeed,
)

/** The observation and its clocks travel together, never reread after a suspended HTTP request. */
internal data class NativeViewingSample(
    val observation: NativePlaybackObservation,
    val monotonicMillis: Long,
    val occurredAt: String,
)

internal fun nativeViewingSamples(
    observations: Flow<NativePlaybackObservation>,
    foreground: Flow<Boolean>,
    ticks: Flow<Unit>,
    monotonicMillis: () -> Long,
    occurredAt: () -> String,
): Flow<NativeViewingSample> = combine(observations, foreground, ticks) { observed, visible, _ ->
    NativeViewingSample(
        observation = observed.copy(knownPlaying = observed.knownPlaying && visible),
        monotonicMillis = monotonicMillis(),
        occurredAt = occurredAt(),
    )
}

/** Sampling must never wait for the network: short pause/seek/background transitions matter. */
internal suspend fun collectNativeViewingSession(
    recorder: WatchTimeRecorder,
    samples: Flow<NativeViewingSample>,
    permission: () -> WatchTimePermission,
    isCurrentPlayback: () -> Boolean,
    submit: suspend (List<ViewingEvent>) -> Result<Int>,
    onFinish: (List<ViewingEvent>) -> Unit,
) = coroutineScope {
    val recorderLock = Any()
    // Conflate wakeups, NOT observations/events. The recorder owns a bounded, idempotent queue.
    val uploads = Channel<Unit>(Channel.CONFLATED)
    val uploader = launch {
        for (ignored in uploads) {
            val pending = synchronized(recorderLock) { recorder.pendingEvents(permission()) }
            if (pending.isNotEmpty()) {
                submit(pending).onSuccess {
                    synchronized(recorderLock) { recorder.acknowledge(pending.map { it.eventId }.toSet()) }
                }
            }
        }
    }
    var lastObservedAt: String? = null
    try {
        samples.collect { sample ->
            if (!isCurrentPlayback()) return@collect
            val hasPending = synchronized(recorderLock) {
                lastObservedAt = sample.occurredAt
                recorder.observe(sample.observation, sample.monotonicMillis, sample.occurredAt, permission())
                recorder.pendingEvents(permission()).isNotEmpty()
            }
            if (hasPending) uploads.trySend(Unit)
        }
    } finally {
        uploads.close()
        uploader.cancel()
        val pending = synchronized(recorderLock) {
            recorder.finish(lastObservedAt ?: Clock.System.now().toString(), permission())
        }
        if (pending.isNotEmpty()) onFinish(pending)
    }
}

@Composable
fun HandoffSenderDialog(player: VideoPlayerState, snapshot: WatchPlaybackSnapshot, onDismiss: () -> Unit) {
    val appLocked by AppLockController.needsUnlock.collectAsState()
    val snapshotAtOpen = remember { snapshot }
    if (snapshot != snapshotAtOpen || appLocked) {
        LaunchedEffect(Unit) { onDismiss() }
        return
    }
    // Never show an old completion or recapture a moving player under an already-open dialog.
    key(snapshot) { HandoffSenderSession(player, snapshot, onDismiss) }
}

@Composable
private fun HandoffSenderSession(player: VideoPlayerState, snapshot: WatchPlaybackSnapshot, onDismiss: () -> Unit) {
    val strings = LocalAppStrings.current.viewing
    val service = AppComponent.viewingFeaturesService
    val scope = rememberCoroutineScope()
    var mounted by remember { mutableStateOf(true) }
    DisposableEffect(Unit) { onDispose { mounted = false } }
    fun dismiss() { mounted = false; onDismiss() }
    fun current() = mounted && !AppLockController.needsUnlock.value

    val requestIds = remember(snapshot) { mutableMapOf<String, String>() }
    val handoffPosition = remember(snapshot) { player.position }
    val handoffDuration = remember(snapshot) { player.duration }
    val unavailable = when {
        !snapshot.isOnlineCatalog -> strings.handoffUnavailable
        !validHandoffPosition(handoffPosition, handoffDuration) -> strings.handoffPositionUnavailable
        else -> null
    }
    var state by remember { mutableStateOf(HandoffSenderUiState(loading = unavailable == null, error = unavailable, terminal = unavailable != null)) }
    var refresh by remember { mutableStateOf(0) }
    LaunchedEffect(refresh) {
        if (unavailable != null || state.terminal || state.sentDevice != null || !current()) return@LaunchedEffect
        state = state.copy(loading = true, error = null, failedDevice = null)
        val heartbeat = service.heartbeat()
        if (!isActive || !current()) return@LaunchedEffect
        val result = if (heartbeat.isSuccess) service.getDevices()
            else Result.failure(heartbeat.exceptionOrNull()!!)
        if (!isActive || !current()) return@LaunchedEffect
        state = result.fold(
            onSuccess = { state.copy(loading = false, devices = it.filter { device ->
                device.available && !device.current
            }) },
            onFailure = { state.copy(loading = false, devices = emptyList(), error = strings.handoffDevicesLoadFailed) },
        )
    }
    fun send(device: HandoffDevice) {
        if (!current() || state.busy || state.terminal || state.sentDevice != null) return
        val requestId = requestIds.getOrPut(device.id) { randomInstallUuid() }
        // Retrying this device must reuse both its id and the originally captured payload.
        val request = snapshot.handoffRequest(device.id, requestId, handoffPosition, handoffDuration)
        if (request == null) {
            state = state.copy(error = strings.handoffPositionUnavailable, terminal = true)
            return
        }
        state = state.copy(sendingTo = device.id, error = null, failedDevice = null)
        scope.launch {
            try {
                val result = service.sendHandoff(request)
                if (!isActive || !current()) return@launch
                state = result.fold(
                    onSuccess = { state.copy(sentDevice = device) },
                    onFailure = {
                        val expired = (it as? ViewingFeaturesException)?.code == "HANDOFF_EXPIRED"
                        state.copy(failedDevice = device, terminal = expired,
                            error = if (expired) strings.handoffSendExpired else strings.handoffFailed)
                    },
                )
            } finally {
                if (isActive && current()) state = state.copy(sendingTo = null)
            }
        }
    }
    HandoffSenderPresentation(
        title = snapshot.title, episode = snapshot.episodeNumber, position = handoffPosition, duration = handoffDuration,
        state = state, onSend = ::send,
        onRefresh = {
            if (!state.busy && !state.terminal && state.sentDevice == null && current()) {
                state = state.copy(loading = true)
                refresh++
            }
        },
        onDismiss = ::dismiss,
    )
}

internal data class HandoffSenderUiState(
    val devices: List<HandoffDevice> = emptyList(),
    val loading: Boolean = false,
    val sendingTo: String? = null,
    val sentDevice: HandoffDevice? = null,
    val failedDevice: HandoffDevice? = null,
    val error: String? = null,
    val terminal: Boolean = false,
) {
    val busy: Boolean get() = loading || sendingTo != null
}

@Composable
internal fun HandoffSenderPresentation(
    title: String, episode: Int, position: Double, duration: Double, state: HandoffSenderUiState,
    onSend: (HandoffDevice) -> Unit, onRefresh: () -> Unit, onDismiss: () -> Unit,
) {
    val appStrings = LocalAppStrings.current
    val strings = appStrings.viewing
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .squircleBackground(color = AppColors.surface, cornerRadius = 24.dp)
                .squircleClip(cornerRadius = 24.dp)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                if (state.sentDevice != null) strings.handoffSent else strings.handoffTitle,
                color = AppColors.text,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
            )
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HandoffPlaybackPreview(title, episode, position, duration)
                val sentDevice = state.sentDevice
                if (sentDevice != null) {
                    HandoffNotice(strings.handoffSentTo(sentDevice.deviceName), icon = Lucide.CircleCheck)
                    Text(strings.handoffConfirmOnDevice, color = AppColors.textMuted)
                } else {
                    Text(strings.handoffDeviceHint, color = AppColors.textMuted)
                    if (state.loading) {
                        Text(strings.loading, Modifier.semantics { liveRegion = LiveRegionMode.Polite }, color = AppColors.textMuted)
                        LinearProgressIndicator(Modifier.fillMaxWidth(), color = AppColors.accent, trackColor = AppColors.surfaceVariant)
                    }
                    state.error?.let { HandoffNotice(it, isError = true) }
                    if (!state.terminal) {
                        state.failedDevice?.let { device ->
                            HandoffActionButton(strings.retry, { onSend(device) }, Modifier.fillMaxWidth(),
                                enabled = !state.busy, icon = Lucide.RefreshCw, supportingText = device.deviceName)
                        }
                        if (!state.busy && state.error == null && state.devices.isEmpty()) {
                            HandoffNotice(strings.handoffNoDevices, icon = Lucide.MonitorSmartphone)
                        }
                        state.devices.forEach { device ->
                            key(device.id) {
                                val kind = handoffDeviceKind(device.platform, device.deviceName)
                                val action = when (kind) {
                                    HandoffDeviceKind.Tv -> strings.handoffContinueOnTv
                                    HandoffDeviceKind.Desktop -> strings.handoffSendToDesktop
                                    else -> strings.handoffSend
                                }
                                val detail = listOf(device.deviceName, handoffDeviceLabel(kind), device.platform)
                                    .filter(String::isNotBlank).distinct().joinToString(" · ")
                                HandoffActionButton(
                                    label = if (state.sendingTo == device.id) strings.handoffSending else action,
                                    onClick = { onSend(device) }, modifier = Modifier.fillMaxWidth(), enabled = !state.busy,
                                    icon = handoffDeviceIcon(kind), busy = state.sendingTo == device.id,
                                    supportingText = detail,
                                )
                            }
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
            ) {
                if (state.sentDevice == null && !state.terminal) {
                    HandoffActionButton(
                        if (state.error != null && state.failedDevice == null) strings.retry else appStrings.refresh,
                        onRefresh, enabled = !state.busy, icon = Lucide.RefreshCw,
                    )
                }
                HandoffActionButton(if (state.sentDevice != null) strings.done else strings.close, onDismiss, primary = true)
            }
        }
    }
}

@Composable
internal fun HandoffPlaybackPreview(title: String, episode: Int, position: Double, duration: Double) {
    val strings = LocalAppStrings.current
    Column(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 18.dp)
            .squircleClip(cornerRadius = 18.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(title, color = AppColors.text, style = MizukiTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(strings.episodeShort(episode), color = AppColors.textMuted)
        Text(strings.viewing.handoffResumeAt(handoffPlaybackTime(position)), color = AppColors.text)
        if (validHandoffPosition(position, duration)) {
            LinearProgressIndicator(
                progress = { (position / duration).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
                color = AppColors.accent, trackColor = AppColors.surfaceVariant,
            )
        }
    }
}

/** Handoff-only control: wrapping labels, 48dp targets, and a non-moving keyboard focus ring. */
@Composable
internal fun HandoffActionButton(
    label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
    primary: Boolean = false, icon: ImageVector? = null, supportingText: String? = null, busy: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    val reduceMotion = rememberMizukiReduceMotion()
    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> AppColors.surfaceVariant
            primary -> AppColors.accent
            hovered -> AppColors.surfaceVariant
            else -> AppColors.surfaceVariant
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "handoffActionBg",
    )
    val fg = when {
        !enabled -> AppColors.textMuted
        primary -> AppColors.onAccent
        else -> AppColors.text
    }
    Row(
        modifier = modifier
            .border(2.dp, if (enabled && focused) AppColors.accent else Color.Transparent, MizukiSquircleShape(14.dp))
            .padding(4.dp)
            .heightIn(min = 48.dp)
            .mizukiPressFeedback(interaction, pressedScale = 0.97f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
            .squircleBackground(color = bg, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .hoverable(interaction)
            .clickable(enabled = enabled, interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (busy) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = fg)
        else icon?.let { Icon(it, contentDescription = null, modifier = Modifier.size(24.dp), tint = fg) }
        if (busy || icon != null) Spacer(Modifier.width(10.dp))
        Column(if (supportingText != null) Modifier.weight(1f) else Modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, color = fg, style = MizukiTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            supportingText?.let { Text(it, style = MizukiTheme.typography.bodySmall, color = AppColors.textMuted) }
        }
    }
}

@Composable
internal fun HandoffNotice(text: String, isError: Boolean = false, icon: ImageVector = Lucide.Info) {
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top,
    ) {
        Icon(if (isError) Lucide.CircleAlert else icon, null, Modifier.size(22.dp), tint = if (isError) AppColors.error else AppColors.accent)
        Text(text, color = if (isError) AppColors.error else AppColors.text, style = MizukiTheme.typography.bodyMedium)
    }
}

internal fun validHandoffPosition(position: Double, duration: Double): Boolean =
    position.isFinite() && position >= 0.0 && duration.isFinite() && duration > 0.0 && position <= duration

internal fun handoffPlaybackTime(seconds: Double): String {
    if (!seconds.isFinite() || seconds < 0.0) return "—"
    val total = seconds.toLong()
    val minutes = (total / 60 % 60).toString().padStart(2, '0')
    val remainder = (total % 60).toString().padStart(2, '0')
    return if (total >= 3600) "${total / 3600}:$minutes:$remainder" else "${total / 60}:$remainder"
}

internal enum class HandoffDeviceKind { Tv, Desktop, Phone, Tablet, Other }

internal fun handoffDeviceKind(platform: String, name: String): HandoffDeviceKind {
    val tokens = "$platform $name".lowercase().split(Regex("[^a-z0-9]+"))
    return when {
        tokens.any { it in setOf("tv", "androidtv", "googletv", "firetv", "tvos") } -> HandoffDeviceKind.Tv
        tokens.any { it in setOf("ipad", "ipados", "tablet") } -> HandoffDeviceKind.Tablet
        tokens.any { it in setOf("android", "ios", "iphone", "phone") } -> HandoffDeviceKind.Phone
        tokens.any { it in setOf("desktop", "windows", "linux", "macos", "mac", "darwin", "chromeos", "freebsd") } -> HandoffDeviceKind.Desktop
        else -> HandoffDeviceKind.Other
    }
}

internal fun handoffDeviceIcon(kind: HandoffDeviceKind): ImageVector = when (kind) {
    HandoffDeviceKind.Tv -> Lucide.Tv
    HandoffDeviceKind.Desktop -> Lucide.Monitor
    HandoffDeviceKind.Phone -> Lucide.Smartphone
    HandoffDeviceKind.Tablet -> Lucide.Tablet
    HandoffDeviceKind.Other -> Lucide.MonitorSmartphone
}

@Composable
private fun handoffDeviceLabel(kind: HandoffDeviceKind): String = with(LocalAppStrings.current.viewing) {
    when (kind) {
        HandoffDeviceKind.Tv -> handoffDeviceTv
        HandoffDeviceKind.Desktop -> handoffDeviceDesktop
        HandoffDeviceKind.Phone -> handoffDevicePhone
        HandoffDeviceKind.Tablet -> handoffDeviceTablet
        HandoffDeviceKind.Other -> handoffDeviceOther
    }
}
