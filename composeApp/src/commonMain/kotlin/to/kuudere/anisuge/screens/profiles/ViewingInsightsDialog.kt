package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.ContinueWatchingItem
import com.r3ap3redit.anisurgex.data.models.ViewingFeatureState
import com.r3ap3redit.anisurgex.data.models.ViewingInsightAnime
import com.r3ap3redit.anisurgex.data.models.ViewingInsightGenre
import com.r3ap3redit.anisurgex.data.models.ViewingInsightMonth
import com.r3ap3redit.anisurgex.data.models.ViewingInsights
import com.r3ap3redit.anisurgex.data.services.ViewingFeaturesService
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.AppLockController
import com.r3ap3redit.anisurgex.platform.PlatformBackHandler
import com.r3ap3redit.anisurgex.platform.RecapCardExportResult
import com.r3ap3redit.anisurgex.platform.saveRecapCardImage
import com.r3ap3redit.anisurgex.screens.watch.mizukiGlass
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.theme.MizukiUi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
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
    val feature by service.features.collectAsState()
    val uploadStatus by service.viewingUploadStatus.collectAsState()
    val appLocked by AppLockController.needsUnlock.collectAsState()
    val dismissLatest by rememberUpdatedState(onDismiss)
    var gateClosed by remember(service, feature.generation) { mutableStateOf(false) }
    var retry by remember(service, feature.generation) { mutableStateOf(0) }
    var retrying by remember(service, feature.generation) { mutableStateOf(false) }
    var closed by remember { mutableStateOf(false) }
    val ownerCurrent = !closed && !appLocked
    val enabled = ownerCurrent && !gateClosed &&
        feature.viewingInsightsEnabled && service.insightsEnabledFor() &&
        service.features.value.generation == feature.generation
    fun dismiss() {
        closed = true
        dismissLatest()
    }

    // Expiry and the service's freshness lease still apply while the story (or native saver) is open.
    LaunchedEffect(service, feature.generation) {
        if (!feature.viewingInsightsEnabled) return@LaunchedEffect
        val end = runCatching { Instant.parse(feature.viewingInsightsEndsAt.orEmpty()) }.getOrNull()
        while (isActive) {
            if (!service.insightsEnabledFor() || service.features.value.generation != feature.generation) {
                gateClosed = true
                return@LaunchedEffect
            }
            val untilEnd = end?.let { it.toEpochMilliseconds() - Clock.System.now().toEpochMilliseconds() } ?: 0L
            delay(untilEnd.coerceIn(1L, 1_000L))
        }
    }
    LaunchedEffect(service, feature.generation, retry) {
        if (retry == 0 || !ownerCurrent ||
            AppLockController.needsUnlock.value ||
            service.features.value.generation != feature.generation) return@LaunchedEffect
        try {
            service.refreshFeatures()
            if (service.insightsEnabledFor()) gateClosed = false
        } finally {
            retrying = false
        }
    }
    LaunchedEffect(ownerCurrent) { if (!ownerCurrent && !closed) dismissLatest() }
    if (!ownerCurrent) return

    if (!enabled) {
        // Fail closed without turning an expired or failed report into a zero-filled recap.
        WrappedAvailabilityDialog(
            loading = retrying || feature.loading,
            error = if (feature.error != null) strings.viewingError else strings.insightsDisabled,
            coverageStartedAt = null,
            onRetry = {
                if (!retrying && !feature.loading && !closed && !AppLockController.needsUnlock.value &&
                    service.features.value.generation == feature.generation) {
                    retrying = true
                    retry++
                }
            },
            onDismiss = ::dismiss,
            deliveryStatus = viewingUploadStatusText(uploadStatus, strings),
        )
        return
    }

    // Remove all private state before rendering a new terms/period generation.
    key(service, feature.generation) {
        ViewingInsightsSession(feature, ::dismiss, service)
    }
}

