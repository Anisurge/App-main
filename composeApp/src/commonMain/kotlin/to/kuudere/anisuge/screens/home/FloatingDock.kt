package com.r3ap3redit.anisurgex.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * One slot in the [FloatingDock].
 */
data class FloatingDockItem(
    val key: String,
    val label: String,
    val onClick: () -> Unit,
    val selected: Boolean = false,
    val badgeCount: Int = 0,
    val badgeColor: Color = Color(0xFFEF4444),
    val tint: Color? = null,
    val isDividerBefore: Boolean = false,
    val content: @Composable (iconSize: Dp) -> Unit,
)

/**
 * Apple TV & macOS Minimalist Liquid Glass Floating Dock.
 *
 * Clean, bespoke design:
 * - Ultra-slim frosted obsidian glass capsule with real-time Haze background blur.
 * - Consistent monochrome icon hierarchy (no noisy rainbow colors).
 * - Refined Apple-style active state: soft translucent accent lens with centered glowing active pip.
 * - Perfectly unclipped notification badges with high-contrast borders.
 * - Subtle tactile hover elevation (-2.5dp) with silky spring physics.
 * - Hairline glass dividers between functional groups.
 */
@Composable
fun FloatingDock(
    items: List<FloatingDockItem>,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    baseSize: Dp = 38.dp,
    spacing: Dp = 2.dp,
) {
    val dockShape = RoundedCornerShape(999.dp)

    Box(
        modifier = modifier
            .shadow(
                elevation = 24.dp,
                shape = dockShape,
                spotColor = Color.Black.copy(alpha = 0.75f),
                ambientColor = Color.Black.copy(alpha = 0.45f),
            )
            .clip(dockShape)
            .then(
                if (hazeState != null) {
                    Modifier.hazeEffect(
                        state = hazeState,
                        style = HazeStyle(
                            tints = listOf(
                                HazeTint(Color(0xFF0C0E17).copy(alpha = 0.60f)),
                                HazeTint(Color.White.copy(alpha = 0.04f)),
                            ),
                            blurRadius = 30.dp,
                            noiseFactor = 0.01f,
                        )
                    )
                } else Modifier
            )
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xE6141724),
                        Color(0xF00B0D15),
                        Color(0xF807080E),
                    )
                )
            )
            .border(
                BorderStroke(
                    0.8.dp,
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.35f),
                            Color.White.copy(alpha = 0.12f),
                            Color.White.copy(alpha = 0.04f),
                            Color.White.copy(alpha = 0.16f),
                        )
                    )
                ),
                dockShape,
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
                if (item.isDividerBefore) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .width(0.75.dp)
                            .height(18.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.20f),
                                        Color.Transparent,
                                    )
                                )
                            )
                    )
                }

                DockSlot(
                    item = item,
                    baseSize = baseSize,
                )
            }
        }
    }
}

@Composable
private fun DockSlot(
    item: FloatingDockItem,
    baseSize: Dp,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()

    val iconLift by animateDpAsState(
        targetValue = if (hovered) (-2.5).dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "dock_lift",
    )
    val iconScale by animateFloatAsState(
        targetValue = if (hovered) 1.06f else 1.00f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "dock_scale",
    )

    val slotShape = RoundedCornerShape(10.dp)

    val slotBg = when {
        item.selected -> Brush.verticalGradient(
            listOf(
                AppColors.accent.copy(alpha = 0.26f),
                AppColors.accent.copy(alpha = 0.10f),
            )
        )
        hovered -> Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.03f),
            )
        )
        else -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
    }

    val slotBorder = when {
        item.selected -> BorderStroke(
            0.75.dp,
            Brush.verticalGradient(
                listOf(
                    AppColors.accent.copy(alpha = 0.70f),
                    Color.White.copy(alpha = 0.30f),
                    AppColors.accent.copy(alpha = 0.35f),
                )
            )
        )
        hovered -> BorderStroke(0.75.dp, Color.White.copy(alpha = 0.18f))
        else -> null
    }

    Box(
        modifier = Modifier
            .size(baseSize)
            .offset(y = iconLift),
        contentAlignment = Alignment.Center,
    ) {
        // Inner button container (clipped for background/border, NOT clipping badge)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hoverable(inter)
                .then(
                    if (item.selected) {
                        Modifier.shadow(
                            elevation = 6.dp,
                            shape = slotShape,
                            spotColor = AppColors.accent.copy(alpha = 0.40f),
                            ambientColor = AppColors.accent.copy(alpha = 0.20f),
                        )
                    } else Modifier
                )
                .clip(slotShape)
                .background(slotBg)
                .then(
                    if (slotBorder != null) Modifier.border(slotBorder, slotShape)
                    else Modifier
                )
                .tvFocusableClick(shape = slotShape, onClick = item.onClick),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier.graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                },
                contentAlignment = Alignment.Center,
            ) {
                item.content(baseSize * 0.48f)
            }
        }

        // Notification / Unread Badge (UNCLIPPED, sits cleanly on top-right)
        if (item.badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-1).dp)
                    .defaultMinSize(minWidth = 14.dp, minHeight = 14.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(item.badgeColor)
                    .border(1.2.dp, Color(0xFF090A12), RoundedCornerShape(999.dp))
                    .padding(horizontal = 3.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (item.badgeCount > 99) "99+" else item.badgeCount.toString(),
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.2).sp,
                    maxLines = 1,
                )
            }
        }

        // Minimalist Frosted Tooltip on Hover
        AnimatedVisibility(
            visible = hovered,
            enter = fadeIn(tween(70)) + slideInVertically(tween(70)) { it / 3 },
            exit = fadeOut(tween(50)) + slideOutVertically(tween(50)) { it / 3 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = -(baseSize + 6.dp)),
        ) {
            Box(
                modifier = Modifier
                    .shadow(10.dp, RoundedCornerShape(999.dp), spotColor = Color.Black.copy(0.70f))
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xF212141F))
                    .border(0.6.dp, Color.White.copy(0.18f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 9.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = item.label,
                    color = Color.White,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = (-0.1).sp,
                    maxLines = 1,
                )
            }
        }
    }
}
