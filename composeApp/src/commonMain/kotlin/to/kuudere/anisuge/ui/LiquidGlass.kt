package com.r3ap3redit.anisurgex.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.r3ap3redit.anisurgex.theme.AppColors
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

/**
 * iOS 18-style "Liquid Glass" surface recipe.
 *
 * Layers (bottom to top):
 *  1. Real background blur via Haze (content behind stays sharp — this is what
 *     makes it feel like glass instead of a flat translucent panel).
 *  2. Vertical vibrancy gradient — lighter at the top, darker at the bottom,
 *     matching Apple's dark-mode tab bar / toolbar fill.
 *  3. Diagonal specular reflection — the "wet" highlight that sweeps across
 *     the top-left of the glass.
 *  4. Top meniscus hairline — the bright 1px edge at the top that catches
 *     light (signature of iOS liquid glass).
 *  5. Inset rim stroke — subtle full-perimeter highlight for edge definition.
 *
 * When no [hazeState] is provided the modifier falls back to a plain
 * translucent gradient so it still works on platforms without Haze.
 */
@Composable
fun Modifier.liquidGlassSurface(
    shape: Shape = MizukiSquircleShape(28.dp),
    hazeState: HazeState? = null,
    /** 0..1 strength of the vibrancy fill over the blur. */
    fillAlpha: Float = 0.72f,
    /** 0..1 strength of the specular reflection. */
    specularAlpha: Float = 0.16f,
    blurRadius: Dp = 36.dp,
): Modifier {
    val dark = AppColors.isDark
    var m = this.clip(shape)

    // 1. Real blur of whatever is behind.
    if (hazeState != null) {
        m = m.hazeEffect(
            state = hazeState,
            style = HazeStyle(
                tints = listOf(
                    HazeTint(
                        if (dark) Color(0xFF1C1C1E).copy(alpha = 0.55f * fillAlpha)
                        else Color.White.copy(alpha = 0.60f * fillAlpha),
                    ),
                ),
                blurRadius = blurRadius,
                noiseFactor = 0.015f,
            ),
        )
    }

    // 2 + 3 + 4 + 5 — vibrancy fill, specular, hairline, rim.
    // Dark mode: very translucent so the Haze blur dominates (true glass).
    return m
        .background(
            Brush.verticalGradient(
                if (dark) listOf(
                    Color.White.copy(alpha = 0.06f * fillAlpha),
                    Color(0xFF1C1C1E).copy(alpha = 0.42f * fillAlpha),
                    Color(0xFF0A0A0C).copy(alpha = 0.55f * fillAlpha),
                ) else listOf(
                    Color.White.copy(alpha = 0.72f * fillAlpha),
                    Color(0xFFF2F2F7).copy(alpha = 0.62f * fillAlpha),
                    Color(0xFFE5E5EA).copy(alpha = 0.55f * fillAlpha),
                ),
            ),
        )
        .drawWithCache {
            val radius = when (shape) {
                is RoundedCornerShape -> {
                    val tl = shape.topStart.toPx(size, this)
                    CornerRadius(tl.coerceAtMost(size.height / 2f))
                }
                is MizukiSquircleShape -> {
                    val r = with(this) { shape.cornerRadius.toPx() }
                    CornerRadius(r.coerceAtMost(size.height / 2f))
                }
                else -> CornerRadius(size.height / 2f)
            }
            // 3. Diagonal specular reflection (top-left light sweep) — subtle in dark mode.
            val specular = Brush.linearGradient(
                0f to Color.White.copy(alpha = specularAlpha),
                0.25f to Color.White.copy(alpha = specularAlpha * 0.20f),
                0.55f to Color.Transparent,
                1f to Color.White.copy(alpha = specularAlpha * 0.35f),
                start = Offset.Zero,
                end = Offset(size.width, size.height * 1.4f),
            )
            // 4. Top meniscus — bright hairline at the top edge.
            val topLine = Brush.horizontalGradient(
                0f to Color.Transparent,
                0.15f to Color.White.copy(alpha = if (dark) 0.22f else 0.55f),
                0.85f to Color.White.copy(alpha = if (dark) 0.22f else 0.55f),
                1f to Color.Transparent,
            )
            // 5. Rim — full-perimeter inset stroke for edge definition.
            val rim = Brush.linearGradient(
                0f to Color.White.copy(alpha = if (dark) 0.16f else 0.45f),
                0.30f to Color.White.copy(alpha = 0.04f),
                0.60f to Color.White.copy(alpha = 0.015f),
                0.85f to Color.White.copy(alpha = 0.06f),
                1f to Color.White.copy(alpha = if (dark) 0.12f else 0.32f),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            )
            val stroke = 1.dp.toPx()
            onDrawWithContent {
                drawRoundRect(specular, cornerRadius = radius)
                drawContent()
                // Top meniscus hairline (drawn after content so it sits on top).
                drawRect(
                    topLine,
                    topLeft = Offset(0f, 0f),
                    size = Size(size.width, stroke.coerceAtLeast(1f)),
                )
                drawRoundRect(
                    rim,
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(
                        (size.width - stroke).coerceAtLeast(0f),
                        (size.height - stroke).coerceAtLeast(0f),
                    ),
                    cornerRadius = CornerRadius(
                        ((size.height - stroke) / 2f).coerceAtLeast(0f),
                    ),
                    style = Stroke(stroke),
                )
            }
        }
}

