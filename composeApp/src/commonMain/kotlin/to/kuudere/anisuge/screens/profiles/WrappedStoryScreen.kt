package com.r3ap3redit.anisurgex.screens.profiles

import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.logo_txt
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.r3ap3redit.anisurgex.data.models.ViewingInsights
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.PlatformBackHandler
import com.r3ap3redit.anisurgex.platform.RecapCardExportResult
import com.r3ap3redit.anisurgex.screens.watch.mizukiGlass
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.SafeRequestFocusEffect
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

private val StoryInk = Color.White
private val StoryMuted = Color(0xFFC4C3D0)
private val StoryBackground = Color(0xFF08080D)

@Composable
internal fun WrappedStoryDialog(
    data: ViewingInsights,
    profileName: String,
    onDismiss: () -> Unit,
    onSaveCard: suspend (ImageBitmap) -> RecapCardExportResult,
    isAuthorized: () -> Boolean,
    terms: String = "",
    reportingPeriod: String? = null,
) {
    val strings = LocalAppStrings.current.viewing
    var showTerms by remember { mutableStateOf(false) }
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateFlow.collectAsState()
    val motionScale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    PlatformBackHandler(enabled = true, onBack = { if (showTerms) showTerms = false else onDismiss() })
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        WrappedStoryContent(
            data = data,
            profileName = profileName,
            onDismiss = onDismiss,
            onSaveCard = onSaveCard,
            isAuthorized = isAuthorized,
            playbackActive = lifecycle.isAtLeast(Lifecycle.State.RESUMED) && !showTerms,
            reduceMotion = motionScale == 0f,
            onAbout = if (terms.isBlank()) null else ({ if (isAuthorized()) showTerms = true }),
        )
        if (showTerms && isAuthorized()) {
            AlertDialog(
                onDismissRequest = { showTerms = false },
                title = { Text(strings.insightsTermsTitle, fontWeight = FontWeight.ExtraBold) },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        reportingPeriod?.let { Text(it) }
                        Text(terms)
                        Text(strings.insightsDescription)
                        Text(strings.utcReporting)
                        Text(strings.recapPrivacy)
                    }
                },
                confirmButton = { TextButton(onClick = { showTerms = false }) { Text(strings.close) } },
            )
        }
    }
}

@Composable
internal fun WrappedStoryContent(
    data: ViewingInsights,
    profileName: String,
    onDismiss: () -> Unit,
    onSaveCard: suspend (ImageBitmap) -> RecapCardExportResult,
    isAuthorized: () -> Boolean,
    playbackActive: Boolean = true,
    reduceMotion: Boolean = false,
    initialSlide: Int = 0,
    slideDurationMs: Int? = null,
    onAbout: (() -> Unit)? = null,
) {
    val strings = LocalAppStrings.current.viewing
    val slides = remember(data) { wrappedSlides(data) }
    var index by remember(data, profileName) { mutableIntStateOf(initialSlide.coerceIn(slides.indices)) }
    var paused by remember(data, profileName) { mutableStateOf(false) }
    var holding by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var invalidated by remember { mutableStateOf(false) }
    val authorization by rememberUpdatedState(isAuthorized)
    val close by rememberUpdatedState(onDismiss)
    val rootFocus = remember { FocusRequester() }
    val progress = remember(data, profileName) { Animatable(0f) }
    var progressIndex by remember(data, profileName) { mutableIntStateOf(-1) }
    val slide = slides[index]
    val canAdvance = index < slides.lastIndex
    val manual = paused || reduceMotion
    val accent = AppColors.accent

    fun allowed(): Boolean {
        if (invalidated) return false
        if (!authorization()) {
            invalidated = true
            close()
            return false
        }
        return true
    }
    fun move(delta: Int) {
        if (!saving && allowed()) index = wrappedNextIndex(index, delta, slides.size)
    }
    fun restart() {
        if (!saving && allowed()) { index = 0; paused = false }
    }
    fun togglePause() {
        if (!saving && allowed()) paused = !paused
    }

    SafeRequestFocusEffect(data, requester = rootFocus)
    LaunchedEffect(index, manual, holding, playbackActive, saving, slideDurationMs) {
        if (progressIndex != index) {
            progress.snapTo(0f)
            progressIndex = index
        }
        val duration = slide.durationMillis ?: return@LaunchedEffect
        if (manual || holding || !playbackActive || saving || !hasWrappedPlayback(data) || !allowed()) return@LaunchedEffect
        val remaining = ((slideDurationMs ?: duration).coerceAtLeast(1) * (1f - progress.value)).toInt().coerceAtLeast(1)
        progress.animateTo(1f, tween(remaining, easing = LinearEasing))
        if (allowed() && index < slides.lastIndex) index++
    }
    if (invalidated) return

    BoxWithConstraints(
        Modifier.fillMaxSize().background(StoryBackground)
            .testTag("wrapped-story")
            .focusRequester(rootFocus)
            .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyUp || event.isAltPressed || event.isCtrlPressed || event.isMetaPressed) false
                else when (event.key) {
                    Key.DirectionLeft -> { move(-1); true }
                    Key.DirectionRight -> { move(1); true }
                    Key.Spacebar -> { togglePause(); true }
                    else -> false
                }
            }.focusable(),
    ) {
        val compact = maxWidth < 600.dp
        val isFramed = !compact && maxHeight >= 550.dp
        val storyContainerWidth = if (compact) maxWidth else minOf(480.dp, maxWidth - 48.dp)
        WrappedStoryBackground(slide, accent, reduceMotion)
        Box(
            modifier = Modifier
                .width(storyContainerWidth)
                .fillMaxHeight()
                .then(
                    if (isFramed) {
                        Modifier
                            .padding(vertical = 20.dp)
                            .clip(RoundedCornerShape(32.dp))
                            .border(1.5.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(32.dp))
                            .background(Color(0xFF090714).copy(alpha = 0.82f))
                    } else Modifier
                )
                .safeDrawingPadding()
                .align(Alignment.Center),
        ) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(painterResource(Res.drawable.logo_txt), contentDescription = "Mizuki", contentScale = ContentScale.Fit, modifier = Modifier.height(22.dp).widthIn(max = 120.dp))
                    Spacer(Modifier.weight(1f))
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFFFFFFF).copy(alpha = 0.12f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFFFFF).copy(alpha = 0.22f)),
                    ) {
                        Text(
                            data.year.toString(),
                            color = Color(0xFFFFF4D0),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    if (onAbout != null) StoryIconButton(strings.insightsTermsTitle, Icons.Outlined.Info, onAbout, enabled = !saving, tag = "story-about")
                    if (slide.durationMillis != null && hasWrappedPlayback(data) && !reduceMotion) {
                        StoryIconButton(
                            if (manual) strings.wrappedResume else strings.wrappedPause,
                            if (manual) Icons.Outlined.PlayArrow else Icons.Outlined.Pause,
                            { togglePause() }, enabled = !saving, tag = "story-pause",
                        )
                    }
                    StoryIconButton(strings.close, Icons.Outlined.Close, { close() }, tag = "story-close")
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                        .semantics { contentDescription = strings.wrappedStep(index + 1, slides.size) },
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    slides.forEachIndexed { i, _ ->
                        Box(Modifier.weight(1f).height(3.5.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f))) {
                            val fraction = when { i < index -> 1f; i == index && slide == WrappedSlide.Outro -> 1f; i == index -> progress.value; else -> 0f }
                            Box(
                                Modifier.fillMaxWidth(fraction).fillMaxHeight()
                                    .background(Color.White)
                            )
                        }
                    }
                }
                AnimatedContent(
                    targetState = index,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    transitionSpec = {
                        if (reduceMotion) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        else (fadeIn(tween(260)) + slideInVertically(tween(360)) { it / 18 }) togetherWith fadeOut(tween(180))
                    },
                    label = "wrapped-slide",
                ) { page ->
                    Box(
                        Modifier.fillMaxSize().testTag("story-tap")
                            .pointerInput(page) {
                                awaitEachGesture {
                                    val down = awaitFirstDown()
                                    down.consume()
                                    holding = true
                                    try {
                                        val up = waitForUpOrCancellation()
                                        if (up != null) {
                                            up.consume()
                                            val dx = up.position.x - down.position.x
                                            val swipeThreshold = 40.dp.toPx()
                                            if (dx < -swipeThreshold) {
                                                move(1)
                                            } else if (dx > swipeThreshold) {
                                                move(-1)
                                            } else if (up.uptimeMillis - down.uptimeMillis < 250L) {
                                                if (up.position.x < size.width / 3f) move(-1) else move(1)
                                            }
                                        }
                                    } finally {
                                        holding = false
                                    }
                                }
                            },
                    ) {
                        if (slides[page] == WrappedSlide.Outro) {
                            StoryOutro(data, profileName, onSaveCard, ::allowed, saving, { saving = it }, ::restart)
                        } else {
                            StorySlideBody(slides[page], data, profileName, compact, reduceMotion, accent)
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StoryIconButton(strings.wrappedPrevious, Icons.AutoMirrored.Outlined.ArrowBack, { move(-1) }, enabled = index > 0 && !saving, tag = "story-previous")
                    Text(
                        if (slide == WrappedSlide.Outro) strings.wrappedMeasured else strings.wrappedTapHint,
                        Modifier.weight(1f).padding(horizontal = 8.dp),
                        color = StoryMuted, fontSize = 11.sp, textAlign = TextAlign.Center,
                    )
                    StoryIconButton(strings.wrappedNext, Icons.AutoMirrored.Outlined.ArrowForward, { move(1) }, enabled = canAdvance && !saving, tag = "story-next")
                }
            }
        }
    }
}

