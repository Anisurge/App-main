package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import com.r3ap3redit.anisurgex.ui.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Bell
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Crown
import com.composables.icons.lucide.Heart
import com.composables.icons.lucide.LayoutDashboard
import com.composables.icons.lucide.LogOut
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.MonitorSmartphone
import com.composables.icons.lucide.Palette
import com.composables.icons.lucide.RefreshCw
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.Shield
import com.composables.icons.lucide.ShoppingBag
import com.composables.icons.lucide.SlidersHorizontal
import com.composables.icons.lucide.User
import com.composables.icons.lucide.WifiOff
import com.r3ap3redit.anisurgex.platform.AppBuildNumber
import com.r3ap3redit.anisurgex.platform.AppVersion
import com.r3ap3redit.anisurgex.platform.PlatformName
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.ProfileAvatar
import com.r3ap3redit.anisurgex.ui.mizukiHairlineColor
import com.r3ap3redit.anisurgex.ui.mizukiSheenBrush
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

/** Column count for the settings directory. Phone stays two-up so titles stay readable. */
internal fun settingsHubColumns(widthDp: Float): Int = when {
    widthDp < 560f -> 2
    widthDp < 980f -> 3
    else -> 4
}

/** Wide desktops place category groups side by side so the directory scans as a grid. */
internal fun settingsHubGroupColumns(widthDp: Float): Int = if (widthDp >= 1080f) 2 else 1

internal data class SettingsHubGroup(
    val title: String,
    val tabs: List<SettingsTab>,
)

/** One directory for every settings destination. Shortcuts do not repeat these pages. */
internal val SETTINGS_HUB_GROUPS = listOf(
    SettingsHubGroup(
        "Account",
        listOf(
            SettingsTab.Profile,
            SettingsTab.Shop,
            SettingsTab.Berries,
            SettingsTab.Level,
            SettingsTab.Sessions,
            SettingsTab.Security,
        ),
    ),
    SettingsHubGroup(
        "Playback",
        listOf(SettingsTab.Preferences, SettingsTab.Servers, SettingsTab.Extensions),
    ),
    SettingsHubGroup(
        "App",
        listOf(
            SettingsTab.Appearance,
            SettingsTab.Notifications,
            SettingsTab.Storage,
            SettingsTab.Backup,
        ),
    ),
    SettingsHubGroup(
        "Connections",
        listOf(SettingsTab.Sync, SettingsTab.Connect, SettingsTab.Discord),
    ),
    SettingsHubGroup(
        "System",
        listOf(SettingsTab.Status, SettingsTab.Developer),
    ),
)

@Composable
internal fun MobileSettingsHub(
    navItems: List<SettingsNavItem>,
    uiState: SettingsUiState,
    onLogout: () -> Unit,
    onItemClick: (SettingsTab) -> Unit,
    onProfileClick: () -> Unit,
    isLoggingOut: Boolean,
    onBuyPremium: () -> Unit,
    onRetry: () -> Unit,
    onSearchClick: () -> Unit,
    hubScroll: ScrollState,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.backgroundGradient)
            .statusBarsPadding()
            .verticalScroll(hubScroll)
            .padding(horizontal = 16.dp)
            .padding(top = 10.dp, bottom = settingsBottomClearance()),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        SettingsHubHeader(
            coins = uiState.userProfile?.coins,
            onSearchClick = onSearchClick,
            onBerriesClick = { onItemClick(SettingsTab.Berries) },
        )
        SettingsHubBody(
            navItems = navItems,
            uiState = uiState,
            onItemClick = onItemClick,
            onProfileClick = onProfileClick,
            onBuyPremium = onBuyPremium,
            onRetry = onRetry,
            onLogout = onLogout,
            isLoggingOut = isLoggingOut,
            showFooter = true,
        )
    }
}

