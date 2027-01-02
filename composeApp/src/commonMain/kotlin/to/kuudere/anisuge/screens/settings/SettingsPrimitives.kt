package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Slider
import com.r3ap3redit.anisurgex.ui.SliderDefaults
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Lucide
import com.r3ap3redit.anisurgex.screens.home.LocalNavDockLayout
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.MizukiSpace
import com.r3ap3redit.anisurgex.ui.mizukiHairlineColor
import com.r3ap3redit.anisurgex.ui.mizukiSheenBrush
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.squircle.SquircleDefaults
import top.yukonga.miuix.kmp.squircle.addSquircleRect
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

// ── Theme-driven Settings color & metric aliases (kept for extracted tabs) ───
internal val BG_CARD: Color get() = AppColors.surface
internal val BG_HOVER: Color get() = AppColors.surfaceVariant
internal val BORDER: Color get() = AppColors.border
internal val MUTED: Color get() = AppColors.textMuted
internal val TEXT: Color get() = AppColors.text
internal val SETTINGS_CARD_R = 22.dp
internal val SETTINGS_ICON_R = 14.dp
internal val SETTINGS_GROUP: Color
    get() = if (AppColors.background == Color.Black) AppColors.background else AppColors.surface
internal val SETTINGS_GROUP_BORDER: Color
    get() = if (AppColors.background == Color.Black) AppColors.text.copy(alpha = 0.20f) else AppColors.border

/** Material3 `shape` stand-in that draws the same Miuix squircle path as [squircleClip]. */
internal data class SettingsSquircleShape(val cornerRadius: Dp) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val radius = with(density) { cornerRadius.toPx() }
            .coerceAtMost(minOf(size.width, size.height) / 2f)
        val path = Path().apply {
            addSquircleRect(
                width = size.width,
                height = size.height,
                cornerRadius = radius,
                extension = SquircleDefaults.Extension,
                squircleEnabled = true,
            )
        }
        return Outline.Generic(path)
    }
}

/** Material3 shape tokens aligned to Mizuki radii (fields, dialogs, pills). */
internal val SettingsFieldShape = SettingsSquircleShape(MizukiShape.MediaRadius)
internal val SettingsButtonShape = SettingsSquircleShape(MizukiShape.ControlRadius)
internal val SettingsDialogShape = SettingsSquircleShape(MizukiShape.SheetRadius)
internal val SettingsPillShape = SettingsSquircleShape(999.dp)
internal val SettingsBackSize = 44.dp

/**
 * Bottom pad so the last settings row clears the dock. When the dock is hidden
 * (phone detail stack), also reserve the system navigation / gesture inset.
 */
@Composable
internal fun settingsBottomClearance(): Dp {
    val dock = LocalNavDockLayout.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return if (!dock.navVisible) dock.contentClearance + navBottom else dock.contentClearance
}

@Composable
internal fun SettingsBackButton(
    onClick: () -> Unit,
    contentDescription: String = "Back",
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val backInteraction = remember { MutableInteractionSource() }
    val backHovered by backInteraction.collectIsHoveredAsState()
    val backBg by animateColorAsState(
        targetValue = if (backHovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "settingsBackBg",
    )
    Box(
        modifier = modifier
            .size(SettingsBackSize)
            .settingsPressFeedback(
                interactionSource = backInteraction,
                pressedScale = 0.94f,
                hoveredScale = 1.04f,
                reduceMotion = reduceMotion,
            )
            .squircleBackground(color = backBg, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .hoverable(backInteraction)
            .clickable(
                interactionSource = backInteraction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Lucide.ArrowLeft,
            contentDescription = contentDescription,
            tint = AppColors.text,
            modifier = Modifier.size(18.dp),
        )
    }
}

// ── Dock Frost tokens (shared with W2gDesign.kt & ProfileDashboardUi.kt) ─────
internal val DockFrostCardBrush: Brush
    get() = Brush.verticalGradient(listOf(AppColors.surface, AppColors.surface))

internal val DockFrostBorderBrush: Brush
    get() = Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))

/**
 * Borderless Dark Cinema page header: flat tinted Miuix squircle icon tile + crisp title stack.
 */
@Composable
internal fun SettingsPageHeader(
    title: String,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    icon: ImageVector? = null,
    iconColor: Color? = null,
    modifier: Modifier = Modifier,
) {
    val tint = iconColor ?: AppColors.accent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier.weight(1f).padding(end = if (trailing != null) 12.dp else 0.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (onBack != null) {
                SettingsBackButton(onClick = onBack, contentDescription = "Back")
            }
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .squircleBackground(color = tint.copy(alpha = 0.16f), cornerRadius = 14.dp)
                        .squircleClip(cornerRadius = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = AppColors.text,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = AppColors.textMuted,
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }
        trailing?.invoke()
    }
}

/**
 * Inline mobile detail header pinned at the top of pushed settings screens.
 */