@Composable
internal fun WrappedAvailabilityDialog(
    loading: Boolean,
    error: String?,
    coverageStartedAt: String?,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    deliveryStatus: String? = null,
) {
    val strings = LocalAppStrings.current.viewing
    PlatformBackHandler(enabled = true, onBack = onDismiss)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(Modifier.fillMaxSize().background(StoryBackground).testTag("wrapped-availability")) {
            val compact = maxWidth < 600.dp
            WrappedStoryBackground(WrappedSlide.Intro, AppColors.accent, reduceMotion = false)
            Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(Res.drawable.logo_txt), contentDescription = "Mizuki", contentScale = ContentScale.Fit, modifier = Modifier.height(22.dp))
                    Spacer(Modifier.weight(1f))
                    StoryIconButton(strings.close, Icons.Outlined.Close, onDismiss)
                }
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 32.dp)
                        .testTag(if (loading) "wrapped-loading" else if (error != null) "wrapped-error" else "wrapped-empty"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    StoryLabel(strings.wrappedTitle)
                    Spacer(Modifier.height(24.dp))
                    StoryTitle(
                        if (loading) strings.wrappedPreparing else if (error != null) strings.wrappedUnavailableHeadline else strings.wrappedEmptyHeadline,
                        if (compact) 34.sp else 58.sp,
                    )
                    Spacer(Modifier.height(24.dp))
                    if (loading) {
                        CircularProgressIndicator(color = AppColors.accent, strokeWidth = 3.dp, modifier = Modifier.size(32.dp))
                    } else {
                        StoryCaption(error ?: strings.wrappedEmptyDescription)
                        if (error == null) {
                            Spacer(Modifier.height(16.dp))
                            StoryCaption(strings.wrappedRecordingHint, 13f)
                            coverageStartedAt?.let {
                                Spacer(Modifier.height(12.dp))
                                StoryCaption(strings.coverageSince(it.take(10)), 12f)
                            }
                        }
                        deliveryStatus?.let {
                            Spacer(Modifier.height(18.dp))
                            Text(it, Modifier.widthIn(max = 620.dp).testTag("wrapped-upload-status"), color = StoryMuted, fontSize = 13.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
                        }
                        Spacer(Modifier.height(30.dp))
                        Button(
                            onClick = onRetry,
                            modifier = Modifier.heightIn(min = 48.dp).testTag("wrapped-retry"),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent, contentColor = AppColors.onAccent),
                        ) { Text(strings.retry, fontWeight = FontWeight.SemiBold) }
                    }
                }
                Text(strings.wrappedMeasured, Modifier.fillMaxWidth().padding(24.dp), color = StoryMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun StoryEyebrow(
    label: String,
    accent: Color = AppColors.accent,
) {
    Surface(
        shape = CircleShape,
        color = Color(0xFFFFFFFF).copy(alpha = 0.10f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFFFFF).copy(alpha = 0.20f)),
        modifier = Modifier.padding(bottom = 12.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(accent))
            Text(
                text = label.uppercase(),
                color = Color(0xFFFFFFFF),
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.8.sp,
            )
        }
    }
}

