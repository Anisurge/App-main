package com.r3ap3redit.anisurgex.screens.announcements

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.data.models.Announcement
import com.r3ap3redit.anisurgex.data.models.AnnouncementPoll
import com.r3ap3redit.anisurgex.platform.rememberChatImagePicker
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.ProfileAvatar
import com.r3ap3redit.anisurgex.ui.AppToastCard
import com.r3ap3redit.anisurgex.ui.inferAppToastKind

private object MizukiNotifTokens {
    val Oled = Color.Black
    val CardBg = Color(0xFF14161E).copy(alpha = 0.70f)
    val CardBorder = Color.White.copy(alpha = 0.12f)
    val Crimson = Color(0xFFE50914)
    val Amber = Color(0xFFF59E0B)
    val Primary = Color.White
    val Secondary = Color(0xFF94A3B8)
    val Muted = Color(0xFF64748B)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnnouncementsScreen(
    viewModel: AnnouncementsViewModel,
    onBack: () -> Unit,
    onWatchAnime: (String, Int) -> Unit = { _, _ -> },
    onOpenAnimeInfo: (String) -> Unit = {},
    onOpenChat: (String?) -> Unit = {},
    onExit: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsState()
    val uriHandler = LocalUriHandler.current
    val pickImage = rememberChatImagePicker(
        allowVideo = false,
        onResult = viewModel::uploadImage,
    )

    LaunchedEffect(Unit) {
        viewModel.load(force = true)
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
            onDismiss = viewModel::dismissComposer,
            onChange = viewModel::updateComposer,
            onPickImage = pickImage,
            onAddPollOption = viewModel::addPollOption,
            onRemovePollOption = viewModel::removePollOption,
            onPollOptionChange = viewModel::updatePollOption,
            onSave = viewModel::saveAnnouncement,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MizukiNotifTokens.Oled),
    ) {
        // Ambient background gradient glow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MizukiNotifTokens.Crimson.copy(alpha = 0.10f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    "Notifications",
                                    color = MizukiNotifTokens.Primary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MizukiNotifTokens.Crimson.copy(alpha = 0.18f))
                                        .padding(horizontal = 7.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        "LIVE",
                                        color = MizukiNotifTokens.Crimson,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                    )
                                }
                            }
                            Text(
                                when (state.selectedTab) {
                                    NotificationTab.Anime -> "Fresh episode releases from your anime catalog"
                                    NotificationTab.Community -> "Mentions, tagged messages, pinned chat alerts & replies"
                                    NotificationTab.Team -> if (state.unreadCount > 0) "${state.unreadCount} unread official team notices" else "Official Anisurge broadcasts and updates"
                                },
                                color = MizukiNotifTokens.Secondary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(19.dp))
                        }
                    },
                    actions = {
                        Row(
                            modifier = Modifier.padding(end = if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) 110.dp else 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            IconButton(
                                onClick = { viewModel.loadAll(force = true) },
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .border(1.dp, Color.White.copy(alpha = 0.10f), CircleShape),
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.White, modifier = Modifier.size(18.dp))
                            }

                            if (state.selectedTab == NotificationTab.Team && state.isStaff) {
                                Button(
                                    onClick = viewModel::openComposer,
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MizukiNotifTokens.Crimson),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.height(38.dp),
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("New Notice", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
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
                    // Mizuki Segmented Dock Switcher
                    MizukiNotificationTabs(
                        selectedTab = state.selectedTab,
                        unreadTeamCount = state.unreadCount,
                        communityCount = state.communityMentions.size,
                        animeCount = state.animeReleases.size,
                        onSelectTab = { viewModel.selectTab(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp)
                            .padding(horizontal = if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) 32.dp else 16.dp, vertical = 12.dp),
                    )

                    // Tab Content Container
                    AnimatedContent(
                        targetState = state.selectedTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    ) { tab ->
                        when (tab) {
                            NotificationTab.Anime -> {
                                AnimeReleasesTabContent(
                                    releases = state.animeReleases,
                                    isLoading = state.isLoadingAnime,
                                    onWatch = onWatchAnime,
                                    onInfo = onOpenAnimeInfo,
                                    onRetry = { viewModel.loadAnimeReleases(force = true) },
                                )
                            }
                            NotificationTab.Community -> {
                                CommunityMentionsTabContent(
                                    mentions = state.communityMentions,
                                    isLoading = state.isLoadingCommunity,
                                    onOpenChat = onOpenChat,
                                    onRetry = { viewModel.loadCommunityMentions(force = true) },
                                )
                            }
                            NotificationTab.Team -> {
                                TeamAnnouncementsTabContent(
                                    state = state,
                                    viewModel = viewModel,
                                    uriHandler = uriHandler,
                                )
                            }
                        }
                    }
                }

                state.toast?.let {
                    AppToastCard(
                        kind = inferAppToastKind(it),
                        message = it,
                        onDismiss = viewModel::clearToast,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MizukiNotificationTabs(
    selectedTab: NotificationTab,
    unreadTeamCount: Int,
    communityCount: Int,
    animeCount: Int,
    onSelectTab: (NotificationTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .shadow(16.dp, RoundedCornerShape(999.dp), spotColor = Color.Black)
            .clip(RoundedCornerShape(999.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF1C1F2B).copy(alpha = 0.88f),
                        Color(0xFF10121A).copy(alpha = 0.95f),
                    ),
                ),
            )
            .border(1.dp, MizukiNotifTokens.CardBorder, RoundedCornerShape(999.dp))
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

            val containerColor = if (isSelected) Color.White else Color.Transparent
            val contentColor = if (isSelected) Color.Black else MizukiNotifTokens.Secondary

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(containerColor)
                    .clickable { onSelectTab(tab) }
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = tab.icon,
                    fontSize = 14.sp,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = tab.label,
                    color = contentColor,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    maxLines = 1,
                )
                if (badgeCount != null) {
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) MizukiNotifTokens.Crimson else Color.White.copy(alpha = 0.12f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = badgeCount.toString(),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimeReleasesTabContent(
    releases: List<AnimeEpisodeRelease>,
    isLoading: Boolean,
    onWatch: (String, Int) -> Unit,
    onInfo: (String) -> Unit,
    onRetry: () -> Unit,
) {
    when {
        isLoading && releases.isEmpty() -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MizukiNotifTokens.Crimson, strokeWidth = 3.dp)
            }
        }
        releases.isEmpty() -> {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
                            .border(1.dp, MizukiNotifTokens.CardBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Outlined.Tv, contentDescription = null, tint = MizukiNotifTokens.Secondary, modifier = Modifier.size(28.dp))
                    }
                    Text("No episode releases right now", color = MizukiNotifTokens.Secondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Button(
                        onClick = onRetry,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                    ) {
                        Text("Check for updates", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) 32.dp else 16.dp,
                    vertical = 14.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                items(releases, key = { "${it.animeId}-${it.episodeNumber}" }) { release ->
                    AnimeReleaseMizukiCard(
                        release = release,
                        onWatch = { onWatch(release.animeId, release.episodeNumber) },
                        onInfo = { onInfo(release.animeId) },
                        modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimeReleaseMizukiCard(
    release: AnimeEpisodeRelease,
    onWatch: () -> Unit,
    onInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF181B26).copy(alpha = 0.78f),
                        Color(0xFF10121A).copy(alpha = 0.88f),
                    ),
                ),
            )
            .border(1.dp, MizukiNotifTokens.CardBorder, RoundedCornerShape(20.dp))
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Poster thumbnail with subtle border
            Box(
                modifier = Modifier
                    .size(width = 72.dp, height = 98.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(14.dp))
                    .background(Color.Black)
                    .clickable(onClick = onInfo),
            ) {
                AsyncImage(
                    model = release.posterUrl,
                    contentDescription = release.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Anime details and action buttons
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
                            .clip(RoundedCornerShape(6.dp))
                            .background(MizukiNotifTokens.Crimson.copy(alpha = 0.20f))
                            .border(1.dp, MizukiNotifTokens.Crimson.copy(alpha = 0.40f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            release.latestEpisode ?: "Episode ${release.episodeNumber}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }

                    release.format?.let { fmt ->
                        Text(
                            fmt,
                            color = MizukiNotifTokens.Secondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    Text(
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
                    modifier = Modifier.clickable(onClick = onInfo),
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onWatch,
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Watch Now", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold)
                    }

                    OutlinedButton(
                        onClick = onInfo,
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp),
                        border = BorderStroke(1.dp, MizukiNotifTokens.CardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    ) {
                        Text("Details", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f))
                            .border(1.dp, MizukiNotifTokens.CardBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = MizukiNotifTokens.Secondary, modifier = Modifier.size(28.dp))
                    }
                    Text("No tagged messages or pinned alerts", color = MizukiNotifTokens.Secondary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text("You'll see alerts here when someone tags you (@username), replies, or when staff pins a chat alert.", color = MizukiNotifTokens.Muted, fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Button(
                        onClick = { onOpenChat(null) },
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                    ) {
                        Text("Open Live Chat", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) 32.dp else 16.dp,
                    vertical = 14.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                items(mentions, key = { it.id }) { item ->
                    CommunityMentionMizukiCard(
                        mention = item,
                        onClick = { onOpenChat(item.targetMessageId) },
                        modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun CommunityMentionMizukiCard(
    mention: CommunityMentionItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val badgeColor = Color(mention.type.badgeColorHex)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF181B26).copy(alpha = 0.78f),
                        Color(0xFF10121A).copy(alpha = 0.88f),
                    ),
                ),
            )
            .border(1.dp, badgeColor.copy(alpha = 0.30f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ProfileAvatar(
                    url = mention.authorAvatarUrl,
                    avatarSize = 40.dp,
                    contentDescription = mention.authorUsername,
                )

                Column(Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            mention.authorUsername,
                            color = MizukiNotifTokens.Primary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(badgeColor.copy(alpha = 0.18f))
                                .border(1.dp, badgeColor.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        ) {
                            Text(
                                mention.type.label,
                                color = badgeColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }

                    Text(
                        "${mention.contextType} • ${mention.timestamp}",
                        color = MizukiNotifTokens.Muted,
                        fontSize = 12.sp,
                    )
                }

                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.height(34.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.10f), contentColor = Color.White),
                ) {
                    Text("Open", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Message quote bubble
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.35f))
                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(badgeColor),
                    )
                    Text(
                        text = mention.snippet,
                        color = Color.White.copy(alpha = 0.90f),
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun TeamAnnouncementsTabContent(
    state: AnnouncementsUiState,
    viewModel: AnnouncementsViewModel,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    when {
        state.isLoading && state.announcements.isEmpty() -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MizukiNotifTokens.Crimson, strokeWidth = 3.dp)
            }
        }
        state.error != null && state.announcements.isEmpty() -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 80.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(state.error ?: "Failed to load team notices", color = MizukiNotifTokens.Secondary)
                Button(
                    onClick = { viewModel.loadAnnouncements(force = true) },
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                ) {
                    Text("Retry", fontWeight = FontWeight.Bold)
                }
            }
        }
        state.announcements.isEmpty() -> {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("No official team notices yet", color = MizukiNotifTokens.Secondary, fontSize = 14.sp)
            }
        }
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) 32.dp else 16.dp,
                    vertical = 14.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                items(state.announcements, key = { it.id }) { announcement ->
                    AnnouncementMizukiCard(
                        announcement = announcement,
                        onUpvote = { viewModel.toggleUpvote(announcement.id) },
                        onPollVote = { optionId -> viewModel.votePoll(announcement.id, optionId) },
                        onOpenUrl = { url -> runCatching { uriHandler.openUri(url) } },
                        modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
                    )
                }
                if (state.hasMore) {
                    item {
                        TextButton(
                            onClick = viewModel::loadMore,
                            modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                        ) {
                            Text(
                                if (state.isLoading) "Loading…" else "Load more notices",
                                color = MizukiNotifTokens.Crimson,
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
    onUpvote: () -> Unit,
    onPollVote: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF181B26).copy(alpha = 0.78f),
                        Color(0xFF10121A).copy(alpha = 0.88f),
                    ),
                ),
            )
            .border(
                1.dp,
                if (announcement.pinned) MizukiNotifTokens.Amber.copy(alpha = 0.45f) else MizukiNotifTokens.CardBorder,
                RoundedCornerShape(20.dp),
            )
            .padding(16.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProfileAvatar(
                    url = announcement.author.avatarUrl,
                    avatarSize = 38.dp,
                    contentDescription = announcement.author.username,
                )
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            announcement.title,
                            color = MizukiNotifTokens.Primary,
                            fontSize = 16.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (announcement.pinned) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MizukiNotifTokens.Amber.copy(alpha = 0.18f))
                                    .border(1.dp, MizukiNotifTokens.Amber.copy(alpha = 0.40f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Icon(Icons.Default.PushPin, contentDescription = "Pinned", tint = MizukiNotifTokens.Amber, modifier = Modifier.size(11.dp))
                                    Text("PINNED", color = MizukiNotifTokens.Amber, fontSize = 9.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                        if (!announcement.read) {
                            Box(
                                Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(MizukiNotifTokens.Crimson),
                            )
                        }
                    }
                    Text(
                        "${announcement.author.username} • ${formatAnnouncementDate(announcement.publishedAt ?: announcement.createdAt)}",
                        color = MizukiNotifTokens.Muted,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            MarkdownText(announcement.body)

            announcement.media.imageUrl?.takeIf { it.isNotBlank() }?.let { url ->
                AsyncImage(
                    model = url,
                    contentDescription = announcement.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 140.dp, max = 280.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.35f))
                        .clickable { onOpenUrl(url) },
                )
            }

            announcement.media.videoUrl?.takeIf { it.isNotBlank() }?.let { url ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                        .clickable { onOpenUrl(url) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Default.PlayCircle, contentDescription = null, tint = MizukiNotifTokens.Crimson, modifier = Modifier.size(28.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Watch media", color = MizukiNotifTokens.Primary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(url, color = MizukiNotifTokens.Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            announcement.poll?.takeIf { it.options.isNotEmpty() }?.let { poll ->
                AnnouncementPollMizukiView(poll = poll, onVote = onPollVote)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (announcement.upvoted) Color(0xFFFF5A7D).copy(alpha = 0.18f)
                            else Color.White.copy(alpha = 0.06f),
                        )
                        .border(
                            1.dp,
                            if (announcement.upvoted) Color(0xFFFF5A7D).copy(alpha = 0.40f) else Color.White.copy(alpha = 0.08f),
                            RoundedCornerShape(999.dp),
                        )
                        .clickable(onClick = onUpvote)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (announcement.upvoted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Upvote",
                        tint = if (announcement.upvoted) Color(0xFFFF5A7D) else MizukiNotifTokens.Secondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = announcement.upvoteCount.toString(),
                        color = if (announcement.upvoted) Color(0xFFFF5A7D) else MizukiNotifTokens.Secondary,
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
    onVote: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalVotes = poll.options.sumOf { it.votes }.coerceAtLeast(1)
    val hasVoted = poll.myOptionId != null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        poll.question?.takeIf { it.isNotBlank() }?.let { q ->
            Text(q, color = MizukiNotifTokens.Primary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        poll.options.forEach { opt ->
            val percent = (opt.votes.toFloat() / totalVotes.toFloat()).coerceIn(0f, 1f)
            val selected = poll.myOptionId == opt.id
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (selected) MizukiNotifTokens.Crimson.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.04f),
                    )
                    .border(
                        1.dp,
                        if (selected) MizukiNotifTokens.Crimson.copy(alpha = 0.50f) else Color.White.copy(alpha = 0.06f),
                        RoundedCornerShape(10.dp),
                    )
                    .clickable { onVote(opt.id) }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        opt.text,
                        color = if (selected) Color.White else MizukiNotifTokens.Secondary,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                        fontSize = 13.sp,
                    )
                    if (hasVoted) {
                        Text(
                            "${(percent * 100).toInt()}%",
                            color = if (selected) MizukiNotifTokens.Crimson else MizukiNotifTokens.Muted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                if (hasVoted) {
                    LinearProgressIndicator(
                        progress = { percent },
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(999.dp)),
                        color = if (selected) MizukiNotifTokens.Crimson else MizukiNotifTokens.Secondary.copy(alpha = 0.6f),
                        trackColor = Color.White.copy(alpha = 0.08f),
                    )
                }
            }
        }
    }
}

@Composable
private fun MarkdownText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.85f),
        fontSize = 14.sp,
        lineHeight = 21.sp,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnnouncementComposerDialog(
    state: AnnouncementComposerState,
    saving: Boolean,
    onDismiss: () -> Unit,
    onChange: ((AnnouncementComposerState) -> AnnouncementComposerState) -> Unit,
    onPickImage: () -> Unit,
    onAddPollOption: () -> Unit,
    onRemovePollOption: (Int) -> Unit,
    onPollOptionChange: (Int, String) -> Unit,
    onSave: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Announcement", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 500.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = state.title,
                    onValueChange = { t -> onChange { it.copy(title = t) } },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = state.body,
                    onValueChange = { b -> onChange { it.copy(body = b) } },
                    label = { Text("Body (Markdown supported)") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Pin to top", color = AppColors.text)
                    Switch(
                        checked = state.pinned,
                        onCheckedChange = { p -> onChange { it.copy(pinned = p) } },
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                enabled = !saving && state.title.isNotBlank() && state.body.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MizukiNotifTokens.Crimson),
            ) {
                Text(if (saving) "Posting…" else "Post Notice")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

private fun formatAnnouncementDate(isoString: String): String {
    return try {
        isoString.take(10)
    } catch (_: Exception) {
        "Recent"
    }
}
