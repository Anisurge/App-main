package com.r3ap3redit.anisurgex.utils

import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readAvailable
import kotlinx.coroutines.yield
import okio.Buffer

/** The response is larger than the caller allows (e.g. a video file where a playlist was expected). */
class ResponseTooLargeException(message: String) : IllegalStateException(message)

/** The response is binary media or otherwise not the text the caller expected. */
class UnexpectedResponseBodyException(message: String) : IllegalStateException(message)

/**
 * Reads small text bodies (HLS playlists, probe responses) without ever buffering an unbounded
 * response. A mislabelled CDN that returns a whole video file for an `.m3u8` URL used to be
 * decoded into one huge String by `bodyAsText()` and crashed the app (ANISURGE-APP-28).
 */
object BoundedHttpText {
    const val DEFAULT_MAX_BYTES: Long = 2L * 1024 * 1024
    private const val CHUNK_SIZE = 16 * 1024
    private const val SNIFF_BYTES = 1024

    /** HLS MIME types; some of them live under `audio/`. */
    private val playlistContentTypes = setOf(
        "application/vnd.apple.mpegurl",
        "application/x-mpegurl",
        "audio/mpegurl",
        "audio/x-mpegurl",
    )

    /** True for Content-Types that are clearly audio/video payloads rather than playlist text. */
    fun isBinaryMediaContentType(contentType: String?): Boolean {
        val type = contentType?.substringBefore(';')?.trim()?.lowercase().orEmpty()
        if (type.isEmpty() || type in playlistContentTypes) return false
        return type.startsWith("video/") || type.startsWith("audio/")
    }

    /**
     * Playlists and probe responses are plain text: any C0 control byte other than tab, LF,
     * FF or CR means binary (TS sync packets, PNG/MKV signatures, MP4 box sizes all hit this).
     */
    fun looksBinary(bytes: ByteArray, size: Int = bytes.size): Boolean {
        val end = minOf(size, bytes.size)
        for (i in 0 until end) {
            val b = bytes[i].toInt() and 0xFF
            if (b == 0x7F) return true
            if (b < 0x20 && b != 0x09 && b != 0x0A && b != 0x0C && b != 0x0D) return true
        }
        return false
    }

    /** True when [text] starts with `#EXTM3U` after an optional UTF-8 BOM and leading whitespace. */
    fun startsWithExtM3u(text: String): Boolean =
        text.removePrefix("\uFEFF").trimStart().startsWith("#EXTM3U", ignoreCase = true)

    suspend fun read(
        channel: ByteReadChannel,
        contentLength: Long?,
        contentType: String?,
        maxBytes: Long = DEFAULT_MAX_BYTES,
        requireExtM3u: Boolean = false,
    ): String {
        if (contentLength != null && contentLength > maxBytes) {
            throw ResponseTooLargeException("response is $contentLength bytes (limit $maxBytes)")
        }
        if (isBinaryMediaContentType(contentType)) {
            throw UnexpectedResponseBodyException("unexpected media Content-Type: $contentType")
        }
        val out = Buffer()
        val chunk = ByteArray(CHUNK_SIZE)
        val sniff = ByteArray(SNIFF_BYTES)
        var sniffed = 0
        var sniffChecked = false
        while (true) {
            val read = channel.readAvailable(chunk, 0, chunk.size)
            if (read == -1) break
            if (read == 0) {
                yield()
                continue
            }
            if (out.size + read > maxBytes) {
                throw ResponseTooLargeException("response exceeded $maxBytes bytes")
            }
            if (!sniffChecked) {
                val take = minOf(read, SNIFF_BYTES - sniffed)
                chunk.copyInto(sniff, sniffed, 0, take)
                sniffed += take
                if (sniffed >= SNIFF_BYTES) {
                    checkPrefix(sniff, sniffed, requireExtM3u)
                    sniffChecked = true
                }
            }
            out.write(chunk, 0, read)
        }
        if (!sniffChecked) checkPrefix(sniff, sniffed, requireExtM3u)
        return out.readUtf8()
    }

    private fun checkPrefix(prefix: ByteArray, size: Int, requireExtM3u: Boolean) {
        if (looksBinary(prefix, size)) {
            throw UnexpectedResponseBodyException("response body is binary, expected text")
        }
        if (requireExtM3u && !startsWithExtM3u(prefix.decodeToString(0, size))) {
            throw UnexpectedResponseBodyException("response is not an HLS playlist (#EXTM3U missing)")
        }
    }
}

/**
 * Bounded replacement for [io.ktor.client.statement.bodyAsText] for playlists and probes:
 * rejects bodies larger than [maxBytes] (Content-Length up front, then while streaming in
 * 16 KB chunks), media Content-Types and binary payloads. With [requireExtM3u] the body must
 * also start with `#EXTM3U` (leave it off for flixcloud's base64-masked playlists).
 */
suspend fun HttpResponse.readBoundedText(
    maxBytes: Long = BoundedHttpText.DEFAULT_MAX_BYTES,
    requireExtM3u: Boolean = false,
): String = BoundedHttpText.read(
    channel = bodyAsChannel(),
    contentLength = headers["Content-Length"]?.toLongOrNull(),
    contentType = headers["Content-Type"],
    maxBytes = maxBytes,
    requireExtM3u = requireExtM3u,
)
