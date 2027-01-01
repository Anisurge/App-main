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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.theme.AppColors
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
internal fun SyncTab(
    uiState: SettingsUiState,
    onConnectMal: () -> Unit,
    onDisconnectMal: () -> Unit,
    onConnectAnilist: () -> Unit,
    onDisconnectAnilist: () -> Unit,
    onImportFromMAL: () -> Unit,
    onImportFromAniList: () -> Unit,
    onSyncToMAL: () -> Unit,
    onSyncToAniList: () -> Unit,
    onAutoSyncChange: (Boolean) -> Unit,
    showPageHeader: Boolean = false,
) {
    SettingsAdaptiveColumns(
        left = {
        SettingCard(
            title = "Trackers",
            description = "Connect MAL or AniList to keep your lists in sync",
            modifier = Modifier.fillMaxWidth().settingsCardEntrance(0),
        ) {
            TrackingSection(
                uiState = uiState,
                onConnectMal = onConnectMal,
                onDisconnectMal = onDisconnectMal,
                onConnectAnilist = onConnectAnilist,
                onDisconnectAnilist = onDisconnectAnilist,
            )
        }

        val autoSyncAvailable = uiState.malConnected || uiState.anilistConnected
        SettingCard(
            title = "Automatic tracking sync",
            description = if (autoSyncAvailable) {
                "Mirror list changes and completed episodes to connected trackers"
            } else {
                "Connect MAL or AniList to enable automatic tracker sync"
            },
            modifier = Modifier.fillMaxWidth().settingsCardEntrance(1),
        ) {
            Column(modifier = Modifier.fillMaxWidth().alpha(if (autoSyncAvailable) 1f else 0.45f)) {
                if (uiState.trackerAutoSyncBusy) {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = AppColors.accent)
                        Text("Syncing…", color = AppColors.text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                } else {
                    SettingsToggleRow(
                        title = if (uiState.trackerAutoSync) "Auto sync on" else "Auto sync off",
                        checked = uiState.trackerAutoSync,
                        onCheckedChange = onAutoSyncChange,
                        enabled = autoSyncAvailable && !uiState.isOffline,
                        caption = buildString {
                            append(if (uiState.malConnected) "MAL connected" else "MAL not connected")
                            append("  ·  ")
                            append(if (uiState.anilistConnected) "AniList connected" else "AniList not connected")
                        },
                    )
                }
                if (uiState.trackerPendingCount > 0) {
                    Text(
                        "${uiState.trackerPendingCount} pending change${if (uiState.trackerPendingCount == 1) "" else "s"} will retry automatically.",
                        color = Color(0xFFFFC857),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }
                uiState.trackerLastSuccessAt?.let { timestamp ->
                    Text(
                        "Last successful sync: ${kotlin.time.Instant.fromEpochMilliseconds(timestamp)}",
                        color = AppColors.textMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                if (uiState.trackerAutoSyncBusy) {
                    val total = uiState.watchHistoryTotal
                    val progress = if (total > 0) {
                        (uiState.watchHistoryCurrent.toFloat() / total).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp).clip(CircleShape),
                        color = AppColors.accent,
                        trackColor = AppColors.surfaceVariant,
                    )
                    Text(
                        uiState.watchHistoryDetail ?: "Merging connected libraries...",
                        color = AppColors.textMuted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                uiState.trackerMalError?.let {
                    Text(it, color = Color(0xFFFF8A80), fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                }
                uiState.trackerAnilistError?.let {
                    Text(it, color = Color(0xFFFF8A80), fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }

        },
        right = {
        val trackingBusy =
            uiState.isSyncingMal ||
                uiState.isSyncingAnilist ||
                uiState.isImportingMal ||
                uiState.isImportingAnilist ||
                uiState.isOffline
        SettingCard(
            title = "Import & export",
            description = "Pull lists in or push progress out",
            modifier = Modifier.fillMaxWidth().settingsCardEntrance(2),
        ) {
            Column(
                modifier = Modifier.padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TrackerSyncButton(
                        label = "Import MAL",
                        loading = uiState.isImportingMal,
                        enabled = uiState.malConnected && !trackingBusy,
                        onClick = onImportFromMAL,
                        modifier = Modifier.weight(1f),
                    )
                    TrackerSyncButton(
                        label = "Import AniList",
                        loading = uiState.isImportingAnilist,
                        enabled = uiState.anilistConnected && !trackingBusy,
                        onClick = onImportFromAniList,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TrackerSyncButton(
                        label = "Sync to MAL",
                        loading = uiState.isSyncingMal,
                        enabled = uiState.malConnected && !trackingBusy,
                        onClick = onSyncToMAL,
                        modifier = Modifier.weight(1f),
                    )
                    TrackerSyncButton(
                        label = "Sync to AniList",
                        loading = uiState.isSyncingAnilist,
                        enabled = uiState.anilistConnected && !trackingBusy,
                        onClick = onSyncToAniList,
                        modifier = Modifier.weight(1f),
                    )
                }

                if (uiState.isImportingMal || uiState.isImportingAnilist) {
                    val total = uiState.trackingImportTotal
                    val progress = if (total > 0) {
                        (uiState.trackingImportCurrent.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().clip(CircleShape),
                        color = Color(0xFF6C4AB6),
                        trackColor = AppColors.surfaceVariant,
                    )
                    Text(
                        text = if (total > 0) {
                            "Importing ${uiState.trackingImportCurrent} / $total"
                        } else {
                            "Preparing import..."
                        },
                        color = AppColors.textMuted,
                        fontSize = 12.sp,
                    )
                    uiState.trackingImportDetail?.takeIf { it.isNotBlank() }?.let { detail ->
                        Text(
                            text = detail,
                            color = AppColors.text,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        },
    )
}

@Composable
private fun TrackerSyncButton(
    label: String,
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val active = enabled && !loading
    val bg by animateColorAsState(
        targetValue = when {
            !active -> AppColors.surfaceVariant.copy(alpha = 0.45f)
            hovered -> AppColors.accent.copy(alpha = 0.22f)
            else -> AppColors.surfaceVariant
        },
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "trackerSyncBtnBg",
    )
    Row(
        modifier = modifier
            .height(44.dp)
            .settingsPressFeedback(interaction, pressedScale = 0.96f, hoveredScale = 1.015f)
            .squircleBackground(color = bg, cornerRadius = 12.dp)
            .squircleClip(cornerRadius = 12.dp)
            .hoverable(interaction)
            .clickable(
                enabled = active,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = AppColors.accent,
                strokeWidth = 2.dp,
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            label,
            color = if (active) AppColors.text else AppColors.textMuted.copy(alpha = 0.55f),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
private fun TrackingSection(
    uiState: SettingsUiState,
    onConnectMal: () -> Unit,
    onDisconnectMal: () -> Unit,
    onConnectAnilist: () -> Unit,
    onDisconnectAnilist: () -> Unit,
) {
    TrackingServiceRow(
        icon = "MAL",
        connected = uiState.malConnected,
        username = uiState.malUsername,
        isLoading = uiState.isConnectingMal,
        onConnect = onConnectMal,
        onDisconnect = onDisconnectMal,
    )
    SettingsRowDivider()
    TrackingServiceRow(
        icon = "AniList",
        connected = uiState.anilistConnected,
        username = uiState.anilistUsername,
        isLoading = uiState.isConnectingAnilist,
        onConnect = onConnectAnilist,
        onDisconnect = onDisconnectAnilist,
    )
}

@Composable
private fun TrackingServiceRow(
    icon: String,
    connected: Boolean,
    username: String?,
    isLoading: Boolean,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
) {
    val brandColor = if (icon.contains("MAL", ignoreCase = true)) Color(0xFF2E51A2) else Color(0xFF02A9FF)
    val buttonInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !connected && !isLoading, onClick = onConnect)
            .padding(vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .squircleBackground(color = brandColor.copy(alpha = 0.16f), cornerRadius = 11.dp)
                        .squircleClip(cornerRadius = 11.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = icon.take(2),
                        color = brandColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = icon,
                            color = AppColors.text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (connected) {
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .squircleBackground(color = Color(0xFF10B981).copy(alpha = 0.16f), cornerRadius = 999.dp)
                                    .squircleClip(cornerRadius = 999.dp)
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                            ) {
                                Text("CONNECTED", color = Color(0xFF10B981), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text(
                        text = when {
                            isLoading -> "Connecting..."
                            connected -> if (username != null) "@$username" else "Linked"
                            else -> "Tap to connect"
                        },
                        color = AppColors.textMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = AppColors.accent,
                )
            } else {
                Box(
                    modifier = Modifier
                        .settingsPressFeedback(buttonInteraction, pressedScale = 0.95f, hoveredScale = 1.02f)
                        .squircleBackground(
                            color = if (connected) AppColors.surfaceVariant else AppColors.accent,
                            cornerRadius = 11.dp,
                        )
                        .squircleClip(cornerRadius = 11.dp)
                        .hoverable(buttonInteraction)
                        .clickable(
                            interactionSource = buttonInteraction,
                            indication = null,
                            onClick = { if (connected) onDisconnect() else onConnect() },
                        )
                        .heightIn(min = 44.dp)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    Text(
                        if (connected) "Disconnect" else "Connect",
                        color = if (connected) AppColors.text else AppColors.onAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
