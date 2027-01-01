package com.r3ap3redit.anisurgex.screens.reels

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import com.r3ap3redit.anisurgex.player.VideoPlayerState
import com.r3ap3redit.anisurgex.player.VideoPlayerSurface

@Composable
actual fun ReelVideoSurface(
    state: VideoPlayerState,
    modifier: Modifier,
    upcoming: List<ReelPrefetchTarget>,
) {
    // A minimized or defocused window should not keep the clip (and its audio)
    // running behind the desktop; resume only when focus paused it.
    val focused = LocalWindowInfo.current.isWindowFocused
    var pausedByFocus by remember { mutableStateOf(false) }
    LaunchedEffect(focused) {
        if (!focused) {
            if (!state.pauseRequested) {
                state.pauseRequested = true
                pausedByFocus = true
            }
        } else if (pausedByFocus) {
            state.pauseRequested = false
            pausedByFocus = false
        }
    }

    // Compact phone reels crop to fill. The cinematic stage is sized to the clip, so Fit
    // fills that frame without letterboxing.
    LaunchedEffect(state, state.lockAspectFit) {
        if (state.lockAspectFit) {
            state.aspectRatio = "Fit"
        } else if (state.aspectRatio != "Zoom") {
            state.aspectRatio = "Zoom"
        }
    }

    // Desktop links are fast and mpv streams the faststart MP4 directly; no prefetch needed.
    VideoPlayerSurface(state = state, modifier = modifier)
}