@Composable
internal fun IosPageHeader(
    title: String,
    subtitle: String = "",
    icon: ImageVector? = null,
    useBeliIcon: Boolean = false,
    iconColor: Color = AppColors.accent,
    onBack: () -> Unit,
    trailingContent: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AppColors.background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SettingsBackButton(onClick = onBack, contentDescription = "Back to settings")

                if (icon != null || useBeliIcon) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .squircleBackground(color = iconColor.copy(alpha = 0.16f), cornerRadius = 10.dp)
                            .squircleClip(cornerRadius = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (useBeliIcon) {
                            Text(
                                "฿",
                                color = iconColor,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        } else if (icon != null) {
                            Icon(
                                icon,
                                contentDescription = null,
                                tint = iconColor,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = title,
                        color = AppColors.text,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.3).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            color = AppColors.textMuted,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 1.dp),
                        )
                    }
                }
            }

            if (trailingContent != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(start = 8.dp),
                ) {
                    trailingContent()
                }
            }
        }

        SettingsRowDivider()
    }
}

/**
 * Borderless Miuix squircle segment control with sliding spring indicator and color crossfade.
 */
@Composable
internal fun SettingsSegmentControl(
    options: List<Pair<String, String>>,
    selectedKey: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = AppColors.accent,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val selectedIndex = options.indexOfFirst { it.first == selectedKey }.coerceAtLeast(0)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .padding(4.dp),
    ) {
        val count = options.size.coerceAtLeast(1)
        val segmentWidth = maxWidth / count
        val indicatorOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIndex,
            animationSpec = SettingsMotion.dpSpring(reduceMotion),
            label = "settingsSegmentSlide",
        )
        Box(
            Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .squircleBackground(color = activeColor, cornerRadius = 11.dp)
                .squircleClip(cornerRadius = 11.dp),
        )
        Row(Modifier.fillMaxSize()) {
            options.forEach { (key, label) ->
                val selected = key == selectedKey
                val interaction = remember(key) { MutableInteractionSource() }
                val labelColor by animateColorAsState(
                    targetValue = if (selected) AppColors.onAccent else AppColors.text.copy(alpha = 0.78f),
                    animationSpec = SettingsMotion.colorSpec(reduceMotion),
                    label = "settingsSegmentText",
                )
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .settingsPressFeedback(
                            interactionSource = interaction,
                            pressedScale = 0.97f,
                            hoveredScale = 1.0f,
                            reduceMotion = reduceMotion,
                        )
                        .squircleClip(cornerRadius = 11.dp)
                        .hoverable(interaction)
                        .clickable(interactionSource = interaction, indication = null) { onSelect(key) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = labelColor,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** Colored squircle icon badge used across settings navigation and rows. */
@Composable
internal fun SettingsIconBadge(
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    iconSize: Dp = 18.dp,
    useBeli: Boolean = false,
) {
    Box(
        modifier = modifier
            .size(size)
            .squircleBackground(color = color, cornerRadius = SETTINGS_ICON_R)
            .squircleClip(cornerRadius = SETTINGS_ICON_R),
        contentAlignment = Alignment.Center,
    ) {
        if (useBeli) {
            BerryIcon(size = iconSize, color = AppColors.text)
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = AppColors.text,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

@Composable
internal fun SkeuoSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    activeColor: Color = AppColors.accent,
) {
    MiuixSwitch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
    )
}

@Composable
internal fun SkeuoSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    activeColor: Color = AppColors.accent,
    enabled: Boolean = true,
) {
    Slider(
        value = value.coerceIn(valueRange.start, valueRange.endInclusive),
        onValueChange = onValueChange,
        valueRange = valueRange,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp),
        colors = SliderDefaults.colors(
            thumbColor = AppColors.text,
            activeTrackColor = activeColor,
            inactiveTrackColor = AppColors.surfaceVariant,
            disabledThumbColor = AppColors.text.copy(alpha = 0.35f),
            disabledActiveTrackColor = activeColor.copy(alpha = 0.35f),
            disabledInactiveTrackColor = AppColors.surfaceVariant.copy(alpha = 0.5f),
        ),
    )
}

@Composable
internal fun SkeuoPresetChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    activeColor: Color = AppColors.accent,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val isHovered by inter.collectIsHoveredAsState()
    val bgColor by animateColorAsState(
        targetValue = when {
            active -> activeColor.copy(alpha = 0.22f)
            isHovered -> AppColors.surfaceVariant
            else -> AppColors.text.copy(alpha = 0.06f)
        },
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "skeuoPresetChipBg",
    )
    val labelColor by animateColorAsState(
        targetValue = when {
            active -> activeColor
            isHovered -> AppColors.text
            else -> AppColors.textMuted
        },
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "skeuoPresetChipText",
    )

    Box(
        modifier = modifier
            .settingsPressFeedback(
                interactionSource = inter,
                pressedScale = 0.95f,
                hoveredScale = 1.02f,
                reduceMotion = reduceMotion,
            )
            .squircleBackground(color = bgColor, cornerRadius = MizukiShape.ControlRadius)
            .squircleClip(cornerRadius = MizukiShape.ControlRadius)
            .hoverable(inter)
            .clickable(interactionSource = inter, indication = null, onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = labelColor,
            fontSize = 12.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            letterSpacing = (-0.1).sp,
        )
    }
}

@Composable
internal fun SettingCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    entranceIndex: Int? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val containerModifier = if (entranceIndex != null) {
        modifier.settingsCardEntrance(index = entranceIndex)
    } else {
        modifier
    }
    Column(modifier = containerModifier.padding(bottom = 22.dp)) {
        Column(modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 9.dp)) {
            Text(
                text = title.uppercase(),
                color = AppColors.textMuted,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.85.sp,
            )
            if (description.isNotBlank()) {
                Text(
                    text = description,
                    color = AppColors.textDim,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(mizukiSheenBrush(AppColors.surface, topLift = 0.032f), SettingsSquircleShape(MizukiShape.CardRadius))
                .squircleClip(cornerRadius = MizukiShape.CardRadius)
                .border(1.dp, mizukiHairlineColor(0.085f), SettingsSquircleShape(MizukiShape.CardRadius))
                .padding(horizontal = MizukiSpace.lg, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            content()
        }
    }
}

/** Hairline separator between rows inside a [SettingCard] group. */
@Composable
internal fun SettingsRowDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(0.5.dp)
            .background(
                if (AppColors.isDark) AppColors.text.copy(alpha = 0.11f)
                else Color.Black.copy(alpha = 0.10f),
            ),
    )
}

