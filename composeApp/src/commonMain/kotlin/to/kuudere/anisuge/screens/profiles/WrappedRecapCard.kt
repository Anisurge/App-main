package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.data.models.ViewingInsights

private val CardAmber = Color(0xFFF59E0B)
private val CardIndigo = Color(0xFF6366F1)
private val CardBgTop = Color(0xFF08080B)
private val CardBgBottom = Color(0xFF050507)
private val CardText = Color(0xFFFFFFFF)
private val CardMuted = Color(0xFF9E9E9E)
private val CardDim = Color(0xFF6E6E6E)

/** Fixed density so sp sizes in the card map 1:1 to the 1080x1620 pixel design. */
private val CardDensity = Density(1f)

/**
 * Renders the shareable Wrapped recap card offscreen at a fixed 1080x1620 (density 1),
 * so the exported PNG looks identical on every device and theme.
 */
@Composable
internal fun rememberRecapCardBitmap(data: ViewingInsights, profileName: String): ImageBitmap {
    val textMeasurer = rememberTextMeasurer()
    return remember(data, profileName, textMeasurer) { drawRecapCardBitmap(textMeasurer, data, profileName) }
}

internal fun drawRecapCardBitmap(textMeasurer: TextMeasurer, data: ViewingInsights, profileName: String): ImageBitmap {
    val width = 1080
    val height = 1620
    val bitmap = ImageBitmap(width, height)
    val canvas = Canvas(bitmap)
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, canvas, Size(width.toFloat(), height.toFloat())) {
        drawRecapCard(width.toFloat(), height.toFloat(), textMeasurer, data, profileName)
    }
    return bitmap
}

private fun DrawScope.drawRecapCard(
    width: Float,
    height: Float,
    textMeasurer: TextMeasurer,
    data: ViewingInsights,
    profileName: String,
) {
    drawRect(Brush.verticalGradient(listOf(CardBgTop, CardBgBottom), startY = 0f, endY = height))
    drawRect(Brush.radialGradient(
        colors = listOf(CardAmber.copy(alpha = 0.20f), Color.Transparent),
        center = Offset(width * 0.85f, height * 0.10f),
        radius = width * 0.75f,
    ))
    drawRect(Brush.radialGradient(
        colors = listOf(CardIndigo.copy(alpha = 0.12f), Color.Transparent),
        center = Offset(width * 0.08f, height * 0.97f),
        radius = width * 0.65f,
    ))

    val margin = 90f
    var y = 96f
    drawRoundRect(
        color = CardAmber,
        topLeft = Offset(margin, y),
        size = Size(12f, 52f),
        cornerRadius = CornerRadius(6f, 6f),
    )
    y += recapText(textMeasurer, "MIZUKI WRAPPED", margin + 40f, y - 4f, cardStyle(32f, FontWeight.Bold, letterSpacing = 7f)) + 18f
    y += 40f
    y += recapText(textMeasurer, data.year.toString(), margin - 6f, y, cardStyle(190f, FontWeight.ExtraBold)) + 24f
    val title = if (profileName.isBlank()) "Your year in anime" else "$profileName's year in anime"
    y += recapText(textMeasurer, title, margin - 2f, y, cardStyle(40f, FontWeight.Medium, CardMuted)) + 44f

    recapHairline(margin, y, width - margin * 2)
    y += 54f

    y += recapText(textMeasurer, "TIME WATCHED", margin, y, cardStyle(28f, FontWeight.Bold, CardMuted, letterSpacing = 5f)) + 20f
    y += recapText(textMeasurer, viewingDurationLong(data.watchSeconds), margin - 4f, y, cardStyle(132f, FontWeight.ExtraBold, CardAmber)) + 60f

    val columnWidth = (width - margin * 2 - 60f) / 2f
    recapStatColumn(textMeasurer, data.completedSeries.toString(), "Completed series", margin, y)
    recapStatColumn(textMeasurer, data.episodes.toString(), "Episodes watched", margin + columnWidth + 60f, y)
    y += 120f

    recapHairline(margin, y, width - margin * 2)
    y += 54f

    y += recapText(textMeasurer, "MONTHLY VIEWING", margin, y, cardStyle(28f, FontWeight.Bold, CardMuted, letterSpacing = 5f)) + 32f
    y += drawRecapMonths(textMeasurer, data, margin, y, width - margin * 2) + 44f

    recapHairline(margin, y, width - margin * 2)
    y += 54f

    if (data.topAnime.isNotEmpty()) {
        y += recapText(textMeasurer, "MOST WATCHED ANIME", margin, y, cardStyle(28f, FontWeight.Bold, CardMuted, letterSpacing = 5f)) + 28f
        data.topAnime.take(3).forEachIndexed { index, anime ->
            y += recapText(textMeasurer, "%02d".format(index + 1), margin, y + 4f, cardStyle(34f, FontWeight.ExtraBold, CardAmber)) + 0f
            val shownTitle = anime.title.take(38) + if (anime.title.length > 38) "…" else ""
            val rowHeight = recapTopRow(textMeasurer, shownTitle, viewingDurationLong(anime.watchSeconds), margin + 58f, y, width - margin)
            y += rowHeight + 26f
        }
        y += 6f
    }

    if (data.genres.isNotEmpty()) {
        y += recapText(textMeasurer, "MOST WATCHED GENRES", margin, y, cardStyle(28f, FontWeight.Bold, CardMuted, letterSpacing = 5f)) + 20f
        y += recapText(textMeasurer, data.genres.take(3).joinToString("  ·  ") { it.name }, margin - 2f, y, cardStyle(38f, FontWeight.SemiBold)) + 28f
    }

    recapText(
        textMeasurer,
        "Measured playback · Never estimated",
        margin,
        height - 132f,
        cardStyle(26f, FontWeight.Normal, CardDim),
    )
    recapText(
        textMeasurer,
        data.coverageStartedAt?.let { "Recording since ${it.take(10)} · Monthly totals use UTC" } ?: "Monthly totals use UTC",
        margin,
        height - 92f,
        cardStyle(24f, FontWeight.Normal, CardDim),
    )
}

