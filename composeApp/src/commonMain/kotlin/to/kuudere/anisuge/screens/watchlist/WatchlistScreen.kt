package com.r3ap3redit.anisurgex.screens.watchlist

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
import com.r3ap3redit.anisurgex.ui.mizukiSheenBrush
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.composables.icons.lucide.Bookmark
import com.composables.icons.lucide.CircleCheck
import com.composables.icons.lucide.CircleX
import com.composables.icons.lucide.LayoutGrid
import com.composables.icons.lucide.List
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Pause
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.RotateCcw
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.SlidersHorizontal
import com.composables.icons.lucide.X
import com.r3ap3redit.anisurgex.data.models.AnimeItem
import com.r3ap3redit.anisurgex.i18n.resolveDisplayTitle
import com.r3ap3redit.anisurgex.screens.home.LocalNavDockLayout
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.AnimeCard
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.MizukiPosterGridSkeleton
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.MizukiWindowClass
import com.r3ap3redit.anisurgex.ui.OfflineState
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.mizukiWindowClass
import com.r3ap3redit.anisurgex.ui.rememberBrowseGridState
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import com.r3ap3redit.anisurgex.ui.MizukiSquircleShape
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WatchlistScreen(
    viewModel: WatchlistViewModel,
    onAnimeClick: (String) -> Unit,
    onExit: () -> Unit = {},
    embeddedInHome: Boolean = false,
) {
    val state by viewModel.uiState.collectAsState()
    val reduceMotion = rememberMizukiReduceMotion()
    val showFullAnimeTitles by com.r3ap3redit.anisurgex.AppComponent.settingsStore.showFullAnimeTitlesFlow.collectAsState(initial = false)
    val selectedList = normalizeLibraryFolder(state.selectedFolder)
    val listState = rememberBrowseGridState(state.browseQueryKey())
    var searchQuery by remember { mutableStateOf(state.searchQuery) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var libraryGrid by rememberSaveable { mutableStateOf(true) }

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
    val counts = mapOf(
        "WATCHING" to currentList.size,
        "PLANNING" to planningList.size,
        "COMPLETED" to completedList.size,
        "PAUSED" to onHoldList.size,
        "DROPPED" to droppedList.size,
    )

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(AppColors.background)
            .then(if (embeddedInHome) Modifier else Modifier.statusBarsPadding().navigationBarsPadding()),
    ) {
        val windowClass = mizukiWindowClass(maxWidth)
        val splitFolders = windowClass == MizukiWindowClass.Expanded
        val compactWindow = windowClass == MizukiWindowClass.Compact
        val compactList = !libraryGrid
        val columns = when {
            compactList -> GridCells.Fixed(1)
            compactWindow -> GridCells.Fixed(3)
            windowClass == MizukiWindowClass.Medium -> GridCells.Fixed(4)
            else -> GridCells.Fixed(5)
        }
        val hPadding = when (windowClass) {
            MizukiWindowClass.Compact -> 16.dp
            MizukiWindowClass.Medium -> 20.dp
            MizukiWindowClass.Expanded -> 22.dp
        }
        val itemSpacing = if (compactList) 10.dp else 16.dp
        val headerFont = if (compactWindow) 30.sp else 36.sp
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
                if (endReached) viewModel.loadMore()
            }

            Row(Modifier.fillMaxSize()) {
                if (splitFolders) {
                    LibraryFolderRail(
                        selectedKey = selectedList,
                        counts = counts,
                        total = state.items.size,
                        reduceMotion = reduceMotion,
                        onFolderSelected = { folder ->
                            viewModel.onFolderChange(if (folder == "ALL") "All" else folder)
                        },
                    )
                }
                LazyVerticalGrid(
                    columns = columns,
                    state = listState,
                    contentPadding = PaddingValues(
                        start = hPadding,
                        end = hPadding,
                        top = 12.dp,
                        bottom = if (embeddedInHome) {
                            LocalNavDockLayout.current.contentClearance
                        } else {
                            24.dp
                        },
                    ),
                    horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                    verticalArrangement = Arrangement.spacedBy(itemSpacing),
                    modifier = Modifier.weight(1f).fillMaxHeight().testTag("watchlist-results"),
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 4.dp)
                                .mizukiCardEntrance(index = 0, key = "watchlistHeader", reduceMotion = reduceMotion),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("COLLECTION", color = AppColors.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                                Text(
                                    "Library",
                                    color = AppColors.text,
                                    fontSize = headerFont,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-1.1).sp,
                                )
                                Text(
                                    "Folders, search, and the titles you are tracking",
                                    color = AppColors.textMuted,
                                    fontSize = 13.5.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            LibraryViewModeToggle(
                                isGridView = libraryGrid,
                                reduceMotion = reduceMotion,
                                onSelectGrid = { libraryGrid = it },
                            )
                        }
                    }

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

                    if (!splitFolders) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            if (compactWindow) {
                                LibraryFolderMosaic(
                                    selectedKey = selectedList,
                                    counts = counts,
                                    reduceMotion = reduceMotion,
                                    onFolderSelected = { folder ->
                                        viewModel.onFolderChange(if (folder == "ALL") "All" else folder)
                                    },
                                )
                            } else {
                                FolderPillsRow(
                                    selectedKey = selectedList,
                                    counts = counts,
                                    reduceMotion = reduceMotion,
                                    onFolderSelected = { folder ->
                                        viewModel.onFolderChange(if (folder == "ALL") "All" else folder)
                                    },
                                )
                            }
                        }
                    }

                    if (hasActiveFilters(state)) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            ActiveWatchlistFilterChipsRow(state = state, viewModel = viewModel, reduceMotion = reduceMotion)
                        }
                    }

                    if (state.isLoading && state.items.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            MizukiPosterGridSkeleton(modifier = Modifier.padding(top = 8.dp), rows = 2)
                        }
                    } else {
                        val showAll = selectedList == "ALL"
                        var hasAnyItems = false
                        val visibleItems = when (selectedList) {
                            "WATCHING" -> currentList
                            "PAUSED" -> onHoldList
                            "PLANNING" -> planningList
                            "DROPPED" -> droppedList
                            "COMPLETED" -> completedList
                            else -> state.items
                        }

                        if (!showAll && visibleItems.isNotEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                WatchlistSectionHeader(
                                    when (selectedList) {
                                        "WATCHING" -> "Watching"
                                        "PAUSED" -> "On Hold"
                                        "PLANNING" -> "Plan To Watch"
                                        "DROPPED" -> "Dropped"
                                        else -> "Completed"
                                    },
                                    visibleItems.size,
                                )
                            }
                        }

                        if (compactList) {
                            items(visibleItems, key = { it.activeId }, span = { GridItemSpan(maxLineSpan) }) { item ->
                                LibraryListRow(
                                    item = item,
                                    showFolder = showAll,
                                    onClick = { onAnimeClick(item.activeSlug) },
                                )
                            }
                        } else {
                            items(visibleItems, key = { it.activeId }) { item ->
                                AnimeCard(
                                    item = item,
                                    modifier = Modifier.animateItem(),
                                    badgeText = if (showAll) item.folder else null,
                                    showFullTitle = showFullAnimeTitles,
                                    onClick = { onAnimeClick(item.activeSlug) },
                                )
                            }
                        }
                        if (visibleItems.isNotEmpty()) hasAnyItems = true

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

