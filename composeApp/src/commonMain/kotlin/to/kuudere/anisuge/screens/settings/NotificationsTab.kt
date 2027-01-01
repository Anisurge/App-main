package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.BellRing
import com.composables.icons.lucide.CircleCheck
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Megaphone
import com.composables.icons.lucide.Pin
import com.composables.icons.lucide.Tag
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.isDesktopPlatform
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.utils.RequestNotificationPermission
import com.r3ap3redit.anisurgex.utils.hasNotificationPermission
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
fun NotificationsTab(
    enabled: Boolean,
    newEpisodes: Boolean,
    reminderMinutes: Int,
    onEnabledChange: (Boolean) -> Unit,
    onNewEpisodesChange: (Boolean) -> Unit,
    onReminderMinutesChange: (Int) -> Unit,
    showPageHeader: Boolean = false,
) {
    val strings = LocalAppStrings.current
    var requestingPermission by remember { mutableStateOf(false) }
    val reminderOptions = remember {
        listOf(0 to "At release", 10 to "10 min", 30 to "30 min", 60 to "1 hour")
    }
    val changeEnabled: (Boolean) -> Unit = { checked ->
        if (checked && !isDesktopPlatform && !hasNotificationPermission()) {
            requestingPermission = true
        } else {
            onEnabledChange(checked)
        }
    }

    if (requestingPermission) {
        RequestNotificationPermission { granted ->
            requestingPermission = false
            if (granted) onEnabledChange(true)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (showPageHeader) {
            SettingsPageHeader(
                title = strings.notifications,
                subtitle = "Choose what reaches you and where every alert opens",
                icon = Lucide.BellRing,
                iconColor = Color(0xFFF97316),
            )
        }

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val useColumns = maxWidth >= 700.dp
            if (useColumns) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    NotificationOverviewPanel(
                        enabled = enabled,
                        masterTitle = strings.pushNotifications,
                        enabledSummary = strings.notificationsEnabledSummary,
                        disabledSummary = strings.disabled,
                        onEnabledChange = changeEnabled,
                        modifier = Modifier.weight(1.08f).settingsCardEntrance(0),
                    )
                    Column(
                        modifier = Modifier.weight(0.92f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        EpisodeAlertsPanel(
                            enabled = enabled,
                            newEpisodes = newEpisodes,
                            reminderMinutes = reminderMinutes,
                            reminderOptions = reminderOptions,
                            onNewEpisodesChange = onNewEpisodesChange,
                            onReminderMinutesChange = onReminderMinutesChange,
                            modifier = Modifier.settingsCardEntrance(1),
                        )
                        NotificationDestinationPanel(modifier = Modifier.settingsCardEntrance(2))
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    NotificationOverviewPanel(
                        enabled = enabled,
                        masterTitle = strings.pushNotifications,
                        enabledSummary = strings.notificationsEnabledSummary,
                        disabledSummary = strings.disabled,
                        onEnabledChange = changeEnabled,
                        modifier = Modifier.settingsCardEntrance(0),
                    )
                    EpisodeAlertsPanel(
                        enabled = enabled,
                        newEpisodes = newEpisodes,
                        reminderMinutes = reminderMinutes,
                        reminderOptions = reminderOptions,
                        onNewEpisodesChange = onNewEpisodesChange,
                        onReminderMinutesChange = onReminderMinutesChange,
                        modifier = Modifier.settingsCardEntrance(1),
                    )
                    NotificationDestinationPanel(modifier = Modifier.settingsCardEntrance(2))
                }
            }
        }

        Text(
            "Notification changes apply immediately.",
            color = AppColors.textMuted,
            fontSize = 12.sp,
        )
    }
}

@Composable
private fun NotificationOverviewPanel(
    enabled: Boolean,
    masterTitle: String,
    enabledSummary: String,
    disabledSummary: String,
    onEnabledChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val masterBg by animateColorAsState(
        targetValue = if (enabled) AppColors.accent.copy(alpha = 0.12f) else AppColors.surfaceVariant,
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "notifMasterBg",
    )
    NotificationGlassPanel(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Alerts",
                    color = AppColors.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    "Choose what reaches you",
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                )
            }
            NotificationStatusPill(enabled)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .squircleBackground(color = masterBg, cornerRadius = MizukiShape.MediaRadius)
                .squircleClip(cornerRadius = MizukiShape.MediaRadius)
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NotificationIconTile(Lucide.BellRing, selected = enabled)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(masterTitle, color = AppColors.text, fontWeight = FontWeight.SemiBold)
                Text(
                    if (enabled) enabledSummary else disabledSummary,
                    color = AppColors.textMuted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            NotificationSwitch(enabled, true, onEnabledChange)
        }

        SettingsRowDivider()
        NotificationFeatureRow(
            Lucide.Tag,
            "Mentions and replies",
            "Alerts addressed to you open and highlight that exact message.",
        )
        NotificationFeatureRow(
            Lucide.Pin,
            "Pinned messages",
            "Important pinned posts open directly in their chat context.",
        )
        NotificationFeatureRow(
            Lucide.Megaphone,
            "Staff announcements",
            "Community announcements stay distinct from ordinary chat alerts.",
        )
    }
}

