package com.r3ap3redit.anisurgex.utils

import com.r3ap3redit.anisurgex.data.models.ReelItem
import com.r3ap3redit.anisurgex.platform.KmpFileSystem
import io.ktor.client.HttpClient
import io.ktor.client.plugins.timeout
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.HttpHeaders
import io.ktor.utils.io.readAvailable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okio.buffer
import okio.use

/**
 * Streams a reel's MP4 to a temp file, then publishes it into the platform
 * `Downloads/miz-reels` folder. Reel URLs are direct CDN MP4s, so there is no
 * HLS handling here — the segment machinery lives in [DownloadManager].
 */
object ReelDownloads {
    private const val READ_CHUNK = 256 * 1024

    suspend fun downloadReel(
        item: ReelItem,
        httpClient: HttpClient,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit = { _, _ -> },
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(item.videoUrl.isNotBlank()) { "Reel has no video URL" }
            val fileName = reelFileName(item)
            val tempPath = "${getCacheDirectory()}/reel_dl_${item.shortcode}.mp4"

            var written = 0L
            var total = 0L
            httpClient.prepareGet(item.videoUrl) {
                // No hard request deadline (large files on slow links); fail only when the
                // connection stops producing bytes.
                timeout { socketTimeoutMillis = 60_000 }
            }.execute { response ->
                total = response.headers[HttpHeaders.ContentLength]?.toLongOrNull() ?: 0L
                val channel = response.bodyAsChannel()
                val buffer = ByteArray(READ_CHUNK)
                KmpFileSystem.sink(tempPath).buffer().use { sink ->
                    while (true) {
                        val read = channel.readAvailable(buffer)
                        if (read == -1) break
                        if (read == 0) continue
                        sink.write(buffer, offset = 0, byteCount = read)
                        written += read
                        onProgress(written, total)
                    }
                    sink.flush()
                }
            }

            if (written <= 0L) error("Empty download")
            val savedPath = saveReelVideo(tempPath, fileName) ?: error("Could not save to Downloads")
            runCatching { KmpFileSystem.delete(tempPath) }
            savedPath
        }
    }

    /** `<sanitized caption>_<shortcode>.mp4` — caption is the friendliest name a user will recognize. */
    fun reelFileName(item: ReelItem): String {
        val base = item.caption.ifBlank { item.title }
            .ifBlank { item.handle }
            .ifBlank { "reel" }
        val safe = MediaPaths.sanitizeDownloadFileName(base, "reel")
            .replace(Regex("\\s+"), "_")
            .take(40)
            .trim('_', '.', ' ')
            .ifBlank { "reel" }
        return "${safe}_${item.shortcode}.mp4"
    }
}
