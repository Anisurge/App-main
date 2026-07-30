package com.r3ap3redit.anisurgex.utils

/**
 * Rewrite ASS Style Fontname / `\fn` tags so libass never asks for missing fansub faces.
 *
 * Flix packs reference Aver, Footlight, FOT-*, Masqualero, etc. without shipping fonts.
 * On Android, even "Noto Sans CJK JP" is unreliable as a family name against TTC collections
 * in mpv's `sub-font-provider=none` mode — so we force every face onto a single simple name
 * that matches a real TTF we install as [DEFAULT_FONT_FAMILY] (see SubtitleFontsBootstrap).
 */
object AssFontNormalize {
    /** Must match the family name inside the TTF we install as the softsub face. */
    const val DEFAULT_FONT_FAMILY = "Noto Serif"

    /**
     * @param forceAll when true, rewrite *every* face (including Noto Serif) onto [fallback]
     * so only one installed font is required. Default true for max reliability on Android.
     * Prefer a CJK-capable [fallback] (e.g. "Noto Sans CJK JP") so Japanese signs aren't tofu.
     */
    fun forDevice(
        ass: String,
        fallback: String = "Noto Sans CJK JP",
        forceAll: Boolean = true,
    ): String {
        fun mapFont(raw: String): String {
            val name = raw.trim()
            if (name.isEmpty()) return fallback
            if (forceAll) return fallback
            val lower = name.lowercase()
            if (lower.startsWith("noto serif") ||
                lower.startsWith("noto sans") ||
                lower.startsWith("roboto") ||
                lower.startsWith("droid") ||
                lower == "arial" ||
                lower == "sans-serif" ||
                lower == "serif" ||
                lower == "dejavu sans" ||
                lower == "liberation sans"
            ) {
                return name
            }
            return fallback
        }

        val styleLine = Regex(
            """^(Style:\s*[^,]+,)([^,]+)(,.*)$""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE),
        )
        val fnTag = Regex("""\\fn([^\\}]+)""")

        var out = styleLine.replace(ass) { m ->
            m.groupValues[1] + mapFont(m.groupValues[2]) + m.groupValues[3]
        }
        out = fnTag.replace(out) { m ->
            "\\fn${mapFont(m.groupValues[1])}"
        }
        return out
    }
}
