package com.r3ap3redit.anisurgex.screens.reels

import com.r3ap3redit.anisurgex.ui.MizukiSquircleShape
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Heart
import com.composables.icons.lucide.Link
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.MessageCircle
import com.composables.icons.lucide.RefreshCw
import com.composables.icons.lucide.X
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import com.r3ap3redit.anisurgex.data.models.ReelItem
import com.r3ap3redit.anisurgex.platform.isDesktopPlatform
import com.r3ap3redit.anisurgex.platform.isLowMemoryDevice
import com.r3ap3redit.anisurgex.player.VideoPlayerState
import com.r3ap3redit.anisurgex.player.rememberVideoPlayerState
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private val LikeRed = TsukiTokens.Like
private val Scrim = TsukiTokens.Void

/**
 * Full-bleed vertical feed on phones; a cinematic stage on wide screens.
 * Video mounts only on the settled page so a slow link is never split across three MP4s.
 * Neighbours stay as stills.
 */
@Composable
fun ReelsScreen(
    viewModel: ReelsViewModel,
    onExit: () -> Unit = {},
    /**
     * Height of nav chrome drawn over the reel (floating dock, desktop bar). Zero when the
     * host already ends the reel above a docked bar, so the overlay is never padded twice.
     */
    barInset: Dp = 0.dp,
    onShareInChat: (String) -> Unit = {},
    avatarUrl: String? = null,
) {
    val state by viewModel.uiState.collectAsState()
    val commentsState by viewModel.commentsState.collectAsState()
    val downloading by viewModel.downloading.collectAsState()
    val downloadMessage by viewModel.downloadMessage.collectAsState()

    LaunchedEffect(Unit) { viewModel.ensureLoaded() }
    var addOpen by remember { mutableStateOf(false) }
    var shareUrl by remember { mutableStateOf<String?>(null) }
    var immersive by remember { mutableStateOf(false) }
    var soundOn by remember { mutableStateOf(true) }
    var volume by remember { mutableFloatStateOf(1f) }

    shareUrl?.let { url ->
        Dialog(
            onDismissRequest = { shareUrl = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            TsukiShareMenu(
                onShareLink = {
                    shareUrl = null
                    com.r3ap3redit.anisurgex.platform.shareText(url, "Share Tsuki reel")
                },
                onShareChat = {
                    shareUrl = null
                    onShareInChat(url)
                },
                onDismiss = { shareUrl = null },
            )
        }
    }

    when {
        state.isLoading && state.items.isEmpty() -> BoxWithConstraints(Modifier.fillMaxSize()) {
            ReelLoadingSkeleton(cinematic = tsukiUsesCinematicStage(maxWidth.value), modifier = Modifier.fillMaxSize())
        }

        state.items.isEmpty() -> ReelsCentered {
            val reduceMotion = rememberMizukiReduceMotion()
            val retryInteraction = remember { MutableInteractionSource() }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .mizukiCardEntrance(index = 0, key = "reelsEmpty", reduceMotion = reduceMotion)
                    .squircleBackground(color = AppColors.surface, cornerRadius = 26.dp)
                    .squircleClip(cornerRadius = 26.dp)
                    .padding(horizontal = 32.dp, vertical = 28.dp),
            ) {
                Text(
                    if (state.error != null) "Couldn't load Tsuki" else "Nothing in Tsuki yet",
                    color = AppColors.text,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    state.error ?: "New clips show up here.",
                    color = AppColors.textMuted,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier
                        .height(44.dp)
                        .mizukiPressFeedback(retryInteraction, reduceMotion = reduceMotion)
                        .squircleClip(cornerRadius = 999.dp)
                        .background(AppColors.accent)
                        .hoverable(retryInteraction)
                        .tvFocusableClick(
                            shape = MizukiSquircleShape(999.dp),
                            interactionSource = retryInteraction,
                            onClick = { viewModel.reload() },
                        )
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Lucide.RefreshCw, null, tint = AppColors.onAccent, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Try again", color = AppColors.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        else -> {
            val pagerState = rememberPagerState(pageCount = { state.items.size })
            val lifecycle = LocalLifecycleOwner.current.lifecycle
            val scope = rememberCoroutineScope()
            val focusRequester = remember { FocusRequester() }
            var activePlayer by remember { mutableStateOf<VideoPlayerState?>(null) }

            DisposableEffect(lifecycle) {
                val obs = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) viewModel.pullLatest(pagerState.currentPage)
                }
                lifecycle.addObserver(obs)
                onDispose { lifecycle.removeObserver(obs) }
            }
            LaunchedEffect(pagerState) {
                while (true) {
                    delay(20_000)
                    viewModel.pullLatest(pagerState.currentPage)
                }
            }
            LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }

            val lowMemory = remember { isLowMemoryDevice() }
            val dragAway = abs(pagerState.currentPageOffsetFraction)
            val chromeAlpha by animateFloatAsState(
                targetValue = (1f - dragAway * 3.2f).coerceIn(0f, 1f),
                animationSpec = tween(90),
                label = "reelChrome",
            )

            val imageContext = LocalPlatformContext.current
            val settled = pagerState.settledPage
            DisposableEffect(settled, state.items.size) {
                val loader = SingletonImageLoader.get(imageContext)
                val requests = state.items
                    .drop(settled + 1)
                    .take(ReelPlaybackTuning.posterPrefetchCount(lowMemory))
                    .filter { it.thumbUrl.isNotBlank() }
                    .map { loader.enqueue(ImageRequest.Builder(imageContext).data(it.thumbUrl).build()) }
                onDispose { requests.forEach { it.dispose() } }
            }

            LaunchedEffect(pagerState, state.items.size) {
                snapshotFlow { pagerState.settledPage }
                    .distinctUntilChanged()
                    .collect { page -> viewModel.loadMoreIfNeeded(page) }
            }

            BoxWithConstraints(
                Modifier
                    .fillMaxSize()
                    .background(Scrim)
                    .focusRequester(focusRequester)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        when (event.key) {
                            Key.Spacebar -> {
                                activePlayer?.let { it.pauseRequested = !it.pauseRequested }
                                true
                            }
                            Key.DirectionDown, Key.PageDown -> {
                                val next = (pagerState.currentPage + 1).coerceAtMost(state.items.lastIndex)
                                scope.launch { pagerState.animateScrollToPage(next) }
                                true
                            }
                            Key.DirectionUp, Key.PageUp -> {
                                val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                                scope.launch { pagerState.animateScrollToPage(prev) }
                                true
                            }
                            Key.DirectionRight -> {
                                activePlayer?.let { player ->
                                    val dur = player.duration.takeIf { it > 0.2 } ?: return@let
                                    player.seekTarget = (player.position + 5.0).coerceAtMost(dur)
                                }
                                true
                            }
                            Key.DirectionLeft -> {
                                activePlayer?.let { player ->
                                    player.seekTarget = (player.position - 5.0).coerceAtLeast(0.0)
                                }
                                true
                            }
                            Key.M -> {
                                soundOn = !soundOn
                                true
                            }
                            Key.F -> {
                                immersive = !immersive
                                true
                            }
                            Key.Escape -> {
                                when {
                                    addOpen -> addOpen = false
                                    commentsState != null -> viewModel.dismissComments()
                                    immersive -> immersive = false
                                    else -> onExit()
                                }
                                true
                            }
                            else -> false
                        }
                    },
            ) {
                VerticalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    beyondViewportPageCount = 1,
                    key = { state.items.getOrNull(it)?.shortcode ?: it },
                ) { page ->
                    val item = state.items.getOrNull(page) ?: return@VerticalPager
                    val isActive = page == pagerState.settledPage
                    val upcoming = remember(page, state.items.size, lowMemory) {
                        ReelPlaybackTuning.upcomingTargets(state.items, page, lowMemory)
                    }
                    ReelPage(
                        item = item,
                        isActive = isActive,
                        upcoming = upcoming,
                        soundOn = soundOn,
                        volume = volume,
                        barInset = barInset,
                        chromeAlpha = if (isActive) chromeAlpha else 0.35f,
                        immersive = immersive && isActive,
                        onLike = { viewModel.toggleLike(item) },
                        onDislike = { viewModel.toggleDislike(item) },
                        onComments = { viewModel.openComments(item) },
                        onDownload = { viewModel.downloadReel(item) },
                        onShare = { shareUrl = com.r3ap3redit.anisurgex.navigation.tsukiShareUrl(item.shortcode) },
                        downloading = item.shortcode in downloading,
                        onToggleSound = { soundOn = !soundOn },
                        onVolume = { next ->
                            volume = next
                            soundOn = next > 0.02f
                        },
                        onToggleImmersive = { immersive = !immersive },
                        onPlayer = { if (isActive) activePlayer = it },
                        onWatched = { watchMs, durationMs ->
                            viewModel.recordView(item.shortcode, watchMs, durationMs)
                        },
                    )
                }

                if (!immersive) {
                    val isShared = viewModel.sharedShortcode != null
                    TsukiCornerHeader(
                        showUpload = !isShared,
                        avatarUrl = avatarUrl,
                        chromeAlpha = chromeAlpha,
                        compact = !tsukiUsesCinematicStage(maxWidth.value),
                        leadingInset = if (isShared) 54.dp else 0.dp,
                        badgeLabel = if (isShared) "SHARED" else null,
                        onUpload = { addOpen = true },
                        modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth(),
                    )
                }

                downloadMessage?.let { message ->
                    Text(
                        message,
                        color = AppColors.text,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = barInset + 64.dp)
                            .squircleClip(cornerRadius = 999.dp)
                            .background(AppColors.surface.copy(alpha = 0.94f))
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                    )
                }

                if (addOpen) {
                    val uploads by viewModel.uploads.collectAsState()
                    AddReelPage(
                        uploads = uploads,
                        onSubmit = { viewModel.submitUpload(it) },
                        onDismiss = { addOpen = false },
                        bottomInset = barInset,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                commentsState?.let { comments ->
                    ReelCommentsSheet(
                        state = comments,
                        onDismiss = { viewModel.dismissComments() },
                        onLoadMore = { viewModel.loadMoreComments() },
                        onSubmit = { viewModel.submitComment(it) },
                        onLoadStickers = { viewModel.loadCommentStickers() },
                        onUploadImage = { viewModel.uploadCommentImage(it) },
                        onDelete = { viewModel.deleteComment(it) },
                        onLike = { viewModel.toggleCommentLike(it) },
                    )
                }
            }
        }
    }
}

