package com.r3ap3redit.anisurgex.screens.profiles

import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.logo_txt
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.InternalTestApi
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.r3ap3redit.anisurgex.data.models.ViewingInsightAnime
import com.r3ap3redit.anisurgex.data.models.ViewingInsightGenre
import com.r3ap3redit.anisurgex.data.models.ViewingInsightMonth
import com.r3ap3redit.anisurgex.data.models.ViewingInsights
import com.r3ap3redit.anisurgex.i18n.AppLocale
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.i18n.ViewingStrings
import com.r3ap3redit.anisurgex.i18n.appStringsFor
import com.r3ap3redit.anisurgex.theme.PlusJakartaSansFamily
import org.jetbrains.compose.resources.painterResource
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Deliberately separate from story interaction tests. PNGs are artifacts, never the assertions. */
@OptIn(ExperimentalTestApi::class, InternalTestApi::class)
class WrappedRecapCardTest {
    private val strings = ViewingStrings()
    private val measured = ViewingInsights(
        year = 2026,
        watchSeconds = 456443.0,
        episodes = 326,
        anime = 21,
        completedSeries = 7,
        coverageStartedAt = "2026-07-17T18:35:00Z",
        months = listOf(
            ViewingInsightMonth(7, 84240.0),
            ViewingInsightMonth(8, 170603.0),
            ViewingInsightMonth(9, 201600.0),
        ),
        topAnime = listOf(
            ViewingInsightAnime("frieren", "Frieren: Beyond Journey's End", 167400.0),
            ViewingInsightAnime("apothecary", "The Apothecary Diaries", 108000.0),
            ViewingInsightAnime("vinland", "Vinland Saga", 84600.0),
        ),
        // Genres overlap intentionally: these must remain durations, not shares of a pie.
        genres = listOf(
            ViewingInsightGenre("Fantasy", 284400.0),
            ViewingInsightGenre("Drama", 212400.0),
            ViewingInsightGenre("Adventure", 187200.0),
        ),
    )

    @Test
    fun measuredRecapKeepsAllSectionsInsideTheFinalBitmap() = withRenderer { assets ->
        val layout = render(assets, measured, "Ari", "wrapped-card-measured")
        assertEquals("126:47", layout.content("time"))
        assertEquals(strings.watchedTime, layout.content("time-label"))
        assertEquals("7", layout.content("completed-count"))
        assertEquals("326", layout.content("episodes-count"))
        assertEquals("21", layout.content("anime-count"))
        assertEquals(3, layout.animeRows.size)
        assertEquals(3, layout.genreCards.size)
        assertEquals("46:30", layout.content("anime-0-time"))
        assertEquals("30:00", layout.content("anime-1-time"))
        assertEquals("23:30", layout.content("anime-2-time"))
        assertEquals("79:00 ${strings.wrappedTimeUnit}", layout.content("genre-0-time"))
        assertEquals("59:00 ${strings.wrappedTimeUnit}", layout.content("genre-1-time"))
        assertTrue(layout.content("coverage").contains("2026-07-17"))
        assertEquals(strings.utcReporting, layout.content("utc"))
        assertEquals(strings.wrappedGenreOverlap, layout.content("genres-overlap"))
        assertFalse(layout.texts.any { it.layout.layoutInput.text.text.contains('%') })
        assertFalse(layout.texts.any { it.layout.layoutInput.text.text.contains("year in anime") })
        assertTrue(abs(layout.logoBounds.width / layout.logoBounds.height - 922f / 248f) < 0.001f)
        val peak = layout.months.single { it.isPeak }
        assertEquals(9, peak.month)
        assertTrue(peak.bounds.height > 0f)
        assertTrue(abs(layout.months[6].bounds.height / peak.bounds.height - 84240f / 201600f) < 0.001f)
    }

