package com.r3ap3redit.anisurgex.data.services

import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.SessionInfo
import com.r3ap3redit.anisurgex.platform.AppVersion
import com.r3ap3redit.anisurgex.platform.deviceSessionMeta

internal object AnisurgeApi {
    private var _customBaseUrl: String? = null

    val v1Base: String
        get() = "${_customBaseUrl ?: AppComponent.ANISURGE_API_URL}/v1"

    fun setBaseUrl(url: String) { _customBaseUrl = url.trimEnd('/').ifBlank { null } }

    val resolvedBaseUrl: String
        get() = _customBaseUrl ?: AppComponent.ANISURGE_API_URL

    val isCustomDomain: Boolean
        get() = _customBaseUrl != null

    /** Device labels for login-session tracking (Settings → Sessions). */
    fun HttpRequestBuilder.applyDeviceSessionHeaders() {
        val meta = deviceSessionMeta()
        header("X-Device-Name", meta.deviceName)
        header("X-Device-Os", meta.os)
        header("X-App-Version", AppVersion)
    }

    fun HttpRequestBuilder.applyAnisurgeAuth(session: SessionInfo) {
        val jwt = session.anisurgeToken?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Missing Anisurge session token")
        header(HttpHeaders.Authorization, "Bearer $jwt")
        applyDeviceSessionHeaders()
    }

    fun HttpRequestBuilder.applyProjectRAuth(session: SessionInfo) {
        header(HttpHeaders.Authorization, "Bearer ${session.token}")
    }
}
