package com.r3ap3redit.anisurgex.data.services

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import com.r3ap3redit.anisurgex.platform.KmpFileSystem
import com.r3ap3redit.anisurgex.utils.getCacheDirectory
import okio.buffer

/**
 * Persists watch progress locally for offline/downloaded episodes so progress is never lost
 * when the user is offline. On next online session, entries are synced to the BFF.
 *
 * In-memory first: saves during playback mutate the cache synchronously and a single
 * debounced flush writes the file on a background thread. The old implementation parsed
 * and rewrote the whole (pretty-printed) JSON file on the caller thread — the UI thread —
 * every 5 seconds of playback.
 */
object LocalProgressStore {
    private val persistenceFile = "${getCacheDirectory()}/local_progress.json"
    private val json = Json { ignoreUnknownKeys = true }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private const val FLUSH_DELAY_MS = 2_000L

    @Serializable
    data class Entry(
        val animeId: String,
        val episodeId: String,
        val currentTime: Double,
        val duration: Double,
        val server: String,
        val language: String,
        val savedAtMs: Long,
    )

    private val lock = Any()
    private var cache: MutableMap<String, Entry>? = null
    private var flushScheduled = false

    private fun key(animeId: String, episodeId: String): String =
        "${animeId.lowercase()}|${episodeId.lowercase()}"

    /** Save or update a progress entry. */
    fun save(
        animeId: String,
        episodeId: String,
        currentTime: Double,
        duration: Double,
        server: String,
        language: String,
    ) {
        synchronized(lock) {
            val entries = loadLocked()
            val k = key(animeId, episodeId)
            val existing = entries[k]
            // Keep the later position
            if (existing != null && existing.currentTime >= currentTime) return
            entries[k] = Entry(
                animeId = animeId,
                episodeId = episodeId,
                currentTime = currentTime,
                duration = duration,
                server = server,
                language = language,
                savedAtMs = kotlinx.datetime.Clock.System.now().toEpochMilliseconds(),
            )
            scheduleFlushLocked()
        }
    }

    /** Get progress for a specific anime+episode. Returns null if not found. */
    fun get(animeId: String, episodeId: String): Entry? {
        synchronized(lock) { return loadLocked()[key(animeId, episodeId)] }
    }

    /** Get all progress entries for a specific anime (by animeId). */
    fun getForAnime(animeId: String): Map<Int, Entry> {
        val lower = animeId.lowercase()
        synchronized(lock) {
            return loadLocked().values
                .filter { it.animeId.lowercase() == lower }
                .mapNotNull { entry ->
                    val epNum = entry.episodeId.removePrefix("ep-").toIntOrNull()
                    if (epNum != null) epNum to entry else null
                }
                .toMap()
        }
    }

    /** Remove a specific entry after successful server sync. */
    fun remove(animeId: String, episodeId: String) {
        synchronized(lock) {
            loadLocked().remove(key(animeId, episodeId))
            scheduleFlushLocked()
        }
    }

    /** All entries still pending sync. */
    fun allPending(): List<Entry> {
        synchronized(lock) { return loadLocked().values.toList() }
    }

    /** Clear all local progress (e.g. after full sync). */
    fun clear() {
        synchronized(lock) {
            loadLocked().clear()
            scheduleFlushLocked()
        }
    }

    // ---- internal ----

    /** Must hold [lock]. Lazy-loads the file once; afterwards everything is memory-only. */
    private fun loadLocked(): MutableMap<String, Entry> {
        cache?.let { return it }
        val loaded = try {
            if (!KmpFileSystem.exists(persistenceFile)) {
                mutableMapOf()
            } else {
                val content: String = KmpFileSystem.source(persistenceFile).buffer().use { it.readUtf8() }
                json.decodeFromString<List<Entry>>(content).associateByTo(mutableMapOf()) {
                    key(it.animeId, it.episodeId)
                }
            }
        } catch (e: Exception) {
            println("[LocalProgressStore] load error: ${e.message}")
            mutableMapOf()
        }
        cache = loaded
        return loaded
    }

    /** Must hold [lock]. Coalesces rapid saves into one background file write. */
    private fun scheduleFlushLocked() {
        if (flushScheduled) return
        flushScheduled = true
        scope.launch {
            delay(FLUSH_DELAY_MS)
            var snapshot: List<Entry>
            synchronized(lock) {
                flushScheduled = false
                snapshot = loadLocked().values.toList()
            }
            writeAll(snapshot)
        }
    }

    private fun writeAll(entries: List<Entry>) {
        try {
            KmpFileSystem.write(persistenceFile, json.encodeToString(entries).encodeToByteArray())
        } catch (e: Exception) {
            println("[LocalProgressStore] write error: ${e.message}")
        }
    }
}
