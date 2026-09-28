package com.r3ap3redit.anisurgex.data.services

/** OAuth returns without account state are accepted only by the primary profile that started them. */
object TrackerLinkAttempt {
    private val attempts = mutableMapOf<String, ViewingScope>()
    fun begin(provider: String, expected: ViewingScope) = synchronized(attempts) {
        if (AnisurgeApi.isCurrentScope(expected, primaryOnly = true)) attempts[provider] = expected
    }
    fun consume(provider: String): ViewingScope? = synchronized(attempts) {
        attempts.remove(provider)?.takeIf { AnisurgeApi.isCurrentScope(it, primaryOnly = true) }
    }
}
