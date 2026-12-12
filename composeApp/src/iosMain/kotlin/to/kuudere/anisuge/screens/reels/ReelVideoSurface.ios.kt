package com.r3ap3redit.anisurgex.screens.reels

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.r3ap3redit.anisurgex.player.VideoPlayerState
import com.r3ap3redit.anisurgex.player.VideoPlayerSurface

@Composable
actual fun ReelVideoSurface(
    state: VideoPlayerState,
    modifier: Modifier,
    upcoming: List<ReelPrefetchTarget>,
) {
    VideoPlayerSurface(state = state, modifier = modifier)
}
