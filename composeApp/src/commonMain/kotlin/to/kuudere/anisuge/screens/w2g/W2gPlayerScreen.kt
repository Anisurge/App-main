package com.r3ap3redit.anisurgex.screens.w2g


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import com.r3ap3redit.anisurgex.screens.watch.MizukiPlayerTokens
import com.r3ap3redit.anisurgex.screens.watch.mizukiGlass
import com.r3ap3redit.anisurgex.screens.watch.MizukiSheetHeader
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import kotlin.math.abs
import com.r3ap3redit.anisurgex.data.models.AnimeItem
import com.r3ap3redit.anisurgex.data.models.ServerInfo
import com.r3ap3redit.anisurgex.data.models.Sticker
import com.r3ap3redit.anisurgex.ui.safeClearFocus
import com.r3ap3redit.anisurgex.data.models.W2gRoomDetail
import com.r3ap3redit.anisurgex.player.StreamProxy
import com.r3ap3redit.anisurgex.player.VideoPlayerSurface
import com.r3ap3redit.anisurgex.player.rememberVideoPlayerState
import com.r3ap3redit.anisurgex.data.models.W2gRoomMember
import com.r3ap3redit.anisurgex.player.PlayerControls
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.filled.Add
import com.r3ap3redit.anisurgex.screens.watch.shouldUseLocalStreamProxy
import com.r3ap3redit.anisurgex.utils.HlsPngTsStrip
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.ProfileAvatar
import com.r3ap3redit.anisurgex.platform.copyToClipboard
import com.r3ap3redit.anisurgex.ui.StickerInline
import com.r3ap3redit.anisurgex.ui.StickerPickerDialog
import com.r3ap3redit.anisurgex.platform.LockScreenOrientation
import com.r3ap3redit.anisurgex.platform.PlatformBackHandler
import com.r3ap3redit.anisurgex.platform.SyncFullscreen
import com.r3ap3redit.anisurgex.platform.isAndroidPlatform
import com.r3ap3redit.anisurgex.utils.currentTimeMillis
import kotlinx.coroutines.delay

