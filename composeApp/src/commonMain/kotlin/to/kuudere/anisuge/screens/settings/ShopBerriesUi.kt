package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.r3ap3redit.anisurgex.theme.AppColors
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val ShopBerryMuted: Color get() = AppColors.textMuted
internal val ShopBerryGold = Color(0xFFFFD54F)
internal val ShopBerryGoldDim = Color(0xFFFFB300)
internal val ShopBerryPanel get() = AppColors.surfaceVariant

/** One Piece Beli / Berries currency mark (B with two vertical strokes — same glyph as ฿). */
internal const val BELI_SYMBOL = "฿"

@Composable
internal fun BerryIcon(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    color: Color = ShopBerryGold,
) {
    Text(
        text = BELI_SYMBOL,
        color = color,
        fontSize = (size.value * 0.95f).sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier,
    )
}

@Composable
internal fun BerriesAmountLabel(
    amount: Int,
    modifier: Modifier = Modifier,
    iconSize: Dp = 18.dp,
    textColor: Color = ShopBerryGoldDim,
    fontSize: androidx.compose.ui.unit.TextUnit = 14.sp, // default
    fontWeight: FontWeight = FontWeight.SemiBold,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        BerryIcon(size = iconSize)
        Text(
            formatBerries(amount),
            color = textColor,
            fontSize = fontSize,
            fontWeight = fontWeight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

internal fun formatBerries(amount: Int): String {
    val negative = amount < 0
    val n = kotlin.math.abs(amount)
    val raw = n.toString()
    val grouped = raw.reversed().chunked(3).joinToString(",").reversed()
    return if (negative) "-$grouped" else grouped
}
