package com.r3ap3redit.anisurgex.platform

import android.app.ActivityManager
import android.content.Context

/** memoryClass (MB) at or below which downloads run in low-memory mode. */
private const val LOW_MEMORY_CLASS_MB = 192

private val lowMemoryDevice: Boolean by lazy {
    runCatching {
        val activityManager = androidAppContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        activityManager != null &&
            (activityManager.isLowRamDevice || activityManager.memoryClass <= LOW_MEMORY_CLASS_MB)
    }.getOrDefault(false)
}

actual fun isLowMemoryDevice(): Boolean = lowMemoryDevice
