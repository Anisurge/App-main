package com.r3ap3redit.anisurgex.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Shared compact pill badges for chat, profile, and settings. */

@Composable
fun ProBadge(
    modifier: Modifier = Modifier,
    compact: Boolean = true,
) {
    ModernBadge(
        label = "PRO",
        textColor = Color(0xFF1A1200),
        background = Brush.horizontalGradient(
            listOf(
                Color(0xFFFFF3C4),
                Color(0xFFFFD54F),
                Color(0xFFFFB300),
            ),
        ),
        border = Color(0xFFFFE082).copy(alpha = 0.65f),
        modifier = modifier,
        compact = compact,
    )
}

@Composable
fun StaffBadge(
    modifier: Modifier = Modifier,
    compact: Boolean = true,
) {
    ModernBadge(
        label = "STAFF",
        textColor = Color.White,
        background = Brush.horizontalGradient(
            listOf(
                Color(0xFF1D4ED8),
                Color(0xFF3B82F6),
                Color(0xFF60A5FA),
            ),
        ),
        border = Color(0xFF93C5FD).copy(alpha = 0.5f),
        modifier = modifier,
        compact = compact,
    )
}

@Composable
fun BotBadge(
    modifier: Modifier = Modifier,
    compact: Boolean = true,
) {
    ModernBadge(
        label = "BOT",
        textColor = Color.White,
        background = Brush.horizontalGradient(
            listOf(
                Color(0xFF6D28D9),
                Color(0xFF8B5CF6),
                Color(0xFF22D3EE),
            ),
        ),
        border = Color(0xFFC4B5FD).copy(alpha = 0.45f),
        modifier = modifier,
        compact = compact,
    )
}

@Composable
fun ModernBadge(
    label: String,
    textColor: Color,
    background: Brush,
    border: Color,
    modifier: Modifier = Modifier,
    compact: Boolean = true,
    fontSize: TextUnit = if (compact) 9.sp else 11.sp,
    horizontalPadding: Dp = if (compact) 7.dp else 9.dp,
    verticalPadding: Dp = if (compact) 2.5.dp else 3.5.dp,
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(background, shape)
            .border(0.5.dp, border, shape)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.55.sp,
            maxLines = 1,
        )
    }
}
