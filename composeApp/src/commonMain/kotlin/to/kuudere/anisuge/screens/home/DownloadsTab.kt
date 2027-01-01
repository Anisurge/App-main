package com.r3ap3redit.anisurgex.screens.home

import com.r3ap3redit.anisurgex.theme.AppColors
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.utils.DownloadManager
import com.r3ap3redit.anisurgex.utils.DownloadTask
import com.r3ap3redit.anisurgex.utils.padTwo
import com.r3ap3redit.anisurgex.ui.ConfirmDialog
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.MizukiWindowClass
import com.r3ap3redit.anisurgex.ui.mizukiWindowClass
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import top.yukonga.miuix.kmp.squircle.SquircleDefaults
import top.yukonga.miuix.kmp.squircle.addSquircleRect
import com.composables.icons.lucide.Download
import com.composables.icons.lucide.Folder
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import com.composables.icons.lucide.Pause
import com.composables.icons.lucide.Play

private fun formatDuration(seconds: Double): String {
    val totalSeconds = seconds.toInt()
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return if (mins >= 60) {
        val hrs = mins / 60
        val remainingMins = mins % 60
        "$hrs:${padTwo(remainingMins)}:${padTwo(secs)}"
    } else {
        "${padTwo(mins)}:${padTwo(secs)}"
    }
}


// ── Downloads Tab (home-quality, offline-first) ───────────────────────────

private enum class DownloadsFilter { All, Active, Ready, Failed }

private data class DownloadAnimeGroup(
    val animeId: String,
    val title: String,
    val coverImage: String?,
    val tasks: List<DownloadTask>,
    val priority: Int,
    val latestIndex: Int,
)

private fun downloadTaskPriority(task: DownloadTask): Int = when {
    task.status.startsWith("Downloading") -> 0
    task.status == "Fetching stream..." -> 0
    task.isPaused -> 1
    task.status.startsWith("Failed") -> 2
    isTaskFinishedStatus(task.status) -> 3
    else -> 1
}

private fun isTaskFinishedStatus(status: String): Boolean =
    DownloadManager.isDownloadFinished(status)

private fun isTaskActiveStatus(task: DownloadTask): Boolean =
    !isTaskFinishedStatus(task.status) && !task.status.startsWith("Failed")

private fun taskMatchesFilter(task: DownloadTask, filter: DownloadsFilter): Boolean = when (filter) {
    DownloadsFilter.All -> true
    DownloadsFilter.Active -> isTaskActiveStatus(task)
    DownloadsFilter.Ready -> isTaskFinishedStatus(task.status)
    DownloadsFilter.Failed -> task.status.startsWith("Failed")
}

private val DownloadsReadyGreen = Color(0xFF48E27A)

private data class DownloadsSquircleShape(val cornerRadius: Dp) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val radius = with(density) { cornerRadius.toPx() }
            .coerceAtMost(minOf(size.width, size.height) / 2f)
        val path = Path().apply {
            addSquircleRect(
                width = size.width,
                height = size.height,
                cornerRadius = radius,
                extension = SquircleDefaults.Extension,
                squircleEnabled = true,
            )
        }
        return Outline.Generic(path)
    }
}

