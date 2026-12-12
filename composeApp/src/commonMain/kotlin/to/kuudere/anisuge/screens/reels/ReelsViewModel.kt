package com.r3ap3redit.anisurgex.screens.reels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.r3ap3redit.anisurgex.data.models.ReelItem
import com.r3ap3redit.anisurgex.data.services.ReelsService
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

class ReelsViewModel(
    private val reelsService: ReelsService,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReelsUiState())
    val uiState: StateFlow<ReelsUiState> = _uiState.asStateFlow()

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
                        it.copy(isLoading = false, error = err.message ?: "Could not load reels")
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
        val liking = item.userReaction != "like"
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
