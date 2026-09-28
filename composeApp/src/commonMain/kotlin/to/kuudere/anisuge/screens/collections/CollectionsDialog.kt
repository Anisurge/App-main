package com.r3ap3redit.anisurgex.screens.collections

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.AsyncImage
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.*
import com.r3ap3redit.anisurgex.data.services.ViewingFeaturesService
import com.r3ap3redit.anisurgex.data.services.ViewingProfileContext
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.screens.watch.mizukiGlass
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.theme.MizukiUi
import kotlinx.coroutines.launch

@Composable
fun CollectionsDialog(
    onDismiss: () -> Unit,
    onAnimeClick: (String) -> Unit,
    initialAnime: AnimeItem? = null,
    suggestedAnime: List<AnimeItem> = emptyList(),
    service: ViewingFeaturesService = AppComponent.viewingFeaturesService,
) {
    val strings = LocalAppStrings.current.viewing
    val context by ViewingProfileContext.state.collectAsState()
    val expected = remember(context.generation) { ViewingProfileContext.snapshotExpectation() }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var collections by remember(context.generation) { mutableStateOf(emptyList<AnimeCollection>()) }
    var candidates by remember(context.generation) { mutableStateOf(suggestedAnime) }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var cover by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("") }
    var itemTags by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var adding by remember { mutableStateOf(initialAnime != null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    var confirmShare by remember { mutableStateOf(false) }
    val selected = collections.firstOrNull { it.id == selectedId }

    suspend fun reload() {
        val result = service.getCollections(expected)
        if (expected == null || !ViewingProfileContext.isCurrent(expected)) return
        result.onSuccess { collections = it }.onFailure { error = it.message ?: strings.collectionLoadFailed }
    }
    fun mutate(operation: suspend () -> Result<*>) {
        if (busy || expected == null) return
        busy = true
        error = null
        scope.launch {
            try {
                operation().onFailure { error = it.message ?: strings.collectionSaveFailed }
                if (ViewingProfileContext.isCurrent(expected)) reload()
            } finally { busy = false }
        }
    }
    fun edit(collection: AnimeCollection?) {
        editing = true
        editingId = collection?.id
        name = collection?.name.orEmpty()
        description = collection?.description.orEmpty()
        cover = collection?.coverUrl.orEmpty()
        tags = collection?.tags?.joinToString(", ").orEmpty()
        error = null
    }
    LaunchedEffect(expected) {
        if (expected == null) { onDismiss(); return@LaunchedEffect }
        busy = true
        try {
            reload()
            val library = mutableListOf<AnimeItem>()
            var offset = 0
            while (ViewingProfileContext.isCurrent(expected)) {
                val page = AppComponent.watchlistService.getWatchlist(limit = 100, offset = offset, expected = expected) ?: break
                library += page.entries.map { entry -> entry.anime.copy(animeId = entry.effectiveAnimeId) }
                offset += page.entries.size
                if (page.entries.isEmpty() || offset >= page.total) break
            }
            if (ViewingProfileContext.isCurrent(expected)) candidates = (suggestedAnime + listOfNotNull(initialAnime) + library).distinctBy { it.activeSlug }
        } finally { busy = false }
    }

    if (confirmDelete && selected != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = AppColors.surface,
            shape = MizukiUi.CornerContainer,
            title = { Text(strings.collectionDeleteTitle, color = MizukiUi.LabelPrimary, fontWeight = FontWeight.ExtraBold) },
            text = { Text(strings.collectionDeleteConfirmation(selected.name), color = MizukiUi.LabelSecondary, fontSize = 13.sp) },
            confirmButton = { TextButton(onClick = {
                confirmDelete = false
                mutate { service.deleteCollection(selected.id, expected).onSuccess { selectedId = null } }
            }) { Text(strings.delete, color = MizukiUi.Red, fontWeight = FontWeight.SemiBold) } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(strings.cancel, color = MizukiUi.LabelSecondary) } },
        )
        return
    }
    if (confirmShare && selected != null) {
        AlertDialog(
            onDismissRequest = { confirmShare = false },
            containerColor = AppColors.surface,
            shape = MizukiUi.CornerContainer,
            title = { Text(strings.shareCollectionTitle, color = MizukiUi.LabelPrimary, fontWeight = FontWeight.ExtraBold) },
            text = { Text(strings.shareCollectionDescription, color = MizukiUi.LabelSecondary, fontSize = 13.sp) },
            confirmButton = { TextButton(onClick = {
                confirmShare = false
                mutate { service.shareCollection(selected.id, expected).onSuccess { notice = strings.sharedCollection } }
            }) { Text(strings.createShareLink, color = MizukiUi.Blue, fontWeight = FontWeight.SemiBold) } },
            dismissButton = { TextButton(onClick = { confirmShare = false }) { Text(strings.cancel, color = MizukiUi.LabelSecondary) } },
        )
        return
    }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        containerColor = AppColors.surface,
        shape = MizukiUi.CornerContainer,
        title = {
            Text(
                if (editing) strings.editCollection else selected?.name ?: strings.collections,
                color = MizukiUi.LabelPrimary,
                fontWeight = FontWeight.ExtraBold,
            )
        },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 620.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (busy) LinearProgressIndicator(
                    Modifier.fillMaxWidth(),
                    color = MizukiUi.Blue,
                    trackColor = MizukiUi.SurfaceInteractive,
                )
                error?.let {
                    Text(it, color = MizukiUi.Red, fontSize = 13.sp)
                    TextButton(onClick = { scope.launch { reload() } }) { Text(strings.retry, color = MizukiUi.Blue, fontWeight = FontWeight.SemiBold) }
                }
                notice?.let { Text(it, color = MizukiUi.Green, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                when {
                    editing -> {
                        OutlinedTextField(name, { name = it.take(80) }, label = { Text(strings.collectionName) }, singleLine = true, shape = MizukiUi.CornerInput, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(description, { description = it.take(1000) }, label = { Text(strings.collectionDescription) }, shape = MizukiUi.CornerInput, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(cover, { cover = it.take(2000) }, label = { Text(strings.collectionCover) }, singleLine = true, shape = MizukiUi.CornerInput, modifier = Modifier.fillMaxWidth())
                        Text(strings.collectionCoverHint, color = MizukiUi.LabelTertiary, fontSize = 12.sp)
                        OutlinedTextField(tags, { tags = it.take(600) }, label = { Text(strings.collectionTags) }, shape = MizukiUi.CornerInput, modifier = Modifier.fillMaxWidth())
                        Text(strings.collectionTagsHint, color = MizukiUi.LabelTertiary, fontSize = 12.sp)
                    }
                    selected == null -> {
                        Text(strings.collectionsDescription, color = MizukiUi.LabelSecondary, fontSize = 13.sp)
                        if (initialAnime != null) Text(strings.addTitleToCollection(initialAnime.displayTitle), color = MizukiUi.LabelPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        if (collections.isEmpty() && !busy) Text(strings.collectionEmptyDescription, color = MizukiUi.LabelSecondary, fontSize = 13.sp)
                        collections.forEach { collection ->
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .mizukiGlass(shape = MizukiUi.CornerCard)
                                    .clickable(enabled = !busy) { selectedId = collection.id; adding = initialAnime != null }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(collection.name, color = MizukiUi.LabelPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(strings.collectionItemCount(collection.items.size), color = MizukiUi.LabelSecondary, fontSize = 12.sp)
                                if (collection.tags.isNotEmpty()) Text(collection.tags.joinToString(" · "), color = MizukiUi.LabelTertiary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Button(
                            onClick = { edit(null) },
                            enabled = !busy,
                            shape = MizukiUi.CornerPill,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MizukiUi.Blue,
                                contentColor = AppColors.onAccent,
                            ),
                        ) { Text(strings.newCollection, fontWeight = FontWeight.SemiBold) }
                    }
                    adding -> {
                        OutlinedTextField(query, { query = it }, label = { Text(strings.searchCollectionCandidates) }, singleLine = true, shape = MizukiUi.CornerInput, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(itemTags, { itemTags = it.take(600) }, label = { Text(strings.collectionItemTags) }, shape = MizukiUi.CornerInput, modifier = Modifier.fillMaxWidth())
                        val visible = candidates.filter { it.displayTitle.contains(query, true) || it.activeSlug.contains(query, true) }
                        if (visible.isEmpty()) Text(strings.noCollectionCandidates, color = MizukiUi.LabelSecondary, fontSize = 13.sp)
                        visible.take(100).forEach { anime ->
                            val added = selected.items.any { it.animeId == anime.activeSlug }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(anime.displayTitle, Modifier.weight(1f), color = MizukiUi.LabelPrimary, fontSize = 13.sp)
                                TextButton(onClick = { mutate {
                                    service.addCollectionItem(selected.id, CollectionItemRequest(
                                        animeId = anime.activeSlug, title = anime.displayTitle,
                                        poster = anime.imageUrl.takeIf { it.startsWith("https://") || it.startsWith("http://") },
                                        anilistId = anime.anilistId, malId = anime.malId, tags = parseCollectionTags(itemTags),
                                    ), expected)
                                } }, enabled = !busy && !added) { Text(if (added) strings.added else strings.add, color = if (added) MizukiUi.Green else MizukiUi.Blue, fontWeight = FontWeight.SemiBold) }
                            }
                        }
                    }
                    else -> {
                        val coverImage = selected.coverUrl ?: selected.items.firstOrNull()?.poster
                        if (coverImage != null) AsyncImage(
                            model = coverImage,
                            contentDescription = selected.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(140.dp).clip(MizukiUi.CornerCard),
                        )
                        if (selected.description.isNotBlank()) Text(selected.description, color = MizukiUi.LabelSecondary, fontSize = 13.sp)
                        if (selected.tags.isNotEmpty()) Text(selected.tags.joinToString(" · "), color = MizukiUi.LabelTertiary, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TextButton(onClick = { adding = true }) { Text(strings.addAnime, color = MizukiUi.Blue, fontWeight = FontWeight.SemiBold) }
                            TextButton(onClick = { edit(selected) }) { Text(strings.edit, color = MizukiUi.Blue, fontWeight = FontWeight.SemiBold) }
                            TextButton(onClick = { confirmDelete = true }) { Text(strings.delete, color = MizukiUi.Red, fontWeight = FontWeight.SemiBold) }
                        }
                        if (selected.items.isEmpty()) Text(strings.collectionItemsEmpty, color = MizukiUi.LabelSecondary, fontSize = 13.sp)
                        selected.items.sortedBy { it.position }.forEachIndexed { index, item ->
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .mizukiGlass(shape = MizukiUi.CornerCard)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    item.title,
                                    Modifier.clickable { onAnimeClick(item.animeId) },
                                    color = MizukiUi.LabelPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                )
                                if (item.tags.isNotEmpty()) Text(item.tags.joinToString(" · "), color = MizukiUi.LabelTertiary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(onClick = { mutate {
                                        val ids = selected.items.sortedBy { it.position }.map { it.animeId }.toMutableList()
                                        ids.add(index - 1, ids.removeAt(index))
                                        service.reorderCollection(selected.id, ids, selected.revision, expected)
                                    } }, enabled = !busy && index > 0) { Text(strings.moveUp, color = MizukiUi.LabelSecondary) }
                                    TextButton(onClick = { mutate {
                                        val ids = selected.items.sortedBy { it.position }.map { it.animeId }.toMutableList()
                                        ids.add(index + 1, ids.removeAt(index))
                                        service.reorderCollection(selected.id, ids, selected.revision, expected)
                                    } }, enabled = !busy && index < selected.items.lastIndex) { Text(strings.moveDown, color = MizukiUi.LabelSecondary) }
                                    TextButton(onClick = { mutate { service.removeCollectionItem(selected.id, item.animeId, expected) } }, enabled = !busy) { Text(strings.remove, color = MizukiUi.Red) }
                                }
                            }
                        }
                        HorizontalDivider(color = MizukiUi.Separator)
                        Text(
                            if (selected.shareUrl == null) strings.privateCollection else strings.sharedCollection,
                            color = MizukiUi.LabelPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                        )
                        if (selected.shareUrl != null) {
                            TextButton(onClick = {
                                runCatching { clipboard.setText(AnnotatedString(selected.shareUrl)) }
                                    .onSuccess { notice = strings.shareLinkCopied }.onFailure { error = strings.clipboardFailed }
                            }) { Text(strings.copyShareLink, color = MizukiUi.Blue, fontWeight = FontWeight.SemiBold) }
                            TextButton(onClick = { mutate { service.revokeCollectionShare(selected.id, expected) } }, enabled = !busy) { Text(strings.revokeShareLink, color = MizukiUi.LabelSecondary) }
                        } else if (expected?.isChild != true) {
                            TextButton(onClick = { confirmShare = true }, enabled = !busy) { Text(strings.createShareLink, color = MizukiUi.Blue, fontWeight = FontWeight.SemiBold) }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (editing) Button(onClick = {
                if (name.isBlank()) { error = strings.collectionNameRequired; return@Button }
                val parsedTags = parseCollectionTags(tags)
                if (parsedTags.size > 20 || parsedTags.any { it.length > 32 }) { error = strings.collectionInvalidTags; return@Button }
                if (cover.isNotBlank() && !validCollectionCover(cover)) { error = strings.collectionInvalidCover; return@Button }
                mutate {
                    val id = editingId
                    val result = if (id == null) service.createCollection(CreateCollectionRequest(name.trim(), description.trim(), cover.trim().ifBlank { null }, parsedTags), expected)
                    else service.updateCollection(id, UpdateCollectionRequest(name.trim(), description.trim(), cover.trim(), parsedTags, collections.firstOrNull { it.id == id }?.revision), expected)
                    result.onSuccess { selectedId = it.id; editing = false }
                }
            }, enabled = !busy, shape = MizukiUi.CornerPill, colors = ButtonDefaults.buttonColors(
                containerColor = MizukiUi.Blue,
                contentColor = AppColors.onAccent,
            )) { Text(strings.save, fontWeight = FontWeight.SemiBold) }
            else TextButton(onClick = onDismiss, enabled = !busy) { Text(strings.close, color = MizukiUi.LabelSecondary) }
        },
        dismissButton = {
            if (editing || selectedId != null) TextButton(onClick = {
                when { editing -> editing = false; adding -> adding = false; else -> selectedId = null }
                error = null
                notice = null
            }, enabled = !busy) { Text(strings.back, color = MizukiUi.LabelSecondary) }
        },
    )
}

internal fun parseCollectionTags(value: String): List<String> = value.split(',').map(String::trim).filter(String::isNotBlank).distinctBy(String::lowercase)
internal fun validCollectionCover(value: String): Boolean = runCatching {
    val url = java.net.URI(value.trim())
    val host = url.host?.lowercase() ?: return@runCatching false
    url.scheme in setOf("http", "https") && url.userInfo == null &&
        host != "localhost" && host != "::1" && !host.startsWith("127.") && !host.startsWith("10.") &&
        !host.startsWith("192.168.") && !host.endsWith(".local") && host.contains('.')
}.getOrDefault(false)
