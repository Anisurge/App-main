package com.r3ap3redit.anisurgex.platform

import androidx.compose.ui.graphics.ImageBitmap

/** A still of the profile photo for the saved recap card. Video photos use the first frame. */
expect suspend fun loadWrappedAvatarStill(url: String): ImageBitmap?
