package com.r3ap3redit.anisurgex.screens.w2g

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import com.r3ap3redit.anisurgex.screens.settings.DockFrostCardBrush
import com.r3ap3redit.anisurgex.screens.settings.DockFrostCardHoverBrush
import com.r3ap3redit.anisurgex.screens.settings.DockFrostBorderBrush
import com.r3ap3redit.anisurgex.screens.settings.DockFrostHoverBorderBrush
import com.r3ap3redit.anisurgex.screens.settings.DockFrostWellBg
import com.r3ap3redit.anisurgex.screens.settings.DockFrostWellBorder
import com.r3ap3redit.anisurgex.data.models.W2gRoomSummary
import com.r3ap3redit.anisurgex.theme.AppColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun W2gRoomListScreen(
    viewModel: W2gViewModel,
    onRoomClick: (String, Boolean) -> Unit,
    onBack: () -> Unit,
    onExit: () -> Unit = {},
) {
    val state by viewModel.state.collectAsState()
    val scope = rememberCoroutineScope()
    var showCreateSheet by remember { mutableStateOf(false) }
    var protectedRoom by remember { mutableStateOf<W2gRoomSummary?>(null) }
    var joinPassword by remember { mutableStateOf("") }
    var joinError by remember { mutableStateOf<String?>(null) }
    var isJoiningRoom by remember { mutableStateOf(false) }
    var inviteCodeInput by remember { mutableStateOf("") }

    fun joinAndNavigate(room: W2gRoomSummary, password: String? = null) {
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
                .onFailure {
                    joinError = it.message ?: "Failed to join room"
                }
        }
    }

    fun joinByCode() {
        val code = inviteCodeInput.trim()
        if (code.isBlank() || isJoiningRoom) return
        isJoiningRoom = true
        joinError = null
        scope.launch {
            val result = viewModel.joinRoom(code, null)
            isJoiningRoom = false
            result
                .onSuccess {
                    inviteCodeInput = ""
                    onRoomClick(code, false)
                }
                .onFailure {
                    joinError = it.message ?: "Could not join that room"
                }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.startRoomAutoRefresh()
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.stopRoomAutoRefresh() }
    }

    if (showCreateSheet) {
        W2gCreateRoomSheet(
            viewModel = viewModel,
            onRoomCreated = { code ->
                showCreateSheet = false
                onRoomClick(code, false)
            },
            onDismiss = { showCreateSheet = false },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(AppColors.accent),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Surge2Gether",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            letterSpacing = (-0.3).sp,
                            color = AppColors.text,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DockFrostCardBrush)
                            .border(BorderStroke(1.dp, DockFrostBorderBrush), CircleShape),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = AppColors.text, modifier = Modifier.size(18.dp))
                    }
                },
                actions = {
                    Row(
                        modifier = Modifier.padding(end = if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) 110.dp else 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = { showCreateSheet = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.accent,
                                contentColor = AppColors.onAccent,
                            ),
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp),
                        ) {
                            Icon(Icons.Outlined.PlayArrow, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Create", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = AppColors.text,
                ),
            )
        },
        containerColor = AppColors.background,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) 40.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Liquid Frosted Search Bar
            var isSearchFocused by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .height(50.dp)
                    .padding(top = 2.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(DockFrostCardBrush)
                    .border(
                        BorderStroke(
                            1.dp,
                            if (isSearchFocused) Brush.verticalGradient(
                                listOf(
                                    AppColors.accent.copy(alpha = 0.7f),
                                    AppColors.accent.copy(alpha = 0.25f),
                                )
                            ) else DockFrostBorderBrush,
                        ),
                        RoundedCornerShape(999.dp),
                    )
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Outlined.Search,
                        contentDescription = null,
                        tint = if (isSearchFocused) AppColors.accent else AppColors.textDim,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = state.searchQuery,
                        onValueChange = viewModel::updateSearchQuery,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = AppColors.text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        cursorBrush = SolidColor(AppColors.accent),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { isSearchFocused = it.isFocused },
                        decorationBox = { innerTextField ->
                            if (state.searchQuery.isEmpty()) {
                                Text(
                                    "Search rooms or shows…",
                                    color = AppColors.textDim,
                                    fontSize = 14.sp,
                                )
                            }
                            innerTextField()
                        },
                    )
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.updateSearchQuery("") },
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(
                                Icons.Outlined.Clear,
                                contentDescription = "Clear",
                                tint = AppColors.textDim,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            JoinByCodeRow(
                value = inviteCodeInput,
                onValueChange = { inviteCodeInput = it; joinError = null },
                onJoin = { joinByCode() },
                isJoining = isJoiningRoom,
                error = joinError?.takeIf { state.filteredRooms.isEmpty() || inviteCodeInput.isNotBlank() },
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(bottom = 16.dp),
            )

            if (!state.isLoadingRooms && state.filteredRooms.isNotEmpty()) {
                RoomListSummary(
                    roomCount = state.filteredRooms.size,
                    isFiltered = state.searchQuery.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .padding(bottom = 12.dp),
                )
            }

            when {
                state.isLoadingRooms -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AppColors.accent, strokeWidth = 2.dp)
                    }
                }
                state.filteredRooms.isEmpty() -> {
                    EmptyRoomsState(
                        isSearching = state.searchQuery.isNotBlank(),
                        query = state.searchQuery,
                        onCreateRoom = { showCreateSheet = true },
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.filteredRooms, key = { it.inviteCode }) { room ->
                            Box(Modifier.animateItem()) {
                                RoomCard(
                                    room = room,
                                    onClick = {
                                        if (room.hasPassword) {
                                            protectedRoom = room
                                            joinPassword = ""
                                            joinError = null
                                        } else {
                                            joinAndNavigate(room)
                                        }
                                    },
                                )
                            }
                        }
                        item { Spacer(Modifier.height(24.dp)) }
                    }
                }
            }
        }
    }

    protectedRoom?.let { room ->
        AlertDialog(
            onDismissRequest = {
                if (!isJoiningRoom) {
                    protectedRoom = null
                    joinPassword = ""
                    joinError = null
                }
            },
            title = {
                Text(
                    "Enter Room Password",
                    color = AppColors.text,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
            },
            text = {
                Column {
                    Text(
                        room.roomName,
                        color = AppColors.textMuted,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DockFrostWellBg)
                            .border(DockFrostWellBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        BasicTextField(
                            value = joinPassword,
                            onValueChange = {
                                joinPassword = it
                                joinError = null
                            },
                            singleLine = true,
                            textStyle = TextStyle(color = AppColors.text, fontSize = 14.sp),
                            cursorBrush = SolidColor(AppColors.accent),
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth(),
                            decorationBox = { inner ->
                                if (joinPassword.isEmpty()) {
                                    Text("Password", color = AppColors.textDim, fontSize = 14.sp)
                                }
                                inner()
                            },
                        )
                    }
                    joinError?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, color = AppColors.error, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (joinPassword.isBlank()) {
                            joinError = "Password required"
                        } else {
                            joinAndNavigate(room, joinPassword)
                        }
                    },
                    enabled = !isJoiningRoom,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent, contentColor = AppColors.onAccent),
                ) {
                    Text(if (isJoiningRoom) "Joining…" else "Join", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        protectedRoom = null
                        joinPassword = ""
                        joinError = null
                    },
                    enabled = !isJoiningRoom,
                ) {
                    Text("Cancel", color = AppColors.textMuted)
                }
            },
            containerColor = Color(0xF212131A),
            shape = RoundedCornerShape(22.dp),
        )
    }
}

