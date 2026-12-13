package com.r3ap3redit.anisurgex.data.services

import com.r3ap3redit.anisurgex.data.models.ReelCommentAddRequest
import com.r3ap3redit.anisurgex.data.models.ReelCommentAddResponse
import com.r3ap3redit.anisurgex.data.models.ReelCommentDeleteResponse
import com.r3ap3redit.anisurgex.data.models.ReelCommentsPage
import com.r3ap3redit.anisurgex.data.models.ReelReactionRequest
import com.r3ap3redit.anisurgex.data.models.ReelReactionResponse
import com.r3ap3redit.anisurgex.data.models.ReelViewRequest
import com.r3ap3redit.anisurgex.data.models.ReelsFeedResponse
import com.r3ap3redit.anisurgex.data.services.AnisurgeApi.applyAnisurgeAuth
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Reels feed client. Feed reads work anonymously; reactions, views and events
 * need the Anisurge JWT, so those calls are skipped when nobody is signed in.
 */
class ReelsService(
    private val sessionStore: SessionStore,
    private val httpClient: HttpClient,
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val baseUrl = "${AnisurgeApi.v1Base}/reels"

    suspend fun feed(
        cursor: String? = null,
        limit: Int = 10,
        category: String? = null,
    ): Result<ReelsFeedResponse> = runCatching {
        // Feed reads work anonymously: attach the JWT only when one exists.
        val session = sessionStore.get()
        val response = httpClient.get("$baseUrl/feed") {
            if (!session?.anisurgeToken.isNullOrBlank()) applyAnisurgeAuth(session)
            parameter("limit", limit)
            cursor?.takeIf { it.isNotBlank() }?.let { parameter("cursor", it) }
            category?.takeIf { it.isNotBlank() }?.let { parameter("category", it) }
            header(HttpHeaders.Accept, ContentType.Application.Json.toString())
        }
        if (!response.status.isSuccess()) error("Tsuki failed to load (${response.status.value})")
        response.body<ReelsFeedResponse>()
    }

    suspend fun react(shortcode: String, reaction: String?): Result<ReelReactionResponse> = runCatching {
        val stored = sessionStore.get() ?: error("Not signed in")
        val response = httpClient.put("$baseUrl/$shortcode/reaction") {
            applyAnisurgeAuth(stored)
            contentType(ContentType.Application.Json)
            setBody(json.encodeToString(ReelReactionRequest.serializer(), ReelReactionRequest(reaction)))
        }
        if (!response.status.isSuccess()) error("Reaction failed (${response.status.value})")
        response.body<ReelReactionResponse>()
    }

    suspend fun like(shortcode: String, on: Boolean): Result<ReelReactionResponse> = runCatching {
        val stored = sessionStore.get() ?: error("Not signed in")
        val url = "$baseUrl/$shortcode/like"
        val response = if (on) {
            httpClient.post(url) { applyAnisurgeAuth(stored) }
        } else {
            httpClient.delete(url) { applyAnisurgeAuth(stored) }
        }
        if (!response.status.isSuccess()) error("Like failed (${response.status.value})")
        response.body<ReelReactionResponse>()
    }

    suspend fun dislike(shortcode: String, on: Boolean): Result<ReelReactionResponse> = runCatching {
        val stored = sessionStore.get() ?: error("Not signed in")
        val url = "$baseUrl/$shortcode/dislike"
        val response = if (on) {
            httpClient.post(url) { applyAnisurgeAuth(stored) }
        } else {
            httpClient.delete(url) { applyAnisurgeAuth(stored) }
        }
        if (!response.status.isSuccess()) error("Dislike failed (${response.status.value})")
        response.body<ReelReactionResponse>()
    }

    /** Best-effort watch signal; failures are ignored by the caller. */
    suspend fun view(shortcode: String, watchMs: Long, durationMs: Long) {
        runCatching {
            val stored = sessionStore.get() ?: return
            httpClient.post("$baseUrl/$shortcode/view") {
                applyAnisurgeAuth(stored)
                contentType(ContentType.Application.Json)
                setBody(
                    json.encodeToString(
                        ReelViewRequest.serializer(),
                        ReelViewRequest(watchMs = watchMs, durationMs = durationMs),
                    )
                )
            }
        }
    }

    /** Comment reads work anonymously; the JWT only decides `is_mine`, so attach it when present. */
    suspend fun comments(
        shortcode: String,
        cursor: String? = null,
        limit: Int = 20,
    ): Result<ReelCommentsPage> = runCatching {
        val session = sessionStore.get()
        val response = httpClient.get("$baseUrl/$shortcode/comments") {
            if (!session?.anisurgeToken.isNullOrBlank()) applyAnisurgeAuth(session)
            parameter("limit", limit)
            cursor?.takeIf { it.isNotBlank() }?.let { parameter("cursor", it) }
            header(HttpHeaders.Accept, ContentType.Application.Json.toString())
        }
        if (!response.status.isSuccess()) error("Reel comments failed (${response.status.value})")
        response.body<ReelCommentsPage>()
    }

    suspend fun addComment(shortcode: String, content: String): Result<ReelCommentAddResponse> = runCatching {
        val stored = sessionStore.get() ?: error("Not signed in")
        val response = httpClient.post("$baseUrl/$shortcode/comments") {
            applyAnisurgeAuth(stored)
            contentType(ContentType.Application.Json)
            setBody(json.encodeToString(ReelCommentAddRequest.serializer(), ReelCommentAddRequest(content)))
        }
        if (!response.status.isSuccess()) error(apiError(response, "Comment failed"))
        response.body<ReelCommentAddResponse>()
    }

    suspend fun deleteComment(shortcode: String, commentId: String): Result<ReelCommentDeleteResponse> = runCatching {
        val stored = sessionStore.get() ?: error("Not signed in")
        val response = httpClient.delete("$baseUrl/$shortcode/comments/$commentId") {
            applyAnisurgeAuth(stored)
        }
        if (!response.status.isSuccess()) error(apiError(response, "Delete failed"))
        response.body<ReelCommentDeleteResponse>()
    }

    /** Surfaces the BFF's `{"error": "..."}` text (e.g. the staff-only-links rule) over a bare status. */
    private suspend fun apiError(response: HttpResponse, fallback: String): String {
        val message = runCatching {
            json.parseToJsonElement(response.bodyAsText()).jsonObject["error"]?.jsonPrimitive?.contentOrNull
        }.getOrNull()
        return message?.takeIf { it.isNotBlank() } ?: "$fallback (${response.status.value})"
    }
}
