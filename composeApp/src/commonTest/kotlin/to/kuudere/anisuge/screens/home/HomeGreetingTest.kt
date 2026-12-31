package com.r3ap3redit.anisurgex.screens.home

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDateTime

class HomeGreetingTest {
    @Test
    fun newYearsEveAndDay() {
        assertEquals(
            "Happy New Year's Eve, Aoi",
            homeGreeting("Aoi", LocalDateTime(2026, 12, 31, 23, 10)),
        )
        assertEquals(
            "Happy New Year",
            homeGreeting(null, LocalDateTime(2027, 1, 1, 0, 5)),
        )
        assertEquals(
            "Happy New Year, Aoi",
            homeGreeting("Aoi", LocalDateTime(2027, 1, 3, 15, 0)),
        )
    }

    @Test
    fun timeOfDayOutsideTheHoliday() {
        assertEquals("Good morning, Aoi", homeGreeting("Aoi", LocalDateTime(2026, 6, 2, 9, 0)))
        assertEquals("Good afternoon", homeGreeting("  ", LocalDateTime(2026, 6, 2, 14, 0)))
        assertEquals("Good evening, Aoi", homeGreeting("Aoi", LocalDateTime(2026, 6, 2, 19, 0)))
        assertEquals("Good night, Aoi", homeGreeting("Aoi", LocalDateTime(2026, 6, 2, 22, 0)))
    }
}
