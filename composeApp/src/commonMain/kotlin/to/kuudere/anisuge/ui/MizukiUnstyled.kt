package com.r3ap3redit.anisurgex.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Indication
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import com.composeunstyled.CheckedIndicator
import com.composeunstyled.DialogPanel
import com.composeunstyled.DragIndication
import com.composeunstyled.Indicator
import com.composeunstyled.LocalContentColor
import com.composeunstyled.LocalTextStyle
import com.composeunstyled.ProvideContentColor
import com.composeunstyled.ProvideTextStyle
import com.composeunstyled.Scrim
import com.composeunstyled.Sheet
import com.composeunstyled.SheetDetent
import com.composeunstyled.UnstyledButton
import com.composeunstyled.UnstyledCheckbox
import com.composeunstyled.UnstyledDialog
import com.composeunstyled.UnstyledHorizontalSeparator
import com.composeunstyled.UnstyledIcon
import com.composeunstyled.UnstyledModalBottomSheet
import com.composeunstyled.UnstyledProgress
import com.composeunstyled.UnstyledSlider
import com.composeunstyled.Text as UnstyledText
import com.composeunstyled.DialogProperties as UnstyledDialogProperties
import com.composeunstyled.ModalBottomSheetProperties as UnstyledSheetProperties
import com.composeunstyled.rememberModalBottomSheetState as rememberUnstyledSheetState
import com.r3ap3redit.anisurgex.theme.AppColors
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import kotlin.coroutines.resume
import kotlin.math.min

/**
 * Mizuki UI primitives backed by **Compose Unstyled 2.9.0** (`com.composeunstyled.*`)
 * and **Miuix squircles**, replacing Material 3 across the entire application.
 */

// ── Text & Icon ───────────────────────────────────────────────────────────────

@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current,
) {
    val resolvedColor = color.takeOrElse { style.color.takeOrElse { LocalContentColor.current.takeOrElse { AppColors.text } } }
    val mergedStyle = style.merge(
        TextStyle(
            color = resolvedColor,
            fontSize = fontSize,
            fontStyle = fontStyle,
            fontWeight = fontWeight,
            fontFamily = fontFamily,
            letterSpacing = letterSpacing,
            textDecoration = textDecoration,
            textAlign = textAlign ?: TextAlign.Unspecified,
            lineHeight = lineHeight,
        ),
    )
    if (softWrap) {
        UnstyledText(
            text = text,
            modifier = modifier,
            style = mergedStyle,
            color = resolvedColor,
            overflow = overflow,
            maxLines = maxLines,
            minLines = minLines,
            onTextLayout = onTextLayout,
        )
    } else {
        BasicText(
            text = text,
            modifier = modifier,
            style = mergedStyle,
            overflow = overflow,
            softWrap = false,
            maxLines = maxLines,
            minLines = minLines,
            onTextLayout = onTextLayout,
        )
    }
}

@Composable
fun Text(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current,
) {
    val resolvedColor = color.takeOrElse { style.color.takeOrElse { LocalContentColor.current.takeOrElse { AppColors.text } } }
    val mergedStyle = style.merge(
        TextStyle(
            color = resolvedColor,
            fontSize = fontSize,
            fontStyle = fontStyle,
            fontWeight = fontWeight,
            fontFamily = fontFamily,
            letterSpacing = letterSpacing,
            textDecoration = textDecoration,
            textAlign = textAlign ?: TextAlign.Unspecified,
            lineHeight = lineHeight,
        ),
    )
    if (softWrap) {
        UnstyledText(
            text = text,
            modifier = modifier,
            style = mergedStyle,
            color = resolvedColor,
            overflow = overflow,
            maxLines = maxLines,
            minLines = minLines,
            onTextLayout = onTextLayout,
        )
    } else {
        BasicText(
            text = text,
            modifier = modifier,
            style = mergedStyle,
            overflow = overflow,
            softWrap = false,
            maxLines = maxLines,
            minLines = minLines,
            onTextLayout = onTextLayout,
        )
    }
}

@Composable
fun Icon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    val resolvedTint = tint.takeOrElse { LocalContentColor.current.takeOrElse { AppColors.text } }
    UnstyledIcon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = resolvedTint,
    )
}

@Composable
fun Icon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    val resolvedTint = tint.takeOrElse { LocalContentColor.current.takeOrElse { AppColors.text } }
    UnstyledIcon(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = resolvedTint,
    )
}

@Composable
fun Icon(
    bitmap: ImageBitmap,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    val resolvedTint = tint.takeOrElse { LocalContentColor.current.takeOrElse { AppColors.text } }
    UnstyledIcon(
        imageBitmap = bitmap,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = resolvedTint,
    )
}

/** Shared hairline border & surface sheen helpers for crisp dark/light elevation. */
internal fun mizukiHairlineColor(alpha: Float = 0.09f): Color =
    if (AppColors.isDark) Color.White.copy(alpha = alpha) else Color.Black.copy(alpha = alpha)

internal fun mizukiSheenBrush(base: Color, topLift: Float = 0.06f): Brush =
    if (AppColors.isDark) {
        Brush.verticalGradient(
            listOf(
                Color(
                    red = (base.red + topLift).coerceAtMost(1f),
                    green = (base.green + topLift).coerceAtMost(1f),
                    blue = (base.blue + topLift * 1.05f).coerceAtMost(1f),
                    alpha = base.alpha,
                ),
                base,
            ),
        )
    } else {
        Brush.verticalGradient(listOf(base, base))
    }

// ── Progress Indicators ───────────────────────────────────────────────────────