internal data class AnimePersona(
    val title: String,
    val subtitle: String,
    val description: String,
    val badgeColor: Color,
    val secondaryColor: Color,
    val iconEmoji: String,
)

internal fun resolveAnimePersona(data: ViewingInsights): AnimePersona {
    val topGenre = data.genres.maxByOrNull { it.watchSeconds }?.name?.lowercase() ?: ""
    val hours = (data.watchSeconds / 3600).toInt()
    val completed = data.completedSeries

    return when {
        "action" in topGenre || "shounen" in topGenre || "shonen" in topGenre -> AnimePersona(
            title = "The Shonen Protagonist",
            subtitle = "POWER & PERSEVERANCE",
            description = "You never back down from a fight or a high-stakes training arc. Adrenaline and triumph are your fuel.",
            badgeColor = Color(0xFFF59E0B),
            secondaryColor = Color(0xFFEF4444),
            iconEmoji = "⚔️",
        )
        "romance" in topGenre || "drama" in topGenre || "shoujo" in topGenre -> AnimePersona(
            title = "The Hopeless Romantic",
            subtitle = "HEARTSTRINGS & VIBES",
            description = "You came for the aesthetic, but stayed for the slow-burn confessions and emotional damage.",
            badgeColor = Color(0xFFEC4899),
            secondaryColor = Color(0xFFF43F5E),
            iconEmoji = "🌸",
        )
        "fantasy" in topGenre || "isekai" in topGenre || "adventure" in topGenre -> AnimePersona(
            title = "The Otherworld Explorer",
            subtitle = "BEYOND REALITY",
            description = "Reality is okay, but you'd rather wander through enchanted dungeons and mystical realms.",
            badgeColor = Color(0xFF06B6D4),
            secondaryColor = Color(0xFF8B5CF6),
            iconEmoji = "✨",
        )
        "comedy" in topGenre || "slice of life" in topGenre -> AnimePersona(
            title = "The Comfort Connoisseur",
            subtitle = "MAXIMUM WHOLESOME",
            description = "Pure comfort food for the soul. Maximum laughs, zero stress, and endless cozy marathons.",
            badgeColor = Color(0xFF10B981),
            secondaryColor = Color(0xFFF59E0B),
            iconEmoji = "☕",
        )
        "sci-fi" in topGenre || "mystery" in topGenre || "psychological" in topGenre || "thriller" in topGenre -> AnimePersona(
            title = "The Master Tactician",
            subtitle = "MIND-BENDER",
            description = "You were analyzing every clue and predicting the major plot twist three seasons in advance.",
            badgeColor = Color(0xFF8B5CF6),
            secondaryColor = Color(0xFF3B82F6),
            iconEmoji = "🧠",
        )
        "supernatural" in topGenre || "horror" in topGenre || "dark fantasy" in topGenre -> AnimePersona(
            title = "The Midnight Sorcerer",
            subtitle = "SHADOW REALM",
            description = "You thrive when the clock strikes midnight and things get eerie, occult, and atmospheric.",
            badgeColor = Color(0xFFA855F7),
            secondaryColor = Color(0xFF06B6D4),
            iconEmoji = "🔮",
        )
        completed >= 5 || hours >= 50 -> AnimePersona(
            title = "The Anime Vanguard",
            subtitle = "UNSTOPPABLE DEDICATION",
            description = "When a series drops, you conquer it. Your stamina and dedication are practically legendary.",
            badgeColor = Color(0xFFF59E0B),
            secondaryColor = Color(0xFFEC4899),
            iconEmoji = "👑",
        )
        else -> AnimePersona(
            title = "The Omnivorous Otaku",
            subtitle = "CURIOUS & ECLECTIC",
            description = "No genre is safe from your watchlist. You sample every flavor and follow pure curiosity.",
            badgeColor = Color(0xFF8B5CF6),
            secondaryColor = Color(0xFFF59E0B),
            iconEmoji = "⭐",
        )
    }
}

