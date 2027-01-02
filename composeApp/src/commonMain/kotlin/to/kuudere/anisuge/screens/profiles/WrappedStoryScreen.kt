package com.r3ap3redit.anisurgex.screens.profiles

import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.logo_txt
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.ArrowRight
import com.composables.icons.lucide.Download
import com.composables.icons.lucide.Info
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Pause
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.RotateCcw
import com.composables.icons.lucide.X
import com.r3ap3redit.anisurgex.data.models.ViewingInsights
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import kotlinx.datetime.minus
import com.r3ap3redit.anisurgex.platform.PlatformBackHandler
import com.r3ap3redit.anisurgex.platform.RecapCardExportResult
import com.r3ap3redit.anisurgex.platform.WrappedThemeAudio
import com.r3ap3redit.anisurgex.screens.home.LocalNavDockLayout
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.ProfileAvatar
import com.r3ap3redit.anisurgex.ui.SafeRequestFocusEffect
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

private data class WrappedPalette(
    val background: Color,
    val surround: Color,
    val ink: Color,
    val muted: Color,
    val chip: Color,
    val accent: Color,
    val onAccent: Color,
)

private val LocalWrappedPalette = staticCompositionLocalOf {
    wrappedPalette(WrappedSlide.Intro)
}

private fun wrappedPalette(slide: WrappedSlide): WrappedPalette = when (slide) {
    WrappedSlide.Intro -> WrappedPalette(Color(0xFF1DB954), Color(0xFF0B3D1E), Color(0xFF08140C), Color(0xFF16351F), Color(0x33000000), Color(0xFF08140C), Color(0xFF1DB954))
    WrappedSlide.Time -> WrappedPalette(Color(0xFFFF4D6D), Color(0xFF7A1230), Color.White, Color(0xFFFFD6DE), Color(0x33FFFFFF), Color.White, Color(0xFFFF4D6D))
    WrappedSlide.Completed -> WrappedPalette(Color(0xFFB6FF3B), Color(0xFF3D5C10), Color(0xFF102000), Color(0xFF2A4A08), Color(0x33000000), Color(0xFF102000), Color(0xFFB6FF3B))
    WrappedSlide.Titles -> WrappedPalette(Color(0xFF3D7BFF), Color(0xFF16357A), Color.White, Color(0xFFD6E4FF), Color(0x33FFFFFF), Color.White, Color(0xFF3D7BFF))
    WrappedSlide.Months -> WrappedPalette(Color(0xFFFF8A1F), Color(0xFF7A3A08), Color(0xFF1A0C00), Color(0xFF4A2808), Color(0x33000000), Color(0xFF1A0C00), Color(0xFFFF8A1F))
    WrappedSlide.Genres -> WrappedPalette(Color(0xFF8B5CFF), Color(0xFF3A1F7A), Color.White, Color(0xFFE4D9FF), Color(0x33FFFFFF), Color.White, Color(0xFF8B5CFF))
    WrappedSlide.Top -> WrappedPalette(Color(0xFFFFE14A), Color(0xFF7A6410), Color(0xFF1A1400), Color(0xFF4A3C08), Color(0x33000000), Color(0xFF1A1400), Color(0xFFFFE14A))
    WrappedSlide.Outro -> WrappedPalette(Color(0xFF121212), Color(0xFF000000), Color.White, Color(0xFFB3B3B3), Color(0x33FFFFFF), Color(0xFF1DB954), Color(0xFF08140C))
}

