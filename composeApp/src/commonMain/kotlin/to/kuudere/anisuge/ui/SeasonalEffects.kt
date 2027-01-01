package com.r3ap3redit.anisurgex.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Seasonal Christmas dressing (snowfall, tree, Santa hat).
// Everything renders nothing outside the season window, so call sites need no gating.

/**
 * User preference (Settings > Appearance). Persisted by SettingsStore and pushed here by
 * SettingsViewModel, so the overlays can read it without threading it through every call site.
 */
var seasonalEffectsEnabled by mutableStateOf(true)

/** December through the 30th. New Year's Eve switches to the gold fall. */
fun isChristmasSeason(): Boolean {
    if (!seasonalEffectsEnabled) return false
    val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    return today.month.number == 12 && today.dayOfMonth < 31
}

/** New Year's Eve through 7 January. */
fun isNewYearSeason(): Boolean {
    if (!seasonalEffectsEnabled) return false
    val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    return (today.month.number == 12 && today.dayOfMonth == 31) ||
        (today.month.number == 1 && today.dayOfMonth in 1..7)
}

/** Year the wish card was already closed for. 0 means never. */
private var newYearWishDismissedFor by mutableStateOf(0)

/** Outlives the dialog. The composition scope is cancelled the moment the card hides. */
private val newYearWishScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

private fun welcomedYear(): Int {
    val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
    return if (today.month.number == 12) today.year + 1 else today.year
}

/** Gold fall only while the once-a-year wish is still on screen. */
@Composable
private fun newYearFallActive(): Boolean {
    if (!isNewYearSeason()) return false
    val year = welcomedYear()
    val seenYear by com.r3ap3redit.anisurgex.AppComponent.settingsStore.newYearWishYearFlow
        .collectAsState(initial = newYearWishDismissedFor)
    return seenYear != year && newYearWishDismissedFor != year
}

// ── Snowfall ─────────────────────────────────────────────────────────────────

/** ~30fps step for the decorative snow, regardless of the display refresh rate. */
private const val SNOW_FRAME_INTERVAL_NS = 33_000_000L

private class Flake(
    val radius: Float,
    val fallSpeed: Float,
    val drift: Float,
    val swayAmp: Float,
    val swaySpeed: Float,
    val swayPhase: Float,
    val alpha: Float,
) {
    var baseX = 0f
    var x = 0f
    var y = 0f
}

/**
 * Frame-loop driven snowfall overlay. Non-interactive: touches pass through.
 * Renders nothing outside the Christmas season.
 */