@Composable
fun CircularProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = AppColors.accent,
    strokeWidth: Dp = 3.dp,
    trackColor: Color = Color.Transparent,
    strokeCap: StrokeCap = StrokeCap.Round,
) {
    val transition = rememberInfiniteTransition(label = "unstyledSpinner")
    val startAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "spinnerStart",
    )
    UnstyledProgress(modifier = modifier.size(36.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            if (trackColor.alpha > 0f) {
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = strokeCap),
                )
            }
            drawArc(
                color = color,
                startAngle = startAngle,
                sweepAngle = 250f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = strokeCap),
            )
        }
    }
}

@Composable
fun CircularProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = AppColors.accent,
    strokeWidth: Dp = 3.dp,
    trackColor: Color = color.copy(alpha = 0.2f),
    strokeCap: StrokeCap = StrokeCap.Round,
) {
    val clamped = progress().coerceIn(0f, 1f)
    UnstyledProgress(progress = clamped, modifier = modifier.size(36.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            if (trackColor.alpha > 0f) {
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = strokeCap),
                )
            }
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = clamped * 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = strokeCap),
            )
        }
    }
}

@Composable
fun LinearProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = AppColors.accent,
    trackColor: Color = color.copy(alpha = 0.18f),
    strokeCap: StrokeCap = StrokeCap.Round,
) {
    val transition = rememberInfiniteTransition(label = "unstyledLinearProgress")
    val offset by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1150, easing = LinearEasing), RepeatMode.Restart),
        label = "linearOffset",
    )
    UnstyledProgress(
        modifier = modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(CircleShape)
            .background(trackColor),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val start = (offset * w).coerceIn(0f, w)
            val end = ((offset + 0.35f) * w).coerceIn(0f, w)
            if (end > start) {
                drawLine(
                    color = color,
                    start = Offset(start, size.height / 2f),
                    end = Offset(end, size.height / 2f),
                    strokeWidth = size.height,
                    cap = strokeCap,
                )
            }
        }
    }
}

@Composable
fun LinearProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = AppColors.accent,
    trackColor: Color = color.copy(alpha = 0.18f),
    strokeCap: StrokeCap = StrokeCap.Round,
) {
    val clamped = progress().coerceIn(0f, 1f)
    UnstyledProgress(
        progress = clamped,
        modifier = modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(CircleShape)
            .background(trackColor),
    ) {
        Indicator(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(clamped)
                .clip(if (strokeCap == StrokeCap.Round) CircleShape else RoundedCornerShape(0.dp))
                .background(color),
        )
    }
}

// ── Buttons ───────────────────────────────────────────────────────────────────

@Immutable
data class MizukiButtonColors(
    val containerColor: Color,
    val contentColor: Color,
    val disabledContainerColor: Color,
    val disabledContentColor: Color,
)

object ButtonDefaults {
    val ContentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
    val TextButtonContentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    val shape: Shape = MizukiSquircleShape(999.dp)
    val textShape: Shape = MizukiSquircleShape(12.dp)
    val outlinedShape: Shape = MizukiSquircleShape(999.dp)

    @Composable
    fun buttonColors(
        containerColor: Color = AppColors.accent,
        contentColor: Color = AppColors.onAccent,
        disabledContainerColor: Color = AppColors.surfaceVariant,
        disabledContentColor: Color = AppColors.textDim,
    ) = MizukiButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)

    @Composable
    fun textButtonColors(
        containerColor: Color = Color.Transparent,
        contentColor: Color = AppColors.accent,
        disabledContainerColor: Color = Color.Transparent,
        disabledContentColor: Color = AppColors.textDim,
    ) = MizukiButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)

    @Composable
    fun outlinedButtonColors(
        containerColor: Color = Color.Transparent,
        contentColor: Color = AppColors.text,
        disabledContainerColor: Color = Color.Transparent,
        disabledContentColor: Color = AppColors.textDim,
    ) = MizukiButtonColors(containerColor, contentColor, disabledContainerColor, disabledContentColor)

    @Composable
    fun outlinedButtonBorder(enabled: Boolean = true): BorderStroke =
        BorderStroke(1.dp, if (enabled) mizukiHairlineColor(0.16f) else mizukiHairlineColor(0.06f))

    @Composable
    fun buttonElevation(
        defaultElevation: Dp = 0.dp,
        pressedElevation: Dp = 0.dp,
        disabledElevation: Dp = 0.dp,
    ): Dp = defaultElevation
}

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.shape,
    colors: MizukiButtonColors = ButtonDefaults.buttonColors(),
    border: BorderStroke? = null,
    elevation: Dp = 0.dp,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val inter = interactionSource ?: remember { MutableInteractionSource() }
    val reduceMotion = rememberMizukiReduceMotion()
    val container = if (enabled) colors.containerColor else colors.disabledContainerColor
    val fg = if (enabled) colors.contentColor else colors.disabledContentColor
    UnstyledButton(
        onClick = onClick,
        enabled = enabled,
        contentPadding = contentPadding,
        interactionSource = inter,
        modifier = modifier
            .defaultMinSize(minWidth = 56.dp, minHeight = 42.dp)
            .mizukiPressFeedback(inter, pressedScale = 0.965f, hoveredScale = 1.018f, reduceMotion = reduceMotion)
            .clip(shape)
            .background(container, shape)
            .then(
                if (border != null) Modifier.border(border, shape)
                else if (container.alpha >= 0.85f && container != AppColors.accent) Modifier.border(1.dp, mizukiHairlineColor(0.08f), shape)
                else Modifier,
            )
            .hoverable(inter, enabled = enabled),
    ) {
        ProvideContentColor(fg) {
            ProvideTextStyle(
                LocalTextStyle.current.copy(
                    color = fg,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    letterSpacing = (-0.15).sp,
                ),
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content,
                )
            }
        }
    }
}

@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.textShape,
    colors: MizukiButtonColors = ButtonDefaults.textButtonColors(),
    border: BorderStroke? = null,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) = Button(
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    shape = shape,
    colors = colors,
    border = border,
    contentPadding = contentPadding,
    interactionSource = interactionSource,
    content = content,
)

