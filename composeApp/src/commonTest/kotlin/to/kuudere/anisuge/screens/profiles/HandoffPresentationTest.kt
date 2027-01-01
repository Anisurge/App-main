package com.r3ap3redit.anisurgex.screens.profiles

import com.r3ap3redit.anisurgex.data.models.PlaybackHandoff
import com.r3ap3redit.anisurgex.screens.watch.HandoffDeviceKind
import com.r3ap3redit.anisurgex.screens.watch.HandoffSenderUiState
import com.r3ap3redit.anisurgex.screens.watch.WatchPlaybackSnapshot
import com.r3ap3redit.anisurgex.screens.watch.handoffDeviceKind
import com.r3ap3redit.anisurgex.screens.watch.handoffPlaybackTime
import com.r3ap3redit.anisurgex.screens.watch.validHandoffPosition
import kotlinx.datetime.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HandoffPresentationTest {
    private val now = Instant.parse("2026-09-28T12:00:00Z")
    private val handoff = PlaybackHandoff(
        "handoff", "anime", "ep-3", 91.25, 1440.0, "Anime",
        expiresAt = "2026-09-28T12:05:00Z",
    )

    @Test
    fun deviceTypesUseMetadataWithoutTreatingAndroidTvAsPhone() {
        assertEquals(HandoffDeviceKind.Tv, handoffDeviceKind("Android TV 14", "TV - Living room"))
        assertEquals(HandoffDeviceKind.Tv, handoffDeviceKind("Android 12", "TV - BRAVIA"))
        assertEquals(HandoffDeviceKind.Tv, handoffDeviceKind("android_tv", "Living room"))
        assertEquals(HandoffDeviceKind.Phone, handoffDeviceKind("Android 15", "Pixel"))
        assertEquals(HandoffDeviceKind.Phone, handoffDeviceKind("iOS 20", "iPhone"))
        assertEquals(HandoffDeviceKind.Tablet, handoffDeviceKind("iPadOS 20", "iPad"))
        assertEquals(HandoffDeviceKind.Tablet, handoffDeviceKind("Android 15", "Tablet"))
        listOf("Windows 11", "Linux 7.2", "Mac OS X 15", "macOS", "Darwin").forEach {
            assertEquals(HandoffDeviceKind.Desktop, handoffDeviceKind(it, "Desktop (workstation)"))
        }
        assertEquals(HandoffDeviceKind.Other, handoffDeviceKind("Unknown", "Activity room"))
    }

    @Test
    fun previewDoesNotRoundFractionalSecondsUpOrInventInvalidTime() {
        assertEquals("0:00", handoffPlaybackTime(0.0))
        assertEquals("0:00", handoffPlaybackTime(0.25))
        assertEquals("1:31", handoffPlaybackTime(91.25))
        assertEquals("59:59", handoffPlaybackTime(3599.99))
        assertEquals("1:00:00", handoffPlaybackTime(3600.0))
        listOf(Double.NaN, Double.POSITIVE_INFINITY, -0.5).forEach {
            assertEquals("—", handoffPlaybackTime(it))
        }
    }

    @Test
    fun validationRejectsImpossiblePreviewsButAllowsBeginningAndEnd() {
        assertTrue(validHandoffPosition(0.0, 1440.0))
        assertTrue(validHandoffPosition(0.25, 1440.0))
        assertTrue(validHandoffPosition(1440.0, 1440.0))
        listOf(0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY).forEach {
            assertFalse(validHandoffPosition(1.0, it))
        }
        assertFalse(validHandoffPosition(1441.0, 1440.0))
        assertFalse(validHandoffPosition(-1.0, 1440.0))
    }

    @Test
    fun deadlineIsExclusiveAndDisplayRoundsRemainingTimeUp() {
        assertTrue(isHandoffCurrent(handoff, now))
        assertEquals(300L, handoffRemainingSeconds(handoff, now))
        val justBefore = Instant.parse("2026-09-28T12:04:59.999Z")
        assertTrue(isHandoffCurrent(handoff, justBefore))
        assertEquals(1L, handoffRemainingSeconds(handoff, justBefore))
        val deadline = Instant.parse(handoff.expiresAt)
        assertFalse(isHandoffCurrent(handoff, deadline))
        assertEquals(0L, handoffRemainingSeconds(handoff, deadline))
        assertFalse(isHandoffCurrent(handoff.copy(expiresAt = "bad-date"), now))
        assertEquals(0L, handoffRemainingSeconds(handoff.copy(expiresAt = "bad-date"), now))
        assertFalse(isHandoffCurrent(handoff.copy(currentTime = 1441.0), now))
        assertFalse(isHandoffCurrent(handoff.copy(duration = Double.NaN), now))
        assertFalse(isHandoffCurrent(handoff.copy(episodeId = "ep-0"), now))
    }

    @Test
    fun capturedPayloadRetriesKeepExactPositionDurationAndDeviceIdentity() {
        val snapshot = WatchPlaybackSnapshot("owner", 4, "anime", "anime", 3, "Anime", server = "suzu-dub", language = "dub")
        val first = assertNotNull(snapshot.handoffRequest("tv", "tv-request", 91.25, 1440.0))
        val retry = assertNotNull(snapshot.handoffRequest("tv", "tv-request", 91.25, 1440.0))
        assertEquals(first, retry)
        assertEquals(91.25, retry.currentTime)
        assertEquals(1440.0, retry.duration)
        assertEquals("ep-3", retry.episodeId)
        assertEquals("suzu-dub", retry.server)
        val desktop = assertNotNull(snapshot.handoffRequest("desktop", "desktop-request", 91.25, 1440.0))
        assertEquals("desktop-request", desktop.requestId)
        assertEquals("desktop", desktop.targetDeviceId)
        assertEquals(first.currentTime, desktop.currentTime)
        assertEquals(0.0, assertNotNull(snapshot.handoffRequest("tv", "zero-request", 0.0, 1440.0)).currentTime)
        assertNull(snapshot.handoffRequest("tv", "request", 1.0, 0.0))
        assertNull(snapshot.copy(offline = true).handoffRequest("tv", "request", 1.0, 1440.0))
    }

    @Test
    fun loadingAndSendingDisableConflictingUiActions() {
        assertFalse(HandoffSenderUiState().busy)
        assertTrue(HandoffSenderUiState(loading = true).busy)
        assertTrue(HandoffSenderUiState(sendingTo = "tv").busy)
        assertFalse(HandoffSenderUiState(error = "Connection unavailable").busy)
    }
}
