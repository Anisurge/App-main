package com.r3ap3redit.anisurgex.screens.home

import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.*
import com.r3ap3redit.anisurgex.data.services.*
import com.r3ap3redit.anisurgex.utils.latestPerAnime
import com.r3ap3redit.anisurgex.utils.sortedByRecent
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class HomeUiState(
    val isLoading: Boolean = true,
    val isLoggingOut: Boolean = false,
    val isOffline: Boolean = false,
    val userProfile: UserProfile? = null,
    val latestAired: List<AnimeItem> = emptyList(),
    val newOnSite: List<AnimeItem> = emptyList(),
    val upcoming: List<AnimeItem> = emptyList(),
    val trendingWeek: List<AnimeItem> = emptyList(),
    val newSeasons: List<AnimeItem> = emptyList(),
    val recommended: List<AnimeItem> = emptyList(),
    val hiddenGems: List<AnimeItem> = emptyList(),
    val continueWatching: List<ContinueWatchingItem> = emptyList(),
    val continueWatchingAll: List<ContinueWatchingItem> = emptyList(),
    val layout: LayoutConfig = LayoutConfig.DEFAULT,
    val isUpdatingWatchlist: Boolean = false,
    val error: String? = null,
)

data class DiscoveryUiState(
    val preferences: DiscoveryPreferences = DiscoveryPreferences(),
    val loading: Boolean = true,
    val saving: Boolean = false,
    val error: String? = null,
    val seedTitles: List<String> = emptyList(),
    val reasons: Map<String, List<String>> = emptyMap(),
    val dismissedTitles: Map<String, String> = emptyMap(),
)