private val W2gAmberGoldBrush = Brush.linearGradient(
    listOf(Color(0xFFF59E0B), Color(0xFFFBBF24))
)
private val W2gAmberGlowBorder = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.45f))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun W2gPlayerScreen(
    inviteCode: String,
    viewModel: W2gViewModel,
    userId: String?,
    onBack: () -> Unit,
    onExit: () -> Unit = {},
) {
    val state by viewModel.state.collectAsState()
    val scope = rememberCoroutineScope()
    var chatInput by remember { mutableStateOf("") }
    val chatListState = rememberLazyListState()
    var isFullscreen by remember { mutableStateOf(false) }
    var lastRemoteSeekAtMs by remember { mutableStateOf(0L) }
    var showHostLeaveDialog by remember { mutableStateOf(false) }
    var isLeavingRoom by remember { mutableStateOf(false) }
    var sideStickerPickerOpen by remember { mutableStateOf(false) }
    var copiedCodeInHeader by remember { mutableStateOf(false) }

    LaunchedEffect(copiedCodeInHeader) {
        if (copiedCodeInHeader) {
            delay(2000)
            copiedCodeInHeader = false
        }
    }

    val activeReactions = remember { mutableStateListOf<FloatingReactionItem>() }
    var nextReactionId by remember { mutableStateOf(0L) }

    fun spawnReaction(emoji: String) {
        val id = nextReactionId++
        val xFraction = 0.15f + (kotlin.random.Random.nextFloat() * 0.70f)
        activeReactions.add(FloatingReactionItem(id, emoji, xFraction))
    }

    // Trigger reaction particles when reaction emojis arrive in chat
    val lastMsg = state.chatMessages.lastOrNull()
    LaunchedEffect(lastMsg?.id) {
        val content = lastMsg?.body?.trim()
        if (content != null && content in listOf("🔥", "❤️", "😂", "🎉", "😱", "🍿", "✨", "👏", "👀")) {
            spawnReaction(content)
        }
    }

    val hasOtherMembers = state.members.any { it.userId != state.roomDetail?.hostUserId }

    fun leaveCurrentRoom(closeRoom: Boolean) {
        if (isLeavingRoom) return
        scope.launch {
            isLeavingRoom = true
            val left = viewModel.leaveRoom(inviteCode, closeRoom = closeRoom)
            isLeavingRoom = false
            if (left) {
                showHostLeaveDialog = false
                onBack()
            }
        }
    }

    fun requestLeaveRoom() {
        when {
            isFullscreen -> isFullscreen = false
            state.isHost -> showHostLeaveDialog = true
            else -> leaveCurrentRoom(closeRoom = false)
        }
    }

    LaunchedEffect(inviteCode, userId) {
        viewModel.enterRoom(inviteCode, userId)
    }

    LaunchedEffect(state.chatMessages.size) {
        if (state.chatMessages.isNotEmpty()) {
            chatListState.animateScrollToItem(state.chatMessages.size - 1)
        }
    }


    DisposableEffect(Unit) {
        onDispose {
            viewModel.disconnect()
        }
    }

    LockScreenOrientation(com.r3ap3redit.anisurgex.platform.isAndroidPlatform && isFullscreen)
    SyncFullscreen(isFullscreen)
    PlatformBackHandler {
        when {
            showHostLeaveDialog -> showHostLeaveDialog = false
            state.hostPicker.isOpen -> viewModel.dismissHostPicker()
            state.chatSheetOpen -> viewModel.setChatSheetOpen(false)
            isFullscreen -> isFullscreen = false
            else -> requestLeaveRoom()
        }
    }

    // Desktop: dock chat as a side rail when open — stays docked even in fullscreen,
    // matching the persistent two-column theater layout in mizuki-w2g-design.
    // Phone/tablet: modal sheet when open, also reachable while fullscreen.
    val isDesktop = com.r3ap3redit.anisurgex.platform.isDesktopPlatform
    val showSideChat = isDesktop && state.chatSheetOpen

    Scaffold(
        topBar = {
            if (!isFullscreen) {
                com.r3ap3redit.anisurgex.platform.DraggableWindowArea(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    TopAppBar(
                        title = {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        state.roomDetail?.roomName ?: "Surge2Gether",
                                        color = AppColors.text,
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.2).sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.widthIn(max = 220.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(if (copiedCodeInHeader) Color(0x2610B981) else Color(0x24F59E0B))
                                            .border(
                                                BorderStroke(
                                                    1.dp,
                                                    if (copiedCodeInHeader) Color(0xFF10B981).copy(alpha = 0.55f)
                                                    else Color(0xFFF59E0B).copy(alpha = 0.45f)
                                                ),
                                                RoundedCornerShape(999.dp)
                                            )
                                            .clickable {
                                                copyToClipboard(inviteCode)
                                                copiedCodeInHeader = true
                                            }
                                            .padding(horizontal = 9.dp, vertical = 3.5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            if (copiedCodeInHeader) Icons.Default.Check else Icons.Outlined.ContentCopy,
                                            contentDescription = if (copiedCodeInHeader) "Copied" else "Copy invite code",
                                            tint = if (copiedCodeInHeader) Color(0xFF34D399) else Color(0xFFFBBF24),
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            if (copiedCodeInHeader) "COPIED" else inviteCode.uppercase(),
                                            color = if (copiedCodeInHeader) Color(0xFF34D399) else Color(0xFFFBBF24),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.6.sp,
                                        )
                                    }
                                }
                                state.roomDetail?.animeTitle?.takeIf { it.isNotBlank() }?.let { anime ->
                                    val epText = state.roomDetail?.episodeNumber?.let { " • Ep $it" }.orEmpty()
                                    Text(
                                        "$anime$epText",
                                        color = AppColors.textDim,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { requestLeaveRoom() },
                                modifier = Modifier
                                    .padding(start = 8.dp)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MizukiPlayerTokens.Glass)
                                    .border(BorderStroke(1.dp, MizukiPlayerTokens.Border), CircleShape),
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    "Back to lobby",
                                    tint = AppColors.text,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        },
                        actions = {
                            Row(
                                modifier = Modifier.padding(end = if (isDesktop) 110.dp else 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                // Synced Live Status Pill
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (state.isConnected) Color(0x1F10B981) else Color(0x1FF59E0B))
                                        .border(
                                            BorderStroke(
                                                1.dp,
                                                if (state.isConnected) Color(0xFF10B981).copy(alpha = 0.40f)
                                                else Color(0xFFF59E0B).copy(alpha = 0.40f)
                                            ),
                                            RoundedCornerShape(999.dp)
                                        )
                                        .padding(horizontal = 9.dp, vertical = 4.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (state.isConnected) Color(0xFF10B981) else Color(0xFFF59E0B)),
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        if (state.isConnected) "SYNCED" else "CONNECTING",
                                        color = if (state.isConnected) Color(0xFF34D399) else Color(0xFFFBBF24),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.5.sp,
                                    )
                                }

                                // Active Room Members Pill
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(MizukiPlayerTokens.Glass)
                                        .border(BorderStroke(1.dp, MizukiPlayerTokens.Border), RoundedCornerShape(999.dp))
                                        .padding(horizontal = 9.dp, vertical = 4.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Outlined.Group, null, tint = AppColors.textDim, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${state.members.size}", color = AppColors.text, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }

                                // Live Chat Toggle Pill / Button
                                IconButton(
                                    onClick = { viewModel.setChatSheetOpen(!state.chatSheetOpen) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (state.chatSheetOpen) W2gAmberGoldBrush else SolidColor(MizukiPlayerTokens.Glass))
                                        .border(
                                            if (state.chatSheetOpen) BorderStroke(1.dp, Color(0xFFFBBF24).copy(alpha = 0.8f))
                                            else BorderStroke(1.dp, MizukiPlayerTokens.Border),
                                            CircleShape,
                                        ),
                                ) {
                                    Icon(
                                        Icons.Outlined.ChatBubbleOutline,
                                        contentDescription = "Room chat",
                                        tint = if (state.chatSheetOpen) Color.Black else AppColors.text,
                                        modifier = Modifier.size(17.dp),
                                    )
                                }

                                // Danger / Leave Room Button
                                IconButton(
                                    onClick = { requestLeaveRoom() },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x26EF4444))
                                        .border(BorderStroke(1.dp, Color(0x66EF4444)), CircleShape),
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ExitToApp,
                                        contentDescription = "Leave Room",
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = AppColors.text,
                        ),
                    )
                }
            }
        },
        containerColor = Color.Transparent,
    ) { padding ->

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.backgroundGradient)
                .padding(if (isFullscreen) PaddingValues(0.dp) else padding),
        ) {
            val sideChatWidth = when {
                maxWidth < 560.dp -> maxWidth * 0.46f
                maxWidth < 840.dp -> maxWidth * 0.38f
                else -> 360.dp
            }

            Row(Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f),
                ) {
                    // Player area — fills flexible space above host & member strips
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isFullscreen) Modifier.weight(1f)
                                else Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )
                            .background(Color.Black),
                        contentAlignment = Alignment.Center,
                    ) {
                        val animeId = state.roomDetail?.animeId
                        val playback = state.playbackSource
                        if (playback != null) {
                            val room = state.roomDetail
                            val playbackIdentity = listOf(
                                room?.animeId.orEmpty(),
                                room?.anilistId?.toString().orEmpty(),
                                room?.episodeNumber?.toString().orEmpty(),
                                room?.server.orEmpty(),
                                room?.language.orEmpty(),
                                playback.url,
                            ).joinToString("|")
                            key(playbackIdentity) {
                                val currentUrl = playback.url
                                val currentServer = room?.server.orEmpty()
                                val playbackUrl = remember(currentUrl, currentServer, playback.headers) {
                                    if (shouldUseLocalStreamProxy(currentUrl, currentServer, playback.headers)) {
                                        StreamProxy.proxyUrl(currentUrl, playback.headers)
                                    } else {
                                        currentUrl
                                    }
                                }
                                val isDesktop = com.r3ap3redit.anisurgex.platform.isDesktopPlatform
                                val videoState = rememberVideoPlayerState(
                                    url = playbackUrl,
                                    mediaKey = "${room?.animeId}:${room?.episodeNumber}:${currentUrl}",
                                    hwdec = if (isDesktop || HlsPngTsStrip.isAnikotoFamilyServer(currentServer) || HlsPngTsStrip.isNativeProviderServer(currentServer)) "no" else "auto",
                                    showControls = false,
                                    autoPlay = true,
                                    headers = playback.headers,
                                )
                                DisposableEffect(playbackUrl) {
                                    onDispose {
                                        if (shouldUseLocalStreamProxy(currentUrl, currentServer, playback.headers)) {
                                            StreamProxy.release(currentUrl)
                                        }
                                    }
                                }
                                val playerFocusRequester = remember { FocusRequester() }
                                LaunchedEffect(playbackIdentity) {
                                    playerFocusRequester.requestFocus()
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .focusRequester(playerFocusRequester)
                                        .focusable()
                                        .onPreviewKeyEvent { event ->
                                            if (event.type == KeyEventType.KeyDown) {
                                                when (event.key) {
                                                    Key.DirectionCenter, Key.Spacebar, Key.K -> {
                                                        if (state.isHost) {
                                                            videoState.pauseRequested = !videoState.isPaused
                                                        }
                                                        true
                                                    }
                                                    Key.DirectionLeft, Key.J -> {
                                                        if (state.isHost) {
                                                            val nPos = (videoState.position - 10).coerceAtLeast(0.0)
                                                            videoState.seekTarget = nPos
                                                        }
                                                        true
                                                    }
                                                    Key.DirectionRight, Key.L -> {
                                                        if (state.isHost) {
                                                            val nPos = (videoState.position + 10).coerceAtMost(videoState.duration)
                                                            videoState.seekTarget = nPos
                                                        }
                                                        true
                                                    }
                                                    Key.F -> {
                                                        isFullscreen = !isFullscreen
                                                        true
                                                    }
                                                    Key.M -> {
                                                        videoState.isMuted = !videoState.isMuted
                                                        true
                                                    }
                                                    Key.Escape -> {
                                                        if (isFullscreen) {
                                                            isFullscreen = false
                                                            true
                                                        } else false
                                                    }
                                                    else -> false
                                                }
                                            } else false
                                        },
                                ) {
                                    VideoPlayerSurface(
                                        state = videoState,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    videoState.error?.let { err ->
                                        Text(
                                            err,
                                            color = Color(0xFFFFB74D),
                                            fontSize = 12.sp,
                                            modifier = Modifier
                                                .align(Alignment.TopCenter)
                                                .padding(8.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color.Black.copy(alpha = 0.75f))
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }

                                    // Real PlayerControls overlay (identical UI/UX to WatchScreen)
                                    videoState.hasPrevEpisode = (state.roomDetail?.episodeNumber ?: 1) > 1
                                    videoState.hasNextEpisode = true

                                    PlayerControls(
                                        playerState = videoState,
                                        streamingData = playback.streamingData,
                                        title = if (isFullscreen) (state.roomDetail?.animeTitle ?: "") else "",
                                        metaLine = if (isFullscreen) "Episode ${state.roomDetail?.episodeNumber ?: 1}" else "",
                                        isFullscreen = isFullscreen,
                                        allowPlaybackControl = state.isHost,
                                        showFullscreenButton = true,
                                        showLibraryActions = false,
                                        compactControls = !isFullscreen && !isDesktop,
                                        keepChromeVisible = state.chatSheetOpen,
                                        onFullscreenToggle = { isFullscreen = !isFullscreen },
                                        onBack = { requestLeaveRoom() },
                                        onNextEpisode = { if (state.isHost) viewModel.stepEpisode(1) },
                                        onPrevEpisode = { if (state.isHost) viewModel.stepEpisode(-1) },
                                        onChatClick = {
                                            viewModel.setChatSheetOpen(!state.chatSheetOpen)
                                        },
                                        chatActive = state.chatSheetOpen,
                                        streamServerLabel = state.roomDetail?.server,
                                        onExit = onExit,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }

                                // Load external/soft subtitles from the streaming response
                                val currentPlayback = playback
                                LaunchedEffect(currentPlayback.subtitles, playbackIdentity) {
                                    if (currentPlayback.subtitles.isNotEmpty()) {
                                        val subs = currentPlayback.subtitles
                                        val hasDefault = subs.any { it.is_default == true }
                                        videoState.allSubUrls = subs.mapNotNull { sub ->
                                            sub.url?.let { url ->
                                                Triple(
                                                    url,
                                                    sub.title ?: sub.resolvedLang ?: "Subtitle",
                                                    sub.is_default == true || (!hasDefault && subs.first().url == url),
                                                )
                                            }
                                        }
                                    } else {
                                        videoState.allSubUrls = null
                                    }
                                }

                                // Host: sync play/pause, seek, and periodic drift correction
                                if (state.isHost) {
                                    LaunchedEffect(videoState.pauseRequested) {
                                        if (videoState.pauseRequested) {
                                            viewModel.pause(videoState.position)
                                        } else {
                                            viewModel.play(videoState.position)
                                        }
                                    }

                                    LaunchedEffect(videoState.seekTarget) {
                                        val target = videoState.seekTarget
                                        if (target != null) {
                                            val isPlaying = !videoState.isPaused && !videoState.pauseRequested
                                            viewModel.seek(target, playing = isPlaying)
                                        }
                                    }

                                    LaunchedEffect(playbackIdentity) {
                                        while (true) {
                                            delay(3_000)
                                            val isPlaying = !videoState.isPaused && !videoState.pauseRequested
                                            val syncPosition = if (isPlaying) {
                                                val ledPosition = videoState.position + 2.0
                                                if (videoState.duration > 0) ledPosition.coerceAtMost(videoState.duration) else ledPosition
                                            } else {
                                                videoState.position
                                            }
                                            viewModel.syncPosition(syncPosition, playing = isPlaying)
                                        }
                                    }
                                }

                                // Non-host remote sync with host
                                if (!state.isHost) {
                                    LaunchedEffect(state.playerState, playbackIdentity) {
                                        val ps = state.playerState
                                        if (ps.timestamp > 0) {
                                            val target = estimateW2gHostPosition(ps, videoState.duration)
                                            if (target > 0) {
                                                val diff = abs(videoState.position - target)
                                                val threshold = if (ps.playing) 1.25 else 0.75
                                                val now = currentTimeMillis()
                                                val cooldownElapsed = now - lastRemoteSeekAtMs >= 2_000
                                                val isLargeJump = diff > 12.0
                                                if (diff > threshold && (!ps.playing || cooldownElapsed || isLargeJump)) {
                                                    videoState.seekTarget = target
                                                    lastRemoteSeekAtMs = now
                                                }
                                            }
                                            if (ps.playing && (videoState.isPaused || videoState.pauseRequested)) {
                                                videoState.pauseRequested = false
                                            } else if (!ps.playing && (!videoState.isPaused || !videoState.pauseRequested)) {
                                                videoState.pauseRequested = true
                                            }
                                        } else if (videoState.isPaused) {
                                            videoState.pauseRequested = false
                                        }
                                    }
                                }
                            }
                        } else {
                            // No stream yet — lobby / loading / error (never pure black + false errors).
                            val hasAnime = !animeId.isNullOrBlank()
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 28.dp),
                                verticalArrangement = Arrangement.Center,
                            ) {
                                when {
                                    state.isLoadingPlayback -> {
                                        CircularProgressIndicator(color = AppColors.accent, strokeWidth = 2.dp)
                                        Spacer(Modifier.height(14.dp))
                                        Text(
                                            state.loadingMessage ?: "Loading stream…",
                                            color = AppColors.textMuted,
                                            fontSize = 13.sp,
                                        )
                                    }
                                    // Stream errors only make sense when an anime was chosen
                                    state.error != null && hasAnime -> {
                                        Text(
                                            state.error ?: "Playback error",
                                            color = Color(0xFFFFB74D),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        )
                                        Spacer(Modifier.height(14.dp))
                                        if (state.isHost) {
                                            Button(
                                                onClick = { viewModel.openHostPicker() },
                                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent),
                                                shape = RoundedCornerShape(999.dp),
                                            ) { Text("Pick another anime") }
                                            Spacer(Modifier.height(6.dp))
                                            TextButton(
                                                onClick = {
                                                    viewModel.changeEpisode(
                                                        animeId = animeId.orEmpty(),
                                                        episodeNumber = state.roomDetail?.episodeNumber ?: 1,
                                                        server = state.roomDetail?.server ?: "suzu",
                                                        language = state.roomDetail?.language,
                                                        quality = state.roomDetail?.quality,
                                                        animeTitle = state.roomDetail?.animeTitle,
                                                        animePoster = state.roomDetail?.animePoster,
                                                        anilistId = state.roomDetail?.anilistId,
                                                        malId = state.roomDetail?.malId,
                                                    )
                                                },
                                            ) { Text("Retry stream", color = AppColors.textMuted) }
                                        }
                                    }
                                    hasAnime -> {
                                        Text(
                                            "${state.roomDetail?.animeTitle ?: animeId} — Ep ${state.roomDetail?.episodeNumber ?: 1}",
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            listOfNotNull(
                                                state.roomDetail?.server,
                                                state.roomDetail?.language,
                                            ).joinToString(" · ").ifBlank { "Preparing stream…" },
                                            color = AppColors.textMuted,
                                            fontSize = 13.sp,
                                        )
                                    }
                                    state.isHost -> {
                                        // Empty room lobby — host must pick anime first
                                        Box(
                                            Modifier
                                                .size(72.dp)
                                                .clip(CircleShape)
                                                .background(Color(0x26F59E0B))
                                                .border(W2gAmberGlowBorder, CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                Icons.Default.PlayArrow,
                                                null,
                                                tint = Color(0xFFFBBF24),
                                                modifier = Modifier.size(36.dp),
                                            )
                                        }
                                        Spacer(Modifier.height(18.dp))
                                        Text(
                                            "You're the Host",
                                            color = Color.White,
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            "Pick an anime from the catalog to start streaming for everyone.",
                                            color = AppColors.textMuted,
                                            fontSize = 13.5.sp,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            modifier = Modifier.widthIn(max = 320.dp),
                                        )
                                        Spacer(Modifier.height(20.dp))
                                        Button(
                                            onClick = { viewModel.openHostPicker() },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                            shape = RoundedCornerShape(999.dp),
                                            contentPadding = PaddingValues(horizontal = 26.dp, vertical = 12.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(W2gAmberGoldBrush),
                                        ) {
                                            Icon(Icons.Default.PlayArrow, null, Modifier.size(18.dp), tint = Color.Black)
                                            Spacer(Modifier.width(8.dp))
                                            Text("Choose anime", fontWeight = FontWeight.ExtraBold, color = Color.Black)
                                        }
                                    }
                                    else -> {
                                        Text(
                                            "Waiting for host to pick an anime…",
                                            color = AppColors.textMuted,
                                            fontSize = 14.sp,
                                        )
                                    }
                                }
                                Spacer(Modifier.height(16.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (state.isConnected) Color(0xFF4CAF50) else Color(0xFFFFA500),
                                            ),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (state.isConnected) "Connected"
                                        else (state.loadingMessage ?: "Connecting…"),
                                        color = if (state.isConnected) Color(0xFF75D37A) else Color(0xFFFFA500),
                                        fontSize = 12.sp,
                                    )
                                }
                            }
                        }

                        // Floating reaction particles overlay matching mizuki-w2g-design
                        FloatingReactionOverlay(
                            reactions = activeReactions,
                            onReactionFinished = { id ->
                                activeReactions.removeAll { it.id == id }
                            },
                        )
                    }

                    // Host Control Strip or Guest Sync Bar beneath player
                    if (!isFullscreen) {
                        val detail = state.roomDetail
                        if (state.isHost) {
                            HostControlBar(
                                hasAnime = !detail?.animeId.isNullOrBlank(),
                                animeId = detail?.animeId.orEmpty(),
                                episodeNumber = detail?.episodeNumber ?: 1,
                                server = detail?.server ?: "anikage",
                                language = detail?.language,
                                quality = detail?.quality,
                                availableServers = state.availableServers,
                                onPickAnime = { viewModel.openHostPicker() },
                                onChangeEpisode = { animeId, ep, server, lang, quality ->
                                    viewModel.changeEpisode(animeId, ep, server, lang, quality)
                                },
                                onStepEpisode = { delta -> viewModel.stepEpisode(delta) },
                                onServerChange = { viewModel.changeServer(it) },
                                onLanguageChange = { viewModel.changeLanguage(it) },
                            )
                        } else {
                            GuestSyncBar(
                                hostUsername = detail?.hostUsername,
                                onRequestControl = {
                                    viewModel.sendMessage("🙋 requested host control")
                                    viewModel.setChatSheetOpen(true)
                                },
                            )
                        }

                        // In-Room Members Strip
                        W2gMembersStrip(
                            members = state.members,
                            hostUserId = detail?.hostUserId,
                            onInvite = { copyToClipboard(inviteCode) },
                        )
                    }
                }

                if (showSideChat) {
                    Box(
                        modifier = Modifier
                            .width(sideChatWidth)
                            .fillMaxHeight()
                            .padding(top = 12.dp, bottom = 12.dp, end = 12.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MizukiPlayerTokens.Glass)
                            .border(BorderStroke(1.dp, MizukiPlayerTokens.Border), RoundedCornerShape(20.dp)),
                    ) {
                        RoomChatPanel(
                            chatMessages = state.chatMessages,
                            chatListState = chatListState,
                            hostUserId = state.roomDetail?.hostUserId,
                            chatInput = chatInput,
                            onChatInputChange = { chatInput = it },
                            onSend = {
                                if (chatInput.isNotBlank()) {
                                    viewModel.sendMessage(chatInput.trim())
                                    chatInput = ""
                                }
                            },
                            onOpenStickers = {
                                sideStickerPickerOpen = true
                                viewModel.loadStickers()
                            },
                            onClose = { viewModel.setChatSheetOpen(false) },
                            onReaction = { spawnReaction(it) },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }

    if (showHostLeaveDialog) {
        HostLeaveRoomDialog(
            hasOtherMembers = hasOtherMembers,
            isLeaving = isLeavingRoom,
            onDismiss = { if (!isLeavingRoom) showHostLeaveDialog = false },
            onTransferHost = { leaveCurrentRoom(closeRoom = false) },
            onCloseRoom = { leaveCurrentRoom(closeRoom = true) },
        )
    }

    if (state.hostPicker.isOpen) {
        HostEpisodeSheet(
            picker = state.hostPicker,
            onDismiss = viewModel::dismissHostPicker,
            onQueryChange = viewModel::updateHostPickerQuery,
            onAnimeSelected = viewModel::selectHostAnime,
            onChangeAnime = viewModel::clearHostAnimeSelection,
            onEpisodeChange = viewModel::setHostEpisode,
            onLanguageSelected = viewModel::setHostLanguage,
            onServerSelected = viewModel::setHostServer,
            onStart = viewModel::applyHostPickerSelection,
        )
    }

    // Phone/tablet: modal sheet. Desktop uses side panel above.
    // Reachable even while fullscreen so chat is always closable and never gets stuck open.
    if (state.chatSheetOpen && !isDesktop) {
        ChatSheet(
            chatMessages = state.chatMessages,
            chatListState = chatListState,
            hostUserId = state.roomDetail?.hostUserId,
            stickers = state.stickers,
            isLoadingStickers = state.isLoadingStickers,
            stickerError = state.stickerError,
            stickerCoins = state.stickerCoins,
            isPremium = state.isPremium,
            purchasingStickerId = state.purchasingStickerId,
            onDismiss = { viewModel.setChatSheetOpen(false) },
            onLoadStickers = { viewModel.loadStickers() },
            onRefreshStickers = { viewModel.loadStickers(force = true) },
            onPurchaseSticker = viewModel::purchaseSticker,
            onSticker = { sticker, body -> viewModel.sendSticker(sticker, body) },
            onSend = { body ->
                if (body.isNotBlank()) {
                    viewModel.sendMessage(body.trim())
                }
            },
            onReaction = { spawnReaction(it) },
        )
    }

    if (sideStickerPickerOpen) {
        StickerPickerDialog(
            stickers = state.stickers,
            isLoading = state.isLoadingStickers,
            error = state.stickerError,
            coins = state.stickerCoins,
            isPremium = state.isPremium,
            purchasingStickerId = state.purchasingStickerId,
            onRefresh = { viewModel.loadStickers(force = true) },
            onDismiss = { sideStickerPickerOpen = false },
            onPurchase = viewModel::purchaseSticker,
            onSelect = { sticker ->
                sideStickerPickerOpen = false
                viewModel.sendSticker(sticker, chatInput)
                chatInput = ""
            },
        )
    }
}

@Composable
private fun HostLeaveRoomDialog(
    hasOtherMembers: Boolean,
    isLeaving: Boolean,
    onDismiss: () -> Unit,
    onTransferHost: () -> Unit,
    onCloseRoom: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MizukiPlayerTokens.Glass,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text("Leave Watch Party?", color = AppColors.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        },
        text = {
            Text(
                if (hasOtherMembers) {
                    "You are the host. Would you like to pass host privileges to another member or close the room for everyone?"
                } else {
                    "No other members are in this room. Leaving will close the watch party."
                },
                color = AppColors.textMuted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (hasOtherMembers) {
                    Button(
                        onClick = onTransferHost,
                        enabled = !isLeaving,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.12f),
                            contentColor = Color.White,
                        ),
                    ) {
                        Text("Pass Host", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Button(
                    onClick = onCloseRoom,
                    enabled = !isLeaving,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444), contentColor = Color.White),
                ) {
                    Text(
                        if (isLeaving) "Closing…" else "Close Room",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLeaving) {
                Text("Cancel", color = AppColors.textMuted, fontSize = 13.sp)
            }
        },
    )
}

@Composable
private fun NowPlayingCard(
    room: W2gRoomDetail?,
    isHost: Boolean,
    isLoadingPlayback: Boolean,
    error: String?,
    onPickAnime: () -> Unit,
    onChatClick: () -> Unit,
) {
    val hasAnime = !room?.animeId.isNullOrBlank()
    val title = room?.animeTitle?.takeIf { it.isNotBlank() }
    val meta = listOfNotNull(
        room?.episodeNumber?.takeIf { it > 0 }?.let { "Ep $it" },
        room?.language?.takeIf { it.isNotBlank() }?.uppercase(),
        room?.server?.takeIf { it.isNotBlank() },
        room?.quality?.takeIf { it.isNotBlank() },
    ).joinToString(" · ")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(MizukiPlayerTokens.Glass)
            .border(BorderStroke(1.dp, MizukiPlayerTokens.Border), RoundedCornerShape(18.dp))
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Now Playing",
                color = AppColors.text,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Button(
                onClick = onChatClick,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black,
                ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                modifier = Modifier.height(36.dp),
            ) {
                Icon(Icons.Outlined.ChatBubbleOutline, null, modifier = Modifier.size(15.dp), tint = Color.Black)
                Spacer(Modifier.width(6.dp))
                Text("Chat", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            W2gNowPlayingPoster(
                posterUrl = w2gPosterUrl(room?.animePoster),
                title = title,
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title ?: if (isHost) "Pick something to watch" else "Waiting for host",
                    color = AppColors.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                if (meta.isNotBlank()) {
                    Text(
                        meta,
                        color = AppColors.textMuted,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                }
                room?.hostUsername?.takeIf { it.isNotBlank() }?.let { host ->
                    Text(
                        "Host: $host",
                        color = AppColors.textDim,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(6.dp))
                }
                when {
                    error != null -> Text(
                        error,
                        color = AppColors.error,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    isLoadingPlayback -> Text("Loading stream…", color = AppColors.accent, fontSize = 12.sp)
                    hasAnime -> Text("Synced with the room", color = Color(0xFF34D399), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    isHost -> Button(
                        onClick = onPickAnime,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent, contentColor = AppColors.onAccent),
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp),
                    ) {
                        Icon(Icons.Default.PlayArrow, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pick anime", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }

                    else -> Text(
                        "The host has not selected an episode yet.",
                        color = AppColors.textMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun W2gNowPlayingPoster(
    posterUrl: String?,
    title: String?,
) {
    Box(
        modifier = Modifier
            .size(width = 96.dp, height = 126.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF161822))
            .border(BorderStroke(1.dp, MizukiPlayerTokens.Border), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (posterUrl != null) {
            AsyncImage(
                model = posterUrl,
                contentDescription = title ?: "Current anime poster",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                "pic",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 24.sp,
                fontWeight = FontWeight.Light,
            )
        }
    }
}

private fun w2gPosterUrl(raw: String?): String? {
    val clean = raw?.trim()?.takeIf { it.isNotBlank() } ?: return null
    return when {
        clean.startsWith("http://") || clean.startsWith("https://") -> clean
        clean.startsWith("/") -> "https://api.reanime.to$clean"
        else -> "https://api.reanime.to/img/poster/$clean"
    }
}

@Composable
private fun HostControlBar(
    hasAnime: Boolean,
    animeId: String,
    episodeNumber: Int,
    server: String,
    language: String?,
    quality: String?,
    availableServers: List<ServerInfo>,
    onPickAnime: () -> Unit,
    onChangeEpisode: (String, Int, String, String?, String?) -> Unit,
    onStepEpisode: ((Int) -> Unit)? = null,
    onServerChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
) {
    var serverMenuExpanded by remember { mutableStateOf(false) }
    var langMenuExpanded by remember { mutableStateOf(false) }
    val currentServerId = server.let { if (it.endsWith("-dub", ignoreCase = true)) it.dropLast(4) else it }
    val currentServerLabel = availableServers.firstOrNull {
        it.id.equals(currentServerId, true) || it.id.equals(server, true)
    }?.label?.let { lbl ->
        lbl.removeSuffix(" (Sub)").removeSuffix(" (Dub)").trim().ifBlank { lbl }
    } ?: currentServerId
    val baseServers = availableServers
        .filter { !it.id.endsWith("-dub", ignoreCase = true) }
        .map { srv ->
            val cl = srv.label.removeSuffix(" (Sub)").removeSuffix(" (Dub)").trim()
            srv.copy(
                label = cl.ifBlank { srv.label },
                id = if (srv.id.endsWith("-dub", true)) srv.id.dropLast(4) else srv.id,
            )
        }
        .distinctBy { it.id.lowercase() }

    // Host badge chip, reused by both the "no anime" and "playing" layouts.
    @Composable
    fun HostBadgeTag() {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0x26F59E0B))
                .border(BorderStroke(1.dp, Color(0x59F59E0B)), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Text("👑", fontSize = 11.sp)
            Spacer(Modifier.width(4.dp))
            Text(
                "ROOM HOST",
                color = Color(0xFFFBBF24),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.4.sp,
            )
        }
    }

    if (!hasAnime) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MizukiPlayerTokens.Glass)
                .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            HostBadgeTag()
            Text(
                "Pick a show to start streaming together",
                color = AppColors.textMuted,
                fontSize = 13.sp,
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = onPickAnime,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(999.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                modifier = Modifier
                    .height(34.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(W2gAmberGoldBrush),
            ) {
                Text("Choose anime", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
            }
        }
        return
    }

    // Two clusters — [badge + episode stepper] on the left, [audio/server chips + change anime]
    // grouped together on the right — inside a wrap-capable FlowRow so narrow widths drop to a
    // second line instead of clipping, matching mizuki-w2g-design's `.host-control-strip`.
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .background(MizukiPlayerTokens.Glass)
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Left cluster: host badge + episode stepper capsule.
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HostBadgeTag()

            // Episode Stepper Capsule (‹ Ep [N-1] | Ep [N] | Ep [N+1] ›)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)), RoundedCornerShape(16.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            ) {
                if (episodeNumber > 1) {
                    TextButton(
                        onClick = {
                            if (onStepEpisode != null) onStepEpisode(-1)
                            else onChangeEpisode(animeId, episodeNumber - 1, server, language, quality)
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp),
                    ) {
                        Text("‹ Ep ${episodeNumber - 1}", color = Color.White.copy(alpha = 0.85f), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        Modifier
                            .width(1.dp)
                            .height(14.dp)
                            .background(Color.White.copy(alpha = 0.12f))
                    )
                }
                Text(
                    "Ep $episodeNumber",
                    color = Color(0xFFFBBF24),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
                Box(
                    Modifier
                        .width(1.dp)
                        .height(14.dp)
                        .background(Color.White.copy(alpha = 0.12f))
                )
                TextButton(
                    onClick = {
                        if (onStepEpisode != null) onStepEpisode(1)
                        else onChangeEpisode(animeId, episodeNumber + 1, server, language, quality)
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp),
                ) {
                    Text("Ep ${episodeNumber + 1} ›", color = Color.White.copy(alpha = 0.85f), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Right cluster: audio + server dropdown chips grouped with Change Anime as one unit.
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Audio Dropdown
            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)), RoundedCornerShape(999.dp))
                        .clickable { langMenuExpanded = true }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text((language ?: "sub").uppercase(), color = AppColors.text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.KeyboardArrowDown, null, tint = AppColors.textMuted, modifier = Modifier.size(14.dp))
                }
                DropdownMenu(
                    expanded = langMenuExpanded,
                    onDismissRequest = { langMenuExpanded = false },
                    modifier = Modifier
                        .background(Color(0xF50E1017))
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)), RoundedCornerShape(14.dp)),
                ) {
                    listOf("sub", "dub").forEach { lang ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    lang.uppercase(),
                                    color = if (lang == (language ?: "sub")) Color(0xFFFBBF24) else AppColors.text,
                                    fontWeight = if (lang == (language ?: "sub")) FontWeight.ExtraBold else FontWeight.Normal,
                                )
                            },
                            onClick = {
                                langMenuExpanded = false
                                if (lang != (language ?: "sub")) onLanguageChange(lang)
                            },
                        )
                    }
                }
            }

            // Server Dropdown
            if (baseServers.isNotEmpty()) {
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)), RoundedCornerShape(999.dp))
                            .clickable { serverMenuExpanded = true }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            currentServerLabel,
                            color = AppColors.text,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 120.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.KeyboardArrowDown, null, tint = AppColors.textMuted, modifier = Modifier.size(14.dp))
                    }
                    DropdownMenu(
                        expanded = serverMenuExpanded,
                        onDismissRequest = { serverMenuExpanded = false },
                        modifier = Modifier
                            .background(Color(0xF50E1017))
                            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)), RoundedCornerShape(14.dp)),
                    ) {
                        baseServers.forEach { srv ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        srv.label,
                                        color = if (srv.id == currentServerId) Color(0xFFFBBF24) else AppColors.text,
                                        fontWeight = if (srv.id == currentServerId) FontWeight.ExtraBold else FontWeight.Normal,
                                    )
                                },
                                onClick = {
                                    serverMenuExpanded = false
                                    if (srv.id != currentServerId) onServerChange(srv.id)
                                },
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onPickAnime,
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0x2EF59E0B),
                    contentColor = Color(0xFFFBBF24),
                ),
                border = BorderStroke(1.dp, Color(0x73F59E0B)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(30.dp),
            ) {
                Icon(Icons.Default.Search, null, Modifier.size(13.dp), tint = Color(0xFFFBBF24))
                Spacer(Modifier.width(5.dp))
                Text("Change Anime", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun GuestSyncBar(
    hostUsername: String?,
    onRequestControl: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xB30B0D13))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF10B981)),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "Synchronized with ${hostUsername ?: "Host"}",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(
                onClick = onRequestControl,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier
                    .height(28.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)), RoundedCornerShape(999.dp)),
            ) {
                Text(
                    "Request Host Control",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0x2610B981))
                    .border(BorderStroke(1.dp, Color(0x4D10B981)), RoundedCornerShape(999.dp))
                    .padding(horizontal = 9.dp, vertical = 3.5.dp),
            ) {
                Text(
                    "SYNCED",
                    color = Color(0xFF34D399),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp,
                )
            }
        }
    }
}

