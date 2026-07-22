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
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.AddReaction
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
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
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.PaddingValues
import com.r3ap3redit.anisurgex.platform.isDesktopPlatform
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

// ── Minimal chat palette (desktop + phone) ────────────────────────────────────
private val ChatBg = Color(0xFF0E0E12)
private val ChatSurface = Color(0xFF16161C)
private val ChatSurfaceElevated = Color(0xFF1E1E26)
private val ChatComposerBar = Color(0xFF14141A)
private val ChatBubbleMine = Color(0xFF5B5CF0)
private val ChatBubbleOther = Color(0xFF22222C)
/** Anisurge brand violet — primary accent for chat/admin (theme accent is white). */
private val ChatBrand = Color(0xFF6C5CE7)
private val ChatBrandDeep = Color(0xFF4E3FC9)
private val ChatHairline = Color.White.copy(alpha = 0.07f)
private val ChatOnline = Color(0xFF34C759)
private val ChatConnecting = Color(0xFFFFD60A)
private val ChatOffline = Color(0xFF8E8E93)
private val ChatError = Color(0xFFFF453A)
private val ChatProGold = Color(0xFFFFD60A)
private val ChatStaffBlue = Color(0xFF64D2FF)
private val ChatLabel = Color.White.copy(alpha = 0.94f)
private val ChatSecondary = Color.White.copy(alpha = 0.48f)
/** Desktop message column max width — room to breathe without stretching edge-to-edge. */
private val DesktopChatMaxWidth = 760.dp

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
    /** Local jump target when user taps a reply quote (not a deep-link). */
    var jumpToMessageId by remember { mutableStateOf<String?>(null) }
    /** True when the list is near the newest row and not in a mid-history context window. */
    var isNearLatest by remember { mutableStateOf(true) }
    var sendPulse by remember { mutableStateOf(false) }
    val chatScope = rememberCoroutineScope()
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

    // When ViewModel signals a fresh "open at latest" (reopen / first load), re-allow bottom jump.
    LaunchedEffect(state.openSeq) {
        if (state.openSeq > 0 && state.highlightMessageId == null) {
            didInitialScroll = false
        }
    }

    /** LazyColumn prepends a "load older" header when history can page up — adjust indices. */
    fun lazyIndexForMessage(messageIndex: Int): Int {
        val header = if (state.hasMoreOlder || state.isLoadingOlder) 1 else 0
        return (messageIndex + header).coerceAtLeast(0)
    }

    suspend fun scrollToLatest() {
        // Read live state — forceLatest may have replaced the composition-time list.
        val snap = viewModel.uiState.value
        if (snap.messages.isEmpty()) return
        val header = if (snap.hasMoreOlder || snap.isLoadingOlder) 1 else 0
        val target = (snap.messages.lastIndex + header).coerceAtLeast(0)
        listState.scrollToItem(target)
    }

    // Open / reopen → land on first unread if any, else newest.
    // Keyed on openSeq so exit→reopen always re-jumps even when the newest message id is unchanged.
    LaunchedEffect(
        state.openSeq,
        state.isLoading,
        state.highlightMessageId,
        state.firstUnreadMessageId,
        displayMessages.size,
    ) {
        if (state.isLoading || displayMessages.isEmpty()) return@LaunchedEffect
        if (state.highlightMessageId != null) {
            // Deep-link path handles scroll; don't mark ready until it does.
            return@LaunchedEffect
        }
        // openSeq == 0 only before first history load; still try after messages appear.
        if (didInitialScroll) return@LaunchedEffect
        // Settle layout then jump — never leave index 0 (that triggers loadOlder).
        snapshotFlow { listState.layoutInfo.totalItemsCount }
            .filter { it > 0 }
            .first()
        delay(16)
        val unreadId = state.firstUnreadMessageId
        val unreadIdx = unreadId?.let { id -> displayMessages.indexOfFirst { it.id == id } } ?: -1
        if (unreadIdx >= 0) {
            // Resume where the user left off (first unseen message).
            listState.scrollToItem(lazyIndexForMessage(unreadIdx))
            isNearLatest = false
        } else {
            scrollToLatest()
            viewModel.markAllChatSeen()
        }
        // Confirm we're not stuck at top before enabling load-older / auto-follow.
        delay(48)
        val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
        val lastItem = listState.layoutInfo.totalItemsCount - 1
        if (unreadIdx < 0 && lastVisible < lastItem - 2 && lastItem > 0) {
            scrollToLatest()
            delay(32)
        }
        didInitialScroll = true
    }

    // Stick to bottom for new messages when user is already near the latest.
    LaunchedEffect(displayMessages.lastOrNull()?.id, state.highlightMessageId) {
        if (!didInitialScroll || displayMessages.isEmpty()) return@LaunchedEffect
        if (state.highlightMessageId != null || highlightMessageId != null) return@LaunchedEffect
        val total = listState.layoutInfo.totalItemsCount
        val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
        val nearBottom = total <= 0 || lastVisible >= total - 3
        if (nearBottom) {
            scrollToLatest()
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
                // Preserve viewport after prepending older pages (header stays at 0).
                val header = if (state.hasMoreOlder || state.isLoadingOlder) 1 else 0
                val newIndex = (listState.firstVisibleItemIndex + added).coerceAtLeast(header)
                listState.scrollToItem(
                    newIndex,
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

    // Load older only when the user deliberately scrolls to the top — never on first open.
    LaunchedEffect(didInitialScroll, state.hasMoreOlder, state.isLoadingOlder) {
        if (!didInitialScroll) return@LaunchedEffect
        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }
            .distinctUntilChanged()
            .filter { (index, offset) ->
                !state.isLoadingOlder &&
                    state.hasMoreOlder &&
                    displayMessages.isNotEmpty() &&
                    // Header item only (index 0). Avoid index<=1 which fired while still settling.
                    index == 0 &&
                    offset < 48
            }
            .collect {
                viewModel.loadOlderMessages()
            }
    }

    // Keep this entirely out of composition. Reading visible rows as a composable state
    // invalidated the whole chat screen on every scroll tick, which made even an empty chat
    // feel sticky. Read receipts do not need to redraw anything.
    // Scrolling through messages marks them seen (no down-arrow required).
    LaunchedEffect(listState) {
        snapshotFlow {
            val ids = listState.layoutInfo.visibleItemsInfo
                .mapNotNull { info ->
                    // Prefer item keys (message ids); fall back to content type/index mapping.
                    (info.key as? String)?.takeIf { it.isNotBlank() && it != "load-older-header" }
                }
                .toSet()
            // Mark as soon as layout has items — don't wait for openSeq settle so
            // reading unread mid-list advances the watermark immediately.
            val ready = listState.layoutInfo.totalItemsCount > 0
            ready to ids
        }
            .distinctUntilChanged()
            .collect { (ready, ids) ->
                if (ready && ids.isNotEmpty()) {
                    viewModel.onVisibleMessagesChanged(ids)
                }
            }
    }

    // Track whether user is at the live latest (for scroll-to-bottom chip).
    LaunchedEffect(listState, state.hasMoreNewer, displayMessages.lastOrNull()?.id) {
        snapshotFlow {
            val total = listState.layoutInfo.totalItemsCount
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            val nearEnd = total <= 0 || lastVisible >= total - 2
            // Mid-history context (after jumping to an old reply) is never "at latest".
            nearEnd && !viewModel.uiState.value.hasMoreNewer
        }
            .distinctUntilChanged()
            .collect { isNearLatest = it }
    }

    // Scroll + flash a message by id (deep-link OR reply-quote tap).
    suspend fun scrollAndFlashMessage(targetId: String, fromDeepLink: Boolean) {
        if (targetId.isBlank()) return
        if (fromDeepLink) {
            snapshotFlow {
                val s = viewModel.uiState.value
                Triple(s.isLoading, s.needsAuth, s.messages.size)
            }
                .filter { (loading, needsAuth, count) -> !loading && !needsAuth && count > 0 }
                .first()
        }

        var idx = viewModel.uiState.value.messages.indexOfFirst { it.id == targetId }

        // In-list miss → load a context window around the target (handles very old replies).
        // Page-by-page loadOlder rarely reaches far-back messages and just "does nothing".
        if (idx < 0) {
            val loaded = viewModel.ensureMessageInWindow(targetId)
            idx = viewModel.uiState.value.messages.indexOfFirst { it.id == targetId }
            if (!loaded || idx < 0) {
                deepLinkChatLog("highlight miss id=$targetId (context unavailable)")
                if (fromDeepLink) viewModel.clearHighlightMessage()
                return
            }
        }

        deepLinkChatLog("highlight hit id=$targetId idx=$idx")
        didInitialScroll = true
        isNearLatest = false
        highlightMessageId = targetId
        snapshotFlow { listState.layoutInfo.totalItemsCount }
            .filter { it > 0 }
            .first()
        delay(16)
        val snap = viewModel.uiState.value
        val displayIdx = snap.messages.indexOfFirst { it.id == targetId }.takeIf { it >= 0 } ?: idx
        val header = if (snap.hasMoreOlder || snap.isLoadingOlder) 1 else 0
        val lazyIdx = (displayIdx + header).coerceAtLeast(0)
        listState.animateScrollToItem(lazyIdx)
        delay(450)
        highlightMessageId = null
        delay(140)
        highlightMessageId = targetId
        delay(1100)
        highlightMessageId = null
        if (fromDeepLink) viewModel.clearHighlightMessage()
    }

    // Deep-link / notification: wait until history is ready, then scroll + flash the message.
    // Key on highlightRequestId so a second notification for the same id still re-jumps.
    LaunchedEffect(state.highlightRequestId, state.highlightMessageId) {
        val targetId = state.highlightMessageId ?: return@LaunchedEffect
        if (state.highlightRequestId <= 0) return@LaunchedEffect
        scrollAndFlashMessage(targetId, fromDeepLink = true)
    }

    // Tap reply quote → jump to original message
    LaunchedEffect(jumpToMessageId) {
        val targetId = jumpToMessageId ?: return@LaunchedEffect
        scrollAndFlashMessage(targetId, fromDeepLink = false)
        jumpToMessageId = null
    }

    fun onScrollToLatestClick() {
        chatScope.launch {
            if (viewModel.uiState.value.hasMoreNewer) {
                // Mid-history after a reply jump — reload newest page.
                val seqBefore = viewModel.uiState.value.openSeq
                viewModel.jumpToLatest()
                snapshotFlow { viewModel.uiState.value.openSeq }
                    .filter { it > seqBefore }
                    .first()
                delay(40)
            }
            scrollToLatest()
            viewModel.markAllChatSeen()
            isNearLatest = true
        }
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

    var showStaffAdminSheet by remember { mutableStateOf(false) }

    if (showStaffAdminSheet) {
        StaffChatAdminSheet(
            notice = state.moderationNotice,
            currentSlowmode = state.slowmodeSeconds,
            currentAnnouncement = state.staffAnnouncement,
            entries = state.moderationEntries,
            listLoading = state.moderationListLoading,
            onLoadModeration = viewModel::loadModeration,
            onUnban = viewModel::unbanUser,
            onUntimeout = viewModel::clearTimeout,
            onDismiss = {
                showStaffAdminSheet = false
                viewModel.clearModerationNotice()
            },
            onSetSlowmode = viewModel::setSlowmode,
            onPurgeMessages = viewModel::purgeRecentMessages,
            onSetPinnedAnnouncement = viewModel::setPinnedAnnouncement,
            onTimeoutUser = viewModel::timeoutUser,
            onBanUser = viewModel::banUser,
        )
    }

    val isDesktopChat = isDesktopPlatform

    Box(Modifier.fillMaxSize()) {
        // Wallpaper on all platforms (desktop + phone)
        LiveChatBackground(desktop = isDesktopChat)

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                LiveChatTopBar(
                    roomName = state.roomName.ifBlank { "Community" },
                    connectionState = state.connectionState,
                    onlineCount = state.onlineCount,
                    announcementUnreadCount = announcementUnreadCount,
                    isStaff = state.isCurrentUserStaff,
                    onBack = onBack,
                    onAnnouncementsClick = onAnnouncementsClick,
                    onStaffAdminClick = { showStaffAdminSheet = true },
                    onExit = onExit,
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
                            modifier = Modifier
                                .padding(horizontal = 36.dp)
                                .widthIn(max = 360.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(ChatSurfaceElevated)
                                .border(1.dp, ChatHairline, RoundedCornerShape(16.dp))
                                .padding(horizontal = 28.dp, vertical = 32.dp),
                        ) {
                            Box(
                                Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(AppColors.accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Default.EmojiEmotions,
                                    contentDescription = null,
                                    tint = AppColors.accent,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "Join the conversation",
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Sign in with your Anisurge account to chat with the community.",
                                color = Color.White.copy(alpha = 0.55f),
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                            )
                            Spacer(Modifier.height(20.dp))
                            Button(
                                onClick = onSignIn,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AppColors.accent,
                                    contentColor = AppColors.onAccent,
                                ),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("Sign in", fontWeight = FontWeight.SemiBold)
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
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(
                                color = AppColors.accent,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "Loading chat…",
                                color = Color.White.copy(alpha = 0.45f),
                                fontSize = 13.sp,
                            )
                        }
                    }
                }

                else -> {
                    // ── Structured zones: [messages] / [composer] ─────────────────
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .imePadding()
                            .then(
                                if (!isDesktopChat) Modifier.navigationBarsPadding()
                                else Modifier,
                            ),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .then(
                                    if (isDesktopChat) {
                                        Modifier
                                            .widthIn(max = DesktopChatMaxWidth)
                                            .padding(horizontal = 20.dp, vertical = 0.dp)
                                    } else {
                                        Modifier
                                    },
                                ),
                        ) {
                            if (state.error != null) {
                                Text(
                                    state.error ?: "",
                                    color = AppColors.error,
                                    fontSize = 12.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = if (isDesktopChat) 4.dp else 16.dp, vertical = 8.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(AppColors.error.copy(alpha = 0.1f))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }

                            CompositionLocalProvider(LocalOverscrollFactory provides null) {
                                Column(modifier = Modifier.weight(1f)) {
                                    state.staffAnnouncement?.let { announcement ->
                                        ChatAnnouncementBanner(
                                            text = announcement,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    horizontal = if (isDesktopChat) 0.dp else 12.dp,
                                                    vertical = if (isDesktopChat) 6.dp else 4.dp,
                                                ),
                                        )
                                    }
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
                                                    .padding(
                                                        horizontal = if (isDesktopChat) 0.dp else 12.dp,
                                                        vertical = if (isDesktopChat) 8.dp else 4.dp,
                                                    ),
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .then(
                                                if (isDesktopChat) {
                                                    Modifier
                                                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                                        .background(ChatSurface.copy(alpha = 0.55f))
                                                        .border(
                                                            1.dp,
                                                            ChatHairline,
                                                            RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
                                                        )
                                                } else {
                                                    Modifier
                                                },
                                            ),
                                    ) {
                                        val lastMsgReadBy = remember(
                                            state.readReceipts,
                                            displayMessages.lastOrNull()?.id,
                                        ) {
                                            val lastMsg = displayMessages.lastOrNull()
                                            if (lastMsg != null) {
                                                state.readReceipts
                                                    .firstOrNull { it.messageId == lastMsg.id }
                                                    ?.readByUsername
                                            } else {
                                                null
                                            }
                                        }

                                        LazyColumn(
                                            state = listState,
                                            modifier = Modifier.fillMaxSize(),
                                            contentPadding = PaddingValues(
                                                start = if (isDesktopChat) 16.dp else 10.dp,
                                                end = if (isDesktopChat) 16.dp else 10.dp,
                                                // Bottom extra so last bubble clears composer/typing
                                                top = if (isDesktopChat) 10.dp else 6.dp,
                                                bottom = if (isDesktopChat) 12.dp else 10.dp,
                                            ),
                                            // Per-row topPadding handles group gaps; keep list spacing zero
                                            verticalArrangement = Arrangement.spacedBy(0.dp),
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
                                                                modifier = Modifier.size(16.dp),
                                                                color = Color.White.copy(alpha = 0.4f),
                                                                strokeWidth = 1.5.dp,
                                                            )
                                                        } else {
                                                            Text(
                                                                "Earlier messages",
                                                                color = Color.White.copy(alpha = 0.32f),
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.Medium,
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            if (displayMessages.isEmpty()) {
                                                item {
                                                    Column(
                                                        Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 56.dp, horizontal = 24.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                    ) {
                                                        Text(
                                                            "No messages yet",
                                                            color = Color.White.copy(alpha = 0.7f),
                                                            fontSize = 15.sp,
                                                            fontWeight = FontWeight.Medium,
                                                        )
                                                        Spacer(Modifier.height(6.dp))
                                                        Text(
                                                            "Be the first to say hi",
                                                            color = Color.White.copy(alpha = 0.38f),
                                                            fontSize = 13.sp,
                                                        )
                                                    }
                                                }
                                            } else {
                                                itemsIndexed(
                                                    displayMessages,
                                                    key = { _, msg -> msg.id },
                                                    contentType = { _, msg ->
                                                        var ct = if (msg.userId == state.currentUserId) 0 else 8
                                                        if (!msg.avatarFrameUrl.isNullOrBlank() ||
                                                            !msg.avatarOuterUrl.isNullOrBlank()
                                                        ) {
                                                            ct += 1
                                                        }
                                                        if (msg.metadata.sticker != null) ct += 2
                                                        if (msg.metadata.image != null) ct += 4
                                                        ct
                                                    },
                                                ) { index, message ->
                                                    val prevMessage = displayMessages.getOrNull(index - 1)
                                                    val nextMessage = displayMessages.getOrNull(index + 1)
                                                    val isFirstInGroup = prevMessage?.userId != message.userId
                                                    val isLastInGroup = nextMessage?.userId != message.userId
                                                    val showNewDivider =
                                                        state.firstUnreadMessageId != null &&
                                                            message.id == state.firstUnreadMessageId

                                                    Column(Modifier.fillMaxWidth()) {
                                                        if (showNewDivider) {
                                                            NewMessagesDivider(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .padding(vertical = 10.dp),
                                                            )
                                                        }
                                                        ChatMessageRow(
                                                            message = message,
                                                            isMine = message.userId == state.currentUserId,
                                                            showHeader = isFirstInGroup,
                                                            showAvatar = isLastInGroup,
                                                            isHighlighted = message.id == highlightMessageId,
                                                            knownStaff = state.knownStaffUsernames,
                                                            onProfileClick = { viewModel.showMemberProfile(message) },
                                                            onImageClick = { previewChatImage = it },
                                                            onActionClick = onAction,
                                                            onReply = if (!state.needsAuth) {
                                                                { viewModel.startReply(message) }
                                                            } else {
                                                                null
                                                            },
                                                            onReplyQuoteClick = { parentId ->
                                                                if (parentId.isNotBlank()) {
                                                                    jumpToMessageId = parentId
                                                                }
                                                            },
                                                            onDelete = if (state.isCurrentUserStaff) {
                                                                { viewModel.deleteMessage(message.id) }
                                                            } else {
                                                                null
                                                            },
                                                            onPin = if (state.isCurrentUserStaff) {
                                                                { viewModel.pinMessage(message.id, true) }
                                                            } else {
                                                                null
                                                            },
                                                            onReact = if (!state.needsAuth) {
                                                                { emoji -> viewModel.toggleReaction(message.id, emoji) }
                                                            } else {
                                                                null
                                                            },
                                                            readByUsername = if (index == displayMessages.lastIndex) {
                                                                lastMsgReadBy
                                                            } else {
                                                                null
                                                            },
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        if (state.typingUsers.isNotEmpty()) {
                                            TypingIndicatorOverlay(
                                                users = state.typingUsers,
                                                messages = displayMessages,
                                                modifier = Modifier
                                                    .align(Alignment.BottomStart)
                                                    .padding(start = 14.dp, end = 14.dp, bottom = 8.dp),
                                            )
                                        }

                                        // Floating Mention Jump Pill (top-right)
                                        androidx.compose.animation.AnimatedVisibility(
                                            visible = state.unreadMentionIds.isNotEmpty(),
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(
                                                    end = if (isDesktopChat) 14.dp else 12.dp,
                                                    top = 10.dp,
                                                ),
                                            enter = fadeIn(tween(180)) + scaleIn(
                                                initialScale = 0.85f,
                                                animationSpec = tween(180),
                                            ),
                                            exit = fadeOut(tween(140)) + scaleOut(
                                                targetScale = 0.85f,
                                                animationSpec = tween(140),
                                            ),
                                        ) {
                                            MentionJumpPill(
                                                count = state.unreadMentionIds.size,
                                                isStaff = state.isCurrentUserStaff,
                                                onClick = { viewModel.jumpToNextMention() },
                                            )
                                        }

                                        // Round or pill control to jump back to newest messages / unread count.
                                        androidx.compose.animation.AnimatedVisibility(
                                            visible = didInitialScroll && (!isNearLatest || state.hasMoreNewer || state.unreadCount > 0),
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(
                                                    end = if (isDesktopChat) 14.dp else 12.dp,
                                                    bottom = if (state.typingUsers.isNotEmpty()) 36.dp else 12.dp,
                                                ),
                                            enter = fadeIn(tween(160)) + scaleIn(
                                                initialScale = 0.82f,
                                                animationSpec = tween(160),
                                            ),
                                            exit = fadeOut(tween(120)) + scaleOut(
                                                targetScale = 0.82f,
                                                animationSpec = tween(120),
                                            ),
                                        ) {
                                            ScrollToLatestButton(
                                                unreadCount = state.unreadCount,
                                                onClick = { onScrollToLatestClick() },
                                            )
                                        }
                                    }
                                }
                            }

                            // ── Composer zone (fixed structure, minimal chrome) ──
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (isDesktopChat) {
                                            Modifier
                                                .clip(
                                                    RoundedCornerShape(
                                                        bottomStart = 12.dp,
                                                        bottomEnd = 12.dp,
                                                    ),
                                                )
                                                .background(ChatComposerBar)
                                                .border(
                                                    1.dp,
                                                    ChatHairline,
                                                    RoundedCornerShape(
                                                        bottomStart = 12.dp,
                                                        bottomEnd = 12.dp,
                                                    ),
                                                )
                                        } else {
                                            Modifier.background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color.Transparent,
                                                        Color.Black.copy(alpha = 0.55f),
                                                        Color.Black.copy(alpha = 0.78f),
                                                    ),
                                                ),
                                            )
                                        },
                                    )
                                    .padding(
                                        horizontal = if (isDesktopChat) 12.dp else 10.dp,
                                        vertical = if (isDesktopChat) 10.dp else 8.dp,
                                    ),
                            ) {
                                if (state.cooldownSecondsLeft > 0) {
                                    Text(
                                        "Slow mode · ${state.cooldownSecondsLeft}s",
                                        color = ChatError.copy(alpha = 0.9f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(start = 8.dp, bottom = 6.dp),
                                    )
                                }
                                state.replyingTo?.let { parent ->
                                    ReplyComposerBanner(
                                        parent = parent,
                                        onCancel = viewModel::cancelReply,
                                    )
                                    Spacer(Modifier.height(if (isDesktopChat) 8.dp else 6.dp))
                                }
                                if (shouldShowStaffSuggestion(state.draft) || shouldShowSurgeSuggestion(state.draft)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (shouldShowStaffSuggestion(state.draft)) {
                                            StaffMentionSuggestion(onClick = viewModel::insertStaffMention)
                                        }
                                        if (shouldShowSurgeSuggestion(state.draft)) {
                                            SurgeMentionSuggestion(onClick = viewModel::insertSurgeMention)
                                        }
                                    }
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
                                        .clip(RoundedCornerShape(if (isDesktopChat) 14.dp else 22.dp))
                                        .background(
                                            if (isDesktopChat) ChatSurfaceElevated
                                            else Color(0xF222222A),
                                        )
                                        .border(
                                            0.5.dp,
                                            Color.White.copy(alpha = if (isDesktopChat) 0.08f else 0.12f),
                                            RoundedCornerShape(if (isDesktopChat) 14.dp else 22.dp),
                                        )
                                        .padding(
                                            start = 2.dp,
                                            end = 4.dp,
                                            top = if (isDesktopChat) 4.dp else 2.dp,
                                            bottom = if (isDesktopChat) 4.dp else 2.dp,
                                        ),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (state.canSendChatImages) {
                                        IconButton(
                                            onClick = pickChatImage,
                                            enabled = !state.isSending && state.cooldownSecondsLeft == 0,
                                            modifier = Modifier.size(if (isDesktopChat) 36.dp else 34.dp),
                                        ) {
                                            Icon(
                                                Icons.Default.Image,
                                                contentDescription = "Attach image",
                                                tint = ChatSecondary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            stickerPickerOpen = true
                                            viewModel.loadStickers()
                                        },
                                        enabled = !state.isSending && state.cooldownSecondsLeft == 0,
                                        modifier = Modifier.size(if (isDesktopChat) 36.dp else 34.dp),
                                    ) {
                                        Icon(
                                            Icons.Default.EmojiEmotions,
                                            contentDescription = "Stickers",
                                            tint = ChatSecondary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    val draftEnabled = !state.isSending
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = if (isDesktopChat) 40.dp else 36.dp)
                                            .padding(horizontal = 6.dp, vertical = 8.dp),
                                        contentAlignment = Alignment.CenterStart,
                                    ) {
                                        if (state.draft.isEmpty()) {
                                            Text(
                                                if (state.replyingTo != null) "Reply…" else "Message",
                                                color = Color.White.copy(alpha = 0.28f),
                                                fontSize = 15.sp,
                                            )
                                        }
                                        BasicTextField(
                                            value = state.draft,
                                            onValueChange = viewModel::onDraftChange,
                                            modifier = Modifier.fillMaxWidth(),
                                            enabled = draftEnabled,
                                            textStyle = TextStyle(
                                                color = ChatLabel,
                                                fontSize = 15.sp,
                                                lineHeight = 20.sp,
                                            ),
                                            cursorBrush = SolidColor(ChatBubbleMine),
                                            maxLines = 4,
                                        )
                                    }
                                    val canSend = (state.draft.isNotBlank() || state.pendingImage != null) &&
                                        !state.isSending &&
                                        state.cooldownSecondsLeft == 0
                                    IconButton(
                                        onClick = { viewModel.sendMessage() },
                                        enabled = canSend,
                                        modifier = Modifier
                                            .size(if (isDesktopChat) 34.dp else 32.dp)
                                            .clip(CircleShape)
                                            .graphicsLayer {
                                                scaleX = sendScale
                                                scaleY = sendScale
                                                rotationZ = sendRotation
                                            }
                                            .background(
                                                if (canSend) ChatBubbleMine
                                                else Color.White.copy(alpha = 0.08f),
                                            ),
                                    ) {
                                        if (state.isSending) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(14.dp),
                                                color = Color.White,
                                                strokeWidth = 1.5.dp,
                                            )
                                        } else {
                                            Icon(
                                                Icons.AutoMirrored.Filled.Send,
                                                contentDescription = "Send",
                                                tint = if (canSend) Color.White
                                                else Color.White.copy(alpha = 0.25f),
                                                modifier = Modifier.size(15.dp),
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
private fun LiveChatTopBar(
    roomName: String,
    connectionState: LiveChatConnectionState,
    onlineCount: Int,
    announcementUnreadCount: Int,
    isStaff: Boolean = false,
    onBack: () -> Unit,
    onAnnouncementsClick: () -> Unit,
    onStaffAdminClick: () -> Unit = {},
    onExit: () -> Unit,
) {
    val statusColor = when (connectionState) {
        LiveChatConnectionState.Connected -> ChatOnline
        LiveChatConnectionState.Connecting -> ChatConnecting
        LiveChatConnectionState.Disconnected -> ChatOffline
        LiveChatConnectionState.Error -> ChatError
    }
    val statusLabel = when (connectionState) {
        LiveChatConnectionState.Connected ->
            if (onlineCount > 0) "$onlineCount online" else "Online"
        LiveChatConnectionState.Connecting -> "Connecting"
        LiveChatConnectionState.Disconnected -> "Offline"
        LiveChatConnectionState.Error -> "Reconnecting"
    }

    // Toolbar — desktop: left-aligned title (app chrome); phone: centered under status bar
    Column(
        Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
    ) {
        if (isDesktopPlatform) {
            // Small drag margin only — the window controls are in-flow in the row below,
            // so a tall spacer here just created a dead gap under the title.
            Spacer(Modifier.fillMaxWidth().height(8.dp))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isDesktopPlatform) ChatSurface.copy(alpha = 0.92f)
                    else Color.Black.copy(alpha = 0.42f),
                )
                .padding(
                    start = if (isDesktopPlatform) 14.dp else 4.dp,
                    // Window controls (min/max/close) are in-flow at the row end, so no
                    // large right reserve — that was leaving the controls ~110dp off the corner.
                    end = if (isDesktopPlatform) 8.dp else 4.dp,
                    top = if (isDesktopPlatform) 6.dp else 6.dp,
                    bottom = if (isDesktopPlatform) 6.dp else 6.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = ChatLabel,
                    modifier = Modifier.size(20.dp),
                )
            }
            if (isDesktopPlatform) {
                // Desktop: title + status left of center (clear structure with window controls)
                Column(
                    Modifier
                        .weight(1f)
                        .padding(start = 4.dp),
                ) {
                    Text(
                        roomName,
                        color = ChatLabel,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.2).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 2.dp),
                    ) {
                        Box(
                            Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(statusColor),
                        )
                        Text(
                            statusLabel,
                            color = ChatSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            } else {
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        roomName,
                        color = ChatLabel,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.2).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.padding(top = 1.dp),
                    ) {
                        Box(
                            Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(statusColor),
                        )
                        Text(
                            statusLabel,
                            color = ChatSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
            Box(modifier = Modifier.size(40.dp)) {
                IconButton(
                    onClick = onAnnouncementsClick,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Icon(
                        Icons.Default.Notifications,
                        contentDescription = "Announcements",
                        tint = ChatSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                if (announcementUnreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 6.dp, end = 6.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(ChatError),
                    )
                }
            }
            if (isStaff) {
                IconButton(
                    onClick = onStaffAdminClick,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        Icons.Default.Security,
                        contentDescription = "Staff Chat Admin Panel",
                        tint = Color(0xFFFFD60A),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            if (isDesktopPlatform) {
                com.r3ap3redit.anisurgex.platform.WindowManagementButtons(
                    onClose = onExit,
                )
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(ChatHairline),
        )
    }
}

@Composable
private fun LiveChatBackground(desktop: Boolean = false) {
    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(Res.drawable.chat_bg),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        // Dim wallpaper so bubbles stay readable; desktop slightly lighter so art shows through.
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (desktop) 0.62f else 0.78f)),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF0A0A0C).copy(alpha = if (desktop) 0.35f else 0.55f),
                            Color(0xFF0A0A0C).copy(alpha = if (desktop) 0.52f else 0.72f),
                            Color(0xFF0A0A0C).copy(alpha = if (desktop) 0.72f else 0.88f),
                        ),
                    ),
                ),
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
        Box(Modifier.size(width = 32.dp, height = 32.dp)) {
            shown.forEachIndexed { index, user ->
                val avatarUrl = avatarByUserId[user.userId]
                val offsetX = (index * 9).dp
                Box(
                    Modifier
                        .padding(start = offsetX)
                        .size(26.dp)
                        .align(Alignment.BottomStart)
                        .clip(CircleShape)
                        .background(ChatSurfaceElevated)
                        .border(1.5.dp, ChatSurface, CircleShape),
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

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(ChatBubbleOther.copy(alpha = 0.95f))
                .padding(horizontal = 12.dp, vertical = 9.dp),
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
                    color = Color.White.copy(alpha = 0.4f),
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
    // Static dots — infinite bounce animations jank the chat list on desktop under load.
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.7f)),
            )
        }
    }
}

/** Staff broadcast announcement banner (set via the admin panel). */
@Composable
private fun ChatAnnouncementBanner(
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        AppColors.accent.copy(alpha = 0.22f),
                        AppColors.accent.copy(alpha = 0.08f),
                    )
                )
            )
            .border(1.dp, AppColors.accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Icon(
            Icons.Default.Campaign,
            contentDescription = "Announcement",
            tint = AppColors.accent,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 18.sp,
        )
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
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(0.5.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Default.PushPin,
            contentDescription = null,
            tint = ChatSecondary,
            modifier = Modifier.size(13.dp),
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Pinned · ${pinned.username}",
                color = ChatSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = pinned.body.take(140),
                color = ChatLabel.copy(alpha = 0.88f),
                fontSize = 13.sp,
                lineHeight = 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (isStaff) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(28.dp),
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Unpin",
                    tint = ChatSecondary,
                    modifier = Modifier.size(14.dp),
                )
            }
        } else {
            TextButton(
                onClick = onDismissForMe,
                modifier = Modifier.height(28.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) {
                Text(
                    "Hide",
                    color = ChatSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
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
    knownStaff: Set<String> = emptySet(),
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
    val bubbleColor = if (isMine) ChatBubbleMine else ChatBubbleOther
    val accent = remember(message.userId, isMine) { chatAccentColor(message.userId, isMine) }
    val timestamp = remember(message.createdAt) { formatChatTimestamp(message.createdAt) }
    val renderedBody = remember(message.body, knownStaff) { markdownText(message.body, knownStaff) }
    // Group spacing: clear break between authors, tight stack within a run
    val topPadding = when {
        showHeader && isDesktopPlatform -> 10.dp
        showHeader -> 11.dp
        isDesktopPlatform -> 1.5.dp
        else -> 1.dp
    }
    val avatarSize = if (isDesktopPlatform) 26.dp else 24.dp
    val avatarGutter = avatarSize + 6.dp // avatar + gap; keep bubble column aligned

    val highlightBorder = if (isHighlighted) {
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(ChatBubbleMine.copy(alpha = 0.12f))
            .border(1.dp, ChatBubbleMine.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
    } else {
        Modifier
    }

    var showMessageMenu by remember { mutableStateOf(false) }
    val canOpenOptions =
        onReply != null || onDelete != null || onPin != null || onReact != null || message.body.isNotBlank()

    // Desktop has no touch long-press, so reveal a quick React/Reply/More bar on hover.
    val hoverInteraction = remember { MutableInteractionSource() }
    val isRowHovered by hoverInteraction.collectIsHoveredAsState()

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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .hoverable(hoverInteraction)
            .then(rowModifier)
            .then(highlightBorder)
            .padding(top = topPadding)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Top,
        ) {
            if (!isMine) {
                if (showAvatar) {
                    ChatDecoratedAvatar(
                        avatarUrl = message.effectiveAvatarUrl,
                        frameUrl = message.avatarFrameUrl,
                        outerFrameUrl = message.avatarOuterUrl,
                        modifier = Modifier.clickable(onClick = onProfileClick),
                        avatarSize = avatarSize,
                        contentDescription = message.username,
                        userId = message.userId,
                        // List rows: never mount N× MPV/ExoPlayer — that crashes desktop libmpv
                        // (queue_dtor) and janks scroll. Profile sheet can play video.
                        playVideo = false,
                        animateFrames = true,
                    )
                    Spacer(Modifier.width(6.dp))
                } else {
                    Spacer(Modifier.width(avatarGutter))
                }
            }

            // Desktop: wider readable bubbles within the structured column
            val bubbleMaxWidth = if (isDesktopPlatform) 480.dp else 320.dp
            val headerMaxWidth = if (isDesktopPlatform) 460.dp else 300.dp
            Column(
                modifier = Modifier.widthIn(max = bubbleMaxWidth),
                horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
            ) {
                val stickerOnly = message.body.isBlank() &&
                        message.metadata.sticker != null &&
                        message.metadata.anime == null &&
                        message.metadata.actions.isEmpty()
                if (showHeader && !isMine) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = headerMaxWidth)
                            .padding(bottom = 2.dp, start = 1.dp, end = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        ChatUsernameLabel(
                            message = message,
                            isMine = isMine,
                            modifier = Modifier.weight(1f, fill = false),
                            fontSize = if (isDesktopPlatform) 12.sp else 11.5.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        // Soft chips hug the name — BOT → STAFF → PRO → Lv
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (message.effectiveIsBot) {
                                com.r3ap3redit.anisurgex.ui.BotBadge(compact = true)
                            }
                            if (message.isStaff && !message.effectiveIsBot) {
                                com.r3ap3redit.anisurgex.ui.StaffBadge(compact = true)
                            }
                            if (message.effectivePremium && !message.effectiveIsBot) {
                                com.r3ap3redit.anisurgex.ui.ProBadge(compact = true)
                            }
                            if (!message.effectiveIsBot && message.level >= 1) {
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
                    }
                }
                if (stickerOnly) {
                    Column(
                        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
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
                            color = ChatSecondary,
                            fontSize = 10.sp,
                        )
                        if (message.reactions.isNotEmpty()) {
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
                    // Soft tail — slightly tighter corners for denser history
                    val r = if (isDesktopPlatform) 12.dp else 14.dp
                    val tail = if (isDesktopPlatform) 4.dp else 5.dp
                    val bubbleShape = RoundedCornerShape(
                        topStart = r,
                        topEnd = r,
                        bottomStart = if (isMine) r else tail,
                        bottomEnd = if (isMine) tail else r,
                    )
                    val bubbleCardModifier = if (isMine) {
                        Modifier
                            .clip(bubbleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF343862), Color(0xFF282A4A))
                                )
                            )
                            .border(1.dp, Color(0xFF5E639B).copy(alpha = 0.45f), bubbleShape)
                    } else {
                        Modifier
                            .clip(bubbleShape)
                            .background(ChatBubbleOther)
                            .border(1.dp, Color.White.copy(alpha = 0.08f), bubbleShape)
                    }
                    val isCompactSingleLine = message.replyTo == null &&
                            message.metadata.image == null &&
                            message.metadata.anime == null &&
                            message.metadata.extension == null &&
                            message.metadata.actions.isEmpty() &&
                            message.metadata.sticker == null &&
                            !message.body.contains('\n') &&
                            message.body.length <= 40

                    val finalBubbleCardModifier = if (canOpenOptions) {
                        bubbleCardModifier
                            .pointerInput(message.id) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                                            showMessageMenu = true
                                        }
                                    }
                                }
                            }
                            .combinedClickable(
                                onLongClick = { showMessageMenu = true },
                                onClick = {},
                            )
                    } else bubbleCardModifier

                    Box(
                        finalBubbleCardModifier
                            .width(IntrinsicSize.Max)
                            .padding(
                                horizontal = if (isDesktopPlatform) 11.dp else 12.dp,
                                vertical = if (isDesktopPlatform) 7.dp else 8.dp,
                            ),
                    ) {
                        if (isCompactSingleLine) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                Text(
                                    renderedBody,
                                    color = Color.White,
                                    fontSize = if (isDesktopPlatform) 14.sp else 14.5.sp,
                                    lineHeight = if (isDesktopPlatform) 19.sp else 20.sp,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier.padding(bottom = 1.dp),
                                ) {
                                    if (isMine && readByUsername != null) {
                                        Text(
                                            text = "Read",
                                            color = Color.White.copy(alpha = 0.55f),
                                            fontSize = 9.sp,
                                        )
                                    }
                                    Text(
                                        text = timestamp,
                                        color = Color.White.copy(alpha = if (isMine) 0.5f else 0.38f),
                                        fontSize = 9.sp,
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                message.replyTo?.let { parent ->
                                    ChatReplyQuote(
                                        username = parent.username,
                                        body = parent.body.ifBlank { "Original message" },
                                        accent = if (isMine) Color.White.copy(alpha = 0.85f) else accent,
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
                                        fontSize = if (isDesktopPlatform) 14.sp else 14.5.sp,
                                        lineHeight = if (isDesktopPlatform) 19.sp else 20.sp,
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
                                // Timestamp sits inside bubble, bottom-right
                                Row(
                                    modifier = Modifier.align(Alignment.End),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (isMine && readByUsername != null) {
                                        Text(
                                            text = "Read",
                                            color = Color.White.copy(alpha = 0.55f),
                                            fontSize = 9.sp,
                                            modifier = Modifier.padding(end = 6.dp),
                                        )
                                    }
                                    Text(
                                        text = timestamp,
                                        color = Color.White.copy(alpha = if (isMine) 0.5f else 0.38f),
                                        fontSize = 9.sp,
                                    )
                                }
                            }
                        }
                    }
                    if (message.reactions.isNotEmpty()) {
                        Spacer(Modifier.height(3.dp))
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

            // Mine: small trailing inset so bubbles aren't flush to the edge
            if (isMine) {
                Spacer(Modifier.width(2.dp))
            }
        }

        // Quick actions sit BELOW the message (aligned to the bubble side, indented past
        // the avatar for others) — same pill UI, hover-revealed on desktop.
        if (isDesktopPlatform && isRowHovered && canOpenOptions) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = if (isMine) 0.dp else avatarGutter,
                        end = if (isMine) 2.dp else 0.dp,
                        top = 3.dp,
                    ),
                contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart,
            ) {
                QuickActionBar(
                    onReact = if (onReact != null) ({ showMessageMenu = true }) else null,
                    onReply = onReply,
                    onOptions = { showMessageMenu = true },
                )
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
    val mobileSheet = !isDesktopPlatform
    val sheetMax = if (mobileSheet) 340.dp else 300.dp
    val glass = Color(0xF214141C)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .then(if (mobileSheet) Modifier.navigationBarsPadding() else Modifier),
            contentAlignment = if (mobileSheet) Alignment.BottomCenter else Alignment.Center,
        ) {
            // Single unified card: reactions + actions + cancel
            Column(
                modifier = Modifier
                    .widthIn(min = 268.dp, max = sheetMax)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = if (mobileSheet) 18.dp else 0.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(glass)
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
            ) {
                onReact?.let { react ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                    ) {
                        Text(
                            "React",
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier.padding(start = 4.dp, bottom = 10.dp),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CHAT_REACTION_EMOJIS.take(7).forEach { emoji ->
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.06f))
                                        .clickable {
                                            react(emoji)
                                            onDismiss()
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(emoji, fontSize = 20.sp)
                                }
                            }
                        }
                    }
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.06f),
                        thickness = 0.5.dp,
                    )
                }

                val actions = buildList {
                    onReply?.let {
                        add(SheetAction(Icons.AutoMirrored.Filled.Reply, "Reply", Color(0xFF8B8CFF), false) {
                            onDismiss(); it()
                        })
                    }
                    onCopy?.let {
                        add(SheetAction(Icons.Default.ContentCopy, "Copy text", Color.White.copy(alpha = 0.9f), false) {
                            onDismiss(); it()
                        })
                    }
                    onPin?.let {
                        add(SheetAction(Icons.Default.PushPin, "Pin for everyone", Color(0xFFC4A0FF), false) {
                            onDismiss(); it()
                        })
                    }
                    onDelete?.let {
                        add(SheetAction(Icons.Default.Delete, "Delete", Color(0xFFFF5C5C), true) {
                            onDismiss(); it()
                        })
                    }
                }
                actions.forEachIndexed { index, action ->
                    ModernSheetAction(
                        icon = action.icon,
                        label = action.label,
                        tint = action.tint,
                        destructive = action.destructive,
                        showDivider = index < actions.lastIndex,
                        onClick = action.onClick,
                    )
                }

                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.06f),
                    thickness = 0.5.dp,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onDismiss)
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "Cancel",
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

