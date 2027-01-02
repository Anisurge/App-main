package com.r3ap3redit.anisurgex.screens.w2g

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.r3ap3redit.anisurgex.platform.isDesktopPlatform
import com.r3ap3redit.anisurgex.screens.settings.DockFrostBorderBrush
import com.r3ap3redit.anisurgex.screens.settings.DockFrostCardBrush
import com.r3ap3redit.anisurgex.screens.settings.SettingsRowDivider
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiSquircleShape
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import com.r3ap3redit.anisurgex.ui.ProfileAvatar
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Copy
import com.composables.icons.lucide.Ellipsis
import com.composables.icons.lucide.Eye
import com.composables.icons.lucide.EyeOff
import com.composables.icons.lucide.Link
import com.composables.icons.lucide.Lock
import com.composables.icons.lucide.MessageCircle
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.Plus
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.Send
import com.composables.icons.lucide.Shield
import com.composables.icons.lucide.Smile
import com.composables.icons.lucide.Tv
import com.composables.icons.lucide.UserPlus
import com.composables.icons.lucide.Users
import com.composables.icons.lucide.X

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

/*
 * ── Liquid Frosted Obsidian tokens ────────────────────────────────────────────────
 *
 * Ported 1:1 from `mizuki-w2g-design/styles.css` `:root`. These are intentionally
 * literal rather than AppColors-derived: the spec mandates a fixed OLED-black glass
 * palette with amber/emerald/cyan accents and "zero generic purple", so the surface
 * must not drift with the user's theme.
 */

// Core surfaces
internal val W2Oled get() = AppColors.background
internal val W2SurfaceDim get() = AppColors.background.copy(alpha = 0.88f)
internal val W2SurfaceCard get() = AppColors.surface

// Glass fills
internal val W2GlassBase get() = AppColors.text.copy(alpha = 0.05f)
internal val W2GlassCard get() = AppColors.surface
internal val W2GlassElevated get() = AppColors.surfaceVariant
internal val W2GlassHover get() = AppColors.surfaceVariant
internal val W2GlassActive get() = AppColors.accent.copy(alpha = 0.20f)

// Specular optics (subtle borderless dark cinema)
internal val W2BorderSubtle get() = AppColors.border
internal val W2BorderRegular get() = AppColors.border
internal val W2BorderHighlight get() = AppColors.text.copy(alpha = 0.22f)
internal val W2BorderAmber get() = AppColors.accent.copy(alpha = 0.45f)
internal val W2BorderEmerald = Color(0x7310B981)
internal val W2InnerHighlight get() = AppColors.text.copy(alpha = 0.12f)

// Accents
internal val W2Amber get() = AppColors.accent
internal val W2AmberLight get() = AppColors.accent
internal val W2AmberGlass get() = AppColors.accent.copy(alpha = 0.16f)
internal val W2Emerald = Color(0xFF10B981)
internal val W2EmeraldLight = Color(0xFF34D399)
internal val W2EmeraldGlass = Color(0x2910B981)
internal val W2Cyan = Color(0xFF06B6D4)
internal val W2CyanLight = Color(0xFF22D3EE)
internal val W2Crimson get() = AppColors.error

// Typography
internal val W2Text get() = AppColors.text
internal val W2Muted get() = AppColors.textMuted
internal val W2Dim get() = AppColors.textDim
internal val W2Disabled get() = AppColors.textDim.copy(alpha = 0.55f)
internal val W2OnBright get() = AppColors.onAccent

// Semantic aliases used across the feature
internal val W2Accent = W2Amber
internal val W2OnAccent = W2OnBright
internal val W2Border = W2BorderRegular
internal val W2Surface = W2SurfaceCard
internal val W2SurfaceHi = W2GlassElevated
internal val W2Error = W2Crimson
internal val W2Glass = W2GlassCard
internal val W2GlassStrong = W2GlassHover
internal val W2GlassBorder = W2BorderRegular
internal val W2OnGlass = W2Text
internal val W2Live = W2Emerald
internal val W2Host = W2Amber
internal val W2Sync = W2Cyan
internal val W2Cinema = W2Oled
internal val W2Tile = W2SurfaceCard

// ── Shapes & metrics ──────────────────────────────────────────────────────────────
internal val W2RadiusSm = MizukiSquircleShape(8.dp)
internal val W2RadiusMd = MizukiSquircleShape(12.dp)
internal val W2RadiusLg = MizukiSquircleShape(16.dp)
internal val W2RadiusXl = MizukiSquircleShape(20.dp)
internal val W2Radius2Xl = MizukiSquircleShape(26.dp)

