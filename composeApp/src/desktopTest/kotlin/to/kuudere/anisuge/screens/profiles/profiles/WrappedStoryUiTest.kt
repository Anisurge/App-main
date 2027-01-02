package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.*
import com.r3ap3redit.anisurgex.data.models.ViewingInsightAnime
import com.r3ap3redit.anisurgex.data.models.ViewingInsightGenre
import com.r3ap3redit.anisurgex.data.models.ViewingInsightMonth
import com.r3ap3redit.anisurgex.data.models.ViewingInsights
import com.r3ap3redit.anisurgex.i18n.AppLocale
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.i18n.appStringsFor
import com.r3ap3redit.anisurgex.platform.RecapCardExportResult
import com.r3ap3redit.anisurgex.theme.AnisugTheme
import com.r3ap3redit.anisurgex.theme.AppThemeId
import java.io.File
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, InternalTestApi::class)
class WrappedStoryUiTest {
    private val data = ViewingInsights(
        year = 2026, watchSeconds = 48600.0, episodes = 28, anime = 5,
        coverageStartedAt = "2026-01-01T00:00:00Z",
        months = listOf(ViewingInsightMonth(1, 10800.0), ViewingInsightMonth(4, 7200.0), ViewingInsightMonth(7, 9000.0), ViewingInsightMonth(9, 21600.0)),
        genres = listOf(ViewingInsightGenre("Adventure", 32400.0), ViewingInsightGenre("Fantasy", 21600.0)),
        topAnime = listOf(ViewingInsightAnime("frieren", "Frieren: Beyond Journey's End", 21600.0), ViewingInsightAnime("apothecary", "The Apothecary Diaries", 16200.0)),
        completedSeries = 2,
    )

    @Test
    fun pointerAndKeyboardNavigateToPreviewWithoutWritingFiles() = runDesktopComposeUiTest(width = 390, height = 844) {
        mainClock.autoAdvance = false
        var closed = false
        var exports = 0
        var card: ImageBitmap? = null
        showStory(onDismiss = { closed = true }, onSave = { card = it; exports++; RecapCardExportResult.Saved })
        mainClock.advanceTimeBy(800)
        onNodeWithTag("story-slide-Intro").assertExists()
        onNodeWithTag("story-tap").performTouchInput { click(percentOffset(0.9f, 0.55f)) }
        mainClock.advanceTimeBy(800)
        onNodeWithTag("story-slide-Time").assertExists()
        onNodeWithTag("wrapped-story").performKeyInput { pressKey(Key.DirectionRight) }
        mainClock.advanceTimeBy(800)
        onNodeWithTag("story-slide-Completed").assertExists()
        for (slide in wrappedSlides(data).drop(3)) {
            onNodeWithTag("story-next").performClick()
            mainClock.advanceTimeBy(800)
            onNodeWithTag("story-slide-${slide.name}").assertExists()
        }
        assertEquals(0, exports)
        scrollToAction("story-save")
        onNodeWithTag("story-save").assertIsDisplayed().performClick()
        mainClock.advanceTimeBy(100)
        runOnIdle {
            assertEquals(1, exports)
            assertEquals(1080, card?.width)
            assertEquals(1620, card?.height)
        }
        onNodeWithText("Recap card saved").assertExists()
        onNodeWithTag("story-close").performClick()
        runOnIdle { assertTrue(closed) }
    }

    @Test
    fun pauseHoldAndResumeKeepTheCurrentStory() = runDesktopComposeUiTest(width = 390, height = 844) {
        mainClock.autoAdvance = false
        showStory(duration = 1500)
        mainClock.advanceTimeBy(300)
        onNodeWithTag("story-pause").performClick()
        mainClock.advanceTimeBy(2500)
        onNodeWithTag("story-slide-Intro").assertExists()
        onNodeWithContentDescription("Resume story").assertExists()
        onNodeWithTag("story-pause").performClick()
        mainClock.advanceTimeBy(800)
        onNodeWithTag("story-tap").performTouchInput { down(percentOffset(0.9f, 0.55f)) }
        mainClock.advanceTimeBy(2500)
        onNodeWithTag("story-slide-Intro").assertExists()
        onNodeWithTag("story-tap").performTouchInput { advanceEventTime(2500); up() }
        waitUntil(timeoutMillis = 5_000) {
            mainClock.advanceTimeBy(100)
            onAllNodes(hasTestTag("story-slide-Time")).fetchSemanticsNodes().isNotEmpty()
        }
        onNodeWithTag("story-slide-Time").assertExists()
    }

