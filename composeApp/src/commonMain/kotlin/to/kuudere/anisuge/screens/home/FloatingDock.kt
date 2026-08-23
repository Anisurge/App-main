package com.r3ap3redit.anisurgex.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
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
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import kotlin.math.abs

/**
 * One slot in the [FloatingDock].
 *
 * [content] receives the resting icon size. Magnification scales the whole slot on the GPU,
 * so the icon grows with it — content must not animate its own size.
 */
data class FloatingDockItem(
    val key: String,
    val label: String,
    val onClick: () -> Unit,
    val selected: Boolean = false,
    val badgeCount: Int = 0,
    val badgeColor: Color = Color(0xFFE50914),
    /** Slot background tint override (used for accent actions like donate / logout). */
    val tint: Color? = null,
    val content: @Composable (iconSize: Dp) -> Unit,
)

/**
 * macOS-style dock: slots magnify by horizontal cursor proximity and show a label tooltip
 * on hover. Modelled on the Aceternity "floating dock" interaction.
 *
 * Layout is fixed — every slot always measures [baseSize] and magnification is a
 * `graphicsLayer` scale anchored to the slot's bottom edge. Keeping the pill width and slot
 * centres constant is what makes it smooth: animating `Modifier.size` instead re-lays out
 * the Row on every pointer move, which shifts the centres the proximity math depends on and
 * makes slots fight the cursor.
 */
@Composable
fun FloatingDock(
    items: List<FloatingDockItem>,
    modifier: Modifier = Modifier,
    baseSize: Dp = 42.dp,
    /** Size of the slot directly under the cursor. */
    maxSize: Dp = 60.dp,
    /** Cursor distance at which magnification falls off completely. */
    influence: Dp = 100.dp,
    spacing: Dp = 6.dp,
) {
    val density = LocalDensity.current
    val influencePx = with(density) { influence.toPx() }
    val maxScale = maxSize / baseSize

    // Cursor X in *root* coordinates; NaN → cursor is outside the dock (slots rest at 1x).
    // Root coordinates are used on both sides because a slot's `positionInParent` is relative
    // to its own wrapper Box, not to the Row, and would always read ~0.
    val pointerRootX = remember { mutableFloatStateOf(Float.NaN) }
    val rowRootX = remember { mutableFloatStateOf(0f) }

    val pillPadV = 8.dp
    val pillHeightPx = with(density) { (baseSize + pillPadV * 2).toPx() }
    val pillColor = if (AppColors.isDark) {
        AppColors.text.copy(alpha = 0.07f)
    } else {
        AppColors.surface.copy(alpha = 0.94f)
    }
    val pillBorder = AppColors.text.copy(alpha = if (AppColors.isDark) 0.10f else 0.07f)

    Row(
        modifier = modifier
            // Reserve room for a fully magnified slot. The pill itself is only drawn in the
            // bottom band, but the node must cover the grown icons — otherwise the cursor
            // leaves the Row when it reaches the top of a magnified slot, which would make
            // the slot shrink, re-enter and oscillate.
            .height(maxSize + pillPadV * 2)
            .onGloballyPositioned { rowRootX.value = it.positionInRoot().x }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        // Initial pass: the Row sees moves before its children, and hovering a
                        // child never exits the parent, so this stays authoritative.
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val pos = event.changes.lastOrNull()?.position
                        pointerRootX.value = if (event.type == PointerEventType.Exit || pos == null) {
                            Float.NaN
                        } else {
                            rowRootX.value + pos.x
                        }
                    }
                }
            }
            // Pill is drawn (not a background modifier) so it keeps a constant height at the
            // bottom while slots grow upward out of it.
            .drawBehind {
                val radius = CornerRadius(pillHeightPx / 2f)
                val top = size.height - pillHeightPx
                val bandSize = androidx.compose.ui.geometry.Size(size.width, pillHeightPx)
                val topLeft = androidx.compose.ui.geometry.Offset(0f, top)
                drawRoundRect(
                    color = pillColor,
                    topLeft = topLeft,
                    size = bandSize,
                    cornerRadius = radius,
                )
                drawRoundRect(
                    color = pillBorder,
                    topLeft = topLeft,
                    size = bandSize,
                    cornerRadius = radius,
                    style = Stroke(width = 1f),
                )
            }
            .padding(horizontal = 10.dp, vertical = pillPadV),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
        items.forEach { item ->
            key(item.key) {
                DockSlot(
                    item = item,
                    pointerRootX = pointerRootX,
                    influencePx = influencePx,
                    baseSize = baseSize,
                    maxScale = maxScale,
                )
            }
        }
    }
}

@Composable
private fun DockSlot(
    item: FloatingDockItem,
    pointerRootX: MutableFloatState,
    influencePx: Float,
    baseSize: Dp,
    maxScale: Float,
) {
    // Slot centre in root coordinates. Layout is fixed, so this settles on first frame.
    val centerRootX = remember { mutableFloatStateOf(Float.NaN) }
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()

    val px = pointerRootX.value
    val cx = centerRootX.value
    val proximity = if (px.isNaN() || cx.isNaN() || influencePx <= 0f) {
        0f
    } else {
        // Smoothstep falloff reads better than a hard linear ramp.
        val t = (1f - abs(px - cx) / influencePx).coerceIn(0f, 1f)
        t * t * (3f - 2f * t)
    }

    val scale by animateFloatAsState(
        targetValue = 1f + (maxScale - 1f) * proximity,
        // Critically damped and stiff: tracks the cursor tightly without wobble.
        animationSpec = spring(dampingRatio = 1f, stiffness = 900f),
        label = "dock_slot_scale",
    )

    val slotBg = when {
        item.selected -> AppColors.accent
        item.tint != null -> item.tint.copy(alpha = if (hovered) 0.20f else 0.10f)
        hovered -> AppColors.text.copy(alpha = if (AppColors.isDark) 0.16f else 0.10f)
        else -> AppColors.text.copy(alpha = if (AppColors.isDark) 0.07f else 0.05f)
    }

    Box(contentAlignment = Alignment.BottomCenter) {
        Box(
            modifier = Modifier
                .size(baseSize)
                .onGloballyPositioned {
                    centerRootX.value = it.positionInRoot().x + it.size.width / 2f
                }
                .graphicsLayer {
                    // Anchor to the bottom so slots grow up out of the pill, macOS style.
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    scaleX = scale
                    scaleY = scale
                }
                .hoverable(inter)
                .clip(CircleShape)
                .background(slotBg)
                .tvFocusableClick(shape = CircleShape, onClick = item.onClick),
            contentAlignment = Alignment.Center,
        ) {
            item.content(baseSize * 0.45f)

            if (item.badgeCount > 0) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-4).dp, y = 4.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(item.badgeColor),
                )
            }
        }

        // Tooltip clears the fully magnified slot and is not scaled with it.
        AnimatedVisibility(
            visible = hovered,
            enter = fadeIn(tween(110)) + slideInVertically(tween(110)) { it / 2 },
            exit = fadeOut(tween(80)) + slideOutVertically(tween(80)) { it / 3 },
            modifier = Modifier.offset(y = -(baseSize * maxScale + 8.dp)),
        ) {
            Text(
                text = item.label,
                color = AppColors.text,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (AppColors.isDark) Color(0xFF1B1B1F) else AppColors.surface)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}
