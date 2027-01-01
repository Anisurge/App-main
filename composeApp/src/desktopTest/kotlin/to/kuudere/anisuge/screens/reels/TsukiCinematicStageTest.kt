package com.r3ap3redit.anisurgex.screens.reels

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TsukiCinematicStageTest {
    @Test
    fun portraitDesktopStageFillsMostOfTheHeightWithoutStretching() {
        val stage = tsukiCinematicStage(1920f, 1080f, 9f / 16f, bottomInset = 76f)
        assertEquals(9f / 16f, stage.width / stage.height, 0.01f)
        assertTrue(stage.height in 800f..920f, "1080p portrait stage should be about 800-900px, height=${stage.height}")
    }

    @Test
    fun laptopPortraitStageUsesMostOfTheViewingArea() {
        val stage = tsukiCinematicStage(1280f, 800f, 9f / 16f, bottomInset = 76f)
        assertEquals(9f / 16f, stage.width / stage.height, 0.01f)
        assertTrue(stage.height > 560f, "laptop stage should dominate the viewport, height=${stage.height}")
    }

    @Test
    fun landscapeDesktopStageFitsWidthAndKeepsAspect() {
        val stage = tsukiCinematicStage(1280f, 800f, 16f / 9f, bottomInset = 76f)
        assertEquals(16f / 9f, stage.width / stage.height, 0.02f)
        assertTrue(stage.width <= 1280f - 28f * 2f - (TSUKI_ACTION_DOCK_WIDTH + 16f) + 0.5f)
    }

    @Test
    fun decodedFrameSizeWinsOverMissingMetadata() {
        assertEquals(9f / 16f, reelStageAspect(0, 0))
        assertEquals(1f, reelStageAspect(0, 0, decodedWidth = 720, decodedHeight = 720))
        assertEquals(16f / 9f, reelStageAspect(1080, 1920, decodedWidth = 1920, decodedHeight = 1080))
    }

    @Test
    fun compactPhonesStayFullBleed() {
        assertFalse(tsukiUsesCinematicStage(390f))
        assertTrue(tsukiUsesCinematicStage(1440f))
    }
}