internal val W2CardShape = W2RadiusLg
internal val W2FieldShape = W2RadiusMd
internal val W2PillShape = MizukiSquircleShape(999.dp)
internal val W2BadgeShape = W2RadiusSm
internal val W2TouchTarget = 44.dp
internal val W2ContentMax = 740.dp

/**
 * Liquid glass surface: frosted obsidian fill plus a specular rim.
 *
 * Compose has no inset box-shadow, so the spec's
 * `1px solid rgba(255,255,255,.13)` + `inset 0 1px 0 rgba(255,255,255,.16)`
 * is approximated with a vertical gradient border — bright at the top edge,
 * falling away toward the bottom, which reads as the same refraction highlight.
 */
@Composable
internal fun Modifier.w2gGlass(
    shape: Shape = W2CardShape,
    fill: Color = W2SurfaceCard,
    tint: Color? = null,
): Modifier {
    val radius = when (shape) {
        W2RadiusSm -> 8.dp
        W2RadiusMd -> 12.dp
        W2RadiusXl -> 20.dp
        W2Radius2Xl -> 26.dp
        W2PillShape -> 999.dp
        is MizukiSquircleShape -> shape.cornerRadius
        else -> 16.dp
    }
    return this
        .squircleBackground(color = if (tint != null) tint.copy(alpha = 0.14f) else fill, cornerRadius = radius)
        .squircleClip(cornerRadius = radius)
}

