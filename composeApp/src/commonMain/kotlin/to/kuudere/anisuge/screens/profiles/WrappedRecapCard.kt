package com.r3ap3redit.anisurgex.screens.profiles

import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.logo_txt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.data.models.ViewingInsights
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.i18n.ViewingStrings
import com.r3ap3redit.anisurgex.theme.PlusJakartaSansFamily
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.painterResource
import kotlin.math.min

internal const val RecapCardWidth = 1080
internal const val RecapCardHeight = 1620

private val CardDensity = Density(density = 1f, fontScale = 1f)
private val CardContent = Rect(64f, 48f, 1016f, 1592f)
private val TimePanel = Rect(48f, 398f, 1032f, 588f)
private val MonthPlot = Rect(64f, 834f, 1016f, 976f)

/** Measured content, not drawing cursors: every item owns a bounded, non-overlapping region. */
internal data class RecapCardText(
    val id: String,
    val layout: TextLayoutResult,
    val bounds: Rect,
    val region: Rect,
)

internal data class RecapCardMonth(
    val month: Int,
    val watchSeconds: Double,
    val bounds: Rect,
    val isPeak: Boolean,
)

/** Also exposed to tests so clipping/column collisions can be checked without pixel heuristics. */
internal data class RecapCardLayout(
    val texts: List<RecapCardText>,
    val months: List<RecapCardMonth>,
    val logoBounds: Rect,
    val animeRows: List<Rect>,
    val genreCards: List<Rect>,
)

internal enum class RecapCardTheme(
    val id: String,
    val displayName: String,
    val primaryAura: Color,
    val secondaryAura: Color,
    val panelGradient: List<Color>,
    val accentBorder: Color,
    val barPeakGradient: List<Color>,
    val barNormalGradient: List<Color>,
    val cardBackground: Color,
    val ink: Color,
    val muted: Color,
) {
    Sunset(
        id = "sunset",
        displayName = "Solar Sunset",
        primaryAura = Color(0xFF1DB954),
        secondaryAura = Color(0xFF0B3D1E),
        panelGradient = listOf(Color(0xFF169C46), Color(0xFF128C3E), Color(0xFF0F7A36)),
        accentBorder = Color(0x33000000),
        barPeakGradient = listOf(Color(0xFF08140C), Color(0xFF16351F)),
        barNormalGradient = listOf(Color(0xFF08140C).copy(alpha = 0.55f), Color(0xFF08140C).copy(alpha = 0.22f)),
        cardBackground = Color(0xFF1DB954),
        ink = Color(0xFF08140C),
        muted = Color(0xFF16351F),
    ),
    Cyberpunk(
        id = "cyberpunk",
        displayName = "Cyber Violet",
        primaryAura = Color(0xFF8B5CFF),
        secondaryAura = Color(0xFF3A1F7A),
        panelGradient = listOf(Color(0xFF7A4EF0), Color(0xFF6A3FE0), Color(0xFF5A32C8)),
        accentBorder = Color(0x33FFFFFF),
        barPeakGradient = listOf(Color.White, Color(0xFFE4D9FF)),
        barNormalGradient = listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.22f)),
        cardBackground = Color(0xFF8B5CFF),
        ink = Color.White,
        muted = Color(0xFFE4D9FF),
    ),
    Sakura(
        id = "sakura",
        displayName = "Sakura Bloom",
        primaryAura = Color(0xFFFF4D6D),
        secondaryAura = Color(0xFF7A1230),
        panelGradient = listOf(Color(0xFFFF6B84), Color(0xFFFF4D6D), Color(0xFFE83A5C)),
        accentBorder = Color(0x33FFFFFF),
        barPeakGradient = listOf(Color.White, Color(0xFFFFD6DE)),
        barNormalGradient = listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.22f)),
        cardBackground = Color(0xFFFF4D6D),
        ink = Color.White,
        muted = Color(0xFFFFD6DE),
    ),
}

/**
 * One final-size bitmap (about 6.7 MiB), shared by preview and export. Device density, font scale,
 * and the surrounding light/dark theme cannot change the exported layout or resource metrics.
 */
@Composable
internal fun rememberRecapCardBitmap(
    data: ViewingInsights,
    profileName: String,
    theme: RecapCardTheme = RecapCardTheme.Sunset,
    avatar: ImageBitmap? = null,
): ImageBitmap {
    val strings = LocalAppStrings.current.viewing
    val direction = LocalLayoutDirection.current
    val textMeasurer = rememberTextMeasurer(cacheSize = 0)
    val logoPainter = painterResource(Res.drawable.logo_txt)
    val fontFamily = PlusJakartaSansFamily()
    return remember(data, profileName, theme, avatar, textMeasurer, logoPainter, strings, fontFamily, direction) {
        drawRecapCardBitmap(textMeasurer, data, profileName, logoPainter, strings, fontFamily, direction, theme = theme, avatar = avatar)
    }
}

