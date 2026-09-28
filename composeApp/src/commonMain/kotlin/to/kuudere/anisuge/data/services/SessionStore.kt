package com.r3ap3redit.anisurgex.data.services

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.coroutines.flow.Flow
import androidx.datastore.preferences.core.emptyPreferences
import com.r3ap3redit.anisurgex.data.models.SessionInfo

class SessionStore(private val dataStore: DataStore<Preferences>) {
    val verifiedOfflineProfiles = VerifiedOfflineProfileStore(dataStore)
    companion object {
        private val SESSION_KEY = stringPreferencesKey("session_info")
        private const val PROJECT_R_PREFIX = "project_r_"
        private val json = Json { ignoreUnknownKeys = true }
    }

    val sessionFlow: Flow<SessionInfo?> = dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
            prefs[SESSION_KEY]?.let {
                try { json.decodeFromString<SessionInfo>(it) } catch (_: Exception) { null }
            }
        }

    suspend fun save(session: SessionInfo) {
        runCatching {
            dataStore.edit { prefs ->
                val previous = prefs[SESSION_KEY]?.let { runCatching { json.decodeFromString<SessionInfo>(it) }.getOrNull() }
                if (previous == null || strictSessionIdentity(previous)?.let { it.first to it.second } !=
                    strictSessionIdentity(session)?.let { it.first to it.second }) {
                    prefs.remove(stringPreferencesKey("verified_offline_primary_profile"))
                }
                prefs[SESSION_KEY] = json.encodeToString(session)
            }
            ViewingProfileContext.onSessionChanged(session)
        }
    }

    suspend fun get(): SessionInfo? {
        // Match sessionFlow: never let a missing preferences file crash callers.
        return dataStore.data
            .catch { emit(emptyPreferences()) }
            .map { it[SESSION_KEY] }
            .firstOrNull()
            ?.let {
                try { json.decodeFromString<SessionInfo>(it) } catch (_: Exception) { null }
            }
    }

    suspend fun clear() {
        runCatching {
            dataStore.edit {
                it.remove(SESSION_KEY)
                it.remove(stringPreferencesKey("verified_offline_primary_profile"))
            }
            ViewingProfileContext.onSessionChanged(null)
        }
    }

    /**
     * Sliding-session renewal: swap in a fresh Anisurge JWT while keeping the
     * Project-R token. No-op (returns current) when the token already matches.
     */
    suspend fun updateAnisurgeToken(newToken: String): SessionInfo? {
        if (newToken.isBlank()) return null
        var updated: SessionInfo? = null
        runCatching {
            dataStore.edit { prefs ->
                val current = prefs[SESSION_KEY]?.let {
                    try { json.decodeFromString<SessionInfo>(it) } catch (_: Exception) { null }
                } ?: return@edit
                if (current.anisurgeToken == newToken) {
                    updated = current
                    return@edit
                }
                val next = current.copy(anisurgeToken = newToken)
                val before = strictSessionIdentity(current) ?: return@edit
                val after = strictSessionIdentity(next) ?: return@edit
                if (before.first != after.first || before.second != after.second) return@edit
                prefs[SESSION_KEY] = json.encodeToString(next)
                updated = next
            }
        }
        return updated
    }

    suspend fun updateProjectRToken(token: String, expected: ViewingScope): SessionInfo? {
        if (!token.startsWith(PROJECT_R_PREFIX)) return null
        var updated: SessionInfo? = null
        dataStore.edit { prefs ->
            val current = prefs[SESSION_KEY]?.let {
                runCatching { json.decodeFromString<SessionInfo>(it) }.getOrNull()
            } ?: return@edit
            if (!ViewingProfileContext.isCurrent(expected) || !expected.isPrimary ||
                !ViewingProfileContext.matchesSession(expected, current)) return@edit
            updated = current.copy(token = token)
            prefs[SESSION_KEY] = json.encodeToString(updated!!)
        }
        return updated
    }

    fun isValid(session: SessionInfo): Boolean {
        return session.token.isNotBlank() &&
            session.token.startsWith(PROJECT_R_PREFIX) &&
            !session.anisurgeToken.isNullOrBlank()
    }

    fun hasProjectRToken(session: SessionInfo): Boolean {
        return session.token.isNotBlank() && session.token.startsWith(PROJECT_R_PREFIX)
    }

    /** Pre-BFF installs: ReAnime token only — user must sign in again for an Anisurge JWT. */
    fun requiresBffRelogin(session: SessionInfo): Boolean {
        return hasProjectRToken(session) && session.anisurgeToken.isNullOrBlank()
    }
}