    @Test
    fun zeroAndMissingMonthsHaveExactlyZeroHeightWithoutOmittingTheCalendar() = withRenderer { assets ->
        val empty = measured.copy(
            watchSeconds = 0.0, episodes = 0, anime = 0, completedSeries = 0,
            coverageStartedAt = null, months = emptyList(), genres = emptyList(), topAnime = emptyList(),
        )
        val layout = render(assets, empty, "", "wrapped-card-zero")
        assertEquals("0:00", layout.content("time"))
        assertEquals(strings.wrappedRecordedViewing, layout.content("profile"))
        assertEquals(strings.noViewingInsights, layout.content("empty"))
        assertEquals((1..12).toList(), layout.months.map { it.month })
        layout.months.forEach {
            assertEquals(0.0, it.watchSeconds)
            assertEquals(0f, it.bounds.height)
            assertFalse(it.isPeak)
        }
        (1..12).forEach { assertEquals(strings.monthlyViewingLabel(it), layout.content("month-$it")) }
        assertEquals(0, layout.animeRows.size)
        assertEquals(0, layout.genreCards.size)
        assertTrue(layout.content("coverage").contains(strings.wrappedCoverageUnknown))

        val sparse = render(assets, measured.copy(genres = emptyList(), topAnime = measured.topAnime.take(1)),
            "Ari", "wrapped-card-partial")
        assertEquals(12, sparse.months.size)
        assertEquals(9, sparse.months.count { it.bounds.height == 0f })
        assertEquals(1, sparse.animeRows.size)
        assertEquals(0, sparse.genreCards.size)
    }

    @Test
    fun longMetadataUsesMeasuredEllipsisWithoutCollidingWithTimesOrFooter() = withRenderer { assets ->
        val long = measured.copy(
            topAnime = measured.topAnime.mapIndexed { index, anime ->
                anime.copy(title = when (index) {
                    0 -> "The remarkably long chronicle of an adventurer who kept finding another season: ".repeat(8)
                    1 -> "葬送のフリーレン とても長い作品のタイトル ".repeat(12)
                    else -> "UnbrokenAnimeTitle".repeat(24)
                })
            },
            genres = measured.genres.map { it.copy(name = "${it.name} / Speculative historical fantasy and adventure ".repeat(7)) },
        )
        val layout = render(assets, long, "A very long profile name\nwith several words ".repeat(12), "wrapped-card-long-text")
        assertTrue(layout.text("profile").isEllipsized())
        assertFalse(layout.content("profile").contains('\n'))
        repeat(3) { index ->
            val title = layout.text("anime-$index-title")
            val time = layout.text("anime-$index-time")
            assertTrue(title.isEllipsized())
            assertTrue(title.layout.lineCount <= 2)
            assertTrue(title.bounds.right + 20f <= time.region.left)
            assertFalse(time.isEllipsized())
            assertTrue(layout.text("genre-$index-name").isEllipsized())
        }
    }

    @Test
    fun largeFiniteTotalsRemainExactAndUseTheSameBoundedLayout() = withRenderer { assets ->
        val large = measured.copy(
            watchSeconds = 10_000_000_000_000_000.0,
            episodes = Int.MAX_VALUE, anime = Int.MAX_VALUE, completedSeries = Int.MAX_VALUE,
            months = listOf(ViewingInsightMonth(1, 8.0e15), ViewingInsightMonth(12, 2.0e15)),
            topAnime = measured.topAnime.mapIndexed { index, anime -> anime.copy(watchSeconds = 8.0e15 / (index + 1)) },
            genres = measured.genres.map { it.copy(watchSeconds = 9.0e15) },
        )
        val layout = render(assets, large, "Large finite values", "wrapped-card-large-values")
        assertEquals(recapCardDuration(large.watchSeconds), layout.content("time"))
        assertEquals(Int.MAX_VALUE.toString(), layout.content("episodes-count"))
        listOf("time", "completed-count", "episodes-count", "anime-count", "anime-0-time", "genre-0-time").forEach { id ->
            assertFalse(layout.text(id).isEllipsized(), "$id lost significant digits")
            assertFalse(layout.text(id).layout.hasVisualOverflow, "$id overflowed")
        }
        assertEquals(142f, layout.months.first().bounds.height)
        assertEquals(35.5f, layout.months.last().bounds.height)
    }

