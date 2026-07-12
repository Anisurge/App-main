package com.r3ap3redit.anisurgex.screens.tv

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.data.models.AnimeItem
import com.r3ap3redit.anisurgex.data.models.RowId
import com.r3ap3redit.anisurgex.i18n.resolveDisplayTitle
import com.r3ap3redit.anisurgex.screens.home.HomeUiState
import com.r3ap3redit.anisurgex.screens.home.HomeViewModel
import com.r3ap3redit.anisurgex.screens.search.SearchViewModel
import com.r3ap3redit.anisurgex.screens.watchlist.WatchlistViewModel
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.AnimeCard
import com.r3ap3redit.anisurgex.ui.tvFocusableClick

private enum class TvTab {
    Home,
    Search,
    Watchlist,
}

/** Compact TV scale — phone-sized cards look huge on 10-foot UI density. */
private object TvDimens {
    val railWidth = 108.dp
    val railBtnHeight = 44.dp
    val contentPadH = 18.dp
    val contentPadV = 12.dp
    val heroWidth = 620.dp
    val heroHeight = 200.dp
    val continueWidth = 260.dp
    val cardWidth = 128.dp
    val shelfGap = 10.dp
    val rowGap = 14.dp
    val titleSp = 18.sp
    val heroTitleSp = 22.sp
    val bodySp = 12.sp
    val hintSp = 11.sp
}

