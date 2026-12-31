package com.r3ap3redit.anisurgex.screens.home

import kotlin.time.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

fun homeGreetingNow(name: String?): String =
    homeGreeting(name, Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()))

fun isNewYearGreeting(now: LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())): Boolean =
    (now.monthNumber == 12 && now.dayOfMonth == 31) || (now.monthNumber == 1 && now.dayOfMonth in 1..7)

/** Home line from the local calendar and hour. [name] is the first name, or null when signed out. */
fun homeGreeting(name: String?, now: LocalDateTime): String {
    val holiday = when {
        now.monthNumber == 12 && now.dayOfMonth == 31 -> "Happy New Year's Eve"
        now.monthNumber == 1 && now.dayOfMonth == 1 -> "Happy New Year"
        now.monthNumber == 1 && now.dayOfMonth in 2..7 -> "Happy New Year"
        now.hour < 5 -> "Good night"
        now.hour < 12 -> "Good morning"
        now.hour < 17 -> "Good afternoon"
        now.hour < 21 -> "Good evening"
        else -> "Good night"
    }
    val who = name?.trim()?.takeIf { it.isNotEmpty() } ?: return holiday
    return "$holiday, $who"
}
