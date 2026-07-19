package com.r3ap3redit.anisurgex.screens.chat

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddReaction
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import com.r3ap3redit.anisurgex.ui.safeClearFocus
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.PaddingValues
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.theme.AppColors
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.chat_bg
import org.jetbrains.compose.resources.painterResource
import com.r3ap3redit.anisurgex.data.models.AnimeItem
import com.r3ap3redit.anisurgex.data.models.ChatAction
import com.r3ap3redit.anisurgex.data.models.ChatAnimeCard
import com.r3ap3redit.anisurgex.data.models.ChatExtensionShare
import com.r3ap3redit.anisurgex.data.models.ChatImageAttachment
import com.r3ap3redit.anisurgex.data.models.CHAT_REACTION_EMOJIS
import com.r3ap3redit.anisurgex.data.models.ChatMessage
import com.r3ap3redit.anisurgex.data.models.ChatTypingUser
import com.r3ap3redit.anisurgex.data.models.ChatPinnedMessage
import com.r3ap3redit.anisurgex.extensions.ExtensionEngine
import com.r3ap3redit.anisurgex.platform.ChatImagePick
import com.r3ap3redit.anisurgex.utils.Uri
import com.r3ap3redit.anisurgex.ui.ChatUsernameLabel
import com.r3ap3redit.anisurgex.ui.ChatDecoratedAvatar
import com.r3ap3redit.anisurgex.ui.StickerInline
import com.r3ap3redit.anisurgex.ui.StickerPickerDialog
import com.r3ap3redit.anisurgex.ui.chatAccentColor
import com.r3ap3redit.anisurgex.platform.copyToClipboard
import com.r3ap3redit.anisurgex.platform.rememberChatImagePicker

