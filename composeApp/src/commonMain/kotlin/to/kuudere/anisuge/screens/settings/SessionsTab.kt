package com.r3ap3redit.anisurgex.screens.settings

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.data.services.AuthDeviceSession
import com.r3ap3redit.anisurgex.platform.TvQrPairingAction
import com.r3ap3redit.anisurgex.platform.isAndroidTvPlatform
import com.r3ap3redit.anisurgex.theme.AppColors

@Composable
fun SessionsTab(
    sessions: List<AuthDeviceSession>,
    isLoading: Boolean,
    revokingId: String?,
    isRevokingOthers: Boolean,
    onRefresh: () -> Unit,
    onRevoke: (String) -> Unit,
    onRevokeOthers: () -> Unit,
    showPageHeader: Boolean = true,
) {
    // Do not use verticalScroll here — SettingsScreen already wraps tab content in a
    // scrollable Column (nested scroll = infinite max height crash).
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showPageHeader) {
            SettingsPageHeader(
                title = "Sessions",
                subtitle = "Devices signed in · location from IP only",
                icon = Icons.Default.Devices,
                iconColor = Color(0xFF0EA5E9),
                trailing = {
                    IconButton(onClick = onRefresh, enabled = !isLoading) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                                color = AppColors.accent,
                            )
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = AppColors.accent)
                        }
                    }
                },
            )
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onRefresh, enabled = !isLoading) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = AppColors.accent,
                        )
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = AppColors.accent)
                    }
                }
            }
        }

        // Phone / desktop: link a TV via cloud code (no same Wi‑Fi).
        if (!isAndroidTvPlatform) {
            val tvCardShape = RoundedCornerShape(18.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 12.dp,
                        shape = tvCardShape,
                        ambientColor = Color.Black.copy(alpha = 0.50f),
                        spotColor = Color.Black.copy(alpha = 0.75f),
                    )
                    .clip(tvCardShape)
                    .background(DockFrostCardBrush)
                    .border(1.dp, DockFrostBorderBrush, tvCardShape)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color(0xFF0EA5E9).copy(alpha = 0.15f))
                            .border(0.8.dp, Color(0xFF0EA5E9).copy(alpha = 0.30f), RoundedCornerShape(9.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.Devices,
                            contentDescription = null,
                            tint = Color(0xFF0EA5E9),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Link a TV",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                        )
                        Text(
                            "Works on any network · no same Wi‑Fi needed",
                            color = Color.White.copy(alpha = 0.60f),
                            fontSize = 12.sp,
                        )
                    }
                }
                Text(
                    "On your TV open Anisurge and stay on the sign-in screen. Scan the QR, or type the code.",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
                TvQrPairingAction(
                    enabled = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        if (!isLoading && sessions.isEmpty()) {
            val emptyCardShape = RoundedCornerShape(18.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 12.dp,
                        shape = emptyCardShape,
                        ambientColor = Color.Black.copy(alpha = 0.50f),
                        spotColor = Color.Black.copy(alpha = 0.75f),
                    )
                    .clip(emptyCardShape)
                    .background(DockFrostCardBrush)
                    .border(1.dp, DockFrostBorderBrush, emptyCardShape)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.14f), androidx.compose.foundation.shape.CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.Devices,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "No session list yet",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    "Sign out and sign in again on this device so it appears here. Older logins before this feature won’t show up.",
                    color = Color.White.copy(alpha = 0.60f),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }

        sessions.forEach { session ->
            SessionDeviceCard(
                session = session,
                isRevoking = revokingId == session.id,
                onRevoke = { onRevoke(session.id) },
            )
        }

        if (sessions.any { !it.current }) {
            OutlinedButton(
                onClick = onRevokeOthers,
                enabled = !isRevokingOthers && revokingId == null,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(44.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.error),
                border = androidx.compose.foundation.BorderStroke(0.8.dp, AppColors.error.copy(alpha = 0.45f)),
            ) {
                if (isRevokingOthers) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = AppColors.error,
                    )
                    Spacer(Modifier.size(8.dp))
                }
                Text("Sign out other devices", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SessionDeviceCard(
    session: AuthDeviceSession,
    isRevoking: Boolean,
    onRevoke: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val isTv = sessionLooksLikeTv(session)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.50f),
                spotColor = Color.Black.copy(alpha = 0.75f),
            )
            .clip(shape)
            .background(DockFrostCardBrush)
            .border(
                1.dp,
                if (session.current) {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF0EA5E9).copy(alpha = 0.75f),
                            Color.White.copy(alpha = 0.25f),
                            Color.White.copy(alpha = 0.08f),
                            Color(0xFF0EA5E9).copy(alpha = 0.35f),
                        ),
                    )
                } else {
                    DockFrostBorderBrush
                },
                shape,
            )
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                session.deviceName.ifBlank { "Unknown device" },
                color = AppColors.text,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                modifier = Modifier.weight(1f),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (isTv) {
                    Text(
                        "TV",
                        color = Color(0xFF38BDF8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF38BDF8).copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                if (session.current) {
                    Text(
                        "This device",
                        color = Color(0xFF34C759),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF34C759).copy(alpha = 0.15f))
                            .border(0.8.dp, Color(0xFF34C759).copy(alpha = 0.30f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }
        Text(session.os.ifBlank { "Unknown OS" }, color = AppColors.text.copy(alpha = 0.8f), fontSize = 13.sp)
        session.appVersion?.takeIf { it.isNotBlank() }?.let {
            Text("App $it", color = AppColors.text.copy(alpha = 0.55f), fontSize = 12.sp)
        }
        session.locationLabel?.takeIf { it.isNotBlank() }?.let {
            Text(it, color = AppColors.text.copy(alpha = 0.7f), fontSize = 12.sp)
        }
        session.ipAddress?.takeIf { it.isNotBlank() }?.let {
            Text("IP $it", color = AppColors.text.copy(alpha = 0.45f), fontSize = 11.sp)
        }
        Text(
            "Last active ${session.lastSeenAt.take(16).replace('T', ' ')}",
            color = AppColors.text.copy(alpha = 0.45f),
            fontSize = 11.sp,
        )
        if (!session.current) {
            TextButton(
                onClick = onRevoke,
                enabled = !isRevoking,
                modifier = Modifier.align(Alignment.End),
            ) {
                if (isRevoking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = AppColors.error,
                    )
                } else {
                    Text(
                        if (isTv) "Remove TV" else "Remove",
                        color = AppColors.error,
                        fontWeight = FontWeight.SemiBold,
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
