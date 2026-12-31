package com.r3ap3redit.anisurgex.data.services

import com.r3ap3redit.anisurgex.BuildConfig
import com.r3ap3redit.anisurgex.data.models.ReelCommentAddRequest
import com.r3ap3redit.anisurgex.data.models.ReelCommentAddResponse
import com.r3ap3redit.anisurgex.data.models.ReelCommentDeleteResponse
import com.r3ap3redit.anisurgex.data.models.ReelCommentLikeResponse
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
import io.ktor.client.plugins.timeout
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

@Serializable
private data class SingleReelResponse(val reel: com.r3ap3redit.anisurgex.data.models.ReelItem)

@Serializable
private data class FetchUrlBody(val url: String)

@Serializable
data class SubmittedReel(
    val ok: Boolean = false,
    @kotlinx.serialization.SerialName("thumb_url") val thumbUrl: String? = null,
    @kotlinx.serialization.SerialName("video_url") val videoUrl: String? = null,
    val shortcode: String? = null,
)

@Serializable
private data class UploadJob(
    val id: Long,
    val state: String,
    val detail: String? = null,
    val result: SubmittedReel? = null,
)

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

    /**
     * Sends a public Instagram or TikTok link to the reels uploader. The call
     * waits for the job to finish before reporting success.
     */
    suspend fun submitLink(url: String): Result<SubmittedReel> = runCatching {
        val endpoint = BuildConfig.REELS_UPLOAD_URL.trim().trimEnd('/')
        val secret = BuildConfig.REELS_UPLOAD_SECRET.trim()
        if (endpoint.isEmpty() || secret.isEmpty()) error("Uploads are unavailable in this app build")
        val response = httpClient.post("$endpoint/fetch-url") {
            timeout {
                requestTimeoutMillis = 240_000
                socketTimeoutMillis = 240_000
            }
            contentType(ContentType.Application.Json)
            header("x-upload-secret", secret)
            setBody(json.encodeToString(FetchUrlBody.serializer(), FetchUrlBody(url)))
        }
        val text = response.bodyAsText()
        if (!response.status.isSuccess()) {
            val message = runCatching {
                json.parseToJsonElement(text).jsonObject["error"]?.jsonPrimitive?.contentOrNull
            }.getOrNull()
            error(message?.take(180) ?: "Didn't upload (${response.status.value})")
        }
        if (response.status.value == 202) {
            val job = json.decodeFromString<UploadJob>(text)
            awaitUpload(endpoint, job.id)
        } else {
            json.decodeFromString<SubmittedReel>(text).also {
                check(it.ok) { "The uploader did not confirm success" }
            }
        }
    }

    private suspend fun awaitUpload(endpoint: String, id: Long): SubmittedReel {
        return withTimeoutOrNull(15 * 60_000L) {
            var result: SubmittedReel? = null
            while (result == null) {
                delay(2_000)
                val response = httpClient.get("$endpoint/jobs/$id")
                if (!response.status.isSuccess()) {
                    error("Couldn't check upload status (${response.status.value}). See the shared queue.")
                }
                val job = json.decodeFromString<UploadJob>(response.bodyAsText())
                when (job.state) {
                    "done" -> result = job.result?.takeIf { it.ok }
                        ?: error("The uploader did not confirm success")
                    "failed" -> error(job.detail?.take(180)?.takeIf { it.isNotBlank() } ?: "Didn't upload")
                    "uploading", "queued" -> Unit
                    else -> error("Unknown upload status. See the shared queue.")
                }
            }
            result
        } ?: error("Upload is still pending. See the shared queue.")
    }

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

    suspend fun reel(shortcode: String): Result<com.r3ap3redit.anisurgex.data.models.ReelItem> = runCatching {
        val session = sessionStore.get()
        val response = httpClient.get("$baseUrl/$shortcode") {
            if (!session?.anisurgeToken.isNullOrBlank()) applyAnisurgeAuth(session)
        }
        if (response.status.value == 404) error("This reel is no longer available")
        if (!response.status.isSuccess()) error("Couldn't load this reel (${response.status.value})")
        response.body<SingleReelResponse>().reel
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

    suspend fun addComment(shortcode: String, request: ReelCommentAddRequest): Result<ReelCommentAddResponse> = runCatching {
        val stored = sessionStore.get() ?: error("Not signed in")
        val response = httpClient.post("$baseUrl/$shortcode/comments") {
            applyAnisurgeAuth(stored)
            contentType(ContentType.Application.Json)
            setBody(json.encodeToString(ReelCommentAddRequest.serializer(), request))
        }
        if (!response.status.isSuccess()) error(apiError(response, "Comment failed"))
        response.body<ReelCommentAddResponse>()
    }

    suspend fun likeComment(shortcode: String, commentId: String): Result<ReelCommentLikeResponse> = runCatching {
        val stored = sessionStore.get() ?: error("Not signed in")
        val response = httpClient.post("$baseUrl/$shortcode/comments/$commentId/like") {
            applyAnisurgeAuth(stored)
            contentType(ContentType.Application.Json)
            setBody("{}")
        }
        if (!response.status.isSuccess()) error(apiError(response, "Like failed"))
        response.body<ReelCommentLikeResponse>()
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
