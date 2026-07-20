package com.r3ap3redit.anisurgex.data.services

import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okio.buffer
import okio.use
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.platform.KmpFileSystem
import com.r3ap3redit.anisurgex.utils.getCacheDirectory

/** In-memory + disk cache for animated shop/chat frame bytes (APNG served as PNG). */
object AnimatedFrameBytesCache {
    // Keep raw compressed bytes tiny — decoded APNG frames cost much more and OOM'd 512MB heaps.
    private const val MAX_MEMORY_ENTRIES = 6
    private const val MAX_MEMORY_BYTES = 2 * 1024 * 1024L // ~2MB compressed total in RAM
    private val MAX_SINGLE_BYTES = com.r3ap3redit.anisurgex.utils.CappedByteRead.MAX_ANIMATED_FRAME_BYTES
    /** Shop catalog item ids only (UUID). Not chat `{userId}-ring` keys. */
    private val SHOP_ITEM_ID = Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")
    @Volatile private var memoryBytes: Long = 0L

    private val memoryLock = Any()
    private val memory = object : LinkedHashMap<String, ByteArray>(MAX_MEMORY_ENTRIES + 1, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ByteArray>?): Boolean {
            if (size > MAX_MEMORY_ENTRIES) return true
            // Also evict if over byte budget (checked on put)
            return false
        }
    }
    private val loadLocks = mutableMapOf<String, Mutex>()
    private val loadLocksGuard = Mutex()

    private fun framesDir(): String = "${getCacheDirectory()}/animated-frames"

    private fun diskPath(url: String): String {
        val safe = url.hashCode().toUInt().toString(16)
        return "${framesDir()}/$safe.apng"
    }

    fun peekMemory(url: String): ByteArray? = synchronized(memoryLock) { memory[url] }

    private fun putMemory(url: String, bytes: ByteArray) {
        if (bytes.isEmpty()) return
        // Oversized frames stay on disk only — never pin multi‑MB APNGs in the LRU.
        if (bytes.size > MAX_SINGLE_BYTES) return
        synchronized(memoryLock) {
            val existing = memory[url]
            if (existing != null) {
                memoryBytes -= existing.size
            }
            memory[url] = bytes
            memoryBytes += bytes.size
            evictWhileOverLimitLocked()
        }
    }

    private fun evictWhileOverLimitLocked() {
        // Access-order map: oldest are first in iteration
        val it = memory.entries.iterator()
        while ((memory.size > MAX_MEMORY_ENTRIES || memoryBytes > MAX_MEMORY_BYTES) && it.hasNext()) {
            val e = it.next()
            memoryBytes -= e.value.size
            it.remove()
        }
        if (memoryBytes < 0) memoryBytes = 0
    }

    fun clearMemory() {
        synchronized(memoryLock) {
            memory.clear()
            memoryBytes = 0
        }
    }

    private fun readFile(path: String): ByteArray? {
        if (!KmpFileSystem.exists(path)) return null
        return runCatching {
            KmpFileSystem.source(path).buffer().use { it.readByteArray() }
        }.getOrNull()?.takeIf { it.isNotEmpty() }
    }

    private fun readDisk(url: String): ByteArray? = readFile(diskPath(url))

    private fun writeDisk(url: String, bytes: ByteArray) {
        val base = framesDir()
        if (!KmpFileSystem.exists(base)) {
            KmpFileSystem.createDirectories(base, mustCreate = true)
        }
        KmpFileSystem.write(diskPath(url), bytes)
    }

    private suspend fun lockFor(url: String): Mutex =
        loadLocksGuard.withLock {
            loadLocks.getOrPut(url) { Mutex() }
        }

    /**
     * ShopFrameCache is only safe for stable catalog item ids (UUIDs).
     * Chat used to pass `{userId}-ring` which froze the first frame after equip swaps.
     */
    private fun isStableShopItemId(itemId: String?): String? {
        val id = itemId?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return if (SHOP_ITEM_ID.matches(id)) id else null
    }

    suspend fun load(url: String, itemId: String? = null): ByteArray? {
        peekMemory(url)?.let { return it }

        isStableShopItemId(itemId)?.let { id ->
            ShopFrameCache.localPathIfExists(id)?.let { path ->
                readFile(path)?.let { bytes ->
                    putMemory(url, bytes)
                    return bytes
                }
            }
        }

        readDisk(url)?.let { bytes ->
            putMemory(url, bytes)
            return bytes
        }

        return lockFor(url).withLock {
            peekMemory(url)?.let { return@withLock it }
            readDisk(url)?.let { bytes ->
                putMemory(url, bytes)
                return@withLock bytes
            }

            val downloaded = withContext(Dispatchers.IO) {
                runCatching {
                    AppComponent.httpClient.get(url).body<ByteArray>()
                }.getOrNull()?.takeIf { it.isNotEmpty() }
            } ?: return@withLock null

            // Reject absurd payloads (corrupt / wrong content) so one download cannot OOM.
            if (downloaded.size > MAX_SINGLE_BYTES * 3) {
                return@withLock null
            }

            putMemory(url, downloaded)
            withContext(Dispatchers.IO) {
                writeDisk(url, downloaded)
                isStableShopItemId(itemId)?.let { ShopFrameCache.save(it, downloaded) }
            }
            downloaded
        }
    }

    suspend fun store(url: String, bytes: ByteArray, itemId: String? = null) {
        if (bytes.isEmpty()) return
        if (bytes.size > MAX_SINGLE_BYTES * 3) return
        putMemory(url, bytes)
        withContext(Dispatchers.IO) {
            writeDisk(url, bytes)
            isStableShopItemId(itemId)?.let { ShopFrameCache.save(it, bytes) }
        }
    }

    suspend fun prefetch(urls: List<String>, concurrency: Int = 2) {
        prefetchEntries(
            urls.map { url -> url to null },
            concurrency = concurrency,
        )
    }

    /**
     * Prefetch for UI that will be shown soon (chat, comments, equipped). Warms memory LRU.
     * Cap pending work so bulk chat lists cannot fan out dozens of concurrent downloads.
     */
    suspend fun prefetchEntries(
        entries: List<Pair<String, String?>>,
        concurrency: Int = 2,
    ) {
        val pending = entries
            .mapNotNull { (rawUrl, itemId) ->
                val url = rawUrl.trim()
                if (url.isEmpty()) null else url to itemId
            }
            .distinctBy { it.first }
            .filter { (url, _) -> peekMemory(url) == null && readDisk(url) == null }
            .take(12) // hard cap per batch
        if (pending.isEmpty()) return

        coroutineScope {
            val gate = Semaphore(concurrency.coerceIn(1, 3))
            pending.map { (url, itemId) ->
                async {
                    gate.withPermit { load(url, itemId = itemId) }
                }
            }.awaitAll()
        }
    }

    /**
     * Warm only disk cache for bulk catalogs (shop store grid). Does not bloat memory LRU.
     * Displayed items will promote to memory via normal load() when rendered.
     */
    suspend fun warmDiskOnly(entries: List<Pair<String, String?>>, concurrency: Int = 2) {
        val pending = entries
            .mapNotNull { (rawUrl, itemId) ->
                val url = rawUrl.trim()
                if (url.isEmpty()) null else url to itemId
            }
            .distinctBy { it.first }
            .filter { (url, _) -> readDisk(url) == null }
            .take(40)
        if (pending.isEmpty()) return

        coroutineScope {
            val gate = Semaphore(concurrency.coerceIn(1, 2))
            pending.map { (url, itemId) ->
                async {
                    gate.withPermit {
                        lockFor(url).withLock {
                            if (readDisk(url) != null) return@withLock
                            val downloaded = withContext(Dispatchers.IO) {
                                runCatching {
                                    AppComponent.httpClient.get(url).body<ByteArray>()
                                }.getOrNull()?.takeIf { it.isNotEmpty() && it.size <= MAX_SINGLE_BYTES * 3 }
                            } ?: return@withLock
                            withContext(Dispatchers.IO) {
                                writeDisk(url, downloaded)
                                isStableShopItemId(itemId)?.let { ShopFrameCache.save(it, downloaded) }
                            }
                            // Intentionally NOT putMemory — only promote on actual UI use
                        }
                    }
                }
            }.awaitAll()
        }
    }

    /** Called from low-memory callbacks to release decoded-frame byte buffers. */
    fun onLowMemory() {
        clearMemory()
    }
}