class HomeViewModel(
    private val homeService: HomeService,
    private val authService: AuthService,
    private val watchlistService: WatchlistService,
    private val sessionStore: SessionStore,
    private val librarySyncService: LibrarySyncService,
    private val settingsStore: SettingsStore,
    private val searchService: SearchService,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val expected = ViewingProfileContext.snapshotExpectation()
    private val features = AppComponent.viewingFeaturesService
    private var refreshJob: Job? = null
    private val personalMutex = Mutex()
    private var raw = HomeUiState()
    private var completedKeys = emptySet<String>()
    private var library = emptyList<WatchlistEntry>()
    private var seedKeys = emptySet<String>()
    private var preferencesReady = false
    private val _uiState = MutableStateFlow(raw)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private val _discoveryState = MutableStateFlow(DiscoveryUiState())
    val discoveryState: StateFlow<DiscoveryUiState> = _discoveryState.asStateFlow()

    init {
        scope.launch {
            settingsStore.homeLayoutFlow.collect { layout -> update { it.copy(layout = layout) } }
        }
        scope.launch { settingsStore.healHomeLayoutIfNeeded(settingsStore.homeLayoutFlow.first()) }
        scope.launch {
            authService.authState.collect { result ->
                if (current()) update { it.copy(userProfile = (result as? SessionCheckResult.Valid)?.user?.takeIf { expected?.isPrimary == true }) }
            }
        }
        refresh()
    }

    fun dispose() { scope.cancel() }
    private fun current(): Boolean = expected != null && ViewingProfileContext.isCurrent(expected)
    fun visibleRowsForMobile(state: HomeUiState = _uiState.value): List<RowId> =
        state.layout.rows.filter { it.visible }.map { it.id }
    fun visibleRowsForTv(state: HomeUiState = _uiState.value): List<RowId> =
        state.layout.rows.filter { it.visible && it.id in RowId.TV_SUPPORTED }.map { it.id }

    private fun update(transform: (HomeUiState) -> HomeUiState) {
        if (!current()) return
        raw = transform(raw)
        publish()
    }

    private fun publish() {
        if (!current()) return
        val prefs = _discoveryState.value.preferences
        fun visible(items: List<AnimeItem>) = filterDiscoveryItems(items, prefs, completedKeys)
        _uiState.value = raw.copy(
            latestAired = visible(raw.latestAired), newOnSite = visible(raw.newOnSite),
            upcoming = visible(raw.upcoming), trendingWeek = visible(raw.trendingWeek),
            newSeasons = visible(raw.newSeasons), hiddenGems = visible(raw.hiddenGems),
            recommended = if (preferencesReady) filterDiscoveryItems(raw.recommended, prefs, completedKeys, seedKeys) else emptyList(),
        )
    }

    private suspend fun allowed(items: List<AnimeItem>): List<AnimeItem> {
        if (expected?.isChild != true) return items
        val semaphore = Semaphore(4)
        return coroutineScope {
            items.map { item -> async {
                semaphore.withPermit {
                    item.takeIf { !it.isAdult && features.checkContent(it.activeSlug, expected).getOrNull()?.allowed == true }
                }
            } }.awaitAll().filterNotNull()
        }
    }

    fun refresh(force: Boolean = false) {
        if (!current() || ViewingProfileContext.state.value.offlineMode) { _uiState.value = HomeUiState(isLoading = false, isOffline = ViewingProfileContext.state.value.offlineMode); return }
        refreshJob?.cancel()
        refreshJob = scope.launch {
            update { it.copy(isLoading = it.latestAired.isEmpty(), error = null) }
            supervisorScope {
                launch {
                    try {
                        val data = homeService.fetchHomeData(forceRefresh = force)
                        val latest = allowed(data?.latestAired.orEmpty())
                        val newTitles = allowed(data?.newOnSite.orEmpty())
                        val upcoming = allowed(data?.upcoming.orEmpty())
                        val trending = allowed(data?.trending.orEmpty())
                        update { it.copy(isLoading = false, isOffline = false, latestAired = latest,
                            newOnSite = newTitles, upcoming = upcoming, trendingWeek = trending) }
                    } catch (cancelled: CancellationException) { throw cancelled }
                    catch (error: Exception) { update { it.copy(isLoading = false, isOffline = true, error = error.message) } }
                }
                launch { loadDiscoveryRows() }
                launch { loadPersonalized(force) }
            }
        }
    }

    private suspend fun loadDiscoveryRows() = supervisorScope {
        launch {
            val items = request { homeService.fetchTopAnime(period = "week", limit = 20)?.data }.orEmpty()
            val permitted = allowed(items)
            update { it.copy(trendingWeek = permitted.ifEmpty { it.trendingWeek }) }
        }
        launch {
            val (season, year) = currentSeasonAndYear()
            val items = request { searchService.search(season = season, year = year, sort = "popularity_desc", limit = 24)?.results }.orEmpty()
            update { it.copy(newSeasons = items) }
        }
        launch {
            val items = request { searchService.search(sort = "score_desc", status = "Finished", limit = 40)?.results }.orEmpty()
                .filter { (it.popularity ?: Int.MAX_VALUE) < HIDDEN_GEM_MAX_POPULARITY }.take(20)
            update { it.copy(hiddenGems = items) }
        }
    }

    private suspend fun loadPersonalized(force: Boolean = false) = personalMutex.withLock {
        if (!current()) return@withLock
        val captured = expected ?: return@withLock
        if (force && captured.isPrimary) request { librarySyncService.syncWithReanime(force = true) }
        _discoveryState.update { it.copy(loading = true, error = null) }
        val preferenceResult = features.getDiscoveryPreferences(captured)
        if (!current()) return@withLock
        preferenceResult.onSuccess {
            preferencesReady = true
            _discoveryState.update { state -> state.copy(preferences = it) }
        }.onFailure {
            preferencesReady = false
            _discoveryState.update { state -> state.copy(error = it.message) }
        }
        val rows = mutableListOf<WatchlistEntry>()
        var offset = 0
        var libraryLoaded = true
        while (current()) {
            val page = watchlistService.getWatchlist(limit = 100, offset = offset, expected = captured)
            if (page == null) { libraryLoaded = false; break }
            rows += page.entries
            offset += page.entries.size
            if (page.entries.isEmpty() || offset >= page.total) break
        }
        if (!current()) return@withLock
        library = rows
        completedKeys = rows.filter { it.displayFolder.equals("COMPLETED", true) }
            .flatMap { animeIdentityKeys(it.anime) + it.effectiveAnimeId.lowercase() }.toSet()
        if (!libraryLoaded && _discoveryState.value.preferences.hideCompleted) {
            preferencesReady = false
            _discoveryState.update { it.copy(error = "Could not load your library for discovery filtering.") }
        }
        loadContinueWatching()
        syncOfflineProgressToServer()
        if (!current()) return@withLock
        _discoveryState.update { it.copy(loading = false) }
        publish()
        loadRecommendations()
    }

    private suspend fun loadRecommendations() {
        if (!current() || !preferencesReady) { update { it.copy(recommended = emptyList()) }; return }
        val recent = raw.continueWatching.map { it.effectiveAnimeId.ifBlank { it.animeId } to it.anime.title.displayTitle }
        val saved = library.filter { it.displayFolder?.uppercase() in setOf("WATCHING", "COMPLETED") }
            .map { it.effectiveAnimeId to it.anime.title.displayTitle }
        val seeds = (recent + saved).filter { it.first.isNotBlank() }.distinctBy { it.first.lowercase() }.take(3)
        seedKeys = seeds.map { it.first.lowercase() }.toSet()
        _discoveryState.update { it.copy(seedTitles = seeds.map { row -> row.second.ifBlank { row.first } }, reasons = emptyMap()) }
        if (seeds.isEmpty()) { update { it.copy(recommended = emptyList()) }; return }
        val results = coroutineScope {
            seeds.map { seed -> async {
                seed to request { homeService.fetchRecommendations(seed.first)?.recommendations.orEmpty().map { it.toAnimeItem() } }.orEmpty()
            } }.awaitAll()
        }
        if (!current()) return
        val reasons = mutableMapOf<String, MutableList<String>>()
        results.forEach { (seed, items) -> items.forEach { item ->
            reasons.getOrPut(item.activeSlug) { mutableListOf() }.add(seed.second.ifBlank { seed.first })
        } }
        val permitted = allowed(results.flatMap { it.second })
        if (!current()) return
        _discoveryState.update { it.copy(reasons = reasons.mapValues { entry -> entry.value.distinct() }) }
        update { it.copy(recommended = permitted) }
    }

    fun refreshDiscovery() { scope.launch { loadPersonalized() } }
    fun setHideCompleted(enabled: Boolean) = saveDiscovery(_discoveryState.value.preferences.copy(hideCompleted = enabled))
    fun dismissRecommendation(anime: AnimeItem) {
        val id = anime.activeSlug.ifBlank { anime.animeId }
        if (id.isBlank()) return
        _discoveryState.update { it.copy(dismissedTitles = it.dismissedTitles + (id to anime.title.displayTitle)) }
        saveDiscovery(_discoveryState.value.preferences.copy(notInterestedAnimeIds =
            (_discoveryState.value.preferences.notInterestedAnimeIds + id).distinct()))
    }
    fun restoreRecommendation(id: String) = saveDiscovery(_discoveryState.value.preferences.copy(
        notInterestedAnimeIds = _discoveryState.value.preferences.notInterestedAnimeIds.filterNot { it == id }))
    fun restoreAllRecommendations() = saveDiscovery(_discoveryState.value.preferences.copy(notInterestedAnimeIds = emptyList()))

    private fun saveDiscovery(next: DiscoveryPreferences) {
        if (!current() || _discoveryState.value.saving || !preferencesReady) return
        val captured = expected ?: return
        val previous = _discoveryState.value.preferences
        _discoveryState.update { it.copy(preferences = next, saving = true, error = null) }
        publish()
        scope.launch {
            val result = features.updateDiscoveryPreferences(UpdateDiscoveryPreferencesRequest(next.hideCompleted, next.notInterestedAnimeIds), captured)
            if (!current()) return@launch
            result.fold(
                onSuccess = { saved -> _discoveryState.update { it.copy(preferences = saved, saving = false) } },
                onFailure = { error -> _discoveryState.update { it.copy(preferences = previous, saving = false, error = error.message) } },
            )
            publish()
        }
    }

    fun refreshContinueWatching() { scope.launch { loadContinueWatching(); loadRecommendations() } }
    fun refreshAllContinueWatching() { scope.launch {
        val captured = expected ?: return@launch
        request { homeService.fetchAllContinueWatching(expected = captured) }?.let { applyContinueWatching(it) }
    } }
    private suspend fun loadContinueWatching() {
        val captured = expected ?: return
        if (!current()) return
        request { homeService.fetchHomeContinueWatching(expected = captured) }?.let { applyContinueWatching(it) }
    }
    private fun applyContinueWatching(items: List<ContinueWatchingItem>) {
        val sorted = items.sortedByRecent()
        update { it.copy(continueWatchingAll = sorted, continueWatching = sorted.latestPerAnime()) }
    }
    fun syncLibraryAndRefreshContinue() { scope.launch { loadPersonalized(force = true) } }

    suspend fun syncOfflineProgressToServer() {
        val captured = expected ?: return
        if (!current()) return
        val ownerKey = ViewingProfileContext.storageKey(captured)
        val pending = LocalProgressStore.allPending(ownerKey)
        for (entry in pending) {
            if (!current()) return
            val saved = request { AppComponent.infoService.saveProgress(
                animeId = entry.animeId, anilistId = null, malId = null, episodeId = entry.episodeId,
                currentTime = entry.currentTime, duration = entry.duration, server = entry.server,
                language = entry.language, expected = captured,
            ) }
            if (saved != null && current()) LocalProgressStore.remove(entry)
        }
    }
    fun removeContinueItem(item: ContinueWatchingItem) {
        val captured = expected ?: return
        if (!current()) return
        val id = item.effectiveAnimeId.ifBlank { item.animeId }
        val episode = item.episodeId.ifBlank { "ep-${item.displayEpisode}" }
        scope.launch {
            if (homeService.deleteContinueWatching(id, episode, expected = captured) && current()) loadContinueWatching()
        }
    }
    fun updateWatchlist(animeId: String, folder: String, anilistId: Int? = null, malId: Int? = null) {
        val captured = expected ?: return
        scope.launch {
            update { it.copy(isUpdatingWatchlist = true) }
            try { watchlistService.updateStatus(animeId = animeId, folder = folder, anilistId = anilistId, malId = malId, expected = captured) }
            finally { update { it.copy(isUpdatingWatchlist = false) } }
            if (current()) loadPersonalized()
        }
    }
    fun logout(onComplete: () -> Unit) { scope.launch {
        update { it.copy(isLoggingOut = true) }
        try { authService.logout() } finally { onComplete() }
    } }
    private suspend fun <T> request(block: suspend () -> T): T? = try { block() }
    catch (cancelled: CancellationException) { throw cancelled }
    catch (_: Exception) { null }
    private fun currentSeasonAndYear(): Pair<String, Int> {
        val now = Clock.System.now().toLocalDateTime(TimeZone.UTC)
        val season = when (now.monthNumber) { 12, 1, 2 -> "WINTER"; 3, 4, 5 -> "SPRING"; 6, 7, 8 -> "SUMMER"; else -> "FALL" }
        return season to if (now.monthNumber == 12) now.year + 1 else now.year
    }
    companion object { private const val HIDDEN_GEM_MAX_POPULARITY = 50_000 }
}
