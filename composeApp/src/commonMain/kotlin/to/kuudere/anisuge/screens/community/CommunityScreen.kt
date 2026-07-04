package to.kuudere.anisuge.screens.community

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import to.kuudere.anisuge.data.models.CommunityPost
import to.kuudere.anisuge.data.models.CommunityLeaderboardUser

private val BG = Color(0xFF0F0F1A)
private val BG_CARD = Color(0xFF1A1A2E)
private val TEXT = Color.White
private val MUTED = Color(0xFF8888AA)
private val ACCENT = Color(0xFFBF80FF)
private val GOLD = Color(0xFFFFD700)
private val SILVER = Color(0xFFC0C0C0)
private val BRONZE = Color(0xFFCD7F32)

@Composable
fun CommunityScreen(
    viewModel: CommunityViewModel,
    onBack: () -> Unit = {},
    onProfileClick: (String) -> Unit = {},
) {
    val state = viewModel.uiState.value
    val tabs = listOf("Feed", "Trending", "Leaderboard")
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().background(BG)) {
        // Top bar
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.clip(CircleShape).clickable(onClick = onBack).padding(8.dp)
            ) {
                androidx.compose.material3.Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TEXT,
                )
            }
            Text(
                "Community",
                color = TEXT,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f).padding(start = 8.dp),
            )
            if (state.stats.onlineCount > 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF4CAF50))
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${state.stats.onlineCount} online",
                        color = MUTED,
                        fontSize = 11.sp,
                    )
                }
            }
        }

        TabRow(
            selectedTabIndex = pagerState.currentPage,
            containerColor = Color.Transparent,
            contentColor = TEXT,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage]),
                    color = ACCENT,
                )
            },
        ) {
            tabs.forEachIndexed { index, label ->
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = { coroutineScope.launch { pagerState.animateScrollToPage(index) } },
                    text = {
                        val icon = when (index) {
                            0 -> Icons.Outlined.Forum
                            1 -> Icons.Outlined.LocalFireDepartment
                            2 -> Icons.Outlined.Star
                            else -> null
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (icon != null) {
                                androidx.compose.material3.Icon(
                                    icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (pagerState.currentPage == index) TEXT else MUTED,
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                            Text(label, color = if (pagerState.currentPage == index) TEXT else MUTED)
                        }
                    },
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            LaunchedEffect(page) { viewModel.selectTab(page) }

            when (page) {
                0 -> FeedTab(state, viewModel)
                1 -> TrendingTab(state)
                2 -> LeaderboardTab(state, viewModel, onProfileClick)
            }
        }
    }
}

@Composable
private fun FeedTab(state: CommunityUiState, viewModel: CommunityViewModel) {
    val sortOptions = listOf("hot" to "Hot", "new" to "New", "top" to "Top")

    Column(Modifier.fillMaxSize()) {
        // Sort chips
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            sortOptions.forEach { (value, label) ->
                val isSelected = state.sortOption == value
                Box(
                    Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) ACCENT.copy(alpha = 0.2f) else BG_CARD)
                        .clickable { viewModel.loadPosts(value) }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Text(
                        label,
                        color = if (isSelected) ACCENT else MUTED,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }

        if (state.isLoading && state.posts.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ACCENT, modifier = Modifier.size(32.dp))
            }
        } else if (state.posts.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No posts yet", color = MUTED, fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(state.posts, key = { _, post -> post.id }) { _, post ->
                    PostCard(post)
                }
            }
        }
    }
}

@Composable
private fun TrendingTab(state: CommunityUiState) {
    if (state.trendingPosts.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No trending posts", color = MUTED, fontSize = 14.sp)
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(state.trendingPosts, key = { _, post -> post.id }) { _, post ->
                PostCard(post, showTrendingBadge = true)
            }
        }
    }
}

