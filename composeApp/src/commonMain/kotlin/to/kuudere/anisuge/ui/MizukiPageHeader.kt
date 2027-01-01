package com.r3ap3redit.anisurgex.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Lucide
import com.r3ap3redit.anisurgex.platform.isAndroidTvPlatform
import com.r3ap3redit.anisurgex.theme.AppColors
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

/** Shared Mizuki header for secondary list pages: glass back button, large title, optional subtitle/actions. */
@Composable
fun MizukiPageHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    endPadding: Dp = 16.dp,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val backInteraction = remember { MutableInteractionSource() }
    val backHovered by backInteraction.collectIsHoveredAsState()
    val backBg by animateColorAsState(
        targetValue = if (backHovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "mizukiHeaderBackBg",
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 16.dp, end = endPadding, top = 10.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier
                .size(44.dp)
                .mizukiPressFeedback(backInteraction, pressedScale = 0.94f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                .squircleBackground(color = backBg, cornerRadius = 14.dp)
                .squircleClip(cornerRadius = 14.dp)
                .hoverable(backInteraction)
                .then(
                    if (isAndroidTvPlatform) {
                        Modifier.tvFocusableClick(
                            shape = MizukiSquircleShape(14.dp),
                            interactionSource = backInteraction,
                            onClick = onBack,
                        )
                    } else {
                        Modifier.clickable(interactionSource = backInteraction, indication = null, onClick = onBack)
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Lucide.ArrowLeft,
                contentDescription = "Back",
                tint = AppColors.text,
                modifier = Modifier.size(19.dp),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = AppColors.text,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.6).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, color = AppColors.textMuted, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        actions()
    }
}
