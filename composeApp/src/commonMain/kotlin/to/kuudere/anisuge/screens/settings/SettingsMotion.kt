package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.r3ap3redit.anisurgex.ui.MizukiMotion
import com.r3ap3redit.anisurgex.ui.mizukiPressScale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Optional override for tests/previews; null falls back to system MotionDurationScale. */
internal val LocalSettingsReduceMotion = compositionLocalOf<Boolean?> { null }

@Composable
internal fun rememberSettingsReduceMotion(): Boolean {
    LocalSettingsReduceMotion.current?.let { return it }
    val scale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    return scale == 0f
}

internal object SettingsMotion {
    // OpenUI-derived cubic-bezier easings
    val DecelEasing = CubicBezierEasing(0.18f, 0.83f, 0.22f, 1.0f)
    val OvershootEasing = CubicBezierEasing(0.28f, 0.89f, 0.25f, 1.04f)
    val PopEasing = CubicBezierEasing(0.25f, 1.45f, 0.36f, 1.0f)
    val ExitEasing = FastOutLinearInEasing

    // Durations (ms)
    const val SurfaceColorMs = 160
    const val ChevronRotateMs = 150
    const val CardRiseMs = 260
    const val TabEnterMs = 240
    const val TabExitMs = 140
    const val FadeEnterMs = 180
    const val FadeExitMs = 120
    const val StaggerStepMs = 35
    const val MaxStaggerIndex = 6

    // Springs
    val PressSpring = MizukiMotion.PressSpring
    val SegmentSpring = spring<Dp>(dampingRatio = 0.82f, stiffness = 460f)
    val DisclosureSpring = spring<IntSize>(dampingRatio = 0.88f, stiffness = 420f)
    val CheckPopSpring = spring<Float>(dampingRatio = 0.62f, stiffness = 500f)
    val HoverLiftSpring = spring<Dp>(dampingRatio = 0.78f, stiffness = 420f)

    fun colorSpec(reduceMotion: Boolean): TweenSpec<Color> =
        tween(if (reduceMotion) 0 else SurfaceColorMs)

    fun floatSpec(durationMs: Int, reduceMotion: Boolean): TweenSpec<Float> =
        tween(if (reduceMotion) 0 else durationMs, easing = DecelEasing)

    fun dpSpring(reduceMotion: Boolean): FiniteAnimationSpec<Dp> =
        if (reduceMotion) tween(0) else SegmentSpring
}

internal fun Modifier.settingsCardEntrance(
    index: Int,
    key: Any = Unit,
    riseDistance: Dp = 10.dp,
    reduceMotion: Boolean? = null,
): Modifier = composed {
    val reduced = reduceMotion ?: rememberSettingsReduceMotion()
    if (reduced) return@composed this

    val risePx = with(LocalDensity.current) { riseDistance.toPx() }
    val alphaAnim = remember(key) { Animatable(0f) }
    val offsetYAnim = remember(key) { Animatable(risePx) }

    LaunchedEffect(key, index) {
        val delayMs = index.coerceIn(0, SettingsMotion.MaxStaggerIndex) * SettingsMotion.StaggerStepMs.toLong()
        if (delayMs > 0L) delay(delayMs)
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(SettingsMotion.FadeEnterMs, easing = SettingsMotion.DecelEasing),
            )
        }
        launch {
            offsetYAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(SettingsMotion.CardRiseMs, easing = SettingsMotion.DecelEasing),
            )
        }
    }

    this.graphicsLayer {
        alpha = alphaAnim.value
        translationY = offsetYAnim.value
    }
}

internal fun settingsTabOrderIndex(tab: SettingsTab, showAccount: Boolean): Int {
    if (tab == SettingsTab.Profile && !showAccount) return -1
    if (tab == SettingsTab.Profile) return 0
    var idx = 1
    for (group in SETTINGS_HUB_GROUPS) {
        for (entry in group.tabs) {
            if (entry == SettingsTab.Profile) continue
            if (entry == tab) return idx
            idx += 1
        }
    }
    return idx
}

internal fun settingsDesktopTabTransition(
    initialIndex: Int,
    targetIndex: Int,
    reduceMotion: Boolean,
): ContentTransform {
    if (reduceMotion) return EnterTransition.None togetherWith ExitTransition.None
    val direction = if (targetIndex >= initialIndex) 1 else -1
    val enter = fadeIn(tween(SettingsMotion.FadeEnterMs, easing = SettingsMotion.DecelEasing)) +
        slideInVertically(tween(SettingsMotion.TabEnterMs, easing = SettingsMotion.DecelEasing)) {
            direction * (it / 32).coerceIn(12, 28)
        }
    val exit = fadeOut(tween(SettingsMotion.FadeExitMs, easing = SettingsMotion.ExitEasing)) +
        slideOutVertically(tween(SettingsMotion.TabExitMs, easing = SettingsMotion.ExitEasing)) {
            -direction * (it / 40).coerceIn(8, 20)
        }
    return enter togetherWith exit
}

internal fun settingsDesktopTabTransition(
    initialTab: SettingsTab,
    targetTab: SettingsTab,
    showAccount: Boolean,
    reduceMotion: Boolean,
): ContentTransform = settingsDesktopTabTransition(
    initialIndex = settingsTabOrderIndex(initialTab, showAccount),
    targetIndex = settingsTabOrderIndex(targetTab, showAccount),
    reduceMotion = reduceMotion,
)

internal fun settingsMobileStackTransition(
    forward: Boolean,
    reduceMotion: Boolean,
): ContentTransform {
    if (reduceMotion) return EnterTransition.None togetherWith ExitTransition.None
    val enter = fadeIn(tween(SettingsMotion.FadeEnterMs, easing = SettingsMotion.DecelEasing)) +
        slideInHorizontally(tween(250, easing = SettingsMotion.DecelEasing)) {
            if (forward) it / 10 else -it / 16
        }
    val exit = fadeOut(tween(130, easing = SettingsMotion.ExitEasing)) +
        slideOutHorizontally(tween(170, easing = SettingsMotion.ExitEasing)) {
            if (forward) -it / 22 else it / 12
        }
    return enter togetherWith exit
}

internal fun Modifier.settingsPressFeedback(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.97f,
    hoveredScale: Float = 1.015f,
    reduceMotion: Boolean? = null,
): Modifier = composed {
    val reduced = reduceMotion ?: rememberSettingsReduceMotion()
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
internal fun SettingsExpandableContent(
    visible: Boolean,
    modifier: Modifier = Modifier,
    reduceMotion: Boolean = rememberSettingsReduceMotion(),
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (reduceMotion) {
            EnterTransition.None
        } else {
            expandVertically(
                animationSpec = SettingsMotion.DisclosureSpring,
                expandFrom = Alignment.Top,
            ) + fadeIn(tween(SettingsMotion.FadeEnterMs, easing = SettingsMotion.DecelEasing))
        },
        exit = if (reduceMotion) {
            ExitTransition.None
        } else {
            shrinkVertically(
                animationSpec = tween(160, easing = SettingsMotion.ExitEasing),
                shrinkTowards = Alignment.Top,
            ) + fadeOut(tween(110, easing = SettingsMotion.ExitEasing))
        },
        content = content,
    )
}

@Composable
internal fun rememberChevronRotation(
    expanded: Boolean,
    reduceMotion: Boolean = rememberSettingsReduceMotion(),
): Float {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(
            durationMillis = if (reduceMotion) 0 else SettingsMotion.ChevronRotateMs,
            easing = SettingsMotion.DecelEasing,
        ),
        label = "settingsChevronRotation",
    )
    return rotation
}
