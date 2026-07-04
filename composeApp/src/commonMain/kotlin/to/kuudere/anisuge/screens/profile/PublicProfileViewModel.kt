package to.kuudere.anisuge.screens.profile

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import to.kuudere.anisuge.data.models.WatchlistEntry
import to.kuudere.anisuge.data.services.PublicProfile
import to.kuudere.anisuge.data.services.PublicService

data class PublicProfileUiState(
    val username: String = "",
    val profile: PublicProfile? = null,
    val watchlist: List<WatchlistEntry> = emptyList(),
    val selectedFolder: String? = null,
    val isLoading: Boolean = false,
    val isLoadingWatchlist: Boolean = false,
    val error: String? = null,
)

class PublicProfileViewModel(
    private val publicService: PublicService,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _uiState = MutableStateFlow(PublicProfileUiState())
    val uiState: StateFlow<PublicProfileUiState> = _uiState

    fun loadProfile(username: String) {
        scope.launch {
            _uiState.update { it.copy(username = username, isLoading = true, error = null) }
            try {
                val profile = publicService.getPublicProfile(username)
                if (profile != null) {
                    _uiState.update { it.copy(profile = profile, isLoading = false) }
                    loadWatchlist(username)
                } else {
                    _uiState.update { it.copy(isLoading = false, error = "Profile not found") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun loadWatchlist(username: String, folder: String? = _uiState.value.selectedFolder) {
        scope.launch {
            _uiState.update { it.copy(isLoadingWatchlist = true, selectedFolder = folder) }
            try {
                val response = publicService.getPublicWatchlist(username, folder = folder)
                _uiState.update { it.copy(watchlist = response?.entries ?: emptyList(), isLoadingWatchlist = false) }
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoadingWatchlist = false) }
            }
        }
    }
}
