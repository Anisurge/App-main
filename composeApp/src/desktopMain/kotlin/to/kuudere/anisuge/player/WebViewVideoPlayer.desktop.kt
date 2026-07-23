package com.r3ap3redit.anisurgex.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Desktop stub for iframe/embed player.
 *
 * True WebView support on Compose Desktop requires a CEF or JavaFX WebView integration.
 * WatchViewModel already auto-skips WEBVIEW servers on desktop and fails over to MPV sources.
 * This surface is a last-resort guard if an embed URL still reaches the UI.
 */
@Composable
actual fun WebViewVideoPlayerSurface(
    embedUrl: String,
    state: VideoPlayerState,
    modifier: Modifier,
    headers: Map<String, String>?,
    onFinished: (() -> Unit)?,
) {
    LaunchedEffect(embedUrl) {
        state.isBuffering = false
        state.isPlaying = false
        state.error = null
        onFinished?.invoke()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    )
}
