package com.r3ap3redit.anisurgex.data.services

import com.r3ap3redit.anisurgex.data.models.ViewingFeatureState
import com.r3ap3redit.anisurgex.data.models.ViewingInsights
import kotlinx.datetime.Instant
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ViewingInsightsFeatureTest {
    private val now = Instant.parse("2026-09-28T12:00:00Z")
    private val start = "2026-09-28T11:00:00Z"
    private val end = "2026-09-28T13:00:00Z"
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }
    private val active = buildJsonObject {
        put("enabled", true)
        put("startsAt", start)
        put("endsAt", end)
        put("terms", "Measured native playback during this period.")
        put("termsVersion", "terms-v1")
        put("recapEnabled", true)
    }

    private fun payload(feature: JsonElement = active) = buildJsonObject { put("viewingInsights", feature) }

    private fun changed(name: String, value: JsonElement?): JsonObject {
        val fields = active.toMutableMap()
        if (value == null) fields.remove(name) else fields[name] = value
        return payload(JsonObject(fields))
    }

    @Test
    fun completeActivePolicyExposesExactDisclosureAndRecapMetadata() {
        val state = decodeInsightsFeature(payload(), now)
        assertTrue(state.viewingInsightsEnabled)
        assertTrue(state.viewingInsightsRecapEnabled)
        assertEquals(start, state.viewingInsightsStartsAt)
        assertEquals(end, state.viewingInsightsEndsAt)
        assertEquals("Measured native playback during this period.", state.viewingInsightsTerms)
        assertEquals("terms-v1", state.viewingInsightsTermsVersion)
        assertTrue(viewingInsightsActiveAt(state, now))
        assertFalse(ViewingFeatureState().viewingInsightsEnabled)
    }

    @Test
    fun missingOrNullPeriodsAndMissingTermsNeverEnableInsights() {
        listOf("startsAt", "endsAt").forEach { name ->
            assertFalse(decodeInsightsEnabled(changed(name, null), now), name)
            assertFalse(decodeInsightsEnabled(changed(name, JsonNull), now), name)
        }
        listOf("terms", "termsVersion").forEach { name ->
            assertFalse(decodeInsightsEnabled(changed(name, null), now), name)
            listOf("", " \t\n").forEach { blank ->
                assertFalse(decodeInsightsEnabled(changed(name, JsonPrimitive(blank)), now), name)
            }
        }
        assertFalse(decodeInsightsEnabled(payload(buildJsonObject { put("enabled", true) }), now))
        assertFalse(decodeInsightsEnabled(payload(buildJsonObject { put("enabled", false) }), now))
    }

    @Test
    fun invalidFutureExpiredAndReversedPeriodsFailClosed() {
        listOf("startsAt", "endsAt").forEach { name ->
            listOf("", "invalid", "2026-09-28", "2026-13-28T12:00:00Z").forEach { invalid ->
                assertFalse(decodeInsightsEnabled(changed(name, JsonPrimitive(invalid)), now), "$name=$invalid")
            }
        }
        assertFalse(decodeInsightsEnabled(changed("startsAt", JsonPrimitive("2026-09-28T12:00:01Z")), now))
        assertFalse(decodeInsightsEnabled(changed("endsAt", JsonPrimitive("2026-09-28T11:59:59Z")), now))
        assertFalse(decodeInsightsEnabled(changed("endsAt", JsonPrimitive(start)), now))
        assertFalse(decodeInsightsEnabled(changed("endsAt", JsonPrimitive("2026-09-28T10:00:00Z")), now))
    }

    @Test
    fun startIsInclusiveAndEndIsExclusiveEvenForCachedEnabledState() {
        val cached = decodeInsightsFeature(payload(), now)
        assertTrue(viewingInsightsActiveAt(cached, Instant.parse(start)))
        assertTrue(viewingInsightsActiveAt(cached, Instant.parse("2026-09-28T12:59:59.999999999Z")))
        assertFalse(viewingInsightsActiveAt(cached, Instant.parse(end)))
        assertFalse(viewingInsightsActiveAt(cached, Instant.parse("2026-09-28T13:00:01Z")))
        assertFalse(viewingInsightsActiveAt(cached, Instant.parse("2026-09-28T10:59:59Z")))
        assertFalse(decodeInsightsEnabled(payload(), Instant.parse(end)))
        assertTrue(decodeInsightsEnabled(changed("startsAt", JsonPrimitive("2026-09-28T13:00:00+02:00")), now))
    }

    @Test
    fun disabledAndUnknownRecapFlagsNeverBecomeOptimisticPermission() {
        assertFalse(decodeInsightsEnabled(changed("enabled", JsonPrimitive(false)), now))
        val noRecap = decodeInsightsFeature(changed("recapEnabled", JsonPrimitive(false)), now)
        assertTrue(noRecap.viewingInsightsEnabled)
        assertFalse(noRecap.viewingInsightsRecapEnabled)
        val missingRecap = decodeInsightsFeature(changed("recapEnabled", null), now)
        assertFalse(missingRecap.viewingInsightsEnabled)
        assertFalse(missingRecap.viewingInsightsRecapEnabled)
    }

    @Test
    fun malformedFlagsObjectsAndFieldTypesAreRejected() {
        listOf(
            JsonObject(emptyMap()), payload(JsonNull), payload(JsonPrimitive(true)), changed("enabled", null),
        ).forEach { malformed ->
            assertFailsWith<ViewingFeaturesException> { decodeInsightsEnabled(malformed, now) }
        }
        listOf("enabled", "recapEnabled").forEach { name ->
            listOf(JsonPrimitive("true"), JsonPrimitive(1), JsonNull, JsonObject(emptyMap())).forEach { invalid ->
                assertFailsWith<ViewingFeaturesException> { decodeInsightsEnabled(changed(name, invalid), now) }
            }
        }
        listOf("startsAt", "endsAt", "terms", "termsVersion").forEach { name ->
            listOf(JsonPrimitive(true), JsonPrimitive(12), JsonObject(emptyMap())).forEach { invalid ->
                assertFailsWith<ViewingFeaturesException> { decodeInsightsEnabled(changed(name, invalid), now) }
            }
        }
        listOf("terms", "termsVersion").forEach { name ->
            assertFailsWith<ViewingFeaturesException> { decodeInsightsEnabled(changed(name, JsonNull), now) }
        }
    }

    @Test
    fun policyChangesInvalidateGenerationButRoutineRefreshDoesNot() {
        val before = decodeInsightsFeature(payload(), now).copy(generation = 7L)
        val routineRefresh = before.copy(loading = true, error = "old error", checkedAtEpochMillis = now.toEpochMilliseconds())
        assertEquals(7L, nextInsightsFeatureGeneration(before, routineRefresh))
        listOf(
            before.copy(viewingInsightsTerms = "Updated disclosure"),
            before.copy(viewingInsightsTermsVersion = "terms-v2"),
            before.copy(viewingInsightsStartsAt = "2026-09-28T10:00:00Z"),
            before.copy(viewingInsightsEndsAt = "2026-09-28T14:00:00Z"),
            before.copy(viewingInsightsRecapEnabled = false),
            before.copy(viewingInsightsEnabled = false),
            ViewingFeatureState(error = "Refresh failed"),
        ).forEach { after -> assertEquals(8L, nextInsightsFeatureGeneration(before, after)) }

        val disabled = before.copy(viewingInsightsEnabled = false)
        assertEquals(8L, nextInsightsFeatureGeneration(disabled, disabled.copy(viewingInsightsTermsVersion = "terms-v2")))
    }

    @Test
    fun completedSeriesDecodesSeparatelyFromDistinctViewedCounts() {
        val existingPayload = buildJsonObject {
            put("year", 2026)
            put("watchSeconds", 1234.5)
            put("episodes", 12)
            put("anime", 5)
            put("months", kotlinx.serialization.json.JsonArray(emptyList()))
            put("genres", kotlinx.serialization.json.JsonArray(emptyList()))
            put("topAnime", kotlinx.serialization.json.JsonArray(emptyList()))
        }
        val legacy = json.decodeFromString<ViewingInsights>(existingPayload.toString())
        assertEquals(0, legacy.completedSeries)
        assertEquals(12, legacy.episodes)
        assertEquals(5, legacy.anime)

        val withCompletions = JsonObject(existingPayload + ("completedSeries" to JsonPrimitive(2)))
        val current = json.decodeFromString<ViewingInsights>(withCompletions.toString())
        assertEquals(2, current.completedSeries)
        assertEquals(12, current.episodes)
        assertEquals(5, current.anime)
    }
}
