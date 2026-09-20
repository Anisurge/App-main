package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.isDesktopPlatform
import com.r3ap3redit.anisurgex.screens.watch.MizukiPlayerTokens
import com.r3ap3redit.anisurgex.screens.watch.mizukiGlass
import com.r3ap3redit.anisurgex.utils.RequestNotificationPermission
import com.r3ap3redit.anisurgex.utils.hasNotificationPermission

private val NotificationPanelShape = RoundedCornerShape(22.dp)
private val NotificationRowShape = RoundedCornerShape(16.dp)

@Composable
fun NotificationsTab(
    enabled: Boolean,
    newEpisodes: Boolean,
    reminderMinutes: Int,
    hasChanges: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    onNewEpisodesChange: (Boolean) -> Unit,
    onReminderMinutesChange: (Int) -> Unit,
    onSave: () -> Unit,
    showPageHeader: Boolean = true,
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
                icon = Icons.Default.NotificationsActive,
            )
        }

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val useColumns = isDesktopPlatform && maxWidth >= 880.dp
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
                        modifier = Modifier.weight(1.08f).heightIn(min = 376.dp),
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
                        )
                        NotificationDestinationPanel()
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
                    )
                    EpisodeAlertsPanel(
                        enabled = enabled,
                        newEpisodes = newEpisodes,
                        reminderMinutes = reminderMinutes,
                        reminderOptions = reminderOptions,
                        onNewEpisodesChange = onNewEpisodesChange,
                        onReminderMinutesChange = onReminderMinutesChange,
                    )
                    NotificationDestinationPanel()
                }
            }
        }

        if (hasChanges) {
            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black,
                ),
            ) {
                Text(strings.saveChanges, fontWeight = FontWeight.Bold)
            }
        }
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
    NotificationGlassPanel(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Notification center",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Personal alerts without the noise",
                    color = MizukiPlayerTokens.TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            NotificationStatusPill(enabled)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .mizukiGlass(NotificationRowShape, selected = enabled)
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NotificationIconTile(Icons.Default.NotificationsActive, selected = enabled)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(masterTitle, color = Color.White, fontWeight = FontWeight.SemiBold)
                Text(
                    if (enabled) enabledSummary else disabledSummary,
                    color = MizukiPlayerTokens.TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            NotificationSwitch(enabled, true, onEnabledChange)
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        NotificationFeatureRow(
            Icons.Default.Tag,
            "Mentions and replies",
            "Alerts addressed to you open and highlight that exact message.",
            enabled,
        )
        NotificationFeatureRow(
            Icons.Default.PushPin,
            "Pinned messages",
            "Important pinned posts open directly in their chat context.",
            enabled,
        )
        NotificationFeatureRow(
            Icons.Default.Campaign,
            "Staff announcements",
            "Community announcements stay distinct from ordinary chat alerts.",
            enabled,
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
) {
    NotificationGlassPanel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "New episode alerts",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "For saved anime, except titles in Dropped",
                    color = MizukiPlayerTokens.TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            NotificationSwitch(newEpisodes, enabled, onNewEpisodesChange)
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
        Text(
            "Notify me",
            color = Color.White,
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
    FilterChip(
        selected = reminderMinutes == minutes,
        onClick = { onReminderMinutesChange(minutes) },
        enabled = enabled,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        modifier = modifier.heightIn(min = 42.dp),
        shape = RoundedCornerShape(13.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color.White,
            selectedLabelColor = Color.Black,
            containerColor = Color.White.copy(alpha = 0.055f),
            labelColor = MizukiPlayerTokens.TextSecondary,
            disabledContainerColor = Color.White.copy(alpha = 0.025f),
            disabledLabelColor = MizukiPlayerTokens.TextTertiary,
        ),
    )
}

@Composable
private fun NotificationDestinationPanel() {
    NotificationGlassPanel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            NotificationIconTile(Icons.Default.CheckCircle, selected = true)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Precise destination",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Notification taps preserve the target message on cold start and while the app is open.",
                    color = MizukiPlayerTokens.TextSecondary,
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
            .shadow(
                elevation = 12.dp,
                shape = NotificationPanelShape,
                ambientColor = Color.Black.copy(alpha = 0.50f),
                spotColor = Color.Black.copy(alpha = 0.75f),
            )
            .clip(NotificationPanelShape)
            .background(DockFrostCardBrush)
            .border(1.dp, DockFrostBorderBrush, NotificationPanelShape)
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
    active: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        NotificationIconTile(icon, selected = false)
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (active) Color(0xFFFFD54F) else Color.White.copy(alpha = 0.20f))
                )
            }
            Text(
                subtitle,
                color = Color.White.copy(alpha = 0.65f),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun NotificationIconTile(icon: ImageVector, selected: Boolean) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .border(
                1.dp,
                if (selected) Color(0xFFFFD54F).copy(alpha = 0.65f) else Color.White.copy(alpha = 0.18f),
                RoundedCornerShape(13.dp)
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (selected) Color(0xFFFFD54F) else Color.White,
            modifier = Modifier.size(19.dp),
        )
    }
}

@Composable
private fun NotificationStatusPill(active: Boolean) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (active) Color.White else Color.White.copy(alpha = 0.12f))
            .border(1.dp, if (active) Color.White else Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
            .padding(horizontal = 11.dp, vertical = 6.dp),
    ) {
        Text(
            if (active) "ON" else "OFF",
            color = if (active) Color(0xFF0F1017) else Color.White.copy(alpha = 0.65f),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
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
        activeColor = MizukiPlayerTokens.Amber,
    )
}