@Composable
private fun WrappedStoryBackground(slide: WrappedSlide, accent: Color, reduceMotion: Boolean = false) {
    val infiniteTransition = rememberInfiniteTransition(label = "wrapped-ambient")
    val pulse by if (reduceMotion) remember { mutableStateOf(1f) } else infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(3400, easing = EaseInOutQuad), RepeatMode.Reverse),
        label = "ambient-pulse",
    )
    val waveRotation by if (reduceMotion) remember { mutableStateOf(0f) } else infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(6200, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "wave-rot",
    )
    val floatY by if (reduceMotion) remember { mutableStateOf(0f) } else infiniteTransition.animateFloat(
        initialValue = -20f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(tween(5400, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "ambient-float",
    )
    val floatX by if (reduceMotion) remember { mutableStateOf(0f) } else infiniteTransition.animateFloat(
        initialValue = -16f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(tween(6800, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "ambient-float-x",
    )

    Canvas(Modifier.fillMaxSize()) {
        val (baseTop, baseMid, baseBottom) = when (slide) {
            WrappedSlide.Intro -> Triple(Color(0xFF1F0D3D), Color(0xFF380D5C), Color(0xFF0B0314))
            WrappedSlide.Time -> Triple(Color(0xFF1E072E), Color(0xFF4C054E), Color(0xFF0F0218))
            WrappedSlide.Completed -> Triple(Color(0xFF331005), Color(0xFF4D1C04), Color(0xFF100502))
            WrappedSlide.Titles -> Triple(Color(0xFF042433), Color(0xFF0A3C52), Color(0xFF021018))
            WrappedSlide.Months -> Triple(Color(0xFF04261A), Color(0xFF084F3B), Color(0xFF02120C))
            WrappedSlide.Genres -> Triple(Color(0xFF2C093D), Color(0xFF5B1775), Color(0xFF0F0218))
            WrappedSlide.Top -> Triple(Color(0xFF2E1702), Color(0xFF4C2103), Color(0xFF0D0601))
            WrappedSlide.Outro -> Triple(Color(0xFF190C33), Color(0xFF2D1259), Color(0xFF080312))
        }

        // Rich, saturated base gradient
        drawRect(Brush.verticalGradient(listOf(baseTop, baseMid, baseBottom), 0f, size.height))

        val (primaryAura, secondaryAura, accentAura) = when (slide) {
            WrappedSlide.Intro -> Triple(Color(0xFF8B5CF6), Color(0xFFEC4899), Color(0xFFF59E0B))
            WrappedSlide.Time -> Triple(Color(0xFF7C3AED), Color(0xFFFB7185), Color(0xFFF59E0B))
            WrappedSlide.Completed -> Triple(Color(0xFFF59E0B), Color(0xFFEF4444), Color(0xFFFCD34D))
            WrappedSlide.Titles -> Triple(Color(0xFF06B6D4), Color(0xFF3B82F6), Color(0xFF8B5CF6))
            WrappedSlide.Months -> Triple(Color(0xFF10B981), Color(0xFF34D399), Color(0xFF06B6D4))
            WrappedSlide.Genres -> Triple(Color(0xFFD946EF), Color(0xFF8B5CF6), Color(0xFF22D3EE))
            WrappedSlide.Top -> Triple(Color(0xFFF59E0B), Color(0xFFE11D48), Color(0xFF8B5CF6))
            WrappedSlide.Outro -> Triple(Color(0xFF8B5CF6), Color(0xFFEC4899), Color(0xFFF59E0B))
        }

        val center = Offset(size.width * 0.82f + floatX, size.height * 0.22f + floatY)
        val subCenter = Offset(size.width * 0.18f - floatX, size.height * 0.82f - floatY)
        val centerGlow = Offset(size.width * 0.50f, size.height * 0.46f + floatY * 0.4f)

        // Bold, electric Spotify auras
        drawRect(Brush.radialGradient(listOf(primaryAura.copy(alpha = 0.55f), Color.Transparent), center, size.maxDimension * 0.95f * pulse))
        drawRect(Brush.radialGradient(listOf(secondaryAura.copy(alpha = 0.45f), Color.Transparent), subCenter, size.maxDimension * 0.85f * pulse))
        drawRect(Brush.radialGradient(listOf(accentAura.copy(alpha = 0.32f), Color.Transparent), centerGlow, size.minDimension * 0.70f * pulse))

        // Spotify signature dynamic diagonal light waves / ribbons
        rotate(degrees = 28f + waveRotation, pivot = Offset(size.width * 0.5f, size.height * 0.5f)) {
            val ribbonHeight = size.height * 0.28f
            val ribbonY = size.height * 0.36f + floatY * 0.8f
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, primaryAura.copy(alpha = 0.16f * pulse), secondaryAura.copy(alpha = 0.20f * pulse), Color.Transparent),
                    startY = ribbonY,
                    endY = ribbonY + ribbonHeight,
                ),
                topLeft = Offset(-size.width * 0.5f, ribbonY),
                size = Size(size.width * 2f, ribbonHeight),
            )
        }

        // Anamorphic horizontal lens flare streak
        val flareY = size.height * 0.42f + floatY * 0.3f
        drawLine(
            Brush.horizontalGradient(
                listOf(Color.Transparent, primaryAura.copy(alpha = 0.35f * pulse), secondaryAura.copy(alpha = 0.45f * pulse), Color.Transparent),
                0f, size.width,
            ),
            Offset(0f, flareY),
            Offset(size.width, flareY),
            strokeWidth = 2.5.dp.toPx(),
        )

        // Floating ambient stardust specks
        val seedOffsets = listOf(
            0.12f to 0.18f, 0.88f to 0.14f, 0.25f to 0.42f, 0.76f to 0.38f,
            0.18f to 0.68f, 0.84f to 0.62f, 0.32f to 0.88f, 0.68f to 0.82f,
            0.50f to 0.25f, 0.42f to 0.72f, 0.92f to 0.48f, 0.08f to 0.52f,
            0.55f to 0.12f, 0.35f to 0.58f, 0.72f to 0.92f, 0.15f to 0.35f,
        )
        seedOffsets.forEachIndexed { idx, (normX, normY) ->
            val drift = if (idx % 2 == 0) floatY else -floatY
            val driftX = if (idx % 3 == 0) floatX else -floatX * 0.5f
            val pt = Offset(size.width * normX + driftX, size.height * normY + drift * 0.8f)
            val speckAlpha = (0.15f + (idx % 5) * 0.06f) * pulse
            val speckSize = (1.5f + (idx % 3) * 0.9f).dp.toPx()
            drawCircle(Color.White.copy(alpha = speckAlpha), speckSize, pt)
        }

        // Cinematic top and bottom vignettes
        drawRect(
            Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent), 0f, size.height * 0.18f),
        )
        drawRect(
            Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f)), size.height * 0.82f, size.height),
        )
    }
}

