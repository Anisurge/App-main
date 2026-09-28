package com.r3ap3redit.anisurgex.data.services

import com.r3ap3redit.anisurgex.data.models.BffIntegrationsPayload
import com.r3ap3redit.anisurgex.data.models.BffIntegrationsResponse
import com.r3ap3redit.anisurgex.data.services.AnisurgeApi.applyAnisurgeAuth
import com.r3ap3redit.anisurgex.data.services.AnisurgeApi.requireViewingScope
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class IntegrationsSyncService(
    private val httpClient: HttpClient,
    private val sessionStore: SessionStore,
    private val settingsStore: SettingsStore,
) {
    private val json = Json { explicitNulls = true; encodeDefaults = true }

    suspend fun pushFromLocal(expected: ViewingScope? = ViewingProfileContext.snapshotExpectation()): Boolean {
        if (!AnisurgeApi.isCurrentScope(expected, primaryOnly = true)) return false
        val payload = settingsStore.trackerCredentials(expected) ?: return false
        return patchRaw(expected, json.encodeToString(payload))
    }
    suspend fun clearMalOnServer(expected: ViewingScope? = ViewingProfileContext.snapshotExpectation()) = patchRaw(expected,
        """{"malAccessToken":null,"malRefreshToken":null,"malExpiresAt":null,"malUsername":null,"malId":null}""")
    suspend fun clearAnilistOnServer(expected: ViewingScope? = ViewingProfileContext.snapshotExpectation()) = patchRaw(expected,
        """{"anilistAccessToken":null,"anilistExpiresAt":null,"anilistUsername":null,"anilistId":null}""")
    suspend fun pushDiscordTokenToServer(token: String, expected: ViewingScope? = ViewingProfileContext.snapshotExpectation()) =
        patchRaw(expected, "{\"discordToken\":${json.encodeToString(token)}}")
    suspend fun clearDiscordTokenOnServer(expected: ViewingScope? = ViewingProfileContext.snapshotExpectation()) = patchRaw(expected, """{"discordToken":null}""")
    suspend fun clearLunarOnServer(expected: ViewingScope? = ViewingProfileContext.snapshotExpectation()) = patchRaw(expected,
        """{"lunarAccessToken":null,"lunarRefreshToken":null,"lunarExpiresAt":null,"lunarUserId":null,"lunarUsername":null}""")

    suspend fun restoreFromServer(expected: ViewingScope? = ViewingProfileContext.snapshotExpectation()): Boolean {
        if (!AnisurgeApi.isCurrentScope(expected, primaryOnly = true)) return false
        val session = sessionStore.get() ?: return false
        if (!AnisurgeApi.isCurrentScope(expected, session, primaryOnly = true)) return false
        return try {
            val response = httpClient.get("${AnisurgeApi.v1Base}/me/integrations") {
                requireViewingScope(session, expected, primaryOnly = true)
                applyAnisurgeAuth(session)
            }
            if (!response.status.isSuccess()) return false
            val remote = response.body<BffIntegrationsResponse>().integrations
            if (!AnisurgeApi.isCurrentScope(expected, session, primaryOnly = true)) return false
            val local = settingsStore.trackerCredentials(expected) ?: BffIntegrationsPayload()
            val merged = remote.copy(
                malAccessToken = remote.malAccessToken ?: local.malAccessToken,
                malRefreshToken = remote.malRefreshToken ?: local.malRefreshToken,
                malExpiresAt = remote.malExpiresAt ?: local.malExpiresAt,
                malUsername = remote.malUsername ?: local.malUsername,
                anilistAccessToken = remote.anilistAccessToken ?: local.anilistAccessToken,
                anilistExpiresAt = remote.anilistExpiresAt ?: local.anilistExpiresAt,
                anilistUsername = remote.anilistUsername ?: local.anilistUsername,
                lunarAccessToken = remote.lunarAccessToken ?: local.lunarAccessToken,
                lunarRefreshToken = remote.lunarRefreshToken ?: local.lunarRefreshToken,
                lunarExpiresAt = remote.lunarExpiresAt ?: local.lunarExpiresAt,
                lunarUserId = remote.lunarUserId ?: local.lunarUserId,
                lunarUsername = remote.lunarUsername ?: local.lunarUsername,
                discordToken = remote.discordToken ?: local.discordToken,
                trackerAutoSync = remote.trackerAutoSync ?: local.trackerAutoSync,
            )
            settingsStore.updateTrackerCredentials(expected) { merged }
            if (merged != remote) pushFromLocal(expected)
            AnisurgeApi.isCurrentScope(expected, primaryOnly = true)
        } catch (cancelled: CancellationException) { throw cancelled }
        catch (_: Exception) { false }
    }

    private suspend fun patchRaw(expected: ViewingScope?, body: String): Boolean {
        if (!AnisurgeApi.isCurrentScope(expected, primaryOnly = true)) return false
        val session = sessionStore.get() ?: return false
        if (!AnisurgeApi.isCurrentScope(expected, session, primaryOnly = true)) return false
        return try {
            val response = httpClient.patch("${AnisurgeApi.v1Base}/me/integrations") {
                requireViewingScope(session, expected, primaryOnly = true)
                applyAnisurgeAuth(session)
                contentType(ContentType.Application.Json)
                setBody(body)
            }
            response.status.isSuccess() && AnisurgeApi.isCurrentScope(expected, session, primaryOnly = true)
        } catch (cancelled: CancellationException) { throw cancelled }
        catch (_: Exception) { false }
    }
}
