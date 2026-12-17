package com.r3ap3redit.anisurgex.screens.reels

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReelVideoPlacementTest {
    private fun assertCentred(p: ReelVideoPlacement, vw: Int, vh: Int) {
        val right = vw - (p.left + p.width)
        val bottom = vh - (p.top + p.height)
        assertTrue(kotlin.math.abs(p.left - right) <= 1, "horizontal off-centre: left=${p.left} right=$right")
        assertTrue(kotlin.math.abs(p.top - bottom) <= 1, "vertical off-centre: top=${p.top} bottom=$bottom")
    }

    @Test
    fun portraitClipOnTallPhoneIsCroppedEvenlyOnBothSides() {
        // 9:16 clip on a 20:9 (1080x2400) phone: ~25% wider than the screen, split left/right.
        val p = reelVideoPlacement(1080, 2400, 1080f / 1920f, crop = true)
        assertEquals(2400, p.height)
        assertEquals(1350, p.width)
        assertEquals(-135, p.left)
        assertCentred(p, 1080, 2400)
    }

    @Test
    fun portraitClipOnNineteenPointFiveToNineStaysCentred() {
        val p = reelVideoPlacement(1080, 2340, 9f / 16f, crop = true)
        assertCentred(p, 1080, 2340)
        assertTrue(p.left < 0)
    }

    @Test
    fun matchingAspectFillsExactly() {
        val p = reelVideoPlacement(1080, 1920, 9f / 16f, crop = true)
        assertEquals(ReelVideoPlacement(0, 0, 1080, 1920), p)
    }

    @Test
    fun landscapeAndSquareClipsLetterboxCentred() {
        val land = reelVideoPlacement(1080, 2400, 16f / 9f, crop = false)
        assertEquals(1080, land.width)
        assertEquals(608, land.height)
        assertCentred(land, 1080, 2400)
        val square = reelVideoPlacement(1080, 2400, 1f, crop = false)
        assertCentred(square, 1080, 2400)
    }

    @Test
    fun landscapeViewportCropsTopAndBottomEvenly() {
        val p = reelVideoPlacement(1920, 1080, 9f / 16f, crop = true)
        assertEquals(1920, p.width)
        assertTrue(p.top < 0)
        assertCentred(p, 1920, 1080)
    }

    @Test
    fun displayAspectUsesDimensionsPixelAspectAndRotation() {
        assertEquals(0.5625f, reelDisplayAspect(1080, 1920, 1f, 0))
        assertEquals(0.5625f, reelDisplayAspect(1920, 1080, 1f, 90))
        assertEquals(1f, reelDisplayAspect(720, 576, 0.8f, 0))
        assertNull(reelDisplayAspect(0, 1920, 1f, 0))
        assertNull(reelDisplayAspect(1080, 1920, Float.NaN, 0))
    }

    @Test
    fun androidPlacementCoversPortraitAndFitsWideFrames() {
        assertEquals(ReelVideoPlacement(-135, 0, 1350, 2400), portraitReelPlacement(1080, 2400, 9f / 16f))
        assertEquals(ReelVideoPlacement(0, 896, 1080, 608), portraitReelPlacement(1080, 2400, 16f / 9f))
    }

    @Test
    fun unknownVideoSizeOrEmptyViewFallsBackToFullViewport() {
        assertEquals(ReelVideoPlacement(0, 0, 1080, 2400), reelVideoPlacement(1080, 2400, 0f, crop = true))
        assertEquals(ReelVideoPlacement(0, 0, 0, 0), reelVideoPlacement(0, 0, 0.5625f, crop = true))
    }
}
