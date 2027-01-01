package com.r3ap3redit.anisurgex.screens.profiles

import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.logo_txt
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.r3ap3redit.anisurgex.platform.WrappedThemeAudio
import com.r3ap3redit.anisurgex.ui.ProfileAvatar
import com.r3ap3redit.anisurgex.platform.RecapCardExportResult
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.SafeRequestFocusEffect
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.ArrowRight
import com.composables.icons.lucide.Download
import com.composables.icons.lucide.Info
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Pause
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.RotateCcw
import com.composables.icons.lucide.X
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

private val StoryInk = Color.White
private val StoryMuted = Color(0xFFA0A0B2)
private val StoryBackground = Color(0xFF07070A)
private val StorySurface = Color(0xFF131219)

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
                        .background(Color.Black.copy(alpha = 0.72f))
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
                            .widthIn(max = 420.dp)
                            .fillMaxWidth()
                            .squircleBackground(color = AppColors.surface, cornerRadius = 24.dp)
                            .squircleClip(cornerRadius = 24.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {},
                            )
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(strings.insightsTermsTitle, color = AppColors.text, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Column(
                            Modifier.verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            reportingPeriod?.let { Text(it, color = AppColors.textMuted, fontSize = 13.sp) }
                            Text(terms, color = AppColors.textMuted, fontSize = 13.sp, lineHeight = 19.sp)
                            Text(strings.insightsDescription, color = AppColors.textMuted, fontSize = 13.sp, lineHeight = 19.sp)
                            Text(strings.utcReporting, color = AppColors.textMuted, fontSize = 13.sp, lineHeight = 19.sp)
                            Text(strings.recapPrivacy, color = AppColors.textMuted, fontSize = 13.sp, lineHeight = 19.sp)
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
    val progress = remember(data, profileName) { Animatable(0f) }
    var progressIndex by remember(data, profileName) { mutableIntStateOf(-1) }
    val slide = slides[index]
    val canAdvance = index < slides.lastIndex
    val manual = paused || reduceMotion
    val accent = AppColors.accent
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
        val storyContainerWidth = if (compact) maxWidth else minOf(480.dp, maxWidth - 32.dp)
        WrappedStoryBackground(slide, accent, reduceMotion)

        Column(
            modifier = Modifier
                .width(storyContainerWidth)
                .fillMaxHeight()
                .safeDrawingPadding()
                .align(Alignment.Center),
        ) {
            // Header Bar
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painterResource(Res.drawable.logo_txt),
                    contentDescription = "Mizuki",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(20.dp).widthIn(max = 110.dp),
                )
                Spacer(Modifier.weight(1f))
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.08f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                ) {
                    Text(
                        data.year.toString(),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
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

            // Progress Indicators
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                    .semantics { contentDescription = strings.wrappedStep(index + 1, slides.size) },
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                slides.forEachIndexed { i, _ ->
                    Box(Modifier.weight(1f).height(3.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f))) {
                        val fraction = when {
                            i < index -> 1f
                            i == index && slide == WrappedSlide.Outro -> 1f
                            i == index -> progress.value
                            else -> 0f
                        }
                        Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(Color.White))
                    }
                }
            }

            // Slide Content
            AnimatedContent(
                targetState = index,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                transitionSpec = {
                    if (reduceMotion) {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    } else {
                        val forward = targetState >= initialState
                        val travel: (Int) -> Int = { full -> (full * 0.22f).toInt() * if (forward) 1 else -1 }
                        val leave: (Int) -> Int = { full -> (full * 0.16f).toInt() * if (forward) -1 else 1 }
                        (fadeIn(tween(280, easing = EaseOutCubic)) +
                            slideInHorizontally(tween(460, easing = EaseOutCubic), travel) +
                            scaleIn(tween(460, easing = EaseOutCubic), initialScale = 0.94f)) togetherWith
                            (fadeOut(tween(200)) + slideOutHorizontally(tween(320), leave))
                    }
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
                        StoryOutro(data, profileName, avatarUrl, frameUrl, outerFrameUrl, onSaveCard, ::allowed, saving, { saving = it }, ::restart)
                    } else {
                        StorySlideBody(slides[page], data, profileName, avatarUrl, frameUrl, outerFrameUrl, compact, reduceMotion, accent)
                    }
                }
            }

            // Footer Navigation
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StoryIconButton(strings.wrappedPrevious, Lucide.ArrowLeft, { move(-1) }, enabled = index > 0 && !saving, tag = "story-previous", reduceMotion = reduceMotion)
                Text(
                    if (slide == WrappedSlide.Outro) strings.wrappedMeasured else strings.wrappedTapHint,
                    Modifier.weight(1f).padding(horizontal = 8.dp),
                    color = StoryMuted, fontSize = 11.sp, textAlign = TextAlign.Center,
                )
                StoryIconButton(strings.wrappedNext, Lucide.ArrowRight, { move(1) }, enabled = canAdvance && !saving, tag = "story-next", reduceMotion = reduceMotion)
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
                    Image(painterResource(Res.drawable.logo_txt), contentDescription = "Mizuki", contentScale = ContentScale.Fit, modifier = Modifier.height(20.dp))
                    Spacer(Modifier.weight(1f))
                    StoryIconButton(strings.close, Lucide.X, onDismiss)
                }
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 32.dp)
                        .testTag(if (loading) "wrapped-loading" else if (error != null) "wrapped-error" else "wrapped-empty"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    StoryLabel(strings.wrappedTitle)
                    Spacer(Modifier.height(20.dp))
                    StoryTitle(
                        if (loading) strings.wrappedPreparing else if (error != null) strings.wrappedUnavailableHeadline else strings.wrappedEmptyHeadline,
                        if (compact) 28.sp else 38.sp,
                    )
                    Spacer(Modifier.height(20.dp))
                    if (loading) {
                        CircularProgressIndicator(color = AppColors.accent, strokeWidth = 2.5.dp, modifier = Modifier.size(30.dp))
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
                            Text(it, Modifier.widthIn(max = 600.dp).testTag("wrapped-upload-status"), color = StoryMuted, fontSize = 13.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
                        }
                        Spacer(Modifier.height(26.dp))
                        com.r3ap3redit.anisurgex.ui.MizukiButton(
                            label = strings.retry,
                            onClick = onRetry,
                            modifier = Modifier.testTag("wrapped-retry"),
                            height = 44.dp,
                        )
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
        color = Color.White.copy(alpha = 0.06f),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
        modifier = Modifier.padding(bottom = 14.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(accent))
            Text(
                text = label.uppercase(),
                color = Color(0xFFE2E1EC),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
            )
        }
    }
}

