package com.r3ap3redit.anisurgex.screens.w2g

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.data.models.W2gRoomCreateRequest
import com.r3ap3redit.anisurgex.screens.watch.MizukiSheetHeader
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiExpandableContent
import com.r3ap3redit.anisurgex.ui.MizukiSquircleShape
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.safeClearFocus
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import kotlinx.coroutines.launch

/*
 * New room sheet — standard app sheet: Mizuki glass container, MizukiSheetHeader,
 * 20dp horizontal padding, 14dp section rhythm, Dock Frost cards for the groups.
 */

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
    val reduceMotion = rememberMizukiReduceMotion()

    var roomName by remember { mutableStateOf("") }
    var enablePasscode by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var strictHostControl by remember { mutableStateOf(true) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun submit() {
        if (roomName.isBlank()) { error = "Give the room a name."; return }
        if (enablePasscode && password.isBlank()) { error = "Set a passcode or turn it off."; return }
        focusManager.safeClearFocus(force = true)
        isLoading = true
        error = null
        scope.launch {
            val code = viewModel.createRoom(
                W2gRoomCreateRequest(
                    roomName = roomName.trim(),
                    password = if (enablePasscode) password.takeIf { it.isNotBlank() } else null,
                ),
            )
            isLoading = false
            if (code != null) onRoomCreated(code) else error = "Couldn't create the room. Try again."
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            focusManager.safeClearFocus(force = true)
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = AppColors.surface,
        scrimColor = Color.Black.copy(alpha = 0.62f),
        dragHandle = { BottomSheetDefaults.DragHandle(color = AppColors.textDim) },
    ) {
        val sheetScroll = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(sheetScroll)
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            MizukiSheetHeader(
                title = "New Watch Room",
                subtitle = "Playback, episodes and chat stay in sync for everyone who joins",
                icon = W2gIcons.Tv,
                onClose = {
                    focusManager.safeClearFocus(force = true)
                    onDismiss()
                },
            )

            // ── Room name ─────────────────────────────────────────────────────────
            W2gCard(modifier = Modifier.mizukiCardEntrance(index = 0, key = "w2gCreateName", reduceMotion = reduceMotion)) {
                W2gSectionHeader(W2gIcons.Tv, "Room name")
                Spacer(Modifier.height(12.dp))
                W2gInlineField(
                    value = roomName,
                    onValueChange = { if (it.length <= 40) { roomName = it; error = null } },
                    placeholder = "Saturday Anime Night",
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Shown to anyone browsing open rooms.",
                    color = W2Muted,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                )
            }

            // ── Privacy ───────────────────────────────────────────────────────────
            W2gCard(modifier = Modifier.mizukiCardEntrance(index = 1, key = "w2gCreatePrivacy", reduceMotion = reduceMotion)) {
                W2gSectionHeader(W2gIcons.Lock, "Privacy")
                Spacer(Modifier.height(12.dp))
                W2gToggleRow(
                    icon = W2gIcons.Lock,
                    title = "Require a passcode",
                    subtitle = if (enablePasscode)
                        "Only people with the passcode and the room code can join."
                    else
                        "Anyone with the room code can join.",
                    checked = enablePasscode,
                    onCheckedChange = {
                        enablePasscode = it
                        if (!it) password = ""
                        error = null
                    },
                )
                MizukiExpandableContent(visible = enablePasscode, reduceMotion = reduceMotion) {
                    Column {
                        W2gRowDivider()
                        W2gInlineField(
                            value = password,
                            onValueChange = { password = it; error = null },
                            placeholder = "Passcode",
                            visualTransformation = if (showPassword) VisualTransformation.None
                            else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(onDone = { focusManager.safeClearFocus() }),
                            trailing = {
                                if (password.isNotEmpty()) {
                                    Icon(
                                        if (showPassword) W2gIcons.Hidden
                                        else W2gIcons.Visible,
                                        contentDescription = if (showPassword) "Hide passcode" else "Show passcode",
                                        tint = W2Muted,
                                        modifier = Modifier
                                            .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                                            .tvFocusableClick(
                                                shape = CircleShape,
                                                onClick = { showPassword = !showPassword },
                                            ),
                                    )
                                }
                            },
                        )
                    }
                }
            }

            // ── Playback ──────────────────────────────────────────────────────────
            // Host-only playback is currently always on and not configurable: the
            // create payload carries just room_name + password, and the server gates
            // play/pause/seek/change_episode on host unconditionally. Shown as a fact,
            // not a switch.
            W2gCard(modifier = Modifier.mizukiCardEntrance(index = 2, key = "w2gCreatePlayback", reduceMotion = reduceMotion)) {
                W2gSectionHeader(W2gIcons.Shield, "Playback control")
                Spacer(Modifier.height(12.dp))
                W2gRow(
                    title = "You control playback",
                    subtitle = "Only the host can play, pause, seek and change episodes.",
                    icon = W2gIcons.Play,
                    iconColor = W2Host,
                    trailing = { W2gStatusPill("Always on", W2Live, showDot = false) },
                )
            }

            W2gComingSoon(
                note = "Shared playback control needs server support.",
            ) {
                W2gCard {
                    W2gSectionHeader(W2gIcons.Group, "Let everyone control")
                    Spacer(Modifier.height(12.dp))
                    W2gRow(
                        title = "Anyone can pause or seek",
                        subtitle = "Hand playback to the whole room instead of just the host.",
                        icon = W2gIcons.Group,
                        trailing = {
                            MiuixSwitch(
                                checked = false,
                                onCheckedChange = null,
                            )
                        },
                    )
                }
            }

            error?.let {
                Text(it, color = W2Error, fontSize = 13.sp, lineHeight = 17.sp)
            }

            W2gPrimaryButton(
                label = if (isLoading) "Creating room…" else "Create Watch Room",
                onClick = { submit() },
                enabled = roomName.isNotBlank() && (!enablePasscode || password.isNotBlank()),
                loading = isLoading,
                icon = W2gIcons.Play,
            )
        }
    }
}

/** Toggle row matching the settings/security card rows. */
@Composable
private fun W2gToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    iconColor: Color = W2Accent,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .mizukiPressFeedback(interaction, pressedScale = 0.99f, hoveredScale = 1.0f, reduceMotion = reduceMotion)
            .hoverable(interaction)
            .tvFocusableClick(
                shape = MizukiSquircleShape(12.dp),
                interactionSource = interaction,
                onClick = { onCheckedChange(!checked) },
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        W2gIconBadge(icon, iconColor)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = W2Text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = W2Muted, fontSize = 12.sp, lineHeight = 16.sp)
        }
        Spacer(Modifier.width(8.dp))
        MiuixSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}
