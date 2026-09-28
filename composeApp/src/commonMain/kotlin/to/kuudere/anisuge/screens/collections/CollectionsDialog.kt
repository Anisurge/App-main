package com.r3ap3redit.anisurgex.screens.collections

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import androidx.compose.ui.unit.dp
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.*
import com.r3ap3redit.anisurgex.data.services.ViewingFeaturesService
import com.r3ap3redit.anisurgex.data.services.ViewingProfileContext
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.theme.AppColors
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
            title = { Text(strings.collectionDeleteTitle) },
            text = { Text(strings.collectionDeleteConfirmation(selected.name)) },
            confirmButton = { TextButton(onClick = {
                confirmDelete = false
                mutate { service.deleteCollection(selected.id, expected).onSuccess { selectedId = null } }
            }) { Text(strings.delete) } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(strings.cancel) } },
        )
        return
    }
    if (confirmShare && selected != null) {
        AlertDialog(
            onDismissRequest = { confirmShare = false },
            title = { Text(strings.shareCollectionTitle) },
            text = { Text(strings.shareCollectionDescription) },
            confirmButton = { TextButton(onClick = {
                confirmShare = false
                mutate { service.shareCollection(selected.id, expected).onSuccess { notice = strings.sharedCollection } }
            }) { Text(strings.createShareLink) } },
            dismissButton = { TextButton(onClick = { confirmShare = false }) { Text(strings.cancel) } },
        )
        return
    }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(if (editing) strings.editCollection else selected?.name ?: strings.collections) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 620.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                error?.let { Text(it, color = AppColors.accent); TextButton(onClick = { scope.launch { reload() } }) { Text(strings.retry) } }
                notice?.let { Text(it, color = AppColors.accent) }
                when {
                    editing -> {
                        OutlinedTextField(name, { name = it.take(80) }, label = { Text(strings.collectionName) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(description, { description = it.take(1000) }, label = { Text(strings.collectionDescription) }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(cover, { cover = it.take(2000) }, label = { Text(strings.collectionCover) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Text(strings.collectionCoverHint, color = AppColors.textMuted)
                        OutlinedTextField(tags, { tags = it.take(600) }, label = { Text(strings.collectionTags) }, modifier = Modifier.fillMaxWidth())
                        Text(strings.collectionTagsHint, color = AppColors.textMuted)
                    }
                    selected == null -> {
                        Text(strings.collectionsDescription, color = AppColors.textMuted)
                        if (initialAnime != null) Text(strings.addTitleToCollection(initialAnime.displayTitle))
                        if (collections.isEmpty() && !busy) Text(strings.collectionEmptyDescription)
                        collections.forEach { collection ->
                            OutlinedButton(onClick = { selectedId = collection.id; adding = initialAnime != null }, modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.fillMaxWidth()) {
                                    Text(collection.name, fontWeight = FontWeight.Bold)
                                    Text(strings.collectionItemCount(collection.items.size))
                                    if (collection.tags.isNotEmpty()) Text(collection.tags.joinToString(" · "))
                                }
                            }
                        }
                        Button(onClick = { edit(null) }, enabled = !busy) { Text(strings.newCollection) }
                    }
                    adding -> {
                        OutlinedTextField(query, { query = it }, label = { Text(strings.searchCollectionCandidates) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(itemTags, { itemTags = it.take(600) }, label = { Text(strings.collectionItemTags) }, modifier = Modifier.fillMaxWidth())
                        val visible = candidates.filter { it.displayTitle.contains(query, true) || it.activeSlug.contains(query, true) }
                        if (visible.isEmpty()) Text(strings.noCollectionCandidates)
                        visible.take(100).forEach { anime ->
                            val added = selected.items.any { it.animeId == anime.activeSlug }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(anime.displayTitle, Modifier.weight(1f))
                                TextButton(onClick = { mutate {
                                    service.addCollectionItem(selected.id, CollectionItemRequest(
                                        animeId = anime.activeSlug, title = anime.displayTitle,
                                        poster = anime.imageUrl.takeIf { it.startsWith("https://") || it.startsWith("http://") },
                                        anilistId = anime.anilistId, malId = anime.malId, tags = parseCollectionTags(itemTags),
                                    ), expected)
                                } }, enabled = !busy && !added) { Text(if (added) strings.added else strings.add) }
                            }
                        }
                    }
                    else -> {
                        val coverImage = selected.coverUrl ?: selected.items.firstOrNull()?.poster
                        if (coverImage != null) AsyncImage(
                            model = coverImage,
                            contentDescription = selected.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(140.dp),
                        )
                        if (selected.description.isNotBlank()) Text(selected.description)
                        if (selected.tags.isNotEmpty()) Text(selected.tags.joinToString(" · "), color = AppColors.textMuted)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TextButton(onClick = { adding = true }) { Text(strings.addAnime) }
                            TextButton(onClick = { edit(selected) }) { Text(strings.edit) }
                            TextButton(onClick = { confirmDelete = true }) { Text(strings.delete) }
                        }
                        if (selected.items.isEmpty()) Text(strings.collectionItemsEmpty)
                        selected.items.sortedBy { it.position }.forEachIndexed { index, item ->
                            Surface(tonalElevation = 2.dp, shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)) {
                                Column(Modifier.fillMaxWidth().padding(10.dp)) {
                                    Text(item.title, Modifier.clickable { onAnimeClick(item.animeId) }, fontWeight = FontWeight.SemiBold)
                                    if (item.tags.isNotEmpty()) Text(item.tags.joinToString(" · "), color = AppColors.textMuted)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(onClick = { mutate {
                                            val ids = selected.items.sortedBy { it.position }.map { it.animeId }.toMutableList()
                                            ids.add(index - 1, ids.removeAt(index))
                                            service.reorderCollection(selected.id, ids, selected.revision, expected)
                                        } }, enabled = !busy && index > 0) { Text(strings.moveUp) }
                                        TextButton(onClick = { mutate {
                                            val ids = selected.items.sortedBy { it.position }.map { it.animeId }.toMutableList()
                                            ids.add(index + 1, ids.removeAt(index))
                                            service.reorderCollection(selected.id, ids, selected.revision, expected)
                                        } }, enabled = !busy && index < selected.items.lastIndex) { Text(strings.moveDown) }
                                        TextButton(onClick = { mutate { service.removeCollectionItem(selected.id, item.animeId, expected) } }, enabled = !busy) { Text(strings.remove) }
                                    }
                                }
                            }
                        }
                        HorizontalDivider()
                        Text(if (selected.shareUrl == null) strings.privateCollection else strings.sharedCollection)
                        if (selected.shareUrl != null) {
                            TextButton(onClick = {
                                runCatching { clipboard.setText(AnnotatedString(selected.shareUrl)) }
                                    .onSuccess { notice = strings.shareLinkCopied }.onFailure { error = strings.clipboardFailed }
                            }) { Text(strings.copyShareLink) }
                            TextButton(onClick = { mutate { service.revokeCollectionShare(selected.id, expected) } }, enabled = !busy) { Text(strings.revokeShareLink) }
                        } else if (expected?.isChild != true) {
                            TextButton(onClick = { confirmShare = true }, enabled = !busy) { Text(strings.createShareLink) }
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
            }, enabled = !busy) { Text(strings.save) }
            else TextButton(onClick = onDismiss, enabled = !busy) { Text(strings.close) }
        },
        dismissButton = {
            if (editing || selectedId != null) TextButton(onClick = {
                when { editing -> editing = false; adding -> adding = false; else -> selectedId = null }
                error = null
                notice = null
            }, enabled = !busy) { Text(strings.back) }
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
