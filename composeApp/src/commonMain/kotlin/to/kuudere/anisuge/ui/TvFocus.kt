package com.r3ap3redit.anisurgex.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.FocusProperties
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Clickable that participates in D-pad / keyboard focus on all platforms.
 *
 * Focus ring only appears while focused — touch-only use is unchanged.
 * OK / Enter / DPAD_CENTER activates on a single press while focused
 * (avoids the common TV “white ring then need a second click” feel).
 *
 * Apply [focusRequester] / [focusProps] via this helper so they sit *before*
 * [focusable] — wrong order is a frequent reason Right-from-rail fails on TV.
 */
fun Modifier.tvFocusableClick(
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(8.dp),
    borderWidth: Dp = 2.dp,
    focusColor: Color = Color.White.copy(alpha = 0.95f),
    focusRequester: FocusRequester? = null,
    focusProps: (FocusProperties.() -> Unit)? = null,
    onClick: () -> Unit,
): Modifier = composed {
    var focused by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    this
        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
        .then(if (focusProps != null) Modifier.focusProperties(focusProps) else Modifier)
        .onFocusChanged { focused = it.isFocused }
        .border(
            width = if (focused) borderWidth else 0.dp,
            color = if (focused) focusColor else Color.Transparent,
            shape = shape,
        )
        .onPreviewKeyEvent { event ->
            if (!enabled) return@onPreviewKeyEvent false
            // KeyDown activates once — do not also wait for KeyUp (feels like double-press).
            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            when (event.key) {
                Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> {
                    onClick()
                    true
                }
                else -> false
            }
        }
        .focusable(enabled = enabled, interactionSource = interactionSource)
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick,
        )
}

/**
 * Wire left/right (or up/down) neighbors for a row/column of focus targets
 * so D-pad moves predictably between nav items instead of jumping into content.
 */
fun Modifier.navFocusChain(
    index: Int,
    requesters: List<FocusRequester>,
    horizontal: Boolean = true,
): Modifier {
    if (index !in requesters.indices) return this
    val prev = requesters.getOrNull(index - 1)
    val next = requesters.getOrNull(index + 1)
    return this
        .focusRequester(requesters[index])
        .focusProperties {
            if (horizontal) {
                if (prev != null) left = prev
                if (next != null) right = next
            } else {
                if (prev != null) up = prev
                if (next != null) down = next
            }
        }
}
