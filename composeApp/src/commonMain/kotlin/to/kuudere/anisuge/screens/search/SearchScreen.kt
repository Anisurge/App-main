package com.r3ap3redit.anisurgex.screens.search

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import com.r3ap3redit.anisurgex.screens.home.LocalNavDockLayout
import com.r3ap3redit.anisurgex.theme.MizukiUi
import com.composables.icons.lucide.Clock
import com.composables.icons.lucide.Film
import com.composables.icons.lucide.Flame
import com.composables.icons.lucide.Heart
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Rocket
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.SlidersHorizontal
import com.composables.icons.lucide.Star
import com.composables.icons.lucide.Tv
import com.composables.icons.lucide.X
import com.composables.icons.lucide.Zap
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.geometry.Offset as GeomOffset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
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
import com.r3ap3redit.anisurgex.data.models.AnimeItem
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.i18n.resolveDisplayTitle
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.AnimeCard
import com.r3ap3redit.anisurgex.ui.OfflineState
import com.r3ap3redit.anisurgex.ui.rememberBrowseGridState
import androidx.compose.ui.platform.testTag
import com.composables.icons.lucide.ArrowRight

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onAnimeClick: (String) -> Unit,
    onBack: () -> Unit = {},
    onExit: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val strings = LocalAppStrings.current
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
        containerColor = Color.Transparent
    ) { paddingValues ->
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .background(AppColors.background)
                // Respect status bar / scaffold insets (Search previously ignored paddingValues).
                .padding(paddingValues)
        ) {
            val isSmall = maxWidth < 800.dp
            val columns = if (isSmall) GridCells.Fixed(3) else GridCells.Adaptive(minSize = 160.dp)
            val hPadding = if (isSmall) 14.dp else 24.dp
            val itemSpacing = if (isSmall) 12.dp else 16.dp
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
                        bottom = LocalNavDockLayout.current.contentClearance
                    ),
                    horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                    verticalArrangement = Arrangement.spacedBy(itemSpacing)
                ) {
                    // 0. Page title
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(Modifier.padding(top = 8.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                        IosSearchBar(
                            value = state.keyword,
                            onValueChange = viewModel::onKeywordChange,
                            onSearch = { viewModel.search() },
                            onOpenFilters = { showFilterSheet = true },
                            activeFilterCount = countActiveFilters(state)
                        )
                    }

                    // 3. Horizontal Category Pills (Trending, Top Rated, Movies, Action, etc.)
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        IosCategoryPills(
                            state = state,
                            viewModel = viewModel
                        )
                    }

                    // 4. iOS Featured Squircle Cards (When no search query is typed)
                    if (state.keyword.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            IosPresetCardsSection(
                                viewModel = viewModel
                            )
                        }

                        // 5. Discover Highlight Banner Card (Hero poster card from top result)
                        val heroItem = state.results.firstOrNull()
                        if (heroItem != null) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                IosDiscoverHeroBanner(
                                    item = heroItem,
                                    onClick = { onAnimeClick(heroItem.activeSlug) }
                                )
                            }
                        }
                    }

                    // 6. Active Filter Badge Chips (if any filters active)
                    if (hasActiveFilters(state)) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            ActiveFilterChipsRow(
                                state = state,
                                viewModel = viewModel
                            )
                        }
                    }

                    // 7. Results Header
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (state.keyword.isNotBlank() || hasActiveFilters(state)) strings.search else "Browse All",
                                color = AppColors.text,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp
                            )

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(AppColors.surface)
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = strings.resultsCount(
                                        if (state.total > 0) state.total else state.results.size
                                    ),
                                    color = AppColors.textMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // 8. Anime Results Grid / Loading / Empty
                    if (state.isLoading && state.results.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            com.r3ap3redit.anisurgex.ui.MizukiPosterGridSkeleton(
                                modifier = Modifier.padding(top = 6.dp),
                                rows = 2,
                            )
                        }
                    } else if (!state.isLoading && state.results.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .squircleBackground(color = AppColors.surface, cornerRadius = 24.dp)
                                        .padding(vertical = 36.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(CircleShape)
                                            .background(AppColors.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Lucide.Search,
                                            contentDescription = null,
                                            tint = AppColors.textMuted,
                                            modifier = Modifier.size(26.dp),
                                        )
                                    }
                                    Text(
                                        text = strings.noResultsFound,
                                        color = AppColors.text,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = (-0.2).sp
                                    )
                                    Text(
                                        text = strings.tryAdjustingFilters,
                                        color = AppColors.textMuted,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 32.dp),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 4.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(AppColors.accent)
                                            .heightIn(min = 42.dp)
                                            .clickable { viewModel.clearFilters(); viewModel.onKeywordChange("") }
                                            .padding(horizontal = 22.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = strings.resetFilters,
                                            color = AppColors.onAccent,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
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
                                onClick = { onAnimeClick(anime.activeSlug) }
                            )
                        }
                    }

                    if (state.isLoadingMore && !state.isLoading) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = AppColors.accent,
                                    modifier = Modifier.size(28.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                        }
                    }
                }
            }

            // iOS Filter Sheet
            if (showFilterSheet) {
                IosFilterModalSheet(
                    state = state,
                    viewModel = viewModel,
                    onDismiss = { showFilterSheet = false }
                )
            }
        }
    }
}