/** Dock Frost glass card — the app's standard grouped container. */
@Composable
internal fun W2gCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    shape: Shape = W2CardShape,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            // PERF: desktop-only shadow. See W2gLobbyRoomCard — per-item elevation is
            // the expensive part on Android, and the specular rim reads fine without it.
            .let {
                if (isDesktopPlatform) {
                    it.shadow(
                        elevation = 10.dp,
                        shape = shape,
                        ambientColor = Color.Black.copy(alpha = 0.60f),
                        spotColor = Color.Black.copy(alpha = 0.60f),
                    )
                } else it
            }
            .w2gGlass(shape)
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
            .squircleBackground(color = color.copy(alpha = 0.14f), cornerRadius = 10.dp)
            .squircleClip(cornerRadius = 10.dp),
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
    val reduceMotion = rememberMizukiReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .let {
                if (onClick != null) {
                    it.mizukiPressFeedback(interaction, pressedScale = 0.99f, hoveredScale = 1.0f, reduceMotion = reduceMotion)
                        .squircleClip(cornerRadius = 12.dp)
                        .hoverable(interaction)
                        .tvFocusableClick(
                            shape = MizukiSquircleShape(12.dp),
                            interactionSource = interaction,
                            onClick = onClick,
                        )
                } else it
            }
            .heightIn(min = 44.dp)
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
    val reduceMotion = rememberMizukiReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val active = enabled && !loading
    Row(
        modifier = modifier
            .height(height)
            .mizukiPressFeedback(interaction, pressedScale = 0.97f, hoveredScale = 1.015f, reduceMotion = reduceMotion)
            .squircleBackground(
                color = if (active) W2Accent else W2Accent.copy(alpha = 0.35f),
                cornerRadius = 14.dp,
            )
            .squircleClip(cornerRadius = 14.dp)
            .hoverable(interaction)
            .tvFocusableClick(
                enabled = active,
                shape = MizukiSquircleShape(14.dp),
                interactionSource = interaction,
                onClick = onClick,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = W2OnAccent,
            )
        } else {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = if (active) W2OnAccent else W2OnAccent.copy(alpha = 0.55f))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                label,
                color = if (active) W2OnAccent else W2OnAccent.copy(alpha = 0.55f),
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
    val reduceMotion = rememberMizukiReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .height(height)
            .mizukiPressFeedback(interaction, pressedScale = 0.97f, hoveredScale = 1.015f, reduceMotion = reduceMotion)
            .squircleBackground(color = W2Glass, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .hoverable(interaction)
            .tvFocusableClick(
                enabled = enabled,
                shape = MizukiSquircleShape(14.dp),
                interactionSource = interaction,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (enabled) W2Accent else W2Dim)
            Spacer(Modifier.width(6.dp))
        }
        Text(label, color = if (enabled) W2Text else W2Dim, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false)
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
    val reduceMotion = rememberMizukiReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val active = enabled && !loading
    Row(
        modifier = modifier
            .height(48.dp)
            .mizukiPressFeedback(interaction, pressedScale = 0.97f, hoveredScale = 1.015f, reduceMotion = reduceMotion)
            .squircleBackground(color = W2Error.copy(alpha = if (active) 0.16f else 0.08f), cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .hoverable(interaction)
            .tvFocusableClick(
                enabled = active,
                shape = MizukiSquircleShape(14.dp),
                interactionSource = interaction,
                onClick = onClick,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = W2Error)
            Spacer(Modifier.width(8.dp))
        }
        Text(label, color = if (active) W2Error else W2Error.copy(alpha = 0.4f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
    }
}

/** Frosted circular icon button — the app's chrome control (38dp bar, 36dp action). */
@Composable
internal fun W2gGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 18.dp,
    active: Boolean = false,
    tint: Color = W2OnGlass,
    enabled: Boolean = true,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    val bg = when {
        active -> W2Accent.copy(alpha = 0.18f)
        pressed || hovered -> W2GlassStrong
        else -> W2Glass
    }

    Box(
        modifier = modifier
            .size(size)
            .mizukiPressFeedback(interaction, pressedScale = 0.92f, hoveredScale = 1.05f, reduceMotion = reduceMotion)
            .clip(CircleShape)
            .background(bg)
            .hoverable(interaction)
            .tvFocusableClick(
                enabled = enabled,
                shape = CircleShape,
                interactionSource = interaction,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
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
                size = 44.dp,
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
            .squircleBackground(color = color.copy(alpha = 0.14f), cornerRadius = 12.dp)
            .squircleClip(cornerRadius = 12.dp)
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
            .squircleBackground(color = W2Glass, cornerRadius = 12.dp)
            .squircleClip(cornerRadius = 12.dp)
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
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(W2gIcons.Search, null, tint = W2Muted, modifier = Modifier.size(18.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            singleLine = true,
            textStyle = TextStyle(color = W2Text, fontSize = 14.sp),
            cursorBrush = SolidColor(W2Accent),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(placeholder, color = W2Dim, fontSize = 13.sp)
                }
                inner()
            },
        )
        if (value.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .tvFocusableClick(shape = CircleShape, onClick = { onValueChange("") }),
                contentAlignment = Alignment.Center,
            ) {
                Icon(W2gIcons.Clear, "Clear", tint = W2Muted, modifier = Modifier.size(18.dp))
            }
        }
    }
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
            .squircleBackground(color = W2Glass, cornerRadius = 12.dp)
            .squircleClip(cornerRadius = 12.dp)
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
            .height(44.dp)
            .squircleBackground(color = W2Glass, cornerRadius = 12.dp)
            .squircleClip(cornerRadius = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .width(44.dp)
                .tvFocusableClick(
                    enabled = canDecrement,
                    shape = MizukiSquircleShape(12.dp),
                    onClick = onDecrement,
                ),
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
                .width(44.dp)
                .tvFocusableClick(
                    enabled = canIncrement,
                    shape = MizukiSquircleShape(12.dp),
                    onClick = onIncrement,
                ),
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
        shape = MizukiSquircleShape(24.dp),
    ) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .size(56.dp)
                    .squircleBackground(color = iconTint.copy(alpha = 0.12f), cornerRadius = 16.dp)
                    .squircleClip(cornerRadius = 16.dp),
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
internal fun Modifier.w2gGlassPanel(shape: Shape = W2RadiusXl): Modifier {
    val radius = (shape as? MizukiSquircleShape)?.cornerRadius ?: 18.dp
    return this.squircleBackground(color = AppColors.surface, cornerRadius = radius).squircleClip(cornerRadius = radius)
}

