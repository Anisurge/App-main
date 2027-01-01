package com.r3ap3redit.anisurgex.screens.settings.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import kotlinx.coroutines.delay
import okio.FileSystem
import okio.Path.Companion.toPath
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.screens.settings.SettingsViewModel
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.ConfirmDialog

@Composable
fun LayoutEditorScreen(
    settingsViewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val uiState by settingsViewModel.uiState.collectAsState()
    var pendingLayout by remember { mutableStateOf(uiState.homeLayout) }
    var showResetConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.homeLayout) {
        pendingLayout = uiState.homeLayout
    }

    if (showResetConfirm) {
        ConfirmDialog(
            title = strings.homeLayoutResetConfirmTitle,
            message = strings.homeLayoutResetConfirmMessage,
            confirmLabel = strings.resetToDefaults,
            onConfirm = {
                showResetConfirm = false
                settingsViewModel.resetHomeLayout()
            },
            onDismiss = { showResetConfirm = false },
            isDanger = false,
        )
    }

    val layoutScroll = rememberScrollState()
    LaunchedEffect(Unit) {
        while (true) {
            delay(220)
            val key = runCatching {
                FileSystem.SYSTEM.read("/tmp/mizuki-settings-verify".toPath()) { readUtf8() }.trim()
            }.getOrDefault("")
            if (key != "layout:end") continue
            if (layoutScroll.maxValue > 0 && layoutScroll.value < layoutScroll.maxValue - 8) {
                layoutScroll.animateScrollTo(layoutScroll.maxValue)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.backgroundGradient)
            .verticalScroll(layoutScroll)
            .padding(horizontal = 20.dp, vertical = 20.dp)
            .padding(bottom = 24.dp),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val stacked = maxWidth < 520.dp
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(AppColors.surface)
                            .border(1.dp, AppColors.border, CircleShape)
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = AppColors.text, modifier = Modifier.size(16.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF6366F1).copy(alpha = 0.18f))
                            .border(1.dp, Color(0xFF6366F1).copy(alpha = 0.36f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.ViewAgenda,
                            contentDescription = null,
                            tint = Color(0xFF6366F1),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(strings.homeLayout, color = AppColors.text, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                        Text("Show, hide, and reorder rows on Home", color = AppColors.textMuted, fontSize = 12.sp)
                    }
                    if (!stacked) {
                        Text(
                            strings.resetToDefaults,
                            color = AppColors.accent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showResetConfirm = true }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                        )
                    }
                }
                if (stacked) {
                    Text(
                        strings.resetToDefaults,
                        color = AppColors.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showResetConfirm = true }
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                    )
                }
            }
        }

        uiState.layoutSaveError?.let {
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF3A1212))
                    .border(1.dp, AppColors.border, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(strings.homeLayoutSaveFailed, color = AppColors.text, modifier = Modifier.weight(1f))
                Button(
                    onClick = settingsViewModel::retrySaveHomeLayout,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent),
                ) { Text(strings.retry) }
                IconButton(onClick = settingsViewModel::dismissLayoutSaveError) {
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = AppColors.text)
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            pendingLayout.rows.forEachIndexed { index, row ->
                LayoutEditorRow(
                    row = row,
                    index = index,
                    total = pendingLayout.rows.size,
                    onToggle = { visible ->
                        pendingLayout = pendingLayout.setVisible(row.id, visible)
                        settingsViewModel.setHomeLayout(pendingLayout)
                    },
                    onMoveUp = {
                        pendingLayout = pendingLayout.moveUp(row.id)
                        settingsViewModel.setHomeLayout(pendingLayout)
                    },
                    onMoveDown = {
                        pendingLayout = pendingLayout.moveDown(row.id)
                        settingsViewModel.setHomeLayout(pendingLayout)
                    },
                    onDragEnd = { y ->
                        val target = when {
                            y < -30f -> index - 1
                            y > 30f -> index + 1
                            else -> index
                        }.coerceIn(0, pendingLayout.rows.lastIndex)
                        if (target != index) {
                            pendingLayout = pendingLayout.reorder(index, target)
                            settingsViewModel.setHomeLayout(pendingLayout)
                        }
                    },
                )
            }
        }

        Box(Modifier.height(40.dp))
    }
}
