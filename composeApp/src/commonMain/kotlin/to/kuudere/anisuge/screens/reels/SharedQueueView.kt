package com.r3ap3redit.anisurgex.screens.reels

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** The shared uploader queue, every phone together. */
@Composable
expect fun SharedQueueView(url: String, modifier: Modifier = Modifier)