@Composable
fun DownloadsTab(
    onWatchOffline: (String, Int, String, String) -> Unit = { _, _, _, _ -> },
    onExit: () -> Unit = {},
) {
    val tasks by DownloadManager.tasks.collectAsState()
    var filter by remember { mutableStateOf(DownloadsFilter.All) }
    val listState = rememberLazyListState()
    val bottomPad = LocalNavDockLayout.current.contentClearance

    val finishedCount = remember(tasks) { tasks.count { isTaskFinishedStatus(it.status) } }
    val activeCount = remember(tasks) { tasks.count { isTaskActiveStatus(it) } }
    val failedCount = remember(tasks) { tasks.count { it.status.startsWith("Failed") } }

    val readyTasks = remember(tasks) {
        tasks.filter { isTaskFinishedStatus(it.status) }
            .sortedByDescending { it.episodeNumber }
    }
    val activeTasks = remember(tasks) {
        tasks.filter { isTaskActiveStatus(it) }
            .sortedWith(compareBy<DownloadTask> { downloadTaskPriority(it) }.thenBy { it.episodeNumber })
    }
    val failedTasks = remember(tasks) {
        tasks.filter { it.status.startsWith("Failed") }
    }

    val filteredTasks = remember(tasks, filter) {
        tasks.filter { taskMatchesFilter(it, filter) }
    }
    val groupedDownloads = remember(filteredTasks) {
        filteredTasks.withIndex()
            .groupBy { it.value.animeId }
            .map { (animeId, indexedTasks) ->
                val groupTasks = indexedTasks
                    .map { it.value }
                    .sortedWith(
                        compareBy<DownloadTask> { downloadTaskPriority(it) }
                            .thenBy { it.episodeNumber },
                    )
                val first = groupTasks.first()
                DownloadAnimeGroup(
                    animeId = animeId,
                    title = first.title,
                    coverImage = groupTasks.firstNotNullOfOrNull { it.coverImage },
                    tasks = groupTasks,
                    priority = groupTasks.minOf { downloadTaskPriority(it) },
                    latestIndex = indexedTasks.maxOf { it.index },
                )
            }
            .sortedWith(
                compareBy<DownloadAnimeGroup> { it.priority }
                    .thenByDescending { it.latestIndex }
                    .thenBy { it.title.lowercase() },
            )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.background),
    ) {
        val windowClass = mizukiWindowClass(maxWidth)
        val mobile = windowClass == MizukiWindowClass.Compact
        val hPad = when (windowClass) {
            MizukiWindowClass.Compact -> 16.dp
            MizukiWindowClass.Medium -> 20.dp
            MizukiWindowClass.Expanded -> 28.dp
        }
        androidx.compose.foundation.lazy.LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomPad),
        ) {

            // Header — same weight as home page titles
            item(key = "dl-header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad)
                        .padding(top = if (mobile) 8.dp else 4.dp, bottom = 4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            "Downloads",
                            color = AppColors.text,
                            fontSize = if (mobile) 26.sp else 30.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp,
                        )
                        if (finishedCount > 0) {
                            Row(
                                modifier = Modifier
                                    .squircleClip(cornerRadius = 999.dp)
                                    .background(DownloadsReadyGreen.copy(alpha = 0.14f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(DownloadsReadyGreen),
                                )
                                Text(
                                    "Offline",
                                    color = DownloadsReadyGreen,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            if (tasks.isEmpty()) {
                item(key = "dl-empty") {
                    DownloadsEmptyState(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 56.dp, bottom = 40.dp),
                    )
                }
            } else {
                // Only show filters when there's something to split
                if (activeCount > 0 || failedCount > 0 || finishedCount > 3) {
                    item(key = "dl-filters") {
                        DownloadsFilterPills(
                            filter = filter,
                            activeCount = activeCount,
                            readyCount = finishedCount,
                            failedCount = failedCount,
                            onFilterChange = { filter = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = hPad)
                                .padding(top = 12.dp, bottom = 16.dp),
                        )
                    }
                } else {
                    item(key = "dl-filters-spacer") { Spacer(Modifier.height(12.dp)) }
                }

                when (filter) {
                    DownloadsFilter.All, DownloadsFilter.Ready -> {
                        val showReady = filter != DownloadsFilter.Active && readyTasks.isNotEmpty()
                        if (showReady) {
                            val featured = readyTasks.first()
                            val moreReady = readyTasks.drop(1)

                            // Featured hero — fills the page like home continue/hero
                            item(key = "dl-featured") {
                                DownloadsFeaturedCard(
                                    task = featured,
                                    compact = mobile,
                                    onWatchOffline = onWatchOffline,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = hPad),
                                )
                            }

                            if (moreReady.isNotEmpty()) {
                                item(key = "dl-more-gap") { Spacer(Modifier.height(22.dp)) }
                                item(key = "dl-more-header") {
                                    DownloadsShelfHeader(
                                        title = "More offline",
                                        subtitle = "${moreReady.size}",
                                        modifier = Modifier.padding(horizontal = hPad),
                                    )
                                }
                                item(key = "dl-more-row") {
                                    DownloadsReadyShelf(
                                        tasks = moreReady,
                                        compact = mobile,
                                        contentPad = hPad,
                                        onWatchOffline = onWatchOffline,
                                    )
                                }
                            }
                            item(key = "dl-ready-gap") { Spacer(Modifier.height(24.dp)) }
                        }

                        if (filter == DownloadsFilter.All && activeTasks.isNotEmpty()) {
                            item(key = "dl-active-header") {
                                DownloadsShelfHeader(
                                    title = "In progress",
                                    subtitle = "$activeCount",
                                    modifier = Modifier.padding(horizontal = hPad),
                                )
                            }
                            item(key = "dl-active-list") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = hPad),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    activeTasks.forEachIndexed { idx, task -> DownloadActiveCard(task = task, index = idx) }
                                }
                            }
                            item(key = "dl-active-gap") { Spacer(Modifier.height(24.dp)) }
                        }

                        if (filter == DownloadsFilter.All && failedTasks.isNotEmpty()) {
                            item(key = "dl-failed-header") {
                                DownloadsShelfHeader(
                                    title = "Needs attention",
                                    subtitle = "$failedCount",
                                    modifier = Modifier.padding(horizontal = hPad),
                                )
                            }
                            item(key = "dl-failed-list") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = hPad),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    failedTasks.forEachIndexed { idx, task -> DownloadFailedCard(task = task, index = idx) }
                                }
                            }
                            item(key = "dl-failed-gap") { Spacer(Modifier.height(24.dp)) }
                        }

                        // Library by series only when useful (multi-series / mixed / many eps)
                        val needsLibrary = filter == DownloadsFilter.All && (
                            groupedDownloads.size > 1 ||
                                (activeCount > 0 && finishedCount > 0) ||
                                readyTasks.size > 4
                            )
                        if (needsLibrary) {
                            item(key = "dl-lib-header") {
                                DownloadsShelfHeader(
                                    title = "By series",
                                    subtitle = "${groupedDownloads.size}",
                                    modifier = Modifier.padding(horizontal = hPad),
                                )
                            }
                            item(key = "dl-lib-list") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = hPad),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    groupedDownloads.forEachIndexed { idx, group ->
                                        DownloadSeriesCard(
                                            group = group,
                                            index = idx,
                                            onWatchOffline = onWatchOffline,
                                        )
                                    }
                                }
                            }
                        }

                        if (filter == DownloadsFilter.Ready && readyTasks.isEmpty()) {
                            item(key = "dl-ready-empty") {
                                Box(
                                    Modifier.fillMaxWidth().padding(top = 48.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("No offline episodes yet", color = AppColors.textDim, fontSize = 14.sp)
                                }
                            }
                        }
                    }

                    DownloadsFilter.Active -> {
                        if (activeTasks.isEmpty()) {
                            item(key = "dl-active-empty") {
                                Box(
                                    Modifier.fillMaxWidth().padding(top = 48.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("Nothing downloading", color = AppColors.textDim, fontSize = 14.sp)
                                }
                            }
                        } else {
                            item(key = "dl-active-only") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = hPad),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    activeTasks.forEachIndexed { idx, task -> DownloadActiveCard(task = task, index = idx) }
                                }
                            }
                        }
                    }

                    DownloadsFilter.Failed -> {
                        if (failedTasks.isEmpty()) {
                            item(key = "dl-failed-empty") {
                                Box(
                                    Modifier.fillMaxWidth().padding(top = 48.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text("No failed downloads", color = AppColors.textDim, fontSize = 14.sp)
                                }
                            }
                        } else {
                            item(key = "dl-failed-only") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = hPad),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    failedTasks.forEachIndexed { idx, task -> DownloadFailedCard(task = task, index = idx) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadsShelfHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            title,
            color = AppColors.text,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.3).sp,
        )
        if (!subtitle.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .squircleClip(cornerRadius = 999.dp)
                    .background(AppColors.surface)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(AppColors.accent),
                    )
                    Text(
                        subtitle,
                        color = AppColors.text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadsFilterPills(
    filter: DownloadsFilter,
    activeCount: Int,
    readyCount: Int,
    failedCount: Int,
    onFilterChange: (DownloadsFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DownloadsPill(
            label = "All",
            selected = filter == DownloadsFilter.All,
            onClick = { onFilterChange(DownloadsFilter.All) },
        )
        DownloadsPill(
            label = if (activeCount > 0) "Active · $activeCount" else "Active",
            selected = filter == DownloadsFilter.Active,
            onClick = { onFilterChange(DownloadsFilter.Active) },
        )
        DownloadsPill(
            label = if (readyCount > 0) "Ready · $readyCount" else "Ready",
            selected = filter == DownloadsFilter.Ready,
            onClick = { onFilterChange(DownloadsFilter.Ready) },
            accent = DownloadsReadyGreen,
        )
        if (failedCount > 0) {
            DownloadsPill(
                label = "Failed · $failedCount",
                selected = filter == DownloadsFilter.Failed,
                onClick = { onFilterChange(DownloadsFilter.Failed) },
                accent = AppColors.error,
            )
        }
    }
}

@Composable
private fun DownloadsPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    accent: Color = AppColors.accent,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()

    val chipBg by animateColorAsState(
        targetValue = when {
            selected -> AppColors.accent
            hovered -> AppColors.surfaceVariant
            else -> AppColors.surface
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "dl_pill_bg",
    )
    val textColor by animateColorAsState(
        targetValue = when {
            selected -> AppColors.onAccent
            hovered -> AppColors.text
            else -> AppColors.textMuted
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "dl_pill_fg",
    )

    Row(
        modifier = Modifier
            .mizukiPressFeedback(
                interactionSource = inter,
                pressedScale = 0.95f,
                hoveredScale = 1.02f,
                reduceMotion = reduceMotion,
            )
            .squircleClip(cornerRadius = 999.dp)
            .background(chipBg)
            .heightIn(min = 44.dp)
            .hoverable(inter)
            .tvFocusableClick(
                shape = DownloadsSquircleShape(999.dp),
                interactionSource = inter,
                onClick = onClick,
            )
            .padding(horizontal = 15.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!selected && accent != AppColors.accent) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
        }
        Text(
            text = label,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            letterSpacing = (-0.1).sp,
        )
    }
}

@Composable
private fun DownloadsEmptyState(modifier: Modifier = Modifier) {
    val reduceMotion = rememberMizukiReduceMotion()
    Box(
        modifier = modifier.padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .mizukiCardEntrance(0, reduceMotion = reduceMotion)
                .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.SheetRadius)
                .squircleClip(cornerRadius = MizukiShape.SheetRadius)
                .padding(horizontal = 28.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(AppColors.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Lucide.Download,
                    contentDescription = null,
                    tint = AppColors.textMuted,
                    modifier = Modifier.size(30.dp),
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "Your offline library is empty",
                color = AppColors.text,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Grab episodes from any anime page.\nThey appear here and play without a connection.",
                color = AppColors.textMuted,
                fontSize = 13.5.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
            )
        }
    }
}

@Composable
private fun DownloadsFeaturedCard(
    task: DownloadTask,
    compact: Boolean,
    onWatchOffline: (String, Int, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val mobile = compact
    val reduceMotion = rememberMizukiReduceMotion()
    var showConfirm by remember(task.id) { mutableStateOf(false) }
    val inter = remember { MutableInteractionSource() }
    val folderInter = remember { MutableInteractionSource() }
    val deleteInter = remember { MutableInteractionSource() }
    val playInter = remember { MutableInteractionSource() }
    val folderHovered by folderInter.collectIsHoveredAsState()
    val deleteHovered by deleteInter.collectIsHoveredAsState()
    val folderBg by animateColorAsState(
        targetValue = if (folderHovered) Color.Black.copy(alpha = 0.75f) else Color.Black.copy(alpha = 0.52f),
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "dl_feat_folder_bg",
    )
    val deleteBg by animateColorAsState(
        targetValue = if (deleteHovered) Color.Black.copy(alpha = 0.75f) else Color.Black.copy(alpha = 0.52f),
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "dl_feat_delete_bg",
    )
    val corner = if (mobile) 20.dp else 22.dp

    fun play() {
        task.localPath?.let {
            onWatchOffline(task.animeId, task.episodeNumber, it, task.title)
        }
    }

    Column(modifier = modifier) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(if (mobile) 16f / 10f else 21f / 9f)
                .mizukiCardEntrance(0, key = task.id, reduceMotion = reduceMotion)
                .mizukiPressFeedback(
                    interactionSource = inter,
                    pressedScale = 0.985f,
                    hoveredScale = 1.01f,
                    reduceMotion = reduceMotion,
                )
                .squircleBackground(color = AppColors.surface, cornerRadius = corner)
                .squircleClip(cornerRadius = corner)
                .hoverable(inter)
                .tvFocusableClick(
                    shape = DownloadsSquircleShape(corner),
                    interactionSource = inter,
                    onClick = ::play,
                ),
        ) {
            if (task.coverImage != null) {
                AsyncImage(
                    model = task.coverImage,
                    contentDescription = task.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(Modifier.fillMaxSize().background(AppColors.surfaceVariant))
            }
            // Cinematic scrims
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.25f),
                            0.45f to Color.Transparent,
                            1f to Color(0xE8050508),
                        ),
                    ),
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0f to Color.Black.copy(alpha = 0.50f),
                            0.55f to Color.Transparent,
                        ),
                    ),
            )

            // Top borderless chips
            Row(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    "OFFLINE",
                    color = DownloadsReadyGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                    modifier = Modifier
                        .squircleClip(cornerRadius = 8.dp)
                        .background(DownloadsReadyGreen.copy(alpha = 0.18f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
                Text(
                    "EP ${task.episodeNumber}",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .squircleClip(cornerRadius = 8.dp)
                        .background(Color.Black.copy(alpha = 0.54f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }

            // Overflow actions
            Row(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    Modifier
                        .size(44.dp)
                        .mizukiPressFeedback(
                            interactionSource = folderInter,
                            pressedScale = 0.90f,
                            hoveredScale = 1.06f,
                            reduceMotion = reduceMotion,
                        )
                        .clip(CircleShape)
                        .background(folderBg)
                        .hoverable(folderInter)
                        .tvFocusableClick(
                            shape = CircleShape,
                            interactionSource = folderInter,
                            onClick = {
                                task.localPath?.let {
                                    com.r3ap3redit.anisurgex.utils.openDirectory(it)
                                }
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Lucide.Folder, "Folder", tint = Color.White, modifier = Modifier.size(16.dp))
                }
                Box(
                    Modifier
                        .size(44.dp)
                        .mizukiPressFeedback(
                            interactionSource = deleteInter,
                            pressedScale = 0.90f,
                            hoveredScale = 1.06f,
                            reduceMotion = reduceMotion,
                        )
                        .clip(CircleShape)
                        .background(deleteBg)
                        .hoverable(deleteInter)
                        .tvFocusableClick(
                            shape = CircleShape,
                            interactionSource = deleteInter,
                            onClick = { showConfirm = true },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Lucide.X, "Delete", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }

            // Bottom floating cinema panel (borderless tonal dark squircle)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
                    .squircleBackground(color = AppColors.surface.copy(alpha = 0.88f), cornerRadius = 18.dp)
                    .squircleClip(cornerRadius = 18.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            task.title,
                            color = Color.White,
                            fontSize = if (mobile) 16.sp else 19.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            buildString {
                                append("Episode ${task.episodeNumber}")
                                if (task.localSizeBytes > 0L) {
                                    append("  ·  ")
                                    append(com.r3ap3redit.anisurgex.utils.formatFileSize(task.localSizeBytes))
                                }
                                append("  ·  Ready offline")
                            },
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Box(
                        Modifier
                            .size(if (mobile) 46.dp else 50.dp)
                            .mizukiPressFeedback(
                                interactionSource = playInter,
                                pressedScale = 0.92f,
                                hoveredScale = 1.06f,
                                reduceMotion = reduceMotion,
                            )
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.White, Color(0xFFE2E8F0)),
                                ),
                            )
                            .hoverable(playInter)
                            .tvFocusableClick(
                                shape = CircleShape,
                                interactionSource = playInter,
                                onClick = ::play,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Lucide.Play,
                            contentDescription = "Play",
                            tint = Color.Black,
                            modifier = Modifier.size(26.dp).offset(x = 1.dp),
                        )
                    }
                }
            }
        }
    }

    if (showConfirm) {
        ConfirmDialog(
            title = "Delete downloaded files?",
            message = "\"${task.title}\" Episode ${task.episodeNumber} will be deleted from device storage.",
            confirmLabel = "Delete",
            onConfirm = {
                DownloadManager.deleteTaskFiles(task.id)
                showConfirm = false
            },
            onDismiss = { showConfirm = false },
        )
    }
}

