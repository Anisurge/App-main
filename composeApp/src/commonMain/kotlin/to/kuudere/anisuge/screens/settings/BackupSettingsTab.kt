package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.shape.CircleShape
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.LinearProgressIndicator
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.HardDrive
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.RefreshCw
import com.r3ap3redit.anisurgex.platform.rememberBackupFileActions
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiShape
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
internal fun BackupTab(
    uiState: SettingsUiState,
    onCreateBackup: ((String, String) -> Unit) -> Unit,
    onRestoreBackup: (String) -> Unit,
    onBackupError: (String) -> Unit,
    showPageHeader: Boolean = false,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val backupFiles = rememberBackupFileActions(
        onImport = onRestoreBackup,
        onError = onBackupError,
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        if (!backupFiles.supported) {
            Text("Backup files are not supported on this platform yet.", color = AppColors.textMuted)
            return@Column
        }
        Text(
            "Sessions and integration tokens are never included.",
            color = AppColors.textMuted,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 10.dp),
        )
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            @Composable
            fun ActionTile(
                title: String,
                sub: String,
                icon: ImageVector,
                primary: Boolean,
                entranceIndex: Int,
                onClick: () -> Unit,
                modifier: Modifier,
            ) {
                val interaction = remember { MutableInteractionSource() }
                val hovered by interaction.collectIsHoveredAsState()
                val tileBg by animateColorAsState(
                    targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
                    animationSpec = SettingsMotion.colorSpec(reduceMotion),
                    label = "backupTileBg",
                )
                Column(
                    modifier = modifier
                        .settingsCardEntrance(entranceIndex)
                        .settingsPressFeedback(interaction, pressedScale = 0.975f, hoveredScale = 1.015f)
                        .squircleBackground(color = tileBg, cornerRadius = MizukiShape.CardRadius)
                        .squircleClip(cornerRadius = MizukiShape.CardRadius)
                        .hoverable(interaction)
                        .clickable(
                            enabled = !uiState.isBackupBusy,
                            interactionSource = interaction,
                            indication = null,
                            onClick = onClick,
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .squircleBackground(
                                color = AppColors.accent.copy(alpha = if (primary) 0.22f else 0.14f),
                                cornerRadius = 12.dp,
                            )
                            .squircleClip(cornerRadius = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(icon, null, tint = AppColors.accent, modifier = Modifier.size(20.dp))
                    }
                    Text(title, color = AppColors.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(sub, color = AppColors.textMuted, fontSize = 12.sp, lineHeight = 16.sp)
                }
            }
            val create: @Composable (Modifier) -> Unit = { tileModifier ->
                ActionTile(
                    title = "Create backup",
                    sub = "Export settings and library to a file",
                    icon = Lucide.HardDrive,
                    primary = true,
                    entranceIndex = 0,
                    onClick = { onCreateBackup { fileName, content -> backupFiles.export(fileName, content) } },
                    modifier = tileModifier,
                )
            }
            val restore: @Composable (Modifier) -> Unit = { tileModifier ->
                ActionTile(
                    title = "Restore",
                    sub = "Import a backup file from this or another device",
                    icon = Lucide.RefreshCw,
                    primary = false,
                    entranceIndex = 1,
                    onClick = backupFiles.import,
                    modifier = tileModifier,
                )
            }
            if (maxWidth < 560.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    create(Modifier.fillMaxWidth())
                    restore(Modifier.fillMaxWidth())
                }
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    create(Modifier.weight(1f))
                    restore(Modifier.weight(1f))
                }
            }
        }
        if (uiState.isBackupBusy) {
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().clip(CircleShape),
                color = AppColors.accent,
                trackColor = AppColors.surfaceVariant,
            )
        }
    }
}
