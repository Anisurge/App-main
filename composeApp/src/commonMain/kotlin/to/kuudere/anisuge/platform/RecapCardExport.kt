package com.r3ap3redit.anisurgex.platform

import androidx.compose.ui.graphics.ImageBitmap

/**
 * Exports a rendered recap card as a PNG. Returns a user-facing success message
 * (platform-appropriate location), or null when the user cancelled the save.
 * Throws on real failures so callers can show an error.
 */
expect suspend fun saveRecapCardImage(bitmap: ImageBitmap, fileName: String): String?