/**
 * Small circular glass chip used for selected tab slots, icon buttons, etc.
 * Lighter specular + stronger top highlight — reads as a raised glass bead.
 */
@Composable
fun Modifier.liquidGlassChip(
    hazeState: HazeState? = null,
    selected: Boolean = false,
): Modifier {
    val dark = AppColors.isDark
    var m = this.clip(CircleShape)
    if (hazeState != null) {
        m = m.hazeEffect(
            state = hazeState,
            style = HazeStyle(
                tints = listOf(
                    HazeTint(
                        (if (selected) AppColors.accent else if (dark) Color(0xFF2C2C2E) else Color.White)
                            .copy(alpha = if (selected) 0.28f else 0.42f),
                    ),
                ),
                blurRadius = 24.dp,
                noiseFactor = 0.01f,
            ),
        )
    }
    return m
        .background(
            Brush.verticalGradient(
                if (selected) listOf(
                    AppColors.accent.copy(alpha = 0.38f),
                    AppColors.accent.copy(alpha = 0.22f),
                ) else if (dark) listOf(
                    Color.White.copy(alpha = 0.14f),
                    Color.White.copy(alpha = 0.05f),
                ) else listOf(
                    Color.White.copy(alpha = 0.75f),
                    Color(0xFFE5E5EA).copy(alpha = 0.55f),
                ),
            ),
        )
        .drawWithCache {
            val radius = CornerRadius(size.height / 2f)
            val stroke = 1.dp.toPx()
            val specular = Brush.linearGradient(
                0f to Color.White.copy(alpha = if (selected) 0.45f else 0.22f),
                0.4f to Color.Transparent,
                1f to Color.White.copy(alpha = 0.08f),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            )
            val rim = Brush.linearGradient(
                0f to Color.White.copy(alpha = if (dark) 0.40f else 0.70f),
                0.35f to Color.White.copy(alpha = 0.06f),
                0.70f to Color.White.copy(alpha = 0.02f),
                1f to Color.White.copy(alpha = if (dark) 0.22f else 0.45f),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            )
            onDrawWithContent {
                drawRoundRect(specular, cornerRadius = radius)
                drawContent()
                drawRoundRect(
                    rim,
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(
                        (size.width - stroke).coerceAtLeast(0f),
                        (size.height - stroke).coerceAtLeast(0f),
                    ),
                    cornerRadius = CornerRadius(((size.height - stroke) / 2f).coerceAtLeast(0f)),
                    style = Stroke(stroke),
                )
            }
        }
}

/**
 * iOS-style hairline border brush — bright at top, fading down.
 * Use for card / section borders to get the "lit from above" glass edge.
 */
val liquidGlassEdgeBrush: Brush
    @Composable get() = Brush.verticalGradient(
        listOf(
            AppColors.text.copy(alpha = if (AppColors.isDark) 0.22f else 0.10f),
            AppColors.text.copy(alpha = if (AppColors.isDark) 0.08f else 0.04f),
            AppColors.text.copy(alpha = if (AppColors.isDark) 0.03f else 0.02f),
            AppColors.text.copy(alpha = if (AppColors.isDark) 0.12f else 0.06f),
        ),
    )