/** Explicit assets/resolver allow desktop tests to exercise exactly the production renderer. */
internal fun drawRecapCardBitmap(
    textMeasurer: TextMeasurer,
    data: ViewingInsights,
    profileName: String,
    logoPainter: Painter,
    strings: ViewingStrings,
    fontFamily: FontFamily,
    layoutDirection: LayoutDirection = LayoutDirection.Ltr,
    theme: RecapCardTheme = RecapCardTheme.Sunset,
    avatar: ImageBitmap? = null,
    onLayout: ((RecapCardLayout) -> Unit)? = null,
): ImageBitmap {
    val layout = measureRecapCardLayout(textMeasurer, data, profileName, logoPainter, strings, fontFamily, layoutDirection, theme)
    onLayout?.invoke(layout)
    val bitmap = ImageBitmap(RecapCardWidth, RecapCardHeight)
    CanvasDrawScope().draw(
        CardDensity, layoutDirection, Canvas(bitmap),
        Size(RecapCardWidth.toFloat(), RecapCardHeight.toFloat()),
    ) {
        drawRecapBackground(theme, drawOrbit = avatar == null)
        avatar?.let { drawRecapAvatar(it) }
        drawRecapPanels(layout, theme)
        translate(layout.logoBounds.left, layout.logoBounds.top) {
            // Keep the bundled wordmark's original colors and aspect ratio. Never replace it with text.
            with(logoPainter) { draw(layout.logoBounds.size) }
        }
        layout.texts.forEach { drawText(it.layout, topLeft = it.bounds.topLeft) }
    }
    return bitmap
}