private fun deepLinkChatLog(message: String) {
    println("[AnisurgeDeepLink] chat $message")
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LiveChatScreen(
    viewModel: LiveChatViewModel,
    onBack: () -> Unit,
    onSignIn: () -> Unit,
    onAction: (String) -> Unit = {},
    announcementUnreadCount: Int = 0,
    onAnnouncementsClick: () -> Unit = {},
    onExit: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsState()
    val displayMessages = state.messages
    val listState = rememberLazyListState()
    var didInitialScroll by remember { mutableStateOf(false) }
    var messageCountBeforeOlder by remember { mutableIntStateOf(0) }
    var stickerPickerOpen by remember { mutableStateOf(false) }
    var previewChatImage by remember { mutableStateOf<ChatImageAttachment?>(null) }
    var highlightMessageId by remember { mutableStateOf<String?>(null) }
    var sendPulse by remember { mutableStateOf(false) }
    val composerLift by animateDpAsState(
        targetValue = if (state.isSending) 6.dp else 0.dp,
        animationSpec = tween(180),
        label = "chat-composer-lift",
    )
    val sendScale by animateFloatAsState(
        targetValue = when {
            state.isSending -> 0.88f
            sendPulse -> 1.12f
            else -> 1f
        },
        animationSpec = tween(150),
        label = "chat-send-scale",
    )
    val sendRotation by animateFloatAsState(
        targetValue = if (sendPulse) -18f else 0f,
        animationSpec = tween(150),
        label = "chat-send-rotation",
    )
    val pickChatImage = rememberChatImagePicker(
        allowVideo = false,
        onError = viewModel::onImagePickFailed,
        onResult = viewModel::onImagePicked,
    )

    DisposableEffect(Unit) {
        didInitialScroll = false
        viewModel.onScreenVisible()
        onDispose { viewModel.onScreenHidden() }
    }

    LaunchedEffect(state.isLoading, displayMessages.size, state.highlightMessageId) {
        if (!state.isLoading && displayMessages.isNotEmpty() && !didInitialScroll) {
            // Pending deep-link highlight owns the first scroll — don't jump to bottom over it.
            if (state.highlightMessageId != null) {
                didInitialScroll = true
                return@LaunchedEffect
            }
            listState.scrollToItem(displayMessages.lastIndex)
            didInitialScroll = true
        }
    }

    LaunchedEffect(displayMessages.lastOrNull()?.id, state.highlightMessageId) {
        if (!didInitialScroll || displayMessages.isEmpty()) return@LaunchedEffect
        // Don't steal scroll while a notification/deep-link highlight is in progress.
        if (state.highlightMessageId != null || highlightMessageId != null) return@LaunchedEffect
        val lastIndex = displayMessages.lastIndex
        val nearBottom = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
            ?.let { it >= lastIndex - 1 } ?: true
        if (nearBottom) {
            listState.animateScrollToItem(lastIndex)
        }
    }

    LaunchedEffect(state.isLoadingOlder) {
        if (state.isLoadingOlder) {
            messageCountBeforeOlder = displayMessages.size
        }
    }

    LaunchedEffect(state.isLoadingOlder, displayMessages.size) {
        if (!state.isLoadingOlder && messageCountBeforeOlder > 0) {
            val added = displayMessages.size - messageCountBeforeOlder
            if (added > 0) {
                listState.scrollToItem(
                    listState.firstVisibleItemIndex + added,
                    listState.firstVisibleItemScrollOffset,
                )
            }
            messageCountBeforeOlder = 0
        }
    }

    LaunchedEffect(state.isSending) {
        if (state.isSending) {
            sendPulse = true
            delay(130)
            sendPulse = false
        }
    }

    LaunchedEffect(didInitialScroll, state.hasMoreOlder, state.isLoadingOlder) {
        if (!didInitialScroll) return@LaunchedEffect
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .filter { index ->
                !state.isLoadingOlder &&
                        state.hasMoreOlder &&
                        index <= 1 &&
                        displayMessages.isNotEmpty()
            }
            .collect {
                viewModel.loadOlderMessages()
            }
    }

    // Keep this entirely out of composition. Reading visible rows as a composable state
    // invalidated the whole chat screen on every scroll tick, which made even an empty chat
    // feel sticky. Read receipts do not need to redraw anything.
    LaunchedEffect(listState) {
        snapshotFlow {
            val ids = listState.layoutInfo.visibleItemsInfo
                .mapNotNull { it.key as? String }
                .toSet()
            didInitialScroll to ids
        }
            .distinctUntilChanged()
            .collect { (isReady, ids) ->
                if (isReady && ids.isNotEmpty()) {
                    viewModel.onVisibleMessagesChanged(ids)
                }
            }
    }

    // Deep-link / notification: wait until history is ready, then scroll + flash the message.
    LaunchedEffect(state.highlightMessageId) {
        val targetId = state.highlightMessageId ?: return@LaunchedEffect

        // Wait for initial history load (read from StateFlow so we observe updates).
        snapshotFlow {
            val s = viewModel.uiState.value
            Triple(s.isLoading, s.needsAuth, s.messages.size)
        }
            .filter { (loading, needsAuth, count) -> !loading && !needsAuth && count > 0 }
            .first()

        var idx = viewModel.uiState.value.messages.indexOfFirst { it.id == targetId }
        var attempts = 0
        while (idx < 0 && attempts < 12) {
            val s = viewModel.uiState.value
            val canLoadMore = s.hasMoreOlder && !s.isLoadingOlder
            if (canLoadMore) {
                viewModel.loadOlderMessages()
                snapshotFlow { viewModel.uiState.value.isLoadingOlder }
                    .filter { loading -> !loading }
                    .first()
            } else {
                delay(350)
            }
            idx = viewModel.uiState.value.messages.indexOfFirst { it.id == targetId }
            attempts++
            if (!viewModel.uiState.value.hasMoreOlder && idx < 0) break
        }

        if (idx < 0) {
            deepLinkChatLog("highlight miss id=$targetId after $attempts attempts")
            viewModel.clearHighlightMessage()
            return@LaunchedEffect
        }

        deepLinkChatLog("highlight hit id=$targetId idx=$idx")
        didInitialScroll = true
        highlightMessageId = targetId
        // Wait for layout to measure items before scrolling
        snapshotFlow { listState.layoutInfo.visibleItemsInfo }
            .first { it.isNotEmpty() }
        listState.animateScrollToItem(idx)
        // Flash highlight so the tagged/replied message is obvious
        delay(450)
        highlightMessageId = null
        delay(140)
        highlightMessageId = targetId
        delay(1100)
        highlightMessageId = null
        viewModel.clearHighlightMessage()
    }

    state.selectedMember?.let { member ->
        ChatMemberSheet(
            member = member,
            onDismiss = viewModel::dismissMemberProfile,
            onAnimeClick = { animeId ->
                viewModel.dismissMemberProfile()
                onAction("anisurgex://anime/$animeId")
            },
        )
    }

    if (state.animePickerOpen) {
        AnimePickerDialog(
            query = state.animePickerQuery,
            results = state.animePickerResults,
            isLoading = state.animePickerLoading,
            error = state.animePickerError,
            onQueryChange = viewModel::onAnimePickerQueryChange,
            onSelect = viewModel::sendAnimeCard,
            onDismiss = viewModel::dismissAnimePicker,
        )
    }

    if (stickerPickerOpen) {
        StickerPickerDialog(
            stickers = state.stickers,
            isLoading = state.isLoadingStickers,
            error = state.stickerError,
            coins = state.stickerCoins,
            isPremium = state.isPremium,
            purchasingStickerId = state.purchasingStickerId,
            onRefresh = { viewModel.loadStickers(force = true) },
            onDismiss = { stickerPickerOpen = false },
            onPurchase = viewModel::purchaseSticker,
            onSelect = { sticker ->
                stickerPickerOpen = false
                viewModel.sendSticker(sticker)
            },
        )
    }

    Box(Modifier.fillMaxSize()) {
        LiveChatBackground()

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                state.roomName,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                val statusColor = when (state.connectionState) {
                                    LiveChatConnectionState.Connected -> Color(0xFF4CAF50)
                                    LiveChatConnectionState.Connecting -> Color(0xFFFFC107)
                                    LiveChatConnectionState.Disconnected -> Color(0xFF9E9E9E)
                                    LiveChatConnectionState.Error -> Color(0xFFEF4444)
                                }
                                Box(
                                    Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(statusColor),
                                )
                                Text(
                                    when (state.connectionState) {
                                        LiveChatConnectionState.Connected ->
                                            "${state.onlineCount} online"

                                        LiveChatConnectionState.Connecting -> "Connecting…"
                                        LiveChatConnectionState.Disconnected -> "Offline"
                                        LiveChatConnectionState.Error -> "Connection issue"
                                    },
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 12.sp,
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White,
                            )
                        }
                    },
                    actions = {
                        Box(modifier = Modifier.size(44.dp)) {
                            IconButton(
                                onClick = onAnnouncementsClick,
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                Icon(
                                    Icons.Default.Notifications,
                                    contentDescription = "Announcements",
                                    tint = Color.White,
                                )
                            }
                            if (announcementUnreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 5.dp, end = 5.dp)
                                        .size(if (announcementUnreadCount > 9) 20.dp else 17.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFE50914)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (announcementUnreadCount > 99) "99+" else announcementUnreadCount.toString(),
                                        color = Color.White,
                                        fontSize = if (announcementUnreadCount > 9) 9.sp else 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                        if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) {
                            com.r3ap3redit.anisurgex.platform.WindowManagementButtons(
                                onClose = onExit,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Black.copy(alpha = 0.55f),
                        scrolledContainerColor = Color.Black.copy(alpha = 0.72f),
                    ),
                )
            },
            containerColor = Color.Transparent,
        ) { padding ->
            when {
                state.needsAuth -> {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 32.dp),
                        ) {
                            Text(
                                "Sign in to join community chat",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Use your Anisurge account. If you were already signed in, sign out and sign in again to refresh chat access.",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = onSignIn) {
                                Text("Sign in")
                            }
                        }
                    }
                }

                state.isLoading -> {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }

                else -> {
                    val isDesktopChat = com.r3ap3redit.anisurgex.platform.isDesktopPlatform
                    // Desktop: center a readable chat column over the wallpaper instead of
                    // thin bubbles floating in a sea of empty space.
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .imePadding(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .then(
                                if (isDesktopChat) {
                                    Modifier
                                        .widthIn(max = 780.dp)
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.Black.copy(alpha = 0.42f))
                                } else {
                                    Modifier
                                },
                            ),
                    ) {
                        if (state.error != null) {
                            Text(
                                state.error ?: "",
                                color = AppColors.error,
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                            )
                        }

                        CompositionLocalProvider(LocalOverscrollFactory provides null) {
                            Column(modifier = Modifier.weight(1f)) {
                                // Pinned message banner (staff-pinned, visible to all)
                                state.pinnedMessage?.let { pinned ->
                                    if (pinned.messageId != state.dismissedPinId) {
                                        PinnedMessageBanner(
                                            pinned = pinned,
                                            isStaff = state.isCurrentUserStaff,
                                            onDismiss = { viewModel.pinMessage(pinned.messageId, pin = false) },
                                            onDismissForMe = { viewModel.dismissPinnedMessage(pinned.messageId) },
                                            onClick = { viewModel.requestHighlightMessage(pinned.messageId) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                                // Messages + typing overlay (overlay does not reflow the list).
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                ) {
                                    val lastMsgReadBy = remember(state.readReceipts, displayMessages.lastOrNull()?.id) {
                                        val lastMsg = displayMessages.lastOrNull()
                                        if (lastMsg != null) {
                                            state.readReceipts.firstOrNull { it.messageId == lastMsg.id }?.readByUsername
                                        } else null
                                    }

                                    LazyColumn(
                                        state = listState,
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(
                                            horizontal = if (isDesktopChat) 16.dp else 12.dp,
                                            vertical = 10.dp,
                                        ),
                                        verticalArrangement = Arrangement.spacedBy(if (isDesktopChat) 8.dp else 10.dp),
                                    ) {
                                        if (state.isLoadingOlder || state.hasMoreOlder) {
                                            item(key = "load-older-header") {
                                                Box(
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 8.dp),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    if (state.isLoadingOlder) {
                                                        CircularProgressIndicator(
                                                            modifier = Modifier.size(22.dp),
                                                            color = Color.White.copy(alpha = 0.6f),
                                                            strokeWidth = 2.dp,
                                                        )
                                                    } else {
                                                        Text(
                                                            "Scroll up for older messages",
                                                            color = Color.White.copy(alpha = 0.4f),
                                                            fontSize = 12.sp,
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        if (displayMessages.isEmpty()) {
                                            item {
                                                Box(
                                                    Modifier.fillMaxWidth().padding(32.dp),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Text(
                                                        "No messages yet. Say hi!",
                                                        color = Color.White.copy(alpha = 0.55f),
                                                        fontSize = 14.sp,
                                                    )
                                                }
                                            }
                                        } else {
                                            itemsIndexed(
                                                displayMessages,
                                                key = { _, msg -> msg.id },
                                                contentType = { _, msg ->
                                                    var ct = if (msg.userId == state.currentUserId) 0 else 8
                                                    if (!msg.avatarFrameUrl.isNullOrBlank() || !msg.avatarOuterUrl.isNullOrBlank()) ct += 1
                                                    if (msg.metadata.sticker != null) ct += 2
                                                    if (msg.metadata.image != null) ct += 4
                                                    ct
                                                },
                                            ) { index, message ->
                                                val prevMessage = displayMessages.getOrNull(index - 1)
                                                val nextMessage = displayMessages.getOrNull(index + 1)
                                                val isFirstInGroup = prevMessage?.userId != message.userId
                                                val isLastInGroup = nextMessage?.userId != message.userId

                                                ChatMessageRow(
                                                    message = message,
                                                    isMine = message.userId == state.currentUserId,
                                                    showHeader = isFirstInGroup,
                                                    showAvatar = isLastInGroup,
                                                    isHighlighted = message.id == highlightMessageId,
                                                    onProfileClick = { viewModel.showMemberProfile(message) },
                                                    onImageClick = { previewChatImage = it },
                                                    onActionClick = onAction,
                                                    onReply = if (!state.needsAuth) {
                                                        { viewModel.startReply(message) }
                                                    } else null,
                                                    onReplyQuoteClick = { parentId ->
                                                        highlightMessageId = parentId
                                                    },
                                                    onDelete = if (state.isCurrentUserStaff) {
                                                        { viewModel.deleteMessage(message.id) }
                                                    } else null,
                                                    onPin = if (state.isCurrentUserStaff) {
                                                        { viewModel.pinMessage(message.id, true) }
                                                    } else null,
                                                    onReact = if (!state.needsAuth) {
                                                        { emoji -> viewModel.toggleReaction(message.id, emoji) }
                                                    } else null,
                                                    readByUsername = if (index == displayMessages.lastIndex) lastMsgReadBy else null,
                                                )
                                            }
                                        }
                                    }

                                    // Float over the list — start/stop typing must not shove messages.
                                    if (state.typingUsers.isNotEmpty()) {
                                        TypingIndicatorOverlay(
                                            users = state.typingUsers,
                                            messages = displayMessages,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(start = 12.dp, end = 12.dp, bottom = 6.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Modern glass composer (Discord / iMessage-style dock).
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.55f),
                                            Color.Black.copy(alpha = 0.72f),
                                        ),
                                    ),
                                )
                                .graphicsLayer {
                                    translationY = -composerLift.toPx()
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            if (state.cooldownSecondsLeft > 0) {
                                Text(
                                    "Slow down — wait ${state.cooldownSecondsLeft}s",
                                    color = AppColors.error.copy(alpha = 0.85f),
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(start = 8.dp, bottom = 6.dp),
                                )
                            }
                            state.replyingTo?.let { parent ->
                                ReplyComposerBanner(
                                    parent = parent,
                                    onCancel = viewModel::cancelReply,
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                            if (shouldShowSurgeSuggestion(state.draft)) {
                                SurgeMentionSuggestion(onClick = viewModel::insertSurgeMention)
                                Spacer(Modifier.height(6.dp))
                            }
                            if (shouldShowCommandSuggestion(state.draft)) {
                                CommandSuggestionRow(onCommand = viewModel::executeSlashCommand)
                                Spacer(Modifier.height(6.dp))
                            }
                            state.pendingImage?.let { pending ->
                                PendingChatImageChip(
                                    pick = pending,
                                    onRemove = viewModel::removePendingImage,
                                )
                                Spacer(Modifier.height(6.dp))
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(Color(0xE6181820))
                                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(28.dp))
                                    .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                if (state.canSendChatImages) {
                                    IconButton(
                                        onClick = pickChatImage,
                                        enabled = !state.isSending && state.cooldownSecondsLeft == 0,
                                        modifier = Modifier.size(40.dp),
                                    ) {
                                        Icon(
                                            Icons.Default.Image,
                                            contentDescription = "Attach image",
                                            tint = Color.White.copy(alpha = 0.7f),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        stickerPickerOpen = true
                                        viewModel.loadStickers()
                                    },
                                    enabled = !state.isSending && state.cooldownSecondsLeft == 0,
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Icon(
                                        Icons.Default.EmojiEmotions,
                                        contentDescription = "Stickers",
                                        tint = Color.White.copy(alpha = 0.7f),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                OutlinedTextField(
                                    value = state.draft,
                                    onValueChange = viewModel::onDraftChange,
                                    modifier = Modifier.weight(1f),
                                    placeholder = {
                                        Text(
                                            if (state.replyingTo != null) "Write a reply…" else "Message…",
                                            color = Color.White.copy(alpha = 0.35f),
                                        )
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        cursorColor = AppColors.accent,
                                        focusedBorderColor = Color.Transparent,
                                        unfocusedBorderColor = Color.Transparent,
                                        disabledBorderColor = Color.Transparent,
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                    ),
                                    shape = RoundedCornerShape(20.dp),
                                    maxLines = 4,
                                    enabled = !state.isSending,
                                )
                                val canSend = (state.draft.isNotBlank() || state.pendingImage != null) &&
                                        !state.isSending &&
                                        state.cooldownSecondsLeft == 0
                                IconButton(
                                    onClick = { viewModel.sendMessage() },
                                    enabled = canSend,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .graphicsLayer {
                                            scaleX = sendScale
                                            scaleY = sendScale
                                            rotationZ = sendRotation
                                        }
                                        .background(
                                            if (canSend) AppColors.accent
                                            else Color.White.copy(alpha = 0.08f),
                                        ),
                                ) {
                                    if (state.isSending) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                        )
                                    } else {
                                        Icon(
                                            Icons.AutoMirrored.Filled.Send,
                                            contentDescription = "Send",
                                            tint = if (canSend) Color.White
                                            else Color.White.copy(alpha = 0.35f),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    } // chat column
                    } // desktop centering box
                }
            }
        }
        previewChatImage?.let { image ->
            FullScreenChatImagePreview(
                image = image,
                onDismiss = { previewChatImage = null },
            )
        }
    }

    LaunchedEffect(didInitialScroll, state.hasMoreNewer, state.isLoadingNewer) {
        if (!didInitialScroll) return@LaunchedEffect
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
            .distinctUntilChanged()
            .filter { index ->
                !state.isLoadingNewer &&
                    state.hasMoreNewer &&
                    displayMessages.isNotEmpty() &&
                    index >= displayMessages.lastIndex - 1
            }
            .collect {
                viewModel.loadNewerMessages()
            }
    }
}

@Composable
private fun LiveChatBackground() {
    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(Res.drawable.chat_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f)),
        )
    }
}

/**
 * Discord-style typing cue: small PFP(s) + bouncing "…" bubble.
 * Drawn as an overlay so the message list never jumps when people start/stop typing.
 */
@Composable
private fun TypingIndicatorOverlay(
    users: List<ChatTypingUser>,
    messages: List<ChatMessage>,
    modifier: Modifier = Modifier,
) {
    if (users.isEmpty()) return
    val avatarByUserId = remember(messages) {
        val map = LinkedHashMap<String, String?>()
        // Newest first so we keep the latest avatar for each typer.
        for (i in messages.lastIndex downTo 0) {
            val m = messages[i]
            if (m.userId.isNotBlank() && m.userId !in map) {
                map[m.userId] = m.effectiveAvatarUrl
            }
        }
        map
    }
    val shown = users.take(3)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Stacked avatars (match message-row avatar column width ~36dp).
        Box(Modifier.size(width = 36.dp, height = 36.dp)) {
            shown.forEachIndexed { index, user ->
                val avatarUrl = avatarByUserId[user.userId]
                val offsetX = (index * 10).dp
                Box(
                    Modifier
                        .padding(start = offsetX)
                        .size(28.dp)
                        .align(Alignment.BottomStart)
                        .clip(CircleShape)
                        .background(Color(0xFF2A2A2A))
                        .border(1.5.dp, Color(0xFF121212), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (!avatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = avatarUrl,
                            contentDescription = user.username,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Text(
                            text = user.username.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        // Bubble with bouncing dots — sits next to / "below" the typing avatar column.
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1E1E1E))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TypingDots()
            if (users.size > 1) {
                Spacer(Modifier.width(2.dp))
                Text(
                    text = if (users.size == 2) {
                        "${users[0].username}, ${users[1].username}"
                    } else {
                        "${users[0].username} +${users.size - 1}"
                    },
                    color = Color.White.copy(alpha = 0.45f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 140.dp),
                )
            }
        }
    }
}

@Composable
private fun TypingDots() {
    val infiniteTransition = rememberInfiniteTransition(label = "typing-dots")
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) { i ->
            val offsetY by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = -4f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 360,
                        delayMillis = i * 120,
                        easing = FastOutSlowInEasing,
                    ),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "typing-dot-$i",
            )
            Box(
                Modifier
                    .size(6.dp)
                    .graphicsLayer { translationY = offsetY }
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.7f)),
            )
        }
    }
}

@Composable
private fun PinnedMessageBanner(
    pinned: ChatPinnedMessage,
    isStaff: Boolean,
    onDismiss: () -> Unit,
    onDismissForMe: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1A0A2E))
            .border(1.dp, Color(0xFFBF80FF).copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        // Pin icon
        Text(
            text = "📌",
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 1.dp),
        )
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 2.dp),
            ) {
                Text(
                    text = "Pinned by ${pinned.pinnedByUsername}",
                    color = Color(0xFFBF80FF),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "•",
                    color = Color.White.copy(alpha = 0.3f),
                    fontSize = 10.sp,
                )
                Text(
                    text = pinned.username,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                text = pinned.body.take(200),
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp,
                lineHeight = 18.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (isStaff) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(24.dp),
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Unpin",
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(16.dp),
                )
            }
        } else {
            TextButton(
                onClick = onDismissForMe,
                modifier = Modifier.height(24.dp),
                contentPadding = PaddingValues(horizontal = 4.dp),
            ) {
                Text(
                    "Hide",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 11.sp,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatMessageRow(
    message: ChatMessage,
    isMine: Boolean,
    showHeader: Boolean,
    showAvatar: Boolean,
    isHighlighted: Boolean = false,
    onProfileClick: () -> Unit,
    onImageClick: (ChatImageAttachment) -> Unit,
    onActionClick: (String) -> Unit,
    onReply: (() -> Unit)? = null,
    onReplyQuoteClick: ((String) -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    onPin: (() -> Unit)? = null,
    onReact: ((String) -> Unit)? = null,
    readByUsername: String? = null,
) {
    val bubbleColor = if (isMine) Color(0xFFB71C2C) else Color(0xFF252530)
    val accent = remember(message.userId, isMine) { chatAccentColor(message.userId, isMine) }
    val timestamp = remember(message.createdAt) { formatChatTimestamp(message.createdAt) }
    val renderedBody = remember(message.body) { markdownText(message.body) }
    val topPadding = if (showHeader) 10.dp else 2.dp

    val highlightBorder = if (isHighlighted) {
        Modifier.border(1.5.dp, Color(0xFFFFD54F), RoundedCornerShape(16.dp))
    } else {
        Modifier
    }

    var showMessageMenu by remember { mutableStateOf(false) }
    val canOpenOptions =
        onReply != null || onDelete != null || onPin != null || onReact != null || message.body.isNotBlank()

    val rowInteraction = remember { MutableInteractionSource() }
    val rowModifier = Modifier.combinedClickable(
        interactionSource = rowInteraction,
        indication = null,
        onClick = {},
        onLongClick = { if (canOpenOptions) showMessageMenu = true },
    )

    if (showMessageMenu) {
        ModernMessageActionSheet(
            onDismiss = { showMessageMenu = false },
            onReact = onReact,
            onReply = onReply,
            onPin = onPin,
            onDelete = onDelete,
            onCopy = if (message.body.isNotBlank()) {
                { copyToClipboard(message.body) }
            } else null,
        )
    }

    Column(modifier = Modifier.fillMaxWidth().then(rowModifier).then(highlightBorder).padding(top = topPadding)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Bottom,
        ) {
            if (!isMine) {
                if (showAvatar) {
                    ChatDecoratedAvatar(
                        avatarUrl = message.effectiveAvatarUrl,
                        frameUrl = message.avatarFrameUrl,
                        outerFrameUrl = message.avatarOuterUrl,
                        modifier = Modifier.clickable(onClick = onProfileClick),
                        avatarSize = 36.dp,
                        contentDescription = message.username,
                        userId = message.userId,
                        // Keep chat cosmetics continuously animated while their row is composed.
                        playVideo = true,
                        animateFrames = true,
                    )
                } else {
                    // Invisible spacer to keep bubble alignment consistent
                    Spacer(Modifier.size(36.dp))
                }
                Spacer(Modifier.size(8.dp))
            }

            // Desktop chat column is wider; bubbles should fill most of it (not a 280dp mobile strip).
            val bubbleMaxWidth =
                if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) 640.dp else 280.dp
            val headerMaxWidth =
                if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) 600.dp else 240.dp
            Column(
                modifier = Modifier.widthIn(max = bubbleMaxWidth),
                horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
            ) {
                val stickerOnly = message.body.isBlank() &&
                        message.metadata.sticker != null &&
                        message.metadata.anime == null &&
                        message.metadata.actions.isEmpty()
                if (showHeader) {
                    Row(
                        modifier = Modifier.widthIn(max = headerMaxWidth),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ChatUsernameLabel(
                            message = message,
                            isMine = isMine,
                            modifier = Modifier.weight(1f, fill = false),
                            fontSize = 11.sp,
                            fontWeight = if (isMine) FontWeight.Normal else FontWeight.SemiBold,
                        )
                        if (message.effectivePremium) {
                            PremiumChatBadge()
                        }
                        if (message.isStaff) {
                            StaffBadge()
                        }
                        if (message.level >= 1) {
                            com.r3ap3redit.anisurgex.ui.LevelRankTag(
                                level = message.level,
                                rankTitle = message.rankTitle,
                                rankTier = com.r3ap3redit.anisurgex.ui.RankTier.fromApi(
                                    message.rankTier,
                                    message.level,
                                ),
                                showTitle = false,
                                compact = true,
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
                if (stickerOnly) {
                    Column(
                        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        message.replyTo?.let { parent ->
                            ChatReplyQuote(
                                username = parent.username,
                                body = parent.body,
                                accent = accent,
                                onClick = {
                                    if (parent.id.isNotBlank()) {
                                        onReplyQuoteClick?.invoke(parent.id)
                                    }
                                },
                            )
                        }
                        StickerInline(
                            sticker = message.metadata.sticker,
                            playAnimation = false,
                        )
                        Text(
                            text = timestamp,
                            color = Color.White.copy(alpha = 0.42f),
                            fontSize = 10.sp,
                        )
                        if (message.reactions.isNotEmpty() || onReact != null) {
                            ChatReactionRow(
                                reactions = message.reactions,
                                canReact = onReact != null,
                                onToggle = { onReact?.invoke(it) },
                                onAdd = if (onReact != null) {
                                    { showMessageMenu = true }
                                } else null,
                            )
                        }
                    }
                } else {
                    val bubbleShape = RoundedCornerShape(
                        topStart = if (isMine) 18.dp else 6.dp,
                        topEnd = if (isMine) 6.dp else 18.dp,
                        bottomStart = 18.dp,
                        bottomEnd = 18.dp,
                    )
                    Box(
                        Modifier
                            .shadow(if (isMine) 0.dp else 2.dp, bubbleShape, clip = false)
                            .clip(bubbleShape)
                            .background(bubbleColor)
                            .then(
                                if (!isMine) {
                                    Modifier.border(
                                        1.dp,
                                        Color.White.copy(alpha = 0.06f),
                                        bubbleShape,
                                    )
                                } else {
                                    Modifier.border(
                                        1.dp,
                                        Color.White.copy(alpha = 0.08f),
                                        bubbleShape,
                                    )
                                },
                            )
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            message.replyTo?.let { parent ->
                                ChatReplyQuote(
                                    username = parent.username,
                                    body = parent.body.ifBlank { "Original message" },
                                    accent = if (isMine) Color.White.copy(alpha = 0.9f) else accent,
                                    onClick = {
                                        if (parent.id.isNotBlank()) {
                                            onReplyQuoteClick?.invoke(parent.id)
                                        }
                                    },
                                )
                            }
                            if (message.body.isNotBlank()) {
                                Text(
                                    renderedBody,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                )
                            }
                            message.metadata.image?.let { image ->
                                ChatImageAttachmentView(
                                    image = image,
                                    onClick = { onImageClick(image) },
                                )
                            }
                            message.metadata.anime?.let { anime ->
                                ChatAnimeCardView(
                                    anime = anime,
                                    onClick = { onActionClick("anisurgex://anime/${anime.animeId}") },
                                )
                            }
                            message.metadata.extension?.let { ext ->
                                ChatExtensionCardView(
                                    ext = ext,
                                    onInstallClick = {
                                        val deeplink = buildExtensionInstallDeeplink(ext)
                                        onActionClick(deeplink)
                                    },
                                )
                            }
                            if (message.metadata.actions.isNotEmpty()) {
                                ChatActionButtons(
                                    actions = message.metadata.actions,
                                    onActionClick = onActionClick,
                                )
                            }
                            message.metadata.sticker?.let { sticker ->
                                StickerInline(sticker = sticker, playAnimation = false)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (isMine && readByUsername != null) {
                                    Text(
                                        text = "Seen · $readByUsername",
                                        color = Color.White.copy(alpha = 0.38f),
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(end = 8.dp),
                                    )
                                }
                                Text(
                                    text = timestamp,
                                    color = Color.White.copy(alpha = 0.42f),
                                    fontSize = 10.sp,
                                )
                            }
                        }
                    }
                    // Reactions float under the bubble (Telegram-style).
                    if (message.reactions.isNotEmpty() || onReact != null) {
                        Spacer(Modifier.height(4.dp))
                        ChatReactionRow(
                            reactions = message.reactions,
                            canReact = onReact != null,
                            onToggle = { onReact?.invoke(it) },
                            onAdd = if (onReact != null) {
                                { showMessageMenu = true }
                            } else null,
                        )
                    }
                }
            }

            if (isMine) {
                Spacer(Modifier.size(8.dp))
                if (showAvatar) {
                    ChatDecoratedAvatar(
                        avatarUrl = message.effectiveAvatarUrl,
                        frameUrl = message.avatarFrameUrl,
                        outerFrameUrl = message.avatarOuterUrl,
                        modifier = Modifier.clickable(onClick = onProfileClick),
                        avatarSize = 36.dp,
                        contentDescription = message.username,
                        userId = message.userId,
                        playVideo = true,
                        animateFrames = true,
                    )
                } else {
                    // Invisible spacer to keep bubble alignment consistent
                    Spacer(Modifier.size(36.dp))
                }
            }
        }
    }
}

@Composable
private fun ModernMessageActionSheet(
    onDismiss: () -> Unit,
    onReact: ((String) -> Unit)?,
    onReply: (() -> Unit)?,
    onPin: (() -> Unit)?,
    onDelete: (() -> Unit)?,
    onCopy: (() -> Unit)?,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = null,
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                onReact?.let { react ->
                    Text(
                        "React",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CHAT_REACTION_EMOJIS.forEach { emoji ->
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .clickable {
                                        react(emoji)
                                        onDismiss()
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(emoji, fontSize = 22.sp)
                            }
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    onReply?.let {
                        ModernSheetAction(
                            icon = Icons.AutoMirrored.Filled.Reply,
                            label = "Reply",
                            tint = AppColors.accent,
                        ) {
                            onDismiss()
                            it()
                        }
                    }
                    onCopy?.let {
                        ModernSheetAction(
                            icon = Icons.Default.ContentCopy,
                            label = "Copy text",
                            tint = Color.White,
                        ) {
                            onDismiss()
                            it()
                        }
                    }
                    onPin?.let {
                        ModernSheetAction(
                            icon = Icons.Default.PushPin,
                            label = "Pin message",
                            tint = Color(0xFFBF80FF),
                        ) {
                            onDismiss()
                            it()
                        }
                    }
                    onDelete?.let {
                        ModernSheetAction(
                            icon = Icons.Default.Delete,
                            label = "Delete",
                            tint = Color(0xFFEF4444),
                        ) {
                            onDismiss()
                            it()
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = Color.White.copy(alpha = 0.65f))
            }
        },
        containerColor = Color(0xFF1A1A22),
        shape = RoundedCornerShape(20.dp),
    )
}

@Composable
private fun ModernSheetAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .background(Color.White.copy(alpha = 0.05f))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Text(label, color = tint, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ChatReactionRow(
    reactions: List<com.r3ap3redit.anisurgex.data.models.ChatReaction>,
    canReact: Boolean,
    onToggle: (String) -> Unit,
    onAdd: (() -> Unit)?,
) {
    if (reactions.isEmpty() && onAdd == null) return
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xCC121218))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
            .padding(horizontal = 4.dp, vertical = 3.dp),
    ) {
        reactions.forEach { reaction ->
            val selected = reaction.reactedByMe
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (selected) AppColors.accent.copy(alpha = 0.32f)
                        else Color.Transparent,
                    )
                    .border(
                        1.dp,
                        if (selected) AppColors.accent.copy(alpha = 0.75f)
                        else Color.Transparent,
                        RoundedCornerShape(16.dp),
                    )
                    .then(
                        if (canReact) Modifier.clickable { onToggle(reaction.emoji) }
                        else Modifier,
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(reaction.emoji, fontSize = 14.sp)
                if (reaction.count > 0) {
                    Spacer(Modifier.width(4.dp))
                    Text(
                        reaction.count.toString(),
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
        if (onAdd != null && reactions.size < CHAT_REACTION_EMOJIS.size) {
            Icon(
                Icons.Default.AddReaction,
                contentDescription = "Add reaction",
                tint = Color.White.copy(alpha = 0.55f),
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onAdd)
                    .padding(5.dp),
            )
        }
    }
}

@Composable
private fun ReplyComposerBanner(
    parent: ChatMessage,
    onCancel: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        AppColors.accent.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.06f),
                    ),
                ),
            )
            .border(1.dp, AppColors.accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            Icons.AutoMirrored.Filled.Reply,
            contentDescription = null,
            tint = AppColors.accent,
            modifier = Modifier.size(18.dp),
        )
        Box(
            Modifier
                .width(3.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(AppColors.accent),
        )
        Column(Modifier.weight(1f)) {
            Text(
                "Replying to ${parent.username.ifBlank { "message" }}",
                color = AppColors.accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                parent.body.ifBlank {
                    when {
                        parent.metadata.sticker != null -> "Sticker"
                        parent.metadata.image != null -> "Photo"
                        parent.metadata.anime != null -> parent.metadata.anime?.title ?: "Anime"
                        else -> "Message"
                    }
                },
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onCancel, modifier = Modifier.size(34.dp)) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Cancel reply",
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun ChatReplyQuote(
    username: String,
    body: String,
    accent: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.32f))
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(start = 0.dp, end = 10.dp, top = 0.dp, bottom = 0.dp),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(3.dp)
                .height(40.dp)
                .background(accent.copy(alpha = 0.95f)),
        )
        Column(
            Modifier
                .weight(1f)
                .padding(horizontal = 10.dp, vertical = 7.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Reply,
                    contentDescription = null,
                    tint = accent.copy(alpha = 0.9f),
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    username.ifBlank { "User" },
                    color = accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                body.ifBlank { "Original message" },
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp,
            )
        }
    }
}

