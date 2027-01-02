package com.r3ap3redit.anisurgex.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.platform.isAndroidTvPlatform
import com.r3ap3redit.anisurgex.theme.AppColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.squircle.SquircleDefaults
import top.yukonga.miuix.kmp.squircle.addSquircleRect
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

/**
 * Single source of truth for Mizuki's Borderless Dark Cinema design tokens
 * and reusable building blocks (built on Miuix squircles + Lucide icons).
 */
object MizukiSpace {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 20.dp
    val xxl: Dp = 24.dp
    val xxxl: Dp = 32.dp
}

/** Material3 `shape` stand-in that draws the same Miuix squircle path as [squircleClip]. */
data class MizukiSquircleShape(val cornerRadius: Dp) : Shape {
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

object MizukiShape {
    val Pill: Shape = MizukiSquircleShape(999.dp)
    val ControlRadius: Dp = 12.dp
    val MediaRadius: Dp = 14.dp
    val CardRadius: Dp = 20.dp
    val SheetRadius: Dp = 24.dp
}

object MizukiMotion {
    const val EnterMs = 220
    const val ExitMs = 150
    val EnterEasing = FastOutSlowInEasing
    val ExitEasing = FastOutLinearInEasing
    val PressSpring = spring<Float>(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)
    val SnappySpring = spring<Float>(dampingRatio = 0.80f, stiffness = 420f)
    val GentleSpring = spring<Float>(dampingRatio = 0.85f, stiffness = 300f)
}

/** Optional override for tests/previews; null falls back to system MotionDurationScale. */
val LocalMizukiReduceMotion = compositionLocalOf<Boolean?> { null }

@Composable
fun rememberMizukiReduceMotion(): Boolean {
    LocalMizukiReduceMotion.current?.let { return it }
    val scale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    return scale == 0f
}

/** Shared OpenUI-derived motion tokens and helpers across all Mizuki screens. */
object MizukiOpenUiMotion {
    val DecelEasing = CubicBezierEasing(0.18f, 0.83f, 0.22f, 1.0f)
    val OvershootEasing = CubicBezierEasing(0.28f, 0.89f, 0.25f, 1.04f)
    val PopEasing = CubicBezierEasing(0.25f, 1.45f, 0.36f, 1.0f)
    val ExitEasing = FastOutLinearInEasing

    const val SurfaceColorMs = 160
    const val ChevronRotateMs = 150
    const val CardRiseMs = 260
    const val FadeEnterMs = 180
    const val FadeExitMs = 120
    const val StaggerStepMs = 35
    const val MaxStaggerIndex = 6

    val SegmentSpring = spring<Dp>(0.82f, 460f)
    val DisclosureSpring = spring<IntSize>(0.88f, 420f)
    val CheckPopSpring = spring<Float>(0.62f, 500f)

    fun colorSpec(reduceMotion: Boolean): TweenSpec<Color> =
        tween(if (reduceMotion) 0 else SurfaceColorMs)

    fun floatSpec(durationMs: Int, reduceMotion: Boolean): TweenSpec<Float> =
        tween(if (reduceMotion) 0 else durationMs, easing = DecelEasing)

    fun dpSpring(reduceMotion: Boolean): FiniteAnimationSpec<Dp> =
        if (reduceMotion) tween(0) else SegmentSpring
}

fun Modifier.mizukiCardEntrance(
    index: Int,
    key: Any = Unit,
    riseDistance: Dp = 10.dp,
    reduceMotion: Boolean? = null,
): Modifier = composed {
    val reduced = reduceMotion ?: rememberMizukiReduceMotion()
    if (reduced) return@composed this

    val risePx = with(LocalDensity.current) { riseDistance.toPx() }
    val alphaAnim = remember(key) { Animatable(0f) }
    val offsetYAnim = remember(key) { Animatable(risePx) }

    LaunchedEffect(key, index) {
        val delayMs = index.coerceIn(0, MizukiOpenUiMotion.MaxStaggerIndex) * MizukiOpenUiMotion.StaggerStepMs.toLong()
        if (delayMs > 0L) delay(delayMs)
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(MizukiOpenUiMotion.FadeEnterMs, easing = MizukiOpenUiMotion.DecelEasing),
            )
        }
        launch {
            offsetYAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(MizukiOpenUiMotion.CardRiseMs, easing = MizukiOpenUiMotion.DecelEasing),
            )
        }
    }

    this.graphicsLayer {
        alpha = alphaAnim.value
        translationY = offsetYAnim.value
    }
}

fun Modifier.mizukiPressFeedback(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.97f,
    hoveredScale: Float = 1.015f,
    reduceMotion: Boolean? = null,
): Modifier = composed {
    val reduced = reduceMotion ?: rememberMizukiReduceMotion()
    if (reduced) {
        this
    } else {
        mizukiPressScale(
            interactionSource = interactionSource,
            pressedScale = pressedScale,
            hoveredScale = hoveredScale,
        )
    }
}

