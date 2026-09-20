package com.r3ap3redit.anisurgex.screens.home

import com.r3ap3redit.anisurgex.ui.OfflineState
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.data.models.UserProfile
import com.r3ap3redit.anisurgex.data.models.Announcement
import com.r3ap3redit.anisurgex.screens.announcements.AnnouncementsUiState
import androidx.compose.material.icons.outlined.Person

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.Crossfade
import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.logo_txt
import org.jetbrains.compose.resources.painterResource
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.outlined.Bookmark
import com.r3ap3redit.anisurgex.ui.WatchlistBottomSheet
import com.r3ap3redit.anisurgex.AppComponent
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import com.r3ap3redit.anisurgex.screens.settings.SettingsTab
import com.r3ap3redit.anisurgex.screens.settings.SettingsScreen
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.WatchLater
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.ui.Alignment
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.max
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalWindowInfo
import kotlin.math.absoluteValue
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.data.models.AnimeItem
import com.r3ap3redit.anisurgex.data.models.ContinueWatchingItem
import com.r3ap3redit.anisurgex.data.models.RowId
import com.r3ap3redit.anisurgex.utils.DownloadManager
import com.r3ap3redit.anisurgex.utils.DownloadTask
import com.r3ap3redit.anisurgex.utils.formatFloat
import com.r3ap3redit.anisurgex.utils.padTwo
import com.r3ap3redit.anisurgex.platform.DraggableWindowArea
import com.r3ap3redit.anisurgex.platform.WindowManagementButtons
import com.r3ap3redit.anisurgex.screens.search.SearchScreen
import com.r3ap3redit.anisurgex.screens.search.SearchViewModel
import com.r3ap3redit.anisurgex.screens.watchlist.WatchlistScreen
import com.r3ap3redit.anisurgex.screens.watchlist.WatchlistViewModel
import com.r3ap3redit.anisurgex.screens.schedule.ScheduleScreen
import com.r3ap3redit.anisurgex.screens.schedule.ScheduleViewModel
import com.r3ap3redit.anisurgex.screens.chat.LiveChatScreen
import com.r3ap3redit.anisurgex.screens.chat.LiveChatViewModel
import com.r3ap3redit.anisurgex.screens.settings.SettingsScreen
import com.r3ap3redit.anisurgex.screens.settings.SettingsViewModel
import com.r3ap3redit.anisurgex.ui.AnimeCard
import com.r3ap3redit.anisurgex.ui.ConfirmDialog
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.i18n.AppStrings
import com.r3ap3redit.anisurgex.i18n.resolveDisplayTitle
import com.r3ap3redit.anisurgex.platform.isAndroidTvPlatform
import com.r3ap3redit.anisurgex.platform.isDesktopPlatform
import androidx.compose.runtime.SideEffect
import com.r3ap3redit.anisurgex.ui.ProfileAvatar
import com.r3ap3redit.anisurgex.ui.navFocusChain
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex

enum class AnisugTab { Home, Search, Calendar, Bookmarks, Downloads, Settings }

data class NotificationPreview(
    val category: String,
    val title: String,
    val body: String,
    val imageUrl: String? = null,
    val isRead: Boolean = false,
    val id: String? = null,
    val onClick: () -> Unit = {},
)

@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel,
    searchViewModel: SearchViewModel,
    watchlistViewModel: WatchlistViewModel,
    scheduleViewModel: ScheduleViewModel,
    settingsViewModel: SettingsViewModel,
    onAnimeClick: (String) -> Unit,
    onWatchClick: (String, String, Int, String?, Double?) -> Unit,
    onWatchOffline: (String, Int, String, String) -> Unit = { _, _, _, _ -> },
    onLogout: () -> Unit = {},
    onExit: () -> Unit = {},
    onViewContinueWatchingMore: () -> Unit = {},
    onViewLatestEpisodesMore: () -> Unit = {},
    onViewNewOnAppMore: () -> Unit = {},
    liveChatViewModel: LiveChatViewModel,
    onLiveChatClick: () -> Unit = {},
    onAnnouncementsClick: () -> Unit = {},
    onGamesClick: () -> Unit = {},
    onAiChatClick: () -> Unit = {},
    onW2gClick: () -> Unit = {},
    onLiveChatSignIn: () -> Unit = {},
    onChatAction: (String) -> Unit = {},
    announcementUnreadCount: Int = 0,
    notificationItems: List<NotificationPreview> = emptyList(),
    onOpenLayoutEditor: () -> Unit = {},
    startOnDownloads: Boolean = false,
    startTab: String? = null,
    startSettingsTab: SettingsTab? = null,
    onHomeBackActionChange: ((() -> Boolean)?) -> Unit = {},
) {
    val strings = LocalAppStrings.current
    val homeState by homeViewModel.uiState.collectAsState()
    val settingsState by settingsViewModel.uiState.collectAsState()
    val liveChatState by liveChatViewModel.uiState.collectAsState()
    val chatUnreadCount = liveChatState.unreadCount

    // Chat WS for unread badge — delay so first home paint is not competing with chat.
    LaunchedEffect(homeState.userProfile?.effectiveId) {
        if (homeState.userProfile != null) {
            kotlinx.coroutines.delay(1_200)
            liveChatViewModel.ensureBackgroundConnection()
        }
    }
    var initialSettingsTab by remember(startSettingsTab) { mutableStateOf(startSettingsTab) }
    var currentTab by rememberSaveable(
        startOnDownloads,
        startTab,
        startSettingsTab,
        stateSaver = Saver(
            save = { it.name },
            restore = { saved -> AnisugTab.entries.firstOrNull { it.name == saved } ?: AnisugTab.Home }
        )
    ) {
        val initial = if (startOnDownloads) AnisugTab.Downloads else {
            AnisugTab.entries.firstOrNull { it.name.equals(startTab, ignoreCase = true) } ?: AnisugTab.Home
        }
        mutableStateOf(initial)
    }
    var prevTabIndex by remember { mutableStateOf(0) }
    // Deep links that re-navigate to home?tab=… / settingsTab=… must switch tabs even when
    // Home is already in the back stack (launchSingleTop updates args, not initial remember).
    LaunchedEffect(startOnDownloads, startTab, startSettingsTab) {
        val target = when {
            startOnDownloads -> AnisugTab.Downloads
            !startTab.isNullOrBlank() ->
                AnisugTab.entries.firstOrNull { it.name.equals(startTab, ignoreCase = true) }
            else -> null
        }
        if (target != null && currentTab != target) {
            prevTabIndex = AnisugTab.entries.indexOf(currentTab)
            currentTab = target
        }
        if (startSettingsTab != null) {
            initialSettingsTab = startSettingsTab
            if (target == AnisugTab.Settings || currentTab == AnisugTab.Settings) {
                settingsViewModel.onTabSelected(startSettingsTab)
                settingsViewModel.openMobileSettingsDetail(startSettingsTab)
            }
        }
    }
    var showWatchlistFor by remember { mutableStateOf<AnimeItem?>(null) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showDesktopLiveChat by rememberSaveable { mutableStateOf(false) }
    var showDesktopNotifications by rememberSaveable { mutableStateOf(false) }
    val hazeState = remember { HazeState() }

    // Function to switch tabs with history tracking
    val switchTab: (AnisugTab, SettingsTab?) -> Unit = { newTab, initialNested ->
        prevTabIndex = AnisugTab.entries.indexOf(currentTab)
        initialSettingsTab = initialNested
        currentTab = newTab
    }

    LaunchedEffect(Unit) {
        // Loging states are now reactive — ViewModels handle their own initial check
        // but we can still trigger a global sync here if needed.
    }

    LaunchedEffect(currentTab) {
        if (currentTab != AnisugTab.Settings) {
            settingsViewModel.closeMobileSettingsDetail()
            if (settingsState.showProfileAccount) {
                settingsViewModel.closeProfileAccount()
            }
        }
        // Schedule data only when Calendar tab is opened — not at app start.
        if (currentTab == AnisugTab.Calendar) {
            scheduleViewModel.ensureLoaded()
        }
    }

    val interceptsAppExitBack =
        showDesktopLiveChat ||
                settingsState.mobileSettingsDetailTab != null ||
                settingsState.showProfileAccount ||
                currentTab != AnisugTab.Home

    SideEffect {
        onHomeBackActionChange(
            if (interceptsAppExitBack) {
                {
                    when {
                        showDesktopLiveChat -> {
                            showDesktopLiveChat = false
                            true
                        }

                        settingsViewModel.handleSettingsBack() -> true
                        currentTab != AnisugTab.Home -> {
                            currentTab = AnisugTab.entries.getOrElse(prevTabIndex) { AnisugTab.Home }
                            true
                        }

                        else -> false
                    }
                }
            } else {
                null
            },
        )
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(AppColors.background)) {
        val isDesktop = maxWidth >= 800.dp

        Column(Modifier.fillMaxSize()) {
            if (isDesktop) {
                Box(Modifier.fillMaxSize()) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .hazeSource(state = hazeState)
                    ) {
                        if (showDesktopLiveChat) {
                            LiveChatScreen(
                                viewModel = liveChatViewModel,
                                onBack = { showDesktopLiveChat = false },
                                onSignIn = onLiveChatSignIn,
                                onAction = onChatAction,
                                announcementUnreadCount = announcementUnreadCount,
                                onAnnouncementsClick = onAnnouncementsClick,
                                onExit = onExit,
                            )
                        } else {
                            // Short fade only — scale + 220ms dual anims felt clanky under Haze.
                            AnimatedContent(
                                targetState = currentTab,
                                transitionSpec = {
                                    fadeIn(tween(90)) togetherWith fadeOut(tween(70))
                                },
                                label = "desktop_tab",
                            ) { tab ->
                                TabContent(
                                    tab = tab,
                                    homeState = homeState,
                                    homeViewModel = homeViewModel,
                                    searchViewModel = searchViewModel,
                                    watchlistViewModel = watchlistViewModel,
                                    scheduleViewModel = scheduleViewModel,
                                    settingsViewModel = settingsViewModel,
                                    onAnimeClick = onAnimeClick,
                                    onWatchClick = onWatchClick,
                                    onWatchOffline = onWatchOffline,
                                    onLogout = { showLogoutConfirm = true },
                                    onViewContinueWatchingMore = onViewContinueWatchingMore,
                                    onWatchlistClick = { showWatchlistFor = it },
                                    onViewLatestEpisodesMore = onViewLatestEpisodesMore,
                                    onViewNewOnAppMore = onViewNewOnAppMore,
                                    onSearchLatest = {
                                        searchViewModel.onSortChange("Latest")
                                        searchViewModel.search()
                                        prevTabIndex = AnisugTab.entries.indexOf(currentTab)
                                        currentTab = AnisugTab.Search
                                    },
                                    onExit = onExit,
                                    onOpenLayoutEditor = onOpenLayoutEditor,
                                    initialSettingsTab = initialSettingsTab,
                                )
                            }
                        }
                    }

                    if (!showDesktopLiveChat) {
                        // Subtle Bottom Gradient Scrim so content glides smoothly behind dock while preserving liquid glass refraction
                        Box(
                            Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(100.dp)
                                .background(
                                    Brush.verticalGradient(
                                        0f to Color.Transparent,
                                        1f to AppColors.background.copy(alpha = 0.40f),
                                    )
                                )
                        )

                        // Floating Glass Dock
                        Box(
                            Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 14.dp)
                        ) {
                            AnisugSidebar(
                                avatarUrl = homeState.userProfile?.effectiveAvatar,
                                avatarFrameUrl = homeState.userProfile?.equippedFrameUrl,
                                avatarOuterFrameUrl = homeState.userProfile?.equippedOuterFrameUrl,
                                selectedTab = currentTab,
                                isLiveChatSelected = showDesktopLiveChat,
                                isLoggingOut = homeState.isLoggingOut,
                                onTabSelect = { tab, nested ->
                                    showDesktopLiveChat = false
                                    switchTab(tab, nested)
                                },
                                onLiveChatClick = { showDesktopLiveChat = true },
                                onAnnouncementsClick = onAnnouncementsClick,
                                onGamesClick = onGamesClick,
                                onAiChatClick = onAiChatClick,
                                onW2gClick = onW2gClick,
                                chatUnreadCount = chatUnreadCount,
                                announcementUnreadCount = announcementUnreadCount,
                                hazeState = hazeState,
                                onLogout = { showLogoutConfirm = true },
                            )
                        }
                    }
                }
            } else {
                // Mobile: Glass layout with overlapping bars
                val density = LocalDensity.current
                var topBarHeightPx by remember { mutableIntStateOf(with(density) { 76.dp.roundToPx() }) }
                var bottomBarHeightPx by remember { mutableIntStateOf(with(density) { 80.dp.roundToPx() }) }
                val topBarHeight = with(density) { topBarHeightPx.toDp() }
                val bottomBarHeight = with(density) { bottomBarHeightPx.toDp() }
                val useFloatingBottomBar = settingsState.floatingBottomNav
                // Home hero draws under the top chrome; black→transparent scrim only after scroll.
                var homeScrollPx by remember { mutableIntStateOf(0) }
                val isHomeTab = currentTab == AnisugTab.Home
                LaunchedEffect(currentTab) {
                    if (!isHomeTab) homeScrollPx = 0
                }
                // 0 at top of home (no black strip), 1 once user has scrolled the feed up.
                val targetScrim = if (isHomeTab) {
                    (homeScrollPx / 96f).coerceIn(0f, 1f)
                } else {
                    1f
                }
                val topScrimProgress by animateFloatAsState(
                    targetValue = targetScrim,
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                    label = "home_top_scrim",
                )
                val hideBottomNavOnDetail = currentTab == AnisugTab.Settings &&
                        (settingsState.mobileSettingsDetailTab != null || settingsState.showProfileAccount)

                Box(Modifier.weight(1f).fillMaxHeight()) {
                    // Content draws under floating chrome so Haze can blur real pixels through the
                    // liquid dock (Image 116). Do NOT reserve a bottom pad here — that left a solid
                    // black band under the pill with nothing to blur. Scroll lists keep their own
                    // end spacers so the last rows stay reachable above the dock.
                    Box(
                        Modifier
                            .fillMaxSize()
                            .hazeSource(state = hazeState)
                            .padding(
                                top = if (isHomeTab || currentTab == AnisugTab.Settings) 0.dp else topBarHeight,
                                // Full-height bar only: reserve space. Floating liquid dock: 0.
                                bottom = if (useFloatingBottomBar || hideBottomNavOnDetail) 0.dp else bottomBarHeight,
                            )
                    ) {
                        // Smooth fluid tab switch
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                (fadeIn(tween(180, easing = FastOutSlowInEasing)) + scaleIn(initialScale = 0.988f, animationSpec = tween(180, easing = FastOutSlowInEasing)))
                                    .togetherWith(fadeOut(tween(120)))
                            },
                            label = "mobile_tab",
                        ) { tab ->
                            TabContent(
                                tab = tab,
                                homeState = homeState,
                                homeViewModel = homeViewModel,
                                searchViewModel = searchViewModel,
                                watchlistViewModel = watchlistViewModel,
                                scheduleViewModel = scheduleViewModel,
                                settingsViewModel = settingsViewModel,
                                onAnimeClick = onAnimeClick,
                                onWatchClick = onWatchClick,
                                onWatchOffline = onWatchOffline,
                                onLogout = { showLogoutConfirm = true },
                                onViewContinueWatchingMore = onViewContinueWatchingMore,
                                onWatchlistClick = { showWatchlistFor = it },
                                onViewLatestEpisodesMore = onViewLatestEpisodesMore,
                                onViewNewOnAppMore = onViewNewOnAppMore,
                                onSearchLatest = {
                                    searchViewModel.onSortChange("Latest")
                                    searchViewModel.search()
                                    prevTabIndex = AnisugTab.entries.indexOf(currentTab)
                                    currentTab = AnisugTab.Search
                                },
                                onExit = onExit,
                                onOpenLayoutEditor = onOpenLayoutEditor,
                                initialSettingsTab = initialSettingsTab,
                                onHomeScrollOffsetChange = { homeScrollPx = it },
                            )
                        }
                    }

                    // Top Bar — measured so non-home tabs know how tall it is
                    if (currentTab != AnisugTab.Settings) {
                        MobileTopBar(
                            avatarUrl = homeState.userProfile?.effectiveAvatar,
                            avatarFrameUrl = homeState.userProfile?.equippedFrameUrl,
                            avatarOuterFrameUrl = homeState.userProfile?.equippedOuterFrameUrl,
                            onDownloadClick = {
                                prevTabIndex = AnisugTab.entries.indexOf(currentTab)
                                currentTab = AnisugTab.Downloads
                            },
                            onProfileClick = {
                                settingsViewModel.openMobileSettingsDetail(SettingsTab.Profile)
                                settingsViewModel.onTabSelected(SettingsTab.Profile)
                                switchTab(AnisugTab.Settings, SettingsTab.Profile)
                            },
                            onLiveChatClick = onLiveChatClick,
                            onAnnouncementsClick = onAnnouncementsClick,
                            onGamesClick = onGamesClick,
                            onAiChatClick = onAiChatClick,
                            onW2gClick = onW2gClick,
                            chatUnreadCount = chatUnreadCount,
                            announcementUnreadCount = announcementUnreadCount,
                            notificationItems = notificationItems,
                            useQuickActionMenu = settingsState.quickActionMenu,
                            hazeState = hazeState,
                            scrimProgress = topScrimProgress,
                            onExit = onExit,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .onGloballyPositioned { topBarHeightPx = it.size.height }
                        )
                    }

                    // Bottom Bar — measured so content knows how tall it is.
                    // Automatically hidden when inside settings sub-detail screens to avoid overlapping controls.
                    androidx.compose.animation.AnimatedVisibility(
                        visible = !hideBottomNavOnDetail,
                        enter = fadeIn(tween(180)) + slideInVertically(tween(180)) { it },
                        exit = fadeOut(tween(150)) + slideOutVertically(tween(150)) { it },
                        modifier = Modifier.align(Alignment.BottomCenter),
                    ) {
                        if (useFloatingBottomBar) {
                            AnisugBottomBar(
                                selectedTab = currentTab,
                                onTabSelect = { newTab -> switchTab(newTab, null) },
                                hazeState = hazeState,
                                liquidGlass = settingsState.liquidGlassBottomNav,
                                modifier = Modifier
                                    .onGloballyPositioned { bottomBarHeightPx = it.size.height }
                            )
                        } else {
                            NormalAnisugBottomBar(
                                selectedTab = currentTab,
                                onTabSelect = { newTab -> switchTab(newTab, null) },
                                hazeState = hazeState,
                                modifier = Modifier
                                    .onGloballyPositioned { bottomBarHeightPx = it.size.height }
                            )
                        }
                    }
                }
            }
        }

        // ── Watchlist Bottom Sheet ──────────────────────────────────────────
        if (showWatchlistFor != null) {
            WatchlistBottomSheet(
                currentFolder = null, // We don't have this info here easily
                onSelect = { folder ->
                    val anime = showWatchlistFor!!
                    homeViewModel.updateWatchlist(
                        animeId = anime.id,
                        folder = folder,
                        anilistId = anime.anilistId,
                        malId = anime.malId,
                    )
                    showWatchlistFor = null
                },
                onDismiss = { showWatchlistFor = null }
            )
        }

        if (showLogoutConfirm) {
            ConfirmDialog(
                title = strings.logout,
                message = "Are you sure you want to logout of your account? This will end your current session.",
                confirmLabel = strings.logout,
                onConfirm = {
                    showLogoutConfirm = false
                    homeViewModel.logout(onComplete = onLogout)
                },
                onDismiss = { showLogoutConfirm = false }
            )
        }
    }
}

