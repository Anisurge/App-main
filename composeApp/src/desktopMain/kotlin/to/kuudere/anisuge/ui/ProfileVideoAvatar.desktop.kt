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
    play: Boolean,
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
    // Keep last frame when paused; resume must re-enable play (loop-file is set in config).
    state.pauseRequested = !play
    VideoPlayerSurface(
        state = state,
        modifier = modifier,
        // loop=true in config — still guard against end-of-file if MPV doesn't loop.
        onFinished = if (play) {
            {
                state.seekTarget = 0.0
                state.pauseRequested = false
            }
        } else {
            null
        },
    )
}
