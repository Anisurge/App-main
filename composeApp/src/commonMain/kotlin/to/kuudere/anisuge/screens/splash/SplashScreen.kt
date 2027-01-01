package com.r3ap3redit.anisurgex.screens.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.logo
import com.r3ap3redit.anisurgex.platform.DraggableWindowArea
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.SantaHat
import com.r3ap3redit.anisurgex.ui.SnowfallOverlay
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
fun SplashScreen(
    viewModel: SplashViewModel,
    onNavigateToAuth: () -> Unit,
    onNavigateToHome: () -> Unit,
) {
    val destination by viewModel.destination.collectAsState()
    val statusText by viewModel.status.collectAsState()
    val reduceMotion = rememberMizukiReduceMotion()

    var videoFinished by remember { mutableStateOf(false) }
    var minTimeElapsed by remember { mutableStateOf(false) }
    var hasNavigated by remember { mutableStateOf(false) }

    // Minimum display time (1.2 seconds for snappy feel while still displaying the branded screen)
    LaunchedEffect(Unit) {
        delay(1_200)
        minTimeElapsed = true
    }

    // Navigate when all gates open: min time + video done + auth resolved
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

    // Failsafe: force proceed after 5s regardless
    LaunchedEffect(Unit) {
        delay(5_000)
        videoFinished = true
        minTimeElapsed = true
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_breath")
    val logoScale by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "logo_scale",
    )
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dot_alpha",
    )
    val brandScale = if (reduceMotion) 1f else logoScale
    val statusDotAlpha = if (reduceMotion) 1f else dotAlpha

    DraggableWindowArea(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.background)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    videoFinished = true
                    minTimeElapsed = true
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                AppColors.surfaceVariant,
                                AppColors.background,
                            ),
                            radius = 1100f,
                        )
                    )
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .statusBarsPadding()
                    .mizukiCardEntrance(index = 0, key = "splashBrand", reduceMotion = reduceMotion),
            ) {
                Box(modifier = Modifier.scale(brandScale).size(108.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .squircleBackground(color = AppColors.surface, cornerRadius = 28.dp)
                            .squircleClip(cornerRadius = 28.dp)
                            .padding(18.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.logo),
                            contentDescription = "Anisurge",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                        )
                    }
                    SantaHat(
                        Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 10.dp, y = (-14).dp)
                            .size(width = 70.dp, height = 50.dp),
                    )
                }

                Spacer(Modifier.height(22.dp))

                Text(
                    text = "ANISURGE",
                    color = AppColors.text,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp,
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "NEXT-GEN STREAMING",
                    color = AppColors.textDim,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp,
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(bottom = 44.dp),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .mizukiCardEntrance(index = 1, key = "splashStatus", reduceMotion = reduceMotion)
                        .squircleBackground(color = AppColors.surface.copy(alpha = 0.72f), cornerRadius = 999.dp)
                        .squircleClip(cornerRadius = 999.dp)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF30D158).copy(alpha = statusDotAlpha))
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = statusText.ifBlank { "Starting…" },
                        color = AppColors.textMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            SplashVideoBackground(onVideoFinished = { videoFinished = true })

            SnowfallOverlay(Modifier.fillMaxSize(), flakeCount = 45)
        }
    }
}
