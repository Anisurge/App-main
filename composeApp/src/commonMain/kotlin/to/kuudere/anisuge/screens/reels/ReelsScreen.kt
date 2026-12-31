package com.r3ap3redit.anisurgex.screens.reels

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.r3ap3redit.anisurgex.data.models.ReelItem
import com.r3ap3redit.anisurgex.platform.isLowMemoryDevice
import com.r3ap3redit.anisurgex.player.rememberVideoPlayerState
import com.r3ap3redit.anisurgex.theme.AppColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.abs
import kotlin.math.roundToInt

private val LikeRed = Color(0xFFFF2D55)
private val Scrim = Color.Black

/**
 * Full-bleed vertical feed. Video mounts only on the settled page so a slow
 * link is never split across three MP4s. Neighbours stay as stills.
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
) {
    val state by viewModel.uiState.collectAsState()
    val commentsState by viewModel.commentsState.collectAsState()
    val downloading by viewModel.downloading.collectAsState()
    val downloadMessage by viewModel.downloadMessage.collectAsState()

    LaunchedEffect(Unit) { viewModel.ensureLoaded() }
    var addOpen by remember { mutableStateOf(false) }
    var shareUrl by remember { mutableStateOf<String?>(null) }

    shareUrl?.let { url ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { shareUrl = null },
            title = { Text("Share reel") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    shareUrl = null
                    com.r3ap3redit.anisurgex.platform.shareText(url, "Share Tsuki reel")
                }) { Text("Share link") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = {
                    shareUrl = null
                    onShareInChat(url)
                }) { Text("Community Chat") }
            },
        )
    }

    when {
        state.isLoading && state.items.isEmpty() -> ReelsCentered {
            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(28.dp))
        }

        state.items.isEmpty() -> ReelsCentered {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (state.error != null) "Couldn't load Tsuki" else "Nothing in Tsuki yet",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    state.error ?: "New clips show up here.",
                    color = Color.White.copy(alpha = 0.62f),
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White)
                        .clickable { viewModel.reload() }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Refresh, null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Try again", color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        else -> {
            val pagerState = rememberPagerState(pageCount = { state.items.size })
            val lifecycle = LocalLifecycleOwner.current.lifecycle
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
            var soundOn by remember { mutableStateOf(true) }
            val lowMemory = remember { isLowMemoryDevice() }
            val dragAway = abs(pagerState.currentPageOffsetFraction)
            val chromeAlpha by animateFloatAsState(
                targetValue = (1f - dragAway * 3.2f).coerceIn(0f, 1f),
                animationSpec = tween(90),
                label = "reelChrome",
            )

            // Posters for the next few reels go into Coil's bounded caches ahead of the swipe.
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

            Box(Modifier.fillMaxSize().background(Scrim)) {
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
                        barInset = barInset,
                        chromeAlpha = if (isActive) chromeAlpha else 0.35f,
                        onLike = { viewModel.toggleLike(item) },
                        onDislike = { viewModel.toggleDislike(item) },
                        onComments = { viewModel.openComments(item) },
                        onDownload = { viewModel.downloadReel(item) },
                        onShare = { shareUrl = com.r3ap3redit.anisurgex.navigation.tsukiShareUrl(item.shortcode) },
                        downloading = item.shortcode in downloading,
                        onToggleSound = { soundOn = !soundOn },
                        onWatched = { watchMs, durationMs ->
                            viewModel.recordView(item.shortcode, watchMs, durationMs)
                        },
                    )
                }

                Text(
                    "Tsuki",
                    color = Color.White.copy(alpha = chromeAlpha),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(start = if (viewModel.sharedShortcode == null) 16.dp else 52.dp, top = 10.dp)
                        .graphicsLayer { alpha = chromeAlpha },
                )

                if (viewModel.sharedShortcode == null) Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(end = 12.dp, top = 6.dp)
                        .size(36.dp)
                        .graphicsLayer { alpha = chromeAlpha }
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.38f))
                        .clickable { addOpen = true },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.FileUpload, "Upload a reel", tint = Color.White, modifier = Modifier.size(20.dp))
                }

                downloadMessage?.let { message ->
                    Text(
                        message,
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = barInset + 64.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.Black.copy(alpha = 0.72f))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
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
) {
    Box(Modifier.fillMaxSize().background(Scrim)) {
        ReelsScreen(viewModel = viewModel, onShareInChat = onShareInChat)
        androidx.compose.material3.IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopStart).statusBarsPadding(),
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
        }
    }
}

@Composable
private fun ReelPage(
    item: ReelItem,
    isActive: Boolean,
    upcoming: List<ReelPrefetchTarget>,
    soundOn: Boolean,
    barInset: Dp,
    chromeAlpha: Float,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onComments: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit,
    downloading: Boolean,
    onToggleSound: () -> Unit,
    onWatched: (Long, Long) -> Unit,
) {
    var heartBurst by remember(item.shortcode) { mutableStateOf<Offset?>(null) }
    var captionOpen by remember(item.shortcode) { mutableStateOf(false) }
    val playerHolder = remember { mutableStateOf<com.r3ap3redit.anisurgex.player.VideoPlayerState?>(null) }

    Box(Modifier.fillMaxSize().background(Scrim)) {
        if (item.thumbUrl.isNotBlank()) {
            AsyncImage(
                model = item.thumbUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        val player = playerHolder.value
        val reaction by rememberUpdatedState(item.userReaction)
        val likeAction by rememberUpdatedState(onLike)
        LaunchedEffect(player?.surfaceDoubleTap) {
            val p = player ?: return@LaunchedEffect
            if (p.surfaceDoubleTap == 0) return@LaunchedEffect
            heartBurst = Offset(p.surfaceDoubleTapX, p.surfaceDoubleTapY)
            if (reaction != "like") likeAction()
        }

        if (isActive) {
            ReelVideo(
                item = item,
                upcoming = upcoming,
                soundOn = soundOn,
                onWatched = onWatched,
                onPlayer = { playerHolder.value = it },
            )
        }

        // Gestures sit above the video and below the chrome so buttons still win hits.
        Box(
            Modifier
                .fillMaxSize()
                .padding(end = 72.dp, bottom = barInset + 88.dp, top = 72.dp)
                .pointerInput(item.shortcode) {
                    // Do not consume the pointer. detectTapGestures ate the drag, so the
                    // pager stopped scrolling until the process restarted.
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
                                heartBurst = up
                                if (reaction != "like") likeAction()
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

        heartBurst?.let { at ->
            HeartBurst(at = at, onDone = { heartBurst = null })
        }

        val paused = playerHolder.value?.pauseRequested == true && isActive
        if (paused) {
            Box(
                Modifier
                    .align(Alignment.Center)
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.38f))
                    .clickable { playerHolder.value?.pauseRequested = false },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.PlayArrow, "Play", tint = Color.White, modifier = Modifier.size(40.dp))
            }
        }

        ReelChrome(
            item = item,
            chromeAlpha = chromeAlpha,
            captionOpen = captionOpen,
            soundOn = soundOn,
            progress = reelProgress(playerHolder.value, item),
            barInset = barInset,
            onLike = onLike,
            onDislike = onDislike,
            onComments = onComments,
            onDownload = onDownload,
            onShare = onShare,
            downloading = downloading,
            onToggleCaption = { captionOpen = !captionOpen },
            onToggleSound = onToggleSound,
        )
    }
}

@Composable
private fun ReelVideo(
    item: ReelItem,
    upcoming: List<ReelPrefetchTarget>,
    soundOn: Boolean,
    onWatched: (Long, Long) -> Unit,
    onPlayer: (com.r3ap3redit.anisurgex.player.VideoPlayerState) -> Unit,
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
    // The shared desktop mpv renderer must fit, not crop, a reel (see ReelVideoSurface).
    playerState.lockAspectFit = true
    DisposableEffect(playerState) { onDispose { playerState.lockAspectFit = false } }

    // Backgrounding the app must stop the clip instead of leaving it playing behind
    // the launcher. Resume on return only when the viewer had not paused it by hand.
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
    LaunchedEffect(soundOn) { playerState.isMuted = !soundOn }

    LaunchedEffect(item.shortcode) {
        delay(1_000)
        currentOnWatched(1_000L, durationMs)
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        ReelVideoSurface(state = playerState, modifier = Modifier.fillMaxSize(), upcoming = upcoming)
        if (playerState.isBuffering && !playerState.hasLoadedMedia) {
            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(28.dp))
        }
        if (playerState.error != null) {
            Text("This clip can't play", color = Color.White.copy(alpha = 0.72f), fontSize = 13.sp)
        }
    }
}

@Composable
private fun ReelChrome(
    item: ReelItem,
    chromeAlpha: Float,
    captionOpen: Boolean,
    soundOn: Boolean,
    progress: Float,
    barInset: Dp,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onComments: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit,
    downloading: Boolean,
    onToggleCaption: () -> Unit,
    onToggleSound: () -> Unit,
) {
    Box(Modifier.fillMaxSize().graphicsLayer { alpha = chromeAlpha }) {
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(220.dp)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.45f to Scrim.copy(alpha = 0.28f),
                        1f to Scrim.copy(alpha = 0.72f),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 14.dp, end = 84.dp, bottom = barInset + 12.dp)
                .fillMaxWidth(),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "@${item.handle.ifBlank { "anisurge" }}",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                )
                val chip = item.anime ?: item.game
                if (!chip.isNullOrBlank()) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        chip,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            val caption = item.caption.ifBlank { item.title }.ifBlank { item.description }
            if (caption.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    caption,
                    color = Color.White.copy(alpha = 0.94f),
                    fontSize = 13.5.sp,
                    lineHeight = 18.sp,
                    maxLines = if (captionOpen) 8 else 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable(onClick = onToggleCaption),
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = barInset + 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            RailButton(
                icon = {
                    Icon(
                        if (item.userReaction == "like") Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        "Like",
                        tint = if (item.userReaction == "like") LikeRed else Color.White,
                        modifier = Modifier.size(30.dp),
                    )
                },
                label = compactCount(item.likeCount),
                pop = item.userReaction == "like",
                onClick = onLike,
            )
            RailButton(
                icon = {
                    Icon(
                        Icons.Outlined.ChatBubbleOutline,
                        "Comments",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp),
                    )
                },
                label = compactCount(item.commentCount),
                pop = false,
                onClick = onComments,
            )
            RailButton(
                icon = {
                    Icon(
                        Icons.Filled.ThumbDown,
                        "Not for me",
                        tint = if (item.userReaction == "dislike") AppColors.accent else Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(24.dp),
                    )
                },
                label = compactCount(item.dislikeCount),
                pop = false,
                onClick = onDislike,
            )
            RailButton(
                icon = {
                    if (downloading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(22.dp),
                        )
                    } else {
                        Icon(
                            Icons.Filled.Download,
                            "Download",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(26.dp),
                        )
                    }
                },
                label = "",
                pop = false,
                onClick = { if (!downloading) onDownload() },
            )
            RailButton(
                icon = { Icon(Icons.Filled.Share, "Share reel", tint = Color.White, modifier = Modifier.size(24.dp)) },
                label = "",
                pop = false,
                onClick = onShare,
            )
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.35f))
                    .clickable(onClick = onToggleSound),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (soundOn) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                    if (soundOn) "Mute" else "Unmute",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Box(
            Modifier
                .align(Alignment.BottomCenter)
                // Sits directly on top of the nav chrome; barInset already includes system insets.
                .padding(bottom = barInset)
                .fillMaxWidth()
                .height(2.dp)
                .background(Color.White.copy(alpha = 0.22f)),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                    .height(2.dp)
                    .background(Color.White),
            )
        }
    }
}

@Composable
private fun RailButton(
    icon: @Composable () -> Unit,
    label: String,
    pop: Boolean,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (pop) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "railPop",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick).graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
    ) {
        icon()
        if (label.isNotEmpty()) {
            Spacer(Modifier.height(3.dp))
            Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun HeartBurst(at: Offset, onDone: () -> Unit) {
    val scale = remember { Animatable(0.4f) }
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(at) {
        alpha.snapTo(1f)
        scale.animateTo(1.25f, spring(dampingRatio = 0.45f, stiffness = 380f))
        alpha.animateTo(0f, tween(280))
        onDone()
    }
    Icon(
        Icons.Filled.Favorite,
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

private fun reelProgress(
    player: com.r3ap3redit.anisurgex.player.VideoPlayerState?,
    item: ReelItem,
): Float {
    val dur = when {
        player != null && player.duration > 0.2 -> player.duration
        item.duration > 0.2 -> item.duration
        else -> return 0f
    }
    val pos = player?.position ?: 0.0
    return (pos / dur).toFloat().coerceIn(0f, 1f)
}

private fun compactCount(n: Int): String = when {
    n <= 0 -> ""
    n < 1_000 -> n.toString()
    n < 1_000_000 -> {
        val v = n / 1000.0
        if (v >= 10) "${v.roundToInt()}k" else "${((v * 10).roundToInt() / 10.0)}k".replace(".0k", "k")
    }
    else -> "${(n / 1_000_000.0).let { ((it * 10).roundToInt() / 10.0) }}m".replace(".0m", "m")
}

@Composable
private fun ReelsCentered(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(Scrim), contentAlignment = Alignment.Center) { content() }
}