@Composable
private fun TabContent(
    tab: AnisugTab,
    homeState: HomeUiState,
    homeViewModel: HomeViewModel,
    searchViewModel: SearchViewModel,
    watchlistViewModel: WatchlistViewModel,
    scheduleViewModel: ScheduleViewModel,
    settingsViewModel: SettingsViewModel,
    onAnimeClick: (String) -> Unit,
    onWatchClick: (String, String, Int, String?, Double?) -> Unit,
    onWatchOffline: (String, Int, String, String) -> Unit,
    onLogout: () -> Unit,
    onViewContinueWatchingMore: () -> Unit,
    onWatchlistClick: (AnimeItem) -> Unit,
    onViewLatestEpisodesMore: () -> Unit,
    onViewNewOnAppMore: () -> Unit,
    onSearchLatest: () -> Unit,
    onExit: () -> Unit,
    onOpenLayoutEditor: () -> Unit,
    initialSettingsTab: SettingsTab?,
    onHomeScrollOffsetChange: (Int) -> Unit = {},
) {
    Box(Modifier.fillMaxSize()) {
        when (tab) {
            AnisugTab.Home -> {
                AnimatedContent(
                    targetState = homeState.isLoading && homeState.latestAired.isEmpty(),
                    transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(300)) },
                    label = "HomeLoadingTransition"
                ) { isLoading ->
                    when {
                        isLoading ->
                            Box(Modifier.fillMaxSize(), Alignment.Center) {
                                CircularProgressIndicator(color = AppColors.accent, strokeWidth = 3.dp)
                            }

                        homeState.isOffline && homeState.latestAired.isEmpty() ->
                            com.r3ap3redit.anisurgex.ui.OfflineState(
                                onRetry = { homeViewModel.refresh(force = true) },
                                isLoading = homeState.isLoading
                            )

                        homeState.error != null && homeState.latestAired.isEmpty() ->
                            Box(Modifier.fillMaxSize(), Alignment.Center) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Text(
                                        homeState.error,
                                        color = AppColors.textMuted,
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = { homeViewModel.refresh(force = true) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent)
                                    ) { Text("Retry") }
                                }
                            }

                        else -> {
                            val settingsState by settingsViewModel.uiState.collectAsState()
                            HomeContent(
                                homeState,
                                onAnimeClick,
                                onWatchClick,
                                onWatchlistClick = onWatchlistClick,
                                compactCards = settingsState.compactCards,
                                showScoreBadges = settingsState.showScoreBadges,
                                homeDesign = settingsState.homeDesign,
                                onRefresh = { homeViewModel.refresh(force = true) },
                                onViewContinueWatchingMore = onViewContinueWatchingMore,
                                onViewLatestEpisodesMore = onViewLatestEpisodesMore,
                                onViewNewOnAppMore = onViewNewOnAppMore,
                                onExit = onExit,
                                onOpenLayoutEditor = onOpenLayoutEditor,
                                onRemoveContinueItem = { homeViewModel.removeContinueItem(it) },
                                onScrollOffsetChange = onHomeScrollOffsetChange,
                            )
                        }
                    }
                }
            }

            AnisugTab.Search -> SearchScreen(searchViewModel, onAnimeClick, onExit = onExit)
            AnisugTab.Bookmarks -> WatchlistScreen(
                watchlistViewModel,
                onAnimeClick,
                onExit = onExit,
            )
            AnisugTab.Calendar -> {
                val settingsState by settingsViewModel.uiState.collectAsState()
                ScheduleScreen(
                    viewModel = scheduleViewModel,
                    onAnimeClick = onAnimeClick,
                    onExit = onExit,
                    useLegacyUi = settingsState.legacyScheduleUi,
                )
            }

            AnisugTab.Downloads -> DownloadsTab(onWatchOffline, onExit = onExit)
            AnisugTab.Settings -> SettingsScreen(
                viewModel = settingsViewModel,
                onLogout = onLogout,
                onRefresh = { homeViewModel.refresh(force = true) },
                isLoggingOut = homeState.isLoggingOut,
                initialTab = initialSettingsTab,
                onExit = onExit,
                onOpenHomeLayout = onOpenLayoutEditor,
            )
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun HomeContent(
    state: HomeUiState,
    onAnimeClick: (String) -> Unit,
    onWatchClick: (String, String, Int, String?, Double?) -> Unit,
    onWatchlistClick: (AnimeItem) -> Unit,
    compactCards: Boolean = false,
    showScoreBadges: Boolean = true,
    homeDesign: String = "classic",
    onRefresh: () -> Unit = {},
    onViewContinueWatchingMore: () -> Unit = {},
    onViewLatestEpisodesMore: () -> Unit = {},
    onViewNewOnAppMore: () -> Unit = {},
    onExit: () -> Unit = {},
    onOpenLayoutEditor: () -> Unit = {},
    onRemoveContinueItem: (ContinueWatchingItem) -> Unit = {},
    onScrollOffsetChange: (Int) -> Unit = {},
) {
    val scrollState = rememberScrollState()
    val strings = LocalAppStrings.current

    val design = if (homeDesign.isNullOrBlank()) "classic" else homeDesign
    val useMinimalistic = design == "minimalistic"
    val useExpandedCarousel = design == "expanded"
    val useNeo = design == "neo"

    // Classic design uses this Column scroll; other designs report via their own callbacks.
    LaunchedEffect(useMinimalistic, useNeo, scrollState) {
        if (useMinimalistic || useNeo) return@LaunchedEffect
        snapshotFlow { scrollState.value }
            .distinctUntilChanged()
            .collect { onScrollOffsetChange(it) }
    }

    val innerContent: @Composable () -> Unit = {
        if (useMinimalistic) {
            MinimalisticHomeContent(
                state = state,
                onAnimeClick = onAnimeClick,
                onWatchClick = onWatchClick,
                onViewContinueWatchingMore = onViewContinueWatchingMore,
                onViewLatestEpisodesMore = onViewLatestEpisodesMore,
                onViewNewOnAppMore = onViewNewOnAppMore,
                onRemoveContinueItem = onRemoveContinueItem,
                showScore = showScoreBadges,
                onScrollOffsetChange = onScrollOffsetChange,
            )
        } else if (useNeo) {
            NeoHomeContent(
                state = state,
                onAnimeClick = onAnimeClick,
                onWatchClick = onWatchClick,
                onViewContinueWatchingMore = onViewContinueWatchingMore,
                onViewLatestEpisodesMore = onViewLatestEpisodesMore,
                onViewNewOnAppMore = onViewNewOnAppMore,
                onRemoveContinueItem = onRemoveContinueItem,
                showScore = showScoreBadges,
                onScrollOffsetChange = onScrollOffsetChange,
            )
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(scrollState)) {
                Box(Modifier.fillMaxWidth()) {
                    val heroItems = remember(state.latestAired, state.trendingWeek, state.recommended) {
                        (state.latestAired.ifEmpty { state.trendingWeek }.ifEmpty { state.recommended }).filter { it.activeSlug.isNotBlank() }
                    }
                    if (heroItems.isNotEmpty()) {
                        // ── Hero Carousel ──────────────────────────────────────────────
                        HeroCarousel(
                            items = heroItems,
                            onAnimeClick = { onAnimeClick(it.activeSlug) },
                            onWatchClick = { item, lang, ep -> onWatchClick(item.activeSlug, lang, ep, null, null) },
                            onWatchlistClick = onWatchlistClick,
                            expandedCarousel = useExpandedCarousel
                        )
                    } else if (state.isLoading) {
                        HeroSkeleton()
                    }
                }

                Spacer(Modifier.height(if (isDesktopPlatform) 8.dp else 4.dp))

                // Quick discovery bento chips strip
                HomeQuickActionsBar(
                    onRandomClick = {
                        val candidates = (state.latestAired + state.trendingWeek + state.recommended).filter { it.activeSlug.isNotBlank() }
                        if (candidates.isNotEmpty()) {
                            val pick = candidates.random()
                            onAnimeClick(pick.activeSlug)
                        }
                    },
                    onLatestClick = onViewLatestEpisodesMore,
                    onNewOnClick = onViewNewOnAppMore,
                    onCustomizeClick = onOpenLayoutEditor,
                )

                Spacer(Modifier.height(if (isDesktopPlatform) 10.dp else 6.dp))

                val orderedRows = state.layout.rows.filter { it.visible }.map { it.id }
                val nonEmptyRows = orderedRows.filter { state.hasDataForRow(it) }
                if (orderedRows.isEmpty()) {
                    EmptyLayoutPlaceholder(onOpenEditor = onOpenLayoutEditor)
                } else {
                    nonEmptyRows.forEach { rowId ->
                        when (rowId) {
                            RowId.CONTINUE_WATCHING -> {
                                SectionHeader(title = strings.rowTitle(rowId), onViewMore = onViewContinueWatchingMore)
                                ContinueWatchingRow(
                                    items = state.continueWatching,
                                    onWatchClick = onWatchClick,
                                    onRemove = onRemoveContinueItem,
                                )
                                Spacer(Modifier.height(20.dp))
                            }

                            RowId.LATEST_EPISODES -> AnimeSection(
                                title = strings.rowTitle(rowId),
                                items = state.latestAired,
                                onItemClick = { item -> onAnimeClick(item.activeSlug) },
                                showLatestLangBadge = true,
                                onViewMoreClick = onViewLatestEpisodesMore,
                                compact = compactCards,
                                showScore = showScoreBadges,
                            )

                            RowId.TRENDING_WEEK -> TopRankedAnimeSection(
                                title = strings.rowTitle(rowId),
                                items = state.trendingWeek,
                                onItemClick = { item -> onAnimeClick(item.activeSlug) },
                                showScore = showScoreBadges,
                            )

                            RowId.NEW_SEASONS -> AnimeSection(
                                title = strings.rowTitle(rowId),
                                items = state.newSeasons,
                                onItemClick = { item -> onAnimeClick(item.activeSlug) },
                                showViewMore = false,
                                compact = compactCards,
                                showScore = showScoreBadges,
                            )

                            RowId.NEW_ON_APP -> AnimeSection(
                                title = strings.rowTitle(rowId),
                                items = state.newOnSite,
                                onItemClick = { item -> onAnimeClick(item.activeSlug) },
                                onViewMoreClick = onViewNewOnAppMore,
                                compact = compactCards,
                                showScore = showScoreBadges,
                            )

                            RowId.RECOMMENDED -> AnimeSection(
                                title = strings.rowTitle(rowId),
                                items = state.recommended,
                                onItemClick = { item -> onAnimeClick(item.activeSlug) },
                                showViewMore = false,
                                compact = compactCards,
                                showScore = showScoreBadges,
                            )

                            RowId.UPCOMING -> AnimeSection(
                                title = strings.rowTitle(rowId),
                                items = state.upcoming,
                                onItemClick = { item -> onAnimeClick(item.activeSlug) },
                                showViewMore = false,
                                compact = compactCards,
                                showScore = showScoreBadges,
                            )

                            RowId.HIDDEN_GEMS -> AnimeSection(
                                title = strings.rowTitle(rowId),
                                items = state.hiddenGems,
                                onItemClick = { item -> onAnimeClick(item.activeSlug) },
                                showViewMore = false,
                                compact = compactCards,
                                showScore = showScoreBadges,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(if (isDesktopPlatform) 110.dp else 160.dp))
            }
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val isDesktop = maxWidth >= 1024.dp
        if (isDesktop) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(AppColors.background),
            ) {
                innerContent()
            }
        } else {
            val pullState = androidx.compose.material3.pulltorefresh.rememberPullToRefreshState()
            androidx.compose.material3.pulltorefresh.PullToRefreshBox(
                isRefreshing = state.isLoading,
                onRefresh = onRefresh,
                state = pullState,
                modifier = Modifier.fillMaxSize(),
                indicator = {
                    androidx.compose.material3.pulltorefresh.PullToRefreshDefaults.Indicator(
                        state = pullState,
                        isRefreshing = state.isLoading,
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 80.dp)
                    )
                }
            ) {
                innerContent()
            }
        }
    }
}

private fun HomeUiState.hasDataForRow(id: RowId): Boolean = when (id) {
    RowId.CONTINUE_WATCHING -> continueWatching.isNotEmpty()
    RowId.LATEST_EPISODES -> latestAired.isNotEmpty()
    RowId.TRENDING_WEEK -> trendingWeek.isNotEmpty()
    RowId.NEW_SEASONS -> newSeasons.isNotEmpty()
    RowId.NEW_ON_APP -> newOnSite.isNotEmpty()
    RowId.RECOMMENDED -> recommended.isNotEmpty()
    RowId.UPCOMING -> upcoming.isNotEmpty()
    RowId.HIDDEN_GEMS -> hiddenGems.isNotEmpty()
}

private fun AppStrings.rowTitle(id: RowId): String = when (id) {
    RowId.CONTINUE_WATCHING -> continueWatchingTitle
    RowId.LATEST_EPISODES -> latestEpisodesTitle
    RowId.TRENDING_WEEK -> trendingWeekTitle
    RowId.NEW_SEASONS -> newSeasonsTitle
    RowId.NEW_ON_APP -> newOnAppTitle
    RowId.RECOMMENDED -> recommendedTitle
    RowId.UPCOMING -> upcomingTitle
    RowId.HIDDEN_GEMS -> hiddenGemsTitle
} ?: id.storageId

@Composable
private fun EmptyLayoutPlaceholder(onOpenEditor: () -> Unit) {
    val strings = LocalAppStrings.current
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(strings.homeLayoutEmptyMessage, color = AppColors.textMuted, textAlign = TextAlign.Center)
        Button(onClick = onOpenEditor, colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent)) {
            Text(strings.openLayoutEditor)
        }
    }
}


@Composable
private fun HeroSkeleton() {
    val density = LocalDensity.current
    val windowSize = LocalWindowInfo.current.containerSize
    val screenHeightDp = with(density) { windowSize.height.toDp() }
    val heroHeight = (screenHeightDp * 0.52f).coerceIn(380.dp, 520.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heroHeight)
            .background(Color(0xFF0A0C12))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.45f to Color.Black.copy(alpha = 0.35f),
                        0.75f to Color.Black.copy(alpha = 0.70f),
                        1f to AppColors.background
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 18.dp)
                .padding(bottom = 20.dp)
        ) {
            // Netflix / Spec badge shimmer
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.width(96.dp).height(22.dp).clip(RoundedCornerShape(6.dp)).background(Color.White.copy(alpha = 0.10f)))
                Box(Modifier.width(52.dp).height(22.dp).clip(RoundedCornerShape(5.dp)).background(Color.White.copy(alpha = 0.08f)))
                Box(Modifier.width(72.dp).height(22.dp).clip(RoundedCornerShape(5.dp)).background(Color.White.copy(alpha = 0.08f)))
            }
            Spacer(Modifier.height(8.dp))
            // Subtitle shimmer
            Box(Modifier.width(130.dp).height(12.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFF59E0B).copy(alpha = 0.30f)))
            Spacer(Modifier.height(6.dp))
            // Main title shimmer
            Box(Modifier.width(240.dp).height(28.dp).clip(RoundedCornerShape(6.dp)).background(Color.White.copy(alpha = 0.16f)))
            Spacer(Modifier.height(10.dp))
            // Metadata shimmer
            Box(Modifier.width(180.dp).height(14.dp).clip(RoundedCornerShape(4.dp)).background(Color.White.copy(alpha = 0.08f)))
            Spacer(Modifier.height(14.dp))
            // Button shimmer
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.width(160.dp).height(44.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.22f)))
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.14f)))
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.14f)))
            }
        }
    }
}


// ── Hero Carousel ──────────────────────────────────────────────────────────