@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.outlinedShape,
    colors: MizukiButtonColors = ButtonDefaults.outlinedButtonColors(),
    border: BorderStroke? = ButtonDefaults.outlinedButtonBorder(enabled),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) = Button(
    onClick = onClick,
    modifier = modifier,
    enabled = enabled,
    shape = shape,
    colors = colors,
    border = border,
    contentPadding = contentPadding,
    interactionSource = interactionSource,
    content = content,
)

@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val inter = interactionSource ?: remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val reduceMotion = rememberMizukiReduceMotion()
    val hoverBg by animateColorAsState(
        targetValue = if (hovered && enabled) AppColors.text.copy(alpha = 0.08f) else Color.Transparent,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "iconBtnBg",
    )
    UnstyledButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = inter,
        modifier = modifier
            .size(44.dp)
            .mizukiPressFeedback(inter, pressedScale = 0.92f, hoveredScale = 1.04f, reduceMotion = reduceMotion)
            .clip(CircleShape)
            .background(hoverBg, CircleShape)
            .hoverable(inter, enabled = enabled),
    ) {
        ProvideContentColor(
            LocalContentColor.current.takeOrElse { AppColors.text }.let {
                if (enabled) it else it.copy(alpha = 0.38f)
            },
        ) {
            content()
        }
    }
}

// ── Surface & Divider ─────────────────────────────────────────────────────────

@Composable
fun Surface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(0.dp),
    color: Color = AppColors.surface,
    contentColor: Color = AppColors.text,
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .then(if (shadowElevation > 0.dp) Modifier.shadow(shadowElevation, shape, clip = false) else Modifier)
            .clip(shape)
            .background(color, shape)
            .then(if (border != null) Modifier.border(border, shape) else Modifier),
    ) {
        ProvideContentColor(contentColor) {
            content()
        }
    }
}

@Composable
fun Surface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(0.dp),
    color: Color = AppColors.surface,
    contentColor: Color = AppColors.text,
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val inter = interactionSource ?: remember { MutableInteractionSource() }
    val reduceMotion = rememberMizukiReduceMotion()
    Box(
        modifier = modifier
            .then(if (shadowElevation > 0.dp) Modifier.shadow(shadowElevation, shape, clip = false) else Modifier)
            .mizukiPressFeedback(inter, pressedScale = 0.98f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
            .clip(shape)
            .background(color, shape)
            .then(if (border != null) Modifier.border(border, shape) else Modifier)
            .hoverable(inter, enabled = enabled)
            .clickable(enabled = enabled, interactionSource = inter, indication = null, role = Role.Button, onClick = onClick),
    ) {
        ProvideContentColor(contentColor) {
            content()
        }
    }
}

@Immutable
data class MizukiCardColors(
    val containerColor: Color,
    val contentColor: Color,
)

object CardDefaults {
    @Composable
    fun cardColors(
        containerColor: Color = AppColors.surface,
        contentColor: Color = AppColors.text,
    ) = MizukiCardColors(containerColor, contentColor)
}

@Composable
fun Card(
    modifier: Modifier = Modifier,
    shape: Shape = MizukiSquircleShape(18.dp),
    colors: MizukiCardColors = CardDefaults.cardColors(),
    border: BorderStroke? = BorderStroke(1.dp, mizukiHairlineColor(0.075f)),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .clip(shape)
            .background(mizukiSheenBrush(colors.containerColor, topLift = 0.035f), shape)
            .then(if (border != null) Modifier.border(border, shape) else Modifier),
    ) {
        ProvideContentColor(colors.contentColor) {
            content()
        }
    }
}

@Composable
fun HorizontalDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 1.dp,
    color: Color = AppColors.border,
) {
    UnstyledHorizontalSeparator(color = color, modifier = modifier, thickness = thickness)
}

// ── Text Fields ───────────────────────────────────────────────────────────────

@Immutable
data class MizukiTextFieldColors(
    val focusedContainerColor: Color,
    val unfocusedContainerColor: Color,
    val disabledContainerColor: Color,
    val focusedBorderColor: Color,
    val unfocusedBorderColor: Color,
    val errorBorderColor: Color,
    val focusedTextColor: Color,
    val unfocusedTextColor: Color,
    val disabledTextColor: Color,
    val cursorColor: Color,
    val placeholderColor: Color,
    val focusedLabelColor: Color,
    val unfocusedLabelColor: Color,
    val iconColor: Color,
)

object OutlinedTextFieldDefaults {
    @Composable
    fun colors(
        focusedTextColor: Color = AppColors.text,
        unfocusedTextColor: Color = AppColors.text,
        disabledTextColor: Color = AppColors.textDim,
        errorTextColor: Color = AppColors.text,
        focusedContainerColor: Color = AppColors.surfaceVariant.copy(alpha = 0.85f),
        unfocusedContainerColor: Color = AppColors.surfaceVariant.copy(alpha = 0.52f),
        disabledContainerColor: Color = AppColors.surface.copy(alpha = 0.35f),
        cursorColor: Color = AppColors.accent,
        errorCursorColor: Color = AppColors.error,
        focusedBorderColor: Color = AppColors.accent.copy(alpha = 0.90f),
        unfocusedBorderColor: Color = mizukiHairlineColor(0.11f),
        disabledBorderColor: Color = mizukiHairlineColor(0.05f),
        errorBorderColor: Color = AppColors.error,
        focusedPlaceholderColor: Color = AppColors.textDim,
        unfocusedPlaceholderColor: Color = AppColors.textDim,
        focusedLabelColor: Color = AppColors.accent,
        unfocusedLabelColor: Color = AppColors.textMuted,
        focusedLeadingIconColor: Color = AppColors.textMuted,
        unfocusedLeadingIconColor: Color = AppColors.textMuted,
        focusedTrailingIconColor: Color = AppColors.textMuted,
        unfocusedTrailingIconColor: Color = AppColors.textMuted,
        focusedIndicatorColor: Color = focusedBorderColor,
        unfocusedIndicatorColor: Color = unfocusedBorderColor,
        errorIndicatorColor: Color = errorBorderColor,
        disabledIndicatorColor: Color = disabledBorderColor,
    ) = MizukiTextFieldColors(
        focusedContainerColor = focusedContainerColor,
        unfocusedContainerColor = unfocusedContainerColor,
        disabledContainerColor = disabledContainerColor,
        focusedBorderColor = focusedBorderColor,
        unfocusedBorderColor = unfocusedBorderColor,
        errorBorderColor = errorBorderColor,
        focusedTextColor = focusedTextColor,
        unfocusedTextColor = unfocusedTextColor,
        disabledTextColor = disabledTextColor,
        cursorColor = cursorColor,
        placeholderColor = unfocusedPlaceholderColor,
        focusedLabelColor = focusedLabelColor,
        unfocusedLabelColor = unfocusedLabelColor,
        iconColor = unfocusedLeadingIconColor,
    )
}

