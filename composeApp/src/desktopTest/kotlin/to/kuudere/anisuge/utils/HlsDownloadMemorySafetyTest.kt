package com.r3ap3redit.anisurgex.utils

import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.runBlocking
import okio.Buffer
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HlsDownloadMemorySafetyTest {

    // --- readBoundedText (ANISURGE-APP-28) ---

    private fun readText(
        body: ByteArray,
        contentLength: Long? = null,
        contentType: String? = null,
        maxBytes: Long = BoundedHttpText.DEFAULT_MAX_BYTES,
        requireExtM3u: Boolean = false,
    ): String = runBlocking {
        BoundedHttpText.read(ByteReadChannel(body), contentLength, contentType, maxBytes, requireExtM3u)
    }

    @Test fun readsSmallPlaylist() {
        val playlist = "#EXTM3U\n#EXT-X-VERSION:3\n#EXTINF:4,\nseg0.ts\n"
        assertEquals(playlist, readText(playlist.encodeToByteArray(), contentType = "application/vnd.apple.mpegurl"))
    }

    @Test fun acceptsHlsMimeTypesUnderAudio() {
        val playlist = "#EXTM3U\n"
        assertEquals(playlist, readText(playlist.encodeToByteArray(), contentType = "audio/x-mpegurl"))
        assertEquals(playlist, readText(playlist.encodeToByteArray(), contentType = "application/octet-stream"))
    }

    @Test fun rejectsOversizedContentLengthUpFront() {
        assertFailsWith<ResponseTooLargeException> {
            readText("#EXTM3U\n".encodeToByteArray(), contentLength = 134L * 1024 * 1024)
        }
    }

    @Test fun rejectsBodyThatGrowsPastLimitWithoutContentLength() {
        val big = ByteArray(64 * 1024) { 'a'.code.toByte() }
        assertFailsWith<ResponseTooLargeException> { readText(big, maxBytes = 20_000) }
    }

    @Test fun rejectsVideoContentTypes() {
        listOf("video/mp4", "video/mp2t", "video/webm; charset=binary", "video/x-matroska").forEach { type ->
            assertFailsWith<UnexpectedResponseBodyException> {
                readText("#EXTM3U\n".encodeToByteArray(), contentType = type)
            }
        }
    }

    @Test fun rejectsBinaryBodyBehindMislabelledContentType() {
        val ts = ByteArray(188 * 4).also { bytes -> for (i in bytes.indices step 188) bytes[i] = 0x47 }
        assertFailsWith<UnexpectedResponseBodyException> { readText(ts, contentType = "application/vnd.apple.mpegurl") }
    }

    @Test fun requireExtM3uToleratesBomAndWhitespace() {
        val text = "\uFEFF  \n#EXTM3U\nseg.ts\n"
        assertEquals(text, readText(text.encodeToByteArray(), requireExtM3u = true))
        assertFailsWith<UnexpectedResponseBodyException> {
            readText("<html>403</html>".encodeToByteArray(), requireExtM3u = true)
        }
    }

    @Test fun maskedBase64PlaylistPassesWithoutRequireExtM3u() {
        val masked = "U2FtcGxlTWFza2VkUGxheWxpc3Q="
        assertEquals(masked, readText(masked.encodeToByteArray()))
    }

    // --- #EXT-X-BYTERANGE parsing ---

    @Test fun parsesByteRangesWithExplicitAndImplicitOffsets() {
        val playlist = """
            #EXTM3U
            #EXT-X-MAP:URI="init.mp4",BYTERANGE="720@0"
            #EXTINF:4,
            #EXT-X-BYTERANGE:1000@720
            media.mp4
            #EXTINF:4,
            #EXT-X-BYTERANGE:500
            media.mp4
            #EXTINF:4,
            #EXT-X-BYTERANGE:300
            other.mp4
            #EXTINF:4,
            plain.ts
        """.trimIndent()
        val segments = HlsSegmentParser.parse("https://cdn.example/v/index.m3u8", playlist)
        assertEquals(
            listOf(
                HlsSegmentRef("https://cdn.example/v/init.mp4", HlsByteRange(0, 720)),
                HlsSegmentRef("https://cdn.example/v/media.mp4", HlsByteRange(720, 1000)),
                HlsSegmentRef("https://cdn.example/v/media.mp4", HlsByteRange(1720, 500)),
                // Implicit offset only chains on the same URI.
                HlsSegmentRef("https://cdn.example/v/other.mp4", HlsByteRange(0, 300)),
                HlsSegmentRef("https://cdn.example/v/plain.ts", null),
            ),
            segments,
        )
        assertEquals("bytes=720-1719", segments[1].byteRange!!.rangeHeader())
    }

    @Test fun rejectsMalformedByteRange() {
        assertNull(HlsSegmentParser.parseByteRangeSpec("abc", null))
        assertNull(HlsSegmentParser.parseByteRangeSpec("0@10", null))
        assertEquals(HlsByteRange(10, 5), HlsSegmentParser.parseByteRangeSpec(" 5@10 ", null))
    }

    // --- streaming PNG/TS wrapper strip (ANISURGE-APP-29) ---

    private fun pngChunk(type: String, data: ByteArray): ByteArray {
        val len = data.size
        return byteArrayOf((len ushr 24).toByte(), (len ushr 16).toByte(), (len ushr 8).toByte(), len.toByte()) +
            type.encodeToByteArray() + data + ByteArray(4)
    }

    private fun disguisedSegment(): ByteArray {
        val signature = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
        val png = signature + pngChunk("IHDR", ByteArray(13)) + pngChunk("IDAT", ByteArray(5000) { 7 }) +
            pngChunk("IEND", ByteArray(0))
        // Fake 0x47 + padding, then real 188-byte-aligned TS.
        val junk = byteArrayOf(0x47) + ByteArray(10) { 0xFF.toByte() }
        val ts = ByteArray(188 * 20) { (it % 251).toByte() }.also { bytes ->
            for (i in bytes.indices step 188) bytes[i] = 0x47
        }
        return png + junk + ts
    }

    private fun streamStrip(raw: ByteArray, chunkSize: Int): ByteArray {
        val stripper = HlsPngTsStrip.StreamingPngTsStripper()
        val out = Buffer()
        val sink: (ByteArray, Int, Int) -> Unit = { bytes, offset, length -> out.write(bytes, offset, length) }
        var pos = 0
        while (pos < raw.size) {
            val len = minOf(chunkSize, raw.size - pos)
            stripper.write(raw.copyOfRange(pos, pos + len), 0, len, sink)
            pos += len
        }
        stripper.finish(sink)
        return out.readByteArray()
    }

    @Test fun streamingStripMatchesFullBufferStrip() {
        val raw = disguisedSegment()
        val expected = HlsPngTsStrip.stripPngTsWrapper(raw)
        assertTrue(expected.size < raw.size && expected[0] == 0x47.toByte() && expected[188] == 0x47.toByte())
        listOf(1, 7, 188, 4096, 64 * 1024).forEach { chunk ->
            assertContentEquals(expected, streamStrip(raw, chunk), "chunk=$chunk")
        }
    }

    @Test fun streamingStripPassesPlainTsAndShortBodiesThrough() {
        val ts = ByteArray(188 * 3).also { bytes -> for (i in bytes.indices step 188) bytes[i] = 0x47 }
        assertContentEquals(ts, streamStrip(ts, 50))
        val tiny = byteArrayOf(0x89.toByte(), 0x50, 0x4E)
        assertContentEquals(HlsPngTsStrip.stripPngTsWrapper(tiny), streamStrip(tiny, 1))
    }

    @Test fun segmentStreamerAppliesSkipAndLimitBeforeStripping() = runBlocking {
        val segment = disguisedSegment()
        val prefix = ByteArray(1234) { 1 }
        val whole = prefix + segment + ByteArray(999) { 2 }
        val out = Buffer()
        val written = HlsSegmentStreamer.copy(
            channel = ByteReadChannel(whole),
            skipBytes = prefix.size.toLong(),
            limitBytes = segment.size.toLong(),
        ) { bytes, offset, length -> out.write(bytes, offset, length) }
        val expected = HlsPngTsStrip.stripPngTsWrapper(segment)
        assertEquals(expected.size.toLong(), written)
        assertContentEquals(expected, out.readByteArray())
    }
}
