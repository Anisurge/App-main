package com.r3ap3redit.anisurgex.screens.home

import com.r3ap3redit.anisurgex.ui.OfflineState
import com.r3ap3redit.anisurgex.ui.SnowfallOverlay
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.data.models.UserProfile
import com.r3ap3redit.anisurgex.data.models.Announcement
import com.r3ap3redit.anisurgex.screens.announcements.AnnouncementsUiState
import com.r3ap3redit.anisurgex.ui.rememberBrowseTabStateHolder
import com.r3ap3redit.anisurgex.ui.ApplyBrowseRouteRequest
import com.r3ap3redit.anisurgex.screens.watch.LocalMizukiHazeState

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExitTransition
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
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.background
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import com.r3ap3redit.anisurgex.ui.WatchlistBottomSheet
import com.r3ap3redit.anisurgex.AppComponent
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.DropdownMenu
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.LinearProgressIndicator
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import com.r3ap3redit.anisurgex.navigation.NavigationHistory
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Shadow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
import com.r3ap3redit.anisurgex.screens.reels.ReelsScreen
import com.r3ap3redit.anisurgex.screens.reels.ReelsViewModel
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
import com.r3ap3redit.anisurgex.ui.PrefetchHeroImages
import com.r3ap3redit.anisurgex.ui.ConfirmDialog
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.i18n.AppStrings
import com.r3ap3redit.anisurgex.i18n.resolveDisplayTitle
import com.r3ap3redit.anisurgex.platform.isDesktopPlatform
import androidx.compose.runtime.SideEffect
import com.r3ap3redit.anisurgex.ui.ProfileAvatar
import com.r3ap3redit.anisurgex.ui.navFocusChain
import com.r3ap3redit.anisurgex.ui.MizukiSquircleShape
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import dev.chrisbanes.haze.HazeState
import com.composables.icons.lucide.ArrowRight
import com.composables.icons.lucide.Bell
import com.composables.icons.lucide.Bookmark
import com.composables.icons.lucide.Download
import com.composables.icons.lucide.Info
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Menu
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.X
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import com.r3ap3redit.anisurgex.ui.MizukiEmptyState
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.MizukiSkeletonBox
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Calendar
import com.composables.icons.lucide.ChartLine
import com.composables.icons.lucide.Layers
import com.composables.icons.lucide.LogOut
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.Sparkles
import com.composables.icons.lucide.Star
import com.composables.icons.lucide.Users
import com.composables.icons.lucide.WifiOff

