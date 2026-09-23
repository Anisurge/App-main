package com.r3ap3redit.anisurgex.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import com.r3ap3redit.anisurgex.platform.AppVersion
import com.r3ap3redit.anisurgex.platform.DraggableWindowArea
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.logo
import anisurge.composeapp.generated.resources.logo_txt

@Composable
fun SplashScreen(
    viewModel: SplashViewModel,
    onNavigateToAuth: () -> Unit,
    onNavigateToHome: () -> Unit,
) {
    val destination by viewModel.destination.collectAsState()
    val status by viewModel.status.collectAsState()

    var videoFinished by remember { mutableStateOf(false) }
    var hasNavigated by remember { mutableStateOf(false) }

    val overlayAlpha = remember { Animatable(0f) }
    val contentScale = remember { Animatable(0.90f) }

    val performNavigate: () -> Unit = {
        if (!hasNavigated && destination != SplashDestination.Waiting) {
            hasNavigated = true
            when (destination) {
                is SplashDestination.GoHome,
                is SplashDestination.GoHomeOffline -> onNavigateToHome()
                else -> onNavigateToAuth()
            }
        }
    }

    // Overlay fade-in
    LaunchedEffect(Unit) {
        launch { overlayAlpha.animateTo(1f, tween(500, easing = FastOutSlowInEasing)) }
        launch { contentScale.animateTo(1f, spring(dampingRatio = 0.70f, stiffness = Spring.StiffnessLow)) }
    }

    // Navigate when both video is done AND auth check is resolved
    LaunchedEffect(destination, videoFinished) {
        if (videoFinished && destination != SplashDestination.Waiting && !hasNavigated) {
            hasNavigated = true
            launch { overlayAlpha.animateTo(0f, tween(200, easing = FastOutLinearInEasing)) }
            delay(210)
            when (destination) {
                is SplashDestination.GoHome,
                is SplashDestination.GoHomeOffline -> onNavigateToHome()
                else -> onNavigateToAuth()
            }
        }
    }

    // Failsafe: if video never finishes after 3.5s, proceed anyway
    LaunchedEffect(destination) {
        delay(3500)
        videoFinished = true
        performNavigate()
    }

    // Infinite ambient animations for overlay polish
    val infiniteTransition = rememberInfiniteTransition(label = "splash_infinite")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "splash_glow_pulse"
    )
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "splash_shimmer"
    )

    DraggableWindowArea(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    videoFinished = true
                },
            contentAlignment = Alignment.Center,
        ) {
            // Layer 1: The original splash video playing underneath
            SplashVideoBackground(onVideoFinished = { videoFinished = true })

            // Layer 2: Subtle dark gradient overlay for readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.35f * overlayAlpha.value),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.55f * overlayAlpha.value),
                            )
                        )
                    )
            )

            // Layer 3: Radial crimson ambient glow
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFE50914).copy(alpha = 0.12f * glowPulse * overlayAlpha.value),
                                Color.Transparent,
                            ),
                            radius = 700f,
                        )
                    )
            )

            // Layer 4: Centered logo + status overlay
            Column(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = contentScale.value
                        scaleY = contentScale.value
                        alpha = overlayAlpha.value
                    }
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                // Liquid Glass Emblem Badge
                val emblemShape = RoundedCornerShape(32.dp)
                Box(
                    modifier = Modifier
                        .size(108.dp)
                        .shadow(
                            elevation = 32.dp,
                            shape = emblemShape,
                            ambientColor = Color(0xFFE50914).copy(alpha = 0.40f),
                            spotColor = Color(0xFFE50914).copy(alpha = 0.70f),
                        )
                        .clip(emblemShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xF5151824),
                                    Color(0xF00D0F17),
                                )
                            )
                        )
                        .border(
                            BorderStroke(
                                1.2.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.50f),
                                        Color(0xFFE50914).copy(alpha = 0.55f),
                                        Color.White.copy(alpha = 0.08f),
                                    )
                                )
                            ),
                            emblemShape
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    // Specular top highlight
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.75f),
                                        Color.Transparent,
                                    )
                                )
                            )
                    )

                    Image(
                        painter = painterResource(Res.drawable.logo),
                        contentDescription = "Mizuki",
                        modifier = Modifier
                            .size(82.dp)
                            .clip(RoundedCornerShape(22.dp)),
                        contentScale = ContentScale.Fit,
                    )
                }

                Spacer(Modifier.height(18.dp))

                // Brand Wordmark
                Image(
                    painter = painterResource(Res.drawable.logo_txt),
                    contentDescription = "Mizuki",
                    modifier = Modifier.height(34.dp),
                    contentScale = ContentScale.Fit,
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "ANIME STREAMING & COMMUNITY",
                    color = Color.White.copy(alpha = 0.50f),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 4.sp,
                )

                Spacer(Modifier.height(36.dp))

                // Status Capsule
                val friendlyStatus = when {
                    status.contains("welcome", ignoreCase = true) -> "Welcome back"
                    status.contains("starting", ignoreCase = true) || status.contains("initializing", ignoreCase = true) -> "Starting Mizuki…"
                    status.contains("session", ignoreCase = true) || status.contains("checking", ignoreCase = true) -> "Connecting to session…"
                    status.contains("ready", ignoreCase = true) -> "Ready"
                    status.isNotBlank() -> status
                    else -> "Loading…"
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xBB11141F))
                        .border(
                            BorderStroke(
                                1.dp,
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.22f),
                                        Color(0xFFE50914).copy(alpha = 0.40f),
                                        Color.White.copy(alpha = 0.12f),
                                    )
                                )
                            ),
                            RoundedCornerShape(999.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    // Pulsing Neon Dot
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .graphicsLayer {
                                val s = 0.85f + 0.30f * glowPulse
                                scaleX = s
                                scaleY = s
                            }
                            .clip(CircleShape)
                            .background(Color(0xFFFF3344))
                    )

                    Text(
                        text = friendlyStatus,
                        color = Color.White.copy(alpha = 0.90f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.4.sp,
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Shimmer Progress Bar
                Box(
                    modifier = Modifier
                        .width(160.dp)
                        .height(2.5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.08f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0xFFE50914).copy(alpha = 0.3f),
                                        Color(0xFFFF2E40),
                                        Color.White,
                                        Color(0xFFFF2E40),
                                        Color(0xFFE50914).copy(alpha = 0.3f),
                                        Color.Transparent,
                                    ),
                                    startX = 160f * (shimmerOffset - 0.4f),
                                    endX = 160f * (shimmerOffset + 0.4f),
                                )
                            )
                    )
                }
            }

            // Version tag at bottom
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
                    .graphicsLayer { alpha = overlayAlpha.value },
            ) {
                Text(
                    text = "v$AppVersion",
                    color = Color.White.copy(alpha = 0.30f),
                    fontSize = 11.sp,
                    letterSpacing = 1.2.sp,
                )
            }
        }
    }
}
