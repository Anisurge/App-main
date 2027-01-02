package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import com.r3ap3redit.anisurgex.ui.AlertDialog
import com.r3ap3redit.anisurgex.ui.Button
import com.r3ap3redit.anisurgex.ui.ButtonDefaults
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.FilterChip
import com.r3ap3redit.anisurgex.ui.FilterChipDefaults
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.IconButton
import com.r3ap3redit.anisurgex.ui.LinearProgressIndicator
import com.r3ap3redit.anisurgex.ui.OutlinedButton
import com.r3ap3redit.anisurgex.ui.OutlinedTextField
import com.r3ap3redit.anisurgex.ui.OutlinedTextFieldDefaults
import com.r3ap3redit.anisurgex.ui.SnackbarHostState
import com.r3ap3redit.anisurgex.ui.Text
import com.r3ap3redit.anisurgex.ui.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil3.compose.AsyncImage
import com.composables.icons.lucide.ArrowUpDown
import com.composables.icons.lucide.Bug
import com.composables.icons.lucide.Download
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Plus
import com.composables.icons.lucide.Puzzle
import com.composables.icons.lucide.RefreshCw
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.Settings
import com.composables.icons.lucide.Share2
import com.composables.icons.lucide.Trash2
import com.composables.icons.lucide.TriangleAlert
import com.composables.icons.lucide.Wrench
import com.composables.icons.lucide.X
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.ChatExtensionShare
import com.r3ap3redit.anisurgex.data.models.ChatMessageMetadata
import com.r3ap3redit.anisurgex.extensions.CloudflareBypassButton
import com.r3ap3redit.anisurgex.extensions.CloudflareBypassDialog
import com.r3ap3redit.anisurgex.extensions.ExtensionEngine
import com.r3ap3redit.anisurgex.extensions.ExtensionEpisode
import com.r3ap3redit.anisurgex.extensions.ExtensionManager
import com.r3ap3redit.anisurgex.extensions.ExtensionMedia
import com.r3ap3redit.anisurgex.extensions.ExtensionRepository
import com.r3ap3redit.anisurgex.extensions.ExtensionRuntimeState
import com.r3ap3redit.anisurgex.extensions.ExtensionSource
import com.r3ap3redit.anisurgex.extensions.isAnisurgePack
import com.r3ap3redit.anisurgex.extensions.selectableServerId
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.AppToastHost
import com.r3ap3redit.anisurgex.ui.AppToastKind
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.showAppToast
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

private const val DeleteAnimDurationMs = 280L

private fun extensionItemKey(source: ExtensionSource): String = "${source.engine.name}:${source.id}"

