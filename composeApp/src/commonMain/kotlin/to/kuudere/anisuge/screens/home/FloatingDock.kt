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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
    val content: @Composable (iconSize: Dp) -> Unit,
)

/**
 * Ultra-clean Apple macOS styled floating glass dock.
 * Frosted glass background, smooth non-overlapping hover lift physics,
 * and high-contrast active pill indicator.
 */
@Composable
fun FloatingDock(
    items: List<FloatingDockItem>,
    modifier: Modifier = Modifier,
    baseSize: Dp = 38.dp,
    spacing: Dp = 5.dp,
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 20.dp,
                shape = RoundedCornerShape(999.dp),
                spotColor = Color.Black.copy(alpha = 0.50f),
                ambientColor = Color.Black.copy(alpha = 0.35f),
            )
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0xE614141E))
            .border(
                BorderStroke(
                    0.75.dp,
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.22f),
                            Color.White.copy(alpha = 0.06f),
                        )
                    )
                ),
                RoundedCornerShape(999.dp),
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEach { item ->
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

    // Smooth subtle hover lift & icon scale without expanding slot bounds
    val iconLift by animateDpAsState(
        targetValue = if (hovered && !item.selected) (-3).dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "dock_icon_lift",
    )
    val iconScale by animateFloatAsState(
        targetValue = if (hovered) 1.14f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "dock_icon_scale",
    )

    val slotBg = when {
        item.selected -> Color.White
        item.tint != null -> item.tint.copy(alpha = if (hovered) 0.22f else 0.12f)
        hovered -> Color.White.copy(alpha = 0.14f)
        else -> Color.Transparent
    }

    Box(
        modifier = Modifier.size(baseSize),
        contentAlignment = Alignment.Center,
    ) {
        // Slot clickable pill
        Box(
            modifier = Modifier
                .size(baseSize)
                .offset(y = iconLift)
                .hoverable(inter)
                .clip(CircleShape)
                .background(slotBg)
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

            // Notification / Unread Badge
            if (item.badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 2.dp, end = 2.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(item.badgeColor)
                        .border(1.dp, Color(0xFF14141E), CircleShape),
                )
            }
        }

        // Clean Frosted Tooltip on Hover
        AnimatedVisibility(
            visible = hovered,
            enter = fadeIn(tween(90)) + slideInVertically(tween(90)) { it / 3 },
            exit = fadeOut(tween(70)) + slideOutVertically(tween(70)) { it / 3 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = -(baseSize + 12.dp)),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xF01C1C28))
                    .border(0.5.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.5.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = item.label,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}