@Composable
private fun WrappedStoryBackground(slide: WrappedSlide, accent: Color, reduceMotion: Boolean = false) {
    val infiniteTransition = rememberInfiniteTransition(label = "wrapped-ambient")
    val pulse by if (reduceMotion) remember { mutableStateOf(1f) } else infiniteTransition.animateFloat(
        initialValue = 0.82f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5200, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "ambient-pulse",
    )
    val drift by if (reduceMotion) remember { mutableStateOf(0f) } else infiniteTransition.animateFloat(
        initialValue = -0.04f,
        targetValue = 0.04f,
        animationSpec = infiniteRepeatable(tween(9000, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "ambient-drift",
    )
    val (targetPrimary, targetSecondary) = when (slide) {
        WrappedSlide.Intro -> Color(0xFF4F46E5) to Color(0xFF7C3AED)
        WrappedSlide.Time -> Color(0xFFD97706) to Color(0xFF7C3AED)
        WrappedSlide.Completed -> Color(0xFF059669) to Color(0xFF0D9488)
        WrappedSlide.Titles -> Color(0xFF0284C7) to Color(0xFF4F46E5)
        WrappedSlide.Months -> Color(0xFF059669) to Color(0xFF0284C7)
        WrappedSlide.Genres -> Color(0xFF7C3AED) to Color(0xFFDB2777)
        WrappedSlide.Top -> Color(0xFFD97706) to Color(0xFFE11D48)
        WrappedSlide.Outro -> Color(0xFF6366F1) to Color(0xFFD97706)
    }
    val paletteSpec = tween<Color>(if (reduceMotion) 0 else 700, easing = EaseInOutCubic)
    val primaryAura by animateColorAsState(targetPrimary, paletteSpec, label = "aura-primary")
    val secondaryAura by animateColorAsState(targetSecondary, paletteSpec, label = "aura-secondary")

    Canvas(Modifier.fillMaxSize()) {
        drawRect(StoryBackground)

        val topAuraCenter = Offset(size.width * (0.72f + drift), size.height * 0.18f)
        val bottomAuraCenter = Offset(size.width * (0.28f - drift), size.height * 0.82f)

        // Soft, diffused top glow
        drawRect(
            Brush.radialGradient(
                listOf(primaryAura.copy(alpha = 0.18f * pulse), Color.Transparent),
                topAuraCenter,
                size.maxDimension * 0.85f,
            ),
        )

        // Soft, diffused bottom glow
        drawRect(
            Brush.radialGradient(
                listOf(secondaryAura.copy(alpha = 0.14f * pulse), Color.Transparent),
                bottomAuraCenter,
                size.maxDimension * 0.75f,
            ),
        )

        // Subtle top & bottom vignette to guarantee text legibility
        drawRect(
            Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.40f), Color.Transparent), 0f, size.height * 0.15f),
        )
        drawRect(
            Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f)), size.height * 0.85f, size.height),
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
    var revealed by remember(slide) { mutableStateOf(reduceMotion) }
    LaunchedEffect(slide) { revealed = true }

    val contentAlpha by animateFloatAsState(if (revealed) 1f else 0f, tween(if (reduceMotion) 0 else 280), label = "body-a")
    val contentY by animateFloatAsState(if (revealed) 0f else 18f, spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow), label = "body-y")
    val heroPop by animateFloatAsState(
        if (revealed || reduceMotion) 1f else 0.86f,
        if (reduceMotion) tween(0) else spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "hero-pop",
    )

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = if (compact) 24.dp else 36.dp, vertical = 24.dp)
            .graphicsLayer { alpha = contentAlpha; translationY = contentY }
            .testTag("story-slide-${slide.name}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        when (slide) {
            WrappedSlide.Intro -> {
                StoryEyebrow("${data.year} WRAPPED", AppColors.accent)
                Spacer(Modifier.height(8.dp))
                Box(contentAlignment = Alignment.Center) {
                    val ring by if (reduceMotion) remember { mutableStateOf(0f) } else rememberInfiniteTransition(label = "pfp-ring").animateFloat(
                        0f, 360f, infiniteRepeatable(tween(14000, easing = LinearEasing)), label = "pfp-spin",
                    )
                    Canvas(Modifier.size(168.dp).graphicsLayer { rotationZ = ring }) {
                        drawArc(
                            brush = Brush.sweepGradient(listOf(accent, Color.White, accent.copy(alpha = 0.15f), accent)),
                            startAngle = 0f,
                            sweepAngle = 280f,
                            useCenter = false,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx()),
                        )
                    }
                    ProfileAvatar(
                        url = avatarUrl,
                        avatarSize = 96.dp,
                        frameUrl = frameUrl,
                        outerFrameUrl = outerFrameUrl,
                        contentDescription = profileName.ifBlank { "Profile photo" },
                        playVideo = true,
                        animateFrames = !reduceMotion,
                    )
                }
                Spacer(Modifier.height(16.dp))
                StoryTitle(strings.wrappedYourYear(profileName), if (compact) 32.sp else 40.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    profileName.ifBlank { "Mizuki" },
                    color = StoryInk,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(18.dp))
                data.coverageStartedAt?.let {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.04f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                    ) {
                        Text(
                            strings.coverageSince(it.take(10)),
                            color = StoryMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        )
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

                StoryEyebrow("TOTAL TIME", AppColors.accent)
                StoryTitle(strings.wrappedTimeHeadline, if (compact) 24.sp else 30.sp)
                Spacer(Modifier.height(12.dp))
                Box(contentAlignment = Alignment.Center, modifier = Modifier.graphicsLayer { scaleX = heroPop; scaleY = heroPop }) {
                    val sweep by animateFloatAsState(
                        if (revealed) ((data.watchSeconds / 3600.0) % 12.0 / 12.0).toFloat().coerceIn(0.08f, 1f) else 0f,
                        tween(if (reduceMotion) 0 else 1100, easing = EaseOutCubic),
                        label = "time-ring",
                    )
                    Canvas(Modifier.size(if (compact) 220.dp else 260.dp)) {
                        drawArc(
                            color = Color.White.copy(alpha = 0.08f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 10.dp.toPx()),
                        )
                        drawArc(
                            brush = Brush.sweepGradient(listOf(accent, Color.White)),
                            startAngle = -90f,
                            sweepAngle = 360f * sweep,
                            useCenter = false,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 10.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round),
                        )
                    }
                    Text(
                        formattedTime,
                        color = Color.White,
                        fontSize = (if (compact) 56f else 68f).sp,
                        lineHeight = (if (compact) 56f else 68f).sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-2).sp,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    strings.wrappedTimeUnit.uppercase(),
                    color = StoryMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.5.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))
                Text(
                    strings.wrappedTimeSubline,
                    color = StoryMuted,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
                if (daysFormatted != null) {
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.05f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                    ) {
                        Text(
                            "Roughly $daysFormatted full days of anime",
                            color = StoryInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }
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

                StoryEyebrow("COMPLETED SERIES", AppColors.accent)
                StoryTitle(strings.wrappedCompletedHeadline, if (compact) 24.sp else 30.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    animatedCount.toString(),
                    color = accent,
                    fontSize = (if (compact) 120f else 148f).sp,
                    lineHeight = (if (compact) 116f else 140f).sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-6).sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer { scaleX = heroPop; scaleY = heroPop },
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    strings.wrappedCompletedSubline(data.completedSeries),
                    color = StoryMuted,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(22.dp))
                StoryCaption(strings.insightsCompletionNote, 12f)
            }

            WrappedSlide.Titles -> {
                val animatedAnime by animateIntAsState(
                    if (revealed) data.anime else 0,
                    tween(if (reduceMotion) 0 else 800, easing = EaseOutCubic),
                    label = "anime-count",
                )
                val animatedEps by animateIntAsState(
                    if (revealed) data.episodes else 0,
                    tween(if (reduceMotion) 0 else 800, easing = EaseOutCubic),
                    label = "eps-count",
                )

                StoryEyebrow("EXPLORATION", AppColors.accent)
                StoryTitle(strings.wrappedTitlesHeadline, if (compact) 24.sp else 30.sp)
                Spacer(Modifier.height(24.dp))

                Column(Modifier.fillMaxWidth().widthIn(max = 420.dp), horizontalAlignment = Alignment.Start) {
                    Text(animatedAnime.toString(), color = Color.White, fontSize = 72.sp, fontWeight = FontWeight.Black, letterSpacing = (-3).sp, lineHeight = 72.sp)
                    Text("ANIME TITLES", color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Spacer(Modifier.height(18.dp))
                    Text(animatedEps.toString(), color = Color.White, fontSize = 72.sp, fontWeight = FontWeight.Black, letterSpacing = (-3).sp, lineHeight = 72.sp)
                    Text("EPISODES", color = StoryMuted, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    strings.wrappedTitlesSubline,
                    color = StoryMuted,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(14.dp))
                StoryCaption(strings.wrappedDistinctTitlesNote, 12f)
            }

            WrappedSlide.Months -> {
                val months = wrappedMonths(data)
                val peakIdx = months.indexOf(months.maxOrNull())
                val peakMonth = if (peakIdx >= 0 && months[peakIdx] > 0) strings.monthlyViewingLabel(peakIdx + 1) else null
                val peakHours = if (peakIdx >= 0 && months[peakIdx] > 0) viewingDuration(months[peakIdx]) else null

                StoryEyebrow("MONTHLY RHYTHM", AppColors.accent)
                StoryTitle(
                    if (peakMonth != null) strings.wrappedMonthsHeadline(peakMonth) else strings.wrappedMonthsFallback,
                    if (compact) 24.sp else 30.sp,
                )
                Spacer(Modifier.height(20.dp))

                Box(Modifier.fillMaxWidth().widthIn(max = 440.dp)) {
                    StoryMonthBars(data, compact, revealed, reduceMotion, accent)
                }
                Spacer(Modifier.height(18.dp))

                if (peakMonth != null && peakHours != null) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.05f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                    ) {
                        Row(
                            Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(accent))
                            Text(
                                "Peak: $peakMonth · $peakHours",
                                color = StoryInk,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            WrappedSlide.Genres -> {
                val genres = wrappedGenres(data)
                val topGenre = genres.firstOrNull()

                StoryEyebrow("TOP GENRES", AppColors.accent)
                StoryTitle(
                    topGenre?.let { strings.wrappedGenresHeadline(it.name) } ?: strings.wrappedGenresFallback,
                    if (compact) 24.sp else 30.sp,
                )
                Spacer(Modifier.height(20.dp))

                if (topGenre != null) {
                    Column(
                        Modifier.fillMaxWidth().widthIn(max = 420.dp)
                            .mizukiCardEntrance(0, reduceMotion = reduceMotion)
                            .squircleBackground(color = StorySurface, cornerRadius = 20.dp)
                            .squircleClip(cornerRadius = 20.dp)
                            .padding(20.dp),
                    ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("01", color = accent, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(10.dp))
                                Text(topGenre.name, color = StoryInk, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.08f),
                                ) {
                                    Text(
                                        viewingDuration(topGenre.watchSeconds),
                                        color = StoryInk,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            GenreMeter(1f, revealed, reduceMotion, 0, accent)
                            if (genres.size > 1) {
                                Spacer(Modifier.height(16.dp))
                                HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                                Spacer(Modifier.height(12.dp))
                                genres.drop(1).forEachIndexed { i, genre ->
                                    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("0${i + 2}", color = StoryMuted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                            Spacer(Modifier.width(10.dp))
                                            Text(genre.name, color = StoryInk.copy(alpha = 0.85f), fontSize = 14.sp, modifier = Modifier.weight(1f))
                                            Text(viewingDuration(genre.watchSeconds), color = StoryMuted, fontSize = 12.sp)
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        GenreMeter(
                                            (genre.watchSeconds / topGenre.watchSeconds).toFloat().coerceIn(0f, 1f),
                                            revealed,
                                            reduceMotion,
                                            i + 1,
                                            accent,
                                        )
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

                StoryEyebrow("TOP ANIME", AppColors.accent)
                StoryTitle(strings.wrappedTopHeadline, if (compact) 24.sp else 30.sp)
                Spacer(Modifier.height(6.dp))
                Text(strings.wrappedTopSubline, color = StoryMuted, fontSize = 14.sp)
                Spacer(Modifier.height(20.dp))

                if (topAnime != null) {
                    Column(
                        Modifier.fillMaxWidth().widthIn(max = 420.dp)
                            .mizukiCardEntrance(0, reduceMotion = reduceMotion)
                            .squircleBackground(color = StorySurface, cornerRadius = 20.dp)
                            .squircleClip(cornerRadius = 20.dp)
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                            Text("01", color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                topAnime.title,
                                color = StoryInk,
                                fontSize = if (compact) 20.sp else 24.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                lineHeight = if (compact) 26.sp else 30.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(12.dp))
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.08f),
                            ) {
                                Text(
                                    "${viewingDuration(topAnime.watchSeconds)} watched",
                                    color = StoryInk,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                )
                            }
                    }

                    if (titles.size > 1) {
                        Spacer(Modifier.height(14.dp))
                        titles.drop(1).forEachIndexed { i, title ->
                            Row(
                                Modifier.fillMaxWidth().widthIn(max = 420.dp).padding(vertical = 3.dp)
                                    .mizukiCardEntrance(i + 1, reduceMotion = reduceMotion)
                                    .squircleBackground(color = StorySurface.copy(alpha = 0.6f), cornerRadius = 14.dp)
                                    .squircleClip(cornerRadius = 14.dp)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                    Text("0${i + 2}", color = StoryMuted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                    Text(
                                        title.title,
                                        color = StoryInk.copy(alpha = 0.85f),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(viewingDuration(title.watchSeconds), color = StoryMuted, fontSize = 12.sp)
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
private fun GenreMeter(fraction: Float, revealed: Boolean, reduceMotion: Boolean, order: Int, accent: Color) {
    val fill by animateFloatAsState(
        if (revealed) fraction.coerceIn(0f, 1f) else 0f,
        tween(if (reduceMotion) 0 else 640, delayMillis = if (reduceMotion) 0 else 80 + order * 90, easing = EaseOutCubic),
        label = "genre-$order",
    )
    Box(
        Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)),
    ) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(fill).background(Brush.horizontalGradient(listOf(accent, Color.White))))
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
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.06f)),
                    )
                    if (seconds > 0) {
                        Box(
                            Modifier.fillMaxWidth(0.62f)
                                .fillMaxHeight(fraction.coerceAtLeast(0.05f))
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isPeak) Brush.verticalGradient(listOf(Color.White, accent))
                                    else Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.22f))),
                                ),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    if (compact) (i + 1).toString() else strings.monthlyViewingLabel(i + 1).take(3),
                    color = if (isPeak) Color.White else StoryMuted,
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
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 20.dp).testTag("story-slide-Outro"),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StoryEyebrow("RECAP", AppColors.accent)
            StoryTitle(strings.wrappedOutroHeadline, if (compact) 26.sp else 34.sp)
            Spacer(Modifier.height(14.dp))

            // Minimal Theme Selector
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp),
            ) {
                RecapCardTheme.entries.forEach { theme ->
                    val selected = theme == selectedTheme
                    val interaction = remember { MutableInteractionSource() }
                    val hovered by interaction.collectIsHoveredAsState()
                    val chipBg by animateColorAsState(
                        targetValue = when {
                            selected -> Color.White.copy(alpha = 0.12f)
                            hovered -> Color.White.copy(alpha = 0.08f)
                            else -> Color.White.copy(alpha = 0.04f)
                        },
                        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                        label = "recapThemeBg",
                    )
                    Row(
                        Modifier
                            .mizukiPressFeedback(interaction, pressedScale = 0.96f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                            .squircleBackground(color = chipBg, cornerRadius = 12.dp)
                            .squircleClip(cornerRadius = 12.dp)
                            .hoverable(interaction)
                            .clickable(interactionSource = interaction, indication = null) { selectedTheme = theme }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(theme.primaryAura))
                        Text(
                            theme.displayName,
                            color = if (selected) Color.White else StoryMuted,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            // Card Preview
            Box(
                Modifier.width(previewWidth).aspectRatio(2f / 3f)
                    .mizukiCardEntrance(0)
                    .squircleClip(cornerRadius = 16.dp),
            ) {
                Image(
                    bitmap = previewCard,
                    contentDescription = strings.wrappedCardDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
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
                        modifier = Modifier.align(Alignment.TopStart).offset(
                            x = centerX - box / 2,
                            y = centerY - box / 2,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val saveInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .testTag("story-save")
                        .mizukiPressFeedback(saveInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                        .squircleBackground(color = if (!saving) AppColors.accent else AppColors.surfaceVariant, cornerRadius = 22.dp)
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
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (saving) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.onAccent)
                        else Icon(Lucide.Download, contentDescription = null, tint = AppColors.onAccent, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.wrappedSaveCard, color = AppColors.onAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

            }

            Spacer(Modifier.height(10.dp))
            message?.let { Text(it, color = if (error) Color(0xFFFF9696) else Color(0xFF9DE5C2), fontSize = 13.sp, textAlign = TextAlign.Center) }
            StoryCaption(strings.wrappedPreviewHint, 12f)
            val replayInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .mizukiPressFeedback(replayInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                    .squircleBackground(color = StorySurface.copy(alpha = 0.78f), cornerRadius = 22.dp)
                    .squircleClip(cornerRadius = 22.dp)
                    .hoverable(replayInteraction)
                    .clickable(
                        enabled = !saving,
                        interactionSource = replayInteraction,
                        indication = null,
                        onClick = onReplay,
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Lucide.RotateCcw, contentDescription = null, tint = StoryInk, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.wrappedReplay, color = StoryInk, fontSize = 13.sp)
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
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> StorySurface.copy(alpha = 0.40f)
            hovered -> StorySurface.copy(alpha = 0.92f)
            else -> StorySurface.copy(alpha = 0.78f)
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
        Icon(icon, contentDescription = label, tint = StoryInk.copy(alpha = if (enabled) 1f else 0.25f), modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun StoryTitle(text: String, size: androidx.compose.ui.unit.TextUnit) {
    Text(
        text,
        Modifier.widthIn(max = 600.dp).semantics { heading() },
        color = StoryInk,
        fontSize = size,
        lineHeight = size * 1.15f,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.6).sp,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun StoryCaption(text: String, fontSize: Float = 15f) {
    Text(
        text,
        Modifier.widthIn(max = 560.dp),
        color = StoryMuted,
        fontSize = fontSize.sp,
        lineHeight = (fontSize * 1.45f).sp,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun StoryLabel(text: String) {
    Text(
        text.uppercase(),
        color = StoryMuted,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp,
        textAlign = TextAlign.Center,
    )
}
