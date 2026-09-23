package com.r3ap3redit.anisurgex.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.data.models.AnimeItem
import com.r3ap3redit.anisurgex.i18n.resolveDisplayTitle
import com.r3ap3redit.anisurgex.theme.AppColors

/**
 * Pure, pristine, ultra-minimalist Anime Card across Phone, Desktop, and TV.
 * Uncluttered cover artwork, hairline glass borders, subtle score rating,
 * and clean typography hierarchy.
 */
@Composable
fun AnimeCard(
    item: AnimeItem,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    showLatestLangBadge: Boolean = false,
    showFullTitle: Boolean = false,
    compact: Boolean = false,
    showScore: Boolean = true,
    rankIndex: Int? = null,
    animateEnter: Boolean = false,
    focusRequester: androidx.compose.ui.focus.FocusRequester? = null,
    focusProps: (androidx.compose.ui.focus.FocusProperties.() -> Unit)? = null,
    onDpad: ((androidx.compose.ui.input.key.Key) -> Boolean)? = null,
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val pressed by inter.collectIsPressedAsState()

    // Smooth hover elevation lift & tactile press physics
    val lift by animateDpAsState(
        targetValue = if (hovered && !pressed) 5.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "card_lift",
    )
    val targetScale = when {
        pressed -> 0.95f
        hovered -> 1.04f
        else -> 1f
    }
    val cardScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.70f, stiffness = Spring.StiffnessMediumLow),
        label = "card_scale",
    )
    val innerImgScale by animateFloatAsState(
        targetValue = if (hovered && !pressed) 1.065f else 1.0f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "card_img_scale",
    )

    // Optional enter pop
    var entered by remember(animateEnter) { mutableStateOf(!animateEnter) }
    LaunchedEffect(animateEnter) {
        if (animateEnter) entered = true
    }
    val enterScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.90f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "anime_card_enter",
    )
    val enterAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "anime_card_alpha",
    )

    val posterShape = RoundedCornerShape(14.dp)
    val posterBorder = if (hovered) {
        BorderStroke(
            width = 1.5.dp,
            brush = Brush.verticalGradient(
                listOf(
                    AppColors.accent.copy(alpha = 0.95f),
                    AppColors.accent.copy(alpha = 0.45f),
                )
            )
        )
    } else {
        BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.22f),
                    Color.White.copy(alpha = 0.05f),
                )
            )
        )
    }

    Column(
        modifier = modifier
            .then(
                if (animateEnter) {
                    Modifier.graphicsLayer {
                        scaleX = enterScale
                        scaleY = enterScale
                        alpha = enterAlpha
                    }
                } else {
                    Modifier
                }
            )
            .hoverable(inter)
            .tvFocusableClick(
                focusRequester = focusRequester,
                focusProps = focusProps,
                interactionSource = inter,
                onDpad = onDpad,
                onClick = onClick,
            )
            .offset(y = -lift)
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
    ) {
        // ── Pure Liquid OS Poster Box ────────────────────────────────────────
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4.4f)
                .shadow(
                    elevation = if (hovered) 20.dp else 4.dp,
                    shape = posterShape,
                    ambientColor = if (hovered) AppColors.accent.copy(alpha = 0.25f) else Color.Black,
                    spotColor = if (hovered) AppColors.accent.copy(alpha = 0.40f) else Color.Black,
                )
                .clip(posterShape)
                .background(AppColors.surfaceVariant)
                .border(posterBorder, posterShape)
        ) {
            val url = when {
                item.imageUrl.startsWith("http") -> item.imageUrl
                item.imageUrl.isNotBlank() -> "https://api.reanime.to/img/poster/${item.imageUrl}"
                else -> ""
            }
            AsyncImage(
                model = url,
                contentDescription = item.resolveDisplayTitle(),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = innerImgScale
                        scaleY = innerImgScale
                    },
            )

            // Liquid OS Diagonal Glass Specular Sheen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (hovered) 0.16f else 0.10f),
                                Color.White.copy(alpha = if (hovered) 0.04f else 0.02f),
                                Color.Transparent,
                            ),
                            start = androidx.compose.ui.geometry.Offset(0f, 0f),
                            end = androidx.compose.ui.geometry.Offset(240f, 240f),
                        )
                    )
            )

            // Liquid OS Top Specular Hairline
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = if (hovered) 0.60f else 0.35f),
                                Color.Transparent,
                            )
                        )
                    )
            )

            // Bottom Shadow Vignette
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.40f),
                            ),
                            startY = 140f,
                        )
                    )
            )

            // ── Minimal Floating Top-Start Pill (Rank, Score, or Badge) ──────
            if (rankIndex != null) {
                val (rankBg, rankText) = when (rankIndex) {
                    0 -> Brush.linearGradient(listOf(Color(0xFFFFD700), Color(0xFFFFA500))) to Color.Black
                    1 -> Brush.linearGradient(listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8))) to Color.Black
                    2 -> Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFB45309))) to Color.White
                    else -> Brush.linearGradient(listOf(Color(0xCC090C14), Color(0xCC090C14))) to Color.White
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(rankBg)
                        .border(
                            1.dp,
                            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.10f))),
                            RoundedCornerShape(7.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "#${rankIndex + 1}",
                        color = rankText,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            } else if (!badgeText.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color(0xCC090C14))
                        .border(
                            1.dp,
                            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.08f))),
                            RoundedCornerShape(7.dp)
                        )
                        .padding(horizontal = 5.dp, vertical = 2.5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            } else if (showScore && (item.score ?: 0) > 0) {
                val rawScore = item.score?.toDouble() ?: 0.0
                val normalizedScore = if (rawScore > 10.0) rawScore / 10.0 else rawScore
                val formattedScore = "${((normalizedScore * 10).toInt() / 10.0).let { if (it == it.toInt().toDouble()) "${it.toInt()}.0" else "$it" }}"

                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color(0xD90A0D15))
                        .border(
                            1.dp,
                            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.08f))),
                            RoundedCornerShape(7.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFB800),
                        modifier = Modifier.size(10.dp),
                    )
                    Text(
                        text = formattedScore,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // ── Liquid OS Frosted Glass Play Overlay on Hover / TV Focus ─────
            val overlayAlpha by animateFloatAsState(
                targetValue = if (hovered) 1f else 0f,
                animationSpec = tween(160),
                label = "overlay_alpha",
            )
            val playScale by animateFloatAsState(
                targetValue = if (hovered) 1f else 0.70f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
                label = "play_scale",
            )
            if (overlayAlpha > 0f) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.38f * overlayAlpha)),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .scale(playScale)
                            .shadow(12.dp, CircleShape, spotColor = Color.Black.copy(alpha = 0.7f))
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.96f),
                                        Color.White.copy(alpha = 0.82f),
                                    )
                                )
                            )
                            .border(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White,
                                        Color.White.copy(alpha = 0.45f),
                                    )
                                ),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = "Play",
                            tint = Color(0xFF0F1118),
                            modifier = Modifier.size(22.dp).offset(x = 1.dp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(7.dp))

        // ── Clean Minimal Typography ─────────────────────────────────────────
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 1.dp)
        ) {
            Text(
                text = item.resolveDisplayTitle(),
                color = AppColors.text,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = if (showFullTitle) Int.MAX_VALUE else 2,
                overflow = if (showFullTitle) TextOverflow.Clip else TextOverflow.Ellipsis,
                lineHeight = 16.5.sp,
                modifier = Modifier.fillMaxWidth().heightIn(min = 33.dp),
            )

            Spacer(Modifier.height(2.dp))

            val metaText = buildString {
                if (!item.type.isNullOrBlank()) append(item.type)
                val epOrDur = when {
                    item.epCount != null && item.epCount!! > 0 -> "${item.epCount} eps"
                    !item.duration.isNullOrBlank() && item.duration != "0" -> {
                        val clean = item.duration.trim().removeSuffix("m").trim()
                        if (clean.isNotBlank() && clean != "0") "${clean}m" else ""
                    }
                    else -> ""
                }
                if (epOrDur.isNotBlank()) {
                    if (isNotEmpty()) append(" • ")
                    append(epOrDur)
                }
            }
            if (metaText.isNotBlank()) {
                Text(
                    text = metaText,
                    color = AppColors.textMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                Spacer(Modifier.height(13.dp))
            }
        }
    }
}
