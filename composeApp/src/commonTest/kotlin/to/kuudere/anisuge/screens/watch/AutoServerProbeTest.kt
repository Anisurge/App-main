package com.r3ap3redit.anisurgex.screens.watch

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AutoServerProbeTest {
    @Test
    fun homeIsCheckedBeforeFasterAlternatives() = runBlocking {
        val checked = mutableListOf<String>()
        val selected = firstAvailableServerBase(listOf("other", "anikoto-m3", "flix"), HOME_SERVER_BASES) {
            checked.add(it)
            true
        }
        assertEquals("flix", selected)
        assertEquals(listOf("flix"), checked)
    }

    @Test
    fun home2IsNextWhenHomeHasNoRequestedStream() = runBlocking {
        val checked = mutableListOf<String>()
        val selected = firstAvailableServerBase(listOf("other", "flix", "anikoto-m3"), HOME_SERVER_BASES) {
            checked.add(it)
            it != "flix"
        }
        assertEquals("anikoto-m3", selected)
        assertEquals(listOf("flix", "anikoto-m3"), checked)
    }

    @Test
    fun otherServersAreTriedAfterBothHomesFail() = runBlocking {
        assertEquals("other", firstAvailableServerBase(listOf("other", "flix", "anikoto-m3"), HOME_SERVER_BASES) {
            it == "other"
        })
    }

    @Test
    fun priorityPreservesLanguageVariantsAndRemainingOrder() {
        assertEquals(
            listOf("flix", "flix-dub", "anikoto-m3-dub", "other", "hd1"),
            homeFirstServerPriority(listOf("other", "anikoto-m3-dub", "flix", "hd1", "flix-dub")),
        )
        // Hidden or content-filtered providers are never reintroduced.
        assertEquals(listOf("other"), homeFirstServerPriority(listOf("other")))
    }

    @Test
    fun fastPlayableServerDoesNotWaitForSlowProbe() = runBlocking {
        val slow = CompletableDeferred<Boolean>()
        val selected = withTimeout(2_000) {
            firstAvailableServerBase(listOf("slow", "fast")) { base ->
                if (base == "slow") slow.await() else true
            }
        }
        assertEquals("fast", selected)
    }

    @Test
    fun unavailableServerDoesNotWinRace() = runBlocking {
        val selected = firstAvailableServerBase(listOf("empty", "playable")) {
            it == "playable"
        }
        assertEquals("playable", selected)
    }

    @Test
    fun allUnavailableServersReturnNull() = runBlocking {
        assertNull(firstAvailableServerBase(listOf("a", "b")) { false })
    }
}
