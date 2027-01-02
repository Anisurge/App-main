package com.r3ap3redit.anisurgex.screens.crash

import com.r3ap3redit.anisurgex.ui.MizukiSquircleShape
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.platform.copyToClipboard
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Bug
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Copy
import com.composables.icons.lucide.RefreshCw
import com.composables.icons.lucide.Send

@Serializable
data class CrashReportData(
    val appName: String = "",
    @SerialName("stackTrace") val stackTrace: String = "",
    @SerialName("deviceModel") val deviceModel: String = "",
    @SerialName("androidVersion") val osVersion: String = "",
    @SerialName("appVersion") val appVersion: String = "",
    val timestamp: String = "",
) {
    val formattedDetails: String
        get() = buildString {
            appendLine("=== Crash Report ===")
            appendLine("App: $appName v$appVersion")
            appendLine("Device: $deviceModel")
            appendLine("OS: $osVersion")
            appendLine("Time: $timestamp")
            appendLine()
            appendLine("--- Stack Trace ---")
            append(stackTrace)
        }
}

fun parseCrashReportJson(json: String): CrashReportData? {
    return runCatching {
        Json.decodeFromString<CrashReportData>(json)
    }.getOrNull()
}

@Composable
fun CrashScreen(
    crashData: CrashReportData,
    onRestart: () -> Unit,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    var copied by remember { mutableStateOf(false) }
    var sentState by remember { mutableStateOf<Boolean?>(null) }
    val scope = rememberCoroutineScope()

    val copyFocus = remember { FocusRequester() }
    val sendFocus = remember { FocusRequester() }
    val restartFocus = remember { FocusRequester() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.backgroundGradient)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier.mizukiCardEntrance(index = 0, key = "crashHeader", reduceMotion = reduceMotion),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Minimalist Error Icon Badge
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .squircleBackground(color = AppColors.error.copy(alpha = 0.16f), cornerRadius = 20.dp)
                        .squircleClip(cornerRadius = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Lucide.Bug,
                        contentDescription = null,
                        tint = AppColors.error,
                        modifier = Modifier.size(30.dp),
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "Anisurge ran into a problem",
                    color = AppColors.text,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "The app encountered an unexpected error. Details have been captured to help resolve the issue.",
                    color = AppColors.text.copy(alpha = 0.65f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            }

            Spacer(Modifier.height(18.dp))

            // Borderless stack trace squircle card
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .mizukiCardEntrance(index = 1, key = "crashStack", reduceMotion = reduceMotion)
                    .squircleBackground(color = AppColors.surface, cornerRadius = 20.dp)
                    .squircleClip(cornerRadius = 20.dp)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = crashData.formattedDetails,
                    color = AppColors.text.copy(alpha = 0.78f),
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 18.sp,
                )
            }

            Spacer(Modifier.height(18.dp))

            // Action Buttons with TV remote support (borderless Miuix squircles when unfocused)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .mizukiCardEntrance(index = 2, key = "crashActions", reduceMotion = reduceMotion),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Copy button
                val copyShape = MizukiSquircleShape(14.dp)
                val copyInteraction = remember { MutableInteractionSource() }
                val isCopyHovered by copyInteraction.collectIsHoveredAsState()
                var isCopyFocused by remember { mutableStateOf(false) }
                val copyBg by animateColorAsState(
                    targetValue = when {
                        isCopyFocused -> AppColors.surfaceVariant
                        isCopyHovered -> AppColors.surfaceVariant
                        else -> AppColors.surface
                    },
                    animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                    label = "crashCopyBg",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .mizukiPressFeedback(copyInteraction, reduceMotion = reduceMotion)
                        .squircleBackground(color = copyBg, cornerRadius = 14.dp)
                        .squircleClip(cornerRadius = 14.dp)
                        .then(
                            if (isCopyFocused) Modifier.border(1.5.dp, AppColors.accent, copyShape) else Modifier,
                        )
                        .hoverable(copyInteraction)
                        .onFocusChanged { isCopyFocused = it.isFocused }
                        .tvFocusableClick(
                            shape = copyShape,
                            interactionSource = copyInteraction,
                            focusRequester = copyFocus,
                            focusProps = {
                                right = sendFocus
                                down = restartFocus
                            },
                            scaleOnFocus = 1.04f,
                            onClick = {
                                copyToClipboard(crashData.formattedDetails)
                                copied = true
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(if (copied) Lucide.Check else Lucide.Copy, null, tint = AppColors.text, modifier = Modifier.size(18.dp))
                        Text(if (copied) "Copied" else "Copy Log", color = AppColors.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }

                // Send button
                val sendShape = MizukiSquircleShape(14.dp)
                val sendInteraction = remember { MutableInteractionSource() }
                val isSendHovered by sendInteraction.collectIsHoveredAsState()
                var isSendFocused by remember { mutableStateOf(false) }
                val sendBg by animateColorAsState(
                    targetValue = when {
                        isSendFocused -> AppColors.surfaceVariant
                        isSendHovered -> AppColors.surfaceVariant
                        else -> AppColors.surface
                    },
                    animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                    label = "crashSendBg",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .mizukiPressFeedback(sendInteraction, reduceMotion = reduceMotion)
                        .squircleBackground(color = sendBg, cornerRadius = 14.dp)
                        .squircleClip(cornerRadius = 14.dp)
                        .then(
                            if (isSendFocused) Modifier.border(1.5.dp, AppColors.accent, sendShape) else Modifier,
                        )
                        .hoverable(sendInteraction)
                        .onFocusChanged { isSendFocused = it.isFocused }
                        .tvFocusableClick(
                            shape = sendShape,
                            interactionSource = sendInteraction,
                            focusRequester = sendFocus,
                            focusProps = {
                                left = copyFocus
                                right = restartFocus
                                down = restartFocus
                            },
                            scaleOnFocus = 1.04f,
                            onClick = {
                                sentState = null
                                scope.launch {
                                    val result = AppComponent.bffCrashReportService.sendReport(
                                        stackTrace = crashData.stackTrace,
                                        deviceModel = crashData.deviceModel,
                                        osVersion = crashData.osVersion,
                                        appVersion = crashData.appVersion,
                                    )
                                    sentState = result.isSuccess
                                }
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(if (sentState == true) Lucide.Check else Lucide.Send, null, tint = AppColors.text, modifier = Modifier.size(18.dp))
                        Text(
                            text = when (sentState) {
                                null -> "Send Report"
                                true -> "Sent"
                                false -> "Retry Send"
                            },
                            color = AppColors.text,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        )
                    }
                }

                // Restart button (Primary CTA)
                val restartShape = MizukiSquircleShape(14.dp)
                val restartInteraction = remember { MutableInteractionSource() }
                var isRestartFocused by remember { mutableStateOf(false) }
                val restartBg by animateColorAsState(
                    targetValue = if (isRestartFocused) AppColors.accent else AppColors.text,
                    animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                    label = "crashRestartBg",
                )
                val restartFg by animateColorAsState(
                    targetValue = if (isRestartFocused) AppColors.onAccent else AppColors.background,
                    animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                    label = "crashRestartFg",
                )
                Box(
                    modifier = Modifier
                        .weight(1.2f)
                        .height(50.dp)
                        .mizukiPressFeedback(restartInteraction, reduceMotion = reduceMotion)
                        .squircleBackground(color = restartBg, cornerRadius = 14.dp)
                        .squircleClip(cornerRadius = 14.dp)
                        .then(
                            if (isRestartFocused) Modifier.border(2.dp, AppColors.accent, restartShape) else Modifier,
                        )
                        .hoverable(restartInteraction)
                        .onFocusChanged { isRestartFocused = it.isFocused }
                        .tvFocusableClick(
                            shape = restartShape,
                            interactionSource = restartInteraction,
                            focusRequester = restartFocus,
                            focusProps = {
                                left = sendFocus
                                up = copyFocus
                            },
                            scaleOnFocus = 1.04f,
                            onClick = onRestart,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Lucide.RefreshCw, null, tint = restartFg, modifier = Modifier.size(20.dp))
                        Text("Restart App", color = restartFg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}
