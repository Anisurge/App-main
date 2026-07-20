package com.r3ap3redit.anisurgex.screens.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.navFocusChain
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * Liquid OS–style floating dock: stadium glass capsule, strong backdrop blur,
 * specular rim, soft frosted tile behind the selected tab.
 */
@Composable
actual fun LiquidGlassBottomBar(
    selectedTab: AnisugTab,
    onTabSelect: (AnisugTab) -> Unit,
    hazeState: HazeState,
    modifier: Modifier
) {
    val tabs = remember {
        listOf(
            BottomNavItem(AnisugTab.Calendar, Icons.Outlined.CalendarToday, "Schedule"),
            BottomNavItem(AnisugTab.Home, Icons.Outlined.Home, "Home"),
            BottomNavItem(AnisugTab.Search, Icons.Default.Search, "Search"),
            BottomNavItem(AnisugTab.Bookmarks, Icons.Outlined.Bookmarks, "Watchlist"),
            BottomNavItem(AnisugTab.Settings, Icons.Outlined.Settings, "Settings"),
        )
    }
    val selectedIndex = tabs.indexOfFirst { it.tab == selectedTab }.coerceAtLeast(0)
    val focusRequesters = remember { List(tabs.size) { FocusRequester() } }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        BlurPillSurface(
            selectedIndex = selectedIndex,
            tabCount = tabs.size,
            hazeState = hazeState,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp)
                .focusGroup()
        ) {
            tabs.forEachIndexed { index, item ->
                BlurNavIcon(
                    icon = item.icon,
                    contentDescription = item.label,
                    isSelected = index == selectedIndex,
                    modifier = Modifier.navFocusChain(index, focusRequesters, horizontal = true),
                    onClick = { onTabSelect(item.tab) },
                )
            }
        }
    }
}

@Composable
private fun BlurPillSurface(
    selectedIndex: Int,
    tabCount: Int,
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    // True stadium capsule (Liquid Glass dock)
    val navShape = RoundedCornerShape(percent = 50)
    // Soft squircle under the active icon
    val tileShape = RoundedCornerShape(16.dp)
    val isDark = AppColors.isDark

    val transition = updateTransition(targetState = selectedIndex, label = "liquidDock")
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier.shadow(
            elevation = 18.dp,
            shape = navShape,
            ambientColor = Color.Black.copy(alpha = 0.35f),
            spotColor = Color.Black.copy(alpha = 0.28f),
            clip = false,
        ),
        contentAlignment = Alignment.CenterStart
    ) {
        val rowPadPx = with(density) { 6.dp.toPx() }
        val tabWidthPx = (constraints.maxWidth.toFloat() - rowPadPx * 2f) / tabCount
        val tileInsetPx = with(density) { 4.dp.toPx() }
        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
        val animatedIndex by transition.animateFloat(
            transitionSpec = { spring(dampingRatio = 0.82f, stiffness = 480f) },
            label = "liquidDockIndex"
        ) { it.toFloat() }
        val selectedOffsetPx by remember(animatedIndex, tabWidthPx, isLtr, rowPadPx, tileInsetPx) {
            derivedStateOf {
                if (isLtr) {
                    rowPadPx + animatedIndex * tabWidthPx + tileInsetPx
                } else {
                    constraints.maxWidth - rowPadPx - (animatedIndex + 1f) * tabWidthPx + tileInsetPx
                }
            }
        }
        val selectedOffsetDp = with(density) { selectedOffsetPx.toDp() }
        val tileWidthDp = with(density) { (tabWidthPx - tileInsetPx * 2f).toDp() }

        // ── Outer glass capsule ──────────────────────────────────────────
        Box(
            modifier = Modifier
                .height(58.dp)
                .fillMaxWidth()
                .clip(navShape)
                .hazeEffect(
                    state = hazeState,
                    style = HazeStyle(
                        // Keep tints light so poster art shows through (Liquid OS dock).
                        tints = listOf(
                            HazeTint(
                                if (isDark) Color.White.copy(alpha = 0.10f)
                                else Color.White.copy(alpha = 0.28f),
                            ),
                            HazeTint(
                                if (isDark) Color.Black.copy(alpha = 0.18f)
                                else Color.White.copy(alpha = 0.18f),
                            ),
                        ),
                        blurRadius = 48.dp,
                        noiseFactor = 0.015f,
                    )
                )
                // Very light fill — heavy fill read as a solid black strip over empty padding.
                .background(
                    if (isDark) Color.White.copy(alpha = 0.06f)
                    else Color.White.copy(alpha = 0.42f),
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(
                                Color.White.copy(alpha = 0.38f),
                                Color.White.copy(alpha = 0.10f),
                                Color.White.copy(alpha = 0.04f),
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.85f),
                                Color.White.copy(alpha = 0.35f),
                                Color.Black.copy(alpha = 0.06f),
                            )
                        }
                    ),
                    shape = navShape,
                )
        ) {
            // Soft frosted tile (drawn first so icons sit on top)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = selectedOffsetDp)
                    .height(44.dp)
                    .width(tileWidthDp)
                    .clip(tileShape)
                    .background(
                        if (isDark) Color.White.copy(alpha = 0.14f)
                        else Color.Black.copy(alpha = 0.08f),
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = if (isDark) 0.16f else 0.45f),
                                Color.White.copy(alpha = if (isDark) 0.04f else 0.12f),
                            )
                        ),
                        shape = tileShape,
                    )
            )

            // Icons (receive clicks)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

@Composable
internal fun RowScope.BlurNavIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String?,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val isDark = AppColors.isDark
    val selectedTint = if (isDark) Color.White else Color.Black.copy(alpha = 0.88f)
    val idleTint = if (isDark) Color.White.copy(alpha = 0.62f) else Color.Black.copy(alpha = 0.42f)
    val animatedTint by animateColorAsState(
        targetValue = if (isSelected) selectedTint else idleTint,
        animationSpec = tween(durationMillis = 200),
        label = "liquidDockIconTint",
    )
    val animatedScale by animateFloatAsState(
        targetValue = if (isSelected) 1.08f else 1f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "liquidDockIconScale",
    )

    Box(
        modifier = modifier
            .weight(1f)
            .height(48.dp)
            .graphicsLayer {
                scaleX = animatedScale
                scaleY = animatedScale
            }
            .tvFocusableClick(shape = RoundedCornerShape(16.dp), onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = animatedTint,
            modifier = Modifier.size(23.dp)
        )
    }
}

internal data class BottomNavItem(
    val tab: AnisugTab,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String,
)
