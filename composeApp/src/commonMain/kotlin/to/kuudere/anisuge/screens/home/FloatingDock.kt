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
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlin.math.abs

/**
 * One slot in the [FloatingDock].
 */
data class FloatingDockItem(
    val key: String,
    val label: String,
    val onClick: () -> Unit,
    val selected: Boolean = false,
    val badgeCount: Int = 0,
    val badgeColor: Color = Color(0xFFE50914),
    val tint: Color? = null,
    val isDividerBefore: Boolean = false,
    val content: @Composable (iconSize: Dp) -> Unit,
)

/**
 * Apple VisionOS & macOS Liquid Glass floating dock.
 * Features:
 * - Real-time frosted Haze glass blur over background content.
 * - Multi-stop translucent smoked obsidian glass with dual-layer specular rim reflections.
 * - Classic macOS parabolic magnification wave / fisheye proximity physics on hover.
 * - Luminous frosted liquid lens selection with glowing amber liquid capsule indicator.
 * - Frosted glass vertical separators and VisionOS liquid capsule tooltips.
 */
@Composable
fun FloatingDock(
    items: List<FloatingDockItem>,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    baseSize: Dp = 40.dp,
    spacing: Dp = 4.dp,
) {
    val dockShape = RoundedCornerShape(999.dp)
    var hoveredIndex by remember { mutableStateOf<Int?>(null) }

    Box(
        modifier = modifier
            // Outer ambient & drop shadow
            .shadow(
                elevation = 30.dp,
                shape = dockShape,
                spotColor = Color.Black.copy(alpha = 0.70f),
                ambientColor = Color.Black.copy(alpha = 0.45f),
            )
            .clip(dockShape)
            // Real-time Haze glass blur if available
            .then(
                if (hazeState != null) {
                    Modifier.hazeEffect(
                        state = hazeState,
                        style = HazeStyle(
                            tints = listOf(
                                HazeTint(Color(0xFF1E2235).copy(alpha = 0.42f)),
                                HazeTint(Color.White.copy(alpha = 0.08f)),
                            ),
                            blurRadius = 32.dp,
                            noiseFactor = 0.02f,
                        )
                    )
                } else Modifier
            )
            // Multi-stop liquid smoked obsidian glass
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0x8C252A3C), // Frosted top refraction catch-light
                        Color(0x9E121420), // Smoked translucent core
                        Color(0xB8090B12), // Deep obsidian base
                    )
                )
            )
            // Dual-layer specular edge: crisp top catch-light to delicate bottom bounce
            .border(
                BorderStroke(
                    0.9.dp,
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.50f), // Crisp top reflection
                            Color.White.copy(alpha = 0.18f),
                            Color.White.copy(alpha = 0.06f),
                            Color.White.copy(alpha = 0.24f), // Bottom bounce reflection
                        )
                    )
                ),
                dockShape,
            )
            .padding(horizontal = 9.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Inner top gloss catch-light sheen
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(dockShape)
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.White.copy(alpha = 0.12f),
                        0.4f to Color.White.copy(alpha = 0.02f),
                        1.0f to Color.Transparent,
                    )
                )
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                if (item.isDividerBefore) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .width(1.dp)
                            .height(20.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f))
                    )
                }

                // Apple macOS Parabolic Fisheye Magnification Physics
                val distance = if (hoveredIndex != null) abs(index - hoveredIndex!!) else 999
                val targetScale = when (distance) {
                    0 -> 1.28f
                    1 -> 1.14f
                    2 -> 1.05f
                    else -> 1.00f
                }
                val targetLift = when (distance) {
                    0 -> (-5.5).dp
                    1 -> (-2.5).dp
                    2 -> (-0.8).dp
                    else -> 0.dp
                }

                DockSlot(
                    item = item,
                    baseSize = baseSize,
                    isDirectlyHovered = hoveredIndex == index,
                    targetScale = targetScale,
                    targetLift = targetLift,
                    onHoverChange = { isHovered ->
                        if (isHovered) {
                            hoveredIndex = index
                        } else if (hoveredIndex == index) {
                            hoveredIndex = null
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun DockSlot(
    item: FloatingDockItem,
    baseSize: Dp,
    isDirectlyHovered: Boolean,
    targetScale: Float,
    targetLift: Dp,
    onHoverChange: (Boolean) -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()

    LaunchedEffect(hovered) {
        onHoverChange(hovered)
    }

    // Apple spring physics for parabolic wave & lift
    val iconLift by animateDpAsState(
        targetValue = targetLift,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessLow),
        label = "dock_lift",
    )
    val iconScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessLow),
        label = "dock_scale",
    )

    // Liquid Glass lens styling:
    // - Selected: Frosted translucent liquid glass lens with bright specular highlight
    // - Directly Hovered: Soft ambient glass hover glow
    // - Tinted (Donate/Logout): Gentle color wash on hover only
    val slotBg = when {
        item.selected -> Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.24f),
                Color.White.copy(alpha = 0.12f),
            )
        )
        isDirectlyHovered && item.tint != null -> Brush.radialGradient(
            listOf(
                item.tint.copy(alpha = 0.22f),
                item.tint.copy(alpha = 0.08f),
            )
        )
        isDirectlyHovered -> Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.15f),
                Color.White.copy(alpha = 0.08f),
            )
        )
        else -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
    }

    val slotBorder = when {
        item.selected -> BorderStroke(
            0.9.dp,
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.65f),
                    Color.White.copy(alpha = 0.22f),
                )
            )
        )
        isDirectlyHovered && item.tint != null -> BorderStroke(0.5.dp, item.tint.copy(alpha = 0.40f))
        isDirectlyHovered -> BorderStroke(0.5.dp, Color.White.copy(alpha = 0.28f))
        else -> null
    }

    Box(
        modifier = Modifier
            .size(width = baseSize, height = baseSize + 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Slot clickable liquid capsule
            Box(
                modifier = Modifier
                    .size(baseSize)
                    .offset(y = iconLift)
                    .hoverable(inter)
                    .clip(CircleShape)
                    .background(slotBg)
                    .then(
                        if (slotBorder != null) Modifier.border(slotBorder, CircleShape)
                        else Modifier
                    )
                    .tvFocusableClick(shape = CircleShape, onClick = item.onClick),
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

                // Apple Notification / Unread Badge
                if (item.badgeCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 2.dp, end = 2.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(item.badgeColor)
                            .border(1.dp, Color(0xFF10121A), CircleShape),
                    )
                }
            }

            // Apple macOS Active Indicator (Glowing Amber Liquid Capsule)
            if (item.selected) {
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(width = 11.dp, height = 3.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFFF59E0B).copy(alpha = 0.5f),
                                    Color(0xFFF59E0B),
                                    Color(0xFFF59E0B).copy(alpha = 0.5f),
                                )
                            )
                        ),
                )
            } else {
                Spacer(Modifier.height(5.dp))
            }
        }

        // Frosted Liquid Capsule Tooltip on Hover
        AnimatedVisibility(
            visible = isDirectlyHovered,
            enter = fadeIn(tween(90)) + slideInVertically(tween(90)) { it / 2 },
            exit = fadeOut(tween(70)) + slideOutVertically(tween(70)) { it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = -(baseSize + 14.dp)),
        ) {
            Box(
                modifier = Modifier
                    .shadow(10.dp, RoundedCornerShape(999.dp), spotColor = Color.Black.copy(alpha = 0.55f))
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xF2161926))
                    .border(0.5.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 9.5.dp, vertical = 3.5.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = item.label,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                    maxLines = 1,
                )
            }
        }
    }
}