// ─── 1. iOS Search Bar Component ─────────────────────────────────────────────
@Composable
private fun IosSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    onOpenFilters: () -> Unit,
    activeFilterCount: Int
) {
    val strings = LocalAppStrings.current
    var isFocused by remember { mutableStateOf(false) }
    val interClear = remember { MutableInteractionSource() }
    val clearHovered by interClear.collectIsHoveredAsState()
    val interFilter = remember { MutableInteractionSource() }
    val filterHovered by interFilter.collectIsHoveredAsState()
    val filterPressed by interFilter.collectIsPressedAsState()
    val filterScale by animateFloatAsState(
        targetValue = when {
            filterPressed -> 0.92f
            filterHovered -> 1.04f
            else -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "searchFilterScale",
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (isFocused) AppColors.surfaceVariant else AppColors.surface)
                    .then(
                        if (isFocused) Modifier.border(1.dp, AppColors.text.copy(alpha = 0.24f), RoundedCornerShape(999.dp))
                        else Modifier
                    )
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Lucide.Search,
                        contentDescription = null,
                        tint = if (isFocused) AppColors.text else AppColors.textMuted,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            Text(
                                text = "Search anime, studios, genres…",
                                color = AppColors.textDim,
                                fontSize = 15.sp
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
                                fontWeight = FontWeight.Medium
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                            singleLine = true,
                            cursorBrush = SolidColor(AppColors.accent)
                        )
                    }

                    if (value.isNotEmpty()) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(
                                    if (clearHovered) AppColors.text.copy(alpha = 0.20f)
                                    else AppColors.text.copy(alpha = 0.12f)
                                )
                                .hoverable(interClear)
                                .clickable { onValueChange("") },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Lucide.X,
                                contentDescription = strings.clearLabel,
                                tint = AppColors.text,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }

            // Filter pill button
            val hasFilters = activeFilterCount > 0
            val filterBg = when {
                hasFilters -> AppColors.accent
                filterHovered -> AppColors.surfaceVariant
                else -> AppColors.surface
            }

            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = filterScale
                        scaleY = filterScale
                    }
                    .height(50.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(filterBg)
                    .hoverable(interFilter)
                    .clickable(
                        interactionSource = interFilter,
                        indication = null,
                        onClick = onOpenFilters,
                    )
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        Lucide.SlidersHorizontal,
                        contentDescription = strings.filters,
                        tint = if (hasFilters) AppColors.onAccent else AppColors.text,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (hasFilters) "$activeFilterCount" else "Filters",
                        color = if (hasFilters) AppColors.onAccent else AppColors.text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

// ─── 2. iOS Category Pills ────────────────────────────────────────────────────
private data class CategoryPillData(
    val label: String,
    val sort: String? = null,
    val format: String? = null,
    val genre: String? = null,
    val icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    val activeColor: Color = Color.Unspecified,
)

@Composable
private fun IosCategoryPills(
    state: SearchUiState,
    viewModel: SearchViewModel
) {
    val categories = listOf(
        CategoryPillData("Trending", sort = "Popularity", icon = Lucide.Flame),
        CategoryPillData("Top Rated", sort = "Score", icon = Lucide.Star),
        CategoryPillData("Latest", sort = "Latest", icon = Lucide.Clock),
        CategoryPillData("Movies", format = "Movie", icon = Lucide.Film),
        CategoryPillData("TV Shows", format = "TV", icon = Lucide.Tv),
        CategoryPillData("Action", genre = "Action", icon = Lucide.Zap),
        CategoryPillData("Romance", genre = "Romance", icon = Lucide.Heart),
        CategoryPillData("Sci-Fi", genre = "Sci-Fi", icon = Lucide.Rocket),
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        categories.forEach { cat ->
            val isSelected = isCategorySelected(cat, state)
            val resolvedColor = if (cat.activeColor != Color.Unspecified) cat.activeColor else AppColors.accent
            val inter = remember { MutableInteractionSource() }
            val hovered by inter.collectIsHoveredAsState()
            val isPressed by inter.collectIsPressedAsState()
            val pillScale by animateFloatAsState(
                targetValue = when {
                    isPressed -> 0.92f
                    isSelected -> 1.05f
                    hovered -> 1.02f
                    else -> 1.0f
                },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                label = "searchCategoryPillScale",
            )

            val bg = when {
                isSelected -> AppColors.accent
                hovered -> AppColors.surfaceVariant
                else -> AppColors.surface
            }

            val textColor = when {
                isSelected -> AppColors.onAccent
                hovered -> AppColors.text
                else -> AppColors.textMuted
            }
            val iconTint = when {
                isSelected -> AppColors.onAccent
                hovered -> AppColors.text
                else -> AppColors.textMuted
            }

            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = pillScale
                        scaleY = pillScale
                    }
                    .clip(RoundedCornerShape(999.dp))
                    .background(bg)
                    .heightIn(min = 38.dp)
                    .hoverable(inter)
                    .clickable(
                        interactionSource = inter,
                        indication = null,
                    ) { applyCategoryFilter(cat, viewModel) }
                    .padding(horizontal = 15.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (cat.icon != null) {
                        Icon(
                            cat.icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                    Text(
                        text = cat.label,
                        color = textColor,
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

// ─── 3. iOS Featured Presets Cards (Bento Style) ──────────────────────────────
@Composable
private fun IosPresetCardsSection(
    viewModel: SearchViewModel
) {
    val interPopular = remember { MutableInteractionSource() }
    val popHovered by interPopular.collectIsHoveredAsState()
    val popPressed by interPopular.collectIsPressedAsState()
    val popScale by animateFloatAsState(
        targetValue = when {
            popPressed -> 0.94f
            popHovered -> 1.03f
            else -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "popCardScale",
    )

    val interMovies = remember { MutableInteractionSource() }
    val movHovered by interMovies.collectIsHoveredAsState()
    val movPressed by interMovies.collectIsPressedAsState()
    val movScale by animateFloatAsState(
        targetValue = when {
            movPressed -> 0.94f
            movHovered -> 1.03f
            else -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "movCardScale",
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Popular Anime — quiet dark cinema bento card
        Box(
            modifier = Modifier
                .weight(1f)
                .height(116.dp)
                .graphicsLayer {
                    scaleX = popScale
                    scaleY = popScale
                }
                .squircleBackground(
                    color = if (popHovered) AppColors.surfaceVariant else AppColors.surface,
                    cornerRadius = 20.dp,
                )
                .squircleClip(cornerRadius = 20.dp)
                .hoverable(interPopular)
                .clickable(
                    interactionSource = interPopular,
                    indication = null,
                ) {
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
                }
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
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Lucide.Flame,
                        contentDescription = null,
                        tint = AppColors.text,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    "Trending",
                    color = AppColors.textMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                )
            }
            Column(
                modifier = Modifier.align(Alignment.BottomStart),
            ) {
                Text(
                    "Popular",
                    color = AppColors.text,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                )
                Text(
                    "Top airings & hits",
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(top = 1.dp),
                )
            }
        }

        // Feature Movies — quiet dark cinema bento card
        Box(
            modifier = Modifier
                .weight(1f)
                .height(116.dp)
                .graphicsLayer {
                    scaleX = movScale
                    scaleY = movScale
                }
                .squircleBackground(
                    color = if (movHovered) AppColors.surfaceVariant else AppColors.surface,
                    cornerRadius = 20.dp,
                )
                .squircleClip(cornerRadius = 20.dp)
                .hoverable(interMovies)
                .clickable(
                    interactionSource = interMovies,
                    indication = null,
                ) {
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
                }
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
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Lucide.Film,
                        contentDescription = null,
                        tint = AppColors.text,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    "Top",
                    color = AppColors.textMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                )
            }
            Column(
                modifier = Modifier.align(Alignment.BottomStart),
            ) {
                Text(
                    "Movies",
                    color = AppColors.text,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                )
                Text(
                    "High-rated feature films",
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(top = 1.dp),
                )
            }
        }
    }
}

@Composable
private fun PresetCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    badgeText: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val isPressed by inter.collectIsPressedAsState()
    val cardScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.94f
            hovered -> 1.03f
            else -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "presetCardScale",
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .clip(MizukiUi.CornerCard)
            .background(if (hovered) MizukiUi.SurfaceElevated else MizukiUi.SurfaceGrouped)
            .border(
                BorderStroke(
                    0.5.dp,
                    if (hovered) MizukiUi.Separator.copy(alpha = 0.35f) else MizukiUi.Separator
                ),
                MizukiUi.CornerCard
            )
            .hoverable(inter)
            .clickable(
                interactionSource = inter,
                indication = null,
                onClick = onClick,
            )
            .padding(16.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MizukiUi.SurfaceElevated)
                        .border(BorderStroke(0.5.dp, MizukiUi.Separator), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (badgeText != null) {
                    Box(
                        modifier = Modifier
                            .clip(MizukiUi.CornerSmall)
                            .background(MizukiUi.Blue)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp
                )
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                Icon(
                    imageVector = Lucide.ArrowRight,
                    contentDescription = null,
                    tint = AppColors.textMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// ─── 4. iOS Discover Hero Banner Card ─────────────────────────────────────────
@Composable
private fun IosDiscoverHeroBanner(
    item: AnimeItem,
    onClick: () -> Unit
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val isPressed by inter.collectIsPressedAsState()
    val bannerScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.96f
            hovered -> 1.02f
            else -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "heroBannerScale",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Spotlight",
            color = AppColors.text,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .graphicsLayer {
                    scaleX = bannerScale
                    scaleY = bannerScale
                }
                .squircleClip(cornerRadius = 22.dp)
                .background(AppColors.surface)
                .then(
                    if (hovered) Modifier.border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                    else Modifier
                )
                .hoverable(inter)
                .clickable(
                    interactionSource = inter,
                    indication = null,
                    onClick = onClick,
                )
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
                modifier = Modifier.fillMaxSize()
            )

            // Cinema bottom scrim — no boxy floating sub-card
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.88f)
                            )
                        )
                    )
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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.resolveDisplayTitle(),
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.4).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Text(
                            "Sub & Dub",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.22f))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                if ((item.score ?: 0) > 0) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.20f))
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Lucide.Star,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = (item.score?.toDouble() ?: 0.0).let { d ->
                                val i = d.toInt()
                                if (d == i.toDouble()) "$i.0" else "${(d * 10).toInt() / 10.0}"
                            },
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ─── 5. Active Filters Chips Row ──────────────────────────────────────────────
@Composable
private fun ActiveFilterChipsRow(
    state: SearchUiState,
    viewModel: SearchViewModel
) {
    val interClear = remember { MutableInteractionSource() }
    val clearHovered by interClear.collectIsHoveredAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Active:",
            color = AppColors.textMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )

        state.selectedGenres.forEach { genre ->
            ActiveChip(label = genre, onRemove = { viewModel.onGenreToggle(genre) })
        }
        state.selectedType?.let { type ->
            ActiveChip(label = type, onRemove = { viewModel.onTypeChange(null) })
        }
        state.selectedSeason?.let { season ->
            ActiveChip(label = season, onRemove = { viewModel.onSeasonChange(null) })
        }
        state.selectedYear?.let { year ->
            ActiveChip(label = year, onRemove = { viewModel.onYearChange(null) })
        }
        state.selectedStatus?.let { status ->
            ActiveChip(label = status, onRemove = { viewModel.onStatusChange(null) })
        }
        state.selectedCountry?.let { country ->
            ActiveChip(label = country, onRemove = { viewModel.onCountryChange(null) })
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(if (clearHovered) AppColors.surfaceVariant else AppColors.surface)
                .hoverable(interClear)
                .clickable { viewModel.clearFilters() }
                .padding(horizontal = 13.dp, vertical = 6.dp)
        ) {
            Text(
                text = "Clear all",
                color = AppColors.textMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ActiveChip(label: String, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(AppColors.surfaceVariant)
            .padding(start = 12.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            color = AppColors.text,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        Box(
            Modifier
                .size(20.dp)
                .clip(CircleShape)
                .clickable(onClick = onRemove),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Lucide.X,
                contentDescription = "Remove",
                tint = AppColors.textMuted,
                modifier = Modifier.size(12.dp),
            )
        }
    }
}

// ─── 6. iOS Filter Modal Sheet ────────────────────────────────────────────────
@Composable
private fun IosFilterModalSheet(
    state: SearchUiState,
    viewModel: SearchViewModel,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .squircleBackground(color = AppColors.surface, cornerRadius = 26.dp)
                    .squircleClip(cornerRadius = 26.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .padding(horizontal = 22.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(MizukiUi.CornerPill)
                        .background(MizukiUi.SurfaceInteractive)
                )

                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.filters,
                        color = MizukiUi.LabelPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp
                    )
                    Text(
                        text = strings.resetFilters,
                        color = MizukiUi.Blue,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { viewModel.clearFilters() }
                    )
                }

                HorizontalDivider(color = MizukiUi.Separator, thickness = 0.5.dp)

                // Vertical scroll container for filter options
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(max = 440.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Sort by
                    FilterGroupTitle(strings.sortBy)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KUUDERE_SORTS.forEach { sort ->
                            FilterSelectChip(
                                label = sort,
                                isSelected = state.selectedSort == sort,
                                onClick = { viewModel.onSortChange(sort) }
                            )
                        }
                    }

                    // Divider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        AppColors.text.copy(alpha = 0.06f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    // Genres
                    FilterGroupTitle(strings.genres)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KUUDERE_GENRES.forEach { genre ->
                            FilterSelectChip(
                                label = genre,
                                isSelected = state.selectedGenres.contains(genre),
                                onClick = { viewModel.onGenreToggle(genre) }
                            )
                        }
                    }

                    // Divider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        AppColors.text.copy(alpha = 0.06f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    // Format
                    FilterGroupTitle(strings.format)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KUUDERE_FORMATS.forEach { fmt ->
                            FilterSelectChip(
                                label = fmt,
                                isSelected = state.selectedType == fmt,
                                onClick = { viewModel.onTypeChange(if (state.selectedType == fmt) null else fmt) }
                            )
                        }
                    }

                    // Divider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        AppColors.text.copy(alpha = 0.06f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    // Season
                    FilterGroupTitle(strings.season)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KUUDERE_SEASONS.forEach { season ->
                            FilterSelectChip(
                                label = season,
                                isSelected = state.selectedSeason == season,
                                onClick = { viewModel.onSeasonChange(if (state.selectedSeason == season) null else season) }
                            )
                        }
                    }

                    // Divider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        AppColors.text.copy(alpha = 0.06f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    // Status
                    FilterGroupTitle("Status")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KUUDERE_STATUSES.forEach { status ->
                            FilterSelectChip(
                                label = status,
                                isSelected = state.selectedStatus == status,
                                onClick = { viewModel.onStatusChange(if (state.selectedStatus == status) null else status) }
                            )
                        }
                    }

                    // Divider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        AppColors.text.copy(alpha = 0.06f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    // Origin
                    FilterGroupTitle("Origin")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KUUDERE_ORIGINS.forEach { origin ->
                            FilterSelectChip(
                                label = origin,
                                isSelected = state.selectedCountry == origin,
                                onClick = { viewModel.onCountryChange(if (state.selectedCountry == origin) null else origin) }
                            )
                        }
                    }

                    // Divider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Transparent,
                                        AppColors.text.copy(alpha = 0.06f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    // Year
                    FilterGroupTitle("Year")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KUUDERE_YEARS.forEach { year ->
                            FilterSelectChip(
                                label = year,
                                isSelected = state.selectedYear == year,
                                onClick = { viewModel.onYearChange(if (state.selectedYear == year) null else year) }
                            )
                        }
                    }
                }

                // Apply button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(AppColors.accent)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Apply Filters",
                        color = AppColors.onAccent,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterGroupTitle(title: String) {
    Text(
        text = title.uppercase(),
        color = MizukiUi.LabelTertiary,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(bottom = 2.dp)
    )
}

@Composable
private fun FilterSelectChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()

    val bg = when {
        isSelected -> AppColors.accent
        hovered -> Color.White.copy(alpha = 0.14f)
        else -> AppColors.surfaceVariant
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .hoverable(inter)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = if (isSelected) AppColors.onAccent else AppColors.text,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

// ─── Filter Constants ───────────────────────────────────────────────────────
val KUUDERE_GENRES = listOf(
    "Action", "Adventure", "Comedy", "Drama", "Ecchi", "Fantasy",
    "Hentai", "Horror", "Mahou Shoujo", "Mecha", "Music", "Mystery",
    "Psychological", "Romance", "Sci-Fi", "Slice of Life",
    "Sports", "Supernatural", "Suspense", "Thriller"
)
private val KUUDERE_SORTS = listOf("Popularity", "Latest", "Score", "Year", "Episodes")
private val KUUDERE_SEASONS = listOf("Winter", "Spring", "Summer", "Fall")
private val KUUDERE_YEARS = (2025 downTo 1975).map { it.toString() }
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

private fun hasActiveFilters(state: SearchUiState): Boolean {
    return countActiveFilters(state) > 0
}