object TextFieldDefaults {
    @Composable
    fun colors(
        focusedTextColor: Color = AppColors.text,
        unfocusedTextColor: Color = AppColors.text,
        disabledTextColor: Color = AppColors.textDim,
        focusedContainerColor: Color = AppColors.surfaceVariant.copy(alpha = 0.65f),
        unfocusedContainerColor: Color = AppColors.surfaceVariant.copy(alpha = 0.48f),
        disabledContainerColor: Color = AppColors.surface.copy(alpha = 0.4f),
        cursorColor: Color = AppColors.accent,
        focusedIndicatorColor: Color = Color.Transparent,
        unfocusedIndicatorColor: Color = Color.Transparent,
        disabledIndicatorColor: Color = Color.Transparent,
        errorIndicatorColor: Color = AppColors.error,
        focusedPlaceholderColor: Color = AppColors.textDim,
        unfocusedPlaceholderColor: Color = AppColors.textDim,
        focusedLabelColor: Color = AppColors.accent,
        unfocusedLabelColor: Color = AppColors.textMuted,
    ) = OutlinedTextFieldDefaults.colors(
        focusedTextColor = focusedTextColor,
        unfocusedTextColor = unfocusedTextColor,
        disabledTextColor = disabledTextColor,
        focusedContainerColor = focusedContainerColor,
        unfocusedContainerColor = unfocusedContainerColor,
        disabledContainerColor = disabledContainerColor,
        cursorColor = cursorColor,
        focusedBorderColor = focusedIndicatorColor,
        unfocusedBorderColor = unfocusedIndicatorColor,
        errorBorderColor = errorIndicatorColor,
        focusedPlaceholderColor = focusedPlaceholderColor,
        unfocusedPlaceholderColor = unfocusedPlaceholderColor,
        focusedLabelColor = focusedLabelColor,
        unfocusedLabelColor = unfocusedLabelColor,
    )
}

@Composable
fun OutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = MizukiSquircleShape(14.dp),
    colors: MizukiTextFieldColors = OutlinedTextFieldDefaults.colors(),
) {
    val inter = interactionSource ?: remember { MutableInteractionSource() }
    val focused by inter.collectIsFocusedAsState()
    val reduceMotion = rememberMizukiReduceMotion()
    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> colors.errorBorderColor
            focused -> colors.focusedBorderColor
            else -> colors.unfocusedBorderColor
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "fieldBorder",
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.disabledContainerColor
            focused -> colors.focusedContainerColor
            else -> colors.unfocusedContainerColor
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "fieldBg",
    )
    val fgColor = when {
        !enabled -> colors.disabledTextColor
        focused -> colors.focusedTextColor
        else -> colors.unfocusedTextColor
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (label != null) {
            ProvideContentColor(if (isError) colors.errorBorderColor else if (focused) colors.focusedLabelColor else colors.unfocusedLabelColor) {
                ProvideTextStyle(LocalTextStyle.current.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium)) {
                    Box(Modifier.padding(start = 2.dp)) { label() }
                }
            }
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            readOnly = readOnly,
            textStyle = textStyle.copy(color = fgColor),
            cursorBrush = SolidColor(if (isError) colors.errorBorderColor else colors.cursorColor),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            interactionSource = inter,
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 46.dp)
                        .clip(shape)
                        .background(bgColor, shape)
                        .then(
                            if (borderColor.alpha > 0f) {
                                Modifier.border(if (focused || isError) 1.5.dp else 1.dp, borderColor, shape)
                            } else {
                                Modifier
                            },
                        )
                        .padding(horizontal = 14.dp, vertical = if (singleLine) 10.dp else 12.dp),
                    verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (leadingIcon != null) {
                        ProvideContentColor(colors.iconColor) { leadingIcon() }
                    }
                    if (prefix != null) {
                        ProvideContentColor(AppColors.textMuted) { prefix() }
                    }
                    Box(Modifier.weight(1f), contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart) {
                        if (value.isEmpty() && placeholder != null) {
                            ProvideContentColor(colors.placeholderColor) {
                                ProvideTextStyle(textStyle.copy(color = colors.placeholderColor)) {
                                    placeholder()
                                }
                            }
                        }
                        innerTextField()
                    }
                    if (suffix != null) {
                        ProvideContentColor(AppColors.textMuted) { suffix() }
                    }
                    if (trailingIcon != null) {
                        ProvideContentColor(colors.iconColor) { trailingIcon() }
                    }
                }
            },
        )
        if (supportingText != null) {
            ProvideContentColor(if (isError) colors.errorBorderColor else AppColors.textMuted) {
                ProvideTextStyle(LocalTextStyle.current.copy(fontSize = 11.5.sp)) {
                    Box(Modifier.padding(start = 4.dp)) { supportingText() }
                }
            }
        }
    }
}

