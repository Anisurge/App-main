package com.r3ap3redit.anisurgex.screens.home

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.r3ap3redit.anisurgex.ui.Icon
import com.composables.icons.lucide.Bookmark
import com.composables.icons.lucide.Calendar
import com.composables.icons.lucide.House
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.MessageCircle
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.Settings
import com.composables.icons.lucide.TvMinimalPlay
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.navFocusChain
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import kotlinx.coroutines.delay

/**
 * One destination in [AnisugeNavBar]. Carries both outlined (idle) and filled
 * (selected) icon variants so the active tab swaps cleanly to solid ink just
 * like the iOS 26 / Instagram liquid-glass tab bar.
 */
internal data class NavDestination(
    val tab: AnisugTab,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
)

/**
 * The single tab set for every platform and every bar style.
 *
 * Downloads remain accessible from the top bar.
 */
internal val NAV_DESTINATIONS = listOf(
    NavDestination(AnisugTab.Home, "Home", Lucide.House, Lucide.House),
    NavDestination(AnisugTab.Reels, "Tsuki", Lucide.TvMinimalPlay, Lucide.TvMinimalPlay),
    NavDestination(AnisugTab.Search, "Search", Lucide.Search, Lucide.Search),
    NavDestination(AnisugTab.Chat, "Chat", Lucide.MessageCircle, Lucide.MessageCircle),
    NavDestination(AnisugTab.Bookmarks, "Watchlist", Lucide.Bookmark, Lucide.Bookmark),
    NavDestination(AnisugTab.Calendar, "Weekly", Lucide.Calendar, Lucide.Calendar),
    NavDestination(AnisugTab.Settings, "Settings", Lucide.Settings, Lucide.Settings),
)

/** Active icon ink. Follows the current theme so the dock stays readable. */
internal val NAV_DOCK_SELECTED_INK: Color
    @Composable get() = AppColors.text

/** Idle icon ink on the themed frosted capsule. */
internal val NAV_DOCK_ICON_IDLE: Color
    @Composable get() = AppColors.textMuted

/**
 * Bottom dock with a dark finish and optional light glass.
 *
 * - Theme-tinted frosted capsule with Haze blur. Fill stays opaque enough that
 *   titles under the dock cannot be read through it.
 * - Elongated stadium liquid-droplet lens indicator with **independent leading
 *   and trailing edge springs** so it stretches mid-flight and settles organically
 *   into the target slot.
 * - Supports horizontal **drag-to-scrub** across the capsule with live lens tracking.
 * - Crisp monochrome outlined → solid filled icon swap with subtle elastic tap pop.
 */