private data class SheetAction(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String,
    val tint: Color,
    val destructive: Boolean,
    val onClick: () -> Unit,
)

@Composable
private fun ModernSheetAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    destructive: Boolean = false,
    showDivider: Boolean = false,
    onClick: () -> Unit,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(tint.copy(alpha = if (destructive) 0.16f else 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(17.dp))
            }
            Text(
                label,
                color = if (destructive) Color(0xFFFF6B6B) else Color.White.copy(alpha = 0.94f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
        }
        if (showDivider) {
            HorizontalDivider(
                color = Color.White.copy(alpha = 0.05f),
                thickness = 0.5.dp,
                modifier = Modifier.padding(start = 58.dp),
            )
        }
    }
}

@Composable
private fun ChatReactionRow(
    reactions: List<com.r3ap3redit.anisurgex.data.models.ChatReaction>,
    canReact: Boolean,
    onToggle: (String) -> Unit,
    onAdd: (() -> Unit)?,
) {
    if (reactions.isEmpty()) return
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0xE61C1C22))
            .border(0.5.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(999.dp))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 4.dp, vertical = 3.dp),
    ) {
        reactions.forEach { reaction ->
            val selected = reaction.reactedByMe
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (selected) AppColors.accent.copy(alpha = 0.22f)
                        else Color.White.copy(alpha = 0.06f),
                    )
                    .border(
                        0.5.dp,
                        if (selected) AppColors.accent.copy(alpha = 0.5f)
                        else Color.Transparent,
                        RoundedCornerShape(999.dp),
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
                        color = Color.White.copy(alpha = if (selected) 0.95f else 0.7f),
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    )
                }
            }
        }
        if (onAdd != null && reactions.size < CHAT_REACTION_EMOJIS.size) {
            Icon(
                Icons.Default.AddReaction,
                contentDescription = "Add reaction",
                tint = Color.White.copy(alpha = 0.45f),
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.06f))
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
                        AppColors.accent.copy(alpha = 0.16f),
                        Color(0xFF1C1C22).copy(alpha = 0.95f),
                    ),
                ),
            )
            .border(0.5.dp, AppColors.accent.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
            .padding(start = 0.dp, end = 4.dp, top = 0.dp, bottom = 0.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        Box(
            Modifier
                .width(3.dp)
                .height(48.dp)
                .background(AppColors.accent),
        )
        Icon(
            Icons.AutoMirrored.Filled.Reply,
            contentDescription = null,
            tint = AppColors.accent.copy(alpha = 0.9f),
            modifier = Modifier
                .padding(start = 10.dp)
                .size(16.dp),
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
            Text(
                "Replying to ${parent.username.ifBlank { "message" }}",
                color = AppColors.accent,
                fontSize = 11.sp,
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
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onCancel, modifier = Modifier.size(32.dp)) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Cancel reply",
                tint = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun NewMessagesDivider(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(Color(0xFF5B5CF0).copy(alpha = 0.45f)),
        )
        Text(
            "New messages",
            color = Color(0xFFA5B4FC),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.3.sp,
        )
        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(Color(0xFF5B5CF0).copy(alpha = 0.45f)),
        )
    }
}

