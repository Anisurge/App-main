package com.r3ap3redit.anisurgex.screens.schedule

import com.r3ap3redit.anisurgex.ui.MizukiSquircleShape
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.r3ap3redit.anisurgex.ui.OfflineState
import com.r3ap3redit.anisurgex.ui.WatchlistBottomSheet
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.mizukiWindowClass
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

private data class ScheduleReleaseGroup(
    val primary: ScheduleAnime,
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
    embeddedInHome: Boolean = false,
) {
    val state by viewModel.uiState.collectAsState()
    val reduceMotion = rememberMizukiReduceMotion()
    val isTv = isAndroidTvPlatform
    var watchlistAnime by remember { mutableStateOf<ScheduleAnime?>(null) }
    var isGridView by rememberSaveable { mutableStateOf(true) }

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
            .then(if (isTv || embeddedInHome) Modifier else Modifier.statusBarsPadding())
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
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-1.1).sp,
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
                val dayRailState = rememberLazyListState()
                val coroutineScope = rememberCoroutineScope()

                LaunchedEffect(visibleDates, selectedDate) {
                    val idx = visibleDates.indexOf(selectedDate)
                    if (idx >= 0) {
                        dayRowState.animateScrollToItem((idx - 1).coerceAtLeast(0))
                        dayRailState.animateScrollToItem((idx - 1).coerceAtLeast(0))
                    }
                }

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
                    val splitRail = windowClass == MizukiWindowClass.Expanded && !isTv
                    val useTimeline = !isGridView
                    val gridColumns = when {
                        useTimeline -> GridCells.Fixed(1)
                        windowClass == MizukiWindowClass.Compact -> GridCells.Fixed(3)
                        windowClass == MizukiWindowClass.Medium -> GridCells.Fixed(4)
                        else -> GridCells.Fixed(5)
                    }
                    val hPadding = when (windowClass) {
                        MizukiWindowClass.Compact -> 16.dp
                        MizukiWindowClass.Medium -> 22.dp
                        MizukiWindowClass.Expanded -> 24.dp
                    }

                    Row(Modifier.fillMaxSize()) {
                        if (splitRail) {
                            ScheduleDayRail(
                                dates = visibleDates,
                                today = today,
                                selectedDate = selectedDate,
                                counts = visibleDates.associateWith { mergedByDate[it].orEmpty().size },
                                listState = dayRailState,
                                reduceMotion = reduceMotion,
                                onSelect = { date ->
                                    selectedDate = date
                                    coroutineScope.launch { gridState.animateScrollToItem(0) }
                                },
                            )
                        }

                        Box(Modifier.weight(1f).fillMaxHeight()) {
                            LazyVerticalGrid(
                                columns = gridColumns,
                                state = gridState,
                                modifier = Modifier.fillMaxSize().focusGroup(),
                                contentPadding = PaddingValues(
                                    start = hPadding,
                                    end = hPadding,
                                    top = if (isTv) 8.dp else 10.dp,
                                    bottom = LocalNavDockLayout.current.contentClearance,
                                ),
                                horizontalArrangement = Arrangement.spacedBy(if (isSmall) 12.dp else 16.dp),
                                verticalArrangement = Arrangement.spacedBy(if (isSmall) 12.dp else 16.dp),
                            ) {
                                item(span = { GridItemSpan(maxLineSpan) }, key = "header") {
                                    ScheduleMasthead(
                                        isSmall = isSmall,
                                        isGridView = isGridView,
                                        myListOnly = state.myListOnly,
                                        loading = state.isLoadingWatchlist,
                                        reduceMotion = reduceMotion,
                                        isTv = isTv,
                                        filterAllFocus = filterAllFocus,
                                        filterListFocus = filterListFocus,
                                        dayFocus = dayFocuses.firstOrNull(),
                                        onSelectGrid = { isGridView = it },
                                        onScopeChange = viewModel::setMyListOnly,
                                    )
                                }

                                if (!splitRail) {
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
                                }

                                item(span = { GridItemSpan(maxLineSpan) }, key = "date_banner") {
                                    ScheduleDateBanner(
                                        selectedDate = selectedDate,
                                        today = today,
                                        count = selectedReleases.size,
                                        isSmall = isSmall,
                                    )
                                }

                                if (selectedReleases.isEmpty()) {
                                    item(span = { GridItemSpan(maxLineSpan) }, key = "empty_state") {
                                        ScheduleEmptyDayCard(
                                            myListOnly = state.myListOnly,
                                            selectedDate = selectedDate,
                                            reduceMotion = reduceMotion,
                                        )
                                    }
                                } else {
                                    if (!useTimeline && selectedReleases.isNotEmpty()) {
                                        item(span = { GridItemSpan(maxLineSpan) }, key = "next-up-$selectedDate") {
                                            val first = selectedReleases.first()
                                            ScheduleNextUpHero(
                                                group = first,
                                                reduceMotion = reduceMotion,
                                                onClick = { onAnimeClick(first.primary.activeSlug) },
                                                onWatchlistClick = { watchlistAnime = first.primary },
                                                focusRequester = if (isTv) cardFocuses.firstOrNull() else null,
                                            )
                                        }
                                    }

                                    val rest = if (!useTimeline) selectedReleases.drop(1) else selectedReleases
                                    if (useTimeline) {
                                        itemsIndexed(
                                            rest,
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
                                    } else {
                                        itemsIndexed(
                                            rest,
                                            key = { _, group ->
                                                "$selectedDate-${group.primary.activeSlug}-${group.primary.displayEpisodeNumber}"
                                            },
                                        ) { index, group ->
                                            val cardFr = cardFocuses.getOrNull(index + 1)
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
                                if (showScrollTop) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(end = 20.dp, bottom = LocalNavDockLayout.current.contentClearance),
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
        }
    }
}

@Composable
private fun ScheduleMasthead(
    isSmall: Boolean,
    isGridView: Boolean,
    myListOnly: Boolean,
    loading: Boolean,
    reduceMotion: Boolean,
    isTv: Boolean,
    filterAllFocus: FocusRequester,
    filterListFocus: FocusRequester,
    dayFocus: FocusRequester?,
    onSelectGrid: (Boolean) -> Unit,
    onScopeChange: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 4.dp)
            .mizukiCardEntrance(index = 0, key = "scheduleHeader", reduceMotion = reduceMotion),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "AIRING BOARD",
                    color = AppColors.accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                )
                Text(
                    "Schedule",
                    color = AppColors.text,
                    fontSize = if (isSmall) 30.sp else 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-1.1).sp,
                )
                Text(
                    "Pick a day, then jump into the next drop",
                    color = AppColors.textMuted,
                    fontSize = if (isSmall) 12.5.sp else 13.5.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (!isSmall) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    ScheduleViewModeToggle(isGridView, reduceMotion, onSelectGrid)
                    ScheduleScopeFilter(
                        myListOnly = myListOnly,
                        loading = loading,
                        reduceMotion = reduceMotion,
                        onChange = onScopeChange,
                        allFocus = if (isTv) filterAllFocus else null,
                        listFocus = if (isTv) filterListFocus else null,
                        downFocus = if (isTv) dayFocus else null,
                    )
                }
            }
        }
        if (isSmall) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ScheduleViewModeToggle(isGridView, reduceMotion, onSelectGrid)
                ScheduleScopeFilter(
                    myListOnly = myListOnly,
                    loading = loading,
                    reduceMotion = reduceMotion,
                    onChange = onScopeChange,
                    allFocus = if (isTv) filterAllFocus else null,
                    listFocus = if (isTv) filterListFocus else null,
                    downFocus = if (isTv) dayFocus else null,
                )
            }
        }
    }
}