@Composable
internal fun DesktopSettingsDirectory(
    navItems: List<SettingsNavItem>,
    uiState: SettingsUiState,
    selectedTab: SettingsTab,
    showAccount: Boolean,
    onItemClick: (SettingsTab) -> Unit,
    onOverviewClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSearchClick: () -> Unit,
    onBuyPremium: () -> Unit,
    onLogout: () -> Unit,
    isLoggingOut: Boolean,
    modifier: Modifier = Modifier,
) {
    val byTab = remember(navItems) { navItems.associateBy { it.tab } }
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(
                Brush.verticalGradient(
                    listOf(
                        AppColors.surfaceVariant,
                        AppColors.surface,
                        AppColors.background,
                    ),
                ),
            )
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = settingsBottomClearance()),
    ) {
        Text(
            "Settings",
            color = AppColors.text,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.5).sp,
        )
        Text(
            "Account, playback, and app",
            color = AppColors.textMuted,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 2.dp),
        )
        Spacer(Modifier.height(12.dp))
        SettingsSearchField(onClick = onSearchClick)
        Spacer(Modifier.height(12.dp))
        SettingsIdentityCard(
            uiState = uiState,
            onClick = onProfileClick,
            compact = true,
        )
        Spacer(Modifier.height(10.dp))
        SettingsDirectoryRow(
            item = SettingsNavItem(
                tab = SettingsTab.Profile,
                label = "Overview",
                icon = Lucide.LayoutDashboard,
                subtitle = "Status and shortcuts",
                accent = Color(0xFF8B5CF6),
            ),
            selected = selectedTab == SettingsTab.Profile && !showAccount,
            onClick = onOverviewClick,
            showSubtitle = true,
            roomy = true,
        )
        Spacer(Modifier.height(8.dp))
        val listState = rememberLazyListState()
        val selectedIndex = remember(selectedTab, showAccount, byTab) {
            var index = 0
            var found = 0
            SETTINGS_HUB_GROUPS.forEach { group ->
                val items = hubItems(group, byTab)
                if (items.isEmpty()) return@forEach
                val selected = items.any { item ->
                    if (item.tab == SettingsTab.Profile) showAccount else selectedTab == item.tab
                }
                if (selected) found = index
                index += 1
            }
            found
        }
        LaunchedEffect(selectedIndex) {
            val visible = listState.layoutInfo.visibleItemsInfo
            if (visible.isEmpty()) return@LaunchedEffect
            val first = visible.first().index
            val last = visible.last().index
            if (selectedIndex < first || selectedIndex > last) {
                listState.animateScrollToItem(selectedIndex.coerceAtLeast(0))
            }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SETTINGS_HUB_GROUPS.forEach { group ->
                val items = hubItems(group, byTab)
                if (items.isEmpty()) return@forEach
                item(key = "group-${group.title}") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(mizukiSheenBrush(AppColors.surface.copy(alpha = 0.86f), topLift = 0.03f), SettingsSquircleShape(18.dp))
                            .squircleClip(cornerRadius = 18.dp)
                            .border(1.dp, mizukiHairlineColor(0.08f), SettingsSquircleShape(18.dp))
                            .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            group.title.uppercase(),
                            color = AppColors.textMuted,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.85.sp,
                            modifier = Modifier.padding(start = 10.dp, top = 6.dp, bottom = 4.dp),
                        )
                        items.forEach { nav ->
                            val selected = if (nav.tab == SettingsTab.Profile) {
                                showAccount
                            } else {
                                selectedTab == nav.tab
                            }
                            SettingsDirectoryRow(
                                item = nav,
                                selected = selected,
                                onClick = {
                                    if (nav.tab == SettingsTab.Profile) onProfileClick() else onItemClick(nav.tab)
                                },
                                showSubtitle = true,
                                roomy = true,
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        SettingsHubFooter(
            uiState = uiState,
            onBuyPremium = onBuyPremium,
            onLogout = onLogout,
            isLoggingOut = isLoggingOut,
            compact = true,
        )
    }
}

@Composable
internal fun DesktopSettingsOverview(
    navItems: List<SettingsNavItem>,
    uiState: SettingsUiState,
    onItemClick: (SettingsTab) -> Unit,
    onOpenAccount: () -> Unit,
    onBuyPremium: () -> Unit,
    onRetry: () -> Unit,
    onLogout: () -> Unit,
    isLoggingOut: Boolean,
) {
    SettingsOverviewDashboard(
        uiState = uiState,
        onItemClick = onItemClick,
        onOpenAccount = onOpenAccount,
        onRetry = onRetry,
    )
}

@Composable
private fun SettingsOverviewDashboard(
    uiState: SettingsUiState,
    onItemClick: (SettingsTab) -> Unit,
    onOpenAccount: () -> Unit,
    onRetry: () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val wideOverview = maxWidth >= 640.dp
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when {
                uiState.isOffline && uiState.userProfile == null -> SettingsHubOffline(
                    onRetry = onRetry,
                    modifier = Modifier.settingsCardEntrance(index = 0),
                )
                uiState.isLoadingProfile && uiState.userProfile == null -> Box(
                    Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .settingsCardEntrance(index = 0),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = AppColors.accent, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                }
                else -> SettingsIdentityCard(
                    uiState = uiState,
                    onClick = onOpenAccount,
                    modifier = Modifier.settingsCardEntrance(index = 0),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsCardEntrance(index = 1),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SettingsOverviewStat(
                    label = "Level",
                    value = uiState.userProfile?.level?.toString() ?: "—",
                    onClick = { onItemClick(SettingsTab.Level) },
                    modifier = Modifier.weight(1f),
                )
                SettingsOverviewStat(
                    label = "Berries",
                    value = uiState.userProfile?.coins?.let { "฿$it" } ?: "—",
                    onClick = { onItemClick(SettingsTab.Berries) },
                    modifier = Modifier.weight(1f),
                )
                SettingsOverviewStat(
                    label = "Plan",
                    value = if (uiState.userProfile?.isPremium == true) "Premium" else "Free",
                    onClick = onOpenAccount,
                    modifier = Modifier.weight(1f),
                )
            }

            val trackingCaption = when {
                uiState.malConnected || uiState.anilistConnected -> buildString {
                    if (uiState.malConnected) append("MAL")
                    if (uiState.malConnected && uiState.anilistConnected) append(" · ")
                    if (uiState.anilistConnected) append("AniList")
                    append(" connected")
                }
                else -> "Connect MAL or AniList"
            }

            if (wideOverview) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .settingsCardEntrance(index = 2)
                            .squircleBackground(color = AppColors.surface, cornerRadius = 20.dp)
                            .squircleClip(cornerRadius = 20.dp)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    ) {
                        SettingsOverviewLink(
                            icon = Lucide.SlidersHorizontal,
                            title = "Playback",
                            accent = Color(0xFFA855F7),
                            caption = "Language, skip, and player defaults",
                            onClick = { onItemClick(SettingsTab.Preferences) },
                        )
                        SettingsOverviewLink(
                            icon = Lucide.RefreshCw,
                            title = "Tracking sync",
                            accent = Color(0xFF14B8A6),
                            caption = trackingCaption,
                            onClick = { onItemClick(SettingsTab.Sync) },
                        )
                        SettingsOverviewLink(
                            icon = Lucide.Palette,
                            title = "Appearance",
                            accent = Color(0xFF6366F1),
                            caption = "Theme, home layout, and cards",
                            onClick = { onItemClick(SettingsTab.Appearance) },
                        )
                        SettingsOverviewLink(
                            icon = Lucide.Bell,
                            title = "Notifications",
                            accent = Color(0xFFF97316),
                            caption = "Episode alerts and timing",
                            onClick = { onItemClick(SettingsTab.Notifications) },
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .settingsCardEntrance(index = 3)
                            .squircleBackground(color = AppColors.surface, cornerRadius = 20.dp)
                            .squircleClip(cornerRadius = 20.dp)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    ) {
                        SettingsOverviewLink(
                            icon = Lucide.User,
                            title = "Account",
                            accent = Color(0xFF8B5CF6),
                            caption = "Photo, username, and password",
                            onClick = onOpenAccount,
                        )
                        SettingsOverviewLink(
                            icon = Lucide.ShoppingBag,
                            title = "Store",
                            accent = Color(0xFFEC4899),
                            caption = "Frames and stickers",
                            onClick = { onItemClick(SettingsTab.Shop) },
                        )
                        SettingsOverviewLink(
                            icon = Lucide.MonitorSmartphone,
                            title = "Sessions",
                            accent = Color(0xFF0EA5E9),
                            caption = "Signed-in devices",
                            onClick = { onItemClick(SettingsTab.Sessions) },
                        )
                        SettingsOverviewLink(
                            icon = Lucide.Shield,
                            title = "Security",
                            accent = Color(0xFFEF4444),
                            caption = "Lock and two-factor auth",
                            onClick = { onItemClick(SettingsTab.Security) },
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .settingsCardEntrance(index = 2)
                        .squircleBackground(color = AppColors.surface, cornerRadius = 20.dp)
                        .squircleClip(cornerRadius = 20.dp)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    SettingsOverviewLink(
                        icon = Lucide.SlidersHorizontal,
                        title = "Playback",
                        accent = Color(0xFFA855F7),
                        caption = "Language, skip, and player defaults",
                        onClick = { onItemClick(SettingsTab.Preferences) },
                    )
                    SettingsOverviewLink(
                        icon = Lucide.RefreshCw,
                        title = "Tracking sync",
                        accent = Color(0xFF14B8A6),
                        caption = trackingCaption,
                        onClick = { onItemClick(SettingsTab.Sync) },
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .settingsCardEntrance(index = 3)
                        .squircleBackground(color = AppColors.surface, cornerRadius = 20.dp)
                        .squircleClip(cornerRadius = 20.dp)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    SettingsOverviewLink(
                        icon = Lucide.User,
                        title = "Account",
                        accent = Color(0xFF8B5CF6),
                        caption = "Photo, username, and password",
                        onClick = onOpenAccount,
                    )
                    SettingsOverviewLink(
                        icon = Lucide.ShoppingBag,
                        title = "Store",
                        accent = Color(0xFFEC4899),
                        caption = "Frames and stickers",
                        onClick = { onItemClick(SettingsTab.Shop) },
                    )
                    SettingsOverviewLink(
                        icon = Lucide.Palette,
                        title = "Appearance",
                        accent = Color(0xFF6366F1),
                        caption = "Theme, home layout, and cards",
                        onClick = { onItemClick(SettingsTab.Appearance) },
                    )
                    SettingsOverviewLink(
                        icon = Lucide.Bell,
                        title = "Notifications",
                        accent = Color(0xFFF97316),
                        caption = "Episode alerts and timing",
                        onClick = { onItemClick(SettingsTab.Notifications) },
                    )
                    SettingsOverviewLink(
                        icon = Lucide.MonitorSmartphone,
                        title = "Sessions",
                        accent = Color(0xFF0EA5E9),
                        caption = "Signed-in devices",
                        onClick = { onItemClick(SettingsTab.Sessions) },
                    )
                    SettingsOverviewLink(
                        icon = Lucide.Shield,
                        title = "Security",
                        accent = Color(0xFFEF4444),
                        caption = "Lock and two-factor auth",
                        onClick = { onItemClick(SettingsTab.Security) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsOverviewStat(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val bgColor by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "settingsOverviewStatBg",
    )
    Column(
        modifier = modifier
            .settingsPressFeedback(
                interactionSource = interaction,
                pressedScale = 0.97f,
                hoveredScale = 1.015f,
                reduceMotion = reduceMotion,
            )
            .squircleBackground(color = bgColor, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Text(label, color = AppColors.textMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        Text(
            value,
            color = AppColors.text,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun SettingsOverviewLink(
    icon: ImageVector,
    title: String,
    caption: String,
    onClick: () -> Unit,
    accent: Color = AppColors.accent,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val bgColor by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else Color.Transparent,
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "settingsOverviewLinkBg",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .settingsPressFeedback(
                interactionSource = interaction,
                pressedScale = 0.985f,
                hoveredScale = 1.01f,
                reduceMotion = reduceMotion,
            )
            .squircleBackground(color = bgColor, cornerRadius = 12.dp)
            .squircleClip(cornerRadius = 12.dp)
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(32.dp)
                .squircleBackground(color = accent.copy(alpha = 0.16f), cornerRadius = 10.dp)
                .squircleClip(cornerRadius = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = AppColors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(caption, color = AppColors.textMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(
            Lucide.ChevronRight,
            contentDescription = null,
            tint = AppColors.textMuted,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun SettingsHubHeader(
    coins: Int?,
    onSearchClick: () -> Unit,
    onBerriesClick: () -> Unit,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Settings",
                    color = AppColors.text,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.6).sp,
                )
                Text(
                    "Account, playback, and app",
                    color = AppColors.textMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            if (coins != null) {
                val berriesInteraction = remember { MutableInteractionSource() }
                val berriesHovered by berriesInteraction.collectIsHoveredAsState()
                val berriesBg by animateColorAsState(
                    targetValue = if (berriesHovered) AppColors.surfaceVariant else AppColors.surface,
                    animationSpec = SettingsMotion.colorSpec(reduceMotion),
                    label = "settingsHubBerriesBg",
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
                        .clickable(interactionSource = berriesInteraction, indication = null, onClick = onBerriesClick)
                        .heightIn(min = 44.dp)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("฿", color = Color(0xFFE8C07A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("$coins", color = AppColors.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        SettingsSearchField(onClick = onSearchClick)
    }
}

@Composable
private fun SettingsSearchField(onClick: () -> Unit) {
    val reduceMotion = rememberSettingsReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val bgColor by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "settingsSearchFieldBg",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .settingsPressFeedback(
                interactionSource = interaction,
                pressedScale = 0.985f,
                hoveredScale = 1.008f,
                reduceMotion = reduceMotion,
            )
            .squircleBackground(color = bgColor, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .border(1.dp, mizukiHairlineColor(0.09f), SettingsSquircleShape(16.dp))
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .heightIn(min = 46.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Lucide.Search, contentDescription = null, tint = AppColors.textMuted, modifier = Modifier.size(18.dp))
        Text("Search settings", color = AppColors.textMuted, fontSize = 14.sp)
    }
}

@Composable
private fun SettingsHubBody(
    navItems: List<SettingsNavItem>,
    uiState: SettingsUiState,
    onItemClick: (SettingsTab) -> Unit,
    onProfileClick: () -> Unit,
    onBuyPremium: () -> Unit,
    onRetry: () -> Unit,
    onLogout: () -> Unit,
    isLoggingOut: Boolean,
    showFooter: Boolean,
) {
    val byTab = remember(navItems) { navItems.associateBy { it.tab } }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        when {
            uiState.isOffline && uiState.userProfile == null -> SettingsHubOffline(
                onRetry = onRetry,
                modifier = Modifier.settingsCardEntrance(index = 0),
            )
            uiState.isLoadingProfile && uiState.userProfile == null -> Box(
                Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .settingsCardEntrance(index = 0),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = AppColors.accent, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            }
            else -> SettingsIdentityCard(
                uiState = uiState,
                onClick = onProfileClick,
                modifier = Modifier.settingsCardEntrance(index = 0),
            )
        }

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val hubWidth = maxWidth.value
            val groupColumns = if (hubWidth >= 700f) 2 else settingsHubGroupColumns(hubWidth)
            val open: (SettingsTab) -> Unit = { tab ->
                if (tab == SettingsTab.Profile) onProfileClick() else onItemClick(tab)
            }
            if (groupColumns == 1) {
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    SETTINGS_HUB_GROUPS.forEachIndexed { idx, group ->
                        val items = hubItems(group, byTab)
                        if (items.isEmpty()) return@forEachIndexed
                        SettingsHubListGroup(
                            title = group.title,
                            items = items,
                            onItemClick = open,
                            modifier = Modifier.settingsCardEntrance(index = idx + 1),
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SETTINGS_HUB_GROUPS.chunked(groupColumns).forEachIndexed { rowIdx, rowGroups ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            rowGroups.forEachIndexed { colIdx, group ->
                                val items = hubItems(group, byTab)
                                SettingsHubListGroup(
                                    title = group.title,
                                    items = items,
                                    onItemClick = open,
                                    modifier = Modifier
                                        .weight(1f)
                                        .settingsCardEntrance(index = rowIdx * groupColumns + colIdx + 1),
                                )
                            }
                            repeat(groupColumns - rowGroups.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        if (showFooter) {
            SettingsHubFooter(
                uiState = uiState,
                onBuyPremium = onBuyPremium,
                onLogout = onLogout,
                isLoggingOut = isLoggingOut,
                modifier = Modifier.settingsCardEntrance(index = SETTINGS_HUB_GROUPS.size + 1),
            )
        }
    }
}

private fun hubItems(
    group: SettingsHubGroup,
    byTab: Map<SettingsTab, SettingsNavItem>,
): List<SettingsNavItem> = group.tabs.mapNotNull { tab ->
    if (tab == SettingsTab.Profile) {
        SettingsNavItem(
            tab = SettingsTab.Profile,
            label = "Account",
            icon = Lucide.User,
            accent = Color(0xFF8B5CF6),
            subtitle = "Photo, username, security",
        )
    } else {
        byTab[tab]
    }
}

@Composable
private fun SettingsIdentityCard(
    uiState: SettingsUiState,
    onClick: () -> Unit,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val user = uiState.userProfile
    val name = user?.displayName?.takeIf { it.isNotBlank() }
        ?: user?.username?.takeIf { it.isNotBlank() }
        ?: if (uiState.isSignedIn) "Signed in" else "Guest"
    val handle = user?.username?.takeIf { it.isNotBlank() }?.let { "@$it" }
        ?: user?.email?.takeIf { it.isNotBlank() }
        ?: "Open account"
    val avatar = if (compact) 40.dp else 52.dp

    if (!compact) {
        SettingsCinematicIdentity(
            user = user,
            name = name,
            handle = handle,
            onClick = onClick,
            modifier = modifier,
        )
        return
    }

    val reduceMotion = rememberSettingsReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val bgColor by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "settingsCompactIdentityBg",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .settingsPressFeedback(
                interactionSource = interaction,
                pressedScale = 0.985f,
                hoveredScale = 1.01f,
                reduceMotion = reduceMotion,
            )
            .squircleBackground(color = bgColor, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (user != null) {
            ProfileAvatar(
                url = user.effectiveAvatar,
                avatarSize = avatar,
                frameUrl = user.equippedFrameUrl,
                frameCacheKey = user.equippedFrameItemId,
                contentDescription = name,
            )
        } else {
            Box(
                Modifier
                    .size(avatar)
                    .clip(CircleShape)
                    .background(AppColors.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Lucide.User, null, tint = AppColors.textMuted, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                name,
                color = AppColors.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                handle,
                color = AppColors.textMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            Lucide.ChevronRight,
            contentDescription = "Open account",
            tint = AppColors.textMuted,
            modifier = Modifier.size(20.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsCinematicIdentity(
    user: com.r3ap3redit.anisurgex.data.models.UserProfile?,
    name: String,
    handle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val bgColor by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "settingsCinematicIdentityBg",
    )
    val badges = resolveUserBadges(user)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .settingsPressFeedback(
                interactionSource = interaction,
                pressedScale = 0.99f,
                hoveredScale = 1.005f,
                reduceMotion = reduceMotion,
            )
            .background(mizukiSheenBrush(bgColor, topLift = 0.035f), SettingsSquircleShape(22.dp))
            .squircleClip(cornerRadius = 22.dp)
            .border(1.dp, mizukiHairlineColor(0.095f), SettingsSquircleShape(22.dp))
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    ) {
        Box(Modifier.fillMaxWidth()) {
            ProfileCoverBanner(coverUrl = user?.chatWallpaperUrl, height = 108)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(top = 52.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (user != null) {
                    ProfileAvatar(
                        url = user.effectiveAvatar,
                        avatarSize = 72.dp,
                        frameUrl = user.equippedFrameUrl,
                        frameCacheKey = user.equippedFrameItemId,
                        contentDescription = name,
                    )
                } else {
                    Box(
                        Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(AppColors.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Lucide.User, null, tint = AppColors.textMuted, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(name, color = AppColors.text, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(handle, color = AppColors.textMuted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (badges.isNotEmpty() || user?.coins != null) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                ) {
                    badges.forEach { badge ->
                        ProfileBadgePill(badge.label, badge.color, icon = badge.icon)
                    }
                    user?.coins?.let { coins ->
                        ProfileBadgePill("฿$coins", Color(0xFFF59E0B))
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsHubListGroup(
    title: String,
    items: List<SettingsNavItem>,
    onItemClick: (SettingsTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            title.uppercase(),
            color = AppColors.textMuted,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.85.sp,
            modifier = Modifier.padding(start = 8.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(mizukiSheenBrush(AppColors.surface, topLift = 0.032f), SettingsSquircleShape(22.dp))
                .squircleClip(cornerRadius = 22.dp)
                .border(1.dp, mizukiHairlineColor(0.085f), SettingsSquircleShape(22.dp))
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items.forEachIndexed { index, item ->
                SettingsDirectoryRow(
                    item = item,
                    selected = false,
                    onClick = { onItemClick(item.tab) },
                    showSubtitle = true,
                )
                if (index != items.lastIndex) {
                    SettingsRowDivider(
                        modifier = Modifier.padding(start = 48.dp, end = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsDirectoryRow(
    item: SettingsNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    showSubtitle: Boolean = true,
    roomy: Boolean = false,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val rowBg by animateColorAsState(
        targetValue = when {
            selected -> item.iconColor.copy(alpha = 0.18f)
            hovered -> AppColors.surfaceVariant
            else -> Color.Transparent
        },
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "settingsDirectoryRowBg",
    )
    val badgeBg by animateColorAsState(
        targetValue = item.iconColor.copy(alpha = if (selected) 0.28f else 0.16f),
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "settingsDirectoryBadgeBg",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .settingsPressFeedback(
                interactionSource = interaction,
                pressedScale = 0.985f,
                hoveredScale = 1.01f,
                reduceMotion = reduceMotion,
            )
            .squircleBackground(color = rowBg, cornerRadius = 12.dp)
            .squircleClip(cornerRadius = 12.dp)
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = if (roomy) 10.dp else 8.dp, vertical = if (roomy) 8.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(if (roomy) 34.dp else 30.dp)
                .squircleBackground(color = badgeBg, cornerRadius = 9.dp)
                .squircleClip(cornerRadius = 9.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (item.useBeliIcon) {
                BerryIcon(size = 14.dp, color = item.iconColor)
            } else {
                Icon(
                    item.icon,
                    contentDescription = null,
                    tint = item.iconColor,
                    modifier = Modifier.size(if (roomy) 17.dp else 16.dp),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                item.label,
                color = AppColors.text,
                fontSize = if (roomy) 14.sp else 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (showSubtitle && item.detailSubtitle.isNotBlank()) {
                Text(
                    item.detailSubtitle,
                    color = AppColors.textMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SettingsHubOffline(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surface, cornerRadius = 20.dp)
            .squircleClip(cornerRadius = 20.dp)
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(Lucide.WifiOff, null, tint = AppColors.textMuted, modifier = Modifier.size(28.dp))
        Text("Internet connection lost", color = AppColors.textMuted, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
        TextButton(onClick = onRetry, shape = SettingsButtonShape) { Text("Retry", color = AppColors.text, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun SettingsHubFooter(
    uiState: SettingsUiState,
    onBuyPremium: () -> Unit,
    onLogout: () -> Unit,
    isLoggingOut: Boolean,
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val platform = PlatformName.let { name ->
        if (name.lowercase() == "macos") "macOS" else name.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (uiState.userProfile?.isPremium != true) {
            SettingsHubAction(
                icon = { Icon(Lucide.Crown, null, tint = Color(0xFFE8C07A), modifier = Modifier.size(18.dp)) },
                label = if (uiState.isStartingPremiumCheckout) "Opening checkout…" else "Buy Premium",
                onClick = onBuyPremium,
                compact = compact,
            )
        }
        if (!compact) {
            SettingsHubAction(
                icon = { Icon(Lucide.Heart, null, tint = Color(0xFFE91E63), modifier = Modifier.size(18.dp)) },
                label = "Donate",
                onClick = { uriHandler.openUri("https://mizuki.to/donate") },
            )
        }
        SettingsHubAction(
            icon = { Icon(Lucide.LogOut, null, tint = Color(0xFFE50914), modifier = Modifier.size(18.dp)) },
            label = if (isLoggingOut) "Signing out…" else "Log out",
            onClick = onLogout,
            compact = compact,
        )
        Text(
            "Mizuki $AppVersion+$AppBuildNumber  ·  $platform",
            color = AppColors.textMuted,
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 4.dp, start = 2.dp),
        )
    }
}

@Composable
private fun SettingsHubAction(
    icon: @Composable () -> Unit,
    label: String,
    onClick: () -> Unit,
    compact: Boolean = false,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val bgColor by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "settingsHubActionBg",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .settingsPressFeedback(
                interactionSource = interaction,
                pressedScale = 0.97f,
                hoveredScale = 1.015f,
                reduceMotion = reduceMotion,
            )
            .squircleBackground(color = bgColor, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = if (compact) 8.dp else 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        icon()
        Text(label, color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        if (!compact) {
            Icon(Lucide.ChevronRight, null, tint = AppColors.textMuted, modifier = Modifier.size(18.dp))
        }
    }
}
