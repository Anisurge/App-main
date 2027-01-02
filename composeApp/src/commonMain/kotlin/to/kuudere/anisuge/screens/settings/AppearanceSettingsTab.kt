package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.logo_txt
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Lucide
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.AppIconOption
import com.r3ap3redit.anisurgex.platform.AppIconOptions
import com.r3ap3redit.anisurgex.platform.AppIconVariant
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.theme.AppThemeId
import org.jetbrains.compose.resources.painterResource
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AppearanceTab(
    uiState: SettingsUiState,
    onFloatingBottomNavChange: (Boolean) -> Unit,
    onLiquidGlassBottomNavChange: (Boolean) -> Unit,
    onQuickActionMenuChange: (Boolean) -> Unit,
    onPreferRomajiAnimeTitlesChange: (Boolean) -> Unit,
    onShowFullAnimeTitlesChange: (Boolean) -> Unit,
    onThemeSelected: (AppThemeId) -> Unit,
    onOpenHomeLayout: () -> Unit,
    onCompactCardsChange: (Boolean) -> Unit,
    onShowScoreBadgesChange: (Boolean) -> Unit,
    onSeasonalEffectsChange: (Boolean) -> Unit,
    onHomeDesignChange: (String) -> Unit,
    showPageHeader: Boolean = false,
) {
    val strings = LocalAppStrings.current
    val reduceMotion = rememberSettingsReduceMotion()
    val design = uiState.homeDesign.ifBlank { "classic" }
    val homeDesigns = listOf(
        "classic" to "Classic",
        "expanded" to "Expanded",
        "minimalistic" to "Minimalistic",
        "neo" to "Neo",
    )
    val designCaption = when (design) {
        "expanded" -> "Large hero carousel with full details"
        "minimalistic" -> "Clean pager hero + sleek cards"
        "neo" -> "Premium banner, stats, and rich carousels"
        else -> "Standard hero carousel and traditional rows"
    }
    var cardIndex = 0

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val wide = maxWidth >= 720.dp
        val gap = 16.dp
        val cardMod = if (wide) Modifier.width((maxWidth - gap) / 2) else Modifier.fillMaxWidth()
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(0.dp),
            maxItemsInEachRow = if (wide) 2 else 1,
        ) {
        SettingCard(
            title = "Theme",
            description = "Dantotsu / ReDantotsu also apply matching layout style",
            modifier = cardMod.settingsCardEntrance(cardIndex++),
        ) {
            BoxWithConstraints(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                val gap = 8.dp
                val columns = if (maxWidth >= 520.dp) 2 else 1
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    ThemePresetGrid(
                        themes = AppThemeId.solidThemes,
                        selected = uiState.themeId,
                        columns = columns,
                        gap = gap,
                        onThemeSelected = onThemeSelected,
                    )
                }
            }
        }

        SettingCard(
            title = "Blend themes",
            description = "Two colors mixed into one theme, like Sunset red and gold",
            modifier = cardMod.settingsCardEntrance(cardIndex++),
        ) {
            BoxWithConstraints(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                val gap = 8.dp
                val columns = if (maxWidth >= 520.dp) 2 else 1
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    ThemePresetGrid(
                        themes = AppThemeId.blendThemes,
                        selected = uiState.themeId,
                        columns = columns,
                        gap = gap,
                        onThemeSelected = onThemeSelected,
                    )
                }
            }
        }

        if (AppIconVariant.isSupported()) {
            SettingCard(
                title = "App icon",
                description = "Applies to the launcher within a few seconds",
                modifier = cardMod.settingsCardEntrance(cardIndex++),
            ) {
                var iconChoice by remember { mutableStateOf(AppIconVariant.current()) }
                val options = AppIconOptions.all
                options.firstOrNull { it.id == iconChoice }?.let {
                    Text(it.label, color = AppColors.text, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp, bottom = 8.dp))
                }

                BoxWithConstraints(Modifier.fillMaxWidth().padding(bottom = 8.dp).selectableGroup()) {
                    val gap = 10.dp
                    val columns = ((maxWidth + gap) / (80.dp + gap)).toInt().coerceIn(2, 5)
                    val cellWidth = (maxWidth - gap * (columns - 1)) / columns
                    val previewSize = cellWidth.coerceAtMost(104.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                        options.chunked(columns).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(gap),
                            ) {
                                row.forEach { option ->
                                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                        AppIconSwatch(
                                            option = option,
                                            selected = iconChoice == option.id,
                                            previewSize = previewSize,
                                            onClick = {
                                                AppIconVariant.apply(option.id)
                                                iconChoice = option.id
                                            },
                                        )
                                    }
                                }
                                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
        }

        SettingCard(
            title = strings.animeTitlesDisplay,
            description = strings.animeTitlesDisplayDescription,
            modifier = cardMod.settingsCardEntrance(cardIndex++),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SettingsToggleRow(
                    title = strings.animeTitlesPreferJapanese,
                    checked = uiState.preferRomajiAnimeTitles,
                    onCheckedChange = onPreferRomajiAnimeTitlesChange,
                    caption = "Romaji / Japanese-style titles when available",
                )
                SettingsRowDivider()
                SettingsToggleRow(
                    title = strings.animeTitlesShowFull,
                    checked = uiState.showFullAnimeTitles,
                    onCheckedChange = onShowFullAnimeTitlesChange,
                    caption = strings.animeTitlesShowFullDescription,
                )
            }
        }

        SettingCard(
            title = "Home screen",
            description = "Layout and quick actions",
            modifier = cardMod.settingsCardEntrance(cardIndex++),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    homeDesigns.forEach { (value, label) ->
                        val selected = design == value
                        val chipInteraction = remember { MutableInteractionSource() }
                        val hovered by chipInteraction.collectIsHoveredAsState()
                        val chipBg by animateColorAsState(
                            targetValue = when {
                                selected -> AppColors.accent
                                hovered -> AppColors.surfaceVariant.copy(alpha = 0.9f)
                                else -> AppColors.surfaceVariant
                            },
                            animationSpec = SettingsMotion.colorSpec(reduceMotion),
                            label = "homeDesignChipBg",
                        )
                        val chipFg by animateColorAsState(
                            targetValue = if (selected) AppColors.onAccent else AppColors.text,
                            animationSpec = SettingsMotion.colorSpec(reduceMotion),
                            label = "homeDesignChipFg",
                        )
                        Text(
                            label,
                            color = chipFg,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .settingsPressFeedback(chipInteraction, pressedScale = 0.95f, hoveredScale = 1.02f)
                                .squircleBackground(color = chipBg, cornerRadius = 999.dp)
                                .squircleClip(cornerRadius = 999.dp)
                                .hoverable(chipInteraction)
                                .clickable(
                                    interactionSource = chipInteraction,
                                    indication = null,
                                    onClick = { onHomeDesignChange(value) },
                                )
                                .heightIn(min = 44.dp)
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
                Text(designCaption, color = AppColors.textMuted, fontSize = 12.sp, lineHeight = 16.sp)

                SettingsRowDivider()

                SettingsToggleRow(
                    title = "Quick action menu",
                    checked = uiState.quickActionMenu,
                    onCheckedChange = onQuickActionMenuChange,
                    caption = if (uiState.quickActionMenu) {
                        "Compact menu for Surge2Gether, downloads, and notifications"
                    } else {
                        "Separate toolbar buttons for downloads and Surge2Gether"
                    },
                )

                SettingsRowDivider()

                val layoutInteraction = remember { MutableInteractionSource() }
                val layoutHovered by layoutInteraction.collectIsHoveredAsState()
                val layoutRowBg by animateColorAsState(
                    targetValue = if (layoutHovered) AppColors.surfaceVariant.copy(alpha = 0.65f) else Color.Transparent,
                    animationSpec = SettingsMotion.colorSpec(reduceMotion),
                    label = "homeLayoutRowBg",
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .settingsPressFeedback(layoutInteraction, pressedScale = 0.99f, hoveredScale = 1.0f)
                        .squircleBackground(color = layoutRowBg, cornerRadius = 12.dp)
                        .squircleClip(cornerRadius = 12.dp)
                        .hoverable(layoutInteraction)
                        .clickable(
                            interactionSource = layoutInteraction,
                            indication = null,
                            onClick = onOpenHomeLayout,
                        )
                        .heightIn(min = 44.dp)
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            strings.homeLayout,
                            color = AppColors.text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            "Show, hide, and reorder home rows",
                            color = AppColors.textMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                    Icon(
                        Lucide.ChevronRight,
                        contentDescription = null,
                        tint = AppColors.text.copy(alpha = 0.45f),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        SettingCard(
            title = "Cards & badges",
            description = "Media cards in lists and rows",
            modifier = cardMod.settingsCardEntrance(cardIndex++),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SettingsToggleRow(
                    title = "Compact media cards",
                    checked = uiState.compactCards,
                    onCheckedChange = onCompactCardsChange,
                    caption = "Smaller rounded cards with corner score",
                )
                SettingsRowDivider()
                SettingsToggleRow(
                    title = "Score badges",
                    checked = uiState.showScoreBadges,
                    onCheckedChange = onShowScoreBadgesChange,
                    caption = "Show score on anime cards",
                )
                SettingsRowDivider()
                SettingsToggleRow(
                    title = "Seasonal effects",
                    checked = uiState.seasonalEffects,
                    onCheckedChange = onSeasonalEffectsChange,
                    caption = "Snow and holiday decorations in December",
                )
            }
        }

        SettingCard(
            title = strings.mobileNavigation,
            description = strings.mobileNavigationDescription,
            modifier = cardMod.settingsCardEntrance(cardIndex),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SettingsToggleRow(
                    title = strings.floatingBottomNavigation,
                    checked = uiState.floatingBottomNav,
                    onCheckedChange = onFloatingBottomNavChange,
                    caption = if (uiState.floatingBottomNav) {
                        strings.currentStyleFloatingPill
                    } else {
                        strings.currentStyleNormalBar
                    },
                )
                SettingsToggleRow(
                    title = strings.lightGlassBottomNavigation,
                    checked = uiState.liquidGlassBottomNav,
                    onCheckedChange = onLiquidGlassBottomNavChange,
                    caption = strings.lightGlassBottomNavigationDescription,
                )
            }
        }
        }
    }
}

