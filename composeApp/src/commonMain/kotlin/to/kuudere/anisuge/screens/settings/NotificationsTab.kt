package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ChevronRight
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.isDesktopPlatform
import com.r3ap3redit.anisurgex.screens.watch.MizukiPlayerTokens
import com.r3ap3redit.anisurgex.screens.watch.mizukiGlass
import com.r3ap3redit.anisurgex.utils.RequestNotificationPermission
import com.r3ap3redit.anisurgex.utils.hasNotificationPermission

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
        listOf(
            0 to "At release",
            10 to "10 min",
            30 to "30 min",
            60 to "1 hour",
        )
    }

    if (requestingPermission) {
        RequestNotificationPermission { granted ->
            requestingPermission = false
            if (granted) {
                onEnabledChange(true)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showPageHeader) {
            SettingsPageHeader(
                title = strings.notifications,
                subtitle = "Episode alerts and reminder timing",
                icon = Icons.Default.NotificationsActive,
                iconColor = Color(0xFFF97316),
            )
        }
                        subtitle = "Episode alerts, tagged chat messages, pinned posts, and announcements",
            modifier = Modifier.fillMaxWidth(),
                        iconColor = MizukiPlayerTokens.Amber,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            )

                Box(
            Row(
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .mizukiGlass(RoundedCornerShape(24.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .mizukiGlass(CircleShape, selected = true),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = MizukiPlayerTokens.Amber,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.pushNotifications,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = if (enabled) strings.notificationsEnabledSummary else strings.disabled,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MizukiPlayerTokens.TextSecondary,
                                )
                            }
                            Switch(
                                checked = enabled,
                                onCheckedChange = { checked ->
                                    if (checked && !isDesktopPlatform && !hasNotificationPermission()) {
                                        requestingPermission = true
                                    } else {
                                        onEnabledChange(checked)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = MizukiPlayerTokens.Amber,
                                    checkedThumbColor = Color.Black,
                                    uncheckedTrackColor = Color.White.copy(alpha = 0.16f),
                                    uncheckedThumbColor = Color.White,
                                ),
                            )
                        }

                        Divider(color = Color.White.copy(alpha = 0.08f))

                        NotificationFeatureRow(
                            icon = Icons.Default.Tag,
                            title = "Tagged chat messages",
                            subtitle = "Only @you and @staff mentions notify. Tapping opens and highlights the exact message.",
                        )
                        NotificationFeatureRow(
                            icon = Icons.Default.PushPin,
                            title = "Pinned messages",
                            subtitle = "Important pinned chat posts jump straight to the pinned message when tapped.",
                        )
                        NotificationFeatureRow(
                            icon = Icons.Default.Campaign,
                            title = "Announcements",
                            subtitle = "Room-wide announcements open the chat feed with the announcement visible at the top.",
                        )
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
                    Column(
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                            .mizukiGlass(RoundedCornerShape(24.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.size(24.dp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "New episode alerts",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Only anime saved outside the Dropped folder",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MizukiPlayerTokens.TextSecondary,
                                )
                            }
                            Switch(
                                checked = newEpisodes,
                                enabled = enabled,
                                onCheckedChange = onNewEpisodesChange,
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = MizukiPlayerTokens.Amber,
                                    checkedThumbColor = Color.Black,
                                    uncheckedTrackColor = Color.White.copy(alpha = 0.16f),
                                    uncheckedThumbColor = Color.White,
                                ),
        Card(
            modifier = Modifier.fillMaxWidth(),

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Reminder timing",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                            )
                            reminderOptions.chunked(2).forEach { options ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    options.forEach { (minutes, label) ->
                                        FilterChip(
                                            selected = reminderMinutes == minutes,
                                            onClick = { onReminderMinutesChange(minutes) },
                                            enabled = enabled && newEpisodes,
                                            label = { Text(label) },
                                            modifier = Modifier.weight(1f),
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MizukiPlayerTokens.Amber,
                                                selectedLabelColor = Color.Black,
                                                containerColor = Color.White.copy(alpha = 0.04f),
                                                labelColor = MizukiPlayerTokens.TextSecondary,
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .mizukiGlass(RoundedCornerShape(24.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = null,
                                tint = MizukiPlayerTokens.Amber,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Tap behavior",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Each chat notification carries the message id, so the app opens the exact target instead of a generic chat screen.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MizukiPlayerTokens.TextSecondary,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ChevronRight,
                                contentDescription = null,
                                tint = MizukiPlayerTokens.TextTertiary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                            FilterChip(
                                selected = reminderMinutes == minutes,
                                onClick = { onReminderMinutesChange(minutes) },
                                label = { Text(label) },
                                modifier = Modifier.weight(1f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .mizukiGlass(RoundedCornerShape(16.dp)),
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                        Text(strings.saveChanges, color = Color.White, fontWeight = FontWeight.SemiBold)
                                ),
                            )
                        }
                    }

        @Composable
        private fun NotificationFeatureRow(
            icon: ImageVector,
            title: String,
            subtitle: String,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .mizukiGlass(RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = MizukiPlayerTokens.Amber, modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text(subtitle, color = MizukiPlayerTokens.TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
                }
            }
        }

        if (hasChanges) {
            Spacer(Modifier.height(8.dp))
            TextButton(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(strings.saveChanges)
            }
        }
    }
}