@Composable
private fun EpisodeAlertsPanel(
    enabled: Boolean,
    newEpisodes: Boolean,
    reminderMinutes: Int,
    reminderOptions: List<Pair<Int, String>>,
    onNewEpisodesChange: (Boolean) -> Unit,
    onReminderMinutesChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    NotificationGlassPanel(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "New episode alerts",
                    color = AppColors.text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "For saved anime, except titles in Dropped",
                    color = AppColors.textMuted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            NotificationSwitch(newEpisodes, enabled, onNewEpisodesChange)
        }

        SettingsRowDivider()
        Text(
            "Notify me",
            color = AppColors.text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val oneRow = maxWidth >= 480.dp
            if (oneRow) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    reminderOptions.forEach { option ->
                        ReminderChip(option, reminderMinutes, enabled && newEpisodes, onReminderMinutesChange, Modifier.weight(1f))
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    reminderOptions.chunked(2).forEach { options ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            options.forEach { option ->
                                ReminderChip(option, reminderMinutes, enabled && newEpisodes, onReminderMinutesChange, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderChip(
    option: Pair<Int, String>,
    reminderMinutes: Int,
    enabled: Boolean,
    onReminderMinutesChange: (Int) -> Unit,
    modifier: Modifier,
) {
    val (minutes, label) = option
    val selected = reminderMinutes == minutes
    val reduceMotion = rememberSettingsReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = when {
            selected -> AppColors.accent.copy(alpha = 0.20f)
            hovered && enabled -> AppColors.surfaceVariant
            else -> AppColors.surfaceVariant.copy(alpha = 0.65f)
        },
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "reminderChipBg",
    )
    val fg by animateColorAsState(
        targetValue = when {
            selected -> AppColors.accent
            hovered && enabled -> AppColors.text
            else -> AppColors.textMuted
        },
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "reminderChipFg",
    )
    Box(
        modifier = modifier
            .height(38.dp)
            .then(if (enabled) Modifier.settingsPressFeedback(inter, 0.95f, 1.02f) else Modifier)
            .squircleBackground(color = bg, cornerRadius = MizukiShape.ControlRadius)
            .squircleClip(cornerRadius = MizukiShape.ControlRadius)
            .hoverable(inter, enabled = enabled)
            .clickable(enabled = enabled, interactionSource = inter, indication = null) { onReminderMinutesChange(minutes) },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = fg,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun NotificationDestinationPanel(modifier: Modifier = Modifier) {
    NotificationGlassPanel(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            NotificationIconTile(Lucide.CircleCheck, selected = true)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Precise destination",
                    color = AppColors.text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Notification taps preserve the target message on cold start and while the app is open.",
                    color = AppColors.textMuted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun NotificationGlassPanel(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
            .squircleClip(cornerRadius = MizukiShape.CardRadius)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        content()
    }
}

@Composable
private fun NotificationFeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        NotificationIconTile(icon, selected = false)
        Column(Modifier.weight(1f)) {
            Text(title, color = AppColors.text, fontWeight = FontWeight.SemiBold)
            Text(
                subtitle,
                color = AppColors.textMuted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun NotificationIconTile(icon: ImageVector, selected: Boolean) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .squircleBackground(
                color = if (selected) AppColors.accent.copy(alpha = 0.16f) else AppColors.surfaceVariant,
                cornerRadius = 11.dp,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (selected) AppColors.accent else AppColors.textMuted,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun NotificationStatusPill(active: Boolean) {
    Box(
        modifier = Modifier
            .clip(MizukiShape.Pill)
            .background(if (active) Color(0xFF34C759).copy(alpha = 0.18f) else AppColors.surfaceVariant)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            if (active) "Active" else "Disabled",
            color = if (active) Color(0xFF34C759) else AppColors.textMuted,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun NotificationSwitch(
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    SkeuoSwitch(
        checked = checked,
        enabled = enabled,
        onCheckedChange = onCheckedChange,
        activeColor = Color(0xFF34C759),
    )
}