    @Test
    fun localizedCopyAndUtcCoverageDoNotTurnPartialDataIntoAFullYearClaim() = withRenderer { assets ->
        val localized = strings.copy(
            wrappedLabel = "Rückblick",
            wrappedRecordedViewing = "Deine aufgezeichnete Wiedergabe",
            watchedTime = "Wiedergabezeit (h:mm)",
            completedSeries = "Abgeschlossene Serien",
            episodesWatched = "Angesehene Episoden",
            animeWatched = "Angesehene Anime",
            monthlyViewing = "Wiedergabe nach Monat",
            topAnime = "Deine meistgesehenen Anime",
            favoriteGenres = "Meistgesehene Genres",
            wrappedGenreOverlap = "Genrezeiten können sich überschneiden.",
            wrappedMeasured = "Gemessene Wiedergabe, keine Schätzung.",
            coverageSince = { "Aufzeichnung seit $it" },
            utcReporting = "Alle Monatswerte und Daten verwenden UTC. Frühere Wiedergabe wird nicht geschätzt.",
            monthlyViewingLabel = { listOf("Jan", "Feb", "Mär", "Apr", "Mai", "Jun", "Jul", "Aug", "Sep", "Okt", "Nov", "Dez")[it - 1] },
        )
        val layout = render(assets, measured.copy(coverageStartedAt = "2026-07-18T00:15:00+05:30"),
            "", "wrapped-card-localized", localized)
        assertEquals(localized.wrappedLabel, layout.content("wrapped"))
        assertEquals(localized.wrappedRecordedViewing, layout.content("profile"))
        assertEquals(localized.episodesWatched, layout.content("episodes-label"))
        assertEquals("Mär", layout.content("month-3"))
        assertTrue(layout.content("coverage").contains("2026-07-17"), "Coverage must use its UTC date, not substring(0, 10).")
        assertEquals(localized.utcReporting, layout.content("utc"))
        assertFalse(layout.text("coverage").isEllipsized())
        assertFalse(layout.text("utc").isEllipsized())
    }

    @Test
    fun rendererOverridesTheTextMeasurersDeviceDensityAndFontScale() = withRenderer { assets ->
        val highDensity = TextMeasurer(assets.resolver, Density(3.5f, 2f), LayoutDirection.Ltr, cacheSize = 0)
        val normal = measureRecapCardLayout(assets.measurer, measured, "Ari", assets.logo, strings, assets.font)
        val scaled = measureRecapCardLayout(highDensity, measured, "Ari", assets.logo, strings, assets.font)
        assertEquals(normal.texts.map { it.bounds }, scaled.texts.map { it.bounds })
        assertEquals(normal.months, scaled.months)
        scaled.texts.forEach {
            assertEquals(1f, it.layout.layoutInput.density.density)
            assertEquals(1f, it.layout.layoutInput.density.fontScale)
        }
        val bitmap = drawRecapCardBitmap(highDensity, measured, "Ari", assets.logo, strings, assets.font)
        assertEquals(1080, bitmap.width)
        assertEquals(1620, bitmap.height)
        assertMeasuredBounds(scaled)
    }

