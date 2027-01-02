package com.r3ap3redit.anisurgex.screens.reels

import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.logo
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.composables.icons.lucide.Download
import com.composables.icons.lucide.Heart
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.MessageCircle
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.Share2
import com.composables.icons.lucide.ThumbsDown
import com.composables.icons.lucide.Upload
import com.composables.icons.lucide.User
import com.composables.icons.lucide.Volume2
import com.composables.icons.lucide.VolumeX
import com.r3ap3redit.anisurgex.data.models.ReelItem
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.MizukiSquircleShape
import com.r3ap3redit.anisurgex.ui.ProfileAvatar
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import org.jetbrains.compose.resources.painterResource
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import kotlin.math.roundToInt

/**
 * Tsuki design tokens — Borderless Dark Cinema + Miuix squircles + Lucide icons.
 */
internal object TsukiTokens {
    val Void = Color(0xFF000000)
    val Surface get() = AppColors.surface
    val SurfaceLift get() = AppColors.surfaceVariant
    val ControlScrim = Color.Black.copy(alpha = 0.56f)
    val ControlScrimHover = Color.Black.copy(alpha = 0.74f)
    val ControlBorder = Color.White.copy(alpha = 0.14f)
    val Like = Color(0xFFFF4D6D)
    val DislikeActive = Color(0xFFF5C77E)
    val Text = Color.White
    val Muted = Color.White.copy(alpha = 0.64f)
    val StageRadius: Dp = 26.dp
    val ActionSize: Dp = 44.dp
    val IconSize: Dp = 19.dp
    val OverlayShadow = Shadow(Color.Black.copy(alpha = 0.85f), Offset(0f, 1.5f), 14f)
}

@Composable
internal fun AmbientVideoBackground(
    thumbUrl: String,
    modifier: Modifier = Modifier,
) {
    val desaturate = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.45f) })
    }
    Box(modifier.background(TsukiTokens.Void)) {
        AnimatedContent(
            targetState = thumbUrl,
            transitionSpec = { fadeIn(tween(480)) togetherWith fadeOut(tween(320)) },
            label = "tsukiAmbient",
        ) { url ->
            Box(Modifier.fillMaxSize()) {
                if (url.isNotBlank()) {
                    AsyncImage(
                        model = url,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        colorFilter = desaturate,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = 1.28f
                                scaleY = 1.28f
                                alpha = 0.26f
                            }
                            .blur(84.dp),
                    )
                }
            }
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.86f),
                        0.28f to Color.Black.copy(alpha = 0.36f),
                        0.72f to Color.Black.copy(alpha = 0.44f),
                        1f to Color.Black.copy(alpha = 0.92f),
                    ),
                ),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.40f),
                            Color.Black.copy(alpha = 0.85f),
                        ),
                    ),
                ),
        )
    }
}

