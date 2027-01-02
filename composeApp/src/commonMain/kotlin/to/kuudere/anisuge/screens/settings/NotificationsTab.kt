package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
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
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.MizukiWindowClass
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.mizukiWindowClass
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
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
    val reduceMotion = rememberMizukiReduceMotion()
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
                iconColor = AppColors.accent,
            )
        }

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val windowClass = mizukiWindowClass(maxWidth)
            val useColumns = windowClass != MizukiWindowClass.Compact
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
                        reduceMotion = reduceMotion,
                        modifier = Modifier.weight(1.08f).mizukiCardEntrance(0, reduceMotion = reduceMotion),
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
                            reduceMotion = reduceMotion,
                            windowClass = windowClass,
                            modifier = Modifier.mizukiCardEntrance(1, reduceMotion = reduceMotion),
                        )
                        NotificationDestinationPanel(
                            modifier = Modifier.mizukiCardEntrance(2, reduceMotion = reduceMotion),
                        )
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
                        reduceMotion = reduceMotion,
                        modifier = Modifier.mizukiCardEntrance(0, reduceMotion = reduceMotion),
                    )
                    EpisodeAlertsPanel(
                        enabled = enabled,
                        newEpisodes = newEpisodes,
                        reminderMinutes = reminderMinutes,
                        reminderOptions = reminderOptions,
                        onNewEpisodesChange = onNewEpisodesChange,
                        onReminderMinutesChange = onReminderMinutesChange,
                        reduceMotion = reduceMotion,
                        windowClass = windowClass,
                        modifier = Modifier.mizukiCardEntrance(1, reduceMotion = reduceMotion),
                    )
                    NotificationDestinationPanel(
                        modifier = Modifier.mizukiCardEntrance(2, reduceMotion = reduceMotion),
                    )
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
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val masterInteraction = remember { MutableInteractionSource() }
    val masterHovered by masterInteraction.collectIsHoveredAsState()
    val masterBg by animateColorAsState(
        targetValue = when {
            enabled -> AppColors.accent.copy(alpha = 0.12f)
            masterHovered -> AppColors.surfaceVariant
            else -> AppColors.surfaceVariant.copy(alpha = 0.72f)
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "notifMasterBg",
    )
    NotificationGlassPanel(modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Alerts",
                    color = AppColors.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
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
                .heightIn(min = 56.dp)
                .mizukiPressFeedback(masterInteraction, pressedScale = 0.98f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                .squircleBackground(color = masterBg, cornerRadius = MizukiShape.MediaRadius)
                .squircleClip(cornerRadius = MizukiShape.MediaRadius)
                .hoverable(masterInteraction)
                .tvFocusableClick(
                    shape = SettingsSquircleShape(MizukiShape.MediaRadius),
                    interactionSource = masterInteraction,
                    onClick = { onEnabledChange(!enabled) },
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NotificationIconTile(Lucide.BellRing, selected = enabled)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(masterTitle, color = AppColors.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    if (enabled) enabledSummary else disabledSummary,
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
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
    reduceMotion: Boolean,
    windowClass: MizukiWindowClass,
    modifier: Modifier = Modifier,
) {
    val episodeInteraction = remember { MutableInteractionSource() }
    val episodeHovered by episodeInteraction.collectIsHoveredAsState()
    val episodeBg by animateColorAsState(
        targetValue = if (episodeHovered && enabled) AppColors.surfaceVariant.copy(alpha = 0.55f) else Color.Transparent,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "notifEpisodeBg",
    )
    NotificationGlassPanel(modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .then(
                    if (enabled) {
                        Modifier
                            .mizukiPressFeedback(episodeInteraction, pressedScale = 0.99f, hoveredScale = 1f, reduceMotion = reduceMotion)
                            .squircleBackground(color = episodeBg, cornerRadius = 12.dp)
                            .squircleClip(cornerRadius = 12.dp)
                            .hoverable(episodeInteraction)
                            .tvFocusableClick(
                                shape = SettingsSquircleShape(12.dp),
                                interactionSource = episodeInteraction,
                                onClick = { onNewEpisodesChange(!newEpisodes) },
                            )
                    } else {
                        Modifier
                    },
                )
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "New episode alerts",
                    color = if (enabled) AppColors.text else AppColors.textMuted,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                )
                Text(
                    "For saved anime, except titles in Dropped",
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                )
            }
            NotificationSwitch(newEpisodes, enabled, onNewEpisodesChange)
        }

        SettingsRowDivider()
        Text(
            "Notify me",
            color = AppColors.text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val oneRow = windowClass != MizukiWindowClass.Compact && maxWidth >= 420.dp
            if (oneRow) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    reminderOptions.forEach { option ->
                        ReminderChip(
                            option = option,
                            reminderMinutes = reminderMinutes,
                            enabled = enabled && newEpisodes,
                            onReminderMinutesChange = onReminderMinutesChange,
                            reduceMotion = reduceMotion,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    reminderOptions.chunked(2).forEach { options ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            options.forEach { option ->
                                ReminderChip(
                                    option = option,
                                    reminderMinutes = reminderMinutes,
                                    enabled = enabled && newEpisodes,
                                    onReminderMinutesChange = onReminderMinutesChange,
                                    reduceMotion = reduceMotion,
                                    modifier = Modifier.weight(1f),
                                )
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
    reduceMotion: Boolean,
    modifier: Modifier,
) {
    val (minutes, label) = option
    val selected = reminderMinutes == minutes
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = when {
            selected -> AppColors.accent.copy(alpha = 0.20f)
            hovered && enabled -> AppColors.surfaceVariant
            else -> AppColors.surfaceVariant.copy(alpha = 0.65f)
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "reminderChipBg",
    )
    val fg by animateColorAsState(
        targetValue = when {
            selected -> AppColors.accent
            hovered && enabled -> AppColors.text
            else -> AppColors.textMuted
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "reminderChipFg",
    )
    Box(
        modifier = modifier
            .height(44.dp)
            .then(
                if (enabled) {
                    Modifier.mizukiPressFeedback(inter, pressedScale = 0.95f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                } else {
                    Modifier
                },
            )
            .squircleBackground(color = bg, cornerRadius = MizukiShape.ControlRadius)
            .squircleClip(cornerRadius = MizukiShape.ControlRadius)
            .hoverable(inter, enabled = enabled)
            .tvFocusableClick(
                enabled = enabled,
                shape = SettingsSquircleShape(MizukiShape.ControlRadius),
                interactionSource = inter,
                onClick = { onReminderMinutesChange(minutes) },
            ),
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
private fun NotificationDestinationPanel(
    modifier: Modifier = Modifier,
) {
    NotificationGlassPanel(modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NotificationIconTile(Lucide.CircleCheck, selected = true)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Precise destination",
                    color = AppColors.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                )
                Text(
                    "Notification taps preserve the target message on cold start and while the app is open.",
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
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
        modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NotificationIconTile(icon, selected = false)
        Column(Modifier.weight(1f)) {
            Text(title, color = AppColors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(
                subtitle,
                color = AppColors.textMuted,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            )
        }
    }
}

@Composable
private fun NotificationIconTile(icon: ImageVector, selected: Boolean) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .squircleBackground(
                color = if (selected) AppColors.accent.copy(alpha = 0.16f) else AppColors.surfaceVariant,
                cornerRadius = 12.dp,
            )
            .squircleClip(cornerRadius = 12.dp),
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
            .heightIn(min = 28.dp)
            .squircleBackground(
                color = if (active) AppColors.accent.copy(alpha = 0.18f) else AppColors.surfaceVariant,
                cornerRadius = 999.dp,
            )
            .squircleClip(cornerRadius = 999.dp)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            if (active) "Active" else "Disabled",
            color = if (active) AppColors.accent else AppColors.textMuted,
            fontSize = 11.sp,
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
    Box(
        modifier = Modifier.size(44.dp),
        contentAlignment = Alignment.Center,
    ) {
        SkeuoSwitch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            activeColor = AppColors.accent,
        )
    }
}
