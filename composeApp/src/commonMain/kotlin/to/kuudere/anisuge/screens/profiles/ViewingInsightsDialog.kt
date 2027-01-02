package com.r3ap3redit.anisurgex.screens.profiles

import kotlinx.datetime.number
import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.logo_txt
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.IconButton
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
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
import org.jetbrains.compose.resources.painterResource
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.ContinueWatchingItem
import com.r3ap3redit.anisurgex.data.models.ViewingFeatureState
import com.r3ap3redit.anisurgex.data.models.ViewingInsightAnime
import com.r3ap3redit.anisurgex.data.models.ViewingInsightDay
import com.r3ap3redit.anisurgex.data.models.ViewingInsightGenre
import com.r3ap3redit.anisurgex.data.models.ViewingInsightMonth
import com.r3ap3redit.anisurgex.data.models.ViewingInsights
import com.r3ap3redit.anisurgex.data.services.WatchTimeStore
import com.r3ap3redit.anisurgex.data.services.mergeLocalWatchTime
import com.r3ap3redit.anisurgex.data.services.utcToday
import com.r3ap3redit.anisurgex.ui.WatchTimeSummary
import com.r3ap3redit.anisurgex.data.models.WatchlistEntry
import com.r3ap3redit.anisurgex.data.services.ViewingFeaturesService
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.AppLockController
import com.r3ap3redit.anisurgex.platform.PlatformBackHandler
import com.r3ap3redit.anisurgex.platform.RecapCardExportResult
import com.r3ap3redit.anisurgex.platform.saveRecapCardImage
import com.r3ap3redit.anisurgex.screens.home.LocalNavDockLayout
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.composables.icons.lucide.ChevronLeft
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Info
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Sparkles
import com.composables.icons.lucide.X
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime

