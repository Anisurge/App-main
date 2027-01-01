package com.r3ap3redit.anisurgex.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import coil3.SingletonImageLoader
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest

/**
 * Warms Coil's memory & disk cache for upcoming hero spotlight banners and posters
 * across Android and Desktop so carousel transitions render without placeholder flashes.
 */
@Composable
fun PrefetchHeroImages(
    urls: List<String>,
    maxCount: Int = 6,
) {
    val context = LocalPlatformContext.current
    val targets = remember(urls, maxCount) {
        urls.asSequence()
            .map { it.trim() }
            .filter { it.startsWith("http") }
            .distinct()
            .take(maxCount)
            .toList()
    }
    LaunchedEffect(targets) {
        if (targets.isEmpty()) return@LaunchedEffect
        val loader = SingletonImageLoader.get(context)
        targets.forEach { url ->
            loader.enqueue(
                ImageRequest.Builder(context)
                    .data(url)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .build(),
            )
        }
    }
}
