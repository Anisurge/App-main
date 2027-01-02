package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Scaffold
import com.r3ap3redit.anisurgex.ui.SnackbarHostState
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.composables.icons.lucide.Bell
import com.composables.icons.lucide.Bug
import com.composables.icons.lucide.Folder
import com.composables.icons.lucide.History
import com.composables.icons.lucide.Info
import com.composables.icons.lucide.LayoutDashboard
import com.composables.icons.lucide.Link
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.MessagesSquare
import com.composables.icons.lucide.MonitorSmartphone
import com.composables.icons.lucide.Palette
import com.composables.icons.lucide.Puzzle
import com.composables.icons.lucide.RefreshCw
import com.composables.icons.lucide.Server
import com.composables.icons.lucide.Settings
import com.composables.icons.lucide.Shield
import com.composables.icons.lucide.ShoppingBag
import com.composables.icons.lucide.SlidersHorizontal
import com.composables.icons.lucide.Star
import com.composables.icons.lucide.Trophy
import com.composables.icons.lucide.User
import com.r3ap3redit.anisurgex.i18n.AppStrings
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.DiscordLoginDialog
import com.r3ap3redit.anisurgex.platform.openUrl
import com.r3ap3redit.anisurgex.platform.rememberProfileImagePicker
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.AppToastHost
import com.r3ap3redit.anisurgex.ui.AppToastKind
import com.r3ap3redit.anisurgex.ui.ConfirmDialog
import com.r3ap3redit.anisurgex.ui.showAppToast
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

/** Stable accent colours so each settings destination keeps its own anime-badge identity. */
private fun settingsIconColor(tab: SettingsTab): Color = when (tab) {
    is SettingsTab.Profile -> Color(0xFF8B5CF6)
    is SettingsTab.Shop -> Color(0xFFEC4899)
    is SettingsTab.Berries -> Color(0xFFF59E0B)
    is SettingsTab.Level -> Color(0xFFEAB308)
    is SettingsTab.Servers -> Color(0xFF3B82F6)
    is SettingsTab.Extensions -> Color(0xFF06B6D4)
    is SettingsTab.Preferences -> Color(0xFFA855F7)
    is SettingsTab.Appearance -> Color(0xFF6366F1)
    is SettingsTab.Sync -> Color(0xFF14B8A6)
    is SettingsTab.Backup -> Color(0xFF0EA5E9)
    is SettingsTab.Discord -> Color(0xFF5865F2)
    is SettingsTab.Community -> Color(0xFFF43F5E)
    is SettingsTab.Storage -> Color(0xFF64748B)
    is SettingsTab.Status -> Color(0xFF22C55E)
    is SettingsTab.Sessions -> Color(0xFF0EA5E9)
    is SettingsTab.Security -> Color(0xFFEF4444)
    is SettingsTab.Notifications -> Color(0xFFF97316)
    is SettingsTab.Developer -> Color(0xFF94A3B8)
    is SettingsTab.Connect -> Color(0xFF8B5CF6)
}

private fun settingsNavSubtitle(tab: SettingsTab): String = when (tab) {
    is SettingsTab.Profile -> "Account, photo, frames"
    is SettingsTab.Shop -> "Frames and stickers"
    is SettingsTab.Berries -> "Balance, claim, redeem"
    is SettingsTab.Level -> "XP, ranks, perks"
    is SettingsTab.Servers -> "Stream source order"
    is SettingsTab.Extensions -> "Third-party sources"
    is SettingsTab.Preferences -> "Playback and language"
    is SettingsTab.Appearance -> "Theme and layout"
    is SettingsTab.Sync -> "MAL and AniList"
    is SettingsTab.Backup -> "Export and restore"
    is SettingsTab.Discord -> "RPC and channel"
    is SettingsTab.Community -> "Posts and leaderboard"
    is SettingsTab.Storage -> "Downloads and cache"
    is SettingsTab.Status -> "Service health"
    is SettingsTab.Sessions -> "Signed-in devices"
    is SettingsTab.Security -> "Lock and 2FA"
    is SettingsTab.Notifications -> "Episode alerts"
    is SettingsTab.Developer -> "Debug capture"
    is SettingsTab.Connect -> "Linked accounts"
}

/** Stable AnimatedContent key so detail tab survives until the exit transition finishes. */
private sealed class MobileSettingsTarget {
    data object List : MobileSettingsTarget()
    data object Account : MobileSettingsTarget()
    data class Detail(val tab: SettingsTab) : MobileSettingsTarget()
}

