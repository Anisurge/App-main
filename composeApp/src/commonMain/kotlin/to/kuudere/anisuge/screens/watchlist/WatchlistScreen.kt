package com.r3ap3redit.anisurgex.screens.watchlist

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.composables.icons.lucide.Bookmark
import com.composables.icons.lucide.CircleCheck
import com.composables.icons.lucide.CircleX
import com.composables.icons.lucide.List
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Pause
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.RotateCcw
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.SlidersHorizontal
import com.composables.icons.lucide.X
import com.r3ap3redit.anisurgex.screens.home.LocalNavDockLayout
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.AnimeCard
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.MizukiPosterGridSkeleton
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.MizukiWindowClass
import com.r3ap3redit.anisurgex.ui.mizukiWindowClass
import com.r3ap3redit.anisurgex.ui.OfflineState
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberBrowseGridState
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WatchlistScreen(
    viewModel: WatchlistViewModel,
    onAnimeClick: (String) -> Unit,
    onExit: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsState()
    val reduceMotion = rememberMizukiReduceMotion()
    val showFullAnimeTitles by com.r3ap3redit.anisurgex.AppComponent.settingsStore.showFullAnimeTitlesFlow.collectAsState(
        initial = false,
    )
    val selectedList = normalizeLibraryFolder(state.selectedFolder)
    val listState = rememberBrowseGridState(state.browseQueryKey())
    var searchQuery by remember { mutableStateOf(state.searchQuery) }
    var showFilterSheet by remember { mutableStateOf(false) }

    com.r3ap3redit.anisurgex.platform.PlatformBackHandler(
        enabled = showFilterSheet || searchQuery.isNotEmpty() || selectedList != "ALL",
    ) {
        if (showFilterSheet) {
            showFilterSheet = false
        } else if (searchQuery.isNotEmpty()) {
            searchQuery = ""
            viewModel.onSearchQueryChange("")
        } else if (selectedList != "ALL") {
            viewModel.onFolderChange("All")
        }
    }

    LaunchedEffect(searchQuery) {
        if (state.searchQuery != searchQuery) {
            viewModel.onSearchQueryChange(searchQuery)
        }
    }

    val currentList = state.items.filter { it.folder == "WATCHING" || it.folder == "Current" }
    val onHoldList = state.items.filter { it.folder == "PAUSED" || it.folder == "On Hold" }
    val planningList = state.items.filter { it.folder == "PLANNING" || it.folder == "Plan To Watch" }
    val droppedList = state.items.filter { it.folder == "DROPPED" }
    val completedList = state.items.filter { it.folder == "COMPLETED" }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(AppColors.background)
            .statusBarsPadding(),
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
        val showOffline = state.isOffline && state.items.isEmpty()

        if (showOffline) {
            OfflineState(onRetry = viewModel::refresh, isLoading = state.isLoading)
        } else {
            val endReached by remember(listState) {
                derivedStateOf {
                    val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()
                    lastVisibleItem?.index != 0 && lastVisibleItem?.index == listState.layoutInfo.totalItemsCount - 1
                }
            }

            LaunchedEffect(endReached) {
                if (endReached) {
                    viewModel.loadMore()
                }
            }

            LazyVerticalGrid(
                columns = columns,
                state = listState,
                contentPadding = PaddingValues(
                    start = hPadding,
                    end = hPadding,
                    top = 12.dp,
                    bottom = LocalNavDockLayout.current.contentClearance,
                ),
                horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                verticalArrangement = Arrangement.spacedBy(itemSpacing),
                modifier = Modifier.fillMaxSize().testTag("watchlist-results"),
            ) {
                // 0. Page title
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        modifier = Modifier
                            .padding(top = 8.dp, bottom = 4.dp)
                            .mizukiCardEntrance(index = 0, key = "watchlistHeader", reduceMotion = reduceMotion),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            "Library",
                            color = AppColors.text,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.9).sp,
                        )
                        Text(
                            "Your watchlist, organised by status",
                            color = AppColors.textMuted,
                            fontSize = 13.5.sp,
                        )
                    }
                }

                // 1. Search Bar
                item(span = { GridItemSpan(maxLineSpan) }) {
                    WatchlistSearchBar(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        onSearch = { viewModel.onSearchQueryChange(searchQuery) },
                        onOpenFilters = { showFilterSheet = true },
                        activeFilterCount = countActiveFilters(state),
                        reduceMotion = reduceMotion,
                    )
                }

                // 2. Folder Pills
                item(span = { GridItemSpan(maxLineSpan) }) {
                    FolderPillsRow(
                        selectedKey = selectedList,
                        counts = mapOf(
                            "WATCHING" to currentList.size,
                            "PLANNING" to planningList.size,
                            "COMPLETED" to completedList.size,
                            "PAUSED" to onHoldList.size,
                            "DROPPED" to droppedList.size,
                        ),
                        reduceMotion = reduceMotion,
                        onFolderSelected = { folder ->
                            viewModel.onFolderChange(if (folder == "ALL") "All" else folder)
                        },
                    )
                }

                // 3. Active Filter Chips
                if (hasActiveFilters(state)) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        ActiveWatchlistFilterChipsRow(
                            state = state,
                            viewModel = viewModel,
                            reduceMotion = reduceMotion,
                        )
                    }
                }

                // 4. Content items
                if (state.isLoading && state.items.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        MizukiPosterGridSkeleton(
                            modifier = Modifier.padding(top = 8.dp),
                            rows = 2,
                        )
                    }
                } else {
                    val showAll = selectedList == "ALL"
                    var hasAnyItems = false

                    if (showAll) {
                        items(state.items, key = { it.activeId }) {
                            AnimeCard(
                                item = it,
                                modifier = Modifier.animateItem(),
                                badgeText = it.folder,
                                showFullTitle = showFullAnimeTitles,
                                onClick = { onAnimeClick(it.activeSlug) },
                            )
                        }
                        if (state.items.isNotEmpty()) hasAnyItems = true
                    } else {
                        if (selectedList == "WATCHING" && currentList.isNotEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                WatchlistSectionHeader("Watching", currentList.size)
                            }
                            items(currentList, key = { it.activeId }) {
                                AnimeCard(
                                    item = it,
                                    modifier = Modifier.animateItem(),
                                    showFullTitle = showFullAnimeTitles,
                                    onClick = { onAnimeClick(it.activeSlug) },
                                )
                            }
                            hasAnyItems = true
                        }

                        if (selectedList == "PAUSED" && onHoldList.isNotEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                WatchlistSectionHeader("On Hold", onHoldList.size)
                            }
                            items(onHoldList, key = { it.activeId }) {
                                AnimeCard(
                                    item = it,
                                    modifier = Modifier.animateItem(),
                                    showFullTitle = showFullAnimeTitles,
                                    onClick = { onAnimeClick(it.activeSlug) },
                                )
                            }
                            hasAnyItems = true
                        }

                        if (selectedList == "PLANNING" && planningList.isNotEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                WatchlistSectionHeader("Plan To Watch", planningList.size)
                            }
                            items(planningList, key = { it.activeId }) {
                                AnimeCard(
                                    item = it,
                                    modifier = Modifier.animateItem(),
                                    showFullTitle = showFullAnimeTitles,
                                    onClick = { onAnimeClick(it.activeSlug) },
                                )
                            }
                            hasAnyItems = true
                        }

                        if (selectedList == "DROPPED" && droppedList.isNotEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                WatchlistSectionHeader("Dropped", droppedList.size)
                            }
                            items(droppedList, key = { it.activeId }) {
                                AnimeCard(
                                    item = it,
                                    modifier = Modifier.animateItem(),
                                    showFullTitle = showFullAnimeTitles,
                                    onClick = { onAnimeClick(it.activeSlug) },
                                )
                            }
                            hasAnyItems = true
                        }

                        if (selectedList == "COMPLETED" && completedList.isNotEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                WatchlistSectionHeader("Completed", completedList.size)
                            }
                            items(completedList, key = { it.activeId }) {
                                AnimeCard(
                                    item = it,
                                    modifier = Modifier.animateItem(),
                                    showFullTitle = showFullAnimeTitles,
                                    onClick = { onAnimeClick(it.activeSlug) },
                                )
                            }
                            hasAnyItems = true
                        }
                    }

                    if (state.isPaginating || (state.isLoading && state.items.isNotEmpty())) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) {
                                CircularProgressIndicator(color = AppColors.accent, strokeWidth = 2.5.dp)
                            }
                        }
                    } else if (!hasAnyItems && !state.isLoading) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            WatchlistEmptyCard(
                                folderKey = selectedList,
                                hasQueryOrFilters = searchQuery.isNotEmpty() || hasActiveFilters(state),
                                reduceMotion = reduceMotion,
                                onReset = {
                                    searchQuery = ""
                                    viewModel.onSearchQueryChange("")
                                    viewModel.resetAllFilters()
                                },
                            )
                        }
                    }
                }
            }
        }

        if (showFilterSheet) {
            WatchlistFilterModalSheet(
                state = state,
                viewModel = viewModel,
                reduceMotion = reduceMotion,
                onDismiss = { showFilterSheet = false },
            )
        }
    }
}

