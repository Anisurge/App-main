package com.r3ap3redit.anisurgex.screens.watch

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.extensions.ExtensionVideo
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtensionStreamPickerSheet(
    sourceName: String,
    videos: List<ExtensionVideo>,
    isLoading: Boolean,
    onSelect: (ExtensionVideo) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val reduceMotion = rememberMizukiReduceMotion()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MizukiSquircleShape(24.dp),
        containerColor = AppColors.surface,
        modifier = Modifier.widthIn(max = 640.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
        ) {
            Text(
                "Choose stream quality",
                color = AppColors.text,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                sourceName,
                color = AppColors.textMuted,
                fontSize = 14.sp,
            )
            Spacer(Modifier.height(16.dp))

            if (isLoading && videos.isEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = AppColors.accent,
                        strokeWidth = 2.dp,
                    )
                    Spacer(Modifier.size(12.dp))
                    Text("Loading streams…", color = AppColors.textMuted, fontSize = 14.sp)
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    videos.forEach { video ->
                        val isHls = video.url.contains(".m3u8", ignoreCase = true)
                        val interaction = remember { MutableInteractionSource() }
                        val bg by animateColorAsState(
                            targetValue = AppColors.surfaceVariant,
                            animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                            label = "streamPickerBg",
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .mizukiPressFeedback(interaction, pressedScale = 0.98f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                                .squircleBackground(color = bg, cornerRadius = 14.dp)
                                .squircleClip(cornerRadius = 14.dp)
                                .hoverable(interaction)
                                .clickable(interactionSource = interaction, indication = null) { onSelect(video) }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    video.quality.ifBlank { "Auto" },
                                    color = AppColors.text,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                if (isHls) {
                                    Text(
                                        "HLS",
                                        color = AppColors.accent,
                                        fontSize = 12.sp,
                                        modifier = Modifier
                                            .padding(top = 6.dp)
                                            .squircleBackground(color = AppColors.accent.copy(alpha = 0.14f), cornerRadius = 8.dp)
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text("Play", color = AppColors.accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}
