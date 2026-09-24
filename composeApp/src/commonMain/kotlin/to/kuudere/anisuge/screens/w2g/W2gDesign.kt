package com.r3ap3redit.anisurgex.screens.w2g

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.platform.isDesktopPlatform
import com.r3ap3redit.anisurgex.screens.settings.DockFrostBorderBrush
import com.r3ap3redit.anisurgex.screens.settings.DockFrostCardBrush
import com.r3ap3redit.anisurgex.screens.settings.SettingsRowDivider
import com.r3ap3redit.anisurgex.screens.watch.MizukiPlayerTokens
import com.r3ap3redit.anisurgex.screens.watch.mizukiGlass
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.ProfileAvatar

/*
 * Surge2Gether · shared UI vocabulary
 *
 * Deliberately built on the app's existing design language rather than a new one:
 *  - colours resolve through AppColors so every theme (Amoled, Purple, Ocean, Light…) works
 *  - containers use the Dock Frost glass card from SettingsScreen
 *  - player/sheet chrome uses mizukiGlass + MizukiSheetHeader + MizukiSegmentedSelector
 *  - typography follows the app scale: 18-21sp Bold headers, 14sp SemiBold rows,
 *    13sp body, 12sp captions, 11sp meta
 */

// ── Theme-driven colour roles ─────────────────────────────────────────────────────
internal val W2Text: Color get() = AppColors.text
internal val W2Muted: Color get() = AppColors.textMuted
internal val W2Dim: Color get() = AppColors.textDim
internal val W2Accent: Color get() = AppColors.accent
internal val W2OnAccent: Color get() = AppColors.onAccent
internal val W2Border: Color get() = AppColors.border
internal val W2Surface: Color get() = AppColors.surface
internal val W2SurfaceHi: Color get() = AppColors.surfaceVariant
internal val W2Error: Color get() = AppColors.error

/** Glass fills, matching the app's `Color.White.copy(alpha = …)` chrome idiom. */
internal val W2Glass: Color get() = if (AppColors.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
internal val W2GlassStrong: Color get() = if (AppColors.isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.09f)
internal val W2GlassBorder: Color get() = if (AppColors.isDark) Color.White.copy(alpha = 0.16f) else AppColors.border
internal val W2OnGlass: Color get() = AppColors.text

/** Semantic status colours stay literal — same convention as PlaybackStatusPill / Badges. */
internal val W2Live = Color(0xFF22C55E)
internal val W2Host = Color(0xFFF97316)

// ── Shapes & metrics ──────────────────────────────────────────────────────────────
internal val W2CardShape = RoundedCornerShape(18.dp)
internal val W2FieldShape = RoundedCornerShape(10.dp)
internal val W2PillShape = RoundedCornerShape(999.dp)
internal val W2BadgeShape = RoundedCornerShape(8.dp)
internal val W2ContentMax = 740.dp

/** Dock Frost glass card — the app's standard grouped container. */
@Composable
internal fun W2gCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    shape: RoundedCornerShape = W2CardShape,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.50f),
                spotColor = Color.Black.copy(alpha = 0.75f),
            )
            .clip(shape)
            .background(DockFrostCardBrush)
            .border(1.dp, DockFrostBorderBrush, shape)
            .padding(padding),
        content = content,
    )
}

/** Section header: accent glyph + 13sp SemiBold label, same as the settings tabs. */
@Composable
internal fun W2gSectionHeader(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, contentDescription = null, tint = W2Accent, modifier = Modifier.size(16.dp))
        Text(
            title,
            color = W2Text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.1).sp,
            modifier = Modifier.weight(1f),
        )
        trailing?.invoke()
    }
}

/** 32dp tinted icon badge used at the leading edge of rows. */
@Composable
internal fun W2gIconBadge(
    icon: ImageVector,
    color: Color = W2Accent,
    size: Dp = 32.dp,
    iconSize: Dp = 17.dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(W2BadgeShape)
            .background(color.copy(alpha = 0.14f))
            .border(0.8.dp, color.copy(alpha = 0.28f), W2BadgeShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(iconSize))
    }
}