@Composable
private fun LeaderboardTab(
    state: CommunityUiState,
    viewModel: CommunityViewModel,
    onProfileClick: (String) -> Unit,
) {
    val periods = listOf("all" to "All Time", "monthly" to "Monthly", "weekly" to "Weekly")

    Column(Modifier.fillMaxSize()) {
        // Period chips
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            periods.forEach { (value, label) ->
                val isSelected = state.leaderboardPeriod == value
                Box(
                    Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) ACCENT.copy(alpha = 0.2f) else BG_CARD)
                        .clickable { viewModel.loadLeaderboard(value) }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Text(
                        label,
                        color = if (isSelected) ACCENT else MUTED,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }

        if (state.leaderboard.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No leaderboard data", color = MUTED, fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                itemsIndexed(state.leaderboard, key = { _, user -> user.username }) { index, user ->
                    LeaderboardCard(user, rank = index + 1, onClick = { onProfileClick(user.username) })
                }
            }
        }
    }
}

@Composable
private fun PostCard(post: CommunityPost, showTrendingBadge: Boolean = false) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(BG_CARD)
            .padding(14.dp),
    ) {
        // Header: author + badges
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Avatar
            Box(
                Modifier.size(28.dp).clip(CircleShape).background(ACCENT.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center,
            ) {
                if (post.authorPfp.isNullOrBlank()) {
                    androidx.compose.material3.Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = ACCENT,
                        modifier = Modifier.size(16.dp),
                    )
                } else {
                    AsyncImage(
                        model = post.authorPfp,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                post.author ?: "Unknown",
                color = TEXT,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
            if (post.pinned) {
                Spacer(Modifier.width(6.dp))
                androidx.compose.material3.Icon(
                    Icons.Default.PushPin,
                    contentDescription = "Pinned",
                    tint = ACCENT,
                    modifier = Modifier.size(14.dp),
                )
            }
            if (showTrendingBadge) {
                Spacer(Modifier.width(6.dp))
                androidx.compose.material3.Icon(
                    Icons.Default.LocalFireDepartment,
                    contentDescription = "Trending",
                    tint = Color(0xFFFF6B35),
                    modifier = Modifier.size(14.dp),
                )
            }
            if (post.spoiler) {
                Spacer(Modifier.width(6.dp))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFFF4444).copy(alpha = 0.2f))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text("Spoiler", color = Color(0xFFFF4444), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Title
        Text(
            post.title,
            color = TEXT,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        // Content preview
        if (post.content.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                post.content,
                color = MUTED,
                fontSize = 13.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // Footer: votes + comments
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Icon(
                    Icons.Default.ArrowUpward,
                    contentDescription = null,
                    tint = MUTED,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(3.dp))
                Text("${post.upvotes - post.downvotes}", color = MUTED, fontSize = 12.sp)
            }
            Spacer(Modifier.width(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Icon(
                    Icons.Default.ChatBubbleOutline,
                    contentDescription = null,
                    tint = MUTED,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(3.dp))
                Text("${post.commentCount}", color = MUTED, fontSize = 12.sp)
            }
            Spacer(Modifier.weight(1f))
            if (!post.createdAt.isNullOrBlank()) {
                Text(post.createdAt, color = MUTED.copy(alpha = 0.6f), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun LeaderboardCard(user: LeaderboardUser, rank: Int, onClick: () -> Unit) {
    val rankColor = when (rank) {
        1 -> GOLD
        2 -> SILVER
        3 -> BRONZE
        else -> MUTED
    }

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(BG_CARD)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Rank
        Box(
            Modifier.size(28.dp).clip(CircleShape).background(rankColor.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "$rank",
                color = rankColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        Spacer(Modifier.width(12.dp))

        // Avatar
        Box(
            Modifier.size(32.dp).clip(CircleShape).background(ACCENT.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center,
        ) {
            if (user.avatar.isNullOrBlank()) {
                androidx.compose.material3.Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = ACCENT,
                    modifier = Modifier.size(18.dp),
                )
            } else {
                AsyncImage(
                    model = user.avatar,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }

        Spacer(Modifier.width(10.dp))

        Text(
            user.username,
            color = TEXT,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )

        // Aura
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.Icon(
                Icons.Default.Whatshot,
                contentDescription = null,
                tint = ACCENT,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                "${user.aura}",
                color = ACCENT,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
