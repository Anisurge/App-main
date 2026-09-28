package com.r3ap3redit.anisurgex.data.models

import com.r3ap3redit.anisurgex.data.services.ViewingScope
import kotlinx.serialization.Serializable

/** Server-owned selection. Missing safety fields are decoding errors, never primary defaults. */
@Serializable
data class ProfileState(
    val familyEnabled: Boolean,
    val locked: Boolean,
    val activeProfileId: String? = null,
    val profiles: List<ViewingProfile>,
)

@Serializable
data class ViewingProfile(
    val id: String,
    val name: String,
    val isPrimary: Boolean,
    val isChild: Boolean,
    val avatarUrl: String? = null,
    val hasPin: Boolean,
    val maxAgeRating: Int? = null,
    val blockUnrated: Boolean,
)

@Serializable
data class CreateViewingProfileRequest(
    val name: String,
    val isChild: Boolean,
    val maxAgeRating: Int? = null,
    val blockUnrated: Boolean,
    val pin: String? = null,
    val parentPin: String,
)

@Serializable
data class UpdateViewingProfileRequest(
    val name: String? = null,
    val isChild: Boolean? = null,
    val maxAgeRating: Int? = null,
    val blockUnrated: Boolean? = null,
    val pin: String? = null,
    val parentPin: String,
)

@Serializable
data class ContentCheck(val allowed: Boolean, val reason: String? = null)

@Serializable
data class CollectionItem(
    val animeId: String,
    val title: String,
    val poster: String? = null,
    val anilistId: Int? = null,
    val malId: Int? = null,
    val tags: List<String> = emptyList(),
    val position: Int = 0,
)

@Serializable
data class AnimeCollection(
    val id: String,
    val name: String,
    val description: String = "",
    val coverUrl: String? = null,
    val tags: List<String> = emptyList(),
    val items: List<CollectionItem> = emptyList(),
    val revision: Int,
    val shareUrl: String? = null,
)

@Serializable
data class CreateCollectionRequest(
    val name: String,
    val description: String? = null,
    val coverUrl: String? = null,
    val tags: List<String>? = null,
)

@Serializable
data class UpdateCollectionRequest(
    val name: String? = null,
    val description: String? = null,
    val coverUrl: String? = null,
    val tags: List<String>? = null,
    val revision: Int? = null,
)

@Serializable
data class CollectionItemRequest(
    val animeId: String,
    val title: String,
    val poster: String? = null,
    val anilistId: Int? = null,
    val malId: Int? = null,
    val tags: List<String>? = null,
)

@Serializable
data class DiscoveryPreferences(
    val hideCompleted: Boolean = false,
    val notInterestedAnimeIds: List<String> = emptyList(),
)

@Serializable
data class UpdateDiscoveryPreferencesRequest(
    val hideCompleted: Boolean? = null,
    val notInterestedAnimeIds: List<String>? = null,
)

@Serializable
data class HandoffDevice(
    val id: String,
    val deviceName: String,
    val platform: String,
    val current: Boolean,
    val profileId: String,
    val available: Boolean,
    val lastSeenAt: String,
)

@Serializable
data class PlaybackHandoff(
    val id: String,
    val animeId: String,
    val episodeId: String,
    val currentTime: Double,
    val duration: Double,
    val title: String,
    val server: String? = null,
    val language: String? = null,
    val expiresAt: String,
)

/** Catalog identifiers and exact seconds only. Never include streams, files, or credentials. */
@Serializable
data class SendPlaybackHandoffRequest(
    val targetDeviceId: String,
    val requestId: String,
    val animeId: String,
    val episodeId: String,
    val currentTime: Double,
    val duration: Double,
    val title: String,
    val server: String? = null,
    val language: String? = null,
)

/** A fresh server response is the only source of enabled=true; callers must also check the live service gate. */
data class ViewingFeatureState(
    val viewingInsightsEnabled: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
    val generation: Long = 0L,
    val scope: ViewingScope? = null,
    val checkedAtEpochMillis: Long? = null,
    val viewingInsightsStartsAt: String? = null,
    val viewingInsightsEndsAt: String? = null,
    val viewingInsightsTerms: String = "",
    val viewingInsightsTermsVersion: String = "",
    val viewingInsightsRecapEnabled: Boolean = false,
)

@Serializable
data class ViewingEvent(
    val eventId: String,
    val playbackSessionId: String,
    val sequence: Int,
    val animeId: String,
    val episodeId: String,
    val title: String,
    val genres: List<String>,
    val playedSeconds: Double,
    val occurredAt: String,
)

@Serializable
data class ViewingInsights(
    val year: Int,
    val watchSeconds: Double,
    /** Distinct episodes and anime with measured viewing, not completion counts. */
    val episodes: Int,
    val anime: Int,
    val coverageStartedAt: String? = null,
    val months: List<ViewingInsightMonth>,
    val genres: List<ViewingInsightGenre>,
    val topAnime: List<ViewingInsightAnime>,
    val completedSeries: Int = 0,
)

@Serializable
data class ViewingInsightMonth(val month: Int, val watchSeconds: Double)

@Serializable
data class ViewingInsightGenre(val name: String, val watchSeconds: Double)

@Serializable
data class ViewingInsightAnime(val animeId: String, val title: String, val watchSeconds: Double)
