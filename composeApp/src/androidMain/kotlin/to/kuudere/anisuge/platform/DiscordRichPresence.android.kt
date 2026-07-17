package com.r3ap3redit.anisurgex.platform

import android.app.Activity
import android.content.Context
import android.net.Uri
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.BuildConfig
import com.r3ap3redit.anisurgex.platform.discord.DiscordActivity
import com.r3ap3redit.anisurgex.platform.discord.DiscordAuth
import com.r3ap3redit.anisurgex.platform.discord.DiscordTokenStore
import com.r3ap3redit.anisurgex.platform.discord.DiscordGateway
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

actual object DiscordRichPresenceManager {
    private const val OAUTH_MARKER = "oauth"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val connectionMutex = Mutex()
    private val auth = DiscordAuth()

    @Volatile private var tokenStore: DiscordTokenStore? = null
    @Volatile private var enabled = false
    @Volatile private var authenticated = false
    @Volatile private var usingUserToken = false
    @Volatile private var lastActivity: DiscordPresenceActivity? = null

    private val gateway: DiscordGateway = DiscordGateway(
        httpClient = AppComponent.httpClient,
        scope = scope,
        tokenProvider = { tokenStore?.accessToken() ?: tokenStore?.userToken() },
        onReady = { lastActivity?.let(::sendActivity) },
        onInvalidToken = ::refreshGatewayToken,
    )

    actual val availability = DiscordPresenceAvailability(
        supported = BuildConfig.DISCORD_CLIENT_ID.isNotBlank(),
        status = "Discord user-token (Kizzy-style) or OAuth",
    )

    actual val isAuthenticated: Boolean get() = authenticated

    val isUsingUserToken: Boolean get() = usingUserToken

    fun isConnected(): Boolean = authenticated && enabled && gateway.ready

    fun initialize(context: Context) {
        if (tokenStore != null) return
        tokenStore = DiscordTokenStore(context)
    }

    fun authorize(activity: Activity, onComplete: (Boolean) -> Unit) {
        if (!availability.supported) {
            onComplete(false)
            return
        }
        initialize(activity.applicationContext)
        scope.launch {
            val result = runCatching {
                val tokens = auth.authorize(activity)
                val store = tokenStore ?: error("Discord token store is unavailable")
                store.store(tokens)
                check(store.accessToken() != null) { "Discord access token was not persisted" }
                usingUserToken = false
                authenticated = true
                reconnect()
            }
            result.exceptionOrNull()?.let { error ->
                android.util.Log.e("DiscordOAuth", "Authorization failed: ${error.message}", error)
            }
            activity.runOnUiThread { onComplete(result.isSuccess) }
        }
    }

    actual fun authenticateUserToken(rawToken: String) {
        if (!availability.supported || rawToken.isBlank()) return
        val store = tokenStore ?: return
        scope.launch {
            store.storeUserToken(rawToken)
            store.clear() // clear any old oauth tokens to avoid confusion
            usingUserToken = true
            authenticated = true
            val enabled = this@DiscordRichPresenceManager.enabled
            if (enabled) gateway.connect()
        }
    }

    fun handleOAuthCallback(uri: Uri?) {
        if (uri != null) auth.handleCallback(uri)
    }

    actual fun authenticate(token: String) {
        if (!availability.supported || token.isBlank()) return
        if (tokenStore == null) return
        scope.launch {
            if (token == OAUTH_MARKER) {
                authenticated = tokenStore?.accessToken() != null
                usingUserToken = false
            } else {
                // Older releases stored a Discord client token in DataStore. Do not reuse it:
                // it is not an OAuth session and must not be copied into KeyStore or the BFF.
                authenticated = false
            }
            if (authenticated && !usingUserToken) refreshAndReconnect()
        }
    }

    actual fun configure(enabled: Boolean) {
        this.enabled = enabled && availability.supported
        if (!this.enabled) {
            gateway.clear()
        } else if (authenticated) {
            gateway.connect()
            lastActivity?.let(::sendActivity)
        }
    }

    actual fun logout() {
        enabled = false
        authenticated = false
        usingUserToken = false
        lastActivity = null
        gateway.disconnect()
        tokenStore?.clear()
    }

    actual fun update(activity: DiscordPresenceActivity) {
        if (!enabled || !authenticated) return
        lastActivity = activity
        sendActivity(activity)
    }

    actual fun clear() {
        lastActivity = null
        gateway.clear()
    }

    actual fun shutdown() {
        gateway.disconnect()
        auth.close()
    }

    private fun sendActivity(activity: DiscordPresenceActivity) {
        if (!enabled) return
        gateway.update(
            DiscordActivity(
                details = activity.details.trim().ifBlank { "Watching anime" },
                state = activity.state.trim().ifBlank { "On Anisurge" },
                startTimestampMillis = activity.startTimestampMillis,
                endTimestampMillis = activity.endTimestampMillis,
            ),
        )
    }

    private fun refreshGatewayToken() {
        scope.launch {
            gateway.disconnect()
            refreshAndReconnect(force = true)
        }
    }

    private suspend fun reconnect() {
        connectionMutex.withLock {
            if (enabled) gateway.connect()
        }
    }

    private suspend fun refreshAndReconnect(force: Boolean = false) {
        connectionMutex.withLock {
            val store = tokenStore ?: return
            val refresh = store.refreshToken()
            val expiresSoon = store.expiresAtMillis() <= System.currentTimeMillis() + 60 * 60 * 1_000L
            if ((force || expiresSoon) && !refresh.isNullOrBlank()) {
                val refreshed = runCatching { auth.refresh(refresh) }.getOrNull()
                if (refreshed == null) {
                    logout()
                    return
                }
                store.store(refreshed)
            }
            authenticated = store.accessToken() != null
            if (enabled && authenticated) gateway.connect()
        }
    }
}
