package com.r3ap3redit.anisurgex.screens.watch

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.platform.PlatformName
import com.r3ap3redit.anisurgex.player.ExternalPlayer
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
fun rememberExternalPlayerLauncher(
    viewModel: WatchViewModel,
    currentPosition: () -> Double? = { null },
): () -> Unit {
    var showHint by remember { mutableStateOf(false) }
    val skipHint by AppComponent.settingsStore.skipExternalPlayerHintFlow.collectAsState(initial = false)
    val lastAppId by AppComponent.settingsStore.lastExternalPlayerIdFlow.collectAsState(initial = "")
    val scope = rememberCoroutineScope()
    fun play(appId: String?, dontShowAgain: Boolean) {
        if (dontShowAgain) {
            scope.launch { AppComponent.settingsStore.setSkipExternalPlayerHint(true) }
        }
        scope.launch { AppComponent.settingsStore.setLastExternalPlayerId(appId) }
        showHint = false
        viewModel.playInExternalPlayer(appId, currentPositionSec = currentPosition())
    }
    if (showHint) {
        ExternalPlayerHintDialog(
            lastAppId = lastAppId,
            onDismiss = { showHint = false },
            onPlay = { appId, dontShowAgain -> play(appId, dontShowAgain) },
        )
    }
    return {
        if (skipHint) viewModel.playInExternalPlayer(
            lastAppId.takeIf { it.isNotBlank() },
            currentPositionSec = currentPosition(),
        )
        else showHint = true
    }
}

@Composable
private fun ExternalPlayerHintDialog(
    lastAppId: String,
    onDismiss: () -> Unit,
    onPlay: (appId: String?, dontShowAgain: Boolean) -> Unit,
) {
    var dontShowAgain by remember { mutableStateOf(false) }
    val apps = remember {
        listOf(com.r3ap3redit.anisurgex.player.ExternalPlayerApp("System chooser", "", true)) +
            ExternalPlayer.supportedApps()
    }
    val installed = remember(apps) { apps.filter { it.installed } }
    val anyInstalled = installed.isNotEmpty()
    val platform = PlatformName
    var selectedId by remember(apps, lastAppId) {
        mutableStateOf(
            installed.firstOrNull { it.id.equals(lastAppId, ignoreCase = true) }?.id
                ?: installed.firstOrNull()?.id,
        )
    }

    val reduceMotion = rememberMizukiReduceMotion()
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .squircleBackground(color = AppColors.surface, cornerRadius = 20.dp)
                .squircleClip(cornerRadius = 20.dp)
                .padding(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "External player",
                    color = AppColors.text,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                val closeInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .mizukiPressFeedback(closeInteraction, pressedScale = 0.94f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                        .squircleBackground(color = AppColors.text.copy(alpha = 0.08f), cornerRadius = 12.dp)
                        .squircleClip(cornerRadius = 12.dp)
                        .hoverable(closeInteraction)
                        .clickable(interactionSource = closeInteraction, indication = null, onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Lucide.X,
                        contentDescription = "Close",
                        tint = AppColors.text.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                if (anyInstalled) "Tap an installed app, then Play"
                else "Supported on $platform",
                color = AppColors.text.copy(alpha = 0.55f),
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(14.dp))
            if (!anyInstalled) {
                Text(
                    "No apps installed",
                    color = AppColors.error,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(8.dp))
            }
            if (apps.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    apps.forEach { app ->
                        val selected = app.installed && app.id == selectedId
                        val interaction = remember { MutableInteractionSource() }
                        val bg by animateColorAsState(
                            targetValue = when {
                                selected -> AppColors.text.copy(alpha = 0.16f)
                                app.installed -> AppColors.text.copy(alpha = 0.08f)
                                else -> AppColors.text.copy(alpha = 0.03f)
                            },
                            animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                            label = "externalPlayerRowBg",
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (app.installed) {
                                        Modifier
                                            .mizukiPressFeedback(interaction, pressedScale = 0.98f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                                            .hoverable(interaction)
                                            .clickable(interactionSource = interaction, indication = null) { selectedId = app.id }
                                    } else Modifier,
                                )
                                .squircleBackground(color = bg, cornerRadius = 12.dp)
                                .squircleClip(cornerRadius = 12.dp)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                app.name,
                                color = if (app.installed) AppColors.text else AppColors.text.copy(alpha = 0.38f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                when {
                                    !app.installed -> "Not installed"
                                    selected -> "Selected"
                                    app.id.isBlank() -> "Choose app"
                                    else -> "Installed · tap"
                                },
                                color = if (app.installed) AppColors.accent else AppColors.text.copy(alpha = 0.45f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            val dontShowInteraction = remember { MutableInteractionSource() }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .mizukiPressFeedback(dontShowInteraction, pressedScale = 0.98f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                    .hoverable(dontShowInteraction)
                    .clickable(interactionSource = dontShowInteraction, indication = null) { dontShowAgain = !dontShowAgain }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .squircleBackground(
                            color = if (dontShowAgain) AppColors.text else Color.Transparent,
                            cornerRadius = 6.dp,
                        )
                        .squircleClip(cornerRadius = 6.dp)
                        .then(
                            if (dontShowAgain) Modifier
                            else Modifier.background(AppColors.text.copy(alpha = 0.08f)),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (dontShowAgain) {
                        Icon(
                            Lucide.Check,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    "Don't show again",
                    color = AppColors.text.copy(alpha = 0.88f),
                    fontSize = 14.sp,
                )
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val cancelInteraction = remember { MutableInteractionSource() }
                val playInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .mizukiPressFeedback(cancelInteraction, pressedScale = 0.97f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                        .squircleBackground(color = AppColors.text.copy(alpha = 0.08f), cornerRadius = 12.dp)
                        .squircleClip(cornerRadius = 12.dp)
                        .hoverable(cancelInteraction)
                        .clickable(interactionSource = cancelInteraction, indication = null, onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Cancel", color = AppColors.text.copy(alpha = 0.75f), fontWeight = FontWeight.SemiBold)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .mizukiPressFeedback(playInteraction, pressedScale = 0.97f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                        .squircleBackground(
                            color = if (anyInstalled) AppColors.text else AppColors.text.copy(alpha = 0.18f),
                            cornerRadius = 12.dp,
                        )
                        .squircleClip(cornerRadius = 12.dp)
                        .hoverable(playInteraction)
                        .clickable(interactionSource = playInteraction, indication = null) {
                            if (anyInstalled) onPlay(selectedId, dontShowAgain) else onDismiss()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (anyInstalled) "Play" else "Close",
                        color = if (anyInstalled) Color.Black else AppColors.text.copy(alpha = 0.55f),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