/** Compact control to jump back to the newest messages or unread count. */
@Composable
private fun ScrollToLatestButton(
    unreadCount: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerShape = if (unreadCount > 0) RoundedCornerShape(20.dp) else CircleShape
    Box(
        modifier = modifier
            .clip(containerShape)
            .background(
                if (unreadCount > 0) AppColors.accent.copy(alpha = 0.94f)
                else Color(0xE61E1E28)
            )
            .border(
                1.dp,
                if (unreadCount > 0) AppColors.accent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.16f),
                containerShape
            )
            .clickable(onClick = onClick)
            .padding(
                horizontal = if (unreadCount > 0) 14.dp else 0.dp,
                vertical = if (unreadCount > 0) 8.dp else 0.dp,
            )
            .then(if (unreadCount == 0) Modifier.size(40.dp) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Scroll to latest",
                tint = if (unreadCount > 0) AppColors.onAccent else Color.White.copy(alpha = 0.92f),
                modifier = Modifier.size(20.dp),
            )
            if (unreadCount > 0) {
                Text(
                    text = if (unreadCount > 99) "99+ new messages" else "$unreadCount new message${if (unreadCount == 1) "" else "s"}",
                    color = AppColors.onAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

/** Desktop floating quick action bar on message bubbles. */
@Composable
private fun QuickActionBar(
    onReact: (() -> Unit)?,
    onReply: (() -> Unit)?,
    onOptions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pillShape = RoundedCornerShape(999.dp)
    Row(
        modifier = modifier
            .clip(pillShape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xF2242433), Color(0xF21A1A26))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.14f), pillShape)
            .padding(horizontal = 4.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onReact != null) {
            QuickAction(
                icon = Icons.Outlined.AddReaction,
                label = "React",
                onClick = onReact,
            )
        }
        if (onReply != null) {
            QuickAction(
                icon = Icons.AutoMirrored.Filled.Reply,
                label = "Reply",
                onClick = onReply,
            )
        }
        QuickAction(
            icon = Icons.Default.MoreHoriz,
            label = "More",
            onClick = onOptions,
        )
    }
}

