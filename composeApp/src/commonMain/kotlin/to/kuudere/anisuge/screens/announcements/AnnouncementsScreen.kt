package com.r3ap3redit.anisurgex.screens.announcements

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.data.models.Announcement
import com.r3ap3redit.anisurgex.data.models.AnnouncementPoll
import com.r3ap3redit.anisurgex.platform.rememberChatImagePicker
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiChip
import com.r3ap3redit.anisurgex.ui.MizukiEmptyState
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.ProfileAvatar
import com.r3ap3redit.anisurgex.ui.AppToastCard
import com.r3ap3redit.anisurgex.ui.inferAppToastKind
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import com.r3ap3redit.anisurgex.ui.mizukiWindowClass
import com.r3ap3redit.anisurgex.ui.MizukiWindowClass
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import top.yukonga.miuix.kmp.squircle.SquircleDefaults
import top.yukonga.miuix.kmp.squircle.addSquircleRect
import com.r3ap3redit.anisurgex.screens.watch.LocalMizukiHazeState
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlin.time.Clock
import kotlin.time.Instant
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.AtSign
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.CirclePlay
import com.composables.icons.lucide.Gift
import com.composables.icons.lucide.Heart
import com.composables.icons.lucide.Image
import com.composables.icons.lucide.Megaphone
import com.composables.icons.lucide.MessageCircle
import com.composables.icons.lucide.Pin
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.Plus
import com.composables.icons.lucide.RefreshCw
import com.composables.icons.lucide.Trash2
import com.composables.icons.lucide.Tv
import com.composables.icons.lucide.X

private object MizukiNotifTokens {
    val CardBg: Color get() = AppColors.surface
    val Amber: Color get() = AppColors.accent
    val Primary: Color get() = AppColors.text
    val Secondary: Color get() = AppColors.textMuted
    val Muted: Color get() = AppColors.textDim
}

private data class NotifSquircleShape(val cornerRadius: Dp) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val radius = with(density) { cornerRadius.toPx() }
            .coerceAtMost(minOf(size.width, size.height) / 2f)
        val path = Path().apply {
            addSquircleRect(
                width = size.width,
                height = size.height,
                cornerRadius = radius,
                extension = SquircleDefaults.Extension,
                squircleEnabled = true,
            )
        }
        return Outline.Generic(path)
    }
}

