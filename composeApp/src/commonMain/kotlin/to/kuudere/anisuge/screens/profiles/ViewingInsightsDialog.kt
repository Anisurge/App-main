package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.ViewingInsights
import com.r3ap3redit.anisurgex.data.services.ViewingFeaturesService
import com.r3ap3redit.anisurgex.data.services.ViewingProfileContext
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.screens.watch.mizukiGlass
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.theme.MizukiUi
import kotlinx.datetime.Clock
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
    var year by remember { mutableStateOf(currentYear) }
    var refresh by remember { mutableStateOf(0) }
    val resultState = remember { kotlinx.coroutines.flow.MutableStateFlow(InsightLoadState()) }
    val loaded by resultState.collectAsState()
    val stats = loaded.stats
    val loading = loaded.loading
    val error = loaded.error
    var copied by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val enabled = expected != null && feature.viewingInsightsEnabled && service.insightsEnabledFor(expected)

    LaunchedEffect(enabled) {
        if (!enabled) {
            resultState.value = InsightLoadState()
            onDismiss()
        }
    }
    if (!enabled) return

    LaunchedEffect(year, refresh, expected) {
        resultState.value = InsightLoadState()
        copied = false
        val result = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            service.getInsights(year, expected)
        }
        if (expected != null && ViewingProfileContext.isCurrent(expected)) {
            resultState.value = result.fold(
                onSuccess = { InsightLoadState(stats = it, loading = false) },
                onFailure = { InsightLoadState(loading = false, error = it.message ?: strings.viewingError) },
            )
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.surface,
        shape = MizukiUi.CornerContainer,
        title = { Text(strings.viewingInsights, color = MizukiUi.LabelPrimary, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 600.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(strings.insightsDescription, color = MizukiUi.LabelSecondary, fontSize = 13.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { year-- }, enabled = year > 2020 && !loading) { Text(strings.previousYear, color = if (year > 2020 && !loading) MizukiUi.Blue else MizukiUi.LabelTertiary) }
                    Text(year.toString(), color = MizukiUi.LabelPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    TextButton(onClick = { year++ }, enabled = year < currentYear && !loading) { Text(strings.nextYear, color = if (year < currentYear && !loading) MizukiUi.Blue else MizukiUi.LabelTertiary) }
                }
                if (loading) CircularProgressIndicator(color = MizukiUi.Blue, modifier = Modifier.align(Alignment.CenterHorizontally))
                error?.let {
                    Text(it, color = MizukiUi.Red, fontSize = 13.sp)
                    TextButton(onClick = { refresh++ }) { Text(strings.retry, color = MizukiUi.Blue, fontWeight = FontWeight.SemiBold) }
                }
                stats?.let { data ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        InsightStatCard(Modifier.weight(1f), value = viewingDuration(data.watchSeconds), label = strings.watchedTime)
                        InsightStatCard(Modifier.weight(1f), value = data.episodes.toString(), label = strings.episodesWatched)
                        InsightStatCard(Modifier.weight(1f), value = data.anime.toString(), label = strings.animeWatched)
                    }
                    if (data.watchSeconds <= 0) {
                        Text(strings.noViewingInsights, color = MizukiUi.LabelSecondary, fontSize = 13.sp)
                    } else {
                        InsightSectionLabel(strings.monthlyViewing)
                        val maximum = data.months.maxOfOrNull { it.watchSeconds }?.coerceAtLeast(1.0) ?: 1.0
                        data.months.sortedBy { it.month }.forEach { month ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                InsightValue("${data.year}-${month.month.toString().padStart(2, '0')}", viewingDuration(month.watchSeconds))
                                InsightBar(fraction = (month.watchSeconds / maximum).toFloat().coerceIn(0.02f, 1f))
                            }
                        }
                        if (data.genres.isNotEmpty()) {
                            InsightSectionLabel(strings.favoriteGenres)
                            data.genres.take(8).forEach { InsightValue(it.name, viewingDuration(it.watchSeconds)) }
                        }
                        if (data.topAnime.isNotEmpty()) {
                            InsightSectionLabel(strings.topAnime)
                            data.topAnime.take(10).forEach { InsightValue(it.title, viewingDuration(it.watchSeconds)) }
                        }
                    }
                    data.coverageStartedAt?.let { Text(strings.coverageSince(it.take(10)), color = MizukiUi.LabelTertiary, fontSize = 12.sp) }
                    Text(strings.utcReporting, color = MizukiUi.LabelTertiary, fontSize = 12.sp)
                    if (copied) Text(strings.recapCopied, color = MizukiUi.Green, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {
            stats?.takeIf { it.watchSeconds > 0 }?.let { data ->
                Button(
                    onClick = {
                        val recap = buildString {
                            appendLine("Mizuki · ${data.year}")
                            appendLine("${strings.watchedTime}: ${viewingDuration(data.watchSeconds)}")
                            appendLine("${strings.episodesWatched}: ${data.episodes}")
                            appendLine("${strings.animeWatched}: ${data.anime}")
                            data.topAnime.firstOrNull()?.let { appendLine("${strings.topAnime}: ${it.title}") }
                            append(strings.utcReporting)
                        }
                        clipboard.setText(AnnotatedString(recap))
                        copied = true
                    },
                    shape = MizukiUi.CornerPill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MizukiUi.Blue,
                        contentColor = AppColors.onAccent,
                    ),
                ) { Text(strings.shareRecap, fontWeight = FontWeight.SemiBold) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.close, color = MizukiUi.LabelSecondary) } },
    )
}

private data class InsightLoadState(val stats: ViewingInsights? = null, val loading: Boolean = true, val error: String? = null)

@Composable
private fun InsightStatCard(modifier: Modifier, value: String, label: String) {
    Column(
        modifier.mizukiGlass(shape = MizukiUi.CornerCard).padding(horizontal = 12.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            value,
            color = MizukiUi.LabelPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.3).sp,
        )
        Text(
            label,
            color = MizukiUi.LabelSecondary,
            fontSize = 10.5.sp,
            lineHeight = 13.sp,
            maxLines = 2,
        )
    }
}

@Composable
private fun InsightSectionLabel(text: String) {
    Spacer(Modifier.height(2.dp))
    Text(
        text,
        color = MizukiUi.LabelSecondary,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
private fun InsightBar(fraction: Float) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(MizukiUi.SurfaceInteractive),
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction)
                .fillMaxHeight()
                .clip(RoundedCornerShape(999.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(MizukiUi.Blue, MizukiUi.Blue.copy(alpha = 0.6f)),
                    ),
                ),
        )
    }
}

@Composable
private fun InsightValue(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = MizukiUi.LabelSecondary, fontSize = 13.sp)
        Text(value, color = MizukiUi.LabelPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

internal fun viewingDuration(seconds: Double): String {
    val totalMinutes = if (seconds.isFinite()) (seconds.coerceAtLeast(0.0) / 60.0).toLong() else 0L
    return "${totalMinutes / 60}:${(totalMinutes % 60).toString().padStart(2, '0')}"
}