@Composable
fun MizukiExpandableContent(
    visible: Boolean,
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = rememberMizukiReduceMotion(),
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (reduceMotion) {
            EnterTransition.None
        } else {
            expandVertically(
                animationSpec = MizukiOpenUiMotion.DisclosureSpring,
                expandFrom = Alignment.Top,
            ) + fadeIn(tween(MizukiOpenUiMotion.FadeEnterMs, easing = MizukiOpenUiMotion.DecelEasing))
        },
        exit = if (reduceMotion) {
            ExitTransition.None
        } else {
            shrinkVertically(
                animationSpec = tween(160, easing = MizukiOpenUiMotion.ExitEasing),
                shrinkTowards = Alignment.Top,
            ) + fadeOut(tween(110, easing = MizukiOpenUiMotion.ExitEasing))
        },
        content = content,
    )
}

@Composable
fun rememberMizukiChevronRotation(
    expanded: Boolean,
    reduceMotion: Boolean = rememberMizukiReduceMotion(),
): Float {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(
            durationMillis = if (reduceMotion) 0 else MizukiOpenUiMotion.ChevronRotateMs,
            easing = MizukiOpenUiMotion.DecelEasing,
        ),
        label = "mizukiChevronRotation",
    )
    return rotation
}

enum class MizukiWindowClass { Compact, Medium, Expanded }

fun mizukiWindowClass(width: Dp): MizukiWindowClass = when {
    width < 600.dp -> MizukiWindowClass.Compact
    width < 960.dp -> MizukiWindowClass.Medium
    else -> MizukiWindowClass.Expanded
}

enum class MizukiButtonVariant { Primary, Secondary, Destructive }

/** Spring press/hover scale modifier shared across buttons, pills, and cards. */
@Composable
fun Modifier.mizukiPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.96f,
    hoveredScale: Float = 1.02f,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> pressedScale
            hovered -> hoveredScale
            else -> 1f
        },
        animationSpec = MizukiMotion.PressSpring,
        label = "mizukiPressScale",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** Unified borderless pill button with spring press/hover feedback. */
@Composable
fun MizukiButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: MizukiButtonVariant = MizukiButtonVariant.Primary,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 46.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp),
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = when (variant) {
            MizukiButtonVariant.Primary -> if (enabled) AppColors.accent else AppColors.surfaceVariant
            MizukiButtonVariant.Secondary -> if (enabled) AppColors.surfaceVariant else AppColors.surface
            MizukiButtonVariant.Destructive -> if (enabled) AppColors.error.copy(alpha = 0.90f) else AppColors.surfaceVariant
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "mizukiButtonBg",
    )
    val fg by animateColorAsState(
        targetValue = when (variant) {
            MizukiButtonVariant.Primary -> if (enabled) AppColors.onAccent else AppColors.textDim
            MizukiButtonVariant.Secondary -> if (enabled) AppColors.text else AppColors.textDim
            MizukiButtonVariant.Destructive -> if (enabled) Color.White else AppColors.textDim
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "mizukiButtonFg",
    )
    Row(
        modifier = modifier
            .height(height.coerceAtLeast(44.dp))
            .mizukiPressFeedback(interaction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
            .squircleBackground(color = bg, cornerRadius = 999.dp)
            .squircleClip(cornerRadius = 999.dp)
            .hoverable(interaction)
            .then(
                if (isAndroidTvPlatform) {
                    Modifier.tvFocusableClick(
                        enabled = enabled,
                        shape = MizukiSquircleShape(999.dp),
                        interactionSource = interaction,
                        onClick = onClick,
                    )
                } else {
                    Modifier.clickable(enabled = enabled, interactionSource = interaction, indication = null, onClick = onClick)
                },
            )
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(17.dp))
        }
        Text(
            text = label,
            color = fg,
            fontSize = 14.sp,
            fontWeight = if (variant == MizukiButtonVariant.Primary) FontWeight.Bold else FontWeight.SemiBold,
            letterSpacing = (-0.2).sp,
            maxLines = 1,
        )
    }
}