// ─── 1. Borderless Squircle Search Bar ───────────────────────────────────────
@Composable
private fun WatchlistSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSearch: () -> Unit,
    onOpenFilters: () -> Unit,
    activeFilterCount: Int,
    reduceMotion: Boolean,
) {
    var isFocused by remember { mutableStateOf(false) }
    val interClear = remember { MutableInteractionSource() }
    val clearHovered by interClear.collectIsHoveredAsState()
    val interFilter = remember { MutableInteractionSource() }
    val filterHovered by interFilter.collectIsHoveredAsState()

    val barBg by animateColorAsState(
        targetValue = if (isFocused) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "watchlistBarBg",
    )
    val iconTint by animateColorAsState(
        targetValue = if (isFocused) AppColors.text else AppColors.textMuted,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "watchlistSearchIconTint",
    )
    val clearBg by animateColorAsState(
        targetValue = if (clearHovered) AppColors.text.copy(alpha = 0.22f) else AppColors.text.copy(alpha = 0.12f),
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "watchlistClearBg",
    )

    val hasFilters = activeFilterCount > 0
    val filterBg by animateColorAsState(
        targetValue = when {
            hasFilters -> AppColors.accent
            filterHovered -> AppColors.surfaceVariant
            else -> AppColors.surface
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "watchlistFilterBg",
    )
    val filterFg by animateColorAsState(
        targetValue = if (hasFilters) AppColors.onAccent else AppColors.text,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "watchlistFilterFg",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) 110.dp else 0.dp),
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
                    tint = iconTint,
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            text = "Search your watchlist…",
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
                            fontSize = 14.5.sp,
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
                                contentDescription = "Clear",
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
                    contentDescription = "Filters",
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

// ─── 2. Folder Pills ─────────────────────────────────────────────────────────
@Composable
private fun FolderPillsRow(
    selectedKey: String,
    counts: Map<String, Int> = emptyMap(),
    reduceMotion: Boolean,
    onFolderSelected: (String) -> Unit,
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        libraryFolderTabs.forEach { tab ->
            val isSelected = selectedKey == tab.key
            val inter = remember(tab.key) { MutableInteractionSource() }
            val hovered by inter.collectIsHoveredAsState()

            val bg by animateColorAsState(
                targetValue = when {
                    isSelected -> AppColors.accent
                    hovered -> AppColors.surfaceVariant
                    else -> AppColors.surface
                },
                animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                label = "watchlistFolderBg",
            )
            val textColor by animateColorAsState(
                targetValue = when {
                    isSelected -> AppColors.onAccent
                    hovered -> AppColors.text
                    else -> AppColors.textMuted
                },
                animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                label = "watchlistFolderText",
            )
            val iconTint by animateColorAsState(
                targetValue = when {
                    isSelected -> AppColors.onAccent
                    hovered -> AppColors.text
                    else -> AppColors.textDim
                },
                animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                label = "watchlistFolderIcon",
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
                    ) { onFolderSelected(tab.key) }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = tab.label,
                        color = textColor,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    )
                    counts[tab.key]?.takeIf { it > 0 }?.let { n ->
                        Text(
                            text = n.toString(),
                            color = if (isSelected) AppColors.onAccent.copy(alpha = 0.68f) else AppColors.textDim,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

// ─── 3. Active Watchlist Filter Chips Row ────────────────────────────────────
@Composable
private fun ActiveWatchlistFilterChipsRow(
    state: WatchlistState,
    viewModel: WatchlistViewModel,
    reduceMotion: Boolean,
) {
    val interClear = remember { MutableInteractionSource() }
    val clearHovered by interClear.collectIsHoveredAsState()
    val clearBg by animateColorAsState(
        targetValue = if (clearHovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "watchlistClearAllBg",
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
            color = AppColors.textDim,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )

        state.selectedGenres.forEach { genre ->
            ActiveWatchlistChip(label = genre, reduceMotion = reduceMotion, onRemove = { viewModel.onGenreToggle(genre) })
        }
        if (state.sort != "last_updated" && state.sort != "Recently Updated") {
            ActiveWatchlistChip(label = state.sort, reduceMotion = reduceMotion, onRemove = { viewModel.updateFilters(newSort = "last_updated") })
        }
        if (state.format != "All formats") {
            ActiveWatchlistChip(
                label = formatWatchlistLabel(state.format),
                reduceMotion = reduceMotion,
                onRemove = { viewModel.updateFilters(newFormat = "All formats") },
            )
        }
        if (state.status != "All statuses") {
            ActiveWatchlistChip(
                label = statusWatchlistLabel(state.status),
                reduceMotion = reduceMotion,
                onRemove = { viewModel.updateFilters(newStatus = "All statuses") },
            )
        }

        Box(
            modifier = Modifier
                .mizukiPressFeedback(interClear, pressedScale = 0.94f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                .squircleBackground(color = clearBg, cornerRadius = 11.dp)
                .squircleClip(cornerRadius = 11.dp)
                .heightIn(min = 44.dp)
                .hoverable(interClear)
                .clickable(
                    interactionSource = interClear,
                    indication = null,
                ) { viewModel.resetAllFilters() }
                .padding(horizontal = 12.dp, vertical = 8.dp),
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
private fun ActiveWatchlistChip(
    label: String,
    reduceMotion: Boolean,
    onRemove: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = if (hovered) AppColors.text.copy(alpha = 0.14f) else AppColors.surfaceVariant,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "watchlistActiveChipBg",
    )

    Row(
        modifier = Modifier
            .mizukiPressFeedback(inter, pressedScale = 0.95f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
            .squircleBackground(color = bg, cornerRadius = 11.dp)
            .squircleClip(cornerRadius = 11.dp)
            .heightIn(min = 44.dp)
            .hoverable(inter)
            .clickable(
                interactionSource = inter,
                indication = null,
                onClick = onRemove,
            )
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

// ─── 4. Empty State Card ─────────────────────────────────────────────────────
@Composable
private fun WatchlistEmptyCard(
    folderKey: String,
    hasQueryOrFilters: Boolean,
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
                .mizukiCardEntrance(index = 0, key = "watchlistEmpty-$folderKey", reduceMotion = reduceMotion)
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
                    imageVector = Lucide.Bookmark,
                    contentDescription = null,
                    tint = AppColors.textMuted,
                    modifier = Modifier.size(24.dp),
                )
            }
            Text(
                text = "Nothing in this list",
                color = AppColors.text,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.3).sp,
            )
            Text(
                text = if (hasQueryOrFilters) {
                    "No anime match your active filters in this folder."
                } else {
                    "Add anime to your watchlist to track them here."
                },
                color = AppColors.textMuted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            if (hasQueryOrFilters) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .mizukiPressFeedback(resetInter, pressedScale = 0.95f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                        .squircleBackground(color = AppColors.accent, cornerRadius = 14.dp)
                        .squircleClip(cornerRadius = 14.dp)
                        .hoverable(resetInter)
                        .clickable(
                            interactionSource = resetInter,
                            indication = null,
                            onClick = onReset,
                        )
                        .padding(horizontal = 22.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = "Reset Filters",
                        color = AppColors.onAccent,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

// ─── 5. Borderless Squircle Filter Modal Sheet ───────────────────────────────
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WatchlistFilterModalSheet(
    state: WatchlistState,
    viewModel: WatchlistViewModel,
    reduceMotion: Boolean,
    onDismiss: () -> Unit,
) {
    val resetInter = remember { MutableInteractionSource() }
    val applyInter = remember { MutableInteractionSource() }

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
                    .mizukiCardEntrance(index = 0, key = "watchlistFilterSheet", riseDistance = 16.dp, reduceMotion = reduceMotion)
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
                        text = "Filters",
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
                            ) { viewModel.resetAllFilters() }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = "Reset Filters",
                            color = AppColors.text,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                WatchlistFilterDivider()

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(max = 560.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Sorting
                    FilterGroupTitle("Sorting")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        WATCHLIST_SORT_OPTIONS.forEach { sortOption ->
                            val isSelected = state.sort == sortOption ||
                                (sortOption == "Recently Updated" && state.sort == "last_updated")
                            FilterSelectChip(
                                label = sortOption,
                                isSelected = isSelected,
                                reduceMotion = reduceMotion,
                                onClick = { viewModel.updateFilters(newSort = sortOption) },
                            )
                        }
                    }

                    WatchlistFilterDivider()

                    // Genres
                    FilterGroupTitle("Genres")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        WATCHLIST_GENRES.forEach { genre ->
                            FilterSelectChip(
                                label = genre,
                                isSelected = state.selectedGenres.contains(genre),
                                reduceMotion = reduceMotion,
                                onClick = { viewModel.onGenreToggle(genre) },
                            )
                        }
                    }

                    WatchlistFilterDivider()

                    // Format
                    FilterGroupTitle("Format")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        WATCHLIST_FORMAT_OPTIONS.forEach { (value, label) ->
                            FilterSelectChip(
                                label = label,
                                isSelected = state.format == value,
                                reduceMotion = reduceMotion,
                                onClick = { viewModel.updateFilters(newFormat = value) },
                            )
                        }
                    }

                    WatchlistFilterDivider()

                    // Status
                    FilterGroupTitle("Status")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        WATCHLIST_STATUS_OPTIONS.forEach { (value, label) ->
                            FilterSelectChip(
                                label = label,
                                isSelected = state.status == value,
                                reduceMotion = reduceMotion,
                                onClick = { viewModel.updateFilters(newStatus = value) },
                            )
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
private fun WatchlistFilterDivider() {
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
        label = "watchlistFilterChipBg",
    )
    val fg by animateColorAsState(
        targetValue = if (isSelected) AppColors.onAccent else AppColors.text,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "watchlistFilterChipFg",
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
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

@Composable
fun WatchlistSectionHeader(title: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp, top = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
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
                text = count.toString(),
                color = AppColors.textMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

private data class LibraryFolderTab(
    val key: String,
    val label: String,
    val icon: ImageVector,
)

private val libraryFolderTabs = listOf(
    LibraryFolderTab("ALL", "All", Lucide.List),
    LibraryFolderTab("WATCHING", "Watching", Lucide.Play),
    LibraryFolderTab("PLANNING", "Plan to Watch", Lucide.Bookmark),
    LibraryFolderTab("COMPLETED", "Completed", Lucide.CircleCheck),
    LibraryFolderTab("PAUSED", "On Hold", Lucide.Pause),
    LibraryFolderTab("DROPPED", "Dropped", Lucide.CircleX),
)

private val WATCHLIST_SORT_OPTIONS = listOf("Recently Updated", "Score", "Popularity", "Year", "Episodes")

private val WATCHLIST_GENRES = listOf(
    "Action", "Adventure", "Comedy", "Drama", "Fantasy", "Horror",
    "Mystery", "Romance", "Sci-Fi", "Slice of Life", "Sports",
    "Supernatural", "Thriller", "Ecchi", "Harem", "Isekai", "Mecha",
    "Music", "Psychological", "School", "Military", "Historical",
    "Demons", "Magic", "Vampire", "Hentai",
)

private val WATCHLIST_FORMAT_OPTIONS = listOf(
    "All formats" to "All formats",
    "TV" to "TV",
    "TV_SHORT" to "TV Short",
    "MOVIE" to "Movie",
    "SPECIAL" to "Special",
    "OVA" to "OVA",
    "ONA" to "ONA",
    "MUSIC" to "Music",
)

private val WATCHLIST_STATUS_OPTIONS = listOf(
    "All statuses" to "All statuses",
    "FINISHED" to "Finished",
    "RELEASING" to "Releasing",
    "NOT_YET_RELEASED" to "Not Yet Released",
    "CANCELLED" to "Cancelled",
    "HIATUS" to "Hiatus",
)

private fun formatWatchlistLabel(value: String): String =
    WATCHLIST_FORMAT_OPTIONS.firstOrNull { it.first == value }?.second ?: value

private fun statusWatchlistLabel(value: String): String =
    WATCHLIST_STATUS_OPTIONS.firstOrNull { it.first == value }?.second ?: value

internal fun normalizeLibraryFolder(folder: String): String =
    when (folder.trim().uppercase().replace('-', '_').replace(' ', '_')) {
        "", "ALL", "ALL_LISTS" -> "ALL"
        "CURRENT" -> "WATCHING"
        "PLAN_TO_WATCH", "PLAN_TO_WATCHING" -> "PLANNING"
        "ON_HOLD" -> "PAUSED"
        else -> folder.trim().uppercase()
    }

private fun countActiveFilters(state: WatchlistState): Int {
    var count = state.selectedGenres.size
    if (state.sort != "last_updated" && state.sort != "Recently Updated") count++
    if (state.format != "All formats") count++
    if (state.status != "All statuses") count++
    return count
}

private fun hasActiveFilters(state: WatchlistState): Boolean = countActiveFilters(state) > 0