@Composable
private fun ViewingInsightsSession(
    feature: ViewingFeatureState,
    onDismiss: () -> Unit,
    service: ViewingFeaturesService,
) {
    val strings = LocalAppStrings.current.viewing
    val currentYear = remember { Clock.System.now().toLocalDateTime(TimeZone.UTC).year }
    val minimumYear = remember(feature.viewingInsightsStartsAt) {
        runCatching { Instant.parse(feature.viewingInsightsStartsAt.orEmpty()).toLocalDateTime(TimeZone.UTC).year }
            .getOrDefault(currentYear).coerceIn(2020, currentYear)
    }
    var year by remember { mutableStateOf(currentYear) }
    var refresh by remember { mutableStateOf(0) }
    var profileName by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        runCatching {
            val user = AppComponent.bffMeService.fetchMe().getOrNull()
            val name = user?.username?.trim().orEmpty()
            if (name.isNotBlank()) {
                profileName = name
            }
        }
    }

    val request = remember(feature.generation, year, refresh) {
        InsightRequest(feature.generation, year, refresh)
    }
    val requestActive = remember(request) { MutableStateFlow(true) }
    val resultState = remember(request) { MutableStateFlow(InsightLoadState(request)) }
    val observed by resultState.collectAsState()
    val uploadStatus by service.viewingUploadStatus.collectAsState()

    DisposableEffect(request) {
        onDispose {
            requestActive.value = false
            resultState.value = InsightLoadState(request, loading = false)
        }
    }
    fun requestIsCurrent(): Boolean = requestActive.value && year == request.year && refresh == request.refresh &&
        !AppLockController.needsUnlock.value && service.insightsEnabledFor() &&
        service.features.value.generation == request.featureGeneration

    fun recapIsCurrent(data: ViewingInsights): Boolean {
        val result = resultState.value
        return requestIsCurrent() && service.features.value.viewingInsightsRecapEnabled &&
            result.request == request && !result.loading && result.error == null && result.stats === data &&
            data.year == request.year && data.watchSeconds.isFinite() && data.watchSeconds > 0.0
    }

    val refreshAfterDelivery by rememberUpdatedState<() -> Unit>({
        val current = resultState.value
        if (requestIsCurrent() && (current.stats?.watchSeconds ?: 0.0) <= 0.0) refresh++
    })
    LaunchedEffect(service, feature.generation) {
        service.insightsUpdates.collect { refreshAfterDelivery() }
    }

    // Keep this effect mounted in BOTH views. Opening/closing the story must not restart the request.
    LaunchedEffect(request) {
        if (!requestIsCurrent()) return@LaunchedEffect
        val serverResult = service.getInsights(request.year)
        currentCoroutineContext().ensureActive()
        if (!requestIsCurrent()) {
            resultState.value = InsightLoadState(request, loading = false)
            return@LaunchedEffect
        }

        val serverStats = serverResult.getOrNull()
        if (serverStats != null && serverStats.year == request.year && serverStats.watchSeconds > 0.0) {
            resultState.value = InsightLoadState(request, stats = serverStats, loading = false)
            return@LaunchedEffect
        }

        // When server stats return 0 watchSeconds or error, fallback to calculate from continue watching entries in DB
        val continueItems = runCatching { AppComponent.homeService.fetchAllContinueWatching() }.getOrNull().orEmpty()
        currentCoroutineContext().ensureActive()
        if (!requestIsCurrent()) return@LaunchedEffect

        if (continueItems.isNotEmpty()) {
            val completedCount = runCatching {
                AppComponent.watchlistService.getWatchlist(folder = "COMPLETED", limit = 1)?.total ?: 0
            }.getOrDefault(0)
            val computed = computeInsightsFromContinueWatching(request.year, continueItems, completedCount)
            if (computed.watchSeconds > 0.0) {
                resultState.value = InsightLoadState(request, stats = computed, loading = false)
                return@LaunchedEffect
            }
        }

        resultState.value = serverResult.fold(
            onSuccess = { data ->
                if (data.year == request.year && data.watchSeconds.isFinite() && data.watchSeconds >= 0.0) {
                    InsightLoadState(request, stats = data, loading = false)
                } else {
                    InsightLoadState(request, loading = false, error = strings.viewingError)
                }
            },
            onFailure = { InsightLoadState(request, loading = false, error = it.message ?: strings.viewingError) },
        )
    }

    // collectAsState can retain its previous value until its new collector starts. Never display it.
    val loaded = observed.takeIf { it.request == request && requestIsCurrent() } ?: InsightLoadState(request)
    val recapData = loaded.stats?.takeIf(::recapIsCurrent)
    if (loaded.loading || loaded.error != null || loaded.stats?.watchSeconds?.let { it <= 0.0 } != false) {
        WrappedAvailabilityDialog(
            loading = loaded.loading,
            error = loaded.error,
            coverageStartedAt = loaded.stats?.coverageStartedAt,
            onRetry = { if (requestIsCurrent()) refresh++ },
            onDismiss = onDismiss,
            deliveryStatus = viewingUploadStatusText(uploadStatus, strings),
        )
        return
    }
    if (recapData != null) {
        WrappedStoryDialog(
            data = recapData,
            profileName = profileName,
            onDismiss = onDismiss,
            onSaveCard = { bitmap ->
                currentCoroutineContext().ensureActive()
                if (!recapIsCurrent(recapData)) {
                    RecapCardExportResult.Unauthorized
                } else {
                    val result = saveRecapCardImage(bitmap, "mizuki-wrapped-${request.year}") { recapIsCurrent(recapData) }
                    currentCoroutineContext().ensureActive()
                    if (recapIsCurrent(recapData)) result else RecapCardExportResult.Unauthorized
                }
            },
            isAuthorized = { recapIsCurrent(recapData) },
            terms = feature.viewingInsightsTerms,
            reportingPeriod = strings.insightsTerm(feature.viewingInsightsStartsAt.orEmpty(), feature.viewingInsightsEndsAt.orEmpty()),
        )
        return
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
                            IconButton(onClick = { if (requestIsCurrent() && year > minimumYear && !loaded.loading) year-- }, enabled = year > minimumYear && !loaded.loading) {
                                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = strings.previousYear)
                            }
                            Text(year.toString(), color = MizukiUi.LabelPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { if (requestIsCurrent() && year < currentYear && !loaded.loading) year++ }, enabled = year < currentYear && !loaded.loading) {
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
                        OutlinedButton(onClick = { if (requestIsCurrent()) refresh++ }) { Text(strings.retry) }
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
                }
            }
        }
    }
}