@Composable
private fun QuickAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (hovered) ChatBrand.copy(alpha = 0.28f) else Color.Transparent)
            .hoverable(interaction)
            .clickable(onClick = onClick)
            .padding(7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (hovered) Color.White else Color.White.copy(alpha = 0.78f),
            modifier = Modifier.size(16.dp),
        )
    }
}

/** Floating pill to jump directly to unread mentions or @staff tags. */
@Composable
private fun MentionJumpPill(
    count: Int,
    isStaff: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor = if (isStaff) Color(0xFFFFD60A) else Color(0xFF818CF8)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xEE1A1A24))
            .border(1.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "@",
                    color = accentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = if (isStaff) "@staff ($count)" else "Mentions ($count)",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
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
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.28f))
            .clickable(onClick = onClick)
            .padding(start = 0.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(2.dp)
                .height(36.dp)
                .background(accent.copy(alpha = 0.85f)),
        )
        Column(
            Modifier
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            Text(
                username.ifBlank { "User" },
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                body.ifBlank { "Original message" },
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 15.sp,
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
            .background(ChatSurfaceElevated)
            .border(1.dp, ChatHairline, RoundedCornerShape(12.dp))
            .padding(start = 10.dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            Icons.Default.Image,
            contentDescription = null,
            tint = AppColors.accent.copy(alpha = 0.85f),
            modifier = Modifier.size(16.dp),
        )
        Column(Modifier.weight(1f)) {
            Text(
                pick.fileName.ifBlank { "Image attached" },
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
            Text(
                formatChatImageBytes(pick.sizeBytes),
                color = Color.White.copy(alpha = 0.4f),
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
                tint = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.size(15.dp),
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
private fun StaffMentionSuggestion(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF3B2E10))
            .border(1.dp, Color(0xFFFFD60A).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            "@staff",
            color = Color(0xFFFFD60A),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            "Notify All Staff",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 12.sp,
        )
    }
}

private fun shouldShowStaffSuggestion(draft: String): Boolean {
    // Only while the user is actively typing an @mention — not persistently.
    val lastAt = draft.lastIndexOf('@')
    if (lastAt < 0) return false
    val token = draft.substring(lastAt)
    if (token.any { it.isWhitespace() }) return false
    return "@staff".startsWith(token.lowercase())
}

@Composable
private fun SurgeMentionSuggestion(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ChatSurfaceElevated)
            .border(1.dp, AppColors.accent.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            "@surge",
            color = AppColors.accent,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            "Anisurge AI",
            color = Color.White.copy(alpha = 0.55f),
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
            .background(ChatSurfaceElevated)
            .border(1.dp, ChatHairline, RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        for (cmd in SLASH_COMMANDS) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .clickable { onCommand(cmd.trigger.removePrefix("/")) }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    cmd.label,
                    color = AppColors.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    cmd.description,
                    color = Color.White.copy(alpha = 0.4f),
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

private fun markdownText(raw: String, knownStaff: Set<String> = emptySet()): AnnotatedString {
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
        appendMarkdownInline(normalized, knownStaff)
    }
}

private fun AnnotatedString.Builder.appendMarkdownInline(text: String, knownStaff: Set<String> = emptySet()) {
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

            text[i] == '@' -> {
                var end = i + 1
                while (end < text.length && (text[end].isLetterOrDigit() || text[end] == '_' || text[end] == '-')) {
                    end++
                }
                if (end > i + 1) {
                    val handle = text.substring(i, end)
                    val username = handle.drop(1).lowercase()
                    val isStaffTag = handle.equals("@staff", ignoreCase = true) ||
                        handle.equals("@surge", ignoreCase = true) ||
                        username in knownStaff
                    val start = length
                    append(handle)
                    if (isStaffTag) {
                        addStyle(
                            SpanStyle(
                                color = Color(0xFFFFD60A),
                                fontWeight = FontWeight.Bold,
                                background = Color(0x3DFFD60A),
                            ),
                            start,
                            length,
                        )
                    } else {
                        addStyle(
                            SpanStyle(
                                color = Color(0xFF93C5FD),
                                fontWeight = FontWeight.SemiBold,
                                background = Color(0x333B82F6),
                            ),
                            start,
                            length,
                        )
                    }
                    i = end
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

/** Staff Chat Admin Panel Modal Sheet */
@Composable
private fun StaffChatAdminSheet(
    notice: String? = null,
    currentSlowmode: Int = 0,
    currentAnnouncement: String? = null,
    entries: List<com.r3ap3redit.anisurgex.data.models.ChatModerationEntry> = emptyList(),
    listLoading: Boolean = false,
    onLoadModeration: () -> Unit = {},
    onUnban: (String, String) -> Unit = { _, _ -> },
    onUntimeout: (String, String) -> Unit = { _, _ -> },
    onDismiss: () -> Unit,
    onSetSlowmode: (Int) -> Unit,
    onPurgeMessages: (Int) -> Unit,
    onSetPinnedAnnouncement: (String) -> Unit,
    onTimeoutUser: (String, Int, String) -> Unit,
    onBanUser: (String, String) -> Unit,
) {
    var selectedTab by remember { mutableStateOf(0) }
    var slowmodeSeconds by remember { mutableStateOf(currentSlowmode) }
    var purgeCountText by remember { mutableStateOf("10") }
    var announcementText by remember { mutableStateOf(currentAnnouncement ?: "") }
    var targetUsername by remember { mutableStateOf("") }
    var timeoutDurationText by remember { mutableStateOf("15") }
    var modReason by remember { mutableStateOf("") }

    // Refresh the active bans/timeouts list when the Restrictions tab is shown.
    LaunchedEffect(selectedTab) {
        if (selectedTab == 2) onLoadModeration()
    }

    val panelBg = Color(0xFF15151E)
    val fieldBg = Color(0xFF20212E)
    // Branded premium accent (the theme's AppColors.accent is white, which made
    // filled buttons render as blank white pills). Use the Anisurge violet.
    val accent = ChatBrand
    val danger = Color(0xFFFF5C5C)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        ),
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 300.dp, max = 440.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(panelBg)
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFFD60A).copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.Security,
                        contentDescription = null,
                        tint = Color(0xFFFFD60A),
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Staff Admin", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Community Chat moderation",
                        color = Color.White.copy(alpha = 0.45f),
                        fontSize = 11.5.sp,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.06f))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Confirmation notice
            if (!notice.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.14f))
                        .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                    Text(notice, color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                }
            }

            // Segmented tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0F0F17))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf("Room" to 0, "Users" to 1, "Restrictions" to 2).forEach { (label, idx) ->
                    val sel = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (sel) accent else Color.Transparent)
                            .clickable { selectedTab = idx }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            label,
                            color = if (sel) Color.White else Color.White.copy(alpha = 0.55f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                // ── Room controls ──
                Text("Slowmode", color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0 to "Off", 3 to "3s", 5 to "5s", 10 to "10s", 30 to "30s").forEach { (sec, label) ->
                        val sel = slowmodeSeconds == sec
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (sel) accent else fieldBg)
                                .clickable {
                                    slowmodeSeconds = sec
                                    onSetSlowmode(sec)
                                }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(label, color = if (sel) Color.White else Color.White.copy(alpha = 0.75f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                Text("Purge recent messages", color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminTextField(
                        value = purgeCountText,
                        onValueChange = { purgeCountText = it.filter { c -> c.isDigit() }.take(3) },
                        placeholder = "Count",
                        modifier = Modifier.weight(1f),
                        fieldBg = fieldBg,
                    )
                    AdminActionButton(
                        label = "Purge",
                        color = danger,
                        onClick = { onPurgeMessages(purgeCountText.toIntOrNull() ?: 10) },
                    )
                }

                Text("Pinned announcement", color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp)
                AdminTextField(
                    value = announcementText,
                    onValueChange = { announcementText = it },
                    placeholder = "Announcement text…",
                    modifier = Modifier.fillMaxWidth(),
                    fieldBg = fieldBg,
                )
                AdminActionButton(
                    label = if (announcementText.isBlank()) "Clear announcement" else "Post announcement",
                    color = accent,
                    onClick = { onSetPinnedAnnouncement(announcementText) },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else if (selectedTab == 1) {
                // ── User moderation ──
                Text("Target", color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp)
                AdminTextField(
                    value = targetUsername,
                    onValueChange = { targetUsername = it },
                    placeholder = "@username",
                    modifier = Modifier.fillMaxWidth(),
                    fieldBg = fieldBg,
                )
                AdminTextField(
                    value = modReason,
                    onValueChange = { modReason = it },
                    placeholder = "Reason (optional)",
                    modifier = Modifier.fillMaxWidth(),
                    fieldBg = fieldBg,
                )
                AdminTextField(
                    value = timeoutDurationText,
                    onValueChange = { timeoutDurationText = it.filter { c -> c.isDigit() }.take(4) },
                    placeholder = "Timeout minutes",
                    modifier = Modifier.fillMaxWidth(),
                    fieldBg = fieldBg,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AdminActionButton(
                        label = "Timeout",
                        color = Color(0xFFF5A623),
                        onClick = {
                            val mins = timeoutDurationText.toIntOrNull() ?: 15
                            onTimeoutUser(targetUsername.removePrefix("@"), mins, modReason)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    AdminActionButton(
                        label = "Ban",
                        color = danger,
                        onClick = { onBanUser(targetUsername.removePrefix("@"), modReason) },
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                // ── Restrictions: active bans / timeouts (managed list) ──
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Active restrictions",
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp,
                        modifier = Modifier.weight(1f),
                    )
                    if (listLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = accent,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onLoadModeration)
                                .padding(4.dp),
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Refresh",
                                tint = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
                if (entries.isEmpty() && !listLoading) {
                    Text(
                        "No active bans or timeouts.",
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 12.sp,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        entries.forEach { entry ->
                            ModerationListRow(
                                entry = entry,
                                fieldBg = fieldBg,
                                accent = accent,
                                onReverse = {
                                    if (entry.type == "ban") onUnban(entry.userId, entry.username)
                                    else onUntimeout(entry.userId, entry.username)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    fieldBg: Color = Color(0xFF20212E),
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(color = Color.White, fontSize = 13.5.sp),
        cursorBrush = SolidColor(AppColors.accent),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(fieldBg)
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 11.dp),
        decorationBox = { inner ->
            if (value.isEmpty()) {
                Text(placeholder, color = Color.White.copy(alpha = 0.35f), fontSize = 13.5.sp)
            }
            inner()
        },
    )
}

@Composable
private fun AdminActionButton(
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ModerationListRow(
    entry: com.r3ap3redit.anisurgex.data.models.ChatModerationEntry,
    fieldBg: Color,
    accent: Color,
    onReverse: () -> Unit,
) {
    val isBan = entry.type == "ban"
    val tagColor = if (isBan) Color(0xFFFF5C5C) else Color(0xFFF5A623)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(fieldBg)
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Type tag
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(tagColor.copy(alpha = 0.18f))
                .border(1.dp, tagColor.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
            Text(
                if (isBan) "BAN" else "MUTE",
                color = tagColor,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                entry.username.ifBlank { "User" },
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val sub = buildString {
                if (!isBan && entry.until != null) {
                    val mins = ((entry.until - kotlinx.datetime.Clock.System.now().toEpochMilliseconds()) / 60000).toInt()
                    append(if (mins > 0) "${mins}m left" else "expiring")
                }
                if (entry.reason.isNotBlank()) {
                    if (isNotEmpty()) append(" · ")
                    append(entry.reason)
                }
            }
            if (sub.isNotBlank()) {
                Text(
                    sub,
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(accent.copy(alpha = 0.16f))
                .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                .clickable(onClick = onReverse)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            Text(
                if (isBan) "Unban" else "Untimeout",
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
