package to.kuudere.anisuge.screens.community

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import to.kuudere.anisuge.data.services.CommunityCategory
import to.kuudere.anisuge.data.services.CommunityPost
import to.kuudere.anisuge.data.services.CommunityService
import to.kuudere.anisuge.data.services.CommunityStatsResponse
import to.kuudere.anisuge.data.services.LeaderboardUser

data class CommunityUiState(
    val selectedTab: Int = 0,
    val posts: List<CommunityPost> = emptyList(),
    val trendingPosts: List<CommunityPost> = emptyList(),
    val leaderboard: List<LeaderboardUser> = emptyList(),
    val categories: List<CommunityCategory> = emptyList(),
    val stats: CommunityStatsResponse = CommunityStatsResponse(),
    val sortOption: String = "hot",
    val leaderboardPeriod: String = "all",
    val isLoading: Boolean = false,
)

class CommunityViewModel(
    private val communityService: CommunityService,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _uiState = MutableStateFlow(CommunityUiState())
    val uiState: StateFlow<CommunityUiState> = _uiState

    init {
        loadPosts()
        loadTrending()
        loadLeaderboard()
        loadStats()
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }
    }

    fun loadPosts(sort: String = _uiState.value.sortOption) {
        scope.launch {
            _uiState.update { it.copy(isLoading = true, sortOption = sort) }
            try {
                val response = communityService.getPosts(sort = sort)
                _uiState.update { it.copy(posts = response?.posts ?: emptyList(), isLoading = false) }
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun loadTrending() {
        scope.launch {
            try {
                val result = communityService.getTrending()
                _uiState.update { it.copy(trendingPosts = result ?: emptyList()) }
            } catch (_: Exception) {}
        }
    }

    fun loadLeaderboard(period: String = _uiState.value.leaderboardPeriod) {
        scope.launch {
            _uiState.update { it.copy(leaderboardPeriod = period) }
            try {
                val result = communityService.getLeaderboard(period = period)
                _uiState.update { it.copy(leaderboard = result ?: emptyList()) }
            } catch (_: Exception) {}
        }
    }

    fun loadStats() {
        scope.launch {
            try {
                val result = communityService.getStats()
                if (result != null) {
                    _uiState.update { it.copy(stats = result) }
                }
            } catch (_: Exception) {}
        }
    }

    fun votePost(postId: String, vote: Int) {
        scope.launch {
            try {
                communityService.votePost(postId, vote)
                loadPosts()
            } catch (_: Exception) {}
        }
    }
}