/** Layout measurement allocates no bitmaps and does not depend on the host screen's dimensions. */
internal fun measureRecapCardLayout(
    textMeasurer: TextMeasurer,
    data: ViewingInsights,
    profileName: String,
    logoPainter: Painter,
    strings: ViewingStrings,
    fontFamily: FontFamily,
    layoutDirection: LayoutDirection = LayoutDirection.Ltr,
    theme: RecapCardTheme = RecapCardTheme.Sunset,
): RecapCardLayout {
    val text = RecapTextLayout(textMeasurer, fontFamily, layoutDirection, theme.ink)
    val logoSlot = Rect(64f, 56f, 294f, 120f)
    val intrinsic = logoPainter.intrinsicSize
    require(intrinsic.width.isFinite() && intrinsic.height.isFinite() && intrinsic.width > 0f && intrinsic.height > 0f) {
        "The recap requires a loaded logo_txt painter with a finite intrinsic size."
    }
    val logoScale = min(logoSlot.width / intrinsic.width, logoSlot.height / intrinsic.height)
    val logoSize = Size(intrinsic.width * logoScale, intrinsic.height * logoScale)
    val logoBounds = Rect(Offset(logoSlot.left, logoSlot.center.y - logoSize.height / 2f), logoSize)

    text.add("wrapped", strings.wrappedLabel, Rect(508f, 61f, 1016f, 121f), 44f,
        weight = FontWeight.ExtraBold, align = TextAlign.Right, minSize = 24f, color = theme.ink)
    text.add("year", data.year.toString(), Rect(64f, 133f, 752f, 315f), 168f,
        weight = FontWeight.ExtraBold, minSize = 72f, numeric = true, tracking = -6f, color = theme.ink)
    text.add("profile", profileName.ifBlank { strings.wrappedRecordedViewing }, Rect(64f, 325f, 1016f, 374f), 31f,
        weight = FontWeight.Medium, minSize = 29f, color = theme.ink)

    text.add("time-label", strings.watchedTime, Rect(80f, 416f, 1000f, 452f), 25f,
        weight = FontWeight.Bold, color = theme.muted, minSize = 18f)
    text.add("time", recapCardDuration(data.watchSeconds), Rect(76f, 452f, 1000f, 578f), 108f,
        weight = FontWeight.ExtraBold, color = theme.ink, minSize = 36f, numeric = true, tracking = -2f)

    val stats = listOf(
        Triple("completed", data.completedSeries, strings.completedSeries),
        Triple("episodes", data.episodes, strings.episodesWatched),
        Triple("anime", data.anime, strings.animeWatched),
    )
    val columnWidth = (CardContent.width - 48f) / 3f
    stats.forEachIndexed { index, (id, count, label) ->
        val left = CardContent.left + index * (columnWidth + 24f)
        text.add("$id-count", if (count >= 0) count.toString() else "—", Rect(left, 614f, left + columnWidth, 683f), 54f,
            weight = FontWeight.ExtraBold, minSize = 30f, numeric = true, color = theme.ink)
        text.add("$id-label", label, Rect(left, 686f, left + columnWidth, 741f), 23f,
            color = theme.muted, maxLines = 2, minSize = 18f)
    }

    val reportedMonths = data.months.filter { it.month in 1..12 }.associate { it.month to it.watchSeconds }
    val monthSeconds = (1..12).map { reportedMonths[it]?.takeIf { seconds -> seconds.isFinite() && seconds > 0.0 } ?: 0.0 }
    val peak = monthSeconds.maxOrNull() ?: 0.0
    text.add("months-heading", strings.monthlyViewing, Rect(64f, 770f, 690f, 814f), 28f,
        weight = FontWeight.ExtraBold, minSize = 20f, color = theme.ink)
    text.add("months-scale", "${recapCardDuration(peak)} ${strings.wrappedTimeUnit}", Rect(708f, 776f, 1016f, 811f), 21f,
        color = theme.muted, align = TextAlign.Right, minSize = 14f, numeric = true)
    val slotWidth = MonthPlot.width / 12f
    val months = monthSeconds.mapIndexed { index, seconds ->
        val left = MonthPlot.left + index * slotWidth
        val barHeight = if (seconds > 0.0 && peak > 0.0) (seconds / peak * MonthPlot.height).toFloat() else 0f
        text.add("month-${index + 1}", strings.monthlyViewingLabel(index + 1), Rect(left, 985f, left + slotWidth, 1020f), 20f,
            color = theme.muted, align = TextAlign.Center, minSize = 14f)
        RecapCardMonth(index + 1, seconds,
            Rect(left + 12f, MonthPlot.bottom - barHeight, left + slotWidth - 12f, MonthPlot.bottom),
            isPeak = seconds > 0.0 && seconds == peak)
    }
    if (data.watchSeconds == 0.0 && peak == 0.0) {
        text.add("empty", strings.noViewingInsights, Rect(96f, 876f, 984f, 934f), 25f,
            color = theme.muted, align = TextAlign.Center, maxLines = 2, minSize = 20f)
    }

    val topAnime = data.topAnime
        .filter { it.watchSeconds.isFinite() && it.watchSeconds > 0.0 && it.title.isNotBlank() }
        .sortedByDescending { it.watchSeconds }.take(3)
    val animeRows = mutableListOf<Rect>()
    if (topAnime.isNotEmpty()) {
        text.add("anime-heading", strings.topAnime, Rect(64f, 1051f, 858f, 1094f), 28f,
            weight = FontWeight.ExtraBold, minSize = 20f, color = theme.ink)
        text.add("anime-unit", strings.wrappedTimeUnit, Rect(880f, 1058f, 1016f, 1094f), 20f,
            color = theme.muted, align = TextAlign.Right, minSize = 16f)
        // Reserve the same measured time column for every row, BEFORE laying out any title.
        val timeWidth = topAnime.maxOf { text.width(recapCardDuration(it.watchSeconds), 26f) }.coerceIn(120f, 344f)
        topAnime.forEachIndexed { index, anime ->
            val top = 1108f + index * 70f
            animeRows += Rect(64f, top, 1016f, top + 64f)
            text.add("rank-$index", (index + 1).toString().padStart(2, '0'), Rect(80f, top + 9f, 134f, top + 55f), 29f,
                weight = FontWeight.ExtraBold, color = theme.ink, numeric = true)
            text.add("anime-$index-title", anime.title, Rect(154f, top + 1f, 976f - timeWidth, top + 63f), 26f,
                weight = FontWeight.SemiBold, maxLines = 2, color = theme.ink)
            text.add("anime-$index-time", recapCardDuration(anime.watchSeconds), Rect(1000f - timeWidth, top + 12f, 1000f, top + 52f), 26f,
                weight = FontWeight.Medium, align = TextAlign.Right, minSize = 20f, numeric = true, color = theme.ink)
        }
    }

    val genres = data.genres.filter { it.watchSeconds.isFinite() && it.watchSeconds > 0.0 && it.name.isNotBlank() }
        .sortedByDescending { it.watchSeconds }.take(3)
    val genreCards = mutableListOf<Rect>()
    if (genres.isNotEmpty()) {
        text.add("genres-heading", strings.favoriteGenres, Rect(64f, 1338f, 552f, 1374f), 25f,
            weight = FontWeight.ExtraBold, minSize = 18f, color = theme.ink)
        text.add("genres-overlap", strings.wrappedGenreOverlap, Rect(576f, 1341f, 1016f, 1374f), 18f,
            color = theme.muted, align = TextAlign.Right, minSize = 14f)
        val width = (CardContent.width - 24f) / 3f
        genres.forEachIndexed { index, genre ->
            val left = 64f + index * (width + 12f)
            genreCards += Rect(left, 1384f, left + width, 1472f)
            text.add("genre-$index-name", genre.name, Rect(left + 14f, 1391f, left + width - 14f, 1431f), 21f,
                weight = FontWeight.SemiBold, maxLines = 1, color = theme.ink)
            text.add("genre-$index-time", "${recapCardDuration(genre.watchSeconds)} ${strings.wrappedTimeUnit}",
                Rect(left + 14f, 1435f, left + width - 14f, 1465f), 20f,
                color = theme.muted, minSize = 12f, numeric = true)
        }
    }

    // A coverage timestamp is not evidence that an entire year was recorded. Never make that claim.
    val coverage = recapCoverageDate(data.coverageStartedAt)?.let(strings.coverageSince) ?: strings.wrappedCoverageUnknown
    text.add("coverage", "${strings.wrappedMeasured} · $coverage", Rect(64f, 1504f, 1016f, 1537f), 19f,
        color = theme.muted, minSize = 14f)
    text.add("utc", strings.utcReporting, Rect(64f, 1542f, 1016f, 1589f), 19f,
        color = theme.muted, maxLines = 2, minSize = 16f)
    return RecapCardLayout(text.items.toList(), months, logoBounds, animeRows, genreCards)
}

