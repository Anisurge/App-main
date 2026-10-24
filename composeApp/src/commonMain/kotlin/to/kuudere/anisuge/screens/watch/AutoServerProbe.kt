package com.r3ap3redit.anisurgex.screens.watch

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

internal suspend fun firstAvailableServerBase(
    bases: List<String>,
    probe: suspend (String) -> Boolean,
): String? = coroutineScope {
    if (bases.isEmpty()) return@coroutineScope null
    val results = Channel<Pair<String, Boolean>>(Channel.UNLIMITED)
    val semaphore = Semaphore(12)
    val jobs = bases.map { base ->
        launch(Dispatchers.IO) {
            val available = semaphore.withPermit {
                try {
                    probe(base)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    false
                }
            }
            results.send(base to available)
        }
    }
    var selected: String? = null
    for (index in bases.indices) {
        val (base, available) = results.receive()
        if (available) {
            selected = base
            jobs.forEach { job -> job.cancel() }
            break
        }
    }
    results.close()
    selected
}