/** Borderless monochrome filter/category pill that inverts to white when selected. */
@Composable
fun MizukiChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    count: Int? = null,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = when {
            selected -> AppColors.accent
            hovered -> AppColors.surfaceVariant
            else -> AppColors.surface
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "mizukiChipBg",
    )
    val fg by animateColorAsState(
        targetValue = when {
            selected -> AppColors.onAccent
            hovered -> AppColors.text
            else -> AppColors.textMuted
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "mizukiChipFg",
    )
    Row(
        modifier = modifier
            .heightIn(min = 44.dp)
            .mizukiPressFeedback(interaction, pressedScale = 0.94f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
            .squircleBackground(color = bg, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .then(
                if (!selected) Modifier.border(1.dp, mizukiHairlineColor(0.09f), MizukiSquircleShape(14.dp))
                else Modifier,
            )
            .hoverable(interaction)
            .then(
                if (isAndroidTvPlatform) {
                    Modifier.tvFocusableClick(
                        shape = MizukiSquircleShape(14.dp),
                        interactionSource = interaction,
                        onClick = onClick,
                    )
                } else {
                    Modifier.clickable(interactionSource = interaction, indication = null, onClick = onClick)
                },
            )
            .padding(horizontal = 15.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(15.dp))
        }
        Text(
            text = label,
            color = fg,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
        )
        if (count != null && count > 0) {
            Text(
                text = count.toString(),
                color = if (selected) fg.copy(alpha = 0.68f) else AppColors.textDim,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

/** Borderless tonal card built on Miuix continuous squircle corners. */
@Composable
fun MizukiCard(
    modifier: Modifier = Modifier,
    color: Color = AppColors.surface,
    cornerRadius: Dp = MizukiShape.CardRadius,
    padding: Dp = MizukiSpace.lg,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .squircleBackground(color = color, cornerRadius = cornerRadius)
            .squircleClip(cornerRadius = cornerRadius)
            .border(1.dp, mizukiHairlineColor(0.07f), MizukiSquircleShape(cornerRadius))
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(MizukiSpace.md),
        content = content,
    )
}

/** Consistent empty/error state card with optional primary pill CTA. */
@Composable
fun MizukiEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    MizukiCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = MizukiShape.SheetRadius,
        padding = MizukiSpace.xxxl,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MizukiSpace.md),
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(AppColors.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = AppColors.textMuted, modifier = Modifier.size(26.dp))
            }
            Text(
                text = title,
                color = AppColors.text,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                color = AppColors.textMuted,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center,
            )
            if (!actionLabel.isNullOrBlank() && onAction != null) {
                Spacer(Modifier.height(MizukiSpace.xs))
                MizukiButton(label = actionLabel, onClick = onAction, height = 44.dp)
            }
        }
    }
}

// ── Shimmer Skeleton Loaders ──────────────────────────────────────────────────

@Composable
private fun rememberMizukiShimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "mizukiShimmer")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "mizukiShimmerShift",
    )
    val base = AppColors.surface
    val peak = AppColors.surfaceVariant
    return Brush.linearGradient(
        colors = listOf(base, peak, base),
        start = Offset(shift - 400f, 0f),
        end = Offset(shift, 320f),
    )
}

@Composable
fun MizukiSkeletonBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = MizukiShape.MediaRadius,
) {
    val brush = rememberMizukiShimmerBrush()
    Box(
        modifier = modifier
            .squircleClip(cornerRadius = cornerRadius)
            .background(brush),
    )
}

/** Matching 2:3 anime poster grid skeleton for Discover, Library, and list screens. */
@Composable
fun MizukiPosterGridSkeleton(
    modifier: Modifier = Modifier,
    rows: Int = 2,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val cols = when (mizukiWindowClass(maxWidth)) {
            MizukiWindowClass.Compact -> 3
            MizukiWindowClass.Medium -> 4
            MizukiWindowClass.Expanded -> 6
        }
        val gap = if (cols == 3) 12.dp else 16.dp
        Column(verticalArrangement = Arrangement.spacedBy(gap + 6.dp)) {
            repeat(rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                ) {
                    repeat(cols) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MizukiSkeletonBox(
                                modifier = Modifier.fillMaxWidth().aspectRatio(2f / 3f),
                                cornerRadius = MizukiShape.MediaRadius,
                            )
                            MizukiSkeletonBox(
                                modifier = Modifier.fillMaxWidth(0.78f).height(12.dp),
                                cornerRadius = 6.dp,
                            )
                            MizukiSkeletonBox(
                                modifier = Modifier.fillMaxWidth(0.45f).height(10.dp),
                                cornerRadius = 5.dp,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Full-screen hero + overview skeleton for Anime Info loading state. */
@Composable
fun MizukiInfoSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().background(AppColors.background),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        MizukiSkeletonBox(
            modifier = Modifier.fillMaxWidth().height(340.dp),
            cornerRadius = 0.dp,
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Bottom) {
                MizukiSkeletonBox(modifier = Modifier.size(width = 110.dp, height = 160.dp), cornerRadius = 16.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    MizukiSkeletonBox(modifier = Modifier.fillMaxWidth(0.75f).height(26.dp), cornerRadius = 8.dp)
                    MizukiSkeletonBox(modifier = Modifier.fillMaxWidth(0.48f).height(14.dp), cornerRadius = 6.dp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MizukiSkeletonBox(modifier = Modifier.width(64.dp).height(24.dp), cornerRadius = 12.dp)
                        MizukiSkeletonBox(modifier = Modifier.width(82.dp).height(24.dp), cornerRadius = 12.dp)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MizukiSkeletonBox(modifier = Modifier.weight(1f).height(48.dp), cornerRadius = 24.dp)
                MizukiSkeletonBox(modifier = Modifier.width(120.dp).height(48.dp), cornerRadius = 24.dp)
            }
            MizukiSkeletonBox(modifier = Modifier.fillMaxWidth().height(44.dp), cornerRadius = 22.dp)
            MizukiSkeletonBox(modifier = Modifier.fillMaxWidth().height(120.dp), cornerRadius = 20.dp)
        }
    }
}

