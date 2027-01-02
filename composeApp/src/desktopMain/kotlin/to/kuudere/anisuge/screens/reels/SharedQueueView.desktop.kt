package com.r3ap3redit.anisurgex.screens.reels

import androidx.compose.foundation.layout.Box
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
actual fun SharedQueueView(url: String, modifier: Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Text(url, color = Color.White.copy(alpha = 0.7f))
    }
}