/** No rounding up, hours/minutes confusion, Int overflow, or invented zero for an invalid total. */
internal fun recapCardDuration(seconds: Double): String {
    val minutes = seconds / 60.0
    if (!seconds.isFinite() || seconds < 0.0 || minutes >= Long.MAX_VALUE.toDouble()) return "—"
    val totalMinutes = minutes.toLong()
    return "${totalMinutes / 60}:${(totalMinutes % 60).toString().padStart(2, '0')}"
}

private fun recapCoverageDate(value: String?): String? {
    if (value.isNullOrBlank()) return null
    return runCatching { Instant.parse(value).toLocalDateTime(TimeZone.UTC).date.toString() }.getOrNull()
        ?: runCatching { LocalDate.parse(value).toString() }.getOrNull()
}

private class RecapTextLayout(
    private val measurer: TextMeasurer,
    private val fontFamily: FontFamily,
    private val direction: LayoutDirection,
    private val ink: Color,
) {
    val items = mutableListOf<RecapCardText>()

    fun width(value: String, size: Float): Float = measurer.measure(
        value, style(size, FontWeight.Medium, ink, TextAlign.Left, true, 0f),
        maxLines = 1, constraints = Constraints(maxWidth = RecapCardWidth), density = CardDensity,
        layoutDirection = LayoutDirection.Ltr,
    ).size.width.toFloat()

    fun add(
        id: String,
        value: String,
        region: Rect,
        size: Float,
        weight: FontWeight = FontWeight.Normal,
        color: Color = ink,
        align: TextAlign = TextAlign.Left,
        maxLines: Int = 1,
        minSize: Float = size,
        numeric: Boolean = false,
        tracking: Float = 0f,
    ) {
        // Metadata can contain newlines/tabs. Treat it as a title, not as layout instructions.
        val content = value.replace(Regex("\\s+"), " ").trim()
        var fontSize = size
        fun measure() = measurer.measure(
            content, style(fontSize, weight, color, align, numeric, tracking),
            overflow = TextOverflow.Ellipsis, softWrap = maxLines > 1, maxLines = maxLines,
            constraints = Constraints(maxWidth = region.width.toInt(), maxHeight = region.height.toInt()),
            density = CardDensity, layoutDirection = if (numeric) LayoutDirection.Ltr else direction,
        )
        var result = measure()
        while (fontSize > minSize && (result.hasVisualOverflow || (0 until result.lineCount).any { result.isLineEllipsized(it) })) {
            fontSize = (fontSize - 2f).coerceAtLeast(minSize)
            result = measure()
        }
        val x = when (align) {
            TextAlign.Right, TextAlign.End -> region.right - result.size.width
            TextAlign.Center -> region.center.x - result.size.width / 2f
            else -> region.left
        }
        val y = region.center.y - result.size.height / 2f
        items += RecapCardText(id, result, Rect(Offset(x, y), Size(result.size.width.toFloat(), result.size.height.toFloat())), region)
    }

    private fun style(size: Float, weight: FontWeight, color: Color, align: TextAlign, numeric: Boolean, tracking: Float) = TextStyle(
        fontFamily = fontFamily, fontSize = size.sp, lineHeight = (size * 1.15f).sp,
        fontWeight = weight, color = color, textAlign = align, letterSpacing = tracking.sp,
        textDirection = if (numeric) TextDirection.Ltr else TextDirection.Content,
        fontFeatureSettings = if (numeric) "tnum" else null,
    )
}

