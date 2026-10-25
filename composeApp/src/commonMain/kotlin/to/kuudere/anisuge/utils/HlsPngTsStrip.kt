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
        if (host.contains("ibyteimg.com") || host.contains("byteimg.com") || host.contains("ipstatp.com") ||
            host.contains("nukitashi.top") || host.contains("vivibebe.site") || host.contains("krussdomi.com") ||
            host.contains("4spromax.com") || host.contains("animeapps.top") || host.contains("senshi.live") ||
            host.contains("ninstream") ||
            host.contains("tiktokcdn") || host.contains("byteoversea") || host.contains("ibytedtos") ||
            host.contains("bytegecko") || host.contains("toutiaovod") || host.contains("snssdk.com")
        ) {
            return true
        }
        // MegaPlay/mewstream now serves ByteDance VOD objects (`~tplv-…-origin.image`).
        // Hostnames rotate; the path is the stable signal. Treat as PNG-wrapped MPEG-TS
        // so LocalStreamProxy strips + forces video/mp2t (downloads already sniff PNG bytes).
        return isBytedanceImageSegment(url)
    }

    /** ByteDance/TikTok VOD objects used as HLS segments (`…~tplv-d5opwmad15-…-origin.image`). */
    fun isBytedanceImageSegment(url: String): Boolean {
        val path = url.substringBefore('#').substringBefore('?').lowercase()
        return path.contains("~tplv-") || path.endsWith(".image") || path.contains("-origin.image")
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

    /**
     * anikoto-m3 / aniko-sc master playlists (mewstream). Segments usually live on a separate
     * obfuscated host (lookaround.click) with fake extensions (.jpg/.html/.js/…) but raw MPEG-TS.
     */
    fun isMewstreamHlsHost(url: String): Boolean {
        val host = urlHost(url)
        return host.contains("mewstream.buzz") || host.contains("mewstream.")
    }

    /** Segment CDN for mewstream-family masters — ignores HTTP Range and lies about Content-Type. */
    fun isLookaroundSegmentHost(url: String): Boolean {
        val host = urlHost(url)
        return host.contains("lookaround.click") || host.contains("lookaround.")
    }

    /**
     * Fake static-asset extensions used by mewstream segment CDNs for raw MPEG-TS payloads.
     * Real images/scripts on other hosts are not matched unless the host is also known.
     */
    fun isObfuscatedTsSegmentUrl(url: String): Boolean {
        if (!isLookaroundSegmentHost(url) && !isMewstreamHlsHost(url) && !isDisguisedTsCdnHost(url)) {
            val lower = url.substringBefore('#').substringBefore('?').lowercase()
            val isKnownMediaExt = lower.endsWith(".m3u8") || lower.endsWith(".mp4") || lower.endsWith(".mkv") ||
                lower.endsWith(".vtt") || lower.endsWith(".webm") || lower.endsWith(".ts")
            if (isKnownMediaExt) return false
        }
        return hasObfuscatedSegmentExtension(url)
    }

    /** Rotating segment CDNs may not have a recognizable hostname; the fake extension remains. */
    fun isLikelyObfuscatedTsSegmentUrl(url: String): Boolean {
        return isObfuscatedTsSegmentUrl(url) || hasObfuscatedSegmentExtension(url)
    }

    private fun hasObfuscatedSegmentExtension(url: String): Boolean {
        val path = url.substringBefore('#').substringBefore('?').lowercase()
        return path.endsWith(".jpg") || path.endsWith(".jpeg") || path.endsWith(".png") ||
            path.endsWith(".webp") || path.endsWith(".gif") || path.endsWith(".ico") ||
            path.endsWith(".html") || path.endsWith(".htm") || path.endsWith(".js") ||
            path.endsWith(".css") || path.endsWith(".txt") || path.endsWith(".svg") ||
            path.endsWith(".image")
    }

    /**
     * Upstream must not receive Range: these CDNs return a full body with 200 while advertising
     * Accept-Ranges, which corrupts live demux when the player expected a partial response.
     * Fetch whole payload and slice client-side in LocalStreamProxy instead.
     */
    fun needsFullSegmentFetch(url: String): Boolean {
        return isDisguisedTsCdnHost(url) ||
            isLookaroundSegmentHost(url) ||
            isObfuscatedTsSegmentUrl(url)
    }

    fun isAnikotoFamilyServer(apiServer: String?): Boolean {
        val id = apiServer.orEmpty()
        if (id.equals("anikoto-m3", ignoreCase = true) ||
            id.equals("aniko-sc", ignoreCase = true)
        ) {
            return true
        }
        // Anokoto pack (`ext:ANISURGE:anokoto` / `-dub`) uses same MegaPlay CDN.
        if (id.startsWith("ext:", ignoreCase = true) &&
            id.contains("anokoto", ignoreCase = true)
        ) {
            return true
        }
        return false
    }

    /**
     * Native in-app scraper servers that stream from PNG+TS CDNs (vivibebe.site, etc.).
     * These servers use AnimeKaiProvider / AllAnimeProvider / KickAssAnimeProvider internally.
     * On Android, MediaCodec (hwdec=auto) often fails to decode the stripped MPEG-TS segments;
     * force software decode (hwdec=no) the same way we do for anikoto-m3/aniko-sc.
     *
     * Covers: animekai, bonk, moo, kiwi, pewe (→ AnimeKaiProvider)
     *         ally (→ AllAnimeProvider), kaa (→ KickAssAnimeProvider)
     *         bee (→ SenshiProvider), anibd (→ AniBdProvider)
     *         and the direct "allanime" / "kickassanime" / "senshi" / "anibd" server IDs.
     */
    fun isNativeProviderServer(apiServer: String?): Boolean {
        val id = apiServer.orEmpty().lowercase().removeSuffix("-dub").removeSuffix(":dub")
        return id in setOf(
            "animekai", "bonk", "moo", "kiwi", "pewe",
            "ally", "allanime",
            "kaa", "kickassanime",
            "bee", "senshi",
            "anibd",
        )
    }

    /** Proxied AES HLS (Anikage): Media3 export via local header proxy, not raw segment concat. */
    fun prefersRemoteHlsExport(apiServer: String?, masterUrl: String?): Boolean {
        if (apiServer.equals("anikage", ignoreCase = true)) return true
        if (masterUrl != null && isAnikageHlsHost(masterUrl)) return true
        return false
    }

    /** Anitaku / vibeplayer / mewstream HLS: download segments locally and remux; skip Media3 remote playlist export. */
    fun prefersLocalSegmentMux(
        masterUrl: String?,
        segmentUrls: List<String> = emptyList(),
        apiServer: String? = null,
    ): Boolean {
        if (apiServer.equals("anitaku", ignoreCase = true)) return true
        if (isAnikotoFamilyServer(apiServer)) return true
        if (isNativeProviderServer(apiServer)) return true
        if (masterUrl != null && isVibeplayerHlsHost(masterUrl)) return true
        if (masterUrl != null && isMewstreamHlsHost(masterUrl)) return true
        if (prefersRemoteHlsExport(apiServer, masterUrl)) return false
        return segmentUrls.any {
            isDisguisedTsCdnHost(it) || isLookaroundSegmentHost(it) || isObfuscatedTsSegmentUrl(it)
        }
    }

    /**
     * Zen/flix (`/_v7/<video_id>/seg-*`) disguises segments under a static-asset extension so the
     * CDN caches them. The origin maps the extension straight back to `.ts`, but image-typed
     * responses (`.png`/`.webp`) come back through the CDN edge XOR-masked behind a fake image
     * magic header — a 16-byte HMAC-derived key the client cannot reproduce. Requesting the same
     * segment as `.ts` returns the untouched MPEG-TS, so undo the disguise before fetching.
     *
     * Only `seg-*` files under `/_v7/` are touched; playlists and every other CDN are left alone.
     *
     * EXCEPTION — playlists that declare `#EXT-X-KEY:METHOD=AES-128` (fetch9.flixcloud.cc): there
     * the image-typed response IS the AES ciphertext the declared key expects, while `.ts` serves
     * plain MPEG-TS. Rewriting to `.ts` would make the player decrypt already-plain data and the
     * stream dies at the first segment. Callers must skip this rewrite for encrypted playlists.
     */
    fun zenDisguisedSegmentToTs(url: String): String {
        val path = url.substringBefore('?').substringBefore('#')
        if (!path.contains("/_v7/")) return url
        val name = path.substringAfterLast('/')
        if (!name.startsWith("seg-")) return url
        val ext = name.substringAfterLast('.', "")
        if (ext.isEmpty() || ext.equals("ts", ignoreCase = true)) return url
        if (ext.lowercase() !in DISGUISE_EXTENSIONS) return url
        val fixedPath = path.removeSuffix(".$ext") + ".ts"
        return fixedPath + url.removePrefix(path)
    }

    private val DISGUISE_EXTENSIONS = setOf(
        // Legacy web extensions (Python origin) — these are the ones the CDN edge mangles.
        "png", "webp", "ico", "html", "css", "js", "txt",
        // Current font extensions (Go origin, getCacheableExtension).
        "woff", "woff2", "ttf", "otf", "eot",
    )

    /**
     * flixcloud serves some playlists (audio sub-playlists always; everything when the master
     * token came from the /e/ embed flow) as base64 of a repeating-key-XOR mask. Their patched
     * hls.js derives the 32-byte key from the WASM payload on the embed page — `WebAssembly`
     * export `_c()` returns a pointer to it, and `_s()` does NOT influence it, so the key is
     * constant. Reverse-engineered from `artplayer-new/hls.js` playlist loader + `/e/` page.
     */
    private val FLIX_PLAYLIST_XOR_KEY = intArrayOf(
        0xf5, 0x3c, 0x89, 0x9a, 0x9f, 0x60, 0x20, 0x2f, 0xc4, 0x7f, 0x07, 0xbf, 0x45, 0xe1, 0xfe, 0x01,
        0x8a, 0x66, 0x14, 0x46, 0xf8, 0xc1, 0xf3, 0x1e, 0x11, 0x41, 0xf6, 0x84, 0x19, 0x75, 0x76, 0x38,
    )

    /**
     * If [body] is a flixcloud XOR-masked playlist (base64 that does not start with #EXTM3U),
     * decode it to the plain playlist text; null when it is not a masked playlist or the key
     * no longer matches (decode result is not an m3u8).
     */
    fun flixMaskedPlaylistToPlain(body: String): String? {
        val trimmed = body.trim()
        if (trimmed.startsWith("#EXTM3U", ignoreCase = true) || trimmed.length < 24) return null
        val masked = decodeBase64(trimmed)
        if (masked.isEmpty()) return null
        val key = FLIX_PLAYLIST_XOR_KEY
        for (i in masked.indices) {
            masked[i] = (masked[i].toInt() xor key[i % key.size]).toByte()
        }
        val plain = masked.decodeToString()
        return if (plain.trimStart().startsWith("#EXTM3U", ignoreCase = true)) plain else null
    }

    /** Minimal standard-alphabet base64 decoder (empty result on any invalid input). */
    private fun decodeBase64(s: String): ByteArray {
        val out = ByteArray(s.length / 4 * 3 + 3)
        var buf = 0
        var bits = 0
        var o = 0
        for (c in s) {
            if (c == '=' || c == '\n' || c == '\r') continue
            val v = when (c) {
                in 'A'..'Z' -> c - 'A'
                in 'a'..'z' -> c - 'a' + 26
                in '0'..'9' -> c - '0' + 52
                '+' -> 62
                '/' -> 63
                '-' -> 62
                '_' -> 63
                else -> return ByteArray(0)
            }
            buf = (buf shl 6) or v
            bits += 6
            if (bits >= 8) {
                bits -= 8
                out[o++] = ((buf shr bits) and 0xff).toByte()
            }
        }
        return if (o == out.size) out else out.copyOf(o)
    }

    private fun urlHost(url: String): String =
        url.substringAfter("://", "").substringBefore('/').lowercase()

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

    /**
     * After the PNG IEND chunk, mewstream/ibyteimg often inserts a **fake** 0x47 byte plus
     * padding (Service01 PSI) before the real 188-byte-aligned MPEG-TS. Starting at that first
     * 0x47 mis-aligns the demuxer (video may still resync; audio can stay silent).
     *
     * Find the first offset ≥ after-IEND where at least [minPackets] consecutive TS syncs align.
     */
    fun findTsStartOffset(raw: ByteArray, size: Int, minPackets: Int = 3): Int {
        if (size < 12 || !raw.hasPngSignature()) return 0
        var pos = 8
        var afterIend = -1
        while (pos + 12 <= size) {
            val chunkLen = readUInt32Be(raw, pos)
            if (chunkLen < 0 || pos + 12L + chunkLen > size) return 0
            val chunkType = raw.decodeToString(pos + 4, pos + 8)
            pos += 12 + chunkLen
            if (chunkType == "IEND") {
                afterIend = pos
                break
            }
        }
        if (afterIend < 0 || afterIend >= size) return 0
        val searchEnd = (size - 188 * minPackets).coerceAtLeast(afterIend)
        var i = afterIend
        while (i <= searchEnd) {
            if (raw[i] == 0x47.toByte() && isTsAligned(raw, i, size, minPackets)) {
                return i
            }
            i++
        }
        // Last resort: any 0x47 after IEND (legacy behaviour).
        if (afterIend < size && raw[afterIend] == 0x47.toByte()) return afterIend
        return 0
    }

    private fun isTsAligned(raw: ByteArray, offset: Int, size: Int, minPackets: Int): Boolean {
        var o = offset
        repeat(minPackets) {
            if (o >= size || raw[o] != 0x47.toByte()) return false
            o += 188
        }
        return true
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
     * Returns no entries when a variant depends on external audio in the master.
     */
    fun parseHlsVariantQualities(masterPlaylistBody: String, playlistBaseUrl: String): List<Pair<String, String>> {
        val lines = masterPlaylistBody.lineSequence().toList()
        // A variant URL alone loses the master's EXT-X-MEDIA audio renditions (Flix's
        // video.m3u8 is video-only). Keep callers on the master until quality entries
        // can carry a filtered master with its associated audio group.
        val externalAudioGroups = lines.mapNotNull { rawLine ->
            val line = rawLine.trim()
            if (!line.startsWith("#EXT-X-MEDIA:", ignoreCase = true) ||
                !Regex("""(?:[:,])\s*TYPE\s*=\s*AUDIO\s*(?:,|$)""", RegexOption.IGNORE_CASE).containsMatchIn(line) ||
                !Regex("""(?:[:,])\s*URI\s*=\s*"[^"]+"""", RegexOption.IGNORE_CASE).containsMatchIn(line)
            ) return@mapNotNull null
            Regex("""(?:[:,])\s*GROUP-ID\s*=\s*"([^"]+)"""", RegexOption.IGNORE_CASE)
                .find(line)?.groupValues?.get(1)
        }.toSet()
        if (externalAudioGroups.isNotEmpty() && lines.any { rawLine ->
                val line = rawLine.trim()
                line.startsWith("#EXT-X-STREAM-INF:", ignoreCase = true) &&
                    Regex("""(?:[:,])\s*AUDIO\s*=\s*"([^"]+)"""", RegexOption.IGNORE_CASE)
                        .find(line)?.groupValues?.get(1) in externalAudioGroups
            }
        ) return emptyList()
        val result = mutableListOf<Pair<String, String>>()
        var i = 0
        while (i < lines.size) {
            val line = lines[i].trim()
            if (line.startsWith("#EXT-X-STREAM-INF", ignoreCase = true)) {
                // Extract NAME="…" if present, else derive from RESOLUTION
                val nameMatch = """NAME\s*=\s*"([^"]+)"""".toRegex(RegexOption.IGNORE_CASE).find(line)
                // No trailing quote — RESOLUTION=1920x1080 is bare in HLS.
                val resolutionMatch =
                    """RESOLUTION\s*=\s*(\d+)x(\d+)""".toRegex(RegexOption.IGNORE_CASE).find(line)
                val qualityLabel = nameMatch?.groupValues?.getOrNull(1)?.trim()
                    ?: resolutionMatch?.let { "${it.groupValues[2]}p" }
                    ?: "?"
                // The URL is the next non-empty, non-comment line
                if (i + 1 < lines.size) {
                    val nextLine = lines[i + 1].trim()
                    if (nextLine.isNotBlank() && !nextLine.startsWith("#")) {
                        val resolved = resolvePlaylistUrl(playlistBaseUrl, nextLine)
                        // Signed masters (…/master.m3u8?token=…) must keep their signature on
                        // relative variant playlists; the resolver only rebuilds the path.
                        val masterQuery = playlistBaseUrl.substringAfter('?', "")
                        val variantUrl =
                            if (masterQuery.isNotEmpty() && !resolved.contains('?')) {
                                "$resolved?$masterQuery"
                            } else {
                                resolved
                            }
                        result.add(qualityLabel to variantUrl)
                        i++ // skip the URL line too
                    }
                }
            }
            i++
        }
        // Highest resolution first (1080p → 720p → …) for default quality pick.
        return result.sortedByDescending { (label, _) ->
            Regex("""(\d{3,4})""").find(label)?.groupValues?.get(1)?.toIntOrNull() ?: 0
        }
    }

    private fun readUInt32Be(data: ByteArray, offset: Int): Int {
        if (offset + 4 > data.size) return -1
        return ((data[offset].toInt() and 0xFF) shl 24) or
                ((data[offset + 1].toInt() and 0xFF) shl 16) or
                ((data[offset + 2].toInt() and 0xFF) shl 8) or
                (data[offset + 3].toInt() and 0xFF)
    }
}
