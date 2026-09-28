package com.r3ap3redit.anisurgex.screens.profiles

import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.logo_txt
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.r3ap3redit.anisurgex.data.models.ViewingInsights
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.saveRecapCardImage
import com.r3ap3redit.anisurgex.screens.watch.mizukiGlass
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.theme.MizukiUi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

/** Full-screen, auto-advancing story playback of one year of measured viewing. */
@Composable
internal fun WrappedStoryDialog(
    data: ViewingInsights,
    profileName: String,
    onDismiss: () -> Unit,
    slideDurationMs: Long = 6000L,
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        androidx.compose.material3.Surface(Modifier.fillMaxSize(), color = Color.Black) {
            WrappedStoryContent(data, profileName, onDismiss, slideDurationMs)
        }
    }
}

private enum class StorySlide(val durationMs: Long) {
    Intro(4500), Time(6000), Completed(5000), Titles(5000), Months(6500), Genres(6000), Top(7000), Outro(Long.MAX_VALUE)
}

private fun buildSlides(data: ViewingInsights): List<StorySlide> = buildList {
    add(StorySlide.Intro)
    add(StorySlide.Time)
    if (data.completedSeries > 0) add(StorySlide.Completed)
    add(StorySlide.Titles)
    if (data.watchSeconds > 0) add(StorySlide.Months)
    if (data.genres.isNotEmpty()) add(StorySlide.Genres)
    if (data.topAnime.isNotEmpty()) add(StorySlide.Top)
    add(StorySlide.Outro)
}

@Composable
internal fun WrappedStoryContent(
    data: ViewingInsights,
    profileName: String,
    onDismiss: () -> Unit,
    slideDurationMs: Long,
) {
    val strings = LocalAppStrings.current.viewing
    val slides = remember(data) { buildSlides(data) }
    var index by remember { mutableStateOf(0) }
    var revealed by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }
    val slide = slides[index]
    val duration = if (slide == StorySlide.Outro) Long.MAX_VALUE else slideDurationMs

    LaunchedEffect(index, slideDurationMs) {
        revealed = false
        progress.snapTo(0f)
        delay(140)
        revealed = true
        if (duration != Long.MAX_VALUE) {
            progress.animateTo(1f, tween(duration.toInt(), easing = LinearEasing))
            if (index < slides.lastIndex) index += 1
        }
    }

    fun next() { if (index < slides.lastIndex) index += 1 }
    fun prev() { if (index > 0) index -= 1 }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("wrapped-story"),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Brush.radialGradient(
                colors = listOf(MizukiUi.Blue.copy(alpha = 0.18f), Color.Transparent),
                center = Offset(size.width * 0.78f, size.height * 0.16f),
                radius = size.maxDimension * 0.75f,
            ))
            drawRect(Brush.radialGradient(
                colors = listOf(Color(0xFF6366F1).copy(alpha = 0.14f), Color.Transparent),
                center = Offset(size.width * 0.10f, size.height * 0.94f),
                radius = size.maxDimension * 0.65f,
            ))
        }
        // Tap navigation zone (buttons render above it and win hit-testing)
        Box(
            Modifier
                .fillMaxSize()
                .testTag("story-tap")
                .pointerInput(index) {
                    detectTapGestures { offset ->
                        if (offset.x < size.width / 3f) prev() else next()
                    }
                },
        )
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                slides.forEachIndexed { i, _ ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.22f)),
                    ) {
                        when {
                            i < index -> Box(Modifier.fillMaxSize().background(Color.White))
                            i == index -> Box(Modifier.fillMaxWidth(progress.value).fillMaxHeight().background(Color.White))
                        }
                    }
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    Modifier
                        .size(44.dp)
                        .mizukiGlass(shape = CircleShape)
                        .testTag("story-close")
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = strings.close, tint = MizukiUi.LabelPrimary, modifier = Modifier.size(20.dp))
                }
            }

            AnimatedContent(
                targetState = index,
                transitionSpec = {
                    (fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(260, easing = FastOutSlowInEasing)))
                        .togetherWith(fadeOut(tween(150)) + scaleOut(targetScale = 0.97f, animationSpec = tween(150)))
                },
                label = "wrapped-slide",
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { slideIndex ->
                Box(Modifier.fillMaxSize().padding(horizontal = 28.dp)) {
                    StorySlideBody(slides[slideIndex], data, profileName, revealed, onDismiss)
                }
            }
        }
    }
}

