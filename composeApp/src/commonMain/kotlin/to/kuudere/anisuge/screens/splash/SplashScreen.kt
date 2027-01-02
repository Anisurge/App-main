package com.r3ap3redit.anisurgex.screens.splash

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.logo
import com.r3ap3redit.anisurgex.platform.AppVersion
import com.r3ap3redit.anisurgex.platform.DraggableWindowArea
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import top.yukonga.miuix.kmp.squircle.squircleClip

private val SplashOledBlack get() = AppColors.background
private val SplashCrimson = Color(0xFFC81E2B)
private val SplashSettleEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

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
    var entered by remember { mutableStateOf(reduceMotion) }

    LaunchedEffect(Unit) {
        entered = true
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

    val enterAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 560, easing = SplashSettleEasing),
        label = "splash_enter_alpha",
    )
    val enterScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.90f,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 680, easing = SplashSettleEasing),
        label = "splash_enter_scale",
    )
    val footerAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (reduceMotion) 0 else 480,
            delayMillis = if (reduceMotion) 0 else 180,
            easing = FastOutSlowInEasing,
        ),
        label = "splash_footer_alpha",
    )

    val infinite = rememberInfiniteTransition(label = "splash_ambient")
    val glowPulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_pulse",
    )
    val ringProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = SplashSettleEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ring_progress",
    )
    val sweepProgress by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1450, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sweep_progress",
    )

    val effectiveGlow = if (reduceMotion) 0.85f else glowPulse
    val effectiveSweep = if (reduceMotion) 0.5f else sweepProgress

    DraggableWindowArea(Modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(SplashOledBlack)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    videoFinished = true
                    minTimeElapsed = true
                },
        ) {
            val isCompact = maxWidth < 600.dp
            val emblemSize = if (isCompact) 224.dp else 256.dp

            // Ambient crimson ink glow + expanding hairline pulse behind the seamless emblem
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, (size.height - 56.dp.toPx()) / 2f)
                val baseRadius = (emblemSize.toPx() * 0.5f)
                val auraRadius = baseRadius * (1.85f + 0.16f * effectiveGlow)

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SplashCrimson.copy(alpha = 0.22f * effectiveGlow),
                            SplashCrimson.copy(alpha = 0.08f * effectiveGlow),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = auraRadius,
                    ),
                    radius = auraRadius,
                    center = center,
                )

                // Soft top vignette sheen so OLED black has subtle cinematic depth
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.03f),
                            Color.Transparent,
                            SplashCrimson.copy(alpha = 0.035f * effectiveGlow),
                        ),
                    ),
                )

                if (!reduceMotion) {
                    val pulseRadius = baseRadius * (0.92f + ringProgress * 0.82f)
                    val pulseAlpha = ((1f - ringProgress) * 0.22f).coerceIn(0f, 0.22f)
                    drawCircle(
                        color = SplashCrimson.copy(alpha = pulseAlpha),
                        radius = pulseRadius,
                        center = center,
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
            }

            // Borderless centered calligraphy artwork (pure black melts directly into canvas)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(bottom = 56.dp)
                    .graphicsLayer {
                        alpha = enterAlpha
                        scaleX = enterScale
                        scaleY = enterScale
                    },
            ) {
                Image(
                    painter = painterResource(Res.drawable.logo),
                    contentDescription = "Mizuki",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(emblemSize),
                )
            }

            // Minimal bottom loading bar + crossfading status + quiet version stamp
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 32.dp)
                    .padding(bottom = if (isCompact) 42.dp else 48.dp)
                    .alpha(footerAlpha),
            ) {
                // Razor-thin sweeping progress capsule
                Box(
                    modifier = Modifier
                        .width(if (isCompact) 96.dp else 112.dp)
                        .height(2.5.dp)
                        .squircleClip(cornerRadius = 999.dp)
                        .background(Color.White.copy(alpha = 0.12f)),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val segmentW = size.width * 0.42f
                        val startX = (size.width * effectiveSweep) - segmentW / 2f
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    SplashCrimson.copy(alpha = 0.90f),
                                    Color.White.copy(alpha = 0.95f),
                                    Color.Transparent,
                                ),
                                startX = startX,
                                endX = startX + segmentW,
                            ),
                        )
                    }
                }

                AnimatedContent(
                    targetState = statusText.ifBlank { "Starting…" },
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 3 }) togetherWith
                            (fadeOut(tween(160)) + slideOutVertically(tween(160)) { -it / 3 })
                    },
                    label = "splash_status",
                ) { text ->
                    Text(
                        text = text,
                        color = Color.White.copy(alpha = 0.62f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.3.sp,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(Modifier.height(2.dp))

                Text(
                    text = "v$AppVersion",
                    color = Color.White.copy(alpha = 0.24f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.2.sp,
                )
            }

            // Desktop and Android play splash.mp4; iOS still skips the clip.
            SplashVideoBackground(onVideoFinished = { videoFinished = true })
        }
    }
}