@Composable
fun SharedReelScreen(
    viewModel: ReelsViewModel,
    onBack: () -> Unit,
    onShareInChat: (String) -> Unit,
    avatarUrl: String? = null,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val backInteraction = remember { MutableInteractionSource() }
    Box(Modifier.fillMaxSize().background(Scrim)) {
        ReelsScreen(
            viewModel = viewModel,
            onExit = onBack,
            onShareInChat = onShareInChat,
            avatarUrl = avatarUrl,
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 14.dp, top = 10.dp)
                .size(40.dp)
                .mizukiPressFeedback(backInteraction, reduceMotion = reduceMotion)
                .clip(CircleShape)
                .background(TsukiTokens.ControlScrim)
                .hoverable(backInteraction)
                .tvFocusableClick(
                    shape = CircleShape,
                    interactionSource = backInteraction,
                    onClick = onBack,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Lucide.ArrowLeft, "Back", tint = Color.White, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun ReelPage(
    item: ReelItem,
    isActive: Boolean,
    upcoming: List<ReelPrefetchTarget>,
    soundOn: Boolean,
    volume: Float,
    barInset: Dp,
    chromeAlpha: Float,
    immersive: Boolean,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onComments: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit,
    downloading: Boolean,
    onToggleSound: () -> Unit,
    onVolume: (Float) -> Unit,
    onToggleImmersive: () -> Unit,
    onPlayer: (VideoPlayerState?) -> Unit,
    onWatched: (Long, Long) -> Unit,
) {
    var heartBurst by remember(item.shortcode) { mutableStateOf<Offset?>(null) }
    var captionOpen by remember(item.shortcode) { mutableStateOf(false) }
    val playerHolder = remember { mutableStateOf<VideoPlayerState?>(null) }
    val density = LocalDensity.current
    val stageHover = remember { MutableInteractionSource() }
    val stageHovered by stageHover.collectIsHoveredAsState()
    val pausedNow = playerHolder.value?.pauseRequested == true

    BoxWithConstraints(Modifier.fillMaxSize().background(Scrim)) {
        val cinematic = tsukiUsesCinematicStage(maxWidth.value)
        val controlsVisible = pausedNow || stageHovered || !isActive || !cinematic
        AmbientVideoBackground(thumbUrl = item.thumbUrl, modifier = Modifier.fillMaxSize())

        val player = playerHolder.value
        val aspect = reelStageAspect(
            width = item.width,
            height = item.height,
            decodedWidth = player?.videoWidth ?: 0,
            decodedHeight = player?.videoHeight ?: 0,
        )
        val reaction by rememberUpdatedState(item.userReaction)
        val likeAction by rememberUpdatedState(onLike)
        val immersiveAction by rememberUpdatedState(onToggleImmersive)
        LaunchedEffect(player?.surfaceDoubleTap) {
            val p = player ?: return@LaunchedEffect
            if (p.surfaceDoubleTap == 0) return@LaunchedEffect
            if (isDesktopPlatform) {
                immersiveAction()
            } else {
                heartBurst = Offset(p.surfaceDoubleTapX, p.surfaceDoubleTapY)
                if (reaction != "like") likeAction()
            }
        }
        LaunchedEffect(player, isActive) {
            onPlayer(if (isActive) player else null)
        }

        val stage = if (cinematic) {
            tsukiCinematicStage(
                viewportWidth = maxWidth.value,
                viewportHeight = maxHeight.value,
                videoAspect = aspect,
                bottomInset = barInset.value,
                immersive = immersive,
            )
        } else {
            TsukiStageSize(maxWidth.value, maxHeight.value)
        }
        val stageW = with(density) { stage.width.dp }
        val stageH = with(density) { stage.height.dp }

        val stageContent: @Composable () -> Unit = {
            CinematicVideoPlayer(
                item = item,
                isActive = isActive,
                upcoming = upcoming,
                soundOn = soundOn,
                volume = volume,
                cinematic = cinematic,
                barInset = barInset,
                captionOpen = captionOpen,
                chromeAlpha = chromeAlpha,
                controlsVisible = controlsVisible,
                heartBurst = heartBurst,
                playerHolder = playerHolder,
                onToggleCaption = { captionOpen = !captionOpen },
                onHeartDone = { heartBurst = null },
                onSeek = { frac ->
                    val p = playerHolder.value ?: return@CinematicVideoPlayer
                    val dur = when {
                        p.duration > 0.2 -> p.duration
                        item.duration > 0.2 -> item.duration
                        else -> return@CinematicVideoPlayer
                    }
                    p.seekTarget = dur * frac
                },
                onWatched = onWatched,
                onPlayer = { playerHolder.value = it },
                gestureModifier = Modifier.pointerInput(item.shortcode) {
                    coroutineScope {
                        var lastUpMs = 0L
                        var pendingPause: kotlinx.coroutines.Job? = null
                        awaitEachGesture {
                            val down = awaitFirstDown(
                                requireUnconsumed = false,
                                pass = PointerEventPass.Initial,
                            )
                            val origin = down.position
                            val pointerId = down.id
                            val mouse = down.type == PointerType.Mouse
                            var dragged = false
                            var up: Offset? = null
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                                val delta = change.position - origin
                                if (abs(delta.x) > viewConfiguration.touchSlop || abs(delta.y) > viewConfiguration.touchSlop) {
                                    dragged = true
                                }
                                if (change.changedToUp()) {
                                    up = change.position
                                    break
                                }
                                if (!event.changes.any { it.pressed }) break
                            }
                            if (dragged || up == null) {
                                pendingPause?.cancel()
                                pendingPause = null
                                return@awaitEachGesture
                            }
                            val now = System.currentTimeMillis()
                            if (now - lastUpMs < 280L) {
                                pendingPause?.cancel()
                                pendingPause = null
                                lastUpMs = 0L
                                if (mouse || isDesktopPlatform) {
                                    immersiveAction()
                                } else {
                                    heartBurst = up
                                    if (reaction != "like") likeAction()
                                }
                            } else {
                                lastUpMs = now
                                pendingPause?.cancel()
                                pendingPause = launch {
                                    delay(280)
                                    playerHolder.value?.let { it.pauseRequested = !it.pauseRequested }
                                }
                            }
                        }
                    }
                },
            )
        }

        if (cinematic) {
            Row(
                Modifier
                    .align(Alignment.Center)
                    .padding(top = if (immersive) 6.dp else 36.dp, bottom = barInset),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    Modifier
                        .size(stageW, stageH)
                        .shadow(28.dp, MizukiSquircleShape(TsukiTokens.StageRadius), clip = false)
                        .squircleClip(cornerRadius = TsukiTokens.StageRadius)
                        .hoverable(stageHover),
                ) {
                    stageContent()
                }
                if (!immersive) {
                    Box(
                        Modifier
                            .height(stageH)
                            .padding(bottom = stageH * 0.12f),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        ReelActionRail(
                            liked = item.userReaction == "like",
                            disliked = item.userReaction == "dislike",
                            likeCount = item.likeCount,
                            commentCount = item.commentCount,
                            dislikeCount = item.dislikeCount,
                            downloading = downloading,
                            soundOn = soundOn,
                            volume = volume,
                            onLike = onLike,
                            onComments = onComments,
                            onDislike = onDislike,
                            onDownload = onDownload,
                            onShare = onShare,
                            onToggleSound = onToggleSound,
                            onVolume = onVolume,
                            modifier = Modifier.graphicsLayer { alpha = chromeAlpha },
                        )
                    }
                }
            }
        } else {
            Box(Modifier.fillMaxSize()) {
                stageContent()
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = barInset + 64.dp)
                        .graphicsLayer { alpha = chromeAlpha },
                ) {
                    ReelActionRail(
                        liked = item.userReaction == "like",
                        disliked = item.userReaction == "dislike",
                        likeCount = item.likeCount,
                        commentCount = item.commentCount,
                        dislikeCount = item.dislikeCount,
                        downloading = downloading,
                        soundOn = soundOn,
                        volume = volume,
                        onLike = onLike,
                        onComments = onComments,
                        onDislike = onDislike,
                        onDownload = onDownload,
                        onShare = onShare,
                        onToggleSound = onToggleSound,
                        onVolume = onVolume,
                    )
                }
            }
        }

        heartBurst?.let { at ->
            HeartBurst(at = at, onDone = { heartBurst = null })
        }
    }
}

