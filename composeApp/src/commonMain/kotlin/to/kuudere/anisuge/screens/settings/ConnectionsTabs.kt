package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import com.r3ap3redit.anisurgex.ui.Button
import com.r3ap3redit.anisurgex.ui.ButtonDefaults
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.ic_discord
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.platform.DiscordRichPresenceManager
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.safeClearFocus
import org.jetbrains.compose.resources.painterResource
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
internal fun DiscordRichPresenceTab(
    uiState: SettingsUiState,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onStartLogin: () -> Unit,
    onRefreshConnection: () -> Unit,
    onConnectDiscordChannel: () -> Unit,
    onDisconnectDiscordChannel: () -> Unit,
) {
    val manager = DiscordRichPresenceManager
    val availability = manager.availability
    val loggedIn = manager.isAuthenticated || !uiState.discordToken.isNullOrBlank()
    val connected = loggedIn && uiState.discordRichPresence && availability.supported

    LaunchedEffect(Unit) { onRefreshConnection() }

    SettingsAdaptiveColumns(
        left = {
        DiscordOptionCard(
            icon = painterResource(Res.drawable.ic_discord),
            title = "Connect for RPC",
            status = if (connected) "RPC connected" else "RPC not connected",
            actionLabel = if (connected) "Disconnect" else "Connect",
            action = if (!loggedIn) onStartLogin else if (connected) onDisconnect else onConnect,
            actionColor = Color(0xFF5865F2),
            entranceIndex = 0,
        )
        },
        right = {
        DiscordChannelConnectionCard(
            uiState = uiState,
            onConnect = onConnectDiscordChannel,
            onDisconnect = onDisconnectDiscordChannel,
            entranceIndex = 1,
        )
        },
    )
}