@Composable
fun TextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = MizukiSquircleShape(14.dp),
    colors: MizukiTextFieldColors = TextFieldDefaults.colors(),
) = OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    modifier = modifier,
    enabled = enabled,
    readOnly = readOnly,
    textStyle = textStyle,
    label = label,
    placeholder = placeholder,
    leadingIcon = leadingIcon,
    trailingIcon = trailingIcon,
    prefix = prefix,
    suffix = suffix,
    supportingText = supportingText,
    isError = isError,
    visualTransformation = visualTransformation,
    keyboardOptions = keyboardOptions,
    keyboardActions = keyboardActions,
    singleLine = singleLine,
    maxLines = maxLines,
    minLines = minLines,
    interactionSource = interactionSource,
    shape = shape,
    colors = colors,
)

// ── Checkbox, RadioButton, FilterChip, Slider ─────────────────────────────────

@Immutable
data class MizukiCheckboxColors(
    val checkedColor: Color,
    val uncheckedColor: Color,
    val checkmarkColor: Color,
)

object CheckboxDefaults {
    @Composable
    fun colors(
        checkedColor: Color = AppColors.accent,
        uncheckedColor: Color = AppColors.textMuted,
        checkmarkColor: Color = AppColors.onAccent,
    ) = MizukiCheckboxColors(checkedColor, uncheckedColor, checkmarkColor)
}

@Composable
fun Checkbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: MizukiCheckboxColors = CheckboxDefaults.colors(),
    interactionSource: MutableInteractionSource? = null,
) {
    val bg = if (checked) colors.checkedColor else Color.Transparent
    val stroke = if (checked) colors.checkedColor else colors.uncheckedColor
    UnstyledCheckbox(
        checked = checked,
        onCheckedChange = { if (onCheckedChange != null) onCheckedChange(it) },
        enabled = enabled && onCheckedChange != null,
        interactionSource = interactionSource,
        modifier = modifier
            .size(22.dp)
            .squircleBackground(color = bg, cornerRadius = 6.dp)
            .squircleClip(cornerRadius = 6.dp)
            .border(1.5.dp, stroke.copy(alpha = if (enabled) 1f else 0.4f), MizukiSquircleShape(6.dp)),
    ) {
        CheckedIndicator {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    Lucide.Check,
                    contentDescription = null,
                    tint = colors.checkmarkColor,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Immutable
data class MizukiRadioButtonColors(
    val selectedColor: Color,
    val unselectedColor: Color,
)

object RadioButtonDefaults {
    @Composable
    fun colors(
        selectedColor: Color = AppColors.accent,
        unselectedColor: Color = AppColors.textMuted,
    ) = MizukiRadioButtonColors(selectedColor, unselectedColor)
}

@Composable
fun RadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: MizukiRadioButtonColors = RadioButtonDefaults.colors(),
) {
    val ringColor = (if (selected) colors.selectedColor else colors.unselectedColor)
        .copy(alpha = if (enabled) 1f else 0.4f)
    Box(
        modifier = modifier
            .size(22.dp)
            .clip(CircleShape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(enabled = enabled, role = Role.RadioButton, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .border(2.dp, ringColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Box(
                Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(ringColor),
            )
        }
    }
}

@Immutable
data class MizukiFilterChipColors(
    val containerColor: Color,
    val labelColor: Color,
    val selectedContainerColor: Color,
    val selectedLabelColor: Color,
)

object FilterChipDefaults {
    @Composable
    fun filterChipColors(
        containerColor: Color = AppColors.surfaceVariant,
        labelColor: Color = AppColors.textMuted,
        selectedContainerColor: Color = AppColors.accent,
        selectedLabelColor: Color = AppColors.onAccent,
    ) = MizukiFilterChipColors(containerColor, labelColor, selectedContainerColor, selectedLabelColor)
}

@Composable
fun FilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null,
    shape: Shape = MizukiSquircleShape(12.dp),
    colors: MizukiFilterChipColors = FilterChipDefaults.filterChipColors(),
    border: BorderStroke? = BorderStroke(1.dp, if (selected) Color.Transparent else mizukiHairlineColor(0.10f)),
) {
    val inter = remember { MutableInteractionSource() }
    val reduceMotion = rememberMizukiReduceMotion()
    val bg by animateColorAsState(
        targetValue = if (selected) colors.selectedContainerColor else colors.containerColor,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "chipBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) colors.selectedLabelColor else colors.labelColor,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "chipFg",
    )
    Row(
        modifier = modifier
            .heightIn(min = 36.dp)
            .mizukiPressFeedback(inter, pressedScale = 0.95f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
            .clip(shape)
            .background(bg, shape)
            .then(if (border != null) Modifier.border(border, shape) else Modifier)
            .hoverable(inter, enabled = enabled)
            .clickable(enabled = enabled, interactionSource = inter, indication = null, role = Role.Checkbox, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ProvideContentColor(fg) {
            ProvideTextStyle(LocalTextStyle.current.copy(color = fg, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium, fontSize = 12.5.sp)) {
                leadingIcon?.invoke()
                label()
            }
        }
    }
}

@Immutable
data class MizukiSliderColors(
    val thumbColor: Color,
    val activeTrackColor: Color,
    val inactiveTrackColor: Color,
    val disabledThumbColor: Color,
    val disabledActiveTrackColor: Color,
    val disabledInactiveTrackColor: Color,
)

object SliderDefaults {
    @Composable
    fun colors(
        thumbColor: Color = AppColors.accent,
        activeTrackColor: Color = AppColors.accent,
        inactiveTrackColor: Color = AppColors.text.copy(alpha = 0.16f),
        activeTickColor: Color = Color.Transparent,
        inactiveTickColor: Color = Color.Transparent,
        disabledThumbColor: Color = AppColors.textDim,
        disabledActiveTrackColor: Color = AppColors.textDim,
        disabledInactiveTrackColor: Color = AppColors.text.copy(alpha = 0.08f),
    ) = MizukiSliderColors(
        thumbColor = thumbColor,
        activeTrackColor = activeTrackColor,
        inactiveTrackColor = inactiveTrackColor,
        disabledThumbColor = disabledThumbColor,
        disabledActiveTrackColor = disabledActiveTrackColor,
        disabledInactiveTrackColor = disabledInactiveTrackColor,
    )
}

@Composable
fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    colors: MizukiSliderColors = SliderDefaults.colors(),
    interactionSource: MutableInteractionSource? = null,
) {
    val active = if (enabled) colors.activeTrackColor else colors.disabledActiveTrackColor
    val inactive = if (enabled) colors.inactiveTrackColor else colors.disabledInactiveTrackColor
    val thumb = if (enabled) colors.thumbColor else colors.disabledThumbColor
    UnstyledSlider(
        value = value.coerceIn(valueRange.start, valueRange.endInclusive),
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth().height(32.dp),
        enabled = enabled,
        interactionSource = interactionSource,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        track = { state ->
            val frac = state.fraction.coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(inactive),
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(frac)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(active),
                )
            }
        },
        thumb = { state ->
            val thumbSize by animateDpAsState(
                targetValue = if (state.isDragging || state.isPressed) 22.dp else 18.dp,
                label = "sliderThumbSize",
            )
            Box(
                Modifier
                    .size(thumbSize)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(thumb)
                    .border(2.dp, AppColors.background.copy(alpha = 0.45f), CircleShape),
            )
        },
    )
}

// ── Dialog ────────────────────────────────────────────────────────────────────

@Composable
fun AlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    shape: Shape = MizukiSquircleShape(24.dp),
    containerColor: Color = AppColors.surface,
    iconContentColor: Color = AppColors.accent,
    titleContentColor: Color = AppColors.text,
    textContentColor: Color = AppColors.textMuted,
    tonalElevation: Dp = 0.dp,
) {
    UnstyledDialog(
        visible = true,
        onDismissRequest = onDismissRequest,
        properties = UnstyledDialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true),
        overlay = {
            Scrim(
                scrimColor = Color.Black.copy(alpha = 0.70f),
                enter = fadeIn(tween(160)),
                exit = fadeOut(tween(120)),
            )
        },
    ) {
        DialogPanel(
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.93f, animationSpec = tween(200)),
            exit = fadeOut(tween(110)) + scaleOut(targetScale = 0.95f, animationSpec = tween(120)),
            modifier = modifier
                .padding(horizontal = 24.dp)
                .widthIn(min = 290.dp, max = 468.dp)
                .shadow(24.dp, shape, ambientColor = Color.Black.copy(alpha = 0.65f), spotColor = Color.Black.copy(alpha = 0.65f))
                .clip(shape)
                .background(mizukiSheenBrush(containerColor, topLift = 0.055f), shape)
                .border(1.dp, mizukiHairlineColor(0.11f), shape)
                .padding(24.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (icon != null) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        ProvideContentColor(iconContentColor) { icon() }
                    }
                }
                if (title != null) {
                    ProvideContentColor(titleContentColor) {
                        ProvideTextStyle(LocalTextStyle.current.copy(color = titleContentColor, fontSize = 19.sp, fontWeight = FontWeight.Bold)) {
                            title()
                        }
                    }
                }
                if (text != null) {
                    ProvideContentColor(textContentColor) {
                        ProvideTextStyle(LocalTextStyle.current.copy(color = textContentColor, fontSize = 14.sp, lineHeight = 20.sp)) {
                            text()
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    dismissButton?.invoke()
                    confirmButton()
                }
            }
        }
    }
}