/** Horizontal shelf of ready episodes — matches Continue Watching card language. */
@Composable
private fun DownloadsReadyShelf(
    tasks: List<DownloadTask>,
    compact: Boolean,
    contentPad: androidx.compose.ui.unit.Dp,
    onWatchOffline: (String, Int, String, String) -> Unit,
) {
    val mobile = compact
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = contentPad),
        horizontalArrangement = Arrangement.spacedBy(if (mobile) 12.dp else 14.dp),
        modifier = Modifier.draggable(
            orientation = Orientation.Horizontal,
            state = rememberDraggableState { delta ->
                scope.launch { listState.scrollBy(-delta) }
            },
        ),
    ) {
        itemsIndexed(tasks, key = { _, it -> it.id }) { index, task ->
            DownloadsReadyCard(
                task = task,
                index = index,
                compact = compact,
                onPlay = {
                    task.localPath?.let {
                        onWatchOffline(task.animeId, task.episodeNumber, it, task.title)
                    }
                },
                onDelete = { DownloadManager.deleteTaskFiles(task.id) },
                onFolder = {
                    task.localPath?.let { com.r3ap3redit.anisurgex.utils.openDirectory(it) }
                },
            )
        }
    }
}

@Composable
private fun DownloadsReadyCard(
    task: DownloadTask,
    index: Int,
    compact: Boolean,
    onPlay: () -> Unit,
    onDelete: () -> Unit,
    onFolder: () -> Unit,
) {
    val mobile = compact
    val reduceMotion = rememberMizukiReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val folderInter = remember { MutableInteractionSource() }
    val deleteInter = remember { MutableInteractionSource() }
    var showConfirm by remember(task.id) { mutableStateOf(false) }
    val cardW = if (mobile) 180.dp else 220.dp
    val corner = 16.dp

    Column(
        Modifier
            .width(cardW)
            .mizukiCardEntrance(
                index = index.coerceAtMost(6),
                key = task.id,
                reduceMotion = reduceMotion || index >= 10,
            )
            .mizukiPressFeedback(
                interactionSource = inter,
                pressedScale = 0.97f,
                hoveredScale = 1.02f,
                reduceMotion = reduceMotion,
            )
            .hoverable(inter)
            .tvFocusableClick(
                shape = DownloadsSquircleShape(16.dp),
                interactionSource = inter,
                onClick = onPlay,
            ),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .squircleBackground(color = AppColors.surface, cornerRadius = corner)
                .squircleClip(cornerRadius = corner),
        ) {
            if (task.coverImage != null) {
                AsyncImage(
                    model = task.coverImage,
                    contentDescription = task.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(Modifier.fillMaxSize().background(AppColors.surfaceVariant))
            }
            // Gradient foot
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(52.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color(0xE8050508)),
                        ),
                    ),
            )
            // Ready badge (borderless)
            Text(
                "OFFLINE",
                color = DownloadsReadyGreen,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .squircleClip(cornerRadius = 6.dp)
                    .background(DownloadsReadyGreen.copy(alpha = 0.18f))
                    .padding(horizontal = 6.dp, vertical = 3.dp),
            )
            Text(
                "EP ${task.episodeNumber}",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .squircleClip(cornerRadius = 6.dp)
                    .background(Color.Black.copy(alpha = 0.58f))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
            )
            if (hovered || mobile) {
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = if (hovered) 1f else 0.92f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Lucide.Play,
                        contentDescription = "Play",
                        tint = Color.Black,
                        modifier = Modifier.size(24.dp).offset(x = 1.dp),
                    )
                }
            }
            if (hovered || mobile) {
                Row(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        Modifier
                            .size(44.dp)
                            .mizukiPressFeedback(
                                interactionSource = folderInter,
                                pressedScale = 0.90f,
                                hoveredScale = 1.08f,
                                reduceMotion = reduceMotion,
                            )
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.68f))
                            .hoverable(folderInter)
                            .tvFocusableClick(
                                shape = CircleShape,
                                interactionSource = folderInter,
                                onClick = onFolder,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Lucide.Folder, "Folder", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                    Box(
                        Modifier
                            .size(44.dp)
                            .mizukiPressFeedback(
                                interactionSource = deleteInter,
                                pressedScale = 0.90f,
                                hoveredScale = 1.08f,
                                reduceMotion = reduceMotion,
                            )
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.68f))
                            .hoverable(deleteInter)
                            .tvFocusableClick(
                                shape = CircleShape,
                                interactionSource = deleteInter,
                                onClick = { showConfirm = true },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Lucide.X, "Delete", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(if (mobile) 7.dp else 8.dp))
        Text(
            task.title,
            color = AppColors.text.copy(alpha = 0.92f),
            fontSize = if (mobile) 12.5.sp else 13.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 16.sp,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            buildString {
                append("Episode ${task.episodeNumber}")
                if (task.localSizeBytes > 0L) {
                    append(" · ")
                    append(com.r3ap3redit.anisurgex.utils.formatFileSize(task.localSizeBytes))
                }
            },
            color = AppColors.textDim,
            fontSize = 11.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }

    if (showConfirm) {
        ConfirmDialog(
            title = "Delete downloaded files?",
            message = "\"${task.title}\" Episode ${task.episodeNumber} will be deleted from device storage.",
            confirmLabel = "Delete",
            onConfirm = {
                onDelete()
                showConfirm = false
            },
            onDismiss = { showConfirm = false },
        )
    }
}

