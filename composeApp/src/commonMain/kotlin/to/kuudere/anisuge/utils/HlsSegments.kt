package com.r3ap3redit.anisurgex.utils

import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readAvailable
import kotlinx.coroutines.yield

/** An `#EXT-X-BYTERANGE` sub-range: [length] bytes starting at [offset]. */
data class HlsByteRange(val offset: Long, val length: Long) {
    val endInclusive: Long get() = offset + length - 1

    /** HTTP Range header value (RFC 7233). */
    fun rangeHeader(): String = "bytes=$offset-$endInclusive"
}

/** One downloadable HLS resource (init section or media segment), optionally a byte range of [url]. */
data class HlsSegmentRef(val url: String, val byteRange: HlsByteRange? = null)

object HlsSegmentParser {
    private val uriAttr = Regex("URI=\"([^\"]+)\"")
    private val byteRangeAttr = Regex("BYTERANGE=\"([^\"]+)\"")

    /**
     * Parses `length[@offset]`. Without an offset the range starts right after the previous
     * sub-range of the same resource ([previousEnd] = its last byte offset + 1), per RFC 8216 4.3.2.2.
     */
    fun parseByteRangeSpec(spec: String, previousEnd: Long?): HlsByteRange? {
        val trimmed = spec.trim()
        val length = trimmed.substringBefore('@').trim().toLongOrNull() ?: return null
        if (length <= 0L) return null
        val offset = if (trimmed.contains('@')) {
            trimmed.substringAfter('@').trim().toLongOrNull() ?: return null
        } else {
            previousEnd ?: 0L
        }
        if (offset < 0L) return null
        return HlsByteRange(offset, length)
    }

    /**
     * Init sections (`#EXT-X-MAP`) first, then media segments in playlist order — same order the
     * downloader has always concatenated. Supports `#EXT-X-BYTERANGE` and MAP `BYTERANGE=`.
     */
    fun parse(playlistUrl: String, content: String): List<HlsSegmentRef> {
        val lines = content.lines()
        val initSections = mutableListOf<HlsSegmentRef>()
        val media = mutableListOf<HlsSegmentRef>()
        var pendingRange: String? = null
        var lastUrl: String? = null
        var lastEnd: Long? = null
        for (raw in lines) {
            val line = raw.trim()
            if (line.isEmpty()) continue
            if (line.startsWith("#EXT-X-MAP", ignoreCase = true)) {
                val uri = uriAttr.find(line)?.groupValues?.getOrNull(1) ?: continue
                val range = byteRangeAttr.find(line)?.groupValues?.getOrNull(1)
                    ?.let { parseByteRangeSpec(it, previousEnd = 0L) }
                initSections.add(HlsSegmentRef(HlsPngTsStrip.resolvePlaylistUrl(playlistUrl, uri), range))
                continue
            }
            if (line.startsWith("#EXT-X-BYTERANGE:", ignoreCase = true)) {
                pendingRange = line.substringAfter(':')
                continue
            }
            if (line.startsWith("#")) continue
            val url = HlsPngTsStrip.resolvePlaylistUrl(playlistUrl, line)
            val range = pendingRange?.let { spec ->
                parseByteRangeSpec(spec, previousEnd = if (url == lastUrl) lastEnd else null)
            }
            pendingRange = null
            media.add(HlsSegmentRef(url, range))
            lastUrl = url
            lastEnd = range?.let { it.offset + it.length }
        }
        return initSections + media
    }
}

object HlsSegmentStreamer {
    const val CHUNK_SIZE = 64 * 1024

    /**
     * Copies a segment body to [out] in [CHUNK_SIZE] chunks: skips [skipBytes] (a server that
     * answered a Range request with the full resource), stops after [limitBytes], and strips a
     * PNG wrapper from the head only. Returns the number of bytes passed to [out].
     */
    suspend fun copy(
        channel: ByteReadChannel,
        skipBytes: Long = 0L,
        limitBytes: Long = Long.MAX_VALUE,
        out: (ByteArray, Int, Int) -> Unit,
    ): Long {
        val stripper = HlsPngTsStrip.StreamingPngTsStripper()
        val buffer = ByteArray(CHUNK_SIZE)
        var toSkip = skipBytes
        var remaining = limitBytes
        var written = 0L
        val counted: (ByteArray, Int, Int) -> Unit = { bytes, offset, length ->
            out(bytes, offset, length)
            written += length
        }
        while (remaining > 0L) {
            val read = channel.readAvailable(buffer, 0, buffer.size)
            if (read == -1) break
            if (read == 0) {
                yield()
                continue
            }
            var offset = 0
            var length = read
            if (toSkip > 0L) {
                val skipped = minOf(toSkip, length.toLong()).toInt()
                offset += skipped
                length -= skipped
                toSkip -= skipped
            }
            if (length <= 0) continue
            if (length > remaining) length = remaining.toInt()
            remaining -= length
            stripper.write(buffer, offset, length, counted)
        }
        stripper.finish(counted)
        return written
    }
}
