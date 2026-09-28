package com.r3ap3redit.anisurgex.data.services

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.ScheduleApiResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class ScheduleService(
    private val sessionStore: SessionStore,
    private val httpClient: HttpClient,
) {
    suspend fun fetchSchedule(
        tz: String = "UTC",
        year: Int? = null,
        month: Int? = null,
    ): ScheduleApiResponse {
        val expected = ViewingProfileContext.snapshotExpectation() ?: return ScheduleApiResponse()
        return try {
            val response = httpClient.get("${AppComponent.PROJECT_R_BASE_URL}/schedule") {
                parameter("tz", tz)
                year?.let { parameter("year", it) }
                month?.let { parameter("month", it) }
            }
            val result: ScheduleApiResponse = response.body()
            if (!ViewingProfileContext.isCurrent(expected)) throw CancellationException("Viewing profile changed")
            if (!expected.isChild) return result
            val semaphore = Semaphore(4)
            val decisions = coroutineScope {
                result.schedule.flatMap { it.episodes }.map { it.activeSlug }.distinct().map { id ->
                    async {
                        semaphore.withPermit {
                            id to (AppComponent.viewingFeaturesService.checkContent(id, expected).getOrNull()?.allowed == true)
                        }
                    }
                }.awaitAll().toMap()
            }
            if (!ViewingProfileContext.isCurrent(expected)) throw CancellationException("Viewing profile changed")
            result.copy(schedule = result.schedule.map { day ->
                day.copy(episodes = day.episodes.filter { decisions[it.activeSlug] == true })
            })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("[ScheduleService] fetchSchedule error: ${e.message}")
            ScheduleApiResponse()
        }
    }
}
