package com.r3ap3redit.anisurgex.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** One item from `GET /v1/reels/feed`. Field names mirror the Go API's JSON. */
@Serializable
data class ReelItem(
    val id: Long = 0,
    val shortcode: String = "",
    @SerialName("video_url") val videoUrl: String = "",
    @SerialName("thumb_url") val thumbUrl: String = "",
    val width: Int = 0,
    val height: Int = 0,
    val duration: Double = 0.0,
    val title: String = "",
    val anime: String? = null,
    val game: String? = null,
    val category: String = "",
    val subcategory: String? = null,
    val tags: List<String> = emptyList(),
    val characters: List<String> = emptyList(),
    val handle: String = "",
    @SerialName("creator_avatar_url") val creatorAvatarUrl: String? = null,
    @SerialName("creator_frame_url") val creatorFrameUrl: String? = null,
    @SerialName("creator_outer_url") val creatorOuterUrl: String? = null,
    val caption: String = "",
    val description: String = "",
    @SerialName("source_url") val sourceUrl: String = "",
    @SerialName("upload_date") val uploadDate: String = "",
    val timestamp: Long = 0,
    @SerialName("video_codec") val videoCodec: String = "",
    @SerialName("file_size") val fileSize: Long = 0,
    @SerialName("like_count") val likeCount: Int = 0,
    @SerialName("dislike_count") val dislikeCount: Int = 0,
    @SerialName("comment_count") val commentCount: Int = 0,
    @SerialName("view_count") val viewCount: Int = 0,
    @SerialName("user_reaction") val userReaction: String? = null,
    @SerialName("is_liked") val isLiked: Boolean = false,
    @SerialName("is_disliked") val isDisliked: Boolean = false,
    val source: String = "",
)

@Serializable
data class ReelsFeedResponse(
    val items: List<ReelItem> = emptyList(),
    @SerialName("next_cursor") val nextCursor: String? = null,
    @SerialName("has_more") val hasMore: Boolean = false,
    val personalized: Boolean = false,
)

/** Response of the reaction / like / dislike endpoints. */
@Serializable
data class ReelReactionResponse(
    @SerialName("like_count") val likeCount: Int = 0,
    @SerialName("dislike_count") val dislikeCount: Int = 0,
    @SerialName("user_reaction") val userReaction: String? = null,
)

@Serializable
data class ReelViewRequest(
    @SerialName("watch_ms") val watchMs: Long,
    @SerialName("duration_ms") val durationMs: Long,
)

@Serializable
data class ReelReactionRequest(
    val reaction: String?,
)

/** One comment from `GET /v1/reels/{shortcode}/comments`. Field names mirror the Go API. */
@Serializable
data class ReelComment(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    val username: String? = null,
    @SerialName("display_name") val displayName: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("frame_url") val frameUrl: String? = null,
    @SerialName("outer_url") val outerUrl: String? = null,
    val content: String = "",
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("is_mine") val isMine: Boolean = false,
    @SerialName("parent_id") val parentId: String? = null,
    @SerialName("reply_to") val replyTo: ReelCommentReply? = null,
    val sticker: StickerMessage? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("like_count") val likeCount: Long = 0,
    val liked: Boolean = false,
)

@Serializable
data class ReelCommentReply(
    val id: String = "",
    val username: String? = null,
    val content: String = "",
)

@Serializable
data class ReelCommentsPage(
    val comments: List<ReelComment> = emptyList(),
    @SerialName("comment_count") val commentCount: Long = 0,
    @SerialName("next_cursor") val nextCursor: String? = null,
)

@Serializable
data class ReelCommentAddRequest(
    val content: String = "",
    val parentId: String? = null,
    val stickerId: String? = null,
    val imageUrl: String? = null,
)

/** Body of the 201 response from `POST /v1/reels/{shortcode}/comments`. */
@Serializable
data class ReelCommentAddResponse(
    val comment: ReelComment = ReelComment(),
    @SerialName("comment_count") val commentCount: Long = 0,
)

/** Body of the 200 response from `DELETE /v1/reels/{shortcode}/comments/{id}`. */
@Serializable
data class ReelCommentDeleteResponse(
    @SerialName("comment_count") val commentCount: Long = 0,
)

@Serializable
data class ReelCommentLikeResponse(
    val liked: Boolean = false,
    @SerialName("like_count") val likeCount: Long = 0,
)