@Composable
fun TvAppShell(
    homeViewModel: HomeViewModel,
    searchViewModel: SearchViewModel,
    watchlistViewModel: WatchlistViewModel,
    onAnimeClick: (String) -> Unit,
    onWatchClick: (String, String, Int, String?, Double?) -> Unit,
    onLogout: () -> Unit,
) {
    val homeState by homeViewModel.uiState.collectAsState()
    val searchState by searchViewModel.uiState.collectAsState()
    val watchlistState by watchlistViewModel.uiState.collectAsState()

    var currentTab by remember { mutableStateOf(TvTab.Home) }
    var query by remember { mutableStateOf(searchState.keyword) }

    val homeRailFocus = remember { FocusRequester() }
    val searchRailFocus = remember { FocusRequester() }
    val watchlistRailFocus = remember { FocusRequester() }
    val logoutRailFocus = remember { FocusRequester() }
    val contentFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { homeRailFocus.requestFocus() }
        homeViewModel.refresh(force = true)
        homeViewModel.refreshContinueWatching()
        watchlistViewModel.refresh()
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.background),
    ) {
        TvRail(
            currentTab = currentTab,
            onTabSelected = { currentTab = it },
            onLogout = onLogout,
            homeFocus = homeRailFocus,
            searchFocus = searchRailFocus,
            watchlistFocus = watchlistRailFocus,
            logoutFocus = logoutRailFocus,
            contentFocus = contentFocus,
        )

        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(AppColors.border),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = TvDimens.contentPadH, vertical = TvDimens.contentPadV),
        ) {
            Text(
                text = "White outline = focused · OK opens · ← back to menu · → into content",
                color = AppColors.textMuted,
                fontSize = TvDimens.hintSp,
                modifier = Modifier.padding(bottom = 8.dp),
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .focusGroup(),
            ) {
                when (currentTab) {
                    TvTab.Home -> TvHomeTab(
                        state = homeState,
                        contentFocus = contentFocus,
                        railFocus = homeRailFocus,
                        onAnimeClick = onAnimeClick,
                        onWatchClick = onWatchClick,
                    )

                    TvTab.Search -> TvSearchTab(
                        query = query,
                        onQueryChange = { value ->
                            query = value
                            searchViewModel.onKeywordChange(value)
                        },
                        state = searchState,
                        contentFocus = contentFocus,
                        railFocus = searchRailFocus,
                        onSearch = { searchViewModel.search() },
                        onAnimeClick = onAnimeClick,
                    )

                    TvTab.Watchlist -> TvWatchlistTab(
                        state = watchlistState,
                        contentFocus = contentFocus,
                        railFocus = watchlistRailFocus,
                        onFolderSelected = { watchlistViewModel.onFolderChange(it) },
                        onAnimeClick = onAnimeClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun TvRail(
    currentTab: TvTab,
    onTabSelected: (TvTab) -> Unit,
    onLogout: () -> Unit,
    homeFocus: FocusRequester,
    searchFocus: FocusRequester,
    watchlistFocus: FocusRequester,
    logoutFocus: FocusRequester,
    contentFocus: FocusRequester,
) {
    Column(
        modifier = Modifier
            .width(TvDimens.railWidth)
            .fillMaxHeight()
            .background(AppColors.background)
            .padding(horizontal = 10.dp, vertical = 14.dp)
            .focusGroup(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "AniSuge",
                color = AppColors.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp),
            )

            // Right from ANY rail item jumps into content — not only Logout.
            TvRailButton(
                label = "Home",
                icon = Icons.Outlined.Home,
                selected = currentTab == TvTab.Home,
                focusRequester = homeFocus,
                focusProps = {
                    down = searchFocus
                    right = contentFocus
                },
                onClick = { onTabSelected(TvTab.Home) },
            )

            TvRailButton(
                label = "Search",
                icon = Icons.Default.Search,
                selected = currentTab == TvTab.Search,
                focusRequester = searchFocus,
                focusProps = {
                    up = homeFocus
                    down = watchlistFocus
                    right = contentFocus
                },
                onClick = { onTabSelected(TvTab.Search) },
            )

            TvRailButton(
                label = "List",
                icon = Icons.Outlined.Bookmarks,
                selected = currentTab == TvTab.Watchlist,
                focusRequester = watchlistFocus,
                focusProps = {
                    up = searchFocus
                    down = logoutFocus
                    right = contentFocus
                },
                onClick = { onTabSelected(TvTab.Watchlist) },
            )
        }

        TvRailButton(
            label = "Logout",
            icon = Icons.AutoMirrored.Outlined.Logout,
            selected = false,
            focusRequester = logoutFocus,
            focusProps = {
                up = watchlistFocus
                right = contentFocus
            },
            onClick = onLogout,
        )
    }
}

@Composable
private fun TvRailButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    focusRequester: FocusRequester? = null,
    focusProps: (androidx.compose.ui.focus.FocusProperties.() -> Unit)? = null,
    onClick: () -> Unit,
) {
    val bgColor = if (selected) AppColors.surfaceVariant else Color.Transparent
    val borderColor = if (selected) AppColors.border else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(TvDimens.railBtnHeight)
            .background(bgColor, RoundedCornerShape(10.dp))
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .tvFocusableClick(
                shape = RoundedCornerShape(10.dp),
                focusRequester = focusRequester,
                focusProps = focusProps,
                onClick = onClick,
            )
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = AppColors.text, modifier = Modifier.size(18.dp))
        Text(label, color = AppColors.text, fontSize = 13.sp)
    }
}

