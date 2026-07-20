package com.r3ap3redit.anisurgex

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.r3ap3redit.anisurgex.platform.LocalWindowScope
import com.r3ap3redit.anisurgex.platform.LocalWindowState
import com.r3ap3redit.anisurgex.platform.centerWindowOnScreen
import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.logo
import org.jetbrains.compose.resources.painterResource
import com.r3ap3redit.anisurgex.platform.DiscordRichPresenceManager
import com.sun.jna.Native
import com.sun.jna.Library

private interface CLib : Library {
    fun setlocale(category: Int, locale: String?): String?
}

/**
 * Set LC_NUMERIC=C through every available mechanism so mpv_create()
 * doesn't fail with "Non-C locale detected". Must be called at app startup,
 * before any native libraries are loaded.
 */
private fun forceLocaleC() {
    // JVM-level
    try { System.setProperty("user.language", "en") } catch (_: Exception) {}
    try { System.setProperty("user.country", "US") } catch (_: Exception) {}

    // Native setlocale through system libc
    try {
        val libName = if (System.getProperty("os.name").lowercase().contains("win")) "msvcrt" else "c"
        val clib = Native.load(libName, CLib::class.java) as CLib
        clib.setlocale(6, "C")  // LC_ALL
        clib.setlocale(1, "C")  // LC_NUMERIC
    } catch (_: Exception) {}
}

fun main() = application {
    // CRITICAL: mpv requires LC_NUMERIC=C. Set it at the very start,
    // before any native libraries are loaded. If this isn't set before
    // LibMpv.load() or mpv_create(), mpv fails with "Non-C locale detected".
    forceLocaleC()

    System.setProperty("compose.interop.blending", "true")
    CrashReporter.init(
        backendUrl = BuildConfig.CRASH_REPORTER_URL,
        appName = BuildConfig.CRASH_REPORTER_APP_NAME,
        apiKey = BuildConfig.CRASH_REPORTER_API_KEY.ifBlank { null }
    )
    fun exitWithCleanup() {
        DiscordRichPresenceManager.shutdown()
        exitApplication()
    }

    // Start floating and centered — not maximized/fullscreen. Hard-coded (0,0) on
    // multi-monitor / high-DPI Windows looks like a full-screen strip shifted right.
    val windowState = rememberWindowState(
        position = WindowPosition.Aligned(Alignment.Center),
        size = DpSize(1280.dp, 800.dp),
    )
    Window(
        onCloseRequest = ::exitWithCleanup,
        title = "Anisurge",
        state = windowState,
        undecorated = true,
        // Avoid a bright system chrome flash before Compose paints (Linux AWT).
        transparent = false,
        icon = painterResource(Res.drawable.logo)
    ) {
        // Paint the AWT content pane dark ASAP so the first frame isn't white.
        try {
            window.contentPane.background = java.awt.Color(0x0A, 0x0A, 0x0A)
            window.background = java.awt.Color(0x0A, 0x0A, 0x0A)
        } catch (_: Exception) {
        }
        // Second pass: AWT center on the monitor that hosts the window (DPI-safe).
        LaunchedEffect(Unit) {
            try {
                // Prefer pixel size already applied by Compose; fall back to defaults.
                val w = window.width.takeIf { it > 100 } ?: 1280
                val h = window.height.takeIf { it > 100 } ?: 800
                centerWindowOnScreen(window, w, h)
            } catch (_: Exception) {
            }
        }
        CompositionLocalProvider(
            LocalWindowScope provides this,
            LocalWindowState provides windowState
        ) {
            App(onAppExit = ::exitWithCleanup)
        }
    }
}