@Composable
internal fun TsukiCornerHeader(
    showUpload: Boolean,
    avatarUrl: String?,
    chromeAlpha: Float,
    onUpload: () -> Unit,
    compact: Boolean = false,
    leadingInset: Dp = 0.dp,
    badgeLabel: String? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = chromeAlpha },
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(if (compact) 104.dp else 112.dp)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = if (compact) 0.78f else 0.56f),
                        0.65f to Color.Black.copy(alpha = if (compact) 0.34f else 0.18f),
                        1f to Color.Transparent,
                    ),
                ),
        )
        Row(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    start = (if (compact) 14.dp else 24.dp) + leadingInset,
                    end = if (compact) 14.dp else 24.dp,
                    top = if (compact) 10.dp else 16.dp,
                    bottom = 10.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(Res.drawable.logo),
                contentDescription = "Mizuki",
                modifier = Modifier
                    .size(28.dp)
                    .squircleClip(cornerRadius = 9.dp),
            )
            Spacer(Modifier.width(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    "Tsuki",
                    color = TsukiTokens.Text,
                    fontSize = if (compact) 18.sp else 19.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                    style = TextStyle(shadow = TsukiTokens.OverlayShadow),
                )
                val pillText = badgeLabel ?: if (!compact) "REELS" else null
                if (!pillText.isNullOrBlank()) {
                    Text(
                        pillText,
                        color = Color.White.copy(alpha = 0.86f),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier
                            .squircleClip(cornerRadius = 999.dp)
                            .background(Color.White.copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            if (showUpload) {
                val reduceMotion = rememberMizukiReduceMotion()
                val uploadHover = remember { MutableInteractionSource() }
                val hovered by uploadHover.collectIsHoveredAsState()
                val uploadBg by animateColorAsState(
                    targetValue = if (hovered) Color.White else Color.White.copy(alpha = 0.92f),
                    animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                    label = "tsukiUploadBg",
                )
                Row(
                    Modifier
                        .mizukiPressFeedback(uploadHover, pressedScale = 0.95f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                        .hoverable(uploadHover)
                        .squircleClip(cornerRadius = 999.dp)
                        .background(uploadBg)
                        .tvFocusableClick(
                            shape = MizukiSquircleShape(999.dp),
                            interactionSource = uploadHover,
                            onClick = onUpload,
                        )
                        .heightIn(min = 44.dp)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Lucide.Upload, "Upload a reel", tint = Color.Black, modifier = Modifier.size(15.dp))
                    Text("Upload", color = Color.Black, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(10.dp))
            }
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(TsukiTokens.ControlScrim)
                    .border(0.75.dp, TsukiTokens.ControlBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (!avatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = "Profile",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(Lucide.User, "Profile", tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
internal fun GlassPlayButton(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = MizukiOpenUiMotion.floatSpec(160, reduceMotion),
        label = "playAlpha",
    )
    if (alpha <= 0.01f) return
    Box(
        modifier
            .size(66.dp)
            .mizukiPressFeedback(interaction, reduceMotion = reduceMotion)
            .graphicsLayer { this.alpha = alpha }
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.52f))
            .hoverable(interaction)
            .tvFocusableClick(
                shape = CircleShape,
                interactionSource = interaction,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Lucide.Play,
            "Play",
            tint = Color.White,
            modifier = Modifier.size(28.dp).offset(x = 1.5.dp),
        )
    }
}

@Composable
internal fun ReelBufferingPulse(modifier: Modifier = Modifier) {
    val pulse = rememberInfiniteTransition(label = "reelBuffer")
    val alpha by pulse.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(880, easing = LinearEasing), RepeatMode.Reverse),
        label = "reelBufferAlpha",
    )
    Box(
        modifier
            .size(46.dp)
            .graphicsLayer { this.alpha = alpha }
            .border(1.75.dp, Color.White.copy(alpha = 0.78f), CircleShape),
    )
}

@Composable
internal fun ReelLoadingSkeleton(
    cinematic: Boolean,
    modifier: Modifier = Modifier,
) {
    val shimmer = rememberInfiniteTransition(label = "reelShimmer")
    val shift by shimmer.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "reelShimmerShift",
    )
    Box(modifier.background(TsukiTokens.Void), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .then(
                    if (cinematic) Modifier.size(width = 360.dp, height = 640.dp).squircleClip(cornerRadius = TsukiTokens.StageRadius)
                    else Modifier.fillMaxSize(),
                )
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.04f),
                            Color.White.copy(alpha = 0.11f),
                            Color.White.copy(alpha = 0.04f),
                        ),
                        start = Offset(shift * 480f, 0f),
                        end = Offset(shift * 480f + 220f, 280f),
                    ),
                ),
        )
    }
}

@Composable
internal fun CreatorInfoOverlay(
    item: ReelItem,
    captionOpen: Boolean,
    onToggleCaption: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val handle = item.handle.ifBlank { "mizuki" }
    val chip = item.anime ?: item.game ?: item.category.takeIf { it.isNotBlank() }
    val caption = item.caption.ifBlank { item.title }.ifBlank { item.description }
    Column(modifier.padding(start = 16.dp, end = 12.dp, bottom = 4.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            if (!item.creatorAvatarUrl.isNullOrBlank()) {
                ProfileAvatar(
                    url = item.creatorAvatarUrl,
                    frameUrl = item.creatorFrameUrl,
                    outerFrameUrl = item.creatorOuterUrl,
                    avatarSize = 34.dp,
                    contentDescription = "@$handle",
                )
            } else {
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(AppColors.surfaceVariant, AppColors.surface),
                            ),
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        handle.take(1).uppercase(),
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Text(
                "@$handle",
                color = Color.White,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(shadow = TsukiTokens.OverlayShadow),
                modifier = Modifier.weight(1f, fill = false),
            )
            if (!chip.isNullOrBlank()) {
                Text(
                    chip,
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .squircleClip(cornerRadius = 999.dp)
                        .background(Color.Black.copy(alpha = 0.42f))
                        .border(0.75.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                        .padding(horizontal = 9.dp, vertical = 3.5.dp),
                )
            }
        }
        if (caption.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                caption,
                color = Color.White.copy(alpha = 0.94f),
                fontSize = 13.5.sp,
                lineHeight = 18.5.sp,
                fontWeight = FontWeight.Normal,
                maxLines = if (captionOpen) 6 else 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(shadow = TsukiTokens.OverlayShadow),
                modifier = Modifier
                    .tvFocusableClick(
                        shape = MizukiSquircleShape(10.dp),
                        onClick = onToggleCaption,
                    )
                    .padding(vertical = 2.dp),
            )
        }
    }
}

