package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import com.r3ap3redit.anisurgex.ui.AlertDialog
import com.r3ap3redit.anisurgex.ui.Button
import com.r3ap3redit.anisurgex.ui.ButtonDefaults
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.OutlinedTextField
import com.r3ap3redit.anisurgex.ui.OutlinedTextFieldDefaults
import com.r3ap3redit.anisurgex.ui.Text
import com.r3ap3redit.anisurgex.ui.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Bug
import com.composables.icons.lucide.Lucide
import com.r3ap3redit.anisurgex.platform.AppBuildNumber
import com.r3ap3redit.anisurgex.platform.AppVersion
import com.r3ap3redit.anisurgex.platform.PlatformName
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiShape
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
fun DeveloperTab(
    debugCaptureEnabled: Boolean,
    debugLogCount: Int,
    debugEventCount: Int,
    onCaptureToggle: (Boolean) -> Unit,
    feedbackWhatDidYouDo: String,
    feedbackWhatWasExpected: String,
    feedbackWhatActuallyHappened: String,
    showFeedbackDialog: Boolean,
    isSubmitting: Boolean,
    onWhatDidYouDoChange: (String) -> Unit,
    onWhatWasExpectedChange: (String) -> Unit,
    onWhatActuallyHappenedChange: (String) -> Unit,
    onDismissFeedback: () -> Unit,
    onSubmitFeedback: () -> Unit,
    showPageHeader: Boolean = false,
) {
    if (showFeedbackDialog) {
        DebugFeedbackDialog(
            whatDidYouDo = feedbackWhatDidYouDo,
            whatWasExpected = feedbackWhatWasExpected,
            whatActuallyHappened = feedbackWhatActuallyHappened,
            isSubmitting = isSubmitting,
            onWhatDidYouDoChange = onWhatDidYouDoChange,
            onWhatWasExpectedChange = onWhatWasExpectedChange,
            onWhatActuallyHappenedChange = onWhatActuallyHappenedChange,
            onDismiss = onDismissFeedback,
            onSubmit = onSubmitFeedback,
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showPageHeader) {
            SettingsPageHeader(
                title = "Developer",
                subtitle = "Capture logs and submit debug sessions",
                icon = Lucide.Bug,
                iconColor = Color(0xFF94A3B8),
            )
        }

        SettingsAdaptiveColumns(
            left = {
        DeveloperSurfaceCard(
            modifier = Modifier.fillMaxWidth().settingsCardEntrance(0),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (debugCaptureEnabled) "Capturing…" else "Capture Session",
                        color = AppColors.text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                    )
                    SkeuoSwitch(
                        checked = debugCaptureEnabled,
                        onCheckedChange = onCaptureToggle,
                        activeColor = AppColors.accent,
                    )
                }

                if (debugCaptureEnabled) {
                    Text(
                        text = "Session is active — logs and events are being captured in memory.",
                        color = Color(0xFF4ADE80),
                        fontSize = 12.sp,
                    )
                } else if (debugLogCount > 0 || debugEventCount > 0) {
                    Text(
                        text = "Last session captured $debugLogCount log(s) and $debugEventCount event(s). Enable capture to start a new session.",
                        color = AppColors.textMuted,
                        fontSize = 12.sp,
                    )
                }
            }
        }

        // Session info card (when idle with previous data)
        if (!debugCaptureEnabled && (debugLogCount > 0 || debugEventCount > 0)) {
            DeveloperSurfaceCard(
                modifier = Modifier.fillMaxWidth().settingsCardEntrance(1),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Session Summary", color = AppColors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Logs captured: $debugLogCount", color = AppColors.textMuted, fontSize = 12.sp)
                    Text("Events captured: $debugEventCount", color = AppColors.textMuted, fontSize = 12.sp)
                }
            }
        }
            },
            right = {
        DeveloperSurfaceCard(
            modifier = Modifier.fillMaxWidth().settingsCardEntrance(2),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Device Info", color = AppColors.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                InfoRow("App Version", "$AppVersion+$AppBuildNumber")
                InfoRow("Platform", PlatformName)
            }
        }

        Text(
            text = "Debugging Tips",
            color = AppColors.text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "1. Enable Capture Session\n2. Reproduce the issue (e.g., black screen)\n3. Disable Capture Session\n4. Fill in the feedback form\n5. Tap Send to Developer",
            color = AppColors.textMuted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
        )
            },
        )
    }
}

@Composable
private fun DebugFeedbackDialog(
    whatDidYouDo: String,
    whatWasExpected: String,
    whatActuallyHappened: String,
    isSubmitting: Boolean,
    onWhatDidYouDoChange: (String) -> Unit,
    onWhatWasExpectedChange: (String) -> Unit,
    onWhatActuallyHappenedChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        shape = SettingsDialogShape,
        containerColor = AppColors.surface,
        titleContentColor = AppColors.text,
        textContentColor = AppColors.text,
        title = { Text("Submit Debug Session", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Please describe what happened so we can fix the issue:",
                    color = AppColors.textMuted,
                    fontSize = 13.sp,
                )

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AppColors.accent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = AppColors.surfaceVariant,
                    unfocusedContainerColor = AppColors.surfaceVariant,
                    focusedLabelColor = AppColors.accent,
                    unfocusedLabelColor = AppColors.textMuted,
                    cursorColor = AppColors.accent,
                    focusedTextColor = AppColors.text,
                    unfocusedTextColor = AppColors.text,
                )

                OutlinedTextField(
                    value = whatDidYouDo,
                    onValueChange = onWhatDidYouDoChange,
                    label = { Text("What did you do?") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = SettingsFieldShape,
                    minLines = 2,
                    maxLines = 4,
                    enabled = !isSubmitting,
                    colors = fieldColors,
                )

                OutlinedTextField(
                    value = whatWasExpected,
                    onValueChange = onWhatWasExpectedChange,
                    label = { Text("What was expected?") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = SettingsFieldShape,
                    minLines = 2,
                    maxLines = 4,
                    enabled = !isSubmitting,
                    colors = fieldColors,
                )

                OutlinedTextField(
                    value = whatActuallyHappened,
                    onValueChange = onWhatActuallyHappenedChange,
                    label = { Text("What actually happened?") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = SettingsFieldShape,
                    minLines = 2,
                    maxLines = 4,
                    enabled = !isSubmitting,
                    colors = fieldColors,
                )

                if (isSubmitting) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.width(24.dp).height(24.dp),
                            color = AppColors.accent,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Submitting…", color = AppColors.textMuted, fontSize = 13.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSubmit,
                enabled = !isSubmitting && whatDidYouDo.isNotBlank(),
                shape = SettingsButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppColors.accent,
                    contentColor = AppColors.onAccent,
                    disabledContainerColor = AppColors.surfaceVariant,
                    disabledContentColor = AppColors.textDim,
                ),
            ) {
                Text("Send to Developer")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting,
                shape = SettingsButtonShape,
            ) {
                Text("Discard", color = AppColors.textMuted)
            }
        },
    )
}

@Composable
private fun DeveloperSurfaceCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
            .squircleClip(cornerRadius = MizukiShape.CardRadius)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        content()
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, color = AppColors.textMuted, fontSize = 13.sp)
        Text(
            text = value,
            color = AppColors.text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 12.dp),
        )
    }
}