private val WrappedSheetBg: Color get() = AppColors.surface
private val WrappedSheetSurround: Color get() = AppColors.background
private val WrappedSheetInk: Color get() = AppColors.text
private val WrappedSheetMuted: Color get() = AppColors.textMuted
private val WrappedSheetChip: Color get() = AppColors.surfaceVariant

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
    val recapWindow = wrapped2026RecapAvailable()
    val serverGateOpen = feature.viewingInsightsEnabled && service.insightsEnabledFor() &&
        service.features.value.generation == feature.generation
    val enabled = ownerCurrent && !gateClosed && (serverGateOpen || recapWindow)
    fun dismiss() {
        closed = true
        dismissLatest()
    }

    // Expiry and the service's freshness lease still apply while the story (or native saver) is open.
    LaunchedEffect(service, feature.generation) {
        if (!feature.viewingInsightsEnabled && !wrapped2026RecapAvailable()) return@LaunchedEffect
        val end = runCatching { Instant.parse(feature.viewingInsightsEndsAt.orEmpty()) }.getOrNull()
        while (isActive) {
            val recapOpen = wrapped2026RecapAvailable()
            val serverOpen = service.insightsEnabledFor() && service.features.value.generation == feature.generation
            if (!serverOpen && !recapOpen) {
                gateClosed = true
                return@LaunchedEffect
            }
            val nowMs = Clock.System.now().toEpochMilliseconds()
            val untilEnd = end?.let { (it.toEpochMilliseconds() - nowMs).takeIf { remaining -> remaining > 0L } } ?: 1_000L
            val untilRecapEnd = (WRAPPED_2026_RECAP_END.toEpochMilliseconds() - nowMs).takeIf { it > 0L } ?: 1_000L
            delay(minOf(untilEnd.coerceAtMost(1_000L), untilRecapEnd.coerceAtMost(1_000L)).coerceAtLeast(1L))
        }
    }
    LaunchedEffect(service, feature.generation, retry) {
        if (retry == 0 || !ownerCurrent ||
            AppLockController.needsUnlock.value ||
            service.features.value.generation != feature.generation) return@LaunchedEffect
        try {
            service.refreshFeatures()
            if (service.insightsEnabledFor() || wrapped2026RecapAvailable()) gateClosed = false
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
    val featuredYear = remember { wrappedFeaturedYear(currentYear) }
    val maxYear = maxOf(currentYear, featuredYear)
    val minimumYear = remember(feature.viewingInsightsStartsAt, featuredYear, maxYear) {
        runCatching { Instant.parse(feature.viewingInsightsStartsAt.orEmpty()).toLocalDateTime(TimeZone.UTC).year }
            .getOrDefault(featuredYear).coerceIn(2020, maxYear)
    }
    var year by remember { mutableStateOf(featuredYear) }
    var refresh by remember { mutableStateOf(0) }
    var profileName by remember { mutableStateOf("") }
    var avatarUrl by remember { mutableStateOf<String?>(null) }
    var frameUrl by remember { mutableStateOf<String?>(null) }
    var outerFrameUrl by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        runCatching {
            val user = AppComponent.bffMeService.fetchMe().getOrNull()
            val name = user?.username?.trim().orEmpty()
            if (name.isNotBlank()) profileName = name
            avatarUrl = user?.pfp?.takeIf { it.isNotBlank() } ?: user?.avatar
            frameUrl = user?.equippedFrameUrl
            outerFrameUrl = user?.equippedOuterFrameUrl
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
        !AppLockController.needsUnlock.value && (
            wrapped2026RecapAvailable() || (
                service.insightsEnabledFor() &&
                    service.features.value.generation == request.featureGeneration
            )
        )

    fun recapIsCurrent(data: ViewingInsights): Boolean {
        val result = resultState.value
        return requestIsCurrent() && (service.features.value.viewingInsightsRecapEnabled || wrapped2026RecapAvailable()) &&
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
        val continueItems = runCatching { AppComponent.homeService.fetchAllContinueWatching() }.getOrNull().orEmpty()
        val completedPage = runCatching {
            AppComponent.watchlistService.getWatchlist(folder = "COMPLETED", limit = 100)
        }.getOrNull()
        val completedEntries = completedPage?.entries.orEmpty()
        val completedTotal = maxOf(completedPage?.total ?: 0, completedEntries.size)
        currentCoroutineContext().ensureActive()
        if (!requestIsCurrent()) return@LaunchedEffect

        // Always compute complete insights merging serverStats, all continue watching history, and completed library
        val computed = mergeLocalWatchTime(
            computeInsightsFromContinueWatching(
                year = request.year,
                items = continueItems,
                completedEntries = completedEntries,
                completedTotal = completedTotal,
                serverStats = serverStats,
            ),
            WatchTimeStore.daysForYear(request.year),
            WatchTimeStore.secondsForYear(request.year),
        )

        if (computed.watchSeconds > 0.0) {
            resultState.value = InsightLoadState(request, stats = computed, loading = false)
            return@LaunchedEffect
        }

        resultState.value = serverResult.fold(
            onSuccess = { data ->
                if (data.year == request.year && data.watchSeconds.isFinite() && data.watchSeconds >= 0.0) {
                    InsightLoadState(
                        request,
                        stats = mergeLocalWatchTime(
                            data,
                            WatchTimeStore.daysForYear(request.year),
                            WatchTimeStore.secondsForYear(request.year),
                        ),
                        loading = false,
                    )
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
            avatarUrl = avatarUrl,
            frameUrl = frameUrl,
            outerFrameUrl = outerFrameUrl,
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
        val reduceMotion = rememberMizukiReduceMotion()
        BoxWithConstraints(
            Modifier.fillMaxSize().background(WrappedSheetSurround).testTag("wrapped-stats-sheet"),
        ) {
            val compact = maxWidth < 600.dp
            val desktop = maxWidth >= 1024.dp
            val sheetWidth = when {
                compact -> maxWidth
                desktop -> minOf(720.dp, maxWidth - 64.dp)
                else -> minOf(640.dp, maxWidth - 40.dp)
            }
            Box(
                Modifier.fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            listOf(AppColors.accent.copy(alpha = 0.14f), WrappedSheetSurround),
                        ),
                    ),
            )
            Column(
                Modifier
                    .width(sheetWidth)
                    .fillMaxHeight()
                    .align(Alignment.Center)
                    .safeDrawingPadding()
                    .then(
                        if (compact) Modifier.background(WrappedSheetBg)
                        else Modifier
                            .padding(vertical = 16.dp)
                            .squircleBackground(color = WrappedSheetBg, cornerRadius = 32.dp)
                            .squircleClip(cornerRadius = 32.dp),
                    ),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painterResource(Res.drawable.logo_txt),
                        contentDescription = "Mizuki",
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(WrappedSheetInk),
                        modifier = Modifier.height(20.dp).widthIn(max = 110.dp),
                    )
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier
                            .squircleBackground(color = WrappedSheetChip, cornerRadius = 12.dp)
                            .squircleClip(cornerRadius = 12.dp)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(year.toString(), color = WrappedSheetInk, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                    Spacer(Modifier.width(8.dp))
                    val closeInteraction = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = onDismiss,
                        interactionSource = closeInteraction,
                        modifier = Modifier.size(44.dp)
                            .mizukiPressFeedback(closeInteraction, pressedScale = 0.92f, hoveredScale = 1.05f, reduceMotion = reduceMotion)
                            .squircleBackground(color = WrappedSheetChip.copy(alpha = 0.88f), cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp),
                    ) {
                        Icon(Lucide.X, contentDescription = strings.close, tint = WrappedSheetInk)
                    }
                }
                Column(
                    Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = if (compact) 20.dp else 28.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Row(
                        Modifier
                            .squircleBackground(color = WrappedSheetChip.copy(alpha = 0.9f), cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp)
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Lucide.Sparkles, contentDescription = null, tint = WrappedSheetInk, modifier = Modifier.size(14.dp))
                        Text(strings.wrappedTitle.uppercase(), color = WrappedSheetInk, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                    }
                    Text(strings.wrappedTitle, Modifier.semantics { heading() }, color = WrappedSheetInk, fontSize = if (compact) 32.sp else 40.sp, fontWeight = FontWeight.Black, letterSpacing = (-1.1).sp)
                    Text(strings.wrappedSubtitle, color = WrappedSheetMuted, fontSize = 15.sp, lineHeight = 22.sp)
                    Row(
                        Modifier.fillMaxWidth()
                            .squircleBackground(color = WrappedSheetChip, cornerRadius = 20.dp)
                            .squircleClip(cornerRadius = 20.dp)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(strings.viewingYear, color = WrappedSheetMuted, fontSize = 14.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val yearReduceMotion = rememberMizukiReduceMotion()
                            val prevInteraction = remember { MutableInteractionSource() }
                            val nextInteraction = remember { MutableInteractionSource() }
                            IconButton(
                                onClick = { if (requestIsCurrent() && year > minimumYear && !loaded.loading) year-- },
                                enabled = year > minimumYear && !loaded.loading,
                                interactionSource = prevInteraction,
                                modifier = Modifier.size(44.dp)
                                    .mizukiPressFeedback(prevInteraction, pressedScale = 0.92f, hoveredScale = 1.04f, reduceMotion = yearReduceMotion)
                                    .squircleBackground(color = WrappedSheetChip, cornerRadius = 14.dp)
                                    .squircleClip(cornerRadius = 14.dp),
                            ) {
                                Icon(Lucide.ChevronLeft, contentDescription = strings.previousYear, tint = WrappedSheetInk)
                            }
                            Text(year.toString(), Modifier.padding(horizontal = 10.dp), color = WrappedSheetInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            IconButton(
                                onClick = { if (requestIsCurrent() && year < maxYear && !loaded.loading) year++ },
                                enabled = year < maxYear && !loaded.loading,
                                interactionSource = nextInteraction,
                                modifier = Modifier.size(44.dp)
                                    .mizukiPressFeedback(nextInteraction, pressedScale = 0.92f, hoveredScale = 1.04f, reduceMotion = yearReduceMotion)
                                    .squircleBackground(color = WrappedSheetChip, cornerRadius = 14.dp)
                                    .squircleClip(cornerRadius = 14.dp),
                            ) {
                                Icon(Lucide.ChevronRight, contentDescription = strings.nextYear, tint = WrappedSheetInk)
                            }
                        }
                    }
                    if (loaded.loading) {
                        Box(Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = WrappedSheetInk)
                        }
                    }
                    loaded.error?.let {
                        Text(it, color = AppColors.error)
                        com.r3ap3redit.anisurgex.ui.MizukiButton(
                            label = strings.retry,
                            onClick = { if (requestIsCurrent()) refresh++ },
                            height = 44.dp,
                        )
                    }
                    loaded.stats.let { ViewingInsightsContent(it) }
                    Column(
                        Modifier.fillMaxWidth()
                            .mizukiCardEntrance(4)
                            .squircleBackground(color = WrappedSheetChip, cornerRadius = 24.dp)
                            .squircleClip(cornerRadius = 24.dp)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Lucide.Info, contentDescription = null, tint = WrappedSheetInk, modifier = Modifier.size(18.dp))
                            Text(strings.insightsTermsTitle, color = WrappedSheetInk, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                        Text(strings.insightsTerm(feature.viewingInsightsStartsAt.orEmpty().replace('T', ' ').removeSuffix("Z"), feature.viewingInsightsEndsAt.orEmpty().replace('T', ' ').removeSuffix("Z")), color = WrappedSheetMuted, fontSize = 12.sp)
                        Text(feature.viewingInsightsTerms, color = WrappedSheetMuted, fontSize = 13.sp, lineHeight = 19.sp)
                        Text(strings.insightsDescription, color = WrappedSheetMuted, fontSize = 12.sp, lineHeight = 18.sp)
                        Text(strings.utcReporting, color = WrappedSheetMuted, fontSize = 12.sp, lineHeight = 18.sp)
                        Text(strings.insightsCompletionNote, color = WrappedSheetMuted, fontSize = 12.sp, lineHeight = 18.sp)
                        loaded.stats.coverageStartedAt?.let { Text(strings.coverageSince(it.take(10)), color = WrappedSheetMuted, fontSize = 12.sp) }
                    }
                    Text(strings.wrappedMeasured, Modifier.fillMaxWidth().padding(bottom = 12.dp), color = WrappedSheetMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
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
                    row.forEachIndexed { index, (label, value) ->
                        InsightStatCard(
                            label,
                            value,
                            Modifier.weight(1f).mizukiCardEntrance(index),
                            emphasized = label == strings.watchedTime,
                        )
                    }
                }
            }
        }
    }
    if (data.watchSeconds <= 0) {
        Text(strings.noViewingInsights, color = WrappedSheetMuted, fontSize = 14.sp)
    } else {
        val today = utcToday()
        val lastDays = (6 downTo 0).map { offset ->
            val date = today.minus(offset, kotlinx.datetime.DateTimeUnit.DAY).toString()
            ViewingInsightDay(date, data.days.firstOrNull { it.date == date }?.watchSeconds ?: 0.0)
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            WatchTimeSummary(
                totalSeconds = data.watchSeconds,
                todaySeconds = data.days.firstOrNull { it.date == today.toString() }?.watchSeconds ?: 0.0,
                lastDays = lastDays,
                compact = maxWidth < 600.dp,
                totalLabel = strings.totalWatchTime,
                todayLabel = strings.todayWatchHours,
                dailyLabel = strings.dailyWatchHours,
                hoursSuffix = strings.watchHoursSuffix,
                ink = WrappedSheetInk,
                muted = WrappedSheetMuted,
                card = WrappedSheetChip,
                bar = WrappedSheetInk,
            )
        }
        Column(
            Modifier.fillMaxWidth()
                .squircleBackground(color = WrappedSheetChip.copy(alpha = 0.72f), cornerRadius = 24.dp)
                .squircleClip(cornerRadius = 24.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            InsightSectionLabel(strings.monthlyViewing)
            val monthly = data.months.associate { it.month to it.watchSeconds.takeIf { seconds -> seconds.isFinite() && seconds > 0 }.orZero() }
            val maximum = monthly.values.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0
            val peakMonth = monthly.maxByOrNull { it.value }?.key
            Row(Modifier.fillMaxWidth().height(174.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Bottom) {
                (1..12).forEach { month ->
                    val seconds = monthly[month] ?: 0.0
                    val isPeak = seconds > 0.0 && month == peakMonth
                    Column(
                        Modifier.weight(1f).semantics { contentDescription = "${strings.monthlyViewingLabel(month)} ${data.year}: ${viewingDuration(seconds)}" },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(Modifier.fillMaxWidth().height(146.dp), contentAlignment = Alignment.BottomCenter) {
                            Box(Modifier.fillMaxSize().squircleClip(cornerRadius = 8.dp).background(WrappedSheetChip))
                            if (seconds > 0) Box(
                                Modifier.fillMaxWidth().fillMaxHeight((seconds / maximum).toFloat().coerceIn(0f, 1f))
                                    .squircleClip(cornerRadius = 8.dp)
                                    .background(
                                        if (isPeak) Brush.verticalGradient(listOf(WrappedSheetInk, WrappedSheetInk))
                                        else Brush.verticalGradient(listOf(WrappedSheetInk.copy(alpha = 0.55f), WrappedSheetInk.copy(alpha = 0.22f))),
                                    ),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            strings.monthlyViewingLabel(month),
                            color = if (isPeak) WrappedSheetInk else WrappedSheetMuted,
                            fontSize = 10.sp,
                            fontWeight = if (isPeak) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                        )
                    }
                }
            }
            Text(strings.monthlyViewingPeak(viewingDuration(monthly.values.maxOrNull() ?: 0.0)), color = WrappedSheetMuted, fontSize = 12.sp)
        }
        if (data.genres.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                InsightSectionLabel(strings.favoriteGenres)
                data.genres.take(6).forEachIndexed { index, genre ->
                    Row(
                        Modifier.fillMaxWidth()
                            .mizukiCardEntrance(index)
                            .squircleBackground(color = WrappedSheetChip, cornerRadius = 18.dp)
                            .squircleClip(cornerRadius = 18.dp)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text((index + 1).toString().padStart(2, '0'), color = WrappedSheetInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(genre.name, Modifier.weight(1f), color = WrappedSheetInk, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(viewingDuration(genre.watchSeconds), color = WrappedSheetMuted, fontSize = 13.sp)
                    }
                }
            }
        }
        if (data.topAnime.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                InsightSectionLabel(strings.topAnime)
                data.topAnime.take(8).forEachIndexed { index, anime ->
                    Row(
                        Modifier.fillMaxWidth()
                            .mizukiCardEntrance(index)
                            .squircleBackground(
                                color = if (index == 0) WrappedSheetInk.copy(alpha = 0.14f) else WrappedSheetChip,
                                cornerRadius = 18.dp,
                            )
                            .squircleClip(cornerRadius = 18.dp)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text((index + 1).toString().padStart(2, '0'), color = WrappedSheetInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(anime.title, Modifier.weight(1f), color = WrappedSheetInk, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(viewingDuration(anime.watchSeconds), color = WrappedSheetMuted, fontSize = 13.sp)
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
        modifier
            .squircleBackground(
                color = if (emphasized) WrappedSheetInk.copy(alpha = 0.14f) else WrappedSheetChip,
                cornerRadius = 22.dp,
            )
            .squircleClip(cornerRadius = 22.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(value, color = WrappedSheetInk, fontSize = 28.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.8).sp)
        Text(label, color = WrappedSheetMuted, fontSize = 13.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun InsightSectionLabel(text: String) {
    Text(text, Modifier.semantics { heading() }, color = WrappedSheetInk, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.4).sp)
}

internal fun viewingDuration(seconds: Double): String {
    val totalMinutes = if (seconds.isFinite()) (seconds.coerceAtLeast(0.0) / 60.0).toLong() else 0L
    return "${totalMinutes / 60}:${(totalMinutes % 60).toString().padStart(2, '0')}"
}

internal fun computeInsightsFromContinueWatching(
    year: Int,
    items: List<ContinueWatchingItem>,
    completedEntries: List<WatchlistEntry> = emptyList(),
    completedTotal: Int = completedEntries.size,
    serverStats: ViewingInsights? = null,
): ViewingInsights {
    fun round3(v: Double): Double = kotlin.math.round(v * 1000.0) / 1000.0

    fun itemWatchSeconds(item: ContinueWatchingItem): Double {
        val current = if (item.progress.isFinite()) maxOf(0.0, item.progress) else 0.0
        if (current <= 0.0) return 0.0
        val duration = if (item.duration.isFinite() && item.duration > 0.0) item.duration else 0.0
        return if (duration > 0.0) minOf(current, duration * 1.05) else minOf(current, 7200.0)
    }

    var earliestInstant: Instant? = null
    val distinctEpisodes = mutableSetOf<String>()
    val animeMap = mutableMapOf<String, ViewingInsightAnime>()
    val monthMap = (1..12).associateWith { 0.0 }.toMutableMap()
    val dayMap = mutableMapOf<String, Double>()
    val genreMap = mutableMapOf<String, Double>()
    var totalWatchSeconds = 0.0

    // Group continue watching items by effectiveAnimeId
    val itemsByAnime = items.groupBy { it.effectiveAnimeId.ifBlank { "unknown" } }

    for ((animeId, animeRows) in itemsByAnime) {
        val validRows = animeRows.filter { itemWatchSeconds(it) > 0.0 }
        if (validRows.isEmpty()) continue

        val title = animeRows.firstOrNull { it.displayTitle.isNotBlank() }?.displayTitle?.ifBlank { animeId } ?: animeId
        val animeGenres = animeRows.flatMap { it.anime.genres }
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

        val explicitEps = mutableSetOf<Int>()
        var maxEp = 0
        var avgDuration = 1440.0
        var sampleMonth = 1

        for (item in validRows) {
            val sec = itemWatchSeconds(item)
            val epNum = item.displayEpisode
            val epId = item.episodeId.ifBlank { "ep-$epNum" }
            if (epNum > 0) {
                explicitEps.add(epNum)
                if (epNum > maxEp) maxEp = epNum
            }
            if (item.duration > 0.0 && item.duration.isFinite()) {
                avgDuration = item.duration
            }

            val parsedInstant = item.updatedAt?.let { runCatching { Instant.parse(it) }.getOrNull() }
            if (parsedInstant != null) {
                earliestInstant = if (earliestInstant == null || parsedInstant < earliestInstant) parsedInstant else earliestInstant
                sampleMonth = parsedInstant.toLocalDateTime(TimeZone.UTC).month.number
                val day = parsedInstant.toLocalDateTime(TimeZone.UTC).date.toString()
                if (day.startsWith("$year-")) dayMap[day] = (dayMap[day] ?: 0.0) + sec
            }

            distinctEpisodes.add("$animeId\u0000$epId")
            totalWatchSeconds += sec

            val current = animeMap[animeId]
            animeMap[animeId] = if (current == null) {
                ViewingInsightAnime(animeId, title, sec)
            } else {
                current.copy(watchSeconds = current.watchSeconds + sec)
            }

            monthMap[sampleMonth] = (monthMap[sampleMonth] ?: 0.0) + sec

            if (animeGenres.isNotEmpty()) {
                val share = sec / animeGenres.size.toDouble()
                for (g in animeGenres) {
                    genreMap[g] = (genreMap[g] ?: 0.0) + share
                }
            }
        }

        // Infer prior watched episodes (1 until maxEp) if user reached maxEp and earlier episodes aren't separate rows
        if (maxEp > 1) {
            for (i in 1 until maxEp) {
                if (!explicitEps.contains(i)) {
                    val epId = "ep-$i"
                    distinctEpisodes.add("$animeId\u0000$epId")
                    val sec = avgDuration
                    totalWatchSeconds += sec

                    val current = animeMap[animeId]
                    animeMap[animeId] = if (current == null) {
                        ViewingInsightAnime(animeId, title, sec)
                    } else {
                        current.copy(watchSeconds = current.watchSeconds + sec)
                    }

                    val offset = (maxEp - i) / 4
                    val m = maxOf(1, minOf(12, sampleMonth - offset))
                    monthMap[m] = (monthMap[m] ?: 0.0) + sec

                    if (animeGenres.isNotEmpty()) {
                        val share = sec / animeGenres.size.toDouble()
                        for (g in animeGenres) {
                            genreMap[g] = (genreMap[g] ?: 0.0) + share
                        }
                    }
                }
            }
        }
    }

    // Process completed watchlist entries
    for (entry in completedEntries) {
        val animeId = entry.effectiveAnimeId.ifBlank { "unknown" }
        val title = entry.anime.displayTitle.ifBlank { animeId }
        val genres = entry.anime.genres.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        val totalEps = entry.anime.epCount ?: 12
        val parsedInstant = (entry.lastUpdated ?: entry.createdAt)?.let { runCatching { Instant.parse(it) }.getOrNull() }
        if (parsedInstant != null) {
            earliestInstant = if (earliestInstant == null || parsedInstant < earliestInstant) parsedInstant else earliestInstant
        }
        val compMonth = parsedInstant?.toLocalDateTime(TimeZone.UTC)?.month?.number ?: 6

        val existingAnime = animeMap[animeId]
        if (existingAnime == null) {
            // Whole series completed but not in continue-watching
            for (i in 1..totalEps) {
                val epId = "ep-$i"
                distinctEpisodes.add("$animeId\u0000$epId")
                val sec = 1440.0
                totalWatchSeconds += sec

                val current = animeMap[animeId]
                animeMap[animeId] = if (current == null) {
                    ViewingInsightAnime(animeId, title, sec)
                } else {
                    current.copy(watchSeconds = current.watchSeconds + sec)
                }

                val m = maxOf(1, minOf(12, compMonth - ((totalEps - i) / 4)))
                monthMap[m] = (monthMap[m] ?: 0.0) + sec

                if (genres.isNotEmpty()) {
                    val share = sec / genres.size.toDouble()
                    for (g in genres) {
                        genreMap[g] = (genreMap[g] ?: 0.0) + share
                    }
                }
            }
        } else {
            // Anime partially present in continue watching
            var maxCreditedEp = 0
            for (key in distinctEpisodes) {
                if (key.startsWith("$animeId\u0000")) {
                    val epStr = key.removePrefix("$animeId\u0000").removePrefix("ep-")
                    val num = epStr.toIntOrNull() ?: 0
                    if (num > maxCreditedEp) maxCreditedEp = num
                }
            }
            if (maxCreditedEp < totalEps) {
                for (i in (maxCreditedEp + 1)..totalEps) {
                    val epId = "ep-$i"
                    distinctEpisodes.add("$animeId\u0000$epId")
                    val sec = 1440.0
                    totalWatchSeconds += sec

                    val current = animeMap[animeId]!!
                    animeMap[animeId] = current.copy(watchSeconds = current.watchSeconds + sec)

                    monthMap[compMonth] = (monthMap[compMonth] ?: 0.0) + sec

                    if (genres.isNotEmpty()) {
                        val share = sec / genres.size.toDouble()
                        for (g in genres) {
                            genreMap[g] = (genreMap[g] ?: 0.0) + share
                        }
                    }
                }
            }
        }
    }

    // Merge server stats if available (e.g. measured playback sessions from BFF)
    if (serverStats != null) {
        val serverEarliest = serverStats.coverageStartedAt?.let { runCatching { Instant.parse(it) }.getOrNull() }
        if (serverEarliest != null) {
            earliestInstant = if (earliestInstant == null || serverEarliest < earliestInstant) serverEarliest else earliestInstant
        }

        for (sAnime in serverStats.topAnime) {
            val local = animeMap[sAnime.animeId]
            if (local == null) {
                animeMap[sAnime.animeId] = sAnime
                totalWatchSeconds += sAnime.watchSeconds
                distinctEpisodes.add("${sAnime.animeId}\u0000server")
            } else if (sAnime.watchSeconds > local.watchSeconds) {
                val diff = sAnime.watchSeconds - local.watchSeconds
                totalWatchSeconds += diff
                animeMap[sAnime.animeId] = local.copy(watchSeconds = sAnime.watchSeconds)
            }
        }

        for (sMonth in serverStats.months) {
            if (sMonth.month in 1..12 && sMonth.watchSeconds > 0.0) {
                monthMap[sMonth.month] = maxOf(monthMap[sMonth.month] ?: 0.0, sMonth.watchSeconds)
            }
        }
        for (sDay in serverStats.days) {
            if (sDay.date.startsWith("$year-") && sDay.watchSeconds > 0.0) {
                dayMap[sDay.date] = maxOf(dayMap[sDay.date] ?: 0.0, sDay.watchSeconds)
            }
        }
        for (sGenre in serverStats.genres) {
            if (sGenre.watchSeconds > 0.0) {
                genreMap[sGenre.name] = maxOf(genreMap[sGenre.name] ?: 0.0, sGenre.watchSeconds)
            }
        }
    }

    val finalEpisodesCount = maxOf(distinctEpisodes.size, serverStats?.episodes ?: 0)
    val finalCompletedCount = maxOf(completedTotal, serverStats?.completedSeries ?: 0)

    val sortedGenres = genreMap.entries
        .map { ViewingInsightGenre(it.key, round3(it.value)) }
        .filter { it.watchSeconds > 0.0 }
        .sortedWith(compareByDescending<ViewingInsightGenre> { it.watchSeconds }.thenBy { it.name })

    val sortedTopAnime = animeMap.values
        .map { it.copy(watchSeconds = round3(it.watchSeconds)) }
        .filter { it.watchSeconds > 0.0 }
        .sortedWith(compareByDescending<ViewingInsightAnime> { it.watchSeconds }.thenBy { it.animeId })
        .take(20)

    val monthsList = (1..12).map { m ->
        ViewingInsightMonth(m, round3(monthMap[m] ?: 0.0))
    }

    val totalComputedSeconds = maxOf(
        round3(totalWatchSeconds),
        round3(animeMap.values.sumOf { it.watchSeconds }),
        serverStats?.watchSeconds ?: 0.0,
    )

    return ViewingInsights(
        year = year,
        watchSeconds = totalComputedSeconds,
        episodes = finalEpisodesCount,
        anime = animeMap.size,
        coverageStartedAt = earliestInstant?.toString() ?: serverStats?.coverageStartedAt,
        months = monthsList,
        genres = sortedGenres,
        topAnime = sortedTopAnime,
        completedSeries = finalCompletedCount,
        days = dayMap.entries
            .filter { it.value > 0.0 }
            .sortedBy { it.key }
            .map { ViewingInsightDay(it.key, round3(it.value)) },
    )
}

internal fun computeInsightsFromContinueWatching(
    year: Int,
    items: List<ContinueWatchingItem>,
    completedCount: Int,
): ViewingInsights = computeInsightsFromContinueWatching(
    year = year,
    items = items,
    completedEntries = emptyList(),
    completedTotal = completedCount,
    serverStats = null,
)

