package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import com.r3ap3redit.anisurgex.ui.AlertDialog
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.OutlinedTextField
import com.r3ap3redit.anisurgex.ui.OutlinedTextFieldDefaults
import com.r3ap3redit.anisurgex.ui.Text
import com.r3ap3redit.anisurgex.ui.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.ChevronUp
import com.composables.icons.lucide.GripVertical
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Pencil
import com.composables.icons.lucide.RotateCcw
import com.r3ap3redit.anisurgex.data.models.ServerInfo
import com.r3ap3redit.anisurgex.data.models.StreamingServerStatusItem
import com.r3ap3redit.anisurgex.data.models.isServerVisibleInSettings
import com.r3ap3redit.anisurgex.data.repository.ServerRepository
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.safeClearFocus
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
internal fun ServersTab(
    uiState: SettingsUiState,
    onReorder: (List<String>) -> Unit,
    onSave: () -> Unit,
    onReset: () -> Unit,
    onServerVisibilityChange: (String, Boolean) -> Unit,
    onRename: (String, String) -> Unit,
    onDefaultServerMode: (String) -> Unit = {},
) {
    ServersSettingsTab(
        uiState = uiState,
        onReorder = onReorder,
        onSave = onSave,
        onReset = onReset,
        onServerVisibilityChange = onServerVisibilityChange,
        onRename = onRename,
        onDefaultServerMode = onDefaultServerMode,
        isMobile = false,
    )
}

@Composable
internal fun MobileServersContent(
    uiState: SettingsUiState,
    onReorder: (List<String>) -> Unit,
    onSave: () -> Unit,
    onReset: () -> Unit,
    onServerVisibilityChange: (String, Boolean) -> Unit,
    onRename: (String, String) -> Unit,
    onDefaultServerMode: (String) -> Unit = {},
) {
    ServersSettingsTab(
        uiState = uiState,
        onReorder = onReorder,
        onSave = onSave,
        onReset = onReset,
        onServerVisibilityChange = onServerVisibilityChange,
        onRename = onRename,
        onDefaultServerMode = onDefaultServerMode,
        isMobile = true,
    )
}

/**
 * Minimalist borderless server priority list with drag-to-reorder and live health badges.
 */
