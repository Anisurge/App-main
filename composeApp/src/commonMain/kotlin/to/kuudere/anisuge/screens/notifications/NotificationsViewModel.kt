package to.kuudere.anisuge.screens.notifications

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import to.kuudere.anisuge.data.services.NotificationItem
import to.kuudere.anisuge.data.services.NotificationService
import to.kuudere.anisuge.data.services.UnreadNotificationCountResponse

data class NotificationsUiState(
    val selectedTab: String = "anime",
    val animeNotifications: List<NotificationItem> = emptyList(),
    val communityNotifications: List<NotificationItem> = emptyList(),
    val systemNotifications: List<NotificationItem> = emptyList(),
    val unreadCount: UnreadNotificationCountResponse = UnreadNotificationCountResponse(),
    val isLoading: Boolean = false,
    val isMarkingRead: Boolean = false,
)

class NotificationsViewModel(
    private val notificationService: NotificationService,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState

    init {
        loadUnreadCount()
        loadNotifications("anime")
        loadNotifications("community")
        loadNotifications("system")
    }

    fun loadUnreadCount() {
        scope.launch {
            try {
                val count = notificationService.getUnreadCount()
                if (count != null) {
                    _uiState.update { it.copy(unreadCount = count) }
                }
            } catch (_: Exception) {}
        }
    }

    fun loadNotifications(type: String) {
        scope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val response = notificationService.getNotifications(type = type)
                if (response != null) {
                    _uiState.update { state ->
                        when (type) {
                            "anime" -> state.copy(animeNotifications = response.notifications)
                            "community" -> state.copy(communityNotifications = response.notifications)
                            "system" -> state.copy(systemNotifications = response.notifications)
                            else -> state
                        }
                    }
                }
            } catch (_: Exception) {}
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun selectTab(tab: String) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun markAllRead(type: String = "") {
        scope.launch {
            _uiState.update { it.copy(isMarkingRead = true) }
            try {
                notificationService.markAllRead(type)
                loadUnreadCount()
                loadNotifications("anime")
                loadNotifications("community")
                loadNotifications("system")
            } catch (_: Exception) {}
            _uiState.update { it.copy(isMarkingRead = false) }
        }
    }
}
