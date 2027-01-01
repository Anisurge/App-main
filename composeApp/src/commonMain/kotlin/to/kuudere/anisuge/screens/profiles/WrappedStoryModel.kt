package com.r3ap3redit.anisurgex.screens.profiles

import com.r3ap3redit.anisurgex.data.models.ViewingInsightAnime
import com.r3ap3redit.anisurgex.data.models.ViewingInsightGenre
import com.r3ap3redit.anisurgex.data.models.ViewingInsights
import com.r3ap3redit.anisurgex.i18n.ViewingStrings
import kotlin.time.Clock
import kotlin.time.Instant

/** 2026 Wrapped stays open for the first week of 2027 so the year change does not hide the recap. */
internal const val WRAPPED_2026_RECAP_YEAR = 2026
internal val WRAPPED_2026_RECAP_START: Instant = Instant.parse("2027-01-01T00:00:00Z")
internal val WRAPPED_2026_RECAP_END: Instant = Instant.parse("2027-01-08T00:00:00Z")

internal fun wrapped2026RecapAvailable(now: Instant = Clock.System.now()): Boolean =
    now >= WRAPPED_2026_RECAP_START && now < WRAPPED_2026_RECAP_END

internal fun wrappedFeaturedYear(calendarYear: Int, now: Instant = Clock.System.now()): Int =
    if (wrapped2026RecapAvailable(now)) WRAPPED_2026_RECAP_YEAR else calendarYear

internal enum class WrappedSlide(val durationMillis: Int?) {
    Intro(5_500), Time(6_500), Completed(6_000), Titles(6_000), Months(7_000), Genres(7_000), Top(7_500), Outro(null),
}

internal fun wrappedSlides(data: ViewingInsights): List<WrappedSlide> = buildList {
    add(WrappedSlide.Intro)
    if (hasWrappedPlayback(data)) {
        add(WrappedSlide.Time)
        if (data.completedSeries > 0) add(WrappedSlide.Completed)
        add(WrappedSlide.Titles)
        if (wrappedMonths(data).any { it > 0 }) add(WrappedSlide.Months)
        if (wrappedGenres(data).isNotEmpty()) add(WrappedSlide.Genres)
        if (wrappedAnime(data).isNotEmpty()) add(WrappedSlide.Top)
        add(WrappedSlide.Outro)
    }
}

internal fun hasWrappedPlayback(data: ViewingInsights): Boolean = data.watchSeconds.isFinite() && data.watchSeconds > 0

internal fun wrappedMonths(data: ViewingInsights): List<Double> = (1..12).map { month ->
    data.months.firstOrNull { it.month == month }?.watchSeconds?.takeIf { it.isFinite() && it > 0 } ?: 0.0
}

internal fun wrappedGenres(data: ViewingInsights): List<ViewingInsightGenre> = data.genres
    .filter { it.name.isNotBlank() && it.watchSeconds.isFinite() && it.watchSeconds > 0 }
    .sortedByDescending { it.watchSeconds }
    .take(3)

internal fun wrappedAnime(data: ViewingInsights): List<ViewingInsightAnime> = data.topAnime
    .filter { it.title.isNotBlank() && it.watchSeconds.isFinite() && it.watchSeconds > 0 }
    .sortedByDescending { it.watchSeconds }
    .take(3)

internal fun wrappedNextIndex(index: Int, delta: Int, size: Int): Int =
    (index.toLong() + delta).coerceIn(0, (size - 1).coerceAtLeast(0).toLong()).toInt()

internal fun wrappedRecapText(data: ViewingInsights, strings: ViewingStrings): String = buildString {
    appendLine("${strings.wrappedTitle} · ${data.year}")
    appendLine("${strings.watchedTime}: ${viewingDuration(data.watchSeconds)}")
    appendLine("${strings.completedSeries}: ${data.completedSeries}")
    appendLine("${strings.episodesWatched}: ${data.episodes}")
    appendLine("${strings.animeWatched}: ${data.anime}")
    wrappedAnime(data).firstOrNull()?.let { appendLine("${strings.topAnime}: ${it.title}") }
    data.coverageStartedAt?.let { appendLine(strings.coverageSince(it.take(10))) }
    append(strings.utcReporting)
}

internal fun viewingDurationLong(seconds: Double): String {
    val totalMinutes = if (seconds.isFinite()) (seconds.coerceAtLeast(0.0) / 60.0).toLong() else 0L
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours > 0 && minutes > 0 -> "$hours h $minutes m"
        hours > 0 -> "$hours h"
        else -> "$minutes m"
    }
}