@Composable
private fun JoinByCodeRow(
    value: String,
    onValueChange: (String) -> Unit,
    onJoin: () -> Unit,
    isJoining: Boolean,
    error: String?,
    modifier: Modifier = Modifier,
) {
    var isCodeFocused by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(DockFrostCardBrush)
                .border(
                    BorderStroke(
                        1.dp,
                        if (isCodeFocused) Brush.verticalGradient(
                            listOf(
                                AppColors.accent.copy(alpha = 0.7f),
                                AppColors.accent.copy(alpha = 0.25f),
                            )
                        ) else DockFrostBorderBrush,
                    ),
                    RoundedCornerShape(999.dp),
                )
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                Icons.Outlined.Link,
                null,
                tint = if (isCodeFocused) AppColors.accent else AppColors.textDim,
                modifier = Modifier.size(18.dp),
            )
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = AppColors.text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                ),
                cursorBrush = SolidColor(AppColors.accent),
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { isCodeFocused = it.isFocused },
                decorationBox = { inner ->
                    if (value.isEmpty()) {
                        Text("Enter invite code to join…", color = AppColors.textDim, fontSize = 14.sp)
                    }
                    inner()
                },
            )
            Button(
                onClick = onJoin,
                enabled = value.isNotBlank() && !isJoining,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (value.isNotBlank()) AppColors.accent else Color.White.copy(alpha = 0.08f),
                    contentColor = if (value.isNotBlank()) AppColors.onAccent else AppColors.textDim,
                    disabledContainerColor = Color.White.copy(alpha = 0.04f),
                    disabledContentColor = AppColors.textDim.copy(alpha = 0.4f),
                ),
                shape = RoundedCornerShape(999.dp),
                contentPadding = PaddingValues(horizontal = 20.dp),
                modifier = Modifier.height(38.dp),
            ) {
                Text(if (isJoining) "…" else "Join", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
        error?.let {
            Spacer(Modifier.height(6.dp))
            Text(it, color = AppColors.error, fontSize = 12.sp, modifier = Modifier.padding(start = 16.dp))
        }
    }
}