@Composable
private fun HeroCarousel(
    items: List<AnimeItem>,
    onAnimeClick: (AnimeItem) -> Unit,
    onWatchClick: (AnimeItem, String, Int) -> Unit,
    onWatchlistClick: (AnimeItem) -> Unit,
    expandedCarousel: Boolean = false,
) {
    var currentIndex by remember { mutableStateOf(0) }
    val item = items[currentIndex]
    val preferredWatchLang = rememberPreferredWatchLang()

    val density = LocalDensity.current
    val windowSize = LocalWindowInfo.current.containerSize
    val screenHeightDp = with(density) { windowSize.height.toDp() }
    // Slightly shorter hero — more content above the fold (Apple TV / macOS feel)
    val carouselHeight = screenHeightDp * 0.54f

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val isDesktop = maxWidth >= 1024.dp
        val isLargeDevice = maxWidth >= 1300.dp

        val posterWidth = if (isLargeDevice) 200.dp else 148.dp
        val bannerWidth = if (isLargeDevice) 320.dp else 220.dp
        val titleSize = if (isLargeDevice) 36.sp else 28.sp
        val titleLineHeight = if (isLargeDevice) 42.sp else 34.sp
        val paddingAmount = if (isLargeDevice) 48.dp else 32.dp
        val rowSpacing = if (isLargeDevice) 32.dp else 20.dp
        val descLines = if (isLargeDevice) 3 else 2

        if (!isDesktop) {
            if (expandedCarousel) {
                HeroCarouselExpanded(
                    items = items,
                    currentIndex = currentIndex,
                    onIndexChange = { currentIndex = it },
                    onWatchClick = onWatchClick,
                    onAnimeClick = onAnimeClick,
                    onWatchlistClick = onWatchlistClick,
                )
            } else {
                FanCarousel(
                    items = items,
                    currentIndex = currentIndex,
                    onIndexChange = { currentIndex = it },
                    onWatchClick = onWatchClick,
                    onAnimeClick = onAnimeClick,
                    onWatchlistClick = onWatchlistClick,
                )
            }
        } else {
            // ── Desktop: macOS / Apple TV style hero ─────────────────────
            val bgColor = AppColors.background
            val isLightTheme = !AppColors.isDark
            // On light theme, text over art needs a dark readability scrim so labels stay white.
            val heroText = if (isLightTheme) Color.White else Color.White
            val heroMuted = Color.White.copy(alpha = if (isLightTheme) 0.72f else 0.55f)
            val heroDim = Color.White.copy(alpha = if (isLightTheme) 0.65f else 0.58f)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(carouselHeight)
                    .background(bgColor)
            ) {
                AnimatedContent(
                    targetState = currentIndex,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(320)) + slideInHorizontally(
                            animationSpec = tween(320),
                            initialOffsetX = { 80 })) togetherWith
                                fadeOut(animationSpec = tween(240))
                    },
                    modifier = Modifier.fillMaxSize()
                ) { targetIndex ->
                    val animItem = items[targetIndex]
                    val imageUrl = animItem.bannerUrl ?: animItem.imageUrl
                    Box(Modifier.fillMaxSize()) {

                        AsyncImage(
                            model = imageUrl,
                            contentDescription = animItem.resolveDisplayTitle(),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )

                        // Theme-aware scrims: light mode uses a dark left/bottom wash so
                        // white type stays readable, then fades into light background.
                        Box(
                            Modifier.fillMaxSize().drawWithCache {
                                val verticalGradient = if (isLightTheme) {
                                    Brush.verticalGradient(
                                        0.2f to Color.Transparent,
                                        0.55f to Color.Black.copy(alpha = 0.35f),
                                        0.78f to Color.Black.copy(alpha = 0.55f),
                                        0.92f to bgColor.copy(alpha = 0.88f),
                                        1.0f to bgColor,
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        0.15f to Color.Transparent,
                                        0.55f to bgColor.copy(alpha = 0.35f),
                                        0.82f to bgColor.copy(alpha = 0.88f),
                                        1.0f to bgColor,
                                    )
                                }
                                val horizontalGradient = if (isLightTheme) {
                                    Brush.horizontalGradient(
                                        0.0f to Color.Black.copy(alpha = 0.72f),
                                        0.4f to Color.Black.copy(alpha = 0.35f),
                                        0.75f to Color.Transparent,
                                    )
                                } else {
                                    Brush.horizontalGradient(
                                        0.0f to bgColor.copy(alpha = 0.72f),
                                        0.45f to bgColor.copy(alpha = 0.28f),
                                        1.0f to Color.Transparent,
                                    )
                                }
                                // Center spotlight radial vignette
                                val radialSpotlight = Brush.radialGradient(
                                    center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.38f),
                                    radius = size.width * 0.72f,
                                    colorStops = arrayOf(
                                        0.0f to Color.Transparent,
                                        0.52f to Color.Transparent,
                                        0.82f to Color.Black.copy(alpha = 0.22f),
                                        1.0f to Color.Black.copy(alpha = 0.48f),
                                    ),
                                )
                                onDrawBehind {
                                    drawRect(brush = horizontalGradient, size = size)
                                    drawRect(brush = verticalGradient, size = size)
                                    drawRect(brush = radialSpotlight, size = size)
                                }
                            }
                        )

                        Row(
                            Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(
                                    start = paddingAmount,
                                    bottom = paddingAmount + 24.dp,
                                    end = paddingAmount,
                                ),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(Modifier.weight(1f, fill = false).widthIn(max = 680.dp).padding(bottom = 4.dp)) {
                                val rawScore: Double? = (animItem.malScore ?: animItem.score)?.toDouble()
                                val scoreDouble: Double? = if (rawScore != null && rawScore > 0.0) {
                                    if (rawScore > 10.0) rawScore / 10.0 else rawScore
                                } else null

                                // Netflix & Apple TV Dynamic Spec Badges
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(bottom = 8.dp),
                                ) {
                                    val rank = (targetIndex % 10) + 1
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFFE50914).copy(alpha = 0.22f))
                                            .border(1.dp, Color(0xFFE50914).copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 9.dp, vertical = 3.5.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text("🔥", fontSize = 11.sp)
                                            Text(
                                                "#$rank IN ANIME TODAY",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Black,
                                                letterSpacing = 0.5.sp,
                                            )
                                        }
                                    }

                                    val formatBadge = (animItem.format ?: animItem.type ?: "TV").uppercase()
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(Color.White.copy(alpha = 0.12f))
                                            .border(0.5.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(5.dp))
                                            .padding(horizontal = 7.dp, vertical = 3.dp),
                                    ) {
                                        Text(
                                            formatBadge,
                                            color = Color.White.copy(alpha = 0.95f),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.4.sp,
                                        )
                                    }

                                    val audioBadge = if (animItem.dubbed > 0 && animItem.subbed > 0) "SUB • DUB" else if (animItem.dubbed > 0) "DUB" else "SUB"
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(Color.White.copy(alpha = 0.12f))
                                            .border(0.5.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(5.dp))
                                            .padding(horizontal = 7.dp, vertical = 3.dp),
                                    ) {
                                        Text(
                                            audioBadge,
                                            color = Color.White.copy(alpha = 0.95f),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.4.sp,
                                        )
                                    }

                                    if (scoreDouble != null) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(Color(0xFFF59E0B).copy(alpha = 0.20f))
                                                .border(0.5.dp, Color(0xFFF59E0B).copy(alpha = 0.45f), RoundedCornerShape(5.dp))
                                                .padding(horizontal = 7.dp, vertical = 3.dp),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Text("⭐", fontSize = 10.sp)
                                                Text(
                                                    "${((scoreDouble * 10).toInt() / 10.0)}",
                                                    color = Color(0xFFFBBF24),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                        }
                                    }
                                }

                                // Glowing arc subtitle
                                val arcSubtitle = remember(animItem) {
                                    val season = animItem.season?.takeIf { it.isNotBlank() } ?: animItem.status?.takeIf { it.isNotBlank() } ?: "SIMULCAST"
                                    val yearStr = animItem.year?.takeIf { it > 0 }?.let { " • $it" } ?: ""
                                    "$season$yearStr".uppercase()
                                }
                                Text(
                                    text = arcSubtitle,
                                    color = Color(0xFFF59E0B),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 2.sp,
                                )
                                Spacer(Modifier.height(4.dp))

                                Text(
                                    text = animItem.resolveDisplayTitle(),
                                    color = heroText,
                                    fontSize = titleSize,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-0.6).sp,
                                    lineHeight = titleLineHeight,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(Modifier.height(8.dp))

                                // Match & Metadata row
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(bottom = 6.dp),
                                ) {
                                    if (scoreDouble != null) {
                                        val matchPct = (scoreDouble * 10).toInt().coerceIn(70, 99)
                                        Text(
                                            "$matchPct% Match",
                                            color = Color(0xFF46D369),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                        Text("•", color = Color.White.copy(alpha = 0.35f), fontSize = 12.sp)
                                    }
                                    val year = animItem.year?.takeIf { it > 0 }?.toString()
                                    if (!year.isNullOrBlank()) {
                                        Text(
                                            year,
                                            color = Color.White.copy(alpha = 0.85f),
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Medium,
                                        )
                                        Text("•", color = Color.White.copy(alpha = 0.35f), fontSize = 12.sp)
                                    }
                                    val epCount = animItem.epCount?.takeIf { it > 0 } ?: animItem.subbed.takeIf { it > 0 }
                                    if (epCount != null && epCount > 0) {
                                        Text(
                                            "$epCount Episodes",
                                            color = Color.White.copy(alpha = 0.85f),
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                }

                                // Genre pills row (desktop)
                                val desktopGenres = animItem.genres.take(4)
                                if (desktopGenres.isNotEmpty()) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(bottom = 2.dp),
                                    ) {
                                        desktopGenres.forEach { genre ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color.White.copy(alpha = 0.14f))
                                                    .border(0.5.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 9.dp, vertical = 4.dp),
                                            ) {
                                                Text(
                                                    genre,
                                                    color = Color.White.copy(alpha = 0.92f),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(12.dp))

                                Text(
                                    text = stripHtmlTags(animItem.description).replace("\n", " ")
                                        .replace("  ", " ").trim(),
                                    color = heroDim,
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp,
                                    maxLines = descLines,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(Modifier.height(18.dp))

                                // Frosted material actions with Apple TV interactions
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val playInter = remember { MutableInteractionSource() }
                                    val playHovered by playInter.collectIsHoveredAsState()
                                    val playScale by animateFloatAsState(
                                        if (playHovered) 1.035f else 1f,
                                        spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
                                        label = "play_btn_scale"
                                    )
                                    Button(
                                        onClick = { onWatchClick(animItem, preferredWatchLang, 1) },
                                        interactionSource = playInter,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = Color.Black
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
                                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                                        modifier = Modifier.graphicsLayer {
                                            scaleX = playScale
                                            scaleY = playScale
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text("Play Now", fontSize = 14.sp, fontWeight = FontWeight.Black)
                                    }

                                    val wlInter = remember { MutableInteractionSource() }
                                    val wlHovered by wlInter.collectIsHoveredAsState()
                                    val wlScale by animateFloatAsState(
                                        if (wlHovered) 1.035f else 1f,
                                        spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
                                        label = "wl_btn_scale"
                                    )
                                    Button(
                                        onClick = { onWatchlistClick(animItem) },
                                        interactionSource = wlInter,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (wlHovered) Color.White.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.14f),
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, if (wlHovered) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.20f)),
                                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                                        modifier = Modifier.graphicsLayer {
                                            scaleX = wlScale
                                            scaleY = wlScale
                                        }
                                    ) {
                                        Icon(
                                            Icons.Outlined.BookmarkBorder,
                                            contentDescription = "Watchlist",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text("Watchlist", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    }

                                    val infoInter = remember { MutableInteractionSource() }
                                    val infoHovered by infoInter.collectIsHoveredAsState()
                                    val infoScale by animateFloatAsState(
                                        if (infoHovered) 1.035f else 1f,
                                        spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
                                        label = "info_btn_scale"
                                    )
                                    Button(
                                        onClick = { onAnimeClick(animItem) },
                                        interactionSource = infoInter,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (infoHovered) Color.White.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.14f),
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, if (infoHovered) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.20f)),
                                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                                        modifier = Modifier.graphicsLayer {
                                            scaleX = infoScale
                                            scaleY = infoScale
                                        }
                                    ) {
                                        Icon(
                                            Icons.Outlined.Info,
                                            contentDescription = "Info",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text("Details", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = paddingAmount, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CarouselNavBtn(Icons.AutoMirrored.Filled.ArrowBack) {
                        currentIndex = (currentIndex - 1 + items.size) % items.size
                    }
                    CarouselNavBtn(Icons.AutoMirrored.Filled.ArrowForward) {
                        currentIndex = (currentIndex + 1) % items.size
                    }
                }

                // Apple-style slim page indicator
                Row(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { index, _ ->
                        val isSelected = index == currentIndex
                        val width = animateDpAsState(if (isSelected) 16.dp else 5.dp, tween(220)).value
                        val color = animateColorAsState(
                            if (isSelected) Color.White else Color.White.copy(alpha = 0.28f),
                            tween(220),
                        ).value
                        Box(
                            Modifier
                                .height(4.dp)
                                .width(width)
                                .clip(RoundedCornerShape(2.dp))
                                .background(color)
                                .clickable { currentIndex = index }
                        )
                    }
                }
            }
        }
    }
}

// ── Small screens carousel ────────────────────────────────────────────────

private const val FAKE_PAGE_COUNT = 10_000  // large enough for "infinite" circular scroll

