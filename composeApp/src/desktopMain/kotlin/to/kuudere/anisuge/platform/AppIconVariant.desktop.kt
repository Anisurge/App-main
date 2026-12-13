package com.r3ap3redit.anisurgex.platform

/** Desktop builds bake the icon into the package; there is no launcher to switch. */
actual object AppIconVariant {
    actual fun isSupported(): Boolean = false
    actual fun current(): String = "default"
    actual fun apply(variant: String) {}
}
