package com.r3ap3redit.anisurgex.platform

import androidx.compose.ui.graphics.Color
import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.icon_dr_doom
import anisurge.composeapp.generated.resources.icon_dune_part_3
import anisurge.composeapp.generated.resources.icon_mythical
import anisurge.composeapp.generated.resources.icon_neon
import anisurge.composeapp.generated.resources.icon_ocean
import anisurge.composeapp.generated.resources.icon_premium
import anisurge.composeapp.generated.resources.icon_sakura
import anisurge.composeapp.generated.resources.icon_avengers_secret_wars
import anisurge.composeapp.generated.resources.icon_batman
import anisurge.composeapp.generated.resources.icon_eminence_in_shadow
import anisurge.composeapp.generated.resources.icon_godzilla_kong_supernova
import anisurge.composeapp.generated.resources.icon_haikyu
import anisurge.composeapp.generated.resources.icon_hunt_for_gollum
import anisurge.composeapp.generated.resources.icon_infinity_castle
import anisurge.composeapp.generated.resources.icon_kaiju_no_8
import anisurge.composeapp.generated.resources.icon_one_piece
import anisurge.composeapp.generated.resources.icon_solo_leveling
import anisurge.composeapp.generated.resources.icon_spider_verse
import anisurge.composeapp.generated.resources.icon_superman_man_of_tomorrow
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
        AppIconOption("dr_doom", "Doctor Doom", Color(0xFF42654E), Res.drawable.icon_dr_doom),
        AppIconOption("dune_part_3", "Dune: Part Three", Color(0xFFC68448), Res.drawable.icon_dune_part_3),
        AppIconOption("spider_verse", "Spider-Man: Beyond the Spider-Verse", Color(0xFFD3465D), Res.drawable.icon_spider_verse),
        AppIconOption("godzilla_kong_supernova", "Godzilla x Kong: Supernova", Color(0xFFE47F36), Res.drawable.icon_godzilla_kong_supernova),
        AppIconOption("superman_man_of_tomorrow", "Superman: Man of Tomorrow", Color(0xFF4076C0), Res.drawable.icon_superman_man_of_tomorrow),
        AppIconOption("batman", "Batman", Color(0xFF454953), Res.drawable.icon_batman),
        AppIconOption("hunt_for_gollum", "The Lord of the Rings: The Hunt for Gollum", Color(0xFF9F8142), Res.drawable.icon_hunt_for_gollum),
        AppIconOption("avengers_secret_wars", "Avengers: Secret Wars", Color(0xFF8D62C8), Res.drawable.icon_avengers_secret_wars),
        AppIconOption("one_piece", "One Piece", Color(0xFFE26243), Res.drawable.icon_one_piece),
        AppIconOption("infinity_castle", "Demon Slayer: Infinity Castle", Color(0xFFAD5158), Res.drawable.icon_infinity_castle),
        AppIconOption("solo_leveling", "Solo Leveling", Color(0xFF7251CB), Res.drawable.icon_solo_leveling),
        AppIconOption("haikyu", "Haikyu!!", Color(0xFFE97E38), Res.drawable.icon_haikyu),
        AppIconOption("eminence_in_shadow", "The Eminence in Shadow", Color(0xFF655499), Res.drawable.icon_eminence_in_shadow),
        AppIconOption("kaiju_no_8", "Kaiju No. 8", Color(0xFF4A9B7C), Res.drawable.icon_kaiju_no_8),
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
