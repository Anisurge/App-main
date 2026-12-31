package com.r3ap3redit.anisurgex.screens.reels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.ReelComment
import com.r3ap3redit.anisurgex.data.models.ReelCommentAddRequest
import com.r3ap3redit.anisurgex.data.models.ReelItem
import com.r3ap3redit.anisurgex.data.models.Sticker
import com.r3ap3redit.anisurgex.data.services.ReelsService
import com.r3ap3redit.anisurgex.data.services.toSticker
import com.r3ap3redit.anisurgex.utils.ReelDownloads
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReelsUiState(
    val items: List<ReelItem> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val hasMore: Boolean = true,
    val nextCursor: String? = null,
    val personalized: Boolean = false,
)

/** Comments of one reel, newest first (the API orders them that way). */
data class ReelCommentsState(
    val shortcode: String,
    val commentCount: Long = 0,
    val comments: List<ReelComment> = emptyList(),
    val loading: Boolean = true,
    val loadingMore: Boolean = false,
    val submitting: Boolean = false,
    val nextCursor: String? = null,
    val error: String? = null,
    /** Id of the comment the last successful post created; the sheet clears its draft on it. */
    val lastPostedId: String? = null,
    val stickers: List<Sticker> = emptyList(),
    val stickersLoading: Boolean = false,
    val stickerError: String? = null,
    val stickerCoins: Int = 0,
    val isPremium: Boolean = false,
)

data class ReelCommentDraft(
    val content: String = "",
    val parentId: String? = null,
    val stickerId: String? = null,
    val imageUrl: String? = null,
)