@Composable
private fun PendingChatImageChip(
    pick: ChatImagePick,
    onRemove: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .border(1.dp, AppColors.accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(start = 10.dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            Icons.Default.Image,
            contentDescription = null,
            tint = AppColors.accent,
            modifier = Modifier.size(18.dp),
        )
        Column(Modifier.weight(1f)) {
            Text(
                pick.fileName.ifBlank { "Image attached" },
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            Text(
                formatChatImageBytes(pick.sizeBytes),
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 11.sp,
            )
        }
        IconButton(
            onClick = onRemove,
            modifier = Modifier.size(30.dp),
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Remove image",
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun ChatImageAttachmentView(
    image: ChatImageAttachment,
    onClick: () -> Unit,
) {
    if (image.url.isBlank()) return
    AsyncImage(
        model = image.url,
        contentDescription = image.fileName ?: "Chat image",
        modifier = Modifier
            .widthIn(max = 220.dp)
            .heightIn(min = 96.dp, max = 180.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
        contentScale = ContentScale.Fit,
    )
}

@Composable
private fun FullScreenChatImagePreview(
    image: ChatImageAttachment,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var isSaving by remember { mutableStateOf(false) }
    var saveMessage by remember { mutableStateOf<String?>(null) }

    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1f, 5f)
                        offsetX += pan.x
                        offsetY += pan.y
                    }
                }
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    translationX = offsetX
                    translationY = offsetY
                },
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = image.url,
                contentDescription = image.fileName ?: "Chat image",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures {
                        if (scale.compareTo(1.01f) <= 0) {
                            onDismiss()
                        } else {
                            scale = 1f
                            offsetX = 0f
                            offsetY = 0f
                        }
                    }
                },
        )

        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .background(Color.Black.copy(alpha = 0.5f), CircleShape),
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Close",
                tint = Color.White,
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black.copy(alpha = 0.62f))
                .clickable(enabled = !isSaving) {
                    scope.launch {
                        isSaving = true
                        saveMessage = null
                        try {
                            val response = com.r3ap3redit.anisurgex.AppComponent.httpClient.get(image.url)
                            val bytes = response.body<ByteArray>()
                            val safeName = image.fileName
                                ?.substringBeforeLast('.')
                                ?.take(50)
                                ?.replace(Regex("[^a-zA-Z0-9 ]"), "")
                                ?.trim()
                                ?.ifBlank { null }
                                ?: "chat-image"
                            val extension = image.fileName
                                ?.substringAfterLast('.', "")
                                ?.takeIf { it.length in 2..5 }
                                ?: "jpg"
                            val fileName =
                                "$safeName-${kotlinx.datetime.Clock.System.now().toEpochMilliseconds()}.$extension"
                            val dir = com.r3ap3redit.anisurgex.utils.getDownloadsDirectory()
                            val imagesDir = "$dir/Images"
                            com.r3ap3redit.anisurgex.platform.KmpFileSystem.createDirectories(imagesDir)
                            com.r3ap3redit.anisurgex.platform.KmpFileSystem.write(
                                "$imagesDir/$fileName",
                                bytes,
                            )
                            saveMessage = "Saved to $imagesDir"
                        } catch (e: Exception) {
                            e.printStackTrace()
                            saveMessage = "Failed to save image"
                        } finally {
                            isSaving = false
                        }
                    }
                }
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(
                    Icons.Default.Download,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = saveMessage ?: "Save Image",
                color = Color.White,
                fontSize = 14.sp,
            )
        }
    }
}