@Composable
private fun CinematicVideoPlayer(
    item: ReelItem,
    isActive: Boolean,
    upcoming: List<ReelPrefetchTarget>,
    soundOn: Boolean,
    volume: Float,
    cinematic: Boolean,
    barInset: Dp,
    captionOpen: Boolean,
    chromeAlpha: Float,
    controlsVisible: Boolean,
    heartBurst: Offset?,
    playerHolder: androidx.compose.runtime.MutableState<VideoPlayerState?>,
    onToggleCaption: () -> Unit,
    onHeartDone: () -> Unit,
    onSeek: (Float) -> Unit,
    onWatched: (Long, Long) -> Unit,
    onPlayer: (VideoPlayerState) -> Unit,
    gestureModifier: Modifier,
) {
    Box(Modifier.fillMaxSize()) {
        if (item.thumbUrl.isNotBlank()) {
            AsyncImage(
                model = item.thumbUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (isActive) {
            ReelVideo(
                item = item,
                upcoming = upcoming,
                soundOn = soundOn,
                volume = volume,
                fillFrame = !cinematic,
                onWatched = onWatched,
                onPlayer = onPlayer,
            )
        }

        Box(
            Modifier
                .fillMaxSize()
                .padding(
                    end = if (cinematic) 0.dp else 72.dp,
                    bottom = if (cinematic) 72.dp else barInset + 108.dp,
                    top = if (cinematic) 12.dp else 64.dp,
                )
                .then(gestureModifier),
        )

        val player = playerHolder.value
        val paused = player?.pauseRequested == true && isActive
        val buffering = isActive && player?.isBuffering == true && player.hasLoadedMedia.not()
        if (buffering) {
            ReelBufferingPulse(Modifier.align(Alignment.Center))
        }
        GlassPlayButton(
            visible = paused,
            onClick = { playerHolder.value?.pauseRequested = false },
            modifier = Modifier.align(Alignment.Center),
        )

        val duration = when {
            player != null && player.duration > 0.2 -> player.duration
            item.duration > 0.2 -> item.duration
            else -> 0.0
        }
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(if (cinematic) 96.dp else 132.dp)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.72f),
                        0.5f to Color.Black.copy(alpha = 0.28f),
                        1f to Color.Transparent,
                    ),
                ),
        )
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(if (cinematic) 188.dp else 260.dp + barInset)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.38f to Color.Black.copy(alpha = 0.34f),
                        0.72f to Color.Black.copy(alpha = 0.72f),
                        1f to Color.Black.copy(alpha = 0.90f),
                    ),
                ),
        )
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .graphicsLayer { alpha = chromeAlpha }
                .padding(
                    start = 4.dp,
                    end = 4.dp,
                    top = 8.dp,
                    bottom = if (cinematic) 8.dp else barInset + 4.dp,
                ),
        ) {
            CreatorInfoOverlay(
                item = item,
                captionOpen = captionOpen,
                onToggleCaption = onToggleCaption,
                modifier = Modifier
                    .padding(end = if (cinematic) 8.dp else 70.dp, bottom = 0.dp)
                    .fillMaxWidth(),
            )
            PlaybackProgress(
                progress = reelProgress(player, item),
                durationSec = duration,
                visible = controlsVisible,
                alwaysVisible = !cinematic,
                onSeek = onSeek,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (cinematic) 12.dp else 14.dp),
            )
        }
    }
}

