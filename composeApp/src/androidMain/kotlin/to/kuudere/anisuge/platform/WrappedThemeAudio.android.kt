package com.r3ap3redit.anisurgex.platform

import android.media.MediaPlayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.r3ap3redit.anisurgex.R

@Composable
actual fun WrappedThemeAudio(play: Boolean) {
    val context = LocalContext.current
    val player = remember {
        runCatching {
            MediaPlayer.create(context, R.raw.wrapped_theme)?.apply {
                isLooping = true
                setVolume(0.42f, 0.42f)
            }
        }.getOrNull()
    }
    LaunchedEffect(player, play) {
        val media = player ?: return@LaunchedEffect
        if (play) {
            if (!media.isPlaying) media.start()
        } else if (media.isPlaying) {
            media.pause()
        }
    }
    DisposableEffect(player) {
        onDispose { player?.runCatching { release() } }
    }
}
