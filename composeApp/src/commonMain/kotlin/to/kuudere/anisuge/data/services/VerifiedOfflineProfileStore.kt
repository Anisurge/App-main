package com.r3ap3redit.anisurgex.data.services

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.r3ap3redit.anisurgex.data.models.ProfileState
import com.r3ap3redit.anisurgex.data.models.SessionInfo
import kotlinx.coroutines.flow.first
import kotlinx.datetime.Clock
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.*
import java.io.IOException
import kotlin.io.encoding.Base64

@Serializable
internal data class VerifiedOfflineProfile(
    val accountId: String,
    val sessionId: String,
    val origin: String,
    val confirmedAt: Long,
    val tokenExpiresAt: Long,
    val state: ProfileState,
)

class VerifiedOfflineProfileStore(private val dataStore: DataStore<Preferences>) {
    private val json = Json { ignoreUnknownKeys = true }
    private val key = stringPreferencesKey("verified_offline_primary_profile")

    suspend fun clear() { dataStore.edit { it.remove(key) } }

    suspend fun recordConfirmedProfiles(session: SessionInfo, apiOrigin: String, response: ProfileState) {
        if (response.familyEnabled || response.locked || response.profiles.size != 1 ||
            response.profiles.singleOrNull()?.let { !it.isPrimary || it.isChild || it.id != response.activeProfileId } != false) {
            clear()
            return
        }
        val identity = strictSessionIdentity(session) ?: return
        val now = Clock.System.now().toEpochMilliseconds()
        if (identity.third <= now) return
        val value = VerifiedOfflineProfile(identity.first, identity.second, apiOrigin.trimEnd('/'), now, identity.third, response)
        dataStore.edit { prefs ->
            val stored = prefs[stringPreferencesKey("session_info")]?.let { runCatching { json.decodeFromString<SessionInfo>(it) }.getOrNull() }
            if (stored != null && strictSessionIdentity(stored)?.let { it.first == identity.first && it.second == identity.second } == true) {
                prefs[key] = json.encodeToString(value)
            }
        }
    }

    suspend fun restoreAfterTransportFailure(session: SessionInfo, origin: String, error: Exception, expectedGeneration: Long): Boolean {
        if (!isOfflineTransportFailure(error)) return false
        val encoded = dataStore.data.first()[key] ?: return false
        val cached = runCatching { json.decodeFromString<VerifiedOfflineProfile>(encoded) }.getOrNull() ?: return false
        val now = Clock.System.now().toEpochMilliseconds()
        val identity = strictSessionIdentity(session) ?: return false
        if (!offlineProfileMatches(cached, identity, origin, now)) { clear(); return false }
        return ViewingProfileContext.applyOfflinePrimary(session, cached.state, expectedGeneration)
    }

    suspend fun enforceExpiry() {
        if (!ViewingProfileContext.state.value.offlineMode) return
        val cached = dataStore.data.first()[key]?.let { runCatching { json.decodeFromString<VerifiedOfflineProfile>(it) }.getOrNull() }
        val now = Clock.System.now().toEpochMilliseconds()
        if (cached == null || now < cached.confirmedAt || now - cached.confirmedAt >= MAX_AGE_MS || now >= cached.tokenExpiresAt) {
            clear()
            ViewingProfileContext.failClosed("Reconnect to verify this profile before watching.")
        }
    }

    companion object { const val MAX_AGE_MS = 24 * 60 * 60 * 1000L }
}

internal fun strictSessionIdentity(session: SessionInfo): Triple<String, String, Long>? = runCatching {
    val payload = session.anisurgeToken?.split('.')?.takeIf { it.size == 3 }?.get(1) ?: return@runCatching null
    val padded = payload.trimEnd('=').let { it + "=".repeat((4 - it.length % 4) % 4) }
    val claims = Json.parseToJsonElement(Base64.UrlSafe.decode(padded).decodeToString()).jsonObject
    val sub = claims["sub"]?.jsonPrimitive?.takeIf { it.isString }?.content?.takeIf(String::isNotBlank) ?: return@runCatching null
    val sid = claims["sid"]?.jsonPrimitive?.takeIf { it.isString }?.content?.takeIf(String::isNotBlank) ?: return@runCatching null
    val exp = claims["exp"]?.jsonPrimitive?.longOrNull ?: return@runCatching null
    if (exp <= 0 || exp > Long.MAX_VALUE / 1000) return@runCatching null
    Triple(sub, sid, exp * 1000)
}.getOrNull()

internal fun offlineProfileMatches(cached: VerifiedOfflineProfile, identity: Triple<String, String, Long>, origin: String, now: Long): Boolean =
    cached.accountId == identity.first && cached.sessionId == identity.second && cached.origin == origin.trimEnd('/') &&
        now >= cached.confirmedAt && now - cached.confirmedAt < VerifiedOfflineProfileStore.MAX_AGE_MS &&
        now < minOf(cached.tokenExpiresAt, identity.third) && !cached.state.familyEnabled && !cached.state.locked &&
        cached.state.profiles.size == 1 && cached.state.profiles.single().let { it.isPrimary && !it.isChild && it.id == cached.state.activeProfileId }

internal fun isOfflineTransportFailure(error: Throwable): Boolean {
    if (error is ViewingFeaturesException || error is kotlinx.coroutines.CancellationException) return false
    return generateSequence(error) { it.cause }.any {
        it is IOException || it::class.simpleName in setOf("ConnectTimeoutException", "SocketTimeoutException", "HttpRequestTimeoutException")
    }
}