private fun formatChatImageBytes(bytes: Long): String =
    if (bytes >= 1024 * 1024) {
        "${(bytes / (1024f * 1024f)).let { kotlin.math.round(it * 10) / 10 }} MB"
    } else {
        "${(bytes / 1024f).let { kotlin.math.round(it).toInt().coerceAtLeast(1) }} KB"
    }

@Composable
private fun PremiumChatBadge() {
    Text(
        text = "PRO",
        color = Color(0xFFFFD54F),
        fontSize = 9.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF2A2200))
            .border(1.dp, Color(0xFFFFD54F).copy(alpha = 0.38f), RoundedCornerShape(6.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp),
    )
}

@Composable
private fun StaffBadge() {
    Text(
        text = "STAFF",
        color = Color.White,
        fontSize = 9.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF1E40AF))
            .border(1.dp, Color(0xFF60A5FA).copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp),
    )
}



/**
 * Formats a chat message timestamp (ISO-8601) into the device's local time.
 * Shows "HH:mm" for today, "dd MMM, HH:mm" for older messages.
 */
private fun formatChatTimestamp(isoTimestamp: String): String {
    if (isoTimestamp.isBlank()) return ""
    return try {
        val localZone = TimeZone.currentSystemDefault()
        val instant = Instant.parse(isoTimestamp)
        val localDt = instant.toLocalDateTime(localZone)
        val now = kotlinx.datetime.Clock.System.now().toLocalDateTime(localZone)

        val hour = localDt.hour.toString().padStart(2, '0')
        val minute = localDt.minute.toString().padStart(2, '0')
        val time = "$hour:$minute"

        if (localDt.date == now.date) {
            time
        } else {
            val day = localDt.dayOfMonth
            val month = localDt.month.name.take(3).lowercase()
                .replaceFirstChar { it.uppercase() }
            "$day $month, $time"
        }
    } catch (_: Exception) {
        ""
    }
}