@Composable
private fun LibraryFolderRail(
    selectedKey: String,
    counts: Map<String, Int>,
    total: Int,
    reduceMotion: Boolean,
    onFolderSelected: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .width(248.dp)
            .fillMaxHeight()
            .padding(start = 16.dp, top = 16.dp, bottom = LocalNavDockLayout.current.contentClearance, end = 4.dp)
            .squircleBackground(color = AppColors.surface, cornerRadius = 24.dp)
            .squircleClip(cornerRadius = 24.dp)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("FOLDERS", color = AppColors.textDim, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, modifier = Modifier.padding(8.dp))
        libraryFolderTabs.forEach { tab ->
            val selected = selectedKey == tab.key
            val inter = remember(tab.key) { MutableInteractionSource() }
            val hovered by inter.collectIsHoveredAsState()
            val bg by animateColorAsState(
                targetValue = when {
                    selected -> AppColors.accent
                    hovered -> AppColors.surfaceVariant
                    else -> Color.Transparent
                },
                animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                label = "libraryRailBg",
            )
            val fg = if (selected) AppColors.onAccent else AppColors.text
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .mizukiPressFeedback(inter, pressedScale = 0.97f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                    .squircleBackground(color = bg, cornerRadius = 16.dp)
                    .squircleClip(cornerRadius = 16.dp)
                    .hoverable(inter)
                    .tvFocusableClick(shape = MizukiSquircleShape(16.dp), interactionSource = inter, onClick = { onFolderSelected(tab.key) })
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(tab.icon, null, tint = fg, modifier = Modifier.size(16.dp))
                Text(tab.label, color = fg, fontSize = 14.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, modifier = Modifier.weight(1f))
                val n = if (tab.key == "ALL") total else counts[tab.key] ?: 0
                if (n > 0) Text("$n", color = if (selected) AppColors.onAccent.copy(alpha = 0.75f) else AppColors.textDim, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun LibraryFolderMosaic(
    selectedKey: String,
    counts: Map<String, Int>,
    reduceMotion: Boolean,
    onFolderSelected: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        libraryFolderTabs.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { tab ->
                    val selected = selectedKey == tab.key
                    val inter = remember(tab.key) { MutableInteractionSource() }
                    val bg by animateColorAsState(
                        targetValue = if (selected) AppColors.accent else AppColors.surface,
                        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                        label = "libraryMosaicBg",
                    )
                    val fg = if (selected) AppColors.onAccent else AppColors.text
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 84.dp)
                            .mizukiPressFeedback(inter, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                            .squircleBackground(color = bg, cornerRadius = 18.dp)
                            .squircleClip(cornerRadius = 18.dp)
                            .hoverable(inter)
                            .tvFocusableClick(shape = MizukiSquircleShape(18.dp), interactionSource = inter, onClick = { onFolderSelected(tab.key) })
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Icon(tab.icon, null, tint = fg, modifier = Modifier.size(18.dp))
                        Column {
                            Text(tab.label, color = fg, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            val n = counts[tab.key]
                            if (n != null && n > 0) {
                                Text("$n titles", color = if (selected) AppColors.onAccent.copy(alpha = 0.75f) else AppColors.textMuted, fontSize = 11.sp)
                            }
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun LibraryListRow(item: AnimeItem, showFolder: Boolean, onClick: () -> Unit) {
    val inter = remember { MutableInteractionSource() }
    val reduceMotion = rememberMizukiReduceMotion()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp)
            .mizukiPressFeedback(inter, pressedScale = 0.985f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
            .background(mizukiSheenBrush(AppColors.surface, topLift = 0.03f), MizukiSquircleShape(18.dp))
            .squircleClip(cornerRadius = 18.dp)
            .border(1.dp, mizukiHairlineColor(0.08f), MizukiSquircleShape(18.dp))
            .hoverable(inter)
            .tvFocusableClick(shape = MizukiSquircleShape(18.dp), interactionSource = inter, onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .width(52.dp)
                .height(72.dp)
                .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 12.dp)
                .squircleClip(cornerRadius = 12.dp),
        ) {
            val url = item.imageUrl
            if (url.isNotBlank()) {
                coil3.compose.AsyncImage(
                    model = url,
                    contentDescription = item.resolveDisplayTitle(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.resolveDisplayTitle(), color = AppColors.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            val meta = listOfNotNull(
                item.type ?: item.format.takeIf { it.isNotBlank() },
                item.epCount?.takeIf { it > 0 }?.let { "$it eps" },
                item.score?.takeIf { it > 0 }?.let { "$it%" },
            ).joinToString(" · ")
            if (meta.isNotBlank()) Text(meta, color = AppColors.textMuted, fontSize = 12.sp)
            if (showFolder && !item.folder.isNullOrBlank()) {
                Text(item.folder.orEmpty(), color = AppColors.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun LibraryViewModeToggle(
    isGridView: Boolean,
    reduceMotion: Boolean,
    onSelectGrid: (Boolean) -> Unit,
) {
    val gridInter = remember { MutableInteractionSource() }
    val listInter = remember { MutableInteractionSource() }
    val gridTint by animateColorAsState(
        targetValue = if (isGridView) AppColors.onAccent else AppColors.textMuted,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "libraryGridTint",
    )
    val listTint by animateColorAsState(
        targetValue = if (!isGridView) AppColors.onAccent else AppColors.textMuted,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "libraryListTint",
    )
    Row(
        modifier = Modifier
            .height(44.dp)
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(44.dp)
                .fillMaxHeight()
                .mizukiPressFeedback(gridInter, pressedScale = 0.92f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                .squircleBackground(color = if (isGridView) AppColors.accent else Color.Transparent, cornerRadius = 11.dp)
                .squircleClip(cornerRadius = 11.dp)
                .hoverable(gridInter)
                .tvFocusableClick(
                    shape = MizukiSquircleShape(11.dp),
                    interactionSource = gridInter,
                    onClick = { onSelectGrid(true) },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Lucide.LayoutGrid, "Grid View", tint = gridTint, modifier = Modifier.size(16.dp))
        }
        Box(
            modifier = Modifier
                .width(44.dp)
                .fillMaxHeight()
                .mizukiPressFeedback(listInter, pressedScale = 0.92f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                .squircleBackground(color = if (!isGridView) AppColors.accent else Color.Transparent, cornerRadius = 11.dp)
                .squircleClip(cornerRadius = 11.dp)
                .hoverable(listInter)
                .tvFocusableClick(
                    shape = MizukiSquircleShape(11.dp),
                    interactionSource = listInter,
                    onClick = { onSelectGrid(false) },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Lucide.List, "List View", tint = listTint, modifier = Modifier.size(16.dp))
        }
    }
}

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
    val interFilter = remember { MutableInteractionSource() }
    val filterHovered by interFilter.collectIsHoveredAsState()
    val barBg by animateColorAsState(
        targetValue = if (isFocused) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "watchlistBarBg",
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
                Icon(Lucide.Search, null, tint = if (isFocused) AppColors.text else AppColors.textMuted, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) Text("Search your watchlist…", color = AppColors.textDim, fontSize = 15.sp)
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier.fillMaxWidth().onFocusChanged { isFocused = it.isFocused },
                        textStyle = TextStyle(color = AppColors.text, fontSize = 14.5.sp, fontWeight = FontWeight.Medium),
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
                            Icon(Lucide.X, "Clear", tint = AppColors.text, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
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
                Icon(Lucide.SlidersHorizontal, "Filters", tint = filterFg, modifier = Modifier.size(15.dp))
                Text(if (hasFilters) "$activeFilterCount" else "Filters", color = filterFg, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun FolderPillsRow(
    selectedKey: String,
    counts: Map<String, Int> = emptyMap(),
    reduceMotion: Boolean,
    onFolderSelected: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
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
            val textColor = if (isSelected) AppColors.onAccent else if (hovered) AppColors.text else AppColors.textMuted
            Box(
                modifier = Modifier
                    .mizukiPressFeedback(inter, pressedScale = 0.94f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                    .squircleBackground(color = bg, cornerRadius = 14.dp)
                    .squircleClip(cornerRadius = 14.dp)
                    .heightIn(min = 44.dp)
                    .hoverable(inter)
                    .tvFocusableClick(shape = MizukiSquircleShape(14.dp), interactionSource = inter, onClick = { onFolderSelected(tab.key) })
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(tab.icon, null, tint = textColor, modifier = Modifier.size(15.dp))
                    Text(tab.label, color = textColor, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
                    counts[tab.key]?.takeIf { it > 0 }?.let { n ->
                        Text("$n", color = if (isSelected) AppColors.onAccent.copy(alpha = 0.68f) else AppColors.textDim, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveWatchlistFilterChipsRow(state: WatchlistState, viewModel: WatchlistViewModel, reduceMotion: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        state.selectedGenres.forEach { genre ->
            ActiveWatchlistChip(genre, reduceMotion) { viewModel.onGenreToggle(genre) }
        }
        if (state.sort != "last_updated" && state.sort != "Recently Updated") {
            ActiveWatchlistChip(state.sort, reduceMotion) { viewModel.updateFilters(newSort = "last_updated") }
        }
        if (state.format != "All formats") {
            ActiveWatchlistChip(formatWatchlistLabel(state.format), reduceMotion) { viewModel.updateFilters(newFormat = "All formats") }
        }
        if (state.status != "All statuses") {
            ActiveWatchlistChip(statusWatchlistLabel(state.status), reduceMotion) { viewModel.updateFilters(newStatus = "All statuses") }
        }
        val interClear = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .heightIn(min = 44.dp)
                .mizukiPressFeedback(interClear, reduceMotion = reduceMotion)
                .squircleBackground(color = AppColors.surface, cornerRadius = 12.dp)
                .squircleClip(cornerRadius = 12.dp)
                .hoverable(interClear)
                .tvFocusableClick(shape = MizukiSquircleShape(12.dp), interactionSource = interClear, onClick = { viewModel.resetAllFilters() })
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Lucide.RotateCcw, null, tint = AppColors.textMuted, modifier = Modifier.size(12.dp))
                Text("Clear all", color = AppColors.textMuted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ActiveWatchlistChip(label: String, reduceMotion: Boolean, onRemove: () -> Unit) {
    val inter = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .mizukiPressFeedback(inter, reduceMotion = reduceMotion)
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
private fun WatchlistEmptyCard(
    folderKey: String,
    hasQueryOrFilters: Boolean,
    reduceMotion: Boolean,
    onReset: () -> Unit,
) {
    val resetInter = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp)
            .mizukiCardEntrance(index = 0, key = "watchlistEmpty-$folderKey", reduceMotion = reduceMotion)
            .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.SheetRadius)
            .squircleClip(cornerRadius = MizukiShape.SheetRadius)
            .padding(vertical = 36.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(Lucide.Bookmark, null, tint = AppColors.textMuted, modifier = Modifier.size(24.dp))
        Text("Nothing in this list", color = AppColors.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        Text(
            if (hasQueryOrFilters) "No anime match your active filters in this folder." else "Add anime to your watchlist to track them here.",
            color = AppColors.textMuted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
        )
        if (hasQueryOrFilters) {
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
                Text("Reset Filters", color = AppColors.onAccent, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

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
                    .mizukiCardEntrance(index = 0, key = "watchlistFilterSheet", riseDistance = 16.dp, reduceMotion = reduceMotion)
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
                    Text("Filters", color = AppColors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .mizukiPressFeedback(resetInter, reduceMotion = reduceMotion)
                            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 10.dp)
                            .squircleClip(cornerRadius = 10.dp)
                            .hoverable(resetInter)
                            .tvFocusableClick(shape = MizukiSquircleShape(10.dp), interactionSource = resetInter, onClick = { viewModel.resetAllFilters() })
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("Reset Filters", color = AppColors.text, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Column(
                    modifier = Modifier.weight(1f, fill = false).heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    FilterGroupTitle("Sorting")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        WATCHLIST_SORT_OPTIONS.forEach { sortOption ->
                            val isSelected = state.sort == sortOption || (sortOption == "Recently Updated" && state.sort == "last_updated")
                            FilterSelectChip(sortOption, isSelected, reduceMotion) { viewModel.updateFilters(newSort = sortOption) }
                        }
                    }
                    FilterGroupTitle("Genres")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        WATCHLIST_GENRES.forEach { genre ->
                            FilterSelectChip(genre, state.selectedGenres.contains(genre), reduceMotion) { viewModel.onGenreToggle(genre) }
                        }
                    }
                    FilterGroupTitle("Format")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        WATCHLIST_FORMAT_OPTIONS.forEach { (value, label) ->
                            FilterSelectChip(label, state.format == value, reduceMotion) { viewModel.updateFilters(newFormat = value) }
                        }
                    }
                    FilterGroupTitle("Status")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        WATCHLIST_STATUS_OPTIONS.forEach { (value, label) ->
                            FilterSelectChip(label, state.status == value, reduceMotion) { viewModel.updateFilters(newStatus = value) }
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
        label = "watchlistFilterChipBg",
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
    ) {
        Text(label, color = if (isSelected) AppColors.onAccent else AppColors.text, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
fun WatchlistSectionHeader(title: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp, top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(title, color = AppColors.text, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp)
        Text("$count", color = AppColors.textMuted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

private data class LibraryFolderTab(val key: String, val label: String, val icon: ImageVector)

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
    "All formats" to "All formats", "TV" to "TV", "TV_SHORT" to "TV Short", "MOVIE" to "Movie",
    "SPECIAL" to "Special", "OVA" to "OVA", "ONA" to "ONA", "MUSIC" to "Music",
)
private val WATCHLIST_STATUS_OPTIONS = listOf(
    "All statuses" to "All statuses", "FINISHED" to "Finished", "RELEASING" to "Releasing",
    "NOT_YET_RELEASED" to "Not Yet Released", "CANCELLED" to "Cancelled", "HIATUS" to "Hiatus",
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