@Composable
fun AnisugeNavBar(
    selectedTab: AnisugTab,
    onTabSelect: (AnisugTab) -> Unit,
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    floating: Boolean = true,
    immersive: Boolean = false,
    liquidGlass: Boolean = false,
) {
    val selectedIndex = NAV_DESTINATIONS.indexOfFirst { it.tab == selectedTab }.coerceAtLeast(0)
    var previousIndex by remember { mutableIntStateOf(selectedIndex) }
    var movingRight by remember { mutableStateOf(true) }
    LaunchedEffect(selectedIndex) {
        if (selectedIndex != previousIndex) {
            movingRight = selectedIndex > previousIndex
            previousIndex = selectedIndex
        }
    }

    val focusRequesters = remember { List(NAV_DESTINATIONS.size) { FocusRequester() } }
    val density = LocalDensity.current

    val pillShape = if (floating) {
        RoundedCornerShape(percent = 50)
    } else {
        RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    }
    val barHeight = when {
        immersive -> 52.dp
        floating -> NAV_DOCK_FLOATING_PILL_HEIGHT
        else -> NAV_DOCK_DOCKED_HEIGHT
    }
    val dockAlpha by animateFloatAsState(
        targetValue = if (immersive) 0.86f else 1f,
        animationSpec = tween(220),
        label = "dockImmersiveAlpha",
    )

    // Drag-to-scrub state (null when idle).
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(selectedIndex.toFloat()) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .graphicsLayer { alpha = dockAlpha },
        contentAlignment = Alignment.Center,
    ) {
        val compactDock = maxWidth < 360.dp
        val outerPad = when {
            !floating -> 0.dp
            compactDock -> 0.dp
            maxWidth < 480.dp -> 14.dp
            else -> 24.dp
        }
        val available = (maxWidth - outerPad * 2).coerceAtLeast(0.dp)
        val innerPad = when {
            !floating -> 6.dp
            compactDock -> 4.dp
            else -> 6.dp
        }
        val preferredSlotWidth = if (compactDock) NAV_DOCK_TAP_SIZE else 60.dp
        val hugWidth = innerPad * 2 + preferredSlotWidth * NAV_DESTINATIONS.size
        val pillWidth = if (floating) {
            available.coerceAtMost(hugWidth.coerceAtLeast(NAV_DOCK_TAP_SIZE * NAV_DESTINATIONS.size))
        } else {
            available
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = outerPad,
                    vertical = if (floating) NAV_DOCK_FLOATING_VERTICAL_PAD else 0.dp,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .width(pillWidth)
                    .height(barHeight)
                    .shadow(
                        elevation = if (floating) 18.dp else 0.dp,
                        shape = pillShape,
                        ambientColor = Color.Black.copy(alpha = 0.22f),
                        spotColor = Color.Black.copy(alpha = 0.28f),
                        clip = false,
                    )
                    .then(if (liquidGlass) Modifier.iosFrostedGlassCapsule(pillShape, hazeState)
                        else Modifier.background(Color(0xFF191B22), pillShape))
                    .focusGroup()
                    .padding(horizontal = innerPad, vertical = 4.dp),
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(NAV_DESTINATIONS.size) {
                            val totalW = size.width.toFloat().coerceAtLeast(1f)
                            val count = NAV_DESTINATIONS.size
                            detectHorizontalDragGestures(
                                onDragStart = { offset ->
                                    isDragging = true
                                    dragFraction = ((offset.x / totalW) * count - 0.5f)
                                        .coerceIn(0f, (count - 1).toFloat())
                                },
                                onHorizontalDrag = { change, _ ->
                                    change.consume()
                                    val next = ((change.position.x / totalW) * count - 0.5f)
                                        .coerceIn(0f, (count - 1).toFloat())
                                    movingRight = next >= dragFraction
                                    dragFraction = next
                                },
                                onDragEnd = {
                                    val snapped = dragFraction.toInt().let { base ->
                                        if (dragFraction - base >= 0.5f) base + 1 else base
                                    }.coerceIn(0, count - 1)
                                    isDragging = false
                                    val target = NAV_DESTINATIONS[snapped].tab
                                    if (target != selectedTab) onTabSelect(target)
                                },
                                onDragCancel = { isDragging = false },
                            )
                        },
                ) {
                    val slotWidth = maxWidth / NAV_DESTINATIONS.size
                    val trackWidth = maxWidth
                    // Slightly wider than one slot for that elongated iOS 26 stadium lens look.
                    val lensExtra = if (compactDock) 4.dp else 10.dp
                    val baseLensWidth = (slotWidth + lensExtra).coerceAtMost(trackWidth)
                    val targetPos = if (isDragging) dragFraction else selectedIndex.toFloat()
                    val targetStart = (slotWidth * targetPos - lensExtra / 2)
                        .coerceIn(0.dp, (trackWidth - baseLensWidth).coerceAtLeast(0.dp))
                    val targetEnd = (targetStart + baseLensWidth).coerceAtMost(trackWidth)

                    // Asymmetric leading/trailing springs produce true liquid droplet stretch!
                    val fastSpring = spring<androidx.compose.ui.unit.Dp>(
                        dampingRatio = 0.74f,
                        stiffness = 480f,
                    )
                    val slowSpring = spring<androidx.compose.ui.unit.Dp>(
                        dampingRatio = 0.78f,
                        stiffness = 240f,
                    )
                    val animatedStart by animateDpAsState(
                        targetValue = targetStart,
                        animationSpec = if (isDragging) {
                            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 1200f)
                        } else if (movingRight) {
                            slowSpring
                        } else {
                            fastSpring
                        },
                        label = "dockLensStart",
                    )
                    val animatedEnd by animateDpAsState(
                        targetValue = targetEnd,
                        animationSpec = if (isDragging) {
                            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 1200f)
                        } else if (movingRight) {
                            fastSpring
                        } else {
                            slowSpring
                        },
                        label = "dockLensEnd",
                    )
                    val lensLeft = animatedStart.coerceAtMost(animatedEnd)
                    val lensWidth = max(baseLensWidth * 0.92f, animatedEnd - animatedStart)
                    val lensScaleY by animateFloatAsState(
                        targetValue = if (isDragging) 1.07f else 1f,
                        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
                        label = "dockLensScaleY",
                    )

                    // Elongated translucent refraction lens pill behind active icon
                    Box(
                        modifier = Modifier
                            .offset(x = lensLeft)
                            .width(lensWidth)
                            .fillMaxHeight()
                            .graphicsLayer { scaleY = lensScaleY }
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        (if (liquidGlass) Color.White else Color(0xFF414550)).copy(alpha = if (isDragging) 0.92f else 0.82f),
                                        (if (liquidGlass) Color(0xFFF4F6FB) else Color(0xFF343843)).copy(alpha = if (isDragging) 0.90f else 0.80f),
                                        (if (liquidGlass) Color(0xFFDDE3EF) else Color(0xFF2A2E38)).copy(alpha = 0.78f),
                                    ),
                                ),
                            )
                            .drawWithCache {
                                val r = CornerRadius(size.height / 2f, size.height / 2f)
                                val stroke = with(density) { 0.75.dp.toPx() }
                                // Soft internal refraction tint — bright top crown, subtle cool depth
                                val crown = Brush.verticalGradient(
                                    0f to Color.White.copy(alpha = if (isDragging) 0.28f else 0.16f),
                                    0.45f to Color.Transparent,
                                    1f to Color.Black.copy(alpha = 0.10f),
                                )
                                val rim = Brush.verticalGradient(
                                    0f to Color.White.copy(alpha = 0.22f),
                                    0.5f to Color.White.copy(alpha = 0.06f),
                                    1f to Color.Black.copy(alpha = 0.16f),
                                )
                                onDrawWithContent {
                                    drawRoundRect(crown, cornerRadius = r)
                                    drawContent()
                                    drawRoundRect(
                                        brush = rim,
                                        topLeft = Offset(stroke / 2f, stroke / 2f),
                                        size = Size(size.width - stroke, size.height - stroke),
                                        cornerRadius = CornerRadius(
                                            ((size.height - stroke) / 2f).coerceAtLeast(0f),
                                        ),
                                        style = Stroke(stroke),
                                    )
                                }
                            },
                    )

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val visualSelected = if (isDragging) {
                            dragFraction.toInt().let { base ->
                                if (dragFraction - base >= 0.5f) base + 1 else base
                            }.coerceIn(0, NAV_DESTINATIONS.lastIndex)
                        } else {
                            selectedIndex
                        }
                        NAV_DESTINATIONS.forEachIndexed { index, destination ->
                            NavItem(
                                destination = destination,
                                isSelected = index == visualSelected,
                                liquidGlass = liquidGlass,
                                modifier = Modifier
                                    .weight(1f)
                                    .navFocusChain(index, focusRequesters, horizontal = true),
                                onClick = { onTabSelect(destination.tab) },
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Light frosted glass capsule. Haze still blurs artwork behind the dock,
 * but the fill is opaque enough that titles and progress text cannot be read
 * through the bar.
 */
@Composable
private fun Modifier.iosFrostedGlassCapsule(
    shape: Shape,
    hazeState: HazeState?,
): Modifier {
    val frostFill = Color(0xFFF8F9FC)
    val frostDeep = Color(0xFFE6E9F1)
    var frost = this.clip(shape)
    if (hazeState != null) {
        frost = frost.hazeEffect(
            state = hazeState,
            style = HazeStyle(
                tints = listOf(
                    HazeTint(frostFill.copy(alpha = 0.82f)),
                ),
                blurRadius = 32.dp,
                noiseFactor = 0.018f,
            ),
        )
    }
    return frost
        .background(
            Brush.verticalGradient(
                listOf(
                    frostFill.copy(alpha = 0.94f),
                    Color(0xFFF0F2F8).copy(alpha = 0.92f),
                    frostDeep.copy(alpha = 0.94f),
                ),
            ),
        )
        .drawWithCache {
            val stroke = 0.8.dp.toPx()
            val topMeniscus = Brush.horizontalGradient(
                0f to Color.Transparent,
                0.12f to Color.White.copy(alpha = 0.72f),
                0.88f to Color.White.copy(alpha = 0.72f),
                1f to Color.Transparent,
            )
            val rim = Brush.verticalGradient(
                0f to Color.White.copy(alpha = 0.70f),
                0.55f to Color(0xFFCBD1DF).copy(alpha = 0.55f),
                1f to Color.Black.copy(alpha = 0.08f),
            )
            onDrawWithContent {
                drawContent()
                drawRect(
                    brush = topMeniscus,
                    topLeft = Offset(0f, 0f),
                    size = Size(size.width, stroke.coerceAtLeast(1f)),
                )
                drawRoundRect(
                    brush = rim,
                    topLeft = Offset(stroke / 2f, stroke / 2f),
                    size = Size(size.width - stroke, size.height - stroke),
                    cornerRadius = CornerRadius(
                        ((size.height - stroke) / 2f).coerceAtLeast(0f),
                    ),
                    style = Stroke(stroke),
                )
            }
        }
}

@Composable
private fun NavItem(
    destination: NavDestination,
    isSelected: Boolean,
    liquidGlass: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()

    // One-shot elastic pop whenever a tab becomes selected.
    var popPulse by remember { mutableStateOf(false) }
    LaunchedEffect(isSelected) {
        if (isSelected) {
            popPulse = true
            delay(130)
            popPulse = false
        }
    }

    val ink = if (liquidGlass) Color(0xFF171A24) else Color(0xFFF4F5FA)
    val mutedInk = if (liquidGlass) Color(0xFF505767) else Color(0xFFBBC0CE)
    val tint by animateColorAsState(
        targetValue = when {
            isSelected -> ink
            hovered -> ink.copy(alpha = 0.88f)
            else -> mutedInk.copy(alpha = 0.86f)
        },
        animationSpec = tween(160),
        label = "navTint",
    )
    val scale by animateFloatAsState(
        targetValue = when {
            popPulse -> 1.16f
            isSelected -> 1.05f
            hovered -> 1.06f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "navScale",
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .hoverable(interaction)
            .semantics {
                contentDescription = destination.label
                selected = isSelected
                role = Role.Tab
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .tvFocusableClick(shape = CircleShape, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Crossfade(
            targetState = isSelected,
            animationSpec = tween(140),
            label = "navIconSwap",
        ) { solid ->
            Icon(
                imageVector = if (solid) destination.selectedIcon else destination.icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(if (solid) 23.dp else 22.dp),
            )
        }
    }
}

/** Minimum tap target for each dock destination. */
internal val NAV_DOCK_TAP_SIZE = 44.dp
