package com.r3ap3redit.anisurgex.data.services

import com.r3ap3redit.anisurgex.data.models.ViewingEvent
import com.r3ap3redit.anisurgex.data.models.ViewingInsightDay
import com.r3ap3redit.anisurgex.data.models.ViewingInsights
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WatchTimeStoreTest {
    private fun event(id: String, seconds: Double, occurredAt: String) = ViewingEvent(
        eventId = id,
        playbackSessionId = "session",
        sequence = 1,
        animeId = "anime",
        episodeId = "ep-1",
        title = "Title",
        genres = emptyList(),
        playedSeconds = seconds,
        occurredAt = occurredAt,
    )

    @Test
    fun measuredIntervalsSplitAcrossUtcMidnight() {
        val slices = splitPlayedSecondsByUtcDay("2026-01-01T00:00:15Z", 30.0)
        assertEquals(15.0, slices["2025-12-31"])
        assertEquals(15.0, slices["2026-01-01"])
    }

    @Test
    fun duplicateEventIdsDoNotAddTimeTwice() {
        val first = WatchTimeLedger().record(event("evt-1", 30.0, "2026-09-28T12:00:30Z"))!!
        assertEquals(30.0, first.secondsOn("2026-09-28"))
        assertNull(first.record(event("evt-1", 30.0, "2026-09-28T12:00:30Z")))
        val second = first.record(event("evt-2", 45.0, "2026-09-28T12:01:15Z"))!!
        assertEquals(75.0, second.secondsForYear(2026))
        assertEquals(listOf(ViewingInsightDay("2026-09-28", 75.0)), second.daysForYear(2026))
    }

    @Test
    fun lastSevenDaysKeepZeroHoursVisible() {
        val ledger = WatchTimeLedger().record(event("evt-1", 3600.0, "2026-09-28T18:00:00Z"))!!
        val days = ledger.lastDays(7, LocalDate.parse("2026-09-28"))
        assertEquals(7, days.size)
        assertEquals("2026-09-22", days.first().date)
        assertEquals(0.0, days.first().watchSeconds)
        assertEquals(3600.0, days.last().watchSeconds)
    }

    @Test
    fun localMeasuredTimeRaisesYearTotalWithoutDroppingHistoryDays() {
        val insights = ViewingInsights(
            year = 2026,
            watchSeconds = 120.0,
            episodes = 1,
            anime = 1,
            months = emptyList(),
            genres = emptyList(),
            topAnime = emptyList(),
            days = listOf(ViewingInsightDay("2026-09-01", 120.0)),
        )
        val merged = mergeLocalWatchTime(
            insights,
            listOf(ViewingInsightDay("2026-09-28", 90.0)),
            90.0,
        )
        assertEquals(210.0, merged.watchSeconds)
        assertEquals(2, merged.days.size)
        assertTrue(merged.days.any { it.date == "2026-09-28" && it.watchSeconds == 90.0 })
    }
}