/** Standard row inside a [W2gCard]: badge · title/subtitle · trailing. */
@Composable
internal fun W2gRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconColor: Color = W2Accent,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    titleColor: Color = W2Text,
    showChevron: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .let {
                if (onClick != null) it.clip(W2FieldShape).clickable(interaction, null, onClick = onClick) else it
            }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when {
            leading != null -> {
                leading()
                Spacer(Modifier.width(12.dp))
            }
            icon != null -> {
                W2gIconBadge(icon, iconColor)
                Spacer(Modifier.width(12.dp))
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = titleColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    color = W2Muted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(10.dp))
            trailing()
        }
        if (showChevron) {
            Spacer(Modifier.width(6.dp))
            Icon(
                W2gIcons.ChevronRight,
                contentDescription = null,
                tint = W2Dim,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/** Hairline divider between rows — reuses the settings divider for pixel parity. */
@Composable
internal fun W2gRowDivider(modifier: Modifier = Modifier) = SettingsRowDivider(modifier)

/** Primary CTA: accent filled, 48dp, radius 10, 15sp SemiBold. */
@Composable
internal fun W2gPrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null,
    height: Dp = 48.dp,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.height(height),
        shape = W2FieldShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = W2Accent,
            contentColor = W2OnAccent,
            disabledContainerColor = W2Accent.copy(alpha = 0.35f),
            disabledContentColor = W2OnAccent.copy(alpha = 0.55f),
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = W2OnAccent,
            )
        } else {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                label,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Secondary: outlined, 44dp, 13sp Medium, accent glyph. */
@Composable
internal fun W2gSecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    height: Dp = 44.dp,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(height),
        shape = W2FieldShape,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = W2Text,
            disabledContentColor = W2Dim,
        ),
        border = BorderStroke(1.dp, W2Border),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = W2Accent)
            Spacer(Modifier.width(6.dp))
        }
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false)
    }
}

/** Destructive: outlined error. */
@Composable
internal fun W2gDangerButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.height(48.dp),
        shape = W2FieldShape,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = W2Error,
            disabledContentColor = W2Error.copy(alpha = 0.4f),
        ),
        border = BorderStroke(
            1.dp,
            if (enabled) W2Error.copy(alpha = 0.55f) else W2Error.copy(alpha = 0.2f),
        ),
    ) {
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = W2Error)
            Spacer(Modifier.width(8.dp))
        }
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
    }
}

/** Frosted circular icon button — the app's chrome control (38dp bar, 36dp action). */
@Composable
internal fun W2gGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    iconSize: Dp = 18.dp,
    active: Boolean = false,
    tint: Color = W2OnGlass,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.55f),
        label = "w2gIconScale",
    )
    val bg = when {
        active -> W2Accent.copy(alpha = 0.18f)
        pressed || hovered -> W2GlassStrong
        else -> W2Glass
    }
    val borderColor = if (active) W2Accent.copy(alpha = 0.45f) else W2GlassBorder

    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .size(size)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, borderColor, CircleShape)
            .hoverable(interaction),
        interactionSource = interaction,
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            tint = if (active) W2Accent else tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

/** Glass top bar used by secondary screens (Continue Watching pattern). */
@Composable
internal fun W2gGlassTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    applyStatusBarPadding: Boolean = true,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val wide = isDesktopPlatform
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        AppColors.surface.copy(alpha = 0.92f),
                        AppColors.surface.copy(alpha = 0.70f),
                    ),
                ),
            )
            .let { if (applyStatusBarPadding) it.statusBarsPadding() else it }
            .padding(
                start = if (wide) 32.dp else 16.dp,
                end = if (wide) 96.dp else 16.dp,
                top = 10.dp,
                bottom = 10.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            W2gGlassIconButton(
                icon = W2gIcons.Back,
                contentDescription = "Back",
                onClick = onBack,
                size = 38.dp,
            )
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = W2Text,
                fontSize = if (wide) 21.sp else 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    color = W2Muted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (actions != null) {
            Spacer(Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                content = actions,
            )
        }
    }
}