@Composable
private fun DiscordOptionCard(
    icon: Painter,
    title: String,
    status: String,
    actionLabel: String,
    action: () -> Unit,
    actionColor: Color,
    entranceIndex: Int,
) {
    val interaction = remember { MutableInteractionSource() }
    SettingCard(
        title = title,
        description = "Discord desktop app must be running for rich presence",
        modifier = Modifier.fillMaxWidth().settingsCardEntrance(entranceIndex),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Image(painter = icon, contentDescription = null, modifier = Modifier.size(28.dp))
            Text(status, color = AppColors.textMuted, fontSize = 12.sp, modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .settingsPressFeedback(interaction, pressedScale = 0.95f, hoveredScale = 1.02f)
                    .squircleBackground(color = actionColor, cornerRadius = 11.dp)
                    .squircleClip(cornerRadius = 11.dp)
                    .hoverable(interaction)
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = action,
                    )
                    .heightIn(min = 44.dp)
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(actionLabel, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun DiscordChannelConnectionCard(
    uiState: SettingsUiState,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    entranceIndex: Int,
) {
    val connected = uiState.userProfile?.discordConnected == true
    val enabled = if (connected) !uiState.isDisconnectingDiscordAccount else !uiState.isConnectingDiscordAccount
    val busy = uiState.isConnectingDiscordAccount || uiState.isDisconnectingDiscordAccount
    val interaction = remember { MutableInteractionSource() }

    SettingCard(
        title = "Discord channel",
        description = "Roles and account perks on the Anisurge server",
        modifier = Modifier.fillMaxWidth().settingsCardEntrance(entranceIndex),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Image(
                painter = painterResource(Res.drawable.ic_discord),
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (connected) "Connected" else "Not connected",
                    color = AppColors.text,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    if (connected) {
                        uiState.userProfile.discordUsername
                            ?.takeIf { it.isNotBlank() }
                            ?.let { "@$it" }
                            ?: "Account linked"
                    } else {
                        "Link for channel access"
                    },
                    color = AppColors.textMuted,
                    fontSize = 11.sp,
                )
            }
            Box(
                modifier = Modifier
                    .settingsPressFeedback(interaction, pressedScale = 0.95f, hoveredScale = 1.02f)
                    .squircleBackground(
                        color = (if (connected) AppColors.error else AppColors.accent)
                            .copy(alpha = if (enabled) 1f else 0.55f),
                        cornerRadius = 11.dp,
                    )
                    .squircleClip(cornerRadius = 11.dp)
                    .hoverable(interaction)
                    .clickable(
                        enabled = enabled,
                        interactionSource = interaction,
                        indication = null,
                        onClick = if (connected) onDisconnect else onConnect,
                    )
                    .heightIn(min = 44.dp)
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(
                        if (connected) "Disconnect" else "Connect",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
internal fun ConnectTab(
    uiState: SettingsUiState,
    onConnectReanime: (String, String) -> Unit,
    onDisconnectReanime: () -> Unit,
    onConnectDiscord: () -> Unit,
    onDisconnectDiscord: () -> Unit,
    onRefreshProfile: () -> Unit,
    onImportReanime: () -> Unit,
    onExportReanime: () -> Unit,
    onConnectLunar: () -> Unit,
    onDisconnectLunar: () -> Unit,
    onImportLunar: () -> Unit,
    onExportLunar: () -> Unit,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    var showConnectReanimeDialog by remember { mutableStateOf(false) }
    var reanimeEmail by remember { mutableStateOf("") }
    var reanimePassword by remember { mutableStateOf("") }

    LaunchedEffect(uiState.userProfile?.reanimeConnected) {
        if (uiState.userProfile?.reanimeConnected == true) {
            showConnectReanimeDialog = false
            reanimeEmail = ""
            reanimePassword = ""
        }
    }

    val focusManager = LocalFocusManager.current
    if (showConnectReanimeDialog) {
        Dialog(
            onDismissRequest = {
                if (!uiState.isConnectingReanime) {
                    focusManager.safeClearFocus(force = true)
                    showConnectReanimeDialog = false
                }
            },
        ) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    .settingsCardEntrance(0)
                    .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.SheetRadius)
                    .squircleClip(cornerRadius = MizukiShape.SheetRadius)
                    .padding(24.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Connect ReAnime",
                        color = AppColors.text,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                    Text(
                        "Enter your ReAnime email/username and password to sync your library.",
                        color = AppColors.textMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 20.dp),
                    )

                    OutlinedTextField(
                        value = reanimeEmail,
                        onValueChange = { reanimeEmail = it },
                        placeholder = { Text("Email or Username", color = AppColors.textMuted) },
                        singleLine = true,
                        shape = SettingsFieldShape,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = AppColors.text,
                            unfocusedTextColor = AppColors.text,
                            focusedBorderColor = AppColors.accent,
                            unfocusedBorderColor = AppColors.border,
                            cursorColor = AppColors.accent,
                        ),
                    )

                    OutlinedTextField(
                        value = reanimePassword,
                        onValueChange = { reanimePassword = it },
                        placeholder = { Text("Password", color = AppColors.textMuted) },
                        singleLine = true,
                        shape = SettingsFieldShape,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = AppColors.text,
                            unfocusedTextColor = AppColors.text,
                            focusedBorderColor = AppColors.accent,
                            unfocusedBorderColor = AppColors.border,
                            cursorColor = AppColors.accent,
                        ),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        val cancelInteraction = remember { MutableInteractionSource() }
                        TextButton(
                            onClick = { showConnectReanimeDialog = false },
                            enabled = !uiState.isConnectingReanime,
                            shape = SettingsButtonShape,
                            interactionSource = cancelInteraction,
                            modifier = Modifier
                                .weight(1f)
                                .settingsPressFeedback(cancelInteraction, pressedScale = 0.96f, hoveredScale = 1.02f),
                        ) {
                            Text("Cancel", color = AppColors.textMuted)
                        }

                        val connectInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = { onConnectReanime(reanimeEmail, reanimePassword) },
                            enabled = !uiState.isConnectingReanime && reanimeEmail.isNotBlank() && reanimePassword.isNotBlank(),
                            interactionSource = connectInteraction,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.accent,
                                contentColor = AppColors.onAccent,
                            ),
                            modifier = Modifier
                                .weight(1.5f)
                                .settingsPressFeedback(connectInteraction, pressedScale = 0.96f, hoveredScale = 1.02f),
                            shape = SettingsButtonShape,
                        ) {
                            if (uiState.isConnectingReanime) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = AppColors.onAccent,
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Text("Connect", color = AppColors.onAccent, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }

    SettingsAdaptiveColumns(
        left = {
        Text(
            "ReAnime",
            color = AppColors.text,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
        )
        if (uiState.userProfile?.reanimeConnected == true) {
            val reanimeCanDisconnect =
                !uiState.isDisconnectingReanime && !uiState.isImportingReanime && !uiState.isExportingReanime
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsCardEntrance(0)
                    .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
                    .squircleClip(cornerRadius = MizukiShape.CardRadius)
                    .padding(18.dp),
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ServiceLogo(
                                model = "https://reanime.to/logo.png",
                                fallbackText = "RA",
                                backgroundColor = Color(0xFF6C4AB6),
                                modifier = Modifier.size(40.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "ReAnime Account",
                                    color = AppColors.text,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "Connected as @${uiState.userProfile.reanimeUsername ?: uiState.userProfile.username}",
                                    color = AppColors.textMuted,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        ConnectionDisconnectButton(
                            loading = uiState.isDisconnectingReanime,
                            enabled = reanimeCanDisconnect,
                            onClick = onDisconnectReanime,
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ConnectionActionButton(
                            label = "Import",
                            loading = uiState.isImportingReanime,
                            enabled = !uiState.isLoading && !uiState.isImportingReanime && !uiState.isExportingReanime,
                            onClick = onImportReanime,
                            modifier = Modifier.weight(1f),
                        )
                        ConnectionActionButton(
                            label = "Export",
                            loading = uiState.isExportingReanime,
                            enabled = !uiState.isLoading && !uiState.isImportingReanime && !uiState.isExportingReanime,
                            onClick = onExportReanime,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        } else {
            val interaction = remember { MutableInteractionSource() }
            val hovered by interaction.collectIsHoveredAsState()
            val cardBg by animateColorAsState(
                targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
                animationSpec = SettingsMotion.colorSpec(reduceMotion),
                label = "reanimeCardBg",
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsCardEntrance(0)
                    .settingsPressFeedback(interaction, pressedScale = 0.985f, hoveredScale = 1.01f)
                    .squircleBackground(color = cardBg, cornerRadius = MizukiShape.CardRadius)
                    .squircleClip(cornerRadius = MizukiShape.CardRadius)
                    .hoverable(interaction)
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = { showConnectReanimeDialog = true },
                    )
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ServiceLogo(
                            model = "https://reanime.to/logo.png",
                            fallbackText = "RA",
                            backgroundColor = AppColors.surfaceVariant,
                            modifier = Modifier.size(40.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "ReAnime Account",
                                color = AppColors.text,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text("Not connected", color = AppColors.textMuted, fontSize = 12.sp)
                        }
                    }
                    Text("Connect", color = AppColors.accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        },
        right = {
        Text(
            "Discord",
            color = AppColors.text,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
        )
        if (uiState.userProfile?.discordConnected == true) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsCardEntrance(1)
                    .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
                    .squircleClip(cornerRadius = MizukiShape.CardRadius)
                    .padding(18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ServiceLogo(
                                model = null,
                                fallbackText = "D",
                                backgroundColor = Color(0xFF5865F2),
                                modifier = Modifier.size(40.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Discord Account",
                                    color = AppColors.text,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "Connected${
                                        uiState.userProfile.discordUsername?.takeIf { it.isNotBlank() }
                                            ?.let { " as @$it" } ?: ""
                                    }",
                                    color = AppColors.textMuted,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        ConnectionDisconnectButton(
                            loading = uiState.isDisconnectingDiscordAccount,
                            enabled = !uiState.isDisconnectingDiscordAccount,
                            onClick = onDisconnectDiscord,
                        )
                    }
                    ConnectionActionButton(
                        label = "Refresh connection",
                        loading = uiState.isLoadingProfile,
                        enabled = !uiState.isLoadingProfile,
                        onClick = onRefreshProfile,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            val interaction = remember { MutableInteractionSource() }
            val hovered by interaction.collectIsHoveredAsState()
            val cardBg by animateColorAsState(
                targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
                animationSpec = SettingsMotion.colorSpec(reduceMotion),
                label = "discordCardBg",
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsCardEntrance(1)
                    .settingsPressFeedback(interaction, pressedScale = 0.985f, hoveredScale = 1.01f)
                    .squircleBackground(color = cardBg, cornerRadius = MizukiShape.CardRadius)
                    .squircleClip(cornerRadius = MizukiShape.CardRadius)
                    .hoverable(interaction)
                    .clickable(
                        enabled = !uiState.isConnectingDiscordAccount,
                        interactionSource = interaction,
                        indication = null,
                        onClick = onConnectDiscord,
                    )
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ServiceLogo(
                            model = null,
                            fallbackText = "D",
                            backgroundColor = AppColors.surfaceVariant,
                            modifier = Modifier.size(40.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Discord Account",
                                color = AppColors.text,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "Link Discord for server roles and account perks",
                                color = AppColors.textMuted,
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    if (uiState.isConnectingDiscordAccount) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = AppColors.text,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            "Connect",
                            color = AppColors.accent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // LunarAnime Section
        Text(
            "LunarAnime",
            color = AppColors.text,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
        )
        if (uiState.lunarConnected) {
            val lunarCanDisconnect =
                !uiState.isConnectingLunar && !uiState.isImportingLunar && !uiState.isExportingLunar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsCardEntrance(2)
                    .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
                    .squircleClip(cornerRadius = MizukiShape.CardRadius)
                    .padding(18.dp),
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ServiceLogo(
                                model = null,
                                fallbackText = "LA",
                                backgroundColor = Color(0xFF2196F3),
                                modifier = Modifier.size(40.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "LunarAnime Account",
                                    color = AppColors.text,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "Connected as @${uiState.lunarUsername ?: "User"}",
                                    color = AppColors.textMuted,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        ConnectionDisconnectButton(
                            loading = uiState.isConnectingLunar,
                            enabled = lunarCanDisconnect,
                            onClick = onDisconnectLunar,
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ConnectionActionButton(
                            label = "Import",
                            loading = uiState.isImportingLunar,
                            enabled = !uiState.isImportingLunar && !uiState.isExportingLunar,
                            onClick = onImportLunar,
                            modifier = Modifier.weight(1f),
                        )
                        ConnectionActionButton(
                            label = "Export",
                            loading = uiState.isExportingLunar,
                            enabled = !uiState.isImportingLunar && !uiState.isExportingLunar,
                            onClick = onExportLunar,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    if (uiState.isImportingLunar || uiState.isExportingLunar) {
                        Spacer(modifier = Modifier.height(12.dp))
                        if (uiState.lunarSyncTotal > 0) {
                            val progress =
                                (uiState.lunarSyncCurrent.toFloat() / uiState.lunarSyncTotal.toFloat()).coerceIn(
                                    0f,
                                    1f,
                                )
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth().clip(CircleShape),
                                color = Color(0xFF2196F3),
                                trackColor = AppColors.text.copy(alpha = 0.08f),
                            )
                            Text(
                                text = "${uiState.lunarSyncCurrent} / ${uiState.lunarSyncTotal}",
                                color = AppColors.textMuted,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth().clip(CircleShape),
                                color = Color(0xFF2196F3),
                                trackColor = AppColors.text.copy(alpha = 0.08f),
                            )
                        }
                        uiState.lunarSyncDetail?.trim()?.takeIf { it.isNotEmpty() }?.let { detail ->
                            Text(
                                detail,
                                color = AppColors.text.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                }
            }
        } else {
            val interaction = remember { MutableInteractionSource() }
            val hovered by interaction.collectIsHoveredAsState()
            val cardBg by animateColorAsState(
                targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
                animationSpec = SettingsMotion.colorSpec(reduceMotion),
                label = "lunarCardBg",
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsCardEntrance(2)
                    .settingsPressFeedback(interaction, pressedScale = 0.985f, hoveredScale = 1.01f)
                    .squircleBackground(color = cardBg, cornerRadius = MizukiShape.CardRadius)
                    .squircleClip(cornerRadius = MizukiShape.CardRadius)
                    .hoverable(interaction)
                    .clickable(
                        enabled = !uiState.isConnectingLunar,
                        interactionSource = interaction,
                        indication = null,
                        onClick = onConnectLunar,
                    )
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ServiceLogo(
                            model = null,
                            fallbackText = "LA",
                            backgroundColor = AppColors.surfaceVariant,
                            modifier = Modifier.size(40.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "LunarAnime Account",
                                color = AppColors.text,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text("Not connected", color = AppColors.textMuted, fontSize = 12.sp)
                        }
                    }
                    if (uiState.isConnectingLunar) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = AppColors.text,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            "Connect",
                            color = AppColors.accent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
        },
    )
}

@Composable
private fun ConnectionDisconnectButton(
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val danger = AppColors.error
    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> danger.copy(alpha = 0.08f)
            hovered -> danger.copy(alpha = 0.22f)
            else -> danger.copy(alpha = 0.14f)
        },
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "connDisconnectBg",
    )
    Box(
        modifier = Modifier
            .heightIn(min = 44.dp)
            .settingsPressFeedback(interaction, pressedScale = 0.95f, hoveredScale = 1.02f)
            .squircleBackground(color = bg, cornerRadius = 11.dp)
            .squircleClip(cornerRadius = 11.dp)
            .hoverable(interaction)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = danger,
                strokeWidth = 2.dp,
            )
        } else {
            Text(
                "Disconnect",
                color = if (enabled) danger else danger.copy(alpha = 0.45f),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ConnectionActionButton(
    label: String,
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> AppColors.surfaceVariant.copy(alpha = 0.5f)
            hovered -> AppColors.accent.copy(alpha = 0.20f)
            else -> AppColors.surfaceVariant
        },
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "connActionBg",
    )
    Box(
        modifier = modifier
            .height(44.dp)
            .settingsPressFeedback(interaction, pressedScale = 0.96f, hoveredScale = 1.015f)
            .squircleBackground(color = bg, cornerRadius = 12.dp)
            .squircleClip(cornerRadius = 12.dp)
            .hoverable(interaction)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = AppColors.text,
                strokeWidth = 2.dp,
            )
        } else {
            Text(
                label,
                color = if (enabled) AppColors.text else AppColors.textMuted.copy(alpha = 0.55f),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ServiceLogo(
    model: String?,
    fallbackText: String,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .squircleBackground(color = backgroundColor.copy(alpha = 0.18f), cornerRadius = 11.dp)
            .squircleClip(cornerRadius = 11.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (!model.isNullOrBlank()) {
            var isError by remember { mutableStateOf(false) }
            if (!isError) {
                AsyncImage(
                    model = model,
                    contentDescription = fallbackText,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    onError = { isError = true },
                )
            } else {
                Text(fallbackText, color = AppColors.text, fontWeight = FontWeight.Bold)
            }
        } else {
            Text(fallbackText, color = AppColors.text, fontWeight = FontWeight.Bold)
        }
    }
}
