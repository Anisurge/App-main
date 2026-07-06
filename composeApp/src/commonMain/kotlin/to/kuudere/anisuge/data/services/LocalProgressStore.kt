package com.r3ap3redit.anisurgex.data.services

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import com.r3ap3redit.anisurgex.platform.KmpFileSystem
import com.r3ap3redit.anisurgex.utils.getCacheDirectory
import okio.buffer

/**
 * Persists watch progress locally for offline/downloaded episodes so progress is never lost
 * when the user is offline. On next online session, entries are synced to the BFF.
 */
object LocalProgressStore {
    private val persistenceFile = "${getCacheDirectory()}/local_progress.json"
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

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
        val entries = loadAll().toMutableMap()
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
        writeAll(entries.values.toList())
    }

    /** Get progress for a specific anime+episode. Returns null if not found. */
    fun get(animeId: String, episodeId: String): Entry? {
        val k = key(animeId, episodeId)
        return loadAll()[k]
    }

    /** Get all progress entries for a specific anime (by animeId). */
    fun getForAnime(animeId: String): Map<Int, Entry> {
        val lower = animeId.lowercase()
        return loadAll().values
            .filter { it.animeId.lowercase() == lower }
            .mapNotNull { entry ->
                val epNum = entry.episodeId.removePrefix("ep-").toIntOrNull()
                if (epNum != null) epNum to entry else null
            }
            .toMap()
    }

    /** Remove a specific entry after successful server sync. */
    fun remove(animeId: String, episodeId: String) {
        val entries = loadAll().toMutableMap()
        entries.remove(key(animeId, episodeId))
        writeAll(entries.values.toList())
    }

    /** All entries still pending sync. */
    fun allPending(): List<Entry> = loadAll().values.toList()

    /** Clear all local progress (e.g. after full sync). */
    fun clear() {
        writeAll(emptyList())
    }

    // ---- internal ----

    private fun loadAll(): Map<String, Entry> {
        return try {
            if (!KmpFileSystem.exists(persistenceFile)) return emptyMap()
            val content: String = KmpFileSystem.source(persistenceFile).buffer().use { it.readUtf8() }
            val list = json.decodeFromString<List<Entry>>(content)
            list.associateBy { key(it.animeId, it.episodeId) }
        } catch (e: Exception) {
            println("[LocalProgressStore] load error: ${e.message}")
            emptyMap()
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