    @Test
    fun rememberedBitmapSurvivesRecompositionAndRefreshesForChangedData() = runDesktopComposeUiTest(width = 320, height = 320) {
        val currentData = mutableStateOf(measured)
        val name = mutableStateOf("Ari")
        val unrelated = mutableStateOf(0)
        lateinit var bitmap: ImageBitmap
        var recompositions = 0
        setContent {
            CompositionLocalProvider(LocalAppStrings provides appStringsFor(AppLocale.default)) {
                val revision = unrelated.value
                val current = rememberRecapCardBitmap(currentData.value, name.value)
                SideEffect {
                    bitmap = current
                    recompositions = revision + 1
                }
            }
        }
        waitForIdle()
        lateinit var original: ImageBitmap
        runOnIdle {
            original = bitmap
            assertEquals(1080, bitmap.width)
            assertEquals(1620, bitmap.height)
            unrelated.value += 1
        }
        waitForIdle()
        runOnIdle {
            assertEquals(2, recompositions)
            assertTrue(original === bitmap, "An unrelated recompose should reuse the rendered card.")
            name.value = "Changed profile"
        }
        waitForIdle()
        runOnIdle {
            assertFalse(original === bitmap, "A different profile name needs a fresh card.")
            original = bitmap
            currentData.value = measured.copy(watchSeconds = 7200.0)
        }
        waitForIdle()
        runOnIdle {
            assertFalse(original === bitmap, "Fresh server totals must replace the remembered card.")
            assertEquals(1080, bitmap.width)
            assertEquals(1620, bitmap.height)
        }
    }

    @Test
    fun invalidNumbersAndDatesDoNotProduceInvalidGeometryOrFakeTotals() = withRenderer { assets ->
        val invalid = measured.copy(
            watchSeconds = Double.NaN, episodes = -1, anime = -1, completedSeries = -1,
            coverageStartedAt = "not-a-date",
            months = listOf(
                ViewingInsightMonth(1, Double.NaN), ViewingInsightMonth(2, Double.POSITIVE_INFINITY),
                ViewingInsightMonth(3, -40.0), ViewingInsightMonth(0, 100.0), ViewingInsightMonth(13, 100.0),
            ),
            topAnime = listOf(ViewingInsightAnime("bad", "Invalid time", Double.NaN)),
            genres = listOf(ViewingInsightGenre("Invalid time", Double.POSITIVE_INFINITY)),
        )
        val layout = measureRecapCardLayout(assets.measurer, invalid, "Ari", assets.logo, strings, assets.font)
        assertMeasuredBounds(layout)
        assertEquals("—", layout.content("time"))
        assertEquals("—", layout.content("completed-count"))
        assertTrue(layout.months.all { it.bounds.height == 0f })
        assertTrue(layout.content("coverage").contains(strings.wrappedCoverageUnknown))
        assertFalse(layout.texts.any { "NaN" in it.layout.layoutInput.text.text || "Infinity" in it.layout.layoutInput.text.text })
        assertTrue(layout.animeRows.isEmpty())
        assertTrue(layout.genreCards.isEmpty())
    }

    @Test
    fun durationsAreHoursAndMinutesWithoutRoundingUpOrOverflow() {
        assertEquals("0:00", recapCardDuration(0.0))
        assertEquals("0:00", recapCardDuration(59.999))
        assertEquals("0:01", recapCardDuration(60.0))
        assertEquals("1:01", recapCardDuration(3699.0))
        assertEquals("126:47", recapCardDuration(456443.0))
        assertEquals("—", recapCardDuration(-1.0))
        assertEquals("—", recapCardDuration(Double.NaN))
        assertEquals("—", recapCardDuration(Double.POSITIVE_INFINITY))
        assertEquals("—", recapCardDuration(Double.MAX_VALUE))
    }

    private data class Assets(
        val measurer: TextMeasurer,
        val logo: Painter,
        val font: FontFamily,
        val resolver: FontFamily.Resolver,
    )

    private fun withRenderer(block: (Assets) -> Unit) = runDesktopComposeUiTest(width = 320, height = 320) {
        lateinit var assets: Assets
        setContent {
            val measurer = rememberTextMeasurer(cacheSize = 0)
            val logo = painterResource(Res.drawable.logo_txt)
            val font = PlusJakartaSansFamily()
            val resolver = LocalFontFamilyResolver.current
            SideEffect { assets = Assets(measurer, logo, font, resolver) }
        }
        waitForIdle()
        runOnIdle { block(assets) }
    }

