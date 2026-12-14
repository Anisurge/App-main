package com.r3ap3redit.anisurgex.platform

import android.content.ComponentName
import android.content.pm.PackageManager

actual object AppIconVariant {
    /**
     * Manifest namespace — activity-alias class names expand against it, even
     * though the installed package id is the applicationId (com.r3ap3redit.mizuki).
     */
    private const val NAMESPACE = "com.r3ap3redit.anisurgex"

    private val aliases = listOf(
        "default" to "IconDefault",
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

    actual fun apply(variant: String) {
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
