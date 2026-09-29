package com.r3ap3redit.anisurgex.screens.profiles

import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.logo_txt
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.ImageBitmap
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
        WrappedStoryBackground(slide, accent)
        Column(
            Modifier.widthIn(max = 1080.dp).fillMaxSize().safeDrawingPadding().align(Alignment.Center),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = if (compact) 18.dp else 32.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(painterResource(Res.drawable.logo_txt), contentDescription = "Mizuki", contentScale = ContentScale.Fit, modifier = Modifier.height(22.dp).widthIn(max = 120.dp))
                Spacer(Modifier.weight(1f))
                Text(data.year.toString(), color = StoryMuted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(8.dp))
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
                Modifier.fillMaxWidth().padding(horizontal = if (compact) 20.dp else 34.dp)
                    .semantics { contentDescription = strings.wrappedStep(index + 1, slides.size) },
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                slides.forEachIndexed { i, _ ->
                    Box(Modifier.weight(1f).height(3.dp).clip(CircleShape).background(StoryInk.copy(alpha = 0.18f))) {
                        val fraction = when { i < index -> 1f; i == index && slide == WrappedSlide.Outro -> 1f; i == index -> progress.value; else -> 0f }
                        Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(StoryInk))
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
                                        if (up.uptimeMillis - down.uptimeMillis < 250L) {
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
                Modifier.fillMaxWidth().padding(horizontal = if (compact) 16.dp else 30.dp, vertical = 8.dp),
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
            WrappedStoryBackground(WrappedSlide.Intro, AppColors.accent)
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
private fun WrappedStoryBackground(slide: WrappedSlide, accent: Color) {
    Canvas(Modifier.fillMaxSize()) {
        val alternate = slide in setOf(WrappedSlide.Months, WrappedSlide.Genres, WrappedSlide.Top)
        val center = if (alternate) Offset(size.width * 0.16f, size.height * 0.25f) else Offset(size.width * 0.85f, size.height * 0.3f)
        drawRect(Brush.radialGradient(listOf(accent.copy(alpha = 0.18f), Color.Transparent), center, size.maxDimension * 0.78f))
        drawRect(Brush.radialGradient(listOf(Color(0xFF7262E8).copy(alpha = 0.23f), Color.Transparent), Offset(size.width * 0.2f, size.height), size.maxDimension * 0.75f))
        val radius = size.minDimension * 0.6f
        repeat(4) { ring ->
            drawCircle(accent.copy(alpha = 0.055f), radius + ring * 28.dp.toPx(), center, style = Stroke(1.dp.toPx()))
        }
        if (slide == WrappedSlide.Intro || slide == WrappedSlide.Top) {
            repeat(3) { i ->
                val x = size.width * 0.6f + i * 45.dp.toPx()
                drawLine(StoryInk.copy(alpha = 0.025f), Offset(x, 0f), Offset(x - size.height * 0.32f, size.height), strokeWidth = 18.dp.toPx())
            }
        }
    }
}

@Composable
private fun StorySlideBody(slide: WrappedSlide, data: ViewingInsights, profileName: String, compact: Boolean, reduceMotion: Boolean, accent: Color) {
    val strings = LocalAppStrings.current.viewing
    val titleSize = if (compact) 30.sp else 44.sp
    var revealed by remember(slide) { mutableStateOf(reduceMotion) }
    LaunchedEffect(slide) { revealed = true }
    val entrance by animateFloatAsState(if (revealed) 1f else 0f, tween(if (reduceMotion) 0 else 520), label = "story-entrance")
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = if (compact) 24.dp else 64.dp, vertical = 24.dp)
            .graphicsLayer { alpha = entrance; translationY = (1f - entrance) * 24.dp.toPx() }
            .testTag("story-slide-${slide.name}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        when (slide) {
            WrappedSlide.Intro -> {
                StoryLabel(strings.wrappedRecordedViewing)
                Spacer(Modifier.height(14.dp))
                StoryHeadline(strings.wrappedLabel, if (compact) 52f else 88f)
                StoryHeadline(data.year.toString(), if (compact) 112f else 180f, accent)
                StoryCaption(strings.wrappedYourYear(profileName), fontSize = if (compact) 18f else 23f)
                Spacer(Modifier.height(22.dp))
                StoryCaption(data.coverageStartedAt?.let { strings.coverageSince(it.take(10)) } ?: strings.wrappedCoverageUnknown, 12f)
                if (!hasWrappedPlayback(data)) {
                    Spacer(Modifier.height(24.dp))
                    StoryCaption(strings.noViewingInsights)
                }
            }
            WrappedSlide.Time -> {
                StoryTitle(strings.wrappedTimeHeadline, titleSize)
                Spacer(Modifier.height(28.dp))
                val time = viewingDuration(data.watchSeconds)
                StoryHeadline(time, (if (compact) 86f else 144f) * (5f / time.length.coerceAtLeast(5)), accent)
                StoryLabel(strings.watchedTime)
                Spacer(Modifier.height(24.dp))
                StoryCaption(strings.wrappedMeasured)
                if (data.watchSeconds < 60) StoryCaption(strings.wrappedRecordedSeconds(data.watchSeconds.toInt()), 13f)
            }
            WrappedSlide.Completed -> {
                StoryTitle(strings.wrappedCompletedHeadline, titleSize)
                Spacer(Modifier.height(16.dp))
                StoryHeadline(data.completedSeries.toString(), if (compact) 120f else 172f, accent)
                StoryLabel(strings.completedSeries)
                Spacer(Modifier.height(24.dp))
                StoryCaption(strings.insightsCompletionNote, 13f)
            }
            WrappedSlide.Titles -> {
                StoryTitle(strings.wrappedTitlesHeadline, titleSize)
                Spacer(Modifier.height(26.dp))
                StoryHeadline(data.episodes.toString(), if (compact) 86f else 112f, accent)
                StoryLabel(strings.episodesWatched)
                Spacer(Modifier.height(24.dp))
                StoryHeadline(data.anime.toString(), if (compact) 66f else 90f)
                StoryLabel(strings.animeWatched)
                Spacer(Modifier.height(24.dp))
                StoryCaption(strings.wrappedDistinctTitlesNote, 12f)
            }
            WrappedSlide.Months -> {
                StoryTitle(strings.wrappedMonthsHeadline, titleSize)
                Spacer(Modifier.height(12.dp))
                StoryLabel(strings.monthlyViewing)
                Spacer(Modifier.height(32.dp))
                StoryMonthBars(data, compact, revealed, reduceMotion, accent)
                Spacer(Modifier.height(24.dp))
                val months = wrappedMonths(data)
                val peak = months.indexOf(months.maxOrNull())
                if (peak >= 0) StoryCaption(strings.wrappedMonthlyPeak(strings.monthlyViewingLabel(peak + 1), viewingDuration(months[peak])))
            }
            WrappedSlide.Genres -> {
                StoryTitle(strings.wrappedGenresHeadline, titleSize)
                Spacer(Modifier.height(30.dp))
                val genres = wrappedGenres(data)
                val maximum = genres.maxOf { it.watchSeconds }
                genres.forEachIndexed { i, genre ->
                    Column(Modifier.fillMaxWidth().widthIn(max = 640.dp).padding(vertical = 12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("0${i + 1}", color = accent, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                            Text(genre.name, Modifier.weight(1f), color = StoryInk, fontWeight = FontWeight.Bold, fontSize = if (compact) 22.sp else 30.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(Modifier.height(10.dp))
                        val fraction by animateFloatAsState(if (revealed) (genre.watchSeconds / maximum).toFloat() else 0f, tween(if (reduceMotion) 0 else 700, delayMillis = if (reduceMotion) 0 else i * 100), label = "genre-$i")
                        Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(StoryInk.copy(alpha = 0.09f))) {
                            Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(accent.copy(alpha = 1f - i * 0.22f)))
                        }
                        Spacer(Modifier.height(8.dp))
                        StoryCaption("${viewingDuration(genre.watchSeconds)} · ${strings.wrappedTimeUnit}", 13f)
                    }
                }
                Spacer(Modifier.height(16.dp))
                StoryCaption(strings.wrappedGenreOverlap, 12f)
            }
            WrappedSlide.Top -> {
                val titles = wrappedAnime(data)
                StoryLabel(strings.wrappedPersonalRank)
                Spacer(Modifier.height(6.dp))
                StoryHeadline("01", if (compact) 106f else 156f, accent)
                StoryTitle(titles.first().title, if (compact) 30.sp else 46.sp)
                Spacer(Modifier.height(12.dp))
                StoryCaption("${viewingDuration(titles.first().watchSeconds)} · ${strings.wrappedTimeUnit}")
                Spacer(Modifier.height(30.dp))
                titles.drop(1).forEachIndexed { i, title ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("0${i + 2}", color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Column(Modifier.weight(1f)) {
                            Text(title.title, color = StoryInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            Text("${viewingDuration(title.watchSeconds)} · ${strings.wrappedTimeUnit}", color = StoryMuted, fontSize = 12.sp)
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
    Row(Modifier.fillMaxWidth().height(if (compact) 188.dp else 230.dp), horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp), verticalAlignment = Alignment.Bottom) {
        months.forEachIndexed { i, seconds ->
            val fraction by animateFloatAsState(if (revealed) (seconds / maximum).toFloat() else 0f, tween(if (reduceMotion) 0 else 650, delayMillis = if (reduceMotion) 0 else i * 40), label = "month-$i")
            Column(Modifier.weight(1f).clearAndSetSemantics { contentDescription = "${strings.monthlyViewingLabel(i + 1)} ${data.year}: ${viewingDuration(seconds)} (${strings.wrappedTimeUnit})" }, horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.BottomCenter) {
                    Box(Modifier.fillMaxSize().clip(RoundedCornerShape(5.dp)).background(StoryInk.copy(alpha = 0.06f)))
                    if (seconds > 0) Box(Modifier.fillMaxWidth().fillMaxHeight(fraction).clip(RoundedCornerShape(5.dp)).background(Brush.verticalGradient(listOf(accent, accent.copy(alpha = 0.4f)))))
                }
                Spacer(Modifier.height(10.dp))
                Text(if (compact) (i + 1).toString() else strings.monthlyViewingLabel(i + 1), color = StoryMuted, fontSize = 11.sp)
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
    val card = rememberRecapCardBitmap(data, profileName)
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
            StoryTitle(strings.wrappedOutroHeadline, if (compact) 28.sp else 36.sp)
            Spacer(Modifier.height(16.dp))
            Image(
                bitmap = card,
                contentDescription = strings.wrappedCardDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier.width(previewWidth).aspectRatio(2f / 3f).clip(RoundedCornerShape(16.dp)).border(1.dp, StoryInk.copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
            )
            Spacer(Modifier.height(20.dp))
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
                    Text(strings.wrappedSaveCard, fontWeight = FontWeight.SemiBold)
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
                ) {
                    Icon(if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.shareRecap)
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
