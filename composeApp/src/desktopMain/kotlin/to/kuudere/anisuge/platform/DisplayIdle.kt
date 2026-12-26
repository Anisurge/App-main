package com.r3ap3redit.anisurgex.platform

import com.sun.jna.Library
import com.sun.jna.Native

/** Restarts the countdown to the screen turning off. Call it more often than once a minute, the shortest timeout. */
internal fun resetDisplayIdleTimer() {
    // shortcut: Windows only, add IOKit / D-Bus inhibitors if macOS or Linux users report the same.
    if (!isWindowsOs()) return
    runCatching { kernel32.SetThreadExecutionState(ES_SYSTEM_REQUIRED or ES_DISPLAY_REQUIRED) }
}

private const val ES_SYSTEM_REQUIRED = 0x1
private const val ES_DISPLAY_REQUIRED = 0x2

@Suppress("FunctionName")
private interface Kernel32 : Library {
    fun SetThreadExecutionState(flags: Int): Int
}

private val kernel32 by lazy { Native.load("kernel32", Kernel32::class.java) }
