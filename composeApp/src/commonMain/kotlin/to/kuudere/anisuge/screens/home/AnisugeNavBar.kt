package com.r3ap3redit.anisurgex.screens.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.navFocusChain
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * One destination in [AnisugeNavBar]. The order of [NAV_DESTINATIONS] is the
 * order the bar renders, and each entry carries its own icon, so reordering
 * never mismatches an icon to a tab.
 */
internal data class NavDestination(
    val tab: AnisugTab,
    val label: String,
    val icon: ImageVector,
)

/**
 * The single tab set for every platform and every bar style.
 *
 * Schedule and Downloads are deliberately absent: they are reachable from the
 * hamburger menu and the top-bar downloads button, which keeps the bar at six.
 */
internal val NAV_DESTINATIONS = listOf(
    NavDestination(AnisugTab.Home, "Home", Icons.Outlined.Home),
    NavDestination(AnisugTab.Reels, "Reels", Icons.Outlined.SmartDisplay),
    NavDestination(AnisugTab.Search, "Search", Icons.Filled.Search),
    NavDestination(AnisugTab.Chat, "Chat", Icons.Outlined.Forum),
    NavDestination(AnisugTab.Bookmarks, "Watchlist", Icons.Outlined.Bookmarks),
    NavDestination(AnisugTab.Settings, "Settings", Icons.Outlined.Settings),
)

/**
 * The app's bottom navigation.
 *
 * A frosted capsule with one sliding amber pill that travels to the selected
 * destination, rather than each item painting its own background. [floating]
 * detaches it from the screen edge (the old "floating dock" style); otherwise
 * it sits flush with a top hairline.
 */
@Composable
fun AnisugeNavBar(
    selectedTab: AnisugTab,
    onTabSelect: (AnisugTab) -> Unit,
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    floating: Boolean = true,
) {
    // -1 when the active tab lives outside the bar (Schedule/Downloads); the pill
    // is then hidden rather than parked on Home.
    val selectedIndex = NAV_DESTINATIONS.indexOfFirst { it.tab == selectedTab }
    val focusRequesters = remember { List(NAV_DESTINATIONS.size) { FocusRequester() } }

    val pillShape = if (floating) RoundedCornerShape(26.dp) else RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    val barHeight = if (floating) 64.dp else 62.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(
                horizontal = if (floating) 16.dp else 0.dp,
                vertical = if (floating) 10.dp else 0.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .then(if (floating) Modifier.widthIn(max = 420.dp) else Modifier)
                .fillMaxWidth()
                .height(barHeight)
                .then(
                    if (floating) {
                        Modifier
                            .shadow(
                                elevation = 24.dp,
                                shape = pillShape,
                                ambientColor = Color.Black.copy(alpha = 0.55f),
                                spotColor = Color.Black.copy(alpha = 0.45f),
                                clip = false,
                            )
                            .clip(pillShape)
                    } else {
                        Modifier
                            .clip(pillShape)
                            .border(
                                width = 1.dp,
                                brush = Brush.horizontalGradient(
                                    listOf(Color.Transparent, AppColors.text.copy(alpha = 0.08f), Color.Transparent),
                                ),
                                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                            )
                    }
                )
                .then(
                    if (hazeState != null) {
                        Modifier.hazeEffect(
                            state = hazeState,
                            style = HazeStyle(
                                tints = listOf(
                                    HazeTint(AppColors.surface.copy(alpha = 0.72f)),
                                    HazeTint(AppColors.text.copy(alpha = 0.05f)),
                                ),
                                blurRadius = if (floating) 34.dp else 24.dp,
                                noiseFactor = 0.02f,
                            ),
                        )
                    } else Modifier
                )
                .background(AppColors.surface.copy(alpha = if (floating) 0.90f else 0.98f))
                .focusGroup()
                .padding(horizontal = 6.dp, vertical = 6.dp),
        ) {
            // Keep the row clear of the capsule's rounded ends so the pill is never clipped.
            val edgeInset = if (floating) 16.dp else 12.dp
            val itemWidth: Dp = (maxWidth - edgeInset * 2) / NAV_DESTINATIONS.size
            // Icon-only items: the pill is a fixed capsule centred in its slot.
            val pillWidth = minOf(itemWidth - 6.dp, 52.dp)
            val pillInset = (itemWidth - pillWidth) / 2
            val indicatorOffset by animateDpAsState(
                targetValue = edgeInset + itemWidth * selectedIndex.coerceAtLeast(0) + pillInset,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                label = "navIndicator",
            )

            // Sliding pill sits behind the row so icons paint on top of it.
            if (selectedIndex >= 0) {
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(pillWidth)
                        .fillMaxHeight()
                        .padding(vertical = 10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(AppColors.accent),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = edgeInset),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NAV_DESTINATIONS.forEachIndexed { index, destination ->
                    NavItem(
                        destination = destination,
                        isSelected = index == selectedIndex,
                        modifier = Modifier
                            .weight(1f)
                            .navFocusChain(index, focusRequesters, horizontal = true),
                        onClick = { onTabSelect(destination.tab) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NavItem(
    destination: NavDestination,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val tint by animateColorAsState(
        targetValue = if (isSelected) AppColors.onAccent else AppColors.textMuted,
        animationSpec = tween(180),
        label = "navTint",
    )
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.06f else 1f,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "navScale",
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .semantics {
                contentDescription = destination.label
                selected = isSelected
                role = Role.Tab
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .tvFocusableClick(shape = RoundedCornerShape(50), onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = destination.icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(23.dp),
        )
    }
}
