package com.r3ap3redit.anisurgex.screens.home

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.ContinueWatchingItem
import com.r3ap3redit.anisurgex.platform.isDesktopPlatform
import com.r3ap3redit.anisurgex.utils.formatDuration
import com.r3ap3redit.anisurgex.utils.latestPerAnime

@Composable
fun ContinueWatchingScreen(
    viewModel: HomeViewModel,
    onWatchClick: (String, String, Int, String?, Double?) -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val preferDub by AppComponent.settingsStore.defaultLangFlow.collectAsState(initial = false)
    val preferredWatchLang = if (preferDub) "dub" else "sub"
    val isDesktop = isDesktopPlatform

    LaunchedEffect(Unit) {
        viewModel.refreshAllContinueWatching()
    }

    val rawItems = remember(state.continueWatchingAll) {
        state.continueWatchingAll.latestPerAnime()
    }

    val heroItem = rawItems.firstOrNull()
    val remainingItems = if (rawItems.size > 1) rawItems.drop(1) else emptyList()

    Scaffold(
        containerColor = Color(0xFF07080B),
        topBar = {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF07080B).copy(alpha = 0.95f))
                    .padding(
                        start = if (isDesktop) 36.dp else 16.dp,
                        end = if (isDesktop) 120.dp else 16.dp,
                        top = 14.dp,
                        bottom = 14.dp,
                    )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }

                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    "Continue Watching",
                                    color = Color.White,
                                    fontSize = if (isDesktop) 22.sp else 19.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (rawItems.isNotEmpty()) {
                                    Box(
                                        Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFFF59E0B).copy(alpha = 0.15f))
                                            .border(0.5.dp, Color(0xFFF59E0B).copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            "${rawItems.size}",
                                            color = Color(0xFFFBBF24),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Text(
                                "Pick up right where you left off",
                                color = Color(0xFF94A3B8),
                                fontSize = 12.5.sp,
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.refreshAllContinueWatching() },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.06f))
                            .border(1.dp, Color.White.copy(alpha = 0.10f), CircleShape),
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val isSmall = maxWidth < 720.dp

            when {
                state.isLoading && rawItems.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFFF59E0B), strokeWidth = 2.5.dp)
                    }
                }

                rawItems.isEmpty() -> {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFF10121A))
                                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(24.dp))
                                .padding(horizontal = 36.dp, vertical = 44.dp)
                        ) {
                            Box(
                                Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF59E0B).copy(alpha = 0.12f))
                                    .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.30f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.PlayCircleFilled,
                                    contentDescription = null,
                                    tint = Color(0xFFF59E0B),
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Text(
                                "No anime in progress",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Episodes you start watching will appear here\nso you can easily jump right back into the action.",
                                color = Color(0xFF94A3B8),
                                fontSize = 13.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                // Mobile Layout: Featured Hero + Compact Horizontal List Cards
                isSmall -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 90.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (heroItem != null) {
                            item(key = "hero_continue") {
                                FeaturedContinueHeroCard(
                                    item = heroItem,
                                    isSmall = true,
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
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp, start = 4.dp)
                                )
                            }
                            items(remainingItems, key = { "${it.effectiveAnimeId}:${it.displayEpisode}:${it.server.orEmpty()}" }) { item ->
                                MobileContinueWatchingListCard(
                                    item = item,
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

                // Desktop / Tablet Layout: Centered Showcase with Hero + 3-Column Cinematic Cards
                else -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 340.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 1440.dp),
                            contentPadding = PaddingValues(start = 36.dp, end = 36.dp, top = 8.dp, bottom = 90.dp),
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            if (heroItem != null) {
                                item(span = { GridItemSpan(maxLineSpan) }, key = "desktop_hero") {
                                    FeaturedContinueHeroCard(
                                        item = heroItem,
                                        isSmall = false,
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
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                                    )
                                }
                                items(remainingItems, key = { "${it.effectiveAnimeId}:${it.displayEpisode}:${it.server.orEmpty()}" }) { item ->
                                    DesktopCinematicContinueCard(
                                        item = item,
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

/**
 * Featured Hero Continue Card (Top most recently watched series).
 */
@Composable
private fun FeaturedContinueHeroCard(
    item: ContinueWatchingItem,
    isSmall: Boolean,
    onDelete: () -> Unit,
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val progressFraction = parseProgressFraction(item.progress, item.duration)
    val ep = item.displayEpisode.coerceAtLeast(1)
    val pct = (progressFraction * 100).toInt()
    val remainingSec = (item.duration - item.progress).coerceAtLeast(0.0)
    val remainingText = if (remainingSec > 60) "${(remainingSec / 60).toInt()}m remaining" else ""

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isSmall) 180.dp else 230.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF10121A))
            .border(
                BorderStroke(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(
                            if (hovered) Color(0xFFF59E0B).copy(alpha = 0.50f) else Color.White.copy(alpha = 0.16f),
                            Color.White.copy(alpha = 0.05f),
                        )
                    )
                ),
                RoundedCornerShape(20.dp)
            )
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

        // Smooth cinematic scrims
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.88f),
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
                            Color.Black.copy(alpha = 0.30f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.85f),
                        )
                    )
                )
        )

        // Delete button top right
        IconButton(
            onClick = onDelete,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(32.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.60f))
                .border(0.5.dp, Color.White.copy(alpha = 0.15f), CircleShape)
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Remove",
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(15.dp)
            )
        }

        // Hero Details
        Column(
            Modifier
                .fillMaxSize()
                .padding(if (isSmall) 16.dp else 24.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                "LATEST PROGRESS",
                color = Color(0xFFF59E0B),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                item.displayTitle,
                color = Color.White,
                fontSize = if (isSmall) 18.sp else 24.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Episode $ep · $pct% watched" + if (remainingText.isNotBlank()) " · $remainingText" else "",
                color = Color(0xFFCBD5E1),
                fontSize = if (isSmall) 12.sp else 13.sp,
            )
            Spacer(Modifier.height(14.dp))

            // Action Row
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF59E0B),
                        contentColor = Color.Black,
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        Text(
                            "Resume Episode $ep",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }
            }
        }

        // Bottom Amber Progress Line
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(4.dp)
                .background(Color.White.copy(alpha = 0.20f))
        ) {
            Box(
                Modifier
                    .fillMaxWidth(progressFraction)
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFF59E0B), Color(0xFFFBBF24))
                        )
                    )
            )
        }
    }
}

