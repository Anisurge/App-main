package com.r3ap3redit.anisurgex.screens.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.composables.icons.lucide.CirclePlay
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.RefreshCw
import com.composables.icons.lucide.X
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.ContinueWatchingItem
import com.r3ap3redit.anisurgex.data.services.WatchTimeStore
import com.r3ap3redit.anisurgex.data.services.mergeLocalWatchTime
import com.r3ap3redit.anisurgex.data.services.utcToday
import com.r3ap3redit.anisurgex.screens.profiles.computeInsightsFromContinueWatching
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.WatchTimeSummary
import com.r3ap3redit.anisurgex.ui.MizukiEmptyState
import com.r3ap3redit.anisurgex.ui.MizukiWindowClass
import com.r3ap3redit.anisurgex.ui.mizukiWindowClass
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.MizukiPageHeader
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.utils.formatDuration
import com.r3ap3redit.anisurgex.utils.latestPerAnime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

private val LiquidAmberPrimary get() = AppColors.accent
private val LiquidAmberLight get() = AppColors.accent
private val LiquidTextMuted get() = AppColors.textMuted
private val LiquidTextDim get() = AppColors.textDim

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ContinueWatchingScreen(
    viewModel: HomeViewModel,
    onWatchClick: (String, String, Int, String?, Double?) -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val preferDub by AppComponent.settingsStore.defaultLangFlow.collectAsState(initial = false)
    val preferredWatchLang = if (preferDub) "dub" else "sub"
    val reduceMotion = rememberMizukiReduceMotion()

    LaunchedEffect(Unit) {
        viewModel.refreshAllContinueWatching()
    }

    val rawItems = remember(state.continueWatchingAll) {
        state.continueWatchingAll.latestPerAnime()
    }
    val watchTimeRevision by WatchTimeStore.revision.collectAsState()
    val watchYear = remember { utcToday().year }
    val watchStats = remember(watchTimeRevision, state.continueWatchingAll, watchYear) {
        mergeLocalWatchTime(
            computeInsightsFromContinueWatching(watchYear, state.continueWatchingAll, completedCount = 0),
            WatchTimeStore.daysForYear(watchYear),
            WatchTimeStore.secondsForYear(watchYear),
        )
    }
    val today = utcToday()
    val lastWatchDays = remember(watchStats, today) {
        (6 downTo 0).map { offset ->
            val date = today.minus(offset, kotlinx.datetime.DateTimeUnit.DAY).toString()
            com.r3ap3redit.anisurgex.data.models.ViewingInsightDay(
                date,
                watchStats.days.firstOrNull { it.date == date }?.watchSeconds
                    ?: WatchTimeStore.secondsOn(date),
            )
        }
    }

    val heroItem = rawItems.firstOrNull()
    val remainingItems = if (rawItems.size > 1) rawItems.drop(1) else emptyList()

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(AppColors.background)
    ) {
        val windowClass = mizukiWindowClass(maxWidth)
        val isSmall = windowClass == MizukiWindowClass.Compact
        val isWideDesktop = windowClass == MizukiWindowClass.Expanded

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                MizukiPageHeader(
                    title = "Continue Watching",
                    subtitle = if (rawItems.isNotEmpty()) "${rawItems.size} series in progress" else null,
                    onBack = onBack,
                    endPadding = if (isWideDesktop) 96.dp else 16.dp,
                ) {
                    val refreshInter = remember { MutableInteractionSource() }
                    val refreshHovered by refreshInter.collectIsHoveredAsState()
                    val refreshBg by animateColorAsState(
                        targetValue = if (refreshHovered) AppColors.surfaceVariant else AppColors.surface,
                        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                        label = "cw_refresh_bg",
                    )
                    Box(
                        Modifier
                            .size(44.dp)
                            .mizukiPressFeedback(
                                interactionSource = refreshInter,
                                pressedScale = 0.92f,
                                hoveredScale = 1.05f,
                                reduceMotion = reduceMotion,
                            )
                            .squircleBackground(color = refreshBg, cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp)
                            .hoverable(refreshInter)
                            .clickable(
                                interactionSource = refreshInter,
                                indication = null,
                                onClick = { viewModel.refreshAllContinueWatching() },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Lucide.RefreshCw,
                            contentDescription = "Refresh",
                            tint = AppColors.text,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        ) { paddingValues ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .navigationBarsPadding()
            ) {
                WatchTimeSummary(
                    totalSeconds = watchStats.watchSeconds,
                    todaySeconds = watchStats.days.firstOrNull { it.date == today.toString() }?.watchSeconds
                        ?: WatchTimeStore.secondsOn(today.toString()),
                    lastDays = lastWatchDays,
                    compact = isSmall,
                    modifier = Modifier.padding(
                        start = if (isWideDesktop) 32.dp else if (isSmall) 14.dp else 20.dp,
                        end = if (isWideDesktop) 32.dp else if (isSmall) 14.dp else 20.dp,
                        top = 8.dp,
                        bottom = 8.dp,
                    ),
                )
                Box(Modifier.weight(1f).fillMaxWidth()) {
                when {
                    state.isLoading && rawItems.isEmpty() -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = AppColors.accent, strokeWidth = 2.5.dp)
                        }
                    }

                    rawItems.isEmpty() -> {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            MizukiEmptyState(
                                icon = Lucide.CirclePlay,
                                title = "No anime in progress",
                                subtitle = "Episodes you start watching will appear here\nso you can easily jump right back into the action.",
                                modifier = Modifier
                                    .widthIn(max = 460.dp)
                                    .mizukiCardEntrance(0, reduceMotion = reduceMotion),
                            )
                        }
                    }

                    // Mobile Layout: Borderless Squircle Hero + Sleek Tonal List Tiles
                    isSmall -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (heroItem != null) {
                                item(key = "hero_continue") {
                                    LiquidFeaturedHeroCard(
                                        item = heroItem,
                                        isSmall = true,
                                        reduceMotion = reduceMotion,
                                        onDelete = { viewModel.removeContinueItem(heroItem) },
                                        onClick = {
                                            onWatchClick(
                                                heroItem.effectiveAnimeId.ifBlank { heroItem.animeId },
                                                heroItem.language?.takeIf { it.equals("sub", true) || it.equals("dub", true) }
                                                    ?: preferredWatchLang,
                                                heroItem.displayEpisode.coerceAtLeast(1),
                                                heroItem.server,
                                                heroItem.progress,
                                            )
                                        }
                                    )
                                }
                            }

                            if (remainingItems.isNotEmpty()) {
                                item(key = "more_header") {
                                    Text(
                                        "RECENTLY WATCHED",
                                        color = LiquidTextDim,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.2.sp,
                                        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp, start = 2.dp)
                                    )
                                }
                                itemsIndexed(
                                    items = remainingItems,
                                    key = { _, it -> "${it.effectiveAnimeId}:${it.displayEpisode}:${it.server.orEmpty()}" },
                                ) { index, item ->
                                    LiquidMobileListCard(
                                        item = item,
                                        index = index + 1,
                                        reduceMotion = reduceMotion,
                                        onDelete = { viewModel.removeContinueItem(item) },
                                        onClick = {
                                            onWatchClick(
                                                item.effectiveAnimeId.ifBlank { item.animeId },
                                                item.language?.takeIf { it.equals("sub", true) || it.equals("dub", true) }
                                                    ?: preferredWatchLang,
                                                item.displayEpisode.coerceAtLeast(1),
                                                item.server,
                                                item.progress,
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Desktop / Tablet Layout: Centered Showcase
                    else -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                            LazyVerticalGrid(
                                columns = if (isWideDesktop) GridCells.Adaptive(minSize = 340.dp) else GridCells.Fixed(2),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 1440.dp),
                                contentPadding = PaddingValues(
                                    start = if (isWideDesktop) 32.dp else 20.dp,
                                    end = if (isWideDesktop) 32.dp else 20.dp,
                                    top = 8.dp,
                                    bottom = 24.dp,
                                ),
                                horizontalArrangement = Arrangement.spacedBy(20.dp),
                                verticalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                if (heroItem != null) {
                                    item(span = { GridItemSpan(maxLineSpan) }, key = "desktop_hero") {
                                        LiquidFeaturedHeroCard(
                                            item = heroItem,
                                            isSmall = false,
                                            reduceMotion = reduceMotion,
                                            onDelete = { viewModel.removeContinueItem(heroItem) },
                                            onClick = {
                                                onWatchClick(
                                                    heroItem.effectiveAnimeId.ifBlank { heroItem.animeId },
                                                    heroItem.language?.takeIf { it.equals("sub", true) || it.equals("dub", true) }
                                                        ?: preferredWatchLang,
                                                    heroItem.displayEpisode.coerceAtLeast(1),
                                                    heroItem.server,
                                                    heroItem.progress,
                                                )
                                            }
                                        )
                                    }
                                }

                                if (remainingItems.isNotEmpty()) {
                                    item(span = { GridItemSpan(maxLineSpan) }, key = "desktop_shelf_header") {
                                        Text(
                                            "MORE IN PROGRESS",
                                            color = LiquidTextDim,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.2.sp,
                                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                                        )
                                    }
                                    itemsIndexed(
                                        items = remainingItems,
                                        key = { _, it -> "${it.effectiveAnimeId}:${it.displayEpisode}:${it.server.orEmpty()}" },
                                    ) { index, item ->
                                        LiquidDesktopCinematicCard(
                                            item = item,
                                            index = index + 1,
                                            reduceMotion = reduceMotion,
                                            onDelete = { viewModel.removeContinueItem(item) },
                                            onClick = {
                                                onWatchClick(
                                                    item.effectiveAnimeId.ifBlank { item.animeId },
                                                    item.language?.takeIf { it.equals("sub", true) || it.equals("dub", true) }
                                                        ?: preferredWatchLang,
                                                    item.displayEpisode.coerceAtLeast(1),
                                                    item.server,
                                                    item.progress,
                                                )
                                            }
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
    }
}

/**
 * Featured Hero Continue Card (Borderless Dark Cinema squircle).
 */
@Composable
private fun LiquidFeaturedHeroCard(
    item: ContinueWatchingItem,
    isSmall: Boolean,
    reduceMotion: Boolean,
    onDelete: () -> Unit,
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val deleteInter = remember { MutableInteractionSource() }
    val deleteHovered by deleteInter.collectIsHoveredAsState()
    val ctaInter = remember { MutableInteractionSource() }
    val progressFraction = parseProgressFraction(item.progress, item.duration)
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = MizukiOpenUiMotion.floatSpec(480, reduceMotion),
        label = "hero_cw_progress",
    )
    val deleteBg by animateColorAsState(
        targetValue = if (deleteHovered) Color.Black.copy(alpha = 0.76f) else Color.Black.copy(alpha = 0.50f),
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "hero_cw_delete_bg",
    )
    val ep = item.displayEpisode.coerceAtLeast(1)
    val pct = (progressFraction * 100).toInt()
    val remainingSec = (item.duration - item.progress).coerceAtLeast(0.0)
    val remainingText = if (remainingSec > 60) "${(remainingSec / 60).toInt()}m remaining" else ""

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isSmall) 180.dp else 236.dp)
            .mizukiCardEntrance(0, key = "${item.effectiveAnimeId}:$ep", reduceMotion = reduceMotion)
            .mizukiPressFeedback(
                interactionSource = inter,
                pressedScale = 0.985f,
                hoveredScale = 1.01f,
                reduceMotion = reduceMotion,
            )
            .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
            .squircleClip(cornerRadius = MizukiShape.CardRadius)
            .hoverable(inter)
            .clickable(interactionSource = inter, indication = null, onClick = onClick)
    ) {
        // High-res Background Image
        AsyncImage(
            model = item.bannerUrl?.ifBlank { null } ?: item.imageUrl.ifBlank { item.cover },
            contentDescription = item.displayTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Cinematic gradient scrims
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.92f),
                            Color.Black.copy(alpha = 0.65f),
                            Color.Black.copy(alpha = 0.35f),
                        )
                    )
                )
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.28f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.88f),
                        )
                    )
                )
        )

        // Borderless delete button top right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .size(44.dp)
                .mizukiPressFeedback(
                    interactionSource = deleteInter,
                    pressedScale = 0.90f,
                    hoveredScale = 1.08f,
                    reduceMotion = reduceMotion,
                )
                .clip(CircleShape)
                .background(deleteBg)
                .hoverable(deleteInter)
                .clickable(interactionSource = deleteInter, indication = null, onClick = onDelete),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Lucide.X,
                contentDescription = "Remove",
                tint = Color.White.copy(alpha = 0.88f),
                modifier = Modifier.size(14.dp)
            )
        }

        // Hero Details
        Column(
            Modifier
                .fillMaxSize()
                .padding(if (isSmall) 16.dp else 24.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(LiquidAmberPrimary)
                )
                Text(
                    "CONTINUE WATCHING",
                    color = LiquidAmberPrimary,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(
                item.displayTitle,
                color = Color.White,
                fontSize = if (isSmall) 17.sp else 24.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                "Episode $ep · $pct% watched" + if (remainingText.isNotBlank()) " · $remainingText" else "",
                color = Color.White.copy(alpha = 0.78f),
                fontSize = if (isSmall) 11.5.sp else 13.sp,
            )
            Spacer(Modifier.height(10.dp))

            // Borderless pill Resume CTA
            Row(
                modifier = Modifier
                    .height(44.dp)
                    .mizukiPressFeedback(
                        interactionSource = ctaInter,
                        pressedScale = 0.95f,
                        hoveredScale = 1.03f,
                        reduceMotion = reduceMotion,
                    )
                    .squircleClip(cornerRadius = 999.dp)
                    .background(LiquidAmberPrimary)
                    .hoverable(ctaInter)
                    .clickable(interactionSource = ctaInter, indication = null, onClick = onClick)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Lucide.Play,
                    contentDescription = null,
                    tint = AppColors.onAccent,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    "Resume Episode $ep",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.onAccent
                )
            }
        }

        // Bottom Progress Line
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(3.5.dp)
                .background(Color.White.copy(alpha = 0.16f))
        ) {
            Box(
                Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(LiquidAmberPrimary, LiquidAmberLight)
                        )
                    )
            )
        }
    }
}

