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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.ModeComment
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Shadow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.data.models.ReelItem
import com.r3ap3redit.anisurgex.screens.watch.LocalMizukiHazeState
import com.r3ap3redit.anisurgex.ui.liquidGlassSurface
import org.jetbrains.compose.resources.painterResource
import kotlin.math.roundToInt

internal object TsukiTokens {
    val Void = Color(0xFF040405)
    val Like = Color(0xFFFF4D6D)
    val Text = Color.White
    val Muted = Color.White.copy(alpha = 0.62f)
    val StageRadius = 24.dp
    val ActionSize = 48.dp
    val IconSize = 24.dp
    val OverlayShadow = Shadow(Color.Black.copy(alpha = 0.78f), Offset(0f, 1.2f), 10f)
}

@Composable
internal fun AmbientVideoBackground(
    thumbUrl: String,
    modifier: Modifier = Modifier,
) {
    val desaturate = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.78f) })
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
                                scaleX = 1.22f
                                scaleY = 1.22f
                                alpha = 0.58f
                            }
                            .blur(72.dp),
                    )
                }
            }
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.28f),
                            Color.Black.copy(alpha = 0.72f),
                        ),
                    ),
                ),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.28f)),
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
    modifier: Modifier = Modifier,
) {
    val haze = LocalMizukiHazeState.current
    Box(
        modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = chromeAlpha },
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(if (compact) 92.dp else 108.dp)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = if (compact) 0.58f else 0.42f),
                        1f to Color.Transparent,
                    ),
                ),
        )
        Row(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    horizontal = if (compact) 14.dp else 24.dp,
                    vertical = if (compact) 10.dp else 18.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
        Image(
            painter = painterResource(Res.drawable.logo),
            contentDescription = "Mizuki",
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp)),
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                "Tsuki",
                color = TsukiTokens.Text,
                fontSize = if (compact) 17.sp else 18.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.3).sp,
                style = androidx.compose.ui.text.TextStyle(shadow = TsukiTokens.OverlayShadow),
            )
            if (!compact) {
                Text(
                    "Reels",
                    color = TsukiTokens.Muted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        Spacer(Modifier.weight(1f))
        if (showUpload) {
            val uploadHover = remember { MutableInteractionSource() }
            val hovered by uploadHover.collectIsHoveredAsState()
            Row(
                Modifier
                    .hoverable(uploadHover)
                    .liquidGlassSurface(
                        shape = RoundedCornerShape(18.dp),
                        hazeState = haze,
                        fillAlpha = if (hovered) 0.82f else 0.68f,
                        specularAlpha = 0.14f,
                        blurRadius = 22.dp,
                    )
                    .clickable(onClick = onUpload)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Outlined.FileUpload, "Upload a reel", tint = Color.White, modifier = Modifier.size(16.dp))
                Text("Upload", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.width(10.dp))
        }
        Box(
            Modifier
                .size(if (compact) 34.dp else 32.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f))
                .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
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
                Icon(Icons.Outlined.Person, "Profile", tint = Color.White.copy(alpha = 0.82f), modifier = Modifier.size(16.dp))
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
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(160),
        label = "playAlpha",
    )
    if (alpha <= 0.01f) return
    Box(
        modifier
            .size(64.dp)
            .graphicsLayer { this.alpha = alpha }
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.42f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Outlined.PlayArrow, "Play", tint = Color.White, modifier = Modifier.size(30.dp))
    }
}

