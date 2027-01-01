package com.r3ap3redit.anisurgex.screens.schedule

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusProperties
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.composables.icons.lucide.Bookmark
import com.composables.icons.lucide.Calendar
import com.composables.icons.lucide.ChevronUp
import com.composables.icons.lucide.Clock
import com.composables.icons.lucide.LayoutGrid
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Rows3
import com.composables.icons.lucide.Star
import com.r3ap3redit.anisurgex.data.models.ScheduleAnime
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.i18n.resolveDisplayTitle
import com.r3ap3redit.anisurgex.platform.isAndroidTvPlatform
import com.r3ap3redit.anisurgex.screens.home.LocalNavDockLayout
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiButton
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.MizukiPosterGridSkeleton
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.MizukiWindowClass
import com.r3ap3redit.anisurgex.ui.mizukiWindowClass
import com.r3ap3redit.anisurgex.ui.OfflineState
import com.r3ap3redit.anisurgex.ui.WatchlistBottomSheet
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import kotlin.time.Clock

private val DOW_NAMES = arrayOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
private val DOW_SHORT = arrayOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")

private fun dayOfWeek(y: Int, m: Int, d: Int): Int {
    val ay = if (m < 3) y - 1 else y
    val am = if (m < 3) m + 12 else m
    val k = ay % 100
    val j = ay / 100
    return ((d + (13 * (am + 1)) / 5 + k + k / 4 + j / 4 - 2 * j) % 7 + 5) % 7
}

private fun todayString(timezone: String = "UTC"): String {
    val tz = runCatching { TimeZone.of(timezone) }.getOrElse { TimeZone.UTC }
    return Clock.System.now().toLocalDateTime(tz).date.toString()
}

private fun tomorrowString(today: String): String? = runCatching {
    LocalDate.parse(today).plus(DatePeriod(days = 1)).toString()
}.getOrNull()

private fun dateParts(dateStr: String): Triple<Int, Int, Int>? = runCatching {
    val (ys, ms, ds) = dateStr.split("-")
    Triple(ys.toInt(), ms.toInt(), ds.toInt())
}.getOrNull()

private fun formatDateHeader(dateStr: String, today: String): String {
    val (y, m, d) = dateParts(dateStr) ?: return dateStr
    val dow = DOW_NAMES[dayOfWeek(y, m, d)]
    val fmt = "${m.toString().padStart(2, '0')}/${d.toString().padStart(2, '0')}/$y"
    return when (dateStr) {
        today -> "Today • $fmt"
        tomorrowString(today) -> "Tomorrow • $fmt"
        else -> "$dow • $fmt"
    }
}

private fun formatDayChip(dateStr: String, today: String): Pair<String, String> {
    val (y, m, d) = dateParts(dateStr) ?: return dateStr to ""
    val label = when (dateStr) {
        today -> "TODAY"
        tomorrowString(today) -> "TMRW"
        else -> DOW_SHORT[dayOfWeek(y, m, d)]
    }
    return label to d.toString().padStart(2, '0')
}

/** One show+episode that may land as multiple API rows (raw / sub / dub). */
private data class ScheduleReleaseGroup(
    val primary: ScheduleAnime,
    /** Normalized tags in display order: RAW, SUB, DUB. */
    val airTypes: List<String>,
)

private val AIR_TYPE_ORDER = listOf("raw", "sub", "dub")

private fun normalizeAirType(raw: String?): String {
    val t = raw.orEmpty().trim().lowercase()
    return when {
        t.isBlank() -> "raw"
        t.startsWith("raw") -> "raw"
        t.startsWith("sub") || t.contains("softsub") || t == "cc" -> "sub"
        t.startsWith("dub") || t.contains("english") -> "dub"
        else -> t
    }
}

/**
 * Collapse raw/sub/dub rows for the same anime + episode into one card with tags.
 * Prefer SUB (then RAW) as the primary metadata row.
 */
private fun mergeScheduleReleases(episodes: List<ScheduleAnime>): List<ScheduleReleaseGroup> {
    if (episodes.isEmpty()) return emptyList()
    val groups = linkedMapOf<String, MutableList<ScheduleAnime>>()
    for (ep in episodes) {
        val idKey = ep.anilistId?.toString()
            ?: ep.malId?.toString()
            ?: ep.activeSlug.ifBlank { ep.route }
        val key = "$idKey|${ep.displayEpisodeNumber}"
        groups.getOrPut(key) { mutableListOf() }.add(ep)
    }
    return groups.values.map { list ->
        val types = list.map { normalizeAirType(it.airType) }
            .distinct()
            .sortedBy { type ->
                val idx = AIR_TYPE_ORDER.indexOf(type)
                if (idx >= 0) idx else 50
            }
        val primary = list.firstOrNull { normalizeAirType(it.airType) == "sub" }
            ?: list.firstOrNull { normalizeAirType(it.airType) == "raw" }
            ?: list.first()
        ScheduleReleaseGroup(primary = primary, airTypes = types.ifEmpty { listOf("raw") })
    }
}