/**
 * Settings list row: title (+ optional caption) on the left, Miuix switch on the right.
 */
@Composable
internal fun SettingsToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    caption: String? = null,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    iconColor: Color = AppColors.accent,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val isHovered by inter.collectIsHoveredAsState()
    val rowBg by animateColorAsState(
        targetValue = if (isHovered && enabled) AppColors.surfaceVariant.copy(alpha = 0.55f) else Color.Transparent,
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "settingsToggleRowBg",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (enabled) {
                    Modifier.settingsPressFeedback(
                        interactionSource = inter,
                        pressedScale = 0.99f,
                        hoveredScale = 1f,
                        reduceMotion = reduceMotion,
                    )
                } else {
                    Modifier
                },
            )
            .squircleBackground(color = rowBg, cornerRadius = 12.dp)
            .squircleClip(cornerRadius = 12.dp)
            .hoverable(inter, enabled = enabled)
            .clickable(enabled = enabled, interactionSource = inter, indication = null) { onCheckedChange(!checked) }
            .heightIn(min = 44.dp)
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) SettingsIosGlyph(icon, iconColor)
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (enabled) AppColors.text else AppColors.textMuted.copy(alpha = 0.55f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 20.sp,
            )
            if (!caption.isNullOrBlank()) {
                Text(
                    text = caption,
                    color = AppColors.textMuted,
                    fontSize = 12.5.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 1.dp),
                )
            }
        }
        MiuixSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

/** Tinted Miuix squircle icon glyph used on settings rows. */
@Composable
internal fun SettingsIosGlyph(icon: ImageVector, color: Color) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .squircleBackground(color = color.copy(alpha = 0.16f), cornerRadius = 11.dp)
            .squircleClip(cornerRadius = 11.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(17.dp),
        )
    }
}

/**
 * Settings inline row: colored squircle icon glyph, title (+ optional caption),
 * and custom trailing control (e.g. segmented pill, dropdown, badge, or button).
 */
@Composable
internal fun SettingsInlineRow(
    title: String,
    caption: String? = null,
    icon: ImageVector? = null,
    iconColor: Color = AppColors.accent,
    modifier: Modifier = Modifier,
    trailingContent: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val stacked = maxWidth < 520.dp
        val labels: @Composable () -> Unit = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (icon != null) SettingsIosGlyph(icon, iconColor)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = AppColors.text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 20.sp,
                    )
                    if (!caption.isNullOrBlank()) {
                        Text(
                            text = caption,
                            color = AppColors.textMuted,
                            fontSize = 12.5.sp,
                            lineHeight = 16.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 1.dp),
                        )
                    }
                }
            }
        }
        if (stacked) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                labels()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = if (icon != null) 46.dp else 0.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    trailingContent()
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .padding(vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) { labels() }
                Box(contentAlignment = Alignment.CenterEnd) {
                    trailingContent()
                }
            }
        }
    }
}

@Composable
internal fun SettingsAdaptiveColumns(
    breakpoint: Dp = 700.dp,
    gap: Dp = 16.dp,
    left: @Composable ColumnScope.() -> Unit,
    right: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= breakpoint) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(gap),
                    content = left,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(gap),
                    content = right,
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(gap),
            ) {
                left()
                right()
            }
        }
    }
}

@Composable
internal fun SettingToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    enabled: Boolean = true,
) {
    SettingsToggleRow(
        title = label,
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
    )
}
