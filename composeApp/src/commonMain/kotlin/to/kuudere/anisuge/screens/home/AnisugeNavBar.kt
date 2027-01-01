package com.r3ap3redit.anisurgex.screens.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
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
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.liquidGlassSurface
import com.r3ap3redit.anisurgex.ui.navFocusChain
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import dev.chrisbanes.haze.HazeState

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
    NavDestination(AnisugTab.Reels, "Tsuki", Icons.Outlined.SmartDisplay),
    NavDestination(AnisugTab.Search, "Search", Icons.Outlined.Search),
    NavDestination(AnisugTab.Chat, "Chat", Icons.Outlined.Forum),
    NavDestination(AnisugTab.Bookmarks, "Watchlist", Icons.Outlined.Bookmarks),
    NavDestination(AnisugTab.Settings, "Settings", Icons.Outlined.Settings),
)

/**
 * Compact bottom dock. Six destinations sit in a short glass capsule.
 * The selected tab uses an accent chip plus a stronger icon/label tint so the
 * gear and label stay readable in light and dark themes.
 */
@Composable
fun AnisugeNavBar(
    selectedTab: AnisugTab,
    onTabSelect: (AnisugTab) -> Unit,
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    floating: Boolean = true,
    immersive: Boolean = false,
) {
    val selectedIndex = NAV_DESTINATIONS.indexOfFirst { it.tab == selectedTab }
    val focusRequesters = remember { List(NAV_DESTINATIONS.size) { FocusRequester() } }

    val pillShape = if (floating) {
        RoundedCornerShape(26.dp)
    } else {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
    }
    val barHeight = when {
        immersive -> 50.dp
        floating -> NAV_DOCK_FLOATING_PILL_HEIGHT
        else -> NAV_DOCK_DOCKED_HEIGHT
    }
    val dockAlpha by animateFloatAsState(
        targetValue = if (immersive) 0.82f else 1f,
        animationSpec = tween(220),
        label = "dockImmersiveAlpha",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .graphicsLayer { alpha = dockAlpha },
        contentAlignment = Alignment.Center,
    ) {
        val compactDock = maxWidth < 480.dp
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = when {
                        !floating -> 0.dp
                        compactDock -> 10.dp
                        else -> 18.dp
                    },
                    vertical = if (floating) NAV_DOCK_FLOATING_VERTICAL_PAD else 0.dp,
                ),
            contentAlignment = Alignment.Center,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .then(if (floating) Modifier.widthIn(max = 520.dp) else Modifier)
                    .fillMaxWidth()
                    .height(barHeight)
                    .shadow(
                        elevation = if (floating) 14.dp else 0.dp,
                        shape = pillShape,
                        ambientColor = Color.Black.copy(alpha = 0.28f),
                        spotColor = Color.Black.copy(alpha = 0.18f),
                        clip = false,
                    )
                    .liquidGlassSurface(
                        shape = pillShape,
                        hazeState = hazeState,
                        fillAlpha = if (floating) 0.78f else 0.92f,
                        specularAlpha = 0.10f,
                        blurRadius = 18.dp,
                    )
                    .focusGroup()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                val edgeInset = if (floating) 6.dp else 4.dp
                val itemWidth: Dp = (maxWidth - edgeInset * 2) / NAV_DESTINATIONS.size
                val showLabels = navDockShowsLabels(itemWidth)
                val chipWidth = (itemWidth - 4.dp).coerceAtLeast(36.dp)
                val chipInset = (itemWidth - chipWidth) / 2
                val indicatorOffset by animateDpAsState(
                    targetValue = edgeInset + itemWidth * selectedIndex.coerceAtLeast(0) + chipInset,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                    label = "navIndicator",
                )
                val dark = AppColors.isDark
                val chipFill = AppColors.accent.copy(alpha = if (dark) 0.28f else 0.18f)
                val chipStroke = AppColors.accent.copy(alpha = if (dark) 0.55f else 0.42f)

                if (selectedIndex >= 0) {
                    Box(
                        modifier = Modifier
                            .offset(x = indicatorOffset)
                            .width(chipWidth)
                            .fillMaxHeight()
                            .padding(vertical = 3.dp, horizontal = 1.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(chipFill)
                            .border(
                                width = 1.dp,
                                color = chipStroke,
                                shape = RoundedCornerShape(14.dp),
                            ),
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
                            showLabel = showLabels,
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
}

/** Phone docks are too narrow for six labels; hide them before "Watchlist" clips. */
internal fun navDockShowsLabels(itemWidth: Dp): Boolean = itemWidth >= 62.dp

@Composable
private fun NavItem(
    destination: NavDestination,
    isSelected: Boolean,
    showLabel: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val tint by animateColorAsState(
        targetValue = when {
            isSelected -> AppColors.text
            hovered -> AppColors.text.copy(alpha = 0.92f)
            else -> AppColors.textMuted
        },
        animationSpec = tween(180),
        label = "navTint",
    )
    val scale by animateFloatAsState(
        targetValue = when {
            isSelected -> 1.04f
            hovered -> 1.03f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "navScale",
    )

    Column(
        modifier = modifier
            .fillMaxHeight()
            .hoverable(interaction)
            .semantics {
                contentDescription = destination.label
                selected = isSelected
                role = Role.Tab
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .tvFocusableClick(shape = RoundedCornerShape(14.dp), onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = destination.icon,
            contentDescription = null,
            tint = if (isSelected) AppColors.accent else tint,
            modifier = Modifier.size(
                when {
                    !showLabel && isSelected -> 22.dp
                    !showLabel -> 21.dp
                    isSelected -> 20.dp
                    else -> 19.dp
                },
            ),
        )
        if (showLabel) {
            Text(
                text = destination.label,
                color = tint,
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