enum class AnisugTab { Home, Reels, Search, Chat, Calendar, Bookmarks, Downloads, Settings }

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
    reelsViewModel: ReelsViewModel,
    onAnnouncementsClick: () -> Unit = {},
    onGamesClick: () -> Unit = {},
    onAiChatClick: () -> Unit = {},
    onW2gClick: () -> Unit = {},
    onLiveChatSignIn: () -> Unit = {},
    onChatAction: (String) -> Unit = {},
    onShareReelInChat: (String) -> Unit = {},
    announcementUnreadCount: Int = 0,
    notificationItems: List<NotificationPreview> = emptyList(),
    onOpenLayoutEditor: () -> Unit = {},
    startOnDownloads: Boolean = false,
    startTab: String? = null,
    startSettingsTab: SettingsTab? = null,
    onHomeBackActionChange: ((() -> Boolean)?) -> Unit = {},
    onHomeForwardActionChange: ((() -> Boolean)?) -> Unit = {},
    onHomeNavigation: () -> Unit = {},
    insightsEntryEnabled: Boolean = false,
    onOpenInsights: () -> Unit = {},
) {
    val strings = LocalAppStrings.current
    val homeState by homeViewModel.uiState.collectAsState()
    val settingsState by settingsViewModel.uiState.collectAsState()
    val liveChatState by liveChatViewModel.uiState.collectAsState()
    val tabStateHolder = rememberBrowseTabStateHolder("home")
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
    // Settings/Downloads are nested tabs, so saved state may restore them after a
    // process restart. Only bounce them away when no deep link actually asked for
    // them — otherwise "open my downloads" links (used to get at offline media)
    // landed on Home.
    val requestedTab = if (startOnDownloads) AnisugTab.Downloads else {
        AnisugTab.entries.firstOrNull { it.name.equals(startTab, ignoreCase = true) }
    }
    LaunchedEffect(Unit) {
        if (currentTab in setOf(AnisugTab.Settings, AnisugTab.Downloads) && currentTab != requestedTab) {
            currentTab = AnisugTab.Home
        }
    }
    val tabHistory = remember { NavigationHistory(AnisugTab.Home).apply { visit(currentTab) } }
    var tabHistoryVersion by remember { mutableIntStateOf(0) }
    fun selectTab(newTab: AnisugTab) {
        if (newTab in setOf(AnisugTab.Settings, AnisugTab.Downloads) && false) return
        if (currentTab == newTab) return
        tabHistory.visit(newTab)
        currentTab = newTab
        tabHistoryVersion++
        onHomeNavigation()
    }
    // Deep links that re-navigate to home?tab=… / settingsTab=… must switch tabs even when
    // Home is already in the back stack (launchSingleTop updates args, not initial remember).
    ApplyBrowseRouteRequest(listOf(startOnDownloads.toString(), startTab, startSettingsTab?.toString())) {
        val target = when {
            startOnDownloads -> AnisugTab.Downloads
            !startTab.isNullOrBlank() ->
                AnisugTab.entries.firstOrNull { it.name.equals(startTab, ignoreCase = true) }
            else -> null
        }
        if (target != null && currentTab != target) {
            selectTab(target)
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
    var showDesktopNotifications by rememberSaveable { mutableStateOf(false) }
    val hazeState = remember { HazeState() }
    val reduceTabMotion = rememberMizukiReduceMotion()

    // Function to switch tabs with history tracking
    val switchTab: (AnisugTab, SettingsTab?) -> Unit = { newTab, initialNested ->
        initialSettingsTab = initialNested
        selectTab(newTab)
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

    val canGoBack = remember(tabHistoryVersion) { tabHistory.canGoBack }
    val canGoForward = remember(tabHistoryVersion) { tabHistory.canGoForward }
    val interceptsAppExitBack =
        showLogoutConfirm ||
                showWatchlistFor != null ||
                settingsState.mobileSettingsDetailTab != null ||
                settingsState.showProfileAccount ||
                canGoBack || currentTab != AnisugTab.Home

    SideEffect {
        onHomeBackActionChange(
            if (interceptsAppExitBack) {
                {
                    when {
                        showLogoutConfirm -> {
                            showLogoutConfirm = false
                            true
                        }
                        showWatchlistFor != null -> {
                            showWatchlistFor = null
                            true
                        }
                        settingsViewModel.handleSettingsBack() -> true
                        tabHistory.canGoBack -> {
                            tabHistory.back()?.let { currentTab = it }
                            tabHistoryVersion++
                            true
                        }
                        currentTab != AnisugTab.Home -> {
                            currentTab = AnisugTab.Home
                            true
                        }
                        else -> false
                    }
                }
            } else {
                null
            },
        )
        onHomeForwardActionChange(
            if (canGoForward && !showLogoutConfirm &&
                showWatchlistFor == null && settingsState.mobileSettingsDetailTab == null &&
                !settingsState.showProfileAccount
            ) {
                {
                    val nextTab = tabHistory.forward()
                    if (nextTab != null) {
                        currentTab = nextTab
                        tabHistoryVersion++
                    }
                    nextTab != null
                }
            } else {
                null
            },
        )
    }
    val publishBackAction by rememberUpdatedState(onHomeBackActionChange)
    val publishForwardAction by rememberUpdatedState(onHomeForwardActionChange)
    DisposableEffect(Unit) {
        onDispose {
            publishBackAction(null)
            publishForwardAction(null)
        }
    }

    // Warm the Reels feed (one small JSON page) shortly after Home opens, so the tab shows
    // posters immediately instead of a spinner. No video is fetched until Reels is opened.
    LaunchedEffect(reelsViewModel) {
        kotlinx.coroutines.delay(1_500)
        reelsViewModel.ensureLoaded()
    }

    // Share Home's blur source with Mizuki glass surfaces (tabs, sheets, cards) so mizukiGlass
    // gets real background blur instead of the flat-gradient fallback.
    CompositionLocalProvider(LocalMizukiHazeState provides hazeState) {
    val reelComments by reelsViewModel.commentsState.collectAsState()
    val hideNavForReelComments = currentTab == AnisugTab.Reels && reelComments != null

    BoxWithConstraints(Modifier.fillMaxSize().background(AppColors.background)) {
        val isDesktop = maxWidth >= 960.dp

        Column(Modifier.fillMaxSize()) {
            if (isDesktop) {
                val density = LocalDensity.current
                var topBarHeightPx by remember { mutableIntStateOf(with(density) { 68.dp.roundToPx() }) }
                val topBarHeight = with(density) { topBarHeightPx.toDp() }
                var homeScrollPx by remember { mutableIntStateOf(0) }
                val isHomeTab = currentTab == AnisugTab.Home
                LaunchedEffect(currentTab) {
                    if (!isHomeTab) homeScrollPx = 0
                }
                val targetScrim = if (isHomeTab) {
                    (homeScrollPx / 96f).coerceIn(0f, 1f)
                } else {
                    1f
                }
                val topScrimProgress by animateFloatAsState(
                    targetValue = targetScrim,
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                    label = "desktop_top_scrim",
                )
                var desktopBottomBarHeightPx by remember { mutableIntStateOf(with(density) { 84.dp.roundToPx() }) }
                // Desktop content never reserves space for the bar, so reels clear it themselves.
                val desktopBarHeight = with(density) { desktopBottomBarHeightPx.toDp() }
                val desktopNavVisible = currentTab != AnisugTab.Chat && !hideNavForReelComments
                val desktopDockLayout = navDockLayout(
                    floating = settingsState.floatingBottomNav,
                    overlaying = true,
                    navVisible = desktopNavVisible,
                    measuredBarHeight = desktopBarHeight,
                    immersive = currentTab == AnisugTab.Reels,
                )
                val desktopReelsBarInset = reelsOverlayBarInset(
                    barDrawnOverContent = true,
                    barHeight = desktopBarHeight,
                )

                Box(Modifier.fillMaxSize()) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .hazeSource(state = hazeState)
                            .padding(
                                top = if (isHomeTab || currentTab == AnisugTab.Settings || currentTab == AnisugTab.Chat || currentTab == AnisugTab.Reels) 0.dp else topBarHeight,
                                bottom = 0.dp,
                            )
                    ) {
                    CompositionLocalProvider(LocalNavDockLayout provides desktopDockLayout) {
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                (fadeIn(tween(if (reduceTabMotion) 0 else 180)) +
                                    slideInHorizontally(tween(if (reduceTabMotion) 0 else 180)) { it / 48 })
                                    .togetherWith(ExitTransition.None)
                            },
                            label = "desktop_tab",
                        ) { tab ->
                            tabStateHolder.SaveableStateProvider(tab.name) {
                                TabContent(
                                    tab = tab,
                                    homeState = homeState,
                                    homeViewModel = homeViewModel,
                                    searchViewModel = searchViewModel,
                                    watchlistViewModel = watchlistViewModel,
                                    scheduleViewModel = scheduleViewModel,
                                    settingsViewModel = settingsViewModel,
                                    liveChatViewModel = liveChatViewModel,
                                    reelsViewModel = reelsViewModel,
                                    reelsBarInset = desktopReelsBarInset,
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
                                        selectTab(AnisugTab.Search)
                                    },
                                    onLiveChatSignIn = onLiveChatSignIn,
                                    onChatAction = onChatAction,
                                    onShareReelInChat = onShareReelInChat,
                                    onChatBack = { switchTab(AnisugTab.Home, null) },
                                    announcementUnreadCount = announcementUnreadCount,
                                    onAnnouncementsClick = onAnnouncementsClick,
                                    onExit = onExit,
                                    onOpenLayoutEditor = onOpenLayoutEditor,
                                    initialSettingsTab = initialSettingsTab,
                                    onHomeScrollOffsetChange = { homeScrollPx = it },
                                    insightsEntryEnabled = insightsEntryEnabled,
                                    onOpenInsights = onOpenInsights,
                                )
                            }
                        }
                    }
                    }

                    // Desktop Top Bar: Brand, Notifications, Live Chat, Quick Menu, Profile Avatar
                    if (currentTab != AnisugTab.Settings && currentTab != AnisugTab.Chat && currentTab != AnisugTab.Reels) {
                        MobileTopBar(
                            avatarUrl = homeState.userProfile?.effectiveAvatar,
                            avatarFrameUrl = homeState.userProfile?.equippedFrameUrl,
                            avatarOuterFrameUrl = homeState.userProfile?.equippedOuterFrameUrl,
                            insightsEntryEnabled = insightsEntryEnabled,
                            onOpenInsights = onOpenInsights,
                            onDownloadClick = {
                                selectTab(AnisugTab.Downloads)
                            },
                            onScheduleClick = {
                                selectTab(AnisugTab.Calendar)
                            },
                            onProfileClick = {
                                settingsViewModel.openMobileSettingsDetail(SettingsTab.Profile)
                                settingsViewModel.onTabSelected(SettingsTab.Profile)
                                switchTab(AnisugTab.Settings, SettingsTab.Profile)
                            },
                            onAnnouncementsClick = onAnnouncementsClick,
                            onGamesClick = onGamesClick,
                            onAiChatClick = onAiChatClick,
                            onW2gClick = onW2gClick,
                            onSearchClick = { selectTab(AnisugTab.Search) },
                            greeting = homeGreetingNow(
                                homeFirstName(
                                    homeState.userProfile?.username,
                                    homeState.userProfile?.displayName,
                                    homeState.userProfile?.name,
                                ),
                            ),
                            chatUnreadCount = chatUnreadCount,
                            announcementUnreadCount = announcementUnreadCount,
                            notificationItems = notificationItems,
                            hazeState = hazeState,
                            scrimProgress = topScrimProgress,
                            onExit = onExit,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .onGloballyPositioned { topBarHeightPx = it.size.height }
                        )
                    }

                    // Seasonal dressing: snow falling across the home screen (no-op after Dec 31).
                    // Reels are full-bleed video, so the flakes stay off that tab.
                    if (seasonalEffectsVisibleOn(currentTab)) {
                        SnowfallOverlay(Modifier.align(Alignment.TopCenter).fillMaxSize(), flakeCount = 55)
                    }

                    if (currentTab != AnisugTab.Chat && !hideNavForReelComments) {
                        Box(
                            Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(desktopBarHeight + 28.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Transparent,
                                            AppColors.background.copy(alpha = 0.72f),
                                            AppColors.background.copy(alpha = 0.96f),
                                        ),
                                    ),
                                ),
                        )
                        AnisugeNavBar(
                            selectedTab = currentTab,
                            liquidGlass = settingsState.liquidGlassBottomNav,
                            onTabSelect = { newTab -> switchTab(newTab, null) },
                            hazeState = hazeState,
                            floating = settingsState.floatingBottomNav,
                            immersive = currentTab == AnisugTab.Reels,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .onGloballyPositioned { desktopBottomBarHeightPx = it.size.height },
                        )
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
                // Docked bar: content is already padded above it, so reels add nothing.
                // Floating dock: reels draw under it and lift their overlay by its measured height.
                val mobileReelsBarInset = reelsOverlayBarInset(
                    barDrawnOverContent = useFloatingBottomBar,
                    barHeight = bottomBarHeight,
                )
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
                val mobileNavVisible = !hideBottomNavOnDetail && !hideNavForReelComments && currentTab != AnisugTab.Chat
                val mobileDockLayout = navDockLayout(
                    floating = useFloatingBottomBar,
                    overlaying = useFloatingBottomBar,
                    navVisible = mobileNavVisible,
                    measuredBarHeight = bottomBarHeight,
                    immersive = currentTab == AnisugTab.Reels,
                )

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
                                top = if (isHomeTab || currentTab == AnisugTab.Settings || currentTab == AnisugTab.Chat || currentTab == AnisugTab.Reels) 0.dp else topBarHeight,
                                // Full-height bar only: reserve space. Floating dock and chat: 0.
                                // Chat hides the nav so the composer sits on the screen bottom.
                                bottom = if (useFloatingBottomBar || hideBottomNavOnDetail || hideNavForReelComments || currentTab == AnisugTab.Chat) 0.dp else bottomBarHeight,
                            )
                    ) {
                    CompositionLocalProvider(LocalNavDockLayout provides mobileDockLayout) {
                        // Smooth fluid tab switch
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                (fadeIn(tween(if (reduceTabMotion) 0 else 180)) +
                                    slideInHorizontally(tween(if (reduceTabMotion) 0 else 180)) { it / 48 })
                                    .togetherWith(ExitTransition.None)
                            },
                            label = "mobile_tab",
                        ) { tab ->
                            tabStateHolder.SaveableStateProvider(tab.name) {
                                TabContent(
                                    tab = tab,
                                    homeState = homeState,
                                    homeViewModel = homeViewModel,
                                    searchViewModel = searchViewModel,
                                    watchlistViewModel = watchlistViewModel,
                                    scheduleViewModel = scheduleViewModel,
                                    settingsViewModel = settingsViewModel,
                                    liveChatViewModel = liveChatViewModel,
                                    reelsViewModel = reelsViewModel,
                                    reelsBarInset = mobileReelsBarInset,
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
                                        selectTab(AnisugTab.Search)
                                    },
                                    onLiveChatSignIn = onLiveChatSignIn,
                                    onChatAction = onChatAction,
                                    onShareReelInChat = onShareReelInChat,
                                    onChatBack = { switchTab(AnisugTab.Home, null) },
                                    announcementUnreadCount = announcementUnreadCount,
                                    onAnnouncementsClick = onAnnouncementsClick,
                                    onExit = onExit,
                                    onOpenLayoutEditor = onOpenLayoutEditor,
                                    initialSettingsTab = initialSettingsTab,
                                    onHomeScrollOffsetChange = { homeScrollPx = it },
                                    insightsEntryEnabled = insightsEntryEnabled,
                                    onOpenInsights = onOpenInsights,
                                )
                            }
                        }
                    }
                    }

                    // Top Bar — measured so non-home tabs know how tall it is.
                    // Chat has its own header. Keeping this bar too left a second status-bar gap.
                    if (currentTab != AnisugTab.Settings && currentTab != AnisugTab.Chat && currentTab != AnisugTab.Reels) {
                        MobileTopBar(
                            avatarUrl = homeState.userProfile?.effectiveAvatar,
                            avatarFrameUrl = homeState.userProfile?.equippedFrameUrl,
                            avatarOuterFrameUrl = homeState.userProfile?.equippedOuterFrameUrl,
                            insightsEntryEnabled = insightsEntryEnabled,
                            onOpenInsights = onOpenInsights,
                            onDownloadClick = {
                                selectTab(AnisugTab.Downloads)
                            },
                            onScheduleClick = {
                                selectTab(AnisugTab.Calendar)
                            },
                            onProfileClick = {
                                settingsViewModel.openMobileSettingsDetail(SettingsTab.Profile)
                                settingsViewModel.onTabSelected(SettingsTab.Profile)
                                switchTab(AnisugTab.Settings, SettingsTab.Profile)
                            },
                            onAnnouncementsClick = onAnnouncementsClick,
                            onGamesClick = onGamesClick,
                            onAiChatClick = onAiChatClick,
                            onW2gClick = onW2gClick,
                            onSearchClick = { selectTab(AnisugTab.Search) },
                            greeting = homeGreetingNow(
                                homeFirstName(
                                    homeState.userProfile?.username,
                                    homeState.userProfile?.displayName,
                                    homeState.userProfile?.name,
                                ),
                            ),
                            chatUnreadCount = chatUnreadCount,
                            announcementUnreadCount = announcementUnreadCount,
                            notificationItems = notificationItems,
                            hazeState = hazeState,
                            scrimProgress = topScrimProgress,
                            onExit = onExit,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .onGloballyPositioned { topBarHeightPx = it.size.height }
                        )
                    }

                    // Seasonal dressing: snow falling across the home screen (no-op after Dec 31).
                    // Reels are full-bleed video, so the flakes stay off that tab.
                    if (seasonalEffectsVisibleOn(currentTab)) {
                        SnowfallOverlay(Modifier.align(Alignment.TopCenter).fillMaxSize(), flakeCount = 55)
                    }

                    // Bottom Bar — measured so content knows how tall it is.
                    // Automatically hidden when inside settings sub-detail screens to avoid overlapping controls.
                    androidx.compose.animation.AnimatedVisibility(
                        visible = !hideBottomNavOnDetail && !hideNavForReelComments && currentTab != AnisugTab.Chat,
                        enter = fadeIn(tween(180)) + slideInVertically(tween(180)) { it },
                        exit = fadeOut(tween(150)) + slideOutVertically(tween(150)) { it },
                        modifier = Modifier.align(Alignment.BottomCenter),
                    ) {
                        Box(Modifier.fillMaxWidth()) {
                        Box(
                            Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(bottomBarHeight + 28.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Transparent,
                                            AppColors.background.copy(alpha = 0.72f),
                                            AppColors.background.copy(alpha = 0.96f),
                                        ),
                                    ),
                                ),
                        )
                        AnisugeNavBar(
                            selectedTab = currentTab,
                            liquidGlass = settingsState.liquidGlassBottomNav,
                            onTabSelect = { newTab -> switchTab(newTab, null) },
                            hazeState = hazeState,
                            floating = useFloatingBottomBar,
                            immersive = currentTab == AnisugTab.Reels,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .onGloballyPositioned { bottomBarHeightPx = it.size.height },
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
                        animeId = anime.activeSlug,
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
    liveChatViewModel: LiveChatViewModel,
    reelsViewModel: ReelsViewModel,
    reelsBarInset: Dp = 0.dp,
    onAnimeClick: (String) -> Unit,
    onWatchClick: (String, String, Int, String?, Double?) -> Unit,
    onWatchOffline: (String, Int, String, String) -> Unit,
    onLogout: () -> Unit,
    onViewContinueWatchingMore: () -> Unit,
    onWatchlistClick: (AnimeItem) -> Unit,
    onViewLatestEpisodesMore: () -> Unit,
    onViewNewOnAppMore: () -> Unit,
    onSearchLatest: () -> Unit,
    onLiveChatSignIn: () -> Unit,
    onChatAction: (String) -> Unit,
    onShareReelInChat: (String) -> Unit,
    onChatBack: () -> Unit,
    announcementUnreadCount: Int,
    onAnnouncementsClick: () -> Unit,
    onExit: () -> Unit,
    onOpenLayoutEditor: () -> Unit,
    initialSettingsTab: SettingsTab?,
    onHomeScrollOffsetChange: (Int) -> Unit = {},
    insightsEntryEnabled: Boolean = false,
    onOpenInsights: () -> Unit = {},
) {
    Box(Modifier.fillMaxSize()) {
        when (tab) {
            AnisugTab.Home -> {
                val hasCachedHome = homeHasCachedBrowseData(
                    latestAired = homeState.latestAired.isNotEmpty(),
                    trendingWeek = homeState.trendingWeek.isNotEmpty(),
                    continueWatching = homeState.continueWatching.isNotEmpty(),
                    recommended = homeState.recommended.isNotEmpty(),
                )
                AnimatedContent(
                    targetState = homeState.isLoading && !hasCachedHome,
                    transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(300)) },
                    label = "HomeLoadingTransition"
                ) { isLoading ->
                    when {
                        isLoading -> {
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
                                insightsEntryEnabled = insightsEntryEnabled,
                                onOpenInsights = onOpenInsights,
                            )
                        }

                        homeState.isOffline && !hasCachedHome ->
                            com.r3ap3redit.anisurgex.ui.OfflineState(
                                onRetry = { homeViewModel.refresh(force = true) },
                                isLoading = homeState.isLoading
                            )

                        homeState.error != null && !hasCachedHome ->
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                Alignment.Center,
                            ) {
                                MizukiEmptyState(
                                    icon = Lucide.WifiOff,
                                    title = "Couldn't load Home",
                                    subtitle = homeState.error,
                                    actionLabel = "Retry",
                                    onAction = { homeViewModel.refresh(force = true) },
                                    modifier = Modifier
                                        .widthIn(max = 460.dp)
                                        .mizukiCardEntrance(0),
                                )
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
                                insightsEntryEnabled = insightsEntryEnabled,
                                onOpenInsights = onOpenInsights,
                            )
                        }
                    }
                }
            }

            AnisugTab.Reels -> ReelsScreen(
                viewModel = reelsViewModel,
                onExit = onExit,
                barInset = reelsBarInset,
                onShareInChat = onShareReelInChat,
                avatarUrl = homeState.userProfile?.effectiveAvatar,
            )
            AnisugTab.Chat -> LiveChatScreen(
                viewModel = liveChatViewModel,
                onBack = onChatBack,
                onSignIn = onLiveChatSignIn,
                onAction = onChatAction,
                announcementUnreadCount = announcementUnreadCount,
                onAnnouncementsClick = onAnnouncementsClick,
                onExit = onExit,
            )
            AnisugTab.Search -> SearchScreen(
                searchViewModel,
                onAnimeClick,
                onExit = onExit,
                embeddedInHome = true,
            )
            AnisugTab.Bookmarks -> WatchlistScreen(
                watchlistViewModel,
                onAnimeClick,
                onExit = onExit,
                embeddedInHome = true,
            )
            AnisugTab.Calendar -> {
                ScheduleScreen(
                    viewModel = scheduleViewModel,
                    onAnimeClick = onAnimeClick,
                    onExit = onExit,
                    embeddedInHome = true,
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
    insightsEntryEnabled: Boolean = false,
    onOpenInsights: () -> Unit = {},
) {
    val scrollState = rememberScrollState()
    val strings = LocalAppStrings.current
    val greetingName = homeFirstName(
        state.userProfile?.username,
        state.userProfile?.displayName,
        state.userProfile?.name,
    )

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

    val innerContent: @Composable (viewportHeight: Dp, isCompactPhone: Boolean) -> Unit = { viewportHeight, isCompactPhone ->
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
                        (state.trendingWeek.ifEmpty { state.recommended }.ifEmpty { state.latestAired }).filter { it.activeSlug.isNotBlank() }
                    }
                    PrefetchHeroImages(
                        urls = heroItems.map { it.bannerImage.takeIf { b -> !b.isNullOrBlank() } ?: it.imageUrl },
                    )
                    if (heroItems.isNotEmpty()) {
                        // ── Hero Carousel ──────────────────────────────────────────────
                        if (useExpandedCarousel) {
                            ExpandedHero(
                                items = heroItems.take(8),
                                compact = state.continueWatching.isNotEmpty(),
                                onAnimeClick = { onAnimeClick(it.activeSlug) },
                                onWatchClick = { item, lang, ep -> onWatchClick(item.activeSlug, lang, ep, null, null) },
                            )
                        } else HeroCarousel(
                            items = heroItems,
                            latestAired = state.latestAired,
                            onAnimeClick = { onAnimeClick(it.activeSlug) },
                            onWatchClick = { item, lang, ep -> onWatchClick(item.activeSlug, lang, ep, null, null) },
                            onWatchlistClick = onWatchlistClick,
                            expandedCarousel = useExpandedCarousel,
                            height = if (state.continueWatching.isNotEmpty()) {
                                if (isCompactPhone) minOf(viewportHeight * 0.54f, 420.dp)
                                else minOf(viewportHeight * 0.84f, 548.dp)
                            } else {
                                viewportHeight
                            },
                            scrollOffsetProvider = { scrollState.value },
                        )
                    } else if (state.isLoading) {
                        HeroSkeleton(height = viewportHeight)
                    }
                }

                if (!isDesktopPlatform) {
                    Text(
                        homeGreetingNow(greetingName),
                        color = AppColors.text.copy(alpha = 0.86f),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 2.dp),
                    )
                }

                val orderedRows = state.layout.rows.filter { it.visible }.map { it.id }
                val nonEmptyRows = orderedRows.filter { state.hasDataForRow(it) }
                val reduceMotion = rememberMizukiReduceMotion()
                if (orderedRows.isEmpty()) {
                    EmptyLayoutPlaceholder(onOpenEditor = onOpenLayoutEditor)
                } else if (nonEmptyRows.isEmpty() && state.isLoading) {
                    HomeShelfSkeleton(widescreen = true)
                    HomeShelfSkeleton(widescreen = false)
                } else {
                    nonEmptyRows.forEachIndexed { rowIdx, rowId ->
                        Column(
                            modifier = Modifier.mizukiCardEntrance(
                                index = rowIdx.coerceAtMost(6),
                                key = rowId,
                                reduceMotion = reduceMotion,
                            ),
                        ) {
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
                }

                Spacer(Modifier.height(LocalNavDockLayout.current.contentClearance))
            }
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val isDesktop = maxWidth >= 600.dp
        // Classic hero: ~2/3 of the viewport on desktop. A full-height hero reads
        // as a black void when scrolled (the bottom scrim dominates) on tall or
        // maximized windows; phones keep the cinematic full-height hero.
        val viewportHeight = if (isDesktop) maxHeight * 0.66f else maxHeight
        Box(Modifier.fillMaxSize()) {
        if (isDesktop) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(AppColors.background),
            ) {
                innerContent(viewportHeight, false)
            }
        } else {
            com.r3ap3redit.anisurgex.ui.MizukiPullToRefreshBox(
                isRefreshing = state.isLoading,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize(),
                indicatorPaddingTop = 80.dp,
            ) {
                innerContent(viewportHeight, true)
            }
        }
        if (state.isOffline) {
            HomeOfflineBanner(
                onRetry = onRefresh,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 88.dp, start = 16.dp, end = 16.dp),
            )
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
    val reduceMotion = rememberMizukiReduceMotion()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 32.dp),
        contentAlignment = Alignment.Center,
    ) {
        MizukiEmptyState(
            icon = Lucide.Layers,
            title = "Your Home is empty",
            subtitle = strings.homeLayoutEmptyMessage,
            actionLabel = "Edit Home layout",
            onAction = onOpenEditor,
            modifier = Modifier
                .widthIn(max = 460.dp)
                .mizukiCardEntrance(0, reduceMotion = reduceMotion),
        )
    }
}