/** Status pill: 6dp dot + 11sp Medium label, glass fill. */
@Composable
internal fun W2gStatusPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    pulse: Boolean = false,
    showDot: Boolean = true,
) {
    val dotAlpha = if (pulse) {
        val transition = rememberInfiniteTransition(label = "w2gPulse")
        transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "w2gPulseAlpha",
        ).value
    } else 1f

    Row(
        modifier = modifier
            .clip(W2PillShape)
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.32f), W2PillShape)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (showDot) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(color.copy(alpha = dotAlpha)))
        }
        Text(text, color = color, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

/** Neutral meta pill (counts, codes). */
@Composable
internal fun W2gMetaPill(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Row(
        modifier = modifier
            .clip(W2PillShape)
            .background(W2Glass)
            .border(1.dp, W2GlassBorder, W2PillShape)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) Icon(icon, null, tint = W2Muted, modifier = Modifier.size(12.dp))
        Text(text, color = W2Muted, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

/** Search field: pill OutlinedTextField with Mizuki glass colours. */
@Composable
internal fun W2gSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.heightIn(min = 48.dp),
        placeholder = { Text(placeholder, color = W2Dim, fontSize = 13.sp) },
        leadingIcon = {
            Icon(W2gIcons.Search, null, tint = W2Muted, modifier = Modifier.size(18.dp))
        },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(W2gIcons.Clear, "Clear", tint = W2Muted, modifier = Modifier.size(18.dp))
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MizukiPlayerTokens.BorderBright,
            unfocusedBorderColor = MizukiPlayerTokens.Border,
            focusedContainerColor = MizukiPlayerTokens.GlassLight,
            unfocusedContainerColor = MizukiPlayerTokens.GlassLight,
            focusedTextColor = W2Text,
            unfocusedTextColor = W2Text,
            cursorColor = W2Accent,
        ),
        textStyle = TextStyle(fontSize = 14.sp),
        shape = RoundedCornerShape(50),
        singleLine = true,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
    )
}

/** Inline glass text field for short values (room name, code, episode). */
@Composable
internal fun W2gInlineField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
    monospace: Boolean = false,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation =
        androidx.compose.ui.text.input.VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(W2FieldShape)
            .background(W2Glass)
            .border(1.dp, W2GlassBorder, W2FieldShape)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                color = W2Text,
                fontSize = 14.sp,
                textAlign = textAlign,
                fontFamily = if (monospace) androidx.compose.ui.text.font.FontFamily.Monospace else null,
                letterSpacing = if (monospace) 1.sp else 0.sp,
            ),
            cursorBrush = SolidColor(W2Accent),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            modifier = Modifier.weight(1f),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(
                        placeholder,
                        color = W2Dim,
                        fontSize = 14.sp,
                        textAlign = textAlign,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                inner()
            },
        )
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

/** Glass − / + stepper. */
@Composable
internal fun W2gStepper(
    value: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
    canDecrement: Boolean = true,
    canIncrement: Boolean = true,
) {
    Row(
        modifier = modifier
            .height(36.dp)
            .clip(W2FieldShape)
            .background(W2Glass)
            .border(1.dp, W2GlassBorder, W2FieldShape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .width(36.dp)
                .clickable(enabled = canDecrement, onClick = onDecrement),
            contentAlignment = Alignment.Center,
        ) {
            Text("−", color = if (canDecrement) W2Text else W2Dim, fontSize = 18.sp)
        }
        Box(Modifier.width(1.dp).height(16.dp).background(W2GlassBorder))
        Text(
            value,
            color = W2Text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 34.dp),
        )
        Box(Modifier.width(1.dp).height(16.dp).background(W2GlassBorder))
        Box(
            Modifier
                .fillMaxHeight()
                .width(36.dp)
                .clickable(enabled = canIncrement, onClick = onIncrement),
            contentAlignment = Alignment.Center,
        ) {
            Text("+", color = if (canIncrement) W2Text else W2Dim, fontSize = 17.sp)
        }
    }
}

