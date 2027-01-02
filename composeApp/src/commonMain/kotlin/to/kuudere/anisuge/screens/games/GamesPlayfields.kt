package com.r3ap3redit.anisurgex.screens.games

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.size.Size as CoilSize
import com.composables.icons.lucide.ArrowDown
import com.composables.icons.lucide.ArrowUp
import com.composables.icons.lucide.Bomb
import com.composables.icons.lucide.Brain
import com.composables.icons.lucide.Coins
import com.composables.icons.lucide.Dices
import com.composables.icons.lucide.Gem
import com.composables.icons.lucide.Lightbulb
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Palette
import com.composables.icons.lucide.Rocket
import com.composables.icons.lucide.Sparkles
import com.composables.icons.lucide.Swords
import com.composables.icons.lucide.Timer
import com.r3ap3redit.anisurgex.data.models.BffAnimeGameItem
import com.r3ap3redit.anisurgex.data.models.BffCoinFlipResponse
import com.r3ap3redit.anisurgex.data.models.BffWheelSpinResponse
import com.r3ap3redit.anisurgex.screens.settings.BELI_SYMBOL
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiWindowClass
import com.r3ap3redit.anisurgex.ui.mizukiWindowClass
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.time.Clock
import kotlin.time.Instant

internal data class WheelSegmentUi(val label: String, val prize: Int, val color: Color)

internal val fallbackWheelSegments: List<WheelSegmentUi>
    get() = listOf(
        WheelSegmentUi("Try Again", 0, GameColorCoral),
        WheelSegmentUi("฿1", 1, GameColorBlue),
        WheelSegmentUi("฿3", 3, GameColorEmerald),
        WheelSegmentUi("฿5", 5, GameColorGold),
        WheelSegmentUi("฿10", 10, GameColorViolet),
        WheelSegmentUi("฿25", 25, GameColorCyan),
        WheelSegmentUi("฿50", 50, GameColorOrange),
        WheelSegmentUi("JACKPOT", 100, AppColors.accent),
    )

internal fun Float.norm360(): Float {
    var v = this % 360f
    if (v < 0f) v += 360f
    return v
}

internal fun wheelLandingMod(segmentIndex: Int, segmentCount: Int): Float {
    if (segmentCount <= 0) return 0f
    val sweep = 360f / segmentCount
    val midFromTop = segmentIndex * sweep + sweep / 2f
    return (360f - midFromTop).norm360()
}

internal fun resolveWheelSegmentIndex(
    segments: List<WheelSegmentUi>,
    result: BffWheelSpinResponse,
): Int {
    val label = result.prizeLabel.trim()
    if (label.isNotEmpty()) {
        val byExact = segments.indexOfFirst { it.label.equals(label, ignoreCase = true) }
        if (byExact >= 0) return byExact
        val byContains = segments.indexOfFirst {
            it.label.contains(label, ignoreCase = true) || label.contains(it.label, ignoreCase = true)
        }
        if (byContains >= 0) return byContains
        val byPrizeFromLabel = when {
            label.contains("jackpot", ignoreCase = true) -> segments.indexOfFirst { it.prize == 100 }
            else -> {
                val digits = Regex("(\\d+)").find(label)?.groupValues?.getOrNull(1)?.toIntOrNull()
                if (digits != null) segments.indexOfFirst { it.prize == digits } else -1
            }
        }
        if (byPrizeFromLabel >= 0) return byPrizeFromLabel
    }
    val byPrize = segments.indexOfFirst { it.prize == result.prize }
    return byPrize.takeIf { it >= 0 } ?: 0
}

internal fun advanceToLanding(current: Float, targetMod: Float, extraSpins: Int = 4): Float {
    val curMod = current.norm360()
    var delta = (targetMod - curMod).norm360()
    if (delta < 40f) delta += 360f
    return current + delta + extraSpins * 360f
}

@Composable
internal fun PlayfieldSplit(
    playfield: @Composable () -> Unit,
    controls: @Composable () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val wide = mizukiWindowClass(maxWidth) != MizukiWindowClass.Compact
        if (wide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(Modifier.weight(1.15f)) { playfield() }
                Column(
                    modifier = Modifier.weight(0.85f),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) { controls() }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                playfield()
                controls()
            }
        }
    }
}

