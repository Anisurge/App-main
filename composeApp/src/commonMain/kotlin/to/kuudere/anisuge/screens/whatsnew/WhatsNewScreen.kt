package com.r3ap3redit.anisurgex.screens.whatsnew

import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import com.r3ap3redit.anisurgex.theme.AppColors
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.screens.watch.MizukiPlayerTokens
import com.r3ap3redit.anisurgex.screens.watch.mizukiGlass

private data class WhatsNewHighlight(
    val icon: ImageVector,
    val title: String,
    val body: String,
)

private val HIGHLIGHTS = listOf(
    WhatsNewHighlight(
        icon = Icons.Filled.AutoAwesome,
        title = "One liquid-glass look, everywhere",
        body = "Home, the player, Watch Together, and Community Chat now share the same obsidian glass, amber-accented design language.",
    ),
    WhatsNewHighlight(
        icon = Icons.Filled.Dashboard,
        title = "A real floating dock",
        body = "Home, Search, Watchlist, Schedule, Downloads, and Settings — one glass dock, always in reach.",
    ),
    WhatsNewHighlight(
        icon = Icons.Filled.ChatBubbleOutline,
        title = "Community Chat, rebuilt",
        body = "Grouped messages, a real connection indicator, an online-members list, message reporting, and per-user blocking.",
    ),
    WhatsNewHighlight(
        icon = Icons.Filled.Groups,
        title = "Watch Together, fixed",
        body = "Chat now always opens and closes properly in fullscreen, and playback controls behave the way they should.",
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
    var startAnimation by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { startAnimation = true }
    val contentAlpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(500),
        label = "whats_new_alpha",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.backgroundGradient),
    ) {
        // Soft amber ambient glow, top-right — matches the rest of the Mizuki chrome.
        Box(
            modifier = Modifier
                .size(420.dp)
                .align(Alignment.TopEnd)
                .offset(x = 140.dp, y = (-140).dp)
                .background(MizukiPlayerTokens.Amber.copy(alpha = 0.10f), CircleShape),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .alpha(contentAlpha)
                .padding(horizontal = 24.dp),
        ) {
            Spacer(Modifier.weight(1f, fill = false).heightIn(min = 32.dp))

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MizukiPlayerTokens.Amber.copy(alpha = 0.18f))
                    .border(BorderStroke(1.dp, MizukiPlayerTokens.Amber.copy(alpha = 0.5f)), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = MizukiPlayerTokens.AmberSoft,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                "What's new",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "You're on the latest version — here's what changed.",
                color = MizukiPlayerTokens.TextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )

            Spacer(Modifier.height(28.dp))

            LazyColumn(
                modifier = Modifier.weight(1f, fill = true),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(HIGHLIGHTS) { highlight ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .mizukiGlass(MizukiPlayerTokens.CardShape)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MizukiPlayerTokens.Amber.copy(alpha = 0.16f))
                                .border(BorderStroke(1.dp, MizukiPlayerTokens.Amber.copy(alpha = 0.35f)), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                highlight.icon,
                                contentDescription = null,
                                tint = MizukiPlayerTokens.AmberSoft,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                highlight.title,
                                color = Color.White,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                highlight.body,
                                color = MizukiPlayerTokens.TextSecondary,
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            val btnInter = remember { MutableInteractionSource() }
            val btnHovered by btnInter.collectIsHoveredAsState()
            val btnPressed by btnInter.collectIsPressedAsState()
            val btnScale by animateFloatAsState(
                targetValue = when {
                    btnPressed -> 0.94f
                    btnHovered -> 1.025f
                    else -> 1f
                },
                animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
                label = "whats_new_btn_scale",
            )

            Button(
                onClick = onContinue,
                interactionSource = btnInter,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .navigationBarsPadding()
                    .graphicsLayer {
                        scaleX = btnScale
                        scaleY = btnScale
                    },
            ) {
                Text("Continue", fontWeight = FontWeight.Black, fontSize = 15.sp)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