@Composable
private fun DownloadActiveCard(task: DownloadTask, index: Int = 0) {
    val manager = DownloadManager
    val reduceMotion = rememberMizukiReduceMotion()
    var showConfirm by remember(task.id) { mutableStateOf(false) }
    val progress by animateFloatAsState(
        task.progress.coerceIn(0f, 1f),
        MizukiOpenUiMotion.floatSpec(220, reduceMotion),
        label = "active-p",
    )
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val cardBg by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "dl_active_bg",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .mizukiCardEntrance(index.coerceAtMost(6), key = task.id, reduceMotion = reduceMotion)
            .squircleBackground(color = cardBg, cornerRadius = 18.dp)
            .squircleClip(cornerRadius = 18.dp)
            .hoverable(inter)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(width = 68.dp, height = 92.dp)
                .squircleClip(cornerRadius = 12.dp)
                .background(AppColors.surfaceVariant),
        ) {
            task.coverImage?.let {
                AsyncImage(
                    model = it,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                task.title,
                color = AppColors.text,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                "Episode ${task.episodeNumber}",
                color = AppColors.textMuted,
                fontSize = 12.sp,
            )
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape),
                color = if (task.isPaused) AppColors.textMuted else AppColors.accent,
                trackColor = AppColors.text.copy(alpha = 0.08f),
            )
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    when {
                        task.isPaused -> "Paused"
                        task.downloadSpeed.isNotEmpty() -> buildString {
                            append(task.downloadSpeed)
                            if (task.eta.isNotEmpty()) append(" · ${task.eta}")
                        }
                        else -> task.status
                    },
                    color = AppColors.textDim,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "${(progress * 100).toInt()}%",
                    color = AppColors.text.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            DownloadIconBtn(
                icon = if (task.isPaused) Lucide.Play else Lucide.Pause,
                label = if (task.isPaused) "Resume" else "Pause",
                onClick = {
                    if (task.isPaused) manager.resumeDownload(task.id)
                    else manager.pauseDownload(task.id)
                },
            )
            DownloadIconBtn(
                icon = Lucide.X,
                label = "Remove",
                tint = AppColors.textDim,
                onClick = { showConfirm = true },
            )
        }
    }

    if (showConfirm) {
        ConfirmDialog(
            title = "Remove download?",
            message = "\"${task.title}\" Episode ${task.episodeNumber} will be removed from the queue.",
            confirmLabel = "Remove",
            onConfirm = {
                manager.removeTask(task.id)
                showConfirm = false
            },
            onDismiss = { showConfirm = false },
        )
    }
}

