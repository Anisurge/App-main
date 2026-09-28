package com.r3ap3redit.anisurgex.data.services

import com.r3ap3redit.anisurgex.data.models.AutoSyncStatus
import com.r3ap3redit.anisurgex.data.models.TrackerSyncAction
import com.r3ap3redit.anisurgex.data.models.TrackerSyncJob
import com.r3ap3redit.anisurgex.utils.currentTimeMillis
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class AutoTrackingSyncService(
    private val settingsStore: SettingsStore,
    private val trackingService: TrackingService,
    private val idCache: MalAnilistIdCache,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mutex = Mutex()
    private val _status = MutableStateFlow(AutoSyncStatus())
    val status: StateFlow<AutoSyncStatus> = _status

    init {
        scope.launch {
            combine(settingsStore.trackerAutoSyncFlow, ViewingProfileContext.state) { enabled, context -> enabled to context.generation }
                .distinctUntilChanged().collectLatest { (enabled, _) ->
                    refreshStatus()
                    if (enabled) retryPending()
                }
        }
        scope.launch { settingsStore.trackerSyncQueueFlow.collect { refreshStatus() } }
    }
    private fun valid(expected: ViewingScope?) = AnisurgeApi.isCurrentScope(expected, primaryOnly = true)
    private fun prefix(expected: ViewingScope) = "${ViewingProfileContext.storageKey(expected)}::"

    suspend fun setEnabled(enabled: Boolean, expected: ViewingScope? = ViewingProfileContext.snapshotExpectation()) {
        if (!valid(expected)) return
        settingsStore.setTrackerAutoSync(enabled, expected)
        if (enabled) retryPending(expected)
    }
    suspend fun isEnabled(): Boolean {
        val expected = ViewingProfileContext.snapshotExpectation()
        return valid(expected) && settingsStore.trackerAutoSyncFlow.first() && valid(expected)
    }
    suspend fun enqueueUpsert(
        animeId: String, malId: Int?, anilistId: Int?, status: String?, progress: Int? = null,
        totalEpisodes: Int? = null, startedAt: String? = null, completedAt: String? = null,
        expected: ViewingScope? = ViewingProfileContext.snapshotExpectation(),
    ) {
        if (!valid(expected) || !settingsStore.trackerAutoSyncFlow.first()) return
        val owner = expected ?: return
        val credentials = settingsStore.trackerCredentials(owner) ?: return
        enqueue(TrackerSyncJob(
            key = prefix(owner) + syncKey(animeId, malId, anilistId), action = TrackerSyncAction.UPSERT,
            animeId = animeId, malId = malId?.takeIf { it > 0 }, anilistId = anilistId?.takeIf { it > 0 },
            status = status, progress = progress, totalEpisodes = totalEpisodes, startedAt = startedAt, completedAt = completedAt,
            pendingMal = !credentials.malAccessToken.isNullOrBlank(), pendingAnilist = !credentials.anilistAccessToken.isNullOrBlank(),
            updatedAt = currentTimeMillis(),
        ), owner)
    }
    suspend fun enqueueDelete(animeId: String, malId: Int?, anilistId: Int?, expected: ViewingScope? = ViewingProfileContext.snapshotExpectation()) {
        if (!valid(expected) || !settingsStore.trackerAutoSyncFlow.first()) return
        val owner = expected ?: return
        val credentials = settingsStore.trackerCredentials(owner) ?: return
        enqueue(TrackerSyncJob(key = prefix(owner) + syncKey(animeId, malId, anilistId), action = TrackerSyncAction.DELETE,
            animeId = animeId, malId = malId, anilistId = anilistId,
            pendingMal = !credentials.malAccessToken.isNullOrBlank(), pendingAnilist = !credentials.anilistAccessToken.isNullOrBlank(),
            updatedAt = currentTimeMillis()), owner)
    }
    suspend fun retryPending(expected: ViewingScope? = ViewingProfileContext.snapshotExpectation()) {
        val owner = expected ?: return
        if (!valid(owner)) return
        mutex.withLock {
            if (!valid(owner) || !settingsStore.trackerAutoSyncFlow.first()) return
            val jobs = settingsStore.trackerSyncQueueFlow.first().toMutableList()
            for (index in jobs.indices) {
                if (!valid(owner)) return
                if (!jobs[index].key.startsWith(prefix(owner))) continue
                jobs[index] = process(jobs[index], owner)
                if (!valid(owner)) return
                settingsStore.setTrackerSyncQueue(jobs.filter { it.pendingMal || it.pendingAnilist })
            }
            refreshStatus()
        }
    }
    private suspend fun enqueue(job: TrackerSyncJob, owner: ViewingScope) {
        mutex.withLock {
            if (!valid(owner)) return
            val jobs = settingsStore.trackerSyncQueueFlow.first().toMutableList()
            val old = jobs.firstOrNull { it.key == job.key }
            jobs.removeAll { it.key == job.key }
            jobs += coalesceTrackerJobs(old, job)
            if (!valid(owner)) return
            settingsStore.setTrackerSyncQueue(jobs)
        }
        scope.launch { retryPending(owner) }
    }
    private suspend fun process(input: TrackerSyncJob, owner: ViewingScope): TrackerSyncJob {
        var malId = input.malId
        var anilistId = input.anilistId
        if (anilistId == null && malId != null) anilistId = idCache.getAll()[malId] ?: trackingService.lookupAnilistIdFromMal(malId)
        if (malId == null && anilistId != null) malId = idCache.getMalForAnilist(anilistId)
        if (!valid(owner)) return input
        if (malId != null && anilistId != null) idCache.put(malId, anilistId)
        var job = input.copy(malId = malId, anilistId = anilistId)
        if (job.pendingMal && valid(owner)) {
            val ok = malId?.let { id ->
                if (job.action == TrackerSyncAction.DELETE) trackingService.deleteMalEntry(id)
                else trackingService.updateMalEntry(id, job.status, job.progress, job.totalEpisodes, job.startedAt, job.completedAt)
            } ?: false
            job = job.copy(pendingMal = !ok, malError = if (ok) null else "MAL sync pending")
        }
        if (job.pendingAnilist && valid(owner)) {
            val ok = anilistId?.let { id ->
                if (job.action == TrackerSyncAction.DELETE) trackingService.deleteAnilistEntry(id)
                else trackingService.updateAnilistEntry(id, job.status, job.progress, job.totalEpisodes, job.startedAt, job.completedAt)
            } ?: false
            job = job.copy(pendingAnilist = !ok, anilistError = if (ok) null else "AniList sync pending")
        }
        if (!job.pendingMal && !job.pendingAnilist && valid(owner)) settingsStore.setTrackerSyncLastSuccess(currentTimeMillis(), owner)
        return job
    }
    private suspend fun refreshStatus() {
        val expected = ViewingProfileContext.snapshotExpectation()
        if (!valid(expected)) { _status.value = AutoSyncStatus(); return }
        val jobs = settingsStore.trackerSyncQueueFlow.first().filter { it.key.startsWith(prefix(expected!!)) }
        if (!valid(expected)) return
        _status.value = AutoSyncStatus(enabled = settingsStore.trackerAutoSyncFlow.first(), pendingCount = jobs.size,
            lastSuccessAt = settingsStore.trackerSyncLastSuccessFlow.first(), malError = jobs.firstNotNullOfOrNull { it.malError },
            anilistError = jobs.firstNotNullOfOrNull { it.anilistError })
    }
    private fun syncKey(animeId: String, malId: Int?, anilistId: Int?): String =
        anilistId?.takeIf { it > 0 }?.let { "anilist:$it" } ?: malId?.takeIf { it > 0 }?.let { "mal:$it" } ?: "anime:${animeId.lowercase()}"
}

internal fun coalesceTrackerJobs(old: TrackerSyncJob?, latest: TrackerSyncJob): TrackerSyncJob = latest.copy(
    malId = latest.malId ?: old?.malId, anilistId = latest.anilistId ?: old?.anilistId,
    progress = latest.progress ?: old?.progress, totalEpisodes = latest.totalEpisodes ?: old?.totalEpisodes,
    startedAt = latest.startedAt ?: old?.startedAt, completedAt = latest.completedAt ?: old?.completedAt,
)
