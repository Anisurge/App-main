package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.foundation.background
import androidx.compose.foundation.border

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.ViewingInsights
import com.r3ap3redit.anisurgex.data.services.ViewingFeaturesService
import com.r3ap3redit.anisurgex.data.services.ViewingProfileContext
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.PlatformBackHandler
import com.r3ap3redit.anisurgex.screens.watch.mizukiGlass
import com.r3ap3redit.anisurgex.platform.saveRecapCardImage
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.theme.MizukiUi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
fun ViewingInsightsDialog(
    onDismiss: () -> Unit,
    service: ViewingFeaturesService = AppComponent.viewingFeaturesService,
) {
    val strings = LocalAppStrings.current.viewing
    val context by ViewingProfileContext.state.collectAsState()
    val feature by service.features.collectAsState()
    val expected = remember(context.generation) { ViewingProfileContext.snapshotExpectation() }
    val currentYear = remember { Clock.System.now().toLocalDateTime(TimeZone.UTC).year }
    val minimumYear = remember(feature.viewingInsightsStartsAt) {
        runCatching { Instant.parse(feature.viewingInsightsStartsAt.orEmpty()).toLocalDateTime(TimeZone.UTC).year }
            .getOrDefault(currentYear).coerceIn(2020, currentYear)
    }
    var year by remember { mutableStateOf(currentYear) }
    var refresh by remember { mutableStateOf(0) }
    var termExpired by remember(feature.generation) { mutableStateOf(false) }
    val resultState = remember { MutableStateFlow(InsightLoadState()) }
    val loaded by resultState.collectAsState()
    var copied by remember { mutableStateOf(false) }
    var copyError by remember { mutableStateOf<String?>(null) }
    var showStory by remember { mutableStateOf(false) }
    var savingCard by remember { mutableStateOf(false) }
    var cardMessage by remember { mutableStateOf<String?>(null) }
    var cardError by remember { mutableStateOf<String?>(null) }
    val clipboard = LocalClipboardManager.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val enabled = !termExpired && expected != null && feature.viewingInsightsEnabled && service.insightsEnabledFor(expected)

    LaunchedEffect(feature.generation, feature.viewingInsightsEndsAt) {
        val end = runCatching { Instant.parse(feature.viewingInsightsEndsAt.orEmpty()) }.getOrNull() ?: return@LaunchedEffect
        delay((end.toEpochMilliseconds() - Clock.System.now().toEpochMilliseconds()).coerceAtLeast(0))
        termExpired = true
    }
    LaunchedEffect(enabled) {
        if (!enabled) {
            resultState.value = InsightLoadState()
            onDismiss()
        }
    }
    if (!enabled) return

    val wrappedProfileName = context.profiles.firstOrNull { it.id == context.profileId }?.name.orEmpty()
    val storyStats = loaded.stats
    if (showStory && storyStats != null) {
        WrappedStoryDialog(data = storyStats, profileName = wrappedProfileName, onDismiss = { showStory = false })
        return
    }

    LaunchedEffect(year, refresh, expected, feature.generation) {
        resultState.value = InsightLoadState()
        copied = false
        copyError = null
        val generation = feature.generation
        val result = service.getInsights(year, expected)
        if (expected != null && ViewingProfileContext.isCurrent(expected) &&
            service.features.value.generation == generation && service.insightsEnabledFor(expected)) {
            resultState.value = result.fold(
                onSuccess = { InsightLoadState(stats = it, loading = false) },
                onFailure = { InsightLoadState(loading = false, error = it.message ?: strings.viewingError) },
            )
        }
    }

    PlatformBackHandler(enabled = true, onBack = onDismiss)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.padding(16.dp).widthIn(max = 900.dp).fillMaxWidth().fillMaxHeight(0.93f),
            color = AppColors.surface,
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MizukiUi.Separator),
        ) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(strings.wrappedTitle, Modifier.semantics { heading() }, color = MizukiUi.LabelPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.7).sp)
                        Text(wrappedProfileName, color = MizukiUi.LabelSecondary, fontSize = 13.sp)
                    }
                    if (feature.viewingInsightsRecapEnabled && loaded.stats?.watchSeconds?.let { it > 0 } == true) {
                        IconButton(onClick = { showStory = true }, modifier = Modifier.size(48.dp).testTag("wrapped-play")) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = strings.wrappedPlay, tint = MizukiUi.Blue, modifier = Modifier.size(28.dp))
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Outlined.Close, contentDescription = strings.close, tint = MizukiUi.LabelSecondary)
                    }
                }
                HorizontalDivider(color = MizukiUi.Separator)
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Text(strings.wrappedSubtitle, color = MizukiUi.LabelPrimary, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(strings.viewingYear, color = MizukiUi.LabelSecondary, fontSize = 14.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { year-- }, enabled = year > minimumYear && !loaded.loading) {
                                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = strings.previousYear)
                            }
                            Text(year.toString(), color = MizukiUi.LabelPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { year++ }, enabled = year < currentYear && !loaded.loading) {
                                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = strings.nextYear)
                            }
                        }
                    }
                    if (loaded.loading) {
                        Box(Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MizukiUi.Blue)
                        }
                    }
                    loaded.error?.let {
                        Text(it, color = AppColors.error)
                        OutlinedButton(onClick = { refresh++ }) { Text(strings.retry) }
                    }
                    loaded.stats?.let { ViewingInsightsContent(it) }
                    Column(
                        Modifier.fillMaxWidth().mizukiGlass(shape = MizukiUi.CornerCard).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = MizukiUi.Blue, modifier = Modifier.size(18.dp))
                            Text(strings.insightsTermsTitle, color = MizukiUi.LabelPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                        Text(strings.insightsTerm(feature.viewingInsightsStartsAt.orEmpty().replace('T', ' ').removeSuffix("Z"), feature.viewingInsightsEndsAt.orEmpty().replace('T', ' ').removeSuffix("Z")), color = MizukiUi.LabelSecondary, fontSize = 12.sp)
                        Text(feature.viewingInsightsTerms, color = MizukiUi.LabelSecondary, fontSize = 13.sp, lineHeight = 19.sp)
                        Text(strings.insightsDescription, color = MizukiUi.LabelSecondary, fontSize = 12.sp, lineHeight = 18.sp)
                        Text(strings.utcReporting, color = MizukiUi.LabelSecondary, fontSize = 12.sp, lineHeight = 18.sp)
                        Text(strings.insightsCompletionNote, color = MizukiUi.LabelSecondary, fontSize = 12.sp, lineHeight = 18.sp)
                        loaded.stats?.coverageStartedAt?.let { Text(strings.coverageSince(it.take(10)), color = MizukiUi.LabelSecondary, fontSize = 12.sp) }
                    }
                    if (feature.viewingInsightsRecapEnabled && loaded.stats?.watchSeconds?.let { it > 0 } == true) {
                        Text(strings.recapPrivacy, color = MizukiUi.LabelSecondary, fontSize = 12.sp)
                    }
                }
                if (feature.viewingInsightsRecapEnabled && loaded.stats?.watchSeconds?.let { it > 0 } == true) {
                    HorizontalDivider(color = MizukiUi.Separator)
                    val recapData = loaded.stats
                    val recapCard = recapData?.let { rememberRecapCardBitmap(it, wrappedProfileName) }
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        copyError?.let { Text(it, color = AppColors.error, fontSize = 13.sp) }
                        cardError?.let { Text(it, color = AppColors.error, fontSize = 13.sp) }
                        cardMessage?.let { Text(it, color = MizukiUi.Green, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val data = recapData ?: return@OutlinedButton
                                    val card = recapCard ?: return@OutlinedButton
                                    if (expected == null || !service.insightsEnabledFor(expected) || !service.features.value.viewingInsightsRecapEnabled) return@OutlinedButton
                                    scope.launch {
                                        savingCard = true
                                        cardError = null
                                        cardMessage = null
                                        try {
                                            cardMessage = saveRecapCardImage(card, "mizuki-wrapped-${data.year}")
                                        } catch (_: Exception) {
                                            cardError = strings.wrappedSaveFailed
                                        } finally {
                                            savingCard = false
                                        }
                                    }
                                },
                                enabled = !savingCard,
                                modifier = Modifier.heightIn(min = 48.dp),
                                shape = MizukiUi.CornerPill,
                            ) {
                                if (savingCard) {
                                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MizukiUi.LabelPrimary)
                                } else {
                                    Icon(Icons.Filled.SaveAlt, null, Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(strings.wrappedSaveCard, fontWeight = FontWeight.SemiBold, color = MizukiUi.LabelPrimary)
                            }
                            Button(
                                onClick = {
                                    val data = loaded.stats ?: return@Button
                                    if (expected == null || !service.insightsEnabledFor(expected) || !service.features.value.viewingInsightsRecapEnabled) return@Button
                                    val recap = buildString {
                                        appendLine("${strings.wrappedTitle} · ${data.year}")
                                        appendLine("${strings.watchedTime}: ${viewingDuration(data.watchSeconds)}")
                                        appendLine("${strings.completedSeries}: ${data.completedSeries}")
                                        appendLine("${strings.episodesWatched}: ${data.episodes}")
                                        appendLine("${strings.animeWatched}: ${data.anime}")
                                        data.topAnime.firstOrNull()?.let { appendLine("${strings.topAnime}: ${it.title}") }
                                        append(strings.utcReporting)
                                    }
                                    runCatching { clipboard.setText(AnnotatedString(recap)) }
                                        .onSuccess { copied = true; copyError = null }
                                        .onFailure { copyError = strings.insightsCopyFailed }
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                                shape = MizukiUi.CornerPill,
                                colors = ButtonDefaults.buttonColors(containerColor = MizukiUi.Blue, contentColor = AppColors.onAccent),
                            ) {
                                Icon(if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(if (copied) strings.recapCopied else strings.shareRecap, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class InsightLoadState(val stats: ViewingInsights? = null, val loading: Boolean = true, val error: String? = null)

@Composable
internal fun ViewingInsightsContent(data: ViewingInsights) {
    val strings = LocalAppStrings.current.viewing
    val metrics = listOf(
        strings.watchedTime to viewingDuration(data.watchSeconds),
        strings.completedSeries to data.completedSeries.toString(),
        strings.episodesWatched to data.episodes.toString(),
        strings.animeWatched to data.anime.toString(),
    )
    BoxWithConstraints(Modifier.fillMaxWidth().testTag("viewing-insights-stats")) {
        val columns = if (maxWidth >= 620.dp) 4 else 2
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            metrics.chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { (label, value) ->
                        InsightStatCard(label, value, Modifier.weight(1f), emphasized = label == strings.watchedTime)
                    }
                }
            }
        }
    }
    if (data.watchSeconds <= 0) {
        Text(strings.noViewingInsights, color = MizukiUi.LabelSecondary, fontSize = 14.sp)
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            InsightSectionLabel(strings.monthlyViewing)
            val monthly = data.months.associate { it.month to it.watchSeconds.takeIf { seconds -> seconds.isFinite() && seconds > 0 }.orZero() }
            val maximum = monthly.values.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
            Row(Modifier.fillMaxWidth().height(174.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
                (1..12).forEach { month ->
                    val seconds = monthly[month] ?: 0.0
                    Column(
                        Modifier.weight(1f).semantics { contentDescription = "${strings.monthlyViewingLabel(month)} ${data.year}: ${viewingDuration(seconds)}" },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(Modifier.fillMaxWidth().height(146.dp), contentAlignment = Alignment.BottomCenter) {
                            Box(Modifier.fillMaxSize().clip(RoundedCornerShape(5.dp)).background(MizukiUi.SurfaceElevated))
                            if (seconds > 0) Box(
                                Modifier.fillMaxWidth().fillMaxHeight((seconds / maximum).toFloat().coerceIn(0f, 1f))
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Brush.verticalGradient(listOf(MizukiUi.Blue, MizukiUi.Blue.copy(alpha = 0.5f)))),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(strings.monthlyViewingLabel(month), color = MizukiUi.LabelSecondary, fontSize = 10.sp, maxLines = 1)
                    }
                }
            }
            Text(strings.monthlyViewingPeak(viewingDuration(monthly.values.maxOrNull() ?: 0.0)), color = MizukiUi.LabelSecondary, fontSize = 12.sp)
        }
        if (data.genres.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                InsightSectionLabel(strings.favoriteGenres)
                data.genres.take(6).forEach { genre ->
                    InsightValue(genre.name, viewingDuration(genre.watchSeconds))
                }
            }
        }
        if (data.topAnime.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                InsightSectionLabel(strings.topAnime)
                data.topAnime.take(8).forEachIndexed { index, anime ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text((index + 1).toString().padStart(2, '0'), color = MizukiUi.Blue, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text(anime.title, Modifier.weight(1f), color = MizukiUi.LabelPrimary, fontSize = 14.sp)
                        Text(viewingDuration(anime.watchSeconds), color = MizukiUi.LabelSecondary, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

private fun Double?.orZero(): Double = this ?: 0.0

@Composable
private fun InsightStatCard(label: String, value: String, modifier: Modifier, emphasized: Boolean) {
    Column(
        modifier.mizukiGlass(shape = MizukiUi.CornerCard, selected = emphasized).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(value, color = if (emphasized) MizukiUi.Blue else MizukiUi.LabelPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp)
        Text(label, color = MizukiUi.LabelSecondary, fontSize = 13.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun InsightSectionLabel(text: String) {
    Text(text, Modifier.semantics { heading() }, color = MizukiUi.LabelPrimary, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.4).sp)
}

@Composable
private fun InsightValue(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = MizukiUi.LabelPrimary, fontSize = 14.sp)
        Text(value, color = MizukiUi.LabelSecondary, fontSize = 13.sp, textAlign = TextAlign.End)
    }
}

internal fun viewingDuration(seconds: Double): String {
    val totalMinutes = if (seconds.isFinite()) (seconds.coerceAtLeast(0.0) / 60.0).toLong() else 0L
    return "${totalMinutes / 60}:${(totalMinutes % 60).toString().padStart(2, '0')}"
}
