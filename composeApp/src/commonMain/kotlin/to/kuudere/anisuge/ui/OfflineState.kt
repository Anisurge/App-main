package com.r3ap3redit.anisurgex.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.WifiOff
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.isAndroidTvPlatform
import com.r3ap3redit.anisurgex.theme.AppColors
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
fun OfflineState(
    onRetry: () -> Unit,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier.fillMaxSize()
) {
    val strings = LocalAppStrings.current
    val reduceMotion = rememberMizukiReduceMotion()
    val retryInteraction = remember { MutableInteractionSource() }
    val retryBg by animateColorAsState(
        targetValue = if (isLoading) AppColors.accent.copy(alpha = 0.7f) else AppColors.accent,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "offlineRetryBg",
    )
    val retryFg by animateColorAsState(
        targetValue = if (isLoading) AppColors.onAccent.copy(alpha = 0.5f) else AppColors.onAccent,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "offlineRetryFg",
    )
    Box(
        modifier = modifier
            .background(AppColors.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(horizontal = 40.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .squircleBackground(color = AppColors.text.copy(alpha = 0.05f), cornerRadius = 24.dp)
                    .squircleClip(cornerRadius = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Lucide.WifiOff,
                    contentDescription = null,
                    tint = AppColors.textMuted,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = strings.noInternetConnection,
                color = AppColors.text,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Text(
                text = strings.offlineDescription,
                color = AppColors.textMuted,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .mizukiPressFeedback(retryInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                    .squircleBackground(color = retryBg, cornerRadius = 14.dp)
                    .squircleClip(cornerRadius = 14.dp)
                    .hoverable(retryInteraction)
                    .then(
                        if (isAndroidTvPlatform) {
                            Modifier.tvFocusableClick(
                                enabled = !isLoading,
                                shape = MizukiSquircleShape(14.dp),
                                interactionSource = retryInteraction,
                                onClick = onRetry,
                            )
                        } else {
                            Modifier.clickable(
                                enabled = !isLoading,
                                interactionSource = retryInteraction,
                                indication = null,
                                onClick = onRetry,
                            )
                        },
                    )
                    .heightIn(min = 44.dp)
                    .padding(horizontal = 32.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = retryFg.copy(alpha = 0.6f),
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(strings.retrying, color = retryFg, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                } else {
                    Text(strings.retry, color = retryFg, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                }
            }
        }
    }
}