@Composable
internal fun WheelGame(viewModel: GamesViewModel, state: GamesUiState) {
    val status = state.status
    val segments = status?.config?.wheel?.segments
        ?.takeIf { it.isNotEmpty() }
        ?.mapIndexed { index, segment ->
            fallbackWheelSegments[index % fallbackWheelSegments.size].copy(label = segment.label, prize = segment.prize)
        }
        ?: fallbackWheelSegments
    val busy = state.busyAction == "wheel"
    var spinRotation by remember { mutableFloatStateOf(0f) }
    var lastSpinKey by remember { mutableStateOf<String?>(null) }
    var revealedSpinKey by remember { mutableStateOf<String?>(null) }
    var landingAnim by remember { mutableStateOf(false) }
    val resultKey = state.wheelResult?.let { "${it.prize}:${it.prizeLabel}:${it.coins}" }

    LaunchedEffect(busy, resultKey) {
        if (busy && resultKey == null) {
            revealedSpinKey = null
            landingAnim = false
            while (isActive) {
                spinRotation += 360f
                delay(260)
            }
        }
    }

    LaunchedEffect(resultKey) {
        val result = state.wheelResult
        if (result == null || resultKey == null) {
            revealedSpinKey = null
            return@LaunchedEffect
        }
        if (resultKey == lastSpinKey) return@LaunchedEffect
        revealedSpinKey = null
        landingAnim = true
        val segmentIndex = resolveWheelSegmentIndex(segments, result)
        val targetMod = wheelLandingMod(segmentIndex, segments.size)
        spinRotation = advanceToLanding(spinRotation, targetMod, extraSpins = 4)
        lastSpinKey = resultKey
        delay(2600)
        if (isActive) {
            revealedSpinKey = resultKey
            landingAnim = false
        }
    }

    val rotation by animateFloatAsState(
        targetValue = spinRotation,
        animationSpec = tween(
            durationMillis = if (landingAnim) 2600 else if (busy) 260 else 380,
            easing = if (landingAnim) FastOutSlowInEasing else LinearEasing,
        ),
        label = "wheel",
    )

    val sweepAngle = 360f / segments.size
    val pegPhase = (rotation % sweepAngle) / sweepAngle
    val pointerDeflect = if (pegPhase > 0.82f && landingAnim) {
        ((pegPhase - 0.82f) / 0.18f) * -16f
    } else 0f

    val goldRingColor = GameColorGold
    val goldLightColor = GameColorGoldLight
    val textMeasurer = rememberTextMeasurer()
    val spinCost = status?.config?.wheel?.paidSpinCost ?: 8

    PlayfieldSplit(
        playfield = {
            GameStageCard(accent = GameColorGold) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val wheelSide = minOf(maxWidth, 280.dp)
                    Box(Modifier.size(wheelSide), contentAlignment = Alignment.Center) {
                        Canvas(Modifier.fillMaxSize()) {
                            val r = min(size.width, size.height) / 2f - 14f
                            val c = Offset(size.width / 2f, size.height / 2f)
                            val sweep = 360f / segments.size

                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(goldRingColor.copy(alpha = 0.16f), Color.Transparent),
                                    center = c,
                                    radius = r + 24f,
                                ),
                                radius = r + 24f,
                                center = c,
                            )
                            drawCircle(color = goldRingColor, radius = r + 6f, center = c, style = Stroke(10f))
                            drawCircle(
                                color = goldLightColor.copy(alpha = 0.6f),
                                radius = r + 10f,
                                center = c,
                                style = Stroke(2f),
                            )

                            rotate(rotation, c) {
                                segments.forEachIndexed { index, segment ->
                                    drawArc(
                                        color = segment.color,
                                        startAngle = -90f + index * sweep,
                                        sweepAngle = sweep,
                                        useCenter = true,
                                        topLeft = Offset(c.x - r, c.y - r),
                                        size = Size(r * 2, r * 2),
                                        style = Fill,
                                    )
                                    drawArc(
                                        color = Color.Black.copy(alpha = 0.22f),
                                        startAngle = -90f + index * sweep,
                                        sweepAngle = 1f,
                                        useCenter = true,
                                        topLeft = Offset(c.x - r, c.y - r),
                                        size = Size(r * 2, r * 2),
                                        style = Fill,
                                    )
                                }
                                segments.forEachIndexed { index, segment ->
                                    val angle = -90f + index * sweep + sweep / 2f
                                    val rad = Math.toRadians(angle.toDouble()).toFloat()
                                    val textR = r * 0.62f
                                    val tx = c.x + textR * cos(rad)
                                    val ty = c.y + textR * sin(rad)
                                    val labelStyle = TextStyle(
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        textAlign = TextAlign.Center,
                                    )
                                    val measured = textMeasurer.measure(segment.label, labelStyle, maxLines = 1)
                                    rotate(angle + 90f, Offset(tx, ty)) {
                                        drawText(
                                            measured,
                                            topLeft = Offset(tx - measured.size.width / 2f, ty - measured.size.height / 2f),
                                        )
                                    }
                                }
                            }

                            drawCircle(color = Color.Black.copy(alpha = 0.35f), radius = r * 0.24f, center = c)
                            drawCircle(goldRingColor, r * 0.18f, c)
                            drawCircle(goldLightColor, r * 0.13f, c)
                            drawCircle(Color.White.copy(alpha = 0.4f), r * 0.13f, c, style = Stroke(1.5f))

                            rotate(pointerDeflect, Offset(c.x, c.y - r + 8f)) {
                                val pointer = Path().apply {
                                    moveTo(c.x - 14f, c.y - r - 4f)
                                    lineTo(c.x + 14f, c.y - r - 4f)
                                    lineTo(c.x, c.y - r + 24f)
                                    close()
                                }
                                drawPath(pointer, goldRingColor)
                                drawPath(pointer, Color.White.copy(alpha = 0.7f), style = Stroke(2f))
                            }
                        }
                        if (busy) {
                            CircularProgressIndicator(
                                color = AppColors.accent,
                                modifier = Modifier.size(46.dp),
                                strokeWidth = 3.dp,
                            )
                        }
                    }
                }
            }
        },
        controls = {
            state.wheelResult?.takeIf { revealedSpinKey == resultKey }?.let {
                ResultPanel(
                    title = it.prizeLabel,
                    body = if (it.prize > 0) "+$BELI_SYMBOL${it.prize} Berries" else "Spin again tomorrow or spend Berries.",
                    positive = it.prize > 0,
                )
            }
            ArcadeButton(
                text = if (status?.canFreeWheel == true) "Free Spin" else "Used Today",
                icon = Lucide.Sparkles,
                onClick = { viewModel.spinWheel(true) },
                enabled = !busy && status?.canFreeWheel == true,
                modifier = Modifier.fillMaxWidth(),
            )
            ArcadeButton(
                text = "Spin $BELI_SYMBOL$spinCost",
                icon = Lucide.Dices,
                onClick = { viewModel.spinWheel(false) },
                enabled = !busy && (status?.coins ?: 0) >= spinCost,
                containerColor = GameColorViolet,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth(),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .squircleBackground(color = AppColors.surface, cornerRadius = 22.dp)
                    .squircleClip(cornerRadius = 22.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Prizes", color = AppColors.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("${segments.size} segments", color = AppColors.textDim, fontSize = 11.sp)
                    }
                    segments.forEach { segment ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    Modifier
                                        .size(14.dp)
                                        .squircleBackground(color = segment.color, cornerRadius = 5.dp)
                                        .squircleClip(cornerRadius = 5.dp),
                                )
                                Text(segment.label, color = AppColors.text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                            Text(
                                if (segment.prize > 0) "$BELI_SYMBOL${segment.prize}" else "—",
                                color = if (segment.prize > 0) AppColors.accent else AppColors.textDim,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        },
    )
}

@Composable
internal fun CoinFlipGame(viewModel: GamesViewModel, state: GamesUiState) {
    var bet by remember { mutableStateOf(10) }
    var choice by remember { mutableStateOf("heads") }
    val coins = state.status?.coins ?: 0
    val maxBet = min(coins, state.status?.config?.coinFlip?.maxBet ?: 5000).coerceAtLeast(1)
    val busy = state.busyAction == "coin"
    var revealedCoinKey by remember { mutableStateOf<String?>(null) }
    val coinResultKey = state.coinFlipResult?.let { "${it.result}:${it.won}:${it.coins}" }

    LaunchedEffect(coinResultKey, busy) {
        if (busy || coinResultKey == null) {
            revealedCoinKey = null
        } else {
            delay(1700)
            revealedCoinKey = coinResultKey
        }
    }
    val visibleCoinResult = state.coinFlipResult?.takeIf { revealedCoinKey == coinResultKey }
    bet = bet.coerceIn(1, maxBet)
    val payoutMultiplier = state.status?.config?.coinFlip?.payoutMultiplier ?: 1.72

    PlayfieldSplit(
        playfield = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                GameStageCard(accent = GameColorCoral) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CoinFace(
                            bffResult = state.coinFlipResult,
                            revealedResult = visibleCoinResult,
                            busy = busy,
                        )
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ChoiceButton("Heads", choice == "heads", Modifier.weight(1f), Lucide.Coins) { choice = "heads" }
                    ChoiceButton("Tails", choice == "tails", Modifier.weight(1f), Lucide.Coins) { choice = "tails" }
                }
            }
        },
        controls = {
            BetStepper(bet = bet, maxBet = maxBet, onChange = { bet = it })
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .squircleBackground(color = AppColors.surface, cornerRadius = 16.dp)
                    .squircleClip(cornerRadius = 16.dp),
            ) {
                Row(
                    Modifier.padding(14.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Potential Win", color = AppColors.textMuted, fontSize = 13.sp)
                    Text(
                        "$BELI_SYMBOL${(bet * payoutMultiplier).toInt()}  (×$payoutMultiplier)",
                        color = AppColors.accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            ArcadeButton(
                text = if (busy) "Flipping..." else "Flip Coin ($BELI_SYMBOL$bet)",
                icon = Lucide.Coins,
                onClick = { viewModel.flipCoin(bet, choice) },
                enabled = !busy && coins >= bet,
                containerColor = GameColorCoral,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth(),
                height = 54.dp,
            )
            visibleCoinResult?.let {
                ResultPanel(
                    title = if (it.won) "You won!" else "You lost",
                    body = "Result: ${it.result.uppercase()}  ·  Payout: $BELI_SYMBOL${it.payout}",
                    positive = it.won,
                )
            }
        },
    )
}

@Composable
private fun CoinFace(
    bffResult: BffCoinFlipResponse?,
    revealedResult: BffCoinFlipResponse?,
    busy: Boolean,
) {
    var coinTurns by remember { mutableFloatStateOf(0f) }
    var lastResultKey by remember { mutableStateOf<String?>(null) }
    var landingAnim by remember { mutableStateOf(false) }
    val resultKey = bffResult?.let { "${it.result}:${it.won}:${it.coins}" }
    val density = LocalDensity.current.density

    LaunchedEffect(busy, resultKey) {
        if (busy && resultKey == null) {
            landingAnim = false
            while (isActive) {
                coinTurns += 360f
                delay(200)
            }
        }
    }

    LaunchedEffect(resultKey) {
        val result = bffResult
        if (result == null || resultKey == null || resultKey == lastResultKey) return@LaunchedEffect
        landingAnim = true
        val targetMod = if (result.result.equals("tails", ignoreCase = true)) 180f else 0f
        coinTurns = advanceToLanding(coinTurns, targetMod, extraSpins = 4)
        lastResultKey = resultKey
        delay(1600)
        if (isActive) landingAnim = false
    }

    val rotation by animateFloatAsState(
        targetValue = coinTurns,
        animationSpec = tween(
            durationMillis = if (landingAnim) 1600 else if (busy) 200 else 280,
            easing = if (landingAnim) FastOutSlowInEasing else LinearEasing,
        ),
        label = "coin",
    )

    val isFlipping = busy || landingAnim
    val tossHeight by animateFloatAsState(
        targetValue = if (isFlipping) -42f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "tossHeight",
    )
    val shadowScale by animateFloatAsState(
        targetValue = if (isFlipping) 0.65f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "shadowScale",
    )

    val norm = rotation.norm360()
    val showingBack = norm > 90f && norm < 270f
    val settled = revealedResult != null

    val colors = when {
        settled && revealedResult.won -> listOf(GameColorEmerald, GameColorEmerald.copy(alpha = 0.75f))
        settled && !revealedResult.won -> listOf(GameColorCoral, GameColorCoral.copy(alpha = 0.75f))
        else -> listOf(GameColorGold, GameColorGoldLight)
    }
    val faceLetter = if (showingBack) "T" else "H"
    val faceName = if (showingBack) "TAILS" else "HEADS"
    val statusLine = when {
        settled -> if (revealedResult.won) "WIN" else "LOSE"
        busy -> "FLIPPING"
        else -> faceName
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(168.dp)
                .graphicsLayer {
                    translationY = tossHeight * density
                    rotationY = rotation
                    cameraDistance = 16f * density
                },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val r = size.minDimension / 2f
                val c = Offset(size.width / 2f, size.height / 2f)
                drawCircle(brush = Brush.radialGradient(colors, center = c, radius = r), radius = r, center = c)
                drawCircle(Color.White.copy(alpha = 0.28f), r - 6f, c, style = Stroke(8f))
                drawCircle(Color.White.copy(alpha = 0.18f), r * 0.72f, c, style = Stroke(2.5f))
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { if (showingBack) rotationY = 180f },
            ) {
                Text(faceLetter, color = Color.White, fontWeight = FontWeight.Black, fontSize = 48.sp)
                Text(statusLine, color = Color.White.copy(alpha = 0.9f), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .size(width = (96 * shadowScale).dp, height = (12 * shadowScale).dp)
                .squircleBackground(
                    color = Color.Black.copy(alpha = if (isFlipping) 0.18f else 0.38f),
                    cornerRadius = 999.dp,
                ),
        )
    }
}

@Composable
internal fun MinesGame(viewModel: GamesViewModel, state: GamesUiState) {
    var bet by remember { mutableStateOf(10) }
    val coins = state.status?.coins ?: 0
    val maxBet = min(coins, state.status?.config?.mines?.maxBet ?: 5000).coerceAtLeast(1)
    val game = state.minesState
    val busy = state.busyAction?.startsWith("mines") == true
    bet = bet.coerceIn(1, maxBet)
    val isPlaying = game?.state == "playing"
    val showEndedBoard = game != null && !isPlaying && (game.flashMines || game.revealedTiles.isNotEmpty())

    if (game != null && !isPlaying) {
        val cashout = state.minesCashoutResult
        val revealWin = state.minesRevealResult?.takeIf { it.state == "won" }
        val totalReturned = cashout?.winAmount ?: revealWin?.winAmount ?: 0
        val profit = minesProfit(game.bet, totalReturned)
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            ResultPanel(
                title = when (game.state) {
                    "lost" -> "Mine Hit!"
                    "won" -> "Board Cleared!"
                    "cashed_out" -> "Cashed Out!"
                    else -> "Round Ended"
                },
                body = when {
                    game.state == "lost" -> "Bet lost. Mines briefly revealed."
                    cashout != null -> {
                        val mult = formatMultiplier(cashout.multiplier)
                        if (profit > 0) "+$BELI_SYMBOL$profit profit · $BELI_SYMBOL$totalReturned returned (x$mult)"
                        else "$BELI_SYMBOL$totalReturned returned at x$mult"
                    }
                    revealWin != null -> {
                        if (profit > 0) "+$BELI_SYMBOL$profit profit · $BELI_SYMBOL$totalReturned returned"
                        else "Payout $BELI_SYMBOL$totalReturned"
                    }
                    else -> "Start a fresh board to play again."
                },
                positive = game.state != "lost",
            )
            if (showEndedBoard) {
                MinesBoard(game = game, busy = true, onReveal = {})
            }
            ArcadeOutlinedButton(
                text = "New Mines Round",
                icon = Lucide.Bomb,
                onClick = viewModel::resetMines,
                modifier = Modifier.fillMaxWidth(),
            )
            BetStepper(bet = bet, maxBet = maxBet, onChange = { bet = it })
            RiskInfoRow("10 bombs", "40% of board", "Fixed house odds")
            ArcadeButton(
                text = "Start Mines Round ($BELI_SYMBOL$bet)",
                icon = Lucide.Gem,
                onClick = { viewModel.createMines(bet) },
                enabled = !busy && coins >= bet,
                containerColor = GameColorViolet,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth(),
                height = 54.dp,
            )
        }
    } else if (game == null) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            GameIntroCard(
                icon = Lucide.Gem,
                eyebrow = "ORIGINALS",
                title = "Mines Sweeper",
                body = "Reveal safe gems, watch the multiplier climb, and cash out before a mine ends the round.",
                accent = GameColorViolet,
            )
            BetStepper(bet = bet, maxBet = maxBet, onChange = { bet = it })
            RiskInfoRow("10 bombs", "40% of board", "Fixed house odds")
            ArcadeButton(
                text = "Start Mines Round ($BELI_SYMBOL$bet)",
                icon = Lucide.Gem,
                onClick = { viewModel.createMines(bet) },
                enabled = !busy && coins >= bet,
                containerColor = GameColorViolet,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth(),
                height = 54.dp,
            )
        }
    } else {
        val cashoutTotal = minesCashoutTotal(game.bet, game.currentMultiplier)
        val profit = minesProfit(game.bet, cashoutTotal)
        PlayfieldSplit(
            playfield = { MinesBoard(game = game, busy = busy, onReveal = viewModel::revealMinesTile) },
            controls = {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IosInfoChip("Bet", "$BELI_SYMBOL${game.bet}", AppColors.text, Modifier.weight(1f))
                    IosInfoChip("Multiplier", "x${formatMultiplier(game.currentMultiplier)}", AppColors.accent, Modifier.weight(1f))
                    IosInfoChip(
                        label = if (game.revealedTiles.isEmpty()) "Next" else "Profit",
                        value = if (game.revealedTiles.isEmpty()) "x${formatMultiplier(game.nextMultiplier)}" else "+$BELI_SYMBOL$profit",
                        accentColor = GameColorEmerald,
                        modifier = Modifier.weight(1f),
                    )
                }
                val label = if (profit > 0) {
                    "Cash Out +$BELI_SYMBOL$profit  ($BELI_SYMBOL$cashoutTotal total)"
                } else {
                    "Cash Out $BELI_SYMBOL$cashoutTotal"
                }
                ArcadeButton(
                    text = label,
                    icon = Lucide.Sparkles,
                    onClick = viewModel::cashoutMines,
                    enabled = !busy && game.revealedTiles.isNotEmpty(),
                    containerColor = GameColorGold,
                    contentColor = Color.Black,
                    modifier = Modifier.fillMaxWidth(),
                    height = 54.dp,
                )
            },
        )
    }
}

