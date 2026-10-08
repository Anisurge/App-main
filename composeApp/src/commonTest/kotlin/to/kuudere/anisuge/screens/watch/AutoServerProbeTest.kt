package com.r3ap3redit.anisurgex.screens.watch

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AutoServerProbeTest {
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
