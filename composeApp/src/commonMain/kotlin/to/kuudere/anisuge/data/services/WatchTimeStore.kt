package com.r3ap3redit.anisurgex.data.services

import com.r3ap3redit.anisurgex.data.models.ViewingEvent
import com.r3ap3redit.anisurgex.data.models.ViewingInsightDay
import com.r3ap3redit.anisurgex.platform.KmpFileSystem
import com.r3ap3redit.anisurgex.utils.getCacheDirectory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okio.buffer
import kotlin.math.min
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Device-local measured watch time. Reuses [ViewingEvent] intervals from the native
 * playback recorder: pauses, seeks, and buffering never enter this store.
 */
object WatchTimeStore {
    private val persistenceFile = "${getCacheDirectory()}/watch_time.json"
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }
    private val lock = Any()
    private var cache: WatchTimeLedger? = null
    private val _revision = MutableStateFlow(0)
    val revision: StateFlow<Int> = _revision.asStateFlow()

    fun record(events: List<ViewingEvent>) {
        if (events.isEmpty()) return
        synchronized(lock) {
            var ledger = loadLocked()
            var changed = false
            for (event in events) {
                val next = ledger.record(event) ?: continue
                ledger = next
                changed = true
            }
            if (changed) {
                persistLocked(ledger)
                _revision.value = _revision.value + 1
            }
        }
    }

    fun secondsForYear(year: Int): Double = synchronized(lock) { loadLocked().secondsForYear(year) }

    fun daysForYear(year: Int): List<ViewingInsightDay> = synchronized(lock) { loadLocked().daysForYear(year) }

    fun secondsOn(date: String): Double = synchronized(lock) { loadLocked().secondsOn(date) }

    fun lastDays(count: Int = 7, today: LocalDate = utcToday()): List<ViewingInsightDay> =
        synchronized(lock) { loadLocked().lastDays(count, today) }

    private fun loadLocked(): WatchTimeLedger {
        cache?.let { return it }
        val loaded = try {
            if (!KmpFileSystem.exists(persistenceFile)) WatchTimeLedger()
            else json.decodeFromString<WatchTimeLedger>(
                KmpFileSystem.source(persistenceFile).buffer().use { it.readUtf8() },
            )
        } catch (error: Exception) {
            println("[WatchTimeStore] load error: ${error.message}")
            WatchTimeLedger()
        }
        return loaded.also { cache = it }
    }

    private fun persistLocked(ledger: WatchTimeLedger) {
        cache = ledger
        try {
            KmpFileSystem.write(persistenceFile, json.encodeToString(ledger).encodeToByteArray())
        } catch (error: Exception) {
            println("[WatchTimeStore] write error: ${error.message}")
        }
    }
}

@Serializable
internal data class WatchTimeLedger(
    val days: Map<String, Double> = emptyMap(),
    val seenEventIds: List<String> = emptyList(),
) {
    fun record(event: ViewingEvent): WatchTimeLedger? {
        if (event.eventId.isBlank() || event.eventId in seenEventIds) return null
        if (!event.playedSeconds.isFinite() || event.playedSeconds <= 0.0) return null
        val slices = splitPlayedSecondsByUtcDay(event.occurredAt, event.playedSeconds)
        if (slices.isEmpty()) return null
        val nextDays = days.toMutableMap()
        for ((date, seconds) in slices) {
            nextDays[date] = ((nextDays[date] ?: 0.0) + seconds).coerceAtMost(MAX_DAY_SECONDS)
        }
        return WatchTimeLedger(
            days = nextDays,
            seenEventIds = (seenEventIds + event.eventId).takeLast(MAX_SEEN_EVENTS),
        )
    }

    fun secondsForYear(year: Int): Double =
        days.filterKeys { it.startsWith("$year-") }.values.sumOf { seconds ->
            seconds.takeIf(Double::isFinite)?.coerceAtLeast(0.0) ?: 0.0
        }

    fun daysForYear(year: Int): List<ViewingInsightDay> =
        days.entries
            .filter { it.key.startsWith("$year-") && it.value.isFinite() && it.value > 0.0 }
            .sortedBy { it.key }
            .map { ViewingInsightDay(it.key, round3(it.value)) }

    fun secondsOn(date: String): Double = days[date]?.takeIf { it.isFinite() && it > 0.0 } ?: 0.0

    fun lastDays(count: Int, today: LocalDate): List<ViewingInsightDay> =
        (count - 1 downTo 0).map { offset ->
            val date = today.minus(DatePeriod(days = offset)).toString()
            ViewingInsightDay(date, round3(secondsOn(date)))
        }

    companion object {
        const val MAX_DAY_SECONDS = 86_400.0
        const val MAX_SEEN_EVENTS = 4_000
    }
}

