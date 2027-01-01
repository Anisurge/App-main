package com.r3ap3redit.anisurgex.screens.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.theme.AppPalette
import kotlin.math.max
import kotlin.math.min

/**
 * Theme-mapped colours for [AnisugeNavBar]. Every field is derived from the
 * active palette so a theme switch recomposes the dock without hardcoded frost.
 */
internal data class NavDockThemeColors(
    val isDark: Boolean,
    val fillTop: Color,
    val fillMid: Color,
    val fillBottom: Color,
    val hazeTint: Color,
    val border: Color,
    val borderWidth: Dp,
    val idleIcon: Color,
    val hoverIcon: Color,
    val selectedIcon: Color,
    val glow: Color,
    val glowInnerAlpha: Float,
    val glowMidAlpha: Float,
    val shadowAmbient: Color,
    val shadowSpot: Color,
)

/** Approximate fill the frost paints, used to pick idle-icon contrast. */
internal fun NavDockThemeColors.resolvedFill(): Color =
    fillMid.copy(alpha = 1f)

/**
 * Map a palette onto dock colours.
 *
 * Light themes get a light frost from [AppPalette.surface]. Dark themes tint
 * the frost with that theme's surface so AMOLED stays near black and Cinema
 * Red, Ocean, Purple, and the rest keep their own hue. High Contrast uses its
 * already-strong [AppPalette.border] as a clearer rim.
 */
internal fun navDockThemeColors(
    isDark: Boolean,
    background: Color,
    surface: Color,
    surfaceVariant: Color,
    border: Color,
    text: Color,
    textMuted: Color,
    accent: Color,
): NavDockThemeColors {
    val fill = if (isDark) {
        darkDockFill(background, surface, surfaceVariant)
    } else {
        lightDockFill(surface, surfaceVariant)
    }
    val idle = idleIconForDock(fill.mid.copy(alpha = 1f), text, textMuted)
    val clearRim = isHighContrastDockBorder(border, isDark)
    return NavDockThemeColors(
        isDark = isDark,
        fillTop = fill.top,
        fillMid = fill.mid,
        fillBottom = fill.bottom,
        hazeTint = fill.haze,
        border = if (clearRim) border.copy(alpha = 1f) else border,
        borderWidth = if (clearRim) 1.5.dp else 1.dp,
        idleIcon = idle,
        hoverIcon = lerp(idle, text, 0.55f),
        selectedIcon = accent,
        glow = accent,
        glowInnerAlpha = if (isDark) 0.42f else 0.48f,
        glowMidAlpha = if (isDark) 0.18f else 0.22f,
        shadowAmbient = Color.Black.copy(alpha = if (isDark) 0.28f else 0.12f),
        shadowSpot = Color.Black.copy(alpha = if (isDark) 0.22f else 0.10f),
    )
}

internal fun navDockThemeColors(palette: AppPalette): NavDockThemeColors =
    navDockThemeColors(
        isDark = palette.isDark,
        background = palette.background,
        surface = palette.surface,
        surfaceVariant = palette.surfaceVariant,
        border = palette.border,
        text = palette.text,
        textMuted = palette.textMuted,
        accent = palette.accent,
    )

/** Reads [AppColors] so the dock follows a live theme switch. */
@Composable
internal fun navDockThemeColorsFromAppColors(): NavDockThemeColors =
    navDockThemeColors(
        isDark = AppColors.isDark,
        background = AppColors.background,
        surface = AppColors.surface,
        surfaceVariant = AppColors.surfaceVariant,
        border = AppColors.border,
        text = AppColors.text,
        textMuted = AppColors.textMuted,
        accent = AppColors.accent,
    )

private data class DockFill(
    val top: Color,
    val mid: Color,
    val bottom: Color,
    val haze: Color,
)

private fun lightDockFill(surface: Color, surfaceVariant: Color): DockFill = DockFill(
    top = Color.White.copy(alpha = 0.84f),
    mid = surface.copy(alpha = 0.78f),
    bottom = surfaceVariant.copy(alpha = 0.72f),
    haze = surface.copy(alpha = 0.58f),
)

private fun darkDockFill(
    background: Color,
    surface: Color,
    surfaceVariant: Color,
): DockFill {
    // Keep AMOLED (pure black surface) near black; other dark themes lift a
    // little with their own surfaceVariant so the capsule reads as a surface.
    val nearBlack = max(surface.red, max(surface.green, surface.blue)) < 0.03f
    val midBase = if (nearBlack) background else surface
    val topBase = if (nearBlack) lerp(background, surfaceVariant, 0.55f) else lerp(surface, surfaceVariant, 0.40f)
    val bottomBase = if (nearBlack) background else lerp(surface, background, 0.35f)
    return DockFill(
        top = topBase.copy(alpha = 0.88f),
        mid = midBase.copy(alpha = 0.84f),
        bottom = bottomBase.copy(alpha = 0.90f),
        haze = midBase.copy(alpha = 0.64f),
    )
}

private fun idleIconForDock(fill: Color, text: Color, textMuted: Color): Color {
    val mutedContrast = dockContrast(textMuted, fill)
    return if (mutedContrast >= 3.0f) textMuted else text
}

/**
 * High Contrast is the only dark palette whose border is an opaque mid gray.
 * Other dark themes use a hairline or a chromatic rim, so they keep the 1.dp stroke.
 */
internal fun isHighContrastDockBorder(border: Color, isDark: Boolean): Boolean {
    if (!isDark || border.alpha < 0.9f) return false
    val maxC = max(border.red, max(border.green, border.blue))
    val minC = min(border.red, min(border.green, border.blue))
    val gray = maxC - minC < 0.04f
    return gray && dockLuminance(border) in 0.30f..0.60f
}

internal fun dockLuminance(color: Color): Float =
    0.2126f * color.red + 0.7152f * color.green + 0.0722f * color.blue

internal fun dockContrast(foreground: Color, background: Color): Float {
    val light = max(dockLuminance(foreground), dockLuminance(background))
    val dark = min(dockLuminance(foreground), dockLuminance(background))
    return (light + 0.05f) / (dark + 0.05f)
}