/** Empty / placeholder state inside a glass card. */
@Composable
internal fun W2gEmptyCard(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    iconTint: Color = W2Accent,
    action: (@Composable () -> Unit)? = null,
) {
    W2gCard(
        modifier = modifier,
        padding = PaddingValues(horizontal = 24.dp, vertical = 28.dp),
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(iconTint.copy(alpha = 0.12f))
                    .border(1.dp, iconTint.copy(alpha = 0.26f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(
                title,
                color = W2Text,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                message,
                color = W2Muted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
            )
            if (action != null) {
                Spacer(Modifier.height(20.dp))
                action()
            }
        }
    }
}

/** Glass panel surface for the chat sidebar / room rail. */
@Composable
internal fun Modifier.w2gGlassPanel(shape: RoundedCornerShape = RoundedCornerShape(20.dp)): Modifier =
    this.mizukiGlass(shape)

/**
 * Compact control chip — the workhorse of the player control bar.
 * 34dp tall so a row of them clears the 44dp touch guidance with padding.
 */
@Composable
internal fun W2gChip(
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    value: String? = null,
    active: Boolean = false,
    tint: Color = W2Accent,
    showChevron: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    val bg = when {
        active -> tint.copy(alpha = 0.18f)
        pressed || hovered -> W2GlassStrong
        else -> W2Glass
    }
    val borderColor = if (active) tint.copy(alpha = 0.45f) else W2GlassBorder

    Row(
        modifier = modifier
            .heightIn(min = 34.dp)
            .clip(W2FieldShape)
            .background(bg)
            .border(1.dp, borderColor, W2FieldShape)
            .let {
                if (onClick != null) it.hoverable(interaction).clickable(interaction, null, enabled = enabled, onClick = onClick) else it
            }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (icon != null) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (active) tint else W2Muted,
                modifier = Modifier.size(14.dp),
            )
        }
        Text(
            label,
            color = if (active) tint else W2Muted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
        if (value != null) {
            Text(
                value,
                color = W2Text,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 110.dp),
            )
        }
        if (showChevron) {
            Icon(
                W2gIcons.ChevronDown,
                contentDescription = null,
                tint = W2Dim,
                modifier = Modifier.size(15.dp),
            )
        }
    }
}