// Expanded full-bleed hero (toggled via Settings → Appearance)
@Composable
private fun HeroCarouselExpanded(
    items: List<AnimeItem>,
    currentIndex: Int,
    onIndexChange: (Int) -> Unit,
    onWatchClick: (AnimeItem, String, Int) -> Unit,
    onAnimeClick: (AnimeItem) -> Unit,
    onWatchlistClick: (AnimeItem) -> Unit,
) {
    if (items.isEmpty()) return
    val preferredWatchLang = rememberPreferredWatchLang()

    // Fake-infinite pager: start in the middle so user can scroll both directions
    val startPage = (FAKE_PAGE_COUNT / 2) - ((FAKE_PAGE_COUNT / 2) % items.size) + currentIndex
    val pagerState = rememberPagerState(
        initialPage = startPage,
        pageCount = { FAKE_PAGE_COUNT }
    )

    // Map fake page index → real item index
    fun realIndex(fakePage: Int): Int = ((fakePage % items.size) + items.size) % items.size

    // Sync pager changes back to parent
    androidx.compose.runtime.LaunchedEffect(pagerState.currentPage) {
        val real = realIndex(pagerState.currentPage)
        if (real != currentIndex) {
            onIndexChange(real)
        }
    }

    // Auto-scroll every 4 seconds, pauses during user interaction
    androidx.compose.runtime.LaunchedEffect(Unit) {
        while (true) {
            delay(4000)
            if (!pagerState.isScrollInProgress && items.isNotEmpty()) {
                pagerState.animateScrollToPage(pagerState.currentPage + 1)
            }
        }
    }

    val density = LocalDensity.current
    val windowSize = LocalWindowInfo.current.containerSize
    val screenHeightDp = with(density) { windowSize.height.toDp() }
    val heroHeight = screenHeightDp * 0.60f

    Column(Modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth().height(heroHeight)
        ) { fakePage ->
            val pageOffset = (
                    (pagerState.currentPage - fakePage) + pagerState.currentPageOffsetFraction
                    ).absoluteValue
            val contentAlpha = (1f - pageOffset * 1.8f).coerceIn(0f, 1f)
            val item = items[realIndex(fakePage)]
            val heroUrl = item.bannerUrl?.takeIf { it.isNotBlank() }
                ?: if (item.imageUrl.startsWith("http")) item.imageUrl
                else "https://api.reanime.to/img/poster/${item.imageUrl}"

            Box(
                Modifier
                    .fillMaxSize()
                    .clickable { if (pageOffset < 0.5f) onAnimeClick(item) }
            ) {
                AsyncImage(
                    model = heroUrl,
                    contentDescription = item.resolveDisplayTitle(),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Gradient overlay: transparent top → dark bottom
                Box(
                    Modifier.fillMaxSize().drawWithCache {
                        val gradient = Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.08f),
                            0.28f to Color.Transparent,
                            0.58f to Color.Black.copy(alpha = 0.42f),
                            0.82f to Color.Black.copy(alpha = 0.80f),
                            1.0f to AppColors.background
                        )
                        onDrawBehind { drawRect(gradient) }
                    }
                )

                // Episode count badge — top start
                val subCount = item.subbed.let { if (it > 0) it else item.epCount ?: 0 }
                if (subCount > 0) {
                    Row(
                        Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 16.dp, start = 16.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.55f))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.Layers,
                            null,
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(12.dp)
                        )
                        Text("EP $subCount", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Bottom info overlay — fades in/out with page
                Column(
                    Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 18.dp)
                        .graphicsLayer { alpha = contentAlpha }
                ) {
                    // Type + score chips
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!item.type.isNullOrBlank()) {
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    item.type,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        val score = item.score
                        if (score != null && score > 0) {
                            Row(
                                Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color(0xFFfbbf24).copy(alpha = 0.18f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Default.Star,
                                    null,
                                    tint = Color(0xFFfbbf24),
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    formatFloat(score.toDouble(), 1),
                                    color = Color(0xFFfbbf24),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Title
                    Text(
                        text = item.resolveDisplayTitle(),
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 28.sp
                    )

                    // Genres
                    val genresStr = item.genres.take(3).joinToString(" • ")
                    if (genresStr.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = genresStr,
                            color = Color.White.copy(alpha = 0.60f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    // Action buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onWatchClick(item, preferredWatchLang, 1) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(44.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "Watch Now",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                letterSpacing = 0.3.sp
                            )
                        }

                        Box(
                            Modifier
                                .height(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .clickable { onAnimeClick(item) }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Outlined.Info, null, tint = Color.White, modifier = Modifier.size(17.dp))
                                Text("Details", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            }
                        }

                        Box(
                            Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .clickable { onWatchlistClick(item) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.BookmarkBorder,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Page indicator — pill dots
        Spacer(Modifier.height(14.dp))
        val activeReal = realIndex(pagerState.currentPage)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in items.indices) {
                val isActive = activeReal == i
                val dotWidth by animateDpAsState(if (isActive) 20.dp else 5.dp, tween(250))
                val dotColor by animateColorAsState(
                    if (isActive) Color.White else Color.White.copy(alpha = 0.28f),
                    tween(250)
                )
                Box(
                    Modifier
                        .width(dotWidth)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(dotColor)
                )
                if (i < items.size - 1) Spacer(Modifier.width(4.dp))
            }
        }
    }
}


// ── Mobile hero carousel (immersive card, Netflix / Apple TV–style) ────────

@Composable
private fun FanCarousel(
    items: List<AnimeItem>,
    currentIndex: Int,
    onIndexChange: (Int) -> Unit,
    onWatchClick: (AnimeItem, String, Int) -> Unit,
    onAnimeClick: (AnimeItem) -> Unit,
    onWatchlistClick: (AnimeItem) -> Unit,
) {
    if (items.isEmpty()) return
    val preferredWatchLang = rememberPreferredWatchLang()
    val bg = AppColors.background

    val startPage = (FAKE_PAGE_COUNT / 2) - ((FAKE_PAGE_COUNT / 2) % items.size) + currentIndex
    val pagerState = rememberPagerState(
        initialPage = startPage,
        pageCount = { FAKE_PAGE_COUNT },
    )

    fun realIndex(fakePage: Int): Int = ((fakePage % items.size) + items.size) % items.size

    androidx.compose.runtime.LaunchedEffect(pagerState.currentPage) {
        val real = realIndex(pagerState.currentPage)
        if (real != currentIndex) onIndexChange(real)
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        while (true) {
            delay(4500)
            if (!pagerState.isScrollInProgress && items.isNotEmpty()) {
                pagerState.animateScrollToPage(pagerState.currentPage + 1)
            }
        }
    }

    val density = LocalDensity.current
    val windowSize = LocalWindowInfo.current.containerSize
    val screenWidthDp = with(density) { windowSize.width.toDp() }
    val screenHeightDp = with(density) { windowSize.height.toDp() }
    // Tall enough to feel cinematic, short enough to leave room for rows + bottom nav
    val heroHeight = (screenHeightDp * 0.52f).coerceIn(380.dp, 520.dp)

    Column(Modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(heroHeight)
                .background(bg),
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1,
            ) { fakePage ->
                val item = items[realIndex(fakePage)]
                val pageOffset = (
                    (pagerState.currentPage - fakePage) + pagerState.currentPageOffsetFraction
                    ).absoluteValue
                val banner = item.bannerUrl?.takeIf { it.isNotBlank() }
                    ?: (if (item.imageUrl.startsWith("http")) item.imageUrl
                    else "https://api.reanime.to/img/poster/${item.imageUrl}")
                val poster = if (item.imageUrl.startsWith("http")) item.imageUrl
                else "https://api.reanime.to/img/poster/${item.imageUrl}"

                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            // Subtle parallax / dim for off-center pages
                            alpha = 1f - (pageOffset.coerceIn(0f, 1f) * 0.25f)
                        }
                        .clickable {
                            if (fakePage == pagerState.currentPage) onAnimeClick(item)
                        },
                ) {
                    AsyncImage(
                        model = banner,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )

                    // ── Center spotlight radial glow (focus the mid-image) ──────
                    Box(
                        Modifier
                            .fillMaxSize()
                            .drawWithCache {
                                val radial = Brush.radialGradient(
                                    center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.38f),
                                    radius = size.width * 0.7f,
                                    colorStops = arrayOf(
                                        0.0f to Color.Transparent,
                                        0.55f to Color.Transparent,
                                        0.85f to Color.Black.copy(alpha = 0.28f),
                                        1.0f to Color.Black.copy(alpha = 0.55f),
                                    ),
                                )
                                onDrawBehind { drawRect(brush = radial, size = size) }
                            },
                    )

                    // Readability scrims (vertical + horizontal)
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Black.copy(alpha = 0.30f),
                                    0.22f to Color.Transparent,
                                    0.50f to Color.Black.copy(alpha = 0.18f),
                                    0.72f to Color.Black.copy(alpha = 0.68f),
                                    1.0f to bg,
                                ),
                            ),
                    )
                    // Bottom content stack
                    Column(
                        Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .padding(bottom = 16.dp),
                    ) {
                        val rawScore: Double? = (item.malScore ?: item.score)?.toDouble()
                        val scoreDouble: Double? = if (rawScore != null && rawScore > 0.0) {
                            if (rawScore > 10.0) rawScore / 10.0 else rawScore
                        } else null

                        // ── Netflix & Apple TV Hybrid Spec Badges ──────────────
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 6.dp),
                        ) {
                            val rank = (realIndex(fakePage) % 10) + 1
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFE50914).copy(alpha = 0.22f))
                                    .border(1.dp, Color(0xFFE50914).copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 7.dp, vertical = 2.5.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text("🔥", fontSize = 10.sp)
                                    Text(
                                        "#$rank in Anime Today",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.4.sp,
                                    )
                                }
                            }

                            val formatBadge = (item.format ?: item.type ?: "TV").uppercase()
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .border(0.5.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(5.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.5.dp),
                            ) {
                                Text(
                                    formatBadge,
                                    color = Color.White.copy(alpha = 0.95f),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.3.sp,
                                )
                            }

                            val audioBadge = if (item.dubbed > 0 && item.subbed > 0) "SUB • DUB" else if (item.dubbed > 0) "DUB" else "SUB"
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .border(0.5.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(5.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.5.dp),
                            ) {
                                Text(
                                    audioBadge,
                                    color = Color.White.copy(alpha = 0.95f),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.3.sp,
                                )
                            }

                            if (scoreDouble != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Color(0xFFF59E0B).copy(alpha = 0.20f))
                                        .border(0.5.dp, Color(0xFFF59E0B).copy(alpha = 0.45f), RoundedCornerShape(5.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.5.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text("⭐", fontSize = 9.sp)
                                        Text(
                                            "${((scoreDouble * 10).toInt() / 10.0)}",
                                            color = Color(0xFFFBBF24),
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }

                        // Glowing arc subtitle
                        val arcSubtitle = remember(item) {
                            val season = item.season?.takeIf { it.isNotBlank() } ?: item.status?.takeIf { it.isNotBlank() } ?: "SIMULCAST"
                            val yearStr = item.year?.takeIf { it > 0 }?.let { " • $it" } ?: ""
                            "$season$yearStr".uppercase()
                        }
                        Text(
                            text = arcSubtitle,
                            color = Color(0xFFF59E0B),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp,
                        )
                        Spacer(Modifier.height(2.dp))

                        Text(
                            text = item.resolveDisplayTitle(),
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.5).sp,
                            lineHeight = 30.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )

                        // ── Match & Metadata row ──────────────────────────
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp, bottom = 6.dp),
                        ) {
                            if (scoreDouble != null) {
                                val matchPct = (scoreDouble * 10).toInt().coerceIn(70, 99)
                                Text(
                                    "$matchPct% Match",
                                    color = Color(0xFF46D369),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text("•", color = Color.White.copy(alpha = 0.35f), fontSize = 11.sp)
                            }
                            val year = item.year?.takeIf { it > 0 }?.toString()
                            if (!year.isNullOrBlank()) {
                                Text(
                                    year,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text("•", color = Color.White.copy(alpha = 0.35f), fontSize = 11.sp)
                            }
                            val epCount = item.epCount?.takeIf { it > 0 } ?: item.subbed.takeIf { it > 0 }
                            if (epCount != null && epCount > 0) {
                                Text(
                                    "$epCount Episodes",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text("•", color = Color.White.copy(alpha = 0.35f), fontSize = 11.sp)
                            }
                            val genres = item.genres.take(2).joinToString(" • ")
                            if (genres.isNotBlank()) {
                                Text(
                                    genres,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Button(
                                onClick = { onWatchClick(item, preferredWatchLang, 1) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color.Black,
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                            ) {
                                Icon(
                                    Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "Watch Now",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.5.sp,
                                )
                            }
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                                    .clickable { onAnimeClick(item) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Outlined.Info,
                                    contentDescription = "Info",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                                    .clickable { onWatchlistClick(item) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Watchlist",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Fixed page indicator — stays anchored while slides swipe
            if (items.size > 1) {
                val activeReal = realIndex(pagerState.currentPage)
                Row(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (i in items.indices) {
                        val isActive = activeReal == i
                        val dotWidth by animateDpAsState(
                            if (isActive) 16.dp else 5.dp,
                            tween(200),
                            label = "hero_dot_w",
                        )
                        val dotColor by animateColorAsState(
                            if (isActive) Color.White else Color.White.copy(alpha = 0.28f),
                            tween(200),
                            label = "hero_dot_c",
                        )
                        Box(
                            Modifier
                                .width(dotWidth)
                                .height(3.5.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(dotColor),
                        )
                        if (i < items.size - 1) Spacer(Modifier.width(4.dp))
                    }
                }
            }
        }
        // Soft handoff into feed
        Spacer(Modifier.height(4.dp))
    }
}

// ── Continue Watching Row ──────────────────────────────────────────────────

@Composable
private fun ContinueWatchingRow(
    items: List<ContinueWatchingItem>,
    onWatchClick: (String, String, Int, String?, Double?) -> Unit,
    onRemove: (ContinueWatchingItem) -> Unit,
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val preferredWatchLang = rememberPreferredWatchLang()
    val mobile = !isDesktopPlatform

    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = if (mobile) 16.dp else 20.dp),
        horizontalArrangement = Arrangement.spacedBy(if (mobile) 12.dp else 14.dp),
        modifier = Modifier.draggable(
            orientation = Orientation.Horizontal,
            state = rememberDraggableState { delta ->
                coroutineScope.launch {
                    listState.scrollBy(-delta)
                }
            },
        ),
    ) {
        itemsIndexed(items) { _, item ->
            val inter = remember { MutableInteractionSource() }
            val hovered by inter.collectIsHoveredAsState()
            val animeId = item.effectiveAnimeId.ifBlank { item.animeId }
            val lang = item.language?.takeIf { it.equals("sub", true) || it.equals("dub", true) }
                ?: preferredWatchLang
            val server = item.server
            val episode = item.displayEpisode.coerceAtLeast(1)
            val cardScale by animateFloatAsState(
                if (hovered) 1.025f else 1f,
                spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
                label = "cw_scale",
            )
            val cardW = if (mobile) 184.dp else 220.dp
            val corner = 14.dp
            val progress = if (item.duration > 0) (item.progress / item.duration).toFloat().coerceIn(0f, 1f) else 0f

            Column(
                Modifier
                    .width(cardW)
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = cardScale
                    }
                    .hoverable(inter)
                    .clickable(
                        interactionSource = inter,
                        indication = null,
                        onClick = { onWatchClick(animeId, lang, episode, server, item.progress) },
                    ),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(corner))
                        .background(Color(0xFF12141C))
                        .border(
                            BorderStroke(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        if (hovered) Color(0xFFF59E0B).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.16f),
                                        if (hovered) Color(0xFFF59E0B).copy(alpha = 0.20f) else Color.White.copy(alpha = 0.05f),
                                    )
                                )
                            ),
                            RoundedCornerShape(corner),
                        ),
                ) {
                    AsyncImage(
                        model = item.imageUrl.ifBlank { item.cover },
                        contentDescription = item.resolveDisplayTitle(),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )

                    // Scrim
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Black.copy(alpha = 0.55f),
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.75f),
                                    )
                                )
                            )
                    )

                    // Top badges row
                    Row(
                        Modifier
                            .align(Alignment.TopStart)
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "EP $episode",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xCC10121A))
                                .border(0.5.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                        if (item.duration > 0) {
                            Text(
                                "${formatDuration(item.progress)} / ${formatDuration(item.duration)}",
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xCC10121A))
                                    .border(0.5.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 3.dp),
                            )
                        }
                    }

                    // Centered ambient play icon
                    Box(
                        Modifier
                            .align(Alignment.Center)
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xAA10121A))
                            .border(
                                1.dp,
                                if (hovered) Color(0xFFF59E0B).copy(alpha = 0.75f) else Color.White.copy(alpha = 0.35f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = "Play",
                            tint = if (hovered) Color(0xFFF59E0B) else Color.White,
                            modifier = Modifier.size(20.dp).offset(x = 1.dp),
                        )
                    }

                    if (hovered || mobile) {
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.70f))
                                .border(0.5.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                                .clickable { onRemove(item) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Remove",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(11.dp),
                            )
                        }
                    }

                    // Progress Track
                    Box(
                        Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(3.5.dp)
                            .background(Color.White.copy(alpha = 0.20f))
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(progress)
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFFF59E0B),
                                            Color(0xFFFBBF24),
                                        )
                                    )
                                )
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    item.resolveDisplayTitle(),
                    color = Color.White,
                    fontSize = if (mobile) 13.sp else 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 16.sp,
                )
                val pct = (progress * 100).toInt()
                val remainingSec = (item.duration - item.progress).coerceAtLeast(0.0)
                val remainingText = if (remainingSec > 60) "${(remainingSec / 60).toInt()}m left" else ""
                Text(
                    if (remainingText.isNotBlank()) "$pct% completed · $remainingText" else "$pct% completed · Episode $episode",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

// ── Generic Anime Section ──────────────────────────────────────────────────

@Composable
private fun NetflixTop10Card(
    index: Int,
    item: AnimeItem,
    cardWidth: Dp,
    onItemClick: (AnimeItem) -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val lift by animateDpAsState(
        targetValue = if (hovered) 6.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "netflix_top10_lift"
    )
    val cardScale by animateFloatAsState(
        targetValue = if (hovered) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "netflix_top10_scale"
    )
    val numberOverlap = if (cardWidth > 150.dp) 52.dp else 40.dp
    val totalWidth = cardWidth + numberOverlap
    val posterHeight = cardWidth * (4.4f / 3f)

    Column(
        modifier = Modifier
            .width(totalWidth)
            .offset(y = -lift)
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .hoverable(inter)
            .clickable(
                interactionSource = inter,
                indication = null,
                onClick = { onItemClick(item) }
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(posterHeight)
        ) {
            val rankNumber = (index + 1).toString()
            val numFontSize = if (cardWidth > 150.dp) 116.sp else 94.sp

            // Giant Netflix Number: Black shadow base
            Text(
                text = rankNumber,
                fontSize = numFontSize,
                fontWeight = FontWeight.Black,
                color = Color.Black,
                style = TextStyle(
                    drawStyle = Stroke(
                        width = if (cardWidth > 150.dp) 10f else 8f,
                        join = StrokeJoin.Round
                    )
                ),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-4).dp, y = 14.dp)
            )
            // Giant Netflix Number: High-contrast white/amber outline
            Text(
                text = rankNumber,
                fontSize = numFontSize,
                fontWeight = FontWeight.Black,
                color = if (hovered) Color(0xFFF59E0B) else Color.White.copy(alpha = 0.45f),
                style = TextStyle(
                    drawStyle = Stroke(
                        width = if (cardWidth > 150.dp) 4.5f else 3.5f,
                        join = StrokeJoin.Round
                    )
                ),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-4).dp, y = 14.dp)
            )

            // The Poster Box
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(cardWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF121218))
                    .border(
                        width = if (hovered) 2.dp else 0.5.dp,
                        color = if (hovered) Color(0xFFF59E0B).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp)
                    )
            ) {
                val url = when {
                    item.imageUrl.startsWith("http") -> item.imageUrl
                    item.imageUrl.isNotBlank() -> "https://api.reanime.to/img/poster/${item.imageUrl}"
                    else -> ""
                }
                AsyncImage(
                    model = url,
                    contentDescription = item.resolveDisplayTitle(),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Match score badge
                val rawScore: Double = (item.malScore ?: item.score)?.toDouble() ?: 0.0
                val normalizedScore: Double = if (rawScore > 10.0) rawScore / 10.0 else rawScore
                if (normalizedScore > 0.0) {
                    val matchPct = (normalizedScore * 10).toInt().coerceIn(70, 99)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xCC000000))
                            .border(0.5.dp, Color(0xFF46D369).copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.5.dp)
                    ) {
                        Text(
                            "$matchPct% Match",
                            color = Color(0xFF46D369),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Hover play bubble
                if (hovered) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.35f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .align(Alignment.End)
                .width(cardWidth)
        ) {
            Text(
                text = item.resolveDisplayTitle(),
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 16.5.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            val typeText = item.type ?: "TV"
            val subCount = item.epCount ?: item.subbed
            val subText = if (subCount > 0) "$typeText • $subCount eps" else typeText
            Text(
                text = subText,
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
private fun TopRankedAnimeSection(
    title: String,
    items: List<AnimeItem>,
    onItemClick: (AnimeItem) -> Unit,
    showScore: Boolean = true,
) {
    if (items.isEmpty()) return
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val isXlScreen = maxWidth >= 1280.dp
        val cardWidth = if (isXlScreen) 168.dp else 148.dp
        Column {
            SectionHeader(title = title, onViewMore = null)
            val listState = rememberLazyListState()
            val coroutineScope = rememberCoroutineScope()
            LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        coroutineScope.launch {
                            listState.scrollBy(-delta)
                        }
                    }
                )
            ) {
                itemsIndexed(items.take(10)) { index, item ->
                    NetflixTop10Card(
                        index = index,
                        item = item,
                        cardWidth = cardWidth,
                        onItemClick = onItemClick
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AnimeSection(
    title: String,
    items: List<AnimeItem>,
    onItemClick: (AnimeItem) -> Unit,
    showViewMore: Boolean = true,
    showLatestLangBadge: Boolean = false,
    onViewMoreClick: () -> Unit = {},
    compact: Boolean = false,
    showScore: Boolean = true,
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val isXlScreen = maxWidth >= 1280.dp
        val cardWidth = if (compact) (if (isXlScreen) 112.dp else 104.dp) else (if (isXlScreen) 168.dp else 148.dp)
        Column {
            SectionHeader(title = title, onViewMore = if (showViewMore) onViewMoreClick else null)
            val listState = rememberLazyListState()
            val coroutineScope = rememberCoroutineScope()
            LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        coroutineScope.launch {
                            listState.scrollBy(-delta)
                        }
                    }
                )
            ) {
                itemsIndexed(items) { _, item ->
                    com.r3ap3redit.anisurgex.ui.AnimeCard(
                        item = item,
                        modifier = Modifier.width(cardWidth),
                        showLatestLangBadge = showLatestLangBadge,
                        showScore = showScore,
                        compact = compact,
                        onClick = { onItemClick(item) }
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}


// ── Small helpers ──────────────────────────────────────────────────────────

@Composable
private fun SectionHeader(title: String, onViewMore: (() -> Unit)?) {
    val hPad = if (isDesktopPlatform) 20.dp else 16.dp
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = hPad)
            .padding(top = 18.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                Modifier
                    .width(3.5.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(AppColors.accent)
            )
            Text(
                title,
                color = AppColors.text,
                fontSize = if (isDesktopPlatform) 18.sp else 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
            )
        }
        if (onViewMore != null) {
            Row(
                Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        if (isDesktopPlatform) Color.Transparent
                        else AppColors.surfaceVariant.copy(alpha = 0.55f),
                    )
                    .border(
                        width = 0.5.dp,
                        color = Color.White.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(999.dp)
                    )
                    .clickable { onViewMore() }
                    .padding(horizontal = if (isDesktopPlatform) 10.dp else 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    "See All",
                    color = AppColors.textMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = AppColors.textMuted,
                    modifier = Modifier.size(13.dp),
                )
            }
        }
    }
}


@Composable
private fun SpotlightTag(index: Int) {
    Row(
        Modifier
            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(30.dp))
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(8.dp)
                .background(Color(0xFFBF80FF), CircleShape)
        )
        Spacer(Modifier.width(8.dp))
        Text("#${index + 1} Featured", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun MetaTag(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        Modifier
            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(5.dp))
        Text(text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun MalScoreBadge(score: Double) {
    Box(
        Modifier
            .background(Color(0xFF00C853), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text("MAL $score", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun HomeQuickActionsBar(
    onRandomClick: () -> Unit,
    onLatestClick: () -> Unit,
    onNewOnClick: () -> Unit,
    onCustomizeClick: () -> Unit,
) {
    val mobile = !isDesktopPlatform
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = if (mobile) 16.dp else 20.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF10121A).copy(alpha = 0.55f))
            .border(0.5.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(14.dp))
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QuickActionChip(
                icon = Icons.Default.AutoAwesome,
                label = "Random",
                accentColor = Color(0xFFF59E0B),
                modifier = Modifier.weight(1f),
                onClick = onRandomClick,
            )
            QuickActionChip(
                icon = Icons.Default.PlayArrow,
                label = "Latest",
                accentColor = Color(0xFFF59E0B),
                modifier = Modifier.weight(1f),
                onClick = onLatestClick,
            )
            QuickActionChip(
                icon = Icons.Default.Star,
                label = "New",
                accentColor = Color(0xFFF59E0B),
                modifier = Modifier.weight(1f),
                onClick = onNewOnClick,
            )
            QuickActionChip(
                icon = Icons.Default.Layers,
                label = "Customize",
                accentColor = Color(0xFFF59E0B),
                modifier = Modifier.weight(1f),
                onClick = onCustomizeClick,
            )
        }
    }
}

@Composable
private fun QuickActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        if (hovered) 1.03f else 1f,
        spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "chip_scale",
    )

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .hoverable(inter)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (hovered) Color.White.copy(alpha = 0.12f)
                else Color.Transparent
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(15.dp),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            label,
            color = AppColors.text,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CarouselNavBtn(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    Box(
        Modifier
            .size(36.dp)
            .hoverable(inter)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = if (hovered) 0.45f else 0.32f))
            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
            .clickable(onClick = onClick),
        Alignment.Center,
    ) {
        Icon(icon, null, tint = Color.White.copy(alpha = 0.95f), modifier = Modifier.size(16.dp))
    }
}

// ── HTML Stripper ──────────────────────────────────────────────────────────

private fun stripHtmlTags(htmlContent: String): String {
    val br = htmlContent.replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
    val p = br.replace(Regex("</p>", RegexOption.IGNORE_CASE), "\n\n")
    val div = p.replace(Regex("</div>", RegexOption.IGNORE_CASE), "\n")
    return div.replace(Regex("<[^>]*>"), "").trim()
}


/** Profile / CDN paths: BFF media URLs or Project-R relative paths. */
private fun resolveProfileImageUrl(raw: String?): String? =
    com.r3ap3redit.anisurgex.ui.resolveProfileMediaUrl(raw)
        ?: raw?.takeIf { it.isNotBlank() && !it.startsWith("http", ignoreCase = true) }
            ?.let { "https://api.reanime.to${if (it.startsWith("/")) it else "/$it"}" }

/** Settings → Preferences default audio (true = Dub). Used for Watch Now, not continue-watching resume. */
@Composable
private fun rememberPreferredWatchLang(): String {
    val preferDub by AppComponent.settingsStore.defaultLangFlow.collectAsState(initial = false)
    return if (preferDub) "dub" else "sub"
}

// ── Minimalistic Home (homeDesign = "minimalistic", selected via Settings > Appearance) ─────────────────

@Composable
private fun MinimalisticHomeContent(
    state: HomeUiState,
    onAnimeClick: (String) -> Unit,
    onWatchClick: (String, String, Int, String?, Double?) -> Unit,
    onViewContinueWatchingMore: () -> Unit = {},
    onViewLatestEpisodesMore: () -> Unit = {},
    onViewNewOnAppMore: () -> Unit = {},
    onRemoveContinueItem: (ContinueWatchingItem) -> Unit = {},
    showScore: Boolean = true,
    onScrollOffsetChange: (Int) -> Unit = {},
) {
    val strings = LocalAppStrings.current
    val scrollState = rememberScrollState()
    val preferredWatchLang = rememberPreferredWatchLang()

    LaunchedEffect(scrollState) {
        snapshotFlow { scrollState.value }
            .distinctUntilChanged()
            .collect { onScrollOffsetChange(it) }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        // Top hero - immersive modern
        if (state.latestAired.isNotEmpty() || state.trendingWeek.isNotEmpty()) {
            val heroItems = (state.latestAired + state.trendingWeek).distinctBy { it.activeSlug }.take(5)
            if (heroItems.isNotEmpty()) {
                MinimalisticHero(
                    items = heroItems,
                    onAnimeClick = { onAnimeClick(it.activeSlug) },
                    onWatchClick = { item ->
                        onWatchClick(item.activeSlug, preferredWatchLang, 1, null, null)
                    }
                )
            }
        } else {
            // Fallback header height
            Spacer(Modifier.height(280.dp))
        }

        // Greeting
        val rawName = state.userProfile?.username?.takeIf { it.isNotBlank() }
            ?: state.userProfile?.displayName?.takeIf { it.isNotBlank() }
            ?: state.userProfile?.name?.takeIf { it.isNotBlank() }
        if (rawName != null) {
            val first = rawName.split(" ", limit = 2).firstOrNull()?.takeIf { it.isNotBlank() } ?: rawName
            Text(
                "Welcome back, $first",
                color = AppColors.text.copy(alpha = 0.85f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
            )
        } else {
            Spacer(Modifier.height(12.dp))
        }

        // Continue Watching
        if (state.continueWatching.isNotEmpty()) {
            MinimalisticSectionHeader(title = strings.continueWatchingTitle ?: "Continue Watching", onMore = onViewContinueWatchingMore)
            MinimalisticContinueRow(
                items = state.continueWatching,
                onWatchClick = onWatchClick,
                onRemove = onRemoveContinueItem,
            )
            Spacer(Modifier.height(20.dp))
        }

        // Trending
        if (state.trendingWeek.isNotEmpty()) {
            TopRankedAnimeSection(
                title = strings.trendingWeekTitle ?: "Trending this week",
                items = state.trendingWeek,
                onItemClick = { onAnimeClick(it.activeSlug) },
                showScore = showScore,
            )
        }

        // Latest Episodes
        if (state.latestAired.isNotEmpty()) {
            AnimeSection(
                title = strings.latestEpisodesTitle ?: "Latest episodes",
                items = state.latestAired,
                onItemClick = { onAnimeClick(it.activeSlug) },
                showScore = showScore,
                showLatestLangBadge = true,
                onViewMoreClick = onViewLatestEpisodesMore,
            )
        }

        // New on App
        if (state.newOnSite.isNotEmpty()) {
            AnimeSection(
                title = strings.newOnAppTitle ?: "New on Anisurge",
                items = state.newOnSite,
                onItemClick = { onAnimeClick(it.activeSlug) },
                showScore = showScore,
                onViewMoreClick = onViewNewOnAppMore,
            )
        }

        // Recommended or New Seasons if present
        if (state.recommended.isNotEmpty()) {
            AnimeSection(
                title = strings.recommendedTitle ?: "Recommended for you",
                items = state.recommended,
                onItemClick = { onAnimeClick(it.activeSlug) },
                showScore = showScore,
                showViewMore = false,
            )
        } else if (state.newSeasons.isNotEmpty()) {
            AnimeSection(
                title = strings.newSeasonsTitle ?: "New seasons",
                items = state.newSeasons,
                onItemClick = { onAnimeClick(it.activeSlug) },
                showScore = showScore,
                showViewMore = false,
            )
        }

        Spacer(Modifier.height(if (isDesktopPlatform) 64.dp else 180.dp))
    }
}

@Composable
private fun MinimalisticHero(
    items: List<AnimeItem>,
    onAnimeClick: (AnimeItem) -> Unit,
    onWatchClick: (AnimeItem) -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { items.size })
    val current = items.getOrNull(pagerState.currentPage) ?: items.first()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(310.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val item = items.getOrNull(page) ?: return@HorizontalPager
            val img = item.bannerUrl ?: item.imageUrl

            Box(Modifier.fillMaxSize()) {
                AsyncImage(
                    model = if (img.startsWith("http")) img else "https://api.reanime.to/img/poster/$img",
                    contentDescription = item.resolveDisplayTitle(),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Sleek modern overlays: strong bottom gradient + subtle side
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                0.45f to Color.Black.copy(alpha = 0.35f),
                                0.68f to Color.Black.copy(alpha = 0.75f),
                                1f to Color.Black.copy(alpha = 0.92f)
                            )
                        )
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0f to Color.Black.copy(alpha = 0.45f),
                                0.35f to Color.Transparent,
                                0.8f to Color.Transparent
                            )
                        )
                )

                // Content
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 20.dp, end = 20.dp, bottom = 22.dp)
                ) {
                    // Title
                    Text(
                        item.resolveDisplayTitle(),
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 30.sp
                    )

                    Spacer(Modifier.height(6.dp))

                    // Meta row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (item.malScore != null && item.malScore > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(Icons.Filled.Star, null, tint = Color(0xFFFFC107), modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    String.format("%.1f", item.malScore),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        val meta = listOfNotNull(
                            item.year?.toString(),
                            item.status?.takeIf { it.isNotBlank() }
                        ).joinToString("  •  ")
                        if (meta.isNotBlank()) {
                            Text(
                                meta,
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // CTAs
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onWatchClick(item) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.accent,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Watch", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }

                        OutlinedButton(
                            onClick = { onAnimeClick(item) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Filled.Info, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Details", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        // Minimal elegant page indicator
        if (items.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 92.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                repeat(items.size) { i ->
                    val active = i == pagerState.currentPage
                    Box(
                        Modifier
                            .size(if (active) 7.dp else 5.dp)
                            .clip(CircleShape)
                            .background(if (active) AppColors.accent else Color.White.copy(alpha = 0.4f))
                    )
                }
            }
        }
    }
}

@Composable
private fun MinimalisticSectionHeader(title: String, onMore: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 10.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                Modifier
                    .width(3.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFFF59E0B))
            )
            Text(
                title,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp,
            )
        }
        if (onMore != null) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                    .clickable { onMore() }
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        "See All",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MinimalisticContinueRow(
    items: List<ContinueWatchingItem>,
    onWatchClick: (String, String, Int, String?, Double?) -> Unit,
    onRemove: (ContinueWatchingItem) -> Unit,
) {
    ContinueWatchingRow(items = items, onWatchClick = onWatchClick, onRemove = onRemove)
}