class ReelsViewModel(
    private val reelsService: ReelsService,
    val sharedShortcode: String? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReelsUiState())
    val uiState: StateFlow<ReelsUiState> = _uiState.asStateFlow()

    /** One reaction request per reel. A second tap waits until this one finishes. */
    private val likeBusy = mutableSetOf<String>()
    /** Likes the server has not confirmed yet. A list refresh must not wipe them. */
    private val pendingCommentLikes = mutableMapOf<String, Boolean>()

    private val _commentsState = MutableStateFlow<ReelCommentsState?>(null)
    val commentsState: StateFlow<ReelCommentsState?> = _commentsState.asStateFlow()

    private val _downloading = MutableStateFlow<Set<String>>(emptySet())
    val downloading: StateFlow<Set<String>> = _downloading.asStateFlow()

    private val _downloadMessage = MutableStateFlow<String?>(null)
    val downloadMessage: StateFlow<String?> = _downloadMessage.asStateFlow()

    private val _uploads = MutableStateFlow<List<ReelUploadEntry>>(emptyList())
    val uploads: StateFlow<List<ReelUploadEntry>> = _uploads.asStateFlow()

    private var nextUploadId = 0L

    /** The row stays on Uploading until the job finishes. */
    fun submitUpload(url: String) {
        val id = ++nextUploadId
        _uploads.update { listOf(ReelUploadEntry(id, url, ReelUploadStatus.Uploading, "Uploading")) + it }
        viewModelScope.launch {
            reelsService.submitLink(url).fold(
                onSuccess = { reel ->
                    _uploads.update { rows ->
                        rows.map { row ->
                            if (row.id != id) row
                            else row.copy(
                                status = ReelUploadStatus.Done,
                                detail = "Uploaded",
                                thumbUrl = reel.thumbUrl,
                            )
                        }
                    }
                    pullLatest(0)
                },
                onFailure = { err ->
                    _uploads.update { rows ->
                        rows.map { row ->
                            if (row.id != id) row
                            else row.copy(
                                status = ReelUploadStatus.Failed,
                                detail = err.message?.ifBlank { null } ?: "Didn't upload",
                            )
                        }
                    }
                },
            )
        }
    }

    private var loadJob: kotlinx.coroutines.Job? = null
    private var loaded = false

    /** Loads the first page once; safe to call on every recomposition. */
    fun ensureLoaded() {
        if (loaded || loadJob?.isActive == true) return
        loaded = true
        reload()
    }

    fun reload() {
        loadJob?.cancel()
        _uiState.update { it.copy(isLoading = true, error = null) }
        loadJob = viewModelScope.launch {
            val shortcode = sharedShortcode
            if (shortcode != null) {
                reelsService.reel(shortcode).fold(
                    onSuccess = { reel -> _uiState.value = ReelsUiState(items = listOf(reel), hasMore = false) },
                    onFailure = { error ->
                        _uiState.value = ReelsUiState(error = error.message, hasMore = false)
                    },
                )
                return@launch
            }
            reelsService.feed(limit = PAGE_SIZE)
                .onSuccess { page ->
                    _uiState.update {
                        it.copy(
                            items = page.items,
                            isLoading = false,
                            error = null,
                            hasMore = page.hasMore,
                            nextCursor = page.nextCursor,
                            personalized = page.personalized,
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, error = err.message ?: "Could not load Tsuki")
                    }
                }
        }
    }

    /**
     * Pulls the first page and inserts clips that were not in the list, just after
     * [afterIndex], so the clip on screen stays put and the new one is the next swipe.
     */
    fun pullLatest(afterIndex: Int = 0) {
        if (sharedShortcode != null || _uiState.value.items.isEmpty()) return
        viewModelScope.launch {
            reelsService.feed(limit = PAGE_SIZE)
                .onSuccess { page ->
                    _uiState.update { current ->
                        if (current.items.isEmpty()) return@update current
                        val known = current.items.mapTo(HashSet()) { it.shortcode }
                        val fresh = page.items.filter { it.shortcode !in known }
                        if (fresh.isEmpty()) return@update current
                        val at = (afterIndex + 1).coerceIn(0, current.items.size)
                        current.copy(items = current.items.toMutableList().apply { addAll(at, fresh) })
                    }
                }
        }
    }

    /** Fetches the next page when the pager nears the end of what is loaded. */
    fun loadMoreIfNeeded(index: Int) {
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || !state.hasMore) return
        if (index < state.items.size - PREFETCH_DISTANCE) return
        val cursor = state.nextCursor ?: return
        _uiState.update { it.copy(isLoadingMore = true) }
        viewModelScope.launch {
            reelsService.feed(cursor = cursor, limit = PAGE_SIZE)
                .onSuccess { page ->
                    _uiState.update { current ->
                        // Cursor paging can repeat an item across pages; keep the first copy.
                        val existing = current.items.mapTo(HashSet()) { it.shortcode }
                        current.copy(
                            items = current.items + page.items.filter { it.shortcode !in existing },
                            isLoadingMore = false,
                            hasMore = page.hasMore,
                            nextCursor = page.nextCursor,
                        )
                    }
                }
                .onFailure { _uiState.update { it.copy(isLoadingMore = false, hasMore = false) } }
        }
    }

    fun toggleLike(item: ReelItem) {
        // Read the row as it is now. A double-tap handler can hold an older copy
        // whose reaction is still empty, and each tap would add another like.
        if (!likeBusy.add(item.shortcode)) return
        val live = _uiState.value.items.find { it.shortcode == item.shortcode } ?: item
        val liking = live.userReaction != "like"
        applyOptimistic(item.shortcode) { current ->
            current.copy(
                userReaction = if (liking) "like" else null,
                isLiked = liking,
                isDisliked = false,
                likeCount = (current.likeCount + if (liking) 1 else -1).coerceAtLeast(0),
                dislikeCount = if (current.isDisliked) {
                    (current.dislikeCount - 1).coerceAtLeast(0)
                } else {
                    current.dislikeCount
                },
            )
        }
        viewModelScope.launch {
            try {
                reelsService.like(item.shortcode, liking).onSuccess { result ->
                    applyOptimistic(item.shortcode) { current ->
                        current.copy(
                            userReaction = result.userReaction,
                            isLiked = result.userReaction == "like",
                            isDisliked = result.userReaction == "dislike",
                            likeCount = result.likeCount,
                            dislikeCount = result.dislikeCount,
                        )
                    }
                }
            } finally {
                likeBusy.remove(item.shortcode)
            }
        }
    }

    fun toggleDislike(item: ReelItem) {
        val disliking = item.userReaction != "dislike"
        applyOptimistic(item.shortcode) { current ->
            current.copy(
                userReaction = if (disliking) "dislike" else null,
                isDisliked = disliking,
                isLiked = false,
                dislikeCount = (current.dislikeCount + if (disliking) 1 else -1).coerceAtLeast(0),
                likeCount = if (current.isLiked) {
                    (current.likeCount - 1).coerceAtLeast(0)
                } else {
                    current.likeCount
                },
            )
        }
        viewModelScope.launch {
            reelsService.dislike(item.shortcode, disliking).onSuccess { result ->
                applyOptimistic(item.shortcode) { current ->
                    current.copy(
                        userReaction = result.userReaction,
                        isLiked = result.userReaction == "like",
                        isDisliked = result.userReaction == "dislike",
                        likeCount = result.likeCount,
                        dislikeCount = result.dislikeCount,
                    )
                }
            }
        }
    }

    fun recordView(shortcode: String, watchMs: Long, durationMs: Long) {
        viewModelScope.launch { reelsService.view(shortcode, watchMs, durationMs) }
    }

    fun openComments(item: ReelItem) {
        if (_commentsState.value?.shortcode == item.shortcode) return
        _commentsState.value = ReelCommentsState(shortcode = item.shortcode, commentCount = item.commentCount.toLong())
        viewModelScope.launch { loadComments(item.shortcode, cursor = null, replace = true) }
    }

    fun dismissComments() {
        _commentsState.value = null
    }

    fun loadMoreComments() {
        val state = _commentsState.value ?: return
        if (state.loading || state.loadingMore) return
        val cursor = state.nextCursor ?: return
        viewModelScope.launch { loadComments(state.shortcode, cursor = cursor, replace = false) }
    }

    private suspend fun loadComments(shortcode: String, cursor: String?, replace: Boolean) {
        _commentsState.update {
            if (it?.shortcode != shortcode) return@update it
            if (replace) it.copy(loading = true, error = null) else it.copy(loadingMore = true, error = null)
        }
        reelsService.comments(shortcode, cursor = cursor)
            .onSuccess { page ->
                _commentsState.update { current ->
                    if (current?.shortcode != shortcode) return@update current
                    val incoming = if (replace) page.comments else current.comments + page.comments
                    val merged = incoming.map { comment ->
                        val pending = pendingCommentLikes[comment.id] ?: return@map comment
                        if (pending == comment.liked) comment
                        else comment.copy(
                            liked = pending,
                            likeCount = (comment.likeCount + if (pending) 1 else -1).coerceAtLeast(0),
                        )
                    }
                    current.copy(
                        comments = merged,
                        commentCount = page.commentCount,
                        loading = false,
                        loadingMore = false,
                        nextCursor = page.nextCursor,
                    )
                }
                applyOptimistic(shortcode) { it.copy(commentCount = page.commentCount.toInt()) }
            }
            .onFailure { err ->
                _commentsState.update { current ->
                    if (current?.shortcode != shortcode) return@update current
                    current.copy(
                        loading = false,
                        loadingMore = false,
                        error = err.message ?: "Could not load comments",
                    )
                }
            }
    }

    fun loadCommentStickers() {
        val state = _commentsState.value ?: return
        if (state.stickersLoading || state.stickers.isNotEmpty()) return
        _commentsState.update { it?.copy(stickersLoading = true, stickerError = null) }
        viewModelScope.launch {
            AppComponent.stickerService.fetchCatalog(catalogLimit = 100).fold(
                onSuccess = { res ->
                    _commentsState.update {
                        it?.copy(
                            stickers = res.catalog.map { item -> item.toSticker() },
                            stickerCoins = res.coins,
                            isPremium = res.isPremium,
                            stickersLoading = false,
                        )
                    }
                },
                onFailure = { err ->
                    _commentsState.update {
                        it?.copy(stickersLoading = false, stickerError = err.message ?: "Could not load stickers")
                    }
                },
            )
        }
    }

    fun submitComment(draft: ReelCommentDraft) {
        val state = _commentsState.value ?: return
        val content = draft.content.trim()
        if (state.submitting) return
        if (content.isEmpty() && draft.stickerId.isNullOrBlank() && draft.imageUrl.isNullOrBlank()) return
        _commentsState.update { it?.copy(submitting = true, error = null) }
        viewModelScope.launch {
            reelsService.addComment(
                state.shortcode,
                ReelCommentAddRequest(
                    content = content,
                    parentId = draft.parentId,
                    stickerId = draft.stickerId,
                    imageUrl = draft.imageUrl,
                ),
            )
                .onSuccess { result ->
                    _commentsState.update { current ->
                        if (current?.shortcode != state.shortcode) return@update current
                        current.copy(
                            comments = listOf(result.comment) + current.comments,
                            commentCount = result.commentCount,
                            submitting = false,
                            error = null,
                            lastPostedId = result.comment.id,
                        )
                    }
                    applyOptimistic(state.shortcode) { it.copy(commentCount = result.commentCount.toInt()) }
                }
                .onFailure { err ->
                    _commentsState.update {
                        if (it?.shortcode != state.shortcode) return@update it
                        it.copy(submitting = false, error = err.message ?: "Could not post comment")
                    }
                }
        }
    }

    suspend fun uploadCommentImage(pick: com.r3ap3redit.anisurgex.platform.ChatImagePick): Result<String> =
        AppComponent.chatService.uploadChatImage(pick).map { it.url }

    fun toggleCommentLike(commentId: String) {
        val state = _commentsState.value ?: return
        val current = state.comments.find { it.id == commentId } ?: return
        val nextLiked = !current.liked
        val nextCount = (current.likeCount + if (nextLiked) 1 else -1).coerceAtLeast(0)
        pendingCommentLikes[commentId] = nextLiked
        _commentsState.update { page ->
            page?.copy(comments = page.comments.map { if (it.id == commentId) it.copy(liked = nextLiked, likeCount = nextCount) else it })
        }
        viewModelScope.launch {
            reelsService.likeComment(state.shortcode, commentId)
                .onSuccess { result ->
                    pendingCommentLikes.remove(commentId)
                    _commentsState.update { page ->
                        page?.copy(comments = page.comments.map {
                            if (it.id == commentId) it.copy(liked = result.liked, likeCount = result.likeCount) else it
                        })
                    }
                }
                .onFailure {
                    // Keep the tap. The live API still answers 404 for this route, and
                    // rolling the heart back is what made the like vanish.
                    _commentsState.update { page ->
                        page?.copy(comments = page.comments.map {
                            if (it.id == commentId) it.copy(liked = nextLiked, likeCount = nextCount) else it
                        })
                    }
                }
        }
    }

    fun deleteComment(commentId: String) {
        val state = _commentsState.value ?: return
        viewModelScope.launch {
            reelsService.deleteComment(state.shortcode, commentId)
                .onSuccess { result ->
                    _commentsState.update { current ->
                        if (current?.shortcode != state.shortcode) return@update current
                        current.copy(
                            comments = current.comments.filterNot { it.id == commentId },
                            commentCount = result.commentCount,
                        )
                    }
                    applyOptimistic(state.shortcode) { it.copy(commentCount = result.commentCount.toInt()) }
                }
                .onFailure { err ->
                    _commentsState.update {
                        if (it?.shortcode != state.shortcode) return@update it
                        it.copy(error = err.message ?: "Could not delete comment")
                    }
                }
        }
    }

    fun downloadReel(item: ReelItem) {
        if (item.shortcode in _downloading.value) return
        _downloading.update { it + item.shortcode }
        viewModelScope.launch {
            val message = ReelDownloads.downloadReel(item, AppComponent.httpClient)
                .fold(
                    onSuccess = { "Saved to Downloads/miz-reels" },
                    onFailure = { it.message?.take(80)?.ifBlank { null } ?: "Download failed" },
                )
            _downloading.update { it - item.shortcode }
            _downloadMessage.value = message
            delay(3_000)
            if (_downloadMessage.value == message) _downloadMessage.value = null
        }
    }

    private inline fun applyOptimistic(
        shortcode: String,
        transform: (ReelItem) -> ReelItem,
    ) {
        _uiState.update { state ->
            state.copy(
                items = state.items.map { if (it.shortcode == shortcode) transform(it) else it },
            )
        }
    }

    private companion object {
        const val PAGE_SIZE = 10
        /** Fetch the next page while 5 clips remain so a fast swiper never hits the end. */
        const val PREFETCH_DISTANCE = 5
    }
}
