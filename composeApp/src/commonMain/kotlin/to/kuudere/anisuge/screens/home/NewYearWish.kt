package com.r3ap3redit.anisurgex.screens.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val Gold = Color(0xFFF5C542)
private val Rose = Color(0xFFFF6B8A)

/** Short spark burst behind the home greeting. Draws nothing outside New Year's Eve through 7 Jan. */
@Composable
fun NewYearWishFrame(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    if (!isNewYearGreeting()) {
        content()
        return
    }
    val tick = rememberInfiniteTransition(label = "new-year")
    val phase = tick.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2800, easing = LinearEasing), RepeatMode.Restart),
        label = "phase",
    )
    Box(modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Canvas(Modifier.matchParentSize()) {
            val cx = size.width * 0.22f
            val cy = size.height * 0.45f
            repeat(10) { i ->
                val angle = (i / 10f) * 2f * PI.toFloat() + phase.value * 0.6f
                val reach = 18f + (i % 3) * 10f + phase.value * 16f
                val alpha = (1f - phase.value).coerceIn(0.15f, 0.9f)
                drawCircle(
                    color = if (i % 2 == 0) Gold.copy(alpha = alpha) else Rose.copy(alpha = alpha * 0.8f),
                    radius = 2.2f,
                    center = Offset(cx + cos(angle) * reach, cy + sin(angle) * reach * 0.55f),
                )
            }
        }
        content()
    }
}