@Composable
private fun ReelVideo(
    item: ReelItem,
    upcoming: List<ReelPrefetchTarget>,
    soundOn: Boolean,
    volume: Float,
    fillFrame: Boolean,
    onWatched: (Long, Long) -> Unit,
    onPlayer: (VideoPlayerState) -> Unit,
) {
    val playerState = rememberVideoPlayerState(
        url = item.videoUrl,
        loop = true,
        muted = !soundOn,
        showControls = false,
        enableSubs = false,
        shortClip = true,
    )
    val currentOnWatched by rememberUpdatedState(onWatched)
    val durationMs = remember(item.duration) { (item.duration * 1000).toLong() }
    playerState.lockAspectFit = !fillFrame
    playerState.aspectRatio = if (fillFrame) "Zoom" else "Fit"
    DisposableEffect(playerState) { onDispose { playerState.lockAspectFit = false } }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, playerState) {
        var resumeOnStart = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    resumeOnStart = !playerState.pauseRequested
                    playerState.pauseRequested = true
                }
                Lifecycle.Event.ON_START -> {
                    if (resumeOnStart) playerState.pauseRequested = false
                }
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(playerState) { onPlayer(playerState) }
    LaunchedEffect(soundOn, volume) {
        playerState.isMuted = !soundOn
        playerState.volume = (volume * 100.0).coerceIn(0.0, 100.0)
    }

    LaunchedEffect(item.shortcode) {
        delay(1_000)
        currentOnWatched(1_000L, durationMs)
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        ReelVideoSurface(state = playerState, modifier = Modifier.fillMaxSize(), upcoming = upcoming)
        if (playerState.error != null) {
            Text("This clip can't play", color = Color.White.copy(alpha = 0.72f), fontSize = 13.sp)
        }
    }
}

