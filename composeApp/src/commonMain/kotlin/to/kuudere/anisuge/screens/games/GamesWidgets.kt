package com.r3ap3redit.anisurgex.screens.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Minus
import com.composables.icons.lucide.Plus
import com.composables.icons.lucide.X
import com.r3ap3redit.anisurgex.screens.settings.BELI_SYMBOL
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.MizukiSquircleShape
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

internal val GameColorEmerald: Color get() = if (AppColors.isDark) Color(0xFF34D399) else Color(0xFF059669)
internal val GameColorCoral: Color get() = if (AppColors.isDark) Color(0xFFFB7185) else Color(0xFFE11D48)
internal val GameColorGold: Color get() = if (AppColors.isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
internal val GameColorGoldLight: Color get() = if (AppColors.isDark) Color(0xFFFDE68A) else Color(0xFFB45309)
internal val GameColorViolet: Color get() = if (AppColors.isDark) Color(0xFFC084FC) else Color(0xFF7C3AED)
internal val GameColorBlue: Color get() = if (AppColors.isDark) Color(0xFF60A5FA) else Color(0xFF2563EB)
internal val GameColorCyan: Color get() = if (AppColors.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
internal val GameColorOrange: Color get() = if (AppColors.isDark) Color(0xFFFB923C) else Color(0xFFEA580C)

@Composable
internal fun Modifier.bouncyClick(
    enabled: Boolean = true,
    pressedScale: Float = 0.94f,
    hoverScale: Float = 1.025f,
    cornerRadius: Dp = 16.dp,
    onClick: () -> Unit,
): Modifier {
    val reduceMotion = rememberMizukiReduceMotion()
    val interactionSource = remember { MutableInteractionSource() }
    return this
        .mizukiPressFeedback(
            interactionSource,
            pressedScale = pressedScale,
            hoveredScale = hoverScale,
            reduceMotion = reduceMotion,
        )
        .hoverable(interactionSource)
        .tvFocusableClick(
            enabled = enabled,
            shape = MizukiSquircleShape(cornerRadius),
            interactionSource = interactionSource,
            onClick = onClick,
        )
}

@Composable
internal fun rememberFloatingOffset(amplitude: Float = 5f, durationMillis: Int = 2200): Float {
    if (rememberMizukiReduceMotion()) return 0f
    val transition = rememberInfiniteTransition(label = "floating")
    val offset by transition.animateFloat(
        initialValue = -amplitude,
        targetValue = amplitude,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "floatingOffset",
    )
    return offset
}

@Composable
internal fun rememberPulsingScale(minScale: Float = 0.96f, maxScale: Float = 1.04f, durationMillis: Int = 1200): Float {
    if (rememberMizukiReduceMotion()) return 1f
    val transition = rememberInfiniteTransition(label = "pulse")
    val scale by transition.animateFloat(
        initialValue = minScale,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseScale",
    )
    return scale
}

@Composable
internal fun ArcadeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = AppColors.accent,
    contentColor: Color = AppColors.onAccent,
    height: Dp = 52.dp,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val fill = if (enabled) containerColor else AppColors.surfaceVariant
    val labelColor = if (enabled) contentColor else AppColors.textDim

    Box(
        modifier = modifier
            .heightIn(min = height.coerceAtLeast(44.dp))
            .mizukiPressFeedback(interactionSource, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
            .squircleBackground(color = fill, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .hoverable(interactionSource)
            .tvFocusableClick(
                enabled = enabled,
                shape = MizukiSquircleShape(16.dp),
                interactionSource = interactionSource,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = labelColor, modifier = Modifier.size(18.dp))
            }
            Text(
                text = text,
                color = labelColor,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun ArcadeOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 48.dp,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    Box(
        modifier = modifier
            .heightIn(min = height.coerceAtLeast(44.dp))
            .mizukiPressFeedback(interactionSource, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
            .squircleBackground(
                color = if (isHovered) AppColors.surfaceVariant else AppColors.surface.copy(alpha = 0.85f),
                cornerRadius = 16.dp,
            )
            .squircleClip(cornerRadius = 16.dp)
            .hoverable(interactionSource)
            .tvFocusableClick(
                enabled = enabled,
                shape = MizukiSquircleShape(16.dp),
                interactionSource = interactionSource,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = AppColors.text, modifier = Modifier.size(18.dp))
            }
            Text(
                text = text,
                color = AppColors.text,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun GameIconWell(
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    iconSize: Dp = 22.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .squircleBackground(color = accent.copy(alpha = 0.18f), cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(iconSize))
    }
}

@Composable
internal fun GameStageCard(
    modifier: Modifier = Modifier,
    accent: Color = AppColors.accent,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surface, cornerRadius = 28.dp)
            .squircleClip(cornerRadius = 28.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.14f),
                            AppColors.surfaceVariant.copy(alpha = 0.55f),
                            AppColors.surface,
                        ),
                    ),
                ),
            content = content,
        )
    }
}