@Composable
private fun SurgeMentionSuggestion(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF241035))
            .border(1.dp, Color(0xFFBF80FF).copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            "@surge",
            color = Color(0xFFBF80FF),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            "Anisurge AI",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 12.sp,
        )
    }
}

private fun shouldShowSurgeSuggestion(draft: String): Boolean {
    val lastAt = draft.lastIndexOf('@')
    if (lastAt < 0) return false
    val token = draft.substring(lastAt)
    if (token.any { it.isWhitespace() }) return false
    return "@surge".startsWith(token.lowercase()) && token.lowercase() != "@surge"
}

data class SlashCommand(val trigger: String, val label: String, val description: String)

private val SLASH_COMMANDS = listOf(
    SlashCommand("/anime", "/anime", "Search and share an anime card"),
    SlashCommand("/donate", "/donate", "Support the project"),
)

private fun shouldShowCommandSuggestion(draft: String): Boolean {
    val trimmed = draft.trim()
    if (trimmed.equals("/", ignoreCase = true)) return true
    if (!trimmed.startsWith("/")) return false
    if (trimmed.contains(" ")) return false
    return false
}

@Composable
private fun CommandSuggestionRow(onCommand: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1C1C2E))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        for (cmd in SLASH_COMMANDS) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF2A2A3E))
                    .clickable { onCommand(cmd.trigger.removePrefix("/")) }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    cmd.label,
                    color = Color(0xFFBF80FF),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    cmd.description,
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ChatActionButtons(
    actions: List<ChatAction>,
    onActionClick: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        actions.filter { it.label.isNotBlank() && it.deeplink.isNotBlank() }.forEach { action ->
            OutlinedButton(
                onClick = { onActionClick(action.deeplink) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(action.label, fontSize = 12.sp, maxLines = 1)
            }
        }
    }
}