    private fun render(assets: Assets, data: ViewingInsights, name: String, file: String, labels: ViewingStrings = strings): RecapCardLayout {
        lateinit var layout: RecapCardLayout
        val bitmap = drawRecapCardBitmap(assets.measurer, data, name, assets.logo, labels, assets.font, onLayout = { layout = it })
        assertEquals(1080, bitmap.width)
        assertEquals(1620, bitmap.height)
        assertMeasuredBounds(layout)
        writePng(bitmap, file)
        return layout
    }

    private fun writePng(bitmap: ImageBitmap, name: String) {
        val directory = File("/tmp/mizuki-wrapped-checks").apply { mkdirs() }
        val destination = File(directory, "$name.png")
        assertTrue(ImageIO.write(bitmap.toAwtImage(), "png", destination))
        assertTrue(destination.length() > 0)
    }

    private fun RecapCardLayout.text(id: String): RecapCardText = texts.single { it.id == id }
    private fun RecapCardLayout.content(id: String): String = text(id).layout.layoutInput.text.text
    private fun RecapCardText.isEllipsized(): Boolean {
        assertEquals(TextOverflow.Ellipsis, layout.layoutInput.overflow)
        // Compose SkiaParagraph.isLineEllipsized is an always-false stub on desktop 1.10.1.
        // didExceedMaxLines comes from the actual Skia paragraph and includes single-line elision.
        return layout.multiParagraph.didExceedMaxLines || (0 until layout.lineCount).any { layout.isLineEllipsized(it) }
    }

    private fun assertMeasuredBounds(layout: RecapCardLayout) {
        val safe = Rect(48f, 48f, 1032f, 1592f)
        assertContains(safe, layout.logoBounds, "logo")
        assertEquals(layout.texts.size, layout.texts.map { it.id }.distinct().size)
        layout.texts.forEach { item ->
            assertContains(safe, item.region, "${item.id} region")
            assertContains(item.region, item.bounds, item.id)
            assertTrue(item.layout.multiParagraph.height <= item.bounds.height + 1f, "${item.id}: paragraph clipped vertically")
            (0 until item.layout.lineCount).forEach { line ->
                assertTrue(item.layout.getLineTop(line) >= -1f, "${item.id}: line starts outside text box")
                assertTrue(item.layout.getLineBottom(line) <= item.bounds.height + 1f, "${item.id}: line ends outside text box")
                assertTrue(item.layout.getLineLeft(line) >= -1f, "${item.id}: line extends left of text box")
                assertTrue(item.layout.getLineRight(line) <= item.bounds.width + 1f, "${item.id}: line extends right of text box")
            }
            assertFalse(item.bounds.overlaps(layout.logoBounds), "${item.id} overlaps the brand asset")
        }
        layout.texts.forEachIndexed { index, first ->
            layout.texts.drop(index + 1).forEach { second ->
                assertFalse(first.bounds.overlaps(second.bounds), "${first.id} overlaps ${second.id}")
            }
        }
        layout.months.forEach { month ->
            assertContains(safe, month.bounds, "month ${month.month}")
            assertTrue(month.bounds.height.isFinite() && month.bounds.height >= 0f)
            if (month.watchSeconds == 0.0) assertEquals(0f, month.bounds.height)
        }
        (layout.animeRows + layout.genreCards).forEach { assertContains(safe, it, "content panel") }
    }

    private fun assertContains(outer: Rect, inner: Rect, label: String) {
        assertTrue(listOf(inner.left, inner.top, inner.right, inner.bottom).all { it.isFinite() }, "$label has non-finite bounds")
        assertTrue(inner.width >= 0f && inner.height >= 0f, "$label has negative dimensions")
        assertTrue(inner.left >= outer.left - 1f && inner.top >= outer.top - 1f &&
            inner.right <= outer.right + 1f && inner.bottom <= outer.bottom + 1f,
            "$label $inner is not contained by $outer")
    }
}
