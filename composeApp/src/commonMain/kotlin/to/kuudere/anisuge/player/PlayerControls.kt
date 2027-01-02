package com.r3ap3redit.anisurgex.player

import com.r3ap3redit.anisurgex.ui.MizukiSquircleShape
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitVerticalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.verticalDrag
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusProperties
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.data.models.SkipData
import com.r3ap3redit.anisurgex.data.models.StreamingData
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Bookmark
import com.composables.icons.lucide.Bug
import com.composables.icons.lucide.Captions
import com.composables.icons.lucide.Cast
import com.composables.icons.lucide.FastForward
import com.composables.icons.lucide.List
import com.composables.icons.lucide.Lock
import com.composables.icons.lucide.LockOpen
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Maximize2
import com.composables.icons.lucide.MessageCircle
import com.composables.icons.lucide.MessageSquare
import com.composables.icons.lucide.Minimize2
import com.composables.icons.lucide.MonitorSmartphone
import com.composables.icons.lucide.Pause
import com.composables.icons.lucide.PictureInPicture2
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.Rewind
import com.composables.icons.lucide.RotateCcw
import com.composables.icons.lucide.RotateCw
import com.composables.icons.lucide.Settings
import com.composables.icons.lucide.SkipBack
import com.composables.icons.lucide.SkipForward
import com.composables.icons.lucide.Volume2
import com.composables.icons.lucide.VolumeX
import com.composables.icons.lucide.X
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.TvTheme
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Clock
import androidx.compose.animation.core.*
import androidx.compose.foundation.focusable
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import com.r3ap3redit.anisurgex.platform.CastManager
import com.r3ap3redit.anisurgex.platform.CastSessionState
import com.r3ap3redit.anisurgex.platform.PipManager

internal fun manualSkipPosition(position: Double, duration: Double): Double {
    val target = position.coerceAtLeast(0.0) + 85.0
    return if (duration > 1.0) target.coerceAtMost((duration - 1.0).coerceAtLeast(position)) else target
}

/**
 * Shared cross-platform player controls overlay.
 * Renders on top of VideoPlayerSurface in the Compose layer.
 */
