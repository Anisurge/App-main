package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Trash2
import com.r3ap3redit.anisurgex.data.models.AnimeFolderInfo
import com.r3ap3redit.anisurgex.data.models.StorageInfo
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiShape
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
internal fun StorageTab(
    uiState: SettingsUiState,
    onRefresh: () -> Unit,
    onClearFontCache: () -> Unit,
    onDeleteAnime: (String, String) -> Unit,
    formatBytes: (Long) -> String,
    formatBytesCompact: (Long) -> String,
) {
    val reduceMotion = rememberSettingsReduceMotion()

    LaunchedEffect(Unit) {
        onRefresh()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (uiState.isLoadingStorage) {
            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppColors.accent)
            }
        } else {
            val storageInfo = uiState.storageInfo
            val downloadInfo = uiState.downloadStorageInfo

            if (storageInfo != null) {
                SettingsAdaptiveColumns(
                    left = {
                SettingCard(
                    title = "Disk usage",
                    description = "Downloads, cache, and free space on this device",
                    modifier = Modifier.fillMaxWidth().settingsCardEntrance(0),
                ) {
                    Box(Modifier.padding(vertical = 8.dp)) {
                        StorageOverviewCard(storageInfo, formatBytes, formatBytesCompact, embedded = true)
                    }
                }
                    },
                    right = {
                SettingCard(
                    title = "Downloads",
                    description = if (downloadInfo != null && downloadInfo.animeFolders.isNotEmpty()) {
                        "${downloadInfo.animeFolders.size} series on disk"
                    } else {
                        "Offline episode files"
                    },
                    modifier = Modifier.fillMaxWidth().settingsCardEntrance(1),
                ) {
                    if (downloadInfo != null && downloadInfo.animeFolders.isNotEmpty()) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            downloadInfo.animeFolders.forEach { anime ->
                                AnimeStorageCard(
                                    anime = anime,
                                    formatBytes = formatBytes,
                                    onDelete = { onDeleteAnime(anime.animeId, anime.title) },
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("No downloads yet", color = AppColors.textMuted, fontSize = 13.sp)
                        }
                    }
                }

                SettingCard(
                    title = "Cache",
                    description = "Does not remove downloads",
                    modifier = Modifier.fillMaxWidth().settingsCardEntrance(2),
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val clearInteraction = remember { MutableInteractionSource() }
                        val clearHovered by clearInteraction.collectIsHoveredAsState()
                        val clearBg by animateColorAsState(
                            targetValue = Color(0xFFE50914).copy(alpha = if (clearHovered) 0.22f else 0.14f),
                            animationSpec = SettingsMotion.colorSpec(reduceMotion),
                            label = "storageClearBg",
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .settingsPressFeedback(clearInteraction, pressedScale = 0.96f, hoveredScale = 1.015f)
                                .squircleBackground(color = clearBg, cornerRadius = 12.dp)
                                .squircleClip(cornerRadius = 12.dp)
                                .hoverable(clearInteraction)
                                .clickable(
                                    interactionSource = clearInteraction,
                                    indication = null,
                                    onClick = onClearFontCache,
                                )
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "Clear fonts (${formatBytesCompact(storageInfo.fontCache.size)})",
                                color = Color(0xFFE50914),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        val refreshInteraction = remember { MutableInteractionSource() }
                        val refreshHovered by refreshInteraction.collectIsHoveredAsState()
                        val refreshBg by animateColorAsState(
                            targetValue = if (refreshHovered) AppColors.accent.copy(alpha = 0.18f) else AppColors.surfaceVariant,
                            animationSpec = SettingsMotion.colorSpec(reduceMotion),
                            label = "storageRefreshBg",
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .settingsPressFeedback(refreshInteraction, pressedScale = 0.96f, hoveredScale = 1.015f)
                                .squircleBackground(color = refreshBg, cornerRadius = 12.dp)
                                .squircleClip(cornerRadius = 12.dp)
                                .hoverable(refreshInteraction)
                                .clickable(
                                    interactionSource = refreshInteraction,
                                    indication = null,
                                    onClick = onRefresh,
                                )
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "Refresh",
                                color = AppColors.text,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StorageOverviewCard(
    storageInfo: StorageInfo,
    formatBytes: (Long) -> String,
    formatBytesCompact: (Long) -> String,
    embedded: Boolean = false,
) {
    val totalSpace = storageInfo.totalUsed + storageInfo.freeSpace
    val usedPercent = if (totalSpace > 0) (storageInfo.totalUsed * 100 / totalSpace).toInt() else 0

    Column(
        modifier = if (embedded) {
            Modifier.fillMaxWidth()
        } else {
            Modifier
                .fillMaxWidth()
                .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
                .squircleClip(cornerRadius = MizukiShape.CardRadius)
                .padding(16.dp)
        },
    ) {
        if (!embedded) {
            Text(
                "Storage usage",
                color = AppColors.text,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .squircleClip(cornerRadius = 4.dp)
                .background(AppColors.surfaceVariant),
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                val downloadsPercent = if (storageInfo.totalUsed > 0) {
                    (storageInfo.downloads.size.toFloat() / storageInfo.totalUsed)
                } else 0f
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(downloadsPercent.coerceAtLeast(0.01f))
                        .background(Color(0xFF3B82F6)),
                )
                val fontPercent = if (storageInfo.totalUsed > 0) {
                    (storageInfo.fontCache.size.toFloat() / storageInfo.totalUsed)
                } else 0f
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(fontPercent.coerceAtLeast(0.01f))
                        .background(Color(0xFF8B5CF6)),
                )
                val settingsPercent = if (storageInfo.totalUsed > 0) {
                    (storageInfo.settings.size.toFloat() / storageInfo.totalUsed)
                } else 0f
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(settingsPercent.coerceAtLeast(0.01f))
                        .background(Color(0xFF10B981)),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            "${formatBytes(storageInfo.totalUsed)} used of ${formatBytes(totalSpace)} ($usedPercent%)",
            color = AppColors.textMuted,
            fontSize = 13.sp,
        )

        Spacer(modifier = Modifier.height(12.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StorageLegendItem(
                color = Color(0xFF3B82F6),
                label = "Downloads",
                value = formatBytesCompact(storageInfo.downloads.size),
            )
            StorageLegendItem(
                color = Color(0xFF8B5CF6),
                label = "Font cache",
                value = formatBytesCompact(storageInfo.fontCache.size),
            )
            StorageLegendItem(
                color = Color(0xFF10B981),
                label = "Settings",
                value = formatBytesCompact(storageInfo.settings.size),
            )
        }
    }
}

@Composable
private fun StorageLegendItem(color: Color, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(label, color = AppColors.textMuted, fontSize = 12.sp)
            Text(value, color = AppColors.text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun AnimeStorageCard(
    anime: AnimeFolderInfo,
    formatBytes: (Long) -> String,
    onDelete: () -> Unit,
) {
    val deleteInteraction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    anime.title,
                    color = AppColors.text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${anime.episodeCount} episodes • ${formatBytes(anime.size)}",
                    color = AppColors.textMuted,
                    fontSize = 13.sp,
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .settingsPressFeedback(deleteInteraction, pressedScale = 0.92f, hoveredScale = 1.06f)
                    .clip(CircleShape)
                    .background(Color(0xFFE50914).copy(alpha = 0.14f))
                    .hoverable(deleteInteraction)
                    .clickable(
                        interactionSource = deleteInteraction,
                        indication = null,
                        onClick = onDelete,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Lucide.Trash2,
                    contentDescription = "Delete",
                    tint = Color(0xFFE50914),
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}