@Composable
private fun HomeOfflineBanner(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val reduceMotion = rememberMizukiReduceMotion()
    val retryInter = remember { MutableInteractionSource() }
    val retryHovered by retryInter.collectIsHoveredAsState()
    val retryBg by animateColorAsState(
        targetValue = if (retryHovered) AppColors.accent else AppColors.surfaceVariant,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "home_offline_retry_bg",
    )
    val retryFg by animateColorAsState(
        targetValue = if (retryHovered) AppColors.onAccent else AppColors.text,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "home_offline_retry_fg",
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .mizukiCardEntrance(0, reduceMotion = reduceMotion)
            .squircleBackground(color = AppColors.surface.copy(alpha = 0.94f), cornerRadius = 18.dp)
            .squircleClip(cornerRadius = 18.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Lucide.WifiOff,
                contentDescription = null,
                tint = AppColors.textMuted,
                modifier = Modifier.size(16.dp),
            )
            Text("No internet connection", color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
        Box(
            modifier = Modifier
                .mizukiPressFeedback(
                    interactionSource = retryInter,
                    pressedScale = 0.94f,
                    hoveredScale = 1.03f,
                    reduceMotion = reduceMotion,
                )
                .heightIn(min = 44.dp)
                .clip(MizukiShape.Pill)
                .background(retryBg)
                .hoverable(retryInter)
                .tvFocusableClick(
                    shape = MizukiShape.Pill,
                    interactionSource = retryInter,
                    onClick = onRetry,
                )
                .padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "Retry",
                color = retryFg,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun HomeShelfSkeleton(widescreen: Boolean) {
    Column(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp)) {
        MizukiSkeletonBox(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .width(160.dp)
                .height(18.dp),
            cornerRadius = 8.dp,
        )
        Row(
            Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            repeat(3) {
                MizukiSkeletonBox(
                    modifier = Modifier
                        .width(if (widescreen) 184.dp else 120.dp)
                        .aspectRatio(if (widescreen) 16f / 9f else 2f / 3f),
                    cornerRadius = MizukiShape.MediaRadius,
                )
            }
        }
    }
}

// ── Tactile Interaction Helper ───────────────────────────────────────────────

@Composable
private fun Modifier.bouncyClick(
    enabled: Boolean = true,
    pressedScale: Float = 0.95f,
    hoverScale: Float = 1.02f,
    onClick: () -> Unit,
): Modifier {
    val reduceMotion = rememberMizukiReduceMotion()
    val interactionSource = remember { MutableInteractionSource() }
    return this
        .then(
            if (enabled) {
                Modifier.mizukiPressFeedback(
                    interactionSource = interactionSource,
                    pressedScale = pressedScale,
                    hoveredScale = hoverScale,
                    reduceMotion = reduceMotion,
                )
            } else {
                Modifier
            }
        )
        .hoverable(interactionSource, enabled = enabled)
        .tvFocusableClick(
            enabled = enabled,
            shape = MizukiShape.Pill,
            interactionSource = interactionSource,
            onClick = onClick,
        )
}

// ── Hero Skeleton Loading State ────────────────────────────────────────────

@Composable
private fun HeroSkeleton(height: Dp? = null) {
    val density = LocalDensity.current
    val windowSize = LocalWindowInfo.current.containerSize
    val screenHeightDp = with(density) { windowSize.height.toDp() }
    val heroHeight = height ?: (if (isDesktopPlatform) screenHeightDp.coerceAtLeast(620.dp) else screenHeightDp.coerceAtLeast(540.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heroHeight)
            .background(AppColors.surfaceVariant)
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
                .padding(horizontal = 28.dp)
                .padding(bottom = 32.dp)
        ) {
            Box(
                Modifier
                    .width(118.dp)
                    .height(22.dp)
                    .clip(MizukiShape.Pill)
                    .background(AppColors.accent.copy(alpha = 0.35f))
            )
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier
                    .width(320.dp)
                    .height(42.dp)
                    .squircleClip(cornerRadius = 10.dp)
                    .background(Color.White.copy(alpha = 0.16f))
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(4) {
                    Box(
                        Modifier
                            .width(64.dp)
                            .height(22.dp)
                            .clip(MizukiShape.Pill)
                            .background(Color.White.copy(alpha = 0.10f))
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier
                        .width(168.dp)
                        .height(48.dp)
                        .clip(MizukiShape.Pill)
                        .background(AppColors.accent.copy(alpha = 0.55f))
                )
                Box(
                    Modifier
                        .width(118.dp)
                        .height(48.dp)
                        .clip(MizukiShape.Pill)
                        .background(Color.White.copy(alpha = 0.12f))
                )
                Box(
                    Modifier
                        .width(104.dp)
                        .height(48.dp)
                        .clip(MizukiShape.Pill)
                        .background(Color.White.copy(alpha = 0.12f))
                )
            }
        }
    }
}

// ── Remade Cinematic Hero Carousel ─────────────────────────────────────────

@Composable
private fun HeroCarousel(
    items: List<AnimeItem>,
    onAnimeClick: (AnimeItem) -> Unit,
    onWatchClick: (AnimeItem, String, Int) -> Unit,
    onWatchlistClick: (AnimeItem) -> Unit,
    expandedCarousel: Boolean = false,
    height: Dp? = null,
    scrollOffsetProvider: () -> Int = { 0 },
    latestAired: List<AnimeItem> = emptyList(),
) {
    val displayItems = remember(items) {
        items.filter { it.activeSlug.isNotBlank() }.take(8)
    }
    if (displayItems.isEmpty()) return

    var currentIndex by remember { mutableIntStateOf(0) }
    val coroutineScope = rememberCoroutineScope()
    val preferredWatchLang = rememberPreferredWatchLang()

    val density = LocalDensity.current
    val windowSize = LocalWindowInfo.current.containerSize
    val screenHeightDp = with(density) { windowSize.height.toDp() }

    // Hover-to-pause and auto-advance progress
    val heroInteractionSource = remember { MutableInteractionSource() }
    val isContainerHovered by heroInteractionSource.collectIsHoveredAsState()
    var progressFraction by remember { mutableFloatStateOf(0f) }

    // Auto-advance loop with smooth 5.5s countdown (pauses on hover)
    LaunchedEffect(currentIndex, isContainerHovered, displayItems.size) {
        if (displayItems.size <= 1) return@LaunchedEffect
        if (isContainerHovered) return@LaunchedEffect

        val durationMs = 5500L
        val startProgress = progressFraction
        val remainingMs = ((1f - startProgress) * durationMs).toLong().coerceAtLeast(100L)

        val anim = Animatable(startProgress)
        try {
            anim.animateTo(
                targetValue = 1f,
                animationSpec = tween(remainingMs.toInt(), easing = LinearEasing)
            ) {
                progressFraction = value
            }
            // Auto advance to next slide
            progressFraction = 0f
            currentIndex = (currentIndex + 1) % displayItems.size
        } catch (_: CancellationException) {
            // Cancelled when hovered or page changed manually
        }
    }

    LaunchedEffect(currentIndex) {
        progressFraction = 0f
    }

    // Gentle ambient breathing zoom on the hero artwork
    val infiniteTransition = rememberInfiniteTransition(label = "hero_ambient_drift")
    val ambientZoom by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.034f,
        animationSpec = infiniteRepeatable(
            animation = tween(9500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hero_ambient_zoom"
    )

    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .hoverable(heroInteractionSource)
    ) {
        val isDesktop = maxWidth >= 600.dp
        val isLargeDevice = maxWidth >= 1200.dp
        val heroHeight = height ?: (if (isDesktop) screenHeightDp.coerceAtLeast(620.dp) else screenHeightDp.coerceAtLeast(540.dp))

        val paddingStart = if (isLargeDevice) 44.dp else if (isDesktop) 32.dp else 16.dp
        val paddingEnd = if (isLargeDevice) 44.dp else if (isDesktop) 32.dp else 16.dp
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val hasBelowFoldContent = !isDesktop && height != null && height < screenHeightDp * 0.85f
        val mobileIndicatorBottom = if (hasBelowFoldContent) 10.dp else 82.dp + navBarBottom
        val mobileContentBottom = when {
            hasBelowFoldContent && displayItems.size > 1 -> 44.dp
            hasBelowFoldContent -> 14.dp
            displayItems.size > 1 -> 108.dp + navBarBottom
            else -> 84.dp + navBarBottom
        }
        val paddingBottom = if (isDesktop) 28.dp else mobileContentBottom
        val latestEpisodeBySlug = remember(latestAired) {
            latestAired.associate { it.activeSlug to (it.episode?.episodeNumber ?: 0) }
        }

        val heroHeightPx = with(density) { heroHeight.toPx() }
        val isLightTheme = !AppColors.isDark
        val bgColor = AppColors.background

        // Horizontal drag gesture for mobile swipe
        var dragAccumulator by remember { mutableFloatStateOf(0f) }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(heroHeight)
                .clipToBounds()
                .background(bgColor)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        dragAccumulator += delta
                    },
                    onDragStopped = {
                        if (dragAccumulator < -40f) {
                            currentIndex = (currentIndex + 1) % displayItems.size
                            progressFraction = 0f
                        } else if (dragAccumulator > 40f) {
                            currentIndex = (currentIndex - 1 + displayItems.size) % displayItems.size
                            progressFraction = 0f
                        }
                        dragAccumulator = 0f
                    }
                )
        ) {
            // ── 1. Cinematic Crossfade Backdrop Layer ───────────────────────
            AnimatedContent(
                targetState = currentIndex,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(650, easing = FastOutSlowInEasing)) +
                     scaleIn(initialScale = 1.04f, animationSpec = tween(750, easing = FastOutSlowInEasing)))
                        .togetherWith(
                            fadeOut(animationSpec = tween(500, easing = FastOutLinearInEasing)) +
                            scaleOut(targetScale = 0.98f, animationSpec = tween(500, easing = FastOutLinearInEasing))
                        )
                },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { clip = true },
                label = "hero_bg_crossfade"
            ) { page ->
                val item = displayItems[page]
                val bannerUrl = item.bannerUrl?.takeIf { it.isNotBlank() }
                    ?: (if (item.imageUrl.startsWith("http")) item.imageUrl else com.r3ap3redit.anisurgex.data.services.ProjectRMirrors.posterUrl(item.imageUrl))

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .tvFocusableClick(
                            shape = MizukiSquircleShape(0.dp),
                            onClick = { onAnimeClick(item) },
                        )
                ) {
                    // Artwork with ambient Ken Burns breathing zoom and scroll parallax
                    AsyncImage(
                        model = bannerUrl,
                        contentDescription = item.resolveDisplayTitle(),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val scroll = scrollOffsetProvider().toFloat()
                                translationY = (scroll * 0.28f).coerceIn(0f, heroHeightPx * 0.08f)
                                scaleX = ambientZoom
                                scaleY = ambientZoom
                            },
                    )
                }
            }

            // ── 2. Theme-Adaptive Vignette & Readability Scrims (Permanent Overlay) ──
            Box(
                Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val topGradient = Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.58f),
                            0.22f to Color.Transparent,
                        )
                        val bottomGradient = Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.52f to Color.Transparent,
                            0.78f to Color.Black.copy(alpha = if (isLightTheme) 0.28f else 0.34f),
                            0.94f to bgColor.copy(alpha = 0.72f),
                            1.0f to bgColor,
                        )
                        val leftGradient = Brush.horizontalGradient(
                            0.0f to Color.Black.copy(alpha = if (isLightTheme) 0.78f else 0.82f),
                            0.34f to Color.Black.copy(alpha = 0.46f),
                            0.62f to Color.Transparent,
                            1.0f to Color.Transparent,
                        )
                        val radialSpotlight = Brush.radialGradient(
                            center = Offset(size.width * 0.78f, size.height * 0.38f),
                            radius = size.width * 0.52f,
                            colors = listOf(
                                AppColors.accent.copy(alpha = 0.18f),
                                Color.Transparent,
                            ),
                        )
                        onDrawBehind {
                            drawRect(brush = topGradient, size = size)
                            if (isDesktop) drawRect(brush = radialSpotlight, size = size)
                            if (isDesktop) drawRect(brush = leftGradient, size = size)
                            drawRect(brush = bottomGradient, size = size)
                            val scroll = scrollOffsetProvider().toFloat()
                            val scrollDarken = (scroll / (heroHeightPx * 0.45f).coerceAtLeast(1f)).coerceIn(0f, 0.70f)
                            if (scrollDarken > 0f) {
                                drawRect(color = bgColor.copy(alpha = scrollDarken), size = size)
                            }
                        }
                    }
            )

            // ── 3. Cinematic Typography & Content Stack ─────────────────────
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(if (isDesktop) (if (isLargeDevice) 0.50f else 0.54f) else 1f)
                    .graphicsLayer {
                        val scroll = scrollOffsetProvider().toFloat()
                        val scrollFraction = (scroll / (heroHeightPx * 0.42f).coerceAtLeast(1f)).coerceIn(0f, 1f)
                        alpha = (1f - scrollFraction * 1.15f).coerceIn(0f, 1f)
                        translationY = -scroll * 0.26f
                        scaleX = 1f - (scrollFraction * 0.04f)
                        scaleY = 1f - (scrollFraction * 0.04f)
                    }
                    .padding(
                        start = paddingStart,
                        end = paddingEnd,
                        bottom = paddingBottom,
                    )
            ) {
                AnimatedContent(
                    targetState = currentIndex,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(400, delayMillis = 80)) +
                         slideInVertically(animationSpec = tween(450, easing = FastOutSlowInEasing)) { 25 })
                            .togetherWith(
                                fadeOut(animationSpec = tween(200))
                            )
                    },
                    label = "hero_text_transition"
                ) { page ->
                    val item = displayItems[page]
                    val rank = (page % 10) + 1
                    val audioBadge = heroAudioBadge(item.subbed, item.dubbed)
                    val watchEpisode = heroWatchEpisode(
                        item.episode?.episodeNumber,
                        latestEpisodeBySlug[item.activeSlug],
                    )
                    val synopsis = heroSynopsisText(item.description)

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = heroSpotlightLabel(rank),
                                color = Color.Black,
                                fontSize = if (isDesktop) 11.sp else 10.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.8.sp,
                                maxLines = 1,
                                modifier = Modifier
                                    .clip(MizukiShape.Pill)
                                    .background(AppColors.accent)
                                    .padding(horizontal = 11.dp, vertical = 5.dp),
                            )
                            Text(
                                text = "TRENDING NOW",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.1.sp,
                            )
                        }

                        Spacer(Modifier.height(if (isDesktop) 12.dp else 7.dp))

                        Text(
                            text = item.resolveDisplayTitle(),
                            color = Color.White,
                            fontSize = if (isDesktop) (if (isLargeDevice) 46.sp else 36.sp) else 25.sp,
                            fontWeight = FontWeight.Black,
                            lineHeight = if (isDesktop) (if (isLargeDevice) 50.sp else 40.sp) else 29.sp,
                            letterSpacing = (-0.8).sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.78f),
                                    offset = Offset(0f, 4f),
                                    blurRadius = 16f,
                                )
                            )
                        )

                        Spacer(Modifier.height(if (isDesktop) 12.dp else 8.dp))

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            val rawScore: Double? = (item.malScore ?: item.score)?.toDouble()
                            if (rawScore != null && rawScore > 0.0) {
                                val scoreFormatted = if (rawScore > 10.0) rawScore / 10.0 else rawScore
                                HeroMetaChip(
                                    text = "★ ${formatFloat(scoreFormatted, 1)}",
                                    accent = true,
                                )
                            }
                            item.year?.takeIf { it > 0 }?.let { HeroMetaChip(it.toString()) }
                            val epCount = item.epCount?.takeIf { it > 0 } ?: item.subbed.takeIf { it > 0 }
                            if (epCount != null && epCount > 0) {
                                HeroMetaChip("$epCount eps")
                            }
                            HeroMetaChip(audioBadge)
                            item.genres.take(if (isDesktop) 2 else 1).forEach { genre ->
                                if (genre.isNotBlank()) HeroMetaChip(genre)
                            }
                        }

                        if (synopsis.isNotBlank()) {
                            Spacer(Modifier.height(if (isDesktop) 12.dp else 7.dp))
                            Text(
                                text = synopsis,
                                color = Color.White.copy(alpha = 0.78f),
                                fontSize = if (isDesktop) 14.sp else 12.5.sp,
                                lineHeight = if (isDesktop) 21.sp else 17.sp,
                                maxLines = if (isDesktop) 2 else 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 560.dp),
                            )
                        }

                        Spacer(Modifier.height(if (isDesktop) 18.dp else 10.dp))

                        // Tactile Action Buttons
                        val heroReduceMotion = rememberMizukiReduceMotion()
                        val watchlistInter = remember(item.activeSlug) { MutableInteractionSource() }
                        val watchlistHovered by watchlistInter.collectIsHoveredAsState()
                        val watchlistBg by animateColorAsState(
                            targetValue = if (watchlistHovered) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.14f),
                            animationSpec = MizukiOpenUiMotion.colorSpec(heroReduceMotion),
                            label = "hero_watchlist_bg",
                        )
                        val detailsInter = remember(item.activeSlug) { MutableInteractionSource() }
                        val detailsHovered by detailsInter.collectIsHoveredAsState()
                        val detailsBg by animateColorAsState(
                            targetValue = if (detailsHovered) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.14f),
                            animationSpec = MizukiOpenUiMotion.colorSpec(heroReduceMotion),
                            label = "hero_details_bg",
                        )
                        val heroActionRow: @Composable (@Composable RowScope.() -> Unit) -> Unit = { content ->
                            if (isDesktop) {
                                @OptIn(ExperimentalLayoutApi::class)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), content = content)
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    content = content,
                                )
                            }
                        }
                        heroActionRow {
                            Box(
                                modifier = Modifier
                                    .wrapContentWidth()
                                    .height(if (isDesktop) 46.dp else 36.dp)
                                    .shadow(
                                        elevation = 14.dp,
                                        shape = MizukiShape.Pill,
                                        ambientColor = Color.Black.copy(alpha = 0.55f),
                                        spotColor = Color.Black.copy(alpha = 0.55f),
                                    )
                                    .clip(MizukiShape.Pill)
                                    .background(AppColors.accent)
                                    .bouncyClick {
                                        onWatchClick(item, preferredWatchLang, watchEpisode ?: 1)
                                    }
                                    .padding(horizontal = if (isDesktop) 24.dp else 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(if (isDesktop) 7.dp else 4.dp),
                                ) {
                                    Icon(
                                        Lucide.Play,
                                        contentDescription = null,
                                        tint = AppColors.onAccent,
                                        modifier = Modifier.size(if (isDesktop) 20.dp else 15.dp),
                                    )
                                    Text(
                                        heroWatchCtaLabel(watchEpisode),
                                        color = AppColors.onAccent,
                                        fontSize = if (isDesktop) 14.sp else 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.2).sp,
                                        maxLines = 1,
                                    )
                                }
                            }

                            // Watchlist borderless frosted pill
                            Box(
                                modifier = Modifier
                                    .wrapContentWidth()
                                    .height(if (isDesktop) 46.dp else 36.dp)
                                    .mizukiPressFeedback(
                                        interactionSource = watchlistInter,
                                        pressedScale = 0.95f,
                                        hoveredScale = 1.02f,
                                        reduceMotion = heroReduceMotion,
                                    )
                                    .clip(MizukiShape.Pill)
                                    .background(watchlistBg)
                                    .hoverable(watchlistInter)
                                    .tvFocusableClick(
                                        shape = MizukiShape.Pill,
                                        interactionSource = watchlistInter,
                                        onClick = { onWatchlistClick(item) },
                                    )
                                    .padding(horizontal = if (isDesktop) 18.dp else 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(if (isDesktop) 6.dp else 4.dp),
                                ) {
                                    Icon(
                                        Lucide.Bookmark,
                                        contentDescription = "Watchlist",
                                        tint = Color.White,
                                        modifier = Modifier.size(if (isDesktop) 17.dp else 14.dp),
                                    )
                                    Text(
                                        "Watchlist",
                                        color = Color.White,
                                        fontSize = if (isDesktop) 13.5.sp else 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                    )
                                }
                            }

                            // Details borderless frosted pill
                            Box(
                                modifier = Modifier
                                    .wrapContentWidth()
                                    .height(if (isDesktop) 46.dp else 36.dp)
                                    .mizukiPressFeedback(
                                        interactionSource = detailsInter,
                                        pressedScale = 0.95f,
                                        hoveredScale = 1.02f,
                                        reduceMotion = heroReduceMotion,
                                    )
                                    .clip(MizukiShape.Pill)
                                    .background(detailsBg)
                                    .hoverable(detailsInter)
                                    .tvFocusableClick(
                                        shape = MizukiShape.Pill,
                                        interactionSource = detailsInter,
                                        onClick = { onAnimeClick(item) },
                                    )
                                    .padding(horizontal = if (isDesktop) 18.dp else 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(if (isDesktop) 6.dp else 4.dp),
                                ) {
                                    Icon(
                                        Lucide.Info,
                                        contentDescription = "Details",
                                        tint = Color.White,
                                        modifier = Modifier.size(if (isDesktop) 17.dp else 14.dp),
                                    )
                                    Text(
                                        "Details",
                                        color = Color.White,
                                        fontSize = if (isDesktop) 13.5.sp else 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── 3. Apple TV+ Desktop Preview Rail & Controls ────────────────
            if (displayItems.size > 1) {
                if (isDesktop) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .graphicsLayer {
                                val scroll = scrollOffsetProvider().toFloat()
                                val scrollFraction = (scroll / (heroHeightPx * 0.42f).coerceAtLeast(1f)).coerceIn(0f, 1f)
                                alpha = (1f - scrollFraction * 1.15f).coerceIn(0f, 1f)
                                translationY = -scroll * 0.22f
                            }
                            .padding(end = paddingEnd, bottom = paddingBottom)
                            .widthIn(max = if (isLargeDevice) 520.dp else 400.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "UP NEXT",
                            color = Color.White.copy(alpha = 0.62f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                        )
                        HeroThumbnailRail(
                            items = displayItems,
                            currentIndex = currentIndex,
                            progressFraction = progressFraction,
                            isLargeDevice = isLargeDevice,
                            onSelectPage = { idx ->
                                currentIndex = idx
                                progressFraction = 0f
                            }
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            displayItems.forEachIndexed { idx, _ ->
                                val isCurrent = idx == currentIndex
                                val capsuleWidth by animateDpAsState(
                                    targetValue = if (isCurrent) 28.dp else 7.dp,
                                    animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
                                    label = "hero_capsule_w",
                                )

                                Box(
                                    modifier = Modifier
                                        .height(44.dp)
                                        .width(capsuleWidth.coerceAtLeast(16.dp))
                                        .tvFocusableClick(
                                            shape = MizukiSquircleShape(8.dp),
                                            onClick = {
                                                currentIndex = idx
                                                progressFraction = 0f
                                            },
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .height(4.dp)
                                            .width(capsuleWidth)
                                            .squircleClip(cornerRadius = 2.dp)
                                            .background(Color.White.copy(alpha = 0.22f))
                                    ) {
                                        if (isCurrent) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .fillMaxWidth(progressFraction)
                                                    .background(AppColors.accent)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.width(10.dp))

                            CarouselNavBtn(Lucide.ArrowLeft) {
                                currentIndex = (currentIndex - 1 + displayItems.size) % displayItems.size
                                progressFraction = 0f
                            }
                            CarouselNavBtn(Lucide.ArrowRight) {
                                currentIndex = (currentIndex + 1) % displayItems.size
                                progressFraction = 0f
                            }
                        }
                    }
                } else {
                    // Mobile: Clean bottom-centered progressive capsules
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .graphicsLayer {
                                val scroll = scrollOffsetProvider().toFloat()
                                val scrollFraction = (scroll / (heroHeightPx * 0.42f).coerceAtLeast(1f)).coerceIn(0f, 1f)
                                alpha = (1f - scrollFraction * 1.15f).coerceIn(0f, 1f)
                                translationY = -scroll * 0.12f
                            }
                            .padding(bottom = mobileIndicatorBottom),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        displayItems.forEachIndexed { idx, _ ->
                            val isCurrent = idx == currentIndex
                            val capsuleWidth by animateDpAsState(
                                targetValue = if (isCurrent) 28.dp else 7.dp,
                                animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
                                label = "hero_capsule_w_mob",
                            )

                            Box(
                                modifier = Modifier
                                    .height(if (hasBelowFoldContent) 22.dp else 44.dp)
                                    .width(capsuleWidth.coerceAtLeast(if (hasBelowFoldContent) 10.dp else 16.dp))
                                    .tvFocusableClick(
                                        shape = MizukiSquircleShape(8.dp),
                                        onClick = {
                                            currentIndex = idx
                                            progressFraction = 0f
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .height(3.5.dp)
                                        .width(capsuleWidth)
                                        .squircleClip(cornerRadius = 2.dp)
                                        .background(Color.White.copy(alpha = 0.25f))
                                ) {
                                    if (isCurrent) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(progressFraction)
                                                .background(AppColors.accent)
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
}

@Composable
private fun HeroMetaChip(
    text: String,
    accent: Boolean = false,
) {
    Text(
        text = text,
        color = if (accent) Color.White else Color.White.copy(alpha = 0.88f),
        fontSize = 11.5.sp,
        fontWeight = if (accent) FontWeight.Bold else FontWeight.Medium,
        maxLines = 1,
        modifier = Modifier
            .clip(MizukiShape.Pill)
            .background(if (accent) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.34f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

// ── Apple TV+ Thumbnail Preview Rail ────────────────────────────────────────

@Composable
private fun HeroThumbnailRail(
    items: List<AnimeItem>,
    currentIndex: Int,
    progressFraction: Float,
    isLargeDevice: Boolean,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(currentIndex) {
        listState.animateScrollToItem((currentIndex - 1).coerceAtLeast(0))
    }

    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        itemsIndexed(items) { idx, item ->
            HeroThumbnailCard(
                item = item,
                rank = idx + 1,
                isActive = idx == currentIndex,
                progressFraction = if (idx == currentIndex) progressFraction else 0f,
                isLargeDevice = isLargeDevice,
                onClick = { onSelectPage(idx) },
            )
        }
    }
}

@Composable
private fun HeroThumbnailCard(
    item: AnimeItem,
    rank: Int,
    isActive: Boolean,
    progressFraction: Float,
    isLargeDevice: Boolean,
    onClick: () -> Unit,
) {
    val cardWidth = if (isLargeDevice) 168.dp else 146.dp
    val cardHeight = if (isLargeDevice) 96.dp else 84.dp
    val bannerUrl = item.bannerUrl?.takeIf { it.isNotBlank() }
        ?: (if (item.imageUrl.startsWith("http")) item.imageUrl else com.r3ap3redit.anisurgex.data.services.ProjectRMirrors.posterUrl(item.imageUrl))

    val reduceMotion = rememberMizukiReduceMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val dimAlpha by animateFloatAsState(
        targetValue = when {
            isActive -> 0f
            isHovered -> 0.14f
            else -> 0.45f
        },
        animationSpec = MizukiOpenUiMotion.floatSpec(180, reduceMotion),
        label = "hero_thumb_dim",
    )

    Box(
        modifier = Modifier
            .size(width = cardWidth, height = cardHeight)
            .mizukiPressFeedback(
                interactionSource = interactionSource,
                pressedScale = 0.95f,
                hoveredScale = 1.05f,
                reduceMotion = reduceMotion,
            )
            .squircleBackground(color = AppColors.surface, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .hoverable(interactionSource)
            .tvFocusableClick(
                shape = MizukiSquircleShape(14.dp),
                interactionSource = interactionSource,
                onClick = onClick,
            )
    ) {
        AsyncImage(
            model = bannerUrl,
            contentDescription = item.resolveDisplayTitle(),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Dim overlay for inactive items
        if (dimAlpha > 0.01f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimAlpha))
            )
        }

        // Bottom text gradient scrim
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.30f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.90f),
                    )
                )
        )

        // Rank indicator
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(5.dp)
                .squircleClip(cornerRadius = 4.dp)
                .background(if (isActive) AppColors.accent else Color.Black.copy(alpha = 0.70f))
                .padding(horizontal = 4.5.dp, vertical = 1.5.dp)
        ) {
            Text(
                text = "#$rank",
                color = if (isActive) AppColors.onAccent else Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
            )
        }

        // Title at bottom
        Text(
            text = item.resolveDisplayTitle(),
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp)
        )

        // Active countdown progress bar at bottom
        if (isActive) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(progressFraction)
                    .height(2.5.dp)
                    .background(AppColors.accent)
            )
        }
    }
}

// ── Expanded hero: wide peeking card carousel (homeDesign = "expanded") ──────────────────────────

@Composable
private fun ExpandedHero(
    items: List<AnimeItem>,
    compact: Boolean = false,
    onAnimeClick: (AnimeItem) -> Unit,
    onWatchClick: (AnimeItem, String, Int) -> Unit,
) {
    if (items.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { items.size })
    val preferredWatchLang = rememberPreferredWatchLang()

    LaunchedEffect(pagerState, items.size) {
        if (items.size <= 1) return@LaunchedEffect
        while (true) {
            delay(6000)
            if (!pagerState.isScrollInProgress) {
                pagerState.animateScrollToPage((pagerState.currentPage + 1) % items.size)
            }
        }
    }

    BoxWithConstraints(Modifier.fillMaxWidth().padding(top = if (isDesktopPlatform) 76.dp else 84.dp)) {
        val wide = maxWidth >= 600.dp
        val heroHeight = when {
            compact && wide -> 320.dp
            compact -> 280.dp
            wide -> 440.dp
            else -> 380.dp
        }
        Column {
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = if (wide) 40.dp else 20.dp),
                pageSpacing = 14.dp,
                modifier = Modifier.fillMaxWidth().height(heroHeight),
            ) { page ->
                val item = items[page]
                val img = item.bannerUrl?.takeIf { it.isNotBlank() } ?: item.imageUrl
                val focused = page == pagerState.currentPage
                val reduceMotion = rememberMizukiReduceMotion()
                val alpha by animateFloatAsState(
                    if (focused) 1f else 0.55f,
                    animationSpec = MizukiOpenUiMotion.floatSpec(220, reduceMotion),
                    label = "expanded_hero_alpha",
                )
                val watchInter = remember(item.activeSlug) { MutableInteractionSource() }
                val infoInter = remember(item.activeSlug) { MutableInteractionSource() }
                val infoHovered by infoInter.collectIsHoveredAsState()
                val infoBg by animateColorAsState(
                    targetValue = if (infoHovered) AppColors.surfaceVariant else AppColors.surface.copy(alpha = 0.88f),
                    animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                    label = "expanded_info_bg",
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { this.alpha = alpha }
                        .squircleBackground(color = AppColors.surface, cornerRadius = 28.dp)
                        .squircleClip(cornerRadius = 28.dp)
                        .tvFocusableClick(
                            shape = MizukiSquircleShape(28.dp),
                            onClick = { onAnimeClick(item) },
                        )
                ) {
                    AsyncImage(
                        model = if (img.startsWith("http")) img else com.r3ap3redit.anisurgex.data.services.ProjectRMirrors.posterUrl(img),
                        contentDescription = item.resolveDisplayTitle(),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        Modifier.fillMaxSize().background(
                            Brush.verticalGradient(0.3f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.82f))
                        )
                    )
                    Column(
                        Modifier
                            .align(Alignment.BottomStart)
                            .padding(if (wide) 28.dp else 18.dp)
                            .widthIn(max = 560.dp)
                    ) {
                        Text(
                            "#${page + 1} SPOTLIGHT",
                            color = AppColors.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.4.sp,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            item.resolveDisplayTitle(),
                            color = Color.White,
                            fontSize = if (wide) 34.sp else 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = if (wide) 38.sp else 30.sp,
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            item.malScore?.takeIf { it > 0 }?.let { MalScoreBadge(it.toDouble()) }
                            val meta = listOfNotNull(item.year?.toString(), item.status.takeIf { it.isNotBlank() }).joinToString("  •  ")
                            if (meta.isNotBlank()) Text(meta, color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .mizukiPressFeedback(
                                        interactionSource = watchInter,
                                        pressedScale = 0.95f,
                                        hoveredScale = 1.03f,
                                        reduceMotion = reduceMotion,
                                    )
                                    .clip(MizukiShape.Pill)
                                    .background(AppColors.accent)
                                    .heightIn(min = 44.dp)
                                    .hoverable(watchInter)
                                    .tvFocusableClick(
                                        shape = MizukiShape.Pill,
                                        interactionSource = watchInter,
                                        onClick = { onWatchClick(item, preferredWatchLang, 1) },
                                    )
                                    .padding(horizontal = 22.dp, vertical = 10.dp),
                            ) {
                                Icon(Lucide.Play, null, tint = AppColors.onAccent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Watch", color = AppColors.onAccent, fontWeight = FontWeight.Black, fontSize = 14.sp)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .mizukiPressFeedback(
                                        interactionSource = infoInter,
                                        pressedScale = 0.95f,
                                        hoveredScale = 1.02f,
                                        reduceMotion = reduceMotion,
                                    )
                                    .clip(MizukiShape.Pill)
                                    .background(infoBg)
                                    .heightIn(min = 44.dp)
                                    .hoverable(infoInter)
                                    .tvFocusableClick(
                                        shape = MizukiShape.Pill,
                                        interactionSource = infoInter,
                                        onClick = { onAnimeClick(item) },
                                    )
                                    .padding(horizontal = 18.dp, vertical = 10.dp),
                            ) {
                                Icon(Lucide.Info, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Details", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
            if (items.size > 1) {
                Row(
                    Modifier.align(Alignment.CenterHorizontally).padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    repeat(items.size) { i ->
                        val active = i == pagerState.currentPage
                        Box(
                            Modifier
                                .size(width = if (active) 22.dp else 6.dp, height = 6.dp)
                                .clip(CircleShape)
                                .background(if (active) AppColors.accent else Color.White.copy(alpha = 0.25f))
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

// Stubs for backward compatibility if any legacy call sites exist
@Composable
private fun HeroCarouselExpanded(
    items: List<AnimeItem>,
    currentIndex: Int,
    onIndexChange: (Int) -> Unit,
    onWatchClick: (AnimeItem, String, Int) -> Unit,
    onAnimeClick: (AnimeItem) -> Unit,
    onWatchlistClick: (AnimeItem) -> Unit,
) {
    HeroCarousel(
        items = items,
        onAnimeClick = onAnimeClick,
        onWatchClick = onWatchClick,
        onWatchlistClick = onWatchlistClick,
        expandedCarousel = true,
    )
}

@Composable
private fun FanCarousel(
    items: List<AnimeItem>,
    currentIndex: Int,
    onIndexChange: (Int) -> Unit,
    onWatchClick: (AnimeItem, String, Int) -> Unit,
    onAnimeClick: (AnimeItem) -> Unit,
    onWatchlistClick: (AnimeItem) -> Unit,
) {
    HeroCarousel(
        items = items,
        onAnimeClick = onAnimeClick,
        onWatchClick = onWatchClick,
        onWatchlistClick = onWatchlistClick,
        expandedCarousel = false,
    )
}

@Composable
private fun Modifier.smoothRowDrag(
    listState: LazyListState,
    coroutineScope: CoroutineScope,
): Modifier {
    var flingJob by remember { mutableStateOf<Job?>(null) }

    return this.draggable(
        orientation = Orientation.Horizontal,
        onDragStarted = {
            flingJob?.cancel()
        },
        state = rememberDraggableState { delta ->
            coroutineScope.launch {
                listState.scrollBy(-delta)
            }
        },
        onDragStopped = { velocity ->
            flingJob?.cancel()
            val targetVelocity = -velocity
            if (kotlin.math.abs(targetVelocity) > 80f) {
                flingJob = coroutineScope.launch {
                    val distance = (targetVelocity * 0.40f).coerceIn(-1600f, 1600f)
                    listState.animateScrollBy(
                        value = distance,
                        animationSpec = tween(
                            durationMillis = 650,
                            easing = FastOutSlowInEasing,
                        )
                    )
                }
            }
        }
    )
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
        modifier = Modifier.smoothRowDrag(listState, coroutineScope),
    ) {
        itemsIndexed(
            items = items,
            key = { _, item -> item.effectiveAnimeId.ifBlank { item.animeId } + "_" + item.displayEpisode },
        ) { _, item ->
            val inter = remember { MutableInteractionSource() }
            val hovered by inter.collectIsHoveredAsState()
            val pressed by inter.collectIsPressedAsState()
            val animeId = item.effectiveAnimeId.ifBlank { item.animeId }
            val lang = item.language?.takeIf { it.equals("sub", true) || it.equals("dub", true) }
                ?: preferredWatchLang
            val server = item.server
            val episode = item.displayEpisode.coerceAtLeast(1)
            val cardScale by animateFloatAsState(
                targetValue = when {
                    pressed -> 0.95f
                    hovered -> 1.04f
                    else -> 1f
                },
                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                label = "cw_scale",
            )
            val lift by animateDpAsState(
                targetValue = if (hovered && !pressed) 4.dp else 0.dp,
                animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
                label = "cw_lift",
            )
            val innerImgScale by animateFloatAsState(
                targetValue = if (hovered && !pressed) 1.07f else 1.0f,
                animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
                label = "cw_inner_img_scale"
            )
            val playBubbleScale by animateFloatAsState(
                targetValue = if (hovered) 1.14f else 1.0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
                label = "cw_play_scale"
            )
            val cardW = if (mobile) 196.dp else 248.dp
            val artCandidates = remember(item) { item.artworkCandidates() }
            var artIndex by remember(item) { mutableIntStateOf(0) }
            val artUrl = artCandidates.getOrNull(artIndex).orEmpty()
            val corner = 14.dp
            val progress = if (item.duration > 0) (item.progress / item.duration).toFloat().coerceIn(0f, 1f) else 0f
            val animatedProgress by animateFloatAsState(
                targetValue = progress,
                animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
                label = "cw_progress_anim"
            )

            Column(
                Modifier
                    .width(cardW)
                    .animateItem()
                    .offset(y = -lift)
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = cardScale
                    }
                    .hoverable(inter)
                    .tvFocusableClick(
                        shape = MizukiSquircleShape(14.dp),
                        interactionSource = inter,
                        onClick = { onWatchClick(animeId, lang, episode, server, item.progress) },
                    ),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .squircleClip(cornerRadius = corner)
                        .background(AppColors.surfaceVariant),
                ) {
                    if (artUrl.isBlank()) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(AppColors.surfaceVariant, AppColors.surface),
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Lucide.Play,
                                contentDescription = null,
                                tint = AppColors.textDim.copy(alpha = 0.5f),
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    } else {
                        AsyncImage(
                            model = artUrl,
                            contentDescription = item.resolveDisplayTitle(),
                            contentScale = ContentScale.Crop,
                            onError = {
                                if (artIndex < artCandidates.lastIndex) artIndex += 1
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = innerImgScale
                                    scaleY = innerImgScale
                                },
                        )
                    }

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

                    val langBadge = continueLanguageBadge(item.language)
                    Text(
                        if (langBadge != null) "EP $episode  $langBadge" else "EP $episode",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .clip(MizukiShape.Pill)
                            .background(Color.Black.copy(alpha = 0.62f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )

                    val remainingSecCard = (item.duration - item.progress).coerceAtLeast(0.0)
                    if (remainingSecCard > 60) {
                        Text(
                            "${(remainingSecCard / 60).toInt()}m left",
                            color = Color.White.copy(alpha = 0.94f),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 8.dp, bottom = 12.dp)
                                .clip(MizukiShape.Pill)
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 6.dp, bottom = 8.dp)
                            .size(if (mobile) 34.dp else 44.dp)
                            .graphicsLayer {
                                scaleX = playBubbleScale
                                scaleY = playBubbleScale
                            }
                            .clip(CircleShape)
                            .background(AppColors.accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Lucide.Play,
                            contentDescription = "Resume",
                            tint = AppColors.onAccent,
                            modifier = Modifier.size(if (mobile) 16.dp else 20.dp).offset(x = 1.dp),
                        )
                    }

                    if (hovered || mobile) {
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(2.dp)
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.70f))
                                .tvFocusableClick(
                                    shape = CircleShape,
                                    onClick = { onRemove(item) },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Lucide.X,
                                contentDescription = "Remove",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(14.dp),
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
                                .fillMaxWidth(animatedProgress)
                                .fillMaxSize()
                                .background(AppColors.accent)
                        )
                    }
                }
                Spacer(Modifier.height(if (mobile) 6.dp else 8.dp))
                Text(
                    item.resolveDisplayTitle().ifBlank { "Episode $episode" },
                    color = AppColors.text,
                    fontSize = if (mobile) 12.5.sp else 14.sp,
                    maxLines = if (mobile) 1 else 2,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = if (mobile) 15.5.sp else 17.sp,
                )
                val pct = (progress * 100).toInt()
                Row(
                    Modifier.padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        "Episode $episode",
                        color = AppColors.textMuted,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                    )
                    Text("·", color = AppColors.textDim, fontSize = 11.sp)
                    Text(
                        "$pct%",
                        color = AppColors.accent,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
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
    modifier: Modifier = Modifier,
    showScore: Boolean = true,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val pressed by inter.collectIsPressedAsState()
    val lift by animateDpAsState(
        targetValue = if (hovered && !pressed) 6.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "netflix_top10_lift"
    )
    val cardScale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.96f
            hovered -> 1.04f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "netflix_top10_scale"
    )
    val innerImgScale by animateFloatAsState(
        targetValue = if (hovered && !pressed) 1.06f else 1.0f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "netflix_top10_img_scale"
    )
    val numOffsetX by animateDpAsState(
        targetValue = if (hovered) (-8).dp else (-4).dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "netflix_top10_num_offset"
    )
    val numberOverlap = if (cardWidth > 150.dp) 52.dp else 40.dp
    val totalWidth = cardWidth + numberOverlap
    val posterHeight = cardWidth * (4.4f / 3f)

    Column(
        modifier = modifier
            .width(totalWidth)
            .offset(y = -lift)
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .hoverable(inter)
            .tvFocusableClick(
                shape = MizukiSquircleShape(14.dp),
                interactionSource = inter,
                onClick = { onItemClick(item) },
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
                    .offset(x = numOffsetX, y = 14.dp)
            )
            // Giant Netflix Number: High-contrast white/amber outline
            Text(
                text = rankNumber,
                fontSize = numFontSize,
                fontWeight = FontWeight.Black,
                color = if (hovered) AppColors.accent else AppColors.textMuted,
                style = TextStyle(
                    drawStyle = Stroke(
                        width = if (cardWidth > 150.dp) 4.5f else 3.5f,
                        join = StrokeJoin.Round
                    )
                ),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = numOffsetX, y = 14.dp)
            )

            // The Poster Box
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(cardWidth)
                    .fillMaxHeight()
                    .squircleClip(cornerRadius = 14.dp)
                    .background(AppColors.surfaceVariant)
            ) {
                val url = when {
                    item.imageUrl.startsWith("http") -> item.imageUrl
                    item.imageUrl.isNotBlank() -> com.r3ap3redit.anisurgex.data.services.ProjectRMirrors.posterUrl(item.imageUrl)
                    else -> ""
                }
                AsyncImage(
                    model = url,
                    contentDescription = item.resolveDisplayTitle(),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = innerImgScale
                            scaleY = innerImgScale
                        }
                )

                val rawScore: Double = (item.malScore ?: item.score)?.toDouble() ?: 0.0
                val normalizedScore: Double = if (rawScore > 10.0) rawScore / 10.0 else rawScore
                if (showScore && normalizedScore > 0.0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .squircleClip(cornerRadius = 6.dp)
                            .background(Color.Black.copy(alpha = 0.80f))
                            .padding(horizontal = 6.dp, vertical = 2.5.dp)
                    ) {
                        Text(
                            formatFloat(normalizedScore, 1),
                            color = AppColors.accent,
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
                            .background(Color.Black.copy(alpha = 0.40f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(AppColors.text.copy(alpha = 0.92f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Lucide.Play,
                                contentDescription = "Play",
                                tint = Color.Black,
                                modifier = Modifier.size(22.dp).offset(x = 1.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = numberOverlap)
        ) {
            Text(
                text = item.resolveDisplayTitle(),
                color = AppColors.text,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            item.genres.firstOrNull()?.let { genre ->
                Text(
                    text = genre,
                    color = AppColors.textMuted,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            } ?: Text(
                text = "Top Anime",
                color = AppColors.accent,
                fontSize = 11.5.sp,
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
        val windowClass = com.r3ap3redit.anisurgex.ui.mizukiWindowClass(maxWidth)
        val isXlScreen = maxWidth >= 1280.dp
        val cardWidth = when (windowClass) {
            com.r3ap3redit.anisurgex.ui.MizukiWindowClass.Expanded -> if (isXlScreen) 168.dp else 156.dp
            com.r3ap3redit.anisurgex.ui.MizukiWindowClass.Medium -> 152.dp
            com.r3ap3redit.anisurgex.ui.MizukiWindowClass.Compact -> 148.dp
        }
        Column {
            SectionHeader(title = title, onViewMore = null)
            val listState = rememberLazyListState()
            val coroutineScope = rememberCoroutineScope()
            LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.smoothRowDrag(listState, coroutineScope),
            ) {
                itemsIndexed(
                    items = items.take(10),
                    key = { _, item -> item.id.ifBlank { item.activeSlug } },
                ) { index, item ->
                    NetflixTop10Card(
                        index = index,
                        item = item,
                        cardWidth = cardWidth,
                        onItemClick = onItemClick,
                        modifier = Modifier.animateItem(),
                        showScore = showScore,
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
        val windowClass = com.r3ap3redit.anisurgex.ui.mizukiWindowClass(maxWidth)
        val isXlScreen = maxWidth >= 1280.dp
        val cardWidth = when {
            compact && windowClass == com.r3ap3redit.anisurgex.ui.MizukiWindowClass.Expanded -> if (isXlScreen) 112.dp else 108.dp
            compact && windowClass == com.r3ap3redit.anisurgex.ui.MizukiWindowClass.Medium -> 106.dp
            compact -> 104.dp
            windowClass == com.r3ap3redit.anisurgex.ui.MizukiWindowClass.Expanded -> if (isXlScreen) 168.dp else 156.dp
            windowClass == com.r3ap3redit.anisurgex.ui.MizukiWindowClass.Medium -> 152.dp
            else -> 148.dp
        }
        Column {
            SectionHeader(title = title, onViewMore = if (showViewMore) onViewMoreClick else null)
            val listState = rememberLazyListState()
            val coroutineScope = rememberCoroutineScope()
            LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.smoothRowDrag(listState, coroutineScope),
            ) {
                itemsIndexed(
                    items = items,
                    key = { _, item -> item.id.ifBlank { item.activeSlug } },
                ) { _, item ->
                    com.r3ap3redit.anisurgex.ui.AnimeCard(
                        item = item,
                        modifier = Modifier
                            .width(cardWidth)
                            .animateItem(),
                        showLatestLangBadge = showLatestLangBadge,
                        showScore = showScore,
                        compact = compact,
                        animateEnter = true,
                        onClick = { onItemClick(item) },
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
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()

    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = hPad)
            .padding(top = if (isDesktopPlatform) 24.dp else 8.dp, bottom = if (isDesktopPlatform) 12.dp else 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            color = AppColors.text,
            fontSize = if (isDesktopPlatform) 21.sp else 18.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp,
        )
        if (onViewMore != null) {
            val scale by animateFloatAsState(
                targetValue = if (hovered) 1.04f else 1f,
                animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
                label = "see_all_scale",
            )
            Row(
                Modifier
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .hoverable(inter)
                    .clip(MizukiShape.Pill)
                    .background(
                        if (hovered) AppColors.surfaceVariant
                        else AppColors.surface
                    )
                    .tvFocusableClick(
                        shape = MizukiShape.Pill,
                        interactionSource = inter,
                        onClick = onViewMore,
                    )
                    .heightIn(min = if (isDesktopPlatform) 44.dp else 32.dp)
                    .padding(horizontal = if (isDesktopPlatform) 13.dp else 11.dp, vertical = if (isDesktopPlatform) 6.dp else 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    "See All",
                    color = if (hovered) AppColors.text else AppColors.textMuted,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Icon(
                    Lucide.ArrowRight,
                    contentDescription = null,
                    tint = if (hovered) AppColors.text else AppColors.textMuted,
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
            .squircleBackground(color = Color.White.copy(alpha = 0.1f), cornerRadius = 30.dp).squircleClip(cornerRadius = 30.dp)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(8.dp)
                .background(AppColors.accent, CircleShape)
        )
        Spacer(Modifier.width(8.dp))
        Text("#${index + 1} Featured", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun MetaTag(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        Modifier
            .squircleBackground(color = Color.White.copy(alpha = 0.1f), cornerRadius = 8.dp).squircleClip(cornerRadius = 8.dp)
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
            .squircleBackground(color = AppColors.accent, cornerRadius = 4.dp).squircleClip(cornerRadius = 4.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text("MAL $score", color = AppColors.onAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun CarouselNavBtn(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        targetValue = if (hovered) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "nav_btn_scale",
    )
    Box(
        Modifier
            .size(44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .hoverable(inter)
            .clip(CircleShape)
            .background(AppColors.surfaceVariant.copy(alpha = 0.75f))
            .tvFocusableClick(
                shape = CircleShape,
                interactionSource = inter,
                onClick = onClick,
            ),
        Alignment.Center,
    ) {
        Icon(
            icon,
            null,
            tint = if (hovered) AppColors.accent else Color.White.copy(alpha = 0.95f),
            modifier = Modifier.size(16.dp),
        )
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
            ?.let { com.r3ap3redit.anisurgex.data.services.ProjectRMirrors.mediaUrl(it) }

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
        val first = rawName?.split(" ", limit = 2)?.firstOrNull()?.takeIf { it.isNotBlank() } ?: rawName
        Box(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text(
                homeGreetingNow(first),
                color = AppColors.text.copy(alpha = 0.9f),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(MizukiShape.Pill)
            .background(AppColors.surface.copy(alpha = 0.88f))
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            )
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

        Spacer(Modifier.height(LocalNavDockLayout.current.contentClearance))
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
                    model = if (img.startsWith("http")) img else com.r3ap3redit.anisurgex.data.services.ProjectRMirrors.posterUrl(img),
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
                                    .squircleBackground(color = AppColors.accent.copy(alpha = 0.20f), cornerRadius = 6.dp).squircleClip(cornerRadius = 6.dp)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(Lucide.Star, null, tint = AppColors.accent, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    String.format("%.1f", item.malScore),
                                    color = AppColors.accent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        val meta = listOfNotNull(
                            item.year?.toString(),
                            item.status.takeIf { it.isNotBlank() }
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
                        val watchInter = remember { MutableInteractionSource() }
                        val detailsInter = remember { MutableInteractionSource() }
                        val heroReduceMotion = rememberMizukiReduceMotion()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .mizukiPressFeedback(watchInter, pressedScale = 0.95f, hoveredScale = 1.03f, reduceMotion = heroReduceMotion)
                                .clip(MizukiShape.Pill)
                                .background(AppColors.accent)
                                .hoverable(watchInter)
                                .tvFocusableClick(
                                    shape = MizukiShape.Pill,
                                    interactionSource = watchInter,
                                    onClick = { onWatchClick(item) },
                                )
                                .padding(horizontal = 22.dp, vertical = 10.dp),
                        ) {
                            Icon(Lucide.Play, null, tint = AppColors.onAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Watch", color = AppColors.onAccent, fontWeight = FontWeight.Black, fontSize = 14.sp)
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .mizukiPressFeedback(detailsInter, pressedScale = 0.95f, hoveredScale = 1.02f, reduceMotion = heroReduceMotion)
                                .clip(MizukiShape.Pill)
                                .background(AppColors.surface.copy(alpha = 0.88f))
                                .hoverable(detailsInter)
                                .tvFocusableClick(
                                    shape = MizukiShape.Pill,
                                    interactionSource = detailsInter,
                                    onClick = { onAnimeClick(item) },
                                )
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                        ) {
                            Icon(Lucide.Info, null, tint = AppColors.text, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Details", color = AppColors.text, fontWeight = FontWeight.Medium, fontSize = 14.sp)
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
                    .padding(end = 20.dp, bottom = 92.dp)
                    .clip(MizukiShape.Pill)
            .background(AppColors.surface.copy(alpha = 0.88f))
                    .padding(horizontal = 9.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(items.size) { i ->
                    val active = i == pagerState.currentPage
                    Box(
                        Modifier
                            .size(width = if (active) 16.dp else 5.dp, height = 5.dp)
                            .clip(CircleShape)
                            .background(if (active) AppColors.accent else Color.White.copy(alpha = 0.4f))
                    )
                }
            }
        }
    }
}

@Composable
private fun MizukiSeeAllPill(onClick: () -> Unit) {
    Row(
        Modifier
            .heightIn(min = 44.dp)
            .clip(MizukiShape.Pill)
            .background(AppColors.surface.copy(alpha = 0.88f))
            .tvFocusableClick(shape = MizukiShape.Pill, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text("See All", color = AppColors.text.copy(alpha = 0.92f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Icon(
            Lucide.ArrowRight,
            contentDescription = null,
            tint = AppColors.accent,
            modifier = Modifier.size(12.dp),
        )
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
                    .squircleClip(cornerRadius = 2.dp)
                    .background(Brush.verticalGradient(listOf(AppColors.accent, AppColors.accent)))
            )
            Text(
                title,
                color = AppColors.text,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp,
            )
        }
        if (onMore != null) MizukiSeeAllPill(onMore)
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
                    .tvFocusableClick(
                        shape = MizukiSquircleShape(11.dp),
                        onClick = { onItemClick(item) },
                    )
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.72f)
                        .squircleClip(cornerRadius = 11.dp)
                ) {
                    val poster = if (item.imageUrl.startsWith("http")) item.imageUrl else com.r3ap3redit.anisurgex.data.services.ProjectRMirrors.posterUrl(item.imageUrl)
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
                                .squircleBackground(color = Color.Black.copy(alpha = 0.7f), cornerRadius = 999.dp).squircleClip(cornerRadius = 999.dp)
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
                                    .squircleBackground(color = AppColors.accent, cornerRadius = 3.dp).squircleClip(cornerRadius = 3.dp)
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
            .squircleBackground(color = Color.Black.copy(alpha = 0.5f), cornerRadius = 16.dp).squircleClip(cornerRadius = 16.dp)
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

@Composable
private fun LogoutButton(isLoggingOut: Boolean, onLogout: () -> Unit) {
    val strings = LocalAppStrings.current
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()

    val bgColor by animateColorAsState(
        if (hovered && !isLoggingOut) AppColors.error.copy(alpha = 0.14f) else Color.Transparent,
        tween(160),
        label = "logout_bg",
    )
    val iconAlpha by animateFloatAsState(if (isLoggingOut) 0f else 1f, tween(160), label = "logout_icon")
    val spinnerAlpha by animateFloatAsState(if (isLoggingOut) 1f else 0f, tween(160), label = "logout_spin")

    Box(
        Modifier
            .size(44.dp)
            .squircleClip(cornerRadius = 14.dp)
            .background(bgColor)
            .hoverable(inter)
            .tvFocusableClick(
                enabled = !isLoggingOut,
                shape = MizukiSquircleShape(14.dp),
                interactionSource = inter,
                onClick = onLogout,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Lucide.LogOut,
            contentDescription = strings.logout,
            tint = AppColors.error.copy(alpha = iconAlpha),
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
internal fun DownloadCountBadge(
    count: Int,
    modifier: Modifier = Modifier,
    badgeColor: Color = AppColors.accent,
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
    badgeColor: Color = AppColors.accent,
    modifier: Modifier = Modifier,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val reduceMotion = rememberMizukiReduceMotion()
    
    val bgAlpha by animateFloatAsState(
        targetValue = when {
            isActive -> 0.24f
            hovered -> 0.16f
            else -> 0.10f
        },
        animationSpec = MizukiOpenUiMotion.floatSpec(180, reduceMotion),
        label = "header_btn_bg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isActive) AppColors.accent else Color.White,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "header_btn_icon"
    )

    Box(
        modifier = modifier.size(44.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .squircleBackground(color = Color.White.copy(alpha = bgAlpha), cornerRadius = 14.dp)
                .squircleClip(cornerRadius = 14.dp)
                .hoverable(inter)
                .tvFocusableClick(shape = MizukiSquircleShape(14.dp), interactionSource = inter, onClick = onClick),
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
internal fun MobileTopBar(
    avatarUrl: String?,
    avatarFrameUrl: String? = null,
    avatarOuterFrameUrl: String? = null,
    insightsEntryEnabled: Boolean = false,
    onOpenInsights: () -> Unit = {},
    onDownloadClick: () -> Unit,
    onProfileClick: () -> Unit,
    onScheduleClick: () -> Unit = {},
    onAnnouncementsClick: () -> Unit = {},
    onGamesClick: () -> Unit = {},
    onAiChatClick: () -> Unit = {},
    onW2gClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    greeting: String? = null,
    chatUnreadCount: Int = 0,
    announcementUnreadCount: Int = 0,
    notificationItems: List<NotificationPreview> = emptyList(),
    hazeState: HazeState,
    /** 0 = fully clear over hero (no black strip); 1 = fully opaque frosted chrome. */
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
    // Badge on the top-bar Downloads icon.
    val finishedDownloadCount = remember(downloadTasks) {
        DownloadManager.countFinishedDownloads(downloadTasks)
    }
    val p = scrimProgress.coerceIn(0f, 1f)

    // Apple-style: translucent frosted surface that fades in as you scroll
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (p > 0.05f) {
                    Modifier
                        .background(Color.Black.copy(alpha = 0.60f * p))
                        .hazeEffect(
                            state = hazeState,
                            style = HazeStyle(
                                tints = listOf(HazeTint(Color(0xFF0A0B0F).copy(alpha = 0.70f * p))),
                                blurRadius = 52.dp,
                                noiseFactor = 0.012f,
                            )
                        )
                } else Modifier
            )
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
        val wide = maxWidth >= 960.dp
        val compactBar = maxWidth < 600.dp
        val navIconSize = if (compactBar) 36.dp else 44.dp
        val navGlyphSize = if (compactBar) 17.dp else 19.dp
        val avatarBoxSize = if (compactBar) 44.dp else 48.dp
        val avatarSize = if (compactBar) 40.dp else 44.dp
        val showInsightsInBar = insightsEntryEnabled && maxWidth >= 340.dp
        val actionCount = (if (!wide) 1 else 0) + (if (showInsightsInBar) 1 else 0) + 3
        val iconGap = if (compactBar) 4.dp else 6.dp
        val rowGap = if (compactBar) 8.dp else 12.dp
        val startPad = if (compactBar) 14.dp else 20.dp
        val endPad = if (compactBar) 12.dp else 14.dp
        val iconsWidth = navIconSize * actionCount + iconGap * (actionCount - 1).coerceAtLeast(0)
        val avatarLeadGap = if (compactBar) 0.dp else 4.dp
        val reserved = startPad + endPad + rowGap * 2 + iconsWidth + iconGap + avatarLeadGap + avatarBoxSize
        val logoMax = if (compactBar) (maxWidth - reserved).coerceIn(0.dp, 128.dp) else Dp.Unspecified
        val noticeMenuWidth = (maxWidth - 24.dp).coerceIn(240.dp, 340.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = startPad, end = endPad, top = if (compactBar) 8.dp else 10.dp, bottom = if (compactBar) 8.dp else 10.dp),
            horizontalArrangement = Arrangement.spacedBy(rowGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // ── Brand Logo (left) ──────────────────────────────────────────
            androidx.compose.foundation.Image(
                painter = painterResource(Res.drawable.logo_txt),
                contentDescription = "Mizuki",
                contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                modifier = Modifier
                    .height(if (compactBar) 18.dp else 20.dp)
                    .then(if (compactBar) Modifier.widthIn(max = logoMax) else Modifier)
                    .graphicsLayer { alpha = 0.90f + 0.10f * p },
            )

            if (wide && !greeting.isNullOrBlank()) {
                Text(
                    greeting,
                    color = AppColors.text.copy(alpha = 0.88f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 320.dp),
                )
            }

            Spacer(Modifier.weight(1f))

            if (wide) {
                Row(
                    modifier = Modifier
                        .widthIn(min = 180.dp, max = 280.dp)
                        .height(44.dp)
                        .clip(MizukiShape.Pill)
                        .background(
                            if (p > 0.35f) AppColors.surfaceVariant.copy(alpha = 0.92f)
                            else Color.White.copy(alpha = 0.12f)
                        )
                        .tvFocusableClick(shape = MizukiShape.Pill, onClick = onSearchClick)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        Lucide.Search,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(16.dp),
                    )
                    Text("Search anime", color = Color.White.copy(alpha = 0.68f), fontSize = 13.sp)
                }
            }

            // ── Action Icons (right) ───────────────────────────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(iconGap),
            ) {
                if (!wide) {
                    AppleNavIcon(
                        icon = Lucide.Search,
                        contentDescription = "Search",
                        buttonSize = navIconSize,
                        glyphSize = navGlyphSize,
                        onClick = onSearchClick,
                    )
                }
                // Mizuki Wrapped (only while the server enables it)
                if (showInsightsInBar) {
                    AppleNavIcon(
                        icon = Lucide.ChartLine,
                        contentDescription = "Mizuki Wrapped",
                        buttonSize = navIconSize,
                        glyphSize = navGlyphSize,
                        onClick = onOpenInsights,
                    )
                }

                // Notifications
                Box(contentAlignment = Alignment.TopEnd) {
                    AppleNavIcon(
                        icon = Lucide.Bell,
                        contentDescription = "Notifications",
                        isActive = notificationsExpanded,
                        buttonSize = navIconSize,
                        glyphSize = navGlyphSize,
                        onClick = { notificationsExpanded = !notificationsExpanded },
                    )
                    if (announcementUnreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .padding(top = if (compactBar) 5.dp else 8.dp, end = if (compactBar) 5.dp else 8.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(AppColors.accent)
                        )
                    }
                }

                // Notifications dropdown
                DropdownMenu(
                    expanded = notificationsExpanded,
                    onDismissRequest = { notificationsExpanded = false },
                    offset = DpOffset(x = navIconSize - noticeMenuWidth, y = 4.dp),
                    modifier = Modifier
                        .width(noticeMenuWidth)
                        .squircleClip(cornerRadius = 16.dp)
                        .background(AppColors.surface.copy(alpha = 0.96f))
                        .hazeEffect(
                            state = hazeState,
                            style = HazeStyle(
                                tints = listOf(HazeTint(AppColors.surface.copy(alpha = 0.80f))),
                                blurRadius = 40.dp,
                                noiseFactor = 0.01f,
                            )
                        ),
                ) {
                    NotificationsPopupContent(
                        items = notificationPreview,
                        categories = notificationCategories,
                        selectedCategory = selectedNotificationCategory,
                        onSelectCategory = { selectedNotificationCategory = it },
                        onViewAll = {
                            notificationsExpanded = false
                            onAnnouncementsClick()
                        },
                        onItemClick = { item ->
                            notificationsExpanded = false
                            item.onClick()
                        },
                    )
                }

                // Downloads (chat moved into the bottom bar) — badge mirrors finished jobs.
                Box(contentAlignment = Alignment.TopEnd) {
                    AppleNavIcon(
                        icon = Lucide.Download,
                        contentDescription = "Downloads",
                        buttonSize = navIconSize,
                        glyphSize = navGlyphSize,
                        onClick = onDownloadClick,
                    )
                    if (finishedDownloadCount > 0) {
                        Box(
                            modifier = Modifier
                                .padding(top = if (compactBar) 5.dp else 8.dp, end = if (compactBar) 5.dp else 8.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(AppColors.accent),
                        )
                    }
                }

                // Quick Actions trigger (hamburger menu)
                Box(modifier = Modifier.zIndex(2f)) {
                        AppleNavIcon(
                            icon = if (quickMenuExpanded) Lucide.X else Lucide.Menu,
                            contentDescription = if (quickMenuExpanded) "Close" else "Quick menu",
                            isActive = quickMenuExpanded,
                            buttonSize = navIconSize,
                            glyphSize = navGlyphSize,
                            onClick = { quickMenuExpanded = !quickMenuExpanded },
                        )

                        DropdownMenu(
                            expanded = quickMenuExpanded,
                            onDismissRequest = { quickMenuExpanded = false },
                            offset = DpOffset(x = (-160).dp, y = 4.dp),
                            modifier = Modifier
                                .width(220.dp)
                                .squircleClip(cornerRadius = 16.dp)
                                .background(AppColors.surface.copy(alpha = 0.96f))
                                .hazeEffect(
                                    state = hazeState,
                                    style = HazeStyle(
                                        tints = listOf(HazeTint(AppColors.surface.copy(alpha = 0.80f))),
                                        blurRadius = 48.dp,
                                        noiseFactor = 0.015f,
                                    )
                                ),
                        ) {
                            Column {
                                if (insightsEntryEnabled && !showInsightsInBar) {
                                    QuickMenuRow(
                                        text = "Mizuki Wrapped",
                                        icon = Lucide.ChartLine,
                                        iconColor = AppColors.accent,
                                        showDivider = true,
                                        onClick = { quickMenuExpanded = false; onOpenInsights() },
                                    )
                                }
                                QuickMenuRow(
                                    text = "Surge AI",
                                    icon = Lucide.Sparkles,
                                    iconColor = AppColors.accent,
                                    showDivider = true,
                                    onClick = { quickMenuExpanded = false; onAiChatClick() },
                                )
                                QuickMenuRow(
                                    text = "Surge2Gether",
                                    icon = Lucide.Users,
                                    iconColor = AppColors.accent,
                                    showDivider = true,
                                    onClick = { quickMenuExpanded = false; onW2gClick() },
                                )
                                QuickMenuRow(
                                    text = "Games",
                                    icon = Lucide.Star,
                                    iconColor = AppColors.accent,
                                    showDivider = true,
                                    onClick = { quickMenuExpanded = false; onGamesClick() },
                                )
                                QuickMenuRow(
                                    text = "Schedule",
                                    icon = Lucide.Calendar,
                                    iconColor = AppColors.accent,
                                    showDivider = true,
                                    onClick = { quickMenuExpanded = false; onScheduleClick() },
                                )
                                QuickMenuRow(
                                    text = "Announcements",
                                    icon = Lucide.Bell,
                                    iconColor = AppColors.error,
                                    badgeCount = announcementUnreadCount,
                                    badgeColor = AppColors.error,
                                    showDivider = false,
                                    onClick = { quickMenuExpanded = false; onAnnouncementsClick() },
                                )
                            }
                        }
                }

                if (!compactBar) {
                    Spacer(Modifier.width(4.dp))
                }

                // Profile Avatar
                Box(
                    modifier = Modifier
                        .size(avatarBoxSize)
                        .tvFocusableClick(shape = CircleShape, onClick = onProfileClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(avatarSize)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        ProfileAvatar(
                            url = avatarUrl,
                            frameUrl = avatarFrameUrl,
                            outerFrameUrl = avatarOuterFrameUrl,
                            avatarSize = avatarSize,
                            contentDescription = "Profile",
                        )
                    }
                }
            }
        }
        }

    }
}

@Composable
private fun NotificationsPopupContent(
    items: List<NotificationPreview>,
    categories: List<String>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    onViewAll: () -> Unit,
    onItemClick: (NotificationPreview) -> Unit,
) {
    val unreadTotal = items.count { !it.isRead }
    val reduceMotion = rememberMizukiReduceMotion()
    val viewAllInteraction = remember { MutableInteractionSource() }
    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Notifications",
                color = AppColors.text,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.4).sp,
            )
            if (unreadTotal > 0) {
                Text(
                    "$unreadTotal new",
                    color = AppColors.onAccent,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .squircleBackground(color = AppColors.accent, cornerRadius = 999.dp)
                        .squircleClip(cornerRadius = 999.dp)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            Row(
                Modifier
                    .heightIn(min = 44.dp)
                    .mizukiPressFeedback(viewAllInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
                    .squircleClip(cornerRadius = 14.dp)
                    .hoverable(viewAllInteraction)
                    .tvFocusableClick(
                        shape = MizukiSquircleShape(14.dp),
                        interactionSource = viewAllInteraction,
                        onClick = onViewAll,
                    )
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("View all", color = AppColors.accent, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                Icon(Lucide.ArrowRight, null, tint = AppColors.accent, modifier = Modifier.size(14.dp))
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .squircleBackground(color = AppColors.text.copy(alpha = 0.06f), cornerRadius = 14.dp)
                .squircleClip(cornerRadius = 14.dp)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            categories.forEach { category ->
                val selected = selectedCategory == category
                val unread = items.count { it.category == category && !it.isRead }
                val tabInteraction = remember(category) { MutableInteractionSource() }
                Row(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .mizukiPressFeedback(tabInteraction, pressedScale = 0.97f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                        .squircleBackground(
                            color = if (selected) AppColors.accent else Color.Transparent,
                            cornerRadius = 11.dp,
                        )
                        .squircleClip(cornerRadius = 11.dp)
                        .hoverable(tabInteraction)
                        .tvFocusableClick(
                            shape = MizukiSquircleShape(11.dp),
                            interactionSource = tabInteraction,
                            onClick = { onSelectCategory(category) },
                        ),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        category,
                        color = if (selected) AppColors.onAccent else AppColors.textMuted,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                    if (unread > 0) {
                        Spacer(Modifier.width(5.dp))
                        Box(
                            Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (selected) AppColors.onAccent else AppColors.error)
                        )
                    }
                }
            }
        }

        val selectedItems = items.filter { it.category == selectedCategory }.take(6)
        Column(
            Modifier
                .heightIn(max = 340.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (selectedItems.isEmpty()) {
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        Modifier
                            .size(44.dp)
                            .squircleBackground(color = AppColors.text.copy(alpha = 0.06f), cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Lucide.Bell, null, tint = AppColors.textDim, modifier = Modifier.size(22.dp))
                    }
                    Text("You're all caught up", color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Nothing new in $selectedCategory", color = AppColors.textMuted, fontSize = 11.5.sp)
                }
            } else selectedItems.forEachIndexed { index, item ->
                val rowInteraction = remember(item.id) { MutableInteractionSource() }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .mizukiCardEntrance(index = index, key = item.id ?: index, reduceMotion = reduceMotion)
                        .mizukiPressFeedback(rowInteraction, pressedScale = 0.985f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                        .squircleBackground(
                            color = if (item.isRead) AppColors.text.copy(alpha = 0.03f)
                            else AppColors.accent.copy(alpha = 0.10f),
                            cornerRadius = 14.dp,
                        )
                        .squircleClip(cornerRadius = 14.dp)
                        .hoverable(rowInteraction)
                        .tvFocusableClick(
                            shape = MizukiSquircleShape(14.dp),
                            interactionSource = rowInteraction,
                            onClick = { onItemClick(item) },
                        )
                        .padding(10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val img = item.imageUrl?.takeIf { it.isNotBlank() }
                    Box(
                        Modifier
                            .size(width = 40.dp, height = 54.dp)
                            .squircleClip(cornerRadius = 8.dp)
                            .background(AppColors.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (img != null) {
                            AsyncImage(
                                model = img,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Icon(Lucide.Bell, null, tint = AppColors.textDim, modifier = Modifier.size(18.dp))
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                item.title.ifBlank { "Notification" },
                                color = AppColors.text.copy(alpha = if (item.isRead) 0.75f else 1f),
                                fontSize = 13.sp,
                                fontWeight = if (item.isRead) FontWeight.Medium else FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (!item.isRead) {
                                Box(Modifier.size(7.dp).clip(CircleShape).background(AppColors.accent))
                            }
                        }
                        Text(
                            item.body,
                            color = AppColors.textMuted,
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppleNavIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    isActive: Boolean = false,
    buttonSize: Dp = 44.dp,
    glyphSize: Dp = 19.dp,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val bgAlpha by animateFloatAsState(
        targetValue = when {
            isActive -> 0.12f
            isPressed || isHovered -> 0.08f
            else -> 0f
        },
        animationSpec = tween(160),
        label = "nav_icon_bg",
    )
    val iconAlpha by animateFloatAsState(
        targetValue = if (isActive) 1f else if (isPressed || isHovered) 0.95f else 0.75f,
        animationSpec = tween(160),
        label = "nav_icon_alpha",
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessHigh),
        label = "nav_icon_scale",
    )

    Box(
        modifier = Modifier
            .size(buttonSize)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(
                if (isActive) AppColors.accent
                else Color.White.copy(alpha = 0.12f + bgAlpha)
            )
            .hoverable(interactionSource)
            .tvFocusableClick(
                shape = CircleShape,
                interactionSource = interactionSource,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = (if (isActive) AppColors.onAccent else Color.White).copy(alpha = iconAlpha),
            modifier = Modifier.size(glyphSize),
        )
    }
}




/** Quick menu row: label left, icon right, 44dp height */
@Composable
private fun QuickMenuRow(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    showDivider: Boolean,
    badgeCount: Int = 0,
    badgeColor: Color = AppColors.accent,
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
                    if (hovered) AppColors.text.copy(alpha = 0.08f)
                    else Color.Transparent
                )
                .hoverable(inter)
                .tvFocusableClick(
                    shape = MizukiSquircleShape(12.dp),
                    interactionSource = inter,
                    onClick = onClick,
                )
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
                    color = AppColors.text,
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
            Spacer(Modifier.height(4.dp))
        }
    }
}

// Keep old QuickMenuItem for compatibility
@Composable
private fun QuickMenuItem(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBg: Brush = Brush.linearGradient(listOf(AppColors.text.copy(alpha = 0.14f), AppColors.text.copy(alpha = 0.08f))),
    badgeCount: Int = 0,
    badgeColor: Color = AppColors.accent,
    isGradientIcon: Boolean = false,
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bgAlpha by animateFloatAsState(if (hovered) 0.10f else 0f, tween(160), label = "quick_item_bg")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .squircleClip(cornerRadius = 14.dp)
            .background(AppColors.text.copy(alpha = bgAlpha))
            .hoverable(inter)
            .tvFocusableClick(
                shape = MizukiSquircleShape(14.dp),
                interactionSource = inter,
                onClick = onClick,
            )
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
                    .squircleClip(cornerRadius = 10.dp)
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AppColors.text,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = text,
                color = AppColors.text.copy(alpha = 0.95f),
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

// ── Utility ────────────────────────────────────────────────────────────────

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
                        compact = state.continueWatching.isNotEmpty(),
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
        val first = rawName?.split(" ", limit = 2)?.firstOrNull()?.takeIf { it.isNotBlank() } ?: rawName
        item(key = "neo-greeting") {
            Text(
                homeGreetingNow(first),
                color = AppColors.text.copy(alpha = 0.85f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            )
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
            item(key = "neo-trending-row") {
                TopRankedAnimeSection(
                    title = "Trending This Week",
                    items = state.trendingWeek,
                    onItemClick = { onAnimeClick(it.activeSlug) },
                    showScore = showScore,
                )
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
        item(key = "neo-bottom-spacer") { Spacer(Modifier.height(LocalNavDockLayout.current.contentClearance)) }
    }
}

@Composable
private fun NeoHero(
    item: AnimeItem,
    compact: Boolean = false,
    onWatch: () -> Unit,
    onInfo: () -> Unit
) {
    val img = item.bannerUrl?.takeIf { it.isNotBlank() } ?: item.imageUrl.takeIf { it.isNotBlank() } ?: ""
    val model = if (img.isBlank()) null else if (img.startsWith("http")) img else com.r3ap3redit.anisurgex.data.services.ProjectRMirrors.posterUrl(img)

    // Inset artwork card with a floating glass info panel (distinct from the full-bleed hero layouts).
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 84.dp, start = 16.dp, end = 16.dp)
            .height(if (compact) 300.dp else 400.dp)
            .squircleClip(cornerRadius = 28.dp)
    ) {
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = item.resolveDisplayTitle(),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(Modifier.fillMaxSize().background(AppColors.surfaceVariant))
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.35f to Color.Transparent,
                        1f to Color.Black.copy(0.7f),
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp)
                .fillMaxWidth()
                .squircleClip(cornerRadius = 20.dp)
                .background(AppColors.surface)
                .padding(16.dp)
        ) {
            Text(
                item.resolveDisplayTitle(),
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 28.sp,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                item.malScore?.takeIf { it > 0 }?.let {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .squircleBackground(color = AppColors.accent.copy(alpha = 0.20f), cornerRadius = 8.dp).squircleClip(cornerRadius = 8.dp)
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Icon(Lucide.Star, null, tint = AppColors.accent, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(formatFloat(it.toDouble(), 1), color = AppColors.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Text(
                    listOfNotNull(item.year?.toString(), item.status).joinToString(" • "),
                    color = Color.White.copy(0.75f),
                    fontSize = 12.5.sp
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                val watchInter = remember { MutableInteractionSource() }
                val infoInter = remember { MutableInteractionSource() }
                val neoReduceMotion = rememberMizukiReduceMotion()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .mizukiPressFeedback(watchInter, pressedScale = 0.95f, hoveredScale = 1.03f, reduceMotion = neoReduceMotion)
                        .clip(MizukiShape.Pill)
                        .background(AppColors.accent)
                        .hoverable(watchInter)
                        .tvFocusableClick(
                            shape = MizukiShape.Pill,
                            interactionSource = watchInter,
                            onClick = onWatch,
                        ),
                ) {
                    Icon(Lucide.Play, null, tint = AppColors.onAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Watch Now", color = AppColors.onAccent, fontWeight = FontWeight.Black)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .mizukiPressFeedback(infoInter, pressedScale = 0.95f, hoveredScale = 1.02f, reduceMotion = neoReduceMotion)
                        .squircleClip(cornerRadius = 14.dp)
                        .background(AppColors.surfaceVariant)
                        .hoverable(infoInter)
                        .tvFocusableClick(
                            shape = MizukiSquircleShape(14.dp),
                            interactionSource = infoInter,
                            onClick = onInfo,
                        ),
                ) {
                    Icon(Lucide.Info, null, tint = AppColors.text, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("More Info", color = AppColors.text, fontWeight = FontWeight.SemiBold)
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
        Column {
            Box(
                Modifier
                    .width(28.dp)
                    .height(3.dp)
                    .squircleClip(cornerRadius = 2.dp)
                    .background(Brush.horizontalGradient(listOf(AppColors.accent, AppColors.accent)))
            )
            Spacer(Modifier.height(6.dp))
            Text(title, color = AppColors.text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.4).sp)
        }
        if (onMore != null) MizukiSeeAllPill(onMore)
    }
}