    @Test
    fun reducedMotionDoesNotAutoAdvanceAndRemainsNavigable() = runDesktopComposeUiTest(width = 360, height = 740) {
        mainClock.autoAdvance = false
        showStory(reduceMotion = true, duration = 300)
        mainClock.advanceTimeBy(5000)
        onNodeWithTag("story-slide-Intro").assertExists()
        onNodeWithTag("story-pause").assertDoesNotExist()
        onNodeWithTag("story-next").performClick()
        mainClock.advanceTimeBy(20)
        onNodeWithTag("story-slide-Time").assertExists()
        onNodeWithText("13:30").assertIsDisplayed()
    }

    @Test
    fun backgroundPlaybackDoesNotAdvanceTheStory() = runDesktopComposeUiTest(width = 390, height = 844) {
        mainClock.autoAdvance = false
        showStory(playbackActive = false, duration = 300)
        mainClock.advanceTimeBy(5000)
        onNodeWithTag("story-slide-Intro").assertExists()
    }

    @Test
    fun cancelledAndUnauthorizedExportsCannotReportSuccess() = runDesktopComposeUiTest(width = 390, height = 844) {
        mainClock.autoAdvance = false
        var authorized = true
        var saves = 0
        var closed = false
        showStory(initialSlide = wrappedSlides(data).lastIndex, guard = { authorized }, onDismiss = { closed = true }, onSave = { saves++; RecapCardExportResult.Cancelled })
        mainClock.advanceTimeBy(800)
        scrollToAction("story-save")
        onNodeWithTag("story-save").performClick()
        mainClock.advanceTimeBy(80)
        assertEquals(1, saves)
        onNodeWithText("Recap card saved").assertDoesNotExist()
        onNodeWithText("Could not save the recap card.").assertDoesNotExist()
        runOnIdle { authorized = false }
        onNodeWithTag("story-save").performClick()
        mainClock.advanceTimeBy(80)
        runOnIdle { assertEquals(1, saves); assertTrue(closed) }
    }

    @Test
    fun replayRestartsAtTheIntro() = runDesktopComposeUiTest(width = 390, height = 844) {
        mainClock.autoAdvance = false
        showStory(initialSlide = wrappedSlides(data).lastIndex)
        mainClock.advanceTimeBy(800)
        repeat(3) {
            onNodeWithTag("story-slide-Outro").performTouchInput { swipeUp() }
            mainClock.advanceTimeBy(200)
        }
        onNodeWithText("Replay Wrapped").performClick()
        mainClock.advanceTimeBy(800)
        onNodeWithTag("story-slide-Intro").assertExists()
    }

    @Test
    fun emptyMeasuredDataCannotRenderANonzeroStoryOrExport() = runDesktopComposeUiTest(width = 390, height = 844) {
        mainClock.autoAdvance = false
        showStory(value = data.copy(watchSeconds = 0.0))
        mainClock.advanceTimeBy(6000)
        onNodeWithText("No recorded viewing in this year yet.").assertExists()
        onNodeWithTag("story-save").assertDoesNotExist()
        onNodeWithTag("story-next").assertIsNotEnabled()
    }

    @Test
    fun phoneStoryCapturesEveryMeasuredSlide() = runDesktopComposeUiTest(width = 390, height = 844) {
        mainClock.autoAdvance = false
        showStory()
        wrappedSlides(data).forEachIndexed { index, slide ->
            mainClock.advanceTimeBy(1250)
            onNodeWithTag("story-slide-${slide.name}").assertExists()
            capture("story-phone-${index + 1}-${slide.name.lowercase()}")
            if (index < wrappedSlides(data).lastIndex) onNodeWithTag("story-next").performClick()
        }
    }

