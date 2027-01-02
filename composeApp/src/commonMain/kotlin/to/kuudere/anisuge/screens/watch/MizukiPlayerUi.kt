package com.r3ap3redit.anisurgex.screens.watch

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import com.composables.icons.lucide.Ban
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Pause
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.X
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import com.r3ap3redit.anisurgex.utils.DownloadTask
import com.r3ap3redit.anisurgex.utils.formatBytesOneDecimal
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import top.yukonga.miuix.kmp.squircle.SquircleDefaults
import top.yukonga.miuix.kmp.squircle.addSquircleRect
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

import com.r3ap3redit.anisurgex.theme.AppColors

internal val LocalMizukiHazeState = staticCompositionLocalOf<HazeState?> { null }

internal object MizukiPlayerTokens {
    val OledBlack: Color get() = AppColors.background
    val Amber: Color get() = AppColors.accent
    val AmberSoft: Color get() = AppColors.accent
    val TextPrimary: Color get() = AppColors.text
    val TextSecondary: Color get() = AppColors.textMuted
    val TextTertiary: Color get() = AppColors.textDim
    val Glass: Color get() = AppColors.surfaceVariant.copy(alpha = 0.75f)
    val GlassLight: Color get() = if (AppColors.isDark) Color.White.copy(alpha = 0.07f) else Color.Black.copy(alpha = 0.05f)
    val Border: Color get() = AppColors.border
    val BorderBright: Color get() = if (AppColors.isDark) Color.White.copy(alpha = 0.22f) else AppColors.border.copy(alpha = 0.6f)
    val TouchTarget = 44.dp
    val PanelRadius = MizukiShape.CardRadius
    val CardRadius = 16.dp
    val ControlRadius = MizukiShape.ControlRadius
    val PanelShape: Shape = MizukiSquircleShape(PanelRadius)
    val CardShape: Shape = MizukiSquircleShape(CardRadius)
}

@Composable
internal fun Modifier.mizukiGlass(
    selected: Boolean = false,
): Modifier {
    val hazeState = LocalMizukiHazeState.current
    val clipped = squircleClip(cornerRadius = MizukiPlayerTokens.PanelRadius)
    val opticalGlass = if (hazeState != null) {
        clipped.hazeEffect(
            state = hazeState,
            style = HazeStyle(
                tints = listOf(
                    HazeTint(AppColors.surface.copy(alpha = if (selected) 0.60f else 0.52f)),
                    HazeTint(AppColors.text.copy(alpha = if (selected) 0.10f else 0.04f)),
                ),
                blurRadius = if (selected) 36.dp else 30.dp,
                noiseFactor = 0.02f,
            ),
        )
    } else {
        clipped
    }
    return opticalGlass.background(
        if (selected) AppColors.accent.copy(alpha = 0.22f)
        else AppColors.surface.copy(alpha = 0.86f),
    )
}

