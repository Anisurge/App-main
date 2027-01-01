package com.r3ap3redit.anisurgex.screens.newonapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Sparkles
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.AnimeCard
import com.r3ap3redit.anisurgex.ui.MizukiEmptyState
import com.r3ap3redit.anisurgex.ui.MizukiPageHeader
import com.r3ap3redit.anisurgex.ui.MizukiPosterGridSkeleton
import com.r3ap3redit.anisurgex.ui.MizukiWindowClass
import com.r3ap3redit.anisurgex.ui.OfflineState
import com.r3ap3redit.anisurgex.ui.mizukiWindowClass
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewOnAppScreen(
    viewModel: NewOnAppViewModel,
    onAnimeClick: (String) -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val scrollState = rememberLazyGridState()
    val reduceMotion = rememberMizukiReduceMotion()

    LaunchedEffect(scrollState) {
        snapshotFlow { scrollState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .map { it ?: 0 }
            .distinctUntilChanged()
            .collectLatest { lastVisibleIndex ->
                val total = scrollState.layoutInfo.totalItemsCount
                if (total > 0 && lastVisibleIndex >= total - 6) {
                    viewModel.loadMore()
                }
            }
    }

    Scaffold(
        topBar = {
            MizukiPageHeader(
                title = "New on App",
                subtitle = "Recently added to Anisurge",
                onBack = onBack,
            )
        },
        containerColor = Color.Transparent,
    ) { paddingValues ->
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .background(AppColors.background)
                .padding(paddingValues)
                .navigationBarsPadding(),
        ) {
            val windowClass = mizukiWindowClass(maxWidth)
            val columns = when (windowClass) {
                MizukiWindowClass.Compact -> GridCells.Fixed(3)
                MizukiWindowClass.Medium -> GridCells.Fixed(4)
                MizukiWindowClass.Expanded -> GridCells.Fixed(6)
            }
            val hPadding = when (windowClass) {
                MizukiWindowClass.Compact -> 12.dp
                MizukiWindowClass.Medium -> 20.dp
                MizukiWindowClass.Expanded -> 24.dp
            }
            val itemSpacing = if (windowClass == MizukiWindowClass.Compact) 8.dp else 16.dp

            val showOffline = state.isOffline && state.results.isEmpty()
            if (showOffline) {
                OfflineState(onRetry = { viewModel.refresh() }, isLoading = state.isLoading)
                return@BoxWithConstraints
            }

            LazyVerticalGrid(
                columns = columns,
                state = scrollState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = hPadding,
                    end = hPadding,
                    top = 8.dp,
                    bottom = 24.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                verticalArrangement = Arrangement.spacedBy(itemSpacing),
            ) {
                if (state.isLoading && state.results.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        MizukiPosterGridSkeleton(rows = 3)
                    }
                } else if (state.results.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        MizukiEmptyState(
                            icon = Lucide.Sparkles,
                            title = "Nothing to show yet",
                            subtitle = "Newly added series will appear here as soon as they drop.",
                            actionLabel = "Retry",
                            onAction = { viewModel.refresh() },
                            modifier = Modifier
                                .padding(vertical = 24.dp)
                                .mizukiCardEntrance(0, reduceMotion = reduceMotion),
                        )
                    }
                } else {
                    itemsIndexed(state.results) { index, anime ->
                        AnimeCard(
                            item = anime,
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                                .mizukiCardEntrance(
                                    index = index.coerceAtMost(8),
                                    key = "${anime.activeSlug}:$index",
                                    reduceMotion = reduceMotion || index >= 12,
                                ),
                            onClick = { onAnimeClick(anime.activeSlug) },
                        )
                    }
                }

                if (state.isLoadingMore) {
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
    }
}