@Composable
@OptIn(ExperimentalLayoutApi::class)
fun PlayerControls(
    playerState: VideoPlayerState,
    streamingData: StreamingData? = null,
    /** Persists across quality/server reload when [streamingData] is temporarily null. */
    introMarker: SkipData? = null,
    outroMarker: SkipData? = null,
    title: String = "",
    /** Small meta above title (Apple TV style), e.g. "Episode 3". */
    metaLine: String = "",
    isFullscreen: Boolean = false,
    onFullscreenToggle: () -> Unit = {},
    onBack: () -> Unit = {},
    onNextEpisode: () -> Unit = {},
    onPrevEpisode: () -> Unit = {},
    nextEpisodeThumbnail: String? = null,
    onCaptionsClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onReportClick: (() -> Unit)? = null,
    onInfoClick: () -> Unit = {},
    onEpisodesClick: () -> Unit = {},
    onCommentsClick: () -> Unit = {},
    onWatchlistClick: () -> Unit = {},
    onBoostSpeedChange: (Boolean) -> Unit = {},
    isInWatchlist: Boolean = false,
    currentFolder: String? = null,
    isOffline: Boolean = false,
    onExit: () -> Unit = {},
    // Sync button callbacks
    onSyncMALClick: (() -> Unit)? = null,
    onSyncAniListClick: (() -> Unit)? = null,
    isSyncingMAL: Boolean = false,
    isSyncingAniList: Boolean = false,
    pipManager: PipManager? = null,
    castManager: CastManager? = null,
    castSession: CastSessionState = CastSessionState(),
    onCastClick: (() -> Unit)? = null,
    showLibraryActions: Boolean = true,
    showFullscreenButton: Boolean = com.r3ap3redit.anisurgex.platform.isDesktopPlatform,
    compactControls: Boolean = false,
    /**
     * Android TV lean chrome: back / play / seek / prev-next / settings only.
     * Hides cast, lock, comments, sync, PiP, watchlist, captions row clutter.
     */
    tvSimple: Boolean = false,
    /**
     * When true (e.g. Server/Captions/Quality sheet open), chrome and cursor stay visible.
     */
    keepChromeVisible: Boolean = false,
    /**
     * TV and desktop: surface focus target so chrome can return keys to the player after auto-hide.
     */
    playerFocusRequester: FocusRequester? = null,
    /** TV: report chrome visibility so the surface stops stealing D-pad focus. */
    onChromeVisibleChange: (Boolean) -> Unit = {},
    /**
     * Current stream server label for buffering / connecting pills
     * (same language as the "Anikage → Anitaku" chip).
     */
    streamServerLabel: String? = null,
    allowPlaybackControl: Boolean = true,
    onChatClick: (() -> Unit)? = null,
    chatActive: Boolean = false,
    modifier: Modifier = Modifier,
    onSeekingChanged: (Boolean) -> Unit = {},
    onHandoffClick: (() -> Unit)? = null,
) {
    // Desktop: slightly longer idle before chrome hides so the bottom bar is usable.
    // TV lean: longer still. Touch HUD follows the three-second player convention.
    val hideDelayMillis = when {
        tvSimple -> 4000L
        com.r3ap3redit.anisurgex.platform.isDesktopPlatform -> 3500L
        else -> 3000L
    }
    val simple = tvSimple
    val pointerMoveThrottleMillis = 200L
    var controlsVisible by remember { mutableStateOf(true) }
    var isSeeking by remember { mutableStateOf(false) }
    var seekValue by remember { mutableStateOf(0f) }
    var expectedPosition by remember { mutableStateOf<Double?>(null) }
    // A drag can be in progress before seekTarget is set; do not count that time as playback.
    SideEffect { onSeekingChanged(isSeeking || expectedPosition != null) }
    DisposableEffect(Unit) { onDispose { onSeekingChanged(false) } }
    val scope = rememberCoroutineScope()
    var lastInteractionAt by remember { mutableStateOf(Clock.System.now().toEpochMilliseconds()) }
    var lastPointerMoveWakeAt by remember { mutableStateOf(0L) }
    var suppressPointerWakeUntil by remember { mutableStateOf(0L) }
    var desktopVolumeExpanded by remember { mutableStateOf(false) }

    // TV 10-foot focus targets (only attached when [simple]).
    val frClose = remember { FocusRequester() }
    val frSettings = remember { FocusRequester() }
    val frSeekBack = remember { FocusRequester() }
    val frPlay = remember { FocusRequester() }
    val frSeekFwd = remember { FocusRequester() }
    val frSkip85 = remember { FocusRequester() }
    val frScrub = remember { FocusRequester() }
    val frEpisodes = remember { FocusRequester() }
    val frPrev = remember { FocusRequester() }
    val frNext = remember { FocusRequester() }
    var scrubFocused by remember { mutableStateOf(false) }

    // Report chrome visibility to host (WatchScreen) so surface focus is not forced over buttons.
    LaunchedEffect(controlsVisible, simple) {
        if (simple) onChromeVisibleChange(controlsVisible)
    }

    // When chrome appears, land focus based on D-pad hint (↑ top / ↓ bottom / default Play).
    // When it hides, return D-pad to the surface so OK / ← / → work without an extra press.
    LaunchedEffect(
        controlsVisible,
        simple,
        playerState.isLocked,
        keepChromeVisible,
        playerState.tvChromeFocusHint,
    ) {
        if (!simple) return@LaunchedEffect
        delay(60)
        when {
            controlsVisible && !playerState.isLocked && !keepChromeVisible -> {
                // 1 = top (Close → Settings), 2 = bottom (Episodes → Prev/Next), else Play
                val target = when (playerState.tvChromeFocusHint) {
                    1 -> frClose
                    2 -> frEpisodes
                    else -> frPlay
                }
                // Retry focus a few times — AnimatedVisibility may not have attached requesters yet.
                var ok = false
                repeat(4) { attempt ->
                    if (ok) return@repeat
                    delay(if (attempt == 0) 40L else 50L)
                    ok = runCatching { target.requestFocus() }.isSuccess
                }
                if (!ok) runCatching { frPlay.requestFocus() }
            }
            !controlsVisible && !keepChromeVisible -> {
                playerFocusRequester?.let { runCatching { it.requestFocus() } }
            }
        }
    }

    val isLoading =
        playerState.isBuffering || (!playerState.isPlaying && playerState.duration <= 0.0) || expectedPosition != null

    // Desktop: a clicked button keeps focus and drops it when chrome hides or the spinner
    // replaces it, which kills shortcuts. Read before the button is removed and focus is lost.
    var chromeHasFocus by remember { mutableStateOf(false) }
    val chromeHadFocus = remember(controlsVisible, isFullscreen, isLoading) { chromeHasFocus }
    LaunchedEffect(controlsVisible, isFullscreen, isLoading) {
        if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform && chromeHadFocus) {
            playerFocusRequester?.let { runCatching { it.requestFocus() } }
        }
    }

    var delayedBufferingVisible by remember { mutableStateOf(false) }
    LaunchedEffect(playerState.isBuffering) {
        if (playerState.isBuffering) {
            delay(400)
            if (playerState.isBuffering) delayedBufferingVisible = true
        } else {
            delayedBufferingVisible = false
        }
    }

    fun shouldKeepControlsVisible(): Boolean =
        playerState.isLocked || isSeeking || isLoading || keepChromeVisible
    fun recordInteraction(forceShow: Boolean = true) {
        lastInteractionAt = Clock.System.now().toEpochMilliseconds()
        if (forceShow) controlsVisible = true
    }

    // Clear expected position when actual catches up
    LaunchedEffect(playerState.position) {
        val expected = expectedPosition
        if (expected != null && kotlin.math.abs(playerState.position - expected) < 2.0) {
            expectedPosition = null
        }
    }

    // Timeout expected position after 10s (increased from 3s) to prevent infinite freeze
    LaunchedEffect(expectedPosition) {
        if (expectedPosition != null) {
            delay(10000)
            expectedPosition = null
        }
    }

    // Show controls initially, then let idle timer handle auto-hide.
    LaunchedEffect(Unit) {
        controlsVisible = true
        recordInteraction(forceShow = false)
    }

    // Keep controls visible while loading, then restart idle timer once loading settles.
    LaunchedEffect(isLoading) {
        if (isLoading) {
            controlsVisible = true
        } else {
            recordInteraction(forceShow = false)
        }
    }

    // Restart idle timer after scrubbing ends.
    LaunchedEffect(isSeeking) {
        if (!isSeeking) recordInteraction(forceShow = false)
    }

    // Keep controls visible while locked and reset idle baseline on lock changes.
    LaunchedEffect(playerState.isLocked) {
        if (playerState.isLocked) controlsVisible = true
        recordInteraction(forceShow = false)
    }

    // Settings/Server/Captions sheets: always show chrome + cursor.
    LaunchedEffect(keepChromeVisible) {
        if (keepChromeVisible) {
            controlsVisible = true
            recordInteraction(forceShow = true)
        } else {
            recordInteraction(forceShow = false)
        }
    }

    // Single auto-hide owner with final-state guards.
    LaunchedEffect(lastInteractionAt, playerState.isLocked, isSeeking, isLoading, keepChromeVisible) {
        if (shouldKeepControlsVisible()) {
            controlsVisible = true
            return@LaunchedEffect
        }
        val now = Clock.System.now().toEpochMilliseconds()
        val remaining = (hideDelayMillis - (now - lastInteractionAt)).coerceAtLeast(0L)
        if (remaining > 0L) delay(remaining)
        if (!shouldKeepControlsVisible()) {
            controlsVisible = false
        }
    }

    // Hook up desktop AWT Canvas clicks to toggle visibility
    LaunchedEffect(playerState.canvasClicked) {
        if (playerState.canvasClicked > 0) {
            if (playerState.isLocked) {
                controlsVisible = true
                recordInteraction(forceShow = false)
            } else {
                controlsVisible = !controlsVisible
                if (controlsVisible) recordInteraction(forceShow = false)
            }
        }
    }

    // Double Tap Seek State
    var doubleTapSide by remember { mutableStateOf<String?>(null) } // "left", "right"
    var doubleTapAmount by remember { mutableStateOf(0) }
    var doubleTapCounter by remember { mutableStateOf(0) } // To trigger re-animation
    var doubleTapResetJob by remember { mutableStateOf<Job?>(null) }

    // Hook up desktop AWT Canvas pointer moves to wake up controls
    LaunchedEffect(playerState.canvasPointerMoved) {
        if (playerState.canvasPointerMoved > 0) {
            recordInteraction()
        }
    }

    val deviceControls = com.r3ap3redit.anisurgex.platform.rememberDeviceControls()

    val isDesktop = com.r3ap3redit.anisurgex.platform.isDesktopPlatform
    val systemGestures = WindowInsets.systemGestures
    val systemBars = WindowInsets.systemBars

    Box(
        modifier = modifier
            .fillMaxSize()
            .onFocusChanged { chromeHasFocus = it.hasFocus }
            .background(Color.Transparent)
            .pointerInput("hover") {
                if (!com.r3ap3redit.anisurgex.platform.isDesktopPlatform) return@pointerInput
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Main)
                        if (event.type == androidx.compose.ui.input.pointer.PointerEventType.Move ||
                            event.type == androidx.compose.ui.input.pointer.PointerEventType.Enter
                        ) {
                            val now = Clock.System.now().toEpochMilliseconds()
                            if (now < suppressPointerWakeUntil) continue
                            if (now - lastPointerMoveWakeAt >= pointerMoveThrottleMillis) {
                                lastPointerMoveWakeAt = now
                                // Always re-show chrome on mouse activity (cursor visibility
                                // follows controlsVisible + fullscreen via SyncCursorHidden).
                                recordInteraction(forceShow = true)
                            }
                        }
                    }
                }
            }
            .pointerInput(playerState.isLocked) {
                detectTapGestures(
                    onPress = {
                        if (!playerState.isLocked && !isLoading) {
                            val pressStart = Clock.System.now().toEpochMilliseconds()
                            tryAwaitRelease()
                            val heldForMs = Clock.System.now().toEpochMilliseconds() - pressStart
                            if (heldForMs >= 350L) onBoostSpeedChange(false)
                        }
                    },
                    onLongPress = {
                        if (!playerState.isLocked && !isLoading) {
                            onBoostSpeedChange(true)
                            recordInteraction(forceShow = false)
                        }
                    },
                    onTap = {
                        val now = Clock.System.now().toEpochMilliseconds()
                        if (playerState.isLocked) {
                            controlsVisible = !controlsVisible
                            if (controlsVisible) {
                                recordInteraction(forceShow = false)
                            } else {
                                suppressPointerWakeUntil = now + 400L
                            }
                            return@detectTapGestures
                        }

                        if (isLoading) {
                            controlsVisible = true
                            recordInteraction(forceShow = false)
                        } else {
                            controlsVisible = !controlsVisible
                            if (controlsVisible) {
                                recordInteraction(forceShow = false)
                            } else {
                                suppressPointerWakeUntil = now + 400L
                            }
                        }
                    },
                    onDoubleTap = { offset ->
                        if (playerState.isLocked || !allowPlaybackControl) return@detectTapGestures
                        val width = size.width
                        val side = if (offset.x < width / 3) "left"
                        else if (offset.x > width * 2 / 3) "right"
                        else "center"

                        if (side == "left") {
                            val seekSeconds = playerState.utilities.doubleTapSeekSeconds
                            doubleTapSide = "left"
                            doubleTapAmount += seekSeconds
                            doubleTapCounter++
                            expectedPosition = playerState.seekBy(-seekSeconds.toDouble())

                            doubleTapResetJob?.cancel()
                            doubleTapResetJob = scope.launch {
                                delay(650)
                                doubleTapSide = null
                                doubleTapAmount = 0
                            }
                        } else if (side == "right") {
                            val seekSeconds = playerState.utilities.doubleTapSeekSeconds
                            doubleTapSide = "right"
                            doubleTapAmount += seekSeconds
                            doubleTapCounter++
                            expectedPosition = playerState.seekBy(seekSeconds.toDouble())

                            doubleTapResetJob?.cancel()
                            doubleTapResetJob = scope.launch {
                                delay(650)
                                doubleTapSide = null
                                doubleTapAmount = 0
                            }
                        } else {
                            // Center double tap toggles play/pause
                            playerState.pauseRequested = !playerState.isPaused
                        }

                        controlsVisible = true
                        recordInteraction(forceShow = false)
                    }
                )
            }
            .pointerInput(playerState.isLocked, systemGestures, systemBars) {
                if (playerState.isLocked) return@pointerInput

                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (!isDesktop) {
                        val edge = 48.dp.roundToPx()
                        val top = maxOf(edge, systemGestures.getTop(this@pointerInput), systemBars.getTop(this@pointerInput))
                        val bottom = maxOf(edge, systemGestures.getBottom(this@pointerInput), systemBars.getBottom(this@pointerInput))
                        // Decide from the original touch, before slop or consumption.
                        if (down.position.y < top || down.position.y >= size.height - bottom) {
                            return@awaitEachGesture
                        }
                    }

                    var firstDrag = 0f
                    val drag = awaitVerticalTouchSlopOrCancellation(down.id) { change, overSlop ->
                        change.consume()
                        firstDrag = overSlop
                    } ?: return@awaitEachGesture

                    val isVolumeDrag = down.position.x > size.width / 2f
                    var volume = if (isDesktop) playerState.volume else deviceControls.currentVolume.toDouble()
                    var brightness = if (isDesktop) playerState.brightness else deviceControls.currentBrightness.toDouble()

                    fun adjust(dragAmount: Float) {
                        val delta = -(dragAmount / size.height.coerceAtLeast(1))
                        if (isVolumeDrag) {
                            if (isDesktop) {
                                volume = (volume + delta * 150.0).coerceIn(0.0, 130.0)
                                playerState.volume = volume
                                playerState.indicatorText = "Volume: ${volume.toInt()}%"
                            } else {
                                volume = (volume + delta * 1.5).coerceIn(0.0, 1.0)
                                deviceControls.setVolume(volume.toFloat())
                                playerState.indicatorText = "Volume: ${(volume * 100).toInt()}%"
                            }
                        } else if (isDesktop) {
                            brightness = (brightness + delta * 150.0).coerceIn(-100.0, 100.0)
                            playerState.brightness = brightness
                            playerState.indicatorText = "Brightness: ${((brightness + 100) / 2).toInt()}%"
                        } else {
                            brightness = (brightness + delta * 1.5).coerceIn(0.0, 1.0)
                            deviceControls.setBrightness(brightness.toFloat())
                            playerState.indicatorText = "Brightness: ${(brightness * 100).toInt()}%"
                        }
                    }

                    try {
                        adjust(firstDrag)
                        verticalDrag(drag.id) { change ->
                            adjust(change.positionChange().y)
                            change.consume()
                        }
                    } finally {
                        playerState.indicatorText = null
                    }
                }
            }
    ) {
        // Desktop: never hide the OS cursor. Auto-hiding chrome is fine, but a
        // transparent AWT cursor sticks under settings sheets (Server/Captions) and
        // leaves the user editing menus with an invisible pointer.
        // (Phone/TV do not use SyncCursorHidden.)
        com.r3ap3redit.anisurgex.platform.SyncCursorHidden(
            hidden = false
        )

        // Double Tap Seek Animation Overlay
        DoubleTapSeekOverlay(
            side = doubleTapSide,
            amount = doubleTapAmount,
            counter = doubleTapCounter
        )

        // Mizuki HUD chrome tokens
        val chromeIcon = Color.White.copy(alpha = 0.92f)

        // Keep the last text while fading out, otherwise an empty box flashes.
        val indicatorLabel = remember { mutableStateOf("") }
            .apply { playerState.indicatorText?.let { value = it } }.value
        AnimatedVisibility(
            visible = playerState.indicatorText != null,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(180)),
            modifier = Modifier.align(Alignment.Center).padding(bottom = 72.dp)
        ) {
            Box(
                Modifier
                    .mizukiGlass(
                        cornerRadius = 12.dp,
                        fill = Color.Black.copy(alpha = 0.62f),
                    )
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = indicatorLabel,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    letterSpacing = (-0.1).sp,
                )
            }
        }

        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(tween(160)),
            exit = fadeOut(tween(220)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f))
            ) {
                val duration = playerState.duration
                val activePosition =
                    if (isSeeking) seekValue.toDouble() else expectedPosition ?: playerState.position
                val progress =
                    if (duration > 0) (activePosition / duration).toFloat().coerceIn(0f, 1f) else 0f
                val remaining = (duration - activePosition).coerceAtLeast(0.0)
                val introRange = introMarker ?: streamingData?.intro
                val outroRange = outroMarker ?: streamingData?.outro
                val showPlayIcon = if (castSession.isCasting) {
                    !playerState.isPlaying
                } else {
                    playerState.pauseRequested || !playerState.isPlaying
                }

                // ── Top bar (Mizuki: glass back circle · title · utility dock) ──
                if (!playerState.isLocked) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Black.copy(alpha = if (compactControls) 0.85f else 0.90f),
                                        Color.Black.copy(alpha = 0.28f),
                                        Color.Transparent,
                                    )
                                )
                            )
                            .then(if (isFullscreen) Modifier.windowInsetsPadding(WindowInsets.safeDrawing) else Modifier)
                    ) {
                        com.r3ap3redit.anisurgex.platform.DraggableWindowArea(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                HudGlassButton(
                                    icon = if (compactControls) Lucide.ArrowLeft else Lucide.X,
                                    contentDescription = "Back",
                                    size = when {
                                        simple -> 48.dp
                                        compactControls -> 44.dp
                                        else -> 44.dp
                                    },
                                    iconSize = if (simple) 24.dp else 20.dp,
                                    tv = simple,
                                    focusRequester = frClose,
                                    focusProps = {
                                        // Top row: Close ←→ Settings (far ends of bar).
                                        right = frSettings
                                        down = frSeekBack
                                        left = FocusRequester.Cancel
                                        up = FocusRequester.Cancel
                                    },
                                    onClick = {
                                        recordInteraction(forceShow = false)
                                        onBack()
                                    },
                                )

                                if (title.isNotBlank() || metaLine.isNotBlank()) {
                                    if (compactControls) {
                                        // Mizuki portrait: one centred "Title · Episode N" row
                                        // between the two glass circles.
                                        Row(
                                            Modifier.weight(1f).padding(horizontal = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                        ) {
                                            Text(
                                                title.ifBlank { metaLine },
                                                color = Color.White,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false),
                                            )
                                            if (metaLine.isNotBlank() && metaLine != title) {
                                                Text(
                                                    "  ·  ",
                                                    color = MizukiChrome.TextMuted,
                                                    fontSize = 13.sp,
                                                )
                                                Text(
                                                    metaLine,
                                                    color = MizukiChrome.TextSecondary,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    } else {
                                        // Mizuki landscape: title stack beside the back button.
                                        Column(
                                            Modifier.padding(start = 12.dp).weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(1.dp),
                                        ) {
                                            Text(
                                                title.ifBlank { metaLine },
                                                color = Color.White,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            if (metaLine.isNotBlank() && metaLine != title) {
                                                Text(
                                                    metaLine,
                                                    color = MizukiChrome.TextSecondary,
                                                    fontSize = 12.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(Modifier.weight(1f))
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = if (!compactControls && !simple) {
                                        // Mizuki landscape: single liquid-glass utility dock pill.
                                        Modifier
                                            .mizukiGlass(
                                                cornerRadius = 16.dp,
                                                fill = MizukiChrome.GlassCard,
                                            )
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                    } else Modifier,
                                ) {
                                if ((isFullscreen || com.r3ap3redit.anisurgex.platform.isDesktopPlatform) && !simple && pipManager?.isAvailable == true) {
                                    HudGlassButton(
                                        icon = Lucide.PictureInPicture2,
                                        contentDescription = "Picture in picture",
                                        size = 44.dp,
                                        iconSize = 18.dp,
                                        onClick = { pipManager.requestPip.invoke(16, 9); recordInteraction(forceShow = false) },
                                    )
                                }
                                if ((isFullscreen || com.r3ap3redit.anisurgex.platform.isDesktopPlatform) && !simple && castManager?.isAvailable == true && onCastClick != null) {
                                    val castActive = castSession.isConnected || castSession.isCasting
                                    HudGlassButton(
                                        icon = Lucide.Cast,
                                        contentDescription = "Cast",
                                        size = 44.dp,
                                        iconSize = 18.dp,
                                        active = castActive,
                                        tint = if (castActive) MizukiChrome.AmberLight else chromeIcon,
                                        onClick = { onCastClick(); recordInteraction(forceShow = false) },
                                    )
                                }


                                // Volume: desktop always; phone only when fullscreen (hardware
                                // keys cover volume in the compact in-page player).
                                val showVolumeChrome = !simple &&
                                    (!compactControls || com.r3ap3redit.anisurgex.platform.isDesktopPlatform)
                                if (showVolumeChrome) {
                                    val animatedVolumeTrackWidth by animateDpAsState(
                                        targetValue = if (desktopVolumeExpanded) 76.dp else 0.dp,
                                        animationSpec = tween(200),
                                        label = "volume_track_width"
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier,
                                    ) {
                                        HudGlassButton(
                                            icon = if (playerState.isMuted || playerState.volume <= 0.0) Lucide.VolumeX
                                            else Lucide.Volume2,
                                            contentDescription = "Volume",
                                            size = 44.dp,
                                            iconSize = 18.dp,
                                            onClick = {
                                                desktopVolumeExpanded = !desktopVolumeExpanded
                                                recordInteraction(forceShow = false)
                                            },
                                        )
                                        // Mini volume track
                                        if (animatedVolumeTrackWidth > 0.dp) {
                                            Box(
                                                Modifier
                                                    .width(animatedVolumeTrackWidth)
                                                    .height(20.dp)
                                                    .pointerInput(playerState.volume, playerState.isMuted) {
                                                        detectTapGestures { offset ->
                                                            val v = (offset.x / size.width * 100.0)
                                                                .coerceIn(0.0, 100.0)
                                                            playerState.volume = v
                                                            playerState.isMuted = v <= 0.5
                                                            recordInteraction(forceShow = false)
                                                        }
                                                    }
                                                    .pointerInput(Unit) {
                                                        detectDragGestures { change, _ ->
                                                            change.consume()
                                                            val v = (change.position.x / size.width * 100.0)
                                                                .coerceIn(0.0, 100.0)
                                                            playerState.volume = v
                                                            playerState.isMuted = v <= 0.5
                                                            recordInteraction(forceShow = false)
                                                        }
                                                    },
                                                contentAlignment = Alignment.CenterStart,
                                            ) {
                                                val vol = if (playerState.isMuted) 0f
                                                else (playerState.volume / 100.0).toFloat().coerceIn(0f, 1f)
                                                Canvas(Modifier.fillMaxWidth().height(4.dp)) {
                                                    val corner = CornerRadius(size.height / 2f)
                                                    drawRoundRect(
                                                        Color.White.copy(alpha = 0.20f),
                                                        size = size,
                                                        cornerRadius = corner,
                                                    )
                                                    drawRoundRect(
                                                        MizukiChrome.Amber,
                                                        size = Size(size.width * vol, size.height),
                                                        cornerRadius = corner,
                                                    )
                                                }
                                                Box(Modifier.fillMaxWidth(vol).wrapContentWidth(Alignment.End)) {
                                                    Box(
                                                        Modifier
                                                            .size(10.dp)
                                                            .background(Color.White, CircleShape)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (onHandoffClick != null) {
                                    HudGlassButton(
                                        icon = Lucide.MonitorSmartphone,
                                        contentDescription = com.r3ap3redit.anisurgex.i18n.LocalAppStrings.current.viewing.handoffAction,
                                        size = if (simple) 48.dp else 44.dp,
                                        iconSize = if (simple) 22.dp else 18.dp,
                                        tv = simple,
                                        onClick = {
                                            recordInteraction(forceShow = false)
                                            onHandoffClick()
                                        },
                                    )
                                }

                                if (onReportClick != null && !simple) {
                                    HudGlassButton(
                                        icon = Lucide.Bug,
                                        contentDescription = "Report a playback problem",
                                        size = 44.dp,
                                        iconSize = 18.dp,
                                        onClick = {
                                            recordInteraction(forceShow = false)
                                            onReportClick()
                                        },
                                    )
                                }

                                HudGlassButton(
                                    icon = Lucide.Settings,
                                    contentDescription = "Settings",
                                    size = when {
                                        simple -> 48.dp
                                        compactControls -> 44.dp
                                        else -> 44.dp
                                    },
                                    iconSize = if (simple) 22.dp else 18.dp,
                                    tv = simple,
                                    focusRequester = frSettings,
                                    focusProps = {
                                        left = frClose
                                        down = frSeekFwd
                                        right = FocusRequester.Cancel
                                        up = FocusRequester.Cancel
                                    },
                                    onClick = {
                                        recordInteraction(forceShow = false)
                                        onSettingsClick()
                                    },
                                )
                                }
                                if (!simple) {
                                    // Flat chrome: no dark pill over the top gradient (reads as a
                                    // separate “player tab” / fake minimizer next to Settings).
                                    com.r3ap3redit.anisurgex.platform.WindowManagementButtons(
                                        onClose = onExit,
                                        flat = true,
                                    )
                                }
                            }
                        }
                    }
                }

                // Mid-play rebuffer: glass pill (same UX as server failover), not a naked spinner.
                val showBufferPill = delayedBufferingVisible &&
                    playerState.hasLoadedMedia &&
                    playerState.duration > 0.5 &&
                    !playerState.isPaused
                if (showBufferPill && !playerState.isLocked) {
                    com.r3ap3redit.anisurgex.ui.PlaybackStatusPill(
                        kind = com.r3ap3redit.anisurgex.ui.PlaybackStatusKind.Buffering,
                        toLabel = streamServerLabel?.takeIf { it.isNotBlank() },
                        message = if (streamServerLabel.isNullOrBlank()) "Buffering" else null,
                        animated = false,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 72.dp),
                    )
                }

                // ── Center transport (Apple TV: ±10 + large liquid glass play/pause) ──
                // On TV always keep focus targets composed (even while buffering) so D-pad
                // can reach −10 / Play / +10. First-load uses a compact spinner; mid-play
                // buffering uses the top pill instead of hiding transport.
                if (!playerState.isLocked) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            // Keep rewind / pause / replay above the bottom scrubber.
                            // On the 16:9 watch player the chrome is tall enough that a
                            // true vertical center lets the progress bar cut through them.
                            .padding(bottom = if (simple) 72.dp else 132.dp),
                    ) {
                        val coldLoading = isLoading && !showBufferPill
                        if (coldLoading && !simple) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(36.dp),
                                color = Color.White.copy(alpha = 0.95f),
                                strokeWidth = 2.5.dp,
                                trackColor = Color.White.copy(alpha = 0.15f),
                                strokeCap = StrokeCap.Round,
                            )
                        } else {
                            if (coldLoading && simple) {
                                CircularProgressIndicator(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .size(36.dp)
                                        .offset(y = (-56).dp),
                                    color = Color.White.copy(alpha = 0.95f),
                                    strokeWidth = 2.5.dp,
                                    trackColor = Color.White.copy(alpha = 0.15f),
                                    strokeCap = StrokeCap.Round,
                                )
                            }
                            // Compact 16:9 watch player is too short for centered ±10 / play
                            // plus the top bar and scrubber. Those buttons sit under the video.
                            if (allowPlaybackControl && (!compactControls || simple)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(
                                        when {
                                            simple -> 40.dp
                                            compactControls -> 36.dp
                                            else -> 56.dp
                                        }
                                    ),
                                ) {
                                    HudGlassButton(
                                        icon = Lucide.RotateCcw,
                                        contentDescription = "Back 10s",
                                        size = if (simple) 56.dp else 48.dp,
                                        iconSize = when {
                                            simple -> 32.dp
                                            compactControls -> 26.dp
                                            else -> 30.dp
                                        },
                                        cornerRadius = 14.dp,
                                        fill = MizukiChrome.GlassElevated,
                                        tint = Color.White,
                                        tv = simple,
                                        focusRequester = frSeekBack,
                                        focusProps = {
                                            right = frPlay
                                            up = frClose
                                            // TV: down → Episodes row (not scrub seek).
                                            down = if (simple) frEpisodes else frScrub
                                            left = FocusRequester.Cancel
                                        },
                                        onClick = {
                                            expectedPosition = playerState.seekBy(-10.0)
                                            recordInteraction(forceShow = false)
                                        },
                                    )

                                    HudGlassButton(
                                        icon = if (showPlayIcon) Lucide.Play else Lucide.Pause,
                                        contentDescription = if (showPlayIcon) "Play" else "Pause",
                                        size = when {
                                            simple -> 76.dp
                                            compactControls -> 60.dp
                                            else -> 68.dp
                                        },
                                        iconSize = when {
                                            simple -> 42.dp
                                            compactControls -> 28.dp
                                            else -> 34.dp
                                        },
                                        cornerRadius = 18.dp,
                                        fill = MizukiChrome.GlassElevated,
                                        tint = Color.White,
                                        tv = simple,
                                        focusRequester = frPlay,
                                        focusProps = {
                                            left = frSeekBack
                                            right = frSeekFwd
                                            // Prefer Settings only from +10; Play goes to Close.
                                            up = frClose
                                            down = if (simple) frEpisodes else frScrub
                                        },
                                        onClick = {
                                            if (castSession.isCasting) {
                                                playerState.pauseRequested = playerState.isPlaying
                                            } else {
                                                playerState.pauseRequested = !playerState.isPaused
                                            }
                                            recordInteraction(forceShow = false)
                                        },
                                    )

                                    HudGlassButton(
                                        icon = Lucide.RotateCw,
                                        contentDescription = "Forward 10s",
                                        size = if (simple) 56.dp else 48.dp,
                                        iconSize = when {
                                            simple -> 32.dp
                                            compactControls -> 26.dp
                                            else -> 30.dp
                                        },
                                        cornerRadius = 14.dp,
                                        fill = MizukiChrome.GlassElevated,
                                        tint = Color.White,
                                        tv = simple,
                                        focusRequester = frSeekFwd,
                                        focusProps = {
                                            left = frPlay
                                            up = frSettings
                                            down = if (simple) frEpisodes else frScrub
                                            right = if (isFullscreen) frSkip85 else FocusRequester.Cancel
                                        },
                                        onClick = {
                                            expectedPosition = playerState.seekBy(10.0)
                                            recordInteraction(forceShow = false)
                                        },
                                    )

                                    if (isFullscreen) {
                                        HudGlassTextButton(
                                            label = "+85s",
                                            size = if (simple) 56.dp else 48.dp,
                                            fontSize = if (simple) 13.sp else 12.sp,
                                            cornerRadius = 14.dp,
                                            fill = MizukiChrome.GlassElevated,
                                            tv = simple,
                                            focusRequester = frSkip85,
                                            focusProps = {
                                                left = frSeekFwd
                                                up = frSettings
                                                down = if (simple) frEpisodes else frScrub
                                                right = FocusRequester.Cancel
                                            },
                                            onClick = {
                                                val nPos = manualSkipPosition(playerState.position, duration)
                                                playerState.seekTarget = nPos
                                                expectedPosition = nPos
                                                recordInteraction(forceShow = false)
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Bottom chrome (scrubber · times · docks) ──
                Box(
                    Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.5f),
                                    Color.Black.copy(alpha = 0.95f),
                                )
                            )
                        )
                        .then(if (isFullscreen) Modifier.windowInsetsPadding(WindowInsets.safeDrawing) else Modifier)
                ) {
                    if (playerState.isLocked) {
                        Row(
                            Modifier.fillMaxWidth().padding(24.dp),
                            horizontalArrangement = Arrangement.Start,
                        ) {
                            HudGlassButton(
                                icon = Lucide.Lock,
                                contentDescription = "Unlock controls",
                                size = 44.dp,
                                iconSize = 20.dp,
                                tint = MizukiChrome.AmberLight,
                                onClick = {
                                    playerState.isLocked = false
                                    recordInteraction(forceShow = false)
                                },
                            )
                        }
                    } else {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .then(if (compactControls) Modifier else Modifier.navigationBarsPadding())
                                .padding(horizontal = if (compactControls) 14.dp else 24.dp)
                                .padding(
                                    bottom = if (compactControls) 10.dp else 16.dp,
                                    top = if (compactControls) 12.dp else 20.dp,
                                ),
                        ) {
                            // Mizuki HUD: portrait = time + utility circles under the bar;
                            // landscape = time bubbles flanking the bar, episode name, then docks.
                            val mizukiPortrait = compactControls && !simple
                            val mizukiLandscape = !compactControls && !simple
                            val captionsActive = playerState.subFileUrl?.let { it != "NONE" } == true

                            if (simple) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Bottom,
                                ) {
                                    Column(Modifier.weight(1f).padding(end = 16.dp)) {
                                        if (metaLine.isNotBlank()) {
                                            Text(
                                                metaLine.uppercase(),
                                                color = Color.White.copy(alpha = 0.55f),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 1.2.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Spacer(Modifier.height(3.dp))
                                        }
                                        if (title.isNotBlank()) {
                                            Text(
                                                title,
                                                color = Color.White,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = (-0.3).sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                            }

                            // Full-width scrubber (TV: focusable; ←/→ seek 10s while focused)
                            val thumbSize = when {
                                isSeeking || (simple && scrubFocused) -> 13.dp
                                else -> 9.dp
                            }
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                            // Landscape: time bubbles flank the timeline (Mizuki wireframe).
                            if (mizukiLandscape) {
                                Text(
                                    formatDuration(activePosition),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(Modifier.width(12.dp))
                            }
                            Box(
                                modifier = (if (mizukiLandscape) Modifier.weight(1f) else Modifier.fillMaxWidth())
                                    .height(44.dp)
                                    .then(
                                        if (simple) {
                                            // TV: scrub is display-only for focus — seek via ±10 buttons
                                            // or when chrome is hidden (surface ←/→). Avoid L/R seeking
                                            // while trying to reach Episodes / Prev / Next.
                                            Modifier
                                                .focusRequester(frScrub)
                                                .focusProperties {
                                                    canFocus = false
                                                    up = frPlay
                                                    down = frEpisodes
                                                }
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .then(
                                        if (allowPlaybackControl) {
                                            Modifier
                                                .pointerInput(duration) {
                                                    detectTapGestures(
                                                        onTap = { offset ->
                                                            if (duration <= 0) return@detectTapGestures
                                                            val tapValue =
                                                                ((offset.x / size.width) * duration).coerceIn(0.0, duration)
                                                            playerState.seekTarget = tapValue
                                                            expectedPosition = tapValue
                                                            recordInteraction(forceShow = false)
                                                        },
                                                    )
                                                }
                                                .pointerInput(duration) {
                                                    detectDragGestures(
                                                        onDragStart = { offset ->
                                                            if (duration <= 0) return@detectDragGestures
                                                            isSeeking = true
                                                            controlsVisible = true
                                                            recordInteraction(forceShow = false)
                                                            seekValue = ((offset.x / size.width) * duration).toFloat()
                                                                .coerceIn(0f, duration.toFloat())
                                                        },
                                                        onDrag = { change, _ ->
                                                            if (duration <= 0) return@detectDragGestures
                                                            seekValue = ((change.position.x / size.width) * duration).toFloat()
                                                                .coerceIn(0f, duration.toFloat())
                                                        },
                                                        onDragEnd = {
                                                            if (duration > 0) {
                                                                playerState.seekTarget = seekValue.toDouble()
                                                                expectedPosition = seekValue.toDouble()
                                                                isSeeking = false
                                                                recordInteraction(forceShow = false)
                                                            }
                                                        },
                                                        onDragCancel = {
                                                            isSeeking = false
                                                            recordInteraction(forceShow = false)
                                                        },
                                                    )
                                                }
                                        } else {
                                            Modifier
                                        }
                                    ),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                val bufferedProgress =
                                    if (duration > 0) (playerState.bufferedPosition / duration).toFloat()
                                        .coerceIn(0f, 1f) else 0f
                                val trackH = if (isSeeking) 5.dp else 3.dp
                                Canvas(Modifier.fillMaxWidth().height(trackH)) {
                                    val w = size.width
                                    val h = size.height
                                    val corner = CornerRadius(h / 2f)
                                    drawRoundRect(
                                        Color.White.copy(alpha = 0.22f),
                                        size = size,
                                        cornerRadius = corner,
                                    )
                                    if (bufferedProgress > progress) {
                                        drawRoundRect(
                                            Color.White.copy(alpha = 0.45f),
                                            size = Size(w * bufferedProgress, h),
                                            cornerRadius = corner,
                                        )
                                    }
                                    fun drawSkipSpan(startSec: Double, endSec: Double, color: Color) {
                                        if (duration <= 0) return
                                        val endClamped = endSec.coerceAtMost(duration)
                                        val startClamped = startSec.coerceIn(0.0, endClamped)
                                        val x0 = ((startClamped / duration).toFloat() * w).coerceIn(0f, w)
                                        val x1 = ((endClamped / duration).toFloat() * w).coerceIn(0f, w)
                                        if (x1 > x0) drawRect(color, Offset(x0, 0f), Size(x1 - x0, h))
                                    }
                                    // Amber played span with a soft outer glow (--amber-glow).
                                    if (progress > 0f) {
                                        drawRoundRect(
                                            MizukiChrome.Amber.copy(alpha = 0.28f),
                                            topLeft = Offset(0f, -h),
                                            size = Size(w * progress, h * 3f),
                                            cornerRadius = CornerRadius(h * 1.5f),
                                        )
                                    }
                                    drawRoundRect(
                                        MizukiChrome.Amber,
                                        size = Size(w * progress, h),
                                        cornerRadius = corner,
                                    )
                                    if (introRange?.start != null && introRange.end != null) {
                                        drawSkipSpan(
                                            introRange.start,
                                            introRange.end,
                                            MizukiChrome.AmberLight.copy(alpha = 0.55f),
                                        )
                                    }
                                    if (outroRange?.start != null && outroRange.end != null) {
                                        drawSkipSpan(
                                            outroRange.start,
                                            outroRange.end,
                                            Color(0xFFD97706).copy(alpha = 0.55f),
                                        )
                                    }
                                    streamingData?.chapters?.forEach { ch ->
                                        if (ch.start_time != null && ch.start_time > 0 && duration > 0) {
                                            val x = (ch.start_time / duration).toFloat() * w
                                            if (x > 1f && x < w - 1f) {
                                                drawRect(
                                                    Color.White.copy(alpha = 0.5f),
                                                    Offset(x - 0.5.dp.toPx(), 0f),
                                                    Size(1.dp.toPx(), h),
                                                )
                                            }
                                        }
                                    }
                                }
                                Box(Modifier.fillMaxWidth(progress).wrapContentWidth(Alignment.End)) {
                                    Box(Modifier.size(thumbSize).background(Color.White, CircleShape))
                                }
                            }
                            if (mizukiLandscape) {
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    if (duration > 0) formatDuration(duration) else "00:00",
                                    color = MizukiChrome.TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            }

                            if (mizukiPortrait) {
                                // Portrait row: elapsed / total on the left, glass utility
                                // circles (captions · cast · fullscreen) on the right.
                                Row(
                                    Modifier.fillMaxWidth().padding(top = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        formatDuration(activePosition),
                                        color = Color.White,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        " / ",
                                        color = MizukiChrome.TextMuted,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        if (duration > 0) formatDuration(duration) else "00:00",
                                        color = MizukiChrome.TextSecondary,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Spacer(Modifier.weight(1f))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (onChatClick != null) {
                                            MizukiGlassIconButton(
                                                icon = Lucide.MessageCircle,
                                                contentDescription = if (chatActive) "Hide chat" else "Show chat",
                                                active = chatActive,
                                                iconSize = 18.dp,
                                                onClick = { onChatClick(); recordInteraction(forceShow = false) },
                                            )
                                        }
                                        MizukiGlassIconButton(
                                            icon = Lucide.Captions,
                                            contentDescription = "Captions",
                                            active = captionsActive,
                                            iconSize = 18.dp,
                                            onClick = { onCaptionsClick(); recordInteraction(forceShow = false) },
                                        )
                                        if (castManager?.isAvailable == true && onCastClick != null) {
                                            MizukiGlassIconButton(
                                                icon = Lucide.Cast,
                                                contentDescription = "Cast to TV",
                                                active = castSession.isConnected || castSession.isCasting,
                                                iconSize = 18.dp,
                                                onClick = { onCastClick(); recordInteraction(forceShow = false) },
                                            )
                                        }
                                        if (showFullscreenButton) {
                                            MizukiGlassIconButton(
                                                icon = if (isFullscreen) Lucide.Minimize2 else Lucide.Maximize2,
                                                contentDescription = "Fullscreen",
                                                iconSize = 18.dp,
                                                onClick = { onFullscreenToggle(); recordInteraction(forceShow = false) },
                                            )
                                        }
                                    }
                                }
                            } else if (simple) {
                                Row(
                                    Modifier.fillMaxWidth().padding(top = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        formatDuration(activePosition),
                                        color = Color.White.copy(alpha = 0.55f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        if (duration > 0) formatDuration(duration) else "00:00",
                                        color = Color.White.copy(alpha = 0.45f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }

                            if (mizukiLandscape && title.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    title,
                                    color = MizukiChrome.TextSecondary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            Spacer(Modifier.height(if (mizukiPortrait) 4.dp else 12.dp))

                            // Bottom docks: left = Episodes / Previous / Next glass pills,
                            // right = captions · comments · bookmark · lock glass circles.
                            if (!mizukiPortrait) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(if (simple) 12.dp else 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (showLibraryActions || simple) {
                                    OutlinedPlayerChip(
                                        label = "Episodes",
                                        enabled = !isOffline,
                                        tv = simple,
                                        focusRequester = frEpisodes,
                                        focusProps = {
                                            // Bottom row: ←/→ between Episodes · Prev · Next (no seek).
                                            up = frPlay
                                            right = if (playerState.hasPrevEpisode) frPrev
                                            else if (playerState.hasNextEpisode) frNext
                                            else FocusRequester.Cancel
                                            left = FocusRequester.Cancel
                                            down = FocusRequester.Cancel
                                        },
                                        onClick = {
                                            if (!isOffline) onEpisodesClick()
                                            recordInteraction(forceShow = false)
                                        },
                                    )
                                }
                                // Phone compact hides prev/next; TV simple always shows them.
                                if ((!compactControls && !simple) || simple) {
                                    if (playerState.hasPrevEpisode) {
                                        OutlinedPlayerChip(
                                            label = "Previous",
                                            enabled = true,
                                            tv = simple,
                                            focusRequester = frPrev,
                                            focusProps = {
                                                left = frEpisodes
                                                right = if (playerState.hasNextEpisode) frNext
                                                else FocusRequester.Cancel
                                                up = frPlay
                                                down = FocusRequester.Cancel
                                            },
                                            onClick = {
                                                onPrevEpisode()
                                                recordInteraction(forceShow = false)
                                            },
                                        )
                                    }
                                    if (playerState.hasNextEpisode) {
                                        OutlinedPlayerChip(
                                            label = "Next Episode",
                                            enabled = true,
                                            tv = simple,
                                            thumbnailUrl = nextEpisodeThumbnail,
                                            focusRequester = frNext,
                                            focusProps = {
                                                left = if (playerState.hasPrevEpisode) frPrev else frEpisodes
                                                up = frPlay
                                                down = FocusRequester.Cancel
                                            },
                                            onClick = {
                                                onNextEpisode()
                                                recordInteraction(forceShow = false)
                                            },
                                        )
                                    }
                                }
                                Spacer(Modifier.weight(1f))
                                if (mizukiLandscape) {
                                    // Bottom-right glass utility dock (Mizuki landscape).
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (onChatClick != null) {
                                            MizukiGlassIconButton(
                                                icon = Lucide.MessageCircle,
                                                contentDescription = if (chatActive) "Hide chat" else "Show chat",
                                                active = chatActive,
                                                buttonSize = 44.dp,
                                                iconSize = 18.dp,
                                                onClick = { onChatClick(); recordInteraction(forceShow = false) },
                                            )
                                        }
                                        MizukiGlassIconButton(
                                            icon = Lucide.Captions,
                                            contentDescription = "Captions",
                                            active = captionsActive,
                                            buttonSize = 44.dp,
                                            iconSize = 18.dp,
                                            onClick = { onCaptionsClick(); recordInteraction(forceShow = false) },
                                        )
                                        if (!isOffline) {
                                            MizukiGlassIconButton(
                                                icon = Lucide.MessageSquare,
                                                contentDescription = "Comments",
                                                buttonSize = 44.dp,
                                                iconSize = 18.dp,
                                                onClick = { onCommentsClick(); recordInteraction(forceShow = false) },
                                            )
                                            MizukiGlassIconButton(
                                                icon = Lucide.Bookmark,
                                                contentDescription = if (isInWatchlist) "Saved" else "Bookmark",
                                                active = isInWatchlist,
                                                buttonSize = 44.dp,
                                                iconSize = 18.dp,
                                                onClick = { onWatchlistClick(); recordInteraction(forceShow = false) },
                                            )
                                        }
                                        MizukiGlassIconButton(
                                            icon = Lucide.LockOpen,
                                            contentDescription = "Screen lock",
                                            buttonSize = 44.dp,
                                            iconSize = 18.dp,
                                            onClick = {
                                                playerState.isLocked = true
                                                recordInteraction(forceShow = false)
                                            },
                                        )
                                        if (showFullscreenButton) {
                                            MizukiGlassIconButton(
                                                icon = if (isFullscreen) Lucide.Minimize2 else Lucide.Maximize2,
                                                contentDescription = if (isFullscreen) "Exit fullscreen" else "Enter fullscreen",
                                                buttonSize = 44.dp,
                                                iconSize = 18.dp,
                                                onClick = {
                                                    onFullscreenToggle()
                                                    recordInteraction(forceShow = false)
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Mizuki liquid-glass player HUD tokens (OLED black + amber, zero purple). */
private object MizukiChrome {
    val Amber: Color get() = AppColors.accent
    val AmberLight: Color get() = AppColors.accent
    val AmberGlass: Color get() = AppColors.accent.copy(alpha = 0.22f)
    val TextSecondary = Color.White.copy(alpha = 0.72f)
    val TextMuted = Color.White.copy(alpha = 0.50f)
    val GlassBase = Color(0x66101014)
    val GlassCard = Color(0x8C121218)
    val GlassElevated = Color(0xB314141C)
}

/** Borderless Miuix squircle fill for HUD chrome. */
@Composable
private fun Modifier.mizukiGlass(
    cornerRadius: Dp = 12.dp,
    fill: Color = MizukiChrome.GlassBase,
): Modifier = squircleBackground(color = fill, cornerRadius = cornerRadius)
    .squircleClip(cornerRadius = cornerRadius)

@Composable
private fun HudGlassButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    size: Dp = 44.dp,
    iconSize: Dp = 20.dp,
    cornerRadius: Dp = 12.dp,
    fill: Color = MizukiChrome.GlassBase,
    tint: Color? = null,
    active: Boolean = false,
    enabled: Boolean = true,
    tv: Boolean = false,
    focusRequester: FocusRequester? = null,
    focusProps: (FocusProperties.() -> Unit)? = null,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val idleFill = when {
        !enabled -> Color.White.copy(alpha = 0.04f)
        active -> MizukiChrome.AmberGlass
        else -> fill
    }
    val bg by animateColorAsState(
        targetValue = when {
            hovered && enabled && !tv && active -> MizukiChrome.Amber.copy(alpha = 0.32f)
            hovered && enabled && !tv -> Color.White.copy(alpha = 0.16f)
            else -> idleFill
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "hudGlassBtnBg",
    )
    val iconTint by animateColorAsState(
        targetValue = tint ?: when {
            !enabled -> Color.White.copy(alpha = 0.22f)
            active -> MizukiChrome.AmberLight
            else -> Color.White.copy(alpha = 0.92f)
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "hudGlassBtnFg",
    )
    val focusShape = MizukiSquircleShape(cornerRadius)
    Box(
        modifier = Modifier
            .size(size)
            .then(
                if (tv) {
                    Modifier
                } else {
                    Modifier.mizukiPressFeedback(
                        interaction,
                        pressedScale = 0.94f,
                        hoveredScale = 1.03f,
                        reduceMotion = reduceMotion,
                    )
                }
            )
            .mizukiGlass(cornerRadius = cornerRadius, fill = bg)
            .hoverable(interaction)
            .then(
                when {
                    !enabled -> Modifier
                    else -> Modifier.tvFocusableClick(
                        shape = focusShape,
                        focusRequester = if (tv) focusRequester else null,
                        focusProps = if (tv) focusProps else null,
                        scaleOnFocus = if (tv) 1.1f else 1f,
                        borderWidth = if (tv) TvTheme.focusBorder else 0.dp,
                        interactionSource = interaction,
                        onClick = onClick,
                    )
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
private fun HudGlassTextButton(
    label: String,
    onClick: () -> Unit,
    size: Dp,
    fontSize: TextUnit,
    cornerRadius: Dp = 14.dp,
    fill: Color = MizukiChrome.GlassElevated,
    tv: Boolean = false,
    focusRequester: FocusRequester? = null,
    focusProps: (FocusProperties.() -> Unit)? = null,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = if (hovered && !tv) Color.White.copy(alpha = 0.16f) else fill,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "hudGlassTextBg",
    )
    val focusShape = MizukiSquircleShape(cornerRadius)
    Box(
        modifier = Modifier
            .size(size)
            .then(
                if (tv) {
                    Modifier
                } else {
                    Modifier.mizukiPressFeedback(
                        interaction,
                        pressedScale = 0.94f,
                        hoveredScale = 1.03f,
                        reduceMotion = reduceMotion,
                    )
                }
            )
            .mizukiGlass(cornerRadius = cornerRadius, fill = bg)
            .hoverable(interaction)
            .then(
                Modifier.tvFocusableClick(
                    shape = focusShape,
                    focusRequester = if (tv) focusRequester else null,
                    focusProps = if (tv) focusProps else null,
                    scaleOnFocus = if (tv) 1.1f else 1f,
                    borderWidth = if (tv) TvTheme.focusBorder else 0.dp,
                    interactionSource = interaction,
                    onClick = onClick,
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = Color.White,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
        )
    }
}

/** Squircle HUD button (portrait utility row + landscape bottom-right dock). */
@Composable
private fun MizukiGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    buttonSize: Dp = 44.dp,
    iconSize: Dp = 17.dp,
    active: Boolean = false,
    enabled: Boolean = true,
    tint: Color? = null,
) {
    HudGlassButton(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        size = buttonSize,
        iconSize = iconSize,
        active = active,
        enabled = enabled,
        tint = tint,
    )
}

@Composable
private fun OutlinedPlayerChip(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    tv: Boolean = false,
    thumbnailUrl: String? = null,
    focusRequester: FocusRequester? = null,
    focusProps: (FocusProperties.() -> Unit)? = null,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> Color.White.copy(alpha = 0.04f)
            hovered && !tv -> Color.White.copy(alpha = 0.16f)
            else -> Color.White.copy(alpha = 0.09f)
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "chip_bg",
    )
    val pill = MizukiSquircleShape(16.dp)

    Box(
        Modifier
            .then(
                if (tv) {
                    Modifier
                } else {
                    Modifier.mizukiPressFeedback(
                        inter,
                        pressedScale = 0.96f,
                        hoveredScale = 1.02f,
                        reduceMotion = reduceMotion,
                    )
                }
            )
            .mizukiGlass(cornerRadius = 16.dp, fill = bg)
            .hoverable(inter)
            .then(
                when {
                    !enabled -> Modifier
                    else -> Modifier.tvFocusableClick(
                        enabled = true,
                        shape = pill,
                        focusRequester = if (tv) focusRequester else null,
                        focusProps = if (tv) focusProps else null,
                        scaleOnFocus = if (tv) 1.06f else 1f,
                        borderWidth = if (tv) TvTheme.focusBorder else 0.dp,
                        interactionSource = inter,
                        onClick = onClick,
                    )
                }
            )
            .padding(
                horizontal = if (tv) 20.dp else 12.dp,
                vertical = if (tv) 10.dp else 6.dp,
            ),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!thumbnailUrl.isNullOrBlank()) {
                coil3.compose.AsyncImage(
                    model = thumbnailUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = 28.dp, height = 18.dp)
                        .squircleClip(cornerRadius = 4.dp),
                    contentScale = ContentScale.Crop,
                )
            } else if (!tv) {
                Icon(
                    when (label) {
                        "Episodes" -> Lucide.List
                        "Previous" -> Lucide.SkipBack
                        "Next Episode" -> Lucide.SkipForward
                        else -> Lucide.Play
                    },
                    contentDescription = null,
                    tint = Color.White.copy(alpha = if (enabled) 0.88f else 0.28f),
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                label,
                color = Color.White.copy(alpha = if (enabled) 0.95f else 0.35f),
                fontSize = if (tv) 15.sp else 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun DoubleTapSeekOverlay(
    side: String?,
    amount: Int,
    counter: Int
) {
    if (side == null) return

    val isLeft = side == "left"
    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.95f) }

    // Icon sequence animation
    val arrow1Alpha = remember { Animatable(0f) }
    val arrow2Alpha = remember { Animatable(0f) }
    val arrow3Alpha = remember { Animatable(0f) }

    LaunchedEffect(counter) {
        // Reset and run animations
        launch {
            alpha.snapTo(0.4f)
            alpha.animateTo(0f, tween(600, easing = LinearOutSlowInEasing))
        }
        launch {
            scale.snapTo(0.95f)
            scale.animateTo(1.05f, tween(600, easing = LinearOutSlowInEasing))
        }

        // Sequenced arrows like YT
        val arrowTween = 150
        launch {
            arrow1Alpha.snapTo(0f)
            arrow1Alpha.animateTo(1f, tween(arrowTween))
            arrow1Alpha.animateTo(0.2f, tween(arrowTween))
        }
        launch {
            delay(100)
            arrow2Alpha.snapTo(0f)
            arrow2Alpha.animateTo(1f, tween(arrowTween))
            arrow2Alpha.animateTo(0.2f, tween(arrowTween))
        }
        launch {
            delay(200)
            arrow3Alpha.snapTo(0f)
            arrow3Alpha.animateTo(1f, tween(arrowTween))
            arrow3Alpha.animateTo(0.2f, tween(arrowTween))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                val w = size.width
                val h = size.height
                val rippleWidth = w * 0.45f
                if (isLeft) {
                    drawArc(
                        color = Color.White.copy(alpha = alpha.value),
                        startAngle = 90f,
                        sweepAngle = 180f,
                        useCenter = true,
                        size = Size(rippleWidth * 2, h * 1.5f),
                        topLeft = Offset(-rippleWidth, -h * 0.25f)
                    )
                } else {
                    drawArc(
                        color = Color.White.copy(alpha = alpha.value),
                        startAngle = 270f,
                        sweepAngle = 180f,
                        useCenter = true,
                        size = Size(rippleWidth * 2, h * 1.5f),
                        topLeft = Offset(w - rippleWidth, -h * 0.25f)
                    )
                }
            },
        contentAlignment = if (isLeft) Alignment.CenterStart else Alignment.CenterEnd
    ) {
        Column(
            modifier = Modifier
                .width(120.dp)
                .graphicsLayer {
                    this.alpha = (alpha.value * 2.5f).coerceIn(0f, 1f)
                    this.scaleX = scale.value
                    this.scaleY = scale.value
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.Center) {
                val icon = if (isLeft) Lucide.Rewind else Lucide.FastForward
                Icon(icon, null, tint = Color.White.copy(alpha = arrow1Alpha.value), modifier = Modifier.size(24.dp))
                Icon(icon, null, tint = Color.White.copy(alpha = arrow2Alpha.value), modifier = Modifier.size(24.dp))
                Icon(icon, null, tint = Color.White.copy(alpha = arrow3Alpha.value), modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${if (isLeft) "-" else "+"}$amount s",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

private fun formatDuration(seconds: Double): String = com.r3ap3redit.anisurgex.utils.formatDuration(seconds)
