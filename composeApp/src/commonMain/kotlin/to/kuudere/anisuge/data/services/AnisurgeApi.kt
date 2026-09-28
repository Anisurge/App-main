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
        // HTTP headers must stay Latin-1/printable ASCII — Ktor throws on U+00B7 etc.
        header("X-Device-Name", headerSafe(meta.deviceName))
        header("X-Device-Os", headerSafe(meta.os))
        header("X-App-Version", headerSafe(AppVersion))
    }

    private fun headerSafe(value: String): String =
        value.map { ch ->
            when {
                ch.code in 0x20..0x7E -> ch
                ch == '·' || ch == '•' || ch == '–' || ch == '—' -> '-'
                else -> ' '
            }
        }.joinToString("")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(120)

    const val VIEWING_PROFILE_HEADER = "X-Viewing-Profile"

    /** Unknown/loading/locked is never primary. A captured session must also belong to this scope. */
    fun isCurrentScope(
        expected: ViewingScope?,
        session: SessionInfo? = null,
        primaryOnly: Boolean = false,
    ): Boolean = expected != null && !ViewingProfileContext.state.value.offlineMode &&
        (!primaryOnly || (expected.isPrimary && !expected.isChild)) &&
        ViewingProfileContext.isCurrent(expected) &&
        (session == null || ViewingProfileContext.matchesSession(expected, session))

    /** Call immediately before dispatch and again after each suspension before using private data. */
    fun requireCurrentScope(expected: ViewingScope?, session: SessionInfo? = null, primaryOnly: Boolean = false) {
        check(isCurrentScope(expected, session, primaryOnly)) { "Viewing profile changed or is locked" }
    }

    fun HttpRequestBuilder.requireViewingScope(
        session: SessionInfo,
        expected: ViewingScope?,
        primaryOnly: Boolean = false,
    ) {
        requireCurrentScope(expected, session, primaryOnly)
        val profileId = checkNotNull(expected).profileId
        val existing = headers[VIEWING_PROFILE_HEADER]
        check(existing == null || existing == profileId) { "Viewing profile expectation mismatch" }
        if (existing == null) header(VIEWING_PROFILE_HEADER, profileId)
    }

    fun HttpRequestBuilder.applyAnisurgeAuth(session: SessionInfo) {
        val jwt = session.anisurgeToken?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Missing Anisurge session token")
        header(HttpHeaders.Authorization, "Bearer $jwt")
        // Do not overwrite a caller's captured expectation with a newer selected profile.
        // Bootstrap /me and auth still work before the profile state is known.
        if (!headers.contains(VIEWING_PROFILE_HEADER)) {
            ViewingProfileContext.snapshotExpectation()
                ?.takeIf { ViewingProfileContext.matchesSession(it, session) }
                ?.let { header(VIEWING_PROFILE_HEADER, it.profileId) }
        }
        applyDeviceSessionHeaders()
    }

    /** Catalog remains public for secondary/unknown profiles; never send the parent's bearer. */
    fun HttpRequestBuilder.applyProjectRAuth(
        session: SessionInfo,
        expected: ViewingScope? = ViewingProfileContext.snapshotExpectation(),
    ) {
        if (isCurrentScope(expected, session, primaryOnly = true) && session.token.isNotBlank()) {
            header(HttpHeaders.Authorization, "Bearer ${session.token}")
        } else {
            headers.remove(HttpHeaders.Authorization)
        }
    }
}
