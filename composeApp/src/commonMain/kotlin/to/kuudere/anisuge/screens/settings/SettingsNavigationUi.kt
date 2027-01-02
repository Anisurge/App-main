package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Sparkles
import com.r3ap3redit.anisurgex.theme.AppColors
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

data class SettingsNavItem(
    val tab: SettingsTab,
    val label: String,
    val icon: ImageVector,
    /** Berries tab uses the Beli mark (฿) instead of [icon]. */
    val useBeliIcon: Boolean = false,
    val accent: Color = Color.Unspecified,
    val subtitle: String = "",
) {
    val iconColor: Color
        get() = if (accent != Color.Unspecified) accent else AppColors.accent
    val detailSubtitle: String
        get() = subtitle
}

@Composable
internal fun SettingsComingSoon(modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Column(
            Modifier
                .fillMaxSize()
                .blur(18.dp)
                .graphicsLayer { alpha = 0.48f }
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            repeat(3) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 20.dp)
                        .squircleClip(cornerRadius = 20.dp)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Spacer(
                        Modifier
                            .fillMaxWidth(0.35f)
                            .height(12.dp)
                            .squircleBackground(color = AppColors.text.copy(alpha = 0.16f), cornerRadius = 8.dp)
                            .squircleClip(cornerRadius = 8.dp),
                    )
                    Spacer(
                        Modifier
                            .fillMaxWidth(0.78f)
                            .height(10.dp)
                            .squircleBackground(color = AppColors.text.copy(alpha = 0.10f), cornerRadius = 8.dp)
                            .squircleClip(cornerRadius = 8.dp),
                    )
                    Spacer(
                        Modifier
                            .fillMaxWidth(0.56f)
                            .height(10.dp)
                            .squircleBackground(color = AppColors.text.copy(alpha = 0.08f), cornerRadius = 8.dp)
                            .squircleClip(cornerRadius = 8.dp),
                    )
                }
            }
        }
        Column(
            Modifier
                .fillMaxSize()
                .background(AppColors.background.copy(alpha = 0.52f)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Row(
                modifier = Modifier
                    .squircleBackground(color = AppColors.surface.copy(alpha = 0.94f), cornerRadius = 16.dp)
                    .squircleClip(cornerRadius = 16.dp)
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Lucide.Sparkles,
                    contentDescription = null,
                    tint = AppColors.accent,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Coming Soon",
                    color = AppColors.text,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
            Text(
                text = "Community posts and leaderboards are still in progress.",
                color = AppColors.textMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 10.dp, start = 24.dp, end = 24.dp),
            )
        }
    }
}