private fun DrawScope.recapStatColumn(textMeasurer: TextMeasurer, value: String, label: String, x: Float, y: Float) {
    var cursor = y
    cursor += recapText(textMeasurer, value, x, cursor, cardStyle(64f, FontWeight.Bold, CardText)) + 8f
    recapText(textMeasurer, label, x, cursor, cardStyle(28f, FontWeight.Normal, CardMuted))
}

private fun DrawScope.recapTopRow(
    textMeasurer: TextMeasurer,
    title: String,
    time: String,
    x: Float,
    y: Float,
    rightEdge: Float,
): Int {
    val titleLayout = textMeasurer.measure(title, cardStyle(36f, FontWeight.SemiBold), density = CardDensity)
    drawText(titleLayout, topLeft = Offset(x, y))
    val timeLayout = textMeasurer.measure(time, cardStyle(30f, FontWeight.Normal, CardMuted), density = CardDensity)
    drawText(timeLayout, topLeft = Offset(rightEdge - timeLayout.size.width, y + 6f))
    return titleLayout.size.height
}

private fun DrawScope.drawRecapMonths(
    textMeasurer: TextMeasurer,
    data: ViewingInsights,
    left: Float,
    top: Float,
    chartWidth: Float,
): Int {
    val months = (1..12).map { month -> data.months.firstOrNull { it.month == month }?.watchSeconds ?: 0.0 }
    val maximum = months.maxOrNull()?.takeIf { it > 0 } ?: return 0
    val letters = listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")
    val peakMonths = months.mapIndexedNotNull { index, value -> if (value == maximum) index else null }
    val chartHeight = 240f
    val gap = 14f
    val barWidth = (chartWidth - gap * 11) / 12f
    months.forEachIndexed { index, seconds ->
        val fraction = (seconds / maximum).toFloat().coerceIn(0f, 1f)
        val barHeight = (chartHeight * fraction).coerceAtLeast(if (seconds > 0) 10f else 6f)
        val x = left + index * (barWidth + gap)
        val yTop = top + chartHeight - barHeight
        drawRoundRect(
            color = if (index in peakMonths) CardAmber else CardText.copy(alpha = 0.20f),
            topLeft = Offset(x, yTop),
            size = Size(barWidth, barHeight),
            cornerRadius = CornerRadius(10f, 10f),
        )
        recapText(textMeasurer, letters[index], x + barWidth / 2f - 8f, top + chartHeight + 16f, cardStyle(24f, FontWeight.Normal, CardDim))
    }
    return (chartHeight + 52f).toInt()
}

private fun DrawScope.recapHairline(x: Float, y: Float, width: Float) {
    drawRect(color = CardText.copy(alpha = 0.10f), topLeft = Offset(x, y), size = Size(width, 2f))
}

private fun cardStyle(
    sizePx: Float,
    weight: FontWeight,
    color: Color = CardText,
    letterSpacing: Float = 0f,
) = TextStyle(
    fontSize = sizePx.sp,
    fontWeight = weight,
    color = color,
    letterSpacing = letterSpacing.sp,
)

private fun DrawScope.recapText(
    textMeasurer: TextMeasurer,
    value: String,
    x: Float,
    y: Float,
    style: TextStyle,
): Int {
    val layout = textMeasurer.measure(value, style, density = CardDensity)
    drawText(layout, topLeft = Offset(x, y))
    return layout.size.height
}