private fun DrawScope.drawRecapAvatar(avatar: ImageBitmap) {
    val radius = 92f
    val center = Offset(900f, 292f)
    val side = min(avatar.width, avatar.height)
    val src = IntOffset((avatar.width - side) / 2, (avatar.height - side) / 2)
    val dst = IntOffset((center.x - radius).toInt(), (center.y - radius).toInt())
    val oval = Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius)
    clipPath(Path().apply { addOval(oval) }) {
        drawImage(avatar, src, IntSize(side, side), dst, IntSize((radius * 2).toInt(), (radius * 2).toInt()))
    }
    drawCircle(Color.White.copy(alpha = 0.92f), radius, center, style = Stroke(5f))
}

private fun DrawScope.drawRecapBackground(theme: RecapCardTheme = RecapCardTheme.Sunset, drawOrbit: Boolean = true) {
    drawRect(theme.cardBackground)
    drawRect(Brush.radialGradient(listOf(theme.secondaryAura.copy(alpha = 0.38f), Color.Transparent), Offset(980f, 130f), 760f))
    drawRect(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Transparent), Offset(120f, 1280f), 720f))

    if (drawOrbit) {
        drawCircle(theme.ink.copy(alpha = 0.12f), 118f, Offset(900f, 292f))
        drawCircle(theme.ink.copy(alpha = 0.88f), 96f, Offset(900f, 292f), style = Stroke(5f))
    }
}

private fun DrawScope.drawRecapPanels(layout: RecapCardLayout, theme: RecapCardTheme = RecapCardTheme.Sunset) {
    drawRoundRect(
        Brush.linearGradient(theme.panelGradient, TimePanel.topLeft, TimePanel.bottomRight),
        TimePanel.topLeft, TimePanel.size, CornerRadius(36f),
    )
    drawRoundRect(
        theme.accentBorder,
        TimePanel.topLeft, TimePanel.size, CornerRadius(36f),
        style = Stroke(1.5f),
    )

    val statsTop = 598f
    val statsBottom = 752f
    val columnWidth = (CardContent.width - 48f) / 3f
    repeat(3) { index ->
        val left = CardContent.left + index * (columnWidth + 24f)
        drawRoundRect(
            theme.ink.copy(alpha = 0.10f),
            Offset(left, statsTop),
            Size(columnWidth, statsBottom - statsTop),
            CornerRadius(28f),
        )
    }

    drawRoundRect(
        theme.ink.copy(alpha = 0.08f),
        Offset(48f, 758f),
        Size(984f, 274f),
        CornerRadius(32f),
    )
    layout.months.forEach { month ->
        val track = Rect(month.bounds.left, MonthPlot.top, month.bounds.right, MonthPlot.bottom)
        drawRoundRect(theme.ink.copy(alpha = 0.12f), track.topLeft, track.size, CornerRadius(10f))
        // Zero months keep a track, but the measured bar height stays exactly zero.
        if (month.watchSeconds > 0.0 && month.bounds.height > 0f) {
            val barBrush = if (month.isPeak) {
                Brush.verticalGradient(theme.barPeakGradient)
            } else {
                Brush.verticalGradient(theme.barNormalGradient)
            }
            drawRoundRect(
                barBrush,
                month.bounds.topLeft, month.bounds.size,
                CornerRadius(min(10f, month.bounds.height / 2f)),
            )
        }
    }
    layout.animeRows.forEachIndexed { index, row ->
        drawRoundRect(
            if (index == 0) theme.ink.copy(alpha = 0.16f) else theme.ink.copy(alpha = 0.10f),
            row.topLeft, row.size, CornerRadius(22f),
        )
    }
    layout.genreCards.forEach { card ->
        drawRoundRect(theme.ink.copy(alpha = 0.10f), card.topLeft, card.size, CornerRadius(22f))
    }
}