// ── ModalBottomSheet ──────────────────────────────────────────────────────────

@Composable
fun RangeSlider(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    enabled: Boolean = true,
    colors: MizukiSliderColors = SliderDefaults.colors(),
) {
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val startFrac = ((value.start - valueRange.start) / span).coerceIn(0f, 1f)
    val endFrac = ((value.endInclusive - valueRange.start) / span).coerceIn(startFrac, 1f)
    val active = if (enabled) colors.activeTrackColor else colors.disabledActiveTrackColor
    val inactive = if (enabled) colors.inactiveTrackColor else colors.disabledInactiveTrackColor
    val thumb = if (enabled) colors.thumbColor else colors.disabledThumbColor

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .pointerInput(valueRange, enabled, value) {
                if (!enabled) return@pointerInput
                detectDragGestures(
                    onDrag = { change, _ ->
                        change.consume()
                        val frac = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        val v = valueRange.start + frac * span
                        val distStart = kotlin.math.abs(v - value.start)
                        val distEnd = kotlin.math.abs(v - value.endInclusive)
                        if (distStart <= distEnd) {
                            onValueChange(v.coerceAtMost(value.endInclusive)..value.endInclusive)
                        } else {
                            onValueChange(value.start..v.coerceAtLeast(value.start))
                        }
                    },
                )
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        val trackW = maxWidth
        Box(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(inactive),
        )
        Box(
            Modifier
                .padding(start = trackW * startFrac)
                .width((trackW * (endFrac - startFrac)).coerceAtLeast(2.dp))
                .height(4.dp)
                .clip(CircleShape)
                .background(active),
        )
        Box(
            Modifier
                .padding(start = (trackW * startFrac - 8.dp).coerceAtLeast(0.dp))
                .size(16.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(thumb),
        )
        Box(
            Modifier
                .padding(start = (trackW * endFrac - 8.dp).coerceAtLeast(0.dp))
                .size(16.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(thumb),
        )
    }
}

@Stable
class MizukiSheetState(val skipPartiallyExpanded: Boolean = false) {
    internal var isVisible by mutableStateOf(true)
    suspend fun hide() {
        isVisible = false
    }
    suspend fun show() {
        isVisible = true
    }
    suspend fun expand() {
        isVisible = true
    }
}

@Composable
fun rememberModalBottomSheetState(
    skipPartiallyExpanded: Boolean = false,
): MizukiSheetState = remember(skipPartiallyExpanded) { MizukiSheetState(skipPartiallyExpanded) }

object BottomSheetDefaults {
    @Composable
    fun DragHandle(
        modifier: Modifier = Modifier,
        width: Dp = 36.dp,
        height: Dp = 4.dp,
        color: Color = AppColors.textDim.copy(alpha = 0.7f),
    ) {
        Box(
            modifier = modifier.fillMaxWidth().padding(vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .size(width = width, height = height)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
fun ModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: MizukiSheetState = rememberModalBottomSheetState(),
    sheetGesturesEnabled: Boolean = true,
    shape: Shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    containerColor: Color = AppColors.surface,
    contentColor: Color = AppColors.text,
    scrimColor: Color = Color.Black.copy(alpha = 0.68f),
    dragHandle: @Composable (() -> Unit)? = { BottomSheetDefaults.DragHandle() },
    content: @Composable ColumnScope.() -> Unit,
) {
    val unstyledState = rememberUnstyledSheetState(
        initialDetent = SheetDetent.Hidden,
        detents = listOf(SheetDetent.Hidden, SheetDetent.FullyExpanded),
    )
    LaunchedEffect(sheetState.isVisible) {
        unstyledState.targetDetent = if (sheetState.isVisible) SheetDetent.FullyExpanded else SheetDetent.Hidden
    }
    UnstyledModalBottomSheet(
        state = unstyledState,
        properties = UnstyledSheetProperties(dismissOnBackPress = true, dismissOnClickOutside = true),
        onDismiss = onDismissRequest,
        overlay = {
            Scrim(
                scrimColor = scrimColor,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(140)),
            )
        },
    ) {
        Sheet(
            modifier = modifier
                .fillMaxWidth()
                .shadow(24.dp, shape)
                .clip(shape)
                .background(mizukiSheenBrush(containerColor, topLift = 0.05f), shape)
                .border(1.dp, mizukiHairlineColor(0.09f), shape),
        ) {
            ProvideContentColor(contentColor) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (dragHandle != null) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            DragIndication(Modifier)
                            dragHandle()
                        }
                    }
                    content()
                }
            }
        }
    }
}