internal fun utcToday(now: Instant = Clock.System.now()): LocalDate =
    now.toLocalDateTime(TimeZone.UTC).date

internal fun utcDateKey(instant: Instant): String {
    val local = instant.toLocalDateTime(TimeZone.UTC)
    val month = local.month.number.toString().padStart(2, '0')
    val day = local.day.toString().padStart(2, '0')
    return "${local.year}-$month-$day"
}

/** Credit a measured interval to the UTC days it actually covers. */
internal fun splitPlayedSecondsByUtcDay(occurredAt: String, playedSeconds: Double): Map<String, Double> {
    val ended = runCatching { Instant.parse(occurredAt) }.getOrNull() ?: return emptyMap()
    if (!playedSeconds.isFinite() || playedSeconds <= 0.0) return emptyMap()
    val endMs = ended.toEpochMilliseconds()
    val startMs = endMs - (playedSeconds * 1000.0).toLong().coerceAtLeast(1L)
    if (endMs <= startMs) return emptyMap()
    val slices = mutableMapOf<String, Double>()
    var cursor = startMs
    while (cursor < endMs) {
        val instant = Instant.fromEpochMilliseconds(cursor)
        val date = utcDateKey(instant)
        val nextMidnight = Instant.parse("${LocalDate.parse(date).plus(DatePeriod(days = 1))}T00:00:00Z")
            .toEpochMilliseconds()
        val stop = min(endMs, nextMidnight)
        val seconds = (stop - cursor) / 1000.0
        if (seconds > 0.0) slices[date] = (slices[date] ?: 0.0) + seconds
        cursor = stop
    }
    return slices
}

internal fun round3(value: Double): Double = kotlin.math.round(value * 1000.0) / 1000.0

internal fun mergeWatchTimeDays(
    primary: List<ViewingInsightDay>,
    extra: List<ViewingInsightDay>,
): List<ViewingInsightDay> {
    val merged = mutableMapOf<String, Double>()
    for (day in primary + extra) {
        if (day.date.isBlank() || !day.watchSeconds.isFinite() || day.watchSeconds <= 0.0) continue
        merged[day.date] = maxOf(merged[day.date] ?: 0.0, day.watchSeconds)
    }
    return merged.entries.sortedBy { it.key }.map { ViewingInsightDay(it.key, round3(it.value)) }
}

internal fun mergeLocalWatchTime(
    insights: com.r3ap3redit.anisurgex.data.models.ViewingInsights,
    localDays: List<ViewingInsightDay>,
    localYearSeconds: Double,
): com.r3ap3redit.anisurgex.data.models.ViewingInsights {
    val days = mergeWatchTimeDays(insights.days, localDays)
    val localTotal = localYearSeconds.takeIf { it.isFinite() && it > 0.0 } ?: 0.0
    val dayTotal = days.sumOf { it.watchSeconds }
    return insights.copy(
        watchSeconds = maxOf(insights.watchSeconds, localTotal, dayTotal),
        days = days,
    )
}
