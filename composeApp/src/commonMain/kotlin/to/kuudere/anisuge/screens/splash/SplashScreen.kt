package com.r3ap3redit.anisurgex.screens.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import kotlinx.coroutines.delay
import com.r3ap3redit.anisurgex.player.VideoPlayerSurface
import com.r3ap3redit.anisurgex.player.rememberVideoPlayerState
import com.r3ap3redit.anisurgex.platform.DraggableWindowArea

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height

@Composable
fun SplashScreen(
    viewModel: SplashViewModel,
    onNavigateToAuth: () -> Unit,
    onNavigateToHome: () -> Unit,
) {
    val destination by viewModel.destination.collectAsState()
    val status by viewModel.status.collectAsState()
    var videoFinished by remember { mutableStateOf(false) }
    var canLeaveEarly by remember { mutableStateOf(false) }

    // Do NOT use muted=true on the shared Android MPV core — mute sticks across navigation
    // and silent-watch bugs (anikoto-m3 etc.). Silence splash with volume=0 instead.
    // splash.mp4 ≈ 2.54s; 2.5x ≈ 1.0s of brand. Leave on EOF or after min brand once session is ready.
    val splashSpeed = 2.5
    val playerState = rememberVideoPlayerState(
        url          = "composeResources/anisurge.composeapp.generated.resources/drawable/splash.mp4",
        loop         = false,
        muted        = false,
        showControls = false,
        enableSubs   = false,
        speed        = splashSpeed,
    ).also {
        it.volume = 0.0
        it.playbackSpeed = splashSpeed
    }

    // Min brand beat: after this, leave as soon as destination is ready (don't wait full clip).
    LaunchedEffect(Unit) {
        delay(800)
        canLeaveEarly = true
    }

    // Failsafe only if onFinished never fires (broken player). Was 8s — felt frozen after clip.
    // 2.54s / 2.5 + MPV open margin ≈ 2.0s wall.
    LaunchedEffect(Unit) {
        delay(2_100)
        videoFinished = true
    }

    val shouldLeave = videoFinished ||
        (canLeaveEarly && destination != SplashDestination.Waiting)

    LaunchedEffect(destination, videoFinished, canLeaveEarly) {
        if (!shouldLeave || destination == SplashDestination.Waiting) return@LaunchedEffect
        when (destination) {
            is SplashDestination.GoHome,
            is SplashDestination.GoHomeOffline -> onNavigateToHome()
            else -> onNavigateToAuth()
        }
    }

    DraggableWindowArea(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    videoFinished = true
                },
            contentAlignment = Alignment.Center,
        ) {
            VideoPlayerSurface(
                state      = playerState,
                modifier   = Modifier.fillMaxSize(),
                onFinished = { videoFinished = true },
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Status: $status",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
expect fun SplashVideoBackground(onVideoFinished: () -> Unit)