/**
 * Compact control chip — the workhorse of the player control bar.
 * 44dp tall so phone and tablet taps stay comfortable.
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
    val reduceMotion = rememberMizukiReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    val bg = when {
        active -> tint.copy(alpha = 0.18f)
        pressed || hovered -> W2GlassStrong
        else -> W2Glass
    }

    Row(
        modifier = modifier
            .heightIn(min = 44.dp)
            .then(
                if (onClick != null) {
                    Modifier.mizukiPressFeedback(interaction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                } else Modifier,
            )
            .squircleBackground(color = bg, cornerRadius = 12.dp)
            .squircleClip(cornerRadius = 12.dp)
            .let {
                if (onClick != null) {
                    it.hoverable(interaction).tvFocusableClick(
                        enabled = enabled,
                        shape = MizukiSquircleShape(12.dp),
                        interactionSource = interaction,
                        onClick = onClick,
                    )
                } else it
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
    blurRadius: Dp = 12.dp,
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
                .squircleClip(cornerRadius = 16.dp)
                .background(AppColors.background.copy(alpha = 0.48f))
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
                        .squircleClip(cornerRadius = 999.dp)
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
            .squircleBackground(color = W2Error.copy(alpha = 0.12f), cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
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

/**
 * iOS-flavoured icon set for every W2G surface.
 *
 * Material's **Rounded** theme is the closest match to SF Symbols, so cards, chips
 * and tiles pull from here rather than mixing Filled and Outlined glyphs. Swap the
 * theme in one place to restyle the whole feature.
 */
internal object W2gIcons {
    val Back = Lucide.ArrowLeft
    val ChevronRight = Lucide.ChevronRight
    val ChevronDown = Lucide.ChevronDown
    val Close = Lucide.X
    val Check = Lucide.Check
    val Add = Lucide.Plus
    val Search = Lucide.Search
    val Clear = Lucide.X

    val Tv = Lucide.Tv
    val Play = Lucide.Play
    val Group = Lucide.Users
    val PersonAdd = Lucide.UserPlus
    val Lock = Lucide.Lock
    val Link = Lucide.Link
    val Copy = Lucide.Copy

    val Chat = Lucide.MessageCircle
    val Send = Lucide.Send
    val Sticker = Lucide.Smile
    val More = Lucide.Ellipsis

    val Shield = Lucide.Shield
    val Visible = Lucide.Eye
    val Hidden = Lucide.EyeOff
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
                            .squircleBackground(
                                color = if (active) W2Accent.copy(alpha = 0.18f) else W2Glass,
                                cornerRadius = 12.dp,
                            )
                            .squircleClip(cornerRadius = 12.dp)
                            .tvFocusableClick(
                                shape = MizukiSquircleShape(12.dp),
                                onClick = { rangeStart = start },
                            )
                            .heightIn(min = 44.dp)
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
                        .height(44.dp)
                        .squircleBackground(color = if (isSelected) W2Accent else W2Glass, cornerRadius = 12.dp)
                        .squircleClip(cornerRadius = 12.dp)
                        .tvFocusableClick(
                            shape = MizukiSquircleShape(12.dp),
                            onClick = { onSelect(episode) },
                        )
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

/*
 * ── Lobby room card (SPECIFICATION.md §1) ─────────────────────────────────────────
 *
 * Anatomy required by the spec:
 *   16:9 banner + bottom vignette · live badge with pulsing dot and episode ·
 *   locked badge · host avatar ring + crown + username · member count pill ·
 *   metadata pills (quality / audio / sync mode) · Play or Unlock CTA.
 */

/** Small frosted metadata pill used along the bottom of a room card. */
@Composable
internal fun W2gSpecPill(
    text: String,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    icon: ImageVector? = null,
) {
    Row(
        modifier = modifier
            .squircleBackground(color = if (tint != null) tint.copy(alpha = 0.16f) else W2GlassBase, cornerRadius = 12.dp)
            .squircleClip(cornerRadius = 12.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) {
            Icon(icon, null, tint = tint ?: W2Dim, modifier = Modifier.size(11.dp))
        }
        Text(
            text,
            color = tint ?: W2Muted,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.2.sp,
            maxLines = 1,
        )
    }
}

/**
 * Live badge: emerald dot plus the current episode.
 *
 * PERF: deliberately **not** animated. This renders once per room card, and an
 * infinite transition per list item keeps Compose's frame clock running forever —
 * the whole lobby redraws at display rate even when idle, which tanked scrolling on
 * mid-range Android. The single pulsing indicator in the lobby header carries the
 * "live" signal for the screen; per-row pulses were noise as well as cost.
 */
@Composable
internal fun W2gLiveBadge(
    episodeLabel: String?,
    modifier: Modifier = Modifier,
) {
    val dot = 1f
    Row(
        modifier = modifier
            .squircleBackground(color = Color.Black.copy(alpha = 0.55f), cornerRadius = 12.dp)
            .squircleClip(cornerRadius = 12.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(W2Emerald.copy(alpha = dot)))
        Text(
            buildString {
                append("LIVE")
                if (!episodeLabel.isNullOrBlank()) append(" • $episodeLabel")
            },
            color = W2EmeraldLight,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.4.sp,
            maxLines = 1,
        )
    }
}

/** Host identity: avatar with amber ring and a crown. */
@Composable
internal fun W2gHostChip(
    hostName: String?,
    avatarUrl: String?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Box(
            Modifier
                .size(26.dp)
                .clip(CircleShape)
                .border(1.5.dp, W2Amber, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            ProfileAvatar(
                url = avatarUrl,
                avatarSize = 22.dp,
                contentDescription = hostName,
                playVideo = false,
                animateFrames = false,
            )
        }
        Text("♛", color = W2AmberLight, fontSize = 11.sp)
        Text(
            hostName?.takeIf { it.isNotBlank() } ?: "Host",
            color = W2AmberLight,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 130.dp),
        )
    }
}

