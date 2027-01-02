package com.r3ap3redit.anisurgex.screens.search

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import com.r3ap3redit.anisurgex.ui.mizukiHairlineColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.Clock
import com.composables.icons.lucide.Film
import com.composables.icons.lucide.Flame
import com.composables.icons.lucide.Heart
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Rocket
import com.composables.icons.lucide.RotateCcw
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.SlidersHorizontal
import com.composables.icons.lucide.Star
import com.composables.icons.lucide.Tv
import com.composables.icons.lucide.X
import com.composables.icons.lucide.Zap
import com.r3ap3redit.anisurgex.data.models.AnimeItem
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.i18n.resolveDisplayTitle
import com.r3ap3redit.anisurgex.screens.home.LocalNavDockLayout
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.AnimeCard
import com.r3ap3redit.anisurgex.ui.MizukiExpandableContent
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.MizukiPosterGridSkeleton
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.MizukiWindowClass
import com.r3ap3redit.anisurgex.ui.OfflineState
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.mizukiWindowClass
import com.r3ap3redit.anisurgex.ui.rememberBrowseGridState
import com.r3ap3redit.anisurgex.ui.rememberMizukiChevronRotation
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import com.r3ap3redit.anisurgex.ui.MizukiSquircleShape
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onAnimeClick: (String) -> Unit,
    onBack: () -> Unit = {},
    onExit: () -> Unit = {},
    embeddedInHome: Boolean = false,
) {
    val state by viewModel.uiState.collectAsState()
    val strings = LocalAppStrings.current
    val reduceMotion = rememberMizukiReduceMotion()
    val scrollState = rememberBrowseGridState(state.browseQueryKey())
    var showFilterSheet by remember { mutableStateOf(false) }

    LaunchedEffect(scrollState) {
        snapshotFlow {
            val info = scrollState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            last to info.totalItemsCount
        }.collect { (lastVisible, totalCount) ->
            if (lastVisible < 0 || totalCount <= 0) return@collect
            if (lastVisible < totalCount - 5) return@collect
            val s = viewModel.uiState.value
            if (s.isLoading || s.isLoadingMore || !s.hasMore || s.results.isEmpty()) return@collect
            viewModel.search(loadMore = true)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(AppColors.background)
            .then(if (embeddedInHome) Modifier else Modifier.statusBarsPadding().navigationBarsPadding()),
    ) {
        if (!embeddedInHome) {
            val backInter = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .padding(start = 16.dp, top = 8.dp, bottom = 4.dp)
                    .size(44.dp)
                    .mizukiPressFeedback(backInter, pressedScale = 0.94f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                    .squircleBackground(color = AppColors.surface, cornerRadius = 14.dp)
                    .squircleClip(cornerRadius = 14.dp)
                    .hoverable(backInter)
                    .tvFocusableClick(
                        shape = MizukiSquircleShape(14.dp),
                        interactionSource = backInter,
                        onClick = onBack,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Lucide.ArrowLeft,
                    contentDescription = "Back",
                    tint = AppColors.text,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
        BoxWithConstraints(
            Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
        val windowClass = mizukiWindowClass(maxWidth)
        val splitFilters = windowClass == MizukiWindowClass.Expanded
        val columns = when (windowClass) {
            MizukiWindowClass.Compact -> GridCells.Fixed(2)
            MizukiWindowClass.Medium -> GridCells.Fixed(4)
            MizukiWindowClass.Expanded -> GridCells.Fixed(5)
        }
        val hPadding = when (windowClass) {
            MizukiWindowClass.Compact -> 16.dp
            MizukiWindowClass.Medium -> 20.dp
            MizukiWindowClass.Expanded -> 22.dp
        }
        val itemSpacing = if (windowClass == MizukiWindowClass.Compact) 12.dp else 16.dp
        val showOffline = state.isOffline && state.results.isEmpty()

        if (showOffline) {
            OfflineState(onRetry = { viewModel.search() }, isLoading = state.isLoading)
        } else {
            Row(Modifier.fillMaxSize()) {
                if (splitFilters) {
                    SearchFilterRail(
                        state = state,
                        viewModel = viewModel,
                        reduceMotion = reduceMotion,
                    )
                }
                LazyVerticalGrid(
                    columns = columns,
                    state = scrollState,
                    modifier = Modifier.weight(1f).fillMaxHeight().testTag("search-results"),
                    contentPadding = PaddingValues(
                        start = hPadding,
                        end = hPadding,
                        top = 8.dp,
                        bottom = if (embeddedInHome) {
                            LocalNavDockLayout.current.contentClearance
                        } else {
                            24.dp
                        },
                    ),
                    horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                    verticalArrangement = Arrangement.spacedBy(itemSpacing),
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(
                            modifier = Modifier
                                .padding(top = 8.dp, bottom = 4.dp)
                                .mizukiCardEntrance(index = 0, key = "searchHeader", reduceMotion = reduceMotion),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text("FIND", color = AppColors.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                            Text(
                                "Discover",
                                color = AppColors.text,
                                fontSize = if (windowClass == MizukiWindowClass.Compact) 30.sp else 36.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-1.1).sp,
                            )
                            Text(
                                "Type a title, or jump in from a mood",
                                color = AppColors.textMuted,
                                fontSize = 13.5.sp,
                            )
                        }
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        SearchInputBar(
                            value = state.keyword,
                            onValueChange = viewModel::onKeywordChange,
                            onSearch = { viewModel.search() },
                            onOpenFilters = { showFilterSheet = true },
                            activeFilterCount = countActiveFilters(state),
                            showFilterButton = !splitFilters,
                            reduceMotion = reduceMotion,
                        )
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        CategoryPillsRow(state = state, viewModel = viewModel, reduceMotion = reduceMotion)
                    }

                    if (state.keyword.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            SearchIntentMosaic(
                                state = state,
                                viewModel = viewModel,
                                compact = windowClass == MizukiWindowClass.Compact,
                                reduceMotion = reduceMotion,
                            )
                        }
                        val heroItem = state.results.firstOrNull()
                        if (heroItem != null) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                DiscoverSpotlightBanner(
                                    item = heroItem,
                                    reduceMotion = reduceMotion,
                                    tall = windowClass != MizukiWindowClass.Compact,
                                    onClick = { onAnimeClick(heroItem.activeSlug) },
                                )
                            }
                        }
                    }

                    if (hasActiveFilters(state)) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            ActiveFilterChipsRow(state = state, viewModel = viewModel, reduceMotion = reduceMotion)
                        }
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = if (state.keyword.isNotBlank() || hasActiveFilters(state)) strings.search else "Browse All",
                                color = AppColors.text,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.4).sp,
                            )
                            Text(
                                text = strings.resultsCount(if (state.total > 0) state.total else state.results.size),
                                color = AppColors.textMuted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    if (state.isLoading && state.results.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            MizukiPosterGridSkeleton(modifier = Modifier.padding(top = 6.dp), rows = 2)
                        }
                    } else if (!state.isLoading && state.results.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            SearchEmptyCard(
                                title = strings.noResultsFound,
                                subtitle = strings.tryAdjustingFilters,
                                resetLabel = strings.resetFilters,
                                reduceMotion = reduceMotion,
                                onReset = {
                                    viewModel.clearFilters()
                                    viewModel.onKeywordChange("")
                                },
                            )
                        }
                    } else {
                        items(
                            items = state.results,
                            key = { anime ->
                                anime.animeId.ifBlank { anime.activeSlug }
                                    .ifBlank { "row-${anime.title.english}-${anime.hashCode()}" }
                            },
                        ) { anime ->
                            AnimeCard(
                                item = anime,
                                modifier = Modifier.fillMaxWidth().animateItem(),
                                onClick = { onAnimeClick(anime.activeSlug) },
                            )
                        }
                    }

                    if (state.isLoadingMore && !state.isLoading) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = AppColors.accent, modifier = Modifier.size(28.dp), strokeWidth = 2.dp)
                            }
                        }
                    }
                }
            }
        }

        if (showFilterSheet && !splitFilters) {
            SearchFilterModalSheet(
                state = state,
                viewModel = viewModel,
                reduceMotion = reduceMotion,
                onDismiss = { showFilterSheet = false },
            )
        }
    }
    }
}