/**
 * Mobile Horizontal List Card in Borderless Dark Cinema squircle style.
 */
@Composable
private fun LiquidMobileListCard(
    item: ContinueWatchingItem,
    index: Int,
    reduceMotion: Boolean,
    onDelete: () -> Unit,
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val deleteInter = remember { MutableInteractionSource() }
    val cardBg by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "mobile_cw_bg",
    )
    val progressFraction = parseProgressFraction(item.progress, item.duration)
    val ep = item.displayEpisode.coerceAtLeast(1)
    val pct = (progressFraction * 100).toInt()
    val remainingSec = (item.duration - item.progress).coerceAtLeast(0.0)
    val remainingText = if (remainingSec > 60) "${(remainingSec / 60).toInt()}m left" else ""

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .mizukiCardEntrance(
                index = index.coerceAtMost(8),
                key = "${item.effectiveAnimeId}:$ep",
                reduceMotion = reduceMotion || index >= 12,
            )
            .mizukiPressFeedback(
                interactionSource = inter,
                pressedScale = 0.98f,
                hoveredScale = 1.01f,
                reduceMotion = reduceMotion,
            )
            .squircleBackground(color = cardBg, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .hoverable(inter)
            .clickable(interactionSource = inter, indication = null, onClick = onClick)
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Left 16:9 Thumbnail
            Box(
                Modifier
                    .width(108.dp)
                    .height(61.dp)
                    .squircleClip(cornerRadius = 10.dp)
                    .background(AppColors.surfaceVariant)
            ) {
                AsyncImage(
                    model = item.imageUrl.ifBlank { item.cover },
                    contentDescription = item.displayTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Dark gradient
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.30f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.70f),
                                )
                            )
                        )
                )

                // Top-left borderless EP pill
                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .squircleClip(cornerRadius = 6.dp)
                        .background(Color.Black.copy(alpha = 0.62f))
                        .padding(horizontal = 5.dp, vertical = 1.5.dp)
                ) {
                    Text("EP $ep", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }

                // Bottom progress track
                Box(
                    Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(AppColors.text.copy(alpha = 0.18f))
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(progressFraction)
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(LiquidAmberPrimary, LiquidAmberLight)
                                )
                            )
                    )
                }
            }

            // Right details column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        item.displayTitle,
                        color = AppColors.text,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Spacer(Modifier.width(4.dp))

                    // Minimal subtle delete icon
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .mizukiPressFeedback(
                                interactionSource = deleteInter,
                                pressedScale = 0.90f,
                                hoveredScale = 1.06f,
                                reduceMotion = reduceMotion,
                            )
                            .clip(CircleShape)
                            .hoverable(deleteInter)
                            .clickable(interactionSource = deleteInter, indication = null, onClick = onDelete),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Lucide.X,
                            contentDescription = "Remove",
                            tint = LiquidTextDim,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Text(
                    "Episode $ep · $pct% watched",
                    color = LiquidTextMuted,
                    fontSize = 11.5.sp,
                )

                if (remainingText.isNotBlank()) {
                    Text(
                        remainingText,
                        color = LiquidAmberLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

/**
 * Desktop Cinematic Card with Borderless Squircle, Hover Reveal, and OpenUI Motion.
 */
@Composable
private fun LiquidDesktopCinematicCard(
    item: ContinueWatchingItem,
    index: Int,
    reduceMotion: Boolean,
    onDelete: () -> Unit,
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val deleteInter = remember { MutableInteractionSource() }

    val cardBg by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "desktop_cw_bg",
    )
    val hoverOverlayAlpha by animateFloatAsState(
        targetValue = if (hovered) 1f else 0f,
        animationSpec = MizukiOpenUiMotion.floatSpec(160, reduceMotion),
        label = "hover_overlay"
    )

    val progressFraction = parseProgressFraction(item.progress, item.duration)
    val ep = item.displayEpisode.coerceAtLeast(1)
    val pct = (progressFraction * 100).toInt()
    val remainingSec = (item.duration - item.progress).coerceAtLeast(0.0)
    val remainingText = if (remainingSec > 60) "${(remainingSec / 60).toInt()}m left" else ""

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .mizukiCardEntrance(
                index = index.coerceAtMost(8),
                key = "${item.effectiveAnimeId}:$ep",
                reduceMotion = reduceMotion || index >= 12,
            )
            .mizukiPressFeedback(
                interactionSource = inter,
                pressedScale = 0.98f,
                hoveredScale = 1.02f,
                reduceMotion = reduceMotion,
            )
            .squircleBackground(color = cardBg, cornerRadius = 18.dp)
            .squircleClip(cornerRadius = 18.dp)
            .hoverable(inter)
            .clickable(
                interactionSource = inter,
                indication = null,
                onClick = onClick,
            )
    ) {
        // Top 16:9 Thumbnail Box
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(AppColors.surfaceVariant)
        ) {
            AsyncImage(
                model = item.imageUrl.ifBlank { item.cover },
                contentDescription = item.displayTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Scrim
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.55f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.75f),
                            )
                        )
                    )
            )

            // Top Badges Row (borderless translucent pills)
            Row(
                Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // EP badge
                Box(
                    Modifier
                        .squircleClip(cornerRadius = 8.dp)
                        .background(Color.Black.copy(alpha = 0.58f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        "EP $ep",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Time badge
                if (item.duration > 0) {
                    Box(
                        Modifier
                            .squircleClip(cornerRadius = 8.dp)
                            .background(Color.Black.copy(alpha = 0.58f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            "${formatDuration(item.progress)} / ${formatDuration(item.duration)}",
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            if (hoverOverlayAlpha > 0.01f) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = hoverOverlayAlpha }
                        .background(Color.Black.copy(alpha = 0.42f)),
                    contentAlignment = Alignment.Center
                ) {
                    // Center Resume Pill (borderless high-contrast)
                    Box(
                        Modifier
                            .squircleClip(cornerRadius = 999.dp)
                            .background(AppColors.accent)
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Lucide.Play,
                                contentDescription = null,
                                tint = AppColors.onAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                "Resume EP $ep",
                                color = AppColors.onAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Top-right Delete Button (borderless)
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(44.dp)
                            .mizukiPressFeedback(
                                interactionSource = deleteInter,
                                pressedScale = 0.90f,
                                hoveredScale = 1.08f,
                                reduceMotion = reduceMotion,
                            )
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.72f))
                            .hoverable(deleteInter)
                            .clickable(interactionSource = deleteInter, indication = null, onClick = onDelete),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Lucide.X,
                            contentDescription = "Remove",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Bottom progress track
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(3.5.dp)
                    .background(Color.White.copy(alpha = 0.18f))
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(progressFraction)
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(LiquidAmberPrimary, LiquidAmberLight)
                            )
                        )
                )
            }
        }

        // Bottom Details Area
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                item.displayTitle,
                color = AppColors.text,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(LiquidAmberPrimary)
                )
                Text(
                    "Episode $ep · $pct% watched" + if (remainingText.isNotBlank()) " · $remainingText" else "",
                    color = LiquidTextMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun parseProgressFraction(progress: Double, duration: Double): Float {
    return if (duration > 0) (progress / duration).toFloat().coerceIn(0f, 1f) else 0f
}