private fun markdownText(raw: String): AnnotatedString {
    val normalized = raw
        .replace("\r\n", "\n")
        .lines()
        .joinToString("\n") { line ->
            val trimmed = line.trimStart()
            when {
                trimmed.startsWith("- ") -> "• ${trimmed.drop(2)}"
                trimmed.startsWith("* ") -> "• ${trimmed.drop(2)}"
                else -> line
            }
        }

    return buildAnnotatedString {
        appendMarkdownInline(normalized)
    }
}

private fun AnnotatedString.Builder.appendMarkdownInline(text: String) {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", startIndex = i + 2)
                if (end > i + 2) {
                    val start = length
                    append(text.substring(i + 2, end))
                    addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, length)
                    i = end + 2
                } else {
                    append(text[i])
                    i++
                }
            }

            text[i] == '`' -> {
                val end = text.indexOf('`', startIndex = i + 1)
                if (end > i + 1) {
                    val start = length
                    append(text.substring(i + 1, end))
                    addStyle(SpanStyle(color = Color(0xFFFFD166)), start, length)
                    i = end + 1
                } else {
                    append(text[i])
                    i++
                }
            }

            text[i] == '*' -> {
                val end = text.indexOf('*', startIndex = i + 1)
                if (end > i + 1 && (i + 1 >= text.length || text[i + 1] != '*')) {
                    val start = length
                    append(text.substring(i + 1, end))
                    addStyle(SpanStyle(fontStyle = FontStyle.Italic), start, length)
                    i = end + 1
                } else {
                    append(text[i])
                    i++
                }
            }

            else -> {
                append(text[i])
                i++
            }
        }
    }
}