@Composable
private fun ThemePresetGrid(
    themes: List<AppThemeId>,
    selected: AppThemeId,
    columns: Int,
    gap: Dp,
    onThemeSelected: (AppThemeId) -> Unit,
) {
    themes.chunked(columns).forEach { row ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            row.forEach { theme ->
                ThemePresetTile(
                    theme = theme,
                    selected = selected == theme,
                    onClick = { onThemeSelected(theme) },
                    modifier = Modifier.weight(1f),
                )
            }
            repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun ThemePresetTile(
    theme: AppThemeId,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val tileBg by animateColorAsState(
        targetValue = when {
            selected -> AppColors.accent.copy(alpha = 0.20f)
            hovered -> AppColors.surfaceVariant
            else -> AppColors.surfaceVariant.copy(alpha = 0.62f)
        },
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "themeTileBg",
    )
    Row(
        modifier = modifier
            .settingsPressFeedback(interaction, pressedScale = 0.97f, hoveredScale = 1.015f)
            .squircleBackground(color = tileBg, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .hoverable(interaction)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .heightIn(min = 44.dp)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(themePreviewBrush(theme))
                .border(1.dp, Color.Black.copy(alpha = 0.18f), CircleShape),
        )
        Column(Modifier.weight(1f)) {
            Text(
                theme.label,
                color = AppColors.text,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                theme.description,
                color = AppColors.textMuted,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (selected) {
            Icon(Lucide.Check, contentDescription = null, tint = AppColors.accent, modifier = Modifier.size(16.dp))
        }
    }
}

private fun themePreviewBrush(theme: AppThemeId): Brush {
    val start = when (theme) {
        AppThemeId.Default -> AppColors.text
        AppThemeId.Amoled -> AppColors.surfaceVariant
        else -> theme.preview
    }
    val end = theme.previewEnd ?: start
    return Brush.horizontalGradient(listOf(start, end))
}

@Composable
private fun AppIconSwatch(
    option: AppIconOption,
    selected: Boolean,
    previewSize: Dp,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val ringColor = if (selected) AppColors.accent else Color.Transparent
    Box(
        modifier = Modifier
            .size(previewSize)
            .settingsPressFeedback(interaction, pressedScale = 0.94f, hoveredScale = 1.03f)
            .squircleBackground(color = ringColor, cornerRadius = 18.dp)
            .squircleClip(cornerRadius = 18.dp)
            .padding(if (selected) 2.5.dp else 0.dp)
            .squircleBackground(color = option.swatch ?: AppColors.surfaceVariant, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .hoverable(interaction)
            .selectable(
                selected = selected,
                interactionSource = interaction,
                indication = null,
                role = Role.RadioButton,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painterResource(option.preview ?: Res.drawable.logo_txt),
            contentDescription = option.label,
            contentScale = if (option.preview != null) ContentScale.Crop else ContentScale.Fit,
            modifier = Modifier.fillMaxSize(if (option.preview != null) 1f else 0.68f),
        )
    }
}