@Composable
private fun HeartBurst(at: Offset, onDone: () -> Unit) {
    val reduceMotion = rememberMizukiReduceMotion()
    val scale = remember { Animatable(if (reduceMotion) 1f else 0.4f) }
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(at, reduceMotion) {
        alpha.snapTo(1f)
        if (!reduceMotion) {
            scale.animateTo(1.25f, spring(dampingRatio = 0.45f, stiffness = 380f))
        }
        alpha.animateTo(0f, MizukiOpenUiMotion.floatSpec(280, reduceMotion))
        onDone()
    }
    Icon(
        Lucide.Heart,
        contentDescription = null,
        tint = LikeRed,
        modifier = Modifier
            .offset { IntOffset((at.x - 42.dp.toPx()).roundToInt(), (at.y - 42.dp.toPx()).roundToInt()) }
            .size(84.dp)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                this.alpha = alpha.value
            },
    )
}

private fun reelProgress(player: VideoPlayerState?, item: ReelItem): Float {
    val dur = when {
        player != null && player.duration > 0.2 -> player.duration
        item.duration > 0.2 -> item.duration
        else -> return 0f
    }
    val pos = player?.position ?: 0.0
    return (pos / dur).toFloat().coerceIn(0f, 1f)
}

@Composable
private fun TsukiShareMenu(
    onShareLink: () -> Unit,
    onShareChat: () -> Unit,
    onDismiss: () -> Unit,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val closeInteraction = remember { MutableInteractionSource() }
    val linkInteraction = remember { MutableInteractionSource() }
    val linkHovered by linkInteraction.collectIsHoveredAsState()
    val linkBg by animateColorAsState(
        targetValue = if (linkHovered) AppColors.text.copy(alpha = 0.14f) else AppColors.surfaceVariant,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "tsukiShareLinkBg",
    )
    val chatInteraction = remember { MutableInteractionSource() }
    val chatHovered by chatInteraction.collectIsHoveredAsState()
    val chatBg by animateColorAsState(
        targetValue = if (chatHovered) AppColors.text.copy(alpha = 0.14f) else AppColors.surfaceVariant,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "tsukiShareChatBg",
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .padding(horizontal = 16.dp)
                .widthIn(max = 300.dp)
                .fillMaxWidth()
                .mizukiCardEntrance(index = 0, key = "tsukiShareMenu", reduceMotion = reduceMotion)
                .squircleBackground(color = AppColors.surface, cornerRadius = 24.dp)
                .squircleClip(cornerRadius = 24.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Share reel", color = AppColors.text, fontSize = 17.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp)
                Box(
                    Modifier
                        .size(44.dp)
                        .mizukiPressFeedback(closeInteraction, reduceMotion = reduceMotion)
                        .clip(CircleShape)
                        .background(AppColors.surfaceVariant)
                        .hoverable(closeInteraction)
                        .tvFocusableClick(
                            shape = CircleShape,
                            interactionSource = closeInteraction,
                            onClick = onDismiss,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Lucide.X, "Close", tint = AppColors.textMuted, modifier = Modifier.size(15.dp))
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .mizukiPressFeedback(linkInteraction, reduceMotion = reduceMotion)
                    .squircleBackground(color = linkBg, cornerRadius = 14.dp)
                    .squircleClip(cornerRadius = 14.dp)
                    .hoverable(linkInteraction)
                    .tvFocusableClick(
                        shape = MizukiSquircleShape(14.dp),
                        interactionSource = linkInteraction,
                        onClick = onShareLink,
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(AppColors.text.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Lucide.Link, null, tint = AppColors.text, modifier = Modifier.size(16.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text("Copy or share link", color = AppColors.text, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                    Text("Send via any app", color = AppColors.textMuted, fontSize = 11.5.sp)
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .mizukiPressFeedback(chatInteraction, reduceMotion = reduceMotion)
                    .squircleBackground(color = chatBg, cornerRadius = 14.dp)
                    .squircleClip(cornerRadius = 14.dp)
                    .hoverable(chatInteraction)
                    .tvFocusableClick(
                        shape = MizukiSquircleShape(14.dp),
                        interactionSource = chatInteraction,
                        onClick = onShareChat,
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(AppColors.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Lucide.MessageCircle, null, tint = AppColors.onAccent, modifier = Modifier.size(16.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text("Community Chat", color = AppColors.text, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                    Text("Post as a rich reel card", color = AppColors.textMuted, fontSize = 11.5.sp)
                }
            }
        }
    }
}

@Composable
private fun ReelsCentered(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(Scrim), contentAlignment = Alignment.Center) { content() }
}