@Composable
fun ServersSettingsTab(
    uiState: SettingsUiState,
    onReorder: (List<String>) -> Unit,
    onSave: () -> Unit,
    onReset: () -> Unit,
    onServerVisibilityChange: (String, Boolean) -> Unit,
    onRename: (String, String) -> Unit,
    onDefaultServerMode: (String) -> Unit = {},
    isMobile: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val serverList = remember(uiState.availableServers, uiState.serverPriority) {
        ServerRepository.sortServersForSettingsDisplay(uiState.availableServers, uiState.serverPriority)
    }

    var localServerList by remember(serverList) { mutableStateOf(serverList) }
    LaunchedEffect(uiState.serverPriority, uiState.availableServers) {
        localServerList = serverList
    }

    val autoSaveReorder = { newList: List<ServerInfo> ->
        localServerList = newList
        onReorder(newList.map { it.id })
        onSave()
    }

    var draggingItemIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffset by remember { mutableStateOf(0f) }
    val density = LocalDensity.current.density
    val rowHeights = remember { mutableMapOf<String, Int>() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Drag to arrange playback priority. Sources at the top are queried first.",
                color = AppColors.textMuted,
                fontSize = 12.5.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 12.dp),
            )

            val resetInter = remember { MutableInteractionSource() }
            val resetHovered by resetInter.collectIsHoveredAsState()
            val resetBg by animateColorAsState(
                targetValue = if (resetHovered) AppColors.surfaceVariant else AppColors.surface,
                animationSpec = SettingsMotion.colorSpec(reduceMotion),
                label = "serverResetBg",
            )
            Row(
                modifier = Modifier
                    .settingsPressFeedback(resetInter, 0.94f, 1.02f)
                    .squircleBackground(color = resetBg, cornerRadius = 999.dp)
                    .squircleClip(cornerRadius = 999.dp)
                    .hoverable(resetInter)
                    .clickable(
                        interactionSource = resetInter,
                        indication = null,
                        onClick = onReset,
                    )
                    .heightIn(min = 44.dp)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Lucide.RotateCcw,
                    contentDescription = "Reset to Default",
                    tint = AppColors.textMuted,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = "Reset",
                    color = AppColors.text,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        SettingsAdaptiveColumns(
            left = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .settingsCardEntrance(0)
                .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
                .squircleClip(cornerRadius = MizukiShape.CardRadius)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = "Start playback with",
                    color = AppColors.text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = if (uiState.defaultServerMode == "priority")
                        "Top of your priority list, with failover to the next one"
                    else
                        "Auto — probes all servers and picks the fastest",
                    color = AppColors.textMuted,
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Row(
                modifier = Modifier
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 999.dp)
                    .squircleClip(cornerRadius = 999.dp)
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DefaultModeOption("Auto", uiState.defaultServerMode != "priority") { onDefaultServerMode("auto") }
                DefaultModeOption("My order", uiState.defaultServerMode == "priority") { onDefaultServerMode("priority") }
            }
        }
            },
            right = {
        when {
            uiState.isLoadingServers -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .settingsCardEntrance(1)
                        .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
                        .squircleClip(cornerRadius = MizukiShape.CardRadius),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        color = AppColors.text.copy(alpha = 0.85f),
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            localServerList.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .settingsCardEntrance(1)
                        .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
                        .squircleClip(cornerRadius = MizukiShape.CardRadius),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "No servers available",
                        color = AppColors.textMuted,
                        fontSize = 13.sp,
                    )
                }
            }

            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .settingsCardEntrance(1)
                        .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
                        .squircleClip(cornerRadius = MizukiShape.CardRadius),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        localServerList.forEachIndexed { index, server ->
                            val isDragging = draggingItemIndex == index
                            val visualOffset = if (isDragging) (dragOffset / density).dp else 0.dp

                            ServerListRow(
                                server = server,
                                modifier = Modifier.onSizeChanged { rowHeights[server.id] = it.height },
                                priority = index + 1,
                                visible = uiState.hiddenServerIds.isServerVisibleInSettings(server),
                                serverLabelOverrides = uiState.serverLabelOverrides,
                                health = uiState.serverHealth[server.id.lowercase()],
                                isDragging = isDragging,
                                offsetY = visualOffset,
                                showDivider = index < localServerList.size - 1,
                                onVisibilityChange = { checked ->
                                    onServerVisibilityChange(server.id, checked)
                                },
                                onDragStart = { draggingItemIndex = index },
                                onDrag = { delta ->
                                    dragOffset += delta
                                    if (draggingItemIndex != null) {
                                        val currentDragIndex = draggingItemIndex!!
                                        val itemHeightPx = (rowHeights[server.id] ?: (96 * density).toInt()).coerceAtLeast(1).toFloat()
                                        val dragItems = (dragOffset / itemHeightPx).toInt()
                                        val targetIndex = (currentDragIndex + dragItems).coerceIn(0, localServerList.size - 1)
                                        if (targetIndex != currentDragIndex) {
                                            val newList = localServerList.toMutableList()
                                            val item = newList.removeAt(currentDragIndex)
                                            newList.add(targetIndex, item)
                                            localServerList = newList
                                            draggingItemIndex = targetIndex
                                            dragOffset -= (dragItems * itemHeightPx)
                                        }
                                    }
                                },
                                onDragEnd = {
                                    draggingItemIndex = null
                                    dragOffset = 0f
                                    autoSaveReorder(localServerList)
                                },
                                onMoveUp = {
                                    if (index > 0) {
                                        val newList = localServerList.toMutableList()
                                        val item = newList.removeAt(index)
                                        newList.add(index - 1, item)
                                        autoSaveReorder(newList)
                                    }
                                },
                                onMoveDown = {
                                    if (index < localServerList.size - 1) {
                                        val newList = localServerList.toMutableList()
                                        val item = newList.removeAt(index)
                                        newList.add(index + 1, item)
                                        autoSaveReorder(newList)
                                    }
                                },
                                onRename = onRename,
                            )
                        }
                    }
                }
            }
        }
            },
        )
    }
}

