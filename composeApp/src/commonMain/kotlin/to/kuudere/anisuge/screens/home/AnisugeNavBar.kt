package com.r3ap3redit.anisurgex.screens.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SmartDisplay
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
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
    NavDestination(AnisugTab.Reels, "Tsuki", Icons.Outlined.SmartDisplay),
    NavDestination(AnisugTab.Search, "Search", Icons.Outlined.Search),
    NavDestination(AnisugTab.Chat, "Chat", Icons.Outlined.ChatBubbleOutline),
    NavDestination(AnisugTab.Bookmarks, "Watchlist", Icons.Outlined.BookmarkBorder),
    NavDestination(AnisugTab.Settings, "Settings", Icons.Outlined.Settings),
)

/** iOS-like blue used for the selected dock icon and its circular glow. */
internal val NAV_DOCK_SELECTED_BLUE = Color(0xFF007AFF)

/** Quiet dark line color for unselected icons on the light frost. */
internal val NAV_DOCK_ICON_IDLE = Color(0xFF2C2C2E)

/**
 * Compact bottom dock. Floating mode is a short light-frost capsule with
 * icon-only tabs. The selected tab is a blue-tinted icon with a soft circular
 * glow. Docked mode stays a bar, with the same selected treatment.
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
        RoundedCornerShape(percent = 50)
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
        val compactDock = maxWidth < 360.dp
        val outerPad = when {
            !floating -> 0.dp
            compactDock -> 4.dp
            maxWidth < 480.dp -> 14.dp
            else -> 22.dp
        }
        val available = (maxWidth - outerPad * 2).coerceAtLeast(0.dp)
        val innerPad = when {
            !floating -> 8.dp
            compactDock -> 8.dp
            else -> 16.dp
        }
        val hugWidth = innerPad * 2 + NAV_DOCK_TAP_SIZE * NAV_DESTINATIONS.size
        val pillWidth = if (floating) {
            available.coerceAtMost(hugWidth.coerceAtLeast(NAV_DOCK_TAP_SIZE * NAV_DESTINATIONS.size))
        } else {
            available
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = outerPad,
                    vertical = if (floating) NAV_DOCK_FLOATING_VERTICAL_PAD else 0.dp,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .width(pillWidth)
                    .height(barHeight)
                    .shadow(
                        elevation = if (floating) 10.dp else 0.dp,
                        shape = pillShape,
                        ambientColor = Color.Black.copy(alpha = 0.12f),
                        spotColor = Color.Black.copy(alpha = 0.10f),
                        clip = false,
                    )
                    .frostedLightDock(shape = pillShape, hazeState = hazeState)
                    .focusGroup()
                    .padding(horizontal = innerPad),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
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
}

@Composable
private fun Modifier.frostedLightDock(
    shape: Shape,
    hazeState: HazeState?,
): Modifier {
    var frost = this.clip(shape)
    if (hazeState != null) {
        frost = frost.hazeEffect(
            state = hazeState,
            style = HazeStyle(
                tints = listOf(
                    HazeTint(Color.White.copy(alpha = 0.58f)),
                ),
                blurRadius = 28.dp,
                noiseFactor = 0.02f,
            ),
        )
    }
    return frost.background(
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.78f),
                Color(0xFFF4F5F7).copy(alpha = 0.70f),
                Color(0xFFE8EAED).copy(alpha = 0.64f),
            ),
        ),
    )
}

@Composable
private fun NavItem(
    destination: NavDestination,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val tint by animateColorAsState(
        targetValue = when {
            isSelected -> NAV_DOCK_SELECTED_BLUE
            hovered -> NAV_DOCK_ICON_IDLE.copy(alpha = 0.78f)
            else -> NAV_DOCK_ICON_IDLE
        },
        animationSpec = tween(180),
        label = "navTint",
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = tween(180),
        label = "navGlow",
    )
    val scale by animateFloatAsState(
        targetValue = when {
            isSelected -> 1.04f
            hovered -> 1.03f
            else -> 1f
        },
        animationSpec = tween(160),
        label = "navScale",
    )

    Box(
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
            .tvFocusableClick(shape = CircleShape, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.size(NAV_DOCK_GLOW_SIZE),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(NAV_DOCK_GLOW_SIZE)
                    .graphicsLayer { alpha = glowAlpha }
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                NAV_DOCK_SELECTED_BLUE.copy(alpha = 0.38f),
                                NAV_DOCK_SELECTED_BLUE.copy(alpha = 0.16f),
                                Color.Transparent,
                            ),
                        ),
                        shape = CircleShape,
                    ),
            )
            Icon(
                imageVector = destination.icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(if (isSelected) 23.dp else 22.dp),
            )
        }
    }
}

/** Minimum tap target for each dock destination. */
internal val NAV_DOCK_TAP_SIZE = 44.dp

/** Soft circular glow drawn behind the selected icon. */
internal val NAV_DOCK_GLOW_SIZE = 36.dp