@Composable
internal fun PlaybackProgress(
    progress: Float,
    durationSec: Double,
    visible: Boolean,
    onSeek: (Float) -> Unit,
    alwaysVisible: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var widthPx by remember { mutableStateOf(1) }
    var dragging by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf<Float?>(null) }
    val hoverSource = remember { MutableInteractionSource() }
    val hovered by hoverSource.collectIsHoveredAsState()
    val shown = (preview ?: progress).coerceIn(0f, 1f)
    val revealed = visible || hovered || dragging
    val alpha by animateFloatAsState(
        targetValue = when {
            revealed -> 1f
            alwaysVisible -> 0.72f
            else -> 0f
        },
        animationSpec = tween(180),
        label = "progressAlpha",
    )
    val trackH by animateFloatAsState(
        targetValue = if (revealed) 4.5f else 2.5f,
        animationSpec = tween(140),
        label = "progressTrack",
    )
    Column(modifier.graphicsLayer { this.alpha = alpha }) {
        val stamp = preview
        if (stamp != null && durationSec > 0.2) {
            Text(
                formatClock(durationSec * stamp),
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .offset {
                        val x = (widthPx * stamp - 18.dp.toPx()).roundToInt()
                            .coerceIn(0, (widthPx - 44).coerceAtLeast(0))
                        IntOffset(x, 0)
                    }
                    .squircleBackground(color = Color.Black.copy(alpha = 0.78f), cornerRadius = 8.dp)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
            Spacer(Modifier.height(6.dp))
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(44.dp)
                .onSizeChanged { widthPx = it.width.coerceAtLeast(1) }
                .hoverable(hoverSource)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        dragging = true
                        var frac = (down.position.x / size.width).coerceIn(0f, 1f)
                        preview = frac
                        down.consume()
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull() ?: break
                            frac = (change.position.x / size.width).coerceIn(0f, 1f)
                            preview = frac
                            change.consume()
                            if (change.changedToUp()) {
                                onSeek(frac)
                                break
                            }
                            if (!event.changes.any { it.pressed }) break
                        }
                        dragging = false
                        preview = null
                    }
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(trackH.dp)
                    .squircleClip(cornerRadius = 999.dp)
                    .background(Color.White.copy(alpha = 0.22f)),
            )
            Box(
                Modifier
                    .fillMaxWidth(shown.coerceAtLeast(0.012f))
                    .height(trackH.dp)
                    .squircleClip(cornerRadius = 999.dp)
                    .background(Color.White),
            )
            if (hovered || dragging) {
                Box(
                    Modifier
                        .offset { IntOffset(((widthPx * shown) - 5.dp.toPx()).roundToInt(), 0) }
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                )
            }
        }
    }
}

@Composable
internal fun ReelActionRail(
    liked: Boolean,
    disliked: Boolean,
    likeCount: Int,
    commentCount: Int,
    dislikeCount: Int,
    downloading: Boolean,
    soundOn: Boolean,
    volume: Float,
    onLike: () -> Unit,
    onComments: () -> Unit,
    onDislike: () -> Unit,
    onDownload: () -> Unit,
    onShare: () -> Unit,
    onToggleSound: () -> Unit,
    onVolume: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    var volumeOpen by remember { mutableStateOf(false) }
    val volumeHover = remember { MutableInteractionSource() }
    val volumeHovered by volumeHover.collectIsHoveredAsState()
    val volumeBg by animateColorAsState(
        targetValue = if (volumeHovered || volumeOpen || !soundOn) TsukiTokens.ControlScrimHover else TsukiTokens.ControlScrim,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "tsukiVolumeBg",
    )
    val likeScale by animateFloatAsState(
        targetValue = if (liked && !reduceMotion) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.70f, stiffness = Spring.StiffnessMedium),
        label = "likePulse",
    )
    Column(
        modifier.width(56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        RailAction(
            icon = Lucide.Heart,
            count = compactTsukiCount(likeCount),
            active = liked,
            activeTint = TsukiTokens.Like,
            tooltip = "Like",
            iconScale = likeScale,
            reduceMotion = reduceMotion,
            onClick = onLike,
        )
        RailAction(
            icon = Lucide.MessageCircle,
            count = compactTsukiCount(commentCount),
            active = false,
            activeTint = Color.White,
            tooltip = "Comments",
            reduceMotion = reduceMotion,
            onClick = onComments,
        )
        RailAction(
            icon = Lucide.ThumbsDown,
            count = compactTsukiCount(dislikeCount),
            active = disliked,
            activeTint = TsukiTokens.DislikeActive,
            tooltip = "Dislike",
            reduceMotion = reduceMotion,
            onClick = onDislike,
        )
        if (downloading) {
            Box(
                Modifier
                    .size(TsukiTokens.ActionSize)
                    .clip(CircleShape)
                    .background(TsukiTokens.ControlScrim),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp),
                )
            }
        } else {
            RailAction(
                icon = Lucide.Download,
                count = "",
                active = false,
                activeTint = Color.White,
                tooltip = "Download",
                reduceMotion = reduceMotion,
                onClick = onDownload,
            )
        }
        RailAction(
            icon = Lucide.Share2,
            count = "",
            active = false,
            activeTint = Color.White,
            tooltip = "Share",
            reduceMotion = reduceMotion,
            onClick = onShare,
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .mizukiPressFeedback(volumeHover, pressedScale = 0.92f, hoveredScale = 1.06f, reduceMotion = reduceMotion)
                .hoverable(volumeHover)
                .tvFocusableClick(
                    shape = CircleShape,
                    interactionSource = volumeHover,
                    onClick = {
                        volumeOpen = !volumeOpen
                        onToggleSound()
                    },
                ),
        ) {
            Box(
                Modifier
                    .size(TsukiTokens.ActionSize)
                    .clip(CircleShape)
                    .background(volumeBg)
                    .border(0.75.dp, TsukiTokens.ControlBorder, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (soundOn) Lucide.Volume2 else Lucide.VolumeX,
                    if (soundOn) "Mute" else "Unmute",
                    tint = Color.White,
                    modifier = Modifier.size(TsukiTokens.IconSize),
                )
            }
        }
        if (volumeOpen || volumeHovered) {
            VolumeTrack(volume = if (soundOn) volume else 0f, onVolume = onVolume)
        }
    }
}

