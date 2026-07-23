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
import androidx.compose.runtime.remember
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import java.awt.Desktop
import java.net.URI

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
    }

    val host = remember(embedUrl) {
        runCatching { URI(embedUrl).host?.removePrefix("www.") }.getOrNull() ?: "Embed Server"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0D0E12)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.07f))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "External Iframe Stream ($host)",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = embedUrl,
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
            Button(
                onClick = {
                    runCatching {
                        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                            Desktop.getDesktop().browse(URI(embedUrl))
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                shape = RoundedCornerShape(8.dp),
            ) {
                Text("Open Stream in Browser", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