@Composable
fun SnowfallOverlay(
    modifier: Modifier = Modifier,
    flakeCount: Int = 50,
    flakeColor: Color = Color.White,
) {
    val newYear = newYearFallActive()
    if (!newYear && !isChristmasSeason()) return

    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var frame by remember { mutableIntStateOf(0) }
    val flakes = remember { mutableListOf<Flake>() }
    val density = LocalDensity.current

    LaunchedEffect(canvasSize, flakeCount) {
        if (canvasSize.width <= 0 || canvasSize.height <= 0) return@LaunchedEffect
        val rand = Random(canvasSize.width * 31 + canvasSize.height * 7)
        val px = density.density
        val w = canvasSize.width.toFloat()
        val h = canvasSize.height.toFloat()

        fun spawn(fromTop: Boolean): Flake {
            val radiusDp = 1.3f + rand.nextFloat() * 2.3f
            val depth = (radiusDp - 1.3f) / 2.3f
            val flake = Flake(
                radius = radiusDp * px,
                fallSpeed = (if (newYear) 140f + 220f * depth else 14f + 30f * depth) * px,
                drift = (rand.nextFloat() - 0.5f) * 10f * px,
                swayAmp = (3f + rand.nextFloat() * 9f) * px,
                swaySpeed = 0.6f + rand.nextFloat() * 1.4f,
                swayPhase = rand.nextFloat() * 2f * PI.toFloat(),
                alpha = 0.35f + 0.55f * depth,
            )
            flake.baseX = rand.nextFloat() * w
            flake.y = if (fromTop) -flake.radius * 3f else rand.nextFloat() * h
            flake.x = flake.baseX
            return flake
        }

        flakes.clear()
        repeat(flakeCount) { flakes.add(spawn(fromTop = false)) }

        var last = 0L
        var elapsed = 0f
        var lastStep = 0L
        while (isActive) {
            // Decorative, so step at ~30fps: a 120Hz display would otherwise re-record the
            // whole window every frame for the entire season.
            val advanced = withFrameNanos { now ->
                if (lastStep != 0L && now - lastStep < SNOW_FRAME_INTERVAL_NS) return@withFrameNanos false
                lastStep = now
                val dt = if (last == 0L) 0f else ((now - last) * 1e-9f).coerceIn(0f, 0.064f)
                last = now
                elapsed += dt
                for (flake in flakes) {
                    flake.y += flake.fallSpeed * dt
                    flake.baseX += flake.drift * dt
                    if (flake.baseX < -flake.swayAmp) flake.baseX += w + 2f * flake.swayAmp
                    if (flake.baseX > w + flake.swayAmp) flake.baseX -= w + 2f * flake.swayAmp
                    if (flake.y - flake.radius > h) {
                        flake.y = -flake.radius * 2f
                        flake.baseX = rand.nextFloat() * w
                    }
                    flake.x = flake.baseX + sin(elapsed * flake.swaySpeed + flake.swayPhase) * flake.swayAmp
                }
                true
            }
            if (advanced) frame++
        }
    }

    Canvas(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { canvasSize = it },
    ) {
        // frame read invalidates the draw every animation tick
        if (frame < 0) return@Canvas
        for (flake in flakes) {
            val color = if (newYear) Color(0xFFFFD56A).copy(alpha = flake.alpha) else flakeColor.copy(alpha = flake.alpha)
            if (!newYear) {
                drawCircle(color = color, radius = flake.radius, center = Offset(flake.x, flake.y))
            } else {
                val arm = flake.radius * 2.2f
                val tail = flake.radius * 7f
                drawLine(
                    color.copy(alpha = flake.alpha * 0.35f),
                    Offset(flake.x, flake.y - tail),
                    Offset(flake.x, flake.y),
                    strokeWidth = flake.radius * 0.7f,
                )
                drawLine(color, Offset(flake.x - arm, flake.y), Offset(flake.x + arm, flake.y), strokeWidth = flake.radius * 0.45f)
                drawLine(color, Offset(flake.x, flake.y - arm), Offset(flake.x, flake.y + arm), strokeWidth = flake.radius * 0.45f)
            }
        }
    }
}

