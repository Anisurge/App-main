package com.r3ap3redit.anisurgex.platform

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Platform biometric / device credential unlock (fingerprint, face, etc.). */
expect object BiometricLock {
    fun isAvailable(): Boolean
    /**
     * Prompt the user. Returns true if authenticated.
     * Must be called from the main thread / with a live Activity on Android.
     */
    suspend fun authenticate(title: String, subtitle: String = ""): Boolean
}

/**
 * In-memory app lock gate. Does not clear the session — only blocks UI until unlock.
 */
object AppLockController {
    private val _needsUnlock = MutableStateFlow(false)
    val needsUnlock: StateFlow<Boolean> = _needsUnlock.asStateFlow()

    fun markLocked() {
        _needsUnlock.value = true
    }

    fun unlock() {
        _needsUnlock.value = false
    }
}