@Composable
private fun MinesBoard(game: MinesGameState, busy: Boolean, onReveal: (Int) -> Unit) {
    GameStageCard(accent = GameColorViolet) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(14.dp),
        ) {
            repeat(game.gridSize) { y ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    repeat(game.gridSize) { x ->
                        val index = y * game.gridSize + x
                        val revealed = index in game.revealedTiles
                        val mine = game.flashMines && index in game.mineTiles
                        val tileScale by animateFloatAsState(
                            targetValue = if (revealed || mine) 1.0f else 0.98f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "tileScale",
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .graphicsLayer {
                                    scaleX = tileScale
                                    scaleY = tileScale
                                }
                                .squircleBackground(
                                    color = when {
                                        mine -> GameColorCoral
                                        revealed -> GameColorEmerald
                                        else -> AppColors.surfaceVariant
                                    },
                                    cornerRadius = 14.dp,
                                )
                                .squircleClip(cornerRadius = 14.dp)
                                .bouncyClick(
                                    enabled = !busy && game.state == "playing" && !revealed,
                                    pressedScale = 0.90f,
                                    cornerRadius = 14.dp,
                                ) { onReveal(index) },
                            contentAlignment = Alignment.Center,
                        ) {
                            AnimatedContent(
                                targetState = when {
                                    mine -> "mine"
                                    revealed -> "gem"
                                    else -> "idle"
                                },
                                label = "tileContent",
                            ) { face ->
                                when (face) {
                                    "mine" -> Icon(Lucide.Bomb, "Mine", tint = Color.White, modifier = Modifier.size(20.dp))
                                    "gem" -> Icon(Lucide.Gem, "Gem", tint = Color.White, modifier = Modifier.size(20.dp))
                                    else -> Box(Modifier.size(8.dp).squircleBackground(AppColors.textDim.copy(alpha = 0.35f), 4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun CrashGame(viewModel: GamesViewModel, state: GamesUiState) {
    var bet by remember { mutableStateOf(10) }
    val coins = state.status?.coins ?: 0
    val maxBet = min(coins, state.status?.config?.crash?.maxBet ?: 5000).coerceAtLeast(1)
    val game = state.crashState
    val busy = state.busyAction?.startsWith("crash") == true
    bet = bet.coerceIn(1, maxBet)

    if (game == null || game.state != "playing") {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            state.crashResult?.let {
                ResultPanel(
                    title = if (it.crashed) "Crashed!" else "Cashed Out!",
                    body = if (it.crashed) {
                        "Rocket crashed at x${formatMultiplier(it.crashPoint)}"
                    } else {
                        "Won $BELI_SYMBOL${it.payout} at x${formatMultiplier(it.multiplier)}"
                    },
                    positive = !it.crashed,
                )
                ArcadeOutlinedButton(
                    text = "New Crash Round",
                    icon = Lucide.Rocket,
                    onClick = viewModel::resetCrash,
                    modifier = Modifier.fillMaxWidth(),
                )
            } ?: GameIntroCard(
                icon = Lucide.Rocket,
                eyebrow = "LUCK & SPIN",
                title = "Crash Rocket",
                body = "Watch the multiplier climb and cash out before the rocket breaks.",
                accent = GameColorOrange,
            )
            BetStepper(bet = bet, maxBet = maxBet, onChange = { bet = it })
            ArcadeButton(
                text = "Launch Rocket ($BELI_SYMBOL$bet)",
                icon = Lucide.Rocket,
                onClick = { viewModel.startCrash(bet) },
                enabled = !busy && coins >= bet,
                containerColor = GameColorOrange,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth(),
                height = 54.dp,
            )
        }
    } else {
        var now by remember(game.gameId) { mutableLongStateOf(Clock.System.now().toEpochMilliseconds() + game.clockOffsetMs) }
        LaunchedEffect(game.gameId, game.state) {
            while (game.state == "playing") {
                now = Clock.System.now().toEpochMilliseconds() + game.clockOffsetMs
                delay(60)
            }
        }
        val multiplier = crashMultiplier(game.startedAt, game.growthPerSecond, now)
        val progress = ((multiplier - 1.0) / 10.0).toFloat().coerceIn(0f, 1f)
        val liveCashout = (game.bet * multiplier).toInt()

        PlayfieldSplit(
            playfield = { CrashRocketCanvas(multiplier = multiplier, progress = progress) },
            controls = {
                IosInfoChip("Live cashout", "$BELI_SYMBOL$liveCashout", GameColorGold, Modifier.fillMaxWidth())
                ArcadeButton(
                    text = "Cash Out $BELI_SYMBOL$liveCashout  (x${formatMultiplier(multiplier)})",
                    icon = Lucide.Sparkles,
                    onClick = viewModel::cashoutCrash,
                    enabled = !busy,
                    containerColor = GameColorGold,
                    contentColor = Color.Black,
                    modifier = Modifier.fillMaxWidth(),
                    height = 56.dp,
                )
            },
        )
    }
}

@Composable
private fun CrashRocketCanvas(multiplier: Double, progress: Float) {
    val thrusterFlicker = rememberPulsingScale(0.7f, 1.3f, 120)

    GameStageCard(accent = GameColorOrange) {
        Box(Modifier.fillMaxWidth().height(280.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val pad = 30.dp.toPx()
                val w = size.width - pad * 2
                val h = size.height - pad * 2
                val gridColor = Color.White.copy(alpha = 0.06f)
                for (i in 1..4) {
                    val y = pad + (h / 4f) * i
                    drawLine(gridColor, Offset(pad, y), Offset(pad + w, y), 1f)
                }

                val path = Path()
                val startX = pad
                val startY = pad + h
                path.moveTo(startX, startY)
                val headX = pad + w * progress.coerceIn(0.08f, 0.95f)
                val headY = pad + h * (1f - (progress * progress).coerceIn(0.08f, 0.92f))
                path.quadraticTo(pad + w * 0.4f, pad + h * 0.9f, headX, headY)
                drawPath(
                    path = path,
                    color = GameColorOrange,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                )

                val rocket = Path().apply {
                    moveTo(headX, headY - 16.dp.toPx())
                    lineTo(headX + 9.dp.toPx(), headY + 10.dp.toPx())
                    lineTo(headX, headY + 4.dp.toPx())
                    lineTo(headX - 9.dp.toPx(), headY + 10.dp.toPx())
                    close()
                }
                drawPath(rocket, Color.White)
                drawCircle(
                    color = GameColorGoldLight.copy(alpha = 0.85f),
                    radius = 7.dp.toPx() * thrusterFlicker,
                    center = Offset(headX, headY + 14.dp.toPx()),
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "x${formatMultiplier(multiplier)}",
                    color = GameColorOrange,
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Black,
                )
                Text("Cash out before crash", color = AppColors.textMuted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
internal fun HigherLowerGame(viewModel: GamesViewModel, state: GamesUiState) {
    val game = state.higherLowerState
    val busy = state.busyAction?.startsWith("higher") == true
    val entryCost = state.status?.config?.skillGames?.higherLowerEntryCost ?: 10

    if (game == null || game.state != "playing") {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            state.higherLowerResult?.let { result ->
                ResultPanel(
                    title = if (result.correct) "Correct!" else "Game Over!",
                    body = "Streak: ${result.streak}  ·  Reward: $BELI_SYMBOL${result.reward}",
                    positive = result.correct,
                )
                if (game != null) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AnimeScoreCard(game.current, score = game.current.score, isRevealed = true, modifier = Modifier.weight(1f))
                        AnimeScoreCard(game.next, score = game.next.score, isRevealed = true, modifier = Modifier.weight(1f))
                    }
                }
                ArcadeOutlinedButton(
                    text = "New Higher/Lower Round",
                    icon = Lucide.Swords,
                    onClick = viewModel::resetHigherLower,
                    modifier = Modifier.fillMaxWidth(),
                )
            } ?: GameIntroCard(
                icon = Lucide.Swords,
                eyebrow = "PLAY & FUN",
                title = "Higher / Lower",
                body = "Compare anime ratings, keep the streak alive, and earn Berries as the duel continues.",
                accent = AppColors.accent,
            )
            ArcadeButton(
                text = "Start Duel ($BELI_SYMBOL$entryCost)",
                icon = Lucide.Swords,
                onClick = viewModel::startHigherLower,
                enabled = !busy,
                modifier = Modifier.fillMaxWidth(),
                height = 54.dp,
            )
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnimeScoreCard(game.current, score = game.current.score, isRevealed = true, modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 12.dp)
                        .squircleClip(cornerRadius = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("VS", color = AppColors.accent, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
                AnimeScoreCard(game.next, score = game.next.score, isRevealed = false, modifier = Modifier.weight(1f))
            }
            Text(
                "Is the next anime rated higher or lower?",
                color = AppColors.text,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IosInfoChip("Streak", "${game.streak}", AppColors.accent, Modifier.weight(1f))
                IosInfoChip("Entry", "$BELI_SYMBOL$entryCost", AppColors.text, Modifier.weight(1f))
                IosInfoChip("Reward", "Progressive", GameColorEmerald, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ArcadeButton(
                    text = "Higher",
                    icon = Lucide.ArrowUp,
                    onClick = { viewModel.answerHigherLower("higher") },
                    enabled = !busy,
                    containerColor = GameColorEmerald,
                    contentColor = Color.Black,
                    modifier = Modifier.weight(1f),
                    height = 52.dp,
                )
                ArcadeButton(
                    text = "Lower",
                    icon = Lucide.ArrowDown,
                    onClick = { viewModel.answerHigherLower("lower") },
                    enabled = !busy,
                    containerColor = GameColorCoral,
                    contentColor = Color.White,
                    modifier = Modifier.weight(1f),
                    height = 52.dp,
                )
            }
        }
    }
}

@Composable
private fun AnimeScoreCard(anime: BffAnimeGameItem, score: Int, isRevealed: Boolean, modifier: Modifier = Modifier) {
    val animatedScore by animateIntAsState(
        targetValue = if (isRevealed) score else 0,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "scoreRoll",
    )

    Column(
        modifier = modifier
            .squircleBackground(color = AppColors.surface, cornerRadius = 22.dp)
            .squircleClip(cornerRadius = 22.dp),
    ) {
        AsyncImage(
            model = anime.imageUrl,
            contentDescription = anime.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(188.dp),
        )
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                anime.title,
                color = AppColors.text,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                if (isRevealed) "Score: $animatedScore%" else "Score: ???",
                color = AppColors.accent,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
            )
        }
    }
}

@Composable
internal fun AnimeGuessGame(viewModel: GamesViewModel, state: GamesUiState) {
    val game = state.animeGuessState
    val result = state.animeGuessResult
    val busy = state.busyAction?.startsWith("guess") == true
    var typedAnswer by remember(game?.gameId) { mutableStateOf("") }
    var mode by remember { mutableStateOf("blur") }
    var guessSecondsLeft by remember(game?.gameId) { mutableStateOf(10) }
    val entryCost = state.status?.config?.skillGames?.animeGuessEntryCost ?: 12

    LaunchedEffect(game?.gameId, game?.state) {
        val activeGame = game ?: return@LaunchedEffect
        if (activeGame.state != "playing") return@LaunchedEffect
        guessSecondsLeft = 10
        while (guessSecondsLeft > 0 && activeGame.state == "playing") {
            delay(1000)
            guessSecondsLeft -= 1
        }
        if (guessSecondsLeft <= 0 && activeGame.state == "playing") {
            viewModel.answerAnimeGuess("")
        }
    }

    if (game == null || game.state != "playing") {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            result?.let {
                ResultPanel(
                    title = if (it.correct) "Correct!" else "Round Over!",
                    body = "${it.answer.title} · Reward: $BELI_SYMBOL${it.reward}",
                    positive = it.correct,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .squircleBackground(color = AppColors.surface, cornerRadius = 22.dp)
                        .squircleClip(cornerRadius = 22.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    AsyncImage(
                        model = it.answer.imageUrl,
                        contentDescription = it.answer.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                ArcadeOutlinedButton(
                    text = "New Guess Round",
                    icon = Lucide.Palette,
                    onClick = viewModel::resetAnimeGuess,
                    modifier = Modifier.fillMaxWidth(),
                )
            } ?: GameIntroCard(
                icon = Lucide.Palette,
                eyebrow = "PLAY & FUN",
                title = "Anime Guess",
                body = "A blurred or pixel poster appears. Name the title before the timer hits zero.",
                accent = GameColorCyan,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoiceButton("Blur", mode == "blur", Modifier.weight(1f), Lucide.Palette) { mode = "blur" }
                ChoiceButton("Pixel", mode == "pixel", Modifier.weight(1f), Lucide.Sparkles) { mode = "pixel" }
            }
            ArcadeButton(
                text = "Start Guess ($BELI_SYMBOL$entryCost)",
                icon = Lucide.Palette,
                onClick = { viewModel.startAnimeGuess(mode) },
                enabled = !busy,
                containerColor = GameColorCyan,
                contentColor = Color.Black,
                modifier = Modifier.fillMaxWidth(),
                height = 54.dp,
            )
        }
    } else {
        val timerProgress = (guessSecondsLeft / 10f).coerceIn(0f, 1f)
        val timerColor = when {
            guessSecondsLeft > 5 -> AppColors.accent
            guessSecondsLeft > 2 -> GameColorGold
            else -> GameColorCoral
        }
        PlayfieldSplit(
            playfield = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Lucide.Timer, null, tint = timerColor, modifier = Modifier.size(16.dp))
                            Text("Timer", color = AppColors.textMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                        Text("${guessSecondsLeft}s remaining", color = timerColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    GameProgressBar(progress = timerProgress, color = timerColor)
                    GuessPoster(imageUrl = game.imageUrl, mode = game.mode)
                }
            },
            controls = {
                if (game.hints.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .squircleBackground(color = AppColors.surfaceVariant.copy(alpha = 0.85f), cornerRadius = 16.dp)
                            .squircleClip(cornerRadius = 16.dp),
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            game.hints.forEach { hint ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Lucide.Lightbulb, null, tint = GameColorGold, modifier = Modifier.size(14.dp))
                                    Text(hint, color = AppColors.text, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
                GameTextField(
                    value = typedAnswer,
                    onValueChange = { typedAnswer = it },
                    placeholder = "Anime title...",
                    accent = GameColorCyan,
                )
                ArcadeButton(
                    text = "Hint (${game.hints.size}/2)",
                    icon = Lucide.Lightbulb,
                    onClick = { viewModel.revealGuessHint() },
                    enabled = !busy && guessSecondsLeft > 0 && game.hints.size < 2,
                    containerColor = GameColorCyan,
                    contentColor = Color.Black,
                    modifier = Modifier.fillMaxWidth(),
                    height = 48.dp,
                )
                if (typedAnswer.isNotBlank()) {
                    ArcadeButton(
                        text = "Submit Guess",
                        onClick = { viewModel.answerAnimeGuess(typedAnswer) },
                        enabled = !busy && guessSecondsLeft > 0,
                        modifier = Modifier.fillMaxWidth(),
                        height = 50.dp,
                    )
                }
                Text("Or choose one below", color = AppColors.textMuted, fontSize = 12.sp)
                game.choices.forEachIndexed { index, choice ->
                    AnswerChoiceRow(
                        letter = ('A' + index).toString(),
                        title = choice.title,
                        enabled = !busy && guessSecondsLeft > 0,
                        onClick = { viewModel.answerAnimeGuess(animeId = choice.animeId) },
                    )
                }
            },
        )
    }
}

@Composable
private fun GuessPoster(imageUrl: String, mode: String) {
    val context = LocalPlatformContext.current
    val request = remember(imageUrl, mode) {
        val decodeSize = when (mode.lowercase()) {
            "pixel" -> CoilSize(10, 14)
            "blur" -> CoilSize(18, 26)
            else -> CoilSize.ORIGINAL
        }
        ImageRequest.Builder(context)
            .data(imageUrl)
            .size(decodeSize)
            .build()
    }
    val filter = when (mode.lowercase()) {
        "pixel" -> FilterQuality.None
        "blur" -> FilterQuality.Low
        else -> FilterQuality.Medium
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp)
            .squircleBackground(color = AppColors.surface, cornerRadius = 22.dp)
            .squircleClip(cornerRadius = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = request,
            contentDescription = "Anime guess poster",
            contentScale = ContentScale.Crop,
            filterQuality = filter,
            modifier = Modifier.fillMaxSize(),
        )
        if (mode.equals("blur", ignoreCase = true)) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.35f),
                                Color.Black.copy(alpha = 0.55f),
                            ),
                        ),
                    ),
            )
        }
        if (mode.equals("pixel", ignoreCase = true)) {
            Canvas(Modifier.fillMaxSize()) {
                val step = 16.dp.toPx()
                var x = 0f
                while (x < size.width) {
                    drawLine(Color.Black.copy(alpha = 0.18f), Offset(x, 0f), Offset(x, size.height), 1.5f)
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(Color.Black.copy(alpha = 0.18f), Offset(0f, y), Offset(size.width, y), 1.5f)
                    y += step
                }
            }
        }
    }
}

@Composable
internal fun TriviaGame(viewModel: GamesViewModel, state: GamesUiState) {
    val game = state.triviaState
    val result = state.triviaResult
    val busy = state.busyAction?.startsWith("trivia") == true
    val entryCost = state.status?.config?.skillGames?.triviaEntryCost ?: 8

    if (game == null || game.state != "playing") {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            result?.let {
                ResultPanel(
                    title = if (it.correct) "Correct!" else "Wrong!",
                    body = it.explanation,
                    positive = it.correct,
                )
                ArcadeOutlinedButton(
                    text = "New Trivia Round",
                    icon = Lucide.Brain,
                    onClick = viewModel::resetTrivia,
                    modifier = Modifier.fillMaxWidth(),
                )
            } ?: GameIntroCard(
                icon = Lucide.Brain,
                eyebrow = "PLAY & FUN",
                title = "Anime Trivia",
                body = "Answer a timed knowledge question and collect Berries when you get it right.",
                accent = GameColorEmerald,
            )
            ArcadeButton(
                text = "Start Trivia ($BELI_SYMBOL$entryCost)",
                icon = Lucide.Brain,
                onClick = viewModel::startTrivia,
                enabled = !busy,
                containerColor = GameColorEmerald,
                contentColor = Color.Black,
                modifier = Modifier.fillMaxWidth(),
                height = 54.dp,
            )
        }
    } else {
        PlayfieldSplit(
            playfield = {
                GameStageCard(accent = GameColorEmerald) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        GameIconWell(Lucide.Brain, GameColorEmerald)
                        Text("QUESTION", color = GameColorEmerald, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                        Text(
                            game.question,
                            color = AppColors.text,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 26.sp,
                        )
                    }
                }
            },
            controls = {
                game.choices.forEachIndexed { index, choice ->
                    val selected = game.selectedIndex == index
                    val correct = result?.correctIndex == index
                    AnswerChoiceRow(
                        letter = ('A' + index).toString(),
                        title = choice,
                        enabled = !busy && result == null,
                        selected = selected,
                        correct = correct,
                        wrong = selected && result != null && !correct,
                        onClick = { viewModel.answerTrivia(index) },
                    )
                }
            },
        )
    }
}

internal fun crashMultiplier(startedAt: String, growthPerSecond: Double, nowMs: Long): Double {
    val startedMs = runCatching { Instant.parse(startedAt).toEpochMilliseconds() }
        .getOrDefault(nowMs)
    val elapsed = ((nowMs - startedMs).coerceAtLeast(0)).toDouble() / 1000.0
    return (1.0 + elapsed * growthPerSecond).coerceAtMost(10.0)
}
