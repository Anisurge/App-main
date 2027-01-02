package com.r3ap3redit.anisurgex.screens.settings.layout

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.r3ap3redit.anisurgex.ui.Button
import com.r3ap3redit.anisurgex.ui.ButtonDefaults
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.IconButton
import com.r3ap3redit.anisurgex.ui.Text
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
import com.composables.icons.lucide.LayoutList
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.screens.settings.SettingsBackButton
import com.r3ap3redit.anisurgex.screens.settings.SettingsButtonShape
import com.r3ap3redit.anisurgex.screens.settings.SettingsMotion
import com.r3ap3redit.anisurgex.screens.settings.SettingsViewModel
import com.r3ap3redit.anisurgex.screens.settings.rememberSettingsReduceMotion
import com.r3ap3redit.anisurgex.screens.settings.settingsBottomClearance
import com.r3ap3redit.anisurgex.screens.settings.settingsPressFeedback
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.ConfirmDialog
import com.r3ap3redit.anisurgex.ui.MizukiShape
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
fun LayoutEditorScreen(
    settingsViewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val reduceMotion = rememberSettingsReduceMotion()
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.backgroundGradient)
            .statusBarsPadding()
            .padding(bottom = settingsBottomClearance()),
        contentAlignment = Alignment.TopCenter,
    ) {
    Column(
        modifier = Modifier
            .widthIn(max = 760.dp)
            .fillMaxWidth()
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
                    SettingsBackButton(onClick = onBack, contentDescription = "Back")
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .squircleBackground(color = Color(0xFF6366F1).copy(alpha = 0.16f), cornerRadius = 13.dp)
                            .squircleClip(cornerRadius = 13.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Lucide.LayoutList,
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
                        LayoutResetPill(
                            label = strings.resetToDefaults,
                            onClick = { showResetConfirm = true },
                        )
                    }
                }
                if (stacked) {
                    LayoutResetPill(
                        label = strings.resetToDefaults,
                        onClick = { showResetConfirm = true },
                    )
                }
            }
        }

        uiState.layoutSaveError?.let {
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .squircleBackground(color = AppColors.error.copy(alpha = 0.16f), cornerRadius = MizukiShape.MediaRadius)
                    .squircleClip(cornerRadius = MizukiShape.MediaRadius)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(strings.homeLayoutSaveFailed, color = AppColors.text, modifier = Modifier.weight(1f))
                Button(
                    onClick = settingsViewModel::retrySaveHomeLayout,
                    shape = SettingsButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.accent,
                        contentColor = AppColors.onAccent,
                    ),
                ) { Text(strings.retry) }
                IconButton(
                    onClick = settingsViewModel::dismissLayoutSaveError,
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(Lucide.X, contentDescription = null, tint = AppColors.text, modifier = Modifier.size(18.dp))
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
}

@Composable
private fun LayoutResetPill(
    label: String,
    onClick: () -> Unit,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = if (hovered) AppColors.accent.copy(alpha = 0.18f) else AppColors.accent.copy(alpha = 0.10f),
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "layoutResetBg",
    )
    Box(
        modifier = Modifier
            .settingsPressFeedback(inter, 0.95f, 1.02f)
            .squircleBackground(color = bg, cornerRadius = 10.dp)
            .squircleClip(cornerRadius = 10.dp)
            .hoverable(inter)
            .clickable(interactionSource = inter, indication = null, onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            color = AppColors.accent,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