/**
 * Full lobby room card. Banner on top, identity and metadata below, CTA on the
 * right — "Play" for open rooms, "Unlock" when a passcode is set.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun W2gLobbyRoomCard(
    roomName: String,
    posterUrl: String?,
    animeTitle: String?,
    episodeLabel: String?,
    hostName: String?,
    hostAvatarUrl: String?,
    watching: Int,
    isPrivate: Boolean,
    quality: String?,
    audio: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val pressed by interaction.collectIsPressedAsState()
    val lifted = hovered || pressed

    Column(
        modifier = modifier
            .fillMaxWidth()
            .mizukiPressFeedback(interaction, pressedScale = 0.985f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
            // PERF: elevation shadows force an extra render layer per item, which is
            // costly for a scrolling list of image-backed cards. The glass rim already
            // separates cards, so the shadow is desktop-only — and the hover-driven
            // elevation change (which re-rendered the shadow on every hover) is gone.
            .let {
                if (isDesktopPlatform) {
                    it.shadow(
                        elevation = 12.dp,
                        shape = W2RadiusXl,
                        ambientColor = Color.Black.copy(alpha = 0.60f),
                        spotColor = Color.Black.copy(alpha = 0.72f),
                    )
                } else it
            }
            .w2gGlass(W2RadiusXl, tint = if (lifted) W2Amber else null)
            .then(if (isDesktopPlatform) Modifier.hoverable(interaction) else Modifier)
            .tvFocusableClick(
                shape = W2RadiusXl,
                interactionSource = interaction,
                onClick = onClick,
            ),
    ) {
        // ── 16:9 banner with bottom vignette ─────────────────────────────────────
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(W2SurfaceDim),
        ) {
            if (!posterUrl.isNullOrBlank()) {
                AsyncImage(
                    model = posterUrl,
                    contentDescription = animeTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    W2gIcons.Tv,
                    null,
                    tint = W2Dim,
                    modifier = Modifier.align(Alignment.Center).size(34.dp),
                )
            }

            // Vignette fade into the card body
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0.35f to Color.Transparent,
                            1f to Color(0xF212141A),
                        ),
                    ),
            )

            W2gLiveBadge(
                episodeLabel = episodeLabel,
                modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
            )

            if (isPrivate) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .squircleBackground(color = Color.Black.copy(alpha = 0.55f), cornerRadius = 12.dp)
                        .squircleClip(cornerRadius = 12.dp)
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(W2gIcons.Lock, "Passcode", tint = W2AmberLight, modifier = Modifier.size(10.dp))
                    Text(
                        "LOCKED",
                        color = W2AmberLight,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp,
                    )
                }
            }

            // Anime title sits over the vignette
            if (!animeTitle.isNullOrBlank()) {
                Text(
                    animeTitle,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 14.dp, end = 14.dp, bottom = 10.dp),
                )
            }
        }

        // ── Body ─────────────────────────────────────────────────────────────────
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        roomName,
                        color = W2Text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    W2gHostChip(hostName = hostName, avatarUrl = hostAvatarUrl)
                }

                Spacer(Modifier.width(12.dp))

                // Play / Unlock CTA
                Row(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .squircleBackground(color = if (lifted) W2Amber else W2AmberGlass, cornerRadius = 16.dp)
                        .squircleClip(cornerRadius = 16.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        if (isPrivate) W2gIcons.Lock else W2gIcons.Play,
                        null,
                        tint = if (lifted) W2OnBright else W2AmberLight,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        if (isPrivate) "Unlock" else "Play",
                        color = if (lifted) W2OnBright else W2AmberLight,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Metadata pills: watchers, quality, audio, sync mode
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                W2gSpecPill(
                    text = "$watching Watching",
                    tint = W2Emerald,
                    icon = W2gIcons.Group,
                )
                quality?.takeIf { it.isNotBlank() }?.let { W2gSpecPill(it.uppercase()) }
                audio?.takeIf { it.isNotBlank() }?.let {
                    W2gSpecPill(if (it.equals("dub", true)) "ENG Dub" else "JPN Sub")
                }
                W2gSpecPill(text = "Strict Host", tint = W2Cyan)
            }
        }
    }
}

/** Monospace invite-code entry used by the lobby capsule and the passcode dialog. */
@Composable
internal fun W2gCodeInput(
    value: String,
    onValueChange: (String) -> Unit,
    onGo: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "ENTER 6-DIGIT ROOM CODE",
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = TextStyle(
            color = W2Text,
            fontSize = 14.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
        ),
        cursorBrush = SolidColor(W2Amber),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            imeAction = ImeAction.Go,
        ),
        keyboardActions = KeyboardActions(onGo = { onGo() }),
        modifier = modifier.fillMaxWidth(),
        decorationBox = { inner ->
            if (value.isEmpty()) {
                Text(
                    placeholder,
                    color = W2Dim,
                    fontSize = 11.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp,
                )
            }
            inner()
        },
    )
}

