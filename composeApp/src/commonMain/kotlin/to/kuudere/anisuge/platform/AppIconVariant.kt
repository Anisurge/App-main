package com.r3ap3redit.anisurgex.platform

import androidx.compose.ui.graphics.Color
import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.icon_mythical
import anisurge.composeapp.generated.resources.icon_neon
import anisurge.composeapp.generated.resources.icon_ocean
import anisurge.composeapp.generated.resources.icon_premium
import anisurge.composeapp.generated.resources.icon_sakura
import org.jetbrains.compose.resources.DrawableResource

data class AppIconOption(
    val id: String,
    val label: String,
    val swatch: Color?,
    val preview: DrawableResource? = null,
)

/** Curated launcher icon variants the app ships. A null preview means the default Mizuki logo. */
object AppIconOptions {
    val all: List<AppIconOption> = listOf(
        AppIconOption("default", "Mizuki", null),
        AppIconOption("sakura", "Sakura", Color(0xFFFF6B9D), Res.drawable.icon_sakura),
        AppIconOption("ocean", "Ocean", Color(0xFF3B82F6), Res.drawable.icon_ocean),
        AppIconOption("premium", "Premium", Color(0xFFD4AF37), Res.drawable.icon_premium),
        AppIconOption("neon", "Neon", Color(0xFF7C5CFF), Res.drawable.icon_neon),
        AppIconOption("mythical", "Mythical", Color(0xFF111111), Res.drawable.icon_mythical),
    )
}

/**
 * Switches the launcher icon between the bundled variants. On Android the
 * entries are activity-aliases; apply() enables the chosen alias and disables
 * the rest, so the OS itself remembers the choice. Unsupported platforms
 * report [isSupported] false and the setting is hidden.
 */
expect object AppIconVariant {
    fun isSupported(): Boolean

    /** Id of the active variant ("default" when nothing was switched yet). */
    fun current(): String

    /** Applies the variant; unknown ids are ignored. */
    fun apply(variant: String)
}