@Composable
private fun TvHomeTab(
    state: HomeUiState,
    contentFocus: FocusRequester,
    railFocus: FocusRequester,
    onAnimeClick: (String) -> Unit,
    onWatchClick: (String, String, Int, String?, Double?) -> Unit,
) {
    val preferDub by com.r3ap3redit.anisurgex.AppComponent.settingsStore.defaultLangFlow.collectAsState(initial = false)
    val preferredWatchLang = if (preferDub) "dub" else "sub"

    if (state.isLoading && state.latestAired.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color.White)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(TvDimens.rowGap),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        val heroItems = state.latestAired.take(6)
        val heroItem = heroItems.firstOrNull()
        if (heroItems.isNotEmpty()) {
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(heroItems.size) { index ->
                        val item = heroItems[index]
                        TvHero(
                            item = item,
                            focusRequester = if (index == 0) contentFocus else null,
                            railFocus = railFocus,
                            onClick = { onAnimeClick(item.activeSlug) },
                        )
                    }
                }
            }
        }

        val visibleRows = state.layout.rows.filter { it.visible && it.id in RowId.TV_SUPPORTED }
        var firstShelf = true
        visibleRows.forEach { layoutRow ->
            when (layoutRow.id) {
                RowId.CONTINUE_WATCHING -> if (state.continueWatching.isNotEmpty()) {
                    item {
                        Text(
                            "Continue",
                            color = Color.White,
                            fontSize = TvDimens.titleSp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(TvDimens.shelfGap)) {
                            items(state.continueWatching.size) { index ->
                                val item = state.continueWatching[index]
                                val isEntry = index == 0 && heroItem == null && firstShelf
                                TvContinueWatchingCard(
                                    item = item,
                                    focusRequester = if (isEntry) contentFocus else null,
                                    railFocus = railFocus,
                                    onClick = {
                                        onWatchClick(
                                            item.animeId,
                                            item.language?.takeIf {
                                                it.equals("sub", true) || it.equals("dub", true)
                                            } ?: preferredWatchLang,
                                            item.displayEpisode,
                                            item.server,
                                            item.progress,
                                        )
                                    },
                                )
                            }
                        }
                    }
                    firstShelf = false
                }
                RowId.LATEST_EPISODES -> if (state.latestAired.isNotEmpty()) {
                    item {
                        TvAnimeShelf(
                            title = "Latest",
                            items = state.latestAired,
                            focusRequester = if (heroItem == null && firstShelf) contentFocus else null,
                            railFocus = railFocus,
                            showLatestLangBadge = true,
                            onAnimeClick = onAnimeClick,
                        )
                    }
                    firstShelf = false
                }
                RowId.NEW_ON_APP, RowId.UPCOMING,
                RowId.TRENDING_WEEK, RowId.NEW_SEASONS,
                RowId.RECOMMENDED, RowId.HIDDEN_GEMS -> Unit
            }
        }
    }
}

@Composable
private fun TvHero(
    item: AnimeItem,
    focusRequester: FocusRequester?,
    railFocus: FocusRequester,
    onClick: () -> Unit,
) {
    val bannerUrl = item.bannerUrl ?: item.imageUrl
    val title = item.displayTitle.ifBlank { item.english.ifBlank { item.romaji.ifBlank { "Anime" } } }

    Box(
        modifier = Modifier
            .width(TvDimens.heroWidth)
            .height(TvDimens.heroHeight)
            .clip(RoundedCornerShape(14.dp))
            .tvFocusableClick(
                shape = RoundedCornerShape(14.dp),
                focusRequester = focusRequester,
                focusProps = { left = railFocus },
                onClick = onClick,
            ),
    ) {
        AsyncImage(
            model = bannerUrl,
            contentDescription = title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.78f),
                            Color.Black.copy(alpha = 0.35f),
                            Color.Transparent,
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
                .widthIn(max = 420.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title,
                color = AppColors.text,
                fontSize = TvDimens.heroTitleSp,
                fontWeight = FontWeight.Bold,
                lineHeight = 26.sp,
                maxLines = 2,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .background(AppColors.accent, RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = AppColors.onAccent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text("Open", color = AppColors.onAccent, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
                Text(
                    text = "OK to open",
                    color = AppColors.textMuted,
                    fontSize = TvDimens.hintSp,
                )
            }
        }
    }
}

@Composable
private fun TvContinueWatchingCard(
    item: com.r3ap3redit.anisurgex.data.models.ContinueWatchingItem,
    focusRequester: FocusRequester? = null,
    railFocus: FocusRequester? = null,
    onClick: () -> Unit,
) {
    val title = item.resolveDisplayTitle()
    val progressFrac = if (item.duration > 0) (item.progress / item.duration).toFloat().coerceIn(0f, 1f) else 0f

    Column(
        modifier = Modifier
            .width(TvDimens.continueWidth)
            .tvFocusableClick(
                shape = RoundedCornerShape(12.dp),
                focusRequester = focusRequester,
                focusProps = if (railFocus != null) {
                    { left = railFocus }
                } else null,
                onClick = onClick,
            ),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(12.dp))
                .background(AppColors.surface),
        ) {
            AsyncImage(
                model = item.banner ?: item.cover,
                contentDescription = title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.16f)))

            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(Color.White.copy(alpha = 0.20f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFrac)
                        .height(4.dp)
                        .background(AppColors.accent),
                )
            }

            Text(
                text = "EP ${item.displayEpisode}",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 8.dp, bottom = 8.dp)
                    .background(Color.Black.copy(alpha = 0.62f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }

        Text(
            text = title,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun TvAnimeShelf(
    title: String,
    items: List<AnimeItem>,
    railFocus: FocusRequester,
    focusRequester: FocusRequester? = null,
    showLatestLangBadge: Boolean = false,
    onAnimeClick: (String) -> Unit,
) {
    if (items.isEmpty()) return

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, color = Color.White, fontSize = TvDimens.titleSp, fontWeight = FontWeight.Bold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(TvDimens.shelfGap)) {
            items(items.size) { index ->
                val anime = items[index]
                AnimeCard(
                    item = anime,
                    compact = true,
                    modifier = Modifier
                        .width(TvDimens.cardWidth)
                        .then(
                            if (focusRequester != null && index == 0) {
                                Modifier
                                    .focusRequester(focusRequester)
                                    .focusProperties { left = railFocus }
                            } else if (index == 0) {
                                Modifier.focusProperties { left = railFocus }
                            } else {
                                Modifier
                            }
                        ),
                    showLatestLangBadge = showLatestLangBadge,
                    onClick = { onAnimeClick(anime.activeSlug) },
                )
            }
        }
    }
}