/**
 * Passcode dialog — 24dp obsidian, with the spec's shake-error animation.
 * The shake re-fires whenever a new error arrives, so repeated wrong attempts
 * each get feedback rather than only the first.
 */
@Composable
internal fun W2gPasscodeDialog(
    roomName: String,
    password: String,
    onPasswordChange: (String) -> Unit,
    error: String?,
    isJoining: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    var shakeKey by remember { mutableStateOf(0) }
    LaunchedEffect(error) { if (error != null) shakeKey++ }
    val shake = remember { Animatable(0f) }
    LaunchedEffect(shakeKey) {
        if (shakeKey > 0) {
            shake.snapTo(0f)
            shake.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 420
                    0f at 0
                    -12f at 60
                    10f at 120
                    -8f at 190
                    6f at 260
                    -3f at 330
                    0f at 420
                },
            )
        }
    }

    Dialog(onDismissRequest = { if (!isJoining) onDismiss() }) {
        Column(
            modifier = Modifier
                .offset(x = shake.value.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .w2gGlass(MizukiSquircleShape(24.dp), fill = W2SurfaceDim)
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(W2AmberGlass),
                contentAlignment = Alignment.Center,
            ) {
                Icon(W2gIcons.Lock, null, tint = W2AmberLight, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Enter Passcode",
                color = W2Text,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.4).sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "\"$roomName\" is locked.",
                color = W2Muted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .w2gGlass(
                        W2PillShape,
                        fill = W2GlassBase,
                        tint = if (error != null) W2Crimson else null,
                    )
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicTextField(
                    value = password,
                    onValueChange = onPasswordChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = W2Text,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        letterSpacing = 4.sp,
                    ),
                    cursorBrush = SolidColor(W2Amber),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { onConfirm() }),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { inner ->
                        if (password.isEmpty()) {
                            Text(
                                "••••••",
                                color = W2Dim,
                                fontSize = 15.sp,
                                letterSpacing = 4.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        inner()
                    },
                )
            }
            if (error != null) {
                Spacer(Modifier.height(10.dp))
                Text(error, color = W2Crimson, fontSize = 12.5.sp, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(20.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(46.dp)
                        .squircleBackground(color = W2GlassCard, cornerRadius = 16.dp)
                        .squircleClip(cornerRadius = 16.dp)
                        .tvFocusableClick(
                            enabled = !isJoining,
                            shape = MizukiSquircleShape(16.dp),
                            onClick = onDismiss,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Cancel", color = W2Muted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    Modifier
                        .weight(1f)
                        .height(46.dp)
                        .squircleClip(cornerRadius = 999.dp)
                        .background(Brush.horizontalGradient(listOf(W2AmberLight, W2Amber)))
                        .tvFocusableClick(
                            enabled = !isJoining,
                            shape = MizukiSquircleShape(999.dp),
                            onClick = onConfirm,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (isJoining) "Joining…" else "Unlock",
                        color = W2OnBright,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