@Composable
private fun W2gMembersStrip(
    members: List<W2gRoomMember>,
    hostUserId: String?,
    onInvite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var copiedInvite by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0x990A0B10))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            members.forEach { member ->
                val isHost = member.userId == hostUserId
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(
                            BorderStroke(
                                1.dp,
                                if (isHost) Color(0x80F59E0B) else Color.White.copy(alpha = 0.1f)
                            ),
                            RoundedCornerShape(18.dp)
                        )
                        .padding(start = 4.dp, end = 10.dp, top = 3.dp, bottom = 3.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .then(
                                if (isHost) Modifier.shadow(6.dp, CircleShape, spotColor = Color(0xFFF59E0B).copy(alpha = 0.9f))
                                else Modifier
                            )
                            .clip(CircleShape)
                            .border(
                                BorderStroke(
                                    1.5.dp,
                                    if (isHost) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.2f)
                                ),
                                CircleShape
                            )
                            .background(Color(0xFF22242D)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!member.avatarUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = member.avatarUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Text(
                                (member.username ?: "U").take(1).uppercase(),
                                color = if (isHost) Color(0xFFFBBF24) else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    if (isHost) {
                        Spacer(Modifier.width(4.dp))
                        Text("👑", fontSize = 10.sp)
                    }
                    Spacer(Modifier.width(5.dp))
                    Text(
                        member.username ?: "User",
                        color = if (isHost) Color(0xFFFBBF24) else Color.White,
                        fontSize = 12.sp,
                        fontWeight = if (isHost) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }
        }

        Spacer(Modifier.width(10.dp))

        // Invite Button with copy feedback
        Button(
            onClick = {
                onInvite()
                copiedInvite = true
                scope.launch {
                    delay(2000)
                    copiedInvite = false
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (copiedInvite) Color(0x2610B981) else Color.White.copy(alpha = 0.08f),
                contentColor = if (copiedInvite) Color(0xFF34D399) else Color.White,
            ),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                1.dp,
                if (copiedInvite) Color(0xFF10B981).copy(alpha = 0.45f)
                else Color.White.copy(alpha = 0.14f)
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.height(32.dp),
        ) {
            Icon(
                if (copiedInvite) Icons.Default.Check else Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(13.dp),
                tint = if (copiedInvite) Color(0xFF34D399) else Color.White,
            )
            Spacer(Modifier.width(4.dp))
            Text(
                if (copiedInvite) "Copied!" else "Invite",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun RoomControls(
    animeId: String,
    episodeNumber: Int,
    server: String,
    language: String?,
    quality: String?,
    availableServers: List<ServerInfo> = emptyList(),
    onChangeAnime: () -> Unit,
    onChangeEpisode: (String, Int, String, String?, String?) -> Unit,
    onServerChange: (String) -> Unit = {},
    onLanguageChange: (String) -> Unit = {},
) {
    var serverMenuExpanded by remember { mutableStateOf(false) }
    var langMenuExpanded by remember { mutableStateOf(false) }
    val currentServerId = server.let { if (it.endsWith("-dub", ignoreCase = true)) it.dropLast(4) else it }
    val currentServerLabel = availableServers.firstOrNull {
        it.id.equals(currentServerId, true) || it.id.equals(server, true)
    }?.label?.let { lbl ->
        lbl.removeSuffix(" (Sub)").removeSuffix(" (Dub)").trim().ifBlank { lbl }
    } ?: currentServerId

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, AppColors.border, RoundedCornerShape(14.dp))
            .padding(12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Host controls", color = AppColors.accent, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            TextButton(onClick = onChangeAnime, contentPadding = PaddingValues(horizontal = 8.dp)) {
                Text("Change anime", color = AppColors.accent, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(8.dp))

        // Audio + Server side-by-side in one line to save space
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Audio (sub/dub) - small compact dropdown on the left
            val currentLangLabel = (language ?: "sub").uppercase()
            val audioWeight = if (availableServers.isNotEmpty()) 0.38f else 1f
            Box(modifier = Modifier.weight(audioWeight)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable { langMenuExpanded = true }
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Audio: $currentLangLabel",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        Icons.Default.KeyboardArrowDown,
                        contentDescription = "Change audio",
                        tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(13.dp),
                    )
                }
                DropdownMenu(
                    expanded = langMenuExpanded,
                    onDismissRequest = { langMenuExpanded = false },
                ) {
                    Text(
                        "Audio",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                    listOf("sub", "dub").forEach { lang ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    lang.uppercase(),
                                    color = if (lang == (language ?: "sub")) AppColors.accent else Color.White,
                                    fontWeight = if (lang == (language
                                            ?: "sub")
                                    ) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp,
                                )
                            },
                            onClick = {
                                langMenuExpanded = false
                                if (lang != (language ?: "sub")) {
                                    onLanguageChange(lang)
                                }
                            }
                        )
                    }
                }
            }

            // Server dropdown - takes remaining space (only base names; audio chosen separately)
            val baseServers = availableServers
                .filter { !it.id.endsWith("-dub", ignoreCase = true) }
                .map { srv ->
                    val cl = srv.label.removeSuffix(" (Sub)").removeSuffix(" (Dub)").trim()
                    srv.copy(
                        label = cl.ifBlank { srv.label },
                        id = if (srv.id.endsWith("-dub", true)) srv.id.dropLast(4) else srv.id
                    )
                }
                .distinctBy { it.id.lowercase() }
            if (baseServers.isNotEmpty()) {
                Box(modifier = Modifier.weight(0.62f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable { serverMenuExpanded = true }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Server: $currentServerLabel",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Icon(
                            Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    DropdownMenu(
                        expanded = serverMenuExpanded,
                        onDismissRequest = { serverMenuExpanded = false },
                    ) {
                        baseServers.forEach { srv ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        srv.label,
                                        color = if (srv.id == currentServerId) AppColors.accent else Color.White,
                                        fontWeight = if (srv.id == currentServerId) FontWeight.Bold else FontWeight.Normal,
                                    )
                                },
                                onClick = {
                                    serverMenuExpanded = false
                                    if (srv.id != currentServerId) onServerChange(srv.id)
                                }
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onChangeAnime,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.weight(1f).height(40.dp),
                contentPadding = PaddingValues(horizontal = 6.dp),
            ) {
                Text("Change", fontSize = 11.sp, color = Color.White, maxLines = 1)
            }
            Button(
                onClick = { onChangeEpisode(animeId, episodeNumber + 1, server, language, quality) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.weight(1f).height(40.dp),
                contentPadding = PaddingValues(horizontal = 6.dp),
            ) {
                Text("Next", fontSize = 11.sp, color = Color.White, maxLines = 1)
            }
            Button(
                onClick = { onChangeEpisode(animeId, (episodeNumber - 1).coerceAtLeast(1), server, language, quality) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.weight(1f).height(40.dp),
                contentPadding = PaddingValues(horizontal = 6.dp),
            ) {
                Text("Prev", fontSize = 11.sp, color = Color.White, maxLines = 1)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HostEpisodeSheet(
    picker: W2gHostPickerState,
    onDismiss: () -> Unit,
    onQueryChange: (String) -> Unit,
    onAnimeSelected: (AnimeItem) -> Unit,
    onChangeAnime: () -> Unit,
    onEpisodeChange: (String) -> Unit,
    onLanguageSelected: (String) -> Unit,
    onServerSelected: (String) -> Unit,
    onStart: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusManager = LocalFocusManager.current
    var isSearchFocused by remember { mutableStateOf(false) }
    var isEpisodeFocused by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = {
            focusManager.safeClearFocus(force = true)
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = MizukiPlayerTokens.Glass,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                Modifier
                    .padding(vertical = 12.dp)
                    .width(44.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.22f)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(AppColors.accent),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Choose Anime to Stream",
                    color = AppColors.text,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                )
            }
            Spacer(Modifier.height(14.dp))

            // Liquid frosted anime search field
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MizukiPlayerTokens.Glass)
                    .border(
                        if (isSearchFocused) BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    AppColors.accent.copy(alpha = 0.7f),
                                    AppColors.accent.copy(alpha = 0.25f),
                                )
                            )
                        ) else BorderStroke(1.dp, MizukiPlayerTokens.Border),
                        RoundedCornerShape(14.dp),
                    )
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Default.Search,
                        null,
                        tint = if (isSearchFocused) AppColors.accent else AppColors.textDim,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = picker.query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(color = AppColors.text, fontSize = 14.sp, fontWeight = FontWeight.Medium),
                        cursorBrush = SolidColor(AppColors.accent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { isSearchFocused = it.isFocused },
                        decorationBox = { inner ->
                            if (picker.query.isEmpty()) {
                                Text("Search anime to stream…", color = AppColors.textDim, fontSize = 14.sp)
                            }
                            inner()
                        },
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            if (picker.selectedAnime == null) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (picker.isSearching) {
                        item {
                            Text(
                                "Searching…",
                                color = AppColors.textMuted,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(vertical = 12.dp),
                            )
                        }
                    } else if (picker.results.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MizukiPlayerTokens.Glass)
                                    .border(BorderStroke(1.dp, MizukiPlayerTokens.Border), RoundedCornerShape(14.dp))
                                    .padding(16.dp),
                            ) {
                                Text(
                                    "No anime found",
                                    color = AppColors.text,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Try searching with a shorter title or the romaji name.",
                                    color = AppColors.textMuted,
                                    fontSize = 12.sp,
                                )
                            }
                        }
                    }
                    items(picker.results) { anime ->
                        W2gAnimeSearchRow(anime = anime, onClick = { onAnimeSelected(anime) })
                    }
                }
            } else {
                W2gSelectedAnimeSummary(anime = picker.selectedAnime, onChangeAnime = onChangeAnime)
                Spacer(Modifier.height(14.dp))

                Text(
                    "Episode Number",
                    color = AppColors.text,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MizukiPlayerTokens.Glass)
                        .border(
                            if (isEpisodeFocused) BorderStroke(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        AppColors.accent.copy(alpha = 0.7f),
                                        AppColors.accent.copy(alpha = 0.25f),
                                    )
                                )
                            ) else BorderStroke(1.dp, MizukiPlayerTokens.Border),
                            RoundedCornerShape(12.dp),
                        )
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BasicTextField(
                        value = picker.episode,
                        onValueChange = onEpisodeChange,
                        singleLine = true,
                        textStyle = TextStyle(color = AppColors.text, fontSize = 14.sp, fontWeight = FontWeight.Medium),
                        cursorBrush = SolidColor(AppColors.accent),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isEpisodeFocused = it.isFocused },
                        decorationBox = { inner ->
                            if (picker.episode.isEmpty()) {
                                Text("Episode number", color = AppColors.textDim, fontSize = 14.sp)
                            }
                            inner()
                        },
                    )
                }

                Spacer(Modifier.height(16.dp))
                Text("Audio", color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    W2gChoiceButton("Sub", picker.language == "sub", Modifier.weight(1f)) { onLanguageSelected("sub") }
                    W2gChoiceButton("Dub", picker.language == "dub", Modifier.weight(1f)) { onLanguageSelected("dub") }
                }

                if (picker.language != null) {
                    Spacer(Modifier.height(16.dp))
                    Text("Server", color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(180.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (picker.servers.isEmpty()) {
                            item {
                                Text(
                                    "No active servers for ${picker.language.orEmpty().uppercase()}.",
                                    color = AppColors.textMuted,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                )
                            }
                        }
                        items(picker.servers, key = { it.id }) { server ->
                            W2gServerRow(
                                server = server,
                                selected = picker.server == server.id,
                                onClick = { onServerSelected(server.id) },
                            )
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.accent,
                        contentColor = AppColors.onAccent,
                        disabledContainerColor = AppColors.accent.copy(alpha = 0.45f),
                        disabledContentColor = AppColors.onAccent.copy(alpha = 0.72f),
                    ),
                    enabled = picker.server != null && !picker.isApplying,
                ) {
                    Text(
                        if (picker.isApplying) "Starting…" else "Start Streaming",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            if (picker.error != null) {
                Spacer(Modifier.height(10.dp))
                Text(picker.error, color = AppColors.error, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun W2gAnimeSearchRow(anime: AnimeItem, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val isHovered by interaction.collectIsHoveredAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isHovered) MizukiPlayerTokens.GlassLight else MizukiPlayerTokens.Glass)
            .border(
                BorderStroke(1.dp, if (isHovered) MizukiPlayerTokens.BorderBright else MizukiPlayerTokens.Border),
                RoundedCornerShape(14.dp),
            )
            .hoverable(interaction)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = anime.imageUrl,
            contentDescription = anime.displayTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = 48.dp, height = 64.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF161822))
                .border(BorderStroke(1.dp, MizukiPlayerTokens.Border), RoundedCornerShape(10.dp)),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                anime.displayTitle,
                color = AppColors.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            val meta = listOfNotNull(
                anime.format.takeIf { it.isNotBlank() },
                anime.seasonYear?.toString(),
                anime.epCount?.let { "$it eps" },
            ).joinToString(" · ")
            if (meta.isNotBlank()) {
                Text(meta, color = AppColors.textMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

private fun estimateW2gHostPosition(
    playerState: com.r3ap3redit.anisurgex.data.models.W2gPlayerState,
    duration: Double,
): Double {
    if (playerState.currentTime <= 0) return 0.0
    val elapsedSeconds = if (playerState.playing && playerState.timestamp > 0) {
        ((currentTimeMillis() - playerState.timestamp).coerceAtLeast(0L) / 1000.0)
    } else {
        0.0
    }
    val target = playerState.currentTime + elapsedSeconds
    return if (duration > 0) target.coerceIn(0.0, duration) else target.coerceAtLeast(0.0)
}

@Composable
private fun W2gSelectedAnimeSummary(anime: AnimeItem, onChangeAnime: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AppColors.surfaceVariant.copy(alpha = 0.6f))
            .border(width = 1.dp, color = AppColors.accent.copy(alpha = 0.35f), shape = RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = anime.imageUrl,
            contentDescription = anime.displayTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = 44.dp, height = 58.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AppColors.surface),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                anime.displayTitle,
                color = AppColors.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text("Sub ${anime.subbed} · Dub ${anime.dubbed}", color = AppColors.textMuted, fontSize = 12.sp)
        }
        TextButton(onClick = onChangeAnime, shape = RoundedCornerShape(8.dp)) {
            Text("Change", color = AppColors.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun RoomChatPanel(
    chatMessages: List<W2gChatMessage>,
    chatListState: androidx.compose.foundation.lazy.LazyListState,
    hostUserId: String?,
    chatInput: String,
    onChatInputChange: (String) -> Unit,
    onSend: () -> Unit,
    onOpenStickers: () -> Unit,
    onClose: () -> Unit,
    onReaction: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.background(MizukiPlayerTokens.Glass)) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
            MizukiSheetHeader(
                title = "Room Chat",
                subtitle = if (chatMessages.isEmpty()) "Say hi to the room"
                else "${chatMessages.size} ${if (chatMessages.size == 1) "message" else "messages"}",
                icon = Icons.Outlined.ChatBubbleOutline,
                onClose = onClose,
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.12f), Color.Transparent)
                    )
                ),
        )

        if (chatMessages.isEmpty()) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(MizukiPlayerTokens.Glass)
                            .border(BorderStroke(1.dp, MizukiPlayerTokens.Border), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.ChatBubbleOutline,
                            null,
                            tint = AppColors.accent,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "No messages yet",
                        color = AppColors.text,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Reactions and live chat welcome — keep it fun.",
                        color = AppColors.textMuted,
                        fontSize = 12.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                state = chatListState,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(chatMessages, key = { it.id }) { msg ->
                    W2gChatMessageBubble(
                        msg = msg,
                        isHost = msg.userId == hostUserId,
                    )
                }
            }
        }

        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.12f), Color.Transparent)
                    )
                ),
        )

        // Quick reaction emoji row matching HTML prototype
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf("🔥", "❤️", "😂", "🎉", "😱", "🍿").forEach { emoji ->
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            onChatInputChange(emoji)
                            onSend()
                            onReaction(emoji)
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(emoji, fontSize = 18.sp)
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            var isInputFocused by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(MizukiPlayerTokens.Glass)
                    .border(
                        if (isInputFocused) BorderStroke(
                            1.dp,
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFFF59E0B).copy(alpha = 0.75f),
                                    Color(0xFFFBBF24).copy(alpha = 0.40f),
                                )
                            )
                        ) else BorderStroke(1.dp, MizukiPlayerTokens.Border),
                        RoundedCornerShape(999.dp),
                    )
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                BasicTextField(
                    value = chatInput,
                    onValueChange = onChatInputChange,
                    singleLine = true,
                    textStyle = TextStyle(color = AppColors.text, fontSize = 13.sp),
                    cursorBrush = SolidColor(Color(0xFFF59E0B)),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isInputFocused = it.isFocused },
                    decorationBox = { inner ->
                        if (chatInput.isEmpty()) {
                            Text("Message the room…", color = AppColors.textDim, fontSize = 13.sp)
                        }
                        inner()
                    },
                )
            }
            IconButton(
                onClick = onOpenStickers,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MizukiPlayerTokens.Glass)
                    .border(BorderStroke(1.dp, MizukiPlayerTokens.Border), CircleShape),
            ) {
                Icon(Icons.Default.EmojiEmotions, "Stickers", tint = Color(0xFFFBBF24), modifier = Modifier.size(19.dp))
            }
            IconButton(
                onClick = onSend,
                enabled = chatInput.isNotBlank(),
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        if (chatInput.isNotBlank()) W2gAmberGoldBrush
                        else SolidColor(Color.White.copy(alpha = 0.08f)),
                    ),
            ) {
                Icon(
                    Icons.AutoMirrored.Outlined.Send,
                    "Send",
                    tint = if (chatInput.isNotBlank()) Color.Black else AppColors.textDim,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

@Composable
private fun W2gChatMessageBubble(
    msg: W2gChatMessage,
    isHost: Boolean,
) {
    val name = msg.username?.takeIf { it.isNotBlank() } ?: "User"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(if (isHost) Color(0x26F59E0B) else Color.White.copy(alpha = 0.08f))
                .border(
                    BorderStroke(
                        1.dp,
                        if (isHost) Color(0xFFF59E0B).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.16f)
                    ),
                    CircleShape
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                name.take(1).uppercase(),
                color = if (isHost) Color(0xFFFBBF24) else Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(MizukiPlayerTokens.Glass)
                .border(BorderStroke(1.dp, MizukiPlayerTokens.Border), RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    name,
                    color = if (isHost) Color(0xFFFBBF24) else AppColors.text,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
                if (isHost) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "👑 HOST",
                        color = Color.Black,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(W2gAmberGoldBrush)
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
            }
            if (msg.body.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    msg.body,
                    color = AppColors.text.copy(alpha = 0.92f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
            }
            msg.sticker?.let { sticker ->
                Spacer(Modifier.height(6.dp))
                StickerInline(sticker = sticker)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatSheet(
    chatMessages: List<W2gChatMessage>,
    chatListState: androidx.compose.foundation.lazy.LazyListState,
    hostUserId: String?,
    stickers: List<Sticker>,
    isLoadingStickers: Boolean,
    stickerError: String?,
    stickerCoins: Int,
    isPremium: Boolean,
    purchasingStickerId: String?,
    onDismiss: () -> Unit,
    onLoadStickers: () -> Unit,
    onRefreshStickers: () -> Unit,
    onPurchaseSticker: (Sticker) -> Unit,
    onSticker: (Sticker, String) -> Unit,
    onSend: (String) -> Unit,
    onReaction: (String) -> Unit = {},
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusManager = LocalFocusManager.current
    var chatInput by remember { mutableStateOf("") }
    var stickerPickerOpen by remember { mutableStateOf(false) }

    if (stickerPickerOpen) {
        StickerPickerDialog(
            stickers = stickers,
            isLoading = isLoadingStickers,
            error = stickerError,
            coins = stickerCoins,
            isPremium = isPremium,
            purchasingStickerId = purchasingStickerId,
            onRefresh = onRefreshStickers,
            onDismiss = { stickerPickerOpen = false },
            onPurchase = onPurchaseSticker,
            onSelect = { sticker ->
                stickerPickerOpen = false
                onSticker(sticker, chatInput)
                chatInput = ""
            },
        )
    }

    ModalBottomSheet(
        onDismissRequest = {
            focusManager.safeClearFocus(force = true)
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = MizukiPlayerTokens.Glass,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                Modifier
                    .padding(vertical = 12.dp)
                    .width(44.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.22f)),
            )
        },
    ) {
        RoomChatPanel(
            chatMessages = chatMessages,
            chatListState = chatListState,
            hostUserId = hostUserId,
            chatInput = chatInput,
            onChatInputChange = { chatInput = it },
            onSend = {
                if (chatInput.isNotBlank()) {
                    onSend(chatInput)
                    chatInput = ""
                }
            },
            onOpenStickers = {
                focusManager.safeClearFocus(force = true)
                onLoadStickers()
                stickerPickerOpen = true
            },
            onClose = onDismiss,
            onReaction = onReaction,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
        )
    }
}

@Composable
private fun W2gChoiceButton(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) AppColors.accent.copy(alpha = 0.24f)
                else MizukiPlayerTokens.Glass
            )
            .border(
                if (selected) BorderStroke(1.dp, AppColors.accent.copy(alpha = 0.7f)) else BorderStroke(1.dp, MizukiPlayerTokens.Border),
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = if (selected) Color.White else AppColors.textMuted,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun W2gServerRow(server: ServerInfo, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .background(if (selected) SolidColor(AppColors.accent.copy(alpha = 0.16f)) else SolidColor(MizukiPlayerTokens.Glass))
            .border(
                if (selected) BorderStroke(1.dp, AppColors.accent.copy(alpha = 0.5f)) else BorderStroke(1.dp, MizukiPlayerTokens.Border),
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (selected) AppColors.accent else AppColors.textDim.copy(alpha = 0.4f))
        )
        Spacer(Modifier.width(10.dp))
        Text(
            server.displayName,
            color = AppColors.text,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (selected) {
            Text("Active", color = AppColors.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun w2gFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = AppColors.text,
    unfocusedTextColor = AppColors.text,
    focusedLabelColor = AppColors.accent,
    unfocusedLabelColor = AppColors.textMuted,
    focusedBorderColor = AppColors.accent,
    unfocusedBorderColor = AppColors.border,
    focusedContainerColor = AppColors.surfaceVariant.copy(alpha = 0.5f),
    unfocusedContainerColor = AppColors.surfaceVariant.copy(alpha = 0.3f),
    cursorColor = AppColors.accent,
)

private fun formatDuration(seconds: Long): String {
    val m = (seconds / 60).coerceAtLeast(0)
    val s = (seconds % 60).coerceAtLeast(0)
    return "%d:%02d".format(m, s)
}

private data class FloatingReactionItem(
    val id: Long,
    val emoji: String,
    val startXFraction: Float,
)

@Composable
private fun FloatingReactionOverlay(
    reactions: List<FloatingReactionItem>,
    onReactionFinished: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
    ) {
        reactions.forEach { reaction ->
            key(reaction.id) {
                FloatingReactionParticle(
                    reaction = reaction,
                    onFinished = { onReactionFinished(reaction.id) },
                )
            }
        }
    }
}

@Composable
private fun BoxScope.FloatingReactionParticle(
    reaction: FloatingReactionItem,
    onFinished: () -> Unit,
) {
    val offsetY = remember { Animatable(0.85f) }
    val alpha = remember { Animatable(1f) }
    val scale = remember { Animatable(0.6f) }

    LaunchedEffect(reaction.id) {
        launch {
            scale.animateTo(1.25f, tween(300, easing = FastOutSlowInEasing))
        }
        launch {
            offsetY.animateTo(-0.05f, tween(2400, easing = LinearEasing))
            onFinished()
        }
        launch {
            delay(1200)
            alpha.animateTo(0f, tween(1200, easing = LinearEasing))
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val pxX = maxWidth * reaction.startXFraction
        val pxY = maxHeight * offsetY.value
        Text(
            text = reaction.emoji,
            fontSize = 32.sp,
            modifier = Modifier
                .offset(x = pxX, y = pxY)
                .graphicsLayer {
                    this.alpha = alpha.value
                    scaleX = scale.value
                    scaleY = scale.value
                },
        )
    }
}

