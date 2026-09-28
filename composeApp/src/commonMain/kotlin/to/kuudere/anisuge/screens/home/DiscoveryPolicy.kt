package com.r3ap3redit.anisurgex.screens.home

import com.r3ap3redit.anisurgex.data.models.AnimeItem
import com.r3ap3redit.anisurgex.data.models.DiscoveryPreferences

internal fun animeIdentityKeys(anime: AnimeItem): Set<String> = buildSet {
    sequenceOf(anime.animeId, anime.activeSlug, anime.id).filter(String::isNotBlank)
        .forEach { add(it.trim().lowercase()) }
    anime.anilistId?.let { add("anilist:$it") }
    anime.malId?.let { add("mal:$it") }
}

internal fun filterDiscoveryItems(
    items: List<AnimeItem>,
    preferences: DiscoveryPreferences,
    completedKeys: Set<String>,
    seedKeys: Set<String> = emptySet(),
): List<AnimeItem> {
    val excluded = preferences.notInterestedAnimeIds.mapTo(mutableSetOf()) { it.trim().lowercase() }
    excluded += seedKeys
    if (preferences.hideCompleted) excluded += completedKeys
    val seen = mutableSetOf<String>()
    return items.filter { item ->
        val keys = animeIdentityKeys(item)
        if (keys.isEmpty() || keys.any { it in excluded || it in seen }) false
        else { seen += keys; true }
    }
}