@Composable
private fun SearchFilterRail(
    state: SearchUiState,
    viewModel: SearchViewModel,
    reduceMotion: Boolean,
) {
    Column(
        modifier = Modifier
            .width(280.dp)
            .fillMaxHeight()
            .padding(start = 16.dp, top = 16.dp, bottom = LocalNavDockLayout.current.contentClearance, end = 4.dp)
            .squircleBackground(color = AppColors.surface, cornerRadius = 24.dp)
            .squircleClip(cornerRadius = 24.dp)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Filters", color = AppColors.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            val resetInter = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .mizukiPressFeedback(resetInter, reduceMotion = reduceMotion)
                    .hoverable(resetInter)
                    .tvFocusableClick(shape = MizukiSquircleShape(12.dp), interactionSource = resetInter, onClick = { viewModel.clearFilters() })
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("Reset", color = AppColors.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        FilterGroupTitle("Sort")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KUUDERE_SORTS.forEach { sort ->
                FilterSelectChip(sort, state.selectedSort == sort, reduceMotion) { viewModel.onSortChange(sort) }
            }
        }
        FilterGroupTitle("Format")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KUUDERE_FORMATS.forEach { fmt ->
                FilterSelectChip(fmt, state.selectedType == fmt, reduceMotion) {
                    viewModel.onTypeChange(if (state.selectedType == fmt) null else fmt)
                }
            }
        }
        FilterGroupTitle("Season")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KUUDERE_SEASONS.forEach { season ->
                FilterSelectChip(season, state.selectedSeason == season, reduceMotion) {
                    viewModel.onSeasonChange(if (state.selectedSeason == season) null else season)
                }
            }
        }
        FilterGroupTitle("Genres")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KUUDERE_GENRES.take(12).forEach { genre ->
                FilterSelectChip(genre, state.selectedGenres.contains(genre), reduceMotion) { viewModel.onGenreToggle(genre) }
            }
        }
    }
}

