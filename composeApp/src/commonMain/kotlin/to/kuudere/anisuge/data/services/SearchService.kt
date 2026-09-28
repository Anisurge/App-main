package com.r3ap3redit.anisurgex.data.services

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.SearchResponse
import com.r3ap3redit.anisurgex.data.services.AnisurgeApi.applyProjectRAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class SearchService(
    private val sessionStore: SessionStore,
    private val httpClient: HttpClient,
) {
    suspend fun search(
        q: String? = null,
        limit: Int = 20,
        offset: Int = 0,
        format: String? = null,
        status: String? = null,
        genre: String? = null,
        season: String? = null,
        year: Int? = null,
        sort: String? = null,
        country: String? = null,
        character: String? = null,
        staff: String? = null,
        studio: String? = null,
        watchlist: String? = null,
        facets: Boolean? = null,
        /** When true, catalog search includes adult/hentai titles (`include_adult=true`). */
        includeAdult: Boolean = false,
    ): SearchResponse? {
        val expected = ViewingProfileContext.snapshotExpectation() ?: return SearchResponse()
        val stored = sessionStore.get()
        if (!ViewingProfileContext.isCurrent(expected)) throw CancellationException("Viewing profile changed")
        val response = httpClient.get("${AppComponent.PROJECT_R_BASE_URL}/search") {
            q?.let { parameter("q", it) }
            parameter("limit", limit)
            if (offset > 0) parameter("offset", offset)
            format?.let { parameter("format", it) }
            status?.let { parameter("status", it) }
            genre?.let { parameter("genre", it) }
            season?.let { parameter("season", it) }
            year?.let { parameter("year", it) }
            sort?.let { parameter("sort", it) }
            country?.let { parameter("country", it) }
            character?.let { parameter("character", it) }
            staff?.let { parameter("staff", it) }
            studio?.let { parameter("studio", it) }
            if (expected.isPrimary) watchlist?.let { parameter("watchlist", it) }
            facets?.let { parameter("facets", it) }
            if (includeAdult && !expected.isChild) parameter("include_adult", true)
            if (stored != null && ViewingProfileContext.matchesSession(expected, stored)) applyProjectRAuth(stored)
        }
        val result = response.body<SearchResponse>()
        if (!ViewingProfileContext.isCurrent(expected)) throw CancellationException("Viewing profile changed")
        if (!expected.isChild) return result
        val semaphore = Semaphore(4)
        val allowed = coroutineScope {
            result.results.map { anime ->
                async {
                    semaphore.withPermit {
                        if (anime.isAdult) null
                        else anime.takeIf {
                            AppComponent.viewingFeaturesService.checkContent(anime.activeSlug, expected).getOrNull()?.allowed == true
                        }
                    }
                }
            }.awaitAll().filterNotNull()
        }
        if (!ViewingProfileContext.isCurrent(expected)) throw CancellationException("Viewing profile changed")
        return result.copy(results = allowed, rawResultCount = result.results.size)
    }

    suspend fun searchFacets(
        type: String,
        q: String? = null,
    ): Map<String, List<String>>? {
        return try {
            val response = httpClient.get("${AppComponent.PROJECT_R_BASE_URL}/search/facets/$type") {
                q?.let { parameter("q", it) }
            }
            response.body()
        } catch (e: Exception) {
            println("[SearchService] searchFacets error: ${e.message}")
            null
        }
    }
}
