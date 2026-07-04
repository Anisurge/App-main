package to.kuudere.anisuge.screens.notifications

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import to.kuudere.anisuge.data.services.NotificationItem

private val BG_CARD = Color(0xFF1A1A2E)
private val TEXT = Color.White
private val MUTED = Color(0xFF8888AA)
private val ACCENT = Color(0xFFBF80FF)

@Composable
fun NotificationsScreen(
    viewModel: NotificationsViewModel,
    onBack: () -> Unit = {},
    onAnimeClick: (String) -> Unit = {},
) {
    val state = viewModel.uiState.value
    val tabs = listOf("anime" to "Anime", "community" to "Community", "system" to "System")
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().background(Color(0xFF0F0F1A))) {
        // Top bar
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.clip(CircleShape).clickable(onClick = onBack)
                    .padding(8.dp)
            ) {
                androidx.compose.material3.Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TEXT,
                )
            }
            Text(
                "Notifications",
                color = TEXT,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f).padding(start = 8.dp),
            )
            if (state.unreadCount.total > 0) {
                TextButton(onClick = { viewModel.markAllRead(tabs[pagerState.currentPage].first) }) {
                    androidx.compose.material3.Icon(
                        Icons.Outlined.DoneAll,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (state.isMarkingRead) MUTED else ACCENT,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Mark read", color = ACCENT, fontSize = 12.sp)
                }
            }
        }

        // Tab row with unread badges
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
            tabs.forEachIndexed { index, (type, label) ->
                val count = when (type) {
                    "anime" -> state.unreadCount.anime
                    "community" -> state.unreadCount.community
                    "system" -> state.unreadCount.system
                    else -> 0
                }
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = { coroutineScope.launch { pagerState.animateScrollToPage(index) } },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(label, color = if (pagerState.currentPage == index) TEXT else MUTED)
                            if (count > 0) {
                                Spacer(Modifier.width(6.dp))
                                Box(
                                    Modifier
                                        .height(18.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(ACCENT)
                                        .padding(horizontal = 6.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        if (count > 99) "99+" else "$count",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    },
                )
            }
        }

        // Pages
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val type = tabs[page].first
            val notifications = when (type) {
                "anime" -> state.animeNotifications
                "community" -> state.communityNotifications
                "system" -> state.systemNotifications
                else -> emptyList()
            }

            LaunchedEffect(page) {
                viewModel.selectTab(type)
            }

            if (state.isLoading && notifications.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ACCENT, modifier = Modifier.size(32.dp))
                }
            } else if (notifications.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        androidx.compose.material3.Icon(
                            Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = MUTED,
                            modifier = Modifier.size(48.dp),
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("No notifications yet", color = MUTED, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(notifications, key = { it.id }) { notification ->
                        NotificationCard(
                            notification = notification,
                            onClick = {
                                if (notification.animeId != null) {
                                    onAnimeClick(notification.animeId)
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(
    notification: NotificationItem,
    onClick: () -> Unit,
) {
    val bgColor = if (!notification.read) BG_CARD else BG_CARD.copy(alpha = 0.6f)

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Icon based on type
        val icon: ImageVector = when (notification.type.lowercase()) {
            "anime_comments", "community" -> Icons.Outlined.Forum
            "new_episode", "anime" -> Icons.Outlined.LiveTv
            "system", "maintenance", "announcement" -> Icons.Outlined.Settings
            else -> Icons.Outlined.Notifications
        }
        Box(
            Modifier.size(36.dp).clip(CircleShape).background(ACCENT.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.material3.Icon(
                icon,
                contentDescription = null,
                tint = ACCENT,
                modifier = Modifier.size(18.dp),
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            if (!notification.title.isNullOrBlank()) {
                Text(
                    notification.title,
                    color = TEXT,
                    fontSize = 13.sp,
                    fontWeight = if (!notification.read) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!notification.body.isNullOrBlank()) {
                Text(
                    notification.body,
                    color = MUTED,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!notification.createdAt.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    notification.createdAt,
                    color = MUTED.copy(alpha = 0.6f),
                    fontSize = 10.sp,
                )
            }
        }

        if (!notification.read) {
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier.size(8.dp).clip(CircleShape).background(ACCENT),
            )
        }
    }
}