@Composable
internal fun ReelBufferingPulse(modifier: Modifier = Modifier) {
    val pulse = rememberInfiniteTransition(label = "reelBuffer")
    val alpha by pulse.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(tween(880, easing = LinearEasing), RepeatMode.Reverse),
        label = "reelBufferAlpha",
    )
    Box(
        modifier
            .size(46.dp)
            .graphicsLayer { this.alpha = alpha }
            .border(1.5.dp, Color.White.copy(alpha = 0.72f), CircleShape),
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
                    if (cinematic) Modifier.size(width = 360.dp, height = 640.dp)
                    else Modifier.fillMaxSize(),
                )
                .clip(if (cinematic) RoundedCornerShape(TsukiTokens.StageRadius) else RoundedCornerShape(0.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.04f),
                            Color.White.copy(alpha = 0.10f),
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
    Column(modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    handle.take(1).uppercase(),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    "@$handle",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = androidx.compose.ui.text.TextStyle(shadow = TsukiTokens.OverlayShadow),
                )
                if (!chip.isNullOrBlank()) {
                    Text(
                        chip,
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = androidx.compose.ui.text.TextStyle(shadow = TsukiTokens.OverlayShadow),
                    )
                }
            }
        }
        if (caption.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                caption,
                color = Color.White.copy(alpha = 0.94f),
                fontSize = 14.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Normal,
                maxLines = if (captionOpen) 6 else 2,
                overflow = TextOverflow.Ellipsis,
                style = androidx.compose.ui.text.TextStyle(shadow = TsukiTokens.OverlayShadow),
                modifier = Modifier.clickable(onClick = onToggleCaption),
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
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .offset {
                        val x = (widthPx * stamp - 18.dp.toPx()).roundToInt()
                            .coerceIn(0, (widthPx - 40).coerceAtLeast(0))
                        IntOffset(x, 0)
                    }
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.70f))
                    .padding(horizontal = 7.dp, vertical = 3.dp),
            )
            Spacer(Modifier.height(6.dp))
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(16.dp)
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
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.22f)),
            )
            Box(
                Modifier
                    .fillMaxWidth(shown.coerceAtLeast(0.012f))
                    .height(trackH.dp)
                    .clip(RoundedCornerShape(50))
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
    var volumeOpen by remember { mutableStateOf(false) }
    val volumeHover = remember { MutableInteractionSource() }
    val volumeHovered by volumeHover.collectIsHoveredAsState()
    val likeScale by animateFloatAsState(
        targetValue = if (liked) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
        label = "likePulse",
    )
    Column(
        modifier.width(64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RailAction(
            icon = if (liked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
            count = compactTsukiCount(likeCount),
            active = liked,
            activeTint = TsukiTokens.Like,
            tooltip = "Like",
            iconScale = likeScale,
            onClick = onLike,
        )
        RailAction(
            icon = Icons.Outlined.ModeComment,
            count = compactTsukiCount(commentCount),
            active = false,
            activeTint = Color.White,
            tooltip = "Comments",
            onClick = onComments,
        )
        RailAction(
            icon = Icons.Outlined.ThumbDown,
            count = compactTsukiCount(dislikeCount),
            active = disliked,
            activeTint = Color(0xFFE8C07A),
            tooltip = "Dislike",
            onClick = onDislike,
        )
        if (downloading) {
            Box(
                Modifier
                    .size(TsukiTokens.ActionSize)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.42f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.material3.CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp),
                )
            }
        } else {
            RailAction(
                icon = Icons.Outlined.Download,
                count = "",
                active = false,
                activeTint = Color.White,
                tooltip = "Download",
                onClick = onDownload,
            )
        }
        RailAction(
            icon = Icons.Outlined.IosShare,
            count = "",
            active = false,
            activeTint = Color.White,
            tooltip = "Share",
            onClick = onShare,
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .hoverable(volumeHover)
                .clickable(onClick = {
                    volumeOpen = !volumeOpen
                    onToggleSound()
                }),
        ) {
            Box(
                Modifier
                    .size(TsukiTokens.ActionSize)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = if (volumeHovered || volumeOpen || !soundOn) 0.56f else 0.42f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (soundOn) Icons.AutoMirrored.Outlined.VolumeUp else Icons.AutoMirrored.Outlined.VolumeOff,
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
    iconScale: Float = 1f,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        targetValue = if (hovered) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
        label = "railHover",
    )
    val tint by animateColorAsState(
        targetValue = if (active) activeTint else Color.White,
        animationSpec = tween(160),
        label = "railTint",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Box(
            Modifier
                .size(TsukiTokens.ActionSize)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = if (hovered || active) 0.56f else 0.42f))
                .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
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
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                style = androidx.compose.ui.text.TextStyle(shadow = TsukiTokens.OverlayShadow),
            )
        }
    }
}

@Composable
private fun VolumeTrack(volume: Float, onVolume: (Float) -> Unit) {
    Box(
        Modifier
            .width(18.dp)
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
                .width(3.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.18f)),
        )
        Box(
            Modifier
                .width(3.dp)
                .fillMaxHeight(volume.coerceIn(0.04f, 1f))
                .clip(RoundedCornerShape(50))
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
