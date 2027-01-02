package com.r3ap3redit.anisurgex.data.services

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.head
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.services.AnisurgeApi.applyAnisurgeAuth
import com.r3ap3redit.anisurgex.data.services.AnisurgeApi.applyProjectRAuth
import com.r3ap3redit.anisurgex.data.services.DebugCaptureManager
import com.r3ap3redit.anisurgex.data.models.AnimeDetails
import com.r3ap3redit.anisurgex.utils.HlsPngTsStrip
import com.r3ap3redit.anisurgex.utils.readBoundedText
import com.r3ap3redit.anisurgex.data.models.BatchScrapeResponse
import com.r3ap3redit.anisurgex.data.models.EpisodeListResponse
import com.r3ap3redit.anisurgex.data.models.RecommendationsResponse
import com.r3ap3redit.anisurgex.data.models.SuzuEmbedStream
import com.r3ap3redit.anisurgex.data.models.BffWatchProgressResponse
import com.r3ap3redit.anisurgex.data.models.AnimeThemesResponse
import com.r3ap3redit.anisurgex.data.models.AnimeThemeItem
import com.r3ap3redit.anisurgex.data.models.WatchInfoResponse
import com.r3ap3redit.anisurgex.data.services.builtin.MegaPlayStreamResolver
import com.r3ap3redit.anisurgex.utils.currentTimeMillis

