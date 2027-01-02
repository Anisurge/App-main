package com.r3ap3redit.anisurgex.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.composeunstyled.DialogHost
import com.composeunstyled.ProvideContentColor
import com.composeunstyled.ProvideTextStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme

enum class AppThemeId(
    val id: String,
    val label: String,
    val description: String,
    val preview: Color,
    val previewEnd: Color? = null,
) {
    Light("light", "Light", "Clean light theme", Color(0xFFF5F6F8)),
    Default("default", "Mizuki", "Default Mizuki dark theme", Color(0xFFFFFFFF)),
    Amoled("amoled", "AMOLED", "Pure black with soft gray surfaces", Color(0xFF1E1E22)),
    Purple("purple", "Purple", "Kuudere purple accent", Color(0xFFBF80FF)),
    Red("red", "Cinema Red", "Streaming-style red accent", Color(0xFFE50914)),
    Ocean("ocean", "Ocean", "Deep blue with cyan accent", Color(0xFF38BDF8)),
    Midnight("midnight", "Midnight", "Indigo night with soft violet accent", Color(0xFF818CF8)),
    HighContrast("high_contrast", "High Contrast", "Brighter borders and controls", Color(0xFFFFFF00)),
    Dantotsu("dantotsu", "Dantotsu", "Dantotsu reference style with violet accent", Color(0xFF91A6FF)),
    ReDantotsu("redantotsu", "ReDantotsu", "ReDantotsu reference style with liquid glass and blue accent", Color(0xFF0091FF)),
    Sunset("sunset", "Sunset", "Red and gold blend", Color(0xFFE50914), Color(0xFFF5C542)),
    Aurora("aurora", "Aurora", "Teal and violet blend", Color(0xFF2DD4BF), Color(0xFFA78BFA)),
    Ember("ember", "Ember", "Orange and magenta blend", Color(0xFFF97316), Color(0xFFE879F9)),
    Tide("tide", "Tide", "Cyan and indigo blend", Color(0xFF22D3EE), Color(0xFF6366F1)),
    Sakura("sakura", "Sakura", "Pink and peach blend", Color(0xFFF472B6), Color(0xFFFDBA74)),
    Meadow("meadow", "Meadow", "Lime and teal blend", Color(0xFFA3E635), Color(0xFF14B8A6));

    val isBlend: Boolean get() = previewEnd != null

    companion object {
        fun fromId(id: String?): AppThemeId = entries.firstOrNull { it.id == id } ?: Default
        val solidThemes: List<AppThemeId> get() = entries.filter { !it.isBlend }
        val blendThemes: List<AppThemeId> get() = entries.filter { it.isBlend }
    }
}

// ── Legacy palette aliases ────────────────────────────────────────────────────
// These used to be fixed colours. They are now theme-aware getters that resolve from the
// active [AppColors] so the few screens importing them follow the selected theme.
val Background: Color get() = AppColors.background
val BackgroundGradient: Brush get() = AppColors.backgroundGradient
val Surface: Color get() = AppColors.surface
val SurfaceVar: Color get() = AppColors.surfaceVariant
val DarkSurface: Color get() = AppColors.surface
val OnBackground: Color get() = AppColors.text
val OnSurface: Color get() = AppColors.text
val Muted: Color get() = AppColors.textMuted
val Border: Color get() = AppColors.border
val Accent: Color get() = AppColors.accent
val Error: Color get() = AppColors.error

/** Screen background modifier that paints the active theme's atmospheric dark gradient. */
fun Modifier.appScreenBackground(): Modifier = this.background(AppColors.backgroundGradient)

/** Brand purple — kept fixed for places that intentionally want the Kuudere purple. */
val KuudereRed = Color(0xFFBF80FF)

/** Theme accessor backed by [AppColors] and [MizukiTypography] (replaces MaterialTheme). */
object MizukiTheme {
    val typography: MizukiTypography
        @Composable get() = LocalMizukiTypography.current
    val colorScheme: AppColors
        get() = AppColors
}

@Composable
fun AnisugTheme(
    themeId: AppThemeId = AppThemeId.Default,
    content: @Composable () -> Unit,
) {
    val palette = remember(themeId) { paletteFor(themeId) }
    // Push the palette into the global holder so every screen recomposes on theme change.
    applyAppPalette(palette)
    val miuixColors = remember(themeId) {
        if (palette.isDark) {
            miuixDarkColorScheme(
                primary = palette.accent,
                onPrimary = palette.onAccent,
                secondary = Color(0xFF3A3A40),
                onSecondary = Color.White,
                background = palette.background,
                onBackground = palette.text,
                surface = palette.surface,
                onSurface = palette.text,
                surfaceVariant = palette.surfaceVariant,
                onSurfaceSecondary = palette.textMuted,
                outline = palette.border,
                dividerLine = palette.border,
                surfaceContainer = palette.surface,
                onSurfaceContainer = palette.text,
                surfaceContainerHigh = palette.surfaceVariant,
                onSurfaceContainerHigh = palette.text,
                error = palette.error,
            )
        } else {
            miuixLightColorScheme(
                primary = palette.accent,
                onPrimary = palette.onAccent,
                background = palette.background,
                onBackground = palette.text,
                surface = palette.surface,
                onSurface = palette.text,
                surfaceVariant = palette.surfaceVariant,
                onSurfaceSecondary = palette.textMuted,
                outline = palette.border,
                dividerLine = palette.border,
                surfaceContainer = palette.surface,
                onSurfaceContainer = palette.text,
                surfaceContainerHigh = palette.surfaceVariant,
                onSurfaceContainerHigh = palette.text,
                error = palette.error,
            )
        }
    }
    val typography = MizukiPlayerTypography()
    CompositionLocalProvider(LocalMizukiTypography provides typography) {
        ProvideContentColor(palette.text) {
            ProvideTextStyle(typography.bodyMedium.copy(color = palette.text)) {
                MiuixTheme(colors = miuixColors) {
                    DialogHost(modifier = Modifier.fillMaxSize()) {
                        content()
                    }
                }
            }
        }
    }
}