@Composable
private fun ServerListRow(
    server: ServerInfo,
    priority: Int,
    visible: Boolean,
    serverLabelOverrides: Map<String, String>,
    health: StreamingServerStatusItem? = null,
    isDragging: Boolean,
    offsetY: Dp,
    showDivider: Boolean,
    onVisibilityChange: (Boolean) -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRename: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val isHovered by inter.collectIsHoveredAsState()

    val scale by animateFloatAsState(
        targetValue = if (isDragging && !reduceMotion) 1.015f else 1f,
        animationSpec = tween(if (reduceMotion) 0 else 120),
        label = "server_row_scale",
    )

    val rowBg by animateColorAsState(
        targetValue = when {
            isDragging -> AppColors.surfaceVariant
            isHovered -> AppColors.surfaceVariant.copy(alpha = 0.55f)
            else -> Color.Transparent
        },
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "server_row_bg",
    )

    var showRenameDialog by remember { mutableStateOf(false) }
    if (showRenameDialog) {
        ServerRenameDialog(
            currentLabel = serverLabelOverrides[server.id] ?: server.label,
            originalLabel = server.label,
            hasCustomLabel = server.id in serverLabelOverrides,
            onConfirm = { newLabel ->
                onRename(server.id, newLabel)
                showRenameDialog = false
            },
            onReset = {
                onRename(server.id, "")
                showRenameDialog = false
            },
            onDismiss = { showRenameDialog = false },
        )
    }

    @Composable
    fun ServerControls() {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ServerRowActionCircle(
                icon = Lucide.Pencil,
                contentDescription = "Rename",
                iconSize = 17.dp,
                onClick = { showRenameDialog = true },
            )
            ServerRowActionCircle(
                icon = Lucide.ChevronUp,
                contentDescription = "Move Up",
                iconSize = 19.dp,
                onClick = onMoveUp,
            )
            ServerRowActionCircle(
                icon = Lucide.ChevronDown,
                contentDescription = "Move Down",
                iconSize = 19.dp,
                onClick = onMoveDown,
            )

            Spacer(Modifier.width(4.dp))

            SkeuoSwitch(
                checked = visible,
                onCheckedChange = onVisibilityChange,
            )
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .offset(y = offsetY)
            .scale(scale)
            .zIndex(if (isDragging) 10f else 0f)
            .hoverable(inter)
            .background(rowBg),
    ) {
        val compact = maxWidth < 520.dp
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isHovered) AppColors.surfaceVariant else Color.Transparent)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { onDragStart() },
                                onDragEnd = { onDragEnd() },
                                onDragCancel = { onDragEnd() },
                                onDrag = { _, dragAmount -> onDrag(dragAmount.y) },
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Lucide.GripVertical,
                        contentDescription = "Drag to reorder",
                        tint = if (isHovered || isDragging) AppColors.text.copy(alpha = 0.75f) else AppColors.text.copy(alpha = 0.35f),
                        modifier = Modifier.size(17.dp),
                    )
                }

                Text(
                    text = "$priority",
                    color = if (priority == 1) Color(0xFFFBBF24) else AppColors.text.copy(alpha = 0.40f),
                    fontSize = 12.sp,
                    fontWeight = if (priority == 1) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.widthIn(min = 18.dp),
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = server.displayName,
                        color = if (visible) AppColors.text else AppColors.text.copy(alpha = 0.40f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (server.id in serverLabelOverrides) {
                        Text(
                            text = "(renamed)",
                            color = Color(0xFFFBBF24).copy(alpha = 0.75f),
                            fontSize = 10.5.sp,
                        )
                    }

                    if (server.isExtensionServer) {
                        Text(
                            text = "EXT",
                            color = Color(0xFFA855F7).copy(alpha = 0.90f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .squircleClip(cornerRadius = 8.dp)
                                .background(Color(0xFFA855F7).copy(alpha = 0.14f))
                                .padding(horizontal = 5.dp, vertical = 1.5.dp),
                        )
                    } else if (server.supportsDub && !server.supportsSub) {
                        Text(
                            text = "DUB",
                            color = Color(0xFFF59E0B).copy(alpha = 0.90f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .squircleClip(cornerRadius = 8.dp)
                                .background(Color(0xFFF59E0B).copy(alpha = 0.14f))
                                .padding(horizontal = 5.dp, vertical = 1.5.dp),
                        )
                    }

                    if (health != null && !server.isExtensionServer) {
                        if (health.isUp) {
                            val latency = health.responseTimeMs ?: 0L
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .squircleClip(cornerRadius = 8.dp)
                                    .background(Color(0xFF10B981).copy(alpha = 0.14f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF10B981)),
                                )
                                Text(
                                    text = "${latency}ms",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    color = Color(0xFF10B981),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        } else if (health.failStreak > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .squircleClip(cornerRadius = 8.dp)
                                    .background(Color(0xFFEF4444).copy(alpha = 0.14f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEF4444)),
                                )
                                Text(
                                    text = "Offline",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    color = Color(0xFFEF4444),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                if (!compact) ServerControls()
            }

            if (compact) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 54.dp, end = 16.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.End,
                ) { ServerControls() }
            }

            if (showDivider) {
                SettingsRowDivider(
                    modifier = Modifier.padding(start = 54.dp, end = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun ServerRowActionCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    iconSize: Dp,
    onClick: () -> Unit,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surfaceVariant.copy(alpha = 0.55f),
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "serverActionBg",
    )
    Box(
        modifier = Modifier
            .size(48.dp)
            .settingsPressFeedback(inter, 0.92f, 1.04f)
            .clip(CircleShape)
            .background(bg)
            .hoverable(inter)
            .clickable(interactionSource = inter, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (hovered) AppColors.text else AppColors.textMuted,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
private fun DefaultModeOption(label: String, selected: Boolean, onClick: () -> Unit) {
    val reduceMotion = rememberSettingsReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val bg by animateColorAsState(
        targetValue = if (selected) AppColors.accent else Color.Transparent,
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "defaultModeBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) AppColors.onAccent else AppColors.textMuted,
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "defaultModeFg",
    )
    Box(
        modifier = Modifier
            .settingsPressFeedback(inter, 0.95f, 1.02f)
            .squircleBackground(color = bg, cornerRadius = 999.dp)
            .squircleClip(cornerRadius = 999.dp)
            .hoverable(inter)
            .clickable(interactionSource = inter, indication = null, onClick = onClick)
            .heightIn(min = 44.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
private fun ServerRenameDialog(
    currentLabel: String,
    originalLabel: String,
    hasCustomLabel: Boolean,
    onConfirm: (String) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
) {
    var label by remember { mutableStateOf(currentLabel) }
    var isError by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    AlertDialog(
        onDismissRequest = {
            focusManager.safeClearFocus(force = true)
            onDismiss()
        },
        shape = SettingsDialogShape,
        containerColor = AppColors.surface,
        modifier = Modifier.widthIn(max = 400.dp),
        title = {
            Text("Rename Source", color = AppColors.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = label,
                    onValueChange = {
                        label = it
                        isError = false
                    },
                    label = { Text("Display Name", color = AppColors.textMuted, fontSize = 12.sp) },
                    singleLine = true,
                    shape = SettingsFieldShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AppColors.text,
                        unfocusedTextColor = AppColors.text,
                        focusedBorderColor = AppColors.accent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = AppColors.surfaceVariant,
                        unfocusedContainerColor = AppColors.surfaceVariant,
                        cursorColor = AppColors.accent,
                    ),
                    isError = isError,
                    supportingText = if (isError) {
                        { Text("Name cannot be empty", color = Color(0xFFF87171), fontSize = 11.sp) }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (hasCustomLabel) {
                    TextButton(
                        onClick = onReset,
                        shape = SettingsButtonShape,
                        modifier = Modifier.align(Alignment.Start),
                    ) {
                        Text("Reset to default (\"$originalLabel\")", color = AppColors.textMuted, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = label.trim()
                    if (trimmed.isEmpty()) {
                        isError = true
                    } else {
                        focusManager.safeClearFocus(force = true)
                        onConfirm(trimmed)
                    }
                },
                shape = SettingsButtonShape,
            ) {
                Text("Save", color = AppColors.accent, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    focusManager.safeClearFocus(force = true)
                    onDismiss()
                },
                shape = SettingsButtonShape,
            ) {
                Text("Cancel", color = AppColors.textMuted)
            }
        },
    )
}