@Composable
private fun TvSearchTab(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    state: com.r3ap3redit.anisurgex.screens.search.SearchUiState,
    contentFocus: FocusRequester,
    railFocus: FocusRequester,
    onAnimeClick: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text("Search", color = Color.White, fontSize = TvDimens.titleSp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                label = { Text("Title") },
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(contentFocus)
                    .focusProperties { left = railFocus },
            )
            TextButton(
                onClick = onSearch,
                modifier = Modifier
                    .height(48.dp)
                    .tvFocusableClick(shape = RoundedCornerShape(8.dp), onClick = onSearch),
            ) {
                Text("Search")
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (state.isLoading && state.results.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.White)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 120.dp),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 32.dp),
            ) {
                items(state.results.size) { index ->
                    val anime = state.results[index]
                    AnimeCard(
                        item = anime,
                        compact = true,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onAnimeClick(anime.activeSlug) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TvWatchlistTab(
    state: com.r3ap3redit.anisurgex.screens.watchlist.WatchlistState,
    contentFocus: FocusRequester,
    railFocus: FocusRequester,
    onFolderSelected: (String) -> Unit,
    onAnimeClick: (String) -> Unit,
) {
    val folders = listOf(
        "All lists" to "All",
        "WATCHING" to "WATCHING",
        "PLANNING" to "PLANNING",
        "COMPLETED" to "COMPLETED",
        "PAUSED" to "PAUSED",
        "DROPPED" to "DROPPED",
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Text("Watchlist", color = Color.White, fontSize = TvDimens.titleSp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(folders.size) { index ->
                val (label, apiFolder) = folders[index]
                val selected = state.selectedFolder.equals(label, ignoreCase = true)
                Text(
                    text = label,
                    color = if (selected) Color.Black else Color.White,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .background(
                            if (selected) Color.White else Color.White.copy(alpha = 0.08f),
                            RoundedCornerShape(999.dp),
                        )
                        .tvFocusableClick(
                            shape = RoundedCornerShape(999.dp),
                            focusRequester = if (index == 0) contentFocus else null,
                            focusProps = if (index == 0) {
                                { left = railFocus }
                            } else null,
                        ) {
                            onFolderSelected(apiFolder)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (state.isLoading && state.items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.White)
            }
            return
        }

        if (state.items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No anime in this list", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
            }
            return
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 120.dp),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 32.dp),
        ) {
            items(state.items.size) { index ->
                val anime = state.items[index]
                AnimeCard(
                    item = anime,
                    compact = true,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onAnimeClick(anime.activeSlug) },
                )
            }
        }
    }
}