@Composable
private fun StorySlideBody(slide: StorySlide, data: ViewingInsights, profileName: String, revealed: Boolean, onDismiss: () -> Unit) {
    val strings = LocalAppStrings.current.viewing
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        when (slide) {
            StorySlide.Intro -> {
                Image(
                    painter = painterResource(Res.drawable.logo_txt),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(30.dp),
                )
                Spacer(Modifier.height(18.dp))
                StoryHeadline("WRAPPED")
                StorySub(data.year.toString(), fontSize = 44.sp, color = MizukiUi.Blue)
                Spacer(Modifier.height(20.dp))
                StorySub(strings.wrappedYourYear(profileName))
                Spacer(Modifier.height(10.dp))
                Text(
                    strings.wrappedTapHint,
                    color = MizukiUi.LabelTertiary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer { alpha = if (revealed) 1f else 0f },
                )
            }
            StorySlide.Time -> {
                StoryLabel(strings.watchedTime)
                val seconds by animateFloatAsState(
                    targetValue = if (revealed) data.watchSeconds.toFloat() else 0f,
                    animationSpec = tween(1500, easing = FastOutSlowInEasing),
                    label = "wrapped-total-time",
                )
                val shown = viewingDurationLong(seconds.toDouble())
                StoryHeadline(shown, fontSize = if (shown.length > 7) 68.sp else 88.sp, color = MizukiUi.Blue)
                Spacer(Modifier.height(14.dp))
                StorySub(strings.wrappedMeasured)
            }
            StorySlide.Completed -> {
                val count by animateIntAsState(if (revealed) data.completedSeries else 0, tween(1100), label = "wrapped-completed")
                StoryHeadline(count.toString(), fontSize = 130.sp, color = MizukiUi.Blue)
                StoryLabel(strings.completedSeries)
                Spacer(Modifier.height(14.dp))
                StorySub(strings.insightsCompletionNote)
            }
            StorySlide.Titles -> {
                StoryStat(if (revealed) data.episodes else 0, strings.episodesWatched, revealed, delayMs = 0)
                Spacer(Modifier.height(30.dp))
                StoryStat(if (revealed) data.anime else 0, strings.animeWatched, revealed, delayMs = 180)
            }
            StorySlide.Months -> {
                StoryLabel(strings.monthlyViewing)
                Spacer(Modifier.height(22.dp))
                StoryMonthBars(data, revealed)
                Spacer(Modifier.height(16.dp))
                val peakSeconds = data.months.maxOfOrNull { it.watchSeconds } ?: 0.0
                if (peakSeconds > 0) StorySub(strings.monthlyViewingPeak(viewingDurationLong(peakSeconds)))
            }
            StorySlide.Genres -> {
                StoryLabel(strings.favoriteGenres)
                Spacer(Modifier.height(24.dp))
                val total = data.watchSeconds.coerceAtLeast(1.0)
                data.genres.take(3).forEachIndexed { index, genre ->
                    StoryGenreRow(
                        rank = index + 1,
                        name = genre.name,
                        caption = strings.wrappedShareOfTime(((genre.watchSeconds / total * 100).toInt().coerceIn(0, 100))),
                        fraction = (genre.watchSeconds / total).toFloat().coerceIn(0.02f, 1f),
                        revealed = revealed,
                        delayMs = index * 170,
                    )
                    Spacer(Modifier.height(18.dp))
                }
            }
            StorySlide.Top -> {
                val top = data.topAnime.first()
                val scale by animateFloatAsState(
                    targetValue = if (revealed) 1f else 0.55f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                    label = "wrapped-top-scale",
                )
                Text(
                    "#1",
                    Modifier.graphicsLayer { scaleX = scale; scaleY = scale; alpha = if (revealed) 1f else 0f },
                    color = MizukiUi.Blue,
                    fontSize = 110.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    top.title,
                    Modifier.semantics { heading() },
                    color = MizukiUi.LabelPrimary,
                    fontSize = 34.sp,
                    lineHeight = 42.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                StorySub(viewingDurationLong(top.watchSeconds))
                data.topAnime.drop(1).take(2).forEachIndexed { index, anime ->
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "#${index + 2}  ${anime.title}",
                        Modifier.graphicsLayer { alpha = if (revealed) 0.7f else 0f },
                        color = MizukiUi.LabelSecondary,
                        fontSize = 17.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            StorySlide.Outro -> StoryOutro(data, profileName, revealed, onDismiss)
        }
    }
}

@Composable
private fun StoryOutro(data: ViewingInsights, profileName: String, revealed: Boolean, onDismiss: () -> Unit) {
    val strings = LocalAppStrings.current.viewing
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val card = rememberRecapCardBitmap(data, profileName)
    var saving by remember { mutableStateOf(false) }
    var savedMessage by remember { mutableStateOf<String?>(null) }
    var saveFailed by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            bitmap = card,
            contentDescription = strings.wrappedSaveCard,
            modifier = Modifier
                .weight(1f, fill = false)
                .fillMaxWidth(0.62f)
                .aspectRatio(2f / 3f)
                .graphicsLayer { alpha = if (revealed) 1f else 0f; scaleX = if (revealed) 1f else 0.92f; scaleY = if (revealed) 1f else 0.92f }
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp)),
        )
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = {
                    if (saving) return@Button
                    scope.launch {
                        saving = true
                        saveFailed = false
                        try {
                            savedMessage = saveRecapCardImage(card, "mizuki-wrapped-${data.year}")
                        } catch (_: Exception) {
                            savedMessage = null
                            saveFailed = true
                        } finally {
                            saving = false
                        }
                    }
                },
                enabled = !saving,
                shape = MizukiUi.CornerPill,
                colors = ButtonDefaults.buttonColors(containerColor = MizukiUi.Blue, contentColor = AppColors.onAccent),
                modifier = Modifier.heightIn(min = 48.dp).testTag("story-save"),
            ) {
                if (saving) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = AppColors.onAccent)
                } else {
                    Icon(Icons.Filled.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(strings.wrappedSaveCard, fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = {
                    val recap = buildString {
                        appendLine("${strings.wrappedTitle} · ${data.year}")
                        appendLine("${strings.watchedTime}: ${viewingDuration(data.watchSeconds)}")
                        appendLine("${strings.completedSeries}: ${data.completedSeries}")
                        appendLine("${strings.episodesWatched}: ${data.episodes}")
                        appendLine("${strings.animeWatched}: ${data.anime}")
                        data.topAnime.firstOrNull()?.let { appendLine("${strings.topAnime}: ${it.title}") }
                    }
                    clipboard.setText(AnnotatedString(recap))
                    copied = true
                },
                shape = MizukiUi.CornerPill,
                colors = ButtonDefaults.buttonColors(containerColor = MizukiUi.SurfaceInteractive, contentColor = MizukiUi.LabelPrimary),
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(
                    if (copied) strings.recapCopied else strings.shareRecap,
                    fontWeight = FontWeight.SemiBold,
                    color = if (copied) MizukiUi.Green else MizukiUi.LabelPrimary,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        when {
            saveFailed -> Text(strings.wrappedSaveFailed, color = AppColors.error, fontSize = 13.sp, textAlign = TextAlign.Center)
            savedMessage != null -> Text(savedMessage!!, color = MizukiUi.Green, fontSize = 13.sp, textAlign = TextAlign.Center)
            else -> TextButton(onClick = onDismiss) { Text(strings.close, color = MizukiUi.LabelSecondary) }
        }
    }
}

@Composable
private fun StoryStat(value: Int, label: String, revealed: Boolean, delayMs: Long) {
    val animated by animateIntAsState(if (revealed) value else 0, tween(1100, delayMillis = delayMs.toInt()), label = "wrapped-stat")
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(delayMs); visible = true }
    Column(
        Modifier.graphicsLayer { alpha = if (visible) 1f else 0f },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(animated.toString(), color = MizukiUi.LabelPrimary, fontSize = 96.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = MizukiUi.LabelSecondary, fontSize = 20.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun StoryMonthBars(data: ViewingInsights, revealed: Boolean) {
    val months = (1..12).map { month -> data.months.firstOrNull { it.month == month }?.watchSeconds ?: 0.0 }
    val maximum = months.maxOrNull()?.takeIf { it > 0 } ?: 1.0
    val peak = months.indexOfFirst { it == maximum && it > 0 }
    val letters = listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")
    Row(Modifier.fillMaxWidth().height(190.dp), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.Bottom) {
        months.forEachIndexed { index, seconds ->
            val fraction = (seconds / maximum).toFloat().coerceIn(0f, 1f)
            val height by animateFloatAsState(
                targetValue = if (revealed) fraction else 0f,
                animationSpec = tween(650, delayMillis = index * 55, easing = FastOutSlowInEasing),
                label = "wrapped-month-$index",
            )
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.BottomCenter) {
                    Box(Modifier.fillMaxSize().clip(RoundedCornerShape(5.dp)).background(Color.White.copy(alpha = 0.10f)))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(height.coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (index == peak) MizukiUi.Blue else MizukiUi.Blue.copy(alpha = 0.55f)),
                    )
                }
                Spacer(Modifier.height(7.dp))
                Text(letters[index], color = MizukiUi.LabelSecondary, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun StoryGenreRow(rank: Int, name: String, caption: String, fraction: Float, revealed: Boolean, delayMs: Int) {
    val width by animateFloatAsState(
        targetValue = if (revealed) fraction else 0f,
        animationSpec = tween(750, delayMillis = delayMs, easing = FastOutSlowInEasing),
        label = "wrapped-genre-$rank",
    )
    Column(Modifier.fillMaxWidth(0.86f)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("$rank. $name", color = MizukiUi.LabelPrimary, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
            Text(caption, color = MizukiUi.LabelSecondary, fontSize = 14.sp)
        }
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(999.dp)).background(Color.White.copy(alpha = 0.12f))) {
            Box(Modifier.fillMaxWidth(width).fillMaxHeight().clip(RoundedCornerShape(999.dp)).background(MizukiUi.Blue))
        }
    }
}

@Composable
private fun StoryHeadline(text: String, fontSize: androidx.compose.ui.unit.TextUnit = 84.sp, color: Color = MizukiUi.LabelPrimary) {
    Text(
        text,
        Modifier.semantics { heading() },
        color = color,
        fontSize = fontSize,
        lineHeight = fontSize * 1.1f,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-1.5).sp,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun StorySub(text: String, fontSize: androidx.compose.ui.unit.TextUnit = 18.sp, color: Color = MizukiUi.LabelSecondary) {
    Text(text, color = color, fontSize = fontSize, lineHeight = fontSize * 1.4f, textAlign = TextAlign.Center)
}

@Composable
private fun StoryLabel(text: String) {
    Text(
        text.uppercase(),
        color = MizukiUi.LabelSecondary,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 3.sp,
        textAlign = TextAlign.Center,
    )
}

internal fun viewingDurationLong(seconds: Double): String {
    val totalMinutes = if (seconds.isFinite()) (seconds.coerceAtLeast(0.0) / 60.0).toLong() else 0L
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours > 0 && minutes > 0 -> "$hours h $minutes m"
        hours > 0 -> "$hours h"
        else -> "$minutes m"
    }
}
