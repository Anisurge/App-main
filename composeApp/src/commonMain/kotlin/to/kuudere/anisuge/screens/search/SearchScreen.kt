package com.r3ap3redit.anisurgex.screens.search

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.r3ap3redit.anisurgex.ui.mizukiWindowClass
import com.r3ap3redit.anisurgex.ui.OfflineState
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberBrowseGridState
import com.r3ap3redit.anisurgex.ui.rememberMizukiChevronRotation
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onAnimeClick: (String) -> Unit,
    onBack: () -> Unit = {},
    onExit: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsState()
    val strings = LocalAppStrings.current
    val reduceMotion = rememberMizukiReduceMotion()
    val scrollState = rememberBrowseGridState(state.browseQueryKey())
    var showFilterSheet by remember { mutableStateOf(false) }

    // Infinite-scroll collector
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

    Scaffold(
        containerColor = Color.Transparent,
    ) { paddingValues ->
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .background(AppColors.background)
                .padding(paddingValues),
        ) {
            val windowClass = mizukiWindowClass(maxWidth)
            val columns = when (windowClass) {
                MizukiWindowClass.Compact -> GridCells.Fixed(3)
                MizukiWindowClass.Medium -> GridCells.Fixed(4)
                MizukiWindowClass.Expanded -> GridCells.Fixed(6)
            }
            val hPadding = when (windowClass) {
                MizukiWindowClass.Compact -> 14.dp
                MizukiWindowClass.Medium -> 20.dp
                MizukiWindowClass.Expanded -> 24.dp
            }
            val itemSpacing = if (windowClass == MizukiWindowClass.Compact) 12.dp else 16.dp
            val showOffline = state.isOffline && state.results.isEmpty()

            if (showOffline) {
                OfflineState(onRetry = { viewModel.search() }, isLoading = state.isLoading)
            } else {
                LazyVerticalGrid(
                    columns = columns,
                    state = scrollState,
                    modifier = Modifier.fillMaxSize().testTag("search-results"),
                    contentPadding = PaddingValues(
                        start = hPadding,
                        end = hPadding,
                        top = 8.dp,
                        bottom = LocalNavDockLayout.current.contentClearance,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                    verticalArrangement = Arrangement.spacedBy(itemSpacing),
                ) {
                    // 0. Page title
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(
                            modifier = Modifier
                                .padding(top = 8.dp, bottom = 4.dp)
                                .mizukiCardEntrance(index = 0, key = "searchHeader", reduceMotion = reduceMotion),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                "Discover",
                                color = AppColors.text,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-0.9).sp,
                            )
                            Text(
                                "Search anime, browse genres and trending picks",
                                color = AppColors.textMuted,
                                fontSize = 13.5.sp,
                            )
                        }
                    }

                    // 1. Search Bar
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        SearchInputBar(
                            value = state.keyword,
                            onValueChange = viewModel::onKeywordChange,
                            onSearch = { viewModel.search() },
                            onOpenFilters = { showFilterSheet = true },
                            activeFilterCount = countActiveFilters(state),
                            reduceMotion = reduceMotion,
                        )
                    }

                    // 2. Horizontal Category Pills
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        CategoryPillsRow(
                            state = state,
                            viewModel = viewModel,
                            reduceMotion = reduceMotion,
                        )
                    }

                    // 3. Featured Bento Cards + Spotlight Banner (when no search query is typed)
                    if (state.keyword.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            PresetBentoSection(
                                state = state,
                                viewModel = viewModel,
                                reduceMotion = reduceMotion,
                            )
                        }

                        val heroItem = state.results.firstOrNull()
                        if (heroItem != null) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                DiscoverSpotlightBanner(
                                    item = heroItem,
                                    reduceMotion = reduceMotion,
                                    onClick = { onAnimeClick(heroItem.activeSlug) },
                                )
                            }
                        }
                    }

                    // 4. Active Filter Chips
                    if (hasActiveFilters(state)) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            ActiveFilterChipsRow(
                                state = state,
                                viewModel = viewModel,
                                reduceMotion = reduceMotion,
                            )
                        }
                    }

                    // 5. Results Header
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = if (state.keyword.isNotBlank() || hasActiveFilters(state)) strings.search else "Browse All",
                                color = AppColors.text,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp,
                            )

                            Box(
                                modifier = Modifier
                                    .squircleBackground(color = AppColors.surface, cornerRadius = 10.dp)
                                    .squircleClip(cornerRadius = 10.dp)
                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                            ) {
                                Text(
                                    text = strings.resultsCount(
                                        if (state.total > 0) state.total else state.results.size,
                                    ),
                                    color = AppColors.textMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    // 6. Anime Results Grid / Loading / Empty
                    if (state.isLoading && state.results.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            MizukiPosterGridSkeleton(
                                modifier = Modifier.padding(top = 6.dp),
                                rows = 2,
                            )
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
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem(),
                                onClick = { onAnimeClick(anime.activeSlug) },
                            )
                        }
                    }

                    if (state.isLoadingMore && !state.isLoading) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(
                                    color = AppColors.accent,
                                    modifier = Modifier.size(28.dp),
                                    strokeWidth = 2.dp,
                                )
                            }
                        }
                    }
                }
            }

            if (showFilterSheet) {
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

// ─── 1. Borderless Squircle Search Bar ───────────────────────────────────────
@Composable
private fun SearchInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    onOpenFilters: () -> Unit,
    activeFilterCount: Int,
    reduceMotion: Boolean,
) {
    val strings = LocalAppStrings.current
    var isFocused by remember { mutableStateOf(false) }
    val interClear = remember { MutableInteractionSource() }
    val clearHovered by interClear.collectIsHoveredAsState()
    val interFilter = remember { MutableInteractionSource() }
    val filterHovered by interFilter.collectIsHoveredAsState()

    val barBg by animateColorAsState(
        targetValue = if (isFocused) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "searchBarBg",
    )
    val searchIconTint by animateColorAsState(
        targetValue = if (isFocused) AppColors.text else AppColors.textMuted,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "searchIconTint",
    )
    val clearBg by animateColorAsState(
        targetValue = if (clearHovered) AppColors.text.copy(alpha = 0.22f) else AppColors.text.copy(alpha = 0.12f),
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "searchClearBg",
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
                .height(50.dp)
                .squircleBackground(color = barBg, cornerRadius = 16.dp)
                .squircleClip(cornerRadius = 16.dp)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    Lucide.Search,
                    contentDescription = null,
                    tint = searchIconTint,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            text = "Search anime, studios, genres…",
                            color = AppColors.textDim,
                            fontSize = 15.sp,
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isFocused = it.isFocused },
                        textStyle = TextStyle(
                            color = AppColors.text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                        singleLine = true,
                        cursorBrush = SolidColor(AppColors.accent),
                    )
                }

                if (value.isNotEmpty()) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .mizukiPressFeedback(interClear, pressedScale = 0.90f, hoveredScale = 1.06f, reduceMotion = reduceMotion)
                            .hoverable(interClear)
                            .clickable(
                                interactionSource = interClear,
                                indication = null,
                            ) { onValueChange("") },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(clearBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Lucide.X,
                                contentDescription = strings.clearLabel,
                                tint = AppColors.text,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .mizukiPressFeedback(interFilter, pressedScale = 0.94f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                .height(50.dp)
                .squircleBackground(color = filterBg, cornerRadius = 16.dp)
                .squircleClip(cornerRadius = 16.dp)
                .hoverable(interFilter)
                .clickable(
                    interactionSource = interFilter,
                    indication = null,
                    onClick = onOpenFilters,
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    Lucide.SlidersHorizontal,
                    contentDescription = strings.filters,
                    tint = filterFg,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = if (hasFilters) "$activeFilterCount" else "Filters",
                    color = filterFg,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

// ─── 2. Category Pills ───────────────────────────────────────────────────────
private data class CategoryPillData(
    val label: String,
    val sort: String? = null,
    val format: String? = null,
    val genre: String? = null,
    val icon: ImageVector? = null,
)

@Composable
private fun CategoryPillsRow(
    state: SearchUiState,
    viewModel: SearchViewModel,
    reduceMotion: Boolean,
) {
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
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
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
                targetValue = when {
                    isSelected -> AppColors.onAccent
                    hovered -> AppColors.text
                    else -> AppColors.textMuted
                },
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
                    .clickable(
                        interactionSource = inter,
                        indication = null,
                    ) { applyCategoryFilter(cat, viewModel) }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (cat.icon != null) {
                        Icon(
                            cat.icon,
                            contentDescription = null,
                            tint = fg,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                    Text(
                        text = cat.label,
                        color = fg,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        letterSpacing = (-0.1).sp,
                    )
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
        val newGenres = if (isCurrent) emptyList() else listOf(cat.genre)
        viewModel.applyPreset(
            keyword = currentState.keyword,
            selectedGenres = newGenres,
            selectedSort = currentState.selectedSort ?: "Popularity",
            selectedType = null,
            selectedSeason = currentState.selectedSeason,
            selectedYear = currentState.selectedYear,
            selectedStatus = currentState.selectedStatus,
            selectedCountry = currentState.selectedCountry,
        )
    }
}

// ─── 3. Featured Preset Bento Cards ──────────────────────────────────────────
@Composable
private fun PresetBentoSection(
    state: SearchUiState,
    viewModel: SearchViewModel,
    reduceMotion: Boolean,
) {
    val popularActive = state.selectedSort == "Popularity" && state.selectedType == null && state.selectedGenres.isEmpty()
    val moviesActive = state.selectedType == "Movie"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PresetBentoTile(
            title = "Popular",
            subtitle = "Top airings & hits",
            badge = "Trending",
            icon = Lucide.Flame,
            selected = popularActive,
            index = 0,
            reduceMotion = reduceMotion,
            modifier = Modifier.weight(1f),
            onClick = {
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
        )

        PresetBentoTile(
            title = "Movies",
            subtitle = "High-rated feature films",
            badge = "Top",
            icon = Lucide.Film,
            selected = moviesActive,
            index = 1,
            reduceMotion = reduceMotion,
            modifier = Modifier.weight(1f),
            onClick = {
                val current = viewModel.uiState.value
                val newFormat = if (current.selectedType == "Movie") null else "Movie"
                viewModel.applyPreset(
                    keyword = current.keyword,
                    selectedType = newFormat,
                    selectedSort = "Popularity",
                    selectedGenres = emptyList(),
                    selectedSeason = current.selectedSeason,
                    selectedYear = current.selectedYear,
                    selectedStatus = current.selectedStatus,
                    selectedCountry = current.selectedCountry,
                )
            },
        )
    }
}

@Composable
private fun PresetBentoTile(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    selected: Boolean,
    index: Int,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val cardBg by animateColorAsState(
        targetValue = when {
            hovered -> AppColors.surfaceVariant
            selected -> AppColors.surfaceVariant.copy(alpha = 0.82f)
            else -> AppColors.surface
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "presetBentoBg",
    )

    Box(
        modifier = modifier
            .height(116.dp)
            .mizukiCardEntrance(index = index, key = "searchBento", reduceMotion = reduceMotion)
            .mizukiPressFeedback(inter, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
            .squircleBackground(color = cardBg, cornerRadius = MizukiShape.CardRadius)
            .squircleClip(cornerRadius = MizukiShape.CardRadius)
            .hoverable(inter)
            .clickable(
                interactionSource = inter,
                indication = null,
                onClick = onClick,
            )
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .squircleBackground(
                        color = if (selected) AppColors.accent else AppColors.text.copy(alpha = 0.09f),
                        cornerRadius = 11.dp,
                    )
                    .squircleClip(cornerRadius = 11.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (selected) AppColors.onAccent else AppColors.text,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                badge,
                color = AppColors.textMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .squircleBackground(color = AppColors.text.copy(alpha = 0.08f), cornerRadius = 9.dp)
                    .squircleClip(cornerRadius = 9.dp)
                    .padding(horizontal = 9.dp, vertical = 3.dp),
            )
        }
        Column(
            modifier = Modifier.align(Alignment.BottomStart),
        ) {
            Text(
                title,
                color = AppColors.text,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
            )
            Text(
                subtitle,
                color = AppColors.textMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 1.dp),
            )
        }
    }
}

// ─── 4. Discover Spotlight Hero Banner ───────────────────────────────────────
@Composable
private fun DiscoverSpotlightBanner(
    item: AnimeItem,
    reduceMotion: Boolean,
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .mizukiCardEntrance(index = 2, key = item.activeSlug, reduceMotion = reduceMotion),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "Spotlight",
            color = AppColors.text,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp,
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .mizukiPressFeedback(inter, pressedScale = 0.98f, hoveredScale = 1.015f, reduceMotion = reduceMotion)
                .squircleBackground(color = AppColors.surface, cornerRadius = 22.dp)
                .squircleClip(cornerRadius = 22.dp)
                .hoverable(inter)
                .clickable(
                    interactionSource = inter,
                    indication = null,
                    onClick = onClick,
                ),
        ) {
            val url = when {
                item.imageUrl.startsWith("http") -> item.imageUrl
                item.imageUrl.isNotBlank() -> com.r3ap3redit.anisurgex.data.services.ProjectRMirrors.posterUrl(item.imageUrl)
                else -> ""
            }

            AsyncImage(
                model = url,
                contentDescription = item.resolveDisplayTitle(),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.88f),
                            ),
                        ),
                    ),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(
                    modifier = Modifier.weight(1f).padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = item.resolveDisplayTitle(),
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.4).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val count = item.epCount
                        val chips = buildList {
                            item.type?.let { add(it) }
                            if (count != null && count > 0) add("$count Eps")
                        }
                        chips.forEach { chip ->
                            Text(
                                chip,
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .squircleBackground(color = Color.White.copy(alpha = 0.14f), cornerRadius = 9.dp)
                                    .squircleClip(cornerRadius = 9.dp)
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Text(
                            "Sub & Dub",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .squircleBackground(color = Color.White.copy(alpha = 0.22f), cornerRadius = 9.dp)
                                .squircleClip(cornerRadius = 9.dp)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                if ((item.score ?: 0) > 0) {
                    Row(
                        modifier = Modifier
                            .squircleBackground(color = Color.White.copy(alpha = 0.20f), cornerRadius = 11.dp)
                            .squircleClip(cornerRadius = 11.dp)
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            Lucide.Star,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = (item.score?.toDouble() ?: 0.0).let { d ->
                                val i = d.toInt()
                                if (d == i.toDouble()) "$i.0" else "${(d * 10).toInt() / 10.0}"
                            },
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

// ─── 5. Active Filter Chips Row ──────────────────────────────────────────────
@Composable
private fun ActiveFilterChipsRow(
    state: SearchUiState,
    viewModel: SearchViewModel,
    reduceMotion: Boolean,
) {
    val interClear = remember { MutableInteractionSource() }
    val clearHovered by interClear.collectIsHoveredAsState()
    val clearBg by animateColorAsState(
        targetValue = if (clearHovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "searchClearAllBg",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Active:",
            color = AppColors.textMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )

        state.selectedGenres.forEach { genre ->
            ActiveChip(label = genre, reduceMotion = reduceMotion, onRemove = { viewModel.onGenreToggle(genre) })
        }
        state.selectedType?.let { type ->
            ActiveChip(label = type, reduceMotion = reduceMotion, onRemove = { viewModel.onTypeChange(null) })
        }
        state.selectedSeason?.let { season ->
            ActiveChip(label = season, reduceMotion = reduceMotion, onRemove = { viewModel.onSeasonChange(null) })
        }
        state.selectedYear?.let { year ->
            ActiveChip(label = year, reduceMotion = reduceMotion, onRemove = { viewModel.onYearChange(null) })
        }
        state.selectedStatus?.let { status ->
            ActiveChip(label = status, reduceMotion = reduceMotion, onRemove = { viewModel.onStatusChange(null) })
        }
        state.selectedCountry?.let { country ->
            ActiveChip(label = country, reduceMotion = reduceMotion, onRemove = { viewModel.onCountryChange(null) })
        }

        Box(
            modifier = Modifier
                .mizukiPressFeedback(interClear, pressedScale = 0.94f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                .squircleBackground(color = clearBg, cornerRadius = 11.dp)
                .squircleClip(cornerRadius = 11.dp)
                .hoverable(interClear)
                .clickable(
                    interactionSource = interClear,
                    indication = null,
                ) { viewModel.clearFilters() }
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    Lucide.RotateCcw,
                    contentDescription = null,
                    tint = AppColors.textMuted,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = "Clear all",
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun ActiveChip(
    label: String,
    reduceMotion: Boolean,
    onRemove: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = if (hovered) AppColors.text.copy(alpha = 0.14f) else AppColors.surfaceVariant,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "searchActiveChipBg",
    )

    Row(
        modifier = Modifier
            .mizukiPressFeedback(inter, pressedScale = 0.95f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
            .squircleBackground(color = bg, cornerRadius = 11.dp)
            .squircleClip(cornerRadius = 11.dp)
            .hoverable(inter)
            .clickable(
                interactionSource = inter,
                indication = null,
                onClick = onRemove,
            )
            .heightIn(min = 44.dp)
            .padding(start = 12.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = label,
            color = AppColors.text,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Icon(
            imageVector = Lucide.X,
            contentDescription = "Remove",
            tint = AppColors.textMuted,
            modifier = Modifier.size(12.dp),
        )
    }
}

// ─── 6. Empty State Card ─────────────────────────────────────────────────────
@Composable
private fun SearchEmptyCard(
    title: String,
    subtitle: String,
    resetLabel: String,
    reduceMotion: Boolean,
    onReset: () -> Unit,
) {
    val resetInter = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .mizukiCardEntrance(index = 0, key = "searchEmpty", reduceMotion = reduceMotion)
                .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.SheetRadius)
                .squircleClip(cornerRadius = MizukiShape.SheetRadius)
                .padding(vertical = 36.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 16.dp)
                    .squircleClip(cornerRadius = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Lucide.Search,
                    contentDescription = null,
                    tint = AppColors.textMuted,
                    modifier = Modifier.size(24.dp),
                )
            }
            Text(
                text = title,
                color = AppColors.text,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp,
            )
            Text(
                text = subtitle,
                color = AppColors.textMuted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .mizukiPressFeedback(resetInter, pressedScale = 0.95f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                    .squircleBackground(color = AppColors.accent, cornerRadius = 14.dp)
                    .squircleClip(cornerRadius = 14.dp)
                    .heightIn(min = 44.dp)
                    .hoverable(resetInter)
                    .clickable(
                        interactionSource = resetInter,
                        indication = null,
                        onClick = onReset,
                    )
                    .padding(horizontal = 22.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = resetLabel,
                    color = AppColors.onAccent,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

// ─── 7. Borderless Squircle Filter Modal Sheet ───────────────────────────────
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
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        ),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            val sheetMaxHeight = maxHeight * 0.92f
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = if (maxWidth >= 960.dp) 720.dp else if (maxWidth >= 600.dp) 640.dp else 540.dp)
                    .heightIn(max = sheetMaxHeight)
                    .navigationBarsPadding()
                    .mizukiCardEntrance(index = 0, key = "searchFilterSheet", riseDistance = 16.dp, reduceMotion = reduceMotion)
                    .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.SheetRadius)
                    .squircleClip(cornerRadius = MizukiShape.SheetRadius)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .padding(horizontal = 22.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(38.dp)
                        .height(4.dp)
                        .squircleBackground(color = AppColors.text.copy(alpha = 0.16f), cornerRadius = 2.dp)
                        .squircleClip(cornerRadius = 2.dp),
                )

                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.filters,
                        color = AppColors.text,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp,
                    )
                    Box(
                        modifier = Modifier
                            .mizukiPressFeedback(resetInter, pressedScale = 0.94f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 10.dp)
                            .squircleClip(cornerRadius = 10.dp)
                            .heightIn(min = 44.dp)
                            .hoverable(resetInter)
                            .clickable(
                                interactionSource = resetInter,
                                indication = null,
                            ) { viewModel.clearFilters() }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = strings.resetFilters,
                            color = AppColors.text,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                FilterSectionDivider()

                // Scrollable filter groups
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Sort by
                    FilterGroupTitle(strings.sortBy)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        KUUDERE_SORTS.forEach { sort ->
                            FilterSelectChip(
                                label = sort,
                                isSelected = state.selectedSort == sort,
                                reduceMotion = reduceMotion,
                                onClick = { viewModel.onSortChange(sort) },
                            )
                        }
                    }

                    FilterSectionDivider()

                    // Genres
                    FilterGroupTitle(strings.genres)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        KUUDERE_GENRES.forEach { genre ->
                            FilterSelectChip(
                                label = genre,
                                isSelected = state.selectedGenres.contains(genre),
                                reduceMotion = reduceMotion,
                                onClick = { viewModel.onGenreToggle(genre) },
                            )
                        }
                    }

                    FilterSectionDivider()

                    // Format
                    FilterGroupTitle(strings.format)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        KUUDERE_FORMATS.forEach { fmt ->
                            FilterSelectChip(
                                label = fmt,
                                isSelected = state.selectedType == fmt,
                                reduceMotion = reduceMotion,
                                onClick = { viewModel.onTypeChange(if (state.selectedType == fmt) null else fmt) },
                            )
                        }
                    }

                    FilterSectionDivider()

                    // Season
                    FilterGroupTitle(strings.season)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        KUUDERE_SEASONS.forEach { season ->
                            FilterSelectChip(
                                label = season,
                                isSelected = state.selectedSeason == season,
                                reduceMotion = reduceMotion,
                                onClick = { viewModel.onSeasonChange(if (state.selectedSeason == season) null else season) },
                            )
                        }
                    }

                    FilterSectionDivider()

                    // Status
                    FilterGroupTitle("Status")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        KUUDERE_STATUSES.forEach { status ->
                            FilterSelectChip(
                                label = status,
                                isSelected = state.selectedStatus == status,
                                reduceMotion = reduceMotion,
                                onClick = { viewModel.onStatusChange(if (state.selectedStatus == status) null else status) },
                            )
                        }
                    }

                    FilterSectionDivider()

                    // Origin
                    FilterGroupTitle("Origin")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        KUUDERE_ORIGINS.forEach { origin ->
                            FilterSelectChip(
                                label = origin,
                                isSelected = state.selectedCountry == origin,
                                reduceMotion = reduceMotion,
                                onClick = { viewModel.onCountryChange(if (state.selectedCountry == origin) null else origin) },
                            )
                        }
                    }

                    FilterSectionDivider()

                    // Year (recent years inline + expandable earlier archive)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilterGroupTitle("Year")
                        Row(
                            modifier = Modifier
                                .mizukiPressFeedback(expandYearsInter, pressedScale = 0.95f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                                .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 10.dp)
                                .squircleClip(cornerRadius = 10.dp)
                                .heightIn(min = 44.dp)
                                .hoverable(expandYearsInter)
                                .clickable(
                                    interactionSource = expandYearsInter,
                                    indication = null,
                                ) { showEarlierYears = !showEarlierYears }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = if (showEarlierYears) "Less years" else "1975–${earlierYears.first()}",
                                color = AppColors.textMuted,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Icon(
                                imageVector = Lucide.ChevronDown,
                                contentDescription = null,
                                tint = AppColors.textMuted,
                                modifier = Modifier
                                    .size(13.dp)
                                    .graphicsLayer { rotationZ = yearChevronRotation },
                            )
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        recentYears.forEach { year ->
                            FilterSelectChip(
                                label = year,
                                isSelected = state.selectedYear == year,
                                reduceMotion = reduceMotion,
                                onClick = { viewModel.onYearChange(if (state.selectedYear == year) null else year) },
                            )
                        }
                        val selectedOlderYear = state.selectedYear?.takeIf { it in earlierYears && !showEarlierYears }
                        if (selectedOlderYear != null) {
                            FilterSelectChip(
                                label = selectedOlderYear,
                                isSelected = true,
                                reduceMotion = reduceMotion,
                                onClick = { viewModel.onYearChange(null) },
                            )
                        }
                    }
                    MizukiExpandableContent(
                        visible = showEarlierYears,
                        reduceMotion = reduceMotion,
                    ) {
                        FlowRow(
                            modifier = Modifier.padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            earlierYears.forEach { year ->
                                FilterSelectChip(
                                    label = year,
                                    isSelected = state.selectedYear == year,
                                    reduceMotion = reduceMotion,
                                    onClick = { viewModel.onYearChange(if (state.selectedYear == year) null else year) },
                                )
                            }
                        }
                    }
                }

                // Apply button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .mizukiPressFeedback(applyInter, pressedScale = 0.97f, hoveredScale = 1.015f, reduceMotion = reduceMotion)
                        .squircleBackground(color = AppColors.accent, cornerRadius = 15.dp)
                        .squircleClip(cornerRadius = 15.dp)
                        .hoverable(applyInter)
                        .clickable(
                            interactionSource = applyInter,
                            indication = null,
                            onClick = onDismiss,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Apply Filters",
                        color = AppColors.onAccent,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterSectionDivider() {
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun FilterGroupTitle(title: String) {
    Text(
        text = title.uppercase(),
        color = AppColors.textDim,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(bottom = 2.dp),
    )
}

@Composable
private fun FilterSelectChip(
    label: String,
    isSelected: Boolean,
    reduceMotion: Boolean,
    onClick: () -> Unit,
) {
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
            .clickable(
                interactionSource = inter,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

// ─── Filter Constants ────────────────────────────────────────────────────────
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