@Composable
private fun notifHorizontalPad(): Dp {
    val width = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.width.toDp()
    }
    return when (mizukiWindowClass(width)) {
        MizukiWindowClass.Compact -> 16.dp
        MizukiWindowClass.Medium -> 20.dp
        MizukiWindowClass.Expanded -> 28.dp
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnnouncementsScreen(
    viewModel: AnnouncementsViewModel,
    onBack: () -> Unit,
    onWatchAnime: (String, Int) -> Unit = { _, _ -> },
    onOpenAnimeInfo: (String) -> Unit = {},
    onOpenChat: (String?) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsState()
    val uriHandler = LocalUriHandler.current
    val reduceMotion = rememberMizukiReduceMotion()
    val pickImage = rememberChatImagePicker(
        allowVideo = false,
        onResult = viewModel::uploadImage,
    )

    LaunchedEffect(Unit) {
        viewModel.load(force = false)
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.refreshStatus() }
    }

    state.toast?.let { toast ->
        LaunchedEffect(toast) {
            kotlinx.coroutines.delay(2400)
            viewModel.clearToast()
        }
    }

    if (state.composer.open) {
        AnnouncementComposerDialog(
            state = state.composer,
            saving = state.saving,
            reduceMotion = reduceMotion,
            onDismiss = viewModel::dismissComposer,
            onChange = viewModel::updateComposer,
            onPickImage = pickImage,
            onAddPollOption = viewModel::addPollOption,
            onRemovePollOption = viewModel::removePollOption,
            onPollOptionChange = viewModel::updatePollOption,
            onSave = viewModel::saveAnnouncement,
        )
    }

    val mizukiHazeState = remember { HazeState() }
    CompositionLocalProvider(LocalMizukiHazeState provides mizukiHazeState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .hazeSource(mizukiHazeState)
            .background(AppColors.backgroundGradient),
    ) {
        // A restrained ambient glow keeps this screen aligned with the player surfaces.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            MizukiNotifTokens.Amber.copy(alpha = 0.075f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                NotificationInboxTopBar(
                    selectedTab = state.selectedTab,
                    unreadCount = state.unreadCount,
                    isStaff = state.isStaff,
                    isRefreshing = state.isLoading || state.isLoadingAnime || state.isLoadingCommunity,
                    reduceMotion = reduceMotion,
                    onBack = onBack,
                    onRefresh = { viewModel.loadAll(force = true) },
                    onNewNotice = viewModel::openComposer,
                )
            },
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = notifHorizontalPad(), vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        MizukiNotificationTabs(
                            selectedTab = state.selectedTab,
                            unreadTeamCount = state.announcements.count { !it.read } + state.giftNotifications.count { !it.isRead },
                            communityCount = state.communityMentions.count { !it.isRead },
                            animeCount = state.animeReleases.count { !it.isRead },
                            reduceMotion = reduceMotion,
                            onSelectTab = { viewModel.selectTab(it) },
                            modifier = Modifier.widthIn(max = 920.dp).fillMaxWidth(),
                        )
                        val markReadInteraction = remember { MutableInteractionSource() }
                        val markReadHovered by markReadInteraction.collectIsHoveredAsState()
                        val markReadColor by animateColorAsState(
                            targetValue = if (markReadHovered) AppColors.text else MizukiNotifTokens.Amber,
                            animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                            label = "markAllReadColor",
                        )
                        Box(
                            modifier = Modifier
                                .height(44.dp)
                                .mizukiPressFeedback(markReadInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                                .squircleClip(cornerRadius = 999.dp)
                                .hoverable(markReadInteraction)
                                .tvFocusableClick(
                                    shape = NotifSquircleShape(999.dp),
                                    interactionSource = markReadInteraction,
                                    onClick = viewModel::markAllRead,
                                )
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("Mark all as read", color = markReadColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    // Show one category at a time; the tabs choose the visible column.
                    AnimatedContent(
                        targetState = state.selectedTab,
                        transitionSpec = {
                            fadeIn(MizukiOpenUiMotion.floatSpec(MizukiOpenUiMotion.FadeEnterMs, reduceMotion)) togetherWith
                                fadeOut(MizukiOpenUiMotion.floatSpec(MizukiOpenUiMotion.FadeExitMs, reduceMotion))
                        },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    ) { tab ->
                        when (tab) {
                            NotificationTab.Anime -> AnimeReleasesTabContent(
                                releases = state.animeReleases,
                                isLoading = state.isLoadingAnime,
                                reduceMotion = reduceMotion,
                                onWatch = onWatchAnime,
                                onInfo = onOpenAnimeInfo,
                                onMarkRead = { viewModel.markAnimeRead(it.animeId, it.episodeNumber) },
                                onRetry = { viewModel.loadAnimeReleases(force = true) },
                            )
                            NotificationTab.Community -> CommunityMentionsTabContent(
                                mentions = state.communityMentions,
                                isLoading = state.isLoadingCommunity,
                                reduceMotion = reduceMotion,
                                onOpenChat = onOpenChat,
                                onRetry = { viewModel.loadCommunityMentions(force = true) },
                            )
                            NotificationTab.Team -> TeamAnnouncementsTabContent(
                                state = state,
                                viewModel = viewModel,
                                uriHandler = uriHandler,
                                reduceMotion = reduceMotion,
                            )
                        }
                    }
                }

                state.toast?.let {
                    AppToastCard(
                        kind = inferAppToastKind(it),
                        message = it,
                        onDismiss = viewModel::clearToast,
                        modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(18.dp),
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun NotificationInboxTopBar(
    selectedTab: NotificationTab,
    unreadCount: Int,
    isStaff: Boolean,
    isRefreshing: Boolean,
    reduceMotion: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onNewNotice: () -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .background(AppColors.background.copy(alpha = 0.94f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        val compact = maxWidth < 520.dp
        val veryCompact = maxWidth < 340.dp
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
        ) {
            HeaderIconButton(
                icon = Lucide.ArrowLeft,
                description = "Back",
                onClick = onBack,
                reduceMotion = reduceMotion,
                size = 44.dp,
            )

            Column(Modifier.weight(1f).widthIn(min = 0.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Notifications",
                        color = AppColors.text,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (veryCompact) 16.sp else if (compact) 19.sp else 23.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!compact) {
                        Text(
                            "INBOX",
                            color = MizukiNotifTokens.Amber,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .squircleBackground(color = AppColors.text.copy(alpha = 0.07f), cornerRadius = 999.dp)
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
                if (!veryCompact) {
                    Text(
                        when (selectedTab) {
                            NotificationTab.Anime -> "New episode releases"
                            NotificationTab.Community -> "Mentions, replies and pinned messages"
                            NotificationTab.Team -> if (unreadCount > 0) "$unreadCount unread team notices" else "Official team notices"
                        },
                        color = MizukiNotifTokens.Secondary,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (isRefreshing) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MizukiNotifTokens.CardBg),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MizukiNotifTokens.Amber,
                        strokeWidth = 2.dp,
                    )
                }
            } else if (!(veryCompact && selectedTab == NotificationTab.Team && isStaff)) {
                HeaderIconButton(Lucide.RefreshCw, "Refresh", onRefresh, reduceMotion = reduceMotion)
            }

            if (selectedTab == NotificationTab.Team && isStaff) {
                if (compact) {
                    HeaderIconButton(Lucide.Plus, "New notice", onNewNotice, reduceMotion = reduceMotion, emphasized = true)
                } else {
                    MizukiNotifPillButton(
                        label = "New notice",
                        icon = Lucide.Plus,
                        onClick = onNewNotice,
                        reduceMotion = reduceMotion,
                        height = 44.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    reduceMotion: Boolean,
    emphasized: Boolean = false,
    size: androidx.compose.ui.unit.Dp = 44.dp,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = when {
            emphasized && hovered -> AppColors.text.copy(alpha = 0.88f)
            emphasized -> AppColors.text
            hovered -> AppColors.surfaceVariant
            else -> AppColors.surface
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "headerIconBg",
    )
    val fg by animateColorAsState(
        targetValue = if (emphasized) AppColors.background else AppColors.text,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "headerIconFg",
    )
    Box(
        modifier = Modifier
            .size(size)
            .mizukiPressFeedback(interaction, pressedScale = 0.94f, hoveredScale = 1.04f, reduceMotion = reduceMotion)
            .clip(CircleShape)
            .background(bg)
            .hoverable(interaction)
            .tvFocusableClick(
                shape = CircleShape,
                interactionSource = interaction,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = description,
            tint = fg,
            modifier = Modifier.size(if (description == "Back") 19.dp else 18.dp),
        )
    }
}

@Composable
private fun MizukiNotifPillButton(
    label: String,
    onClick: () -> Unit,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    filled: Boolean = true,
    height: androidx.compose.ui.unit.Dp = 44.dp,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> AppColors.surfaceVariant
            filled && hovered -> MizukiNotifTokens.Amber.copy(alpha = 0.88f)
            filled -> MizukiNotifTokens.Amber
            hovered -> AppColors.surfaceVariant
            else -> AppColors.surface
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "notifPillBg",
    )
    val fg by animateColorAsState(
        targetValue = when {
            !enabled -> AppColors.textDim
            filled -> AppColors.onAccent
            else -> AppColors.text
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "notifPillFg",
    )
    Row(
        modifier = modifier
            .height(height)
            .mizukiPressFeedback(interaction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
            .squircleClip(cornerRadius = 999.dp)
            .background(bg)
            .hoverable(interaction)
            .tvFocusableClick(
                enabled = enabled,
                shape = NotifSquircleShape(999.dp),
                interactionSource = interaction,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
        }
        Text(
            text = label,
            color = fg,
            fontSize = 12.5.sp,
            fontWeight = if (filled) FontWeight.ExtraBold else FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
private fun MizukiNotificationTabs(
    selectedTab: NotificationTab,
    unreadTeamCount: Int,
    communityCount: Int,
    animeCount: Int,
    reduceMotion: Boolean,
    onSelectTab: (NotificationTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier) {
        val compact = maxWidth < 480.dp
        val veryCompact = maxWidth < 310.dp
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .squircleBackground(color = AppColors.surface, cornerRadius = 18.dp)
                .squircleClip(cornerRadius = 18.dp)
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NotificationTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val badgeCount = when (tab) {
                    NotificationTab.Team -> if (unreadTeamCount > 0) unreadTeamCount else null
                    NotificationTab.Community -> if (communityCount > 0) communityCount else null
                    NotificationTab.Anime -> if (animeCount > 0) animeCount else null
                }
                MizukiNotificationTabItem(
                    tab = tab,
                    isSelected = isSelected,
                    badgeCount = badgeCount,
                    compact = compact,
                    veryCompact = veryCompact,
                    reduceMotion = reduceMotion,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MizukiNotificationTabItem(
    tab: NotificationTab,
    isSelected: Boolean,
    badgeCount: Int?,
    compact: Boolean,
    veryCompact: Boolean,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val containerColor by animateColorAsState(
        targetValue = when {
            isSelected -> MizukiNotifTokens.Amber
            hovered -> AppColors.surfaceVariant
            else -> Color.Transparent
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "notifTabBg",
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            isSelected -> AppColors.onAccent
            hovered -> AppColors.text
            else -> MizukiNotifTokens.Secondary
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "notifTabFg",
    )
    val badgeBg by animateColorAsState(
        targetValue = if (isSelected) AppColors.onAccent.copy(alpha = 0.85f) else MizukiNotifTokens.Amber.copy(alpha = 0.18f),
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "notifTabBadgeBg",
    )

    Row(
        modifier = modifier
            .height(46.dp)
            .mizukiPressFeedback(interaction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
            .squircleBackground(color = containerColor, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .hoverable(interaction)
            .tvFocusableClick(
                shape = NotifSquircleShape(14.dp),
                interactionSource = interaction,
                onClick = onClick,
            )
            .padding(horizontal = if (veryCompact) 5.dp else 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = when (tab) {
                NotificationTab.Anime -> Lucide.Tv
                NotificationTab.Community -> Lucide.AtSign
                NotificationTab.Team -> Lucide.Megaphone
            },
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(17.dp),
        )
        Spacer(Modifier.width(if (veryCompact) 3.dp else 6.dp))
        Text(
            text = if (!compact) tab.label else when (tab) {
                NotificationTab.Anime -> "Anime"
                NotificationTab.Community -> "Chat"
                NotificationTab.Team -> "Team"
            },
            color = contentColor,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
            maxLines = 1,
        )
        if (badgeCount != null && !veryCompact) {
            Spacer(Modifier.width(5.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(badgeBg)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                    color = MizukiNotifTokens.Amber,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun AnimeReleasesTabContent(
    releases: List<AnimeEpisodeRelease>,
    isLoading: Boolean,
    reduceMotion: Boolean,
    onWatch: (String, Int) -> Unit,
    onInfo: (String) -> Unit,
    onMarkRead: (AnimeEpisodeRelease) -> Unit,
    onRetry: () -> Unit,
) {
    when {
        isLoading && releases.isEmpty() -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MizukiNotifTokens.Amber, strokeWidth = 3.dp)
            }
        }
        releases.isEmpty() -> {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                MizukiEmptyState(
                    icon = Lucide.Tv,
                    title = "No episode releases right now",
                    subtitle = "New episodes will land here as they air.",
                    actionLabel = "Check for updates",
                    onAction = onRetry,
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .mizukiCardEntrance(index = 0, key = "animeEmpty", reduceMotion = reduceMotion),
                )
            }
        }
        else -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.fillMaxHeight().widthIn(max = 920.dp).fillMaxWidth().navigationBarsPadding(),
                    contentPadding = PaddingValues(start = notifHorizontalPad(), end = notifHorizontalPad(), top = 10.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(releases, key = { _, it -> "${it.animeId}-${it.episodeNumber}" }) { index, release ->
                        AnimeReleaseMizukiCard(
                            release = release,
                            reduceMotion = reduceMotion,
                            onWatch = { onWatch(release.animeId, release.episodeNumber) },
                            onInfo = { onInfo(release.animeId) },
                            onMarkRead = { onMarkRead(release) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .mizukiCardEntrance(
                                    index = index,
                                    key = "${release.animeId}-${release.episodeNumber}",
                                    reduceMotion = reduceMotion,
                                ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimeReleaseMizukiCard(
    release: AnimeEpisodeRelease,
    reduceMotion: Boolean,
    onWatch: () -> Unit,
    onInfo: () -> Unit,
    onMarkRead: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val posterInteraction = remember { MutableInteractionSource() }
    val titleInteraction = remember { MutableInteractionSource() }
    val markReadInteraction = remember { MutableInteractionSource() }
    val markReadHovered by markReadInteraction.collectIsHoveredAsState()
    val markReadBg by animateColorAsState(
        targetValue = if (markReadHovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "animeMarkReadBg",
    )

    BoxWithConstraints(
        modifier = modifier
            .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
            .squircleClip(cornerRadius = MizukiShape.CardRadius)
            .padding(14.dp),
    ) {
        val compact = maxWidth < 420.dp
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 11.dp else 16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(width = if (compact) 64.dp else 76.dp, height = if (compact) 88.dp else 102.dp)
                    .mizukiPressFeedback(posterInteraction, pressedScale = 0.97f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = MizukiShape.MediaRadius)
                    .squircleClip(cornerRadius = MizukiShape.MediaRadius)
                    .hoverable(posterInteraction)
                    .tvFocusableClick(
                        shape = NotifSquircleShape(MizukiShape.MediaRadius),
                        interactionSource = posterInteraction,
                        onClick = onInfo,
                    ),
            ) {
                AsyncImage(
                    model = release.posterUrl,
                    contentDescription = release.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Text(
                    "NEW",
                    color = AppColors.onAccent,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(5.dp)
                        .squircleClip(cornerRadius = 999.dp)
                        .background(MizukiNotifTokens.Amber)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .squircleBackground(color = MizukiNotifTokens.Amber.copy(alpha = 0.16f), cornerRadius = 8.dp)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            release.latestEpisode ?: "Episode ${release.episodeNumber}",
                            color = MizukiNotifTokens.Amber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (!compact) release.format?.let { fmt ->
                        Text(
                            fmt,
                            color = MizukiNotifTokens.Secondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    if (!compact) Text(
                        "• ${release.airTime ?: "Recently released"}",
                        color = MizukiNotifTokens.Muted,
                        fontSize = 11.sp,
                    )
                }

                Text(
                    text = release.title,
                    color = MizukiNotifTokens.Primary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .mizukiPressFeedback(titleInteraction, pressedScale = 0.99f, hoveredScale = 1.0f, reduceMotion = reduceMotion)
                        .hoverable(titleInteraction)
                        .tvFocusableClick(
                            shape = NotifSquircleShape(8.dp),
                            interactionSource = titleInteraction,
                            onClick = onInfo,
                        ),
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MizukiNotifPillButton(
                        label = "Watch Now",
                        icon = Lucide.Play,
                        onClick = onWatch,
                        reduceMotion = reduceMotion,
                    )

                    if (!compact) {
                        MizukiNotifPillButton(
                            label = "Details",
                            onClick = onInfo,
                            reduceMotion = reduceMotion,
                            filled = false,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .mizukiPressFeedback(markReadInteraction, pressedScale = 0.92f, hoveredScale = 1.05f, reduceMotion = reduceMotion)
                            .clip(CircleShape)
                            .background(markReadBg)
                            .hoverable(markReadInteraction)
                            .tvFocusableClick(
                                shape = CircleShape,
                                interactionSource = markReadInteraction,
                                onClick = onMarkRead,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Lucide.Check, contentDescription = "Mark as read", tint = MizukiNotifTokens.Secondary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunityMentionsTabContent(
    mentions: List<CommunityMentionItem>,
    isLoading: Boolean,
    reduceMotion: Boolean,
    onOpenChat: (String?) -> Unit,
    onRetry: () -> Unit,
) {
    when {
        isLoading && mentions.isEmpty() -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MizukiNotifTokens.Amber, strokeWidth = 3.dp)
            }
        }
        mentions.isEmpty() -> {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                MizukiEmptyState(
                    icon = Lucide.MessageCircle,
                    title = "No tagged messages or pinned alerts",
                    subtitle = "You'll see alerts here when someone tags you (@username), replies, or when staff pins a chat alert.",
                    actionLabel = "Open Live Chat",
                    onAction = { onOpenChat(null) },
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .mizukiCardEntrance(index = 0, key = "communityEmpty", reduceMotion = reduceMotion),
                )
            }
        }
        else -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.fillMaxHeight().widthIn(max = 920.dp).fillMaxWidth().navigationBarsPadding(),
                    contentPadding = PaddingValues(start = notifHorizontalPad(), end = notifHorizontalPad(), top = 10.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(mentions, key = { _, it -> it.id }) { index, item ->
                        CommunityMentionMizukiCard(
                            mention = item,
                            reduceMotion = reduceMotion,
                            onClick = { onOpenChat(item.targetMessageId) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .mizukiCardEntrance(index = index, key = item.id, reduceMotion = reduceMotion),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunityMentionMizukiCard(
    mention: CommunityMentionItem,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val badgeColor = Color(mention.type.badgeColorHex)
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val cardBg by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "mentionCardBg",
    )

    BoxWithConstraints(
        modifier = modifier
            .alpha(if (mention.isRead) 0.52f else 1f)
            .mizukiPressFeedback(interaction, pressedScale = 0.985f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
            .squircleBackground(color = cardBg, cornerRadius = MizukiShape.CardRadius)
            .squircleClip(cornerRadius = MizukiShape.CardRadius)
            .hoverable(interaction)
            .tvFocusableClick(
                shape = NotifSquircleShape(MizukiShape.CardRadius),
                interactionSource = interaction,
                onClick = onClick,
            )
            .padding(14.dp),
    ) {
        val compact = maxWidth < 390.dp
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 12.dp),
            ) {
                ProfileAvatar(
                    url = mention.authorAvatarUrl,
                    avatarSize = if (compact) 38.dp else 44.dp,
                    frameUrl = mention.authorFrameUrl,
                    contentDescription = mention.authorUsername,
                    playVideo = false,
                    animateFrames = false,
                )

                Column(
                    modifier = Modifier.weight(1f).widthIn(min = 0.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            mention.authorUsername,
                            color = MizukiNotifTokens.Primary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (!mention.isRead) {
                            Box(Modifier.size(7.dp).clip(CircleShape).background(MizukiNotifTokens.Amber))
                        }
                    }
                    Text(
                        "${mention.contextType} • ${mention.timestamp}",
                        color = MizukiNotifTokens.Muted,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box(
                    modifier = Modifier
                        .squircleBackground(color = badgeColor.copy(alpha = 0.16f), cornerRadius = 8.dp)
                        .padding(horizontal = if (compact) 6.dp else 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        if (compact) mention.type.compactLabel else mention.type.label,
                        color = badgeColor,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(if (compact) 32.dp else 36.dp)
                        .clip(CircleShape)
                        .background(AppColors.text.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Lucide.ChevronRight,
                        contentDescription = "Open message",
                        tint = AppColors.text,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .squircleBackground(color = AppColors.text.copy(alpha = 0.05f), cornerRadius = 12.dp)
                    .squircleClip(cornerRadius = 12.dp)
                    .padding(horizontal = 13.dp, vertical = 11.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(28.dp)
                            .squircleClip(cornerRadius = 999.dp)
                            .background(badgeColor),
                    )
                    Text(
                        text = mention.snippet,
                        color = AppColors.text.copy(alpha = 0.90f),
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        maxLines = if (compact) 3 else 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun GiftNotificationCard(
    gift: com.r3ap3redit.anisurgex.data.services.NotificationService.InboxNotification,
    onMarkRead: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val itemKindLabel = if (gift.metadata.itemKind == "sticker") "Sticker" else "Avatar frame"
    val senderLabel = gift.metadata.senderUsername?.takeIf { it.isNotBlank() }?.let { "@$it" }
    Row(
        modifier = modifier
            .squircleBackground(color = MizukiNotifTokens.CardBg, cornerRadius = 18.dp)
            .squircleClip(cornerRadius = 18.dp)
            .clickable(onClick = onMarkRead)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .squircleBackground(color = AppColors.accent.copy(alpha = 0.14f), cornerRadius = 12.dp)
                .squircleClip(cornerRadius = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            val preview = gift.metadata.previewUrl?.takeIf { it.isNotBlank() }
            if (preview != null) {
                AsyncImage(
                    model = preview,
                    contentDescription = gift.metadata.itemName ?: "Gift",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(Lucide.Gift, contentDescription = null, tint = AppColors.accent, modifier = Modifier.size(20.dp))
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = gift.title.ifBlank { "Gift received!" },
                    color = MizukiNotifTokens.Primary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!gift.isRead) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(MizukiNotifTokens.Amber))
                }
            }
            Text(
                text = gift.body.ifBlank {
                    buildString {
                        append(senderLabel ?: "Someone")
                        append(" gifted you ")
                        append(gift.metadata.itemName?.takeIf { it.isNotBlank() } ?: "a $itemKindLabel")
                    }
                },
                color = MizukiNotifTokens.Secondary,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = listOfNotNull(itemKindLabel, senderLabel?.let { "from $it" }).joinToString(" · "),
                color = MizukiNotifTokens.Muted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun TeamAnnouncementsTabContent(
    state: AnnouncementsUiState,
    viewModel: AnnouncementsViewModel,
    uriHandler: androidx.compose.ui.platform.UriHandler,
    reduceMotion: Boolean,
) {
    val gifts = state.giftNotifications
    when {
        state.isLoading && state.announcements.isEmpty() && gifts.isEmpty() -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MizukiNotifTokens.Amber, strokeWidth = 3.dp)
            }
        }
        state.error != null && state.announcements.isEmpty() && gifts.isEmpty() -> {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                MizukiEmptyState(
                    icon = Lucide.Megaphone,
                    title = "Couldn't load team notices",
                    subtitle = state.error ?: "Try again in a moment.",
                    actionLabel = "Retry",
                    onAction = { viewModel.loadAnnouncements(force = true) },
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .mizukiCardEntrance(index = 0, key = "teamError", reduceMotion = reduceMotion),
                )
            }
        }
        state.announcements.isEmpty() && gifts.isEmpty() -> {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                MizukiEmptyState(
                    icon = Lucide.Megaphone,
                    title = "No official team notices yet",
                    subtitle = "Staff updates, polls, gifts, and pinned posts will show up here.",
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .mizukiCardEntrance(index = 0, key = "teamEmpty", reduceMotion = reduceMotion),
                )
            }
        }
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize().navigationBarsPadding(),
                contentPadding = PaddingValues(
                    start = notifHorizontalPad(),
                    end = notifHorizontalPad(),
                    top = 10.dp,
                    bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (gifts.isNotEmpty()) {
                    itemsIndexed(gifts, key = { _, it -> "gift-${it.id}" }) { index, gift ->
                        GiftNotificationCard(
                            gift = gift,
                            onMarkRead = { viewModel.markGiftRead(gift.id) },
                            modifier = Modifier
                                .widthIn(max = 760.dp)
                                .fillMaxWidth()
                                .mizukiCardEntrance(index = index, key = "gift-${gift.id}", reduceMotion = reduceMotion),
                        )
                    }
                }
                itemsIndexed(state.announcements, key = { _, it -> it.id }) { index, announcement ->
                    AnnouncementMizukiCard(
                        announcement = announcement,
                        reduceMotion = reduceMotion,
                        onUpvote = { viewModel.toggleUpvote(announcement.id) },
                        onPollVote = { optionId -> viewModel.votePoll(announcement.id, optionId) },
                        onOpenUrl = { url -> runCatching { uriHandler.openUri(url) } },
                        modifier = Modifier
                            .widthIn(max = 920.dp)
                            .fillMaxWidth()
                            .mizukiCardEntrance(index = index, key = announcement.id, reduceMotion = reduceMotion),
                    )
                }
                if (state.hasMore) {
                    item {
                        val loadMoreInteraction = remember { MutableInteractionSource() }
                        val loadMoreHovered by loadMoreInteraction.collectIsHoveredAsState()
                        val loadMoreColor by animateColorAsState(
                            targetValue = if (loadMoreHovered) AppColors.text else MizukiNotifTokens.Amber,
                            animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                            label = "loadMoreColor",
                        )
                        Box(
                            modifier = Modifier
                                .widthIn(max = 920.dp)
                                .fillMaxWidth()
                                .height(44.dp)
                                .mizukiPressFeedback(loadMoreInteraction, pressedScale = 0.98f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                                .squircleBackground(
                                    color = if (loadMoreHovered) AppColors.surfaceVariant else AppColors.surface,
                                    cornerRadius = 14.dp,
                                )
                                .squircleClip(cornerRadius = 14.dp)
                                .hoverable(loadMoreInteraction)
                                .tvFocusableClick(
                                    shape = NotifSquircleShape(14.dp),
                                    interactionSource = loadMoreInteraction,
                                    onClick = viewModel::loadMore,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                if (state.isLoading) "Loading…" else "Load more notices",
                                color = loadMoreColor,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnnouncementMizukiCard(
    announcement: Announcement,
    reduceMotion: Boolean,
    onUpvote: () -> Unit,
    onPollVote: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val imageInteraction = remember { MutableInteractionSource() }
    val videoInteraction = remember { MutableInteractionSource() }
    val upvoteInteraction = remember { MutableInteractionSource() }
    val upvoteHovered by upvoteInteraction.collectIsHoveredAsState()
    val upvoteBg by animateColorAsState(
        targetValue = when {
            announcement.upvoted -> Color(0xFFFF5A7D).copy(alpha = if (upvoteHovered) 0.26f else 0.18f)
            upvoteHovered -> AppColors.surfaceVariant
            else -> AppColors.text.copy(alpha = 0.06f)
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "upvoteBg",
    )
    val upvoteFg by animateColorAsState(
        targetValue = if (announcement.upvoted) Color(0xFFFF5A7D) else MizukiNotifTokens.Secondary,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "upvoteFg",
    )

    Box(
        modifier = modifier
            .alpha(if (announcement.read) 0.52f else 1f)
            .squircleBackground(
                color = if (announcement.pinned) AppColors.surfaceVariant else AppColors.surface,
                cornerRadius = MizukiShape.CardRadius,
            )
            .squircleClip(cornerRadius = MizukiShape.CardRadius)
            .padding(16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProfileAvatar(
                    url = announcement.author.avatarUrl,
                    avatarSize = 40.dp,
                    contentDescription = announcement.author.username,
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        announcement.author.username,
                        color = MizukiNotifTokens.Primary,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        formatAnnouncementDate(announcement.publishedAt ?: announcement.createdAt),
                        color = MizukiNotifTokens.Muted,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!announcement.read) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(MizukiNotifTokens.Amber))
                }
                if (announcement.pinned) {
                    Row(
                        modifier = Modifier
                            .squircleBackground(color = MizukiNotifTokens.Amber.copy(alpha = 0.16f), cornerRadius = 8.dp)
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Lucide.Pin, contentDescription = null, tint = MizukiNotifTokens.Amber, modifier = Modifier.size(12.dp))
                        Text("PINNED", color = MizukiNotifTokens.Amber, fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                }
            }

            Text(
                announcement.title,
                color = MizukiNotifTokens.Primary,
                fontSize = 18.sp,
                lineHeight = 23.sp,
                fontWeight = FontWeight.Bold,
            )

            MarkdownText(announcement.body)

            announcement.media.imageUrl?.takeIf { it.isNotBlank() }?.let { url ->
                AsyncImage(
                    model = url,
                    contentDescription = announcement.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 140.dp, max = 280.dp)
                        .mizukiPressFeedback(imageInteraction, pressedScale = 0.985f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                        .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = MizukiShape.MediaRadius)
                        .squircleClip(cornerRadius = MizukiShape.MediaRadius)
                        .hoverable(imageInteraction)
                        .tvFocusableClick(
                            shape = NotifSquircleShape(MizukiShape.MediaRadius),
                            interactionSource = imageInteraction,
                            onClick = { onOpenUrl(url) },
                        ),
                )
            }

            announcement.media.videoUrl?.takeIf { it.isNotBlank() }?.let { url ->
                val videoHovered by videoInteraction.collectIsHoveredAsState()
                val videoBg by animateColorAsState(
                    targetValue = if (videoHovered) AppColors.surfaceVariant else AppColors.text.copy(alpha = 0.05f),
                    animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                    label = "videoRowBg",
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .mizukiPressFeedback(videoInteraction, pressedScale = 0.985f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                        .squircleBackground(color = videoBg, cornerRadius = MizukiShape.MediaRadius)
                        .squircleClip(cornerRadius = MizukiShape.MediaRadius)
                        .hoverable(videoInteraction)
                        .tvFocusableClick(
                            shape = NotifSquircleShape(MizukiShape.MediaRadius),
                            interactionSource = videoInteraction,
                            onClick = { onOpenUrl(url) },
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Lucide.CirclePlay, contentDescription = null, tint = MizukiNotifTokens.Amber, modifier = Modifier.size(28.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Watch media", color = MizukiNotifTokens.Primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(url, color = MizukiNotifTokens.Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            announcement.poll?.takeIf { it.options.isNotEmpty() }?.let { poll ->
                AnnouncementPollMizukiView(poll = poll, reduceMotion = reduceMotion, onVote = onPollVote)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .mizukiPressFeedback(upvoteInteraction, pressedScale = 0.94f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                        .squircleClip(cornerRadius = 999.dp)
                        .background(upvoteBg)
                        .hoverable(upvoteInteraction)
                        .heightIn(min = 44.dp)
                        .tvFocusableClick(
                            shape = NotifSquircleShape(999.dp),
                            interactionSource = upvoteInteraction,
                            onClick = onUpvote,
                        )
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Lucide.Heart,
                        contentDescription = "Upvote",
                        tint = upvoteFg,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = announcement.upvoteCount.toString(),
                        color = upvoteFg,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun AnnouncementPollMizukiView(
    poll: AnnouncementPoll,
    reduceMotion: Boolean,
    onVote: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalVotes = poll.options.sumOf { it.votes }.coerceAtLeast(1)
    val hasVoted = poll.myOptionId != null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.text.copy(alpha = 0.05f), cornerRadius = MizukiShape.MediaRadius)
            .squircleClip(cornerRadius = MizukiShape.MediaRadius)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        poll.question.takeIf { it.isNotBlank() }?.let { q ->
            Text(q, color = MizukiNotifTokens.Primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        poll.options.forEach { opt ->
            val percent = (opt.votes.toFloat() / totalVotes.toFloat()).coerceIn(0f, 1f)
            AnnouncementPollOptionRow(
                text = opt.text,
                selected = poll.myOptionId == opt.id,
                hasVoted = hasVoted,
                percent = percent,
                reduceMotion = reduceMotion,
                onClick = { onVote(opt.id) },
            )
        }
    }
}

@Composable
private fun AnnouncementPollOptionRow(
    text: String,
    selected: Boolean,
    hasVoted: Boolean,
    percent: Float,
    reduceMotion: Boolean,
    onClick: () -> Unit,
) {
    val optionInteraction = remember { MutableInteractionSource() }
    val optionHovered by optionInteraction.collectIsHoveredAsState()
    val optionBg by animateColorAsState(
        targetValue = when {
            selected -> MizukiNotifTokens.Amber.copy(alpha = 0.20f)
            optionHovered -> AppColors.surfaceVariant
            else -> AppColors.text.copy(alpha = 0.04f)
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "pollOptionBg",
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .mizukiPressFeedback(optionInteraction, pressedScale = 0.98f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
            .squircleBackground(color = optionBg, cornerRadius = 10.dp)
            .squircleClip(cornerRadius = 10.dp)
            .hoverable(optionInteraction)
            .heightIn(min = 44.dp)
            .tvFocusableClick(
                shape = NotifSquircleShape(10.dp),
                interactionSource = optionInteraction,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text,
                color = if (selected) AppColors.text else MizukiNotifTokens.Secondary,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                fontSize = 13.sp,
            )
            if (hasVoted) {
                Text(
                    "${(percent * 100).toInt()}%",
                    color = if (selected) MizukiNotifTokens.Amber else MizukiNotifTokens.Muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        if (hasVoted) {
            LinearProgressIndicator(
                progress = { percent },
                modifier = Modifier.fillMaxWidth().height(4.dp).squircleClip(cornerRadius = 999.dp),
                color = if (selected) MizukiNotifTokens.Amber else MizukiNotifTokens.Secondary.copy(alpha = 0.6f),
                trackColor = AppColors.text.copy(alpha = 0.08f),
            )
        }
    }
}

@Composable
private fun MarkdownText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = AppColors.text.copy(alpha = 0.85f),
        fontSize = 14.sp,
        lineHeight = 21.sp,
        modifier = modifier,
    )
}

@Composable
private fun AnnouncementComposerDialog(
    state: AnnouncementComposerState,
    saving: Boolean,
    reduceMotion: Boolean,
    onDismiss: () -> Unit,
    onChange: ((AnnouncementComposerState) -> AnnouncementComposerState) -> Unit,
    onPickImage: () -> Unit,
    onAddPollOption: () -> Unit,
    onRemovePollOption: (Int) -> Unit,
    onPollOptionChange: (Int, String) -> Unit,
    onSave: () -> Unit,
) {
    val validPoll = state.pollOptions.isEmpty() || state.pollOptions.count { it.isNotBlank() } >= 2
    val canSave = !saving && !state.uploadingImage && validPoll &&
        state.title.trim().length >= 3 && state.body.isNotBlank()
    val attachInteraction = remember { MutableInteractionSource() }
    val attachHovered by attachInteraction.collectIsHoveredAsState()
    val attachBg by animateColorAsState(
        targetValue = if (attachHovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "composerAttachBg",
    )
    val saveInteraction = remember { MutableInteractionSource() }
    val saveBg by animateColorAsState(
        targetValue = if (canSave) MizukiNotifTokens.Amber else AppColors.surfaceVariant,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "composerSaveBg",
    )
    val saveFg by animateColorAsState(
        targetValue = if (canSave) AppColors.onAccent else AppColors.textDim,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "composerSaveFg",
    )

    Dialog(
        onDismissRequest = { if (!saving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { if (!saving) onDismiss() },
                )
                .safeDrawingPadding()
                .imePadding()
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .heightIn(max = 720.dp)
                    .mizukiCardEntrance(0, reduceMotion = reduceMotion)
                    .squircleBackground(color = AppColors.surface, cornerRadius = 24.dp)
                    .squircleClip(cornerRadius = 24.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("New announcement", color = AppColors.text, fontWeight = FontWeight.Bold, fontSize = 21.sp)
                    Text("Publish an official Team Notice", color = MizukiNotifTokens.Secondary, fontSize = 12.sp)
                }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ComposerField(
                    value = state.title,
                    onValueChange = { t -> onChange { it.copy(title = t) } },
                    label = "Title",
                    modifier = Modifier.fillMaxWidth(),
                )
                ComposerField(
                    value = state.body,
                    onValueChange = { b -> onChange { it.copy(body = b) } },
                    label = "Message",
                    placeholder = "Write the announcement…",
                    singleLine = false,
                    minHeight = 120.dp,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text("Publishing", color = AppColors.text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(true to "Publish now", false to "Save draft").forEach { (publishNow, label) ->
                        MizukiChip(
                            label = label,
                            selected = state.publishNow == publishNow,
                            onClick = { onChange { it.copy(publishNow = publishNow) } },
                            modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
                        .squircleClip(cornerRadius = 14.dp)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Pin to top", color = AppColors.text, fontWeight = FontWeight.SemiBold)
                        Text("Keep this notice above newer posts", color = MizukiNotifTokens.Secondary, fontSize = 11.sp)
                    }
                    MiuixSwitch(
                        checked = state.pinned,
                        onCheckedChange = { p -> onChange { it.copy(pinned = p) } },
                    )
                }

                HorizontalDivider(color = AppColors.text.copy(alpha = 0.08f))
                Text("Media", color = AppColors.text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                if (state.imageUrl.isNotBlank()) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .squircleBackground(color = Color.Black, cornerRadius = MizukiShape.MediaRadius)
                            .squircleClip(cornerRadius = MizukiShape.MediaRadius),
                    ) {
                        AsyncImage(
                            model = state.imageUrl,
                            contentDescription = "Attached announcement image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        IconButtonRemoveImage(
                            reduceMotion = reduceMotion,
                            onClick = { onChange { it.copy(imageUrl = "") } },
                            modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .mizukiPressFeedback(attachInteraction, pressedScale = 0.98f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                            .squircleBackground(color = attachBg, cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp)
                            .hoverable(attachInteraction)
                            .tvFocusableClick(
                                enabled = !state.uploadingImage,
                                shape = NotifSquircleShape(14.dp),
                                interactionSource = attachInteraction,
                                onClick = onPickImage,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        if (state.uploadingImage) {
                            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.text)
                        } else {
                            Icon(Lucide.Image, contentDescription = null, tint = AppColors.text, modifier = Modifier.size(17.dp))
                        }
                        Spacer(Modifier.width(7.dp))
                        Text(if (state.uploadingImage) "Uploading…" else "Attach image", color = AppColors.text)
                    }
                }
                ComposerField(
                    value = state.videoUrl,
                    onValueChange = { value -> onChange { it.copy(videoUrl = value) } },
                    label = "Video URL (optional)",
                    placeholder = "https://…",
                    modifier = Modifier.fillMaxWidth(),
                )

                HorizontalDivider(color = AppColors.text.copy(alpha = 0.08f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Poll", color = AppColors.text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("Add 2–6 choices", color = MizukiNotifTokens.Secondary, fontSize = 11.sp)
                    }
                    MizukiNotifPillButton(
                        label = if (state.pollOptions.isEmpty()) "Add poll" else "Add choice",
                        icon = Lucide.Plus,
                        onClick = {
                            if (state.pollOptions.isEmpty()) {
                                onAddPollOption()
                                onAddPollOption()
                            } else {
                                onAddPollOption()
                            }
                        },
                        reduceMotion = reduceMotion,
                        enabled = state.pollOptions.size < 6,
                        filled = false,
                    )
                }
                if (state.pollOptions.isNotEmpty()) {
                    ComposerField(
                        value = state.pollQuestion,
                        onValueChange = { value -> onChange { it.copy(pollQuestion = value) } },
                        label = "Question (optional)",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    state.pollOptions.forEachIndexed { index, option ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ComposerField(
                                value = option,
                                onValueChange = { value -> onPollOptionChange(index, value) },
                                label = "Choice ${index + 1}",
                                modifier = Modifier.weight(1f),
                            )
                            HeaderIconButton(
                                icon = Lucide.Trash2,
                                description = "Remove choice",
                                onClick = { onRemovePollOption(index) },
                                reduceMotion = reduceMotion,
                            )
                        }
                    }
                }
            }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MizukiNotifPillButton(
                        label = "Cancel",
                        onClick = onDismiss,
                        reduceMotion = reduceMotion,
                        enabled = !saving,
                        filled = false,
                    )
                    Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .mizukiPressFeedback(saveInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                            .squircleBackground(color = saveBg, cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp)
                            .hoverable(saveInteraction)
                            .tvFocusableClick(
                                enabled = canSave,
                                shape = NotifSquircleShape(14.dp),
                                interactionSource = saveInteraction,
                                onClick = onSave,
                            )
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (saving) "Saving…" else if (state.publishNow) "Publish notice" else "Save draft",
                            color = saveFg,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComposerField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true,
    minHeight: androidx.compose.ui.unit.Dp = 48.dp,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(label, color = AppColors.textMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
                .squircleClip(cornerRadius = 14.dp)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
        ) {
            if (value.isEmpty() && !placeholder.isNullOrBlank()) {
                Text(placeholder, color = AppColors.textDim, fontSize = 14.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                textStyle = TextStyle(color = AppColors.text, fontSize = 14.sp),
                cursorBrush = SolidColor(AppColors.accent),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun IconButtonRemoveImage(
    reduceMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(44.dp)
            .mizukiPressFeedback(interaction, pressedScale = 0.92f, hoveredScale = 1.05f, reduceMotion = reduceMotion)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.72f))
            .hoverable(interaction)
            .tvFocusableClick(
                shape = CircleShape,
                interactionSource = interaction,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Lucide.X, contentDescription = "Remove image", tint = AppColors.text)
    }
}

private fun formatAnnouncementDate(isoString: String): String {
    val instant = runCatching { Instant.parse(isoString) }.getOrNull()
        ?: return isoString.take(10).ifBlank { "Recent" }
    val elapsedSeconds = ((Clock.System.now().toEpochMilliseconds() - instant.toEpochMilliseconds()) / 1_000L)
        .coerceAtLeast(0L)
    return when {
        elapsedSeconds < 60 -> "Just now"
        elapsedSeconds < 3_600 -> "${elapsedSeconds / 60}m ago"
        elapsedSeconds < 86_400 -> "${elapsedSeconds / 3_600}h ago"
        elapsedSeconds < 604_800 -> "${elapsedSeconds / 86_400}d ago"
        else -> isoString.take(10)
    }
}
