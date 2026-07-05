package com.r3ap3redit.anisurgex.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.r3ap3redit.anisurgex.player.VideoPlayerConfig
import com.r3ap3redit.anisurgex.player.VideoPlayerState
import com.r3ap3redit.anisurgex.player.VideoPlayerSurface

@Composable
actual fun ProfileVideoAvatar(
    url: String,
    modifier: Modifier,
    contentDescription: String?,
) {
    val state = androidx.compose.runtime.remember(url) {
        VideoPlayerState(
            VideoPlayerConfig(
                url = url,
                loop = true,
                muted = true,
                showControls = false,
                enableSubs = false,
                embeddedFonts = false,
                autoPlay = true,
                hwdec = "auto",
            ),
        )
    }
    VideoPlayerSurface(
        state = state,
        modifier = modifier,
        onFinished = null,
    )
}