@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel,
    onAnimeClick: (String) -> Unit,
    onExit: () -> Unit = {},
    contentFocus: FocusRequester? = null,
) {
    val state by viewModel.uiState.collectAsState()
    val reduceMotion = rememberMizukiReduceMotion()
    val isTv = isAndroidTvPlatform
    var watchlistAnime by remember { mutableStateOf<ScheduleAnime?>(null) }
    var isGridView by remember { mutableStateOf(true) }

    val visibleSchedule = remember(
        state.schedule,
        state.myListOnly,
        state.watchlistAnimeIds,
        state.watchlistAnilistIds,
        state.watchlistMalIds,
    ) { viewModel.visibleSchedule() }

    Box(
        Modifier
            .fillMaxSize()
            .background(AppColors.background)
            .then(if (isTv) Modifier else Modifier.statusBarsPadding())
            .then(if (isTv) Modifier.focusGroup() else Modifier),
    ) {
        watchlistAnime?.let { anime ->
            WatchlistBottomSheet(
                currentFolder = null,
                onSelect = { folder ->
                    val selected = watchlistAnime ?: return@WatchlistBottomSheet
                    watchlistAnime = null
                    viewModel.updateWatchlist(selected, folder)
                },
                onDismiss = { watchlistAnime = null },
            )
        }

        when {
            state.isLoading && state.schedule.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        "Schedule",
                        color = AppColors.text,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.9).sp,
                    )
                    MizukiPosterGridSkeleton(rows = 2)
                }
            }

            state.isOffline && state.schedule.isEmpty() -> {
                OfflineState(onRetry = { viewModel.refresh() }, isLoading = state.isLoading)
            }

            state.error != null && state.schedule.isEmpty() -> {
                EmptyScheduleError(
                    reduceMotion = reduceMotion,
                    onRetry = { viewModel.refresh() },
                )
            }

            else -> {
                val today = remember(state.timezone) { todayString(state.timezone) }
                val sortedDates = remember(visibleSchedule) { visibleSchedule.keys.sorted() }
                val visibleDates = remember(sortedDates, today) {
                    if (sortedDates.isEmpty()) listOf(today)
                    else {
                        val todayIdx = sortedDates.indexOf(today).takeIf { it >= 0 }
                            ?: sortedDates.binarySearch(today).let { if (it < 0) -it - 1 else it }.coerceIn(0, sortedDates.lastIndex)
                        val startIdx = (todayIdx - 3).coerceAtLeast(0)
                        val endIdx = (todayIdx + 10).coerceAtMost(sortedDates.size)
                        val slice = sortedDates.subList(startIdx, endIdx)
                        if (slice.isNotEmpty()) slice else sortedDates
                    }
                }
                var selectedDate by remember(visibleDates, today) {
                    mutableStateOf(if (today in visibleDates) today else visibleDates.firstOrNull() ?: today)
                }

                val mergedByDate = remember(visibleSchedule) {
                    visibleSchedule.mapValues { (_, eps) -> mergeScheduleReleases(eps) }
                }
                val selectedReleases = mergedByDate[selectedDate].orEmpty()

                val gridState = rememberLazyGridState()
                val dayRowState = rememberLazyListState()
                val coroutineScope = rememberCoroutineScope()

                LaunchedEffect(visibleDates, selectedDate) {
                    val idx = visibleDates.indexOf(selectedDate)
                    if (idx >= 0) {
                        dayRowState.animateScrollToItem((idx - 1).coerceAtLeast(0))
                    }
                }

                // Remote focus graph (TV)
                val localFilterAll = remember { FocusRequester() }
                val filterAllFocus = contentFocus ?: localFilterAll
                val filterListFocus = remember { FocusRequester() }
                val dayFocuses = remember(visibleDates.size) {
                    List(visibleDates.size.coerceAtLeast(1)) { FocusRequester() }
                }
                val cardFocuses = remember(selectedDate, selectedReleases.size) {
                    List(selectedReleases.size.coerceAtLeast(1)) { FocusRequester() }
                }

                LaunchedEffect(visibleDates, selectedDate, state.isLoading) {
                    if (!isTv) return@LaunchedEffect
                    if (visibleDates.isEmpty()) return@LaunchedEffect
                    delay(160)
                    val selectedIdx = visibleDates.indexOf(selectedDate).takeIf { it >= 0 } ?: 0
                    runCatching {
                        dayFocuses[selectedIdx.coerceIn(0, dayFocuses.lastIndex)].requestFocus()
                    }.onFailure {
                        runCatching { filterAllFocus.requestFocus() }
                    }
                }

                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val windowClass = mizukiWindowClass(maxWidth)
                    val isSmall = windowClass == MizukiWindowClass.Compact
                    val gridColumns = when {
                        !isGridView -> GridCells.Fixed(1)
                        windowClass == MizukiWindowClass.Compact -> GridCells.Fixed(3)
                        windowClass == MizukiWindowClass.Medium -> GridCells.Fixed(4)
                        else -> GridCells.Fixed(6)
                    }
                    val hPadding = when (windowClass) {
                        MizukiWindowClass.Compact -> 14.dp
                        MizukiWindowClass.Medium -> 20.dp
                        MizukiWindowClass.Expanded -> 28.dp
                    }
                    val endPadding = hPadding

                    LazyVerticalGrid(
                        columns = gridColumns,
                        state = gridState,
                        modifier = Modifier.fillMaxSize().focusGroup(),
                        contentPadding = PaddingValues(
                            start = hPadding,
                            end = endPadding,
                            top = if (isTv) 8.dp else 12.dp,
                            bottom = LocalNavDockLayout.current.contentClearance,
                        ),
                        horizontalArrangement = Arrangement.spacedBy(if (isSmall) 12.dp else 16.dp),
                        verticalArrangement = Arrangement.spacedBy(if (isSmall) 14.dp else 20.dp),
                    ) {
                        // 1. Top Header
                        item(span = { GridItemSpan(maxLineSpan) }, key = "header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp, bottom = 4.dp)
                                    .mizukiCardEntrance(index = 0, key = "scheduleHeader", reduceMotion = reduceMotion),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f).padding(end = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        "Schedule",
                                        color = AppColors.text,
                                        fontSize = if (isSmall) 26.sp else 32.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = (-0.8).sp,
                                    )
                                    Text(
                                        "Broadcast calendar & release countdowns",
                                        color = AppColors.textMuted,
                                        fontSize = if (isSmall) 12.5.sp else 13.5.sp,
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    ScheduleViewModeToggle(
                                        isGridView = isGridView,
                                        reduceMotion = reduceMotion,
                                        onSelectGrid = { isGridView = it },
                                    )

                                    ScheduleScopeFilter(
                                        myListOnly = state.myListOnly,
                                        loading = state.isLoadingWatchlist,
                                        reduceMotion = reduceMotion,
                                        onChange = viewModel::setMyListOnly,
                                        allFocus = if (isTv) filterAllFocus else null,
                                        listFocus = if (isTv) filterListFocus else null,
                                        downFocus = if (isTv) dayFocuses.firstOrNull() else null,
                                    )
                                }
                            }
                        }

                        // 2. Day Dock Ribbon
                        item(span = { GridItemSpan(maxLineSpan) }, key = "day_dock_ribbon") {
                            LazyRow(
                                state = dayRowState,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(vertical = 2.dp),
                                modifier = Modifier.focusGroup(),
                            ) {
                                itemsIndexed(visibleDates, key = { _, d -> d }) { index, date ->
                                    ScheduleDayDockChip(
                                        date = date,
                                        today = today,
                                        count = mergedByDate[date].orEmpty().size,
                                        selected = date == selectedDate,
                                        reduceMotion = reduceMotion,
                                        focusRequester = if (isTv) dayFocuses.getOrNull(index) else null,
                                        focusProps = if (isTv) {
                                            {
                                                if (index > 0) left = dayFocuses[index - 1]
                                                if (index < dayFocuses.lastIndex) right = dayFocuses[index + 1]
                                                up = filterAllFocus
                                                down = if (selectedReleases.isNotEmpty()) {
                                                    cardFocuses.first()
                                                } else {
                                                    FocusRequester.Cancel
                                                }
                                            }
                                        } else null,
                                        onClick = {
                                            selectedDate = date
                                            coroutineScope.launch {
                                                gridState.animateScrollToItem(0)
                                            }
                                        },
                                    )
                                }
                            }
                        }

                        // 3. Section Title (Date + Live Indicator)
                        item(span = { GridItemSpan(maxLineSpan) }, key = "date_banner") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        Modifier
                                            .width(3.5.dp)
                                            .height(20.dp)
                                            .squircleBackground(color = AppColors.accent, cornerRadius = 2.dp)
                                            .squircleClip(cornerRadius = 2.dp),
                                    )
                                    Text(
                                        formatDateHeader(selectedDate, today),
                                        color = AppColors.text,
                                        fontSize = if (isSmall) 17.sp else 21.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.4).sp,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .squircleBackground(color = AppColors.surface, cornerRadius = 10.dp)
                                            .squircleClip(cornerRadius = 10.dp)
                                            .padding(horizontal = 11.dp, vertical = 4.dp),
                                    ) {
                                        Text(
                                            "${selectedReleases.size} ${if (selectedReleases.size == 1) "show" else "shows"}",
                                            color = AppColors.textMuted,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }

                                if (selectedDate == today) {
                                    Box(
                                        Modifier
                                            .squircleBackground(color = AppColors.accent.copy(alpha = 0.16f), cornerRadius = 10.dp)
                                            .squircleClip(cornerRadius = 10.dp)
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            Box(
                                                Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(AppColors.accent),
                                            )
                                            Text(
                                                "LIVE AIRING",
                                                color = AppColors.accent,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.8.sp,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 4. Release Cards
                        if (selectedReleases.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }, key = "empty_state") {
                                ScheduleEmptyDayCard(
                                    myListOnly = state.myListOnly,
                                    selectedDate = selectedDate,
                                    reduceMotion = reduceMotion,
                                )
                            }
                        } else if (isGridView) {
                            itemsIndexed(
                                selectedReleases,
                                key = { _, group ->
                                    "$selectedDate-${group.primary.activeSlug}-${group.primary.displayEpisodeNumber}"
                                },
                            ) { index, group ->
                                val cardFr = cardFocuses.getOrNull(index)
                                SchedulePosterCard(
                                    anime = group.primary,
                                    airTypes = group.airTypes,
                                    index = index,
                                    entranceKey = "$selectedDate-grid",
                                    reduceMotion = reduceMotion,
                                    onClick = { onAnimeClick(group.primary.activeSlug) },
                                    onWatchlistClick = { watchlistAnime = group.primary },
                                    focusRequester = if (isTv) cardFr else null,
                                )
                            }
                        } else {
                            itemsIndexed(
                                selectedReleases,
                                span = { _, _ -> GridItemSpan(maxLineSpan) },
                                key = { _, group ->
                                    "row-$selectedDate-${group.primary.activeSlug}-${group.primary.displayEpisodeNumber}"
                                },
                            ) { index, group ->
                                val cardFr = cardFocuses.getOrNull(index)
                                ScheduleTimelineCard(
                                    anime = group.primary,
                                    airTypes = group.airTypes,
                                    index = index,
                                    entranceKey = "$selectedDate-timeline",
                                    reduceMotion = reduceMotion,
                                    onClick = { onAnimeClick(group.primary.activeSlug) },
                                    onWatchlistClick = { watchlistAnime = group.primary },
                                    focusRequester = if (isTv) cardFr else null,
                                )
                            }
                        }

                        if (state.isLoading) {
                            item(span = { GridItemSpan(maxLineSpan) }, key = "schedule_refreshing") {
                                Row(
                                    Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    CircularProgressIndicator(
                                        color = AppColors.accent,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Updating schedule…", color = AppColors.textMuted, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    if (!isTv) {
                        val showScrollTop by remember { derivedStateOf { gridState.firstVisibleItemIndex > 1 } }
                        AnimatedVisibility(
                            visible = showScrollTop,
                            enter = fadeIn(tween(if (reduceMotion) 0 else MizukiOpenUiMotion.FadeEnterMs, easing = MizukiOpenUiMotion.DecelEasing)),
                            exit = fadeOut(tween(if (reduceMotion) 0 else MizukiOpenUiMotion.FadeExitMs, easing = MizukiOpenUiMotion.ExitEasing)),
                            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
                        ) {
                            ScheduleScrollToTopButton(reduceMotion = reduceMotion) {
                                coroutineScope.launch { gridState.animateScrollToItem(0) }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Borderless Miuix squircle segmented toggle for Grid vs Timeline view.
 */
@Composable
private fun ScheduleViewModeToggle(
    isGridView: Boolean,
    reduceMotion: Boolean,
    onSelectGrid: (Boolean) -> Unit,
) {
    val gridInter = remember { MutableInteractionSource() }
    val timelineInter = remember { MutableInteractionSource() }
    val cellWidth = 44.dp
    val indicatorOffset by animateDpAsState(
        targetValue = if (isGridView) 0.dp else cellWidth,
        animationSpec = MizukiOpenUiMotion.dpSpring(reduceMotion),
        label = "scheduleViewModeSlide",
    )
    val gridTint by animateColorAsState(
        targetValue = if (isGridView) AppColors.onAccent else AppColors.textMuted,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "scheduleGridTint",
    )
    val timelineTint by animateColorAsState(
        targetValue = if (!isGridView) AppColors.onAccent else AppColors.textMuted,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "scheduleTimelineTint",
    )

    Box(
        modifier = Modifier
            .height(44.dp)
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 12.dp)
            .squircleClip(cornerRadius = 12.dp)
            .padding(3.dp),
    ) {
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(cellWidth)
                .fillMaxHeight()
                .squircleBackground(color = AppColors.accent, cornerRadius = 9.dp)
                .squircleClip(cornerRadius = 9.dp),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(cellWidth)
                    .fillMaxHeight()
                    .mizukiPressFeedback(gridInter, pressedScale = 0.92f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                    .hoverable(gridInter)
                    .clickable(
                        interactionSource = gridInter,
                        indication = null,
                    ) { onSelectGrid(true) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Lucide.LayoutGrid,
                    contentDescription = "Grid View",
                    tint = gridTint,
                    modifier = Modifier.size(16.dp),
                )
            }
            Box(
                modifier = Modifier
                    .width(cellWidth)
                    .fillMaxHeight()
                    .mizukiPressFeedback(timelineInter, pressedScale = 0.92f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                    .hoverable(timelineInter)
                    .clickable(
                        interactionSource = timelineInter,
                        indication = null,
                    ) { onSelectGrid(false) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Lucide.Rows3,
                    contentDescription = "Timeline View",
                    tint = timelineTint,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

/**
 * Borderless Miuix squircle poster card for Schedule grid mode.
 */
@Composable
private fun SchedulePosterCard(
    anime: ScheduleAnime,
    airTypes: List<String>,
    index: Int,
    entranceKey: Any,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    focusProps: (FocusProperties.() -> Unit)? = null,
) {
    val inter = remember { MutableInteractionSource() }
    val bookmarkInter = remember { MutableInteractionSource() }
    val bookmarkHovered by bookmarkInter.collectIsHoveredAsState()
    val tags = airTypes.map { it.uppercase() }.ifEmpty { listOf(normalizeAirType(anime.airType).uppercase()) }
    val timeText = anime.time.ifBlank { anime.airingStatus.ifBlank { "TBA" } }
    val isLiveAiring = timeText.contains("AM", true) || timeText.contains("PM", true) || timeText.contains(":")

    val bookmarkBg by animateColorAsState(
        targetValue = if (bookmarkHovered) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.14f),
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "schedulePosterBookmarkBg",
    )

    Column(
        modifier = modifier
            .mizukiCardEntrance(index = index, key = entranceKey, reduceMotion = reduceMotion)
            .mizukiPressFeedback(inter, pressedScale = 0.96f, hoveredScale = 1.025f, reduceMotion = reduceMotion)
            .hoverable(inter)
            .tvFocusableClick(
                shape = RoundedCornerShape(MizukiShape.MediaRadius),
                focusRequester = focusRequester,
                focusProps = focusProps,
                interactionSource = inter,
                scaleOnFocus = 1.05f,
                onClick = onClick,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4.4f)
                .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = MizukiShape.MediaRadius)
                .squircleClip(cornerRadius = MizukiShape.MediaRadius),
        ) {
            val url = anime.imageUrl.ifBlank { anime.bannerUrl.orEmpty() }
            if (url.isNotBlank()) {
                AsyncImage(
                    model = url,
                    contentDescription = anime.resolveDisplayTitle(),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Top-Left Episode Badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .squircleBackground(color = Color.Black.copy(alpha = 0.68f), cornerRadius = 7.dp)
                    .squircleClip(cornerRadius = 7.dp)
                    .padding(horizontal = 6.dp, vertical = 2.5.dp),
            ) {
                Text(
                    LocalAppStrings.current.episodeShort(anime.displayEpisodeNumber),
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            // Top-Right Score Pill
            if (anime.averageScore != null && anime.averageScore > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .squircleBackground(color = Color.Black.copy(alpha = 0.72f), cornerRadius = 7.dp)
                        .squircleClip(cornerRadius = 7.dp)
                        .padding(horizontal = 5.5.dp, vertical = 2.5.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(Lucide.Star, null, tint = AppColors.accent, modifier = Modifier.size(10.dp))
                        Text(
                            "${anime.averageScore}%",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // Bottom Airing Time Bar
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.65f),
                                Color.Black.copy(alpha = 0.94f),
                            ),
                        ),
                    )
                    .padding(horizontal = 7.dp, vertical = 6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.5.dp),
                    ) {
                        Icon(
                            Lucide.Clock,
                            null,
                            tint = if (isLiveAiring) AppColors.accent else AppColors.textMuted,
                            modifier = Modifier.size(11.dp),
                        )
                        Text(
                            timeText,
                            color = if (isLiveAiring) Color.White else Color.White.copy(alpha = 0.85f),
                            fontSize = 10.5.sp,
                            fontWeight = if (isLiveAiring) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .mizukiPressFeedback(bookmarkInter, pressedScale = 0.90f, hoveredScale = 1.06f, reduceMotion = reduceMotion)
                            .squircleBackground(color = bookmarkBg, cornerRadius = 8.dp)
                            .squircleClip(cornerRadius = 8.dp)
                            .hoverable(bookmarkInter)
                            .clickable(
                                interactionSource = bookmarkInter,
                                indication = null,
                                onClick = onWatchlistClick,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Lucide.Bookmark, null, tint = Color.White, modifier = Modifier.size(12.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Text(
            anime.resolveDisplayTitle(),
            color = AppColors.text,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(top = 2.dp),
        ) {
            tags.take(2).forEach { tag ->
                ScheduleAirTypePill(tag)
            }

            val format = (anime.type ?: anime.format).ifBlank { "TV" }
            Text(
                format,
                color = AppColors.textDim,
                fontSize = 10.sp,
            )
        }
    }
}

/**
 * Borderless Miuix squircle timeline row card.
 */
@Composable
private fun ScheduleTimelineCard(
    anime: ScheduleAnime,
    airTypes: List<String>,
    index: Int,
    entranceKey: Any,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    focusProps: (FocusProperties.() -> Unit)? = null,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bookmarkInter = remember { MutableInteractionSource() }
    val bookmarkHovered by bookmarkInter.collectIsHoveredAsState()
    val tags = airTypes.map { it.uppercase() }.ifEmpty { listOf(normalizeAirType(anime.airType).uppercase()) }
    val timeText = anime.time.ifBlank { anime.airingStatus.ifBlank { "TBA" } }
    val isLiveAiring = timeText.contains("AM", true) || timeText.contains("PM", true) || timeText.contains(":")

    val cardBg by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "scheduleTimelineCardBg",
    )
    val bookmarkBg by animateColorAsState(
        targetValue = if (bookmarkHovered) AppColors.accent else AppColors.surfaceVariant,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "scheduleTimelineBookmarkBg",
    )
    val bookmarkTint by animateColorAsState(
        targetValue = if (bookmarkHovered) AppColors.onAccent else AppColors.text.copy(alpha = 0.85f),
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "scheduleTimelineBookmarkTint",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .mizukiCardEntrance(index = index, key = entranceKey, reduceMotion = reduceMotion)
            .mizukiPressFeedback(inter, pressedScale = 0.985f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
            .squircleBackground(color = cardBg, cornerRadius = MizukiShape.CardRadius)
            .squircleClip(cornerRadius = MizukiShape.CardRadius)
            .hoverable(inter)
            .tvFocusableClick(
                shape = RoundedCornerShape(MizukiShape.CardRadius),
                focusRequester = focusRequester,
                focusProps = focusProps,
                interactionSource = inter,
                scaleOnFocus = 1.03f,
                onClick = onClick,
            )
            .padding(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 16:9 Thumbnail
            Box(
                Modifier
                    .width(114.dp)
                    .height(68.dp)
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 11.dp)
                    .squircleClip(cornerRadius = 11.dp),
            ) {
                val hero = anime.bannerUrl?.ifBlank { null } ?: anime.imageUrl
                if (hero.isNotBlank()) {
                    AsyncImage(
                        model = hero,
                        contentDescription = anime.resolveDisplayTitle(),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(5.dp)
                        .squircleBackground(color = Color.Black.copy(alpha = 0.68f), cornerRadius = 6.dp)
                        .squircleClip(cornerRadius = 6.dp)
                        .padding(horizontal = 5.5.dp, vertical = 2.dp),
                ) {
                    Text(
                        LocalAppStrings.current.episodeShort(anime.displayEpisodeNumber),
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Middle Info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    anime.resolveDisplayTitle(),
                    color = AppColors.text,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.5.dp),
                    ) {
                        Icon(
                            Lucide.Clock,
                            contentDescription = null,
                            tint = if (isLiveAiring) AppColors.accent else AppColors.textMuted,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            timeText,
                            color = if (isLiveAiring) AppColors.text else AppColors.textMuted,
                            fontSize = 11.5.sp,
                            fontWeight = if (isLiveAiring) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }

                    val format = (anime.type ?: anime.format).ifBlank { "TV" }
                    Text("•", color = AppColors.textDim, fontSize = 10.sp)
                    Text(format, color = AppColors.textMuted, fontSize = 11.sp)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    tags.forEach { tag ->
                        ScheduleAirTypePill(tag)
                    }

                    anime.genres.firstOrNull()?.let { genre ->
                        Text(genre, color = AppColors.textDim, fontSize = 10.5.sp)
                    }
                }
            }

            // Bookmark Action
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .mizukiPressFeedback(bookmarkInter, pressedScale = 0.92f, hoveredScale = 1.05f, reduceMotion = reduceMotion)
                    .squircleBackground(color = bookmarkBg, cornerRadius = 11.dp)
                    .squircleClip(cornerRadius = 11.dp)
                    .hoverable(bookmarkInter)
                    .clickable(
                        interactionSource = bookmarkInter,
                        indication = null,
                        onClick = onWatchlistClick,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Lucide.Bookmark,
                    contentDescription = "Watchlist",
                    tint = bookmarkTint,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

/**
 * Borderless Miuix squircle Day Dock chip.
 */
@Composable
private fun ScheduleDayDockChip(
    date: String,
    today: String,
    count: Int,
    selected: Boolean,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    focusRequester: FocusRequester? = null,
    focusProps: (FocusProperties.() -> Unit)? = null,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val (label, day) = formatDayChip(date, today)
    val isToday = date == today

    val bg by animateColorAsState(
        targetValue = when {
            selected -> AppColors.accent
            hovered -> AppColors.surfaceVariant
            else -> AppColors.surface
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "scheduleDayChipBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) AppColors.onAccent else AppColors.text,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "scheduleDayChipFg",
    )
    val sub by animateColorAsState(
        targetValue = when {
            selected -> AppColors.onAccent.copy(alpha = 0.75f)
            isToday -> AppColors.accent
            else -> AppColors.textMuted
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "scheduleDayChipSub",
    )

    Column(
        modifier = Modifier
            .width(64.dp)
            .mizukiPressFeedback(inter, pressedScale = 0.94f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
            .squircleBackground(color = bg, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .hoverable(inter)
            .tvFocusableClick(
                shape = RoundedCornerShape(16.dp),
                focusRequester = focusRequester,
                focusProps = focusProps,
                interactionSource = inter,
                scaleOnFocus = 1.05f,
                onClick = onClick,
            )
            .padding(vertical = 11.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(label, color = sub, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
        Text(day, color = fg, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            if (isToday && !selected) {
                Box(
                    Modifier
                        .size(4.5.dp)
                        .clip(CircleShape)
                        .background(AppColors.accent),
                )
            }
            Text(
                if (count == 1) "1 show" else "$count shows",
                color = if (selected) AppColors.onAccent.copy(alpha = 0.75f) else AppColors.textDim,
                fontSize = 10.sp,
            )
        }
    }
}

/**
 * Borderless Miuix squircle segmented filter ("All" vs "My List").
 */
@Composable
private fun ScheduleScopeFilter(
    myListOnly: Boolean,
    loading: Boolean,
    reduceMotion: Boolean,
    onChange: (Boolean) -> Unit,
    allFocus: FocusRequester? = null,
    listFocus: FocusRequester? = null,
    downFocus: FocusRequester? = null,
) {
    Row(
        modifier = Modifier
            .height(44.dp)
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 12.dp)
            .squircleClip(cornerRadius = 12.dp)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf(
            Triple(false, "All", allFocus),
            Triple(true, "My List", listFocus),
        ).forEach { (value, label, fr) ->
            val selected = myListOnly == value
            val inter = remember(value) { MutableInteractionSource() }
            val pillBg by animateColorAsState(
                targetValue = if (selected) AppColors.accent else Color.Transparent,
                animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                label = "scheduleScopeBg",
            )
            val pillFg by animateColorAsState(
                targetValue = if (selected) AppColors.onAccent else AppColors.textMuted,
                animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                label = "scheduleScopeFg",
            )
            val tvProps: (FocusProperties.() -> Unit)? =
                if (allFocus != null && listFocus != null) {
                    {
                        if (value) left = allFocus else right = listFocus
                        if (downFocus != null) down = downFocus
                    }
                } else null

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .mizukiPressFeedback(inter, pressedScale = 0.94f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                    .squircleBackground(color = pillBg, cornerRadius = 9.dp)
                    .squircleClip(cornerRadius = 9.dp)
                    .hoverable(inter)
                    .tvFocusableClick(
                        enabled = !loading || !value,
                        shape = RoundedCornerShape(9.dp),
                        focusRequester = fr,
                        focusProps = tvProps,
                        interactionSource = inter,
                        scaleOnFocus = 1.05f,
                        onClick = { onChange(value) },
                    )
                    .padding(horizontal = 13.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    color = pillFg,
                    fontSize = 11.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                )
            }
        }

        if (loading) {
            CircularProgressIndicator(
                color = AppColors.accent,
                strokeWidth = 2.dp,
                modifier = Modifier.padding(horizontal = 6.dp).size(12.dp),
            )
        }
    }
}

/**
 * Borderless tonal air-type badge (RAW / SUB / DUB).
 */
@Composable
private fun ScheduleAirTypePill(tag: String) {
    val upper = tag.uppercase()
    val (bg, fg) = when (upper) {
        "RAW" -> AppColors.surfaceVariant to AppColors.textMuted
        "SUB" -> AppColors.accent.copy(alpha = 0.16f) to AppColors.accent
        "DUB" -> AppColors.surfaceVariant to AppColors.text
        else -> AppColors.surfaceVariant to AppColors.text
    }

    Box(
        modifier = Modifier
            .squircleBackground(color = bg, cornerRadius = 6.dp)
            .squircleClip(cornerRadius = 6.dp)
            .padding(horizontal = 5.dp, vertical = 1.5.dp),
    ) {
        Text(
            upper,
            color = fg,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

@Composable
private fun ScheduleEmptyDayCard(
    myListOnly: Boolean = false,
    selectedDate: String = "",
    reduceMotion: Boolean = false,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 176.dp)
            .mizukiCardEntrance(index = 0, key = "scheduleEmpty-$selectedDate-$myListOnly", reduceMotion = reduceMotion)
            .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.SheetRadius)
            .squircleClip(cornerRadius = MizukiShape.SheetRadius)
            .padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                Modifier
                    .size(52.dp)
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 15.dp)
                    .squircleClip(cornerRadius = 15.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Lucide.Calendar,
                    contentDescription = null,
                    tint = AppColors.textMuted,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                if (myListOnly) "Nothing from My List airs on this day" else "No releases scheduled for this date",
                color = AppColors.text,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Text(
                if (myListOnly) "Switch to 'All' to see every scheduled anime broadcast." else "Select another day from the timeline above.",
                color = AppColors.textMuted,
                fontSize = 12.5.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun EmptyScheduleError(
    reduceMotion: Boolean,
    onRetry: () -> Unit,
) {
    val strings = LocalAppStrings.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .mizukiCardEntrance(index = 0, key = "scheduleError", reduceMotion = reduceMotion)
                .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.SheetRadius)
                .squircleClip(cornerRadius = MizukiShape.SheetRadius)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier
                    .size(56.dp)
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 16.dp)
                    .squircleClip(cornerRadius = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Lucide.Calendar, null, tint = AppColors.textMuted, modifier = Modifier.size(26.dp))
            }
            Text(
                strings.failedToLoadSchedule,
                color = AppColors.text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                "Could not fetch the latest release schedule",
                color = AppColors.textMuted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            MizukiButton(
                label = strings.retry,
                onClick = onRetry,
                height = 42.dp,
            )
        }
    }
}

@Composable
private fun ScheduleScrollToTopButton(
    reduceMotion: Boolean,
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = if (hovered) AppColors.accent else AppColors.surfaceVariant,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "scheduleScrollTopBg",
    )
    val fg by animateColorAsState(
        targetValue = if (hovered) AppColors.onAccent else AppColors.text,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "scheduleScrollTopFg",
    )

    Box(
        Modifier
            .size(44.dp)
            .mizukiPressFeedback(inter, pressedScale = 0.92f, hoveredScale = 1.06f, reduceMotion = reduceMotion)
            .squircleBackground(color = bg, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .hoverable(inter)
            .clickable(
                interactionSource = inter,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Lucide.ChevronUp, null, tint = fg, modifier = Modifier.size(20.dp))
    }
}
