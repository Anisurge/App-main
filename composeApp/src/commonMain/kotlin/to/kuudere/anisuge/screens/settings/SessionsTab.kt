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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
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
import com.composables.icons.lucide.MonitorSmartphone
import com.composables.icons.lucide.RefreshCw
import com.r3ap3redit.anisurgex.data.services.AuthDeviceSession
import com.r3ap3redit.anisurgex.platform.TvQrPairingAction
import com.r3ap3redit.anisurgex.platform.isAndroidTvPlatform
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiShape
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
fun SessionsTab(
    sessions: List<AuthDeviceSession>,
    isLoading: Boolean,
    revokingId: String?,
    isRevokingOthers: Boolean,
    onRefresh: () -> Unit,
    onRevoke: (String) -> Unit,
    onRevokeOthers: () -> Unit,
    showPageHeader: Boolean = false,
) {
    val reduceMotion = rememberSettingsReduceMotion()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (showPageHeader) {
            SettingsPageHeader(
                title = "Sessions",
                subtitle = "Devices signed in · location from IP only",
                icon = Lucide.MonitorSmartphone,
                iconColor = Color(0xFF0EA5E9),
                trailing = { SessionRefreshButton(isLoading = isLoading, onRefresh = onRefresh) },
            )
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                SessionRefreshButton(isLoading = isLoading, onRefresh = onRefresh)
            }
        }

        SettingsAdaptiveColumns(
            left = {
        if (!isAndroidTvPlatform) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsCardEntrance(0)
                    .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
                    .squircleClip(cornerRadius = MizukiShape.CardRadius)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .squircleBackground(color = Color(0xFF0EA5E9).copy(alpha = 0.16f), cornerRadius = 11.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Lucide.MonitorSmartphone,
                            contentDescription = null,
                            tint = Color(0xFF0EA5E9),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Link a TV",
                            color = AppColors.text,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                        )
                        Text(
                            "Works on any network · no same Wi‑Fi needed",
                            color = AppColors.textMuted,
                            fontSize = 12.sp,
                        )
                    }
                }
                Text(
                    "On your TV open Anisurge and stay on the sign-in screen. Scan the QR code or enter the pairing code.",
                    color = AppColors.textMuted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
                TvQrPairingAction(
                    enabled = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
            },
            right = {
        if (!isLoading && sessions.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsCardEntrance(1)
                    .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
                    .squircleClip(cornerRadius = MizukiShape.CardRadius)
                    .padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(AppColors.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Lucide.MonitorSmartphone,
                        contentDescription = null,
                        tint = AppColors.textMuted,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "No session list yet",
                    color = AppColors.text,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                )
                Text(
                    "Sign out and sign in again on this device so it appears here. Older logins before this feature won’t show up.",
                    color = AppColors.textMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }

        if (sessions.isNotEmpty()) {
            Text(
                "${sessions.size} signed-in device${if (sessions.size == 1) "" else "s"}",
                color = AppColors.textMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.4.sp,
                modifier = Modifier.padding(start = 4.dp),
            )
        }

        sessions.forEachIndexed { index, session ->
            SessionDeviceCard(
                session = session,
                isRevoking = revokingId == session.id,
                onRevoke = { onRevoke(session.id) },
                modifier = Modifier.settingsCardEntrance(index + 1),
            )
        }

        if (sessions.any { !it.current }) {
            val revokeOthersEnabled = !isRevokingOthers && revokingId == null
            val revokeOthersInter = remember { MutableInteractionSource() }
            val revokeOthersHovered by revokeOthersInter.collectIsHoveredAsState()
            val revokeOthersBg by animateColorAsState(
                targetValue = if (revokeOthersHovered && revokeOthersEnabled) {
                    AppColors.error.copy(alpha = 0.18f)
                } else {
                    AppColors.error.copy(alpha = 0.12f)
                },
                animationSpec = SettingsMotion.colorSpec(reduceMotion),
                label = "revokeOthersBg",
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .then(if (revokeOthersEnabled) Modifier.settingsPressFeedback(revokeOthersInter, 0.96f, 1.015f) else Modifier)
                    .squircleBackground(color = revokeOthersBg, cornerRadius = MizukiShape.ControlRadius)
                    .squircleClip(cornerRadius = MizukiShape.ControlRadius)
                    .hoverable(revokeOthersInter, enabled = revokeOthersEnabled)
                    .clickable(
                        enabled = revokeOthersEnabled,
                        interactionSource = revokeOthersInter,
                        indication = null,
                        onClick = onRevokeOthers,
                    ),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isRevokingOthers) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = AppColors.error,
                    )
                    Spacer(Modifier.size(8.dp))
                }
                Text(
                    "Sign out other devices",
                    color = AppColors.error,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
            },
        )

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SessionRefreshButton(
    isLoading: Boolean,
    onRefresh: () -> Unit,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "sessionRefreshBg",
    )
    Box(
        modifier = Modifier
            .size(44.dp)
            .settingsPressFeedback(inter, 0.92f, 1.04f)
            .clip(CircleShape)
            .background(bg)
            .hoverable(inter, enabled = !isLoading)
            .clickable(enabled = !isLoading, interactionSource = inter, indication = null, onClick = onRefresh),
        contentAlignment = Alignment.Center,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = AppColors.accent,
            )
        } else {
            Icon(
                Lucide.RefreshCw,
                contentDescription = "Refresh",
                tint = AppColors.accent,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SessionDeviceCard(
    session: AuthDeviceSession,
    isRevoking: Boolean,
    onRevoke: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val isTv = sessionLooksLikeTv(session)
    val green = Color(0xFF34C759)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
            .squircleClip(cornerRadius = MizukiShape.CardRadius)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .squircleBackground(
                        color = (if (session.current) green else AppColors.accent).copy(alpha = 0.16f),
                        cornerRadius = MizukiShape.MediaRadius,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Lucide.MonitorSmartphone,
                    contentDescription = null,
                    tint = if (session.current) green else AppColors.accent,
                    modifier = Modifier.size(21.dp),
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    session.deviceName.ifBlank { "Unknown device" },
                    color = AppColors.text,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    listOfNotNull(
                        session.os.ifBlank { "Unknown OS" },
                        session.appVersion?.takeIf { it.isNotBlank() }?.let { "App $it" },
                    ).joinToString(" · "),
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                )
            }
            if (session.current) {
                Text(
                    "This device",
                    color = green,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .squircleBackground(color = green.copy(alpha = 0.16f), cornerRadius = 999.dp)
                        .squircleClip(cornerRadius = 999.dp)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            } else if (isTv) {
                Text(
                    "TV",
                    color = AppColors.accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .squircleBackground(color = AppColors.accent.copy(alpha = 0.16f), cornerRadius = 999.dp)
                        .squircleClip(cornerRadius = 999.dp)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val chips = listOfNotNull(
                session.locationLabel?.takeIf { it.isNotBlank() },
                session.ipAddress?.takeIf { it.isNotBlank() }?.let { "IP $it" },
                "Active ${session.lastSeenAt.take(16).replace('T', ' ')}",
            )
            chips.forEach { label ->
                Text(
                    label,
                    color = AppColors.textMuted,
                    fontSize = 11.5.sp,
                    modifier = Modifier
                        .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 999.dp)
                        .squircleClip(cornerRadius = 999.dp)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }

        if (!session.current) {
            val revokeInter = remember { MutableInteractionSource() }
            val revokeHovered by revokeInter.collectIsHoveredAsState()
            val revokeBg by animateColorAsState(
                targetValue = if (revokeHovered && !isRevoking) {
                    AppColors.error.copy(alpha = 0.18f)
                } else {
                    AppColors.error.copy(alpha = 0.11f)
                },
                animationSpec = SettingsMotion.colorSpec(reduceMotion),
                label = "sessionRevokeBg",
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (!isRevoking) Modifier.settingsPressFeedback(revokeInter, 0.96f, 1.015f) else Modifier)
                    .squircleBackground(color = revokeBg, cornerRadius = MizukiShape.ControlRadius)
                    .squircleClip(cornerRadius = MizukiShape.ControlRadius)
                    .hoverable(revokeInter, enabled = !isRevoking)
                    .clickable(enabled = !isRevoking, interactionSource = revokeInter, indication = null, onClick = onRevoke)
                    .heightIn(min = 44.dp)
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isRevoking) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.error)
                } else {
                    Text(
                        if (isTv) "Remove TV" else "Sign out this device",
                        color = AppColors.error,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    )
                }
            }
        }
    }
}

private fun sessionLooksLikeTv(session: AuthDeviceSession): Boolean {
    val name = session.deviceName
    val os = session.os
    return name.contains("TV", ignoreCase = true) ||
        os.contains("TV", ignoreCase = true) ||
        os.contains("Android TV", ignoreCase = true)
}
