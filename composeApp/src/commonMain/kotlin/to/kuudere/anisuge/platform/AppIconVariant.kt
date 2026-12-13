package com.r3ap3redit.anisurgex.platform

import androidx.compose.ui.graphics.Color

data class AppIconOption(val id: String, val label: String, val swatch: Color?)

/** Curated launcher icon variants the app ships. A null swatch means the default Mizuki logo. */
object AppIconOptions {
    val all: List<AppIconOption> = listOf(
        AppIconOption("default", "Mizuki", null),
        AppIconOption("midnight", "Midnight", Color(0xFF0B0B10)),
        AppIconOption("sakura", "Sakura", Color(0xFFFF6B9D)),
        AppIconOption("ocean", "Ocean", Color(0xFF3B82F6)),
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
