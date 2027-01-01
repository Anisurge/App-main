package com.r3ap3redit.anisurgex.data.services

import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.r3ap3redit.anisurgex.data.models.BffIntegrationsPayload
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TrackerCredentialStorageTest {
    @Test
    fun credentialsLiveInOneAccountNamespace() {
        val prefs = mutablePreferencesOf(stringPreferencesKey("tracker_credentials_v2:account") to "{}")
        assertEquals(BffIntegrationsPayload(), TrackerCredentialStorage.read(prefs).credentials)
        TrackerCredentialStorage.write(prefs, BffIntegrationsPayload(malAccessToken = "owned"))
        assertEquals("owned", TrackerCredentialStorage.read(prefs).credentials.malAccessToken)
    }

    @Test
    fun legacyCredentialKeysAreNeverRead() {
        val prefs = mutablePreferencesOf(stringPreferencesKey("mal_access_token") to "legacy")
        assertNull(TrackerCredentialStorage.read(prefs).credentials.malAccessToken)
        TrackerCredentialStorage.write(prefs, BffIntegrationsPayload(malAccessToken = "owned"))
        assertEquals("legacy", prefs[stringPreferencesKey("mal_access_token")])
        assertEquals("owned", TrackerCredentialStorage.read(prefs).credentials.malAccessToken)
    }
}