internal fun viewingUploadStatusText(
    status: com.r3ap3redit.anisurgex.data.services.ViewingUploadStatus?,
    strings: com.r3ap3redit.anisurgex.i18n.ViewingStrings,
): String? = when {
    status == null -> null
    status.uploading -> strings.wrappedUploading
    status.failureCode != null -> strings.wrappedUploadFailed(listOfNotNull(status.httpStatus?.toString(), status.failureCode).joinToString(" · "))
    status.acceptedEvents == 0 -> strings.wrappedUploadNotAccepted
    (status.acceptedEvents ?: 0) > 0 -> strings.wrappedUploadAccepted
    else -> null
}

private data class InsightRequest(val featureGeneration: Long, val year: Int, val refresh: Int)

private data class InsightLoadState(
    val request: InsightRequest,
    val stats: ViewingInsights? = null,
    val loading: Boolean = true,
    val error: String? = null,
)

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

internal fun computeInsightsFromContinueWatching(
    year: Int,
    items: List<ContinueWatchingItem>,
    completedCount: Int = 0,
): ViewingInsights {
    fun itemWatchSeconds(item: ContinueWatchingItem): Double {
        val current = if (item.progress.isFinite()) maxOf(0.0, item.progress) else 0.0
        if (current <= 0.0) return 0.0
        val duration = if (item.duration.isFinite() && item.duration > 0.0) item.duration else 0.0
        return if (duration > 0.0) minOf(current, duration * 1.05) else minOf(current, 7200.0)
    }

    val validItems = items.filter { itemWatchSeconds(it) > 0.0 }
    if (validItems.isEmpty()) {
        return ViewingInsights(
            year = year,
            watchSeconds = 0.0,
            episodes = 0,
            anime = 0,
            coverageStartedAt = null,
            months = (1..12).map { ViewingInsightMonth(it, 0.0) },
            genres = emptyList(),
            topAnime = emptyList(),
            completedSeries = completedCount,
        )
    }

    // Try items that fall in the requested year first; if none match the year, adapt all valid items to the year
    val itemsInYear = validItems.filter { item ->
        val parsed = item.updatedAt?.let { runCatching { Instant.parse(it) }.getOrNull() }
        parsed == null || parsed.toLocalDateTime(TimeZone.UTC).year == year
    }
    val rows = if (itemsInYear.isNotEmpty()) itemsInYear else validItems

    var earliestInstant: Instant? = null
    val distinctEpisodes = mutableSetOf<String>()
    val animeMap = mutableMapOf<String, ViewingInsightAnime>()
    val monthMap = (1..12).associateWith { 0.0 }.toMutableMap()
    val genreMap = mutableMapOf<String, Double>()
    var totalWatchSeconds = 0.0

    for (item in rows) {
        val sec = itemWatchSeconds(item)
        if (sec <= 0.0) continue

        val parsedInstant = item.updatedAt?.let { runCatching { Instant.parse(it) }.getOrNull() }
        if (parsedInstant != null) {
            earliestInstant = if (earliestInstant == null || parsedInstant < earliestInstant) parsedInstant else earliestInstant
        }
        val month = parsedInstant?.toLocalDateTime(TimeZone.UTC)?.monthNumber ?: 1

        val animeId = item.effectiveAnimeId.ifBlank { "unknown" }
        val epId = item.episodeId.ifBlank { item.displayEpisode.toString() }
        val title = item.displayTitle.ifBlank { item.anime.title.displayTitle }.ifBlank { animeId }

        distinctEpisodes.add("$animeId\u0000$epId")
        totalWatchSeconds += sec

        val currentAnime = animeMap[animeId]
        if (currentAnime == null) {
            animeMap[animeId] = ViewingInsightAnime(animeId, title, sec)
        } else {
            animeMap[animeId] = currentAnime.copy(watchSeconds = currentAnime.watchSeconds + sec)
        }

        monthMap[month] = (monthMap[month] ?: 0.0) + sec

        val genres = item.anime.genres.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (genres.isNotEmpty()) {
            val share = sec / genres.size.toDouble()
            for (g in genres) {
                genreMap[g] = (genreMap[g] ?: 0.0) + share
            }
        }
    }

    fun round3(v: Double): Double = kotlin.math.round(v * 1000.0) / 1000.0

    val sortedGenres = genreMap.entries
        .map { ViewingInsightGenre(it.key, round3(it.value)) }
        .sortedWith(compareByDescending<ViewingInsightGenre> { it.watchSeconds }.thenBy { it.name })

    val sortedTopAnime = animeMap.values
        .map { it.copy(watchSeconds = round3(it.watchSeconds)) }
        .sortedWith(compareByDescending<ViewingInsightAnime> { it.watchSeconds }.thenBy { it.animeId })
        .take(20)

    val monthsList = (1..12).map { m ->
        ViewingInsightMonth(m, round3(monthMap[m] ?: 0.0))
    }

    return ViewingInsights(
        year = year,
        watchSeconds = round3(totalWatchSeconds),
        episodes = distinctEpisodes.size,
        anime = animeMap.size,
        coverageStartedAt = earliestInstant?.toString(),
        months = monthsList,
        genres = sortedGenres,
        topAnime = sortedTopAnime,
        completedSeries = completedCount,
    )
}