@Composable
private fun MinimalisticMediaRow(
    items: List<AnimeItem>,
    onItemClick: (AnimeItem) -> Unit,
    showScore: Boolean = true,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        itemsIndexed(items) { _, item ->
            val cardW = 130.dp
            Column(
                Modifier
                    .width(cardW)
                    .clickable { onItemClick(item) }
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.72f)
                        .clip(RoundedCornerShape(11.dp))
                ) {
                    val poster = if (item.imageUrl.startsWith("http")) item.imageUrl else "https://api.reanime.to/img/poster/${item.imageUrl}"
                    AsyncImage(
                        model = poster,
                        contentDescription = item.resolveDisplayTitle(),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Subtle top gradient for badge area
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Black.copy(alpha = 0.45f),
                                    1f to Color.Transparent
                                )
                            )
                    )

                    if (showScore && item.malScore != null && item.malScore > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                String.format("%.1f", item.malScore),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Status indicator
                    if (!item.status.isNullOrBlank()) {
                        val isOn = item.status.contains("Ongoing", ignoreCase = true) || item.status.contains("Airing", ignoreCase = true)
                        if (isOn) {
                            Box(
                                Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(6.dp)
                                    .background(AppColors.accent, RoundedCornerShape(3.dp))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text("ONGOING", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(7.dp))
                Text(
                    item.resolveDisplayTitle(),
                    color = AppColors.text,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 15.sp
                )
            }
        }
    }
    Spacer(Modifier.height(18.dp))
}

@Composable
private fun SmallBadge(text: String, color: Color = Color.White) {
    Box(
        Modifier
            .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// ── Sidebar (desktop Windows / Linux rail) ────────────────────────────────

// ─── macOS-style horizontal floating dock (desktop) ─────────────────────────

@Composable
private fun AnisugBottomDock(
    avatarUrl: String?,
    avatarFrameUrl: String? = null,
    avatarOuterFrameUrl: String? = null,
    selectedTab: AnisugTab,
    isLiveChatSelected: Boolean = false,
    isLoggingOut: Boolean,
    onTabSelect: (AnisugTab, SettingsTab?) -> Unit,
    onLiveChatClick: () -> Unit,
    onAnnouncementsClick: () -> Unit = {},
    onGamesClick: () -> Unit = {},
    onAiChatClick: () -> Unit = {},
    onW2gClick: () -> Unit = {},
    chatUnreadCount: Int = 0,
    announcementUnreadCount: Int = 0,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    fun tabSelected(tab: AnisugTab) = !isLiveChatSelected && selectedTab == tab

    val downloadTasks by DownloadManager.tasks.collectAsState()
    val finishedDownloadCount = remember(downloadTasks) {
        DownloadManager.countFinishedDownloads(downloadTasks)
    }

    data class DockEntry(
        val selected: Boolean,
        val icon: androidx.compose.ui.graphics.vector.ImageVector,
        val label: String,
        val badgeCount: Int = 0,
        val badgeColor: Color = AppColors.accent,
        val onClick: () -> Unit,
    )

    val entries = listOf(
        DockEntry(tabSelected(AnisugTab.Home), Icons.Outlined.Home, "Home") {
            onTabSelect(AnisugTab.Home, null)
        },
        DockEntry(tabSelected(AnisugTab.Search), Icons.Default.Search, "Search") {
            onTabSelect(AnisugTab.Search, null)
        },
        DockEntry(tabSelected(AnisugTab.Bookmarks), Icons.Outlined.Bookmarks, "Watchlist") {
            onTabSelect(AnisugTab.Bookmarks, null)
        },
        DockEntry(tabSelected(AnisugTab.Calendar), Icons.Outlined.CalendarToday, "Schedule") {
            onTabSelect(AnisugTab.Calendar, null)
        },
        DockEntry(
            tabSelected(AnisugTab.Downloads),
            Icons.Outlined.Download,
            "Downloads",
            badgeCount = finishedDownloadCount,
        ) { onTabSelect(AnisugTab.Downloads, null) },
        DockEntry(
            isLiveChatSelected,
            Icons.Default.ChatBubbleOutline,
            "Chat",
            badgeCount = chatUnreadCount,
            badgeColor = Color(0xFFE50914),
        ) { onLiveChatClick() },
        DockEntry(false, Icons.Default.Notifications, "Notifications", badgeCount = announcementUnreadCount, badgeColor = Color(0xFFE50914)) {
            onAnnouncementsClick()
        },
        DockEntry(false, Icons.Default.AutoAwesome, "AI") { onAiChatClick() },
        DockEntry(false, Icons.Filled.Star, "Games") { onGamesClick() },
        DockEntry(tabSelected(AnisugTab.Settings), Icons.Outlined.Settings, "Settings") {
            onTabSelect(AnisugTab.Settings, null)
        },
    )

    var hoveredIndex by remember { mutableStateOf<Int?>(null) }
    var avatarHovered by remember { mutableStateOf(false) }

    val dockShape = CircleShape
    // Floating horizontal Liquid OS frosted glass dock bar with magnification wave
    Box(
        modifier = modifier
            .padding(bottom = 12.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            modifier = Modifier
                .shadow(
                    elevation = 28.dp,
                    shape = dockShape,
                    ambientColor = Color.Black.copy(alpha = 0.75f),
                    spotColor = Color.Black.copy(alpha = 0.60f),
                    clip = false,
                )
                .clip(dockShape)
                .background(Color(0xEB0B0E17))
                .border(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.38f),
                            Color.White.copy(alpha = 0.08f),
                        )
                    ),
                    dockShape
                )
                .padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Profile avatar with hover scale
            val avatarScale by animateFloatAsState(
                targetValue = if (avatarHovered) 1.20f else 1f,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
                label = "avatar_scale"
            )
            val avatarLift by animateFloatAsState(
                targetValue = if (avatarHovered) -4f else 0f,
                animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
                label = "avatar_lift"
            )
            val avatarInter = remember { MutableInteractionSource() }
            val isAvHovered by avatarInter.collectIsHoveredAsState()
            LaunchedEffect(isAvHovered) { avatarHovered = isAvHovered }

            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = avatarScale
                        scaleY = avatarScale
                        translationY = avatarLift
                    }
                    .hoverable(avatarInter)
                    .clickable { onTabSelect(AnisugTab.Settings, SettingsTab.Profile) }
                    .padding(end = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                ProfileAvatar(
                    url = avatarUrl,
                    frameUrl = avatarFrameUrl,
                    outerFrameUrl = avatarOuterFrameUrl,
                    avatarSize = 28.dp,
                    showBundledTestFrame = false,
                    contentDescription = "Profile",
                )
            }

            // Hairline optical glass separator
            Box(
                Modifier
                    .width(1.dp)
                    .height(20.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.35f),
                                Color.White.copy(alpha = 0.08f),
                            )
                        )
                    ),
            )

            Spacer(Modifier.width(2.dp))

            // Dock icons with magnification wave
            entries.forEachIndexed { index, entry ->
                val dist = if (hoveredIndex == null) 999 else kotlin.math.abs(index - hoveredIndex!!)
                val targetScale = when (dist) {
                    0 -> 1.36f
                    1 -> 1.16f
                    2 -> 1.05f
                    else -> 1.0f
                }
                val targetLift = when (dist) {
                    0 -> -7f
                    1 -> -3.5f
                    2 -> -1f
                    else -> 0f
                }

                DockWaveIcon(
                    icon = entry.icon,
                    label = entry.label,
                    isSelected = entry.selected,
                    badgeCount = entry.badgeCount,
                    badgeColor = entry.badgeColor,
                    scale = targetScale,
                    liftY = targetLift,
                    isDirectlyHovered = dist == 0,
                    onHoverChange = { isHovered ->
                        hoveredIndex = if (isHovered) index else if (hoveredIndex == index) null else hoveredIndex
                    },
                    onClick = entry.onClick,
                )
            }

            Spacer(Modifier.width(2.dp))

            // Hairline optical glass separator
            Box(
                Modifier
                    .width(1.dp)
                    .height(20.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.35f),
                                Color.White.copy(alpha = 0.08f),
                            )
                        )
                    ),
            )

            // Logout
            Spacer(Modifier.width(2.dp))
            LogoutButton(isLoggingOut = isLoggingOut, onLogout = onLogout)
        }
    }
}

@Composable
private fun DockWaveIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    badgeCount: Int = 0,
    badgeColor: Color = AppColors.accent,
    scale: Float = 1f,
    liftY: Float = 0f,
    isDirectlyHovered: Boolean = false,
    onHoverChange: (Boolean) -> Unit = {},
    onClick: () -> Unit = {},
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    LaunchedEffect(hovered) { onHoverChange(hovered) }

    val pillShape = CircleShape

    val animScale by animateFloatAsState(
        targetValue = scale,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "dock_wave_scale",
    )
    val animLiftY by animateFloatAsState(
        targetValue = liftY,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "dock_wave_lift",
    )
    val animatedBg by animateColorAsState(
        targetValue = when {
            isSelected -> Color.White
            isDirectlyHovered -> Color.White.copy(alpha = 0.16f)
            else -> Color.Transparent
        },
        animationSpec = tween(durationMillis = 160),
        label = "dock_bg",
    )
    val animatedIconTint by animateColorAsState(
        targetValue = when {
            isSelected -> Color.Black
            isDirectlyHovered -> Color.White
            else -> Color.White.copy(alpha = 0.60f)
        },
        animationSpec = tween(durationMillis = 160),
        label = "dock_tint",
    )

    Box(
        modifier = Modifier
            .size(38.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Floating Tooltip above hovered icon
        if (isDirectlyHovered) {
            Box(
                modifier = Modifier
                    .offset(y = (-38).dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xF0121520))
                    .border(0.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    color = Color.White,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }

        Box(
            modifier = Modifier
                .size(38.dp)
                .graphicsLayer {
                    scaleX = animScale
                    scaleY = animScale
                    translationY = animLiftY
                }
                .hoverable(inter)
                .clip(pillShape)
                .background(animatedBg)
                .border(
                    width = 0.5.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            if (isSelected) Color.White else if (isDirectlyHovered) Color.White.copy(alpha = 0.35f) else Color.Transparent,
                            if (isSelected) Color.White.copy(alpha = 0.8f) else if (isDirectlyHovered) Color.White.copy(alpha = 0.10f) else Color.Transparent,
                        )
                    ),
                    shape = pillShape
                )
                .clickable(interactionSource = inter, indication = null, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = animatedIconTint,
                modifier = Modifier.size(18.5.dp),
            )

            // Badge
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(badgeColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (badgeCount > 9) "9+" else badgeCount.toString(),
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun AnisugSidebar(
    avatarUrl: String?,
    avatarFrameUrl: String? = null,
    avatarOuterFrameUrl: String? = null,
    selectedTab: AnisugTab,
    isLiveChatSelected: Boolean = false,
    isLoggingOut: Boolean,
    onTabSelect: (AnisugTab, SettingsTab?) -> Unit,
    onLiveChatClick: () -> Unit,
    onAnnouncementsClick: () -> Unit = {},
    onGamesClick: () -> Unit = {},
    onAiChatClick: () -> Unit = {},
    onW2gClick: () -> Unit = {},
    chatUnreadCount: Int = 0,
    announcementUnreadCount: Int = 0,
    hazeState: HazeState? = null,
    onLogout: () -> Unit,
) {
    val strings = LocalAppStrings.current
    // When Community Chat overlays the main pane, highlight chat — not the last AnisugTab.
    fun tabSelected(tab: AnisugTab) = !isLiveChatSelected && selectedTab == tab

    val downloadTasks by DownloadManager.tasks.collectAsState()
    val finishedDownloadCount = remember(downloadTasks) {
        DownloadManager.countFinishedDownloads(downloadTasks)
    }

    data class SidebarEntry(
        val selected: Boolean,
        val icon: androidx.compose.ui.graphics.vector.ImageVector,
        val label: String,
        val selectedTint: Color = Color.White,
        val badgeCount: Int = 0,
        val badgeColor: Color = AppColors.accent,
        val isDividerBefore: Boolean = false,
        val onClick: () -> Unit,
    )

    val primaryEntries = listOf(
        SidebarEntry(tabSelected(AnisugTab.Home), Icons.Outlined.Home, "Home", isDividerBefore = true) {
            onTabSelect(AnisugTab.Home, null)
        },
        SidebarEntry(tabSelected(AnisugTab.Search), Icons.Default.Search, "Search") {
            onTabSelect(AnisugTab.Search, null)
        },
        SidebarEntry(tabSelected(AnisugTab.Bookmarks), Icons.Outlined.Bookmarks, "Watchlist") {
            onTabSelect(AnisugTab.Bookmarks, null)
        },
        SidebarEntry(tabSelected(AnisugTab.Calendar), Icons.Outlined.CalendarToday, "Schedule") {
            onTabSelect(AnisugTab.Calendar, null)
        },
        SidebarEntry(
            tabSelected(AnisugTab.Downloads),
            Icons.Outlined.Download,
            "Downloads",
            badgeCount = finishedDownloadCount,
            badgeColor = Color(0xFF8B5CF6),
        ) { onTabSelect(AnisugTab.Downloads, null) },
    )
    val socialEntries = listOf(
        SidebarEntry(
            isLiveChatSelected,
            Icons.Default.ChatBubbleOutline,
            "Chat",
            badgeCount = chatUnreadCount,
            badgeColor = Color(0xFFEF4444),
            isDividerBefore = true,
        ) { onLiveChatClick() },
        SidebarEntry(
            false,
            Icons.Default.Notifications,
            "News",
            badgeCount = announcementUnreadCount,
            badgeColor = Color(0xFFF59E0B),
        ) { onAnnouncementsClick() },
        SidebarEntry(false, Icons.Outlined.Group, "W2G") { onW2gClick() },
    )
    val moreEntries = listOf(
        SidebarEntry(false, Icons.Default.AutoAwesome, "Surge AI", isDividerBefore = true) { onAiChatClick() },
        SidebarEntry(false, Icons.Filled.Star, "Games") { onGamesClick() },
        SidebarEntry(tabSelected(AnisugTab.Settings), Icons.Outlined.Settings, "Settings", isDividerBefore = true) {
            onTabSelect(AnisugTab.Settings, null)
        },
    )
    val allEntries = primaryEntries + socialEntries + moreEntries
    val uriHandler = LocalUriHandler.current

    // Minimalist Apple TV & macOS Floating Liquid Glass Dock
    val dockItems = buildList {
        add(
            FloatingDockItem(
                key = "profile",
                label = strings.profile,
                onClick = { onTabSelect(AnisugTab.Settings, SettingsTab.Profile) },
            ) { iconSize ->
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x28FFFFFF),
                                    Color(0x10FFFFFF),
                                )
                            )
                        )
                        .border(
                            0.75.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x55FFFFFF),
                                    Color(0x15FFFFFF),
                                )
                            ),
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    ProfileAvatar(
                        url = avatarUrl,
                        frameUrl = avatarFrameUrl,
                        outerFrameUrl = avatarOuterFrameUrl,
                        avatarSize = 26.dp,
                        showBundledTestFrame = false,
                        contentDescription = strings.userAvatar,
                    )
                }
            }
        )
        allEntries.forEach { entry ->
            add(
                FloatingDockItem(
                    key = entry.label,
                    label = entry.label,
                    onClick = entry.onClick,
                    selected = entry.selected,
                    badgeCount = entry.badgeCount,
                    badgeColor = entry.badgeColor,
                    isDividerBefore = entry.isDividerBefore,
                ) { iconSize ->
                    Icon(
                        entry.icon,
                        contentDescription = entry.label,
                        tint = if (entry.selected) Color.White else Color.White.copy(alpha = 0.65f),
                        modifier = Modifier.size(iconSize),
                    )
                }
            )
        }
        add(
            FloatingDockItem(
                key = "donate",
                label = "Donate",
                onClick = { uriHandler.openUri("https://anisurge.lol/donate") },
                isDividerBefore = true,
            ) { iconSize ->
                Icon(
                    Icons.Default.Favorite,
                    contentDescription = "Donate",
                    tint = Color.White.copy(alpha = 0.65f),
                    modifier = Modifier.size(iconSize),
                )
            }
        )
        add(
            FloatingDockItem(
                key = "logout",
                label = strings.logout,
                onClick = { if (!isLoggingOut) onLogout() },
            ) { iconSize ->
                if (isLoggingOut) {
                    CircularProgressIndicator(
                        color = Color.White.copy(alpha = 0.85f),
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(iconSize),
                    )
                } else {
                    Icon(
                        Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = strings.logout,
                        tint = Color.White.copy(alpha = 0.65f),
                        modifier = Modifier.size(iconSize),
                    )
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        FloatingDock(
            items = dockItems,
            hazeState = hazeState,
        )
    }
}

@Composable
private fun LogoutButton(isLoggingOut: Boolean, onLogout: () -> Unit) {
    val strings = LocalAppStrings.current
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()

    val bgColor by animateColorAsState(
        if (hovered && !isLoggingOut) Color(0xFFE50914).copy(alpha = 0.14f) else Color.Transparent,
        tween(160),
        label = "logout_bg",
    )
    val iconAlpha by animateFloatAsState(if (isLoggingOut) 0f else 1f, tween(160), label = "logout_icon")
    val spinnerAlpha by animateFloatAsState(if (isLoggingOut) 1f else 0f, tween(160), label = "logout_spin")

    Box(
        Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .hoverable(inter)
            .clickable(enabled = !isLoggingOut, onClick = onLogout),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.AutoMirrored.Filled.ExitToApp,
            contentDescription = strings.logout,
            tint = Color(0xFFE50914).copy(alpha = iconAlpha),
            modifier = Modifier.size(18.dp),
        )
        if (spinnerAlpha > 0f) {
            CircularProgressIndicator(
                color = AppColors.text.copy(alpha = spinnerAlpha),
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun DownloadCountBadge(
    count: Int,
    modifier: Modifier = Modifier,
    badgeColor: Color = Color(0xFFBF80FF),
) {
    if (count <= 0) return
    val label = if (count > 9) "9+" else count.toString()
    val wide = count > 9
    Box(
        modifier = modifier
            .height(14.dp)
            .defaultMinSize(minWidth = if (wide) 16.dp else 14.dp)
            .clip(CircleShape)
            .background(badgeColor)
            .border(1.5.dp, Color(0xFF0D0D12), CircleShape)
            .padding(horizontal = if (wide) 4.dp else 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 9.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun HeaderIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    isActive: Boolean = false,
    badgeCount: Int = 0,
    badgeColor: Color = Color(0xFFA855F7),
    modifier: Modifier = Modifier,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    
    val bgAlpha by animateFloatAsState(
        targetValue = when {
            isActive -> 0.24f
            hovered -> 0.16f
            else -> 0.10f
        },
        animationSpec = tween(180),
        label = "header_btn_bg"
    )
    val borderTopAlpha by animateFloatAsState(
        targetValue = if (isActive || hovered) 0.45f else 0.22f,
        animationSpec = tween(180),
        label = "header_btn_border_top"
    )
    val borderBottomAlpha by animateFloatAsState(
        targetValue = if (isActive || hovered) 0.15f else 0.06f,
        animationSpec = tween(180),
        label = "header_btn_border_bottom"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isActive) AppColors.accent else Color.White,
        animationSpec = tween(180),
        label = "header_btn_icon"
    )

    Box(
        modifier = modifier.size(36.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(Color.White.copy(alpha = bgAlpha))
                .border(
                    BorderStroke(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = borderTopAlpha),
                                Color.White.copy(alpha = borderBottomAlpha)
                            )
                        )
                    ),
                    shape = CircleShape
                )
                .hoverable(inter)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(18.dp),
            )
        }
        DownloadCountBadge(
            count = badgeCount,
            badgeColor = badgeColor,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 3.dp, y = (-2).dp)
        )
    }
}