@Composable
private fun RailAction(
    icon: ImageVector,
    count: String,
    active: Boolean,
    activeTint: Color,
    tooltip: String,
    onClick: () -> Unit,
    reduceMotion: Boolean = false,
    iconScale: Float = 1f,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val tint by animateColorAsState(
        targetValue = if (active) activeTint else Color.White,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "railTint",
    )
    val scrimBg by animateColorAsState(
        targetValue = if (hovered || active) TsukiTokens.ControlScrimHover else TsukiTokens.ControlScrim,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "railBg",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .mizukiPressFeedback(interaction, pressedScale = 0.92f, hoveredScale = 1.06f, reduceMotion = reduceMotion)
            .hoverable(interaction)
            .tvFocusableClick(
                shape = CircleShape,
                interactionSource = interaction,
                onClick = onClick,
            ),
    ) {
        Box(
            Modifier
                .size(TsukiTokens.ActionSize)
                .clip(CircleShape)
                .background(scrimBg)
                .border(0.75.dp, TsukiTokens.ControlBorder, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                tooltip,
                tint = tint,
                modifier = Modifier
                    .size(TsukiTokens.IconSize)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    },
            )
        }
        if (count.isNotEmpty()) {
            Text(
                count,
                color = Color.White.copy(alpha = 0.94f),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(shadow = TsukiTokens.OverlayShadow),
            )
        }
    }
}

@Composable
private fun VolumeTrack(volume: Float, onVolume: (Float) -> Unit) {
    Box(
        Modifier
            .width(44.dp)
            .height(72.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    fun emit(y: Float) {
                        onVolume((1f - y / size.height).coerceIn(0f, 1f))
                    }
                    emit(down.position.y)
                    down.consume()
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        emit(change.position.y)
                        change.consume()
                        if (change.changedToUp() || !event.changes.any { it.pressed }) break
                    }
                }
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(
            Modifier
                .width(3.5.dp)
                .fillMaxHeight()
                .squircleClip(cornerRadius = 999.dp)
                .background(Color.White.copy(alpha = 0.22f)),
        )
        Box(
            Modifier
                .width(3.5.dp)
                .fillMaxHeight(volume.coerceIn(0.04f, 1f))
                .squircleClip(cornerRadius = 999.dp)
                .background(Color.White),
        )
    }
}

internal fun formatClock(seconds: Double): String {
    val total = seconds.roundToInt().coerceAtLeast(0)
    val m = total / 60
    val s = total % 60
    return "$m:${s.toString().padStart(2, '0')}"
}

internal fun compactTsukiCount(n: Int): String = when {
    n <= 0 -> ""
    n < 1_000 -> n.toString()
    n < 1_000_000 -> {
        val v = n / 1000.0
        if (v >= 10) "${v.roundToInt()}k" else "${((v * 10).roundToInt() / 10.0)}k".replace(".0k", "k")
    }
    else -> "${(n / 1_000_000.0).let { ((it * 10).roundToInt() / 10.0) }}m".replace(".0m", "m")
}
