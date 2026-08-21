package com.r3ap3redit.anisurgex.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Mic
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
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
import com.r3ap3redit.anisurgex.data.models.LatestEpisodeLang
import com.r3ap3redit.anisurgex.data.models.latestEpisodeLang
import com.r3ap3redit.anisurgex.i18n.resolveDisplayTitle
import com.r3ap3redit.anisurgex.theme.AppColors

/**
 * Modern Anime Card with smooth Apple-inspired motion physics,
 * glassmorphic badges, smart score normalization, and clean metadata hierarchy.
 */
@Composable
fun AnimeCard(
    item: AnimeItem,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    /** When true, shows a SUB / DUB / SUB·DUB badge for the latest aired episode (top-right). */
    showLatestLangBadge: Boolean = false,
    /** When true, wraps the title instead of clamping it to two lines. */
    showFullTitle: Boolean = false,
    /** Dantotsu compact mode: smaller visual, corner score. */
    compact: Boolean = false,
    /** Control visibility of score/rating badges. */
    showScore: Boolean = true,
    /** Spring scale-in on first compose. */
    animateEnter: Boolean = false,
    /** TV: park focus + explicit D-pad neighbors via [tvFocusableClick]. */
    focusRequester: androidx.compose.ui.focus.FocusRequester? = null,
    focusProps: (androidx.compose.ui.focus.FocusProperties.() -> Unit)? = null,
    onDpad: ((androidx.compose.ui.input.key.Key) -> Boolean)? = null,
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()

    // Smooth hover elevation lift
    val lift by animateDpAsState(
        targetValue = if (hovered) 4.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "card_lift",
    )
    val cardScale by animateFloatAsState(
        targetValue = if (hovered) 1.035f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "card_scale",
    )

    // Optional enter pop
    var entered by remember(animateEnter) { mutableStateOf(!animateEnter) }
    LaunchedEffect(animateEnter) {
        if (animateEnter) entered = true
    }
    val enterScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.90f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "anime_card_enter",
    )

    Column(
        modifier = modifier
            .then(
                if (animateEnter) {
                    Modifier.graphicsLayer {
                        scaleX = enterScale
                        scaleY = enterScale
                    }
                } else {
                    Modifier
                }
            )
            .hoverable(inter)
            .tvFocusableClick(
                focusRequester = focusRequester,
                focusProps = focusProps,
                onDpad = onDpad,
                onClick = onClick,
            )
            .offset(y = -lift)
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
    ) {
        // ── Poster Container ─────────────────────────────────────────────────
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4.2f)
                .clip(RoundedCornerShape(16.dp))
                .background(AppColors.surfaceVariant)
                .border(
                    width = if (hovered) 1.5.dp else 0.5.dp,
                    color = if (hovered) AppColors.accent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(16.dp),
                )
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
                modifier = Modifier.fillMaxSize(),
            )

            // ── Rating Badge (Top-Start) ────────────────────────────────────
            if (!badgeText.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(7.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.75f))
                        .border(0.5.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            } else if (showScore && (item.score ?: 0) > 0) {
                val rawScore = item.score?.toDouble() ?: 0.0
                // Normalize 100-point scores (AniList/ReAnime) to 10-point scale: e.g. 88 -> 8.8
                val normalizedScore = if (rawScore > 10.0) rawScore / 10.0 else rawScore
                val formattedScore = "${((normalizedScore * 10).toInt() / 10.0).let { if (it == it.toInt().toDouble()) "${it.toInt()}.0" else "$it" }}"

                val scoreModifier = if (compact) {
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                } else {
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(7.dp)
                }
                Row(
                    modifier = scoreModifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.75f))
                        .border(0.5.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFB800),
                        modifier = Modifier.size(if (compact) 10.dp else 11.dp),
                    )
                    Text(
                        text = formattedScore,
                        color = Color.White,
                        fontSize = if (compact) 9.5.sp else 10.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // ── Latest-Episode Language Badge (Top-End) ────────────────────
            if (showLatestLangBadge) {
                item.latestEpisodeLang?.let { lang ->
                    LatestLangBadge(
                        lang = lang,
                        modifier = Modifier.align(Alignment.TopEnd).padding(7.dp),
                    )
                }
            }

            // ── Multi-layer Bottom Gradient for Tag Legibility ───────────────
            Box(
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.40f)
                    .align(Alignment.BottomCenter)
                    .drawWithCache {
                        val gradient = Brush.verticalGradient(
                            0f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.75f),
                        )
                        onDrawBehind { drawRect(gradient) }
                    }
            )

            // ── Episode / Format Badges (Bottom-Start) ──────────────────────
            val subCount = item.subbed.let { if (it > 0) it else item.epCount ?: 0 }
            val dubCount = item.dubbed
            val hasEpisodes = subCount > 0 || dubCount > 0

            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(7.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (subCount > 0) {
                    EpisodeBadge(
                        icon = Icons.Default.ClosedCaption,
                        count = subCount,
                    )
                }
                if (dubCount > 0) {
                    EpisodeBadge(
                        icon = Icons.Default.Mic,
                        count = dubCount,
                    )
                }
                // If no sub/dub info is available, show format pill (e.g. MOVIE, OVA) if present
                if (!hasEpisodes && !item.type.isNullOrBlank() && item.type.uppercase() != "TV") {
                    Text(
                        text = item.type.uppercase(),
                        color = Color.White.copy(alpha = 0.90f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.65f))
                            .border(0.5.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                    )
                }
            }

            // ── Hover / Focus Play Overlay ──────────────────────────────────
            val overlayAlpha by animateFloatAsState(
                targetValue = if (hovered) 1f else 0f,
                animationSpec = tween(180),
                label = "overlay_alpha",
            )
            val playScale by animateFloatAsState(
                targetValue = if (hovered) 1f else 0.75f,
                animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
                label = "play_scale",
            )
            if (overlayAlpha > 0f) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f * overlayAlpha)),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .scale(playScale)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.94f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = "Play",
                            tint = Color.Black,
                            modifier = Modifier.size(22.dp).offset(x = 1.dp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // ── Title & Metadata Hierarchy ───────────────────────────────────────
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp)
        ) {
            Text(
                text = item.resolveDisplayTitle(),
                color = AppColors.text,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = if (showFullTitle) Int.MAX_VALUE else 2,
                overflow = if (showFullTitle) TextOverflow.Clip else TextOverflow.Ellipsis,
                lineHeight = 16.5.sp,
                modifier = Modifier.fillMaxWidth().heightIn(min = 34.dp),
            )

            Spacer(Modifier.height(2.dp))

            val metaText = buildString {
                if (!item.type.isNullOrBlank()) append(item.type)
                val epOrDur = when {
                    item.epCount != null && item.epCount!! > 0 -> "${item.epCount} eps"
                    !item.duration.isNullOrBlank() && item.duration != "0" -> "${item.duration}m"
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
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun EpisodeBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color.Black.copy(alpha = 0.72f))
            .border(0.5.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(6.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(11.dp),
        )
        Text(
            text = count.toString(),
            color = Color.White,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun LatestLangBadge(
    lang: LatestEpisodeLang,
    modifier: Modifier = Modifier,
) {
    val (label, bg) = when (lang) {
        LatestEpisodeLang.SUB -> "SUB" to Color(0xFF2563EB)
        LatestEpisodeLang.DUB -> "DUB" to Color(0xFF9333EA)
        LatestEpisodeLang.SUB_DUB -> "SUB·DUB" to Color(0xFF059669)
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg.copy(alpha = 0.90f))
            .border(0.5.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(6.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