@Suppress("DEPRECATION") // Old saved engine rows still need display colors.
private val EngineAccent = mapOf(
    ExtensionEngine.ANISURGE to Color(0xFF7C3AED),
    ExtensionEngine.BUILTIN to Color(0xFF14B8A6),
    // Legacy engines (unsupported) — muted colors if old rows remain in state
    ExtensionEngine.ANIYOMI to Color(0xFF6B7280),
    ExtensionEngine.CLOUDSTREAM to Color(0xFF6B7280),
    ExtensionEngine.MANGAYOMI to Color(0xFF6B7280),
    ExtensionEngine.SORA to Color(0xFF6B7280),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExtensionsSettings(
    modifier: Modifier = Modifier,
    sortDialogVisible: Boolean? = null,
    onSortDialogVisibleChange: ((Boolean) -> Unit)? = null,
    runtimeDialogVisible: Boolean? = null,
    onRuntimeDialogVisibleChange: ((Boolean) -> Unit)? = null,
    repoDialogVisible: Boolean? = null,
    onRepoDialogVisibleChange: ((Boolean) -> Unit)? = null,
    onWatchExtensionEpisode: (sourceId: String, mediaTitle: String, episodeNumber: Int, serverId: String) -> Unit = { _, _, _, _ -> },
    showPageHeader: Boolean = false,
) {
    val manager = AppComponent.extensionManager
    val config by manager.config.collectAsState()
    val available by manager.available.collectAsState()
    val installed by manager.installed.collectAsState()
    val runtime by manager.runtime.state.collectAsState()
    val busy by manager.busy.collectAsState()
    val error by manager.error.collectAsState()
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var localRepoDialog by remember { mutableStateOf(false) }
    var localRuntimeDialog by remember { mutableStateOf(false) }
    var localSortDialog by remember { mutableStateOf(false) }
    var localBypassDialog by remember { mutableStateOf(false) }
    var filterEngine by remember { mutableStateOf<ExtensionEngine?>(null) }
    var filterInstalled by remember { mutableStateOf<Boolean?>(null) }
    var showOnlyNsfw by remember { mutableStateOf(false) }
    var operationError by remember { mutableStateOf<String?>(null) }
    var operationMessage by remember { mutableStateOf<String?>(null) }
    var animatingOutIds by remember { mutableStateOf(setOf<String>()) }
    var isConfirmInstalling by remember { mutableStateOf(false) }
    var browseSourceId by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val onBrowseSource = { src: ExtensionSource -> browseSourceId = src.id }
    val snackbarHostState = remember { SnackbarHostState() }
    val chipScrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        runCatching {
            manager.ensureOfficialAsxRepoSeeded()
            manager.refresh()
        }
    }

    LaunchedEffect(operationMessage) {
        operationMessage?.let {
            snackbarHostState.showAppToast(message = it, kind = AppToastKind.Success)
            operationMessage = null
        }
    }

    LaunchedEffect(operationError) {
        operationError?.let {
            snackbarHostState.showAppToast(message = it, kind = AppToastKind.Error)
            operationError = null
        }
    }

    val pendingShare by AppComponent.pendingExtensionInstall.collectAsState()

    val actualRepoDialog = repoDialogVisible ?: localRepoDialog
    val actualRuntimeDialog = runtimeDialogVisible ?: localRuntimeDialog
    val actualSortDialog = sortDialogVisible ?: localSortDialog
    fun changeRepoDialog(v: Boolean) {
        if (onRepoDialogVisibleChange != null) onRepoDialogVisibleChange(v) else localRepoDialog = v
    }

    fun changeRuntimeDialog(v: Boolean) {
        if (onRuntimeDialogVisibleChange != null) onRuntimeDialogVisibleChange(v) else localRuntimeDialog = v
    }

    fun changeSortDialog(v: Boolean) {
        if (onSortDialogVisibleChange != null) onSortDialogVisibleChange(v) else localSortDialog = v
    }

    fun guarded(action: suspend () -> Unit) {
        scope.launch {
            operationError = null
            operationMessage = null
            runCatching { action() }.onFailure { e ->
                val cause = generateSequence(e) { it.cause }.last()
                operationError = cause.message?.takeIf { it.isNotBlank() }
                    ?: cause::class.simpleName ?: "Extension operation failed"
            }
        }
    }

    fun shareExtensionSourceToChat(source: ExtensionSource) {
        scope.launch {
            operationError = null
            operationMessage = null
            runCatching {
                val meta = ChatMessageMetadata(
                    kind = "extension",
                    extension = ChatExtensionShare(
                        type = "source",
                        url = source.downloadUrl.orEmpty(),
                        name = source.name,
                        engine = source.engine.name,
                        iconUrl = source.iconUrl,
                        version = source.version,
                        repoUrl = source.repositoryUrl.takeIf { it.isNotBlank() },
                    ),
                )
                val body = "Shared extension: ${source.name}\n${source.downloadUrl ?: ""}"
                val res = AppComponent.chatService.postMessage(body = body, metadata = meta)
                if (res.isSuccess) {
                    operationMessage = "Shared ${source.name} to global chat"
                } else {
                    operationError = res.exceptionOrNull()?.message ?: "Failed to share"
                }
            }.onFailure { e ->
                val cause = generateSequence(e) { it.cause }.last()
                operationError = cause.message?.takeIf { it.isNotBlank() } ?: "Share failed"
            }
        }
    }

    fun uninstallWithAnimation(source: ExtensionSource) {
        val key = extensionItemKey(source)
        scope.launch {
            operationError = null
            operationMessage = null
            animatingOutIds = animatingOutIds + key
            delay(DeleteAnimDurationMs)
            runCatching { manager.uninstall(source) }.onFailure { e ->
                val cause = generateSequence(e) { it.cause }.last()
                operationError = cause.message?.takeIf { it.isNotBlank() }
                    ?: cause::class.simpleName ?: "Uninstall failed"
            }
            animatingOutIds = animatingOutIds - key
        }
    }

    if (actualRepoDialog) {
        RepoManagementDialog(
            config = config.repositories,
            runtimeState = runtime,
            manager = manager,
            onDismiss = { changeRepoDialog(false) },
            onRemoveRepo = { repo -> runCatching { manager.removeRepository(repo) } },
            onInstallRuntime = { guarded { manager.runtime.install(force = runtime.installed) } },
            onRemoveRuntime = { guarded { manager.runtime.remove() } },
        )
    }

    if (actualRuntimeDialog) {
        RuntimeStatusDialog(
            state = runtime,
            onDismiss = { changeRuntimeDialog(false) },
            onInstall = { guarded { manager.runtime.install(force = runtime.installed) } },
            onRemove = { guarded { manager.runtime.remove() } },
            onBypass = { localBypassDialog = true },
            logs = if (runtime.ready) manager.runtime.logs() else emptyList(),
        )
    }

    if (localBypassDialog) {
        CloudflareBypassDialog(
            onDismiss = { localBypassDialog = false },
            onBypass = { url ->
                localBypassDialog = false
                guarded { manager.runtime.openCloudflareBypass(url) }
            },
        )
    }

    if (actualSortDialog) {
        SortFilterDialog(
            currentEngine = filterEngine,
            currentInstalled = filterInstalled,
            showNsfw = showOnlyNsfw,
            onDismiss = { changeSortDialog(false) },
            onApply = { engine, installedFilter, nsfw ->
                filterEngine = engine
                filterInstalled = installedFilter
                showOnlyNsfw = nsfw
                changeSortDialog(false)
            },
        )
    }

    Column(modifier = modifier.fillMaxWidth().fillMaxHeight()) {
        if (showPageHeader) {
            SettingsPageHeader(
                title = "Extensions",
                subtitle = "Anisurge .asx packs only (official + community)",
                icon = Lucide.Puzzle,
                iconColor = AppColors.accent,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Official and community packs",
                color = AppColors.textMuted,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f),
            )
            ExtensionToolbarButton(
                icon = Lucide.ArrowUpDown,
                contentDescription = "Sort & Filter",
                onClick = { changeSortDialog(true) },
            )
            ExtensionToolbarButton(
                icon = Lucide.RefreshCw,
                contentDescription = "Refresh",
                onClick = { guarded { manager.refresh() } },
            )
            ExtensionToolbarButton(
                icon = Lucide.Wrench,
                contentDescription = "Runtime",
                onClick = { changeRuntimeDialog(true) },
            )
            ExtensionToolbarButton(
                icon = Lucide.Settings,
                contentDescription = "Repositories",
                highlighted = true,
                onClick = { changeRepoDialog(true) },
            )
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 4.dp),
            placeholder = { Text("Search extensions", color = AppColors.textMuted, fontSize = 13.sp) },
            singleLine = true,
            leadingIcon = { Icon(Lucide.Search, null, tint = AppColors.textMuted, modifier = Modifier.size(18.dp)) },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(onClick = { query = "" }, modifier = Modifier.size(44.dp)) {
                        Icon(Lucide.X, "Clear", tint = AppColors.textMuted, modifier = Modifier.size(18.dp))
                    }
                }
            } else null,
            shape = SettingsPillShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AppColors.accent.copy(alpha = 0.6f),
                unfocusedBorderColor = Color.Transparent,
                cursorColor = AppColors.accent,
                focusedTextColor = AppColors.text,
                unfocusedTextColor = AppColors.text,
                focusedPlaceholderColor = AppColors.textMuted,
                unfocusedPlaceholderColor = AppColors.textMuted,
                focusedContainerColor = AppColors.surfaceVariant,
                unfocusedContainerColor = AppColors.surface,
            ),
        )
        Spacer(Modifier.height(10.dp))

        val filtered = available.filter { source ->
            val matchesQuery = query.isBlank() || source.name.contains(query, ignoreCase = true) ||
                source.language.contains(query, ignoreCase = true) ||
                source.engine.displayName.contains(query, ignoreCase = true)
            val matchesEngine = filterEngine == null || source.engine == filterEngine
            val matchesInstalled = filterInstalled == null || source.installed == filterInstalled
            val matchesNsfw = !showOnlyNsfw || source.isNsfw
            matchesQuery && matchesEngine && matchesInstalled && matchesNsfw
        }
        val installedItems = filtered.filter { it.installed }.sortedBy { it.name.lowercase() }
        val availableItems = filtered.filter { !it.installed }.sortedBy { it.name.lowercase() }
        val updateCount = installedItems.count { it.hasUpdate }

        if (busy && installedItems.isEmpty() && availableItems.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppColors.accent)
            }
        } else if (installedItems.isEmpty() && availableItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsCardEntrance(0)
                    .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
                    .squircleClip(cornerRadius = MizukiShape.CardRadius)
                    .padding(vertical = 44.dp, horizontal = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Lucide.Puzzle, null, tint = AppColors.textMuted, modifier = Modifier.size(44.dp))
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (config.repositories.isEmpty()) "Add a repository to discover extensions."
                        else "No extensions found.",
                        color = AppColors.textMuted,
                    )
                    Spacer(Modifier.height(16.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = {
                                guarded {
                                    manager.ensureOfficialAsxRepoSeeded()
                                    manager.refresh()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.accent,
                                contentColor = AppColors.onAccent,
                            ),
                            shape = SettingsButtonShape,
                        ) {
                            Icon(Lucide.Download, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Load Official Repo", fontSize = 13.sp)
                        }
                        OutlinedButton(
                            onClick = { changeRepoDialog(true) },
                            shape = SettingsButtonShape,
                        ) {
                            Icon(Lucide.Plus, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Manage Repos", fontSize = 13.sp)
                        }
                    }
                }
            }
        } else {
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val columns = if (maxWidth >= 720.dp) 2 else 1
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = settingsBottomClearance()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (updateCount > 0) {
                        item(key = "updates_banner") {
                            UpdatesAvailableBanner(
                                count = updateCount,
                                isBusy = busy,
                                onUpdateAll = {
                                    guarded {
                                        val count = manager.updateAllAvailable()
                                        operationMessage = if (count > 0) {
                                            "Updated $count extension${if (count == 1) "" else "s"}"
                                        } else {
                                            "No updates available"
                                        }
                                    }
                                },
                            )
                        }
                    }
                    if (installedItems.isNotEmpty()) {
                        item(key = "header_installed") {
                            ExtensionSectionHeader(
                                title = "Installed",
                                count = installedItems.size,
                            )
                        }
                        extensionListItems(
                            items = installedItems,
                            columns = columns,
                            animatingOutIds = animatingOutIds,
                            busy = busy,
                            chipScrollState = chipScrollState,
                            onInstall = { source -> guarded { manager.install(source) } },
                            onUpdate = { source ->
                                guarded {
                                    manager.update(source)
                                    operationMessage = "Updated ${source.name}"
                                }
                            },
                            onUninstall = ::uninstallWithAnimation,
                            onRepair = { source ->
                                guarded { operationMessage = manager.repairSource(source) }
                            },
                            onShare = { source -> shareExtensionSourceToChat(source) },
                            onBrowse = onBrowseSource,
                        )
                    }
                    if (availableItems.isNotEmpty()) {
                        item(key = "header_available") {
                            ExtensionSectionHeader(
                                title = "Not installed",
                                count = availableItems.size,
                            )
                        }
                        extensionListItems(
                            items = availableItems,
                            columns = columns,
                            animatingOutIds = animatingOutIds,
                            busy = busy,
                            chipScrollState = chipScrollState,
                            onInstall = { source -> guarded { manager.install(source) } },
                            onUpdate = { _ -> },
                            onUninstall = ::uninstallWithAnimation,
                            onRepair = { _ -> },
                            onShare = { source -> shareExtensionSourceToChat(source) },
                            onBrowse = onBrowseSource,
                        )
                    }
                }
                AppToastHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp),
                )
            }
        }
    }

    pendingShare?.let { share ->
        ExtensionInstallConfirmDialog(
            share = share,
            isInstalling = isConfirmInstalling,
            onDismiss = {
                if (!isConfirmInstalling) AppComponent.clearPendingExtensionInstall()
            },
            onConfirm = {
                isConfirmInstalling = true
                scope.launch {
                    operationError = null
                    operationMessage = null
                    runCatching {
                        if (share.type.equals("repo", ignoreCase = true)) {
                            manager.addRepositoryAutoDetect(share.url)
                            operationMessage = "Added repository \"${share.name}\""
                        } else {
                            if (!share.repoUrl.isNullOrBlank()) {
                                runCatching { manager.addRepositoryAutoDetect(share.repoUrl) }
                            }
                            @Suppress("DEPRECATION") // Preserve the legacy share fallback.
                            val engine = ExtensionEngine.entries.firstOrNull {
                                it.name.equals(share.engine, ignoreCase = true)
                            } ?: ExtensionEngine.ANIYOMI
                            val tempSource = ExtensionSource(
                                id = share.name,
                                name = share.name,
                                engine = engine,
                                downloadUrl = share.url,
                                repositoryUrl = share.repoUrl ?: "",
                                version = share.version ?: "",
                                iconUrl = share.iconUrl,
                                installed = false,
                                latestVersion = share.version ?: "",
                            )
                            manager.install(tempSource)
                            operationMessage = "Installed ${share.name}"
                        }
                        runCatching { manager.refresh() }
                    }.onFailure { e ->
                        val cause = generateSequence(e) { it.cause }.last()
                        operationError = cause.message?.takeIf { it.isNotBlank() } ?: "Failed to install"
                    }
                    isConfirmInstalling = false
                    AppComponent.clearPendingExtensionInstall()
                }
            },
        )
    }

    if (browseSourceId != null) {
        Dialog(onDismissRequest = { browseSourceId = null }) {
            val extManager = AppComponent.extensionManager
            var q by remember { mutableStateOf("") }
            var res by remember { mutableStateOf(listOf<ExtensionMedia>()) }
            var sel by remember { mutableStateOf<ExtensionMedia?>(null) }
            var epList by remember { mutableStateOf(listOf<ExtensionEpisode>()) }
            val s = rememberCoroutineScope()
            Column(
                modifier = Modifier
                    .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
                    .squircleClip(cornerRadius = MizukiShape.CardRadius)
                    .padding(14.dp)
                    .heightIn(max = 480.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { browseSourceId = null }, modifier = Modifier.size(44.dp)) {
                        Icon(Lucide.X, null, tint = AppColors.text, modifier = Modifier.size(18.dp))
                    }
                    Text("Browse extension standalone (internal only)", color = AppColors.text, fontWeight = FontWeight.Bold)
                }
                OutlinedTextField(
                    value = q,
                    onValueChange = { q = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Search") },
                    shape = SettingsFieldShape,
                )
                Button(
                    onClick = { s.launch { res = extManager.searchExtension(browseSourceId!!, q) } },
                    shape = SettingsButtonShape,
                ) { Text("Search") }
                LazyColumn(Modifier.weight(1f)) {
                    items(res) { m ->
                        Text(
                            m.title,
                            color = AppColors.text,
                            modifier = Modifier.clickable {
                                sel = m
                                s.launch { epList = extManager.getExtensionEpisodes(browseSourceId!!, m) }
                            }.padding(6.dp),
                        )
                    }
                }
                sel?.let { m ->
                    Text("Episodes for ${m.title}", color = AppColors.text)
                    LazyColumn(Modifier.heightIn(max = 180.dp)) {
                        items(epList) { e ->
                            Text(
                                e.name,
                                color = AppColors.text,
                                modifier = Modifier.clickable {
                                    val src = installed.firstOrNull { it.id == browseSourceId }
                                        ?: available.firstOrNull { it.id == browseSourceId }
                                    src?.let {
                                        AppComponent.requestStandaloneExtensionPlay(
                                            AppComponent.StandaloneExtensionPlay(
                                                browseSourceId!!,
                                                m.title,
                                                e.number.toInt(),
                                                it.selectableServerId(),
                                            ),
                                        )
                                    }
                                    browseSourceId = null
                                }.padding(4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExtensionToolbarButton(
    icon: ImageVector,
    contentDescription: String,
    highlighted: Boolean = false,
    onClick: () -> Unit,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = when {
            highlighted && hovered -> AppColors.accent.copy(alpha = 0.22f)
            highlighted -> AppColors.accent.copy(alpha = 0.14f)
            hovered -> AppColors.surfaceVariant
            else -> AppColors.surface
        },
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "extToolbarBg",
    )
    Box(
        modifier = Modifier
            .size(44.dp)
            .settingsPressFeedback(inter, 0.92f, 1.04f)
            .squircleBackground(color = bg, cornerRadius = 11.dp)
            .squircleClip(cornerRadius = 11.dp)
            .hoverable(inter)
            .clickable(interactionSource = inter, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (highlighted) AppColors.accent else AppColors.text,
            modifier = Modifier.size(18.dp),
        )
    }
}

private fun LazyListScope.extensionListItems(
    items: List<ExtensionSource>,
    columns: Int,
    animatingOutIds: Set<String>,
    busy: Boolean,
    chipScrollState: ScrollState,
    onInstall: (ExtensionSource) -> Unit,
    onUpdate: (ExtensionSource) -> Unit,
    onUninstall: (ExtensionSource) -> Unit,
    onRepair: (ExtensionSource) -> Unit,
    onShare: (ExtensionSource) -> Unit,
    onBrowse: (ExtensionSource) -> Unit = {},
) {
    if (columns <= 1) {
        items(items, key = { extensionItemKey(it) }) { source ->
            ExtensionListCard(
                source = source,
                animatingOutIds = animatingOutIds,
                busy = busy,
                chipScrollState = chipScrollState,
                onInstall = onInstall,
                onUpdate = onUpdate,
                onUninstall = onUninstall,
                onRepair = onRepair,
                onShare = onShare,
                onBrowse = onBrowse,
            )
        }
    } else {
        items(items.chunked(columns), key = { row -> row.joinToString("|") { extensionItemKey(it) } }) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { source ->
                    Box(Modifier.weight(1f)) {
                        ExtensionListCard(
                            source = source,
                            animatingOutIds = animatingOutIds,
                            busy = busy,
                            chipScrollState = chipScrollState,
                            onInstall = onInstall,
                            onUpdate = onUpdate,
                            onUninstall = onUninstall,
                            onRepair = onRepair,
                            onShare = onShare,
                            onBrowse = onBrowse,
                        )
                    }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun ExtensionListCard(
    source: ExtensionSource,
    animatingOutIds: Set<String>,
    busy: Boolean,
    chipScrollState: ScrollState,
    onInstall: (ExtensionSource) -> Unit,
    onUpdate: (ExtensionSource) -> Unit,
    onUninstall: (ExtensionSource) -> Unit,
    onRepair: (ExtensionSource) -> Unit,
    onShare: (ExtensionSource) -> Unit,
    onBrowse: (ExtensionSource) -> Unit,
) {
    val itemKey = extensionItemKey(source)
    AnimatedVisibility(
        visible = itemKey !in animatingOutIds,
        enter = EnterTransition.None,
        exit = shrinkVertically(animationSpec = tween(DeleteAnimDurationMs.toInt())) +
            fadeOut(animationSpec = tween(DeleteAnimDurationMs.toInt())),
    ) {
        ExtensionSourceCard(
            source = source,
            isBusy = busy || itemKey in animatingOutIds,
            chipScrollState = chipScrollState,
            onInstall = { onInstall(source) },
            onUpdate = { onUpdate(source) },
            onUninstall = { onUninstall(source) },
            onRepair = { onRepair(source) },
            onShare = { onShare(source) },
            onBrowse = onBrowse,
        )
    }
}

@Composable
private fun ExtensionSectionHeader(title: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 6.dp, start = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            color = AppColors.text,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 999.dp)
                .squircleClip(cornerRadius = 999.dp)
                .padding(horizontal = 8.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                count.toString(),
                color = AppColors.text,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

@Composable
private fun UpdatesAvailableBanner(
    count: Int,
    isBusy: Boolean,
    onUpdateAll: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.accent.copy(alpha = 0.16f), cornerRadius = MizukiShape.CardRadius)
            .squircleClip(cornerRadius = MizukiShape.CardRadius)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Lucide.RefreshCw, null, tint = AppColors.accent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            "$count update${if (count == 1) "" else "s"} available",
            color = AppColors.text,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onUpdateAll, enabled = !isBusy, shape = SettingsButtonShape) {
            Text("Update all", color = AppColors.accent, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
internal fun HeaderActionButton(icon: ImageVector, contentDesc: String, onClick: () -> Unit) {
    val inter = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(44.dp)
            .settingsPressFeedback(inter, 0.92f, 1.04f)
            .squircleBackground(color = AppColors.accent.copy(alpha = 0.18f), cornerRadius = 11.dp)
            .squircleClip(cornerRadius = 11.dp)
            .hoverable(inter)
            .clickable(interactionSource = inter, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDesc, tint = AppColors.accent, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun ExtensionSourceCard(
    source: ExtensionSource,
    isBusy: Boolean = false,
    chipScrollState: ScrollState,
    onInstall: () -> Unit,
    onUpdate: () -> Unit,
    onUninstall: () -> Unit,
    onRepair: () -> Unit,
    onShare: () -> Unit,
    onBrowse: (ExtensionSource) -> Unit = {},
) {
    val accent = EngineAccent[source.engine] ?: AppColors.accent
    val engineName = source.engine.displayName
    var installing by remember { mutableStateOf(false) }
    LaunchedEffect(isBusy) {
        if (!isBusy) installing = false
    }
    val showSpinner = installing && isBusy

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
            .squircleClip(cornerRadius = MizukiShape.CardRadius)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        val stacked = maxWidth < 420.dp
        val identity: @Composable () -> Unit = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ExtensionIcon(source = source, accent = accent, modifier = Modifier.size(52.dp))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        source.name,
                        color = AppColors.text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = if (stacked) 2 else 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(chipScrollState),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        InfoChip(text = engineName, color = accent)
                        InfoChip(text = source.language.uppercase(), color = AppColors.text.copy(alpha = 0.5f))
                        if (source.version.isNotBlank()) {
                            InfoChip(
                                text = if (source.version.startsWith("v")) source.version else "v${source.version}",
                                color = AppColors.text.copy(alpha = 0.5f),
                            )
                        }
                        if (source.hasUpdate) {
                            InfoChip(text = "Update", color = Color(0xFFA3E635))
                        }
                        if (source.isNsfw) {
                            InfoChip(text = "18+", color = Color(0xFFEF4444))
                        }
                    }
                }
            }
        }
        val actions: @Composable () -> Unit = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                ActionIconButton(
                    icon = Lucide.Share2,
                    containerColor = AppColors.surfaceVariant,
                    iconColor = AppColors.text,
                    contentDesc = "Share to chat",
                    onClick = onShare,
                    enabled = !isBusy,
                )
                if (source.installed) {
                    val coroutineScope = rememberCoroutineScope()
                    var testDialog by remember { mutableStateOf<String?>(null) }

                    if (testDialog != null) {
                        AlertDialog(
                            onDismissRequest = { testDialog = null },
                            shape = SettingsDialogShape,
                            containerColor = AppColors.surface,
                            titleContentColor = AppColors.text,
                            textContentColor = AppColors.textMuted,
                            tonalElevation = 0.dp,
                            title = { Text("${source.name} — Test", fontWeight = FontWeight.Bold) },
                            text = { Text(testDialog ?: "") },
                            confirmButton = { TextButton(onClick = { testDialog = null }, shape = SettingsButtonShape) { Text("OK") } },
                        )
                    }

                    ActionIconButton(
                        icon = Lucide.Bug,
                        containerColor = Color(0xFF4ADE80).copy(alpha = 0.18f),
                        iconColor = Color(0xFF4ADE80),
                        contentDesc = "Test extension",
                        onClick = {
                            coroutineScope.launch {
                                testDialog = if (source.isAnisurgePack()) {
                                    "Resolving test stream…"
                                } else {
                                    "Searching…"
                                }
                                testDialog = runCatching {
                                    AppComponent.extensionManager.testInstalledSource(
                                        source.selectableServerId(),
                                    )
                                }.getOrElse { e ->
                                    "❌ ${e.message ?: "Extension error"}"
                                }
                            }
                        },
                        enabled = !isBusy,
                    )
                }
                if (source.installed) {
                    if (source.hasUpdate) {
                        ActionIconButton(
                            icon = Lucide.RefreshCw,
                            containerColor = Color(0xFFA3E635),
                            iconColor = Color.Black,
                            contentDesc = "Update",
                            onClick = onUpdate,
                            enabled = !isBusy,
                        )
                    }
                    ActionIconButton(
                        icon = Lucide.RefreshCw,
                        containerColor = Color(0xFF38BDF8).copy(alpha = 0.18f),
                        iconColor = Color(0xFF38BDF8),
                        contentDesc = "Repair",
                        onClick = onRepair,
                        enabled = !isBusy,
                    )
                    ActionIconButton(
                        icon = Lucide.Trash2,
                        containerColor = Color(0xFFF87171).copy(alpha = 0.18f),
                        iconColor = Color(0xFFF87171),
                        contentDesc = "Uninstall",
                        onClick = onUninstall,
                        enabled = !isBusy,
                    )
                } else {
                    val installInter = remember { MutableInteractionSource() }
                    val installEnabled = source.engine.nativeRuntime && !showSpinner
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .then(if (installEnabled) Modifier.settingsPressFeedback(installInter, 0.92f, 1.04f) else Modifier)
                            .squircleBackground(
                                color = if (source.engine.nativeRuntime) Color(0xFFA3E635)
                                else AppColors.surfaceVariant,
                                cornerRadius = 14.dp,
                            )
                            .squircleClip(cornerRadius = 14.dp)
                            .hoverable(installInter, enabled = installEnabled)
                            .clickable(
                                enabled = installEnabled,
                                interactionSource = installInter,
                                indication = null,
                                onClick = {
                                    installing = true
                                    onInstall()
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (showSpinner) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.5.dp,
                                color = Color.Black,
                            )
                        } else {
                            Icon(
                                Lucide.Download,
                                contentDescription = "Install",
                                tint = if (source.engine.nativeRuntime) Color.Black else AppColors.textMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
        if (stacked) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                identity()
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    actions()
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) { identity() }
                Spacer(Modifier.width(8.dp))
                actions()
            }
        }
    }
}

@Composable
private fun ExtensionIcon(source: ExtensionSource, accent: Color, modifier: Modifier = Modifier) {
    val outerSize = 48.dp
    val innerSize = 44.dp
    val badgeSize = 14.dp
    val dotSize = 8.dp

    Box(
        modifier = modifier
            .size(outerSize)
            .squircleBackground(color = accent.copy(alpha = 0.25f), cornerRadius = 13.dp)
            .squircleClip(cornerRadius = 13.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(innerSize)
                .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 11.dp)
                .squircleClip(cornerRadius = 11.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (!source.iconUrl.isNullOrBlank()) {
                AsyncImage(
                    model = source.iconUrl,
                    contentDescription = source.name,
                    modifier = Modifier.fillMaxSize().squircleClip(cornerRadius = 11.dp),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Icon(Lucide.Puzzle, null, tint = AppColors.textMuted, modifier = Modifier.size(20.dp))
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-2).dp)
                    .size(badgeSize)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier.size(dotSize).clip(CircleShape).background(AppColors.surface),
                )
            }
        }
    }
}

@Composable
private fun InfoChip(text: String, color: Color) {
    val isAccentLime = text.equals("Anisurge", ignoreCase = true) || text.equals("ASX", ignoreCase = true)
    val bg = if (isAccentLime) Color(0xFFA3E635) else color.copy(alpha = 0.16f)
    val textColor = if (isAccentLime) AppColors.surfaceVariant else color

    Box(
        modifier = Modifier
            .squircleBackground(color = bg, cornerRadius = 999.dp)
            .squircleClip(cornerRadius = 999.dp)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun ActionIconButton(
    icon: ImageVector,
    containerColor: Color,
    iconColor: Color,
    contentDesc: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    size: Dp = 44.dp,
) {
    val inter = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(size)
            .then(if (enabled) Modifier.settingsPressFeedback(inter, 0.92f, 1.04f) else Modifier)
            .squircleBackground(color = containerColor, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .hoverable(inter, enabled = enabled)
            .clickable(enabled = enabled, interactionSource = inter, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDesc, tint = iconColor, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun RepoManagementDialog(
    config: List<ExtensionRepository>,
    runtimeState: ExtensionRuntimeState,
    manager: ExtensionManager,
    onDismiss: () -> Unit,
    onRemoveRepo: suspend (ExtensionRepository) -> Unit,
    onInstallRuntime: () -> Unit,
    onRemoveRuntime: () -> Unit,
) {
    var url by remember { mutableStateOf("") }
    var adding by remember { mutableStateOf(false) }
    var repoError by remember { mutableStateOf<String?>(null) }
    var showWarning by remember { mutableStateOf(false) }
    var pendingUrl by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    if (showWarning) {
        AlertDialog(
            onDismissRequest = { showWarning = false },
            shape = SettingsDialogShape,
            containerColor = AppColors.surface,
            titleContentColor = AppColors.text,
            textContentColor = AppColors.textMuted,
            tonalElevation = 0.dp,
            title = { Text("Anisurge extensions", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Only Anisurge .asx packs are supported. Foreign engines " +
                        "(Aniyomi, CloudStream, Mangayomi, Sora) were removed to reduce app size. " +
                        "Only add .asx index URLs you trust.",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                    showWarning = false
                    scope.launch {
                        adding = true
                        repoError = null
                        try {
                            manager.acceptWarning()
                            manager.addRepositoryAutoDetect(pendingUrl.trim())
                            url = ""
                            onDismiss()
                        } catch (e: Throwable) {
                            val cause = generateSequence(e) { it.cause }.last()
                            repoError = cause.message?.takeIf { it.isNotBlank() }
                                ?: cause::class.simpleName ?: "Failed to add repository"
                        } finally {
                            adding = false
                        }
                    }
                    },
                    shape = SettingsButtonShape,
                ) { Text("I understand") }
            },
            dismissButton = { TextButton(onClick = { showWarning = false }, shape = SettingsButtonShape) { Text("Cancel") } },
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .squircleBackground(color = AppColors.background, cornerRadius = MizukiShape.CardRadius)
                .squircleClip(cornerRadius = MizukiShape.CardRadius)
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .widthIn(max = 400.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Repositories",
                    color = AppColors.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onDismiss, modifier = Modifier.size(44.dp)) {
                    Icon(Lucide.X, "Close", tint = AppColors.textMuted, modifier = Modifier.size(18.dp))
                }
            }

            RuntimeStatusInline(state = runtimeState, onInstall = onInstallRuntime, onRemove = onRemoveRuntime)

            Text(
                "ADD REPOSITORY",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = AppColors.textMuted,
            )

            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("https://raw.githubusercontent.com/...", color = AppColors.textMuted) },
                singleLine = true,
                shape = SettingsFieldShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AppColors.accent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = AppColors.surfaceVariant,
                    unfocusedContainerColor = AppColors.surface,
                    cursorColor = AppColors.accent,
                    focusedTextColor = AppColors.text,
                    unfocusedTextColor = AppColors.text,
                ),
            )

            Button(
                onClick = {
                    val repoUrl = url.trim()
                    if (!repoUrl.startsWith("https://") && !repoUrl.startsWith("http://")) {
                        repoError = "Enter a valid HTTP/HTTPS URL"
                        return@Button
                    }
                    if (config.any { it.url == repoUrl }) {
                        repoError = "Repository already added"
                        return@Button
                    }
                    if (!manager.config.value.acceptedWarning) {
                        pendingUrl = repoUrl
                        showWarning = true
                        return@Button
                    }
                    adding = true
                    repoError = null
                    scope.launch {
                        try {
                            manager.addRepositoryAutoDetect(repoUrl)
                            url = ""
                            onDismiss()
                        } catch (e: Throwable) {
                            val cause = generateSequence(e) { it.cause }.last()
                            repoError = cause.message?.takeIf { it.isNotBlank() }
                                ?: cause::class.simpleName ?: "Failed to add repository"
                        } finally {
                            adding = false
                        }
                    }
                },
                enabled = url.isNotBlank() && !adding,
                modifier = Modifier.fillMaxWidth(),
                shape = SettingsButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.accent,
                    contentColor = AppColors.onAccent,
                ),
                contentPadding = PaddingValues(vertical = 12.dp),
            ) {
                Icon(Lucide.Plus, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add Repository")
            }
            if (adding) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            }
            repoError?.let {
                Text(it, color = AppColors.error, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
            }
            Text(
                "Only Anisurge (.asx) extension index URLs are supported.",
                color = AppColors.textMuted,
                fontSize = 11.sp,
            )

            if (config.isEmpty()) {
                Text(
                    "No repositories yet. Add one to discover extensions.",
                    color = AppColors.textMuted,
                    fontSize = 13.sp,
                )
            } else {
                config.forEach { repo ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.ControlRadius)
                            .squircleClip(cornerRadius = MizukiShape.ControlRadius)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Lucide.Puzzle,
                                null,
                                tint = AppColors.textMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                repo.name ?: repo.engine.displayName,
                                color = AppColors.text,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                            )
                            Text(
                                repo.url,
                                color = AppColors.textMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = {
                                scope.launch {
                                    val meta = ChatMessageMetadata(
                                        kind = "extension",
                                        extension = ChatExtensionShare(
                                            type = "repo",
                                            url = repo.url,
                                            name = repo.name ?: repo.engine.displayName,
                                            engine = repo.engine.name,
                                        ),
                                    )
                                    val body =
                                        "Shared extension repository: ${repo.name ?: repo.engine.displayName}\n${repo.url}"
                                    AppComponent.chatService.postMessage(body = body, metadata = meta)
                                }
                            },
                            modifier = Modifier.size(44.dp),
                        ) {
                            Icon(
                                Lucide.Share2,
                                "Share to chat",
                                tint = AppColors.accent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        IconButton(
                            onClick = {
                                scope.launch { onRemoveRepo(repo) }
                            },
                            modifier = Modifier.size(44.dp),
                        ) {
                            Icon(
                                Lucide.Trash2,
                                "Remove",
                                tint = AppColors.error,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RuntimeStatusInline(
    state: ExtensionRuntimeState,
    onInstall: () -> Unit,
    onRemove: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surface, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .squircleBackground(
                        color = if (state.installed) AppColors.accent.copy(alpha = 0.2f)
                        else AppColors.error.copy(alpha = 0.2f),
                        cornerRadius = MizukiShape.ControlRadius,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (state.busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = AppColors.text,
                    )
                } else {
                    Icon(
                        if (state.installed) Lucide.Download else Lucide.TriangleAlert,
                        null,
                        tint = if (state.installed) AppColors.accent else AppColors.error,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (state.busy) "Downloading Plugin..."
                    else if (state.installed) "Plugin Installed"
                    else "Plugin Not Installed",
                    color = AppColors.text,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                )
                Text(
                    if (state.busy) state.status
                    else if (state.installed) "Anisurge .asx runtime ready"
                    else "Download plugin to unlock extensions",
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                )
            }
        }
        if (state.busy && state.progress > 0f) {
            LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).squircleClip(cornerRadius = 3.dp),
                color = AppColors.accent,
                trackColor = AppColors.surfaceVariant,
            )
        }
        state.error?.let {
            Text(it, color = AppColors.error, fontSize = 12.sp)
        }
        if (state.installed && !state.busy) {
            state.version?.let { v ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Version", color = AppColors.textMuted, fontSize = 12.sp)
                    Text(v, color = AppColors.text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun RuntimeStatusDialog(
    state: ExtensionRuntimeState,
    onDismiss: () -> Unit,
    onInstall: () -> Unit,
    onRemove: () -> Unit,
    onBypass: () -> Unit,
    logs: List<String>,
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .squircleBackground(color = AppColors.background, cornerRadius = MizukiShape.CardRadius)
                .squircleClip(cornerRadius = MizukiShape.CardRadius)
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .widthIn(max = 400.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Runtime Helper",
                    color = AppColors.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onDismiss, modifier = Modifier.size(44.dp)) {
                    Icon(Lucide.X, "Close", tint = AppColors.textMuted, modifier = Modifier.size(18.dp))
                }
            }

            RuntimeStatusInline(state = state, onInstall = onInstall, onRemove = onRemove)

            if (state.installed && !state.busy) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onInstall,
                        shape = SettingsButtonShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.accent,
                            contentColor = AppColors.onAccent,
                        ),
                    ) {
                        Text("Repair / Update", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onRemove,
                        shape = SettingsButtonShape,
                    ) {
                        Text("Remove", fontSize = 12.sp, color = AppColors.error)
                    }
                }
            } else if (!state.installed && !state.busy) {
                Button(
                    onClick = onInstall,
                    shape = SettingsButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.accent,
                        contentColor = AppColors.onAccent,
                    ),
                ) {
                    Icon(Lucide.Download, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Install Plugin")
                }
            }

            if (logs.isNotEmpty()) {
                Text(
                    "LOGS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = AppColors.textMuted,
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.ControlRadius)
                        .squircleClip(cornerRadius = MizukiShape.ControlRadius)
                        .padding(12.dp),
                ) {
                    logs.takeLast(6).forEach { line ->
                        Text(
                            line,
                            fontSize = 11.sp,
                            color = AppColors.textMuted,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
            }

            if (state.installed && !state.busy) {
                CloudflareBypassButton(onBypass = onBypass)
            }

            Text(
                "Supports Anisurge (.asx) extension packs only.",
                color = AppColors.textMuted,
                fontSize = 11.sp,
            )

            Text(state.status, color = AppColors.textMuted, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ExtensionInstallConfirmDialog(
    share: ChatExtensionShare,
    isInstalling: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val isRepo = share.type.equals("repo", ignoreCase = true)
    val actionLabel = if (isRepo) "Add Repository" else "Install Extension"
    val accent = when (share.engine?.uppercase()) {
        "ANIYOMI" -> Color(0xFF3F51B5)
        "CLOUDSTREAM" -> Color(0xFF42A5F5)
        "MANGAYOMI" -> Color(0xFFE53935)
        "SORA" -> Color(0xFF8D6E63)
        "ANISURGE" -> Color(0xFF7C3AED)
        "BUILTIN" -> Color(0xFF14B8A6)
        else -> AppColors.accent
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = SettingsDialogShape,
        containerColor = AppColors.surface,
        titleContentColor = AppColors.text,
        textContentColor = AppColors.textMuted,
        tonalElevation = 0.dp,
        confirmButton = {
            if (isInstalling) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = accent,
                    )
                    Text("Installing...", color = AppColors.text)
                }
            } else {
                Button(
                    onClick = onConfirm,
                    shape = SettingsButtonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                ) {
                    Text(actionLabel)
                }
            }
        },
        dismissButton = {
            if (!isInstalling) {
                TextButton(onClick = onDismiss, shape = SettingsButtonShape) {
                    Text("Cancel")
                }
            }
        },
        title = {
            Text(if (isRepo) "Add Extension Repository?" else "Install this Extension?")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .squircleBackground(color = accent.copy(alpha = 0.2f), cornerRadius = 10.dp)
                            .squircleClip(cornerRadius = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!share.iconUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = share.iconUrl,
                                contentDescription = share.name,
                                modifier = Modifier.fillMaxSize().squircleClip(cornerRadius = 8.dp),
                                contentScale = ContentScale.Crop,
                            )
                        } else {
                            Icon(Lucide.Puzzle, null, tint = accent, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            share.name.ifBlank { "Unnamed" },
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = AppColors.text,
                        )
                        Text(
                            if (isRepo) "Repository • ${share.engine ?: "Unknown"}" else "Extension • ${share.engine ?: "Unknown"}",
                            fontSize = 12.sp,
                            color = AppColors.textMuted,
                        )
                        if (!share.version.isNullOrBlank()) {
                            Text("v${share.version}", fontSize = 11.sp, color = AppColors.textMuted)
                        }
                    }
                }

                Text(
                    if (isRepo)
                        "This will add the repository and let you browse/install extensions from it."
                    else
                        "This will download and install the shared extension/plugin.",
                    fontSize = 13.sp,
                    color = AppColors.textMuted,
                )
            }
        },
    )
}

@Composable
private fun SortFilterDialog(
    currentEngine: ExtensionEngine?,
    currentInstalled: Boolean?,
    showNsfw: Boolean,
    onDismiss: () -> Unit,
    onApply: (ExtensionEngine?, Boolean?, Boolean) -> Unit,
) {
    var selectedEngine by remember { mutableStateOf(currentEngine) }
    var selectedInstalled by remember { mutableStateOf(currentInstalled) }
    var selectedNsfw by remember { mutableStateOf(showNsfw) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .squircleBackground(color = AppColors.background, cornerRadius = MizukiShape.CardRadius)
                .squircleClip(cornerRadius = MizukiShape.CardRadius)
                .padding(20.dp)
                .padding(horizontal = 16.dp)
                .widthIn(max = 350.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Sort & Filter",
                    color = AppColors.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onDismiss, modifier = Modifier.size(44.dp)) {
                    Icon(Lucide.X, "Close", tint = AppColors.textMuted, modifier = Modifier.size(18.dp))
                }
            }

            Text(
                "SOURCE TYPE",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = AppColors.textMuted,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                FilterChip(
                    selected = selectedEngine == null,
                    onClick = { selectedEngine = null },
                    label = { Text("All", fontSize = 12.sp) },
                    shape = SettingsPillShape,
                    modifier = Modifier.heightIn(min = 44.dp),
                )
                listOf(ExtensionEngine.ANISURGE, ExtensionEngine.BUILTIN).forEach { value ->
                    FilterChip(
                        selected = selectedEngine == value,
                        onClick = { selectedEngine = value },
                        label = { Text(value.displayName, fontSize = 12.sp) },
                        shape = SettingsPillShape,
                        modifier = Modifier.heightIn(min = 44.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = (EngineAccent[value] ?: AppColors.accent).copy(alpha = 0.3f),
                        ),
                    )
                }
            }

            Text(
                "STATUS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = AppColors.textMuted,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = selectedInstalled == null,
                    onClick = { selectedInstalled = null },
                    label = { Text("All", fontSize = 12.sp) },
                    shape = SettingsPillShape,
                    modifier = Modifier.heightIn(min = 44.dp),
                )
                FilterChip(
                    selected = selectedInstalled == true,
                    onClick = { selectedInstalled = true },
                    label = { Text("Installed", fontSize = 12.sp) },
                    shape = SettingsPillShape,
                    modifier = Modifier.heightIn(min = 44.dp),
                )
                FilterChip(
                    selected = selectedInstalled == false,
                    onClick = { selectedInstalled = false },
                    label = { Text("Available", fontSize = 12.sp) },
                    shape = SettingsPillShape,
                    modifier = Modifier.heightIn(min = 44.dp),
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                SkeuoSwitch(
                    checked = selectedNsfw,
                    onCheckedChange = { selectedNsfw = it },
                    activeColor = AppColors.accent,
                )
                Spacer(Modifier.width(8.dp))
                Text("Show 18+ only", color = AppColors.text, fontSize = 13.sp)
            }

            Button(
                onClick = { onApply(selectedEngine, selectedInstalled, selectedNsfw) },
                modifier = Modifier.fillMaxWidth(),
                shape = SettingsButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.accent,
                    contentColor = AppColors.onAccent,
                ),
            ) {
                Text("Apply")
            }
        }
    }
}
