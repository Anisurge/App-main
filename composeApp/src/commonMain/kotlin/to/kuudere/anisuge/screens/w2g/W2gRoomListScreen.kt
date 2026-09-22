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
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import com.r3ap3redit.anisurgex.screens.watch.MizukiPlayerTokens
import com.r3ap3redit.anisurgex.data.models.W2gRoomSummary
import com.r3ap3redit.anisurgex.theme.AppColors

private val W2gAmberGoldBrush = Brush.linearGradient(
    listOf(
        Color(0xFFF59E0B),
        Color(0xFFD97706),
    ),
)
private val W2gAmberGlowBorder = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.55f))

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
    var filterTab by remember { mutableStateOf("all") }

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
                        Text(
                            "Surge2Gether",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            letterSpacing = (-0.3).sp,
                            color = Color.White,
                        )
                        Spacer(Modifier.width(8.dp))
                        val liveCount = state.rooms.size
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0xFF10B981).copy(alpha = 0.14f))
                                .border(BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.40f)), RoundedCornerShape(999.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Box(
                                Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981)),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                if (liveCount > 0) "$liveCount Live" else "Live",
                                color = Color(0xFF34D399),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MizukiPlayerTokens.Glass)
                            .border(BorderStroke(1.dp, MizukiPlayerTokens.Border), CircleShape),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = AppColors.text, modifier = Modifier.size(18.dp))
                    }
                },
                actions = {
                    Row(
                        modifier = Modifier.padding(end = if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) 110.dp else 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val createInteraction = remember { MutableInteractionSource() }
                        val isCreatePressed by createInteraction.collectIsPressedAsState()
                        val isCreateHovered by createInteraction.collectIsHoveredAsState()
                        val createScale by animateFloatAsState(
                            targetValue = when {
                                isCreatePressed -> 0.92f
                                isCreateHovered -> 1.05f
                                else -> 1.0f
                            },
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow,
                            ),
                            label = "w2gCreateBtnScale",
                        )

                        Row(
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = createScale
                                    scaleY = createScale
                                }
                                .clip(RoundedCornerShape(999.dp))
                                .background(W2gAmberGoldBrush)
                                .border(W2gAmberGlowBorder, RoundedCornerShape(999.dp))
                                .clickable(
                                    interactionSource = createInteraction,
                                    indication = null,
                                ) { showCreateSheet = true }
                                .padding(horizontal = 16.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Outlined.PlayArrow,
                                contentDescription = null,
                                tint = Color(0xFF0F1115),
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "Create",
                                color = Color(0xFF0F1115),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = AppColors.text,
                ),
            )
        },
        containerColor = Color.Transparent,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .background(AppColors.backgroundGradient)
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
                    .background(MizukiPlayerTokens.Glass)
                    .border(
                        BorderStroke(
                            1.dp,
                            if (isSearchFocused) Brush.verticalGradient(
                                listOf(
                                    Color(0xFFF59E0B).copy(alpha = 0.8f),
                                    Color(0xFFD97706).copy(alpha = 0.35f),
                                )
                            ) else SolidColor(MizukiPlayerTokens.Border),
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
                    .padding(bottom = 12.dp),
            )

            // Lobby filter category pills matching mizuki-w2g-design
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "all" to "All Rooms",
                    "public" to "Public",
                    "protected" to "Passcode",
                ).forEach { (key, label) ->
                    val isSelected = filterTab == key
                    val pillInteraction = remember { MutableInteractionSource() }
                    val isPillPressed by pillInteraction.collectIsPressedAsState()
                    val isPillHovered by pillInteraction.collectIsHoveredAsState()
                    val pillScale by animateFloatAsState(
                        targetValue = when {
                            isPillPressed -> 0.92f
                            isSelected -> 1.05f
                            isPillHovered -> 1.02f
                            else -> 1.0f
                        },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                        label = "w2gFilterPillScale",
                    )

                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = pillScale
                                scaleY = pillScale
                            }
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (isSelected) AppColors.accent.copy(alpha = 0.16f) else MizukiPlayerTokens.Glass)
                            .border(
                                if (isSelected) BorderStroke(
                                    1.dp,
                                    AppColors.accent.copy(alpha = 0.55f),
                                ) else BorderStroke(1.dp, MizukiPlayerTokens.Border),
                                RoundedCornerShape(999.dp),
                            )
                            .clickable(
                                interactionSource = pillInteraction,
                                indication = null,
                            ) { filterTab = key }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            label,
                            color = if (isSelected) Color(0xFFFBBF24) else AppColors.textDim,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }
            }

            val displayedRooms = remember(state.filteredRooms, filterTab) {
                state.filteredRooms.filter { room ->
                    when (filterTab) {
                        "public" -> !room.hasPassword
                        "protected" -> room.hasPassword
                        else -> true
                    }
                }
            }

            if (!state.isLoadingRooms && displayedRooms.isNotEmpty()) {
                RoomListSummary(
                    roomCount = displayedRooms.size,
                    isFiltered = state.searchQuery.isNotBlank() || filterTab != "all",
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
                displayedRooms.isEmpty() -> {
                    EmptyRoomsState(
                        isSearching = state.searchQuery.isNotBlank() || filterTab != "all",
                        query = state.searchQuery,
                        onCreateRoom = { showCreateSheet = true },
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(displayedRooms, key = { it.inviteCode }) { room ->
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
                            .background(MizukiPlayerTokens.Glass)
                            .border(BorderStroke(1.dp, MizukiPlayerTokens.Border), RoundedCornerShape(12.dp))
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
                .background(MizukiPlayerTokens.Glass)
                .border(
                    BorderStroke(
                        1.dp,
                        if (isCodeFocused) Brush.verticalGradient(
                            listOf(
                                Color(0xFFF59E0B).copy(alpha = 0.8f),
                                Color(0xFFD97706).copy(alpha = 0.35f),
                            )
                        ) else SolidColor(MizukiPlayerTokens.Border),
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
                tint = if (isCodeFocused) Color(0xFFF59E0B) else AppColors.textDim,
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
                cursorBrush = SolidColor(Color(0xFFF59E0B)),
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
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (value.isNotBlank()) W2gAmberGoldBrush else SolidColor(Color.White.copy(alpha = 0.08f)))
                    .border(
                        if (value.isNotBlank()) W2gAmberGlowBorder else BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)),
                        RoundedCornerShape(999.dp),
                    )
                    .clickable(enabled = value.isNotBlank() && !isJoining) { onJoin() }
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (isJoining) "…" else "Join",
                    color = if (value.isNotBlank()) Color(0xFF0F1115) else AppColors.textDim,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                )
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
                    .background(MizukiPlayerTokens.Glass)
                    .border(BorderStroke(1.dp, MizukiPlayerTokens.Border), RoundedCornerShape(999.dp))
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
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Color(0xFFF59E0B).copy(alpha = 0.22f),
                                Color(0x00F59E0B),
                            )
                        )
                    )
                    .background(MizukiPlayerTokens.Glass)
                    .border(BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.35f)), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.Tv,
                    contentDescription = null,
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(34.dp),
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                if (isSearching) "No matches found" else "No active rooms yet",
                color = Color.White,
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
            val emptyCreateInteraction = remember { MutableInteractionSource() }
            val isEmptyPressed by emptyCreateInteraction.collectIsPressedAsState()
            val isEmptyHovered by emptyCreateInteraction.collectIsHoveredAsState()
            val emptyBtnScale by animateFloatAsState(
                targetValue = when {
                    isEmptyPressed -> 0.93f
                    isEmptyHovered -> 1.04f
                    else -> 1.0f
                },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                label = "emptyCreateScale",
            )

            Row(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = emptyBtnScale
                        scaleY = emptyBtnScale
                    }
                    .clip(RoundedCornerShape(999.dp))
                    .background(W2gAmberGoldBrush)
                    .border(W2gAmberGlowBorder, RoundedCornerShape(999.dp))
                    .clickable(
                        interactionSource = emptyCreateInteraction,
                        indication = null,
                    ) { onCreateRoom() }
                    .padding(horizontal = 26.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Outlined.PlayArrow,
                    contentDescription = null,
                    tint = Color(0xFF0F1115),
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Create Watch Party",
                    color = Color(0xFF0F1115),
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
    val isPressed by interactionSource.collectIsPressedAsState()
    val cardScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.96f
            isHovered -> 1.025f
            else -> 1.0f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "w2gRoomCardScale",
    )

    val infiniteTransition = rememberInfiniteTransition()
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = cardScale
                scaleY = cardScale
            }
            .clip(RoundedCornerShape(20.dp))
            .background(if (isHovered) MizukiPlayerTokens.GlassLight else MizukiPlayerTokens.Glass)
            .border(
                BorderStroke(
                    1.dp,
                    if (isHovered) Brush.verticalGradient(
                        listOf(
                            Color(0xFFF59E0B).copy(alpha = 0.50f),
                            Color(0xFFF59E0B).copy(alpha = 0.15f),
                        )
                    ) else SolidColor(MizukiPlayerTokens.Border),
                ),
                RoundedCornerShape(20.dp),
            )
            .hoverable(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        // 16:9 Anime Banner with bottom vignette fade
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp)
                .background(Color(0xFF101218)),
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
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1A1D26), Color(0xFF0F1117))
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Tv, null, tint = Color.White.copy(alpha = 0.25f), modifier = Modifier.size(36.dp))
                }
            }

            // Dark Vignette Gradient matching mizuki-w2g-design
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color(0x660A0C10),
                                Color(0xFA0E1017),
                            )
                        )
                    )
            )

            // LIVE Pill at top-start
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 10.dp, start = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xCC0A0C10))
                    .border(BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.45f)), RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 3.5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981).copy(alpha = pulseAlpha)),
                )
                Text(
                    "LIVE",
                    color = Color(0xFF34D399),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                )
            }

            // Passcode Pill at top-end if room is protected
            if (room.hasPassword) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xCC0A0C10))
                        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 3.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Outlined.Lock, null, tint = Color(0xFFFBBF24), modifier = Modifier.size(12.dp))
                    Text(
                        "Passcode",
                        color = Color(0xFFE2E8F0),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        // Room Card Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Anime & Room Title
            val displayTitle = room.animeTitle?.takeIf { it.isNotBlank() } ?: room.roomName.ifBlank { "Watch Room" }
            Column {
                Text(
                    text = displayTitle,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    letterSpacing = (-0.2).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!room.animeTitle.isNullOrBlank() && room.roomName.isNotBlank() && room.roomName != room.animeTitle) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = room.roomName,
                        color = AppColors.textMuted,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Host cluster & member count
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF281F12))
                            .border(BorderStroke(1.5.dp, Color(0xFFF59E0B)), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("👑", fontSize = 11.sp)
                    }
                    Text(
                        room.hostUsername?.takeIf { it.isNotBlank() }?.let { "Host · $it" } ?: "Host",
                        color = AppColors.textMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(MizukiPlayerTokens.Glass)
                        .border(BorderStroke(1.dp, MizukiPlayerTokens.Border), RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Outlined.Group, null, tint = AppColors.textDim, modifier = Modifier.size(12.dp))
                    Text(
                        "${room.memberCount} Watching",
                        color = AppColors.text,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            // Footer row with micro-pills & play button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MetaMicroPill(if (room.hasPassword) "Private" else "Public")
                    MetaMicroPill("Synced")
                    MetaMicroPill("1080p")
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            if (isHovered) Brush.linearGradient(
                                listOf(Color(0xFFF59E0B), Color(0xFFD97706))
                            ) else SolidColor(Color(0xFFF59E0B).copy(alpha = 0.16f))
                        )
                        .border(
                            BorderStroke(
                                1.dp,
                                if (isHovered) Color.White.copy(alpha = 0.5f) else Color(0xFFF59E0B).copy(alpha = 0.45f),
                            ),
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Outlined.PlayArrow,
                        contentDescription = "Join room",
                        tint = if (isHovered) Color.Black else Color(0xFFFBBF24),
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MetaMicroPill(text: String) {
    Text(
        text,
        color = AppColors.textDim,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 2.5.dp),
    )
}