class InfoService(
    private val sessionStore: SessionStore,
    private val httpClient: HttpClient,
) {
    private val megaPlayResolver by lazy { MegaPlayStreamResolver(httpClient) }
    private fun JsonObject.themeText(key: String): String? =
        (get(key) as? JsonPrimitive)?.content?.takeIf { it.isNotBlank() && it != "null" }

    suspend fun getAnimeThemes(anilistId: Int): AnimeThemesResponse? {
        if (anilistId <= 0) return null
        // 1. Try Anisurge BFF endpoint
        try {
            val response = httpClient.get("${AnisurgeApi.v1Base}/anime-themes/$anilistId")
            if (response.status.value in 200..299) {
                val data = response.body<AnimeThemesResponse>()
                if (data.themes.isNotEmpty()) {
                    return data.copy(themes = deduplicateThemes(data.themes))
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            println("[InfoService] getAnimeThemes BFF error: ${e.message}")
        }

        // The old REST API is unavailable. The GraphQL catalog can still supply song details.
        return try {
            val response = httpClient.post("https://graphql.animethemes.moe") {
                contentType(ContentType.Application.Json)
                setBody(buildJsonObject {
                    put("query", """
                        { filterAnimeByExternalSite(site: ANILIST, id: [$anilistId]) {
                            title { romaji }
                            themes { id type sequence song { title { romaji } } }
                        } }
                    """.trimIndent())
                })
            }
            if (response.status.value !in 200..299) return null
            val root = Json.parseToJsonElement(response.bodyAsText()) as? JsonObject ?: return null
            val data = root["data"] as? JsonObject ?: return null
            val matches = data["filterAnimeByExternalSite"] as? JsonArray ?: return null
            val anime = matches.firstOrNull() as? JsonObject
                ?: return AnimeThemesResponse(anilistId = anilistId)
            val title = (anime["title"] as? JsonObject)?.themeText("romaji").orEmpty()
            val themes = (anime["themes"] as? JsonArray).orEmpty().mapNotNull { value ->
                val theme = value as? JsonObject ?: return@mapNotNull null
                val type = theme.themeText("type") ?: return@mapNotNull null
                val song = theme["song"] as? JsonObject
                val songTitle = (song?.get("title") as? JsonObject)?.themeText("romaji")
                    ?: return@mapNotNull null
                AnimeThemeItem(
                    id = theme.themeText("id").orEmpty(),
                    type = type,
                    sequence = theme.themeText("sequence")?.toIntOrNull(),
                    songTitle = songTitle,
                )
            }
            AnimeThemesResponse(anilistId, title, deduplicateThemes(themes))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            println("[InfoService] AnimeThemes catalog error: ${e.message}")
            null
        }
    }

    private fun deduplicateThemes(themes: List<AnimeThemeItem>): List<AnimeThemeItem> {
        val result = mutableListOf<AnimeThemeItem>()
        // Group strictly by type (OP / ED / IN) and sequence number
        val byTypeAndSeq = themes.groupBy { "${it.type.uppercase()}-${it.sequence ?: it.id}" }
        for ((_, group) in byTypeAndSeq) {
            val best = group.maxByOrNull { item ->
                var score = 0
                val lowerTitle = item.songTitle.lowercase()
                if (lowerTitle.contains("theme") || lowerTitle.startsWith("op ") || lowerTitle.startsWith("ed ")) {
                    score -= 50
                }
                if (item.artists.isNotEmpty() && item.artists.any { it.isNotBlank() }) {
                    score += 200
                }
                if (!item.audioUrl.isNullOrBlank()) score += 50
                if (!item.videoUrl.isNullOrBlank()) score += 25
                score += (item.resolution ?: 0)
                score
            }
            if (best != null) {
                result.add(best)
            }
        }
        return result.sortedWith(compareBy<AnimeThemeItem>({ it.type }, { it.sequence ?: Int.MAX_VALUE }))
    }

    private data class CachedVideoStream(
        val storedAtMs: Long,
        val response: BatchScrapeResponse,
    )

    private val videoStreamCache = mutableMapOf<String, CachedVideoStream>()
    private val videoStreamCacheLock = Mutex()
    private val videoStreamCacheTtlMs = 3 * 60 * 1000L
    private val flixIpCacheLock = Mutex()
    private var flixIpCache: Pair<String, Long>? = null
    private val flixIpCacheTtlMs = 10 * 60 * 1000L

    suspend fun getAnimeDetails(
        slug: String,
        includeEpisodes: Boolean = true,
    ): AnimeDetails? {
        return try {
            val stored = sessionStore.get()
            val response = httpClient.projectRGet("/anime/$slug") {
                parameter("include_episodes", includeEpisodes)
                if (stored != null) applyProjectRAuth(stored)
            }
            if (response.status.value !in 200..299) return null
            val details = response.body<AnimeDetails>()
            details
        } catch (e: Exception) {
            System.err.println("[InfoService] getAnimeDetails error for slug=$slug: ${e.javaClass.simpleName}: ${e.message}")
            null
        }
    }

    suspend fun getEpisodes(
        slug: String,
        limit: Int = 30,
        offset: Int = 0,
        filler: Boolean = true,
        recap: Boolean = true,
    ): EpisodeListResponse? {
        return try {
            val response = httpClient.projectRGet("/anime/$slug/episodes") {
                parameter("limit", limit)
                if (offset > 0) parameter("offset", offset)
                parameter("filler", filler)
                parameter("recap", recap)
            }
            response.body<EpisodeListResponse>()
        } catch (e: Exception) {
            println("[InfoService] getEpisodes error: ${e.message}")
            null
        }
    }

    suspend fun getWatchInfo(
        slug: String,
        ep: String? = null,
        nid: String? = null,
        tz: String? = null,
    ): WatchInfoResponse? {
        return try {
            val stored = sessionStore.get() ?: return null
            val response = httpClient.projectRGet("/watch/$slug") {
                applyProjectRAuth(stored)
                ep?.let { parameter("ep", it) }
                nid?.let { parameter("nid", it) }
                tz?.let { parameter("tz", it) }
            }
            if (response.status.value !in 200..299) return null
            response.body<WatchInfoResponse>()
        } catch (e: Exception) {
            println("[InfoService] getWatchInfo error: ${e.message}")
            null
        }
    }

    suspend fun getRecommendations(slug: String): RecommendationsResponse? {
        return try {
            val response = httpClient.projectRGet("/anime/$slug/recommendations")
            response.body<RecommendationsResponse>()
        } catch (e: Exception) {
            println("[InfoService] getRecommendations error: ${e.message}")
            null
        }
    }

    /**
     * @param malId optional MAL id for MegaPlay `/stream/mal/...` fallback on the inbuilt
     * `anikoto-m3` path when AniList mapping is missing.
     */
    suspend fun getVideoStream(
        anilistId: Int,
        episodeNumber: Int,
        server: String,
        malId: Int? = null,
        requestedLanguage: String? = null,
    ): BatchScrapeResponse? {
        DebugCaptureManager.log("InfoService", "getVideoStream anilistId=$anilistId ep=$episodeNumber server=$server", "info")
        val normalizedServer = server.lowercase().removeSuffix("-dub").removeSuffix(":dub")
        // flix JWT and HD-2 tokens are IP-bound — without a public IP the playlist never opens.
        val clientIp = if (needsPublicClientIp(normalizedServer)) {
            resolveFlixClientIp(forceRefresh = false) ?: "0.0.0.0"
        } else {
            null
        }
        if (needsPublicClientIp(normalizedServer)) {
            println(
                "[InfoService] $normalizedServer using clientIp=${clientIp ?: "0.0.0.0"} for anilistId=$anilistId " +
                    "ep=$episodeNumber source=$normalizedServer",
            )
        }
        val cacheKey = buildString {
            append(anilistId)
            append(':')
            append(episodeNumber)
            append(':')
            append(normalizedServer)
            if (MegaPlayStreamResolver.isBuiltinSource(normalizedServer) && malId != null && malId > 0) {
                append(":mal:")
                append(malId)
            }
            if (!clientIp.isNullOrBlank()) {
                append(':')
                append(clientIp)
            }
        }
        val now = currentTimeMillis()
        videoStreamCacheLock.withLock {
            videoStreamCache[cacheKey]
                ?.takeIf { now - it.storedAtMs <= videoStreamCacheTtlMs && it.response.hasUsableStreams(requestedLanguage, now) }
                ?.response
        }?.let { return it }

        var nativeFallback: BatchScrapeResponse? = null
        // Inbuilt default: resolve MegaPlay on-device first (scraper independence), then batch_scrape.
        if (MegaPlayStreamResolver.isBuiltinSource(normalizedServer)) {
            val native = try {
                megaPlayResolver.resolveBatch(anilistId, episodeNumber, malId)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                println("[InfoService] MegaPlay native resolve error: ${e.message}")
                null
            }
            nativeFallback = native?.takeIf { it.hasUsableStreams(null, currentTimeMillis()) }
            val nativeHasStream = native?.hasUsableStreams(requestedLanguage, currentTimeMillis()) == true
            if (native != null && nativeHasStream) {
                println(
                    "[InfoService] anikoto-m3 native MegaPlay ok anilistId=$anilistId ep=$episodeNumber " +
                        "sub=${native.sub?.streams?.size ?: 0} dub=${native.dub?.streams?.size ?: 0}",
                )
                if (native.hasUsableStreams("sub", currentTimeMillis()) && native.hasUsableStreams("dub", currentTimeMillis())) {
                    cacheVideoStream(cacheKey, native)
                    return native
                }
                // Complete a partial native result from the shared API before offering a language switch.
            }
            println(
                "[InfoService] anikoto-m3 native miss — falling back to batch_scrape " +
                    "anilistId=$anilistId ep=$episodeNumber",
            )
        }

        val scraped = try {
            kotlinx.coroutines.withTimeoutOrNull(5_500L) {
                val response = httpClient.get(AppComponent.STREAMING_URL) {
                    parameter("action", "batch_scrape")
                    parameter("anilistId", anilistId)
                    parameter("episode", episodeNumber)
                    parameter("source", normalizedServer)
                    parameter("ip", clientIp ?: "0.0.0.0")
                }
                response.body<BatchScrapeResponse>()
            }?.also { body ->
                val subCount = body.sub?.streams?.size ?: 0
                val dubCount = body.dub?.streams?.size ?: 0
                DebugCaptureManager.log("InfoService", "batch_scrape ok anilistId=$anilistId ep=$episodeNumber server=$normalizedServer subStreams=$subCount dubStreams=$dubCount", "info")
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            println("[InfoService] getVideoStream error: ${e.message}")
            val detail = e.message.orEmpty()
            // DNS and other client-network failures stay in the local log. DebugCaptureManager
            // does not mirror those to Sentry, so a blocked scrape host is not one issue per server.
            DebugCaptureManager.log(
                "InfoService",
                "batch_scrape error anilistId=$anilistId ep=$episodeNumber server=$normalizedServer: $detail",
                "error",
            )
            null
        }
        val result = mergeStreamResponses(scraped, nativeFallback, currentTimeMillis())
        result?.let { cacheVideoStream(cacheKey, it) }
        return result
    }

    private suspend fun cacheVideoStream(cacheKey: String, body: BatchScrapeResponse) {
        if (!body.hasUsableStreams(null, currentTimeMillis())) return
        videoStreamCacheLock.withLock {
            videoStreamCache[cacheKey] = CachedVideoStream(currentTimeMillis(), body)
            if (videoStreamCache.size > 40) {
                videoStreamCache.minByOrNull { it.value.storedAtMs }?.key?.let(videoStreamCache::remove)
            }
        }
    }

    private val ipServices = listOf(
        "https://api.ipify.org",
        "https://ifconfig.me/ip",
        "https://icanhazip.com",
        "https://checkip.amazonaws.com",
        "https://ipinfo.io/ip",
    )

    private suspend fun fetchIp(service: String): String? = try {
        val raw = httpClient.get(service).bodyAsText()
        val ip = raw.trim().trim('\r', '\n', ' ', '\t')
        val isUsable = ip.isNotBlank() &&
                ip != "127.0.0.1" && ip != "0.0.0.0" &&
                !ip.startsWith("127.") &&
                !ip.startsWith("192.168.") &&
                !ip.startsWith("10.") &&
                !ip.startsWith("172.16.") && !ip.startsWith("172.17.") && !ip.startsWith("172.18.") &&
                !ip.startsWith("172.19.") && !ip.startsWith("172.20.") && !ip.startsWith("172.21.") &&
                !ip.startsWith("172.22.") && !ip.startsWith("172.23.") && !ip.startsWith("172.24.") &&
                !ip.startsWith("172.25.") && !ip.startsWith("172.26.") && !ip.startsWith("172.27.") &&
                !ip.startsWith("172.28.") && !ip.startsWith("172.29.") && !ip.startsWith("172.30.") &&
                !ip.startsWith("172.31.")
        if (!isUsable && ip.isNotBlank()) {
            println("[InfoService] resolveFlixClientIp $service returned unusable: ${ip.take(32)}")
        }
        ip.takeIf { isUsable }
    } catch (e: Exception) {
        println("[InfoService] resolveFlixClientIp $service error: ${e.message}")
        null
    }

    private fun needsPublicClientIp(server: String): Boolean {
        val id = server.lowercase().removeSuffix("-dub").removeSuffix(":dub")
        return id == "flix" || id == "flix-if" || id == "hd2" || id == "hd-2"
    }

    private fun isIpBoundCacheKey(key: String): Boolean {
        return key.contains(":flix") || key.contains(":hd2") || key.contains(":hd-2")
    }

    /** Drop IP-bound stream cache (flix / HD-2) after a failed open so the next try rebinds a fresh token. */
    suspend fun invalidateFlixStreamCache(anilistId: Int? = null, episodeNumber: Int? = null) {
        videoStreamCacheLock.withLock {
            if (anilistId == null) {
                videoStreamCache.keys.filter(::isIpBoundCacheKey).toList().forEach(videoStreamCache::remove)
            } else {
                val prefix = buildString {
                    append(anilistId)
                    append(':')
                    if (episodeNumber != null) {
                        append(episodeNumber)
                        append(':')
                    }
                }
                videoStreamCache.keys
                    .filter { it.startsWith(prefix) && isIpBoundCacheKey(it) }
                    .toList()
                    .forEach(videoStreamCache::remove)
            }
        }
        flixIpCacheLock.withLock { flixIpCache = null }
    }

    private suspend fun resolveFlixClientIp(forceRefresh: Boolean = false): String? {
        val now = currentTimeMillis()
        if (!forceRefresh) {
            flixIpCacheLock.withLock {
                flixIpCache?.takeIf { now - it.second <= flixIpCacheTtlMs }?.first
            }?.let { return it }
        }

        // First pass
        var ip = ipServices.firstNotNullOfOrNull { fetchIp(it) }

        // Second pass (some ip services can be flaky on mobile)
        if (ip.isNullOrBlank()) {
            kotlinx.coroutines.delay(300)
            ip = ipServices.firstNotNullOfOrNull { fetchIp(it) }
        }

        // Third pass with shuffled order
        if (ip.isNullOrBlank()) {
            kotlinx.coroutines.delay(400)
            ip = ipServices.shuffled().firstNotNullOfOrNull { fetchIp(it) }
        }

        if (!ip.isNullOrBlank()) {
            flixIpCacheLock.withLock {
                flixIpCache = ip to currentTimeMillis()
            }
            println("[InfoService] resolveFlixClientIp success: ${ip.take(8)}... (len=${ip.length})")
        } else {
            println("[InfoService] resolveFlixClientIp FAILED — all services returned null or private IP")
        }
        return ip
    }

    suspend fun fetchSuzuEmbedStreams(embedUrl: String): List<SuzuEmbedStream>? {
        return try {
            val response = httpClient.get(embedUrl)
            response.body<List<SuzuEmbedStream>>()
        } catch (e: Exception) {
            println("[InfoService] fetchSuzuEmbedStreams error: ${e.message}")
            null
        }
    }

    suspend fun prewarmStreamUrl(url: String) {
        try {
            httpClient.head(url)
        } catch (_: Exception) {
        }
    }

    suspend fun saveProgress(
        animeId: String,
        anilistId: Int? = null,
        malId: Int? = null,
        episodeId: String,
        currentTime: Double,
        duration: Double,
        server: String,
        language: String = "sub",
    ): BffWatchProgressResponse? {
        return try {
            val stored = sessionStore.get() ?: return null
            val payload = buildJsonObject {
                put("animeId", animeId)
                anilistId?.takeIf { it > 0 }?.let { put("anilistId", it) }
                malId?.takeIf { it > 0 }?.let { put("malId", it) }
                put("episodeId", episodeId)
                put("currentTime", currentTime)
                put("duration", duration)
                put("server", server)
                put("language", language)
            }
            val response = httpClient.post("${AnisurgeApi.v1Base}/watch/progress") {
                applyAnisurgeAuth(stored)
                contentType(ContentType.Application.Json)
                setBody(payload.toString())
            }
            if (response.status.value in 200..299) {
                response.body<BffWatchProgressResponse>()
            } else {
                val errBody = runCatching { response.body<String>() }.getOrNull()
                println(
                    "[InfoService] saveProgress failed HTTP ${response.status.value} " +
                            "anime=$animeId $episodeId: $errBody",
                )
                null
            }
        } catch (e: Exception) {
            println("[InfoService] saveProgress error anime=$animeId $episodeId: ${e.message}")
            null
        }
    }

    /**
     * When a batch_scrape response returns a single "auto" quality pointing to a master .m3u8,
     * fetch that playlist and extract per-resolution variant streams as individual quality entries
     * so the user can pick 360p/720p/1080p instead of just "auto" (and downloads inherit quality
     * selection as well).
     */
    suspend fun fetchHlsVariantQualities(masterUrl: String, headers: Map<String, String>?): List<Pair<String, String>> {
        return try {
            val response = httpClient.get(masterUrl) {
                headers?.forEach { (k, v) -> header(k, v) }
                header(
                    "User-Agent", headers?.get("User-Agent")
                        ?: "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                )
            }
            // flixcloud may serve the master XOR-masked (embed-flow tokens); decode before parsing.
            val rawBody = response.readBoundedText()
            val body = HlsPngTsStrip.flixMaskedPlaylistToPlain(rawBody) ?: rawBody
            if (!body.trimStart().startsWith("#EXTM3U", ignoreCase = true)) return emptyList()
            HlsPngTsStrip.parseHlsVariantQualities(body, masterUrl)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Throwable) {
            println("[InfoService] fetchHlsVariantQualities error for $masterUrl: ${e.message}")
            emptyList()
        }
    }

    suspend fun reportMegaplayMissing(anilistId: Int, episodeNumber: Int): Boolean {
        if (anilistId <= 0 || episodeNumber <= 0) return false
        return try {
            val payload = buildJsonObject {
                put("id_type", "AniList")
                put("external_id", anilistId)
                put("episode", episodeNumber.toString())
                put("message", "Missing AniList title reported from my app")
            }
            val response = httpClient.post("https://megaplay.buzz/api/mapping-request") {
                contentType(ContentType.Application.Json)
                setBody(payload.toString())
            }
            val ok = response.status.value in 200..299
            if (!ok) {
                val errBody = runCatching { response.body<String>() }.getOrNull()
                println("[InfoService] reportMegaplayMissing failed HTTP ${response.status.value}: $errBody")
            }
            ok
        } catch (e: Exception) {
            println("[InfoService] reportMegaplayMissing error anilist=$anilistId episode=$episodeNumber: ${e.message}")
            false
        }
    }
}
