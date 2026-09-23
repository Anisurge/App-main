package com.r3ap3redit.anisurgex.screens.w2g

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.data.models.W2gRoomSummary
import com.r3ap3redit.anisurgex.platform.copyToClipboard
import com.r3ap3redit.anisurgex.platform.isDesktopPlatform
import com.r3ap3redit.anisurgex.ui.safeClearFocus
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/*
 * Watch Together — browse.
 *
 * Netflix shape: a cinematic billboard for the headline room, then horizontal
 * shelves of 16:9 tiles. Categories replace filter chips, the way a streaming
 * home page does it. Flat near-black backdrop, no glass, chill copy.
 */

@Composable
fun W2gRoomListScreen(
    viewModel: W2gViewModel,
    onRoomClick: (String, Boolean) -> Unit,
    onBack: () -> Unit,
    onExit: () -> Unit = {},
) {
    val state by viewModel.state.collectAsState()
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var showCreateSheet by remember { mutableStateOf(false) }
    var protectedRoom by remember { mutableStateOf<W2gRoomSummary?>(null) }
    var joinPassword by remember { mutableStateOf("") }
    var joinError by remember { mutableStateOf<String?>(null) }
    var codeError by remember { mutableStateOf<String?>(null) }
    var isJoiningRoom by remember { mutableStateOf(false) }
    var inviteCodeInput by remember { mutableStateOf("") }
    var searchOpen by remember { mutableStateOf(false) }
    var codeOpen by remember { mutableStateOf(false) }
    var billboardCopied by remember { mutableStateOf(false) }

    LaunchedEffect(billboardCopied) {
        if (billboardCopied) { delay(2000); billboardCopied = false }
    }

    fun openRoom(room: W2gRoomSummary, password: String? = null) {
        if (isJoiningRoom) return
        isJoiningRoom = true
        joinError = null
        scope.launch {
            val result = viewModel.joinRoom(room.inviteCode, password)
            isJoiningRoom = false
            result
                .onSuccess {
                    protectedRoom = null
                    joinPassword = ""
                    onRoomClick(room.inviteCode, false)
                }
                .onFailure { joinError = it.message ?: "Couldn't join that room." }
        }
    }

    fun tapRoom(room: W2gRoomSummary) {
        if (room.hasPassword) {
            protectedRoom = room
            joinPassword = ""
            joinError = null
        } else {
            openRoom(room)
        }
    }

    fun joinByCode() {
        val code = inviteCodeInput.trim()
        if (code.isBlank() || isJoiningRoom) return
        focusManager.safeClearFocus()
        isJoiningRoom = true
        codeError = null
        scope.launch {
            val result = viewModel.joinRoom(code, null)
            isJoiningRoom = false
            result
                .onSuccess { inviteCodeInput = ""; onRoomClick(code, false) }
                .onFailure { codeError = it.message ?: "Couldn't join that room." }
        }
    }

    LaunchedEffect(Unit) { viewModel.startRoomAutoRefresh() }
    DisposableEffect(Unit) { onDispose { viewModel.stopRoomAutoRefresh() } }

    if (showCreateSheet) {
        W2gCreateRoomSheet(
            viewModel = viewModel,
            onRoomCreated = { code -> showCreateSheet = false; onRoomClick(code, false) },
            onDismiss = { showCreateSheet = false },
        )
    }

    val rooms = state.filteredRooms
    val gutter = if (isDesktopPlatform) 40.dp else 16.dp

    // Shelf categories, ordered the way a browse page reads.
    val headline = remember(rooms) { rooms.maxByOrNull { it.memberCount } }
    val watching = remember(rooms) { rooms.filter { !it.animeTitle.isNullOrBlank() } }
    val chill = remember(rooms) { rooms.filter { it.memberCount <= 2 } }
    val packed = remember(rooms) {
        rooms.filter { it.memberCount > 2 }.sortedByDescending { it.memberCount }
    }
    val privateRooms = remember(rooms) { rooms.filter { it.hasPassword } }

    Box(
        Modifier
            .fillMaxSize()
            .background(W2Cinema),
    ) {
        when {
            // Centered in the viewport rather than an item pinned under the nav bar,
            // which left most of the window empty.
            state.isLoadingRooms && rooms.isEmpty() -> Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    color = W2Accent,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(28.dp),
                )
            }

            rooms.isEmpty() -> Box(
                Modifier.fillMaxSize().padding(horizontal = gutter),
                contentAlignment = Alignment.Center,
            ) {
                W2gLoungeEmptyState(
                    isSearching = state.searchQuery.isNotBlank(),
                    onCreate = { showCreateSheet = true },
                    onUseCode = { codeOpen = true; searchOpen = false },
                )
            }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 96.dp),
            ) {
                if (headline != null && state.searchQuery.isBlank()) {
                    item("billboard") {
                        W2gBillboard(
                            roomName = headline.roomName.ifBlank { "Watch Room" },
                            posterUrl = headline.animePoster,
                            nowPlaying = headline.animeTitle,
                            hostName = headline.hostUsername,
                            watching = headline.memberCount,
                            isPrivate = headline.hasPassword,
                            codeCopied = billboardCopied,
                            onJoin = { tapRoom(headline) },
                            onCopyCode = {
                                copyToClipboard(headline.inviteCode)
                                billboardCopied = true
                            },
                        )
                    }
                } else {
                    item("spacer") { Spacer(Modifier.height(if (isDesktopPlatform) 62.dp else 56.dp)) }
                }

                val onTap: (W2gRoomSummary) -> Unit = { room -> tapRoom(room) }
                if (state.searchQuery.isNotBlank()) {
                    shelf("results", "Results", rooms, gutter, onTap)
                } else {
                    shelf("watching", "Playing right now", watching, gutter, onTap)
                    shelf("chill", "Chill & quiet", chill, gutter, onTap)
                    shelf("packed", "Packed rooms", packed, gutter, onTap)
                    shelf("private", "Invite only", privateRooms, gutter, onTap)
                }
            }
        }

        // ── Floating top bar, transparent over the billboard ─────────────────────
        Column(
            Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(W2Cinema.copy(alpha = 0.95f), Color.Transparent),
                    ),
                )
                .statusBarsPadding()
                // The global desktop title bar is visible on this route (only the
                // player hides it), so no inset is needed for the window controls.
                .padding(start = gutter, end = gutter, top = 8.dp, bottom = 10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        "Back",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    "Watch Together",
                    color = Color.White,
                    fontSize = if (isDesktopPlatform) 20.sp else 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        Modifier.size(34.dp).clip(CircleShape)
                            .clickable {
                                searchOpen = !searchOpen
                                if (searchOpen) codeOpen = false else viewModel.updateSearchQuery("")
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (searchOpen) Icons.Filled.Close else Icons.Filled.Search,
                            "Search",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Box(
                        Modifier.size(34.dp).clip(CircleShape)
                            .clickable {
                                codeOpen = !codeOpen
                                if (codeOpen) searchOpen = false
                                codeError = null
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.Link,
                            "Join with a code",
                            tint = if (codeOpen) W2Accent else Color.White,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .height(32.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(W2Accent)
                            .clickable { showCreateSheet = true }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            Icons.Default.Add,
                            null,
                            tint = W2OnAccent,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            "Room",
                            color = W2OnAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            AnimatedVisibility(visible = searchOpen, enter = fadeIn(), exit = fadeOut()) {
                Box(Modifier.padding(top = 10.dp)) {
                    W2gSearchField(
                        value = state.searchQuery,
                        onValueChange = viewModel::updateSearchQuery,
                        placeholder = "Rooms, hosts, shows",
                        modifier = Modifier.fillMaxWidth().widthIn(max = 480.dp),
                    )
                }
            }

            AnimatedVisibility(visible = codeOpen, enter = fadeIn(), exit = fadeOut()) {
                Column(Modifier.padding(top = 10.dp)) {
                    W2gInlineField(
                        value = inviteCodeInput,
                        onValueChange = {
                            if (it.length <= 10) {
                                inviteCodeInput = it.uppercase()
                                codeError = null
                            }
                        },
                        placeholder = "ENTER ROOM CODE",
                        monospace = true,
                        modifier = Modifier.widthIn(max = 480.dp),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Go,
                        ),
                        keyboardActions = KeyboardActions(onGo = { joinByCode() }),
                        trailing = {
                            if (inviteCodeInput.isNotBlank()) {
                                Box(
                                    Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(W2Accent)
                                        .clickable(enabled = !isJoiningRoom) { joinByCode() },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Default.Check,
                                        "Join",
                                        tint = W2OnAccent,
                                        modifier = Modifier.size(15.dp),
                                    )
                                }
                            }
                        },
                    )
                    codeError?.let {
                        Spacer(Modifier.height(6.dp))
                        Text(it, color = W2Error, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    // ── Passcode prompt ───────────────────────────────────────────────────────────
    protectedRoom?.let { room ->
        AlertDialog(
            onDismissRequest = {
                if (!isJoiningRoom) { protectedRoom = null; joinPassword = ""; joinError = null }
            },
            containerColor = W2Tile,
            shape = RoundedCornerShape(8.dp),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Outlined.Lock, null, tint = W2Accent, modifier = Modifier.size(20.dp))
                    Text(
                        "Invite only",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp,
                    )
                }
            },
            text = {
                Column {
                    Text(
                        "\"${room.roomName}\" needs a passcode.",
                        color = W2Muted,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )
                    Spacer(Modifier.height(14.dp))
                    W2gInlineField(
                        value = joinPassword,
                        onValueChange = { joinPassword = it; joinError = null },
                        placeholder = "Passcode",
                        textAlign = TextAlign.Center,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = {
                            if (joinPassword.isNotBlank()) openRoom(room, joinPassword)
                        }),
                    )
                    joinError?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, color = W2Error, fontSize = 12.sp, lineHeight = 16.sp)
                    }
                }
            },
            confirmButton = {
                W2gPrimaryButton(
                    label = "Join",
                    onClick = {
                        if (joinPassword.isBlank()) joinError = "Passcode required."
                        else openRoom(room, joinPassword)
                    },
                    enabled = !isJoiningRoom,
                    loading = isJoiningRoom,
                    modifier = Modifier.width(120.dp),
                    height = 44.dp,
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { protectedRoom = null; joinPassword = ""; joinError = null },
                    enabled = !isJoiningRoom,
                ) {
                    Text("Cancel", color = W2Muted, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            },
        )
    }
}

/**
 * Full-bleed empty state. Flat on the cinema backdrop rather than inside a bordered
 * card — a card at this size read as a settings panel dropped into a black void.
 */
@Composable
private fun W2gLoungeEmptyState(
    isSearching: Boolean,
    onCreate: () -> Unit,
    onUseCode: () -> Unit,
) {
    Column(
        modifier = Modifier.widthIn(max = 460.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(W2Accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Outlined.Tv,
                null,
                tint = W2Accent,
                modifier = Modifier.size(34.dp),
            )
        }
        Spacer(Modifier.height(22.dp))
        Text(
            if (isSearching) "Nothing matches that" else "The lounge is empty",
            color = Color.White,
            fontSize = if (isDesktopPlatform) 26.sp else 22.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.6).sp,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            if (isSearching)
                "Try a different name, host, or code."
            else
                "Pull up a room, pick something to watch, and drop the code to your friends.",
            color = W2Muted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 380.dp),
        )
        Spacer(Modifier.height(26.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .height(46.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(W2Accent)
                    .clickable(onClick = onCreate)
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Icon(Icons.Default.Add, null, tint = W2OnAccent, modifier = Modifier.size(19.dp))
                Text(
                    "Start a Room",
                    color = W2OnAccent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(
                modifier = Modifier
                    .height(46.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .clickable(onClick = onUseCode)
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Icon(
                    Icons.Outlined.Link,
                    null,
                    tint = Color.White,
                    modifier = Modifier.size(17.dp),
                )
                Text(
                    "Use a code",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

/** One horizontal shelf. Skipped entirely when the category is empty. */
private fun androidx.compose.foundation.lazy.LazyListScope.shelf(
    key: String,
    title: String,
    rooms: List<W2gRoomSummary>,
    gutter: androidx.compose.ui.unit.Dp,
    onRoomClick: (W2gRoomSummary) -> Unit,
) {
    if (rooms.isEmpty()) return
    item(key) {
        Column {
            W2gShelfHeader(
                title = title,
                count = rooms.size,
                modifier = Modifier.padding(horizontal = gutter),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = gutter),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(rooms, key = { it.inviteCode }) { room ->
                    W2gRoomTile(
                        roomName = room.roomName.ifBlank { "Watch Room" },
                        posterUrl = room.animePoster,
                        nowPlaying = room.animeTitle,
                        hostName = room.hostUsername,
                        watching = room.memberCount,
                        isPrivate = room.hasPassword,
                        onClick = { onRoomClick(room) },
                    )
                }
            }
        }
    }
}
