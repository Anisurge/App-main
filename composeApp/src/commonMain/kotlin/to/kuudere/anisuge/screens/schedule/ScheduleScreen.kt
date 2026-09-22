package com.r3ap3redit.anisurgex.screens.schedule

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.data.models.ScheduleAnime
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.i18n.LocalPreferRomajiAnimeTitles
import com.r3ap3redit.anisurgex.i18n.resolveDisplayTitle
import com.r3ap3redit.anisurgex.platform.isAndroidTvPlatform
import com.r3ap3redit.anisurgex.ui.OfflineState
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.WatchlistBottomSheet
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

// ─── Liquid OS Design System Colors ─────────────────────────────────────────
private val LiquidGlassCardBg = Color(0xFF0F1118)
private val LiquidGlassPillBg = Color(0xCC0D0F16)
private val LiquidAmberPrimary = Color(0xFFF59E0B)
private val LiquidAmberLight = Color(0xFFFBBF24)
private val LiquidTextMuted = Color(0xFF94A3B8)
private val LiquidTextDim = Color(0xFF64748B)

private fun liquidGlassBorder(alphaTop: Float = 0.16f, alphaBottom: Float = 0.05f) =
    BorderStroke(
        1.dp,
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = alphaTop),
                Color.White.copy(alpha = alphaBottom),
            )
        )
    )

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
    useLegacyUi: Boolean = false,
    contentFocus: FocusRequester? = null,
) {
    val state by viewModel.uiState.collectAsState()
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
            .background(AppColors.backgroundGradient)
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
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = LiquidAmberPrimary, strokeWidth = 2.5.dp, modifier = Modifier.size(36.dp))
                }
            }

            state.isOffline && state.schedule.isEmpty() -> {
                OfflineState(onRetry = { viewModel.refresh() }, isLoading = state.isLoading)
            }

            state.error != null && state.schedule.isEmpty() -> {
                EmptyScheduleError(onRetry = { viewModel.refresh() })
            }

            else -> {
                val today = remember(state.timezone) { todayString(state.timezone) }
                val sortedDates = remember(visibleSchedule) { visibleSchedule.keys.sorted() }
                val visibleDates = remember(sortedDates, today) {
                    if (sortedDates.isEmpty()) listOf(today)
                    else {
                        val todayIdx = sortedDates.indexOf(today).takeIf { it >= 0 } ?: sortedDates.binarySearch(today).let { if (it < 0) -it - 1 else it }.coerceIn(0, sortedDates.lastIndex)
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
                val listState = rememberLazyListState()
                val dayRowState = rememberLazyListState()
                val coroutineScope = rememberCoroutineScope()

                // Auto-scroll day row to selected date on load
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
                    val isSmall = maxWidth < 760.dp
                    val isWideDesktop = maxWidth >= 1100.dp
                    val gridColumns = if (isSmall) GridCells.Fixed(3) else GridCells.Adaptive(minSize = 175.dp)
                    val hPadding = if (isSmall) 12.dp else if (isWideDesktop) 28.dp else 20.dp
                    val endPadding = if (isWideDesktop) 28.dp else hPadding

                    LazyVerticalGrid(
                        columns = gridColumns,
                        state = gridState,
                        modifier = Modifier.fillMaxSize().focusGroup(),
                        contentPadding = PaddingValues(
                            start = hPadding,
                            end = endPadding,
                            top = if (isTv) 8.dp else 12.dp,
                            bottom = 120.dp, // Comfortably clear the floating dock
                        ),
                        horizontalArrangement = Arrangement.spacedBy(if (isSmall) 10.dp else 16.dp),
                        verticalArrangement = Arrangement.spacedBy(if (isSmall) 12.dp else 20.dp),
                    ) {
                        // 1. Top Header
                        item(span = { GridItemSpan(maxLineSpan) }, key = "header") {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "Schedule",
                                        color = Color.White,
                                        fontSize = if (isSmall) 22.sp else 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.5).sp,
                                    )
                                    Text(
                                        "Broadcast calendar & release countdowns",
                                        color = LiquidTextMuted,
                                        fontSize = if (isSmall) 12.sp else 13.5.sp,
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // View Mode Switch (Grid vs Timeline)
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(LiquidGlassCardBg)
                                            .border(liquidGlassBorder(0.12f, 0.04f), RoundedCornerShape(12.dp))
                                            .padding(2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { isGridView = true },
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isGridView) Color.White.copy(alpha = 0.15f) else Color.Transparent)
                                        ) {
                                            Icon(
                                                Icons.Default.GridView,
                                                contentDescription = "Grid View",
                                                tint = if (isGridView) Color.White else LiquidTextMuted,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { isGridView = false },
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (!isGridView) Color.White.copy(alpha = 0.15f) else Color.Transparent)
                                        ) {
                                            Icon(
                                                Icons.Default.ViewAgenda,
                                                contentDescription = "Timeline View",
                                                tint = if (!isGridView) Color.White else LiquidTextMuted,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    // Segmented Liquid Filter Pill
                                    LiquidScheduleFilter(
                                        myListOnly = state.myListOnly,
                                        loading = state.isLoadingWatchlist,
                                        onChange = viewModel::setMyListOnly,
                                        allFocus = if (isTv) filterAllFocus else null,
                                        listFocus = if (isTv) filterListFocus else null,
                                        downFocus = if (isTv) dayFocuses.firstOrNull() else null,
                                    )
                                }
                            }
                        }

                        // 2. Liquid Glass Day Dock Ribbon
                        item(span = { GridItemSpan(maxLineSpan) }, key = "day_dock_ribbon") {
                            LazyRow(
                                state = dayRowState,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(vertical = 2.dp),
                                modifier = Modifier.focusGroup(),
                            ) {
                                itemsIndexed(visibleDates, key = { _, d -> d }) { index, date ->
                                    LiquidDayDockChip(
                                        date = date,
                                        today = today,
                                        count = mergedByDate[date].orEmpty().size,
                                        selected = date == selectedDate,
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
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        formatDateHeader(selectedDate, today),
                                        color = Color.White,
                                        fontSize = if (isSmall) 17.sp else 21.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White.copy(alpha = 0.08f))
                                            .padding(horizontal = 8.dp, vertical = 2.5.dp)
                                    ) {
                                        Text(
                                            "${selectedReleases.size} ${if (selectedReleases.size == 1) "show" else "shows"}",
                                            color = LiquidTextMuted,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                }

                                if (selectedDate == today) {
                                    Box(
                                        Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(LiquidAmberPrimary.copy(alpha = 0.16f))
                                            .border(1.dp, LiquidAmberPrimary.copy(alpha = 0.40f), RoundedCornerShape(20.dp))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(LiquidAmberPrimary)
                                            )
                                            Text(
                                                "LIVE AIRING",
                                                color = LiquidAmberLight,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.8.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 4. Release Cards
                        if (selectedReleases.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }, key = "empty_state") {
                                LiquidEmptyDayCard(myListOnly = state.myListOnly)
                            }
                        } else if (isGridView) {
                            // Poster Grid Layout
                            itemsIndexed(
                                selectedReleases,
                                key = { _, group ->
                                    "$selectedDate-${group.primary.activeSlug}-${group.primary.displayEpisodeNumber}"
                                }
                            ) { index, group ->
                                val cardFr = cardFocuses.getOrNull(index)
                                LiquidSchedulePosterCard(
                                    anime = group.primary,
                                    airTypes = group.airTypes,
                                    onClick = { onAnimeClick(group.primary.activeSlug) },
                                    onWatchlistClick = { watchlistAnime = group.primary },
                                    focusRequester = if (isTv) cardFr else null,
                                )
                            }
                        } else {
                            // Timeline / Row Layout
                            itemsIndexed(
                                selectedReleases,
                                span = { _, _ -> GridItemSpan(maxLineSpan) },
                                key = { _, group ->
                                    "row-$selectedDate-${group.primary.activeSlug}-${group.primary.displayEpisodeNumber}"
                                }
                            ) { index, group ->
                                val cardFr = cardFocuses.getOrNull(index)
                                LiquidScheduleTimelineCard(
                                    anime = group.primary,
                                    airTypes = group.airTypes,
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
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        color = LiquidAmberPrimary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Updating schedule…", color = LiquidTextMuted, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    if (!isTv) {
                        val showScrollTop by remember { derivedStateOf { gridState.firstVisibleItemIndex > 1 } }
                        AnimatedVisibility(
                            visible = showScrollTop,
                            enter = fadeIn(tween(200)),
                            exit = fadeOut(tween(200)),
                            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
                        ) {
                            LiquidScrollToTopButton {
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
 * High-End Liquid Poster Card (Signature Anisuge Look).
 */
@Composable
private fun LiquidSchedulePosterCard(
    anime: ScheduleAnime,
    airTypes: List<String>,
    onClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    focusProps: (FocusProperties.() -> Unit)? = null,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val shape = RoundedCornerShape(14.dp)
    val tags = airTypes.map { it.uppercase() }.ifEmpty { listOf(normalizeAirType(anime.airType).uppercase()) }
    val timeText = anime.time.ifBlank { anime.airingStatus.ifBlank { "TBA" } }
    val isLiveAiring = timeText.contains("AM", true) || timeText.contains("PM", true) || timeText.contains(":")

    val lift by animateDpAsState(
        targetValue = if (hovered) 4.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "poster_lift",
    )
    val cardScale by animateFloatAsState(
        targetValue = if (hovered) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "poster_scale",
    )

    Column(
        modifier = modifier
            .offset(y = -lift)
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .hoverable(inter)
            .tvFocusableClick(
                focusRequester = focusRequester,
                focusProps = focusProps,
                scaleOnFocus = 1.05f,
                onClick = onClick,
            )
    ) {
        // Poster Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4.4f)
                .clip(shape)
                .background(Color(0xFF141722))
                .border(
                    width = if (hovered) 1.5.dp else 0.5.dp,
                    color = if (hovered) LiquidAmberPrimary.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.10f),
                    shape = shape
                )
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
                    .clip(RoundedCornerShape(6.dp))
                    .background(LiquidGlassPillBg)
                    .border(0.5.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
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
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.75f))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(Icons.Filled.Star, null, tint = LiquidAmberLight, modifier = Modifier.size(10.dp))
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
                                Color.Black.copy(alpha = 0.95f),
                            )
                        )
                    )
                    .padding(horizontal = 7.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.5.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Schedule,
                            null,
                            tint = if (isLiveAiring) LiquidAmberLight else LiquidTextMuted,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            timeText,
                            color = if (isLiveAiring) LiquidAmberLight else Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = if (isLiveAiring) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }

                    // Watchlist Icon
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable(onClick = onWatchlistClick),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Outlined.BookmarkBorder, null, tint = Color.White, modifier = Modifier.size(12.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(5.dp))

        // Title below poster
        Text(
            anime.resolveDisplayTitle(),
            color = Color.White,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        // Subtitle (Format + Tags)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(top = 1.dp)
        ) {
            tags.take(2).forEach { tag ->
                LiquidAirTypePill(tag)
            }

            val format = (anime.type ?: anime.format).ifBlank { "TV" }
            Text(
                format,
                color = LiquidTextDim,
                fontSize = 10.sp,
            )
        }
    }
}

/**
 * Timeline / Row Card in Liquid Glass.
 */
@Composable
private fun LiquidScheduleTimelineCard(
    anime: ScheduleAnime,
    airTypes: List<String>,
    onClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    focusProps: (FocusProperties.() -> Unit)? = null,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val shape = RoundedCornerShape(14.dp)
    val tags = airTypes.map { it.uppercase() }.ifEmpty { listOf(normalizeAirType(anime.airType).uppercase()) }
    val timeText = anime.time.ifBlank { anime.airingStatus.ifBlank { "TBA" } }
    val isLiveAiring = timeText.contains("AM", true) || timeText.contains("PM", true) || timeText.contains(":")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(LiquidGlassCardBg)
            .border(
                liquidGlassBorder(
                    if (hovered) 0.32f else 0.12f,
                    if (hovered) 0.12f else 0.03f,
                ),
                shape
            )
            .hoverable(inter)
            .tvFocusableClick(
                shape = shape,
                focusRequester = focusRequester,
                focusProps = focusProps,
                scaleOnFocus = 1.03f,
                onClick = onClick,
            )
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 16:9 Thumbnail
            Box(
                Modifier
                    .width(112.dp)
                    .height(66.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF161924))
            ) {
                val hero = anime.bannerUrl?.ifBlank { null } ?: anime.imageUrl
                if (hero.isNotBlank()) {
                    AsyncImage(
                        model = hero,
                        contentDescription = anime.resolveDisplayTitle(),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Ep Pill
                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(LiquidGlassPillBg)
                        .border(0.5.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 5.dp, vertical = 1.5.dp)
                ) {
                    Text(
                        LocalAppStrings.current.episodeShort(anime.displayEpisodeNumber),
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Middle Info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.5.dp)
            ) {
                Text(
                    anime.resolveDisplayTitle(),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.5.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = if (isLiveAiring) LiquidAmberLight else LiquidTextMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            timeText,
                            color = if (isLiveAiring) LiquidAmberLight else LiquidTextMuted,
                            fontSize = 11.5.sp,
                            fontWeight = if (isLiveAiring) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }

                    val format = (anime.type ?: anime.format).ifBlank { "TV" }
                    Text("•", color = LiquidTextDim, fontSize = 10.sp)
                    Text(format, color = LiquidTextMuted, fontSize = 11.sp)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tags.forEach { tag ->
                        LiquidAirTypePill(tag)
                    }

                    anime.genres.firstOrNull()?.let { genre ->
                        Text(genre, color = LiquidTextDim, fontSize = 10.5.sp)
                    }
                }
            }

            // Bookmark Action
            IconButton(
                onClick = onWatchlistClick,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.10f), CircleShape)
            ) {
                Icon(
                    Icons.Outlined.BookmarkBorder,
                    contentDescription = "Watchlist",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

/**
 * Liquid Floating Day Dock Chip.
 */
@Composable
private fun LiquidDayDockChip(
    date: String,
    today: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
    focusRequester: FocusRequester? = null,
    focusProps: (FocusProperties.() -> Unit)? = null,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val shape = RoundedCornerShape(12.dp)
    val (label, day) = formatDayChip(date, today)
    val isToday = date == today

    Row(
        modifier = Modifier
            .clip(shape)
            .background(
                if (selected) {
                    LiquidAmberPrimary.copy(alpha = 0.22f)
                } else if (hovered) {
                    Color.White.copy(alpha = 0.12f)
                } else {
                    Color(0xCC121522)
                }
            )
            .border(
                1.dp,
                if (selected) {
                    LiquidAmberPrimary
                } else if (hovered) {
                    Color.White.copy(alpha = 0.25f)
                } else {
                    Color.White.copy(alpha = 0.08f)
                },
                shape
            )
            .hoverable(inter)
            .tvFocusableClick(
                shape = shape,
                focusRequester = focusRequester,
                focusProps = focusProps,
                scaleOnFocus = 1.05f,
                onClick = onClick,
            )
            .padding(horizontal = 13.dp, vertical = 7.5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        if (isToday) {
            Box(
                Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(if (selected) LiquidAmberLight else LiquidAmberPrimary)
            )
        }
        Text(
            label,
            color = if (selected) LiquidAmberLight else if (isToday) LiquidAmberLight else LiquidTextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            day,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.88f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            "($count)",
            color = if (selected) LiquidAmberLight.copy(alpha = 0.85f) else LiquidTextDim,
            fontSize = 11.sp,
        )
    }
}

/**
 * Segmented Liquid Filter Pill ("All" vs "My List").
 */
@Composable
private fun LiquidScheduleFilter(
    myListOnly: Boolean,
    loading: Boolean,
    onChange: (Boolean) -> Unit,
    allFocus: FocusRequester? = null,
    listFocus: FocusRequester? = null,
    downFocus: FocusRequester? = null,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(LiquidGlassCardBg)
            .border(liquidGlassBorder(0.12f, 0.04f), RoundedCornerShape(14.dp))
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf(
            Triple(false, "All", allFocus),
            Triple(true, "My List", listFocus),
        ).forEach { (value, label, fr) ->
            val selected = myListOnly == value
            val pillShape = RoundedCornerShape(12.dp)
            val tvProps: (FocusProperties.() -> Unit)? =
                if (allFocus != null && listFocus != null) {
                    {
                        if (value) left = allFocus else right = listFocus
                        if (downFocus != null) down = downFocus
                    }
                } else null

            Box(
                modifier = Modifier
                    .clip(pillShape)
                    .background(
                        if (selected) {
                            Color.White.copy(alpha = 0.14f)
                        } else {
                            Color.Transparent
                        }
                    )
                    .border(
                        0.5.dp,
                        if (selected) Color.White.copy(alpha = 0.18f) else Color.Transparent,
                        pillShape
                    )
                    .tvFocusableClick(
                        enabled = !loading || !value,
                        shape = pillShape,
                        focusRequester = fr,
                        focusProps = tvProps,
                        scaleOnFocus = 1.05f,
                        onClick = { onChange(value) },
                    )
                    .padding(horizontal = 11.dp, vertical = 4.5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    color = if (selected) Color.White else LiquidTextMuted,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                )
            }
        }

        if (loading) {
            CircularProgressIndicator(
                color = LiquidAmberPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.padding(horizontal = 6.dp).size(12.dp),
            )
        }
    }
}

/**
 * Airing Type Pill (RAW / SUB / DUB) in distinct Liquid Glass tones.
 */
@Composable
private fun LiquidAirTypePill(tag: String) {
    val upper = tag.uppercase()
    val (bg, border, fg) = when (upper) {
        "RAW" -> Triple(Color(0xFF26262F).copy(alpha = 0.85f), Color(0xFF4A4A5A), Color(0xFFE2E8F0))
        "SUB" -> Triple(Color(0xFF0F2B48).copy(alpha = 0.85f), Color(0xFF38BDF8).copy(alpha = 0.40f), Color(0xFF7DD3FC))
        "DUB" -> Triple(Color(0xFF3A240A).copy(alpha = 0.85f), Color(0xFFF59E0B).copy(alpha = 0.40f), Color(0xFFFDE047))
        else -> Triple(LiquidGlassPillBg, Color.White.copy(alpha = 0.15f), Color.White)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bg)
            .border(0.5.dp, border, RoundedCornerShape(4.dp))
            .padding(horizontal = 4.5.dp, vertical = 1.dp)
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
private fun LiquidEmptyDayCard(myListOnly: Boolean = false) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 160.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(LiquidGlassCardBg)
            .border(liquidGlassBorder(0.12f, 0.04f), RoundedCornerShape(18.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(LiquidAmberPrimary.copy(alpha = 0.12f))
                    .border(1.dp, LiquidAmberPrimary.copy(alpha = 0.30f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = LiquidAmberPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                if (myListOnly) "Nothing from My List airs on this day" else "No releases scheduled for this date",
                color = Color.White,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                if (myListOnly) "Switch to 'All' to see every scheduled anime broadcast." else "Select another day from the timeline above.",
                color = LiquidTextMuted,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun EmptyScheduleError(onRetry: () -> Unit) {
    val strings = LocalAppStrings.current
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(LiquidGlassCardBg)
                .border(liquidGlassBorder(0.14f, 0.04f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.CalendarToday, null, tint = LiquidAmberPrimary, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text(strings.failedToLoadSchedule, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(3.dp))
        Text("Could not fetch the latest release schedule", color = LiquidTextMuted, fontSize = 12.5.sp)
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LiquidAmberPrimary, contentColor = Color.Black)
        ) {
            Text(strings.retry, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun LiquidScrollToTopButton(onClick: () -> Unit) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()

    Box(
        Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(if (hovered) Color.White.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.70f))
            .border(1.dp, Color.White.copy(alpha = if (hovered) 0.35f else 0.16f), CircleShape)
            .hoverable(inter)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Outlined.KeyboardArrowUp, null, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}
