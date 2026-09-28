package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.ViewingInsights
import com.r3ap3redit.anisurgex.data.services.ViewingFeaturesService
import com.r3ap3redit.anisurgex.data.services.ViewingProfileContext
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.theme.AppColors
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
            stats = null
            onDismiss()
        }
    }
    if (!enabled) return

    LaunchedEffect(year, refresh, expected) {
        stats = null
        error = null
        copied = false
        loading = true
        val result = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            service.getInsights(year, expected)
        }
        println("[ViewingInsights] request completed: ${result.isSuccess}")
        result.fold(
            onSuccess = { if (ViewingProfileContext.isCurrent(expected!!)) stats = it },
            onFailure = { error = it.message ?: strings.viewingError },
        )
        loading = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.viewingInsights) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 600.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(strings.insightsDescription, color = AppColors.textMuted)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { year-- }, enabled = year > 2020 && !loading) { Text(strings.previousYear) }
                    Text(year.toString(), fontWeight = FontWeight.Bold)
                    TextButton(onClick = { year++ }, enabled = year < currentYear && !loading) { Text(strings.nextYear) }
                }
                if (loading) CircularProgressIndicator()
                error?.let {
                    Text(it, color = AppColors.accent)
                    OutlinedButton(onClick = { refresh++ }) { Text(strings.retry) }
                }
                stats?.let { data ->
                    InsightValue(strings.watchedTime, viewingDuration(data.watchSeconds))
                    InsightValue(strings.episodesWatched, data.episodes.toString())
                    InsightValue(strings.animeWatched, data.anime.toString())
                    if (data.watchSeconds <= 0) {
                        Text(strings.noViewingInsights, color = AppColors.textMuted)
                    } else {
                        Text(strings.monthlyViewing, fontWeight = FontWeight.SemiBold)
                        val maximum = data.months.maxOfOrNull { it.watchSeconds }?.coerceAtLeast(1.0) ?: 1.0
                        data.months.sortedBy { it.month }.forEach { month ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                InsightValue("${data.year}-${month.month.toString().padStart(2, '0')}", viewingDuration(month.watchSeconds))
                                LinearProgressIndicator(
                                    progress = { (month.watchSeconds / maximum).toFloat().coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                        if (data.genres.isNotEmpty()) {
                            Text(strings.favoriteGenres, fontWeight = FontWeight.SemiBold)
                            data.genres.take(8).forEach { InsightValue(it.name, viewingDuration(it.watchSeconds)) }
                        }
                        if (data.topAnime.isNotEmpty()) {
                            Text(strings.topAnime, fontWeight = FontWeight.SemiBold)
                            data.topAnime.take(10).forEach { InsightValue(it.title, viewingDuration(it.watchSeconds)) }
                        }
                    }
                    data.coverageStartedAt?.let { Text(strings.coverageSince(it.take(10)), color = AppColors.textMuted) }
                    Text(strings.utcReporting, color = AppColors.textMuted)
                    if (copied) Text(strings.recapCopied, color = AppColors.accent)
                }
            }
        },
        confirmButton = {
            stats?.takeIf { it.watchSeconds > 0 }?.let { data ->
                Button(onClick = {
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
                }) { Text(strings.shareRecap) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.close) } },
    )
}

@Composable
private fun InsightValue(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}

internal fun viewingDuration(seconds: Double): String {
    val totalMinutes = if (seconds.isFinite()) (seconds.coerceAtLeast(0.0) / 60.0).toLong() else 0L
    return "${totalMinutes / 60}:${(totalMinutes % 60).toString().padStart(2, '0')}"
}
