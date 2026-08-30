package com.r3ap3redit.anisurgex.screens.announcements

import androidx.compose.animation.*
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

    Scaffold(
        containerColor = AppColors.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Notifications", color = AppColors.text, fontWeight = FontWeight.Bold)
                        Text(
                            when (state.selectedTab) {
                                NotificationTab.Anime -> "New episode releases & airing schedule"
                                NotificationTab.Community -> "Tagged messages & chat replies"
                                NotificationTab.Team -> if (state.unreadCount > 0) "${state.unreadCount} unread notices" else "Official Anisurge team updates"
                            },
                            color = AppColors.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AppColors.text)
                    }
                },
                actions = {
                    Row(
                        modifier = Modifier.padding(end = if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) 110.dp else 0.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { viewModel.loadAll(force = true) }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = AppColors.textMuted)
                        }
                        if (state.selectedTab == NotificationTab.Team && state.isStaff) {
                            IconButton(onClick = viewModel::openComposer) {
                                Icon(Icons.Default.Add, contentDescription = "New announcement", tint = AppColors.accent)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.surface.copy(alpha = 0.96f)),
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
                // Top Segmented Tab Switcher (Anime, Community, Team)
                NotificationSegmentedTabs(
                    selectedTab = state.selectedTab,
                    unreadTeamCount = state.unreadCount,
                    onSelectTab = { viewModel.selectTab(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .padding(horizontal = if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) 32.dp else 16.dp, vertical = 10.dp),
                )

                // Tab Content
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

@Composable
private fun NotificationSegmentedTabs(
    selectedTab: NotificationTab,
    unreadTeamCount: Int,
    onSelectTab: (NotificationTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        NotificationTab.entries.forEach { tab ->
            val isSelected = tab == selectedTab
            val badge = if (tab == NotificationTab.Team && unreadTeamCount > 0) unreadTeamCount else null

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) AppColors.accent else Color.Transparent)
                    .clickable { onSelectTab(tab) }
                    .padding(vertical = 9.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${tab.icon} ${tab.label}",
                    color = if (isSelected) Color.White else AppColors.textMuted,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                )
                if (badge != null) {
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) Color.White else AppColors.accent)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = badge.toString(),
                            color = if (isSelected) AppColors.accent else Color.White,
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
                CircularProgressIndicator(color = AppColors.accent)
            }
        }
        releases.isEmpty() -> {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Outlined.Tv, contentDescription = null, tint = AppColors.textMuted, modifier = Modifier.size(44.dp))
                    Text("No new episode releases right now", color = AppColors.textMuted, fontSize = 14.sp)
                    Button(onClick = onRetry) { Text("Check for updates") }
                }
            }
        }
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) 32.dp else 16.dp,
                    vertical = 12.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                items(releases, key = { "${it.animeId}-${it.episodeNumber}" }) { release ->
                    AnimeReleaseCard(
                        release = release,
                        onWatch = { onWatch(release.animeId, release.episodeNumber) },
                        onInfo = { onInfo(release.animeId) },
                        modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimeReleaseCard(
    release: AnimeEpisodeRelease,
    onWatch: () -> Unit,
    onInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.07f)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AsyncImage(
                model = release.posterUrl,
                contentDescription = release.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 64.dp, height = 88.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.Black.copy(alpha = 0.3f))
                    .clickable(onClick = onInfo),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        release.latestEpisode ?: "Episode ${release.episodeNumber}",
                        color = AppColors.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(AppColors.accent.copy(alpha = 0.15f))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                    release.format?.let { fmt ->
                        Text(
                            fmt,
                            color = AppColors.textMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                Text(
                    text = release.title,
                    color = AppColors.text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable(onClick = onInfo),
                )

                Text(
                    text = release.airTime ?: "Recently released",
                    color = AppColors.textDim,
                    fontSize = 12.sp,
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onWatch,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Watch Now", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onInfo,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    ) {
                        Text("Info", fontSize = 12.sp)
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
                CircularProgressIndicator(color = AppColors.accent)
            }
        }
        mentions.isEmpty() -> {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = AppColors.textMuted, modifier = Modifier.size(44.dp))
                    Text("No tagged messages or mentions yet", color = AppColors.textMuted, fontSize = 14.sp)
                    Button(onClick = onRetry) { Text("Refresh Community") }
                }
            }
        }
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) 32.dp else 16.dp,
                    vertical = 12.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                items(mentions, key = { it.id }) { item ->
                    CommunityMentionCard(
                        mention = item,
                        onClick = { onOpenChat(item.targetId) },
                        modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun CommunityMentionCard(
    mention: CommunityMentionItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (mention.isMention) AppColors.accent.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.03f),
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (mention.isMention) AppColors.accent.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.06f),
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ProfileAvatar(
                    url = mention.authorAvatarUrl,
                    avatarSize = 36.dp,
                    contentDescription = mention.authorUsername,
                )

                Column(Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            mention.authorUsername,
                            color = AppColors.text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        if (mention.isMention) {
                            Text(
                                "Tagged you",
                                color = AppColors.accent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(AppColors.accent.copy(alpha = 0.2f))
                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                            )
                        }
                    }

                    Text(
                        "${mention.contextType} · ${mention.timestamp}",
                        color = AppColors.textDim,
                        fontSize = 11.sp,
                    )
                }

                IconButton(onClick = onClick) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Open", tint = AppColors.textMuted, modifier = Modifier.size(18.dp))
                }
            }

            Text(
                text = mention.snippet,
                color = AppColors.textMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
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
                CircularProgressIndicator(color = AppColors.accent)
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
                Text(state.error ?: "Failed to load team notices", color = AppColors.textMuted)
                Button(onClick = { viewModel.loadAnnouncements(force = true) }) { Text("Retry") }
            }
        }
        state.announcements.isEmpty() -> {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("No official team notices yet", color = AppColors.textMuted, fontSize = 14.sp)
            }
        }
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) 32.dp else 16.dp,
                    vertical = 12.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                items(state.announcements, key = { it.id }) { announcement ->
                    AnnouncementCard(
                        announcement = announcement,
                        onUpvote = { viewModel.toggleUpvote(announcement.id) },
                        onPollVote = { optionId -> viewModel.votePoll(announcement.id, optionId) },
                        onOpenUrl = { url -> runCatching { uriHandler.openUri(url) } },
                        modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                    )
                }
                if (state.hasMore) {
                    item {
                        TextButton(
                            onClick = viewModel::loadMore,
                            modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp),
                        ) {
                            Text(
                                if (state.isLoading) "Loading…" else "Load more notices",
                                color = AppColors.accent,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnnouncementCard(
    announcement: Announcement,
    onUpvote: () -> Unit,
    onPollVote: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.03f))
            .border(
                1.dp,
                if (announcement.pinned) AppColors.accent.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.06f),
                RoundedCornerShape(16.dp),
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ProfileAvatar(
                url = announcement.author.avatarUrl,
                avatarSize = 34.dp,
                contentDescription = announcement.author.username,
            )
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        announcement.title,
                        color = AppColors.text,
                        fontSize = 16.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (announcement.pinned) {
                        Icon(Icons.Default.PushPin, contentDescription = "Pinned", tint = AppColors.accent, modifier = Modifier.size(14.dp))
                    }
                    if (!announcement.read) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(AppColors.accent),
                        )
                    }
                }
                Text(
                    "${announcement.author.username} · ${formatAnnouncementDate(announcement.publishedAt ?: announcement.createdAt)}",
                    color = AppColors.textDim,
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
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.25f))
                    .clickable { onOpenUrl(url) },
            )
        }

        announcement.media.videoUrl?.takeIf { it.isNotBlank() }?.let { url ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .clickable { onOpenUrl(url) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Default.PlayCircle, contentDescription = null, tint = AppColors.accent, modifier = Modifier.size(26.dp))
                Column(Modifier.weight(1f)) {
                    Text("Watch video", color = AppColors.text, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    Text(url, color = AppColors.textDim, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        announcement.poll?.takeIf { it.options.isNotEmpty() }?.let { poll ->
            AnnouncementPollView(poll = poll, onVote = onPollVote)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (announcement.upvoted) Color(0xFFFF5A7D).copy(alpha = 0.14f)
                        else Color.White.copy(alpha = 0.05f),
                    )
                    .clickable(onClick = onUpvote)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = if (announcement.upvoted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Upvote",
                    tint = if (announcement.upvoted) Color(0xFFFF5A7D) else AppColors.textMuted,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = announcement.upvoteCount.toString(),
                    color = if (announcement.upvoted) Color(0xFFFF5A7D) else AppColors.textMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun AnnouncementPollView(
    poll: AnnouncementPoll,
    onVote: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalVotes = poll.options.sumOf { it.votes }.coerceAtLeast(1)
    val hasVoted = poll.myOptionId != null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        poll.question?.takeIf { it.isNotBlank() }?.let { q ->
            Text(q, color = AppColors.text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
        poll.options.forEach { opt ->
            val percent = (opt.votes.toFloat() / totalVotes.toFloat()).coerceIn(0f, 1f)
            val selected = poll.myOptionId == opt.id
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (selected) AppColors.accent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.03f),
                    )
                    .clickable { onVote(opt.id) }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        opt.text,
                        color = if (selected) AppColors.accent else AppColors.text,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 13.sp,
                    )
                    if (hasVoted) {
                        Text(
                            "${(percent * 100).toInt()}%",
                            color = AppColors.textMuted,
                            fontSize = 11.sp,
                        )
                    }
                }
                if (hasVoted) {
                    LinearProgressIndicator(
                        progress = { percent },
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(999.dp)),
                        color = if (selected) AppColors.accent else AppColors.textMuted.copy(alpha = 0.6f),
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
        color = AppColors.textMuted,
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
        title = { Text("New announcement", fontWeight = FontWeight.Bold) },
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
            ) {
                Text(if (saving) "Posting…" else "Post")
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