@Composable
private fun StorySlideBody(slide: WrappedSlide, data: ViewingInsights, profileName: String, compact: Boolean, reduceMotion: Boolean, accent: Color) {
    val strings = LocalAppStrings.current.viewing
    var revealed by remember(slide) { mutableStateOf(reduceMotion) }
    LaunchedEffect(slide) { revealed = true }
    // Staggered entrance: headline -> stat -> caption
    val headlineAlpha by animateFloatAsState(if (revealed) 1f else 0f, tween(if (reduceMotion) 0 else 400), label = "head-a")
    val headlineY by animateFloatAsState(if (revealed) 0f else 40f, tween(if (reduceMotion) 0 else 500, easing = EaseOutCubic), label = "head-y")
    val statAlpha by animateFloatAsState(if (revealed) 1f else 0f, tween(if (reduceMotion) 0 else 500, delayMillis = if (reduceMotion) 0 else 200), label = "stat-a")
    val statScale by animateFloatAsState(if (revealed) 1f else 0.7f, tween(if (reduceMotion) 0 else 600, delayMillis = if (reduceMotion) 0 else 200, easing = EaseOutBack), label = "stat-s")
    val captionAlpha by animateFloatAsState(if (revealed) 1f else 0f, tween(if (reduceMotion) 0 else 400, delayMillis = if (reduceMotion) 0 else 500), label = "cap-a")

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = if (compact) 24.dp else 36.dp, vertical = 20.dp)
            .testTag("story-slide-${slide.name}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        when (slide) {
            WrappedSlide.Intro -> {
                Column(
                    Modifier.graphicsLayer { alpha = headlineAlpha; translationY = headlineY },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    StoryEyebrow("${data.year} WRAPPED", Color(0xFFF59E0B))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "YOUR 2026\nIN ANIME",
                        modifier = Modifier.semantics { heading() },
                        style = TextStyle(
                            brush = Brush.linearGradient(listOf(Color(0xFFFFF4D0), Color(0xFFF59E0B), Color(0xFFEC4899))),
                            fontSize = (if (compact) 44f else 54f).sp,
                            lineHeight = (if (compact) 48f else 58f).sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-1.5).sp,
                            textAlign = TextAlign.Center,
                        ),
                    )
                }
                Spacer(Modifier.height(18.dp))
                Column(
                    Modifier.graphicsLayer { alpha = statAlpha; scaleX = statScale; scaleY = statScale },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = Color(0xFFFFFFFF).copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.5.dp,
                            Brush.sweepGradient(listOf(Color(0xFF8B5CF6), Color(0xFFEC4899), Color(0xFFF59E0B), Color(0xFF8B5CF6))),
                        ),
                        modifier = Modifier.fillMaxWidth().widthIn(max = 440.dp),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Box(
                                Modifier.size(54.dp).clip(CircleShape).background(
                                    Brush.sweepGradient(listOf(Color(0xFF8B5CF6), Color(0xFFEC4899), Color(0xFFF59E0B), Color(0xFF8B5CF6))),
                                ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(Modifier.size(46.dp).clip(CircleShape).background(Color(0xFF100E1C)), contentAlignment = Alignment.Center) {
                                    Text(
                                        profileName.take(1).uppercase().ifBlank { "M" },
                                        color = StoryInk,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 20.sp,
                                    )
                                }
                            }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = strings.wrappedYourYear(profileName),
                                    color = StoryInk,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = if (compact) 16.sp else 18.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = "Official Viewing & Streaming Archive",
                                    color = Color(0xFFAFAEC2),
                                    fontSize = 12.sp,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Column(
                    Modifier.graphicsLayer { alpha = captionAlpha },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFFFFFFF).copy(alpha = 0.06f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFFFFF).copy(alpha = 0.12f)),
                    ) {
                        Text(
                            data.coverageStartedAt?.let { strings.coverageSince(it.take(10)) } ?: strings.wrappedCoverageUnknown,
                            color = Color(0xFFD4D3E0),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(
                        "Every binge. Every obsession. Every late-night finale.",
                        color = StoryMuted,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            "TAP TO START YOUR STORY",
                            color = Color(0xFFF59E0B),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.6.sp,
                        )
                        Text("→", color = Color(0xFFF59E0B), fontSize = 14.sp, fontWeight = FontWeight.Black)
                    }
                    if (!hasWrappedPlayback(data)) {
                        Spacer(Modifier.height(20.dp))
                        StoryCaption(strings.noViewingInsights)
                    }
                }
            }
            WrappedSlide.Time -> {
                val hours = (data.watchSeconds / 3600).toInt()
                val minutes = ((data.watchSeconds % 3600) / 60).toInt()
                val animatedHours by animateIntAsState(if (revealed) hours else 0, tween(if (reduceMotion) 0 else 1200, easing = EaseOutCubic), label = "hours")
                val animatedMinutes by animateIntAsState(if (revealed) minutes else 0, tween(if (reduceMotion) 0 else 1400, easing = EaseOutCubic), label = "minutes")
                val daysDouble = data.watchSeconds / 86400.0
                val daysFormatted = if (daysDouble >= 1.0) ((daysDouble * 10).toInt() / 10f).toString() else null

                Column(
                    Modifier.graphicsLayer { alpha = headlineAlpha; translationY = headlineY },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    StoryEyebrow("TOTAL SCREEN TIME", Color(0xFF8B5CF6))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "You didn't just watch anime.\nYou lived in it.",
                        color = Color.White,
                        fontSize = if (compact) 22.sp else 28.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.5).sp,
                        textAlign = TextAlign.Center,
                        lineHeight = if (compact) 26.sp else 32.sp,
                    )
                }
                Spacer(Modifier.height(if (compact) 16.dp else 24.dp))
                Column(
                    Modifier.graphicsLayer { alpha = statAlpha; scaleX = statScale; scaleY = statScale },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        animatedHours.toString(),
                        style = TextStyle(
                            brush = Brush.linearGradient(listOf(Color(0xFFFFF4D0), Color(0xFFF59E0B), Color(0xFFFF6B6B))),
                            fontSize = (if (compact) 110f else 140f).sp,
                            lineHeight = (if (compact) 110f else 140f).sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-6).sp,
                            textAlign = TextAlign.Center,
                        ),
                    )
                    Text(
                        "HOURS STREAMED",
                        color = Color(0xFFFFF4D0),
                        fontSize = if (compact) 18.sp else 22.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 4.sp,
                        textAlign = TextAlign.Center,
                    )
                    if (minutes > 0) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "+ ${animatedMinutes}m of episodes",
                            color = Color(0xFFFCA5A5),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Spacer(Modifier.height(if (compact) 18.dp else 26.dp))
                Column(
                    Modifier.graphicsLayer { alpha = captionAlpha },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFFFFFFF).copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.35f)),
                        modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text("⏳", fontSize = 24.sp)
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (daysFormatted != null) "That's roughly $daysFormatted full days of non-stop adventures."
                                    else "Every second measured directly from your video player.",
                                    color = StoryInk,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 19.sp,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    StoryCaption(strings.wrappedMeasured, 12f)
                    if (data.watchSeconds < 60) StoryCaption(strings.wrappedRecordedSeconds(data.watchSeconds.toInt()), 12f)
                }
            }
            WrappedSlide.Completed -> {
                val animatedCount by animateIntAsState(if (revealed) data.completedSeries else 0, tween(if (reduceMotion) 0 else 1000, easing = EaseOutCubic), label = "completed")

                Column(
                    Modifier.graphicsLayer { alpha = headlineAlpha; translationY = headlineY },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    StoryEyebrow("SERIES DEDICATION", Color(0xFFF59E0B))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "You're a finisher.\nNo cliffhangers left unsolved.",
                        color = Color.White,
                        fontSize = if (compact) 22.sp else 28.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.5).sp,
                        textAlign = TextAlign.Center,
                        lineHeight = if (compact) 26.sp else 32.sp,
                    )
                }
                Spacer(Modifier.height(if (compact) 16.dp else 24.dp))
                Column(
                    Modifier.graphicsLayer { alpha = statAlpha; scaleX = statScale; scaleY = statScale },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        animatedCount.toString(),
                        style = TextStyle(
                            brush = Brush.linearGradient(listOf(Color(0xFFFFF0B8), Color(0xFFF59E0B), Color(0xFFD97706))),
                            fontSize = (if (compact) 110f else 140f).sp,
                            lineHeight = (if (compact) 110f else 140f).sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-6).sp,
                            textAlign = TextAlign.Center,
                        ),
                    )
                    Text(
                        "SERIES COMPLETED",
                        color = Color(0xFFFFF0B8),
                        fontSize = if (compact) 18.sp else 22.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 4.sp,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(if (compact) 18.dp else 26.dp))
                Column(
                    Modifier.graphicsLayer { alpha = captionAlpha },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFFFFFFF).copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.40f)),
                        modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text("🏆", fontSize = 24.sp)
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "The 100% Commitment Club",
                                    color = Color(0xFFFFF0B8),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    "You saw ${data.completedSeries} full stories from premiere to the final credit crawl.",
                                    color = StoryInk,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    StoryCaption(strings.insightsCompletionNote, 12f)
                }
            }
            WrappedSlide.Titles -> {
                val animatedAnime by animateIntAsState(if (revealed) data.anime else 0, tween(if (reduceMotion) 0 else 1200, easing = EaseOutCubic), label = "anime-count")
                val animatedEps by animateIntAsState(if (revealed) data.episodes else 0, tween(if (reduceMotion) 0 else 1400, easing = EaseOutCubic), label = "eps-count")

                Column(
                    Modifier.graphicsLayer { alpha = headlineAlpha; translationY = headlineY },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    StoryEyebrow("YOUR EXPEDITION", Color(0xFF06B6D4))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "You covered serious ground.\nAcross endless worlds.",
                        color = Color.White,
                        fontSize = if (compact) 22.sp else 28.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.5).sp,
                        textAlign = TextAlign.Center,
                        lineHeight = if (compact) 26.sp else 32.sp,
                    )
                }
                Spacer(Modifier.height(if (compact) 18.dp else 28.dp))
                Row(
                    Modifier.graphicsLayer { alpha = statAlpha; scaleX = statScale; scaleY = statScale }
                        .fillMaxWidth().widthIn(max = 440.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFFFFFFFF).copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF06B6D4).copy(alpha = 0.40f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            Modifier.padding(horizontal = 14.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                animatedAnime.toString(),
                                style = TextStyle(
                                    brush = Brush.linearGradient(listOf(Color(0xFF67E8F9), Color(0xFF06B6D4), Color(0xFF3B82F6))),
                                    fontSize = (if (compact) 56f else 68f).sp,
                                    lineHeight = (if (compact) 56f else 68f).sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-3).sp,
                                    textAlign = TextAlign.Center,
                                ),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "ANIME\nWORLDS",
                                color = Color(0xFF67E8F9),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.6.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 15.sp,
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFFFFFFFF).copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.40f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            Modifier.padding(horizontal = 14.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                animatedEps.toString(),
                                style = TextStyle(
                                    brush = Brush.linearGradient(listOf(Color(0xFFC4B5FD), Color(0xFF8B5CF6), Color(0xFFEC4899))),
                                    fontSize = (if (compact) 56f else 68f).sp,
                                    lineHeight = (if (compact) 56f else 68f).sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-3).sp,
                                    textAlign = TextAlign.Center,
                                ),
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "EPISODES\nDEVOURED",
                                color = Color(0xFFC4B5FD),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.6.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 15.sp,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(if (compact) 18.dp else 26.dp))
                Column(
                    Modifier.graphicsLayer { alpha = captionAlpha },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFFFFFFF).copy(alpha = 0.08f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFFFFF).copy(alpha = 0.16f)),
                    ) {
                        Text(
                            "From weekly season drops to all-night marathons",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                            textAlign = TextAlign.Center,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    StoryCaption(strings.wrappedDistinctTitlesNote, 12f)
                }
            }
            WrappedSlide.Months -> {
                val months = wrappedMonths(data)
                val peakIdx = months.indexOf(months.maxOrNull())
                val peakMonth = if (peakIdx >= 0) strings.monthlyViewingLabel(peakIdx + 1) else null
                val peakHours = if (peakIdx >= 0) viewingDuration(months[peakIdx]) else null

                Column(
                    Modifier.graphicsLayer { alpha = headlineAlpha; translationY = headlineY },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    StoryEyebrow("VIEWING RHYTHM", Color(0xFF10B981))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (peakMonth != null) "$peakMonth was your\npeak anime season." else "Your year had\nan electric rhythm.",
                        color = Color.White,
                        fontSize = if (compact) 24.sp else 30.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.5).sp,
                        textAlign = TextAlign.Center,
                        lineHeight = if (compact) 28.sp else 34.sp,
                    )
                }
                Spacer(Modifier.height(if (compact) 16.dp else 24.dp))
                Box(
                    Modifier.graphicsLayer { alpha = statAlpha; scaleX = statScale; scaleY = statScale }
                        .fillMaxWidth().widthIn(max = 440.dp),
                ) {
                    StoryMonthBars(data, compact, revealed, reduceMotion, accent)
                }
                Spacer(Modifier.height(18.dp))
                Column(
                    Modifier.graphicsLayer { alpha = captionAlpha },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (peakIdx >= 0 && peakHours != null) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFFFFFFFF).copy(alpha = 0.08f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.45f)),
                            modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
                        ) {
                            Row(
                                Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text("🔥", fontSize = 20.sp)
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "Peak Month: $peakMonth",
                                        color = Color(0xFFFFF0B8),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Text(
                                        "$peakHours logged in this month alone",
                                        color = StoryInk,
                                        fontSize = 12.sp,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            WrappedSlide.Genres -> {
                val genres = wrappedGenres(data)
                val topGenre = genres.firstOrNull()
                val persona = resolveAnimePersona(data)

                Column(
                    Modifier.graphicsLayer { alpha = headlineAlpha; translationY = headlineY },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    StoryEyebrow("YOUR ANIME PERSONA", persona.badgeColor)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Your taste tells a story.",
                        color = StoryMuted,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(if (compact) 14.dp else 22.dp))
                Column(
                    Modifier.graphicsLayer { alpha = statAlpha; scaleX = statScale; scaleY = statScale },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = Color(0xFF0D0A1C).copy(alpha = 0.85f),
                        border = androidx.compose.foundation.BorderStroke(
                            2.dp,
                            Brush.linearGradient(listOf(persona.badgeColor, persona.secondaryColor, persona.badgeColor)),
                        ),
                        modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
                    ) {
                        Column(
                            Modifier.padding(horizontal = 22.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                Modifier.size(52.dp).clip(CircleShape).background(
                                    Brush.radialGradient(listOf(persona.badgeColor.copy(alpha = 0.35f), Color.Transparent)),
                                ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(persona.iconEmoji, fontSize = 28.sp)
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                persona.subtitle,
                                color = persona.badgeColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                persona.title,
                                style = TextStyle(
                                    brush = Brush.linearGradient(listOf(Color.White, persona.badgeColor)),
                                    fontSize = (if (compact) 24f else 28f).sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-0.5).sp,
                                    textAlign = TextAlign.Center,
                                ),
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                persona.description,
                                color = StoryInk.copy(alpha = 0.88f),
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                textAlign = TextAlign.Center,
                            )
                            if (topGenre != null) {
                                Spacer(Modifier.height(14.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = persona.badgeColor.copy(alpha = 0.18f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, persona.badgeColor.copy(alpha = 0.50f)),
                                ) {
                                    Text(
                                        "#1 Genre: ${topGenre.name} · ${viewingDuration(topGenre.watchSeconds)}",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(if (compact) 14.dp else 20.dp))
                Column(
                    Modifier.graphicsLayer { alpha = captionAlpha },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (genres.size > 1) {
                        Text(
                            "YOU ALSO LOVED",
                            color = StoryMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.4.sp,
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            genres.drop(1).forEach { genre ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFFFFFFF).copy(alpha = 0.06f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFFFFF).copy(alpha = 0.12f)),
                                ) {
                                    Row(
                                        Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(genre.name, color = StoryInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("·", color = StoryMuted, fontSize = 13.sp)
                                        Text(viewingDuration(genre.watchSeconds), color = StoryMuted, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    StoryCaption(strings.wrappedGenreOverlap, 12f)
                }
            }
            WrappedSlide.Top -> {
                val titles = wrappedAnime(data)

                Column(
                    Modifier.graphicsLayer { alpha = headlineAlpha; translationY = headlineY },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    StoryEyebrow("YOUR #1 ANIME", Color(0xFFF59E0B))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "One anime had you hooked.\nYour undeniable obsession.",
                        color = Color.White,
                        fontSize = if (compact) 22.sp else 28.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.5).sp,
                        textAlign = TextAlign.Center,
                        lineHeight = if (compact) 26.sp else 32.sp,
                    )
                }
                Spacer(Modifier.height(if (compact) 14.dp else 22.dp))
                Column(
                    Modifier.graphicsLayer { alpha = statAlpha; scaleX = statScale; scaleY = statScale },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = Color(0xFF100D1C).copy(alpha = 0.85f),
                        border = androidx.compose.foundation.BorderStroke(
                            2.dp,
                            Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFEC4899), Color(0xFF8B5CF6))),
                        ),
                        modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
                    ) {
                        Column(
                            Modifier.padding(horizontal = 22.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                Modifier.size(48.dp).clip(CircleShape).background(
                                    Brush.sweepGradient(listOf(Color(0xFFF59E0B), Color(0xFFEC4899), Color(0xFF8B5CF6), Color(0xFFF59E0B))),
                                ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF0C0A18)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        "01",
                                        color = Color(0xFFFFF0B8),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black,
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                titles.first().title,
                                color = StoryInk,
                                fontSize = if (compact) 22.sp else 28.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                                lineHeight = if (compact) 27.sp else 34.sp,
                                letterSpacing = (-0.5).sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(12.dp))
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFF59E0B).copy(alpha = 0.20f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.50f)),
                            ) {
                                Text(
                                    "${viewingDuration(titles.first().watchSeconds)} watched",
                                    color = Color(0xFFFFF0B8),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(if (compact) 14.dp else 20.dp))
                Column(
                    Modifier.graphicsLayer { alpha = captionAlpha },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (titles.size > 1) {
                        Text(
                            "RUNNER-UPS",
                            color = StoryMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.4.sp,
                        )
                        Spacer(Modifier.height(8.dp))
                        titles.drop(1).forEachIndexed { i, title ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFFFFFFF).copy(alpha = 0.05f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFFFFF).copy(alpha = 0.10f)),
                                modifier = Modifier.fillMaxWidth().widthIn(max = 440.dp).padding(vertical = 3.dp),
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text("0${i + 2}", color = accent, fontSize = 15.sp, fontWeight = FontWeight.Black)
                                    Column(Modifier.weight(1f)) {
                                        Text(title.title, color = StoryInk, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(viewingDuration(title.watchSeconds), color = StoryMuted, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            WrappedSlide.Outro -> Unit
        }
    }
}

@Composable
private fun StoryMonthBars(data: ViewingInsights, compact: Boolean, revealed: Boolean, reduceMotion: Boolean, accent: Color) {
    val strings = LocalAppStrings.current.viewing
    val months = wrappedMonths(data)
    val maximum = months.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
    val peakIndex = months.indexOf(months.maxOrNull())
    Row(
        Modifier.fillMaxWidth().height(if (compact) 190.dp else 230.dp),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 9.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        months.forEachIndexed { i, seconds ->
            val fraction by animateFloatAsState(
                if (revealed) (seconds / maximum).toFloat() else 0f,
                tween(if (reduceMotion) 0 else 650, delayMillis = if (reduceMotion) 0 else i * 40),
                label = "month-$i",
            )
            val isPeak = seconds > 0 && i == peakIndex
            Column(
                Modifier.weight(1f).clearAndSetSemantics {
                    contentDescription = "${strings.monthlyViewingLabel(i + 1)} ${data.year}: ${viewingDuration(seconds)} (${strings.wrappedTimeUnit})"
                },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        Modifier.fillMaxSize().clip(CircleShape)
                            .background(StoryInk.copy(alpha = 0.08f)),
                    )
                    if (seconds > 0) {
                        val barBrush = if (isPeak) {
                            Brush.verticalGradient(listOf(Color(0xFFFFF0B8), Color(0xFFF59E0B), Color(0xFFD97706)))
                        } else {
                            Brush.verticalGradient(listOf(Color(0xFF67E8F9), Color(0xFF06B6D4), Color(0xFF0284C7)))
                        }
                        Box(
                            Modifier.fillMaxWidth()
                                .fillMaxHeight(fraction.coerceAtLeast(0.08f))
                                .clip(CircleShape)
                                .background(barBrush),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                if (isPeak) {
                    Text("🔥", fontSize = 10.sp)
                    Spacer(Modifier.height(2.dp))
                }
                Text(
                    if (compact) (i + 1).toString() else strings.monthlyViewingLabel(i + 1),
                    color = if (isPeak) Color(0xFFFFF0B8) else StoryMuted,
                    fontSize = 11.sp,
                    fontWeight = if (isPeak) FontWeight.Black else FontWeight.Normal,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StoryOutro(
    data: ViewingInsights,
    profileName: String,
    onSaveCard: suspend (ImageBitmap) -> RecapCardExportResult,
    isAuthorized: () -> Boolean,
    saving: Boolean,
    onSaving: (Boolean) -> Unit,
    onReplay: () -> Unit,
) {
    val strings = LocalAppStrings.current.viewing
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var selectedTheme by remember { mutableStateOf(RecapCardTheme.Sunset) }
    val card = rememberRecapCardBitmap(data, profileName, theme = selectedTheme)
    val latestSave by rememberUpdatedState(onSaveCard)
    val latestGuard by rememberUpdatedState(isAuthorized)
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = maxWidth < 600.dp
        val previewWidth = minOf(if (compact) maxWidth - 48.dp else 380.dp, ((maxHeight - 330.dp).coerceAtLeast(200.dp)) * (2f / 3f))
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 20.dp).testTag("story-slide-Outro"),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StoryEyebrow("YOUR 2026 RECAP", Color(0xFF8B5CF6))
            StoryTitle(strings.wrappedOutroHeadline, if (compact) 28.sp else 36.sp)
            Spacer(Modifier.height(14.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 6.dp),
            ) {
                RecapCardTheme.entries.forEach { theme ->
                    val selected = theme == selectedTheme
                    Surface(
                        onClick = { selectedTheme = theme },
                        shape = CircleShape,
                        color = if (selected) theme.primaryAura.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (selected) theme.primaryAura.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.12f),
                        ),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(theme.primaryAura))
                            Text(
                                theme.displayName,
                                color = if (selected) Color.White else StoryMuted,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Box(
                Modifier.padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.width(previewWidth + 14.dp).aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFF8B5CF6).copy(alpha = 0.28f), Color(0xFFF59E0B).copy(alpha = 0.12f), Color.Transparent),
                            ),
                        ),
                )
                Image(
                    bitmap = card,
                    contentDescription = strings.wrappedCardDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.width(previewWidth).aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.5.dp, Color(0xFFFFFFFF).copy(alpha = 0.25f), RoundedCornerShape(18.dp)),
                )
            }
            Spacer(Modifier.height(18.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (saving || !latestGuard()) return@Button
                        onSaving(true)
                        message = null
                        error = false
                        scope.launch {
                            try {
                                when (latestSave(card)) {
                                    RecapCardExportResult.Saved -> if (latestGuard()) message = strings.wrappedSaveSucceeded
                                    RecapCardExportResult.Cancelled -> Unit
                                    RecapCardExportResult.Unauthorized -> { error = true; message = strings.wrappedAccessExpired }
                                }
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                                if (latestGuard()) { error = true; message = strings.wrappedSaveFailed }
                            } finally {
                                onSaving(false)
                            }
                        }
                    },
                    enabled = !saving,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("story-save"),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent, contentColor = AppColors.onAccent),
                ) {
                    if (saving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = AppColors.onAccent)
                    else Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.wrappedSaveCard, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        if (!latestGuard()) return@OutlinedButton
                        runCatching { clipboard.setText(AnnotatedString(wrappedRecapText(data, strings))) }
                            .onSuccess { copied = true; message = strings.recapCopied; error = false }
                            .onFailure { error = true; message = strings.insightsCopyFailed }
                    },
                    enabled = !saving,
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StoryInk),
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFFFFF).copy(alpha = 0.22f)),
                ) {
                    Icon(if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.shareRecap, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(10.dp))
            message?.let { Text(it, color = if (error) Color(0xFFFF9696) else Color(0xFF9DE5C2), fontSize = 13.sp, textAlign = TextAlign.Center) }
            StoryCaption(strings.wrappedPreviewHint, 12f)
            TextButton(onClick = onReplay, enabled = !saving, colors = ButtonDefaults.textButtonColors(contentColor = StoryInk)) {
                Icon(Icons.Outlined.Replay, null, Modifier.size(17.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.wrappedReplay)
            }
        }
    }
}

@Composable
private fun StoryIconButton(label: String, icon: ImageVector, onClick: () -> Unit, enabled: Boolean = true, tag: String = "") {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(48.dp).testTag(tag).mizukiGlass(shape = CircleShape)
            .background(StoryBackground.copy(alpha = 0.72f), CircleShape),
    ) {
        Icon(icon, contentDescription = label, tint = StoryInk.copy(alpha = if (enabled) 1f else 0.25f), modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun StoryHeadline(text: String, size: Float, color: Color = StoryInk) {
    Text(text, Modifier.fillMaxWidth().semantics { heading() }, color = color, fontSize = size.sp, lineHeight = (size * 1.1f).sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-size * 0.035f).sp, textAlign = TextAlign.Center)
}

@Composable
private fun StoryTitle(text: String, size: androidx.compose.ui.unit.TextUnit) {
    Text(text, Modifier.widthIn(max = 700.dp).semantics { heading() }, color = StoryInk, fontSize = size, lineHeight = size * 1.2f, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.8).sp, textAlign = TextAlign.Center)
}

@Composable
private fun StoryCaption(text: String, fontSize: Float = 16f) {
    Text(text, Modifier.widthIn(max = 620.dp), color = StoryMuted, fontSize = fontSize.sp, lineHeight = (fontSize * 1.5f).sp, textAlign = TextAlign.Center)
}

@Composable
private fun StoryLabel(text: String) {
    Text(text.uppercase(), color = StoryMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, textAlign = TextAlign.Center)
}
