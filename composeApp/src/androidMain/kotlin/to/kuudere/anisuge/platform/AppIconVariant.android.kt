package com.r3ap3redit.anisurgex.platform

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.edit

actual object AppIconVariant {
    /**
     * Manifest namespace — activity-alias class names expand against it, even
     * though the installed package id is the applicationId (com.r3ap3redit.mizuki).
     */
    private const val NAMESPACE = "com.r3ap3redit.anisurgex"

    private val aliases = listOf(
        "default" to "IconDefault",
        "dr_doom" to "IconDrDoom",
        "dune_part_3" to "IconDunePart3",
        "spider_verse" to "IconSpiderVerse",
        "godzilla_kong_supernova" to "IconGodzillaKongSupernova",
        "superman_man_of_tomorrow" to "IconSupermanManOfTomorrow",
        "batman" to "IconBatman",
        "hunt_for_gollum" to "IconHuntForGollum",
        "avengers_secret_wars" to "IconAvengersSecretWars",
        "one_piece" to "IconOnePiece",
        "infinity_castle" to "IconInfinityCastle",
        "solo_leveling" to "IconSoloLeveling",
        "haikyu" to "IconHaikyu",
        "eminence_in_shadow" to "IconEminenceInShadow",
        "kaiju_no_8" to "IconKaijuNo8",
        "sakura" to "IconSakura",
        "ocean" to "IconOcean",
        "premium" to "IconPremium",
        "neon" to "IconNeon",
        "mythical" to "IconMythical",
    )

    private fun component(cls: String): ComponentName =
        ComponentName(androidAppContext.packageName, "$NAMESPACE.$cls")

    actual fun isSupported(): Boolean = true

    actual fun current(): String {
        val pm = androidAppContext.packageManager
        // apply() sets an explicit state on every alias; a fresh install still
        // reports DEFAULT for all of them, which is the manifest's IconDefault.
        for ((id, cls) in aliases) {
            if (pm.getComponentEnabledSetting(component(cls)) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                return id
            }
        }
        return "default"
    }

    // January 1, 2027 at midnight in India.
    private const val DOOM_DEFAULT_END_MS = 1798741800000L
    private const val AUTOMATIC_ICON = "automatic_icon"

    private val preferences
        get() = androidAppContext.getSharedPreferences("launcher_icon", Context.MODE_PRIVATE)

    internal fun refreshTemporaryDefault() {
        val pm = androidAppContext.packageManager
        val hasExplicitAlias = aliases.any { (_, cls) ->
            pm.getComponentEnabledSetting(component(cls)) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        }
        val automatic = preferences.getBoolean(AUTOMATIC_ICON, false)
        if (hasExplicitAlias && !automatic) return

        val inCampaign = System.currentTimeMillis() < DOOM_DEFAULT_END_MS
        val desired = if (inCampaign) "dr_doom" else "default"
        if (current() == desired) return

        setAlias(desired)
        preferences.edit { putBoolean(AUTOMATIC_ICON, inCampaign) }
    }

    actual fun apply(variant: String) {
        if (aliases.none { it.first == variant }) return
        setAlias(variant)
        preferences.edit { remove(AUTOMATIC_ICON) }
    }

    private fun setAlias(variant: String) {
        val target = aliases.firstOrNull { it.first == variant } ?: return
        val pm = androidAppContext.packageManager
        // Enable the new entry first so the launcher never sees zero icons.
        pm.setComponentEnabledSetting(
            component(target.second),
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP,
        )
        for ((_, cls) in aliases) {
            if (cls == target.second) continue
            pm.setComponentEnabledSetting(
                component(cls),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP,
            )
        }
    }
}