// ── DropdownMenu ──────────────────────────────────────────────────────────────

@Composable
fun DropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 4.dp),
    scrollState: ScrollState = rememberScrollState(),
    properties: PopupProperties = PopupProperties(focusable = true),
    containerColor: Color = AppColors.surface,
    shape: Shape = MizukiSquircleShape(18.dp),
    border: BorderStroke? = BorderStroke(1.dp, mizukiHairlineColor(0.11f)),
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!expanded) return
    val density = LocalDensity.current
    val provider = remember(offset, density) {
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: androidx.compose.ui.unit.IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize,
            ): IntOffset {
                val ox = with(density) { offset.x.roundToPx() }
                val oy = with(density) { offset.y.roundToPx() }
                val x = (anchorBounds.left + ox).coerceIn(8, (windowSize.width - popupContentSize.width - 8).coerceAtLeast(8))
                val belowY = anchorBounds.bottom + oy
                val y = if (belowY + popupContentSize.height <= windowSize.height - 8) {
                    belowY
                } else {
                    (anchorBounds.top - popupContentSize.height - oy).coerceAtLeast(8)
                }
                return IntOffset(x, y)
            }
        }
    }
    Popup(
        popupPositionProvider = provider,
        onDismissRequest = onDismissRequest,
        properties = properties,
    ) {
        Column(
            modifier = modifier
                .widthIn(min = 160.dp, max = 330.dp)
                .shadow(20.dp, shape, ambientColor = Color.Black.copy(alpha = 0.6f), spotColor = Color.Black.copy(alpha = 0.6f))
                .clip(shape)
                .background(mizukiSheenBrush(containerColor, topLift = 0.05f), shape)
                .then(if (border != null) Modifier.border(border, shape) else Modifier)
                .verticalScroll(scrollState)
                .padding(vertical = 6.dp),
            content = content,
        )
    }
}

@Composable
fun DropdownMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg = if (hovered && enabled) AppColors.surfaceVariant else Color.Transparent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 40.dp)
            .padding(horizontal = 6.dp)
            .squircleBackground(color = bg, cornerRadius = 10.dp)
            .squircleClip(cornerRadius = 10.dp)
            .hoverable(inter, enabled = enabled)
            .clickable(enabled = enabled, interactionSource = inter, indication = null, role = Role.Button, onClick = onClick)
            .padding(contentPadding)
            .alpha(if (enabled) 1f else 0.45f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (leadingIcon != null) {
            ProvideContentColor(AppColors.textMuted) {
                Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) { leadingIcon() }
            }
        }
        Box(Modifier.weight(1f)) {
            ProvideContentColor(AppColors.text) {
                ProvideTextStyle(LocalTextStyle.current.copy(color = AppColors.text, fontSize = 13.5.sp)) {
                    text()
                }
            }
        }
        if (trailingIcon != null) {
            ProvideContentColor(AppColors.textMuted) { trailingIcon() }
        }
    }
}

// ── Scaffold ──────────────────────────────────────────────────────────────────

