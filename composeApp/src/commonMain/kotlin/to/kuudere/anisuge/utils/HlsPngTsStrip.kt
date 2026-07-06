package com.r3ap3redit.anisurgex.utils

/**
 * Vibeplayer / Anitaku CDN serves HLS segments as a tiny PNG header + MPEG-TS payload.
 * Players and muxers need the TS bytes only.
 */
object HlsPngTsStrip {
    private val PNG_SIGNATURE = byteArrayOf(
        0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
    )

    fun isDisguisedTsCdnHost(url: String): Boolean {
        val host = url.substringAfter("://", "").substringBefore('/').lowercase()
        // ipstatp.com is the same ByteDance/ImageX CDN family as ibyteimg/byteimg — it also
        // serves HLS segments as a 1x1 PNG (with a full IEND chunk) followed by raw MPEG-TS bytes.
        // Seen behind aniko-sc's nekostream.site playlists (segment/* URLs 302-redirect there).
        return host.contains("ibyteimg.com") || host.contains("byteimg.com") || host.contains("ipstatp.com")
    }

    /** aniko-sc: playlists on nekostream.site whose segments redirect to the disguised ipstatp.com CDN. */
    fun isNekostreamHlsHost(url: String): Boolean {
        val host = url.substringAfter("://", "").substringBefore('/').lowercase()
        return host.contains("nekostream.site")
    }

    fun isVibeplayerHlsHost(url: String): Boolean {
        val host = url.substringAfter("://", "").substringBefore('/').lowercase()
        return host.contains("vibeplayer.site")
    }

    fun isAnikageHlsHost(url: String): Boolean {
        val host = url.substringAfter("://", "").substringBefore('/').lowercase()
        return host.contains("anikage")
    }

    /** Proxied AES HLS (Anikage): Media3 export via local header proxy, not raw segment concat. */
    fun prefersRemoteHlsExport(apiServer: String?, masterUrl: String?): Boolean {
        if (apiServer.equals("anikage", ignoreCase = true)) return true
        if (masterUrl != null && isAnikageHlsHost(masterUrl)) return true
        return false
    }

    /** Anitaku / vibeplayer HLS: download segments locally and remux; skip Media3 remote playlist export. */
    fun prefersLocalSegmentMux(
        masterUrl: String?,
        segmentUrls: List<String> = emptyList(),
        apiServer: String? = null,
    ): Boolean {
        if (apiServer.equals("anitaku", ignoreCase = true)) return true
        if (masterUrl != null && isVibeplayerHlsHost(masterUrl)) return true
        if (prefersRemoteHlsExport(apiServer, masterUrl)) return false
        return segmentUrls.any { isDisguisedTsCdnHost(it) }
    }

    /** Resolve relative `/proxy/…` and `segment.ts` paths against the playlist URL. */
    fun resolvePlaylistUrl(playlistUrl: String, reference: String): String {
        val ref = reference.trim()
        if (ref.startsWith("http://") || ref.startsWith("https://")) return ref
        if (ref.startsWith("/")) {
            val afterScheme = playlistUrl.substringAfter("://", missingDelimiterValue = playlistUrl)
            val host = afterScheme.substringBefore('/')
            val scheme = playlistUrl.substringBefore("://", missingDelimiterValue = "https")
            return "$scheme://$host$ref"
        }
        val base = playlistUrl.substringBeforeLast("/")
        return "$base/$ref"
    }

    fun stripSegmentPayloadIfNeeded(segmentUrl: String, raw: ByteArray): ByteArray {
        if (isDisguisedTsCdnHost(segmentUrl) || raw.hasPngSignature()) {
            return stripPngTsWrapper(raw)
        }
        return raw
    }

    fun stripPngTsWrapper(raw: ByteArray): ByteArray {
        if (raw.size < 12 || !raw.hasPngSignature()) return raw
        val offset = findTsStartOffset(raw, raw.size)
        if (offset > 0) {
            return raw.copyOfRange(offset, raw.size)
        }
        return raw
    }

    fun findTsStartOffset(raw: ByteArray, size: Int): Int {
        if (size < 12 || !raw.hasPngSignature()) return 0
        var pos = 8
        while (pos + 12 <= size) {
            val chunkLen = readUInt32Be(raw, pos)
            if (chunkLen < 0 || pos + 12L + chunkLen > size) return 0
            val chunkType = raw.decodeToString(pos + 4, pos + 8)
            pos += 12 + chunkLen
            if (chunkType == "IEND") {
                if (pos >= size) return 0
                return if (pos < size && raw[pos] == 0x47.toByte()) pos else 0
            }
        }
        return 0
    }

    private fun ByteArray.hasPngSignature(): Boolean {
        if (size < PNG_SIGNATURE.size) return false
        return PNG_SIGNATURE.indices.all { this[it] == PNG_SIGNATURE[it] }
    }

    /**
     * Parse a master HLS playlist (the top-level .m3u8 that lists variant playlists)
     * and extract quality labels + URLs. E.g. lines like:
     *   #EXT-X-STREAM-INF:RESOLUTION=1920x1080,NAME="1080p"
     *   index-f1.m3u8
     * become: ("1080p" → "https://host/path/index-f1.m3u8")
     * If no NAME= is present, fall back to "RESOLUTION=Heightp".
     */
    fun parseHlsVariantQualities(masterPlaylistBody: String, playlistBaseUrl: String): List<Pair<String, String>> {
        val lines = masterPlaylistBody.lineSequence().toList()
        val result = mutableListOf<Pair<String, String>>()
        var i = 0
        while (i < lines.size) {
            val line = lines[i].trim()
            if (line.startsWith("#EXT-X-STREAM-INF", ignoreCase = true)) {
                // Extract NAME="…" if present, else derive from RESOLUTION
                val nameMatch = """NAME\s*=\s*"([^"]+)"""".toRegex(RegexOption.IGNORE_CASE).find(line)
                val resolutionMatch =
                    """RESOLUTION\s*=\s*(\d+)x(\d+)"""".toRegex(RegexOption.IGNORE_CASE).find(line)
                val qualityLabel = nameMatch?.groupValues?.getOrNull(1)?.trim()
                    ?: resolutionMatch?.let { "${it.groupValues[2]}p" }
                    ?: "?"
                // The URL is the next non-empty, non-comment line
                if (i + 1 < lines.size) {
                    val nextLine = lines[i + 1].trim()
                    if (nextLine.isNotBlank() && !nextLine.startsWith("#")) {
                        val variantUrl = resolvePlaylistUrl(playlistBaseUrl, nextLine)
                        result.add(qualityLabel to variantUrl)
                        i++ // skip the URL line too
                    }
                }
            }
            i++
        }
        return result
    }

    private fun readUInt32Be(data: ByteArray, offset: Int): Int {
        if (offset + 4 > data.size) return -1
        return ((data[offset].toInt() and 0xFF) shl 24) or
                ((data[offset + 1].toInt() and 0xFF) shl 16) or
                ((data[offset + 2].toInt() and 0xFF) shl 8) or
                (data[offset + 3].toInt() and 0xFF)
    }
}