@Composable
internal fun GameIntroCard(
    icon: ImageVector,
    eyebrow: String,
    title: String,
    body: String,
    accent: Color,
) {
    GameStageCard(accent = accent) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GameIconWell(icon = icon, accent = accent, size = 52.dp, iconSize = 24.dp)
            Text(eyebrow, color = accent, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
            Text(title, color = AppColors.text, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Text(body, color = AppColors.textMuted, fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
internal fun ResultPanel(title: String, body: String, positive: Boolean) {
    val reduceMotion = rememberMizukiReduceMotion()
    val color = if (positive) GameColorEmerald else GameColorCoral
    AnimatedVisibility(
        visible = true,
        enter = fadeIn(MizukiOpenUiMotion.floatSpec(MizukiOpenUiMotion.FadeEnterMs, reduceMotion)) +
            scaleIn(
                animationSpec = MizukiOpenUiMotion.floatSpec(MizukiOpenUiMotion.CardRiseMs, reduceMotion),
                initialScale = 0.92f,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .squircleBackground(color = color.copy(alpha = 0.14f), cornerRadius = 22.dp)
                .squircleClip(cornerRadius = 22.dp),
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                GameIconWell(
                    icon = if (positive) Lucide.Check else Lucide.X,
                    accent = color,
                    size = 44.dp,
                    iconSize = 20.dp,
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                    Text(title, color = color, fontSize = 20.sp, fontWeight = FontWeight.Black)
                    Text(body, color = AppColors.text, fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
        }
    }
}

@Composable
internal fun IosInfoChip(
    label: String,
    value: String,
    accentColor: Color = AppColors.text,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .heightIn(min = 64.dp)
            .squircleBackground(color = AppColors.surface.copy(alpha = 0.92f), cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(label, color = AppColors.textMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            if (value.isNotEmpty()) {
                Spacer(Modifier.height(3.dp))
                Text(value, color = accentColor, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}

@Composable
internal fun GameTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    accent: Color = AppColors.accent,
) {
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .squircleBackground(color = AppColors.surface, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = TextStyle(color = AppColors.text, fontSize = 14.sp, fontWeight = FontWeight.Medium),
            cursorBrush = SolidColor(accent),
            decorationBox = { inner ->
                if (value.isEmpty()) {
                    Text(placeholder, color = AppColors.textDim, fontSize = 14.sp)
                }
                inner()
            },
        )
    }
}

@Composable
internal fun GameProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 999.dp)
            .squircleClip(cornerRadius = 999.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .squircleBackground(color = color, cornerRadius = 999.dp)
                .squircleClip(cornerRadius = 999.dp),
        )
    }
}

@Composable
internal fun BetStepper(bet: Int, maxBet: Int, onChange: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Text("WAGER", color = AppColors.textDim, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            StepButton(icon = Lucide.Minus, enabled = bet > 1) { onChange((bet - 5).coerceAtLeast(1)) }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .squircleBackground(color = AppColors.surface, cornerRadius = 16.dp)
                    .squircleClip(cornerRadius = 16.dp)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "$BELI_SYMBOL${formatBerries(bet)}",
                    color = AppColors.accent,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                )
            }
            StepButton(icon = Lucide.Plus, enabled = bet < maxBet) { onChange((bet + 5).coerceAtMost(maxBet)) }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(10, 25, 50, 100).forEach { value ->
                val selected = bet == value
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .squircleBackground(
                            color = if (selected) AppColors.accent else AppColors.surface,
                            cornerRadius = 14.dp,
                        )
                        .squircleClip(cornerRadius = 14.dp)
                        .bouncyClick(enabled = maxBet >= value, cornerRadius = 14.dp) {
                            onChange(value.coerceAtMost(maxBet).coerceAtLeast(1))
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "$BELI_SYMBOL$value",
                        color = if (selected) AppColors.onAccent else AppColors.text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun StepButton(icon: ImageVector, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .bouncyClick(enabled = enabled, cornerRadius = 14.dp, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (enabled) AppColors.text else AppColors.textDim,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
internal fun ChoiceButton(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val bg by animateColorAsState(
        targetValue = if (selected) AppColors.accent else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "choiceBtnBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) AppColors.onAccent else AppColors.text,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "choiceBtnFg",
    )

    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .squircleBackground(color = bg, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .bouncyClick(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
            }
            Text(text, color = fg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

@Composable
internal fun RiskInfoRow(left: String, center: String, right: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        listOf(left, center, right).forEach { label ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .squircleBackground(color = AppColors.surface.copy(alpha = 0.85f), cornerRadius = 14.dp)
                    .squircleClip(cornerRadius = 14.dp)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, color = AppColors.textMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
internal fun AnswerChoiceRow(
    letter: String,
    title: String,
    enabled: Boolean,
    selected: Boolean = false,
    correct: Boolean = false,
    wrong: Boolean = false,
    onClick: () -> Unit,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val bg by animateColorAsState(
        targetValue = when {
            correct -> GameColorEmerald
            wrong -> GameColorCoral
            selected -> AppColors.surfaceVariant
            else -> AppColors.surface
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "answerBg",
    )
    val onFill = correct || wrong
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .squircleBackground(color = bg, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .bouncyClick(enabled = enabled, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .squircleBackground(
                        color = if (onFill) AppColors.text.copy(alpha = 0.18f) else AppColors.surfaceVariant,
                        cornerRadius = 10.dp,
                    )
                    .squircleClip(cornerRadius = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    letter,
                    color = if (onFill) AppColors.text else AppColors.accent,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                )
            }
            Text(
                title,
                color = AppColors.text,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (correct) {
                Icon(Lucide.Check, "Correct", tint = AppColors.text, modifier = Modifier.size(18.dp))
            } else if (wrong) {
                Icon(Lucide.X, "Wrong", tint = AppColors.text, modifier = Modifier.size(18.dp))
            }
        }
    }
}

internal fun formatBerries(amount: Int): String =
    amount.toString().reversed().chunked(3).joinToString(",").reversed()

internal fun formatMultiplier(value: Double): String {
    val cents = (value * 100).toLong()
    val whole = cents / 100
    val frac = kotlin.math.abs(cents % 100)
    return "$whole.${if (frac < 10) "0$frac" else "$frac"}"
}