@Composable
private fun DownloadFailedCard(task: DownloadTask, index: Int = 0) {
    val manager = DownloadManager
    val reduceMotion = rememberMizukiReduceMotion()
    var showConfirm by remember(task.id) { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .mizukiCardEntrance(index.coerceAtMost(6), key = task.id, reduceMotion = reduceMotion)
            .squircleBackground(color = AppColors.error.copy(alpha = 0.10f), cornerRadius = 18.dp)
            .squircleClip(cornerRadius = 18.dp)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(width = 56.dp, height = 74.dp)
                .squircleClip(cornerRadius = 10.dp)
                .background(AppColors.surfaceVariant),
        ) {
            task.coverImage?.let {
                AsyncImage(
                    model = it,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                task.title,
                color = AppColors.text,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "Episode ${task.episodeNumber}",
                color = AppColors.textMuted,
                fontSize = 12.sp,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                task.status.removePrefix("Failed").trim().trimStart(':', '-', ' ')
                    .ifBlank { "Download failed" },
                color = AppColors.error,
                fontSize = 11.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        DownloadIconBtn(
            icon = Lucide.X,
            label = "Remove",
            tint = AppColors.error,
            onClick = { showConfirm = true },
        )
    }

    if (showConfirm) {
        ConfirmDialog(
            title = "Remove download?",
            message = "\"${task.title}\" Episode ${task.episodeNumber} will be removed.",
            confirmLabel = "Remove",
            onConfirm = {
                manager.removeTask(task.id)
                showConfirm = false
            },
            onDismiss = { showConfirm = false },
        )
    }
}

@Composable
private fun DownloadSeriesCard(
    group: DownloadAnimeGroup,
    index: Int = 0,
    onWatchOffline: (String, Int, String, String) -> Unit,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val ready = group.tasks.count { isTaskFinishedStatus(it.status) }
    val active = group.tasks.count { isTaskActiveStatus(it) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .mizukiCardEntrance(index.coerceAtMost(6), key = group.animeId, reduceMotion = reduceMotion)
            .squircleBackground(color = AppColors.surface, cornerRadius = 20.dp)
            .squircleClip(cornerRadius = 20.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(56.dp)
                    .squircleClip(cornerRadius = 12.dp)
                    .background(AppColors.surfaceVariant),
            ) {
                group.coverImage?.let {
                    AsyncImage(
                        model = it,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    group.title,
                    color = AppColors.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    buildString {
                        append("${group.tasks.size} episode")
                        if (group.tasks.size != 1) append("s")
                        if (ready > 0) append(" · $ready ready")
                        if (active > 0) append(" · $active active")
                    },
                    color = AppColors.textDim,
                    fontSize = 12.sp,
                )
            }
        }

        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            AppColors.text.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        group.tasks.forEachIndexed { idx, task ->
            DownloadSeriesEpisodeRow(
                task = task,
                onWatchOffline = onWatchOffline,
            )
            if (idx < group.tasks.lastIndex) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 76.dp)
                        .height(1.dp)
                        .background(AppColors.text.copy(alpha = 0.04f)),
                )
            }
        }
    }
}