@Composable
private fun ScheduleDayRail(
    dates: List<String>,
    today: String,
    selectedDate: String,
    counts: Map<String, Int>,
    listState: androidx.compose.foundation.lazy.LazyListState,
    reduceMotion: Boolean,
    onSelect: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .width(228.dp)
            .fillMaxHeight()
            .padding(start = 18.dp, top = 18.dp, bottom = LocalNavDockLayout.current.contentClearance, end = 8.dp)
            .squircleBackground(color = AppColors.surface, cornerRadius = 24.dp)
            .squircleClip(cornerRadius = 24.dp)
            .padding(12.dp),
    ) {
        Text(
            "DAYS",
            color = AppColors.textDim,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
        )
        LazyColumn(
            state = listState,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            itemsIndexed(dates, key = { _, d -> d }) { _, date ->
                val (label, day) = formatDayChip(date, today)
                val selected = date == selectedDate
                val inter = remember(date) { MutableInteractionSource() }
                val hovered by inter.collectIsHoveredAsState()
                val bg by animateColorAsState(
                    targetValue = when {
                        selected -> AppColors.accent
                        hovered -> AppColors.surfaceVariant
                        else -> Color.Transparent
                    },
                    animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                    label = "scheduleRailBg",
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .mizukiPressFeedback(inter, pressedScale = 0.97f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                        .squircleBackground(color = bg, cornerRadius = 16.dp)
                        .squircleClip(cornerRadius = 16.dp)
                        .hoverable(inter)
                        .tvFocusableClick(shape = MizukiSquircleShape(16.dp), interactionSource = inter, onClick = { onSelect(date) })
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        day,
                        color = if (selected) AppColors.onAccent else AppColors.text,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            label,
                            color = if (selected) AppColors.onAccent else AppColors.textMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "${counts[date] ?: 0} shows",
                            color = if (selected) AppColors.onAccent.copy(alpha = 0.75f) else AppColors.textDim,
                            fontSize = 11.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleDateBanner(
    selectedDate: String,
    today: String,
    count: Int,
    isSmall: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                formatDateHeader(selectedDate, today),
                color = AppColors.text,
                fontSize = if (isSmall) 18.sp else 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
            )
            Text(
                "$count ${if (count == 1) "release" else "releases"} on this day",
                color = AppColors.textMuted,
                fontSize = 12.sp,
            )
        }
        if (selectedDate == today) {
            Row(
                modifier = Modifier
                    .squircleBackground(color = AppColors.accent.copy(alpha = 0.16f), cornerRadius = 12.dp)
                    .squircleClip(cornerRadius = 12.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(AppColors.accent))
                Text("LIVE", color = AppColors.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
            }
        }
    }
}

@Composable
private fun ScheduleNextUpHero(
    group: ScheduleReleaseGroup,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    focusRequester: FocusRequester? = null,
) {
    val anime = group.primary
    val inter = remember { MutableInteractionSource() }
    val bookmarkInter = remember { MutableInteractionSource() }
    val timeText = anime.time.ifBlank { anime.airingStatus.ifBlank { "TBA" } }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(196.dp)
            .mizukiCardEntrance(index = 1, key = "schedule-next-${anime.activeSlug}", reduceMotion = reduceMotion)
            .mizukiPressFeedback(inter, pressedScale = 0.985f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
            .squircleBackground(color = AppColors.surface, cornerRadius = 24.dp)
            .squircleClip(cornerRadius = 24.dp)
            .hoverable(inter)
            .tvFocusableClick(
                shape = MizukiSquircleShape(24.dp),
                focusRequester = focusRequester,
                interactionSource = inter,
                scaleOnFocus = 1.03f,
                onClick = onClick,
            ),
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
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(
                    listOf(Color.Black.copy(alpha = 0.88f), Color.Black.copy(alpha = 0.35f), Color.Transparent),
                ),
            ),
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(18.dp).fillMaxWidth(0.78f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("NEXT UP", color = AppColors.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
            Text(
                anime.resolveDisplayTitle(),
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Lucide.Clock, null, tint = Color.White, modifier = Modifier.size(14.dp))
                Text(timeText, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(LocalAppStrings.current.episodeShort(anime.displayEpisodeNumber), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .size(44.dp)
                .mizukiPressFeedback(bookmarkInter, pressedScale = 0.92f, hoveredScale = 1.05f, reduceMotion = reduceMotion)
                .squircleBackground(color = Color.White.copy(alpha = 0.18f), cornerRadius = 14.dp)
                .squircleClip(cornerRadius = 14.dp)
                .hoverable(bookmarkInter)
                .tvFocusableClick(shape = MizukiSquircleShape(14.dp), interactionSource = bookmarkInter, onClick = onWatchlistClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Lucide.Bookmark, "Watchlist", tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun ScheduleViewModeToggle(
    isGridView: Boolean,
    reduceMotion: Boolean,
    onSelectGrid: (Boolean) -> Unit,
) {
    val gridInter = remember { MutableInteractionSource() }
    val timelineInter = remember { MutableInteractionSource() }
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

    Row(
        modifier = Modifier
            .height(40.dp)
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .mizukiPressFeedback(gridInter, pressedScale = 0.94f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                .squircleBackground(color = if (isGridView) AppColors.accent else Color.Transparent, cornerRadius = 11.dp)
                .squircleClip(cornerRadius = 11.dp)
                .hoverable(gridInter)
                .tvFocusableClick(shape = MizukiSquircleShape(11.dp), interactionSource = gridInter, onClick = { onSelectGrid(true) })
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(Lucide.LayoutGrid, "Grid View", tint = gridTint, modifier = Modifier.size(14.dp))
            Text("Grid", color = gridTint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .mizukiPressFeedback(timelineInter, pressedScale = 0.94f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                .squircleBackground(color = if (!isGridView) AppColors.accent else Color.Transparent, cornerRadius = 11.dp)
                .squircleClip(cornerRadius = 11.dp)
                .hoverable(timelineInter)
                .tvFocusableClick(shape = MizukiSquircleShape(11.dp), interactionSource = timelineInter, onClick = { onSelectGrid(false) })
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(Lucide.Rows3, "List View", tint = timelineTint, modifier = Modifier.size(14.dp))
            Text("List", color = timelineTint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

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
                shape = MizukiSquircleShape(MizukiShape.MediaRadius),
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
            if (anime.averageScore != null && anime.averageScore > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .squircleBackground(color = Color.Black.copy(alpha = 0.72f), cornerRadius = 7.dp)
                        .squircleClip(cornerRadius = 7.dp)
                        .padding(horizontal = 5.5.dp, vertical = 2.5.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(Lucide.Star, null, tint = AppColors.accent, modifier = Modifier.size(10.dp))
                        Text("${anime.averageScore}%", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f), Color.Black.copy(alpha = 0.94f)),
                        ),
                    )
                    .padding(start = 7.dp, end = 4.dp, top = 6.dp, bottom = 4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 4.dp),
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
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = if (isLiveAiring) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .mizukiPressFeedback(bookmarkInter, pressedScale = 0.90f, hoveredScale = 1.06f, reduceMotion = reduceMotion)
                            .squircleBackground(color = bookmarkBg, cornerRadius = 8.dp)
                            .squircleClip(cornerRadius = 8.dp)
                            .hoverable(bookmarkInter)
                            .tvFocusableClick(shape = MizukiSquircleShape(14.dp), interactionSource = bookmarkInter, onClick = onWatchlistClick),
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
            modifier = Modifier.padding(top = 2.dp).fillMaxWidth(),
        ) {
            tags.take(2).forEach { tag -> ScheduleAirTypePill(tag) }
            Text(
                (anime.type ?: anime.format).ifBlank { "TV" },
                color = AppColors.textDim,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}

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

    Row(
        modifier = modifier
            .fillMaxWidth()
            .mizukiCardEntrance(index = index, key = entranceKey, reduceMotion = reduceMotion)
            .mizukiPressFeedback(inter, pressedScale = 0.985f, hoveredScale = 1.01f, reduceMotion = reduceMotion),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(52.dp)) {
            Text(
                timeText,
                color = if (isLiveAiring) AppColors.accent else AppColors.textMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
            Spacer(Modifier.height(6.dp))
            Box(Modifier.width(2.dp).height(28.dp).background(AppColors.surfaceVariant))
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .squircleBackground(color = cardBg, cornerRadius = 20.dp)
                .squircleClip(cornerRadius = 20.dp)
                .hoverable(inter)
                .tvFocusableClick(
                    shape = MizukiSquircleShape(20.dp),
                    focusRequester = focusRequester,
                    focusProps = focusProps,
                    interactionSource = inter,
                    scaleOnFocus = 1.03f,
                    onClick = onClick,
                )
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier
                    .width(72.dp)
                    .height(96.dp)
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
                    .squircleClip(cornerRadius = 14.dp),
            ) {
                val poster = anime.imageUrl.ifBlank { anime.bannerUrl.orEmpty() }
                if (poster.isNotBlank()) {
                    AsyncImage(
                        model = poster,
                        contentDescription = anime.resolveDisplayTitle(),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    anime.resolveDisplayTitle(),
                    color = AppColors.text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${LocalAppStrings.current.episodeShort(anime.displayEpisodeNumber)} · ${(anime.type ?: anime.format).ifBlank { "TV" }}",
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    tags.forEach { ScheduleAirTypePill(it) }
                }
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .mizukiPressFeedback(bookmarkInter, pressedScale = 0.92f, hoveredScale = 1.05f, reduceMotion = reduceMotion)
                    .squircleBackground(color = bookmarkBg, cornerRadius = 12.dp)
                    .squircleClip(cornerRadius = 12.dp)
                    .hoverable(bookmarkInter)
                    .tvFocusableClick(shape = MizukiSquircleShape(14.dp), interactionSource = bookmarkInter, onClick = onWatchlistClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Lucide.Bookmark, "Watchlist", tint = bookmarkTint, modifier = Modifier.size(16.dp))
            }
        }
    }
}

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
            .width(68.dp)
            .heightIn(min = 84.dp)
            .mizukiPressFeedback(inter, pressedScale = 0.94f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
            .squircleBackground(color = bg, cornerRadius = 18.dp)
            .squircleClip(cornerRadius = 18.dp)
            .hoverable(inter)
            .tvFocusableClick(
                shape = MizukiSquircleShape(18.dp),
                focusRequester = focusRequester,
                focusProps = focusProps,
                interactionSource = inter,
                scaleOnFocus = 1.05f,
                onClick = onClick,
            )
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(label, color = sub, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
        Text(day, color = fg, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp)
        Text(
            if (count == 1) "1" else "$count",
            color = if (selected) AppColors.onAccent.copy(alpha = 0.75f) else AppColors.textDim,
            fontSize = 10.sp,
        )
    }
}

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
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf(Triple(false, "All", allFocus), Triple(true, "My List", listFocus)).forEach { (value, label, fr) ->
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
                    .squircleBackground(color = pillBg, cornerRadius = 11.dp)
                    .squircleClip(cornerRadius = 11.dp)
                    .hoverable(inter)
                    .tvFocusableClick(
                        enabled = !loading || !value,
                        shape = MizukiSquircleShape(11.dp),
                        focusRequester = fr,
                        focusProps = tvProps,
                        interactionSource = inter,
                        scaleOnFocus = 1.05f,
                        onClick = { onChange(value) },
                    )
                    .padding(horizontal = 13.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, color = pillFg, fontSize = 11.5.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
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
        Text(upper, color = fg, fontSize = 8.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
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
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier.size(52.dp).squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 15.dp).squircleClip(cornerRadius = 15.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Lucide.Calendar, null, tint = AppColors.textMuted, modifier = Modifier.size(22.dp))
            }
            Text(
                if (myListOnly) "Nothing from My List airs on this day" else "No releases scheduled for this date",
                color = AppColors.text,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Text(
                if (myListOnly) "Switch to All to see every scheduled broadcast." else "Pick another day from the calendar.",
                color = AppColors.textMuted,
                fontSize = 12.5.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun EmptyScheduleError(reduceMotion: Boolean, onRetry: () -> Unit) {
    val strings = LocalAppStrings.current
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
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
            Icon(Lucide.Calendar, null, tint = AppColors.textMuted, modifier = Modifier.size(26.dp))
            Text(strings.failedToLoadSchedule, color = AppColors.text, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text("Could not fetch the latest release schedule", color = AppColors.textMuted, fontSize = 13.sp, textAlign = TextAlign.Center)
            MizukiButton(label = strings.retry, onClick = onRetry, height = 44.dp)
        }
    }
}

@Composable
private fun ScheduleScrollToTopButton(reduceMotion: Boolean, onClick: () -> Unit) {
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
            .tvFocusableClick(shape = MizukiSquircleShape(14.dp), interactionSource = inter, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Lucide.ChevronUp, null, tint = fg, modifier = Modifier.size(20.dp))
    }
}