@Composable
fun Scaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    containerColor: Color = AppColors.background,
    contentColor: Color = AppColors.text,
    contentWindowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    content: @Composable (PaddingValues) -> Unit,
) {
    ProvideContentColor(contentColor) {
        SubcomposeLayout(modifier = modifier.background(containerColor)) { constraints ->
            val layoutW = constraints.maxWidth
            val layoutH = constraints.maxHeight
            val loose = constraints.copy(minWidth = 0, minHeight = 0)

            val topPlaceables = subcompose("topBar", topBar).map { it.measure(loose) }
            val topH = topPlaceables.maxOfOrNull { it.height } ?: 0

            val bottomPlaceables = subcompose("bottomBar", bottomBar).map { it.measure(loose) }
            val bottomH = bottomPlaceables.maxOfOrNull { it.height } ?: 0

            val snackPlaceables = subcompose("snackbarHost", snackbarHost).map { it.measure(loose) }
            val fabPlaceables = subcompose("fab", floatingActionButton).map { it.measure(loose) }

            val padding = PaddingValues(
                top = topH.toDp(),
                bottom = bottomH.toDp(),
            )
            val bodyPlaceables = subcompose("content") { content(padding) }.map { it.measure(constraints) }

            layout(layoutW, layoutH) {
                bodyPlaceables.forEach { it.placeRelative(0, 0) }
                topPlaceables.forEach { it.placeRelative(0, 0) }
                bottomPlaceables.forEach { it.placeRelative(0, layoutH - bottomH) }
                snackPlaceables.forEach {
                    it.placeRelative((layoutW - it.width) / 2, layoutH - bottomH - it.height - 8.dp.roundToPx())
                }
                fabPlaceables.forEach {
                    it.placeRelative(layoutW - it.width - 16.dp.roundToPx(), layoutH - bottomH - it.height - 16.dp.roundToPx())
                }
            }
        }
    }
}

// ── Toast / Snackbar Host (replaces M3 Snackbar*) ─────────────────────────────

enum class SnackbarDuration { Short, Long, Indefinite }
enum class SnackbarResult { Dismissed, ActionPerformed }

interface SnackbarVisuals {
    val message: String
    val actionLabel: String?
    val withDismissAction: Boolean
    val duration: SnackbarDuration
}

@Stable
class SnackbarData internal constructor(
    val visuals: SnackbarVisuals,
    private val continuation: CancellableContinuation<SnackbarResult>,
) {
    fun performAction() {
        if (continuation.isActive) continuation.resume(SnackbarResult.ActionPerformed)
    }
    fun dismiss() {
        if (continuation.isActive) continuation.resume(SnackbarResult.Dismissed)
    }
}

@Stable
class SnackbarHostState {
    private val mutex = Mutex()
    var currentSnackbarData by mutableStateOf<SnackbarData?>(null)
        private set

    suspend fun showSnackbar(
        message: String,
        actionLabel: String? = null,
        withDismissAction: Boolean = false,
        duration: SnackbarDuration = if (actionLabel == null) SnackbarDuration.Short else SnackbarDuration.Indefinite,
    ): SnackbarResult = showSnackbar(
        object : SnackbarVisuals {
            override val message = message
            override val actionLabel = actionLabel
            override val withDismissAction = withDismissAction
            override val duration = duration
        },
    )

    suspend fun showSnackbar(visuals: SnackbarVisuals): SnackbarResult = mutex.withLock {
        try {
            val timeoutMs = when (visuals.duration) {
                SnackbarDuration.Short -> 3500L
                SnackbarDuration.Long -> 6000L
                SnackbarDuration.Indefinite -> Long.MAX_VALUE
            }
            if (timeoutMs == Long.MAX_VALUE) {
                suspendCancellableCoroutine { cont ->
                    currentSnackbarData = SnackbarData(visuals, cont)
                }
            } else {
                withTimeoutOrNull(timeoutMs) {
                    suspendCancellableCoroutine { cont ->
                        currentSnackbarData = SnackbarData(visuals, cont)
                    }
                } ?: SnackbarResult.Dismissed
            }
        } finally {
            currentSnackbarData = null
        }
    }
}

@Composable
fun SnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    snackbar: @Composable (SnackbarData) -> Unit,
) {
    val current = hostState.currentSnackbarData
    if (current != null) {
        Box(modifier = modifier) {
            snackbar(current)
        }
    }
}

// ── Pull-to-Refresh (replaces M3 PullToRefreshBox) ────────────────────────────

@Composable
fun MizukiPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    indicatorPaddingTop: Dp = 80.dp,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val thresholdPx = with(density) { 72.dp.toPx() }
    var pullPx by remember { mutableFloatStateOf(0f) }

    val connection = remember(isRefreshing, onRefresh, thresholdPx) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source == NestedScrollSource.UserInput && available.y > 0f && !isRefreshing) {
                    pullPx = (pullPx + available.y * 0.5f).coerceAtMost(thresholdPx * 1.4f)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && available.y < 0f && pullPx > 0f) {
                    val consumed = (-available.y).coerceAtMost(pullPx)
                    pullPx -= consumed
                    return Offset(0f, -consumed)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (pullPx >= thresholdPx && !isRefreshing) {
                    pullPx = 0f
                    onRefresh()
                } else {
                    pullPx = 0f
                }
                return Velocity.Zero
            }
        }
    }

    Box(modifier = modifier.nestedScroll(connection)) {
        content()
        val showIndicator = isRefreshing || pullPx > 12f
        if (showIndicator) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = indicatorPaddingTop)
                    .size(40.dp)
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(AppColors.surface),
                contentAlignment = Alignment.Center,
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = AppColors.accent,
                        strokeWidth = 2.5.dp,
                    )
                } else {
                    CircularProgressIndicator(
                        progress = { (pullPx / thresholdPx).coerceIn(0f, 1f) },
                        modifier = Modifier.size(20.dp),
                        color = AppColors.accent,
                        strokeWidth = 2.5.dp,
                        trackColor = AppColors.border,
                    )
                }
            }
        }
    }
}