@Composable
private fun DownloadSeriesEpisodeRow(
    task: DownloadTask,
    onWatchOffline: (String, Int, String, String) -> Unit,
) {
    val manager = DownloadManager
    val reduceMotion = rememberMizukiReduceMotion()
    var showConfirm by remember(task.id) { mutableStateOf(false) }
    val finished = isTaskFinishedStatus(task.status)
    val failed = task.status.startsWith("Failed")
    val active = isTaskActiveStatus(task)
    val clickableRow = finished && !task.localPath.isNullOrBlank()
    val rowInter = remember { MutableInteractionSource() }
    val rowHovered by rowInter.collectIsHoveredAsState()
    val rowBg by animateColorAsState(
        targetValue = if (clickableRow && rowHovered) AppColors.surfaceVariant.copy(alpha = 0.65f) else Color.Transparent,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "series_ep_row_bg",
    )
    val progress by animateFloatAsState(
        task.progress.coerceIn(0f, 1f),
        MizukiOpenUiMotion.floatSpec(200, reduceMotion),
        label = "series-ep-p",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .hoverable(rowInter, enabled = clickableRow)
            .tvFocusableClick(
                enabled = clickableRow,
                shape = DownloadsSquircleShape(12.dp),
                interactionSource = rowInter,
                onClick = {
                    task.localPath?.let {
                        onWatchOffline(task.animeId, task.episodeNumber, it, task.title)
                    }
                },
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(width = 48.dp, height = 64.dp)
                .squircleClip(cornerRadius = 10.dp)
                .background(AppColors.surfaceVariant),
        ) {
            task.coverImage?.let {
                AsyncImage(
                    model = it,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(vertical = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "EP ${task.episodeNumber}",
                    color = AppColors.text,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                "Episode ${task.episodeNumber}",
                color = AppColors.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                when {
                    finished && task.localSizeBytes > 0L ->
                        "Ready · ${com.r3ap3redit.anisurgex.utils.formatFileSize(task.localSizeBytes)}"
                    finished -> "Ready offline"
                    failed -> "Failed"
                    task.isPaused -> "Paused"
                    active && task.downloadSpeed.isNotEmpty() -> task.downloadSpeed
                    else -> task.status
                },
                color = when {
                    finished -> DownloadsReadyGreen
                    failed -> AppColors.error
                    else -> AppColors.textDim
                },
                fontSize = 12.sp,
            )
            if (active) {
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                    color = AppColors.accent,
                    trackColor = AppColors.text.copy(alpha = 0.08f),
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            when {
                finished -> {
                    DownloadIconBtn(
                        icon = Lucide.Play,
                        label = "Play",
                        tint = DownloadsReadyGreen,
                        filled = true,
                        onClick = {
                            task.localPath?.let {
                                onWatchOffline(task.animeId, task.episodeNumber, it, task.title)
                            }
                        },
                    )
                    DownloadIconBtn(
                        icon = Lucide.Folder,
                        label = "Folder",
                        onClick = {
                            task.localPath?.let {
                                com.r3ap3redit.anisurgex.utils.openDirectory(it)
                            }
                        },
                    )
                }
                active -> {
                    DownloadIconBtn(
                        icon = if (task.isPaused) Lucide.Play else Lucide.Pause,
                        label = if (task.isPaused) "Resume" else "Pause",
                        onClick = {
                            if (task.isPaused) manager.resumeDownload(task.id)
                            else manager.pauseDownload(task.id)
                        },
                    )
                }
            }
            DownloadIconBtn(
                icon = Lucide.X,
                label = if (finished) "Delete" else "Remove",
                tint = AppColors.textDim,
                onClick = { showConfirm = true },
            )
        }
    }

    if (showConfirm) {
        ConfirmDialog(
            title = if (finished) "Delete downloaded files?" else "Remove download?",
            message = if (finished) {
                "\"${task.title}\" Episode ${task.episodeNumber} will be deleted from device storage."
            } else {
                "\"${task.title}\" Episode ${task.episodeNumber} will be removed from the queue."
            },
            confirmLabel = if (finished) "Delete" else "Remove",
            onConfirm = {
                if (finished) manager.deleteTaskFiles(task.id) else manager.removeTask(task.id)
                showConfirm = false
            },
            onDismiss = { showConfirm = false },
        )
    }
}

@Composable
private fun DownloadIconBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    tint: Color = AppColors.textMuted,
    filled: Boolean = false,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bgColor by animateColorAsState(
        targetValue = when {
            filled -> tint.copy(alpha = if (hovered) 0.28f else 0.16f)
            hovered -> AppColors.surfaceVariant
            else -> AppColors.text.copy(alpha = 0.06f)
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "dl_icon_btn_bg",
    )
    Box(
        modifier = Modifier
            .size(44.dp)
            .mizukiPressFeedback(
                interactionSource = inter,
                pressedScale = 0.90f,
                hoveredScale = 1.06f,
                reduceMotion = reduceMotion,
            )
            .clip(CircleShape)
            .background(bgColor)
            .hoverable(inter)
            .tvFocusableClick(
                shape = CircleShape,
                interactionSource = inter,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(if (filled) 20.dp else 17.dp),
        )
    }
}
