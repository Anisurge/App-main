package com.r3ap3redit.anisurgex.data.services

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import com.r3ap3redit.anisurgex.AppComponent
import kotlinx.serialization.json.Json
import com.r3ap3redit.anisurgex.data.models.BffErrorResponse
import com.r3ap3redit.anisurgex.data.models.CurrentUserResponse
import com.r3ap3redit.anisurgex.data.models.NotificationCountResponse
import com.r3ap3redit.anisurgex.data.models.NotificationsResponse
import com.r3ap3redit.anisurgex.data.models.PasswordChangeRequest
import com.r3ap3redit.anisurgex.data.models.PasswordChangeResponse
import com.r3ap3redit.anisurgex.data.models.ProfileUpdateRequest
import com.r3ap3redit.anisurgex.data.models.ProfileUpdateResponse
import com.r3ap3redit.anisurgex.data.models.SessionInfo
import com.r3ap3redit.anisurgex.data.models.UserSettings
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import com.r3ap3redit.anisurgex.data.services.AnisurgeApi.applyAnisurgeAuth
import com.r3ap3redit.anisurgex.data.services.AnisurgeApi.applyProjectRAuth
import com.r3ap3redit.anisurgex.data.services.AnisurgeApi.requireViewingScope

class SettingsService(
    private val sessionStore: SessionStore,
    private val httpClient: HttpClient,
) {
    private val json = Json { ignoreUnknownKeys = true }

    private suspend fun primarySession(expected: ViewingScope?): SessionInfo? {
        if (!AnisurgeApi.isCurrentScope(expected, primaryOnly = true)) return null
        return sessionStore.get()?.takeIf { AnisurgeApi.isCurrentScope(expected, it, primaryOnly = true) }
    }

    suspend fun getUserProfile(expected: ViewingScope? = ViewingProfileContext.snapshotExpectation()): CurrentUserResponse? {
        return try {
            val stored = primarySession(expected) ?: return null
            val response = httpClient.get("${AppComponent.PROJECT_R_BASE_URL}/user") {
                AnisurgeApi.requireCurrentScope(expected, stored, primaryOnly = true)
                applyProjectRAuth(stored, expected)
            }
            if (!response.status.isSuccess()) return null
            response.body<CurrentUserResponse>().takeIf { AnisurgeApi.isCurrentScope(expected, stored, primaryOnly = true) }
        } catch (e: Exception) {
            println("[SettingsService] getUserProfile error: ${e.message}")
            null
        }
    }

    suspend fun updateProfile(
        request: ProfileUpdateRequest,
        expected: ViewingScope? = ViewingProfileContext.snapshotExpectation(),
    ): ProfileUpdateResponse? {
        return try {
            val stored = primarySession(expected) ?: return null
            val response = httpClient.patch("${AppComponent.PROJECT_R_BASE_URL}/user") {
                AnisurgeApi.requireCurrentScope(expected, stored, primaryOnly = true)
                applyProjectRAuth(stored, expected)
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            if (!response.status.isSuccess()) return null
            response.body<ProfileUpdateResponse>().takeIf { AnisurgeApi.isCurrentScope(expected, stored, primaryOnly = true) }
        } catch (e: Exception) {
            println("[SettingsService] updateProfile error: ${e.message}")
            null
        }
    }

    /** Account settings are primary-only. Child playback preferences remain in SettingsStore. */
    suspend fun getSettings(expected: ViewingScope? = ViewingProfileContext.snapshotExpectation()): UserSettings? {
        return try {
            val stored = primarySession(expected) ?: return null
            val response = httpClient.get("${AppComponent.PROJECT_R_BASE_URL}/user/settings") {
                AnisurgeApi.requireCurrentScope(expected, stored, primaryOnly = true)
                applyProjectRAuth(stored, expected)
            }
            if (!response.status.isSuccess()) return null
            response.body<UserSettings>().takeIf { AnisurgeApi.isCurrentScope(expected, stored, primaryOnly = true) }
        } catch (e: Exception) {
            println("[SettingsService] getSettings error: ${e.message}")
            null
        }
    }

    suspend fun updateSettings(
        settings: UserSettings,
        expected: ViewingScope? = ViewingProfileContext.snapshotExpectation(),
    ): UserSettings? {
        return try {
            val stored = primarySession(expected) ?: return null
            val response = httpClient.patch("${AppComponent.PROJECT_R_BASE_URL}/user/settings") {
                AnisurgeApi.requireCurrentScope(expected, stored, primaryOnly = true)
                applyProjectRAuth(stored, expected)
                contentType(ContentType.Application.Json)
                setBody(settings)
            }
            if (!response.status.isSuccess()) return null
            response.body<UserSettings>().takeIf { AnisurgeApi.isCurrentScope(expected, stored, primaryOnly = true) }
        } catch (e: Exception) {
            println("[SettingsService] updateSettings error: ${e.message}")
            null
        }
    }

    suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
        expected: ViewingScope? = ViewingProfileContext.snapshotExpectation(),
    ): PasswordChangeResponse? {
        return try {
            val stored = primarySession(expected)
                ?: return PasswordChangeResponse(success = false, message = "Unlock the primary profile first")
            val response = httpClient.post("${AnisurgeApi.v1Base}/me/password") {
                requireViewingScope(stored, expected, primaryOnly = true)
                applyAnisurgeAuth(stored)
                contentType(ContentType.Application.Json)
                setBody(PasswordChangeRequest(currentPassword, newPassword))
            }
            if (!AnisurgeApi.isCurrentScope(expected, stored, primaryOnly = true)) return null
            if (response.status.isSuccess()) {
                response.body<PasswordChangeResponse>().takeIf { AnisurgeApi.isCurrentScope(expected, stored, primaryOnly = true) }
            } else {
                val message = runCatching {
                    json.decodeFromString<BffErrorResponse>(response.bodyAsText()).displayMessage()
                }.getOrElse { "Failed to change password (${response.status.value})" }
                PasswordChangeResponse(success = false, message = message)
                    .takeIf { AnisurgeApi.isCurrentScope(expected, stored, primaryOnly = true) }
            }
        } catch (e: Exception) {
            println("[SettingsService] changePassword error: ${e.message}")
            PasswordChangeResponse(success = false, message = e.message ?: "Failed to change password")
        }
    }

    suspend fun getNotificationCount(expected: ViewingScope? = ViewingProfileContext.snapshotExpectation()): NotificationCountResponse? {
        return try {
            val stored = primarySession(expected) ?: return null
            val response = httpClient.get("${AppComponent.PROJECT_R_BASE_URL}/notifications/count") {
                AnisurgeApi.requireCurrentScope(expected, stored, primaryOnly = true)
                applyProjectRAuth(stored, expected)
            }
            if (!response.status.isSuccess()) return null
            response.body<NotificationCountResponse>().takeIf { AnisurgeApi.isCurrentScope(expected, stored, primaryOnly = true) }
        } catch (e: Exception) {
            println("[SettingsService] getNotificationCount error: ${e.message}")
            null
        }
    }

    suspend fun getNotifications(
        type: String,
        page: Int = 1,
        typeQuery: String? = null,
        expected: ViewingScope? = ViewingProfileContext.snapshotExpectation(),
    ): NotificationsResponse? {
        return try {
            val stored = primarySession(expected) ?: return null
            val response = httpClient.get("${AppComponent.PROJECT_R_BASE_URL}/notifications/$type") {
                AnisurgeApi.requireCurrentScope(expected, stored, primaryOnly = true)
                applyProjectRAuth(stored, expected)
                parameter("page", page)
                typeQuery?.let { parameter("type", it) }
            }
            if (!response.status.isSuccess()) return null
            response.body<NotificationsResponse>().takeIf { AnisurgeApi.isCurrentScope(expected, stored, primaryOnly = true) }
        } catch (e: Exception) {
            println("[SettingsService] getNotifications error: ${e.message}")
            null
        }
    }

    suspend fun markAllNotificationsRead(
        type: String = "",
        expected: ViewingScope? = ViewingProfileContext.snapshotExpectation(),
    ): Boolean {
        return try {
            val stored = primarySession(expected) ?: return false
            val body = buildJsonObject {
                if (type.isNotBlank()) put("type", type)
            }
            val response = httpClient.post("${AppComponent.PROJECT_R_BASE_URL}/notifications/mark-all-read") {
                AnisurgeApi.requireCurrentScope(expected, stored, primaryOnly = true)
                applyProjectRAuth(stored, expected)
                contentType(ContentType.Application.Json)
                setBody(body.toString())
            }
            response.status.isSuccess() && AnisurgeApi.isCurrentScope(expected, stored, primaryOnly = true)
        } catch (e: Exception) {
            println("[SettingsService] markAllNotificationsRead error: ${e.message}")
            false
        }
    }
}
