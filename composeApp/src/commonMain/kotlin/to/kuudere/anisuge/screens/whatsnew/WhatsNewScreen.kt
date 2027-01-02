package com.r3ap3redit.anisurgex.screens.whatsnew

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.ArrowRight
import com.composables.icons.lucide.Gauge
import com.composables.icons.lucide.LayoutDashboard
import com.composables.icons.lucide.Library
import com.composables.icons.lucide.Sparkles

private data class WhatsNewHighlight(
    val icon: ImageVector,
    val tag: String,
    val tagColor: Color,
    val title: String,
    val body: String,
)

private val HIGHLIGHTS = listOf(
    WhatsNewHighlight(
        icon = Lucide.Sparkles,
        tag = "DESIGN",
        tagColor = AppColors.text,
        title = "Borderless Dark Cinema & new splash",
        body = "Refreshed across the app with Miuix squircles, Lucide icons, Plus Jakarta Sans typography, shimmer skeletons, and a seamless OLED Mizuki splash screen.",
    ),
    WhatsNewHighlight(
        icon = Lucide.Library,
        tag = "INBOX & SCHEDULE",
        tagColor = AppColors.text,
        title = "Gift notifications & Schedule Grid/List",
        body = "See in-app notifications showing what sticker or frame was gifted and who sent it, plus a clearer Grid/List toggle and stricter My List filtering in Schedule.",
    ),
    WhatsNewHighlight(
        icon = Lucide.Gauge,
        tag = "FIXES",
        tagColor = AppColors.text,
        title = "Mobile Home, Tsuki sharing & Wrapped",
        body = "Tightened phone Home spacing so the top bar, profile, and Continue Watching clear the dock; fixed Tsuki reel sharing over video and Wrapped dialog layout.",
    ),
)

/**
 * One-time reveal shown right after an app update — see [com.r3ap3redit.anisurgex.navigation.Screen.WhatsNew].
 * Not shown on fresh installs (nothing to compare against yet).
 */
@Composable
fun WhatsNewScreen(
    onContinue: () -> Unit,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    var startAnimation by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        startAnimation = true
        runCatching { focusRequester.requestFocus() }
    }

    val contentAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = MizukiOpenUiMotion.floatSpec(360, reduceMotion),
        label = "whats_new_alpha",
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.backgroundGradient)
            .safeDrawingPadding()
            .focusRequester(focusRequester)
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp && (event.key == Key.Enter || event.key == Key.Spacebar)) {
                    onContinue()
                    true
                } else {
                    false
                }
            }
            .focusable(),
    ) {
        val isCompact = maxWidth < 760.dp

        // Atmospheric amber ambient glow, top-right
        Box(
            modifier = Modifier
                .size(540.dp)
                .align(Alignment.TopEnd)
                .offset(x = 160.dp, y = (-140).dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            AppColors.accent.copy(alpha = 0.16f),
                            AppColors.accent.copy(alpha = 0.04f),
                            Color.Transparent,
                        ),
                    ),
                    CircleShape,
                ),
        )

        // Subtle purple / indigo ambient glow, bottom-left
        Box(
            modifier = Modifier
                .size(480.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-140).dp, y = 140.dp)
                .background(
                    Brush.radialGradient(
                        listOf(
                            Color(0xFFA855F7).copy(alpha = 0.10f),
                            Color(0xFFA855F7).copy(alpha = 0.02f),
                            Color.Transparent,
                        ),
                    ),
                    CircleShape,
                ),
        )

        // Centered responsive content container
        Column(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth()
                .align(Alignment.Center)
                .alpha(contentAlpha)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = if (isCompact) 20.dp else 36.dp,
                    vertical = if (isCompact) 28.dp else 44.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Pill header badge (borderless)
            Row(
                modifier = Modifier
                    .mizukiCardEntrance(index = 0, key = "whatsNewHeader", reduceMotion = reduceMotion)
                    .squircleBackground(color = AppColors.accent.copy(alpha = 0.16f), cornerRadius = 999.dp)
                    .squircleClip(cornerRadius = 999.dp)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Icon(
                    Lucide.Sparkles,
                    contentDescription = null,
                    tint = AppColors.accent,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    "WHAT'S NEW IN MIZUKI",
                    color = AppColors.accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "Experience the new update",
                color = AppColors.text,
                fontSize = if (isCompact) 28.sp else 36.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.8).sp,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "See what’s new in Tsuki, choose a new app logo, and explore the playback improvements.",
                color = AppColors.textMuted,
                fontSize = if (isCompact) 13.5.sp else 15.sp,
                lineHeight = if (isCompact) 20.sp else 22.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 560.dp),
            )

            Spacer(Modifier.height(32.dp))

            val columns = if (isCompact) 1 else 2
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(if (isCompact) 12.dp else 16.dp),
            ) {
                HIGHLIGHTS.chunked(columns).forEachIndexed { rowIndex, row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        row.forEachIndexed { colIndex, highlight ->
                            HighlightCard(
                                highlight = highlight,
                                index = rowIndex * columns + colIndex + 1,
                                reduceMotion = reduceMotion,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(36.dp))

            // Continue Action Button
            val btnInter = remember { MutableInteractionSource() }

            Box(
                modifier = Modifier
                    .widthIn(max = 340.dp)
                    .fillMaxWidth()
                    .height(52.dp)
                    .mizukiPressFeedback(btnInter, pressedScale = 0.96f, hoveredScale = 1.025f, reduceMotion = reduceMotion)
                    .squircleBackground(color = AppColors.accent, cornerRadius = 26.dp)
                    .squircleClip(cornerRadius = 26.dp)
                    .hoverable(btnInter)
                    .clickable(interactionSource = btnInter, indication = null, onClick = onContinue),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "Continue to Mizuki",
                        color = AppColors.onAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    )
                    Icon(
                        Lucide.ArrowRight,
                        contentDescription = null,
                        tint = AppColors.onAccent,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "Press Enter or click to continue",
                color = AppColors.textDim,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HighlightCard(
    highlight: WhatsNewHighlight,
    index: Int,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val cardBg by animateColorAsState(
        targetValue = if (isHovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "highlight_card_bg",
    )

    Box(
        modifier = modifier
            .mizukiCardEntrance(index = index, key = highlight.title, reduceMotion = reduceMotion)
            .mizukiPressFeedback(interactionSource, pressedScale = 0.98f, hoveredScale = 1.015f, reduceMotion = reduceMotion)
            .squircleBackground(color = cardBg, cornerRadius = 20.dp)
            .squircleClip(cornerRadius = 20.dp)
            .hoverable(interactionSource)
            .padding(20.dp),
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Feature Icon Box
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .squircleBackground(color = highlight.tagColor.copy(alpha = 0.14f), cornerRadius = 13.dp)
                        .squircleClip(cornerRadius = 13.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        highlight.icon,
                        contentDescription = null,
                        tint = highlight.tagColor,
                        modifier = Modifier.size(22.dp),
                    )
                }

                // Category Tag Chip
                Box(
                    modifier = Modifier
                        .squircleBackground(color = highlight.tagColor.copy(alpha = 0.12f), cornerRadius = 8.dp)
                        .squircleClip(cornerRadius = 8.dp)
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                ) {
                    Text(
                        highlight.tag,
                        color = highlight.tagColor,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                highlight.title,
                color = AppColors.text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )

            Spacer(Modifier.height(6.dp))

            Text(
                highlight.body,
                color = AppColors.textMuted,
                fontSize = 13.sp,
                lineHeight = 19.sp,
            )
        }
    }
}
