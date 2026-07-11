package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.data.services.AuthDeviceSession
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
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Sessions",
                    color = AppColors.text,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Devices signed into your account. Location is approximate from IP — never GPS.",
                    color = AppColors.text.copy(alpha = 0.65f),
                    fontSize = 13.sp,
                )
            }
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

        if (!isLoading && sessions.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.surface, RoundedCornerShape(14.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    Icons.Default.Devices,
                    contentDescription = null,
                    tint = AppColors.text.copy(alpha = 0.45f),
                    modifier = Modifier.size(36.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "No session list yet",
                    color = AppColors.text,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    "Sign out and sign in again on this device so it appears here. Older logins before this feature won’t show up.",
                    color = AppColors.text.copy(alpha = 0.6f),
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
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.error),
            ) {
                if (isRevokingOthers) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = AppColors.error,
                    )
                    Spacer(Modifier.size(8.dp))
                }
                Text("Sign out other devices")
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.surface, RoundedCornerShape(14.dp))
            .then(
                if (session.current) {
                    Modifier.border(1.dp, AppColors.accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                } else {
                    Modifier
                },
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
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
            if (session.current) {
                Text(
                    "This device",
                    color = AppColors.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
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
                    Text("Remove", color = AppColors.error, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
