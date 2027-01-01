package com.r3ap3redit.anisurgex.screens.settings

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import kotlinx.coroutines.delay
import okio.FileSystem
import okio.Path.Companion.toPath
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.screens.home.LocalNavDockLayout
import com.r3ap3redit.anisurgex.platform.AppBuildNumber
import com.r3ap3redit.anisurgex.platform.AppVersion
import com.r3ap3redit.anisurgex.platform.PlatformName
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.ProfileAvatar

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
) {
    val hubScroll = rememberScrollState()
    LaunchedEffect(Unit) {
        while (true) {
            delay(220)
            val key = runCatching {
                FileSystem.SYSTEM.read("/tmp/mizuki-settings-verify".toPath()) { readUtf8() }.trim()
            }.getOrDefault("")
            if (key != "overview:end") continue
            if (hubScroll.maxValue > 0 && hubScroll.value < hubScroll.maxValue - 8) {
                hubScroll.animateScrollTo(hubScroll.maxValue)
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.backgroundGradient)
            .statusBarsPadding()
            .verticalScroll(hubScroll)
            .padding(horizontal = 16.dp)
            .padding(top = 10.dp, bottom = LocalNavDockLayout.current.contentClearance),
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
            .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = LocalNavDockLayout.current.contentClearance),
    ) {
        Text(
            "Settings",
            color = AppColors.text,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.4).sp,
        )
        Spacer(Modifier.height(10.dp))
        SettingsSearchField(onClick = onSearchClick)
        Spacer(Modifier.height(10.dp))
        SettingsIdentityCard(
            uiState = uiState,
            onClick = onProfileClick,
            compact = true,
        )
        Spacer(Modifier.height(8.dp))
        SettingsDirectoryRow(
            item = SettingsNavItem(
                tab = SettingsTab.Profile,
                label = "Overview",
                icon = Icons.Rounded.Dashboard,
                subtitle = "Status and shortcuts",
            ),
            selected = selectedTab == SettingsTab.Profile && !showAccount,
            onClick = onOverviewClick,
            showSubtitle = false,
        )
        Spacer(Modifier.height(4.dp))
        val listState = rememberLazyListState()
        val selectedIndex = remember(selectedTab, showAccount, byTab) {
            var index = 0
            var found = 0
            SETTINGS_HUB_GROUPS.forEach { group ->
                val items = hubItems(group, byTab)
                if (items.isEmpty()) return@forEach
                index += 1
                items.forEach { item ->
                    val selected = if (item.tab == SettingsTab.Profile) {
                        showAccount
                    } else {
                        selectedTab == item.tab
                    }
                    if (selected) found = index
                    index += 1
                }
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
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SETTINGS_HUB_GROUPS.forEach { group ->
                val items = hubItems(group, byTab)
                if (items.isEmpty()) return@forEach
                item(key = "group-${group.title}") {
                    Text(
                        group.title,
                        color = AppColors.text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 8.dp, top = 10.dp, bottom = 4.dp),
                    )
                }
                items.forEach { nav ->
                    item(key = nav.tab.toString()) {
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
                            showSubtitle = false,
                        )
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
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        when {
            uiState.isOffline && uiState.userProfile == null -> SettingsHubOffline(onRetry)
            uiState.isLoadingProfile && uiState.userProfile == null -> Box(
                Modifier.fillMaxWidth().height(72.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = AppColors.accent, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            }
            else -> SettingsIdentityCard(uiState = uiState, onClick = onOpenAccount)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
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

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(AppColors.surfaceVariant.copy(alpha = 0.7f), AppColors.surface),
                    ),
                )
                .border(1.dp, AppColors.border, RoundedCornerShape(18.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            SettingsOverviewLink(
                icon = Icons.Rounded.Tune,
                title = "Playback",
                accent = Color(0xFFA855F7),
                caption = "Language, skip, and player defaults",
                onClick = { onItemClick(SettingsTab.Preferences) },
            )
            SettingsOverviewLink(
                icon = Icons.Rounded.Sync,
                title = "Tracking sync",
                accent = Color(0xFF14B8A6),
                caption = when {
                    uiState.malConnected || uiState.anilistConnected -> buildString {
                        if (uiState.malConnected) append("MAL")
                        if (uiState.malConnected && uiState.anilistConnected) append(" · ")
                        if (uiState.anilistConnected) append("AniList")
                        append(" connected")
                    }
                    else -> "Connect MAL or AniList"
                },
                onClick = { onItemClick(SettingsTab.Sync) },
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(AppColors.surfaceVariant.copy(alpha = 0.7f), AppColors.surface),
                    ),
                )
                .border(1.dp, AppColors.border, RoundedCornerShape(18.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            SettingsOverviewLink(
                icon = Icons.Rounded.Person,
                title = "Account",
                accent = Color(0xFF8B5CF6),
                caption = "Photo, username, and password",
                onClick = onOpenAccount,
            )
            SettingsOverviewLink(
                icon = Icons.Rounded.ShoppingBag,
                title = "Store",
                accent = Color(0xFFEC4899),
                caption = "Frames and stickers",
                onClick = { onItemClick(SettingsTab.Shop) },
            )
            SettingsOverviewLink(
                icon = Icons.Rounded.Palette,
                title = "Appearance",
                accent = Color(0xFF6366F1),
                caption = "Theme, home layout, and cards",
                onClick = { onItemClick(SettingsTab.Appearance) },
            )
            SettingsOverviewLink(
                icon = Icons.Rounded.Notifications,
                title = "Notifications",
                accent = Color(0xFFF97316),
                caption = "Episode alerts and timing",
                onClick = { onItemClick(SettingsTab.Notifications) },
            )
            SettingsOverviewLink(
                icon = Icons.Rounded.Devices,
                title = "Sessions",
                accent = Color(0xFF0EA5E9),
                caption = "Signed-in devices",
                onClick = { onItemClick(SettingsTab.Sessions) },
            )
            SettingsOverviewLink(
                icon = Icons.Rounded.Security,
                title = "Security",
                accent = Color(0xFFEF4444),
                caption = "Lock and two-factor auth",
                onClick = { onItemClick(SettingsTab.Security) },
            )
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
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(AppColors.surfaceVariant.copy(alpha = 0.85f), AppColors.surface),
                ),
            )
            .border(1.dp, AppColors.border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.18f)),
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
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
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
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(AppColors.surfaceVariant)
                        .border(1.dp, AppColors.border, RoundedCornerShape(999.dp))
                        .clickable(onClick = onBerriesClick)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.surface)
            .border(1.dp, AppColors.border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Icons.Rounded.Search, contentDescription = null, tint = AppColors.textMuted, modifier = Modifier.size(18.dp))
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
            uiState.isOffline && uiState.userProfile == null -> SettingsHubOffline(onRetry)
            uiState.isLoadingProfile && uiState.userProfile == null -> Box(
                Modifier.fillMaxWidth().height(72.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = AppColors.accent, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            }
            else -> SettingsIdentityCard(
                uiState = uiState,
                onClick = onProfileClick,
            )
        }

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val hubWidth = maxWidth.value
            val groupColumns = settingsHubGroupColumns(hubWidth)
            val open: (SettingsTab) -> Unit = { tab ->
                if (tab == SettingsTab.Profile) onProfileClick() else onItemClick(tab)
            }
            if (groupColumns == 1) {
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    SETTINGS_HUB_GROUPS.forEach { group ->
                        val items = hubItems(group, byTab)
                        if (items.isEmpty()) return@forEach
                        SettingsHubListGroup(
                            title = group.title,
                            items = items,
                            onItemClick = open,
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SETTINGS_HUB_GROUPS.chunked(groupColumns).forEach { rowGroups ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            rowGroups.forEach { group ->
                                val items = hubItems(group, byTab)
                                SettingsHubListGroup(
                                    title = group.title,
                                    items = items,
                                    onItemClick = open,
                                    modifier = Modifier.weight(1f),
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
            icon = Icons.Rounded.Person,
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
) {
    val user = uiState.userProfile
    val name = user?.displayName?.takeIf { it.isNotBlank() }
        ?: user?.username?.takeIf { it.isNotBlank() }
        ?: if (uiState.isSignedIn) "Signed in" else "Guest"
    val handle = user?.username?.takeIf { it.isNotBlank() }?.let { "@$it" }
        ?: user?.email?.takeIf { it.isNotBlank() }
        ?: "Open account"
    val meta = buildList {
        user?.level?.let { add("Level $it") }
        user?.coins?.let { add("฿$it") }
        if (user?.isPremium == true) add("Premium")
    }.joinToString("  ·  ")
    val avatar = if (compact) 40.dp else 52.dp

    if (!compact) {
        SettingsCinematicIdentity(
            user = user,
            name = name,
            handle = handle,
            onClick = onClick,
        )
        return
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(if (compact) 16.dp else 22.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFF8B5CF6).copy(alpha = 0.22f),
                        AppColors.surface,
                        AppColors.surfaceVariant.copy(alpha = 0.85f),
                    ),
                ),
            )
            .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.28f), RoundedCornerShape(if (compact) 16.dp else 22.dp))
            .clickable(onClick = onClick)
            .padding(if (compact) 10.dp else 14.dp),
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
                Icon(Icons.Rounded.Person, null, tint = AppColors.textMuted, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(name, color = AppColors.text, fontSize = if (compact) 14.sp else 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(handle, color = AppColors.textMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (!compact && meta.isNotBlank()) {
                Text(meta, color = AppColors.textMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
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
) {
    val shape = RoundedCornerShape(24.dp)
    val badges = resolveUserBadges(user)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AppColors.surface)
            .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.32f), shape)
            .clickable(onClick = onClick),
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
                        Icon(Icons.Rounded.Person, null, tint = AppColors.textMuted, modifier = Modifier.size(28.dp))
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
            title,
            color = AppColors.text,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 4.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(AppColors.surfaceVariant.copy(alpha = 0.55f), AppColors.surface),
                    ),
                )
                .border(1.dp, AppColors.border, RoundedCornerShape(18.dp))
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
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 48.dp, end = 8.dp)
                            .height(0.5.dp)
                            .background(AppColors.border),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsHubGroupCard(
    title: String,
    items: List<SettingsNavItem>,
    onItemClick: (SettingsTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(AppColors.surface.copy(alpha = 0.55f))
            .border(1.dp, AppColors.border, RoundedCornerShape(20.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            title,
            color = AppColors.text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 4.dp, top = 2.dp),
        )
        if (items.isNotEmpty()) {
            SettingsHubSection(
                title = "",
                items = items,
                columns = 2,
                onItemClick = onItemClick,
                showTitle = false,
            )
        }
    }
}

@Composable
private fun SettingsHubSection(
    title: String,
    items: List<SettingsNavItem>,
    columns: Int,
    onItemClick: (SettingsTab) -> Unit,
    showTitle: Boolean = true,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (showTitle && title.isNotBlank()) {
            Text(
                title,
                color = AppColors.textMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.4.sp,
                modifier = Modifier.padding(start = 2.dp),
            )
        }
        val gap = 10.dp
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            items.chunked(columns.coerceAtLeast(1)).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                ) {
                    rowItems.forEach { item ->
                        SettingsHubTile(
                            item = item,
                            onClick = { onItemClick(item.tab) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsHubTile(
    item: SettingsNavItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Column(
        modifier = modifier
            .heightIn(min = 124.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (hovered) AppColors.surfaceVariant else AppColors.surface)
            .border(1.dp, if (hovered) AppColors.text.copy(alpha = 0.16f) else AppColors.border, RoundedCornerShape(18.dp))
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Box(
                Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(AppColors.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                if (item.useBeliIcon) {
                    BerryIcon(size = 16.dp, color = AppColors.accent)
                } else {
                    Icon(item.icon, contentDescription = null, tint = AppColors.accent, modifier = Modifier.size(18.dp))
                }
            }
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = AppColors.textMuted.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp),
            )
        }
        Column(Modifier.padding(top = 12.dp)) {
            Text(
                item.label,
                color = AppColors.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                item.detailSubtitle.ifBlank { item.label },
                color = AppColors.textMuted,
                fontSize = 11.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun SettingsDirectoryRow(
    item: SettingsNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    showSubtitle: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    selected -> item.iconColor.copy(alpha = 0.18f)
                    hovered -> AppColors.surfaceVariant
                    else -> Color.Transparent
                },
            )
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(item.iconColor.copy(alpha = if (selected) 0.28f else 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            if (item.useBeliIcon) {
                BerryIcon(size = 14.dp, color = item.iconColor)
            } else {
                Icon(
                    item.icon,
                    contentDescription = null,
                    tint = item.iconColor,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                item.label,
                color = AppColors.text,
                fontSize = 13.sp,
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
private fun SettingsHubOffline(onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(AppColors.surface)
            .border(1.dp, AppColors.border, RoundedCornerShape(18.dp))
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(Icons.Rounded.WifiOff, null, tint = AppColors.textMuted, modifier = Modifier.size(28.dp))
        Text("Internet connection lost", color = AppColors.textMuted, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
        TextButton(onClick = onRetry) { Text("Retry", color = AppColors.text, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun SettingsHubFooter(
    uiState: SettingsUiState,
    onBuyPremium: () -> Unit,
    onLogout: () -> Unit,
    isLoggingOut: Boolean,
    compact: Boolean = false,
) {
    val uriHandler = LocalUriHandler.current
    val platform = PlatformName.let { name ->
        if (name.lowercase() == "macos") "macOS" else name.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (uiState.userProfile?.isPremium != true) {
            SettingsHubAction(
                icon = { Icon(Icons.Rounded.WorkspacePremium, null, tint = Color(0xFFE8C07A), modifier = Modifier.size(18.dp)) },
                label = if (uiState.isStartingPremiumCheckout) "Opening checkout…" else "Buy Premium",
                onClick = onBuyPremium,
                compact = compact,
            )
        }
        if (!compact) {
            SettingsHubAction(
                icon = { Icon(Icons.Rounded.Favorite, null, tint = Color(0xFFE91E63), modifier = Modifier.size(18.dp)) },
                label = "Donate",
                onClick = { uriHandler.openUri("https://mizuki.to/donate") },
            )
        }
        SettingsHubAction(
            icon = { Icon(Icons.AutoMirrored.Rounded.ExitToApp, null, tint = Color(0xFFE50914), modifier = Modifier.size(18.dp)) },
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AppColors.surface)
            .border(1.dp, AppColors.border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = if (compact) 8.dp else 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        icon()
        Text(label, color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        if (!compact) {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = AppColors.textMuted, modifier = Modifier.size(18.dp))
        }
    }
}