@Composable
internal fun WrappedStoryDialog(
    data: ViewingInsights,
    profileName: String,
    avatarUrl: String? = null,
    frameUrl: String? = null,
    outerFrameUrl: String? = null,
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
    val mizukiReduceMotion = rememberMizukiReduceMotion()
    PlatformBackHandler(enabled = true, onBack = { if (showTerms) showTerms = false else onDismiss() })
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        CompositionLocalProvider(LocalWrappedPalette provides wrappedPalette(WrappedSlide.Intro)) {
        WrappedStoryContent(
            data = data,
            profileName = profileName,
            avatarUrl = avatarUrl,
            frameUrl = frameUrl,
            outerFrameUrl = outerFrameUrl,
            onDismiss = onDismiss,
            onSaveCard = onSaveCard,
            isAuthorized = isAuthorized,
            playbackActive = lifecycle.isAtLeast(Lifecycle.State.RESUMED) && !showTerms,
            reduceMotion = motionScale == 0f || mizukiReduceMotion,
            onAbout = if (terms.isBlank()) null else ({ if (isAuthorized()) showTerms = true }),
        )
        if (showTerms && isAuthorized()) {
            Dialog(
                onDismissRequest = { showTerms = false },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.62f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { showTerms = false },
                        )
                        .safeDrawingPadding()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 440.dp)
                            .fillMaxWidth()
                            .squircleBackground(color = Color(0xFF1DB954), cornerRadius = 28.dp)
                            .squircleClip(cornerRadius = 28.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {},
                            )
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(strings.insightsTermsTitle, color = Color(0xFF08140C), fontWeight = FontWeight.Black, fontSize = 22.sp)
                        Column(
                            Modifier.verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            reportingPeriod?.let { Text(it, color = Color(0xFF16351F), fontSize = 13.sp) }
                            Text(terms, color = Color(0xFF16351F), fontSize = 13.sp, lineHeight = 19.sp)
                            Text(strings.insightsDescription, color = Color(0xFF16351F), fontSize = 13.sp, lineHeight = 19.sp)
                            Text(strings.utcReporting, color = Color(0xFF16351F), fontSize = 13.sp, lineHeight = 19.sp)
                            Text(strings.recapPrivacy, color = Color(0xFF16351F), fontSize = 13.sp, lineHeight = 19.sp)
                        }
                        com.r3ap3redit.anisurgex.ui.MizukiButton(
                            label = strings.close,
                            onClick = { showTerms = false },
                            modifier = Modifier.fillMaxWidth(),
                            height = 44.dp,
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
internal fun WrappedStoryContent(
    data: ViewingInsights,
    profileName: String,
    avatarUrl: String? = null,
    frameUrl: String? = null,
    outerFrameUrl: String? = null,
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
    val progress = remember(data, profileName) { androidx.compose.animation.core.Animatable(0f) }
    var progressIndex by remember(data, profileName) { mutableIntStateOf(-1) }
    val slide = slides[index]
    val canAdvance = index < slides.lastIndex
    val manual = paused || reduceMotion
    val palette = wrappedPalette(slide)
    val accent = palette.accent
    val dockClearance = LocalNavDockLayout.current.contentClearance
    WrappedThemeAudio(play = playbackActive && !manual && !holding && !saving && hasWrappedPlayback(data))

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
    fun jumpTo(target: Int) {
        if (!saving && allowed()) index = target.coerceIn(slides.indices)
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

    CompositionLocalProvider(LocalWrappedPalette provides palette) {
    BoxWithConstraints(
        Modifier.fillMaxSize().background(palette.surround)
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
        val desktop = maxWidth >= 1024.dp
        val storyWidth = when {
            compact -> maxWidth
            desktop -> minOf(430.dp, maxWidth - 280.dp)
            else -> minOf(460.dp, maxWidth - 48.dp)
        }
        WrappedStoryBackground(slide, reduceMotion)

        Row(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(bottom = dockClearance),
            horizontalArrangement = Arrangement.Center,
        ) {
            if (desktop) {
                WrappedStoryRail(
                    year = data.year,
                    slides = slides,
                    index = index,
                    onJump = ::jumpTo,
                    modifier = Modifier.width(220.dp).fillMaxHeight().padding(start = 28.dp, end = 12.dp, top = 20.dp, bottom = 16.dp),
                )
            }
            Column(
                modifier = Modifier
                    .width(storyWidth)
                    .fillMaxHeight()
                    .then(
                        if (compact) Modifier.background(palette.background)
                        else Modifier
                            .padding(vertical = 18.dp)
                            .squircleBackground(color = palette.background, cornerRadius = 28.dp)
                            .squircleClip(cornerRadius = 28.dp),
                    ),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
                        .semantics { contentDescription = strings.wrappedStep(index + 1, slides.size) },
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    slides.forEachIndexed { i, _ ->
                        Box(
                            Modifier.weight(1f).height(3.dp)
                                .squircleClip(cornerRadius = 3.dp)
                                .background(palette.ink.copy(alpha = 0.22f)),
                        ) {
                            val fraction = when {
                                i < index -> 1f
                                i == index && slide == WrappedSlide.Outro -> 1f
                                i == index -> progress.value
                                else -> 0f
                            }
                            Box(
                                Modifier.fillMaxWidth(fraction).fillMaxHeight()
                                    .squircleClip(cornerRadius = 3.dp)
                                    .background(palette.ink),
                            )
                        }
                    }
                }

                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painterResource(Res.drawable.logo_txt),
                        contentDescription = "Mizuki",
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(palette.ink),
                        modifier = Modifier.height(18.dp).widthIn(max = 100.dp),
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        data.year.toString(),
                        color = palette.ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp,
                    )
                    Spacer(Modifier.width(8.dp))
                    if (onAbout != null) StoryIconButton(strings.insightsTermsTitle, Lucide.Info, onAbout, enabled = !saving, tag = "story-about", reduceMotion = reduceMotion)
                    if (slide.durationMillis != null && hasWrappedPlayback(data) && !reduceMotion) {
                        StoryIconButton(
                            if (manual) strings.wrappedResume else strings.wrappedPause,
                            if (manual) Lucide.Play else Lucide.Pause,
                            { togglePause() }, enabled = !saving, tag = "story-pause", reduceMotion = reduceMotion,
                        )
                    }
                    StoryIconButton(strings.close, Lucide.X, { close() }, tag = "story-close", reduceMotion = reduceMotion)
                }

                AnimatedContent(
                    targetState = index,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    transitionSpec = {
                        if (reduceMotion) {
                            fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                        } else {
                            val forward = targetState >= initialState
                            (
                                fadeIn(tween(MizukiOpenUiMotion.FadeEnterMs, easing = MizukiOpenUiMotion.DecelEasing)) +
                                    slideInVertically(tween(MizukiOpenUiMotion.CardRiseMs, easing = MizukiOpenUiMotion.DecelEasing)) { if (forward) it / 8 else -it / 8 } +
                                    scaleIn(tween(MizukiOpenUiMotion.CardRiseMs, easing = MizukiOpenUiMotion.OvershootEasing), initialScale = 0.96f)
                                ) togetherWith (
                                fadeOut(tween(MizukiOpenUiMotion.FadeExitMs, easing = MizukiOpenUiMotion.ExitEasing)) +
                                    slideOutVertically(tween(MizukiOpenUiMotion.FadeExitMs, easing = MizukiOpenUiMotion.ExitEasing)) { if (forward) -it / 12 else it / 12 }
                                )
                        }
                    },
                    label = "wrapped-slide",
                ) { page ->
                    Box(
                        Modifier.fillMaxSize().testTag("story-tap")
                            .pointerInput(page) {
                                // The outro owns its scrolling and action buttons.
                                if (slides[page] == WrappedSlide.Outro) return@pointerInput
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
                            StoryOutro(data, profileName, avatarUrl, frameUrl, outerFrameUrl, onSaveCard, ::allowed, saving, { saving = it }, ::restart)
                        } else {
                            StorySlideBody(slides[page], data, profileName, avatarUrl, frameUrl, outerFrameUrl, compact, reduceMotion, accent)
                        }
                    }
                }

                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StoryIconButton(strings.wrappedPrevious, Lucide.ArrowLeft, { move(-1) }, enabled = index > 0 && !saving, tag = "story-previous", reduceMotion = reduceMotion)
                    Text(
                        if (slide == WrappedSlide.Outro) strings.wrappedMeasured else strings.wrappedTapHint,
                        Modifier.weight(1f).padding(horizontal = 8.dp),
                        color = palette.muted, fontSize = 11.sp, textAlign = TextAlign.Center,
                    )
                    StoryIconButton(strings.wrappedNext, Lucide.ArrowRight, { move(1) }, enabled = canAdvance && !saving, tag = "story-next", reduceMotion = reduceMotion)
                }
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
    val dockClearance = LocalNavDockLayout.current.contentClearance
    PlatformBackHandler(enabled = true, onBack = onDismiss)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val palette = wrappedPalette(WrappedSlide.Intro)
        CompositionLocalProvider(LocalWrappedPalette provides palette) {
        BoxWithConstraints(Modifier.fillMaxSize().background(palette.background).testTag("wrapped-availability")) {
            val compact = maxWidth < 600.dp
            WrappedStoryBackground(WrappedSlide.Intro, reduceMotion = false)
            Column(
                Modifier.fillMaxSize().safeDrawingPadding().padding(bottom = dockClearance),
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(painterResource(Res.drawable.logo_txt), contentDescription = "Mizuki", contentScale = ContentScale.Fit, colorFilter = ColorFilter.tint(palette.ink), modifier = Modifier.height(20.dp))
                    Spacer(Modifier.weight(1f))
                    StoryIconButton(strings.close, Lucide.X, onDismiss)
                }
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 28.dp)
                        .testTag(if (loading) "wrapped-loading" else if (error != null) "wrapped-error" else "wrapped-empty"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    StoryEyebrow(strings.wrappedTitle)
                    Spacer(Modifier.height(16.dp))
                    StoryTitle(
                        if (loading) strings.wrappedPreparing else if (error != null) strings.wrappedUnavailableHeadline else strings.wrappedEmptyHeadline,
                        if (compact) 32.sp else 42.sp,
                    )
                    Spacer(Modifier.height(18.dp))
                    if (loading) {
                        CircularProgressIndicator(color = palette.ink, strokeWidth = 2.5.dp, modifier = Modifier.size(30.dp))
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
                            Text(it, Modifier.widthIn(max = 600.dp).testTag("wrapped-upload-status"), color = palette.muted, fontSize = 13.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
                        }
                        Spacer(Modifier.height(24.dp))
                        com.r3ap3redit.anisurgex.ui.MizukiButton(
                            label = strings.retry,
                            onClick = onRetry,
                            modifier = Modifier.testTag("wrapped-retry"),
                            height = 44.dp,
                        )
                    }
                }
                Text(strings.wrappedMeasured, Modifier.fillMaxWidth().padding(24.dp), color = palette.muted, fontSize = 12.sp, textAlign = TextAlign.Center)
            }
        }
        }
    }
}

@Composable
private fun WrappedStoryRail(
    year: Int,
    slides: List<WrappedSlide>,
    index: Int,
    onJump: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("WRAPPED", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Text(year.toString(), color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Black, letterSpacing = (-1.4).sp)
        Spacer(Modifier.height(8.dp))
        slides.forEachIndexed { i, slide ->
            val selected = i == index
            val interaction = remember(slide) { MutableInteractionSource() }
            Row(
                Modifier.fillMaxWidth().heightIn(min = 44.dp)
                    .mizukiPressFeedback(interaction, pressedScale = 0.98f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                    .squircleBackground(
                        color = if (selected) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.08f),
                        cornerRadius = 16.dp,
                    )
                    .squircleClip(cornerRadius = 16.dp)
                    .clickable(interactionSource = interaction, indication = null) { onJump(i) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    (i + 1).toString().padStart(2, '0'),
                    color = if (selected) Color.White else Color.White.copy(alpha = 0.62f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    slide.name,
                    color = if (selected) Color.White else Color.White.copy(alpha = 0.72f),
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun StoryEyebrow(label: String) {
    val palette = LocalWrappedPalette.current
    Text(
        text = label.uppercase(),
        modifier = Modifier.padding(bottom = 12.dp),
        color = palette.ink,
        fontSize = 12.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 2.4.sp,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun WrappedStoryBackground(slide: WrappedSlide, reduceMotion: Boolean = false) {
    val target = wrappedPalette(slide)
    val paletteSpec = tween<Color>(if (reduceMotion) 0 else 420, easing = EaseInOutCubic)
    val background by animateColorAsState(target.background, paletteSpec, label = "slide-bg")
    val surround by animateColorAsState(target.surround, paletteSpec, label = "slide-surround")
    val infiniteTransition = rememberInfiniteTransition(label = "wrapped-ambient")
    val drift by if (reduceMotion) remember { mutableStateOf(0f) } else infiniteTransition.animateFloat(
        initialValue = -0.04f,
        targetValue = 0.04f,
        animationSpec = infiniteRepeatable(tween(7000, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "ambient-drift",
    )

    Canvas(Modifier.fillMaxSize()) {
        drawRect(surround)
        drawRect(
            Brush.radialGradient(
                listOf(background.copy(alpha = 0.55f), Color.Transparent),
                Offset(size.width * (0.5f + drift), size.height * 0.42f),
                size.maxDimension * 0.72f,
            ),
        )
    }
}

@Composable
private fun StorySlideBody(
    slide: WrappedSlide,
    data: ViewingInsights,
    profileName: String,
    avatarUrl: String?,
    frameUrl: String?,
    outerFrameUrl: String?,
    compact: Boolean,
    reduceMotion: Boolean,
    accent: Color,
) {
    val strings = LocalAppStrings.current.viewing
    val palette = LocalWrappedPalette.current
    var revealed by remember(slide) { mutableStateOf(reduceMotion) }
    LaunchedEffect(slide) { revealed = true }

    val contentAlpha by animateFloatAsState(if (revealed) 1f else 0f, tween(if (reduceMotion) 0 else MizukiOpenUiMotion.FadeEnterMs, easing = MizukiOpenUiMotion.DecelEasing), label = "body-a")
    val contentY by animateFloatAsState(if (revealed) 0f else 16f, spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow), label = "body-y")
    val heroPop by animateFloatAsState(
        if (revealed || reduceMotion) 1f else 0.88f,
        if (reduceMotion) tween(0) else spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "hero-pop",
    )

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = if (compact) 22.dp else 32.dp, vertical = 22.dp)
            .graphicsLayer { alpha = contentAlpha; translationY = contentY }
            .testTag("story-slide-${slide.name}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        when (slide) {
            WrappedSlide.Intro -> {
                StoryEyebrow("${data.year} WRAPPED")
                Spacer(Modifier.height(10.dp))
                Box(contentAlignment = Alignment.Center) {
                    val ring by if (reduceMotion) remember { mutableStateOf(0f) } else rememberInfiniteTransition(label = "pfp-ring").animateFloat(
                        0f, 360f, infiniteRepeatable(tween(14000, easing = LinearEasing)), label = "pfp-spin",
                    )
                    Canvas(Modifier.size(176.dp).graphicsLayer { rotationZ = ring }) {
                        drawArc(
                            brush = Brush.sweepGradient(listOf(accent, palette.ink, accent.copy(alpha = 0.18f), accent)),
                            startAngle = 0f,
                            sweepAngle = 280f,
                            useCenter = false,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                    ProfileAvatar(
                        url = avatarUrl,
                        avatarSize = 104.dp,
                        frameUrl = frameUrl,
                        outerFrameUrl = outerFrameUrl,
                        contentDescription = profileName.ifBlank { "Profile photo" },
                        playVideo = true,
                        animateFrames = !reduceMotion,
                    )
                }
                Spacer(Modifier.height(18.dp))
                StoryTitle(strings.wrappedYourYear(profileName), if (compact) 36.sp else 46.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    profileName.ifBlank { "Mizuki" },
                    color = LocalWrappedPalette.current.ink,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(16.dp))
                data.coverageStartedAt?.let {
                    Box(
                        Modifier
                            .squircleBackground(color = LocalWrappedPalette.current.chip, cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp)
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                    ) {
                        Text(strings.coverageSince(it.take(10)), color = LocalWrappedPalette.current.muted, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(14.dp))
                }
                StoryCaption(strings.wrappedSubtitle, 14f)
                if (!hasWrappedPlayback(data)) {
                    Spacer(Modifier.height(18.dp))
                    StoryCaption(strings.noViewingInsights)
                }
            }

            WrappedSlide.Time -> {
                val formattedTime = viewingDuration(data.watchSeconds)
                val daysDouble = data.watchSeconds / 86400.0
                val daysFormatted = if (daysDouble >= 1.0) ((daysDouble * 10).toInt() / 10f).toString() else null

                StoryEyebrow("TOTAL TIME")
                StoryTitle(strings.wrappedTimeHeadline, if (compact) 24.sp else 30.sp)
                Spacer(Modifier.height(14.dp))
                Box(contentAlignment = Alignment.Center, modifier = Modifier.graphicsLayer { scaleX = heroPop; scaleY = heroPop }) {
                    val sweep by animateFloatAsState(
                        if (revealed) ((data.watchSeconds / 3600.0) % 12.0 / 12.0).toFloat().coerceIn(0.08f, 1f) else 0f,
                        tween(if (reduceMotion) 0 else 1100, easing = EaseOutCubic),
                        label = "time-ring",
                    )
                    Canvas(Modifier.size(if (compact) 228.dp else 268.dp)) {
                        drawArc(
                            color = palette.chip,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round),
                        )
                        drawArc(
                            brush = Brush.sweepGradient(listOf(accent, palette.ink)),
                            startAngle = -90f,
                            sweepAngle = 360f * sweep,
                            useCenter = false,
                            style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                    Text(
                        formattedTime,
                        color = LocalWrappedPalette.current.ink,
                        fontSize = (if (compact) 62f else 76f).sp,
                        lineHeight = (if (compact) 62f else 76f).sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-2).sp,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(strings.wrappedTimeUnit.uppercase(), color = LocalWrappedPalette.current.muted, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.5.sp)
                Spacer(Modifier.height(16.dp))
                Text(strings.wrappedTimeSubline, color = LocalWrappedPalette.current.muted, fontSize = 14.sp, textAlign = TextAlign.Center)
                if (daysFormatted != null) {
                    Spacer(Modifier.height(14.dp))
                    Box(
                        Modifier
                            .squircleBackground(color = LocalWrappedPalette.current.chip, cornerRadius = 16.dp)
                            .squircleClip(cornerRadius = 16.dp)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text("Roughly $daysFormatted full days of anime", color = LocalWrappedPalette.current.ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
                Spacer(Modifier.height(16.dp))
                val today = com.r3ap3redit.anisurgex.data.services.utcToday()
                val lastDays = (6 downTo 0).map { offset ->
                    val date = today.minus(offset, kotlinx.datetime.DateTimeUnit.DAY).toString()
                    com.r3ap3redit.anisurgex.data.models.ViewingInsightDay(
                        date,
                        data.days.firstOrNull { it.date == date }?.watchSeconds ?: 0.0,
                    )
                }
                com.r3ap3redit.anisurgex.ui.WatchTimeSummary(
                    totalSeconds = data.watchSeconds,
                    todaySeconds = data.days.firstOrNull { it.date == today.toString() }?.watchSeconds ?: 0.0,
                    lastDays = lastDays,
                    compact = compact,
                    totalLabel = strings.totalWatchTime,
                    todayLabel = strings.todayWatchHours,
                    dailyLabel = strings.dailyWatchHours,
                    hoursSuffix = strings.watchHoursSuffix,
                    ink = LocalWrappedPalette.current.ink,
                    muted = LocalWrappedPalette.current.muted,
                    card = LocalWrappedPalette.current.chip,
                    bar = accent,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = if (compact) 8.dp else 24.dp),
                )
                Spacer(Modifier.height(16.dp))
                StoryCaption(strings.wrappedMeasured, 12f)
                if (data.watchSeconds < 60) {
                    Spacer(Modifier.height(4.dp))
                    StoryCaption(strings.wrappedRecordedSeconds(data.watchSeconds.toInt()), 12f)
                }
            }

            WrappedSlide.Completed -> {
                val animatedCount by animateIntAsState(
                    if (revealed) data.completedSeries else 0,
                    tween(if (reduceMotion) 0 else 800, easing = EaseOutCubic),
                    label = "completed",
                )
                StoryEyebrow("COMPLETED SERIES")
                StoryTitle(strings.wrappedCompletedHeadline, if (compact) 24.sp else 30.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    animatedCount.toString(),
                    color = LocalWrappedPalette.current.ink,
                    fontSize = (if (compact) 128f else 156f).sp,
                    lineHeight = (if (compact) 120f else 148f).sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-6).sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer { scaleX = heroPop; scaleY = heroPop },
                )
                Spacer(Modifier.height(8.dp))
                Text(strings.wrappedCompletedSubline(data.completedSeries), color = LocalWrappedPalette.current.muted, fontSize = 14.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(22.dp))
                StoryCaption(strings.insightsCompletionNote, 12f)
            }

            WrappedSlide.Titles -> {
                val animatedAnime by animateIntAsState(if (revealed) data.anime else 0, tween(if (reduceMotion) 0 else 800, easing = EaseOutCubic), label = "anime-count")
                val animatedEps by animateIntAsState(if (revealed) data.episodes else 0, tween(if (reduceMotion) 0 else 800, easing = EaseOutCubic), label = "eps-count")
                StoryEyebrow("EXPLORATION")
                StoryTitle(strings.wrappedTitlesHeadline, if (compact) 24.sp else 30.sp)
                Spacer(Modifier.height(22.dp))
                Row(Modifier.fillMaxWidth().widthIn(max = 440.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StoryMetricTile(animatedAnime.toString(), "ANIME TITLES", Modifier.weight(1f), LocalWrappedPalette.current.ink)
                    StoryMetricTile(animatedEps.toString(), "EPISODES", Modifier.weight(1f), LocalWrappedPalette.current.ink)
                }
                Spacer(Modifier.height(18.dp))
                Text(strings.wrappedTitlesSubline, color = LocalWrappedPalette.current.muted, fontSize = 14.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(14.dp))
                StoryCaption(strings.wrappedDistinctTitlesNote, 12f)
            }

            WrappedSlide.Months -> {
                val months = wrappedMonths(data)
                val peakIdx = months.indexOf(months.maxOrNull())
                val peakMonth = if (peakIdx >= 0 && months[peakIdx] > 0) strings.monthlyViewingLabel(peakIdx + 1) else null
                val peakHours = if (peakIdx >= 0 && months[peakIdx] > 0) viewingDuration(months[peakIdx]) else null
                StoryEyebrow("MONTHLY RHYTHM")
                StoryTitle(if (peakMonth != null) strings.wrappedMonthsHeadline(peakMonth) else strings.wrappedMonthsFallback, if (compact) 24.sp else 30.sp)
                Spacer(Modifier.height(20.dp))
                Box(Modifier.fillMaxWidth().widthIn(max = 460.dp)) {
                    StoryMonthBars(data, compact, revealed, reduceMotion, accent)
                }
                Spacer(Modifier.height(18.dp))
                if (peakMonth != null && peakHours != null) {
                    Box(
                        Modifier
                            .squircleBackground(color = LocalWrappedPalette.current.chip, cornerRadius = 16.dp)
                            .squircleClip(cornerRadius = 16.dp)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text("Peak: $peakMonth · $peakHours", color = LocalWrappedPalette.current.ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            WrappedSlide.Genres -> {
                val genres = wrappedGenres(data)
                val topGenre = genres.firstOrNull()
                StoryEyebrow("TOP GENRES")
                StoryTitle(topGenre?.let { strings.wrappedGenresHeadline(it.name) } ?: strings.wrappedGenresFallback, if (compact) 24.sp else 30.sp)
                Spacer(Modifier.height(20.dp))
                if (topGenre != null) {
                    Column(
                        Modifier.fillMaxWidth().widthIn(max = 440.dp)
                            .mizukiCardEntrance(0, reduceMotion = reduceMotion)
                            .squircleBackground(color = LocalWrappedPalette.current.chip, cornerRadius = 24.dp)
                            .squircleClip(cornerRadius = 24.dp)
                            .padding(20.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("01", color = LocalWrappedPalette.current.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(10.dp))
                            Text(topGenre.name, color = LocalWrappedPalette.current.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(viewingDuration(topGenre.watchSeconds), color = LocalWrappedPalette.current.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(12.dp))
                        GenreMeter(1f, revealed, reduceMotion, 0, accent)
                        if (genres.size > 1) {
                            Spacer(Modifier.height(16.dp))
                            genres.drop(1).forEachIndexed { i, genre ->
                                Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("0${i + 2}", color = LocalWrappedPalette.current.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                        Spacer(Modifier.width(10.dp))
                                        Text(genre.name, color = LocalWrappedPalette.current.ink, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                        Text(viewingDuration(genre.watchSeconds), color = LocalWrappedPalette.current.muted, fontSize = 12.sp)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    GenreMeter((genre.watchSeconds / topGenre.watchSeconds).toFloat().coerceIn(0f, 1f), revealed, reduceMotion, i + 1, accent)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                StoryCaption(strings.wrappedGenreOverlap, 12f)
            }

            WrappedSlide.Top -> {
                val titles = wrappedAnime(data)
                val topAnime = titles.firstOrNull()
                StoryEyebrow("TOP ANIME")
                StoryTitle(strings.wrappedTopHeadline, if (compact) 24.sp else 30.sp)
                Spacer(Modifier.height(6.dp))
                Text(strings.wrappedTopSubline, color = LocalWrappedPalette.current.muted, fontSize = 14.sp)
                Spacer(Modifier.height(20.dp))
                if (topAnime != null) {
                    Column(
                        Modifier.fillMaxWidth().widthIn(max = 440.dp)
                            .mizukiCardEntrance(0, reduceMotion = reduceMotion)
                            .squircleBackground(color = LocalWrappedPalette.current.chip, cornerRadius = 24.dp)
                            .squircleClip(cornerRadius = 24.dp)
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("01", color = LocalWrappedPalette.current.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            topAnime.title,
                            color = LocalWrappedPalette.current.ink,
                            fontSize = if (compact) 20.sp else 24.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = if (compact) 26.sp else 30.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("${viewingDuration(topAnime.watchSeconds)} watched", color = LocalWrappedPalette.current.muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (titles.size > 1) {
                        Spacer(Modifier.height(12.dp))
                        titles.drop(1).forEachIndexed { i, title ->
                            Row(
                                Modifier.fillMaxWidth().widthIn(max = 440.dp).padding(vertical = 4.dp)
                                    .mizukiCardEntrance(i + 1, reduceMotion = reduceMotion)
                                    .squircleBackground(color = LocalWrappedPalette.current.chip.copy(alpha = 0.86f), cornerRadius = 18.dp)
                                    .squircleClip(cornerRadius = 18.dp)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text("0${i + 2}", color = LocalWrappedPalette.current.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text(title.title, color = LocalWrappedPalette.current.ink, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(viewingDuration(title.watchSeconds), color = LocalWrappedPalette.current.muted, fontSize = 12.sp)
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
private fun StoryMetricTile(value: String, label: String, modifier: Modifier, accent: Color) {
    Column(
        modifier
            .squircleBackground(color = LocalWrappedPalette.current.chip, cornerRadius = 22.dp)
            .squircleClip(cornerRadius = 22.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(value, color = accent, fontSize = 48.sp, fontWeight = FontWeight.Black, letterSpacing = (-1.6).sp)
        Text(label, color = LocalWrappedPalette.current.muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
    }
}

@Composable
private fun GenreMeter(fraction: Float, revealed: Boolean, reduceMotion: Boolean, order: Int, accent: Color) {
    val fill by animateFloatAsState(
        if (revealed) fraction.coerceIn(0f, 1f) else 0f,
        tween(if (reduceMotion) 0 else 640, delayMillis = if (reduceMotion) 0 else 80 + order * 90, easing = EaseOutCubic),
        label = "genre-$order",
    )
    Box(
        Modifier.fillMaxWidth().height(8.dp).squircleClip(cornerRadius = 6.dp).background(LocalWrappedPalette.current.chip),
    ) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(fill).background(LocalWrappedPalette.current.ink))
    }
}

@Composable
private fun StoryMonthBars(data: ViewingInsights, compact: Boolean, revealed: Boolean, reduceMotion: Boolean, accent: Color) {
    val strings = LocalAppStrings.current.viewing
    val months = wrappedMonths(data)
    val maximum = months.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
    val peakIndex = months.indexOf(months.maxOrNull())

    Row(
        Modifier.fillMaxWidth().height(if (compact) 180.dp else 210.dp),
        horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        months.forEachIndexed { i, seconds ->
            val fraction by animateFloatAsState(
                if (revealed) (seconds / maximum).toFloat() else 0f,
                if (reduceMotion) tween(0) else spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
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
                        Modifier.fillMaxWidth(0.62f).fillMaxHeight()
                            .squircleClip(cornerRadius = 8.dp)
                            .background(LocalWrappedPalette.current.chip),
                    )
                    if (seconds > 0) {
                        Box(
                            Modifier.fillMaxWidth(0.62f)
                                .fillMaxHeight(fraction.coerceAtLeast(0.05f))
                                .squircleClip(cornerRadius = 8.dp)
                                .background(
                                    if (isPeak) Brush.verticalGradient(listOf(LocalWrappedPalette.current.ink, accent))
                                    else Brush.verticalGradient(listOf(LocalWrappedPalette.current.ink.copy(alpha = 0.55f), LocalWrappedPalette.current.ink.copy(alpha = 0.22f))),
                                ),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    if (compact) (i + 1).toString() else strings.monthlyViewingLabel(i + 1).take(3),
                    color = if (isPeak) LocalWrappedPalette.current.ink else LocalWrappedPalette.current.muted,
                    fontSize = 11.sp,
                    fontWeight = if (isPeak) FontWeight.Bold else FontWeight.Normal,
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
    avatarUrl: String?,
    frameUrl: String?,
    outerFrameUrl: String?,
    onSaveCard: suspend (ImageBitmap) -> RecapCardExportResult,
    isAuthorized: () -> Boolean,
    saving: Boolean,
    onSaving: (Boolean) -> Unit,
    onReplay: () -> Unit,
) {
    val strings = LocalAppStrings.current.viewing
    val reduceMotion = rememberMizukiReduceMotion()
    val scope = rememberCoroutineScope()
    var selectedTheme by remember { mutableStateOf(RecapCardTheme.Sunset) }
    var avatarStill by remember(avatarUrl) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(avatarUrl) {
        val url = avatarUrl?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        avatarStill = com.r3ap3redit.anisurgex.platform.loadWrappedAvatarStill(url)
    }
    val previewCard = rememberRecapCardBitmap(data, profileName, theme = selectedTheme)
    val card = rememberRecapCardBitmap(data, profileName, theme = selectedTheme, avatar = avatarStill)
    val latestSave by rememberUpdatedState(onSaveCard)
    val latestGuard by rememberUpdatedState(isAuthorized)
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf(false) }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = maxWidth < 600.dp
        val previewWidth = minOf(if (compact) maxWidth - 48.dp else 340.dp, ((maxHeight - 320.dp).coerceAtLeast(180.dp)) * (2f / 3f))

        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 18.dp).testTag("story-slide-Outro"),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StoryEyebrow("RECAP")
            StoryTitle(strings.wrappedOutroHeadline, if (compact) 26.sp else 34.sp)
            Spacer(Modifier.height(14.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RecapCardTheme.entries.forEach { theme ->
                    val selected = theme == selectedTheme
                    val interaction = remember { MutableInteractionSource() }
                    val hovered by interaction.collectIsHoveredAsState()
                    val chipBg by animateColorAsState(
                        targetValue = when {
                            selected -> LocalWrappedPalette.current.accent.copy(alpha = 0.18f)
                            hovered -> LocalWrappedPalette.current.chip
                            else -> LocalWrappedPalette.current.chip
                        },
                        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                        label = "recapThemeBg",
                    )
                    Row(
                        Modifier
                            .heightIn(min = 44.dp)
                            .mizukiPressFeedback(interaction, pressedScale = 0.96f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                            .squircleBackground(color = chipBg, cornerRadius = 16.dp)
                            .squircleClip(cornerRadius = 16.dp)
                            .hoverable(interaction)
                            .clickable(interactionSource = interaction, indication = null) { selectedTheme = theme }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(theme.primaryAura))
                        Text(theme.displayName, color = if (selected) LocalWrappedPalette.current.ink else LocalWrappedPalette.current.muted, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Box(
                Modifier.width(previewWidth).aspectRatio(2f / 3f)
                    .mizukiCardEntrance(0)
                    .squircleClip(cornerRadius = 22.dp),
            ) {
                Image(bitmap = previewCard, contentDescription = strings.wrappedCardDescription, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                if (!avatarUrl.isNullOrBlank()) {
                    val face = previewWidth * (184f / 1080f)
                    val hasFrame = !frameUrl.isNullOrBlank() || !outerFrameUrl.isNullOrBlank()
                    val box = if (hasFrame) face * 1.55f else face
                    val centerX = previewWidth * (900f / 1080f)
                    val centerY = previewWidth * (1620f / 1080f) * (292f / 1620f)
                    ProfileAvatar(
                        url = avatarUrl,
                        avatarSize = face,
                        frameUrl = frameUrl,
                        outerFrameUrl = outerFrameUrl,
                        contentDescription = profileName.ifBlank { "Profile photo" },
                        playVideo = true,
                        animateFrames = true,
                        modifier = Modifier.align(Alignment.TopStart).offset(x = centerX - box / 2, y = centerY - box / 2),
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            val saveInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .testTag("story-save")
                    .mizukiPressFeedback(saveInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                    .squircleBackground(color = if (!saving) LocalWrappedPalette.current.accent else LocalWrappedPalette.current.chip, cornerRadius = 22.dp)
                    .squircleClip(cornerRadius = 22.dp)
                    .hoverable(saveInteraction)
                    .clickable(
                        enabled = !saving,
                        interactionSource = saveInteraction,
                        indication = null,
                        onClick = {
                            if (saving || !latestGuard()) return@clickable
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
                    )
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (saving) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = LocalWrappedPalette.current.onAccent)
                    else Icon(Lucide.Download, contentDescription = null, tint = LocalWrappedPalette.current.onAccent, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(strings.wrappedSaveCard, color = LocalWrappedPalette.current.onAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(10.dp))
            message?.let { Text(it, color = if (error) AppColors.error else Color(0xFF9DE5C2), fontSize = 13.sp, textAlign = TextAlign.Center) }
            StoryCaption(strings.wrappedPreviewHint, 12f)
            Spacer(Modifier.height(8.dp))
            val replayInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .mizukiPressFeedback(replayInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                    .squircleBackground(color = LocalWrappedPalette.current.chip, cornerRadius = 22.dp)
                    .squircleClip(cornerRadius = 22.dp)
                    .hoverable(replayInteraction)
                    .clickable(enabled = !saving, interactionSource = replayInteraction, indication = null, onClick = onReplay)
                    .testTag("story-replay")
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Lucide.RotateCcw, contentDescription = null, tint = LocalWrappedPalette.current.ink, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.wrappedReplay, color = LocalWrappedPalette.current.ink, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun StoryIconButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    enabled: Boolean = true,
    tag: String = "",
    reduceMotion: Boolean = rememberMizukiReduceMotion(),
) {
    val palette = LocalWrappedPalette.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> palette.chip.copy(alpha = 0.40f)
            hovered -> palette.chip
            else -> palette.chip
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "storyIconBg",
    )
    IconButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        modifier = Modifier.size(44.dp).testTag(tag)
            .mizukiPressFeedback(interaction, pressedScale = 0.92f, hoveredScale = 1.05f, reduceMotion = reduceMotion)
            .squircleBackground(color = bg, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp),
    ) {
        Icon(icon, contentDescription = label, tint = palette.ink.copy(alpha = if (enabled) 1f else 0.25f), modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun StoryTitle(text: String, size: androidx.compose.ui.unit.TextUnit) {
    Text(
        text,
        Modifier.widthIn(max = 600.dp).semantics { heading() },
        color = LocalWrappedPalette.current.ink,
        fontSize = size,
        lineHeight = size * 1.08f,
        fontWeight = FontWeight.Black,
        letterSpacing = (-1.1).sp,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun StoryCaption(text: String, fontSize: Float = 15f) {
    Text(
        text,
        Modifier.widthIn(max = 560.dp),
        color = LocalWrappedPalette.current.muted,
        fontSize = fontSize.sp,
        lineHeight = (fontSize * 1.45f).sp,
        textAlign = TextAlign.Center,
    )
}