internal data class MizukiDockAction(
    val label: String,
    val value: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

@Composable
internal fun MizukiQuickDock(
    actions: List<MizukiDockAction>,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    Row(
        modifier = modifier.fillMaxWidth()
            .squircleBackground(color = AppColors.surface.copy(alpha = 0.90f), cornerRadius = MizukiPlayerTokens.PanelRadius)
            .squircleClip(cornerRadius = MizukiPlayerTokens.PanelRadius)
            .heightIn(min = 78.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        actions.forEachIndexed { index, action ->
            val interaction = remember { MutableInteractionSource() }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 72.dp)
                    .mizukiPressFeedback(interaction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                    .hoverable(interaction)
                    .tvFocusableClick(
                        shape = MizukiSquircleShape(MizukiPlayerTokens.ControlRadius),
                        interactionSource = interaction,
                        onClick = action.onClick,
                    )
                    .padding(horizontal = 4.dp, vertical = 9.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    action.icon,
                    contentDescription = "${action.label}, ${action.value}",
                    tint = MizukiPlayerTokens.TextPrimary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    action.label,
                    color = MizukiPlayerTokens.TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                Text(
                    action.value,
                    color = MizukiPlayerTokens.TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (index != actions.lastIndex) {
                Box(Modifier.width(1.dp).height(44.dp).background(AppColors.text.copy(alpha = 0.10f)))
            }
        }
    }
}

@Composable
internal fun MizukiActionRow(
    actions: List<Pair<MizukiDockAction, Boolean>>,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
        actions.forEach { (action, active) ->
            val interaction = remember { MutableInteractionSource() }
            val bg by animateColorAsState(
                targetValue = if (active) AppColors.accent.copy(alpha = 0.22f) else AppColors.surface.copy(alpha = 0.88f),
                animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                label = "mizukiActionBg",
            )
            val fg by animateColorAsState(
                targetValue = if (active) MizukiPlayerTokens.Amber else MizukiPlayerTokens.TextPrimary,
                animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                label = "mizukiActionFg",
            )
            Column(
                modifier = Modifier
                    .widthIn(min = MizukiPlayerTokens.TouchTarget)
                    .mizukiPressFeedback(interaction, pressedScale = 0.94f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                    .hoverable(interaction)
                    .tvFocusableClick(
                        shape = MizukiSquircleShape(14.dp),
                        interactionSource = interaction,
                        onClick = action.onClick,
                    )
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .size(44.dp)
                        .squircleBackground(color = bg, cornerRadius = 14.dp)
                        .squircleClip(cornerRadius = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        action.icon,
                        contentDescription = action.label,
                        tint = fg,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    action.label,
                    color = if (active) MizukiPlayerTokens.AmberSoft else MizukiPlayerTokens.TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
internal fun MizukiSegmentedSelector(
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    Row(
        modifier = modifier.fillMaxWidth()
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            val interaction = remember { MutableInteractionSource() }
            val bg by animateColorAsState(
                targetValue = if (isSelected) AppColors.text.copy(alpha = 0.17f) else Color.Transparent,
                animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                label = "mizukiSegmentBg",
            )
            val fg by animateColorAsState(
                targetValue = if (isSelected) MizukiPlayerTokens.TextPrimary else MizukiPlayerTokens.TextSecondary,
                animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                label = "mizukiSegmentFg",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = MizukiPlayerTokens.TouchTarget)
                    .mizukiPressFeedback(interaction, pressedScale = 0.96f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                    .squircleBackground(color = bg, cornerRadius = MizukiPlayerTokens.ControlRadius)
                    .squircleClip(cornerRadius = MizukiPlayerTokens.ControlRadius)
                    .hoverable(interaction)
                    .tvFocusableClick(
                        shape = MizukiSquircleShape(MizukiPlayerTokens.ControlRadius),
                        interactionSource = interaction,
                        onClick = { onSelected(option) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (isSelected) {
                        Icon(Lucide.Check, null, tint = MizukiPlayerTokens.Amber, modifier = Modifier.size(15.dp))
                    }
                    Text(
                        option,
                        color = fg,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 13.sp,
                        maxLines = 2,
                        lineHeight = 17.sp,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
internal fun MizukiSheetHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    onClose: () -> Unit,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val closeInteraction = remember { MutableInteractionSource() }
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        icon?.let {
            Box(
                Modifier
                    .size(44.dp)
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
                    .squircleClip(cornerRadius = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(it, null, tint = MizukiPlayerTokens.TextPrimary, modifier = Modifier.size(21.dp))
            }
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = MizukiPlayerTokens.TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            subtitle?.let {
                Text(
                    it,
                    color = MizukiPlayerTokens.TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .mizukiPressFeedback(closeInteraction, pressedScale = 0.94f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
                .squircleClip(cornerRadius = 14.dp)
                .hoverable(closeInteraction)
                .tvFocusableClick(
                    shape = MizukiSquircleShape(14.dp),
                    interactionSource = closeInteraction,
                    onClick = onClose,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Lucide.X, "Close", tint = MizukiPlayerTokens.TextPrimary)
        }
    }
}

@Composable
internal fun MizukiDownloadActivityPanel(
    task: DownloadTask,
    modifier: Modifier = Modifier,
    onPauseResume: () -> Unit,
    onCancel: () -> Unit,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val progress = task.progress.coerceIn(0f, 1f)
    val downloadedBytes = task.downloadedBytes.takeIf { it > 0L } ?: task.localSizeBytes.takeIf { it > 0L }
    val totalBytes = task.totalBytes.takeIf { it > 0L }
    val byteProgress = when {
        downloadedBytes != null && totalBytes != null ->
            "${formatBytesOneDecimal(downloadedBytes)} of ${formatBytesOneDecimal(totalBytes)}"
        downloadedBytes != null -> formatBytesOneDecimal(downloadedBytes)
        else -> null
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surface, cornerRadius = MizukiPlayerTokens.PanelRadius)
            .squircleClip(cornerRadius = MizukiPlayerTokens.PanelRadius)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!task.coverImage.isNullOrBlank()) {
                AsyncImage(
                    task.coverImage,
                    contentDescription = null,
                    modifier = Modifier
                        .size(72.dp, 44.dp)
                        .squircleClip(cornerRadius = 10.dp),
                    contentScale = ContentScale.Crop,
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    when {
                        task.status.startsWith("Failed") -> "Download failed"
                        task.status == "Finished" -> "Episode ${task.episodeNumber} downloaded"
                        task.isPaused -> "Download paused"
                        else -> "Downloading Episode ${task.episodeNumber}"
                    },
                    color = MizukiPlayerTokens.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (byteProgress != null || task.eta.isNotBlank()) {
                    Text(
                        listOfNotNull(byteProgress, task.eta.takeIf { it.isNotBlank() }).joinToString(" · "),
                        color = MizukiPlayerTokens.TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    listOfNotNull(
                        task.audioLang?.uppercase(),
                        task.selectedSubtitleLabels.firstOrNull()?.let { "$it subtitles" },
                        task.downloadSpeed.takeIf { it.isNotBlank() },
                    ).joinToString(" · ").ifBlank { task.status },
                    color = MizukiPlayerTokens.TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(Modifier.size(54.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    color = MizukiPlayerTokens.Amber,
                    trackColor = AppColors.text.copy(alpha = 0.13f),
                    strokeWidth = 4.dp,
                )
                Text("${(progress * 100).toInt()}%", color = AppColors.text, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val pauseInteraction = remember { MutableInteractionSource() }
            val cancelInteraction = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .mizukiPressFeedback(pauseInteraction, pressedScale = 0.97f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = MizukiPlayerTokens.ControlRadius)
                    .squircleClip(cornerRadius = MizukiPlayerTokens.ControlRadius)
                    .hoverable(pauseInteraction)
                    .tvFocusableClick(
                        shape = MizukiSquircleShape(MizukiPlayerTokens.ControlRadius),
                        interactionSource = pauseInteraction,
                        onClick = onPauseResume,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(if (task.isPaused) Lucide.Play else Lucide.Pause, null, Modifier.size(18.dp), tint = MizukiPlayerTokens.TextPrimary)
                Spacer(Modifier.width(6.dp))
                Text(if (task.isPaused) "Resume" else "Pause", color = MizukiPlayerTokens.TextPrimary)
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .mizukiPressFeedback(cancelInteraction, pressedScale = 0.97f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = MizukiPlayerTokens.ControlRadius)
                    .squircleClip(cornerRadius = MizukiPlayerTokens.ControlRadius)
                    .hoverable(cancelInteraction)
                    .tvFocusableClick(
                        shape = MizukiSquircleShape(MizukiPlayerTokens.ControlRadius),
                        interactionSource = cancelInteraction,
                        onClick = onCancel,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(Lucide.Ban, null, Modifier.size(18.dp), tint = MizukiPlayerTokens.TextPrimary)
                Spacer(Modifier.width(6.dp))
                Text("Cancel", color = MizukiPlayerTokens.TextPrimary)
            }
        }
    }
}

@Composable
internal fun MizukiRangeGrid(
    totalEpisodes: Int,
    selectedStart: Int,
    columns: Int,
    onSelected: (Int) -> Unit,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val starts = if (totalEpisodes > 0) (1..totalEpisodes step 100).toList() else listOf(1)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        starts.chunked(columns.coerceAtLeast(2)).forEach { rowStarts ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowStarts.forEach { start ->
                    val end = (start + 99).coerceAtMost(totalEpisodes)
                    val selected = start == selectedStart
                    val interaction = remember { MutableInteractionSource() }
                    val bg by animateColorAsState(
                        targetValue = if (selected) AppColors.text else AppColors.text.copy(alpha = 0.055f),
                        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                        label = "mizukiRangeBg",
                    )
                    val fg by animateColorAsState(
                        targetValue = if (selected) Color.Black else MizukiPlayerTokens.TextPrimary,
                        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                        label = "mizukiRangeFg",
                    )
                    Box(
                        Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .mizukiPressFeedback(interaction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                            .squircleBackground(color = bg, cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp)
                            .hoverable(interaction)
                            .tvFocusableClick(
                                shape = MizukiSquircleShape(14.dp),
                                interactionSource = interaction,
                                onClick = { onSelected(start) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            if (selected) Icon(Lucide.Check, "Selected", tint = Color.Black, modifier = Modifier.size(16.dp))
                            Text(
                                "$start–$end",
                                color = fg,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
                repeat(columns.coerceAtLeast(2) - rowStarts.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Material3 `shape` stand-in that draws the same Miuix squircle path as [squircleClip]. */
internal data class MizukiSquircleShape(val cornerRadius: Dp) : Shape {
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
