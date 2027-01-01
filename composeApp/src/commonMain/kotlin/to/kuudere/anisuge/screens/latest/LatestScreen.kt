package com.r3ap3redit.anisurgex.screens.latest

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Clock
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.WifiOff
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.AnimeCard
import com.r3ap3redit.anisurgex.ui.MizukiEmptyState
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.MizukiPageHeader
import com.r3ap3redit.anisurgex.ui.MizukiPosterGridSkeleton
import com.r3ap3redit.anisurgex.ui.MizukiWindowClass
import com.r3ap3redit.anisurgex.ui.mizukiWindowClass
import com.r3ap3redit.anisurgex.ui.OfflineState
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import com.r3ap3redit.anisurgex.ui.MizukiSquircleShape
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LatestEpisodesScreen(
    viewModel: LatestViewModel,
    onAnimeClick: (String) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val scrollState = rememberLazyGridState()
    val reduceMotion = rememberMizukiReduceMotion()

    // Infinite scroll listener
    LaunchedEffect(scrollState) {
        snapshotFlow { scrollState.layoutInfo }.collect { layoutInfo ->
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()
            if (lastVisibleItem != null && lastVisibleItem.index >= layoutInfo.totalItemsCount - 5) {
                viewModel.loadMore()
            }
        }
    }

    Scaffold(
        topBar = {
            MizukiPageHeader(
                title = "Latest Episodes",
                subtitle = "Freshly aired, newest first",
                onBack = onBack,
            )
        },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Column(
            Modifier
                .fillMaxSize()
                .background(AppColors.background)
                .padding(paddingValues)
                .navigationBarsPadding()
        ) {
            // Borderless monochrome filter row with OpenUI motion
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LangFilter.values().forEach { filter ->
                    val isSelected = state.selectedFilter == filter
                    val interaction = remember(filter) { MutableInteractionSource() }
                    val hovered by interaction.collectIsHoveredAsState()
                    val pillBg by animateColorAsState(
                        targetValue = when {
                            isSelected -> AppColors.accent
                            hovered -> AppColors.surfaceVariant
                            else -> AppColors.surface
                        },
                        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                        label = "latest_filter_bg",
                    )
                    val pillFg by animateColorAsState(
                        targetValue = when {
                            isSelected -> AppColors.onAccent
                            hovered -> AppColors.text
                            else -> AppColors.textMuted
                        },
                        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                        label = "latest_filter_fg",
                    )
                    Box(
                        modifier = Modifier
                            .mizukiPressFeedback(
                                interactionSource = interaction,
                                pressedScale = 0.95f,
                                hoveredScale = 1.02f,
                                reduceMotion = reduceMotion,
                            )
                            .squircleBackground(color = pillBg, cornerRadius = 999.dp)
                            .squircleClip(cornerRadius = 999.dp)
                            .hoverable(interaction)
                            .tvFocusableClick(
                                shape = MizukiSquircleShape(999.dp),
                                interactionSource = interaction,
                                onClick = { viewModel.setFilter(filter) },
                            )
                            .heightIn(min = 44.dp)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            filter.name,
                            color = pillFg,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            BoxWithConstraints(
                Modifier
                    .fillMaxSize()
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
                } else if (state.error != null && state.results.isEmpty()) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = hPadding, vertical = 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        MizukiEmptyState(
                            icon = Lucide.WifiOff,
                            title = "Couldn't load episodes",
                            subtitle = state.error!!,
                            actionLabel = "Retry",
                            onAction = { viewModel.refresh() },
                            modifier = Modifier.mizukiCardEntrance(0, reduceMotion = reduceMotion),
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = columns,
                        state = scrollState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = hPadding,
                            end = hPadding,
                            top = 8.dp,
                            bottom = 24.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                        verticalArrangement = Arrangement.spacedBy(itemSpacing)
                    ) {
                        if (state.isLoading && state.results.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                MizukiPosterGridSkeleton(rows = 3)
                            }
                        } else if (state.results.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                MizukiEmptyState(
                                    icon = Lucide.Clock,
                                    title = "No episodes to show",
                                    subtitle = "Freshly aired episodes matching this filter will show up here.",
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
                                            key = "${state.selectedFilter}:${anime.activeSlug}:$index",
                                            reduceMotion = reduceMotion || index >= 12,
                                        ),
                                    showLatestLangBadge = true,
                                    onClick = { onAnimeClick(anime.activeSlug) }
                                )
                            }
                        }

                        if (state.isLoadingMore) {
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
            }
        }
    }
}