/** Overlapping avatar stack with a +N overflow bubble. */
@Composable
internal fun W2gAvatarStack(
    avatars: List<Pair<String?, String?>>,
    modifier: Modifier = Modifier,
    max: Int = 4,
    size: Dp = 28.dp,
    hostIndex: Int = -1,
) {
    val shown = avatars.take(max)
    val overflow = (avatars.size - shown.size).coerceAtLeast(0)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy((-9).dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        shown.forEachIndexed { index, (url, name) ->
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(AppColors.surface)
                    .border(
                        1.5.dp,
                        if (index == hostIndex) W2Host else AppColors.surface,
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                ProfileAvatar(
                    url = url,
                    avatarSize = size - 3.dp,
                    contentDescription = name,
                    showBundledTestFrame = false,
                    playVideo = false,
                    animateFrames = false,
                )
            }
        }
        if (overflow > 0) {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(W2GlassStrong)
                    .border(1.5.dp, AppColors.surface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "+$overflow",
                    color = W2Text,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/**
 * Blurred "Coming Soon" veil for features whose backend doesn't exist yet.
 *
 * W2G has three host actions (make host, mute, remove) and a "host controls
 * playback" switch with no server support at all — no endpoint, no WS message
 * type, no column. Previously they silently posted a chat message and looked
 * like they worked. This keeps them visible but unmistakably inert.
 *
 * `Modifier.blur` is a no-op below Android 12, so the veil also dims and a
 * scrim carries the label — it reads as disabled on every platform.
 */
@Composable
internal fun W2gComingSoon(
    modifier: Modifier = Modifier,
    label: String = "Coming Soon",
    note: String? = null,
    blurRadius: Dp = 6.dp,
    content: @Composable () -> Unit,
) {
    Box(modifier) {
        Box(
            Modifier
                .blur(blurRadius)
                .graphicsLayer { alpha = 0.45f },
        ) {
            content()
        }

        // Consume every gesture so nothing underneath can be triggered.
        Box(
            Modifier
                .matchParentSize()
                .clip(W2CardShape)
                .background(AppColors.background.copy(alpha = 0.28f))
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent().changes.forEach { it.consume() }
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    label,
                    color = W2Text,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp,
                    modifier = Modifier
                        .clip(W2PillShape)
                        .background(AppColors.surface.copy(alpha = 0.92f))
                        .border(1.dp, W2Accent.copy(alpha = 0.45f), W2PillShape)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                )
                if (note != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        note,
                        color = W2Muted,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
            }
        }
    }
}

/**
 * Connection-loss banner with a real recovery action.
 *
 * The socket backoff loop can't recover by itself (the server drops membership on
 * close), so showing "Reconnecting…" is a lie. This offers an explicit Rejoin.
 */
@Composable
internal fun W2gDisconnectedBanner(
    onRejoin: () -> Unit,
    modifier: Modifier = Modifier,
    isRejoining: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(W2FieldShape)
            .background(W2Error.copy(alpha = 0.12f))
            .border(1.dp, W2Error.copy(alpha = 0.32f), W2FieldShape)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(W2Error))
        Spacer(Modifier.width(9.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (isRejoining) "Rejoining…" else "Disconnected",
                color = W2Text,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                "You left the room when the connection dropped.",
                color = W2Muted,
                fontSize = 11.sp,
            )
        }
        Spacer(Modifier.width(10.dp))
        W2gChip(
            label = if (isRejoining) "Rejoining" else "Rejoin",
            active = true,
            enabled = !isRejoining,
            onClick = onRejoin,
        )
    }
}

/*
 * ── Netflix-style browse vocabulary ───────────────────────────────────────────────
 *
 * Flat near-black surfaces instead of gradient glass, a cinematic billboard, and
 * horizontal shelves of 16:9 tiles. Colours still resolve through AppColors so the
 * Red palette reads as literal Netflix while Ocean/Purple/Light stay coherent.
 */

/** Flat cinema backdrop — Netflix uses a single dark value, not a gradient. */
internal val W2Cinema: Color
    get() = if (AppColors.isDark) Color(0xFF0E0E10) else AppColors.background

/** Slightly raised tile/rail fill. */
internal val W2Tile: Color
    get() = if (AppColors.isDark) Color(0xFF1B1B1F) else AppColors.surfaceVariant

/** Shelf heading: 19sp bold, tight tracking, optional trailing affordance. */
@Composable
internal fun W2gShelfHeader(
    title: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Accent spine, same motif as the home shelves
        Box(
            Modifier
                .width(3.5.dp)
                .height(16.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(W2Accent),
        )
        Spacer(Modifier.width(9.dp))
        Text(
            title,
            color = W2Text,
            fontSize = if (isDesktopPlatform) 18.sp else 17.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.3).sp,
        )
        if (count != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                "$count",
                color = W2Dim,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

/**
 * Cinematic billboard for the headline room.
 * Poster art bled edge to edge, scrimmed left and bottom so type stays legible.
 */
@Composable
internal fun W2gBillboard(
    roomName: String,
    posterUrl: String?,
    nowPlaying: String?,
    hostName: String?,
    watching: Int,
    isPrivate: Boolean,
    onJoin: () -> Unit,
    onCopyCode: () -> Unit,
    codeCopied: Boolean,
    modifier: Modifier = Modifier,
) {
    val tall = isDesktopPlatform
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(if (tall) 340.dp else 268.dp),
    ) {
        if (!posterUrl.isNullOrBlank()) {
            AsyncImage(
                model = posterUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Box(Modifier.fillMaxSize().background(W2Tile))
        }

        // Left scrim carries the copy, bottom scrim blends into the shelves.
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        0f to W2Cinema.copy(alpha = 0.96f),
                        0.45f to W2Cinema.copy(alpha = 0.72f),
                        1f to Color.Transparent,
                    ),
                ),
        )
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.55f to W2Cinema.copy(alpha = 0.35f),
                        1f to W2Cinema,
                    ),
                ),
        )

        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(start = if (tall) 40.dp else 18.dp, end = 18.dp, bottom = 22.dp)
                .widthIn(max = 520.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                W2gStatusPill("LIVE NOW", W2Live, pulse = true)
                if (isPrivate) {
                    Icon(
                        W2gIcons.Lock,
                        "Private",
                        tint = W2Muted,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                roomName,
                color = Color.White,
                fontSize = if (tall) 38.sp else 27.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1).sp,
                lineHeight = if (tall) 40.sp else 29.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                buildString {
                    append("$watching watching")
                    hostName?.takeIf { it.isNotBlank() }?.let { append("  ·  hosted by $it") }
                },
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!nowPlaying.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    nowPlaying,
                    color = Color.White.copy(alpha = 0.90f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Netflix's solid play button
                Row(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White)
                        .clickable(onClick = onJoin)
                        .padding(horizontal = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Icon(
                        W2gIcons.Play,
                        null,
                        tint = Color.Black,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        "Join",
                        color = Color.Black,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Row(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White.copy(alpha = if (codeCopied) 0.34f else 0.22f))
                        .clickable(onClick = onCopyCode)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Icon(
                        if (codeCopied) W2gIcons.Check else W2gIcons.Copy,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(17.dp),
                    )
                    Text(
                        if (codeCopied) "Copied" else "Code",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

/**
 * 16:9 shelf tile. Landscape like a Netflix card rather than a vertical poster,
 * with the signature hover lift.
 */
@Composable
internal fun W2gRoomTile(
    roomName: String,
    posterUrl: String?,
    nowPlaying: String?,
    hostName: String?,
    watching: Int,
    isPrivate: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val pressed by interaction.collectIsPressedAsState()
    val lifted = hovered || pressed
    val scale by animateFloatAsState(
        targetValue = if (lifted) 1.05f else 1f,
        animationSpec = tween(180),
        label = "tileScale",
    )
    val tileWidth = if (isDesktopPlatform) 236.dp else 196.dp

    Column(
        modifier = modifier
            .width(tileWidth)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .hoverable(interaction)
            .clickable(interaction, null, onClick = onClick),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(tileWidth * 9f / 16f)
                .clip(RoundedCornerShape(6.dp))
                .background(W2Tile),
        ) {
            if (!posterUrl.isNullOrBlank()) {
                AsyncImage(
                    model = posterUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    W2gIcons.Tv,
                    null,
                    tint = W2Dim,
                    modifier = Modifier.align(Alignment.Center).size(26.dp),
                )
            }

            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0.45f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.78f),
                        ),
                    ),
            )

            Row(
                modifier = Modifier.align(Alignment.TopStart).padding(7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(Modifier.size(5.dp).clip(CircleShape).background(W2Live))
                Text(
                    "LIVE",
                    color = Color.White,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp,
                )
            }

            if (isPrivate) {
                Icon(
                    W2gIcons.Lock,
                    "Private",
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.align(Alignment.TopEnd).padding(7.dp).size(11.dp),
                )
            }

            // Play affordance appears on hover, Netflix-style
            if (lifted) {
                Box(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        W2gIcons.Play,
                        null,
                        tint = Color.Black,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    W2gIcons.Group,
                    null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(11.dp),
                )
                Text(
                    "$watching",
                    color = Color.White,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Spacer(Modifier.height(7.dp))
        Text(
            roomName,
            color = if (lifted) Color.White else W2Text.copy(alpha = 0.92f),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            nowPlaying?.takeIf { it.isNotBlank() }
                ?: hostName?.takeIf { it.isNotBlank() }?.let { "waiting · $it" }
                ?: "waiting for the host",
            color = W2Dim,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * iOS-flavoured icon set for every W2G surface.
 *
 * Material's **Rounded** theme is the closest match to SF Symbols — soft terminals,
 * geometric bowls, even optical weight — so cards, chips and tiles pull from here
 * instead of mixing Filled and Outlined glyphs (which is what made the rail look
 * like three different icon languages). Swap the theme in one place to restyle all.
 */
internal object W2gIcons {
    val Back = Icons.AutoMirrored.Rounded.ArrowBack
    val ChevronRight = Icons.AutoMirrored.Rounded.KeyboardArrowRight
    val ChevronDown = Icons.Rounded.KeyboardArrowDown
    val Close = Icons.Rounded.Close
    val Check = Icons.Rounded.Check
    val Add = Icons.Rounded.Add
    val Search = Icons.Rounded.Search
    val Clear = Icons.Rounded.Clear

    val Tv = Icons.Rounded.Tv
    val Play = Icons.Rounded.PlayArrow
    val Group = Icons.Rounded.Group
    val PersonAdd = Icons.Rounded.PersonAdd
    val Lock = Icons.Rounded.Lock
    val Link = Icons.Rounded.Link
    val Copy = Icons.Rounded.ContentCopy

    val Chat = Icons.Rounded.ChatBubbleOutline
    val Send = Icons.AutoMirrored.Rounded.Send
    val Sticker = Icons.Rounded.EmojiEmotions
    val More = Icons.Rounded.MoreHoriz

    val Shield = Icons.Rounded.Shield
    val Visible = Icons.Rounded.Visibility
    val Hidden = Icons.Rounded.VisibilityOff
}

/**
 * Episode selector grid, per the design spec's "1..24 episode selector grid".
 *
 * Replaces free-text episode entry, which had no validation and no idea how many
 * episodes existed. Long-running series are paged into blocks so the grid stays
 * usable at 1000+ episodes.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun W2gEpisodeGrid(
    total: Int,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val page = 60
    val pageCount = if (total > 0) ((total - 1) / page) + 1 else 1
    var rangeStart by remember(total) {
        mutableStateOf(((selected - 1).coerceAtLeast(0) / page) * page + 1)
    }
    // Follow the selection if it moves outside the visible block (e.g. ± stepper).
    LaunchedEffect(selected) {
        val blockStart = ((selected - 1).coerceAtLeast(0) / page) * page + 1
        if (blockStart != rangeStart) rangeStart = blockStart
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (pageCount > 1) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                (0 until pageCount).forEach { index ->
                    val start = index * page + 1
                    val end = (start + page - 1).coerceAtMost(total)
                    val active = start == rangeStart
                    Box(
                        Modifier
                            .clip(W2FieldShape)
                            .background(if (active) W2Accent.copy(alpha = 0.18f) else W2Glass)
                            .border(
                                1.dp,
                                if (active) W2Accent.copy(alpha = 0.45f) else W2GlassBorder,
                                W2FieldShape,
                            )
                            .clickable { rangeStart = start }
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "$start–$end",
                            color = if (active) W2Accent else W2Muted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }

        val last = (rangeStart + page - 1).coerceAtMost(if (total > 0) total else rangeStart + page - 1)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            (rangeStart..last).forEach { episode ->
                val isSelected = episode == selected
                Box(
                    Modifier
                        .widthIn(min = 44.dp)
                        .height(36.dp)
                        .clip(W2FieldShape)
                        .background(if (isSelected) W2Accent else W2Glass)
                        .border(
                            1.dp,
                            if (isSelected) W2Accent else W2GlassBorder,
                            W2FieldShape,
                        )
                        .clickable { onSelect(episode) }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "$episode",
                        color = if (isSelected) W2OnAccent else W2Text,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}