@Composable
private fun MobileTopBar(
    avatarUrl: String?,
    avatarFrameUrl: String? = null,
    avatarOuterFrameUrl: String? = null,
    onDownloadClick: () -> Unit,
    onProfileClick: () -> Unit,
    onLiveChatClick: () -> Unit,
    onAnnouncementsClick: () -> Unit = {},
    onGamesClick: () -> Unit = {},
    onAiChatClick: () -> Unit = {},
    onW2gClick: () -> Unit = {},
    chatUnreadCount: Int = 0,
    announcementUnreadCount: Int = 0,
    notificationItems: List<NotificationPreview> = emptyList(),
    useQuickActionMenu: Boolean = true,
    hazeState: HazeState,
    /** 0 = fully clear over hero (no black strip); 1 = black→transparent readability scrim. */
    scrimProgress: Float = 1f,
    onExit: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var quickMenuExpanded by remember { mutableStateOf(false) }
    var notificationsExpanded by remember { mutableStateOf(false) }
    val notificationPreview = notificationItems.take(12)
    val notificationCategories = listOf("Community", "Anime", "Team")
    var selectedNotificationCategory by rememberSaveable { mutableStateOf("Community") }
    val downloadTasks by DownloadManager.tasks.collectAsState()
    val finishedDownloadCount = remember(downloadTasks) {
        DownloadManager.countFinishedDownloads(downloadTasks)
    }
    val p = scrimProgress.coerceIn(0f, 1f)
    val scrimBrush = Brush.verticalGradient(
        colors = listOf(
            Color.Black.copy(alpha = 0.85f * p),
            Color.Black.copy(alpha = 0.50f * p),
            Color.Black.copy(alpha = 0.15f * p),
            Color.Transparent,
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(scrimBrush)
            .then(
                if (p > 0.08f) {
                    Modifier.hazeEffect(
                        state = hazeState,
                        style = HazeStyle(
                            tints = listOf(HazeTint(Color.Black.copy(alpha = 0.35f * p))),
                            blurRadius = 40.dp,
                            noiseFactor = 0.02f,
                        )
                    )
                } else {
                    Modifier
                }
            )
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Brand Logo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                androidx.compose.foundation.Image(
                    painter = painterResource(Res.drawable.logo_txt),
                    contentDescription = "Mizuki",
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                    modifier = Modifier.height(24.dp),
                )
            }

            // Right side: interactive glass pills cluster
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // Notifications button — kept directly before chat so the inbox is easy to reach.
                Box(contentAlignment = Alignment.TopEnd) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (notificationsExpanded) AppColors.accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f))
                            .border(0.5.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                            .clickable { notificationsExpanded = !notificationsExpanded },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = if (notificationsExpanded) AppColors.accent else Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    if (announcementUnreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp, end = 2.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFF3B30))
                                .border(1.5.dp, Color.Black.copy(alpha = 0.4f), CircleShape),
                        )
                    }
                }

                DropdownMenu(
                    expanded = notificationsExpanded,
                    onDismissRequest = { notificationsExpanded = false },
                    offset = DpOffset(x = (-244).dp, y = 6.dp),
                    modifier = Modifier
                        .width(280.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.045f), RoundedCornerShape(14.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
                        .hazeEffect(
                            state = hazeState,
                            style = HazeStyle(tints = emptyList(), blurRadius = 28.dp, noiseFactor = 0.01f),
                        ),
                ) {
                    Column(modifier = Modifier.padding(8.dp).heightIn(max = 360.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Notifications", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            TextButton(onClick = { notificationsExpanded = false; onAnnouncementsClick() }) { Text("View all", color = AppColors.accent) }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            notificationCategories.forEach { category ->
                                val selected = selectedNotificationCategory == category
                                Text(category, color = if (selected) Color.Black else Color.White.copy(alpha = 0.62f), fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(if (selected) AppColors.accent else Color.White.copy(alpha = 0.06f)).clickable { selectedNotificationCategory = category }.padding(horizontal = 8.dp, vertical = 5.dp))
                            }
                        }
                        val selectedItems = notificationPreview.filter { it.category == selectedNotificationCategory }.take(4)
                        Column(Modifier.heightIn(max = 325.dp).verticalScroll(rememberScrollState()).padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            if (selectedItems.isEmpty()) {
                                Text("Nothing new", color = Color.White.copy(alpha = 0.42f), fontSize = 10.sp)
                            } else selectedItems.forEach { item ->
                                Row(Modifier.fillMaxWidth().alpha(if (item.isRead) 0.52f else 1f).clickable { notificationsExpanded = false; item.onClick() }, verticalAlignment = Alignment.Top) {
                                    item.imageUrl?.takeIf { it.isNotBlank() }?.let { imageUrl -> AsyncImage(model = imageUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.padding(end = 7.dp).size(width = 32.dp, height = 42.dp).clip(RoundedCornerShape(5.dp))) }
                                    Column(Modifier.weight(1f)) {
                                        Text(item.title.ifBlank { "Notification" }, color = Color.White, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        Text(item.body, color = Color.White.copy(alpha = 0.58f), fontSize = 9.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                            }
                        }
                    }

                // Live Chat button
                Box(contentAlignment = Alignment.TopEnd) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(0.5.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                            .clickable(onClick = onLiveChatClick),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.ChatBubbleOutline,
                            contentDescription = "Community chat",
                            tint = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    if (chatUnreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp, end = 2.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFF3B30))
                                .border(1.5.dp, Color.Black.copy(alpha = 0.4f), CircleShape),
                        )
                    }
                }

                // Quick Actions trigger
                if (useQuickActionMenu) {
                    Box(modifier = Modifier.zIndex(2f)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(0.5.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                                .clickable { quickMenuExpanded = !quickMenuExpanded },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                if (quickMenuExpanded) Icons.Default.Close else Icons.Default.Menu,
                                contentDescription = if (quickMenuExpanded) "Close" else "Quick menu",
                                tint = if (quickMenuExpanded) AppColors.accent else Color.White.copy(alpha = 0.90f),
                                modifier = Modifier.size(18.dp),
                            )
                        }

                        DropdownMenu(
                            expanded = quickMenuExpanded,
                            onDismissRequest = { quickMenuExpanded = false },
                            offset = DpOffset(x = (-170).dp, y = 10.dp),
                            modifier = Modifier
                                .width(220.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xF21C1C28))
                                .border(
                                    BorderStroke(
                                        0.5.dp,
                                        Color.White.copy(alpha = 0.12f),
                                    ),
                                    RoundedCornerShape(16.dp),
                                )
                                .hazeEffect(
                                    state = hazeState,
                                    style = HazeStyle(
                                        tints = listOf(HazeTint(Color.White.copy(alpha = 0.06f))),
                                        blurRadius = 48.dp,
                                        noiseFactor = 0.02f,
                                    )
                                ),
                        ) {
                            Column(
                                modifier = Modifier.padding(0.dp),
                            ) {
                                QuickMenuRow(
                                    text = "Surge AI",
                                    icon = Icons.Default.AutoAwesome,
                                    iconColor = Color(0xFFBF5AF2),
                                    showDivider = true,
                                    onClick = {
                                        quickMenuExpanded = false
                                        onAiChatClick()
                                    },
                                )
                                QuickMenuRow(
                                    text = "Surge2Gether",
                                    icon = Icons.Outlined.Group,
                                    iconColor = Color(0xFF0A84FF),
                                    showDivider = true,
                                    onClick = {
                                        quickMenuExpanded = false
                                        onW2gClick()
                                    },
                                )
                                QuickMenuRow(
                                    text = "Games",
                                    icon = Icons.Filled.Star,
                                    iconColor = Color(0xFFFF9F0A),
                                    showDivider = true,
                                    onClick = {
                                        quickMenuExpanded = false
                                        onGamesClick()
                                    },
                                )
                                QuickMenuRow(
                                    text = "Downloads",
                                    icon = Icons.Outlined.Download,
                                    iconColor = Color(0xFF30D158),
                                    badgeCount = finishedDownloadCount,
                                    badgeColor = Color(0xFFA855F7),
                                    showDivider = true,
                                    onClick = {
                                        quickMenuExpanded = false
                                        onDownloadClick()
                                    },
                                )
                                QuickMenuRow(
                                    text = "Announcements",
                                    icon = Icons.Default.Notifications,
                                    iconColor = Color(0xFFFF453A),
                                    badgeCount = announcementUnreadCount,
                                    badgeColor = Color(0xFFFF3B30),
                                    showDivider = false,
                                    onClick = {
                                        quickMenuExpanded = false
                                        onAnnouncementsClick()
                                    },
                                )
                            }
                        }
                    }
                } else {
                    // No quick menu: show bare chat icon + download
                    Box(contentAlignment = Alignment.TopEnd) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onDownloadClick),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Outlined.Download,
                                contentDescription = "Downloads",
                                tint = Color.White.copy(alpha = 0.90f),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        if (finishedDownloadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp, end = 6.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFA855F7))
                                    .border(1.5.dp, Color.Black.copy(alpha = 0.3f), CircleShape),
                            )
                        }
                    }
                }

                Spacer(Modifier.width(4.dp))

                // Profile avatar — clean circle, minimal border
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .border(
                            1.dp,
                            Color.White.copy(alpha = 0.25f),
                            CircleShape,
                        )
                        .clickable(onClick = onProfileClick),
                    contentAlignment = Alignment.Center,
                ) {
                    ProfileAvatar(
                        url = avatarUrl,
                        frameUrl = avatarFrameUrl,
                        outerFrameUrl = avatarOuterFrameUrl,
                        avatarSize = 34.dp,
                        showBundledTestFrame = false,
                        contentDescription = "Profile",
                    )
                }
            }
        }
    }
}

/** iOS UIMenu-style row: label left, icon right, hairline separator, 44dp height */
@Composable
private fun QuickMenuRow(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    showDivider: Boolean,
    badgeCount: Int = 0,
    badgeColor: Color = Color(0xFFA855F7),
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(
                    if (hovered) Color.White.copy(alpha = 0.08f)
                    else Color.Transparent
                )
                .hoverable(inter)
                .clickable(interactionSource = inter, indication = null, onClick = onClick)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = (-0.4).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (badgeCount > 0) {
                        DownloadCountBadge(
                            count = badgeCount,
                            badgeColor = badgeColor,
                        )
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
        if (showDivider) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp)
                    .height(0.5.dp)
                    .background(Color.White.copy(alpha = 0.10f))
            )
        }
    }
}

// Keep old QuickMenuItem for compatibility
@Composable
private fun QuickMenuItem(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBg: Brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.08f))),
    badgeCount: Int = 0,
    badgeColor: Color = Color(0xFFA855F7),
    isGradientIcon: Boolean = false,
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bgAlpha by animateFloatAsState(if (hovered) 0.10f else 0f, tween(160), label = "quick_item_bg")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = bgAlpha))
            .hoverable(inter)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg)
                    .border(0.5.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = text,
                color = Color.White.copy(alpha = 0.95f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (badgeCount > 0) {
            DownloadCountBadge(
                count = badgeCount,
                badgeColor = badgeColor,
            )
        }
    }
}

@Composable
private fun AnisugBottomBar(
    selectedTab: AnisugTab,
    onTabSelect: (AnisugTab) -> Unit,
    hazeState: HazeState,
    liquidGlass: Boolean,
    modifier: Modifier = Modifier
) {
    if (liquidGlass && !isDesktopPlatform && !isAndroidTvPlatform) {
        LiquidGlassBottomBar(
            selectedTab = selectedTab,
            onTabSelect = onTabSelect,
            hazeState = hazeState,
            modifier = modifier
        )
        return
    }

    val barTabs = remember {
        listOf(
            AnisugTab.Home,
            AnisugTab.Calendar,
            AnisugTab.Search,
            AnisugTab.Bookmarks,
            AnisugTab.Settings,
        )
    }
    val selectedIndex = barTabs.indexOf(selectedTab).coerceAtLeast(0)
    val focusRequesters = remember { List(barTabs.size) { FocusRequester() } }
    val navShape = CircleShape

    Box(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(Unit) { /* Consume clicks to prevent pass-through */ }
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .height(56.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = navShape,
                    ambientColor = Color.Black.copy(alpha = 0.50f),
                    spotColor = Color.Black.copy(alpha = 0.40f),
                    clip = false,
                )
                .clip(navShape)
                .hazeEffect(
                    state = hazeState,
                    style = HazeStyle(
                        tints = listOf(
                            HazeTint(Color(0xFF3A3A3C).copy(alpha = 0.45f)),
                            HazeTint(Color.White.copy(alpha = 0.12f)),
                        ),
                        blurRadius = 40.dp,
                        noiseFactor = 0.02f,
                    )
                )
                .background(Color(0xFF2C2C2E).copy(alpha = 0.55f))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.35f),
                            Color.White.copy(alpha = 0.10f),
                        )
                    ),
                    shape = navShape,
                )
                .focusGroup()
                .padding(horizontal = 5.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                barTabs.forEachIndexed { index, tab ->
                    BottomBarIcon(
                        tabIndex = index,
                        isSelected = index == selectedIndex,
                        liquidGlass = liquidGlass,
                        modifier = Modifier.navFocusChain(index, focusRequesters, horizontal = true),
                        onClick = { onTabSelect(tab) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NormalAnisugBottomBar(
    selectedTab: AnisugTab,
    onTabSelect: (AnisugTab) -> Unit,
    hazeState: HazeState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AppColors.surface)
            .hazeEffect(
                state = hazeState,
                style = HazeStyle(
                    tints = listOf(HazeTint(Color.Black.copy(alpha = 0.62f))),
                    blurRadius = 40.dp,
                    noiseFactor = 0.08f
                )
            )
            .pointerInput(Unit) { /* Consume clicks to prevent pass-through */ }
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Gradient top divider — fades in from edges
        Box(
            Modifier.fillMaxWidth().height(1.dp).background(
                Brush.horizontalGradient(
                    0f to Color.Transparent,
                    0.15f to Color.White.copy(alpha = 0.08f),
                    0.85f to Color.White.copy(alpha = 0.08f),
                    1f to Color.Transparent
                )
            )
        )
        val barTabs = remember {
            listOf(
                Triple(AnisugTab.Home, Icons.Outlined.Home, "Home"),
                Triple(AnisugTab.Calendar, Icons.Outlined.CalendarToday, "Schedule"),
                Triple(AnisugTab.Search, Icons.Default.Add, "Search"),
                Triple(AnisugTab.Bookmarks, Icons.Outlined.Bookmarks, "Watchlist"),
                Triple(AnisugTab.Settings, Icons.Outlined.Settings, "Settings"),
            )
        }
        val focusRequesters = remember { List(barTabs.size) { FocusRequester() } }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .height(60.dp)
                .focusGroup(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            barTabs.forEachIndexed { index, (tab, icon, label) ->
                BottomNavItem(
                    icon = icon,
                    label = label,
                    isSelected = selectedTab == tab,
                    modifier = Modifier.navFocusChain(index, focusRequesters, horizontal = true),
                    onClick = { onTabSelect(tab) },
                )
            }
        }
    }
}

@Composable
private fun RowScope.BottomNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val tint by animateColorAsState(
        targetValue = if (isSelected) AppColors.accent else AppColors.textMuted,
        animationSpec = tween(220)
    )
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) AppColors.accent.copy(alpha = 0.13f) else Color.Transparent,
        animationSpec = tween(220)
    )

    Column(
        modifier = modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .tvFocusableClick(shape = RoundedCornerShape(14.dp), onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            textAlign = TextAlign.Center,
            letterSpacing = 0.sp
        )
    }
}

