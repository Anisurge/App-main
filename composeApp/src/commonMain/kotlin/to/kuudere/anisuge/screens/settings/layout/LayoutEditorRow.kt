package com.r3ap3redit.anisurgex.screens.settings.layout

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.ChevronUp
import com.composables.icons.lucide.GripVertical
import com.composables.icons.lucide.Lucide
import com.r3ap3redit.anisurgex.data.models.LayoutRow
import com.r3ap3redit.anisurgex.data.models.RowId
import com.r3ap3redit.anisurgex.i18n.AppStrings
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.screens.settings.SettingsMotion
import com.r3ap3redit.anisurgex.screens.settings.SkeuoSwitch
import com.r3ap3redit.anisurgex.screens.settings.rememberSettingsReduceMotion
import com.r3ap3redit.anisurgex.screens.settings.settingsCardEntrance
import com.r3ap3redit.anisurgex.screens.settings.settingsPressFeedback
import com.r3ap3redit.anisurgex.theme.AppColors
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
fun LayoutEditorRow(
    row: LayoutRow,
    index: Int,
    total: Int,
    onToggle: (Boolean) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDragEnd: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val title = strings.layoutRowTitle(row.id)
    val visibility = if (row.visible) strings.visibleLabel else strings.hiddenLabel
    var dragY by remember { mutableStateOf(0f) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .settingsCardEntrance(index)
            .squircleBackground(color = AppColors.surface, cornerRadius = 18.dp)
            .squircleClip(cornerRadius = 18.dp)
            .semantics {
                stateDescription = "$title, ${index + 1} of $total, ${if (row.visible) strings.shownLabel else strings.hiddenLabel}"
            }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            Lucide.GripVertical,
            contentDescription = null,
            tint = AppColors.textMuted,
            modifier = Modifier
                .size(20.dp)
                .pointerInput(row.id, index) {
                    detectDragGestures(
                        onDrag = { _, amount -> dragY += amount.y },
                        onDragEnd = {
                            onDragEnd(dragY)
                            dragY = 0f
                        },
                        onDragCancel = { dragY = 0f },
                    )
                },
        )
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = AppColors.text,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(visibility, color = AppColors.textMuted, fontSize = 12.sp)
        }
        SkeuoSwitch(
            checked = row.visible,
            onCheckedChange = onToggle,
        )
        LayoutRowMoveButton(
            icon = Lucide.ChevronUp,
            contentDescription = strings.moveUp,
            enabled = index > 0,
            onClick = onMoveUp,
        )
        LayoutRowMoveButton(
            icon = Lucide.ChevronDown,
            contentDescription = strings.moveDown,
            enabled = index < total - 1,
            onClick = onMoveDown,
        )
    }
}

@Composable
private fun LayoutRowMoveButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = if (hovered && enabled) AppColors.surfaceVariant else AppColors.surfaceVariant.copy(alpha = 0.55f),
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "layoutMoveBtnBg",
    )
    Box(
        modifier = Modifier
            .size(44.dp)
            .then(if (enabled) Modifier.settingsPressFeedback(inter, 0.92f, 1.04f) else Modifier)
            .clip(CircleShape)
            .background(bg)
            .hoverable(inter, enabled = enabled)
            .clickable(enabled = enabled, interactionSource = inter, indication = null, onClick = onClick)
            .semantics { if (!enabled) disabled() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) AppColors.text else AppColors.textDim,
            modifier = Modifier.size(18.dp),
        )
    }
}

fun AppStrings.layoutRowTitle(id: RowId): String = when (id) {
    RowId.CONTINUE_WATCHING -> continueWatchingTitle
    RowId.LATEST_EPISODES -> latestEpisodesTitle
    RowId.TRENDING_WEEK -> trendingWeekTitle
    RowId.NEW_SEASONS -> newSeasonsTitle
    RowId.NEW_ON_APP -> newOnAppTitle
    RowId.RECOMMENDED -> recommendedTitle
    RowId.UPCOMING -> upcomingTitle
    RowId.HIDDEN_GEMS -> hiddenGemsTitle
} ?: id.storageId