    @Test
    fun desktopAndLightThemeStoryRetainContrastAndBrand() = runDesktopComposeUiTest(width = 1280, height = 800) {
        mainClock.autoAdvance = false
        showStory(theme = AppThemeId.Light)
        mainClock.advanceTimeBy(1000)
        onNodeWithContentDescription("Mizuki").assertIsDisplayed()
        capture("story-desktop-light-intro")
        onNodeWithTag("story-next").performClick()
        mainClock.advanceTimeBy(1000)
        onNodeWithText("13:30").assertIsDisplayed()
        capture("story-desktop-light-time")
    }

    @Test
    fun emptyAndLoadingStatesUseTheSameStoryShellWithoutInventingStats() = runDesktopComposeUiTest(width = 390, height = 844) {
        mainClock.autoAdvance = false
        setContent {
            CompositionLocalProvider(LocalAppStrings provides appStringsFor(AppLocale.default)) {
                AnisugTheme {
                    WrappedAvailabilityDialog(false, null, null, {}, {})
                }
            }
        }
        mainClock.advanceTimeBy(800)
        onNodeWithText("Your story is still beginning.").assertIsDisplayed()
        onNodeWithText("0:00").assertDoesNotExist()
        onNodeWithTag("wrapped-retry").assertIsDisplayed()
        val directory = File("/tmp/mizuki-wrapped-checks").apply { mkdirs() }
        ImageIO.write(onNodeWithTag("wrapped-availability").captureToImage().toAwtImage(), "png", File(directory, "story-empty-phone.png"))
    }

    @Test
    fun narrowLandscapeCanScrollLongTitlesAndReachActions() = runDesktopComposeUiTest(width = 640, height = 360) {
        mainClock.autoAdvance = false
        showStory(value = data.copy(topAnime = listOf(ViewingInsightAnime("long", "A Very Long Anime Title: A Beautiful Journey Through an Unfamiliar World", 21600.0))), initialSlide = wrappedSlides(data).indexOf(WrappedSlide.Top))
        mainClock.advanceTimeBy(1000)
        onNodeWithTag("story-next").assertIsDisplayed().performClick()
        mainClock.advanceTimeBy(1000)
        scrollToAction("story-save")
        onNodeWithTag("story-save").assertIsDisplayed()
        capture("story-landscape-outro")
    }

    private fun DesktopComposeUiTest.showStory(
        value: ViewingInsights = data,
        initialSlide: Int = 0,
        duration: Int = 60_000,
        reduceMotion: Boolean = false,
        playbackActive: Boolean = true,
        theme: AppThemeId = AppThemeId.Default,
        guard: () -> Boolean = { true },
        onDismiss: () -> Unit = {},
        onSave: suspend (ImageBitmap) -> RecapCardExportResult = { RecapCardExportResult.Cancelled },
    ) {
        setContent {
            CompositionLocalProvider(LocalAppStrings provides appStringsFor(AppLocale.default)) {
                AnisugTheme(theme) {
                    WrappedStoryContent(
                        data = value,
                        profileName = "arz",
                        onDismiss = onDismiss,
                        onSaveCard = onSave,
                        isAuthorized = guard,
                        playbackActive = playbackActive,
                        reduceMotion = reduceMotion,
                        initialSlide = initialSlide,
                        slideDurationMs = duration,
                    )
                }
            }
        }
    }

    private fun DesktopComposeUiTest.scrollToAction(tag: String) {
        repeat(6) {
            if (onNodeWithTag(tag).isDisplayed()) return
            onNodeWithTag("story-slide-Outro").performTouchInput { swipeUp() }
            mainClock.advanceTimeBy(200)
        }
        onNodeWithTag(tag).assertIsDisplayed()
    }

    private fun DesktopComposeUiTest.capture(name: String) {
        val directory = File("/tmp/mizuki-wrapped-checks").apply { mkdirs() }
        ImageIO.write(onNodeWithTag("wrapped-story").captureToImage().toAwtImage(), "png", File(directory, "$name.png"))
    }
}