@Composable
private fun BottomBarIcon(
    tabIndex: Int,
    isSelected: Boolean,
    liquidGlass: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val animatedBg by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color.White.copy(alpha = 0.18f),
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "dockBg"
    )

    val animatedTint by animateColorAsState(
        targetValue = if (isSelected) Color.Black else Color.White.copy(alpha = 0.92f),
        animationSpec = tween(durationMillis = 180),
        label = "dockTint"
    )

    val animatedScale by animateFloatAsState(
        targetValue = if (isSelected) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "dockScale"
    )

    Box(
        modifier = modifier
            .size(46.dp)
            .graphicsLayer {
                scaleX = animatedScale
                scaleY = animatedScale
            }
            .clip(CircleShape)
            .background(animatedBg)
            .tvFocusableClick(shape = CircleShape, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        when (tabIndex) {
            0 -> DockHomeIcon(tint = animatedTint, modifier = Modifier.size(24.dp))
            1 -> DockCalendarIcon(tint = animatedTint, modifier = Modifier.size(24.dp))
            2 -> DockSearchIcon(tint = animatedTint, modifier = Modifier.size(24.dp))
            3 -> DockBookmarkIcon(tint = animatedTint, modifier = Modifier.size(24.dp))
            else -> DockGearIcon(tint = animatedTint, modifier = Modifier.size(24.dp))
        }
    }
}

// ── Custom iOS Line Vector Icons ─────────────────────────────────────────────

@Composable
private fun DockHomeIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.50f, h * 0.18f)
            lineTo(w * 0.82f, h * 0.44f)
            lineTo(w * 0.76f, h * 0.44f)
            lineTo(w * 0.76f, h * 0.80f)
            cubicTo(w * 0.76f, h * 0.82f, w * 0.74f, h * 0.82f, w * 0.70f, h * 0.82f)
            lineTo(w * 0.30f, h * 0.82f)
            cubicTo(w * 0.26f, h * 0.82f, w * 0.24f, h * 0.82f, w * 0.24f, h * 0.80f)
            lineTo(w * 0.24f, h * 0.44f)
            lineTo(w * 0.18f, h * 0.44f)
            close()
        }
        drawPath(path, color = tint, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        val door = Path().apply {
            moveTo(w * 0.42f, h * 0.82f)
            lineTo(w * 0.42f, h * 0.58f)
            lineTo(w * 0.58f, h * 0.58f)
            lineTo(w * 0.58f, h * 0.82f)
        }
        drawPath(door, color = tint, style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun DockCalendarIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val rectPath = Path().apply {
            moveTo(w * 0.22f, h * 0.30f)
            lineTo(w * 0.78f, h * 0.30f)
            cubicTo(w * 0.84f, h * 0.30f, w * 0.84f, h * 0.34f, w * 0.84f, h * 0.40f)
            lineTo(w * 0.84f, h * 0.76f)
            cubicTo(w * 0.84f, h * 0.82f, w * 0.78f, h * 0.82f, w * 0.72f, h * 0.82f)
            lineTo(w * 0.28f, h * 0.82f)
            cubicTo(w * 0.22f, h * 0.82f, w * 0.16f, h * 0.82f, w * 0.16f, h * 0.76f)
            lineTo(w * 0.16f, h * 0.40f)
            cubicTo(w * 0.16f, h * 0.34f, w * 0.22f, h * 0.30f, w * 0.22f, h * 0.30f)
            close()
        }
        drawPath(rectPath, color = tint, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(color = tint, start = Offset(w * 0.36f, h * 0.20f), end = Offset(w * 0.36f, h * 0.30f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
        drawLine(color = tint, start = Offset(w * 0.64f, h * 0.20f), end = Offset(w * 0.64f, h * 0.30f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
        drawLine(color = tint, start = Offset(w * 0.16f, h * 0.44f), end = Offset(w * 0.84f, h * 0.44f), strokeWidth = 1.2.dp.toPx())
    }
}

@Composable
private fun DockSearchIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(
            color = tint,
            radius = w * 0.24f,
            center = Offset(w * 0.44f, h * 0.44f),
            style = Stroke(width = 1.8.dp.toPx())
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.60f, h * 0.60f),
            end = Offset(w * 0.78f, h * 0.78f),
            strokeWidth = 2.0.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun DockBookmarkIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val backPath = Path().apply {
            moveTo(w * 0.36f, h * 0.20f)
            lineTo(w * 0.74f, h * 0.20f)
            cubicTo(w * 0.78f, h * 0.20f, w * 0.78f, h * 0.24f, w * 0.78f, h * 0.74f)
        }
        drawPath(backPath, color = tint, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        val frontPath = Path().apply {
            moveTo(w * 0.24f, h * 0.30f)
            lineTo(w * 0.64f, h * 0.30f)
            cubicTo(w * 0.68f, h * 0.30f, w * 0.68f, h * 0.34f, w * 0.68f, h * 0.38f)
            lineTo(w * 0.68f, h * 0.84f)
            lineTo(w * 0.46f, h * 0.70f)
            lineTo(w * 0.24f, h * 0.84f)
            close()
        }
        drawPath(frontPath, color = tint, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
private fun DockGearIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(
            color = tint,
            radius = w * 0.30f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = 1.8.dp.toPx())
        )
        drawCircle(
            color = tint,
            radius = w * 0.12f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = 1.5.dp.toPx())
        )
        for (i in 0 until 6) {
            val angle = (i * 60.0) * (Math.PI / 180.0)
            val dx = Math.cos(angle).toFloat()
            val dy = Math.sin(angle).toFloat()
            drawLine(
                color = tint,
                start = Offset(w * 0.5f + dx * w * 0.30f, h * 0.5f + dy * h * 0.30f),
                end = Offset(w * 0.5f + dx * w * 0.38f, h * 0.5f + dy * h * 0.38f),
                strokeWidth = 2.0.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}


// ── Utility ────────────────────────────────────────────────────────────────

private fun formatDuration(seconds: Double): String {
    val totalSeconds = seconds.toInt()
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return if (mins >= 60) {
        val hrs = mins / 60
        val remainingMins = mins % 60
        "$hrs:${padTwo(remainingMins)}:${padTwo(secs)}"
    } else {
        "${padTwo(mins)}:${padTwo(secs)}"
    }
}


// ── Offline State ─────────────────────────────────────────────────────────

// Removed HomeOfflineState, using shared OfflineState instead


// ── Downloads Tab (home-quality, offline-first) ───────────────────────────

private enum class DownloadsFilter { All, Active, Ready, Failed }

private data class DownloadAnimeGroup(
    val animeId: String,
    val title: String,
    val coverImage: String?,
    val tasks: List<DownloadTask>,
    val priority: Int,
    val latestIndex: Int,
)

private fun downloadTaskPriority(task: DownloadTask): Int = when {
    task.status.startsWith("Downloading") -> 0
    task.status == "Fetching stream..." -> 0
    task.isPaused -> 1
    task.status.startsWith("Failed") -> 2
    isTaskFinishedStatus(task.status) -> 3
    else -> 1
}

private fun isTaskFinishedStatus(status: String): Boolean =
    DownloadManager.isDownloadFinished(status)

private fun isTaskActiveStatus(task: DownloadTask): Boolean =
    !isTaskFinishedStatus(task.status) && !task.status.startsWith("Failed")

private fun taskMatchesFilter(task: DownloadTask, filter: DownloadsFilter): Boolean = when (filter) {
    DownloadsFilter.All -> true
    DownloadsFilter.Active -> isTaskActiveStatus(task)
    DownloadsFilter.Ready -> isTaskFinishedStatus(task.status)
    DownloadsFilter.Failed -> task.status.startsWith("Failed")
}

private val DownloadsReadyGreen = Color(0xFF48E27A)

@Composable
fun DownloadsTab(
    onWatchOffline: (String, Int, String, String) -> Unit = { _, _, _, _ -> },
    onExit: () -> Unit = {},
) {
    val tasks by DownloadManager.tasks.collectAsState()
    var filter by remember { mutableStateOf(DownloadsFilter.All) }
    val listState = rememberLazyListState()
    val mobile = !isDesktopPlatform
    val hPad = if (mobile) 16.dp else 20.dp
    val bottomPad = if (mobile) 132.dp else 48.dp

    val finishedCount = remember(tasks) { tasks.count { isTaskFinishedStatus(it.status) } }
    val activeCount = remember(tasks) { tasks.count { isTaskActiveStatus(it) } }
    val failedCount = remember(tasks) { tasks.count { it.status.startsWith("Failed") } }

    val readyTasks = remember(tasks) {
        tasks.filter { isTaskFinishedStatus(it.status) }
            .sortedByDescending { it.episodeNumber }
    }
    val activeTasks = remember(tasks) {
        tasks.filter { isTaskActiveStatus(it) }
            .sortedWith(compareBy<DownloadTask> { downloadTaskPriority(it) }.thenBy { it.episodeNumber })
    }
    val failedTasks = remember(tasks) {
        tasks.filter { it.status.startsWith("Failed") }
    }

    val filteredTasks = remember(tasks, filter) {
        tasks.filter { taskMatchesFilter(it, filter) }
    }
    val groupedDownloads = remember(filteredTasks) {
        filteredTasks.withIndex()
            .groupBy { it.value.animeId }
            .map { (animeId, indexedTasks) ->
                val groupTasks = indexedTasks
                    .map { it.value }
                    .sortedWith(
                        compareBy<DownloadTask> { downloadTaskPriority(it) }
                            .thenBy { it.episodeNumber },
                    )
                val first = groupTasks.first()
                DownloadAnimeGroup(
                    animeId = animeId,
                    title = first.title,
                    coverImage = groupTasks.firstNotNullOfOrNull { it.coverImage },
                    tasks = groupTasks,
                    priority = groupTasks.minOf { downloadTaskPriority(it) },
                    latestIndex = indexedTasks.maxOf { it.index },
                )
            }
            .sortedWith(
                compareBy<DownloadAnimeGroup> { it.priority }
                    .thenByDescending { it.latestIndex }
                    .thenBy { it.title.lowercase() },
            )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.background),
    ) {
        androidx.compose.foundation.lazy.LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomPad),
        ) {

            // Header — same weight as home page titles
            item(key = "dl-header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad)
                        .padding(top = if (mobile) 8.dp else 4.dp, bottom = 4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            "Downloads",
                            color = AppColors.text,
                            fontSize = if (mobile) 26.sp else 30.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.4).sp,
                        )
                        if (finishedCount > 0) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(DownloadsReadyGreen.copy(alpha = 0.12f))
                                    .border(
                                        1.dp,
                                        DownloadsReadyGreen.copy(alpha = 0.28f),
                                        RoundedCornerShape(999.dp),
                                    )
                                    .padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(DownloadsReadyGreen),
                                )
                                Text(
                                    "Offline",
                                    color = DownloadsReadyGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            if (tasks.isEmpty()) {
                item(key = "dl-empty") {
                    DownloadsEmptyState(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 56.dp, bottom = 40.dp),
                    )
                }
            } else {
                // Only show filters when there's something to split
                if (activeCount > 0 || failedCount > 0 || finishedCount > 3) {
                    item(key = "dl-filters") {
                        DownloadsFilterPills(
                            filter = filter,
                            activeCount = activeCount,
                            readyCount = finishedCount,
                            failedCount = failedCount,
                            onFilterChange = { filter = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = hPad)
                                .padding(top = 12.dp, bottom = 16.dp),
                        )
                    }
                } else {
                    item(key = "dl-filters-spacer") { Spacer(Modifier.height(12.dp)) }
                }

                when (filter) {
                    DownloadsFilter.All, DownloadsFilter.Ready -> {
                        val showReady = filter != DownloadsFilter.Active && readyTasks.isNotEmpty()
                        if (showReady) {
                            val featured = readyTasks.first()
                            val moreReady = readyTasks.drop(1)

                            // Featured hero — fills the page like home continue/hero
                            item(key = "dl-featured") {
                                DownloadsFeaturedCard(
                                    task = featured,
                                    onWatchOffline = onWatchOffline,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = hPad),
                                )
                            }

                            if (moreReady.isNotEmpty()) {
                                item(key = "dl-more-gap") { Spacer(Modifier.height(22.dp)) }
                                item(key = "dl-more-header") {
                                    DownloadsShelfHeader(
                                        title = "More offline",
                                        subtitle = "${moreReady.size}",
                                        modifier = Modifier.padding(horizontal = hPad),
                                    )
                                }
                                item(key = "dl-more-row") {
                                    DownloadsReadyShelf(
                                        tasks = moreReady,
                                        onWatchOffline = onWatchOffline,
                                    )
                                }
                            }
                            item(key = "dl-ready-gap") { Spacer(Modifier.height(24.dp)) }
                        }

                        if (filter == DownloadsFilter.All && activeTasks.isNotEmpty()) {
                            item(key = "dl-active-header") {
                                DownloadsShelfHeader(
                                    title = "In progress",
                                    subtitle = "$activeCount",
                                    modifier = Modifier.padding(horizontal = hPad),
                                )
                            }
                            item(key = "dl-active-list") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = hPad),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    activeTasks.forEach { task -> DownloadActiveCard(task = task) }
                                }
                            }
                            item(key = "dl-active-gap") { Spacer(Modifier.height(24.dp)) }
                        }

                        if (filter == DownloadsFilter.All && failedTasks.isNotEmpty()) {
                            item(key = "dl-failed-header") {
                                DownloadsShelfHeader(
                                    title = "Needs attention",
                                    subtitle = "$failedCount",
                                    modifier = Modifier.padding(horizontal = hPad),
                                )
                            }
                            item(key = "dl-failed-list") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = hPad),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    failedTasks.forEach { task -> DownloadFailedCard(task = task) }
                                }
                            }
                            item(key = "dl-failed-gap") { Spacer(Modifier.height(24.dp)) }
                        }

                        // Library by series only when useful (multi-series / mixed / many eps)
                        val needsLibrary = filter == DownloadsFilter.All && (
                            groupedDownloads.size > 1 ||
                                (activeCount > 0 && finishedCount > 0) ||
                                readyTasks.size > 4
                            )
                        if (needsLibrary) {
                            item(key = "dl-lib-header") {
                                DownloadsShelfHeader(
                                    title = "By series",
                                    subtitle = "${groupedDownloads.size}",
                                    modifier = Modifier.padding(horizontal = hPad),
                                )
                            }
                            item(key = "dl-lib-list") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = hPad),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    groupedDownloads.forEach { group ->
                                        DownloadSeriesCard(
                                            group = group,
                                            onWatchOffline = onWatchOffline,
                                        )
                                    }
                                }
                            }
                        }

                        if (filter == DownloadsFilter.Ready && readyTasks.isEmpty()) {
                            item(key = "dl-ready-empty") {
                                Box(
                                    Modifier.fillMaxWidth().padding(top = 48.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("No offline episodes yet", color = AppColors.textDim, fontSize = 14.sp)
                                }
                            }
                        }
                    }

                    DownloadsFilter.Active -> {
                        if (activeTasks.isEmpty()) {
                            item(key = "dl-active-empty") {
                                Box(
                                    Modifier.fillMaxWidth().padding(top = 48.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("Nothing downloading", color = AppColors.textDim, fontSize = 14.sp)
                                }
                            }
                        } else {
                            item(key = "dl-active-only") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = hPad),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    activeTasks.forEach { task -> DownloadActiveCard(task = task) }
                                }
                            }
                        }
                    }

                    DownloadsFilter.Failed -> {
                        if (failedTasks.isEmpty()) {
                            item(key = "dl-failed-empty") {
                                Box(
                                    Modifier.fillMaxWidth().padding(top = 48.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("No failed downloads", color = AppColors.textDim, fontSize = 14.sp)
                                }
                            }
                        } else {
                            item(key = "dl-failed-only") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = hPad),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    failedTasks.forEach { task -> DownloadFailedCard(task = task) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadsShelfHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            title,
            color = AppColors.text,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.2).sp,
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                subtitle,
                color = AppColors.textDim,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun DownloadsFilterPills(
    filter: DownloadsFilter,
    activeCount: Int,
    readyCount: Int,
    failedCount: Int,
    onFilterChange: (DownloadsFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DownloadsPill(
            label = "All",
            selected = filter == DownloadsFilter.All,
            onClick = { onFilterChange(DownloadsFilter.All) },
        )
        DownloadsPill(
            label = if (activeCount > 0) "Active · $activeCount" else "Active",
            selected = filter == DownloadsFilter.Active,
            onClick = { onFilterChange(DownloadsFilter.Active) },
        )
        DownloadsPill(
            label = if (readyCount > 0) "Ready · $readyCount" else "Ready",
            selected = filter == DownloadsFilter.Ready,
            onClick = { onFilterChange(DownloadsFilter.Ready) },
            accent = DownloadsReadyGreen,
        )
        if (failedCount > 0) {
            DownloadsPill(
                label = "Failed · $failedCount",
                selected = filter == DownloadsFilter.Failed,
                onClick = { onFilterChange(DownloadsFilter.Failed) },
                accent = Color(0xFFFF6B6B),
            )
        }
    }
}

@Composable
private fun DownloadsPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    accent: Color = AppColors.accent,
) {
    val bg by animateColorAsState(
        if (selected) accent.copy(alpha = 0.16f) else AppColors.surfaceVariant,
        tween(160),
        label = "pill-bg",
    )
    val border by animateColorAsState(
        if (selected) accent.copy(alpha = 0.35f) else AppColors.border,
        tween(160),
        label = "pill-bd",
    )
    val fg by animateColorAsState(
        if (selected) if (accent == AppColors.accent) AppColors.text else accent else AppColors.textMuted,
        tween(160),
        label = "pill-fg",
    )
    Text(
        text = label,
        color = fg,
        fontSize = 13.sp,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

@Composable
private fun DownloadsEmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(AppColors.surfaceVariant)
                .border(1.dp, AppColors.border, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Outlined.Download,
                contentDescription = null,
                tint = AppColors.textMuted,
                modifier = Modifier.size(36.dp),
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "Your offline library is empty",
            color = AppColors.text,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Grab episodes from any anime page.\nThey appear here and play without a connection.",
            color = AppColors.textMuted,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp,
        )
    }
}

/**
 * Full-width featured ready episode — homepage hero density so a single offline
 * download doesn't leave a sparse void under the title.
 */
@Composable
private fun DownloadsFeaturedCard(
    task: DownloadTask,
    onWatchOffline: (String, Int, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val mobile = !isDesktopPlatform
    var showConfirm by remember(task.id) { mutableStateOf(false) }
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val corner = if (mobile) 18.dp else 16.dp

    fun play() {
        task.localPath?.let {
            onWatchOffline(task.animeId, task.episodeNumber, it, task.title)
        }
    }

    Column(modifier = modifier) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(if (mobile) 16f / 10f else 21f / 9f)
                .clip(RoundedCornerShape(corner))
                .border(1.dp, Color.White.copy(alpha = if (hovered) 0.16f else 0.08f), RoundedCornerShape(corner))
                .hoverable(inter)
                .clickable(onClick = ::play),
        ) {
            if (task.coverImage != null) {
                AsyncImage(
                    model = task.coverImage,
                    contentDescription = task.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(Modifier.fillMaxSize().background(AppColors.surfaceVariant))
            }
            // Cinematic scrims
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.15f),
                            0.45f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.88f),
                        ),
                    ),
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0f to Color.Black.copy(alpha = 0.45f),
                            0.55f to Color.Transparent,
                        ),
                    ),
            )

            // Top chips
            Row(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    "OFFLINE",
                    color = DownloadsReadyGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
                Text(
                    "EP ${task.episodeNumber}",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }

            // Overflow actions
            Row(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable {
                            task.localPath?.let {
                                com.r3ap3redit.anisurgex.utils.openDirectory(it)
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Folder, "Folder", tint = Color.White, modifier = Modifier.size(16.dp))
                }
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable { showConfirm = true },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Close, "Delete", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }

            // Bottom title + play
            Row(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        task.title,
                        color = Color.White,
                        fontSize = if (mobile) 17.sp else 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = if (mobile) 22.sp else 26.sp,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        buildString {
                            append("Episode ${task.episodeNumber}")
                            if (task.localSizeBytes > 0L) {
                                append("  ·  ")
                                append(com.r3ap3redit.anisurgex.utils.formatFileSize(task.localSizeBytes))
                            }
                            append("  ·  Ready offline")
                        },
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box(
                    Modifier
                        .size(if (mobile) 48.dp else 52.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(onClick = ::play),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.Black,
                        modifier = Modifier.size(28.dp).offset(x = 1.dp),
                    )
                }
            }
        }
    }

    if (showConfirm) {
        ConfirmDialog(
            title = "Delete downloaded files?",
            message = "\"${task.title}\" Episode ${task.episodeNumber} will be deleted from device storage.",
            confirmLabel = "Delete",
            onConfirm = {
                DownloadManager.deleteTaskFiles(task.id)
                showConfirm = false
            },
            onDismiss = { showConfirm = false },
        )
    }
}

