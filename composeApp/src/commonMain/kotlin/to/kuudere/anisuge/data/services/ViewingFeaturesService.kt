package com.r3ap3redit.anisurgex.data.services

import com.r3ap3redit.anisurgex.data.models.*
import io.ktor.client.HttpClient
import io.ktor.client.request.accept
import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.Clock
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.*
import kotlin.time.TimeSource

class ViewingFeaturesException(
    val code: String,
    override val message: String,
    val status: Int? = null,
) : Exception(message)

/**
 * Private profile-scoped APIs. No stored token/profile authority, no implicit analytics switch,
 * and no HTTP-response cache. Callers receive failures; cancellation is never a Result failure.
 */
class ViewingFeaturesService(
    private val sessionStore: SessionStore,
    private val client: HttpClient,
) {
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }
    private val profileMutex = Mutex()
    private val featureMutex = Mutex()
    private val featureLock = Any()
    private val startedAt = TimeSource.Monotonic.markNow()
    private val observerScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _features = MutableStateFlow(ViewingFeatureState())
    val features: StateFlow<ViewingFeatureState> = _features.asStateFlow()
    private var checkedAtMonotonicMillis: Long? = null
    private val contentLock = Any()
    private val contentCache = linkedMapOf<Pair<ViewingScope, String>, CachedContent>()

    init {
        // Observation only: the root owns periodic networking/lifecycle. An auth/profile change
        // closes the gate even if no screen happens to call refreshFeatures at that moment.
        observerScope.launch {
            ViewingProfileContext.state.collect {
                val current = ViewingProfileContext.snapshotExpectation()
                synchronized(featureLock) {
                    if (_features.value.scope != current || it.offlineMode) disableFeaturesLocked(null, current)
                }
                synchronized(contentLock) { contentCache.keys.removeAll { key -> it.offlineMode || key.first != current } }
            }
        }
    }

    suspend fun refreshProfiles(): Result<ProfileState> = profileRequest(HttpMethod.Get, "/profiles")
    suspend fun setupFamily(pin: String): Result<ProfileState> = profileRequest(
        HttpMethod.Post, "/profiles/setup", buildJsonObject { put("pin", pin) }, changing = true,
    )
    suspend fun selectProfile(profileId: String, pin: String? = null): Result<ProfileState> = profileRequest(
        HttpMethod.Post, "/profiles/select", buildJsonObject {
            put("profileId", profileId)
            pin?.let { put("pin", it) }
        }, changing = true,
    )
    suspend fun createProfile(request: CreateViewingProfileRequest): Result<ProfileState> = profileRequest(
        HttpMethod.Post, "/profiles", json.encodeToJsonElement(request), changing = true,
    )
    suspend fun updateProfile(profileId: String, request: UpdateViewingProfileRequest): Result<ProfileState> = profileRequest(
        HttpMethod.Patch, "/profiles/${profileId.encodeURLPathPart()}", json.encodeToJsonElement(request), changing = true,
    )
    suspend fun deleteProfile(profileId: String, parentPin: String): Result<ProfileState> = profileRequest(
        HttpMethod.Delete, "/profiles/${profileId.encodeURLPathPart()}",
        buildJsonObject { put("parentPin", parentPin) }, changing = true,
    )

    suspend fun checkContent(animeId: String, expected: ViewingScope? = null): Result<ContentCheck> = result {
        val scope = requireScope(expected)
        requireCatalogId(animeId)
        if (scope.isPrimary) return@result ContentCheck(true)
        val key = scope to animeId
        val now = monotonicMillis()
        synchronized(contentLock) {
            contentCache[key]?.takeIf { now - it.checkedAt in 0 until CONTENT_TTL_MS }?.value
        }?.let { return@result it }
        val response = scopedRequest<ContentCheck>(
            HttpMethod.Post, "/profiles/content-check", scope,
            buildJsonObject { put("animeId", animeId) },
        )
        synchronized(contentLock) {
            contentCache.remove(key)
            contentCache[key] = CachedContent(response, monotonicMillis())
            while (contentCache.size > CONTENT_CACHE_SIZE) contentCache.remove(contentCache.keys.first())
        }
        response
    }

    suspend fun getCollections(expected: ViewingScope? = null): Result<List<AnimeCollection>> = result {
        scopedRequest<CollectionsResponse>(HttpMethod.Get, "/collections", requireScope(expected)).collections
    }
    suspend fun createCollection(request: CreateCollectionRequest, expected: ViewingScope? = null): Result<AnimeCollection> = result {
        scopedRequest<CollectionResponse>(HttpMethod.Post, "/collections", requireScope(expected), json.encodeToJsonElement(request)).collection
    }
    suspend fun updateCollection(id: String, request: UpdateCollectionRequest, expected: ViewingScope? = null): Result<AnimeCollection> = result {
        scopedRequest<CollectionResponse>(HttpMethod.Patch, collectionPath(id), requireScope(expected), json.encodeToJsonElement(request)).collection
    }
    suspend fun deleteCollection(id: String, expected: ViewingScope? = null): Result<Unit> = result {
        requireSuccess(scopedRequest<SuccessResponse>(HttpMethod.Delete, collectionPath(id), requireScope(expected)))
    }
    suspend fun addCollectionItem(id: String, item: CollectionItemRequest, expected: ViewingScope? = null): Result<AnimeCollection> = result {
        scopedRequest<CollectionResponse>(HttpMethod.Post, "${collectionPath(id)}/items", requireScope(expected), json.encodeToJsonElement(item)).collection
    }
    suspend fun removeCollectionItem(id: String, animeId: String, expected: ViewingScope? = null): Result<AnimeCollection> = result {
        scopedRequest<CollectionResponse>(HttpMethod.Delete, "${collectionPath(id)}/items/${animeId.encodeURLPathPart()}", requireScope(expected)).collection
    }
    suspend fun reorderCollection(id: String, animeIds: List<String>, revision: Int? = null, expected: ViewingScope? = null): Result<AnimeCollection> = result {
        scopedRequest<CollectionResponse>(HttpMethod.Post, "${collectionPath(id)}/reorder", requireScope(expected), buildJsonObject {
            put("animeIds", JsonArray(animeIds.map(::JsonPrimitive)))
            revision?.let { put("revision", it) }
        }).collection
    }
    suspend fun shareCollection(id: String, expected: ViewingScope? = null): Result<String> = result {
        val scope = requireScope(expected)
        if (scope.isChild) throw ViewingFeaturesException("CHILD_SHARING_FORBIDDEN", "Sharing is unavailable for child profiles")
        scopedRequest<ShareResponse>(HttpMethod.Post, "${collectionPath(id)}/share", scope, buildJsonObject {}).shareUrl.also {
            require(it.startsWith("https://") || it.startsWith("http://")) { "Invalid collection share link" }
        }
    }
    suspend fun revokeCollectionShare(id: String, expected: ViewingScope? = null): Result<Unit> = result {
        requireSuccess(scopedRequest<SuccessResponse>(HttpMethod.Delete, "${collectionPath(id)}/share", requireScope(expected)))
    }
    suspend fun getDiscoveryPreferences(expected: ViewingScope? = null): Result<DiscoveryPreferences> = result {
        scopedRequest(HttpMethod.Get, "/discovery/preferences", requireScope(expected))
    }
    suspend fun updateDiscoveryPreferences(request: UpdateDiscoveryPreferencesRequest, expected: ViewingScope? = null): Result<DiscoveryPreferences> = result {
        scopedRequest(HttpMethod.Patch, "/discovery/preferences", requireScope(expected), json.encodeToJsonElement(request))
    }

    suspend fun heartbeat(expected: ViewingScope? = null): Result<Unit> = result {
        requireSuccess(scopedRequest<SuccessResponse>(HttpMethod.Post, "/watch/devices/heartbeat", requireScope(expected), buildJsonObject { put("handoff", true) }))
    }
    suspend fun getDevices(expected: ViewingScope? = null): Result<List<HandoffDevice>> = result {
        val scope = requireScope(expected)
        scopedRequest<DevicesResponse>(HttpMethod.Get, "/watch/devices", scope).devices
            .filter { it.profileId == scope.profileId }
    }
    suspend fun sendHandoff(request: SendPlaybackHandoffRequest, expected: ViewingScope? = null): Result<PlaybackHandoff> = result {
        requireCatalogId(request.animeId)
        requireCatalogId(request.episodeId)
        require(request.targetDeviceId.isNotBlank() && request.requestId.isNotBlank()) { "Missing handoff device or request id" }
        require(request.currentTime.isFinite() && request.currentTime >= 0 && request.duration.isFinite() && request.duration >= 0) { "Invalid playback position" }
        require(request.server == null || (!request.server.contains("://") && !request.server.contains('/') && !request.server.contains('\\'))) { "Invalid handoff server" }
        validateHandoff(scopedRequest<HandoffResponse>(HttpMethod.Post, "/watch/handoffs", requireScope(expected), json.encodeToJsonElement(request)).handoff)
    }
    suspend fun getHandoffInbox(expected: ViewingScope? = null): Result<List<PlaybackHandoff>> = result {
        scopedRequest<InboxResponse>(HttpMethod.Get, "/watch/handoffs/inbox", requireScope(expected)).handoffs.map(::validateHandoff)
    }
    suspend fun acceptHandoff(id: String, expected: ViewingScope? = null): Result<PlaybackHandoff> = result {
        validateHandoff(scopedRequest<HandoffResponse>(HttpMethod.Post, "/watch/handoffs/${id.encodeURLPathPart()}/accept", requireScope(expected), buildJsonObject {}).handoff)
    }
    suspend fun declineHandoff(id: String, expected: ViewingScope? = null): Result<Unit> = result {
        requireSuccess(scopedRequest<SuccessResponse>(HttpMethod.Post, "/watch/handoffs/${id.encodeURLPathPart()}/decline", requireScope(expected), buildJsonObject {}))
    }

    suspend fun refreshFeatures(): Result<ViewingFeatureState> = featureMutex.withLock {
        val scope = ViewingProfileContext.snapshotExpectation()
        if (scope == null) {
            disableFeatures("Select an unlocked viewing profile", null)
            return@withLock Result.failure(ViewingFeaturesException("PROFILE_UNAVAILABLE", "Select an unlocked viewing profile"))
        }
        synchronized(featureLock) {
            val before = _features.value
            if (before.scope != scope) disableFeaturesLocked(null, scope)
            _features.value = _features.value.copy(loading = true)
        }
        try {
            val payload = scopedRequest<JsonObject>(HttpMethod.Get, "/features", scope, noStore = true)
            val enabled = decodeInsightsEnabled(payload)
            synchronized(featureLock) {
                if (!ViewingProfileContext.isCurrent(scope)) throw profileChanged()
                val before = _features.value
                checkedAtMonotonicMillis = monotonicMillis()
                _features.value = ViewingFeatureState(
                    viewingInsightsEnabled = enabled,
                    scope = scope,
                    generation = before.generation + if (before.scope != scope || before.viewingInsightsEnabled != enabled) 1 else 0,
                    checkedAtEpochMillis = Clock.System.now().toEpochMilliseconds(),
                )
                Result.success(_features.value)
            }
        } catch (cancelled: CancellationException) {
            disableFeaturesIfCurrent(scope, "Feature refresh cancelled")
            throw cancelled
        } catch (error: Exception) {
            disableFeaturesIfCurrent(scope, visibleMessage(error))
            Result.failure(error)
        }
    }

    /** Freshness uses monotonic time; changing the system clock cannot extend a feature lease. */
    fun insightsEnabledFor(scope: ViewingScope): Boolean = synchronized(featureLock) {
        val value = _features.value
        if (ViewingProfileContext.state.value.offlineMode) {
            disableFeaturesLocked(null, ViewingProfileContext.snapshotExpectation())
            return@synchronized false
        }
        if (!ViewingProfileContext.isCurrent(scope) || value.scope != scope) return@synchronized false
        val checked = checkedAtMonotonicMillis
        if (checked == null || monotonicMillis() - checked !in 0 until FEATURE_TTL_MS) {
            if (value.viewingInsightsEnabled) disableFeaturesLocked(null, scope)
            return@synchronized false
        }
        value.viewingInsightsEnabled
    }

    suspend fun submitViewingEvents(events: List<ViewingEvent>, expected: ViewingScope): Result<Int> {
        return try {
            val scope = requireScope(expected)
            require(events.size in 1..30) { "Viewing event batches must contain 1–30 events" }
            events.forEach {
                require(it.playedSeconds.isFinite() && it.playedSeconds > 0.0 && it.playedSeconds <= 60.0) { "Invalid played seconds" }
                require(it.eventId.isNotBlank() && it.playbackSessionId.isNotBlank() && it.sequence > 0) { "Invalid viewing event identity" }
                requireCatalogId(it.animeId)
                requireCatalogId(it.episodeId)
            }
            val originalGate = synchronized(featureLock) { _features.value }
            if (!originalGate.viewingInsightsEnabled || originalGate.scope != scope) throw disabled()
            if (featureCheckIsStale()) refreshFeatures().getOrThrow()
            if (!insightsEnabledFor(scope) || features.value.generation != originalGate.generation) throw disabled()
            val response = scopedRequest<AcceptedEventsResponse>(HttpMethod.Post, "/insights/events", scope, buildJsonObject {
                put("events", json.encodeToJsonElement(events))
            }, noStore = true)
            if (!insightsEnabledFor(scope) || features.value.generation != originalGate.generation) throw disabled()
            require(response.accepted in 0..events.size) { "Invalid viewing event acknowledgement" }
            Result.success(response.accepted)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            // Never keep a cached true after the server/transport rejects a telemetry batch.
            disableFeaturesIfCurrent(expected, visibleMessage(error))
            Result.failure(error)
        }
    }

    suspend fun getInsights(year: Int, expected: ViewingScope? = null): Result<ViewingInsights> = result {
        val scope = requireScope(expected)
        if (featureCheckIsStale() || _features.value.scope != scope) refreshFeatures().getOrThrow()
        if (!insightsEnabledFor(scope)) throw disabled()
        try {
            scopedRequest<ViewingInsights>(HttpMethod.Get, "/insights?year=$year", scope, noStore = true).also {
                require(it.year == year && it.watchSeconds.isFinite() && it.watchSeconds >= 0) { "Invalid insights response" }
                if (!insightsEnabledFor(scope)) throw disabled()
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            disableFeaturesIfCurrent(scope, visibleMessage(error))
            throw error
        }
    }

    private suspend fun profileRequest(method: HttpMethod, path: String, body: JsonElement? = null, changing: Boolean = false): Result<ProfileState> = profileMutex.withLock {
        result {
            if (changing) sessionStore.verifiedOfflineProfiles.clear()
            val session = authenticatedSession()
            val origin = ViewingProfileContext.state.value.apiOrigin
            if (changing && ViewingProfileContext.state.value.offlineMode) throw offlineUnavailable()
            val expectedGeneration = if (changing) ViewingProfileContext.beginProfileChange() else ViewingProfileContext.generation
            try {
                val response = rawRequest<ProfileState>(method, path, session, null, body, noStore = true)
                verifySameSession(session)
                if (response.familyEnabled || response.locked) sessionStore.verifiedOfflineProfiles.clear()
                if (!ViewingProfileContext.applyProfiles(session, response, expectedGeneration)) throw profileChanged()
                if (method == HttpMethod.Get && path == "/profiles") {
                    sessionStore.verifiedOfflineProfiles.recordConfirmedProfiles(session, origin, response)
                }
                response
            } catch (cancelled: CancellationException) {
                ViewingProfileContext.failClosed("Profile refresh cancelled", expectedGeneration)
                throw cancelled
            } catch (error: Exception) {
                val restored = !changing && method == HttpMethod.Get && path == "/profiles" &&
                    sessionStore.verifiedOfflineProfiles.restoreAfterTransportFailure(session, origin, error, expectedGeneration)
                if (!restored) {
                    if (error is ViewingFeaturesException) sessionStore.verifiedOfflineProfiles.clear()
                    ViewingProfileContext.failClosed(visibleMessage(error), expectedGeneration)
                }
                throw error
            }
        }
    }

    private suspend inline fun <reified T> scopedRequest(
        method: HttpMethod,
        path: String,
        scope: ViewingScope,
        body: JsonElement? = null,
        noStore: Boolean = false,
    ): T {
        try {
            if (ViewingProfileContext.state.value.offlineMode) throw offlineUnavailable()
            val session = authenticatedSession()
            if (ViewingProfileContext.state.value.offlineMode) throw offlineUnavailable()
            if (!ViewingProfileContext.isCurrent(scope) || !ViewingProfileContext.matchesSession(scope, session)) throw profileChanged()
            val response = rawRequest<T>(method, path, session, scope, body, noStore)
            verifySameSession(session)
            if (ViewingProfileContext.state.value.offlineMode) throw offlineUnavailable()
            if (!ViewingProfileContext.isCurrent(scope)) throw profileChanged()
            return response
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            if (error is ViewingFeaturesException && (error.status == 401 || error.code in setOf("PROFILE_CHANGED", "PROFILE_LOCKED", "PROFILE_REQUIRED", "PROFILE_UNAVAILABLE", "SESSION_REVOKED"))) {
                ViewingProfileContext.failClosed(visibleMessage(error), scope.generation)
                disableFeaturesIfCurrent(scope, visibleMessage(error))
            }
            throw error
        }
    }

    private suspend inline fun <reified T> rawRequest(
        method: HttpMethod,
        path: String,
        session: SessionInfo,
        scope: ViewingScope?,
        body: JsonElement? = null,
        noStore: Boolean = false,
    ): T {
        val origin = scope?.apiOrigin ?: ViewingProfileContext.state.value.apiOrigin
        val jwt = session.anisurgeToken?.takeIf(String::isNotBlank)
            ?: throw ViewingFeaturesException("AUTH_REQUIRED", "Sign in to use viewing features")
        if (scope != null && ViewingProfileContext.state.value.offlineMode) throw offlineUnavailable()
        val response = client.request("$origin/v1$path") {
            if (scope != null && ViewingProfileContext.state.value.offlineMode) throw offlineUnavailable()
            this.method = method
            contentType(ContentType.Application.Json)
            accept(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer $jwt")
            with(AnisurgeApi) { applyDeviceSessionHeaders() }
            scope?.let { header("X-Viewing-Profile", it.profileId) }
            if (noStore) {
                header(HttpHeaders.CacheControl, "no-store, no-cache")
                header(HttpHeaders.Pragma, "no-cache")
            }
            body?.let { setBody(it.toString()) }
        }
        if (response.status.value in setOf(401, 403, 409, 423)) sessionStore.verifiedOfflineProfiles.clear()
        val text = try {
            response.bodyAsText()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // An HTTP response is not a no-response transport failure, even if reading its body fails.
            throw ViewingFeaturesException("INVALID_RESPONSE_BODY", "Could not read the viewing server response", response.status.value)
        }
        if (!response.status.isSuccess()) {
            val payload = try { json.parseToJsonElement(text) as? JsonObject } catch (_: Exception) { null }
            val textField: (String) -> String? = { name -> (payload?.get(name) as? JsonPrimitive)?.contentOrNull }
            val code = textField("code") ?: textField("error") ?: "HTTP_${response.status.value}"
            val message = textField("message") ?: textField("error") ?: "Viewing request failed (${response.status.value})"
            throw ViewingFeaturesException(code.take(120), message.take(500), response.status.value)
        }
        currentCoroutineContext().ensureActive()
        return try { json.decodeFromString<T>(text) } catch (error: Exception) {
            throw ViewingFeaturesException("MALFORMED_RESPONSE", "The viewing server returned an invalid response", response.status.value)
        }
    }

    private suspend fun authenticatedSession(): SessionInfo {
        currentCoroutineContext().ensureActive()
        val session = sessionStore.get()
        currentCoroutineContext().ensureActive()
        ViewingProfileContext.onSessionChanged(session)
        if (session == null || session.anisurgeToken.isNullOrBlank() || ViewingProfileContext.state.value.sessionId == null || ViewingProfileContext.state.value.accountId == null) {
            throw ViewingFeaturesException("AUTH_REQUIRED", "Sign in again to use viewing features")
        }
        return session
    }

    private suspend fun verifySameSession(captured: SessionInfo) {
        val latest = sessionStore.get()
        currentCoroutineContext().ensureActive()
        ViewingProfileContext.onSessionChanged(latest)
        if (latest == null || ViewingProfileContext.identityOf(latest) != ViewingProfileContext.identityOf(captured)) throw profileChanged()
    }

    private fun requireScope(expected: ViewingScope?): ViewingScope {
        if (ViewingProfileContext.state.value.offlineMode) throw offlineUnavailable()
        val scope = expected ?: ViewingProfileContext.snapshotExpectation()
            ?: throw ViewingFeaturesException("PROFILE_UNAVAILABLE", "Select an unlocked viewing profile")
        if (!ViewingProfileContext.isCurrent(scope)) throw profileChanged()
        return scope
    }

    private fun featureCheckIsStale(): Boolean = synchronized(featureLock) {
        checkedAtMonotonicMillis?.let { monotonicMillis() - it !in 0 until FEATURE_TTL_MS } ?: true
    }
    private fun disableFeaturesIfCurrent(scope: ViewingScope, message: String?) = synchronized(featureLock) {
        if (_features.value.scope == scope) disableFeaturesLocked(message, ViewingProfileContext.snapshotExpectation())
    }
    private fun disableFeatures(message: String?, scope: ViewingScope?) = synchronized(featureLock) { disableFeaturesLocked(message, scope) }
    private fun disableFeaturesLocked(message: String?, scope: ViewingScope?) {
        val before = _features.value
        checkedAtMonotonicMillis = null
        _features.value = ViewingFeatureState(
            scope = scope,
            error = message,
            generation = before.generation + if (before.viewingInsightsEnabled || before.scope != scope) 1 else 0,
        )
    }
    private fun monotonicMillis(): Long = startedAt.elapsedNow().inWholeMilliseconds
    private fun collectionPath(id: String) = "/collections/${id.encodeURLPathPart()}"
    private fun requireSuccess(response: SuccessResponse) { require(response.success) { "The viewing server did not confirm the request" } }
    private fun offlineUnavailable() = ViewingFeaturesException("OFFLINE_UNAVAILABLE", "Viewing features require an online profile")
    private fun disabled() = ViewingFeaturesException("FEATURE_DISABLED", "Viewing insights are disabled by the server")
    private fun profileChanged() = ViewingFeaturesException("PROFILE_CHANGED", "Your viewing profile changed. Try again.")
    private fun visibleMessage(error: Exception) = error.message?.take(500) ?: "Viewing features are unavailable. Try again."
    private suspend inline fun <T> result(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        Result.failure(error)
    }

    private fun requireCatalogId(id: String) {
        require(id.isNotBlank() && id.length <= 300 && id.none { it == '/' || it == '\\' || it == ':' || it == '?' || it == '#' || it.isISOControl() }) { "A catalog anime and episode are required" }
    }
    private fun validateHandoff(handoff: PlaybackHandoff): PlaybackHandoff {
        requireCatalogId(handoff.animeId)
        requireCatalogId(handoff.episodeId)
        require(handoff.id.isNotBlank() && handoff.currentTime.isFinite() && handoff.currentTime >= 0 && handoff.duration.isFinite() && handoff.duration >= 0) { "Invalid playback handoff" }
        return handoff
    }
    private data class CachedContent(val value: ContentCheck, val checkedAt: Long)

    companion object {
        const val FEATURE_TTL_MS = 60_000L
        private const val CONTENT_TTL_MS = 300_000L
        private const val CONTENT_CACHE_SIZE = 256
    }
}

/** Deliberately rejects quoted booleans, absent objects, nulls, and wrong shapes. */
internal fun decodeInsightsEnabled(payload: JsonObject): Boolean {
    val feature = payload["viewingInsights"] as? JsonObject
        ?: throw ViewingFeaturesException("MALFORMED_RESPONSE", "Missing viewing insights feature flag")
    val flag = feature["enabled"] as? JsonPrimitive
        ?: throw ViewingFeaturesException("MALFORMED_RESPONSE", "Missing viewing insights feature flag")
    if (flag.isString) throw ViewingFeaturesException("MALFORMED_RESPONSE", "Invalid viewing insights feature flag")
    return flag.booleanOrNull
        ?: throw ViewingFeaturesException("MALFORMED_RESPONSE", "Invalid viewing insights feature flag")
}

@Serializable private data class CollectionsResponse(val collections: List<AnimeCollection>)
@Serializable private data class CollectionResponse(val collection: AnimeCollection)
@Serializable private data class SuccessResponse(val success: Boolean)
@Serializable private data class ShareResponse(val shareUrl: String)
@Serializable private data class DevicesResponse(val devices: List<HandoffDevice>)
@Serializable private data class HandoffResponse(val handoff: PlaybackHandoff)
@Serializable private data class InboxResponse(val handoffs: List<PlaybackHandoff>)
@Serializable private data class AcceptedEventsResponse(val accepted: Int)
