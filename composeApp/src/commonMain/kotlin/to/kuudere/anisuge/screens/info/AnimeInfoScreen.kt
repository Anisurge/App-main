package com.r3ap3redit.anisurgex.screens.info
import com.r3ap3redit.anisurgex.theme.LocalMizukiTypography
import com.r3ap3redit.anisurgex.theme.MizukiTheme

import com.r3ap3redit.anisurgex.utils.formatFloat
import androidx.compose.animation.*
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import com.r3ap3redit.anisurgex.ui.AlertDialog
import com.r3ap3redit.anisurgex.ui.BottomSheetDefaults
import com.r3ap3redit.anisurgex.ui.Card
import com.r3ap3redit.anisurgex.ui.Button
import com.r3ap3redit.anisurgex.ui.ButtonDefaults
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.HorizontalDivider
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.LinearProgressIndicator
import com.r3ap3redit.anisurgex.ui.ModalBottomSheet
import com.r3ap3redit.anisurgex.ui.OutlinedTextField
import com.r3ap3redit.anisurgex.ui.OutlinedTextFieldDefaults
import com.r3ap3redit.anisurgex.ui.Surface
import com.r3ap3redit.anisurgex.ui.Text
import com.r3ap3redit.anisurgex.ui.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import com.r3ap3redit.anisurgex.ui.safeClearFocus
import com.r3ap3redit.anisurgex.ui.ChristmasTree
import com.r3ap3redit.anisurgex.ui.SnowfallOverlay
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil3.compose.AsyncImage
import io.ktor.client.call.body
import io.ktor.client.plugins.timeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.isSuccess
import io.ktor.utils.io.readAvailable
import okio.buffer
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.platform.KmpFileSystem
import com.r3ap3redit.anisurgex.utils.getDownloadsDirectory
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import com.r3ap3redit.anisurgex.data.models.AnimeDetails
import com.r3ap3redit.anisurgex.data.models.AnimeThemeItem
import com.r3ap3redit.anisurgex.data.models.FranchiseEntry
import com.r3ap3redit.anisurgex.player.VideoPlayerSurface
import com.r3ap3redit.anisurgex.player.rememberVideoPlayerState
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.i18n.resolveDisplayTitle
import com.r3ap3redit.anisurgex.ui.AudioLangPickerDialog
import com.r3ap3redit.anisurgex.ui.WatchlistBottomSheet
import com.r3ap3redit.anisurgex.data.models.EpisodeItem
import com.r3ap3redit.anisurgex.data.models.PlayerType
import com.r3ap3redit.anisurgex.platform.isAndroidTvPlatform
import com.r3ap3redit.anisurgex.ui.TvTheme
import com.r3ap3redit.anisurgex.ui.tryRequestFocus
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import androidx.compose.ui.input.key.Key
import com.r3ap3redit.anisurgex.data.models.resolvedTitle
import com.r3ap3redit.anisurgex.theme.MizukiPlayerTypography
import com.composables.icons.lucide.ArrowUpDown
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.Download
import com.composables.icons.lucide.Lock
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Music
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.Share2
import com.composables.icons.lucide.Star
import top.yukonga.miuix.kmp.squircle.SquircleDefaults
import top.yukonga.miuix.kmp.squircle.addSquircleRect
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Calendar
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.CircleCheck
import com.composables.icons.lucide.CirclePlay
import com.composables.icons.lucide.Clock
import com.composables.icons.lucide.Heart
import com.composables.icons.lucide.Library
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.Plus
import com.composables.icons.lucide.SlidersHorizontal
import com.composables.icons.lucide.X

