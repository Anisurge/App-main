package com.r3ap3redit.anisurgex.platform

import androidx.compose.runtime.Composable

/** Loops the original Wrapped theme while [play] is true. No-op where audio is unavailable. */
@Composable
expect fun WrappedThemeAudio(play: Boolean)
