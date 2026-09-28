package com.r3ap3redit.anisurgex.data.services

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.r3ap3redit.anisurgex.data.models.BffIntegrationsPayload
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
internal data class TrackerCredentialState(val credentials: BffIntegrationsPayload = BffIntegrationsPayload())

internal object TrackerCredentialStorage {
    private val json = Json { ignoreUnknownKeys = true }
    fun namespace(expected: ViewingScope?, current: ViewingScope?): String? =
        expected?.takeIf { it == current && it.isPrimary && !it.isChild && !ViewingProfileContext.state.value.offlineMode }
            ?.let(ViewingProfileContext::storageKey)

    fun read(preferences: Preferences, expected: ViewingScope?, current: ViewingScope?): TrackerCredentialState? {
        val owner = namespace(expected, current) ?: return null
        return preferences[stringPreferencesKey("tracker_credentials_v2:$owner")]
            ?.let { runCatching { json.decodeFromString<TrackerCredentialState>(it) }.getOrNull() }
            ?: TrackerCredentialState()
    }

    fun write(preferences: MutablePreferences, expected: ViewingScope, current: ViewingScope?, credentials: BffIntegrationsPayload) {
        val owner = namespace(expected, current) ?: return
        preferences[stringPreferencesKey("tracker_credentials_v2:$owner")] = json.encodeToString(TrackerCredentialState(credentials))
    }
}