@Composable
private fun RoomListSummary(
    roomCount: Int,
    isFiltered: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = if (isFiltered) "Search Results" else "Active Watch Parties",
                color = AppColors.text,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp,
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(DockFrostWellBg)
                    .border(DockFrostWellBorder, RoundedCornerShape(999.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "$roomCount",
                    color = AppColors.textDim,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFF10B981).copy(alpha = 0.12f))
                .border(BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.35f)), RoundedCornerShape(999.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF10B981)),
            )
            Spacer(Modifier.width(6.dp))
            Text("Live", color = Color(0xFF34D399), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EmptyRoomsState(
    isSearching: Boolean,
    query: String,
    onCreateRoom: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(top = if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) 48.dp else 32.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(DockFrostCardBrush)
                    .border(BorderStroke(1.dp, DockFrostBorderBrush), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Tv, null, tint = AppColors.accent, modifier = Modifier.size(32.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text(
                if (isSearching) "No matches found" else "No active rooms yet",
                color = AppColors.text,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (isSearching) "Nothing matching \"$query\". Try another code or start a new watch party."
                else "Host a private watch party and invite friends with a code to watch in real-time sync.",
                color = AppColors.textMuted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onCreateRoom,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.accent,
                    contentColor = AppColors.onAccent,
                ),
                shape = RoundedCornerShape(999.dp),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 12.dp),
            ) {
                Icon(Icons.Outlined.PlayArrow, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "Create Room",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                )
            }
        }
    }
}

@Composable
private fun RoomCard(
    room: W2gRoomSummary,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (isHovered) DockFrostCardHoverBrush else DockFrostCardBrush)
            .border(
                BorderStroke(
                    1.dp,
                    if (isHovered) DockFrostHoverBorderBrush else DockFrostBorderBrush,
                ),
                RoundedCornerShape(18.dp),
            )
            .hoverable(interactionSource)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(width = 68.dp, height = 72.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF161822))
                .border(DockFrostWellBorder, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            val poster = room.animePoster
            if (!poster.isNullOrBlank()) {
                AsyncImage(
                    model = poster,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Icon(Icons.Outlined.Group, null, tint = AppColors.textDim, modifier = Modifier.size(28.dp))
            }
            if (room.hasPassword) {
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC000000))
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Lock, null, tint = Color(0xFFFBBF24), modifier = Modifier.size(12.dp))
                }
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                room.roomName.ifBlank { "Watch room" },
                color = AppColors.text,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = (-0.2).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                listOfNotNull(
                    room.hostUsername?.takeIf { it.isNotBlank() }?.let { "Host · $it" },
                    room.animeTitle?.takeIf { it.isNotBlank() },
                ).joinToString("  ·  ").ifBlank { "Open room" },
                color = AppColors.textMuted,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetaPill("${room.memberCount} watching")
            }
        }
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (isHovered) AppColors.accent else Color.White.copy(alpha = 0.08f))
                .border(
                    BorderStroke(
                        1.dp,
                        if (isHovered) Color.White.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.12f),
                    ),
                    CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Outlined.PlayArrow,
                contentDescription = "Join room",
                tint = if (isHovered) AppColors.onAccent else AppColors.accent,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun MetaPill(text: String) {
    Text(
        text,
        color = AppColors.textDim,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(DockFrostWellBg)
            .border(DockFrostWellBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