/**
 * Mobile Horizontal List Card (Compact, Apple TV+ / Netflix style).
 */
@Composable
private fun MobileContinueWatchingListCard(
    item: ContinueWatchingItem,
    onDelete: () -> Unit,
    onClick: () -> Unit,
) {
    val progressFraction = parseProgressFraction(item.progress, item.duration)
    val ep = item.displayEpisode.coerceAtLeast(1)
    val pct = (progressFraction * 100).toInt()
    val remainingSec = (item.duration - item.progress).coerceAtLeast(0.0)
    val remainingText = if (remainingSec > 60) "${(remainingSec / 60).toInt()}m left" else ""

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF10121A))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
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
                    .width(120.dp)
                    .height(68.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1A1D27))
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
                                    Color.Black.copy(alpha = 0.40f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.70f),
                                )
                            )
                        )
                )

                // Center mini play button
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC10121A))
                        .border(1.dp, Color.White.copy(alpha = 0.40f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp).offset(x = 0.5.dp)
                    )
                }

                // Top-left EP pill
                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xCC10121A))
                        .border(0.5.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 5.dp, vertical = 1.5.dp)
                ) {
                    Text("EP $ep", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                }

                // Bottom amber progress track
                Box(
                    Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Color.White.copy(alpha = 0.20f))
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(progressFraction)
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFF59E0B), Color(0xFFFBBF24))
                                )
                            )
                    )
                }
            }

            // Middle Column: Title, Episode & Progress
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    item.displayTitle,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    "Episode $ep · $pct% watched",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (item.duration > 0) {
                        Text(
                            "${formatDuration(item.progress)} / ${formatDuration(item.duration)}",
                            color = Color(0xFFFBBF24),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    if (remainingText.isNotBlank()) {
                        Text(
                            "($remainingText)",
                            color = Color(0xFF64748B),
                            fontSize = 11.sp,
                        )
                    }
                }
            }

            // Right: Delete/Remove button
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.10f), CircleShape)
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Remove",
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

/**
 * Desktop Cinematic Card with Rich Hover, Reveal Buttons, and Structured Metadata.
 */
@Composable
private fun DesktopCinematicContinueCard(
    item: ContinueWatchingItem,
    onDelete: () -> Unit,
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()

    val cardScale by animateFloatAsState(
        targetValue = if (hovered) 1.025f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "desktop_cw_scale"
    )

    val hoverOverlayAlpha by animateFloatAsState(
        targetValue = if (hovered) 1f else 0f,
        animationSpec = tween(140),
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
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF10121A))
            .border(
                BorderStroke(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(
                            if (hovered) Color(0xFFF59E0B).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f),
                            if (hovered) Color(0xFFF59E0B).copy(alpha = 0.20f) else Color.White.copy(alpha = 0.05f),
                        )
                    )
                ),
                RoundedCornerShape(16.dp)
            )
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
                .background(Color(0xFF181A24))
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

            // Top Badges Row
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
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xCC10121A))
                        .border(0.5.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(6.dp))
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
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xCC10121A))
                            .border(0.5.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(6.dp))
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
                        .background(Color.Black.copy(alpha = 0.40f)),
                    contentAlignment = Alignment.Center
                ) {
                    // Center Resume Pill
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xE610121A))
                            .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.70f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                "Resume EP $ep",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Top-right Delete Button
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.75f))
                            .border(0.5.dp, Color.White.copy(alpha = 0.20f), CircleShape)
                            .clickable(onClick = onDelete),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Remove",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Bottom amber progress track
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(3.5.dp)
                    .background(Color.White.copy(alpha = 0.20f))
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(progressFraction)
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFF59E0B), Color(0xFFFBBF24))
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
                color = Color.White,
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
                        .background(Color(0xFFF59E0B))
                )
                Text(
                    "Episode $ep · $pct% watched" + if (remainingText.isNotBlank()) " · $remainingText" else "",
                    color = Color(0xFF94A3B8),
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