/** Full-screen wish in front of the app. Once, then the gold fall stops too. */
@Composable
fun NewYearWishOverlay() {
    if (!isNewYearSeason()) return
    val year = welcomedYear()
    val seenYear by com.r3ap3redit.anisurgex.AppComponent.settingsStore.newYearWishYearFlow.collectAsState(initial = newYearWishDismissedFor)
    if (seenYear == year || newYearWishDismissedFor == year) return
    val dismiss: () -> Unit = {
        newYearWishDismissedFor = year
        newYearWishScope.launch {
            com.r3ap3redit.anisurgex.AppComponent.settingsStore.setNewYearWishYear(year)
        }
    }
    Dialog(
        onDismissRequest = dismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.82f))) {
            SnowfallOverlay(Modifier.fillMaxSize(), flakeCount = 70)
            Column(
                Modifier.align(Alignment.Center).padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    "Happy New Year",
                    color = Color(0xFFFFD56A),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    "From all of us at Mizuki",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    "Thank you for spending another year with us. We hope 2027 brings you the shows you have been waiting for.",
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                )
                val continueInteraction = remember { MutableInteractionSource() }
                val reduceMotion = rememberMizukiReduceMotion()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .height(48.dp)
                        .mizukiPressFeedback(continueInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                        .squircleBackground(color = Color(0xFFFFD56A), cornerRadius = 24.dp)
                        .squircleClip(cornerRadius = 24.dp)
                        .hoverable(continueInteraction)
                        .clickable(interactionSource = continueInteraction, indication = null, onClick = dismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Continue", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ── Christmas tree ───────────────────────────────────────────────────────────

/**
 * Canvas-drawn Christmas tree with snow on the branches, twinkling star and a
 * gentle sway. Renders nothing outside the Christmas season.
 */
@Composable
fun ChristmasTree(modifier: Modifier = Modifier) {
    if (!isChristmasSeason()) return

    val transition = rememberInfiniteTransition(label = "xmas_tree")
    val twinkle by transition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Reverse),
        label = "star_twinkle",
    )
    val sway by transition.animateFloat(
        initialValue = -1.2f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tree_sway",
    )

    Canvas(modifier.graphicsLayer { rotationZ = sway }) {
        val w = size.width
        val h = size.height

        // trunk
        drawRoundRect(
            color = Color(0xFF795548),
            topLeft = Offset(0.44f * w, 0.88f * h),
            size = Size(0.12f * w, 0.11f * h),
            cornerRadius = CornerRadius(0.02f * w),
        )

        // tiers: halfWidth, bottomY, topY (bottom → top)
        val tiers = listOf(
            Triple(0.30f, 0.90f, 0.60f),
            Triple(0.24f, 0.64f, 0.38f),
            Triple(0.18f, 0.42f, 0.18f),
        )
        val greens = listOf(Color(0xFF1B5E20), Color(0xFF2E7D32), Color(0xFF388E3C))
        tiers.forEachIndexed { i, (halfWidth, bottomY, topY) ->
            val path = Path().apply {
                moveTo(0.5f * w, topY * h)
                lineTo((0.5f - halfWidth) * w, bottomY * h)
                lineTo((0.5f + halfWidth) * w, bottomY * h)
                close()
            }
            drawPath(path, greens[i])
            // snow lying along the tier's bottom edge
            drawRoundRect(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = Offset((0.5f - halfWidth + 0.02f) * w, bottomY * h - 0.028f * h),
                size = Size((2f * halfWidth - 0.04f) * w, 0.032f * h),
                cornerRadius = CornerRadius(0.016f * h),
            )
        }

        // baubles with a small specular dot
        listOf(
            Offset(0.40f, 0.74f) to Color(0xFFE53935),
            Offset(0.60f, 0.70f) to Color(0xFFFFD54F),
            Offset(0.36f, 0.52f) to Color(0xFFFFD54F),
            Offset(0.62f, 0.48f) to Color(0xFFE53935),
            Offset(0.50f, 0.30f) to Color(0xFF64B5F6),
        ).forEach { (center, color) ->
            drawCircle(color, radius = 0.038f * w, center = Offset(center.x * w, center.y * h))
            drawCircle(
                Color.White.copy(alpha = 0.5f),
                radius = 0.012f * w,
                center = Offset(center.x * w - 0.012f * w, center.y * h - 0.014f * h),
            )
        }

        drawStar(
            cx = 0.5f * w,
            cy = 0.10f * h,
            outerR = 0.075f * w,
            innerR = 0.032f * w,
            color = Color(0xFFFFE082).copy(alpha = twinkle),
        )
    }
}

private fun DrawScope.drawStar(cx: Float, cy: Float, outerR: Float, innerR: Float, color: Color) {
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = (PI / 5.0) * i - PI / 2.0
        val x = (cx + r * cos(angle)).toFloat()
        val y = (cy + r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}

// ── Santa hat ────────────────────────────────────────────────────────────────

/**
 * Canvas-drawn Santa hat (red cone, fur band, pompom) meant to perch on the
 * splash logo. Renders nothing outside the Christmas season.
 */
@Composable
fun SantaHat(modifier: Modifier = Modifier) {
    if (!isChristmasSeason()) return

    Canvas(modifier) {
        val w = size.width
        val h = size.height
        rotate(degrees = 30f, pivot = Offset(w / 2f, h / 2f)) {
            val body = Path().apply {
                moveTo(0.02f * w, 0.64f * h)
                quadraticBezierTo(-0.02f * w, 0.26f * h, 0.40f * w, 0.20f * h)
                quadraticBezierTo(0.58f * w, 0.17f * h, 0.64f * w, 0.05f * h)
                quadraticBezierTo(0.80f * w, 0.14f * h, 0.88f * w, 0.40f * h)
                quadraticBezierTo(0.95f * w, 0.58f * h, 0.94f * w, 0.64f * h)
                close()
            }
            drawPath(body, Color(0xFFD32F2F))
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(-0.02f * w, 0.60f * h),
                size = Size(1.04f * w, 0.26f * h),
                cornerRadius = CornerRadius(0.13f * h),
            )
            drawCircle(Color.White, radius = 0.13f * w, center = Offset(0.66f * w, 0.06f * h))
        }
    }
}