@Composable
private fun ChatAnimeCardView(
    anime: ChatAnimeCard,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AsyncImage(
            model = anime.imageUrl,
            contentDescription = anime.title,
            modifier = Modifier
                .width(58.dp)
                .height(82.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.White.copy(alpha = 0.08f)),
            contentScale = ContentScale.Crop,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                anime.title.ifBlank { "Anime" },
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
            )
            chatAnimeMetaLine(anime)?.let {
                Text(
                    it,
                    color = Color.White.copy(alpha = 0.62f),
                    fontSize = 11.sp,
                    maxLines = 1,
                )
            }
            val description = plainChatDescription(anime.description)
            if (description.isNotBlank()) {
                Text(
                    description,
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    maxLines = 3,
                )
            }
        }
    }
}

private fun buildExtensionInstallDeeplink(ext: ChatExtensionShare): String {
    val type = if (ext.type == "repo") "repo" else "source"
    val params = buildList {
        add("type=$type")
        if (ext.url.isNotBlank()) add("url=${Uri.encodeForQuery(ext.url)}")
        if (ext.name.isNotBlank()) add("name=${Uri.encodeForQuery(ext.name)}")
        ext.engine?.let { add("engine=${Uri.encodeForQuery(it)}") }
        ext.iconUrl?.takeIf { it.isNotBlank() }?.let { add("iconUrl=${Uri.encodeForQuery(it)}") }
        ext.version?.takeIf { it.isNotBlank() }?.let { add("version=${Uri.encodeForQuery(it)}") }
        ext.repoUrl?.takeIf { it.isNotBlank() }?.let { add("repoUrl=${Uri.encodeForQuery(it)}") }
    }.joinToString("&")
    return "anisurgex://extensions/install?$params"
}

