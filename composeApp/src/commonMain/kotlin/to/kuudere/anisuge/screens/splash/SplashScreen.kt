package com.r3ap3redit.anisurgex.screens.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.r3ap3redit.anisurgex.platform.DraggableWindowArea
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    viewModel: SplashViewModel,
    onNavigateToAuth: () -> Unit,
    onNavigateToHome: () -> Unit,
) {
    val destination by viewModel.destination.collectAsState()

    var videoFinished by remember { mutableStateOf(false) }
    var minTimeElapsed by remember { mutableStateOf(false) }
    var hasNavigated by remember { mutableStateOf(false) }

    // 3-second minimum — splash always shows for at least 3s
    LaunchedEffect(Unit) {
        delay(2_000)
        minTimeElapsed = true
    }

    // Navigate when all three gates open: min time + video done + auth resolved
    LaunchedEffect(destination, videoFinished, minTimeElapsed) {
        if (minTimeElapsed && videoFinished && destination != SplashDestination.Waiting && !hasNavigated) {
            hasNavigated = true
            when (destination) {
                is SplashDestination.GoHome,
                is SplashDestination.GoHomeOffline -> onNavigateToHome()
                else -> onNavigateToAuth()
            }
        }
    }

    // Failsafe: force proceed after 6s regardless
    LaunchedEffect(Unit) {
        delay(6_000)
        videoFinished = true
        minTimeElapsed = true
    }

    DraggableWindowArea(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                // Tap anywhere to skip (still respects 3s minimum via minTimeElapsed)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { videoFinished = true },
        ) {
            // The video IS the entire splash — plays fullscreen via VideoPlayerSurface (MPV Canvas)
            SplashVideoBackground(onVideoFinished = { videoFinished = true })
        }
    }
}