/** Horizontal shelf of ready episodes — matches Continue Watching card language. */
@Composable
private fun DownloadsReadyShelf(
    tasks: List<DownloadTask>,
    onWatchOffline: (String, Int, String, String) -> Unit,
) {
    val mobile = !isDesktopPlatform
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = if (mobile) 16.dp else 20.dp),
        horizontalArrangement = Arrangement.spacedBy(if (mobile) 12.dp else 14.dp),
        modifier = Modifier.draggable(
            orientation = Orientation.Horizontal,
            state = rememberDraggableState { delta ->
                scope.launch { listState.scrollBy(-delta) }
            },
        ),
    ) {
        items(tasks, key = { it.id }) { task ->
            DownloadsReadyCard(
                task = task,
                onPlay = {
                    task.localPath?.let {
                        onWatchOffline(task.animeId, task.episodeNumber, it, task.title)
                    }
                },
                onDelete = { DownloadManager.deleteTaskFiles(task.id) },
                onFolder = {
                    task.localPath?.let { com.r3ap3redit.anisurgex.utils.openDirectory(it) }
                },
            )
        }
    }
}

@Composable
private fun DownloadsReadyCard(
    task: DownloadTask,
    onPlay: () -> Unit,
    onDelete: () -> Unit,
    onFolder: () -> Unit,
) {
    val mobile = !isDesktopPlatform
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    var showConfirm by remember(task.id) { mutableStateOf(false) }
    // Match Continue Watching card proportions
    val cardW = if (mobile) 176.dp else 210.dp
    val corner = if (mobile) 14.dp else 12.dp
    val scale by animateFloatAsState(
        if (hovered) 1.02f else 1f,
        tween(160),
        label = "dl-ready-scale",
    )

    Column(
        Modifier
            .width(cardW)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .hoverable(inter)
            .clickable(onClick = onPlay),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(corner))
                .border(
                    1.dp,
                    Color.White.copy(alpha = if (hovered) 0.16f else 0.08f),
                    RoundedCornerShape(corner),
                ),
        ) {
            if (task.coverImage != null) {
                AsyncImage(
                    model = task.coverImage,
                    contentDescription = task.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(Modifier.fillMaxSize().background(AppColors.surfaceVariant))
            }
            // Gradient foot
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)),
                        ),
                    ),
            )
            // Ready badge
            Text(
                "OFFLINE",
                color = DownloadsReadyGreen,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
            )
            Text(
                "EP ${task.episodeNumber}",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
            )
            if (hovered || mobile) {
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = if (hovered) 1f else 0.92f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.Black,
                        modifier = Modifier.size(24.dp).offset(x = 1.dp),
                    )
                }
            }
            if (hovered) {
                Row(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f))
                            .clickable(onClick = onFolder),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Folder, "Folder", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                    Box(
                        Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f))
                            .clickable { showConfirm = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Close, "Delete", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(if (mobile) 7.dp else 8.dp))
        Text(
            task.title,
            color = AppColors.text.copy(alpha = 0.92f),
            fontSize = if (mobile) 12.sp else 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.Medium,
            lineHeight = 15.sp,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            buildString {
                append("Episode ${task.episodeNumber}")
                if (task.localSizeBytes > 0L) {
                    append(" · ")
                    append(com.r3ap3redit.anisurgex.utils.formatFileSize(task.localSizeBytes))
                }
            },
            color = AppColors.textDim,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }

    if (showConfirm) {
        ConfirmDialog(
            title = "Delete downloaded files?",
            message = "\"${task.title}\" Episode ${task.episodeNumber} will be deleted from device storage.",
            confirmLabel = "Delete",
            onConfirm = {
                onDelete()
                showConfirm = false
            },
            onDismiss = { showConfirm = false },
        )
    }
}

@Composable
private fun DownloadActiveCard(task: DownloadTask) {
    val manager = DownloadManager
    var showConfirm by remember(task.id) { mutableStateOf(false) }
    val progress by animateFloatAsState(
        task.progress.coerceIn(0f, 1f),
        tween(220, easing = FastOutSlowInEasing),
        label = "active-p",
    )
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (hovered) AppColors.surfaceVariant else AppColors.surface)
            .border(1.dp, AppColors.border, RoundedCornerShape(16.dp))
            .hoverable(inter)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(width = 72.dp, height = 96.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(AppColors.surfaceVariant),
        ) {
            task.coverImage?.let {
                AsyncImage(
                    model = it,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                task.title,
                color = AppColors.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                "Episode ${task.episodeNumber}",
                color = AppColors.textMuted,
                fontSize = 12.sp,
            )
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape),
                color = if (task.isPaused) AppColors.textMuted else AppColors.accent,
                trackColor = AppColors.border,
            )
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    when {
                        task.isPaused -> "Paused"
                        task.downloadSpeed.isNotEmpty() -> buildString {
                            append(task.downloadSpeed)
                            if (task.eta.isNotEmpty()) append(" · ${task.eta}")
                        }
                        else -> task.status
                    },
                    color = AppColors.textDim,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "${(progress * 100).toInt()}%",
                    color = AppColors.textMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            DownloadIconBtn(
                icon = if (task.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                label = if (task.isPaused) "Resume" else "Pause",
                onClick = {
                    if (task.isPaused) manager.resumeDownload(task.id)
                    else manager.pauseDownload(task.id)
                },
            )
            DownloadIconBtn(
                icon = Icons.Default.Close,
                label = "Remove",
                tint = AppColors.textDim,
                onClick = { showConfirm = true },
            )
        }
    }

    if (showConfirm) {
        ConfirmDialog(
            title = "Remove download?",
            message = "\"${task.title}\" Episode ${task.episodeNumber} will be removed from the queue.",
            confirmLabel = "Remove",
            onConfirm = {
                manager.removeTask(task.id)
                showConfirm = false
            },
            onDismiss = { showConfirm = false },
        )
    }
}

@Composable
private fun DownloadFailedCard(task: DownloadTask) {
    val manager = DownloadManager
    var showConfirm by remember(task.id) { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.surface)
            .border(1.dp, Color(0xFFFF6B6B).copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(width = 56.dp, height = 74.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(AppColors.surfaceVariant),
        ) {
            task.coverImage?.let {
                AsyncImage(
                    model = it,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                task.title,
                color = AppColors.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "Episode ${task.episodeNumber}",
                color = AppColors.textMuted,
                fontSize = 12.sp,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                task.status.removePrefix("Failed").trim().trimStart(':', '-', ' ')
                    .ifBlank { "Download failed" },
                color = Color(0xFFFF6B6B),
                fontSize = 11.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        DownloadIconBtn(
            icon = Icons.Default.Close,
            label = "Remove",
            tint = Color(0xFFFF6B6B),
            onClick = { showConfirm = true },
        )
    }

    if (showConfirm) {
        ConfirmDialog(
            title = "Remove download?",
            message = "\"${task.title}\" Episode ${task.episodeNumber} will be removed.",
            confirmLabel = "Remove",
            onConfirm = {
                manager.removeTask(task.id)
                showConfirm = false
            },
            onDismiss = { showConfirm = false },
        )
    }
}

@Composable
private fun DownloadSeriesCard(
    group: DownloadAnimeGroup,
    onWatchOffline: (String, Int, String, String) -> Unit,
) {
    val ready = group.tasks.count { isTaskFinishedStatus(it.status) }
    val active = group.tasks.count { isTaskActiveStatus(it) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(AppColors.surface)
            .border(1.dp, AppColors.border, RoundedCornerShape(18.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppColors.surfaceVariant),
            ) {
                group.coverImage?.let {
                    AsyncImage(
                        model = it,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    group.title,
                    color = AppColors.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    buildString {
                        append("${group.tasks.size} episode")
                        if (group.tasks.size != 1) append("s")
                        if (ready > 0) append(" · $ready ready")
                        if (active > 0) append(" · $active active")
                    },
                    color = AppColors.textDim,
                    fontSize = 12.sp,
                )
            }
        }

        Box(Modifier.fillMaxWidth().height(1.dp).background(AppColors.border))

        group.tasks.forEachIndexed { index, task ->
            DownloadSeriesEpisodeRow(
                task = task,
                onWatchOffline = onWatchOffline,
            )
            if (index < group.tasks.lastIndex) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 84.dp)
                        .height(1.dp)
                        .background(AppColors.border.copy(alpha = 0.5f)),
                )
            }
        }
    }
}

@Composable
private fun DownloadSeriesEpisodeRow(
    task: DownloadTask,
    onWatchOffline: (String, Int, String, String) -> Unit,
) {
    val manager = DownloadManager
    var showConfirm by remember(task.id) { mutableStateOf(false) }
    val finished = isTaskFinishedStatus(task.status)
    val failed = task.status.startsWith("Failed")
    val active = isTaskActiveStatus(task)
    val progress by animateFloatAsState(
        task.progress.coerceIn(0f, 1f),
        tween(200),
        label = "series-ep-p",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = finished && !task.localPath.isNullOrBlank()) {
                task.localPath?.let {
                    onWatchOffline(task.animeId, task.episodeNumber, it, task.title)
                }
            }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(width = 48.dp, height = 64.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AppColors.surfaceVariant),
        ) {
            task.coverImage?.let {
                AsyncImage(
                    model = it,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(vertical = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "EP ${task.episodeNumber}",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                "Episode ${task.episodeNumber}",
                color = AppColors.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                when {
                    finished && task.localSizeBytes > 0L ->
                        "Ready · ${com.r3ap3redit.anisurgex.utils.formatFileSize(task.localSizeBytes)}"
                    finished -> "Ready offline"
                    failed -> "Failed"
                    task.isPaused -> "Paused"
                    active && task.downloadSpeed.isNotEmpty() -> task.downloadSpeed
                    else -> task.status
                },
                color = when {
                    finished -> DownloadsReadyGreen
                    failed -> Color(0xFFFF6B6B)
                    else -> AppColors.textDim
                },
                fontSize = 12.sp,
            )
            if (active) {
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(3.dp).clip(CircleShape),
                    color = AppColors.accent,
                    trackColor = AppColors.border,
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            when {
                finished -> {
                    DownloadIconBtn(
                        icon = Icons.Default.PlayArrow,
                        label = "Play",
                        tint = DownloadsReadyGreen,
                        filled = true,
                        onClick = {
                            task.localPath?.let {
                                onWatchOffline(task.animeId, task.episodeNumber, it, task.title)
                            }
                        },
                    )
                    DownloadIconBtn(
                        icon = Icons.Default.Folder,
                        label = "Folder",
                        onClick = {
                            task.localPath?.let {
                                com.r3ap3redit.anisurgex.utils.openDirectory(it)
                            }
                        },
                    )
                }
                active -> {
                    DownloadIconBtn(
                        icon = if (task.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        label = if (task.isPaused) "Resume" else "Pause",
                        onClick = {
                            if (task.isPaused) manager.resumeDownload(task.id)
                            else manager.pauseDownload(task.id)
                        },
                    )
                }
            }
            DownloadIconBtn(
                icon = Icons.Default.Close,
                label = if (finished) "Delete" else "Remove",
                tint = AppColors.textDim,
                onClick = { showConfirm = true },
            )
        }
    }

    if (showConfirm) {
        ConfirmDialog(
            title = if (finished) "Delete downloaded files?" else "Remove download?",
            message = if (finished) {
                "\"${task.title}\" Episode ${task.episodeNumber} will be deleted from device storage."
            } else {
                "\"${task.title}\" Episode ${task.episodeNumber} will be removed from the queue."
            },
            confirmLabel = if (finished) "Delete" else "Remove",
            onConfirm = {
                if (finished) manager.deleteTaskFiles(task.id) else manager.removeTask(task.id)
                showConfirm = false
            },
            onDismiss = { showConfirm = false },
        )
    }
}

@Composable
private fun DownloadIconBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    tint: Color = AppColors.textMuted,
    filled: Boolean = false,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(
                when {
                    filled -> tint.copy(alpha = if (hovered) 0.24f else 0.14f)
                    hovered -> AppColors.text.copy(alpha = 0.08f)
                    else -> Color.Transparent
                },
            )
            .hoverable(inter)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(if (filled) 20.dp else 18.dp),
        )
    }
}

// ── NEO: The Best Modern Home Design ─────────────────
// Completely different from Classic/Expanded/Minimalistic
// Inspired by top modern streaming UIs (Netflix shelves + premium anime apps from ref like Dantotsu banners, Anymex carousels) + 2025 trends: immersive visuals, rich horizontal shelves, glass accents, high polish.
@Composable
private fun NeoHomeContent(
    state: HomeUiState,
    onAnimeClick: (String) -> Unit,
    onWatchClick: (String, String, Int, String?, Double?) -> Unit,
    onViewContinueWatchingMore: () -> Unit = {},
    onViewLatestEpisodesMore: () -> Unit = {},
    onViewNewOnAppMore: () -> Unit = {},
    onRemoveContinueItem: (ContinueWatchingItem) -> Unit = {},
    showScore: Boolean = true,
    onScrollOffsetChange: (Int) -> Unit = {},
) {
    val preferredWatchLang = rememberPreferredWatchLang()
    val listState = rememberLazyListState()
    LaunchedEffect(listState) {
        snapshotFlow {
            // Approximate total scroll so scrim can appear after the user moves the feed.
            val index = listState.firstVisibleItemIndex
            val offset = listState.firstVisibleItemScrollOffset
            if (index <= 0) offset else offset + index * 400
        }
            .distinctUntilChanged()
            .collect { onScrollOffsetChange(it) }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
    ) {
        // Immersive Neo Hero - premium, different from others
        if (state.latestAired.isNotEmpty() || state.trendingWeek.isNotEmpty()) {
            val heroItem = (state.latestAired + state.trendingWeek).distinctBy { it.activeSlug }.firstOrNull()
            heroItem?.let { item ->
                item(key = "neo-hero") {
                    NeoHero(
                        item = item,
                        onWatch = { onWatchClick(item.activeSlug, preferredWatchLang, 1, null, 0.0) },
                        onInfo = { onAnimeClick(item.activeSlug) }
                    )
                }
            }
        }

        item(key = "neo-top-spacer") { Spacer(Modifier.height(24.dp)) }

        // Greeting (Dantotsu/re f style user welcome for premium personalized feel, different from minimalistic placement)
        val rawName = state.userProfile?.username?.takeIf { it.isNotBlank() }
            ?: state.userProfile?.displayName?.takeIf { it.isNotBlank() }
            ?: state.userProfile?.name?.takeIf { it.isNotBlank() }
        if (rawName != null) {
            val first = rawName.split(" ", limit = 2).firstOrNull()?.takeIf { it.isNotBlank() } ?: rawName
            item(key = "neo-greeting") {
                Text(
                    "Welcome back, $first",
                    color = AppColors.text.copy(alpha = 0.85f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }
        }

        // Continue - use the app's polished ContinueWatchingRow (better UI with progress, hover, remove)
        if (state.continueWatching.isNotEmpty()) {
            item(key = "neo-continue-header") { NeoSectionHeader("Continue Watching", onMore = onViewContinueWatchingMore) }
            item(key = "neo-continue-row") {
                ContinueWatchingRow(
                    items = state.continueWatching,
                    onWatchClick = onWatchClick,
                    onRemove = onRemoveContinueItem,
                )
            }
            item(key = "neo-continue-spacer") { Spacer(Modifier.height(28.dp)) }
        }

        // Trending - use AnimeCard (the app's best designed card from ref-inspired UI) for premium feel
        if (state.trendingWeek.isNotEmpty()) {
            item(key = "neo-trending-header") { NeoSectionHeader("Trending This Week") }
            item(key = "neo-trending-row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = state.trendingWeek.take(10)
                    ) { item ->
                        AnimeCard(
                            item = item,
                            modifier = Modifier.width(140.dp),
                            showScore = showScore,
                            onClick = { onAnimeClick(item.activeSlug) }
                        )
                    }
                }
            }
            item(key = "neo-trending-spacer") { Spacer(Modifier.height(28.dp)) }
        }

        // Latest - use AnimeCard for better consistent premium UI (different from minimalistic's custom rows)
        if (state.latestAired.isNotEmpty()) {
            item(key = "neo-latest-header") {
                NeoSectionHeader("Latest Releases", onMore = onViewLatestEpisodesMore)
            }
            item(key = "neo-latest-row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = state.latestAired.take(8)
                    ) { item ->
                        AnimeCard(
                            item = item,
                            modifier = Modifier.width(155.dp),
                            showLatestLangBadge = true,
                            showScore = showScore,
                            onClick = { onAnimeClick(item.activeSlug) }
                        )
                    }
                }
            }
            item(key = "neo-latest-spacer") { Spacer(Modifier.height(28.dp)) }
        }

        // New on App - use AnimeCard
        if (state.newOnSite.isNotEmpty()) {
            item(key = "neo-new-header") {
                NeoSectionHeader("Fresh on App", onMore = onViewNewOnAppMore)
            }
            item(key = "neo-new-row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = state.newOnSite.take(8)
                    ) { item ->
                        AnimeCard(
                            item = item,
                            modifier = Modifier.width(155.dp),
                            showScore = showScore,
                            onClick = { onAnimeClick(item.activeSlug) }
                        )
                    }
                }
            }
        }

        // Clearance so last shelf can scroll above the floating liquid dock
        item(key = "neo-bottom-spacer") { Spacer(Modifier.height(120.dp)) }
    }
}

@Composable
private fun NeoHero(
    item: AnimeItem,
    onWatch: () -> Unit,
    onInfo: () -> Unit
) {
    val img = item.bannerUrl?.takeIf { it.isNotBlank() } ?: item.imageUrl.takeIf { it.isNotBlank() } ?: ""
    val scale = 1f  // animation removed to prevent potential recomposition jank / ANR in some scenarios; can be restored with stable layer update later

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp)
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
    ) {
        val model = if (img.isBlank()) null else if (img.startsWith("http")) img else "https://api.reanime.to/img/poster/$img"
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = item.resolveDisplayTitle(),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
            )
        } else {
            Box(Modifier.fillMaxSize().background(AppColors.surfaceVariant))
        }

        // Premium dark gradient + glass accent
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(0.25f),
                        0.4f to Color.Black.copy(0.55f),
                        0.75f to Color.Black.copy(0.88f),
                        1f to Color.Black.copy(0.95f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp)
        ) {
            Text(
                item.resolveDisplayTitle(),
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                item.malScore?.let {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(Color.White.copy(0.15f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Filled.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(formatFloat(it.toDouble(), 1), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Text(
                    listOfNotNull(item.year?.toString(), item.status).joinToString(" • "),
                    color = Color.White.copy(0.7f),
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onWatch,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Watch Now", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onInfo,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color.White.copy(0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Text("More Info")
                }
            }
        }
    }
}

@Composable
private fun NeoSectionHeader(title: String, onMore: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = AppColors.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        if (onMore != null) {
            Text("See all", color = AppColors.accent, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.clickable(onClick = onMore))
        }
    }
}
// Cache invalidation comment to verify compilation status.