@Composable
private fun ChatExtensionCardView(
    ext: ChatExtensionShare,
    onInstallClick: () -> Unit,
) {
    val isRepo = ext.type.equals("repo", ignoreCase = true)
    val accent = when (ext.engine?.uppercase()) {
        "ANIYOMI" -> Color(0xFF3F51B5)
        "CLOUDSTREAM" -> Color(0xFF42A5F5)
        "MANGAYOMI" -> Color(0xFFE53935)
        "SORA" -> Color(0xFF8D6E63)
        else -> AppColors.accent
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.30f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Icon area
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center,
        ) {
            if (!ext.iconUrl.isNullOrBlank()) {
                AsyncImage(
                    model = ext.iconUrl,
                    contentDescription = ext.name,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Icon(
                    Icons.Default.Extension,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Column(Modifier.weight(1f)) {
            Text(
                ext.name.ifBlank { if (isRepo) "Extension Repository" else "Extension" },
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                (if (isRepo) "Repository" else "Extension") + (ext.engine?.let { " · $it" } ?: ""),
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 11.sp,
                maxLines = 1,
            )
            if (ext.version?.isNotBlank() == true) {
                Text(
                    "v${ext.version}",
                    color = Color.White.copy(alpha = 0.45f),
                    fontSize = 10.sp,
                )
            }
        }

        Button(
            onClick = onInstallClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = accent,
                contentColor = Color.White,
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.height(32.dp),
        ) {
            Icon(Icons.Default.Download, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(if (isRepo) "Add Repo" else "Install", fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun AnimePickerDialog(
    query: String,
    results: List<AnimeItem>,
    isLoading: Boolean,
    error: String?,
    onQueryChange: (String) -> Unit,
    onSelect: (AnimeItem) -> Unit,
    onDismiss: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    AlertDialog(
        onDismissRequest = { focusManager.safeClearFocus(force = true); onDismiss() },
        containerColor = AppColors.surface,
        titleContentColor = Color.White,
        textContentColor = Color.White,
        title = { Text("Share anime") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search anime", color = Color.White.copy(alpha = 0.45f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = AppColors.accent,
                        focusedBorderColor = AppColors.accent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                    ),
                )

                if (error != null) {
                    Text(error, color = AppColors.error, fontSize = 12.sp)
                }

                Box(Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 390.dp)) {
                    when {
                        isLoading -> CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = Color.White,
                        )

                        results.isEmpty() -> Text(
                            "No results yet",
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 13.sp,
                            modifier = Modifier.align(Alignment.Center),
                        )

                        else -> LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(results) { anime ->
                                AnimePickerResultRow(
                                    anime = anime,
                                    onClick = { onSelect(anime) },
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}

@Composable
private fun AnimePickerResultRow(
    anime: AnimeItem,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = anime.imageUrl,
            contentDescription = anime.displayTitle,
            modifier = Modifier
                .width(48.dp)
                .height(68.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.White.copy(alpha = 0.08f)),
            contentScale = ContentScale.Crop,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                anime.displayTitle.ifBlank { anime.animeId },
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
            )
            val meta = listOfNotNull(
                anime.format.takeIf { it.isNotBlank() },
                anime.seasonYear?.toString(),
                anime.epCount?.let { "$it eps" },
            ).joinToString(" / ")
            if (meta.isNotBlank()) {
                Text(
                    meta,
                    color = Color.White.copy(alpha = 0.62f),
                    fontSize = 11.sp,
                    maxLines = 1,
                )
            }
            val description = plainChatDescription(anime.description)
            if (description.isNotBlank()) {
                Text(
                    description,
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    maxLines = 2,
                )
            }
        }
    }
}

private fun chatAnimeMetaLine(anime: ChatAnimeCard): String? {
    val pieces = listOfNotNull(
        anime.format?.takeIf { it.isNotBlank() },
        anime.year?.toString(),
        anime.episodes?.let { "$it eps" },
        anime.score?.let { "$it%" },
    )
    return pieces.joinToString(" / ").takeIf { it.isNotBlank() }
}

private fun plainChatDescription(raw: String): String {
    return raw
        .replace(Regex("<[^>]+>"), "")
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .trim()
        .take(180)
}