// ── Main Screen ─────────────────────────────────────────────────────────────────
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onLogout: () -> Unit,
    onRefresh: () -> Unit = {},
    isLoggingOut: Boolean = false,
    initialTab: SettingsTab? = null,
    onExit: () -> Unit = {},
    onOpenHomeLayout: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val strings = LocalAppStrings.current
    val snackbarHostState = remember { SnackbarHostState() }
    val uriHandler = LocalUriHandler.current
    val reduceMotion = rememberSettingsReduceMotion()
    var selectedTab by remember { mutableStateOf<SettingsTab>(SettingsTab.Profile) }
    var showSettingsSearch by remember { mutableStateOf(false) }
    var highlightedSearchEntry by remember { mutableStateOf<SettingsSearchEntry?>(null) }
    val hubScrollState = rememberScrollState()

    LaunchedEffect(initialTab) {
        if (initialTab != null) {
            selectedTab = initialTab
        }
    }

    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showAppToast(
                message = localizedSettingsMessage(it, strings),
                kind = AppToastKind.Error,
            )
            viewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showAppToast(
                message = localizedSettingsMessage(it, strings),
                kind = AppToastKind.Success,
            )
            viewModel.clearMessages()
            if (it.contains("Password", ignoreCase = true) ||
                it.contains("Profile", ignoreCase = true)
            ) {
                onRefresh()
            }
        }
    }

    LaunchedEffect(selectedTab) {
        viewModel.onTabSelected(selectedTab)
    }

    val navItems = buildList {
        fun item(tab: SettingsTab, label: String, icon: ImageVector, useBeli: Boolean = false) =
            SettingsNavItem(
                tab = tab,
                label = label,
                icon = icon,
                useBeliIcon = useBeli,
                accent = settingsIconColor(tab),
                subtitle = settingsNavSubtitle(tab),
            )
        add(item(SettingsTab.Profile, strings.profile, Lucide.User))
        add(item(SettingsTab.Shop, "Store", Lucide.ShoppingBag))
        add(item(SettingsTab.Berries, "Berries", Lucide.Star, useBeli = true))
        add(item(SettingsTab.Level, "Level", Lucide.Trophy))
        add(item(SettingsTab.Servers, strings.servers, Lucide.Server))
        add(item(SettingsTab.Extensions, "Extensions", Lucide.Puzzle))
        add(item(SettingsTab.Preferences, strings.preferences, Lucide.SlidersHorizontal))
        add(item(SettingsTab.Appearance, strings.appearance, Lucide.Palette))
        add(item(SettingsTab.Sync, strings.sync, Lucide.RefreshCw))
        add(item(SettingsTab.Backup, "Backup & Restore", Lucide.History))
        add(item(SettingsTab.Connect, "Linked Accounts", Lucide.Link))
        add(item(SettingsTab.Discord, "Discord", Lucide.MessagesSquare))
        add(item(SettingsTab.Storage, strings.storage, Lucide.Folder))
        add(item(SettingsTab.Status, "Status", Lucide.Info))
        add(item(SettingsTab.Sessions, strings.sessions, Lucide.MonitorSmartphone))
        add(item(SettingsTab.Security, "Security", Lucide.Shield))
        add(item(SettingsTab.Notifications, strings.notifications, Lucide.Bell))
        add(item(SettingsTab.Developer, "Developer", Lucide.Bug))
    }

    Scaffold(
        snackbarHost = {
            AppToastHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = settingsBottomClearance()),
            )
        },
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.backgroundGradient)
                .padding(padding),
        ) {
            val isLargeScreen = maxWidth >= 900.dp
            val isUltraWide = maxWidth >= 1400.dp

            if (isLargeScreen) {
                val isDashboard = selectedTab is SettingsTab.Profile && !uiState.showProfileAccount

                val currentNavItem = if (uiState.showProfileAccount) {
                    SettingsNavItem(
                        tab = SettingsTab.Profile,
                        label = "Account",
                        icon = Lucide.User,
                        subtitle = "Photo, username, and security",
                    )
                } else {
                    navItems.find { it.tab == selectedTab }
                }

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AppColors.backgroundGradient)
                        .statusBarsPadding(),
                ) {
                    DesktopSettingsDirectory(
                        navItems = navItems,
                        uiState = uiState,
                        selectedTab = selectedTab,
                        showAccount = uiState.showProfileAccount,
                        onItemClick = { tab ->
                            selectedTab = tab
                            viewModel.onTabSelected(tab)
                            viewModel.closeProfileAccount()
                        },
                        onOverviewClick = {
                            selectedTab = SettingsTab.Profile
                            viewModel.onTabSelected(SettingsTab.Profile)
                            viewModel.closeProfileAccount()
                        },
                        onProfileClick = {
                            selectedTab = SettingsTab.Profile
                            viewModel.onTabSelected(SettingsTab.Profile)
                            viewModel.openProfileAccount()
                        },
                        onSearchClick = { showSettingsSearch = true },
                        onBuyPremium = { viewModel.startPremiumCheckout(uriHandler::openUri) },
                        onLogout = onLogout,
                        isLoggingOut = isLoggingOut,
                        modifier = Modifier.width(if (isUltraWide) 336.dp else 304.dp),
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
                            .squircleBackground(color = AppColors.surface.copy(alpha = 0.42f), cornerRadius = 24.dp)
                            .squircleClip(cornerRadius = 24.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = if (isUltraWide) 36.dp else 28.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (uiState.showProfileAccount) {
                                SettingsBackButton(
                                    onClick = { viewModel.closeProfileAccount() },
                                    contentDescription = "Back to overview",
                                    modifier = Modifier.padding(end = 12.dp),
                                )
                            }
                            val headerAccent = if (isDashboard) Color(0xFF8B5CF6) else currentNavItem?.iconColor ?: AppColors.accent
                            Box(
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .size(38.dp)
                                    .squircleBackground(color = headerAccent.copy(alpha = 0.16f), cornerRadius = 12.dp)
                                    .squircleClip(cornerRadius = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    if (isDashboard) Lucide.LayoutDashboard else currentNavItem?.icon ?: Lucide.Settings,
                                    contentDescription = null,
                                    tint = headerAccent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = if (isDashboard) {
                                        "Overview"
                                    } else {
                                        currentNavItem?.label ?: "Settings"
                                    },
                                    color = AppColors.text,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = (-0.4).sp,
                                )
                                Text(
                                    text = if (isDashboard) {
                                        "Account, playback, and app"
                                    } else {
                                        currentNavItem?.detailSubtitle ?: "Configuration and options"
                                    },
                                    color = AppColors.textMuted,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                            }
                            val userCoins = uiState.userProfile?.coins ?: 0
                            val berriesInteraction = remember { MutableInteractionSource() }
                            val berriesHovered by berriesInteraction.collectIsHoveredAsState()
                            val berriesBg by animateColorAsState(
                                targetValue = if (berriesHovered) AppColors.surfaceVariant else AppColors.surface,
                                animationSpec = SettingsMotion.colorSpec(reduceMotion),
                                label = "desktopBerriesPillBg",
                            )
                            Row(
                                modifier = Modifier
                                    .settingsPressFeedback(
                                        interactionSource = berriesInteraction,
                                        pressedScale = 0.95f,
                                        hoveredScale = 1.02f,
                                        reduceMotion = reduceMotion,
                                    )
                                    .squircleBackground(color = berriesBg, cornerRadius = 999.dp)
                                    .squircleClip(cornerRadius = 999.dp)
                                    .hoverable(berriesInteraction)
                                    .clickable(
                                        interactionSource = berriesInteraction,
                                        indication = null,
                                    ) {
                                        selectedTab = SettingsTab.Berries
                                        viewModel.onTabSelected(SettingsTab.Berries)
                                        viewModel.closeProfileAccount()
                                    }
                                    .heightIn(min = 44.dp)
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Text("฿", color = Color(0xFFE8C07A), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("$userCoins", color = AppColors.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            AnimatedContent(
                                targetState = selectedTab to uiState.showProfileAccount,
                                transitionSpec = {
                                    val (initialTabState, initialShowAccount) = initialState
                                    val (targetTabState, targetShowAccount) = targetState
                                    settingsDesktopTabTransition(
                                        initialIndex = settingsTabOrderIndex(initialTabState, initialShowAccount),
                                        targetIndex = settingsTabOrderIndex(targetTabState, targetShowAccount),
                                        reduceMotion = reduceMotion,
                                    )
                                },
                                label = "settings_destination",
                                modifier = Modifier.fillMaxSize(),
                            ) { (tab, _) ->
                                val fillsPane = tab is SettingsTab.Shop || tab is SettingsTab.Extensions
                                val pageScroll = remember(tab, uiState.showProfileAccount) { ScrollState(0) }
                                LaunchedEffect(tab, uiState.showProfileAccount) {
                                    pageScroll.scrollTo(0)
                                }
                                Column(
                                    modifier = Modifier
                                        .widthIn(max = 980.dp)
                                        .fillMaxWidth()
                                        .then(if (fillsPane) Modifier.fillMaxSize() else Modifier.fillMaxSize().verticalScroll(pageScroll))
                                        .padding(
                                            start = if (isUltraWide) 36.dp else 28.dp,
                                            end = if (isUltraWide) 36.dp else 28.dp,
                                            top = 4.dp,
                                            bottom = if (fillsPane) 0.dp else settingsBottomClearance(),
                                        ),
                                    horizontalAlignment = Alignment.Start,
                                ) {
                                    highlightedSearchEntry?.takeIf { it.tab == tab }?.let { entry ->
                                        SettingsSearchHighlight(
                                            entry = entry,
                                            onDismiss = { highlightedSearchEntry = null },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                        )
                                    }
                                    SettingsContent(
                                        selectedTab = tab,
                                        uiState = uiState,
                                        navItems = navItems,
                                        onLogout = onLogout,
                                        viewModel = viewModel,
                                        onOpenHomeLayout = onOpenHomeLayout,
                                        isLoggingOut = isLoggingOut,
                                        onTabSelect = { next ->
                                            selectedTab = next
                                            viewModel.onTabSelected(next)
                                        },
                                        modifier = if (fillsPane) Modifier.fillMaxSize() else Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                val showProfileAccount = uiState.showProfileAccount
                val showDetail = uiState.mobileSettingsDetailTab
                val mobileTarget = when {
                    showProfileAccount -> MobileSettingsTarget.Account
                    showDetail != null -> MobileSettingsTarget.Detail(showDetail)
                    else -> MobileSettingsTarget.List
                }

                AnimatedContent(
                    targetState = mobileTarget,
                    transitionSpec = {
                        settingsMobileStackTransition(
                            forward = targetState !is MobileSettingsTarget.List,
                            reduceMotion = reduceMotion,
                        )
                    },
                    label = "mobile_settings",
                ) { screen ->
                    when (screen) {
                        MobileSettingsTarget.Account -> MobileProfileAccountDetail(
                            uiState = uiState,
                            viewModel = viewModel,
                            onBack = { viewModel.closeProfileAccount() },
                        )

                        is MobileSettingsTarget.Detail -> MobileSettingsDetail(
                            tab = screen.tab,
                            navItems = navItems,
                            uiState = uiState,
                            onBack = { viewModel.closeMobileSettingsDetail() },
                            onLogout = onLogout,
                            viewModel = viewModel,
                            onOpenHomeLayout = onOpenHomeLayout,
                        )

                        MobileSettingsTarget.List -> MobileSettingsHub(
                            navItems = navItems,
                            uiState = uiState,
                            onLogout = onLogout,
                            isLoggingOut = isLoggingOut,
                            onBuyPremium = { viewModel.startPremiumCheckout(uriHandler::openUri) },
                            onRetry = { viewModel.refresh() },
                            onProfileClick = { viewModel.openProfileAccount() },
                            onSearchClick = { showSettingsSearch = true },
                            onItemClick = {
                                viewModel.openMobileSettingsDetail(it)
                                viewModel.onTabSelected(it)
                            },
                            hubScroll = hubScrollState,
                        )
                    }
                }
            }
            if (!isLargeScreen) {
                highlightedSearchEntry?.let { entry ->
                    SettingsSearchHighlight(
                        entry = entry,
                        onDismiss = { highlightedSearchEntry = null },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 62.dp, start = 16.dp, end = 16.dp)
                            .zIndex(4f),
                    )
                }
            }
        }

        if (showSettingsSearch) {
            SettingsSearchDialog(
                onDismiss = { showSettingsSearch = false },
                onSelect = { entry ->
                    showSettingsSearch = false
                    highlightedSearchEntry = entry
                    selectedTab = entry.tab
                    viewModel.onTabSelected(entry.tab)
                    if (entry.tab == SettingsTab.Profile) {
                        viewModel.openProfileAccount()
                    } else {
                        viewModel.openMobileSettingsDetail(entry.tab)
                    }
                },
            )
        }

        if (uiState.showClearCacheConfirm) {
            ConfirmDialog(
                title = strings.clearFontCache,
                message = strings.clearFontCacheMessage,
                confirmLabel = strings.clear,
                onConfirm = {
                    viewModel.setShowClearCacheConfirm(false)
                    viewModel.clearFontCache()
                },
                onDismiss = { viewModel.setShowClearCacheConfirm(false) },
            )
        }

        uiState.deleteAnimeId?.let { animeId ->
            ConfirmDialog(
                title = strings.deleteDownloads,
                message = strings.deleteDownloadsMessage(uiState.deleteAnimeTitle ?: strings.thisAnime),
                confirmLabel = strings.delete,
                onConfirm = {
                    viewModel.setDeleteAnime(null, null)
                    viewModel.deleteAnimeDownloads(animeId)
                },
                onDismiss = { viewModel.setDeleteAnime(null, null) },
            )
        }
    }
}

private fun localizedSettingsMessage(message: String, strings: AppStrings): String = when (message) {
    "Settings saved successfully" -> strings.preferencesSavedSuccessfully
    "Failed to save settings" -> strings.failedToSavePreferences
    "Failed to load settings" -> strings.failedToLoadPreferences
    "Failed to load user profile" -> strings.failedToLoadUserProfile
    "Server priority saved" -> strings.serverPrioritySaved
    "Reset to default priority" -> strings.resetToDefaultPriority
    else -> message
}

// ── Mobile Settings Detail ─────────────────────────────────────────────────────
@Composable
private fun MobileSettingsDetail(
    tab: SettingsTab,
    navItems: List<SettingsNavItem>,
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    viewModel: SettingsViewModel,
    onOpenHomeLayout: () -> Unit,
) {
    val navItem = navItems.find { it.tab == tab }
    val uriHandler = LocalUriHandler.current
    val pickPfp = rememberProfileImagePicker(viewModel::onCustomPfpPicked, viewModel::uploadCustomPfp)
    val isShopTab = tab is SettingsTab.Shop
    val isExtensionsTab = tab is SettingsTab.Extensions
    var exSortDialog by remember { mutableStateOf(false) }
    var exRuntimeDialog by remember { mutableStateOf(false) }
    var exRepoDialog by remember { mutableStateOf(false) }

    val detailScrollState = rememberScrollState()

    LaunchedEffect(tab) {
        detailScrollState.scrollTo(0)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(AppColors.backgroundGradient),
    ) {
        IosPageHeader(
            title = navItem?.label ?: "",
            subtitle = navItem?.tab?.let { settingsNavSubtitle(it) } ?: "",
            icon = navItem?.icon ?: Lucide.Settings,
            useBeliIcon = navItem?.useBeliIcon ?: false,
            iconColor = navItem?.tab?.let { settingsIconColor(it) } ?: AppColors.accent,
            onBack = onBack,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(
                    if (!isShopTab && !isExtensionsTab) Modifier.verticalScroll(detailScrollState) else Modifier,
                )
                .padding(horizontal = if (isExtensionsTab) 0.dp else 16.dp)
                .padding(top = 8.dp, bottom = if (isShopTab || isExtensionsTab) 0.dp else settingsBottomClearance()),
        ) {
            when (tab) {
                is SettingsTab.Profile -> MobileProfileContent(
                    uiState = uiState,
                    onRetry = { viewModel.refresh() },
                    onPickCustomPfp = pickPfp,
                    onEquipFrame = viewModel::equipShopFrame,
                    onEditProfile = viewModel::openProfileAccount,
                    onTabSelect = viewModel::onTabSelected,
                )

                is SettingsTab.Shop -> ShopSettingsTab(
                    uiState = uiState,
                    onRefresh = viewModel::loadShop,
                    onLoadMore = viewModel::loadMoreShop,
                    onKindChange = viewModel::setShopKind,
                    onPurchase = viewModel::purchaseShopItem,
                    modifier = Modifier.fillMaxSize(),
                    showPageHeader = false,
                )

                is SettingsTab.Berries -> BerriesSettingsTab(
                    uiState = uiState,
                    onCodeChange = viewModel::setRedeemCodeDraft,
                    onRedeem = viewModel::redeemShopCode,
                    onClaimDaily = viewModel::claimDailyReward,
                    onBuyPremium = { viewModel.startBerryPurchase(uriHandler::openUri) },
                    onBuyPremiumTrial = viewModel::buyPremiumTrial,
                    onBuyWallpaperTrial = viewModel::buyWallpaperTrial,
                    onSaveStreak = viewModel::saveLoginStreak,
                    onRestoreStreak = viewModel::restoreLoginStreak,
                    onGiftUsernameChange = viewModel::setGiftUsernameDraft,
                    onGiftKindChange = viewModel::setGiftKind,
                    onGiftItem = viewModel::giftShopItem,
                    showPageHeader = false,
                )

                is SettingsTab.Level -> LevelSettingsTab(
                    uiState = uiState,
                    onClearClaimResult = viewModel::clearLevelClaimResult,
                    onRefresh = { viewModel.onTabSelected(SettingsTab.Level) },
                    onSaveNameColor = viewModel::saveNameColor,
                    showPageHeader = false,
                )

                is SettingsTab.Preferences -> PreferencesTab(
                    uiState = uiState,
                    onAutoPlayChange = viewModel::setAutoPlay,
                    onAutoNextChange = viewModel::setAutoNext,
                    onSkipIntroChange = viewModel::setSkipIntro,
                    onSkipOutroChange = viewModel::setSkipOutro,
                    onIncludeHentaiChange = viewModel::setIncludeHentai,
                    onDefaultLangChange = viewModel::setDefaultLang,
                    onRememberAudioLangChange = viewModel::setRememberAudioLang,
                    onSyncPercentageChange = viewModel::setSyncPercentage,
                    onSubtitleSizeChange = viewModel::setSubtitleSize,
                    onDownloadPathChange = viewModel::setDownloadPath,
                    onAppLocaleChange = viewModel::setAppLocale,
                    onPlayerEnhancementsChange = viewModel::setPlayerEnhancements,
                    onResetPlayerEnhancements = viewModel::resetPlayerEnhancements,
                    onPlayerUtilitiesChange = viewModel::setPlayerUtilities,
                    onSave = viewModel::saveSettings,
                    onShareNowPlayingChange = viewModel::setShareNowPlaying,
                    onRotateNowPlayingKey = viewModel::rotateNowPlayingKey,
                )

                is SettingsTab.Appearance -> AppearanceTab(
                    uiState = uiState,
                    onFloatingBottomNavChange = viewModel::setFloatingBottomNav,
                    onLiquidGlassBottomNavChange = viewModel::setLiquidGlassBottomNav,
                    onQuickActionMenuChange = viewModel::setQuickActionMenu,
                    onPreferRomajiAnimeTitlesChange = viewModel::setPreferRomajiAnimeTitles,
                    onShowFullAnimeTitlesChange = viewModel::setShowFullAnimeTitles,
                    onThemeSelected = viewModel::setThemeId,
                    onOpenHomeLayout = onOpenHomeLayout,
                    onCompactCardsChange = viewModel::setCompactCards,
                    onShowScoreBadgesChange = viewModel::setShowScoreBadges,
                    onSeasonalEffectsChange = viewModel::setSeasonalEffects,
                    onHomeDesignChange = viewModel::setHomeDesign,
                    showPageHeader = false,
                )

                is SettingsTab.Sync -> SyncTab(
                    uiState = uiState,
                    onConnectMal = { viewModel.connectMal { url -> openUrl(url) } },
                    onDisconnectMal = viewModel::disconnectMal,
                    onConnectAnilist = { viewModel.connectAnilist { url -> openUrl(url) } },
                    onDisconnectAnilist = viewModel::disconnectAnilist,
                    onImportFromMAL = viewModel::importLibraryFromMal,
                    onImportFromAniList = viewModel::importLibraryFromAniList,
                    onSyncToMAL = viewModel::syncAllToMAL,
                    onSyncToAniList = viewModel::syncAllToAniList,
                    onAutoSyncChange = viewModel::setTrackerAutoSync,
                    showPageHeader = false,
                )

                is SettingsTab.Backup -> BackupTab(
                    uiState = uiState,
                    onCreateBackup = viewModel::createBackup,
                    onRestoreBackup = viewModel::restoreBackup,
                    onBackupError = viewModel::reportBackupError,
                    showPageHeader = false,
                )

                is SettingsTab.Connect -> ConnectTab(
                    uiState = uiState,
                    onConnectReanime = viewModel::connectReanime,
                    onDisconnectReanime = viewModel::disconnectReanime,
                    onConnectDiscord = { viewModel.connectDiscordAccount { url -> openUrl(url) } },
                    onDisconnectDiscord = viewModel::disconnectDiscordAccount,
                    onRefreshProfile = viewModel::loadUserProfile,
                    onImportReanime = viewModel::importLibraryFromReanime,
                    onExportReanime = viewModel::exportLibraryToReanime,
                    onConnectLunar = { viewModel.connectLunar { url -> openUrl(url) } },
                    onDisconnectLunar = viewModel::disconnectLunar,
                    onImportLunar = viewModel::importLibraryFromLunar,
                    onExportLunar = viewModel::exportLibraryToLunar,
                )

                is SettingsTab.Discord -> {
                    DiscordRichPresenceTab(
                        uiState = uiState,
                        onConnect = { viewModel.setDiscordRichPresence(true) },
                        onDisconnect = { viewModel.setDiscordRichPresence(false) },
                        onStartLogin = viewModel::startDiscordLogin,
                        onRefreshConnection = viewModel::refreshDiscordConnection,
                        onConnectDiscordChannel = { viewModel.connectDiscordAccount { url -> openUrl(url) } },
                        onDisconnectDiscordChannel = viewModel::disconnectDiscordAccount,
                    )
                    if (uiState.showDiscordLoginDialog) {
                        DiscordLoginDialog(
                            onDismiss = viewModel::dismissDiscordLogin,
                            onToken = {
                                viewModel.dismissDiscordLogin()
                                viewModel.saveDiscordToken(it)
                            },
                        )
                    }
                }

                is SettingsTab.Community -> SettingsComingSoon(Modifier.fillMaxSize())

                is SettingsTab.Storage -> StorageTab(
                    uiState = uiState,
                    onRefresh = viewModel::loadStorageInfo,
                    onClearFontCache = { viewModel.setShowClearCacheConfirm(true) },
                    onDeleteAnime = { id, title -> viewModel.setDeleteAnime(id, title) },
                    formatBytes = viewModel::formatBytes,
                    formatBytesCompact = viewModel::formatBytesCompact,
                )

                is SettingsTab.Servers -> MobileServersContent(
                    uiState = uiState,
                    onReorder = viewModel::updateServerPriority,
                    onSave = viewModel::saveServerPriority,
                    onReset = viewModel::resetServerPriority,
                    onServerVisibilityChange = viewModel::setServerVisible,
                    onRename = viewModel::setServerLabel,
                    onDefaultServerMode = viewModel::setDefaultServerMode,
                )

                is SettingsTab.Status -> StatusTab(
                    onOpenStatus = { uriHandler.openUri(ANISURGE_STATUS_URL) },
                    showPageHeader = false,
                )

                is SettingsTab.Extensions -> ExtensionsSettings(
                    modifier = Modifier.fillMaxSize(),
                    sortDialogVisible = exSortDialog,
                    onSortDialogVisibleChange = { exSortDialog = it },
                    runtimeDialogVisible = exRuntimeDialog,
                    onRuntimeDialogVisibleChange = { exRuntimeDialog = it },
                    repoDialogVisible = exRepoDialog,
                    onRepoDialogVisibleChange = { exRepoDialog = it },
                    showPageHeader = false,
                )

                is SettingsTab.Notifications -> NotificationsTab(
                    enabled = uiState.notificationsEnabled,
                    newEpisodes = uiState.notificationsNewEpisode,
                    reminderMinutes = uiState.notificationReminderMinutes,
                    onEnabledChange = viewModel::setNotificationsEnabled,
                    onNewEpisodesChange = viewModel::setNotificationsNewEpisode,
                    onReminderMinutesChange = viewModel::setNotificationReminderMinutes,
                    showPageHeader = false,
                )

                is SettingsTab.Sessions -> SessionsTab(
                    sessions = uiState.authSessions,
                    isLoading = uiState.isLoadingAuthSessions,
                    revokingId = uiState.revokingSessionId,
                    isRevokingOthers = uiState.isRevokingOtherSessions,
                    onRefresh = viewModel::loadAuthSessions,
                    onRevoke = viewModel::revokeAuthSession,
                    onRevokeOthers = viewModel::revokeOtherAuthSessions,
                    showPageHeader = false,
                )

                is SettingsTab.Security -> SecurityTab(
                    appLockAvailable = uiState.appLockAvailable,
                    appLockEnabled = uiState.appLockEnabled,
                    onAppLockChange = viewModel::setAppLockEnabled,
                    totpEnabled = uiState.totpEnabled,
                    isLoadingTotp = uiState.isLoadingTotp,
                    isBusy = uiState.isTotpBusy,
                    setupSecret = uiState.totpSetupSecret,
                    setupOtpauthUrl = uiState.totpSetupOtpauthUrl,
                    backupCodes = uiState.totpBackupCodes,
                    passwordField = uiState.totpPasswordField,
                    codeField = uiState.totpCodeField,
                    onPasswordChange = viewModel::onTotpPasswordChange,
                    onCodeChange = viewModel::onTotpCodeChange,
                    onStartSetup = viewModel::startTotpSetup,
                    onConfirmSetup = viewModel::confirmTotpSetup,
                    onCancelSetup = viewModel::cancelTotpSetup,
                    onDisable = viewModel::disableTotp,
                    onRegenerateBackupCodes = viewModel::regenerateTotpBackupCodes,
                    onDismissBackupCodes = viewModel::dismissTotpBackupCodes,
                    errorMessage = uiState.totpErrorMessage,
                    showPageHeader = false,
                )

                is SettingsTab.Developer -> DeveloperTab(
                    debugCaptureEnabled = uiState.debugCaptureEnabled,
                    debugLogCount = uiState.debugLogCount,
                    debugEventCount = uiState.debugEventCount,
                    onCaptureToggle = viewModel::setDebugCaptureEnabled,
                    feedbackWhatDidYouDo = uiState.debugFeedbackWhatDidYouDo,
                    feedbackWhatWasExpected = uiState.debugFeedbackWhatWasExpected,
                    feedbackWhatActuallyHappened = uiState.debugFeedbackWhatActuallyHappened,
                    showFeedbackDialog = uiState.debugShowFeedbackDialog,
                    isSubmitting = uiState.debugIsSubmitting,
                    onWhatDidYouDoChange = viewModel::setDebugFeedbackWhatDidYouDo,
                    onWhatWasExpectedChange = viewModel::setDebugFeedbackWhatWasExpected,
                    onWhatActuallyHappenedChange = viewModel::setDebugFeedbackWhatActuallyHappened,
                    onDismissFeedback = viewModel::dismissDebugFeedbackDialog,
                    onSubmitFeedback = viewModel::submitDebugSession,
                    showPageHeader = false,
                )
            }
        }
    }
}

// ── Content ─────────────────────────────────────────────────────────────────────
@Composable
private fun SettingsContent(
    selectedTab: SettingsTab,
    uiState: SettingsUiState,
    navItems: List<SettingsNavItem>,
    onLogout: () -> Unit,
    viewModel: SettingsViewModel,
    onOpenHomeLayout: () -> Unit,
    onTabSelect: (SettingsTab) -> Unit = {},
    isLoggingOut: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    Box(
        modifier = if (selectedTab is SettingsTab.Shop || selectedTab is SettingsTab.Extensions) {
            modifier.fillMaxSize()
        } else {
            modifier.fillMaxWidth()
        },
    ) {
        when (selectedTab) {
            is SettingsTab.Profile -> ProfileTab(
                uiState = uiState,
                onUploadVideo = viewModel::uploadCustomPfp,
                onRetry = { viewModel.refresh() },
                onPickCustomPfp = viewModel::onCustomPfpPicked,
                onOpenAccount = viewModel::openProfileAccount,
                onCloseAccount = viewModel::closeProfileAccount,
                onUsernameChange = viewModel::setUsernameDraft,
                onSaveUsername = viewModel::saveUsername,
                onBioChange = viewModel::setBioDraft,
                onWebsiteChange = viewModel::setWebsiteDraft,
                onSaveProfileDetails = viewModel::saveProfileDetails,
                onCurrentPasswordChange = viewModel::setCurrentPassword,
                onNewPasswordChange = viewModel::setNewPassword,
                onConfirmPasswordChange = viewModel::setConfirmPassword,
                onChangePassword = viewModel::changePassword,
                onEquipFrame = viewModel::equipShopFrame,
                onChatProfilePrivacyChange = viewModel::setChatProfilePrivate,
                onBuyPremium = { viewModel.startPremiumCheckout(uriHandler::openUri) },
                onTabSelect = onTabSelect,
                onLogout = onLogout,
                isLoggingOut = isLoggingOut,
                navItems = navItems,
            )

            is SettingsTab.Shop -> ShopSettingsTab(
                uiState = uiState,
                onRefresh = viewModel::loadShop,
                onLoadMore = viewModel::loadMoreShop,
                onKindChange = viewModel::setShopKind,
                onPurchase = viewModel::purchaseShopItem,
                modifier = modifier.fillMaxSize(),
            )

            is SettingsTab.Berries -> BerriesSettingsTab(
                uiState = uiState,
                onCodeChange = viewModel::setRedeemCodeDraft,
                onRedeem = viewModel::redeemShopCode,
                onClaimDaily = viewModel::claimDailyReward,
                onBuyPremium = { viewModel.startBerryPurchase(uriHandler::openUri) },
                onBuyPremiumTrial = viewModel::buyPremiumTrial,
                onBuyWallpaperTrial = viewModel::buyWallpaperTrial,
                onSaveStreak = viewModel::saveLoginStreak,
                onRestoreStreak = viewModel::restoreLoginStreak,
                onGiftUsernameChange = viewModel::setGiftUsernameDraft,
                onGiftKindChange = viewModel::setGiftKind,
                onGiftItem = viewModel::giftShopItem,
            )

            is SettingsTab.Level -> LevelSettingsTab(
                uiState = uiState,
                onClearClaimResult = viewModel::clearLevelClaimResult,
                onRefresh = { viewModel.onTabSelected(SettingsTab.Level) },
                onSaveNameColor = viewModel::saveNameColor,
            )

            is SettingsTab.Preferences -> PreferencesTab(
                uiState = uiState,
                onAutoPlayChange = viewModel::setAutoPlay,
                onAutoNextChange = viewModel::setAutoNext,
                onSkipIntroChange = viewModel::setSkipIntro,
                onSkipOutroChange = viewModel::setSkipOutro,
                onIncludeHentaiChange = viewModel::setIncludeHentai,
                onDefaultLangChange = viewModel::setDefaultLang,
                onRememberAudioLangChange = viewModel::setRememberAudioLang,
                onSyncPercentageChange = viewModel::setSyncPercentage,
                onSubtitleSizeChange = viewModel::setSubtitleSize,
                onDownloadPathChange = viewModel::setDownloadPath,
                onAppLocaleChange = viewModel::setAppLocale,
                onPlayerEnhancementsChange = viewModel::setPlayerEnhancements,
                onResetPlayerEnhancements = viewModel::resetPlayerEnhancements,
                onPlayerUtilitiesChange = viewModel::setPlayerUtilities,
                onSave = viewModel::saveSettings,
                onShareNowPlayingChange = viewModel::setShareNowPlaying,
                onRotateNowPlayingKey = viewModel::rotateNowPlayingKey,
            )

            is SettingsTab.Appearance -> AppearanceTab(
                uiState = uiState,
                onFloatingBottomNavChange = viewModel::setFloatingBottomNav,
                onLiquidGlassBottomNavChange = viewModel::setLiquidGlassBottomNav,
                onQuickActionMenuChange = viewModel::setQuickActionMenu,
                onPreferRomajiAnimeTitlesChange = viewModel::setPreferRomajiAnimeTitles,
                onShowFullAnimeTitlesChange = viewModel::setShowFullAnimeTitles,
                onThemeSelected = viewModel::setThemeId,
                onOpenHomeLayout = onOpenHomeLayout,
                onCompactCardsChange = viewModel::setCompactCards,
                onShowScoreBadgesChange = viewModel::setShowScoreBadges,
                onSeasonalEffectsChange = viewModel::setSeasonalEffects,
                onHomeDesignChange = viewModel::setHomeDesign,
            )

            is SettingsTab.Sync -> SyncTab(
                uiState = uiState,
                onConnectMal = { viewModel.connectMal { url -> openUrl(url) } },
                onDisconnectMal = viewModel::disconnectMal,
                onConnectAnilist = { viewModel.connectAnilist { url -> openUrl(url) } },
                onDisconnectAnilist = viewModel::disconnectAnilist,
                onImportFromMAL = viewModel::importLibraryFromMal,
                onImportFromAniList = viewModel::importLibraryFromAniList,
                onSyncToMAL = viewModel::syncAllToMAL,
                onSyncToAniList = viewModel::syncAllToAniList,
                onAutoSyncChange = viewModel::setTrackerAutoSync,
            )

            is SettingsTab.Backup -> BackupTab(
                uiState = uiState,
                onCreateBackup = viewModel::createBackup,
                onRestoreBackup = viewModel::restoreBackup,
                onBackupError = viewModel::reportBackupError,
            )

            is SettingsTab.Connect -> ConnectTab(
                uiState = uiState,
                onConnectReanime = viewModel::connectReanime,
                onDisconnectReanime = viewModel::disconnectReanime,
                onConnectDiscord = { viewModel.connectDiscordAccount { url -> openUrl(url) } },
                onDisconnectDiscord = viewModel::disconnectDiscordAccount,
                onRefreshProfile = viewModel::loadUserProfile,
                onImportReanime = viewModel::importLibraryFromReanime,
                onExportReanime = viewModel::exportLibraryToReanime,
                onConnectLunar = { viewModel.connectLunar { url -> openUrl(url) } },
                onDisconnectLunar = viewModel::disconnectLunar,
                onImportLunar = viewModel::importLibraryFromLunar,
                onExportLunar = viewModel::exportLibraryToLunar,
            )

            is SettingsTab.Discord -> {
                DiscordRichPresenceTab(
                    uiState = uiState,
                    onConnect = { viewModel.setDiscordRichPresence(true) },
                    onDisconnect = { viewModel.setDiscordRichPresence(false) },
                    onStartLogin = viewModel::startDiscordLogin,
                    onRefreshConnection = viewModel::refreshDiscordConnection,
                    onConnectDiscordChannel = { viewModel.connectDiscordAccount { url -> openUrl(url) } },
                    onDisconnectDiscordChannel = viewModel::disconnectDiscordAccount,
                )
                if (uiState.showDiscordLoginDialog) {
                    DiscordLoginDialog(
                        onDismiss = viewModel::dismissDiscordLogin,
                        onToken = {
                            viewModel.dismissDiscordLogin()
                            viewModel.saveDiscordToken(it)
                        },
                    )
                }
            }

            is SettingsTab.Community -> SettingsComingSoon(Modifier.fillMaxSize())

            is SettingsTab.Storage -> StorageTab(
                uiState = uiState,
                onRefresh = viewModel::loadStorageInfo,
                onClearFontCache = { viewModel.setShowClearCacheConfirm(true) },
                onDeleteAnime = { id, title -> viewModel.setDeleteAnime(id, title) },
                formatBytes = viewModel::formatBytes,
                formatBytesCompact = viewModel::formatBytesCompact,
            )

            is SettingsTab.Servers -> ServersTab(
                uiState = uiState,
                onReorder = viewModel::updateServerPriority,
                onSave = viewModel::saveServerPriority,
                onReset = viewModel::resetServerPriority,
                onServerVisibilityChange = viewModel::setServerVisible,
                onRename = viewModel::setServerLabel,
                onDefaultServerMode = viewModel::setDefaultServerMode,
            )

            is SettingsTab.Status -> StatusTab(onOpenStatus = { uriHandler.openUri(ANISURGE_STATUS_URL) })

            is SettingsTab.Extensions -> ExtensionsSettings(
                modifier = Modifier.fillMaxSize(),
                showPageHeader = false,
            )

            is SettingsTab.Notifications -> NotificationsTab(
                enabled = uiState.notificationsEnabled,
                newEpisodes = uiState.notificationsNewEpisode,
                reminderMinutes = uiState.notificationReminderMinutes,
                onEnabledChange = viewModel::setNotificationsEnabled,
                onNewEpisodesChange = viewModel::setNotificationsNewEpisode,
                onReminderMinutesChange = viewModel::setNotificationReminderMinutes,
            )

            is SettingsTab.Sessions -> SessionsTab(
                sessions = uiState.authSessions,
                isLoading = uiState.isLoadingAuthSessions,
                revokingId = uiState.revokingSessionId,
                isRevokingOthers = uiState.isRevokingOtherSessions,
                onRefresh = viewModel::loadAuthSessions,
                onRevoke = viewModel::revokeAuthSession,
                onRevokeOthers = viewModel::revokeOtherAuthSessions,
            )

            is SettingsTab.Security -> SecurityTab(
                appLockAvailable = uiState.appLockAvailable,
                appLockEnabled = uiState.appLockEnabled,
                onAppLockChange = viewModel::setAppLockEnabled,
                totpEnabled = uiState.totpEnabled,
                isLoadingTotp = uiState.isLoadingTotp,
                isBusy = uiState.isTotpBusy,
                setupSecret = uiState.totpSetupSecret,
                setupOtpauthUrl = uiState.totpSetupOtpauthUrl,
                backupCodes = uiState.totpBackupCodes,
                passwordField = uiState.totpPasswordField,
                codeField = uiState.totpCodeField,
                onPasswordChange = viewModel::onTotpPasswordChange,
                onCodeChange = viewModel::onTotpCodeChange,
                onStartSetup = viewModel::startTotpSetup,
                onConfirmSetup = viewModel::confirmTotpSetup,
                onCancelSetup = viewModel::cancelTotpSetup,
                onDisable = viewModel::disableTotp,
                onRegenerateBackupCodes = viewModel::regenerateTotpBackupCodes,
                onDismissBackupCodes = viewModel::dismissTotpBackupCodes,
                errorMessage = uiState.totpErrorMessage,
            )

            is SettingsTab.Developer -> DeveloperTab(
                debugCaptureEnabled = uiState.debugCaptureEnabled,
                debugLogCount = uiState.debugLogCount,
                debugEventCount = uiState.debugEventCount,
                onCaptureToggle = viewModel::setDebugCaptureEnabled,
                feedbackWhatDidYouDo = uiState.debugFeedbackWhatDidYouDo,
                feedbackWhatWasExpected = uiState.debugFeedbackWhatWasExpected,
                feedbackWhatActuallyHappened = uiState.debugFeedbackWhatActuallyHappened,
                showFeedbackDialog = uiState.debugShowFeedbackDialog,
                isSubmitting = uiState.debugIsSubmitting,
                onWhatDidYouDoChange = viewModel::setDebugFeedbackWhatDidYouDo,
                onWhatWasExpectedChange = viewModel::setDebugFeedbackWhatWasExpected,
                onWhatActuallyHappenedChange = viewModel::setDebugFeedbackWhatActuallyHappened,
                onDismissFeedback = viewModel::dismissDebugFeedbackDialog,
                onSubmitFeedback = viewModel::submitDebugSession,
            )
        }
    }
}