@Composable
private fun SearchInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    onOpenFilters: () -> Unit,
    activeFilterCount: Int,
    showFilterButton: Boolean,
    reduceMotion: Boolean,
) {
    val strings = LocalAppStrings.current
    var isFocused by remember { mutableStateOf(false) }
    val interClear = remember { MutableInteractionSource() }
    val interFilter = remember { MutableInteractionSource() }
    val filterHovered by interFilter.collectIsHoveredAsState()
    val barBg by animateColorAsState(
        targetValue = if (isFocused) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "searchBarBg",
    )
    val hasFilters = activeFilterCount > 0
    val filterBg by animateColorAsState(
        targetValue = when {
            hasFilters -> AppColors.accent
            filterHovered -> AppColors.surfaceVariant
            else -> AppColors.surface
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "searchFilterBg",
    )
    val filterFg by animateColorAsState(
        targetValue = if (hasFilters) AppColors.onAccent else AppColors.text,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "searchFilterFg",
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .squircleBackground(color = barBg, cornerRadius = 18.dp)
                .squircleClip(cornerRadius = 18.dp)
                .border(
                    width = if (isFocused) 1.5.dp else 1.dp,
                    color = if (isFocused) AppColors.accent.copy(alpha = 0.72f) else mizukiHairlineColor(0.09f),
                    shape = MizukiSquircleShape(18.dp),
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(Lucide.Search, null, tint = if (isFocused) AppColors.text else AppColors.textMuted, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            "Search anime, studios, genres…",
                            color = AppColors.textDim,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier.fillMaxWidth().onFocusChanged { isFocused = it.isFocused },
                        textStyle = TextStyle(color = AppColors.text, fontSize = 15.sp, fontWeight = FontWeight.Medium),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                        singleLine = true,
                        cursorBrush = SolidColor(AppColors.accent),
                    )
                }
                if (value.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .mizukiPressFeedback(interClear, pressedScale = 0.90f, hoveredScale = 1.06f, reduceMotion = reduceMotion)
                            .hoverable(interClear)
                            .tvFocusableClick(shape = CircleShape, interactionSource = interClear, onClick = { onValueChange("") }),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(Modifier.size(28.dp).clip(CircleShape).background(AppColors.text.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                            Icon(Lucide.X, strings.clearLabel, tint = AppColors.text, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
        if (showFilterButton) {
            Box(
                modifier = Modifier
                    .mizukiPressFeedback(interFilter, pressedScale = 0.94f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                    .height(52.dp)
                    .squircleBackground(color = filterBg, cornerRadius = 18.dp)
                    .squircleClip(cornerRadius = 18.dp)
                    .hoverable(interFilter)
                    .tvFocusableClick(shape = MizukiSquircleShape(18.dp), interactionSource = interFilter, onClick = onOpenFilters)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Lucide.SlidersHorizontal, strings.filters, tint = filterFg, modifier = Modifier.size(15.dp))
                    Text(if (hasFilters) "$activeFilterCount" else "Filters", color = filterFg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

private data class CategoryPillData(
    val label: String,
    val sort: String? = null,
    val format: String? = null,
    val genre: String? = null,
    val icon: ImageVector? = null,
)

@Composable
private fun CategoryPillsRow(state: SearchUiState, viewModel: SearchViewModel, reduceMotion: Boolean) {
    val categories = remember {
        listOf(
            CategoryPillData("Trending", sort = "Popularity", icon = Lucide.Flame),
            CategoryPillData("Top Rated", sort = "Score", icon = Lucide.Star),
            CategoryPillData("Latest", sort = "Latest", icon = Lucide.Clock),
            CategoryPillData("Movies", format = "Movie", icon = Lucide.Film),
            CategoryPillData("TV Shows", format = "TV", icon = Lucide.Tv),
            CategoryPillData("Action", genre = "Action", icon = Lucide.Zap),
            CategoryPillData("Romance", genre = "Romance", icon = Lucide.Heart),
            CategoryPillData("Sci-Fi", genre = "Sci-Fi", icon = Lucide.Rocket),
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        categories.forEach { cat ->
            val isSelected = isCategorySelected(cat, state)
            val inter = remember(cat.label) { MutableInteractionSource() }
            val hovered by inter.collectIsHoveredAsState()
            val bg by animateColorAsState(
                targetValue = when {
                    isSelected -> AppColors.accent
                    hovered -> AppColors.surfaceVariant
                    else -> AppColors.surface
                },
                animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                label = "searchCategoryBg",
            )
            val fg by animateColorAsState(
                targetValue = if (isSelected) AppColors.onAccent else if (hovered) AppColors.text else AppColors.textMuted,
                animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                label = "searchCategoryFg",
            )
            Box(
                modifier = Modifier
                    .mizukiPressFeedback(inter, pressedScale = 0.94f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                    .squircleBackground(color = bg, cornerRadius = 14.dp)
                    .squircleClip(cornerRadius = 14.dp)
                    .heightIn(min = 44.dp)
                    .hoverable(inter)
                    .tvFocusableClick(shape = MizukiSquircleShape(14.dp), interactionSource = inter, onClick = { applyCategoryFilter(cat, viewModel) })
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    cat.icon?.let { Icon(it, null, tint = fg, modifier = Modifier.size(15.dp)) }
                    Text(cat.label, color = fg, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
    }
}

private fun isCategorySelected(cat: CategoryPillData, state: SearchUiState): Boolean {
    if (cat.sort != null && state.selectedSort == cat.sort && state.selectedType == null && state.selectedGenres.isEmpty()) return true
    if (cat.format != null && state.selectedType == cat.format) return true
    if (cat.genre != null && state.selectedGenres.contains(cat.genre)) return true
    return false
}

private fun applyCategoryFilter(cat: CategoryPillData, viewModel: SearchViewModel) {
    val currentState = viewModel.uiState.value
    if (cat.format != null) {
        val newFormat = if (currentState.selectedType == cat.format) null else cat.format
        viewModel.applyPreset(
            keyword = currentState.keyword,
            selectedType = newFormat,
            selectedSort = currentState.selectedSort ?: "Popularity",
            selectedGenres = emptyList(),
            selectedSeason = currentState.selectedSeason,
            selectedYear = currentState.selectedYear,
            selectedStatus = currentState.selectedStatus,
            selectedCountry = currentState.selectedCountry,
        )
    } else if (cat.sort != null) {
        viewModel.applyPreset(
            keyword = currentState.keyword,
            selectedSort = cat.sort,
            selectedType = null,
            selectedGenres = emptyList(),
            selectedSeason = currentState.selectedSeason,
            selectedYear = currentState.selectedYear,
            selectedStatus = currentState.selectedStatus,
            selectedCountry = currentState.selectedCountry,
        )
    } else if (cat.genre != null) {
        val isCurrent = currentState.selectedGenres.contains(cat.genre)
        viewModel.applyPreset(
            keyword = currentState.keyword,
            selectedGenres = if (isCurrent) emptyList() else listOf(cat.genre),
            selectedSort = currentState.selectedSort ?: "Popularity",
            selectedType = null,
            selectedSeason = currentState.selectedSeason,
            selectedYear = currentState.selectedYear,
            selectedStatus = currentState.selectedStatus,
            selectedCountry = currentState.selectedCountry,
        )
    }
}

@Composable
private fun SearchIntentMosaic(
    state: SearchUiState,
    viewModel: SearchViewModel,
    compact: Boolean,
    reduceMotion: Boolean,
) {
    val tiles = listOf(
        Triple("Popular now", "Trending hits", Lucide.Flame) to {
            val current = viewModel.uiState.value
            viewModel.applyPreset(
                keyword = current.keyword,
                selectedSort = "Popularity",
                selectedType = null,
                selectedGenres = emptyList(),
                selectedSeason = current.selectedSeason,
                selectedYear = current.selectedYear,
                selectedStatus = current.selectedStatus,
                selectedCountry = current.selectedCountry,
            )
        },
        Triple("Movies", "Feature films", Lucide.Film) to {
            val current = viewModel.uiState.value
            viewModel.applyPreset(
                keyword = current.keyword,
                selectedType = if (current.selectedType == "Movie") null else "Movie",
                selectedSort = "Popularity",
                selectedGenres = emptyList(),
                selectedSeason = current.selectedSeason,
                selectedYear = current.selectedYear,
                selectedStatus = current.selectedStatus,
                selectedCountry = current.selectedCountry,
            )
        },
        Triple("Top rated", "Highest scores", Lucide.Star) to {
            val current = viewModel.uiState.value
            viewModel.applyPreset(
                keyword = current.keyword,
                selectedSort = "Score",
                selectedType = null,
                selectedGenres = emptyList(),
                selectedSeason = current.selectedSeason,
                selectedYear = current.selectedYear,
                selectedStatus = current.selectedStatus,
                selectedCountry = current.selectedCountry,
            )
        },
        Triple("Latest", "Just added", Lucide.Clock) to {
            val current = viewModel.uiState.value
            viewModel.applyPreset(
                keyword = current.keyword,
                selectedSort = "Latest",
                selectedType = null,
                selectedGenres = emptyList(),
                selectedSeason = current.selectedSeason,
                selectedYear = current.selectedYear,
                selectedStatus = current.selectedStatus,
                selectedCountry = current.selectedCountry,
            )
        },
    )
    if (compact) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            tiles.chunked(2).forEachIndexed { rowIndex, row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEachIndexed { col, (meta, action) ->
                        SearchIntentTile(meta.first, meta.second, meta.third, rowIndex * 2 + col, reduceMotion, Modifier.weight(1f), action)
                    }
                }
            }
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            tiles.forEachIndexed { index, (meta, action) ->
                SearchIntentTile(meta.first, meta.second, meta.third, index, reduceMotion, Modifier.weight(1f), action)
            }
        }
    }
}

@Composable
private fun SearchIntentTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    index: Int,
    reduceMotion: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "searchIntentBg",
    )
    Column(
        modifier = modifier
            .height(108.dp)
            .mizukiCardEntrance(index = index, key = "searchIntent", reduceMotion = reduceMotion)
            .mizukiPressFeedback(inter, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
            .squircleBackground(color = bg, cornerRadius = 20.dp)
            .squircleClip(cornerRadius = 20.dp)
            .hoverable(inter)
            .tvFocusableClick(shape = MizukiSquircleShape(20.dp), interactionSource = inter, onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Icon(icon, null, tint = AppColors.accent, modifier = Modifier.size(18.dp))
        Column {
            Text(title, color = AppColors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = AppColors.textMuted, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun DiscoverSpotlightBanner(
    item: AnimeItem,
    reduceMotion: Boolean,
    tall: Boolean,
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier.fillMaxWidth().mizukiCardEntrance(index = 2, key = item.activeSlug, reduceMotion = reduceMotion),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Spotlight", color = AppColors.text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (tall) 240.dp else 188.dp)
                .mizukiPressFeedback(inter, pressedScale = 0.98f, hoveredScale = 1.015f, reduceMotion = reduceMotion)
                .squircleBackground(color = AppColors.surface, cornerRadius = 24.dp)
                .squircleClip(cornerRadius = 24.dp)
                .hoverable(inter)
                .tvFocusableClick(shape = MizukiSquircleShape(24.dp), interactionSource = inter, onClick = onClick),
        ) {
            val url = when {
                item.imageUrl.startsWith("http") -> item.imageUrl
                item.imageUrl.isNotBlank() -> com.r3ap3redit.anisurgex.data.services.ProjectRMirrors.posterUrl(item.imageUrl)
                else -> ""
            }
            AsyncImage(model = url, contentDescription = item.resolveDisplayTitle(), contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.88f))),
                ),
            )
            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(item.resolveDisplayTitle(), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    listOfNotNull(item.type, item.epCount?.takeIf { it > 0 }?.let { "$it Eps" }).joinToString(" · ").ifBlank { "Open title" },
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun ActiveFilterChipsRow(state: SearchUiState, viewModel: SearchViewModel, reduceMotion: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        state.selectedGenres.forEach { genre ->
            ActiveChip(genre, reduceMotion) { viewModel.onGenreToggle(genre) }
        }
        state.selectedType?.let { ActiveChip(it, reduceMotion) { viewModel.onTypeChange(null) } }
        state.selectedSeason?.let { ActiveChip(it, reduceMotion) { viewModel.onSeasonChange(null) } }
        state.selectedYear?.let { ActiveChip(it, reduceMotion) { viewModel.onYearChange(null) } }
        state.selectedStatus?.let { ActiveChip(it, reduceMotion) { viewModel.onStatusChange(null) } }
        state.selectedCountry?.let { ActiveChip(it, reduceMotion) { viewModel.onCountryChange(null) } }
        val interClear = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .heightIn(min = 44.dp)
                .mizukiPressFeedback(interClear, reduceMotion = reduceMotion)
                .squircleBackground(color = AppColors.surface, cornerRadius = 12.dp)
                .squircleClip(cornerRadius = 12.dp)
                .hoverable(interClear)
                .tvFocusableClick(shape = MizukiSquircleShape(12.dp), interactionSource = interClear, onClick = { viewModel.clearFilters() })
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Lucide.RotateCcw, null, tint = AppColors.textMuted, modifier = Modifier.size(12.dp))
                Text("Clear all", color = AppColors.textMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun ActiveChip(label: String, reduceMotion: Boolean, onRemove: () -> Unit) {
    val inter = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .mizukiPressFeedback(inter, pressedScale = 0.95f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 12.dp)
            .squircleClip(cornerRadius = 12.dp)
            .hoverable(inter)
            .tvFocusableClick(shape = MizukiSquircleShape(12.dp), interactionSource = inter, onClick = onRemove)
            .heightIn(min = 44.dp)
            .padding(start = 12.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(label, color = AppColors.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Icon(Lucide.X, "Remove", tint = AppColors.textMuted, modifier = Modifier.size(12.dp))
    }
}

@Composable
private fun SearchEmptyCard(
    title: String,
    subtitle: String,
    resetLabel: String,
    reduceMotion: Boolean,
    onReset: () -> Unit,
) {
    val resetInter = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp)
            .mizukiCardEntrance(index = 0, key = "searchEmpty", reduceMotion = reduceMotion)
            .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.SheetRadius)
            .squircleClip(cornerRadius = MizukiShape.SheetRadius)
            .padding(vertical = 36.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(Lucide.Search, null, tint = AppColors.textMuted, modifier = Modifier.size(24.dp))
        Text(title, color = AppColors.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = AppColors.textMuted, fontSize = 13.sp, textAlign = TextAlign.Center)
        Box(
            modifier = Modifier
                .mizukiPressFeedback(resetInter, reduceMotion = reduceMotion)
                .squircleBackground(color = AppColors.accent, cornerRadius = 14.dp)
                .squircleClip(cornerRadius = 14.dp)
                .heightIn(min = 44.dp)
                .hoverable(resetInter)
                .tvFocusableClick(shape = MizukiSquircleShape(14.dp), interactionSource = resetInter, onClick = onReset)
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(resetLabel, color = AppColors.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchFilterModalSheet(
    state: SearchUiState,
    viewModel: SearchViewModel,
    reduceMotion: Boolean,
    onDismiss: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val recentYears = remember { KUUDERE_YEARS.take(8) }
    val earlierYears = remember { KUUDERE_YEARS.drop(8) }
    var showEarlierYears by remember { mutableStateOf(state.selectedYear in earlierYears) }
    val yearChevronRotation = rememberMizukiChevronRotation(showEarlierYears, reduceMotion)
    val resetInter = remember { MutableInteractionSource() }
    val applyInter = remember { MutableInteractionSource() }
    val expandYearsInter = remember { MutableInteractionSource() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = true, dismissOnClickOutside = true),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = if (maxWidth >= 960.dp) 720.dp else if (maxWidth >= 600.dp) 640.dp else 540.dp)
                    .heightIn(max = maxHeight * 0.92f)
                    .navigationBarsPadding()
                    .mizukiCardEntrance(index = 0, key = "searchFilterSheet", riseDistance = 16.dp, reduceMotion = reduceMotion)
                    .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.SheetRadius)
                    .squircleClip(cornerRadius = MizukiShape.SheetRadius)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                    .padding(horizontal = 22.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    Modifier.align(Alignment.CenterHorizontally).width(38.dp).height(4.dp)
                        .squircleBackground(color = AppColors.text.copy(alpha = 0.16f), cornerRadius = 2.dp)
                        .squircleClip(cornerRadius = 2.dp),
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.filters, color = AppColors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .mizukiPressFeedback(resetInter, reduceMotion = reduceMotion)
                            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 10.dp)
                            .squircleClip(cornerRadius = 10.dp)
                            .hoverable(resetInter)
                            .tvFocusableClick(shape = MizukiSquircleShape(12.dp), interactionSource = resetInter, onClick = { viewModel.clearFilters() })
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(strings.resetFilters, color = AppColors.text, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Column(
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    FilterGroupTitle(strings.sortBy)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        KUUDERE_SORTS.forEach { sort ->
                            FilterSelectChip(sort, state.selectedSort == sort, reduceMotion) { viewModel.onSortChange(sort) }
                        }
                    }
                    FilterGroupTitle(strings.genres)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        KUUDERE_GENRES.forEach { genre ->
                            FilterSelectChip(genre, state.selectedGenres.contains(genre), reduceMotion) { viewModel.onGenreToggle(genre) }
                        }
                    }
                    FilterGroupTitle(strings.format)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        KUUDERE_FORMATS.forEach { fmt ->
                            FilterSelectChip(fmt, state.selectedType == fmt, reduceMotion) {
                                viewModel.onTypeChange(if (state.selectedType == fmt) null else fmt)
                            }
                        }
                    }
                    FilterGroupTitle(strings.season)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        KUUDERE_SEASONS.forEach { season ->
                            FilterSelectChip(season, state.selectedSeason == season, reduceMotion) {
                                viewModel.onSeasonChange(if (state.selectedSeason == season) null else season)
                            }
                        }
                    }
                    FilterGroupTitle("Status")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        KUUDERE_STATUSES.forEach { status ->
                            FilterSelectChip(status, state.selectedStatus == status, reduceMotion) {
                                viewModel.onStatusChange(if (state.selectedStatus == status) null else status)
                            }
                        }
                    }
                    FilterGroupTitle("Origin")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        KUUDERE_ORIGINS.forEach { origin ->
                            FilterSelectChip(origin, state.selectedCountry == origin, reduceMotion) {
                                viewModel.onCountryChange(if (state.selectedCountry == origin) null else origin)
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        FilterGroupTitle("Year")
                        Row(
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .mizukiPressFeedback(expandYearsInter, reduceMotion = reduceMotion)
                                .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 10.dp)
                                .squircleClip(cornerRadius = 10.dp)
                                .hoverable(expandYearsInter)
                                .tvFocusableClick(shape = MizukiSquircleShape(10.dp), interactionSource = expandYearsInter, onClick = { showEarlierYears = !showEarlierYears })
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(if (showEarlierYears) "Less years" else "1975–${earlierYears.first()}", color = AppColors.textMuted, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                            Icon(Lucide.ChevronDown, null, tint = AppColors.textMuted, modifier = Modifier.size(13.dp).graphicsLayer { rotationZ = yearChevronRotation })
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        recentYears.forEach { year ->
                            FilterSelectChip(year, state.selectedYear == year, reduceMotion) {
                                viewModel.onYearChange(if (state.selectedYear == year) null else year)
                            }
                        }
                    }
                    MizukiExpandableContent(visible = showEarlierYears, reduceMotion = reduceMotion) {
                        FlowRow(modifier = Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            earlierYears.forEach { year ->
                                FilterSelectChip(year, state.selectedYear == year, reduceMotion) {
                                    viewModel.onYearChange(if (state.selectedYear == year) null else year)
                                }
                            }
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .mizukiPressFeedback(applyInter, pressedScale = 0.97f, hoveredScale = 1.015f, reduceMotion = reduceMotion)
                        .squircleBackground(color = AppColors.accent, cornerRadius = 15.dp)
                        .squircleClip(cornerRadius = 15.dp)
                        .hoverable(applyInter)
                        .tvFocusableClick(shape = MizukiSquircleShape(15.dp), interactionSource = applyInter, onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Apply Filters", color = AppColors.onAccent, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun FilterGroupTitle(title: String) {
    Text(title.uppercase(), color = AppColors.textDim, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
}

@Composable
private fun FilterSelectChip(label: String, isSelected: Boolean, reduceMotion: Boolean, onClick: () -> Unit) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = when {
            isSelected -> AppColors.accent
            hovered -> AppColors.text.copy(alpha = 0.14f)
            else -> AppColors.surfaceVariant
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "searchFilterChipBg",
    )
    val fg by animateColorAsState(
        targetValue = if (isSelected) AppColors.onAccent else AppColors.text,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "searchFilterChipFg",
    )
    Box(
        modifier = Modifier
            .mizukiPressFeedback(inter, pressedScale = 0.94f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
            .squircleBackground(color = bg, cornerRadius = MizukiShape.ControlRadius)
            .squircleClip(cornerRadius = MizukiShape.ControlRadius)
            .heightIn(min = 44.dp)
            .hoverable(inter)
            .tvFocusableClick(shape = MizukiSquircleShape(MizukiShape.ControlRadius), interactionSource = inter, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = fg, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
    }
}

val KUUDERE_GENRES = listOf(
    "Action", "Adventure", "Comedy", "Drama", "Ecchi", "Fantasy",
    "Hentai", "Horror", "Mahou Shoujo", "Mecha", "Music", "Mystery",
    "Psychological", "Romance", "Sci-Fi", "Slice of Life",
    "Sports", "Supernatural", "Suspense", "Thriller",
)
private val KUUDERE_SORTS = listOf("Popularity", "Latest", "Score", "Year", "Episodes")
private val KUUDERE_SEASONS = listOf("Winter", "Spring", "Summer", "Fall")
private val KUUDERE_YEARS = (2027 downTo 1975).map { it.toString() }
private val KUUDERE_STATUSES = listOf("Finished", "Releasing", "Not Yet Released", "Cancelled")
private val KUUDERE_FORMATS = listOf("TV", "TV Short", "Movie", "Special", "OVA", "ONA", "Music")
private val KUUDERE_ORIGINS = listOf("Japan", "South Korea", "China", "Taiwan")

private fun countActiveFilters(state: SearchUiState): Int {
    var count = state.selectedGenres.size
    if (state.selectedType != null) count++
    if (state.selectedSeason != null) count++
    if (state.selectedYear != null) count++
    if (state.selectedStatus != null) count++
    if (state.selectedCountry != null) count++
    return count
}

private fun hasActiveFilters(state: SearchUiState): Boolean = countActiveFilters(state) > 0