@Composable
fun AnimeInfoScreen(
    animeId: String,
    viewModel: AnimeInfoViewModel,
    onBack: () -> Unit,
    onWatchEpisode: (String, String, Int) -> Unit,
    onDownloadsClick: () -> Unit = {},
    isPremiumUser: Boolean = false,
    onGenreClick: (String) -> Unit = {},
    onAnimeClick: (String) -> Unit = {},
    onExit: () -> Unit = {}
) {
    LaunchedEffect(animeId) {
        viewModel.loadAnimeInfo(animeId)
    }

    val state by viewModel.uiState.collectAsState()
    val pendingExtensionMatch by AppComponent.extensionManager.pendingMatch.collectAsState()
    // Settings → Preferences default audio (true = Dub). Do not hardcode "sub" on play.
    val preferDub by AppComponent.settingsStore.defaultLangFlow.collectAsState(initial = false)
    val rememberAudioLang by AppComponent.settingsStore.rememberAudioLangFlow.collectAsState(initial = false)
    val preferredWatchLang = if (preferDub) "dub" else "sub"
    val scope = rememberCoroutineScope()

    var showLangPicker by remember { mutableStateOf(false) }
    var pendingWatchSlug by remember { mutableStateOf("") }
    var pendingWatchEpisode by remember { mutableStateOf(1) }

    fun requestWatch(slug: String, episode: Int) {
        pendingWatchSlug = slug
        pendingWatchEpisode = episode
        // Saved preference: stream immediately with default Sub/Dub (no prompt).
        if (rememberAudioLang) {
            onWatchEpisode(slug, preferredWatchLang, episode)
        } else {
            showLangPicker = true
        }
    }

    fun applyWatchLang(lang: String, savePreference: Boolean) {
        showLangPicker = false
        val slug = pendingWatchSlug
        val episode = pendingWatchEpisode
        if (savePreference) {
            scope.launch {
                AppComponent.settingsStore.setDefaultLang(lang == "dub")
                AppComponent.settingsStore.setRememberAudioLang(true)
            }
        }
        onWatchEpisode(slug, lang, episode)
    }

    pendingExtensionMatch?.let { pending ->
        AlertDialog(
            onDismissRequest = {
                AppComponent.extensionManager.choosePendingMatch(pending.requestId, null)
            },
            shape = InfoSquircleShape(24.dp),
            containerColor = AppColors.surface,
            titleContentColor = AppColors.text,
            textContentColor = AppColors.textMuted,
            title = { Text("Choose the correct anime", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "${pending.sourceName} returned multiple matches for ${pending.animeTitle}.",
                        color = AppColors.textMuted,
                    )
                    pending.candidates.forEach { (media, confidence) ->
                        Card(
                            modifier = Modifier.fillMaxWidth().tvFocusableClick(
                                shape = InfoSquircleShape(12.dp),
                                onClick = {
                                    AppComponent.extensionManager.choosePendingMatch(pending.requestId, media)
                                },
                            ),
                            shape = InfoSquircleShape(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                media.thumbnailUrl?.let {
                                    AsyncImage(
                                        model = it,
                                        contentDescription = null,
                                        modifier = Modifier.size(46.dp, 64.dp).squircleClip(cornerRadius = 4.dp),
                                        contentScale = ContentScale.Crop,
                                    )
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(media.title, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${(confidence * 100).toInt()}% match",
                                        fontSize = 12.sp,
                                        color = AppColors.textMuted,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                Box(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .tvFocusableClick(
                            shape = InfoSquircleShape(12.dp),
                            onClick = {
                                AppComponent.extensionManager.choosePendingMatch(pending.requestId, null)
                            },
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) { Text("Cancel", color = AppColors.text) }
            },
        )
    }
    val preferRomajiAnimeTitles by com.r3ap3redit.anisurgex.AppComponent.settingsStore.preferRomajiAnimeTitlesFlow.collectAsState(
        initial = false
    )
    val showFullAnimeTitles by com.r3ap3redit.anisurgex.AppComponent.settingsStore.showFullAnimeTitlesFlow.collectAsState(
        initial = false
    )
    var showEpisodes by remember { mutableStateOf(true) }
    var selectedEpisodeForDownload by remember { mutableStateOf<com.r3ap3redit.anisurgex.data.models.EpisodeItem?>(null) }
    var batchPickerEpisodes by remember { mutableStateOf<List<com.r3ap3redit.anisurgex.data.models.EpisodeItem>>(emptyList()) }
    var batchPreflightMessage by remember { mutableStateOf<String?>(null) }
    var batchPreflightError by remember { mutableStateOf<String?>(null) }
    var previewImageUrl by remember { mutableStateOf<String?>(null) }
    val batchScope = rememberCoroutineScope()

    // Auto-load episodes since it's the default tab
    LaunchedEffect(state.details) {
        if (state.details != null && state.episodes.isEmpty() && !state.isLoadingEpisodes) {
            viewModel.loadEpisodes()
        }
    }

    if (selectedEpisodeForDownload != null && state.details != null) {
        val ep = selectedEpisodeForDownload!!
        val anilistId = state.details!!.anilistId ?: 0
        DownloadEpisodeDialog(
            animeId = state.details!!.id,
            episodeId = ep.id,
            episodeNumber = ep.number,
            anilistId = anilistId,
            estimatedDurationSeconds = estimateDownloadDurationSeconds(ep, state.details!!.duration),
            episodeDisplayTitle = state.details!!.title.displayTitle(preferRomajiAnimeTitles),
            coverImage = state.details!!.image.takeIf { it.isNotBlank() }
                ?: state.details!!.poster.takeIf { it.isNotBlank() }
                ?: state.details!!.cover.takeIf { it.isNotBlank() },
            infoService = com.r3ap3redit.anisurgex.AppComponent.infoService,
            serverRepository = com.r3ap3redit.anisurgex.AppComponent.serverRepository,
            onDismiss = { selectedEpisodeForDownload = null },
            onStartDownload = { server, subtitleLabels, audioLang, downloadFonts, headers, m3u8Url, preferBatchDub, subtitleTracks ->
                val title = state.details!!.title.displayTitle(preferRomajiAnimeTitles)
                com.r3ap3redit.anisurgex.utils.DownloadManager.startDownload(
                    animeId = state.details!!.id,
                    anilistId = anilistId,
                    episodeNumber = ep.number,
                    title = title,
                    coverImage = state.details!!.bestCoverImage(),
                    server = server,
                    subtitleLabels = subtitleLabels,
                    audioLang = audioLang,
                    downloadFonts = downloadFonts,
                    headers = headers,
                    m3u8Url = m3u8Url,
                    preferBatchDub = preferBatchDub,
                    useParallelSegments = isPremiumUser,
                    subtitleTracks = subtitleTracks,
                )
            }
        )
    }

    if (batchPickerEpisodes.isNotEmpty()) {
        SeasonBatchPickerDialog(
            episodes = batchPickerEpisodes,
            onDismiss = { batchPickerEpisodes = emptyList() },
            onConfirm = { episodes, chosenServer, preferDub ->
                batchPickerEpisodes = emptyList()
                val details = state.details ?: return@SeasonBatchPickerDialog
                val anilistId = details.anilistId ?: 0
                val title = details.title.displayTitle(preferRomajiAnimeTitles)
                val cover = details.bestCoverImage()
                batchScope.launch {
                    val batch = episodes
                        .sortedBy { it.number }
                        .take(com.r3ap3redit.anisurgex.utils.DownloadManager.MAX_SEASON_BATCH_EPISODES)
                    val audioLabel = if (preferDub) "Dub" else "Sub"
                    val server = preflightBatchDownloadServer(
                        animeId = details.animeId,
                        titles = listOf(
                            details.title.english,
                            details.title.romaji,
                            details.title.native,
                            details.title.userPreferred,
                        ),
                        synonyms = details.synonyms.orEmpty(),
                        anilistId = anilistId,
                        episodes = batch,
                        preferredServer = chosenServer,
                        preferDub = preferDub,
                        onStatus = { batchPreflightMessage = it },
                        onFailure = { failedServer, failedEpisodes ->
                            batchPreflightMessage =
                                "$failedServer ($audioLabel) failed for ${failedEpisodes.size} episode${if (failedEpisodes.size == 1) "" else "s"}: ${
                                    failedEpisodes.take(8).joinToString(", ") { "Ep ${it.number}" }
                                }. Trying a backup server..."
                        },
                    )
                    if (server == null) {
                        batchPreflightError =
                            "Batch check failed for $audioLabel on $chosenServer and backups. Some selected episodes did not return a usable stream. Try the other audio, fewer episodes, or single download for the failing ones."
                        batchPreflightMessage = null
                        return@launch
                    }
                    com.r3ap3redit.anisurgex.utils.DownloadManager.startSeasonBatchDownload(
                        episodes = batch.map { ep ->
                            com.r3ap3redit.anisurgex.utils.BatchEpisodeDownload(
                                animeId = details.id,
                                anilistId = anilistId,
                                episodeNumber = ep.number,
                                title = title,
                                coverImage = cover,
                            )
                        },
                        server = server,
                        subtitleLabels = if (preferDub) emptyList() else listOf("English"),
                        audioLang = if (preferDub) "dub" else "sub",
                        downloadFonts = true,
                        headers = null,
                        preferBatchDub = preferDub,
                    )
                    batchPreflightMessage = null
                    onDownloadsClick()
                }
            },
        )
    }

    if (batchPreflightMessage != null || batchPreflightError != null) {
        AlertDialog(
            onDismissRequest = { if (batchPreflightError != null) batchPreflightError = null },
            shape = InfoSquircleShape(24.dp),
            containerColor = AppColors.surface,
            title = {
                Text(
                    if (batchPreflightError == null) "Checking episodes" else "Batch check failed",
                    color = AppColors.text,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (batchPreflightError == null) {
                        CircularProgressIndicator(
                            color = MizukiInfoTokens.Amber,
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp
                        )
                    }
                    Text(
                        batchPreflightError ?: batchPreflightMessage.orEmpty(),
                        color = MizukiInfoTokens.Secondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )
                }
            },
            confirmButton = {
                if (batchPreflightError != null) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .squircleBackground(color = AppColors.text, cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp)
                            .tvFocusableClick(
                                shape = InfoSquircleShape(14.dp),
                                onClick = { batchPreflightError = null },
                            )
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("OK", color = Color.Black, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
        )
    }

    fun openBatchPicker(episodes: List<com.r3ap3redit.anisurgex.data.models.EpisodeItem>) {
        val sorted = episodes.sortedBy { it.number }
        if (sorted.isEmpty()) return
        batchPickerEpisodes = sorted
    }

    if (showLangPicker) {
        AudioLangPickerDialog(
            episodeLabel = pendingWatchEpisode.toString(),
            onSelectSub = { save -> applyWatchLang("sub", save) },
            onSelectDub = { save -> applyWatchLang("dub", save) },
            onDismiss = { showLangPicker = false },
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(AppColors.background)) {
        if (state.isLoading) {
            com.r3ap3redit.anisurgex.ui.MizukiInfoSkeleton(Modifier.fillMaxSize())
        } else if (state.error != null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(state.error ?: "Unknown error", color = AppColors.text)
            }
        } else if (state.details != null) {
            val anime = state.details!!
            val shareAnime = {
                com.r3ap3redit.anisurgex.platform.shareText(
                    text = buildAnimeShareText(anime, animeId, preferRomajiAnimeTitles),
                    title = anime.title.displayTitle(preferRomajiAnimeTitles),
                )
                Unit
            }
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val isDesktop = maxWidth >= 720.dp
                if (isAndroidTvPlatform) {
                    // TV: Sub/Dub chosen on the info page — no modal dialog.
                    var tvLang by remember(anime.activeSlug) { mutableStateOf(preferredWatchLang) }
                    LaunchedEffect(preferredWatchLang) {
                        // Keep in sync when user changes Settings default lang.
                        tvLang = preferredWatchLang
                    }
                    TvLayout(
                        anime = anime,
                        state = state,
                        selectedLang = tvLang,
                        onLangSelected = { tvLang = it },
                        onBack = onBack,
                        onWatchlistUpdate = { viewModel.updateWatchlist(it) },
                        onWatchNow = {
                            val target = resolveContinueTarget(anime, state.episodeProgress, state.episodes)
                            onWatchEpisode(anime.activeSlug, tvLang, target.episodeNumber)
                        },
                        onWatchEpisode = { epNum ->
                            onWatchEpisode(anime.activeSlug, tvLang, epNum)
                        },
                        onPosterClick = { previewImageUrl = it },
                        showFullAnimeTitles = showFullAnimeTitles,
                    )
                } else {
                    MizukiAnimeInfoLayout(
                        anime = anime,
                        state = state,
                        isDesktop = isDesktop,
                        onBack = onBack,
                        onWatchlistUpdate = { viewModel.updateWatchlist(it) },
                        onWatchNow = {
                            val target = resolveContinueTarget(anime, state.episodeProgress, state.episodes)
                            requestWatch(anime.activeSlug, target.episodeNumber)
                        },
                        onWatchEpisode = { epNum -> requestWatch(anime.activeSlug, epNum) },
                        onGenreClick = onGenreClick,
                        onDownloadEpisode = { selectedEpisodeForDownload = it },
                        onDownloadSeason = { episodes -> if (isPremiumUser) openBatchPicker(episodes) },
                        isPremiumUser = isPremiumUser,
                        onShareAnime = shareAnime,
                        onDownloadsClick = onDownloadsClick,
                        onAnimeClick = onAnimeClick,
                        onPosterClick = { previewImageUrl = it },
                        showFullAnimeTitles = showFullAnimeTitles,
                        onExpandThemes = { viewModel.expandThemes() },
                        onExtensionChipClick = { viewModel.clearAndRetryExtensionMapping() },
                    )
                }

                // Fullscreen image preview overlay
                previewImageUrl?.let { url ->
                    FullScreenImagePreview(
                        imageUrl = url,
                        animeTitle = anime.resolveDisplayTitle(),
                        onDismiss = { previewImageUrl = null },
                    )
                }
            }
        }
    }
}

private fun stripHtmlTags(htmlContent: String): String {
    return htmlContent.replace(Regex("<.*?>"), "").replace("&quot;", "\"").replace("&amp;", "&").replace("&#039;", "'")
        .replace("<br>", "\n").replace("<br/>", "\n")
}

private fun buildAnimeShareText(
    anime: AnimeDetails,
    routeAnimeId: String,
    preferRomajiAnimeTitles: Boolean,
): String {
    val id = anime.animeId.ifBlank { routeAnimeId }
    val title = anime.title.displayTitle(preferRomajiAnimeTitles).ifBlank { "this anime" }
    return "$title\nWatch this on Mizuki:\nhttps://mizuki.to/anime/$id"
}

private fun AnimeDetails.bestCoverImage(): String =
    image.takeIf { it.isNotBlank() }
        ?: poster.takeIf { it.isNotBlank() }
        ?: cover

private data class RelatedSeasonItem(
    val animeId: String,
    val title: String,
    val coverUrl: String?,
    val relationType: String?,
    val format: String?,
    val seasonYear: Int?,
    val isCurrent: Boolean,
)

private fun FranchiseEntry.toRelatedSeasonItem(): RelatedSeasonItem = RelatedSeasonItem(
    animeId = animeId,
    title = title,
    coverUrl = coverUrl,
    relationType = relationType,
    format = format,
    seasonYear = startDate?.year?.takeIf { it > 0 },
    isCurrent = isCurrent,
)

private fun JsonObject.toRelatedSeasonItem(currentAnimeId: String): RelatedSeasonItem? {
    val node = this["node"] as? JsonObject ?: this
    val animeId = node.stringValue("anime_id")
        ?: node.stringValue("id")
        ?: this.stringValue("anime_id")
        ?: this.stringValue("id")
        ?: return null
    val titleObj = node["title"] as? JsonObject
    val title = titleObj?.stringValue("english")
        ?: titleObj?.stringValue("romaji")
        ?: titleObj?.stringValue("user_preferred")
        ?: titleObj?.stringValue("native")
        ?: node.stringValue("title")
        ?: animeId
    val coverObj = node["cover_image"] as? JsonObject
    val coverUrl = coverObj?.stringValue("extra_large")
        ?: coverObj?.stringValue("large")
        ?: coverObj?.stringValue("medium")
    val relationType = this.stringValue("relation_type")
        ?: this.stringValue("relationType")
        ?: this.stringValue("type")
        ?: node.stringValue("relation_type")
        ?: node.stringValue("relationType")
    return RelatedSeasonItem(
        animeId = animeId,
        title = title,
        coverUrl = coverUrl,
        relationType = relationType?.replace('_', ' ')?.lowercase()?.replaceFirstChar { it.uppercase() },
        format = node.stringValue("format"),
        seasonYear = node.intValue("season_year") ?: this.intValue("season_year"),
        isCurrent = animeId == currentAnimeId,
    )
}

private fun JsonObject.stringValue(key: String): String? =
    (this[key] as? JsonPrimitive)
        ?.contentOrNull
        ?.takeIf { it.isNotBlank() && it != "null" }

private fun JsonObject.intValue(key: String): Int? =
    (this[key] as? JsonPrimitive)?.contentOrNull?.toIntOrNull()

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnimeStatPillsRow(
    anime: AnimeDetails,
    modifier: Modifier = Modifier,
) {
    val ratingValue = ((anime.score ?: anime.malScore ?: 0)) / 20.0
    val scoreText = if (ratingValue > 0.0) formatFloat(ratingValue * 2.0, 1) else null
    val seasonStr = anime.season?.lowercase()?.replaceFirstChar { it.uppercase() }
    val seasonLabel = if (seasonStr != null && anime.seasonYear != null) "$seasonStr ${anime.seasonYear}" else anime.year?.takeIf { it > 0 }?.toString()
    val formatLabel = anime.format.takeIf { it.isNotBlank() }
    val epCount = anime.episodesTotal.takeIf { it > 0 }
        ?: anime.lastEpisode?.takeIf { it > 0 }
        ?: anime.episodes?.size?.takeIf { it > 0 }
    val epCountLabel = epCount?.let { "$it Episodes" }
    val durationLabel = anime.duration?.takeIf { it > 0 }?.let { "${it}m/ep" }
    val statusLabel = anime.status.takeIf { it.isNotBlank() }?.replaceFirstChar { it.uppercase() }

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (scoreText != null) {
            Box(
                modifier = Modifier
                    .squircleClip(cornerRadius = 999.dp)
                    .background(MizukiInfoTokens.Amber.copy(alpha = 0.12f))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        Lucide.Star,
                        contentDescription = "Rating",
                        tint = MizukiInfoTokens.Amber,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        scoreText,
                        color = MizukiInfoTokens.AmberLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (seasonLabel != null) {
            GlassStatPill(icon = Lucide.Calendar, text = seasonLabel)
        }

        if (formatLabel != null) {
            GlassStatPill(text = formatLabel)
        }

        if (epCountLabel != null) {
            GlassStatPill(icon = Lucide.Library, text = epCountLabel)
        }

        if (durationLabel != null) {
            GlassStatPill(icon = Lucide.Clock, text = durationLabel)
        }

        if (statusLabel != null) {
            val isReleasing = statusLabel.contains("Releasing", ignoreCase = true) || statusLabel.contains("Ongoing", ignoreCase = true)
            val dotColor = if (isReleasing) Color(0xFF4CAF50) else Color(0xFF2196F3)
            Box(
                modifier = Modifier
                    .squircleClip(cornerRadius = 999.dp)
                    .background(AppColors.text.copy(alpha = 0.08f))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Text(
                        statusLabel,
                        color = AppColors.text.copy(alpha = 0.9f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    text: String,
) {
    Box(
        modifier = Modifier
            .squircleClip(cornerRadius = 999.dp)
            .background(AppColors.text.copy(alpha = 0.08f))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = AppColors.text.copy(alpha = 0.7f),
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text,
                color = AppColors.text.copy(alpha = 0.9f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun FranchiseOrderSection(
    state: AnimeInfoUiState,
    onAnimeClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = state.franchiseOrder.map { it.toRelatedSeasonItem() }
    if (items.isEmpty() && !state.isLoadingFranchise) return

    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Franchise",
                color = AppColors.text,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
            )
            if (items.size > 1) {
                Text(
                    text = "${items.size} entries",
                    color = AppColors.textDim,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        if (state.isLoadingFranchise && items.size <= 1) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(3.dp).squircleClip(cornerRadius = 999.dp),
                color = AppColors.accent,
                trackColor = AppColors.surfaceVariant,
            )
            return@Column
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(items) { item ->
                RelatedSeasonCard(
                    item = item,
                    onClick = { if (!item.isCurrent) onAnimeClick(item.animeId) },
                )
            }
        }
    }
}

@Composable
private fun MizukiMusicTabSection(
    state: AnimeInfoUiState,
    isDesktop: Boolean,
    onExpandThemes: () -> Unit,
) {
    var selectedCategory by remember { mutableStateOf("OP") }
    var selectedTheme by remember { mutableStateOf<AnimeThemeItem?>(null) }
    LaunchedEffect(state.details?.animeId, state.themesAnilistId) {
        selectedTheme = null
    }
    var downloadStatus by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(downloadStatus) {
        if (downloadStatus != null) {
            kotlinx.coroutines.delay(3000)
            downloadStatus = null
        }
    }

    val opCount = remember(state.themes) { state.themes.count { it.type.equals("OP", ignoreCase = true) } }
    val edCount = remember(state.themes) { state.themes.count { it.type.equals("ED", ignoreCase = true) } }
    LaunchedEffect(opCount, edCount) {
        if (opCount == 0 && edCount > 0) selectedCategory = "ED"
    }

    val filteredThemes = remember(state.themes, selectedCategory) {
        state.themes.filter { it.type.equals(selectedCategory, ignoreCase = true) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "Openings & Endings",
                    color = AppColors.text,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                )
                Text(
                    if (state.themes.isEmpty()) "No theme tracks indexed yet"
                    else "${state.themes.size} soundtrack${if (state.themes.size == 1) "" else "s"} available",
                    color = AppColors.textMuted,
                    fontSize = 13.sp,
                )
            }
        }

        // Spring-settled capsule category switcher
        val categories = remember(opCount, edCount) {
            listOf(
                "OP" to if (opCount > 0) "Openings ($opCount)" else "Openings",
                "ED" to if (edCount > 0) "Endings ($edCount)" else "Endings",
            )
        }
        val selectedIndex = if (selectedCategory == "ED") 1 else 0
        BoxWithConstraints(
            modifier = (if (isDesktop) Modifier.width(340.dp) else Modifier.fillMaxWidth())
                .height(44.dp)
                .squircleClip(cornerRadius = 999.dp)
                .background(AppColors.surfaceVariant)
                .padding(4.dp),
        ) {
            val pillWidth = maxWidth / 2
            val indicatorOffset by animateDpAsState(
                targetValue = pillWidth * selectedIndex,
                animationSpec = spring(dampingRatio = 0.76f, stiffness = 400f),
                label = "musicCategoryPill",
            )
            Box(
                Modifier
                    .offset(x = indicatorOffset)
                    .width(pillWidth)
                    .fillMaxHeight()
                    .squircleClip(cornerRadius = 999.dp)
                    .background(
                        if (AppColors.isDark) Color.White.copy(alpha = 0.16f)
                        else AppColors.surface,
                    ),
            )
            Row(Modifier.fillMaxSize()) {
                categories.forEach { (type, label) ->
                    val active = selectedCategory == type
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .squircleClip(cornerRadius = 999.dp)
                            .tvFocusableClick(
                                shape = InfoSquircleShape(999.dp),
                                onClick = { selectedCategory = type },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            label,
                            color = if (active) AppColors.text else AppColors.textMuted,
                            fontSize = 13.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                        )
                    }
                }
            }
        }

        if (state.isLoadingThemes) {
            Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppColors.accent, strokeWidth = 2.5.dp)
            }
        } else if (filteredThemes.isEmpty()) {
            InfoInsetCard {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(40.dp).clip(CircleShape).background(AppColors.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Lucide.Music, null, tint = AppColors.textDim, modifier = Modifier.size(18.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            if (state.themesError != null) "Couldn't load openings and endings"
                            else "No ${if (selectedCategory == "OP") "openings" else "endings"} yet",
                            color = AppColors.text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            state.themesError ?: "Switch categories or check back later.",
                            color = AppColors.textMuted,
                            fontSize = 12.5.sp,
                        )
                    }
                    if (state.themesError != null) {
                        Text(
                            "Retry",
                            color = AppColors.accent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .tvFocusableClick(shape = InfoSquircleShape(8.dp), onClick = onExpandThemes)
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        } else {
            AnimatedContent(
                targetState = selectedCategory,
                transitionSpec = {
                    (fadeIn(tween(180)) + slideInVertically(tween(200)) { it / 16 })
                        .togetherWith(fadeOut(tween(120)))
                },
                label = "musicCategoryList",
            ) { _ ->
                val musicColumns = if (isDesktop) 2 else 1
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    filteredThemes.chunked(musicColumns).forEach { rowThemes ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            rowThemes.forEach { theme ->
                                InfoMusicRow(
                                    theme = theme,
                                    modifier = Modifier.weight(1f),
                                    onPlay = { selectedTheme = theme },
                                    onDownload = {
                                        downloadThemeFile(theme.playableUrl, theme.songTitle) { downloadStatus = it }
                                    },
                                )
                            }
                            if (rowThemes.size < musicColumns) {
                                repeat(musicColumns - rowThemes.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
        }

        downloadStatus?.let { status ->
            Row(
                Modifier
                    .squircleClip(cornerRadius = 999.dp)
                    .background(AppColors.surfaceVariant)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    if (status.startsWith("Downloaded")) Lucide.CircleCheck else Lucide.Download,
                    null,
                    tint = if (status.startsWith("Downloaded")) AppColors.accent else AppColors.textMuted,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = status,
                    color = if (status.startsWith("Downloaded")) AppColors.text else AppColors.textMuted,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }

    selectedTheme?.let { theme ->
        ThemePreviewDialog(
            theme = theme,
            onDismiss = { selectedTheme = null },
            onDownload = { downloadThemeFile(theme.playableUrl, theme.songTitle) { downloadStatus = it } },
        )
    }
}

@Composable
private fun InfoMusicRow(
    theme: AnimeThemeItem,
    modifier: Modifier = Modifier,
    onPlay: () -> Unit,
    onDownload: () -> Unit,
) {
    val canPlay = !theme.playableUrl.isNullOrBlank()
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val reduceMotion = rememberMizukiReduceMotion()
    val rowBg by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "musicRowBg",
    )
    Row(
        modifier = modifier
            .mizukiCardEntrance(0, reduceMotion = reduceMotion)
            .mizukiPressFeedback(interactionSource, pressedScale = 0.985f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
            .squircleBackground(
                color = rowBg,
                cornerRadius = 16.dp,
            )
            .squircleClip(cornerRadius = 16.dp)
            .hoverable(interactionSource)
            .then(if (canPlay) Modifier.tvFocusableClick(
                shape = InfoSquircleShape(16.dp),
                interactionSource = interactionSource,
                onClick = onPlay,
            ) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (canPlay) Box(
            Modifier.size(44.dp).clip(CircleShape)
                .background(if (hovered) AppColors.accent else AppColors.accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Lucide.Play,
                "Play",
                tint = if (hovered) AppColors.onAccent else AppColors.accent,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "${theme.displayType}${theme.sequence?.let { " $it" } ?: ""}".uppercase(),
                    color = AppColors.accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                )
                if (theme.spoiler) {
                    Text(
                        "Spoiler",
                        color = AppColors.textDim,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.squircleClip(cornerRadius = 4.dp).background(AppColors.surfaceVariant).padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
            }
            Text(
                theme.songTitle,
                color = AppColors.text,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!canPlay) Text("Playback unavailable", color = AppColors.textMuted, fontSize = 11.5.sp)
            if (theme.artists.isNotEmpty()) {
                Text(
                    theme.artists.joinToString(),
                    color = AppColors.textMuted,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (canPlay) Box(
            modifier = Modifier
                .size(44.dp)
                .squircleBackground(color = AppColors.text.copy(alpha = 0.06f), cornerRadius = 14.dp)
                .squircleClip(cornerRadius = 14.dp)
                .tvFocusableClick(shape = InfoSquircleShape(14.dp), onClick = onDownload),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Lucide.Download, "Download", tint = AppColors.textMuted, modifier = Modifier.size(16.dp))
        }
    }
}

private fun downloadThemeFile(url: String?, title: String, onStatus: (String) -> Unit) {
    if (url == null) { onStatus("No URL"); return }
    AppComponent.appScope.launch {
        try {
            onStatus("Downloading...")
            com.r3ap3redit.anisurgex.utils.notifyThemeDownloadProgress(0)
            var httpOk = false
            AppComponent.httpClient.prepareGet(url) {
                timeout { requestTimeoutMillis = Long.MAX_VALUE }
            }.execute { response ->
                if (!response.status.isSuccess()) {
                    onStatus("Download failed (HTTP ${response.status.value})")
                    return@execute
                }
                httpOk = true
                val contentLength = response.headers["Content-Length"]?.toLongOrNull() ?: -1L
                val channel = response.bodyAsChannel()
                val safeName = title.replace(Regex("[\\\\/:*?\"<>|]"), "_").take(80)
                val ext = url.substringAfterLast('.', "mp4").take(10)
                val fileName = "$safeName.$ext"
                val downloadsDir = getDownloadsDirectory()
                KmpFileSystem.createDirectories(downloadsDir, mustCreate = false)
                val outputPath = "$downloadsDir/$fileName"
                val sink = KmpFileSystem.sink(outputPath).buffer()
                val buf = ByteArray(64 * 1024)
                var total = 0L
                var lastPct = -1
                try {
                    while (true) {
                        val read = channel.readAvailable(buf)
                        if (read == -1) break
                        sink.write(buf, offset = 0, byteCount = read)
                        total += read
                        if (contentLength > 0L) {
                            val pct = ((total * 100) / contentLength).toInt().coerceIn(0, 100)
                            if (pct != lastPct) {
                                lastPct = pct
                                onStatus("Downloading... $pct%")
                                com.r3ap3redit.anisurgex.utils.notifyThemeDownloadProgress(pct)
                            }
                        }
                    }
                } finally {
                    sink.close()
                }
                onStatus("Downloaded ✓")
                com.r3ap3redit.anisurgex.utils.openDirectory(outputPath)
                com.r3ap3redit.anisurgex.utils.notifyThemeDownloadComplete(title, outputPath)
            }
            if (!httpOk) return@launch
        } catch (e: Exception) {
            onStatus("Download error: ${e.message ?: "Unknown"}")
            com.r3ap3redit.anisurgex.utils.notifyThemeDownloadComplete(title, "")
        }
    }
}

@Composable
private fun ThemePreviewDialog(theme: AnimeThemeItem, onDismiss: () -> Unit, onDownload: () -> Unit) {
    val url = theme.playableUrl ?: return
    val playerState = rememberVideoPlayerState(
        url = url,
        mediaKey = theme.id,
        showControls = true,
        enableSubs = false,
        autoPlay = true,
        loop = true,
        prefetchStart = true,
    )
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxWidth()
                .squircleBackground(color = AppColors.surface, cornerRadius = 22.dp)
                .squircleClip(cornerRadius = 22.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black),
            ) {
                VideoPlayerSurface(state = playerState, modifier = Modifier.fillMaxSize())
                Row(
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .squircleBackground(color = Color.Black.copy(alpha = 0.52f), cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp)
                            .tvFocusableClick(shape = InfoSquircleShape(14.dp), onClick = onDownload),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Lucide.Download, contentDescription = "Download", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .squircleBackground(color = Color.Black.copy(alpha = 0.52f), cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp)
                            .tvFocusableClick(shape = InfoSquircleShape(14.dp), onClick = onDismiss),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Lucide.X, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Column(Modifier.padding(18.dp)) {
                Text(theme.songTitle, color = AppColors.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (theme.artists.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(theme.artists.joinToString(), color = AppColors.textMuted, fontSize = 13.sp)
                }
                val warning = listOfNotNull(
                    "May contain spoilers".takeIf { theme.spoiler },
                    "Sensitive content".takeIf { theme.nsfw },
                    theme.resolution?.let { "${it}p" },
                ).joinToString(" · ")
                if (warning.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(warning, color = AppColors.accent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun RelatedSeasonCard(
    item: RelatedSeasonItem,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val reduceMotion = rememberMizukiReduceMotion()
    val cardBg by animateColorAsState(
        targetValue = when {
            item.isCurrent -> AppColors.accent.copy(alpha = 0.18f)
            hovered -> AppColors.surfaceVariant
            else -> AppColors.surface
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "relatedSeasonBg",
    )
    Box(
        modifier = Modifier
            .width(248.dp)
            .height(126.dp)
            .mizukiCardEntrance(0, reduceMotion = reduceMotion)
            .mizukiPressFeedback(interactionSource, pressedScale = 0.98f, hoveredScale = 1.025f, reduceMotion = reduceMotion)
            .squircleBackground(color = cardBg, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .hoverable(interactionSource)
            .then(
                if (item.isCurrent) Modifier
                else Modifier.tvFocusableClick(
                    shape = InfoSquircleShape(16.dp),
                    interactionSource = interactionSource,
                    onClick = onClick,
                ),
            ),
    ) {
        AsyncImage(
            model = item.coverUrl,
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.08f),
                        0.42f to Color.Black.copy(alpha = 0.24f),
                        1.0f to Color.Black.copy(alpha = 0.88f),
                    )
                )
        )

        val meta = listOfNotNull(item.relationType, item.seasonYear?.toString(), item.format)
            .distinct()
            .joinToString(" · ")

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = item.title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (item.isCurrent) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .squircleClip(cornerRadius = 999.dp)
                    .background(AppColors.accent)
                    .padding(horizontal = 9.dp, vertical = 3.dp),
            ) {
                Text(
                    text = "Current",
                    color = AppColors.onAccent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/**
 * Recommended batch-download servers in priority order: home2, home, then Anikage/Anitaku/AniDB/Miruro.
 * The user's pick is always tried first; these are the fallbacks if it fails.
 */
private val BATCH_RECOMMENDED_SERVERS = listOf("anikoto-m3", "flix", "anikage", "anitaku-1", "anitaku", "anidb", "miruro")

private suspend fun preflightBatchDownloadServer(
    animeId: String,
    titles: List<String>,
    synonyms: List<String> = emptyList(),
    anilistId: Int,
    episodes: List<com.r3ap3redit.anisurgex.data.models.EpisodeItem>,
    preferredServer: String,
    preferDub: Boolean,
    onStatus: (String) -> Unit,
    onFailure: (server: String, failedEpisodes: List<com.r3ap3redit.anisurgex.data.models.EpisodeItem>) -> Unit,
): String? {
    // User's choice first, then the recommended fallbacks in order, de-duplicated.
    val candidates = (
        if (com.r3ap3redit.anisurgex.extensions.parseExtensionServerId(preferredServer) != null) {
            listOf(preferredServer)
        } else {
            listOf(preferredServer) + BATCH_RECOMMENDED_SERVERS
        }
    )
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .distinctBy { it.lowercase() }
    val audioLabel = if (preferDub) "Dub" else "Sub"
    val sampleEpisodes = if (episodes.size <= 3) {
        episodes
    } else {
        listOfNotNull(
            episodes.firstOrNull(),
            episodes.getOrNull(episodes.size / 2),
            episodes.lastOrNull(),
        ).distinctBy { it.number }
    }

    for (server in candidates) {
        onStatus("Checking $server ($audioLabel)...")
        val isWorking = coroutineScope {
            val results = sampleEpisodes.map { episode ->
                async {
                    runCatching {
                        if (com.r3ap3redit.anisurgex.extensions.parseExtensionServerId(server) != null) {
                            com.r3ap3redit.anisurgex.AppComponent.extensionManager.resolveStreamForEpisode(
                                animeId = animeId,
                                titles = titles.filter { it.isNotBlank() },
                                synonyms = synonyms.filter { it.isNotBlank() },
                                episodeNumber = episode.number,
                                serverId = server,
                            ).videos.isNotEmpty()
                        } else {
                            val response = com.r3ap3redit.anisurgex.AppComponent.infoService
                                .getVideoStream(anilistId, episode.number, server)
                            val subOk = response?.sub?.streams?.any { !it.url.isNullOrBlank() } == true
                            val dubOk = response?.dub?.streams?.any { !it.url.isNullOrBlank() } == true
                            if (preferDub) dubOk || subOk else subOk || dubOk
                        }
                    }.getOrDefault(false)
                }
            }.awaitAll()
            results.any { it }
        }

        if (isWorking) {
            onStatus("$server ($audioLabel) is ready. Queueing batch...")
            return server
        }
        onFailure(server, sampleEpisodes)
    }
    // If none of the samples matched, still fallback to preferredServer since DownloadManager will attempt multi-server fallback per episode.
    return candidates.firstOrNull()
}

@Composable
private fun TvLayout(
    anime: AnimeDetails,
    state: AnimeInfoUiState,
    selectedLang: String,
    onLangSelected: (String) -> Unit,
    onBack: () -> Unit,
    onWatchlistUpdate: (String) -> Unit,
    onWatchNow: () -> Unit,
    onWatchEpisode: (Int) -> Unit,
    onPosterClick: (String) -> Unit = {},
    showFullAnimeTitles: Boolean = false,
) {
    val episodesState = rememberLazyListState()
    val backFocus = remember { FocusRequester() }
    val watchlistFocus = remember { FocusRequester() }
    val subFocus = remember { FocusRequester() }
    val dubFocus = remember { FocusRequester() }
    val watchFocus = remember { FocusRequester() }
    val listFocus = remember { FocusRequester() }
    var showSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(100)
        runCatching { watchFocus.requestFocus() }
    }

    val coverImage = anime.bestCoverImage()
    val bannerUrl = anime.banner?.takeIf {
        it.isNotBlank() && it != "null" && it.startsWith("http")
    } ?: coverImage
    val isDub = selectedLang.equals("dub", ignoreCase = true)
    val continueEp = anime.watchProgress?.episode
    val watchLabel = if (continueEp != null) "Continue EP $continueEp" else "Watch Now"
    val langLabel = if (isDub) "Dub" else "Sub"

    val seasonStr = anime.season?.lowercase()?.replaceFirstChar { it.uppercase() }
    val seasonLabel = if (seasonStr != null && anime.seasonYear != null) {
        "$seasonStr ${anime.seasonYear}"
    } else null
    val metaLine = buildList {
        seasonLabel?.let { add(it) }
        anime.format.takeIf { it.isNotBlank() }?.let { add(it) }
        anime.status.takeIf { it.isNotBlank() }?.let { add(it) }
        anime.duration?.takeIf { it > 0 }?.let { add("${it}m") }
        val epCount = state.episodes.size.takeIf { it > 0 }
            ?: anime.epCount.takeIf { it > 0 }
        epCount?.let { add("$it eps") }
    }.joinToString(" · ")
    val genresLine = anime.genres.take(4).joinToString(" · ")
    val desc = stripHtmlTags(anime.description).trim()

    Box(modifier = Modifier.fillMaxSize().background(AppColors.background)) {
        // Ambient glass backdrop
        AsyncImage(
            model = bannerUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().blur(50.dp).alpha(0.28f),
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to Color(0xFF0A0A0F).copy(alpha = 0.96f),
                        0.52f to Color(0xFF0A0A0F).copy(alpha = 0.88f),
                        1f to Color(0xFF0A0A0F).copy(alpha = 0.75f),
                    )
                )
        )
        // Seasonal dressing: snow over the whole TV backdrop
        SnowfallOverlay(Modifier.fillMaxSize(), flakeCount = 60)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 40.dp, vertical = 22.dp),
        ) {
            // ── Top Bar ───────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TvGlassChip(
                    label = "Details",
                    leading = {
                        Icon(
                            Lucide.ArrowLeft,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    focusRequester = backFocus,
                    focusProps = {
                        down = watchFocus
                        right = watchlistFocus
                    },
                    onClick = onBack,
                )
                TvGlassChip(
                    label = if (state.inWatchlist) "In Watchlist" else "Add to Watchlist",
                    leading = {
                        Icon(
                            if (state.inWatchlist) Lucide.Check else Lucide.Plus,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    focusRequester = watchlistFocus,
                    focusProps = {
                        left = backFocus
                        down = subFocus
                    },
                    onClick = { showSheet = true },
                )
            }

            Spacer(Modifier.height(16.dp))

            // ── Main Body Split ───────────────────────────────────────────
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(26.dp),
            ) {
                // Left: Hero & Details
                Column(
                    modifier = Modifier
                        .weight(0.55f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            AsyncImage(
                                model = coverImage,
                                contentDescription = "Cover",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(150.dp)
                                    .aspectRatio(2f / 3f)
                                    .squircleClip(cornerRadius = 18.dp)
                                    .tvFocusableClick(
                                        shape = InfoSquircleShape(18.dp),
                                        onClick = { onPosterClick(coverImage) },
                                    ),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = anime.resolveDisplayTitle(),
                                    color = Color.White,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.5).sp,
                                    lineHeight = 38.sp,
                                    maxLines = if (showFullAnimeTitles) 3 else 2,
                                    overflow = TextOverflow.Ellipsis,
                                )

                                // Metadata Pills — singleLine = true prevents vertical text wrapping
                                if (metaLine.isNotBlank()) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        metaLine.split("•", "·").map { it.trim() }.filter { it.isNotBlank() }.forEach { tag ->
                                            val displayTag = if (tag.endsWith("eps", ignoreCase = true)) tag.replace("eps", "Episodes", ignoreCase = true) else tag
                                            Box(
                                                modifier = Modifier
                                                    .squircleClip(cornerRadius = 8.dp)
                                                    .background(Color.White.copy(alpha = 0.12f))
                                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                            ) {
                                                Text(
                                                    displayTag,
                                                    color = Color.White,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                )
                                            }
                                        }
                                    }
                                }

                                // Genres
                                if (genresLine.isNotBlank()) {
                                    Text(
                                        genresLine,
                                        color = AppColors.accent,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                // Synopsis Glass Box
                                if (desc.isNotBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .squircleClip(cornerRadius = 14.dp)
                                            .background(Color.White.copy(alpha = 0.06f))
                                            .padding(12.dp),
                                    ) {
                                        Text(
                                            desc,
                                            color = Color.White.copy(alpha = 0.88f),
                                            fontSize = 13.sp,
                                            lineHeight = 19.sp,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }

                                watchedProgressSummary(anime)?.let { summary ->
                                    Text(
                                        summary,
                                        color = Color.White.copy(alpha = 0.55f),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Primary Watch CTA on left — Sub/Dub live in the episode panel header
                    // so ↑ from episodes lands on Sub (same visual column as the list).
                    TvHeroPlayButton(
                        label = "$watchLabel · $langLabel",
                        focusRequester = watchFocus,
                        focusProps = {
                            up = backFocus
                            right = listFocus
                            down = listFocus
                            left = FocusRequester.Cancel
                        },
                        onClick = {
                            if (continueEp != null) onWatchEpisode(continueEp)
                            else onWatchNow()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                    )
                }

                // Right: Episodes + Sub/Dub controls (10-foot: audio next to list)
                Column(
                    modifier = Modifier
                        .weight(0.48f)
                        .fillMaxHeight()
                        .squircleClip(cornerRadius = 22.dp)
                        .background(AppColors.surface)
                        .padding(16.dp),
                ) {
                    // Header: title + Sub/Dub segments (remote ↑ from EP list lands here)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Episodes",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Row(
                            modifier = Modifier
                                .height(44.dp)
                                .squircleClip(cornerRadius = 12.dp)
                                .background(Color.White.copy(alpha = 0.10f))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            TvAudioSegment(
                                label = "Sub",
                                selected = !isDub,
                                focusRequester = subFocus,
                                focusProps = {
                                    up = watchlistFocus
                                    left = watchFocus
                                    right = dubFocus
                                    down = listFocus
                                },
                                onClick = { onLangSelected("sub") },
                                modifier = Modifier.width(72.dp).fillMaxHeight(),
                            )
                            TvAudioSegment(
                                label = "Dub",
                                selected = isDub,
                                focusRequester = dubFocus,
                                focusProps = {
                                    up = watchlistFocus
                                    left = subFocus
                                    right = FocusRequester.Cancel
                                    down = listFocus
                                },
                                onClick = { onLangSelected("dub") },
                                modifier = Modifier.width(72.dp).fillMaxHeight(),
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    when {
                        state.isLoadingEpisodes -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp)
                            }
                        }
                        state.episodes.isEmpty() -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("No episodes available", color = Color.White.copy(alpha = 0.6f))
                            }
                        }
                        else -> {
                            val sorted = remember(state.episodes) { state.episodes.sortedBy { it.number } }
                            val episodeRanges = remember(sorted) {
                                if (sorted.size <= 30) emptyList()
                                else {
                                    sorted.chunked(50).map { chunk ->
                                        val start = chunk.first().number
                                        val end = chunk.last().number
                                        (start..end) to if (start == end) "EP $start" else "$start–$end"
                                    }
                                }
                            }
                            var selectedRangeIndex by remember(sorted.size, continueEp) {
                                mutableStateOf(
                                    if (episodeRanges.isEmpty()) 0
                                    else {
                                        val targetEp = continueEp ?: 1
                                        val idx = episodeRanges.indexOfFirst { (range, _) -> targetEp in range }
                                        if (idx >= 0) idx else 0
                                    }
                                )
                            }
                            val visibleEpisodes = remember(sorted, selectedRangeIndex, episodeRanges) {
                                if (episodeRanges.isEmpty() || selectedRangeIndex !in episodeRanges.indices) sorted
                                else {
                                    val (range, _) = episodeRanges[selectedRangeIndex]
                                    sorted.filter { it.number in range }
                                }
                            }

                            val epCount = visibleEpisodes.size
                            val epFocuses = remember(epCount, selectedRangeIndex) {
                                List(epCount.coerceAtLeast(1)) { FocusRequester() }
                            }
                            val rangeFocuses = remember(episodeRanges.size) {
                                List(episodeRanges.size.coerceAtLeast(1)) { FocusRequester() }
                            }
                            fun epRequester(index: Int): FocusRequester =
                                if (index == 0) listFocus else epFocuses[index.coerceIn(0, epFocuses.lastIndex)]

                            // Target above first EP: range chips if present, else Sub segment
                            val firstEpUpTarget: FocusRequester =
                                if (episodeRanges.isNotEmpty()) {
                                    rangeFocuses[selectedRangeIndex.coerceIn(0, rangeFocuses.lastIndex)]
                                } else {
                                    subFocus
                                }

                            if (episodeRanges.isNotEmpty()) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                                ) {
                                    items(episodeRanges.size) { rIdx ->
                                        val (_, label) = episodeRanges[rIdx]
                                        val isSelectedRange = rIdx == selectedRangeIndex
                                        val rShape = InfoSquircleShape(10.dp)
                                        var isRFocused by remember { mutableStateOf(false) }

                                        Box(
                                            modifier = Modifier
                                                .squircleClip(cornerRadius = 10.dp)
                                                .background(
                                                    if (isSelectedRange) AppColors.accent
                                                    else if (isRFocused) Color.White
                                                    else Color.White.copy(alpha = 0.12f),
                                                )
                                                .onFocusChanged { isRFocused = it.isFocused }
                                                .tvFocusableClick(
                                                    shape = rShape,
                                                    focusRequester = rangeFocuses[rIdx],
                                                    focusProps = {
                                                        left = if (rIdx == 0) watchFocus else rangeFocuses[(rIdx - 1).coerceAtLeast(0)]
                                                        if (rIdx < rangeFocuses.lastIndex) right = rangeFocuses[rIdx + 1]
                                                        down = listFocus
                                                        // ↑ from range chips → Sub (audio branch)
                                                        up = subFocus
                                                    },
                                                    scaleOnFocus = 1.05f,
                                                    onClick = { selectedRangeIndex = rIdx },
                                                )
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = label,
                                                color = if (isRFocused && !isSelectedRange) Color.Black else Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                }
                            }

                            LazyColumn(
                                state = episodesState,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                items(visibleEpisodes.size) { index ->
                                    val ep = visibleEpisodes[index]
                                    val title = ep.title ?: ep.titles?.filterNotNull()?.firstOrNull()
                                    val watchedEp = anime.watchProgress?.episode
                                    val progressSecs = anime.watchProgress?.currentTime
                                    val isCurrent = watchedEp != null && ep.number == watchedEp
                                    val epShape = InfoSquircleShape(14.dp)
                                    // Taller rows when few episodes — easier remote targeting
                                    val minH = if (visibleEpisodes.size <= 8) 64.dp else 54.dp
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = minH)
                                            .squircleClip(cornerRadius = 14.dp)
                                            .background(
                                                if (isCurrent) Color.White.copy(alpha = 0.16f)
                                                else Color.White.copy(alpha = 0.08f),
                                            )
                                            .tvFocusableClick(
                                                shape = epShape,
                                                focusRequester = epRequester(index),
                                                focusProps = {
                                                    left = watchFocus
                                                    right = FocusRequester.Cancel
                                                    up = when {
                                                        index > 0 -> epRequester(index - 1)
                                                        else -> firstEpUpTarget // Sub or range → Sub
                                                    }
                                                    down = if (index < visibleEpisodes.lastIndex) {
                                                        epRequester(index + 1)
                                                    } else {
                                                        FocusRequester.Cancel
                                                    }
                                                },
                                                onDpad = { key ->
                                                    // Force ↑ to Sub when focus search fails across panels
                                                    if (key == Key.DirectionUp && index == 0) {
                                                        firstEpUpTarget.tryRequestFocus()
                                                    } else if (key == Key.DirectionLeft) {
                                                        watchFocus.tryRequestFocus()
                                                    } else {
                                                        false
                                                    }
                                                },
                                                scaleOnFocus = 1.02f,
                                                onClick = { onWatchEpisode(ep.number) },
                                            )
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Text(
                                                    "EP ${ep.number}",
                                                    color = Color.White,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 16.sp,
                                                )
                                                when {
                                                    watchedEp != null && ep.number < watchedEp ->
                                                        ProgressBadge("WATCHED")
                                                    isCurrent -> ProgressBadge(
                                                        if ((progressSecs ?: 0.0) > 0.0) "IN PROGRESS" else "LAST",
                                                    )
                                                }
                                            }
                                            if (!title.isNullOrBlank()) {
                                                Text(
                                                    title,
                                                    color = Color.White.copy(alpha = 0.78f),
                                                    fontSize = 13.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                        Icon(
                                            Lucide.Play,
                                            null,
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showSheet) {
            WatchlistBottomSheet(
                currentFolder = state.folder,
                onSelect = { option ->
                    showSheet = false
                    onWatchlistUpdate(option)
                },
                onDismiss = { showSheet = false },
            )
        }
    }
}

@Composable
private fun TvGlassChip(
    label: String,
    leading: @Composable (() -> Unit)? = null,
    focusRequester: FocusRequester? = null,
    focusProps: (androidx.compose.ui.focus.FocusProperties.() -> Unit)? = null,
    onClick: () -> Unit,
) {
    val shape = InfoSquircleShape(999.dp)
    var isFocused by remember { mutableStateOf(false) }
    val reduceMotion = rememberMizukiReduceMotion()
    val chipBg by animateColorAsState(
        targetValue = if (isFocused) AppColors.accent else Color.White.copy(alpha = 0.12f),
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "tvGlassChipBg",
    )
    Row(
        modifier = Modifier
            .height(44.dp)
            .onFocusChanged { isFocused = it.isFocused }
            .tvFocusableClick(
                shape = shape,
                focusRequester = focusRequester,
                focusProps = focusProps,
                scaleOnFocus = 1.04f,
                onClick = onClick,
            )
            .squircleClip(cornerRadius = 999.dp)
            .background(chipBg)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        leading?.invoke()
        Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
private fun TvHeroPlayButton(
    label: String,
    focusRequester: FocusRequester,
    focusProps: (androidx.compose.ui.focus.FocusProperties.() -> Unit)? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFocused by remember { mutableStateOf(false) }
    val shape = InfoSquircleShape(14.dp)

    val bgColor = if (isFocused) AppColors.accent else Color(0xFFFFFFFF)
    val contentColor = if (isFocused) Color.White else Color(0xFF000000)

    Box(
        modifier = modifier
            .onFocusChanged { isFocused = it.isFocused }
            .tvFocusableClick(
                shape = shape,
                focusRequester = focusRequester,
                focusProps = focusProps,
                scaleOnFocus = 1.04f,
                onClick = onClick,
            )
            .squircleClip(cornerRadius = 14.dp)
            .squircleBackground(color = bgColor, cornerRadius = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                Lucide.Play,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                color = contentColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun TvAudioSegment(
    label: String,
    selected: Boolean,
    focusRequester: FocusRequester,
    focusProps: (androidx.compose.ui.focus.FocusProperties.() -> Unit)? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isFocused by remember { mutableStateOf(false) }
    val shape = InfoSquircleShape(10.dp)

    val bgColor = when {
        isFocused -> AppColors.accent
        selected -> Color.White.copy(alpha = 0.25f)
        else -> Color.Transparent
    }

    val textColor = when {
        isFocused || selected -> Color.White
        else -> Color.White.copy(alpha = 0.88f)
    }

    Box(
        modifier = modifier
            .onFocusChanged { isFocused = it.isFocused }
            .tvFocusableClick(
                shape = shape,
                focusRequester = focusRequester,
                focusProps = focusProps,
                scaleOnFocus = 1.04f,
                onClick = onClick,
            )
            .squircleClip(cornerRadius = 10.dp)
            .squircleBackground(color = bgColor, cornerRadius = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 14.sp,
            fontWeight = if (selected || isFocused) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

private enum class MizukiInfoTab(val label: String) {
    Overview("Overview"),
    Episodes("Episodes"),
    Download("Download"),
    Details("Details"),
    Music("More"),
}

private object MizukiInfoTokens {
    val Oled: Color get() = AppColors.background
    val Amber: Color get() = AppColors.accent
    val AmberLight: Color get() = AppColors.accent
    val Primary: Color get() = AppColors.text
    val Secondary: Color get() = AppColors.textMuted
    val Muted: Color get() = AppColors.textDim
    val Border: Color get() = AppColors.border
    val Card: Color get() = AppColors.surface
}

@Composable
private fun Modifier.mizukiInfoGlass(
    hazeState: HazeState,
    active: Boolean = false,
): Modifier = squircleClip(cornerRadius = 18.dp)
    .hazeEffect(
        state = hazeState,
        style = HazeStyle(
            tints = listOf(
                HazeTint(
                    if (active) AppColors.accent.copy(alpha = 0.16f)
                    else AppColors.surface,
                ),
                HazeTint(AppColors.text.copy(alpha = if (active) 0.09f else 0.045f)),
            ),
            blurRadius = 28.dp,
            noiseFactor = 0.025f,
        ),
    )
    .background(
        if (active) AppColors.accent.copy(alpha = 0.14f)
        else AppColors.surface.copy(alpha = 0.82f),
    )

private fun Modifier.overlapUp(amount: androidx.compose.ui.unit.Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val overlap = amount.roundToPx().coerceIn(0, placeable.height)
    layout(placeable.width, (placeable.height - overlap).coerceAtLeast(0)) {
        placeable.placeRelative(0, -overlap)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MizukiAnimeInfoLayout(
    anime: AnimeDetails,
    state: AnimeInfoUiState,
    isDesktop: Boolean,
    onBack: () -> Unit,
    onWatchlistUpdate: (String) -> Unit,
    onWatchNow: () -> Unit,
    onWatchEpisode: (Int) -> Unit,
    onGenreClick: (String) -> Unit,
    onDownloadEpisode: (EpisodeItem) -> Unit,
    onDownloadSeason: (List<EpisodeItem>) -> Unit,
    isPremiumUser: Boolean,
    onShareAnime: () -> Unit,
    onDownloadsClick: () -> Unit,
    onAnimeClick: (String) -> Unit,
    onPosterClick: (String) -> Unit,
    showFullAnimeTitles: Boolean,
    onExpandThemes: () -> Unit,
    onExtensionChipClick: () -> Unit,
) {
    var selectedTab by remember { mutableStateOf(MizukiInfoTab.Overview) }
    var episodeSearch by remember { mutableStateOf("") }
    var sortDescending by remember { mutableStateOf(false) }
    var rangeStart by remember { mutableStateOf(1) }
    var showRangeSheet by remember { mutableStateOf(false) }
    var showPremiumBatch by remember { mutableStateOf(false) }
    var showWatchlistSheet by remember { mutableStateOf(false) }
    var storyExpanded by remember(anime.animeId) { mutableStateOf(false) }

    val hazeBgState = remember { HazeState() }
    val hazeState = remember { HazeState() }
    val uriHandler = LocalUriHandler.current
    val listState = rememberLazyListState()
    val contentWidth = 1280.dp
    val sidePadding = if (isDesktop) 40.dp else 16.dp
    val heroHeight = if (isDesktop) 468.dp else 332.dp
    val episodesPerRange = 100
    val totalEpisodes = state.episodes.size.coerceAtLeast(anime.episodesTotal)
    val episodeRanges = remember(totalEpisodes) {
        if (totalEpisodes > 0) (1..totalEpisodes step episodesPerRange).toList() else listOf(1)
    }

    val scrollCollapseFraction by remember(isDesktop) {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / (if (isDesktop) 280f else 200f)).coerceIn(0f, 1f)
        }
    }
    val heroParallaxPx by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 120f
            else listState.firstVisibleItemScrollOffset * 0.28f
        }
    }

    val displayTitle = anime.resolveDisplayTitle()
    val cleanDescription = remember(anime.description) {
        stripHtmlTags(anime.description).ifBlank { "No synopsis is available yet." }
    }
    val secondaryTitle = remember(anime.title, displayTitle) {
        listOf(anime.title.romaji, anime.title.native, anime.title.english)
            .firstOrNull { it.isNotBlank() && !it.equals(displayTitle, ignoreCase = true) }
    }
    val seasonLabel = remember(anime.season, anime.seasonYear, anime.year) {
        val seasonStr = anime.season?.lowercase()?.replaceFirstChar(Char::uppercase)
        if (seasonStr != null && anime.seasonYear != null) "$seasonStr ${anime.seasonYear}"
        else anime.year?.takeIf { it > 0 }?.toString()
    }
    val statusLabel = remember(anime.status) {
        anime.status.takeIf { it.isNotBlank() }?.replace('_', ' ')
            ?.lowercase()?.split(' ')?.joinToString(" ") { part ->
                part.replaceFirstChar(Char::uppercase)
            }
    }
    val isReleasing = statusLabel?.contains("Releasing", ignoreCase = true) == true ||
        statusLabel?.contains("Ongoing", ignoreCase = true) == true
    val isUpcoming = statusLabel?.contains("Not Yet", ignoreCase = true) == true ||
        statusLabel?.contains("Upcoming", ignoreCase = true) == true
    val statusDotColor = when {
        isReleasing -> Color(0xFF34D399)
        isUpcoming -> AppColors.accent
        else -> Color(0xFF60A5FA)
    }
    val scoreDisplay = remember(anime.score, anime.malScore) {
        val raw = anime.score ?: anime.malScore ?: 0
        if (raw > 0) formatFloat(raw / 10.0, 1) else null
    }
    val epTotalLabel = remember(anime.episodesTotal, anime.lastEpisode, state.episodes.size) {
        val count = anime.episodesTotal.takeIf { it > 0 }
            ?: anime.lastEpisode?.takeIf { it > 0 }
            ?: state.episodes.size.takeIf { it > 0 }
        count?.let { "$it ${if (it == 1) "Episode" else "Episodes"}" }
    }
    val studioNames = remember(anime.studios) {
        anime.studios.orEmpty().mapNotNull { it.stringValue("name") }
    }
    val metaLine = remember(anime.format, epTotalLabel, anime.duration, studioNames) {
        buildList {
            if (anime.format.isNotBlank()) add(anime.format)
            if (epTotalLabel != null) add(epTotalLabel)
            anime.duration?.takeIf { it > 0 }?.let { add("${it}m / ep") }
            studioNames.firstOrNull()?.let { add(it) }
        }.joinToString("  ·  ")
    }
    val trailerUrl = remember(anime.trailer) {
        anime.trailer?.takeIf { it.id.isNotBlank() }?.let { resolveTrailerUrl(it.site, it.id) }
    }
    val continueTarget = remember(anime, state.episodeProgress, state.episodes) {
        resolveContinueTarget(anime, state.episodeProgress, state.episodes)
    }

    LaunchedEffect(state.episodes, anime.watchProgress?.episode) {
        if (state.episodes.isNotEmpty() && rangeStart == 1 && state.episodes.none { it.number in 1..episodesPerRange }) {
            val relevantEpisode = anime.watchProgress?.episode
                ?.takeIf { watched -> state.episodes.any { it.number == watched } }
                ?: state.episodes.minOf { it.number }
            rangeStart = ((relevantEpisode - 1) / episodesPerRange) * episodesPerRange + 1
        }
    }
    LaunchedEffect(selectedTab) {
        if (selectedTab == MizukiInfoTab.Music || selectedTab == MizukiInfoTab.Overview) {
            onExpandThemes()
        }
    }
    val visibleEpisodes = remember(state.episodes, episodeSearch, rangeStart, sortDescending) {
        val base = if (episodeSearch.isNotBlank()) {
            val q = episodeSearch.trim()
            state.episodes.filter { ep ->
                ep.number.toString().contains(q) || ep.resolvedTitle().contains(q, ignoreCase = true)
            }
        } else {
            state.episodes.filter { ep -> ep.number in rangeStart until (rangeStart + episodesPerRange) }
        }
        if (sortDescending) base.sortedByDescending { it.number } else base.sortedBy { it.number }
    }

    if (showWatchlistSheet) {
        WatchlistBottomSheet(
            currentFolder = state.folder,
            onSelect = { option ->
                showWatchlistSheet = false
                onWatchlistUpdate(option)
            },
            onDismiss = { showWatchlistSheet = false },
        )
    }

    if (showPremiumBatch) {
        AlertDialog(
            onDismissRequest = { showPremiumBatch = false },
            shape = InfoSquircleShape(24.dp),
            containerColor = AppColors.surface,
            tonalElevation = 0.dp,
            title = { Text("Premium batch download", color = AppColors.text, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Free Premium features have ended. Downloading a whole season at once is Premium now. " +
                        "This supports the app. Running it with no ads costs a lot to keep online. Single episode downloads stay free.",
                    color = AppColors.textMuted,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                )
            },
            confirmButton = {
                Box(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .tvFocusableClick(
                            shape = InfoSquircleShape(12.dp),
                            onClick = { showPremiumBatch = false },
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("OK", color = AppColors.accent, fontWeight = FontWeight.SemiBold)
                }
            },
        )
    }

    if (showRangeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showRangeSheet = false },
            containerColor = AppColors.surface,
            shape = InfoSquircleShape(24.dp),
            scrimColor = Color.Black.copy(alpha = 0.65f),
            dragHandle = { BottomSheetDefaults.DragHandle(color = AppColors.textDim) },
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding()
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Jump to episodes", color = AppColors.text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("$totalEpisodes episodes total", color = AppColors.textMuted, fontSize = 13.sp)
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp)
                            .tvFocusableClick(shape = InfoSquircleShape(14.dp), onClick = { showRangeSheet = false }),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Lucide.X, "Close", tint = AppColors.text)
                    }
                }
                OutlinedTextField(
                    value = episodeSearch,
                    onValueChange = { value ->
                        episodeSearch = value.filter(Char::isDigit)
                        value.toIntOrNull()?.takeIf { it in 1..totalEpisodes }?.let { ep ->
                            rangeStart = ((ep - 1) / episodesPerRange) * episodesPerRange + 1
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter episode number (1–$totalEpisodes)") },
                    leadingIcon = { Icon(Lucide.Search, null) },
                    singleLine = true,
                    shape = InfoSquircleShape(14.dp),
                    colors = mizukiInfoTextFieldColors(),
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    maxItemsInEachRow = if (isDesktop) 4 else 3,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    episodeRanges.forEach { start ->
                        val end = (start + 99).coerceAtMost(totalEpisodes)
                        val selected = start == rangeStart
                        val rangeReduceMotion = rememberMizukiReduceMotion()
                        val rangeInteraction = remember { MutableInteractionSource() }
                        val rangeBg by animateColorAsState(
                            targetValue = if (selected) AppColors.accent else AppColors.surfaceVariant,
                            animationSpec = MizukiOpenUiMotion.colorSpec(rangeReduceMotion),
                            label = "rangeChipBg",
                        )
                        Row(
                            Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .mizukiPressFeedback(rangeInteraction, pressedScale = 0.97f, hoveredScale = 1.02f, reduceMotion = rangeReduceMotion)
                                .squircleBackground(color = rangeBg, cornerRadius = 12.dp)
                                .squircleClip(cornerRadius = 12.dp)
                                .tvFocusableClick(
                                    shape = InfoSquircleShape(12.dp),
                                    interactionSource = rangeInteraction,
                                    onClick = { rangeStart = start },
                                ),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (selected) {
                                Icon(Lucide.Check, "Selected", tint = AppColors.onAccent, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                            }
                            Text(
                                "$start–$end",
                                color = if (selected) AppColors.onAccent else AppColors.text,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .squircleBackground(color = AppColors.accent, cornerRadius = 14.dp)
                        .squircleClip(cornerRadius = 14.dp)
                        .tvFocusableClick(shape = InfoSquircleShape(14.dp), onClick = { showRangeSheet = false }),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Apply range", color = AppColors.onAccent, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    CompositionLocalProvider(LocalMizukiTypography provides MizukiPlayerTypography()) {
        Box(Modifier.fillMaxSize().background(AppColors.background)) {
            // Scroll-capturing haze source wraps both ambient aura and LazyColumn.
            // Floating top bar sits outside this subtree so it blurs everything safely.
            Box(Modifier.fillMaxSize().hazeSource(hazeState)) {
                // Separate ambient chromatic aura source (never wraps LazyColumn items,
                // so in-list glass cards/tabs can blur it with zero recursion).
                Box(
                    Modifier
                        .fillMaxSize()
                        .hazeSource(hazeBgState),
                ) {
                    if (AppColors.isDark) {
                        AsyncImage(
                            model = anime.bestCoverImage(),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.85f)
                                .graphicsLayer {
                                    alpha = 0.28f
                                    scaleX = 1.25f
                                    scaleY = 1.25f
                                    translationY = -heroParallaxPx * 0.25f
                                }
                                .blur(88.dp),
                            contentScale = ContentScale.Crop,
                        )
                        // Subtle colored radial bloom anchored near top-left/center
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to AppColors.background.copy(alpha = 0.10f),
                                        0.38f to AppColors.background.copy(alpha = 0.56f),
                                        0.76f to AppColors.background.copy(alpha = 0.90f),
                                        1.0f to AppColors.background,
                                    ),
                                ),
                        )
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            AppColors.accent.copy(alpha = 0.09f),
                                            Color.Transparent,
                                        ),
                                        radius = 1100f,
                                    ),
                                ),
                        )
                    } else {
                        Box(Modifier.fillMaxSize().background(AppColors.backgroundGradient))
                    }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    contentPadding = PaddingValues(bottom = 24.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
                ) {
                // ── Cinema Hero ────────────────────────────────────────────
                item(key = "info_hero") {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .then(if (isDesktop) Modifier.height(heroHeight) else Modifier.heightIn(min = heroHeight)),
                    ) {
                        // Full-bleed backdrop with subtle scroll parallax
                        Box(
                            Modifier
                                .matchParentSize()
                                .clip(androidx.compose.ui.graphics.RectangleShape),
                        ) {
                            AsyncImage(
                                model = anime.bannerUrl ?: anime.bestCoverImage(),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        translationY = heroParallaxPx
                                        scaleX = 1.04f
                                        scaleY = 1.04f
                                    },
                                contentScale = ContentScale.Crop,
                            )
                            // Directional left scrim on wide layouts so text floats crisply over bright banners
                            if (isDesktop) {
                                Box(
                                    Modifier.fillMaxSize().background(
                                        Brush.horizontalGradient(
                                            0.0f to AppColors.background.copy(alpha = 0.90f),
                                            0.38f to AppColors.background.copy(alpha = 0.68f),
                                            0.72f to AppColors.background.copy(alpha = 0.28f),
                                            1.0f to AppColors.background.copy(alpha = 0.14f),
                                        ),
                                    ),
                                )
                            }
                            // Vertical melt into ambient chromatic canvas + crisp readability
                            Box(
                                Modifier.fillMaxSize().background(
                                    Brush.verticalGradient(
                                        0.0f to AppColors.background.copy(alpha = if (isDesktop) 0.46f else 0.72f),
                                        0.24f to if (isDesktop) Color.Transparent else AppColors.background.copy(alpha = 0.26f),
                                        0.52f to AppColors.background.copy(alpha = if (isDesktop) 0.46f else 0.80f),
                                        0.82f to AppColors.background.copy(alpha = if (isDesktop) 0.82f else 0.94f),
                                        1.0f to if (isDesktop) Color.Transparent else AppColors.background,
                                    ),
                                ),
                            )
                            SnowfallOverlay(Modifier.fillMaxSize(), flakeCount = 28)
                            Box(Modifier.align(Alignment.BottomEnd).padding(16.dp).size(76.dp)) {
                                ChristmasTree(Modifier.fillMaxSize())
                            }
                        }

                        // Hero foreground content anchored cleanly at the bottom
                        if (isDesktop) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .widthIn(max = contentWidth)
                                    .padding(horizontal = sidePadding)
                                    .padding(top = 84.dp, bottom = 32.dp),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(32.dp),
                            ) {
                                HeroPosterCard(
                                    imageUrl = anime.bestCoverImage(),
                                    title = displayTitle,
                                    width = 204.dp,
                                    height = 294.dp,
                                    onClick = { onPosterClick(anime.bestCoverImage()) },
                                )
                                Column(
                                    modifier = Modifier.weight(1f).padding(bottom = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    HeroEyebrowRow(
                                        statusLabel = statusLabel,
                                        statusDotColor = statusDotColor,
                                        seasonLabel = seasonLabel,
                                        scoreDisplay = scoreDisplay,
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = displayTitle,
                                            color = AppColors.text,
                                            fontSize = 42.sp,
                                            lineHeight = 46.sp,
                                            letterSpacing = (-1.1).sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = if (showFullAnimeTitles) Int.MAX_VALUE else 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (secondaryTitle != null) {
                                            Text(
                                                text = secondaryTitle,
                                                color = AppColors.textMuted.copy(alpha = 0.85f),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    if (metaLine.isNotBlank()) {
                                        Text(
                                            text = metaLine,
                                            color = AppColors.text.copy(alpha = 0.82f),
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Text(
                                        text = cleanDescription,
                                        color = AppColors.text.copy(alpha = 0.72f),
                                        fontSize = 14.sp,
                                        lineHeight = 21.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.widthIn(max = 640.dp),
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        MizukiInfoWatchButton(
                                            anime = anime,
                                            state = state,
                                            modifier = Modifier.widthIn(min = 248.dp, max = 320.dp),
                                            onWatchNow = onWatchNow,
                                            onWatchEpisode = onWatchEpisode,
                                        )
                                        if (trailerUrl != null) {
                                            MizukiInfoSecondaryButton(
                                                label = "Trailer",
                                                icon = Lucide.CirclePlay,
                                                hazeState = hazeBgState,
                                                modifier = Modifier,
                                            ) { uriHandler.openUri(trailerUrl) }
                                        }
                                        HeroWatchlistButton(
                                            inWatchlist = state.inWatchlist,
                                            folder = state.folder,
                                            isUpdating = state.isUpdatingWatchlist,
                                            hazeState = hazeBgState,
                                            onClick = { showWatchlistSheet = true },
                                        )
                                    }
                                }
                            }
                        } else {
                            // Mobile compact hero
                            val mobileMetaLine = remember(seasonLabel, anime.format, epTotalLabel, anime.duration) {
                                buildList {
                                    if (seasonLabel != null) add(seasonLabel)
                                    if (anime.format.isNotBlank()) add(anime.format)
                                    if (epTotalLabel != null) add(epTotalLabel.replace("Episodes", "Ep").replace("Episode", "Ep"))
                                    anime.duration?.takeIf { it > 0 }?.let { add("${it}m") }
                                }.joinToString(" · ")
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .padding(horizontal = sidePadding)
                                    .padding(top = 80.dp, bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    HeroPosterCard(
                                        imageUrl = anime.bestCoverImage(),
                                        title = displayTitle,
                                        width = 104.dp,
                                        height = 150.dp,
                                        onClick = { onPosterClick(anime.bestCoverImage()) },
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f).padding(bottom = 2.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            if (scoreDisplay != null) {
                                                Row(
                                                    modifier = Modifier
                                                        .squircleClip(cornerRadius = 999.dp)
                                                        .background(AppColors.accent.copy(alpha = 0.20f))
                                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                ) {
                                                    Icon(Lucide.Star, null, tint = AppColors.accent, modifier = Modifier.size(12.dp))
                                                    Text(scoreDisplay, color = AppColors.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                                }
                                            }
                                            if (statusLabel != null) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                ) {
                                                    Box(Modifier.size(6.dp).clip(CircleShape).background(statusDotColor))
                                                    Text(
                                                        statusLabel,
                                                        color = Color.White.copy(alpha = 0.92f),
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = displayTitle,
                                            color = AppColors.text,
                                            fontSize = 21.sp,
                                            lineHeight = 25.sp,
                                            letterSpacing = (-0.4).sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = if (showFullAnimeTitles) Int.MAX_VALUE else 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (mobileMetaLine.isNotBlank()) {
                                            Text(
                                                text = mobileMetaLine,
                                                color = AppColors.textMuted,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        studioNames.firstOrNull()?.let { studio ->
                                            Text(
                                                text = studio,
                                                color = AppColors.textDim,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    MizukiInfoWatchButton(
                                        anime = anime,
                                        state = state,
                                        modifier = Modifier.weight(1f),
                                        onWatchNow = onWatchNow,
                                        onWatchEpisode = onWatchEpisode,
                                    )
                                    if (trailerUrl != null) {
                                        MizukiInfoSecondaryButton(
                                            label = "Trailer",
                                            icon = Lucide.CirclePlay,
                                            hazeState = hazeBgState,
                                            modifier = Modifier,
                                        ) { uriHandler.openUri(trailerUrl) }
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Spring-Settled Segmented Tabs ──────────────────────────
                item(key = "info_tabs") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = contentWidth)
                            .padding(horizontal = sidePadding)
                            .padding(top = if (isDesktop) 6.dp else 4.dp, bottom = if (isDesktop) 22.dp else 14.dp),
                        contentAlignment = if (isDesktop) Alignment.CenterStart else Alignment.Center,
                    ) {
                        MizukiInfoSegmentedTabs(
                            selected = selectedTab,
                            episodesCount = state.episodes.size,
                            themesCount = state.themes.size,
                            hazeState = hazeBgState,
                            modifier = if (isDesktop) Modifier.width(460.dp) else Modifier.fillMaxWidth(),
                            onSelected = { selectedTab = it },
                        )
                    }
                }

                // ── Tab Body with short fade/slide motion ──────────────────
                item(key = "info_tab_content") {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            (fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 28 })
                                .togetherWith(fadeOut(tween(120)))
                        },
                        label = "animeInfoTabContent",
                        modifier = Modifier.fillMaxWidth(),
                    ) { activeTab ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            when (activeTab) {
                                MizukiInfoTab.Overview -> {
                                    OverviewTabContent(
                                        anime = anime,
                                        state = state,
                                        cleanDescription = cleanDescription,
                                        storyExpanded = storyExpanded,
                                        onToggleStory = { storyExpanded = !storyExpanded },
                                        isDesktop = isDesktop,
                                        contentWidth = contentWidth,
                                        sidePadding = sidePadding,
                                        onGenreClick = onGenreClick,
                                        onAnimeClick = onAnimeClick,
                                        onWatchEpisode = onWatchEpisode,
                                        onDownloadEpisode = onDownloadEpisode,
                                        onOpenEpisodesTab = { selectedTab = MizukiInfoTab.Episodes },
                                        onOpenMusicTab = { selectedTab = MizukiInfoTab.Music },
                                    )
                                }
                                MizukiInfoTab.Episodes -> {
                                    EpisodesTabContent(
                                        anime = anime,
                                        state = state,
                                        visibleEpisodes = visibleEpisodes,
                                        totalEpisodes = totalEpisodes,
                                        rangeStart = rangeStart,
                                        episodeSearch = episodeSearch,
                                        onSearchChange = { episodeSearch = it },
                                        sortDescending = sortDescending,
                                        onToggleSort = { sortDescending = !sortDescending },
                                        onOpenRangeSheet = { showRangeSheet = true },
                                        isPremiumUser = isPremiumUser,
                                        onBatchDownload = {
                                            if (isPremiumUser) onDownloadSeason(visibleEpisodes)
                                            else showPremiumBatch = true
                                        },
                                        onWatchEpisode = onWatchEpisode,
                                        onDownloadEpisode = onDownloadEpisode,
                                        onExtensionChipClick = onExtensionChipClick,
                                        seasonLabel = seasonLabel,
                                        statusLabel = statusLabel,
                                        isDesktop = isDesktop,
                                        contentWidth = contentWidth,
                                        sidePadding = sidePadding,
                                    )
                                }
                                MizukiInfoTab.Details -> {
                                    Column(
                                        Modifier
                                            .fillMaxWidth()
                                            .widthIn(max = contentWidth)
                                            .padding(horizontal = sidePadding),
                                    ) {
                                        MizukiInfoDetails(anime, hazeState, isDesktop, onGenreClick)
                                    }
                                }
                                MizukiInfoTab.Music, MizukiInfoTab.Download -> {
                                    Column(
                                        Modifier
                                            .fillMaxWidth()
                                            .widthIn(max = contentWidth)
                                            .padding(horizontal = sidePadding),
                                    ) {
                                        MizukiMusicTabSection(state, isDesktop, onExpandThemes)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }

            // ── Persistent Floating Liquid Glass Top Bar ───────────────────
            AnimeInfoTopBar(
                title = displayTitle,
                collapseFraction = scrollCollapseFraction,
                hazeState = hazeState,
                isDesktop = isDesktop,
                sidePadding = sidePadding,
                state = state,
                continueEpisodeNumber = continueTarget.episodeNumber,
                onBack = onBack,
                onShare = onShareAnime,
                onDownloads = onDownloadsClick,
                onWatchlistUpdate = onWatchlistUpdate,
                onQuickPlay = { onWatchEpisode(continueTarget.episodeNumber) },
            )
        }
    }
}

@Composable
private fun AnimeInfoTopBar(
    title: String,
    collapseFraction: Float,
    hazeState: HazeState,
    isDesktop: Boolean,
    sidePadding: androidx.compose.ui.unit.Dp,
    state: AnimeInfoUiState,
    continueEpisodeNumber: Int,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onDownloads: () -> Unit,
    onWatchlistUpdate: (String) -> Unit,
    onQuickPlay: () -> Unit,
) {
    val barBg = AppColors.background.copy(alpha = collapseFraction * 0.84f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (collapseFraction > 0.08f) {
                    Modifier.hazeEffect(
                        state = hazeState,
                        style = HazeStyle(
                            tints = listOf(HazeTint(AppColors.background.copy(alpha = collapseFraction * 0.65f))),
                            blurRadius = 24.dp,
                            noiseFactor = 0.02f,
                        ),
                    )
                } else {
                    Modifier
                },
            )
            .background(barBg),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = sidePadding, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            MizukiInfoCircleButton(hazeState, Lucide.ArrowLeft, "Back", onBack)
            Text(
                text = title,
                color = AppColors.text,
                fontSize = if (isDesktop) 16.sp else 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp)
                    .graphicsLayer {
                        alpha = ((collapseFraction - 0.25f) / 0.75f).coerceIn(0f, 1f)
                        translationY = (1f - collapseFraction) * 8f
                    },
            )
            if (isDesktop && collapseFraction > 0.55f) {
                val quickAlpha = ((collapseFraction - 0.55f) / 0.45f).coerceIn(0f, 1f)
                Row(
                    modifier = Modifier
                        .graphicsLayer { alpha = quickAlpha; scaleX = 0.96f + 0.04f * quickAlpha; scaleY = 0.96f + 0.04f * quickAlpha }
                        .shadow(10.dp, InfoSquircleShape(999.dp), ambientColor = Color.Black.copy(alpha = 0.45f), spotColor = Color.Black.copy(alpha = 0.45f))
                        .squircleClip(cornerRadius = 999.dp)
                        .background(AppColors.accent)
                        .tvFocusableClick(shape = InfoSquircleShape(999.dp), onClick = onQuickPlay)
                        .heightIn(min = 44.dp)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Lucide.Play, null, tint = AppColors.onAccent, modifier = Modifier.size(16.dp))
                    Text("Ep $continueEpisodeNumber", color = AppColors.onAccent, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
            MizukiInfoCircleButton(hazeState, Lucide.Share2, "Share", onShare)
            MizukiInfoCircleButton(hazeState, Lucide.Download, "Downloads", onDownloads)
            if (!isDesktop) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (state.inWatchlist) AppColors.accent
                            else Color.White.copy(alpha = 0.12f),
                        ),
                ) {
                    WatchlistDropdownIcon(
                        state = state,
                        onUpdate = onWatchlistUpdate,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
        if (collapseFraction > 0.08f) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .background(AppColors.border.copy(alpha = collapseFraction)),
            )
        }
    }
}

@Composable
private fun HeroPosterCard(
    imageUrl: String,
    title: String,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        targetValue = if (hovered) 1.035f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
        label = "heroPosterScale",
    )
    val liftY by animateFloatAsState(
        targetValue = if (hovered) -6f else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 380f),
        label = "heroPosterLift",
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (hovered) 0.62f else 0.36f,
        animationSpec = tween(240),
        label = "heroPosterGlow",
    )
    val shape = InfoSquircleShape(if (width >= 180.dp) 20.dp else 15.dp)
    Box(
        modifier = Modifier
            .size(width, height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationY = liftY
            },
        contentAlignment = Alignment.Center,
    ) {
        // Chromatic halo projected directly from the poster artwork (Apple TV+ depth)
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.08f
                    scaleY = 1.08f
                    translationY = 12f
                    alpha = glowAlpha
                }
                .blur(32.dp)
                .squircleClip(cornerRadius = if (width >= 180.dp) 20.dp else 15.dp),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(
                    elevation = if (hovered) 28.dp else 18.dp,
                    shape = shape,
                    ambientColor = Color.Black,
                    spotColor = Color.Black,
                )
                .squircleClip(cornerRadius = if (width >= 180.dp) 20.dp else 15.dp)
                .background(AppColors.surface)
                .hoverable(interactionSource)
                .tvFocusableClick(
                    shape = shape,
                    interactionSource = interactionSource,
                    onClick = onClick,
                ),
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "$title poster",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@Composable
private fun HeroEyebrowRow(
    statusLabel: String?,
    statusDotColor: Color,
    seasonLabel: String?,
    scoreDisplay: String?,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (scoreDisplay != null) {
            Row(
                modifier = Modifier
                    .squircleClip(cornerRadius = 999.dp)
                    .background(Color.White.copy(alpha = 0.18f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(Lucide.Star, null, tint = Color.White, modifier = Modifier.size(13.dp))
                Text(scoreDisplay, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (statusLabel != null) {
            Row(
                modifier = Modifier
                    .squircleClip(cornerRadius = 999.dp)
                    .background(Color.Black.copy(alpha = 0.36f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(statusDotColor))
                Text(statusLabel, color = Color.White.copy(alpha = 0.92f), fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
            }
        }
        if (seasonLabel != null) {
            Row(
                modifier = Modifier
                    .squircleClip(cornerRadius = 999.dp)
                    .background(Color.Black.copy(alpha = 0.36f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(seasonLabel, color = Color.White.copy(alpha = 0.84f), fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun HeroWatchlistButton(
    inWatchlist: Boolean,
    folder: String?,
    isUpdating: Boolean,
    hazeState: HazeState? = null,
    onClick: () -> Unit,
) {
    val label = remember(inWatchlist, folder) {
        when {
            !inWatchlist -> "Add to list"
            !folder.isNullOrBlank() -> folder.lowercase().replaceFirstChar(Char::uppercase)
            else -> "In list"
        }
    }
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val reduceMotion = rememberMizukiReduceMotion()
    val chipBg by animateColorAsState(
        targetValue = when {
            inWatchlist -> Color.White.copy(alpha = if (hovered) 0.28f else 0.22f)
            else -> Color.White.copy(alpha = if (hovered) 0.20f else 0.13f)
        },
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "heroWatchlistBg",
    )
    Row(
        modifier = Modifier
            .height(48.dp)
            .mizukiPressFeedback(interactionSource, pressedScale = 0.94f, hoveredScale = 1.035f, reduceMotion = reduceMotion)
            .squircleClip(cornerRadius = 999.dp)
            .background(chipBg)
            .hoverable(interactionSource)
            .tvFocusableClick(
                shape = InfoSquircleShape(999.dp),
                interactionSource = interactionSource,
                onClick = onClick,
            )
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (isUpdating) {
            CircularProgressIndicator(Modifier.size(16.dp), color = AppColors.text, strokeWidth = 2.dp)
        } else {
            Icon(
                if (inWatchlist) Lucide.Heart else Lucide.Heart,
                contentDescription = label,
                tint = if (inWatchlist) AppColors.accent else AppColors.text,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = label,
            color = if (inWatchlist) AppColors.accent else AppColors.text,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun MizukiInfoSegmentedTabs(
    selected: MizukiInfoTab,
    episodesCount: Int,
    themesCount: Int,
    hazeState: HazeState? = null,
    modifier: Modifier = Modifier,
    onSelected: (MizukiInfoTab) -> Unit,
) {
    val tabs = remember {
        listOf(
            MizukiInfoTab.Overview,
            MizukiInfoTab.Episodes,
            MizukiInfoTab.Details,
            MizukiInfoTab.Music,
        )
    }
    val selectedIndex = tabs.indexOf(selected).coerceAtLeast(0)
    val reduceMotion = rememberMizukiReduceMotion()

    BoxWithConstraints(
        modifier = modifier
            .height(44.dp)
            .mizukiCardEntrance(0, reduceMotion = reduceMotion)
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .padding(4.dp),
    ) {
        val tabWidth = maxWidth / tabs.size
        val showInlineCounts = tabWidth >= 112.dp
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * selectedIndex,
            animationSpec = MizukiOpenUiMotion.dpSpring(reduceMotion),
            label = "infoTabIndicator",
        )
        Box(
            Modifier
                .offset(x = indicatorOffset)
                .width(tabWidth)
                .fillMaxHeight()
                .squircleBackground(
                    color = if (AppColors.isDark) Color.White.copy(alpha = 0.16f) else AppColors.surface,
                    cornerRadius = 12.dp,
                )
                .squircleClip(cornerRadius = 12.dp),
        )
        Row(Modifier.fillMaxSize()) {
            tabs.forEach { tab ->
                val active = tab == selected
                val count = if (showInlineCounts) when (tab) {
                    MizukiInfoTab.Episodes -> episodesCount.takeIf { it > 0 }
                    MizukiInfoTab.Music -> themesCount.takeIf { it > 0 }
                    else -> null
                } else null
                val label = if (tab == MizukiInfoTab.Music) "Music" else tab.label
                val tabInteraction = remember { MutableInteractionSource() }
                val tabFg by animateColorAsState(
                    targetValue = if (active) AppColors.text else AppColors.textMuted,
                    animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                    label = "infoTabFg",
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .mizukiPressFeedback(tabInteraction, pressedScale = 0.97f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                        .tvFocusableClick(
                            shape = InfoSquircleShape(12.dp),
                            interactionSource = tabInteraction,
                            onClick = { onSelected(tab) },
                        )
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        color = tabFg,
                        fontSize = if (showInlineCounts) 13.sp else 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (count != null) {
                        Spacer(Modifier.width(5.dp))
                        Box(
                            modifier = Modifier
                                .squircleBackground(
                                    color = if (active) AppColors.accent.copy(alpha = 0.18f) else AppColors.text.copy(alpha = 0.08f),
                                    cornerRadius = 999.dp,
                                )
                                .squircleClip(cornerRadius = 999.dp)
                                .padding(horizontal = 5.5.dp, vertical = 1.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = count.toString(),
                                color = if (active) AppColors.accent else AppColors.textMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewTabContent(
    anime: AnimeDetails,
    state: AnimeInfoUiState,
    cleanDescription: String,
    storyExpanded: Boolean,
    onToggleStory: () -> Unit,
    isDesktop: Boolean,
    contentWidth: androidx.compose.ui.unit.Dp,
    sidePadding: androidx.compose.ui.unit.Dp,
    onGenreClick: (String) -> Unit,
    onAnimeClick: (String) -> Unit,
    onWatchEpisode: (Int) -> Unit,
    onDownloadEpisode: (EpisodeItem) -> Unit,
    onOpenEpisodesTab: () -> Unit,
    onOpenMusicTab: () -> Unit,
) {
    val infoRows = remember(anime, state.episodes.size) { buildInfoRows(anime, state.episodes.size) }
    val titleRows = remember(anime.title) { buildTitleRows(anime) }
    val canExpandStory = cleanDescription.length > 220

    val storylineCard: @Composable () -> Unit = {
        InfoInsetCard(
            modifier = Modifier.animateContentSize(spring(dampingRatio = 0.85f, stiffness = 380f)),
        ) {
            Text(
                text = "Storyline",
                color = AppColors.text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp,
            )
            Text(
                text = cleanDescription,
                color = AppColors.textMuted,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                maxLines = if (storyExpanded) Int.MAX_VALUE else 4,
                overflow = TextOverflow.Ellipsis,
            )
            if (canExpandStory) {
                Text(
                    text = if (storyExpanded) "Show less" else "Read more",
                    color = AppColors.accent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .squircleClip(cornerRadius = 8.dp)
                        .tvFocusableClick(shape = InfoSquircleShape(8.dp), onClick = onToggleStory)
                        .padding(horizontal = 4.dp, vertical = 10.dp),
                )
            }
        }
    }

    val genresCard: @Composable () -> Unit = {
        if (anime.genres.isNotEmpty()) {
            InfoInsetCard {
                Text(
                    text = "Genres",
                    color = AppColors.text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    anime.genres.forEach { genre ->
                        InfoGenreChip(genre) { onGenreClick(genre) }
                    }
                }
            }
        }
    }

    val quickEpisodesCard: @Composable () -> Unit = {
        if (state.episodes.isNotEmpty()) {
            val previewEps = remember(state.episodes, state.episodeProgress) {
                val sorted = state.episodes.sortedBy { it.number }
                val lastInProgress = state.episodeProgress.entries
                    .filter { (_, p) -> p.currentTime > 5.0 }
                    .maxByOrNull { it.key }
                    ?.key
                val startIdx = lastInProgress
                    ?.let { num -> sorted.indexOfFirst { it.number == num }.coerceAtLeast(0) }
                    ?: 0
                sorted.drop(startIdx).take(if (isDesktop) 4 else 3)
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Episodes",
                        color = AppColors.text,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp,
                    )
                    Text(
                        text = "View all (${state.episodes.size})",
                        color = AppColors.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .squircleClip(cornerRadius = 8.dp)
                            .tvFocusableClick(shape = InfoSquircleShape(8.dp), onClick = onOpenEpisodesTab)
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                    )
                }
                val cols = if (isDesktop) 2 else 1
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    previewEps.chunked(cols).forEach { rowEps ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowEps.forEach { ep ->
                                MizukiInfoEpisodeRow(
                                    episode = ep,
                                    fallbackThumbnail = anime.bestCoverImage(),
                                    progress = state.episodeProgress[ep.number],
                                    modifier = Modifier.weight(1f),
                                    onPlay = { onWatchEpisode(ep.number) },
                                    onDownload = { onDownloadEpisode(ep) },
                                )
                            }
                            if (rowEps.size < cols) repeat(cols - rowEps.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }

    val musicPreviewCard: @Composable () -> Unit = {
        if (state.themes.isNotEmpty()) {
            InfoInsetCard {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Openings & Endings",
                        color = AppColors.text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp,
                    )
                    Text(
                        text = "View all",
                        color = AppColors.accent,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .squircleClip(cornerRadius = 8.dp)
                            .tvFocusableClick(shape = InfoSquircleShape(8.dp), onClick = onOpenMusicTab)
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                    )
                }
                val preview = state.themes.take(4)
                Column {
                    preview.forEachIndexed { idx, theme ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .squircleClip(cornerRadius = 10.dp)
                                .tvFocusableClick(shape = InfoSquircleShape(10.dp), onClick = onOpenMusicTab)
                                .padding(vertical = 9.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                Modifier
                                    .size(34.dp)
                                    .squircleBackground(color = AppColors.accent.copy(alpha = 0.14f), cornerRadius = 10.dp)
                                    .squircleClip(cornerRadius = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Lucide.Music, null, tint = AppColors.accent, modifier = Modifier.size(16.dp))
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    theme.songTitle,
                                    color = AppColors.text,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    listOfNotNull(
                                        "${theme.displayType}${theme.sequence?.let { " $it" } ?: ""}",
                                        theme.artists.takeIf { it.isNotEmpty() }?.joinToString(),
                                    ).joinToString(" · "),
                                    color = AppColors.textMuted,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Icon(Lucide.ChevronRight, null, tint = AppColors.textDim, modifier = Modifier.size(18.dp))
                        }
                        if (idx < preview.lastIndex) {
                            HorizontalDivider(color = AppColors.border, thickness = 0.5.dp)
                        }
                    }
                }
            }
        }
    }

    val infoListCard: @Composable () -> Unit = {
        if (infoRows.isNotEmpty()) {
            InfoKeyValueInsetCard(title = "Information", rows = infoRows)
        }
    }

    val titlesListCard: @Composable () -> Unit = {
        if (titleRows.isNotEmpty()) {
            InfoKeyValueInsetCard(title = "Titles", rows = titleRows)
        }
    }

    if (isDesktop) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = contentWidth)
                .padding(horizontal = sidePadding),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1.62f),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                storylineCard()
                quickEpisodesCard()
                FranchiseOrderSection(state, onAnimeClick)
                musicPreviewCard()
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                infoListCard()
                genresCard()
                titlesListCard()
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = sidePadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            storylineCard()
            genresCard()
            quickEpisodesCard()
            FranchiseOrderSection(state, onAnimeClick)
            musicPreviewCard()
            infoListCard()
            titlesListCard()
        }
    }
}

@Composable
private fun EpisodesTabContent(
    anime: AnimeDetails,
    state: AnimeInfoUiState,
    visibleEpisodes: List<EpisodeItem>,
    totalEpisodes: Int,
    rangeStart: Int,
    episodeSearch: String,
    onSearchChange: (String) -> Unit,
    sortDescending: Boolean,
    onToggleSort: () -> Unit,
    onOpenRangeSheet: () -> Unit,
    isPremiumUser: Boolean,
    onBatchDownload: () -> Unit,
    onWatchEpisode: (Int) -> Unit,
    onDownloadEpisode: (EpisodeItem) -> Unit,
    onExtensionChipClick: () -> Unit,
    seasonLabel: String?,
    statusLabel: String?,
    isDesktop: Boolean,
    contentWidth: androidx.compose.ui.unit.Dp,
    sidePadding: androidx.compose.ui.unit.Dp,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = contentWidth)
            .padding(horizontal = sidePadding),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ExtensionMappingChip(state.extensionMappingStatus, state.extensionMappedTitle, onExtensionChipClick)

        // Clean unified toolbar
        if (isDesktop) {
            Row(
                Modifier.fillMaxWidth().height(48.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (totalEpisodes > 100) {
                    Row(
                        Modifier
                            .fillMaxHeight()
                            .squircleClip(cornerRadius = 999.dp)
                            .background(AppColors.surfaceVariant)
                            .tvFocusableClick(shape = InfoSquircleShape(999.dp), onClick = onOpenRangeSheet)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            "$rangeStart–${(rangeStart + 99).coerceAtMost(totalEpisodes)}",
                            color = AppColors.text,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Icon(Lucide.ChevronDown, "Range", tint = AppColors.textMuted, modifier = Modifier.size(18.dp))
                    }
                }
                OutlinedTextField(
                    value = episodeSearch,
                    onValueChange = onSearchChange,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    placeholder = { Text("Search episodes…", fontSize = 13.5.sp) },
                    leadingIcon = { Icon(Lucide.Search, null, modifier = Modifier.size(17.dp)) },
                    trailingIcon = {
                        if (episodeSearch.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .tvFocusableClick(shape = InfoSquircleShape(12.dp), onClick = { onSearchChange("") }),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Lucide.X, "Clear", tint = AppColors.textMuted, modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = InfoSquircleShape(999.dp),
                    colors = mizukiInfoTextFieldColors(),
                )
                Row(
                    Modifier
                        .fillMaxHeight()
                        .squircleClip(cornerRadius = 999.dp)
                        .background(AppColors.surfaceVariant)
                        .tvFocusableClick(shape = InfoSquircleShape(999.dp), onClick = onToggleSort)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Lucide.ArrowUpDown, "Sort", tint = AppColors.text, modifier = Modifier.size(16.dp))
                    Text(if (sortDescending) "Newest" else "Oldest", color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 999.dp)
                        .squircleClip(cornerRadius = 999.dp)
                        .tvFocusableClick(
                            enabled = state.episodes.isNotEmpty(),
                            shape = InfoSquircleShape(999.dp),
                            onClick = onBatchDownload,
                        )
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Icon(if (isPremiumUser) Lucide.Download else Lucide.Lock, null, Modifier.size(15.dp), tint = AppColors.text)
                    Text(if (isPremiumUser) "Batch download" else "Premium batch", color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            OutlinedTextField(
                value = episodeSearch,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search episodes…", fontSize = 13.5.sp) },
                leadingIcon = { Icon(Lucide.Search, null, modifier = Modifier.size(17.dp)) },
                trailingIcon = {
                    if (episodeSearch.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .tvFocusableClick(shape = InfoSquircleShape(12.dp), onClick = { onSearchChange("") }),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Lucide.X, "Clear", tint = AppColors.textMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                },
                singleLine = true,
                shape = InfoSquircleShape(999.dp),
                colors = mizukiInfoTextFieldColors(),
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (totalEpisodes > 100) {
                    Row(
                        Modifier
                            .height(44.dp)
                            .squircleClip(cornerRadius = 999.dp)
                            .background(AppColors.surfaceVariant)
                            .tvFocusableClick(shape = InfoSquircleShape(999.dp), onClick = onOpenRangeSheet)
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            "$rangeStart–${(rangeStart + 99).coerceAtMost(totalEpisodes)}",
                            color = AppColors.text,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Icon(Lucide.ChevronDown, "Range", tint = AppColors.textMuted, modifier = Modifier.size(16.dp))
                    }
                }
                Row(
                    Modifier
                            .height(44.dp)
                            .squircleClip(cornerRadius = 999.dp)
                            .background(AppColors.surfaceVariant)
                            .tvFocusableClick(shape = InfoSquircleShape(999.dp), onClick = onToggleSort)
                            .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(Lucide.ArrowUpDown, "Sort", tint = AppColors.text, modifier = Modifier.size(15.dp))
                    Text(if (sortDescending) "Newest" else "Oldest", color = AppColors.text, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier
                        .height(44.dp)
                        .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 999.dp)
                        .squircleClip(cornerRadius = 999.dp)
                        .tvFocusableClick(
                            enabled = state.episodes.isNotEmpty(),
                            shape = InfoSquircleShape(999.dp),
                            onClick = onBatchDownload,
                        )
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(if (isPremiumUser) Lucide.Download else Lucide.Lock, null, Modifier.size(15.dp), tint = AppColors.text)
                    Text(if (isPremiumUser) "Batch" else "Premium", color = AppColors.text, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (state.isLoadingEpisodes) {
            Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppColors.accent, strokeWidth = 2.5.dp)
            }
        } else if (visibleEpisodes.isEmpty()) {
            InfoInsetCard {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(44.dp)
                            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Lucide.Library, null, tint = AppColors.textDim, modifier = Modifier.size(20.dp))
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            if (episodeSearch.isNotBlank()) "No matching episodes"
                            else "No episodes available yet",
                            color = AppColors.text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        val subtitle = when {
                            episodeSearch.isNotBlank() -> "Try a different episode number or title."
                            seasonLabel != null && statusLabel != null -> "$seasonLabel · $statusLabel"
                            statusLabel != null -> statusLabel
                            else -> "Check back once the first episode airs."
                        }
                        Text(subtitle, color = AppColors.textMuted, fontSize = 13.sp)
                    }
                }
            }
        } else {
            val episodeColumns = if (isDesktop) 2 else 1
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                visibleEpisodes.chunked(episodeColumns).forEach { rowEpisodes ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowEpisodes.forEach { episode ->
                            MizukiInfoEpisodeRow(
                                episode = episode,
                                fallbackThumbnail = anime.bestCoverImage(),
                                progress = state.episodeProgress[episode.number],
                                modifier = Modifier.weight(1f),
                                onPlay = { onWatchEpisode(episode.number) },
                                onDownload = { onDownloadEpisode(episode) },
                            )
                        }
                        if (rowEpisodes.size < episodeColumns) {
                            repeat(episodeColumns - rowEpisodes.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }
}

private fun resolveTrailerUrl(site: String?, id: String): String = when {
    site.equals("youtube", ignoreCase = true) -> "https://www.youtube.com/watch?v=$id"
    id.startsWith("http") -> id
    else -> "https://www.youtube.com/watch?v=$id"
}

private fun buildInfoRows(anime: AnimeDetails, loadedEpisodesCount: Int): List<Pair<String, String>> {
    val epCount = anime.episodesTotal.takeIf { it > 0 }
        ?: anime.lastEpisode?.takeIf { it > 0 }
        ?: loadedEpisodesCount.takeIf { it > 0 }
    val season = listOfNotNull(
        anime.season?.lowercase()?.replaceFirstChar(Char::uppercase),
        anime.seasonYear?.toString(),
    ).joinToString(" ").takeIf { it.isNotBlank() }
    val studioNames = anime.studios.orEmpty().mapNotNull { it.stringValue("name") }
    val startStr = anime.startDate?.takeIf { it.year > 0 }?.let { d ->
        listOf(d.year, d.month.toString().padStart(2, '0'), d.day.toString().padStart(2, '0')).joinToString("-")
    }
    val endStr = anime.endDate?.takeIf { it.year > 0 }?.let { d ->
        listOf(d.year, d.month.toString().padStart(2, '0'), d.day.toString().padStart(2, '0')).joinToString("-")
    }
    val scoreStr = (anime.score ?: anime.malScore)?.takeIf { it > 0 }?.let { "${formatFloat(it / 10.0, 1)} / 10" }
    return buildList {
        if (anime.format.isNotBlank()) add("Format" to anime.format)
        add("Episodes" to (epCount?.toString() ?: "TBA"))
        anime.duration?.takeIf { it > 0 }?.let { add("Duration" to "${it} min / ep") }
        if (anime.status.isNotBlank()) {
            add(
                "Status" to anime.status.replace('_', ' ').lowercase()
                    .split(' ').joinToString(" ") { it.replaceFirstChar(Char::uppercase) },
            )
        }
        if (season != null) add("Season" to season)
        if (studioNames.isNotEmpty()) add("Studio" to studioNames.joinToString())
        anime.source?.takeIf { it.isNotBlank() }?.let { src ->
            add(
                "Source" to src.replace('_', ' ').lowercase()
                    .split(' ').joinToString(" ") { it.replaceFirstChar(Char::uppercase) },
            )
        }
        if (scoreStr != null) add("Score" to scoreStr)
        if (startStr != null) add("Start Date" to startStr)
        if (endStr != null) add("End Date" to endStr)
        anime.countryOfOrigin?.takeIf { it.isNotBlank() }?.let { add("Origin" to it) }
        anime.favourites?.takeIf { it > 0 }?.let { add("Favorites" to it.toString()) }
    }
}

private fun buildTitleRows(anime: AnimeDetails): List<Pair<String, String>> = listOfNotNull(
    anime.title.english.takeIf { it.isNotBlank() }?.let { "English" to it },
    anime.title.romaji.takeIf { it.isNotBlank() }?.let { "Romaji" to it },
    anime.title.native.takeIf { it.isNotBlank() }?.let { "Native" to it },
    anime.synonyms?.takeIf { it.isNotEmpty() }?.let { "Synonyms" to it.joinToString(", ") },
)

@Composable
private fun InfoInsetCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .mizukiCardEntrance(0)
            .squircleBackground(color = AppColors.surface, cornerRadius = 20.dp)
            .squircleClip(cornerRadius = 20.dp)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
private fun InfoKeyValueInsetCard(
    title: String,
    rows: List<Pair<String, String>>,
    modifier: Modifier = Modifier,
) {
    InfoInsetCard(modifier = modifier) {
        Text(
            text = title,
            color = AppColors.text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.2).sp,
        )
        Column {
            rows.forEachIndexed { idx, (key, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = key,
                        color = AppColors.textDim,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.width(82.dp),
                    )
                    Text(
                        text = value,
                        color = AppColors.text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End,
                    )
                }
                if (idx < rows.lastIndex) {
                    HorizontalDivider(color = AppColors.border, thickness = 0.5.dp)
                }
            }
        }
    }
}

@Composable
private fun InfoGenreChip(
    genre: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    Box(
        modifier = Modifier
            .squircleClip(cornerRadius = 999.dp)
            .background(
                if (hovered) Color.White.copy(alpha = if (AppColors.isDark) 0.16f else 0.10f)
                else AppColors.surfaceVariant,
            )
            .hoverable(interactionSource)
            .tvFocusableClick(
                shape = InfoSquircleShape(999.dp),
                interactionSource = interactionSource,
                onClick = onClick,
            )
            .heightIn(min = 44.dp)
            .padding(horizontal = 13.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = genre,
            color = if (hovered) AppColors.text else AppColors.text.copy(alpha = 0.88f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun MizukiInfoCircleButton(
    hazeState: HazeState,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val reduceMotion = rememberMizukiReduceMotion()
    val scale by animateFloatAsState(
        targetValue = if (hovered && !reduceMotion) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "circleBtnScale",
    )
    Box(
        modifier = Modifier
            .size(44.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .squircleBackground(color = Color.White.copy(alpha = if (hovered) 0.20f else 0.12f), cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .hoverable(interactionSource)
            .tvFocusableClick(shape = InfoSquircleShape(14.dp), interactionSource = interactionSource, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, description, tint = Color.White, modifier = Modifier.size(19.dp)) }
}

private data class ResolvedContinueTarget(
    val episodeNumber: Int,
    val isResume: Boolean,
    val progressSeconds: Double = 0.0,
    val durationSeconds: Double = 0.0,
    val progressFraction: Float = 0f,
    val mainTitle: String,
    val subBadge: String,
)

private fun resolveContinueTarget(
    anime: AnimeDetails,
    progressMap: Map<Int, EpisodeProgress>,
    episodes: List<EpisodeItem>,
): ResolvedContinueTarget {
    if (progressMap.isNotEmpty()) {
        val inProgressEntry = progressMap.entries
            .filter { (_, prog) -> prog.currentTime > 5.0 }
            .maxByOrNull { it.key }

        if (inProgressEntry != null) {
            val (epNum, prog) = inProgressEntry
            val fraction = if (prog.duration > 0) (prog.currentTime / prog.duration).toFloat().coerceIn(0f, 1f) else 0f
            if (fraction >= 0.90f) {
                val nextEpNum = epNum + 1
                val hasNext = episodes.any { it.number == nextEpNum } || nextEpNum <= (anime.episodesTotal.takeIf { it > 0 } ?: Int.MAX_VALUE)
                if (hasNext) {
                    return ResolvedContinueTarget(
                        episodeNumber = nextEpNum,
                        isResume = false,
                        mainTitle = "Continue Episode $nextEpNum",
                        subBadge = "Up Next · Ep $epNum Finished",
                    )
                }
            }
            val curMin = (prog.currentTime / 60).toInt()
            val curSec = (prog.currentTime % 60).toInt()
            val durMin = (prog.duration / 60).toInt()
            val durSec = (prog.duration % 60).toInt()
            val timeStr = if (durMin > 0) "$curMin:${curSec.toString().padStart(2, '0')} / $durMin:${durSec.toString().padStart(2, '0')}"
                          else "$curMin:${curSec.toString().padStart(2, '0')}"
            val percentInt = (fraction * 100).toInt()
            return ResolvedContinueTarget(
                episodeNumber = epNum,
                isResume = true,
                progressSeconds = prog.currentTime,
                durationSeconds = prog.duration,
                progressFraction = fraction,
                mainTitle = "Continue Episode $epNum",
                subBadge = "Resume from $timeStr ($percentInt%)",
            )
        }
    }

    val fallbackEp = anime.watchProgress?.episode
    if (fallbackEp != null && fallbackEp > 0) {
        return ResolvedContinueTarget(
            episodeNumber = fallbackEp,
            isResume = true,
            mainTitle = "Continue Episode $fallbackEp",
            subBadge = "Resume last watched",
        )
    }

    return ResolvedContinueTarget(
        episodeNumber = 1,
        isResume = false,
        mainTitle = "Watch Episode 1",
        subBadge = "Start watching",
    )
}

@Composable
private fun MizukiInfoWatchButton(
    anime: AnimeDetails,
    state: AnimeInfoUiState,
    modifier: Modifier,
    onWatchNow: () -> Unit,
    onWatchEpisode: (Int) -> Unit,
) {
    val target = remember(anime, state.episodeProgress, state.episodes) {
        resolveContinueTarget(anime, state.episodeProgress, state.episodes)
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val reduceMotion = rememberMizukiReduceMotion()
    val buttonScale by animateFloatAsState(
        targetValue = when {
            reduceMotion -> 1.0f
            isPressed -> 0.96f
            isHovered -> 1.02f
            else -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "watchBtnScale",
    )
    val playIconScale by animateFloatAsState(
        targetValue = if (reduceMotion) 1.0f else if (isPressed) 0.90f else if (isHovered) 1.10f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "playIconScale",
    )

    Button(
        onClick = { onWatchEpisode(target.episodeNumber) },
        interactionSource = interactionSource,
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = buttonScale
                scaleY = buttonScale
            }
            .shadow(
                elevation = if (isHovered) 16.dp else 10.dp,
                shape = InfoSquircleShape(999.dp),
                ambientColor = Color.Black.copy(alpha = 0.50f),
                spotColor = Color.Black.copy(alpha = 0.50f),
            ),
        shape = InfoSquircleShape(999.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AppColors.accent,
            contentColor = AppColors.onAccent,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .graphicsLayer {
                        scaleX = playIconScale
                        scaleY = playIconScale
                    }
                    .clip(CircleShape)
                    .background(AppColors.onAccent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Lucide.Play,
                    contentDescription = null,
                    tint = AppColors.accent,
                    modifier = Modifier.size(19.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = target.mainTitle,
                    color = AppColors.onAccent,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = target.subBadge,
                    color = AppColors.onAccent.copy(alpha = 0.78f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (target.isResume && target.progressFraction > 0f) {
                    Spacer(Modifier.height(3.dp))
                    LinearProgressIndicator(
                        progress = { target.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .squircleClip(cornerRadius = 999.dp),
                        color = AppColors.onAccent,
                        trackColor = AppColors.onAccent.copy(alpha = 0.25f),
                    )
                }
            }
        }
    }
}

@Composable
private fun MizukiInfoSecondaryButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    hazeState: HazeState? = null,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val reduceMotion = rememberMizukiReduceMotion()
    val btnScale by animateFloatAsState(
        targetValue = when {
            reduceMotion -> 1.0f
            isPressed -> 0.94f
            isHovered -> 1.035f
            else -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 400f,
        ),
        label = "secondaryBtnScale",
    )

    Row(
        modifier = modifier
            .height(48.dp)
            .graphicsLayer { scaleX = btnScale; scaleY = btnScale }
            .squircleClip(cornerRadius = 999.dp)
            .background(Color.White.copy(alpha = if (isHovered) 0.20f else 0.13f))
            .hoverable(interactionSource)
            .tvFocusableClick(
                shape = InfoSquircleShape(999.dp),
                interactionSource = interactionSource,
                onClick = onClick,
            )
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp))
        Text(label, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
    }
}

@Composable
private fun MizukiInfoEpisodeRow(
    episode: EpisodeItem,
    fallbackThumbnail: String,
    progress: EpisodeProgress?,
    modifier: Modifier,
    onPlay: () -> Unit,
    onDownload: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val progressValue = if (progress != null && progress.duration > 0 && progress.currentTime >= 10.0) {
        (progress.currentTime / progress.duration).toFloat().coerceIn(0f, 1f)
    } else 0f
    val watched = progressValue >= 0.90f
    val durationText = episode.duration?.takeIf { it > 0 }?.let { seconds ->
        val minutes = if (seconds > 500) seconds / 60 else seconds
        "${minutes}m"
    } ?: episode.aired?.take(10)

    val reduceMotion = rememberMizukiReduceMotion()
    val cardBg by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "episodeCardBg",
    )
    Row(
        modifier = modifier
            .heightIn(min = 84.dp)
            .mizukiCardEntrance(episode.number % 7, key = episode.number, reduceMotion = reduceMotion)
            .mizukiPressFeedback(interactionSource, pressedScale = 0.985f, hoveredScale = 1.012f, reduceMotion = reduceMotion)
            .squircleBackground(
                color = cardBg,
                cornerRadius = 16.dp,
            )
            .squircleClip(cornerRadius = 16.dp)
            .hoverable(interactionSource)
            .tvFocusableClick(
                shape = InfoSquircleShape(16.dp),
                interactionSource = interactionSource,
                onClick = onPlay,
            )
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .size(108.dp, 64.dp)
                .squircleClip(cornerRadius = 12.dp)
                .background(AppColors.surfaceVariant),
        ) {
            AsyncImage(
                model = episode.thumbnail?.takeIf { it.isNotBlank() } ?: fallbackThumbnail,
                contentDescription = "Episode ${episode.number}",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            if (hovered) {
                Box(
                    Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.42f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier.size(30.dp).clip(CircleShape).background(AppColors.accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Lucide.Play, null, tint = AppColors.onAccent, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Text(
                episode.number.toString().padStart(2, '0'),
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(4.dp)
                    .squircleBackground(color = Color.Black.copy(alpha = 0.78f), cornerRadius = 5.dp).squircleClip(cornerRadius = 5.dp)
                    .padding(horizontal = 5.dp, vertical = 1.5.dp),
            )
            if (progressValue > 0f) {
                LinearProgressIndicator(
                    progress = { progressValue },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(3.dp),
                    color = AppColors.accent,
                    trackColor = Color.Black.copy(alpha = 0.55f),
                )
            }
        }
        Column(
            Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                "Episode ${episode.number}",
                color = AppColors.text,
                fontSize = 13.5.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            Text(
                episode.resolvedTitle(),
                color = AppColors.textMuted,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (watched) {
                    Icon(Lucide.CircleCheck, null, tint = AppColors.accent, modifier = Modifier.size(12.dp))
                    Text("Watched", color = AppColors.accent, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold)
                } else if (progressValue > 0f) {
                    Text(
                        "${(progressValue * 100).toInt()}% watched",
                        color = AppColors.accent,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                } else if (durationText != null) {
                    Text(durationText, color = AppColors.textDim, fontSize = 11.sp, lineHeight = 14.sp)
                }
            }
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .squircleBackground(color = AppColors.text.copy(alpha = 0.06f), cornerRadius = 14.dp)
                .squircleClip(cornerRadius = 14.dp)
                .tvFocusableClick(shape = InfoSquircleShape(14.dp), onClick = onDownload),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Lucide.Download, "Download episode ${episode.number}", tint = AppColors.textMuted, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun MizukiInfoDetails(
    anime: AnimeDetails,
    hazeState: HazeState,
    isDesktop: Boolean,
    onGenreClick: (String) -> Unit,
) {
    val fullDescription = stripHtmlTags(anime.description).ifBlank { "No synopsis is available yet." }
    val infoRows = remember(anime) { buildInfoRows(anime, anime.episodes?.size ?: 0) }
    val titleRows = remember(anime.title) { buildTitleRows(anime) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Quick summary pills
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            (anime.score ?: anime.malScore)?.takeIf { it > 0 }?.let { score ->
                Row(
                    Modifier.squircleClip(cornerRadius = 999.dp)
                        .background(AppColors.accent.copy(alpha = 0.14f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(Lucide.Star, null, tint = AppColors.accent, modifier = Modifier.size(14.dp))
                    Text(formatFloat(score / 10.0, 1), color = AppColors.accent, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    Text("Score", color = AppColors.textMuted, fontSize = 11.5.sp)
                }
            }
            anime.favourites?.takeIf { it > 0 }?.let { favs ->
                Row(
                    Modifier.squircleClip(cornerRadius = 999.dp)
                        .background(AppColors.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(Lucide.Heart, null, tint = AppColors.error, modifier = Modifier.size(13.dp))
                    Text("$favs", color = AppColors.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Favorites", color = AppColors.textDim, fontSize = 11.5.sp)
                }
            }
            anime.popularity?.takeIf { it > 0 }?.let { pop ->
                Row(
                    Modifier.squircleClip(cornerRadius = 999.dp)
                        .background(AppColors.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text("$pop", color = AppColors.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Members", color = AppColors.textDim, fontSize = 11.5.sp)
                }
            }
            if (anime.subbed > 0 || anime.dubbed > 0) {
                Row(
                    Modifier.squircleClip(cornerRadius = 999.dp)
                        .background(AppColors.surfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (anime.subbed > 0) Text("SUB ${anime.subbed}", color = AppColors.text, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    if (anime.dubbed > 0) Text("DUB ${anime.dubbed}", color = AppColors.textMuted, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (isDesktop) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    Modifier.weight(1.25f),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    InfoInsetCard {
                        Text("Full Synopsis", color = AppColors.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(fullDescription, color = AppColors.textMuted, fontSize = 14.sp, lineHeight = 23.sp)
                    }
                    if (anime.genres.isNotEmpty()) {
                        InfoInsetCard {
                            Text("Genres", color = AppColors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                anime.genres.forEach { genre -> InfoGenreChip(genre) { onGenreClick(genre) } }
                            }
                        }
                    }
                }
                Column(
                    Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (infoRows.isNotEmpty()) InfoKeyValueInsetCard("Production & Airing", infoRows)
                    if (titleRows.isNotEmpty()) InfoKeyValueInsetCard("Alternative Titles", titleRows)
                }
            }
        } else {
            InfoInsetCard {
                Text("Full Synopsis", color = AppColors.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(fullDescription, color = AppColors.textMuted, fontSize = 13.5.sp, lineHeight = 22.sp)
            }
            if (anime.genres.isNotEmpty()) {
                InfoInsetCard {
                    Text("Genres", color = AppColors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        anime.genres.forEach { genre -> InfoGenreChip(genre) { onGenreClick(genre) } }
                    }
                }
            }
            if (infoRows.isNotEmpty()) InfoKeyValueInsetCard("Production & Airing", infoRows)
            if (titleRows.isNotEmpty()) InfoKeyValueInsetCard("Alternative Titles", titleRows)
        }
    }
}

@Composable
private fun mizukiInfoTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = AppColors.text,
    unfocusedTextColor = AppColors.text,
    focusedBorderColor = AppColors.text.copy(alpha = 0.28f),
    unfocusedBorderColor = Color.Transparent,
    focusedContainerColor = AppColors.surfaceVariant,
    unfocusedContainerColor = AppColors.surfaceVariant,
    focusedLeadingIconColor = AppColors.textMuted,
    unfocusedLeadingIconColor = AppColors.textDim,
    focusedPlaceholderColor = AppColors.textDim,
    unfocusedPlaceholderColor = AppColors.textDim,
    cursorColor = AppColors.accent,
)

@Composable
private fun WatchlistDropdownIcon(
    state: AnimeInfoUiState,
    onUpdate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(44.dp)
            .tvFocusableClick(shape = InfoSquircleShape(14.dp), onClick = { showSheet = true }),
        contentAlignment = Alignment.Center,
    ) {
        if (state.isUpdatingWatchlist) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = AppColors.text, strokeWidth = 2.dp)
        } else {
            Icon(
                if (state.inWatchlist) Lucide.Heart else Lucide.Heart,
                contentDescription = "Watchlist",
                tint = AppColors.text
            )
        }
    }

    if (showSheet) {
        WatchlistBottomSheet(
            currentFolder = state.folder,
            onSelect = { option ->
                showSheet = false
                onUpdate(option)
            },
            onDismiss = { showSheet = false }
        )
    }
}


@Composable
private fun SeasonBatchPickerDialog(
    episodes: List<com.r3ap3redit.anisurgex.data.models.EpisodeItem>,
    onDismiss: () -> Unit,
    onConfirm: (episodes: List<com.r3ap3redit.anisurgex.data.models.EpisodeItem>, server: String, preferDub: Boolean) -> Unit,
) {
    val serverRepository = remember { com.r3ap3redit.anisurgex.AppComponent.serverRepository }
    val catalogServers by serverRepository.servers.collectAsState()
    // Recommended batch servers (home2, home, Anikage, Anitaku, AniDB, Miruro) shown first, then the rest of the catalog.
    val batchServers = remember(catalogServers) {
        val available = catalogServers
            .filterNot { it.id.equals("animepahe", ignoreCase = true) }
            .filterNot { it.playerType == PlayerType.WEBVIEW }
        val byId = available.associateBy { it.id.lowercase() }
        val recommended = BATCH_RECOMMENDED_SERVERS.mapNotNull { id ->
            byId[id.lowercase()] ?: when (id.lowercase()) {
                // Surface requested servers even if the live catalog hasn't loaded them yet.
                "anidb" -> com.r3ap3redit.anisurgex.data.models.ServerInfo(id = "anidb", label = "AniDB", type = "sub_dub")
                "miruro" -> com.r3ap3redit.anisurgex.data.models.ServerInfo(id = "miruro", label = "Miruro", type = "sub_dub")
                "anikage" -> com.r3ap3redit.anisurgex.data.models.ServerInfo(id = "anikage", label = "Anikage", type = "sub")
                "anitaku-1" -> com.r3ap3redit.anisurgex.data.models.ServerInfo(
                    id = "anitaku-1",
                    label = "Anitaku 1",
                    type = "sub"
                )

                "anitaku" -> com.r3ap3redit.anisurgex.data.models.ServerInfo(id = "anitaku", label = "Anitaku", type = "sub")
                else -> null
            }
        }
        val recommendedIds = recommended.map { it.id.lowercase() }.toSet()
        val rest = available.filterNot { it.id.lowercase() in recommendedIds }
        (recommended + rest).distinctBy { it.id.lowercase() }
    }

    var selectedServer by remember(batchServers) {
        mutableStateOf(batchServers.firstOrNull()?.id ?: "anikage")
    }
    val selectedServerInfo = remember(selectedServer, batchServers) {
        batchServers.firstOrNull { it.id.equals(selectedServer, ignoreCase = true) }
    }
    var preferDub by remember { mutableStateOf(false) }
    // Sub-only servers can't honour a Dub batch — reset to Sub when one is picked.
    LaunchedEffect(selectedServerInfo) {
        if (selectedServerInfo?.supportsDub == false) preferDub = false
    }

    val sortedEpisodes = remember(episodes) {
        episodes
            .filter { it.number > 0 }
            .sortedBy { it.number }
    }
    var selectedNumbers by remember(sortedEpisodes) {
        mutableStateOf(sortedEpisodes.take(12).map { it.number }.toSet())
    }
    var showRangePicker by remember { mutableStateOf(false) }
    val minEp = sortedEpisodes.firstOrNull()?.number ?: 1
    val maxEp = sortedEpisodes.lastOrNull()?.number ?: 1
    var rangeFromText by remember(minEp) { mutableStateOf(minEp.toString()) }
    var rangeToText by remember(minEp, maxEp) { mutableStateOf((minEp + 23).coerceAtMost(maxEp).toString()) }

    fun selectRange(from: Int, to: Int) {
        val start = minOf(from, to)
        val end = maxOf(from, to)
        val rangeSet = sortedEpisodes
            .filter { it.number in start..end }
            .take(com.r3ap3redit.anisurgex.utils.DownloadManager.MAX_SEASON_BATCH_EPISODES)
            .map { it.number }
            .toSet()
        selectedNumbers = rangeSet
    }

    val episodeChunks = remember(sortedEpisodes) {
        if (sortedEpisodes.size <= 24) emptyList()
        else {
            val chunks = mutableListOf<Pair<Int, Int>>()
            val chunkSize = if (sortedEpisodes.size > 150) 50 else 25
            var currentStart = sortedEpisodes.firstOrNull()?.number ?: 1
            val lastEp = sortedEpisodes.lastOrNull()?.number ?: 1
            while (currentStart <= lastEp) {
                val currentEnd = (currentStart + chunkSize - 1).coerceAtMost(lastEp)
                chunks.add(currentStart to currentEnd)
                currentStart = currentEnd + 1
            }
            chunks
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    val filteredEpisodes = remember(sortedEpisodes, searchQuery) {
        if (searchQuery.isBlank()) {
            sortedEpisodes
        } else {
            val query = searchQuery.trim().lowercase()
            sortedEpisodes.filter {
                it.number.toString().contains(query) ||
                        it.title?.lowercase()?.contains(query) == true
            }
        }
    }
    val selectedEpisodes = remember(sortedEpisodes, selectedNumbers) {
        sortedEpisodes.filter { it.number in selectedNumbers }
    }

    fun selectFirst(count: Int) {
        selectedNumbers = sortedEpisodes.take(count).map { it.number }.toSet()
    }

    val focusManager = LocalFocusManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    ModalBottomSheet(
        onDismissRequest = { focusManager.safeClearFocus(force = true); onDismiss() },
        sheetState = sheetState,
        modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
        containerColor = AppColors.surface,
        scrimColor = Color.Black.copy(alpha = 0.68f),
        shape = InfoSquircleShape(24.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = AppColors.textDim) },
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp).navigationBarsPadding().padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Batch download", color = AppColors.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Choose up to ${com.r3ap3redit.anisurgex.utils.DownloadManager.MAX_SEASON_BATCH_EPISODES} episodes",
                        color = MizukiInfoTokens.Secondary,
                        fontSize = 12.sp,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
                        .squircleClip(cornerRadius = 14.dp)
                        .tvFocusableClick(shape = InfoSquircleShape(14.dp), onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) { Icon(Lucide.X, "Close", tint = AppColors.text) }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "First 12" to 12,
                    "First 24" to 24,
                    if (selectedNumbers.size == sortedEpisodes.size) "Deselect" to 0 else "All" to -1,
                ).forEach { (label, count) ->
                    val active = when (count) {
                        12 -> selectedNumbers.size == 12 && !showRangePicker
                        24 -> selectedNumbers.size == 24 && !showRangePicker
                        0 -> false
                        else -> selectedNumbers.size == sortedEpisodes.size && !showRangePicker
                    }
                    val batchReduceMotion = rememberMizukiReduceMotion()
                    val batchInteraction = remember { MutableInteractionSource() }
                    val batchBg by animateColorAsState(
                        targetValue = if (active) MizukiInfoTokens.Amber.copy(alpha = 0.16f) else AppColors.text.copy(alpha = 0.055f),
                        animationSpec = MizukiOpenUiMotion.colorSpec(batchReduceMotion),
                        label = "batchChipBg",
                    )
                    Box(
                        Modifier.weight(1f).height(44.dp)
                            .mizukiPressFeedback(batchInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = batchReduceMotion)
                            .squircleBackground(color = batchBg, cornerRadius = 12.dp)
                            .squircleClip(cornerRadius = 12.dp)
                            .tvFocusableClick(
                                shape = InfoSquircleShape(12.dp),
                                interactionSource = batchInteraction,
                                onClick = {
                                    showRangePicker = false
                                    when (count) {
                                        0 -> selectedNumbers = emptySet()
                                        -1 -> selectedNumbers = sortedEpisodes
                                            .take(com.r3ap3redit.anisurgex.utils.DownloadManager.MAX_SEASON_BATCH_EPISODES)
                                            .map { it.number }.toSet()
                                        else -> selectFirst(count)
                                    }
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(label, color = if (active) MizukiInfoTokens.AmberLight else AppColors.text, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                val rangePickerReduceMotion = rememberMizukiReduceMotion()
                val rangePickerInteraction = remember { MutableInteractionSource() }
                val rangePickerBg by animateColorAsState(
                    targetValue = if (showRangePicker) MizukiInfoTokens.Amber.copy(alpha = 0.22f) else AppColors.text.copy(alpha = 0.055f),
                    animationSpec = MizukiOpenUiMotion.colorSpec(rangePickerReduceMotion),
                    label = "rangePickerBg",
                )
                Box(
                    Modifier.weight(1.15f).height(44.dp)
                        .mizukiPressFeedback(rangePickerInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = rangePickerReduceMotion)
                        .squircleBackground(color = rangePickerBg, cornerRadius = 12.dp)
                        .squircleClip(cornerRadius = 12.dp)
                        .tvFocusableClick(
                            shape = InfoSquircleShape(12.dp),
                            interactionSource = rangePickerInteraction,
                            onClick = { showRangePicker = !showRangePicker },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Lucide.SlidersHorizontal, "Range", tint = if (showRangePicker) MizukiInfoTokens.AmberLight else AppColors.text, modifier = Modifier.size(14.dp))
                        Text("Range...", color = if (showRangePicker) MizukiInfoTokens.AmberLight else AppColors.text, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            AnimatedVisibility(
                visible = showRangePicker,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column(
                    Modifier.fillMaxWidth()
                        .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 16.dp)
                        .squircleClip(cornerRadius = 16.dp)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("Select Episode Range (1 to $maxEp)", color = MizukiInfoTokens.AmberLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("From", color = MizukiInfoTokens.Secondary, fontSize = 12.sp)
                        OutlinedTextField(
                            value = rangeFromText,
                            onValueChange = { rangeFromText = it.filter(Char::isDigit) },
                            modifier = Modifier.weight(1f).height(46.dp),
                            singleLine = true,
                            shape = InfoSquircleShape(10.dp),
                            colors = mizukiInfoTextFieldColors(),
                        )
                        Text("To", color = MizukiInfoTokens.Secondary, fontSize = 12.sp)
                        OutlinedTextField(
                            value = rangeToText,
                            onValueChange = { rangeToText = it.filter(Char::isDigit) },
                            modifier = Modifier.weight(1f).height(46.dp),
                            singleLine = true,
                            shape = InfoSquircleShape(10.dp),
                            colors = mizukiInfoTextFieldColors(),
                        )
                        Box(
                            modifier = Modifier
                                .height(46.dp)
                                .squircleBackground(color = AppColors.accent, cornerRadius = 10.dp)
                                .squircleClip(cornerRadius = 10.dp)
                                .tvFocusableClick(
                                    shape = InfoSquircleShape(10.dp),
                                    onClick = {
                                        val from = rangeFromText.toIntOrNull() ?: minEp
                                        val to = rangeToText.toIntOrNull() ?: maxEp
                                        selectRange(from, to)
                                    },
                                )
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("Select", color = AppColors.onAccent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        }
                    }

                    if (episodeChunks.isNotEmpty()) {
                        Text("Quick Range Blocks:", color = MizukiInfoTokens.Secondary, fontSize = 11.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(episodeChunks) { (start, end) ->
                                val isChunkSelected = sortedEpisodes.filter { it.number in start..end }.all { it.number in selectedNumbers }
                                Box(
                                    Modifier.height(44.dp).squircleClip(cornerRadius = 12.dp)
                                        .background(if (isChunkSelected) MizukiInfoTokens.Amber.copy(alpha = 0.25f) else AppColors.text.copy(alpha = 0.06f))
                                        .tvFocusableClick(
                                            shape = InfoSquircleShape(12.dp),
                                            onClick = {
                                                rangeFromText = start.toString()
                                                rangeToText = end.toString()
                                                selectRange(start, end)
                                            },
                                        ).padding(horizontal = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        "Ep $start–$end",
                                        color = if (isChunkSelected) MizukiInfoTokens.AmberLight else AppColors.text,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search episode number or title") },
                leadingIcon = { Icon(Lucide.Search, null, tint = MizukiInfoTokens.Secondary) },
                trailingIcon = {
                    if (selectedEpisodes.isNotEmpty()) {
                        Text(
                            "${selectedEpisodes.size} picked",
                            color = MizukiInfoTokens.AmberLight,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 12.dp),
                        )
                    }
                },
                singleLine = true,
                shape = InfoSquircleShape(14.dp),
                colors = mizukiInfoTextFieldColors(),
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp, max = 280.dp)
                    .squircleBackground(color = AppColors.surfaceVariant.copy(alpha = 0.65f), cornerRadius = 16.dp)
                    .squircleClip(cornerRadius = 16.dp),
            ) {
                items(filteredEpisodes, key = { it.number }) { episode ->
                    val checked = episode.number in selectedNumbers
                    Row(
                        Modifier.fillMaxWidth()
                            .background(if (checked) AppColors.accent.copy(alpha = 0.12f) else Color.Transparent)
                            .tvFocusableClick(
                                shape = InfoSquircleShape(12.dp),
                                onClick = {
                                    selectedNumbers = if (checked) selectedNumbers - episode.number
                                    else if (selectedNumbers.size < com.r3ap3redit.anisurgex.utils.DownloadManager.MAX_SEASON_BATCH_EPISODES) selectedNumbers + episode.number
                                    else selectedNumbers
                                },
                            ).padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            Modifier.size(22.dp).clip(CircleShape)
                                .background(if (checked) AppColors.accent else AppColors.text.copy(alpha = 0.06f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (checked) Icon(Lucide.Check, "Selected", tint = AppColors.onAccent, modifier = Modifier.size(14.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Episode ${episode.number}", color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(episode.resolvedTitle(), color = MizukiInfoTokens.Secondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    HorizontalDivider(color = AppColors.text.copy(alpha = 0.06f))
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val dubSupported = selectedServerInfo?.supportsDub != false
                listOf(false to "Sub", true to "Dub").forEach { (dub, label) ->
                    val active = preferDub == dub
                    val dubReduceMotion = rememberMizukiReduceMotion()
                    val dubInteraction = remember { MutableInteractionSource() }
                    val dubBg by animateColorAsState(
                        targetValue = if (active) MizukiInfoTokens.Amber.copy(alpha = 0.16f) else AppColors.text.copy(alpha = 0.055f),
                        animationSpec = MizukiOpenUiMotion.colorSpec(dubReduceMotion),
                        label = "batchDubBg",
                    )
                    Box(
                        Modifier.weight(1f).height(44.dp)
                            .mizukiPressFeedback(dubInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = dubReduceMotion)
                            .squircleBackground(color = dubBg, cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp)
                            .then(
                                if (!dub || dubSupported) {
                                    Modifier.tvFocusableClick(
                                        shape = InfoSquircleShape(14.dp),
                                        interactionSource = dubInteraction,
                                        onClick = { preferDub = dub },
                                    )
                                } else {
                                    Modifier
                                },
                            )
                            .alpha(if (!dub || dubSupported) 1f else 0.35f),
                        contentAlignment = Alignment.Center,
                    ) { Text(label, color = if (active) MizukiInfoTokens.AmberLight else AppColors.text, fontWeight = FontWeight.Bold) }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Select Preferred Server", color = MizukiInfoTokens.Secondary, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                    Text("⚡ Auto-Fallback On", color = MizukiInfoTokens.AmberLight, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(batchServers, key = { it.id }) { server ->
                        val active = server.id.equals(selectedServer, ignoreCase = true)
                        val serverReduceMotion = rememberMizukiReduceMotion()
                        val serverInteraction = remember { MutableInteractionSource() }
                        val serverBg by animateColorAsState(
                            targetValue = if (active) MizukiInfoTokens.Amber.copy(alpha = 0.16f) else AppColors.text.copy(alpha = 0.055f),
                            animationSpec = MizukiOpenUiMotion.colorSpec(serverReduceMotion),
                            label = "batchServerBg",
                        )
                        Box(
                            Modifier.height(44.dp)
                                .mizukiPressFeedback(serverInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = serverReduceMotion)
                                .squircleBackground(color = serverBg, cornerRadius = 12.dp)
                                .squircleClip(cornerRadius = 12.dp)
                                .tvFocusableClick(
                                    shape = InfoSquircleShape(12.dp),
                                    interactionSource = serverInteraction,
                                    onClick = { selectedServer = server.id },
                                ).padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                server.displayName,
                                color = if (active) MizukiInfoTokens.AmberLight else AppColors.text,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .height(50.dp)
                        .tvFocusableClick(
                            shape = InfoSquircleShape(12.dp),
                            onClick = { focusManager.safeClearFocus(force = true); onDismiss() },
                        )
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Cancel", color = AppColors.text, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .squircleBackground(
                            color = if (selectedEpisodes.isNotEmpty()) AppColors.text else AppColors.text.copy(alpha = 0.2f),
                            cornerRadius = 999.dp,
                        )
                        .squircleClip(cornerRadius = 999.dp)
                        .tvFocusableClick(
                            enabled = selectedEpisodes.isNotEmpty(),
                            shape = InfoSquircleShape(999.dp),
                            onClick = { onConfirm(selectedEpisodes, selectedServer, preferDub) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (selectedEpisodes.isEmpty()) "Select episodes" else "Download ${selectedEpisodes.size} episodes",
                        color = if (selectedEpisodes.isNotEmpty()) AppColors.background else AppColors.text.copy(alpha = 0.4f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun ExtensionMappingChip(
    status: ExtensionMappingStatus,
    mappedTitle: String?,
    onClick: () -> Unit,
) {
    if (status == ExtensionMappingStatus.Idle) return
    val label = when (status) {
        ExtensionMappingStatus.Searching -> "Extension: Searching…"
        ExtensionMappingStatus.Mapped -> "Extension: Found — ${mappedTitle.orEmpty()}"
        ExtensionMappingStatus.Failed -> "Extension: No match found — tap to retry"
        ExtensionMappingStatus.NeedsPick -> "Extension: Pick correct title"
        ExtensionMappingStatus.Idle -> return
    }
    Box(
        modifier = Modifier
            .wrapContentWidth()
            .squircleClip(cornerRadius = 999.dp)
            .background(AppColors.surface)
            .tvFocusableClick(shape = InfoSquircleShape(999.dp), onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = 14.dp, vertical = 7.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                Modifier.size(6.dp).clip(CircleShape)
                    .background(if (status == ExtensionMappingStatus.Mapped) MizukiInfoTokens.Amber else MizukiInfoTokens.Secondary),
            )
            Text(label, color = MizukiInfoTokens.Secondary, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ProgressBadge(text: String) {
    Box(
        modifier = Modifier
            .squircleClip(cornerRadius = 999.dp)
            .background(AppColors.surfaceVariant)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(
            text = text,
            color = AppColors.text,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun watchedProgressSummary(anime: AnimeDetails): String? {
    val progress = anime.watchProgress ?: return null
    val episode = progress.episode ?: return null
    if (episode <= 0) return null
    val currentTime = progress.currentTime
    val fullyWatchedUntil = (episode - 1).coerceAtLeast(0)
    val fullyWatchedPart = if (fullyWatchedUntil > 0) "Watched EP 1-$fullyWatchedUntil" else null
    val currentPart = if ((currentTime ?: 0.0) > 0.0) {
        "Now at EP $episode • ${formatProgressTime(currentTime ?: 0.0)}"
    } else {
        "Last opened EP $episode"
    }
    return listOfNotNull(fullyWatchedPart, currentPart).joinToString("\n").ifBlank { null }
}

private fun formatProgressTime(seconds: Double): String {
    val total = seconds.toInt().coerceAtLeast(0)
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) {
        "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
    } else {
        "${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
    }
}

/** Mix of minutes vs seconds across API fields — keep download size estimate in the right ballpark. */
private fun estimateDownloadDurationSeconds(ep: EpisodeItem?, animeFallbackMinutes: Int?): Long {
    fun coerceToSeconds(raw: Int): Long {
        val v = raw.toLong().coerceAtLeast(1)
        return if (v > 500) v else v * 60L
    }
    ep?.duration?.takeIf { it > 0 }?.let { return coerceToSeconds(it) }
    animeFallbackMinutes?.takeIf { it > 0 }?.let { return coerceToSeconds(it) }
    return 24L * 60L
}

@Composable
private fun FullScreenImagePreview(
    imageUrl: String,
    animeTitle: String,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var isSaving by remember { mutableStateOf(false) }
    var saveMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .tvFocusableClick(shape = InfoSquircleShape(0.dp), onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = "Full screen poster",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )

        // Top close button
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .size(44.dp)
                .squircleBackground(color = Color.Black.copy(alpha = 0.5f), cornerRadius = 14.dp)
                .squircleClip(cornerRadius = 14.dp)
                .tvFocusableClick(shape = InfoSquircleShape(14.dp), onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Lucide.X,
                contentDescription = "Close",
                tint = Color.White,
            )
        }

        // Bottom save button
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 32.dp)
                .squircleClip(cornerRadius = 12.dp)
                .background(Color.Black.copy(alpha = 0.6f))
                .tvFocusableClick(
                    enabled = !isSaving,
                    shape = InfoSquircleShape(12.dp),
                    onClick = {
                    scope.launch {
                        isSaving = true
                        saveMessage = null
                        try {
                            val response = com.r3ap3redit.anisurgex.AppComponent.httpClient.get(imageUrl)
                            val bytes = response.body<ByteArray>()
                            val safeName = animeTitle.take(50)
                                .replace(Regex("[^a-zA-Z0-9 ]"), "")
                                .trim()
                                .ifBlank { "anime" }
                            val fileName =
                                "$safeName - ${kotlin.time.Clock.System.now().toEpochMilliseconds()}.jpg"
                            val dir = com.r3ap3redit.anisurgex.utils.getDownloadsDirectory()
                            val imagesDir = "$dir/Images"
                            com.r3ap3redit.anisurgex.platform.KmpFileSystem.createDirectories(imagesDir)
                            com.r3ap3redit.anisurgex.platform.KmpFileSystem.write(
                                "$imagesDir/$fileName",
                                bytes
                            )
                            saveMessage = "Saved to $imagesDir"
                        } catch (e: Exception) {
                            e.printStackTrace()
                            saveMessage = "Failed to save image"
                        } finally {
                            isSaving = false
                        }
                    }
                    },
                )
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(
                    Lucide.Download,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (saveMessage != null) saveMessage!! else "Save Image",
                color = Color.White,
                fontSize = 14.sp,
            )
        }
    }
}

private data class InfoSquircleShape(val cornerRadius: androidx.compose.ui.unit.Dp) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val radius = with(density) { cornerRadius.toPx() }
            .coerceAtMost(minOf(size.width, size.height) / 2f)
        val path = Path().apply {
            addSquircleRect(
                width = size.width,
                height = size.height,
                cornerRadius = radius,
                extension = SquircleDefaults.Extension,
                squircleEnabled = true,
            )
        }
        return Outline.Generic(path)
    }
}
