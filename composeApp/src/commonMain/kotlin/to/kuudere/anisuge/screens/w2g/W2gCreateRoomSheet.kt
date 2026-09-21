package com.r3ap3redit.anisurgex.screens.w2g

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.r3ap3redit.anisurgex.data.models.W2gRoomCreateRequest
import com.r3ap3redit.anisurgex.screens.settings.DockFrostWellBg
import com.r3ap3redit.anisurgex.screens.settings.DockFrostWellBorder
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.safeClearFocus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun W2gCreateRoomSheet(
    viewModel: W2gViewModel,
    onRoomCreated: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var roomName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var isNameFocused by remember { mutableStateOf(false) }
    var isPasswordFocused by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = {
            focusManager.safeClearFocus(force = true)
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = Color(0xF80B0C10),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                Modifier
                    .padding(vertical = 12.dp)
                    .width(44.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.22f)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(AppColors.accent),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Create Watch Party",
                    color = AppColors.text,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "You'll be the room host. Pick your favorite anime and stream together in synchronized sync.",
                color = AppColors.textMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )

            Spacer(Modifier.height(22.dp))

            // Room Name Field with Focus Glow
            Text(
                "Room Name",
                color = AppColors.text,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(DockFrostWellBg)
                    .border(
                        if (isNameFocused) BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    AppColors.accent.copy(alpha = 0.7f),
                                    AppColors.accent.copy(alpha = 0.25f),
                                )
                            )
                        ) else DockFrostWellBorder,
                        RoundedCornerShape(14.dp),
                    )
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Outlined.Group,
                        null,
                        tint = if (isNameFocused) AppColors.accent else AppColors.textDim,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = roomName,
                        onValueChange = {
                            roomName = it
                            error = null
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = AppColors.text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        cursorBrush = SolidColor(AppColors.accent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { isNameFocused = it.isFocused },
                        decorationBox = { inner ->
                            if (roomName.isEmpty()) {
                                Text("e.g. Friday Night Binge", color = AppColors.textDim, fontSize = 14.sp)
                            }
                            inner()
                        },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Optional Password Field
            Text(
                "Password (Optional)",
                color = AppColors.text,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                "Leave blank for an open, public watch party.",
                color = AppColors.textDim,
                fontSize = 11.sp,
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(DockFrostWellBg)
                    .border(
                        if (isPasswordFocused) BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    AppColors.accent.copy(alpha = 0.7f),
                                    AppColors.accent.copy(alpha = 0.25f),
                                )
                            )
                        ) else DockFrostWellBorder,
                        RoundedCornerShape(14.dp),
                    )
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Outlined.Lock,
                        null,
                        tint = if (isPasswordFocused) AppColors.accent else AppColors.textDim,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            error = null
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = AppColors.text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        cursorBrush = SolidColor(AppColors.accent),
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.safeClearFocus() }),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { isPasswordFocused = it.isFocused },
                        decorationBox = { inner ->
                            if (password.isEmpty()) {
                                Text("Room passcode", color = AppColors.textDim, fontSize = 14.sp)
                            }
                            inner()
                        },
                    )
                    if (password.isNotEmpty()) {
                        IconButton(
                            onClick = { showPassword = !showPassword },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password",
                                tint = AppColors.textMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            if (error != null) {
                Spacer(Modifier.height(10.dp))
                Text(error!!, color = AppColors.error, fontSize = 13.sp)
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    if (roomName.isBlank()) {
                        error = "Room name is required"
                        return@Button
                    }
                    isLoading = true
                    error = null
                    scope.launch {
                        val request = W2gRoomCreateRequest(
                            roomName = roomName.trim(),
                            password = password.takeIf { it.isNotBlank() },
                        )
                        val code = viewModel.createRoom(request)
                        isLoading = false
                        if (code != null) {
                            onRoomCreated(code)
                        } else {
                            error = "Failed to create room"
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.accent,
                    contentColor = AppColors.onAccent,
                    disabledContainerColor = AppColors.accent.copy(alpha = 0.45f),
                    disabledContentColor = AppColors.onAccent.copy(alpha = 0.72f),
                ),
                enabled = !isLoading,
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = AppColors.onAccent,
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    if (isLoading) "Creating…" else "Create Room",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
        }
    }
}
