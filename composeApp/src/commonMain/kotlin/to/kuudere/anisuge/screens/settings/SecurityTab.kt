package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.theme.AppColors

@Composable
fun SecurityTab(
    appLockAvailable: Boolean,
    appLockEnabled: Boolean,
    onAppLockChange: (Boolean) -> Unit,
    totpEnabled: Boolean,
    isLoadingTotp: Boolean,
    isBusy: Boolean,
    setupSecret: String?,
    setupOtpauthUrl: String?,
    backupCodes: List<String>?,
    passwordField: String,
    codeField: String,
    onPasswordChange: (String) -> Unit,
    onCodeChange: (String) -> Unit,
    onStartSetup: () -> Unit,
    onConfirmSetup: () -> Unit,
    onCancelSetup: () -> Unit,
    onDisable: () -> Unit,
    onRegenerateBackupCodes: () -> Unit,
    onDismissBackupCodes: () -> Unit,
    errorMessage: String?,
) {
    val clipboard = LocalClipboardManager.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            "Security",
            color = AppColors.text,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            "Optional protections for this device and your account.",
            color = AppColors.text.copy(alpha = 0.65f),
            fontSize = 13.sp,
        )

        // ── App lock ──────────────────────────────────────────────────────
        SectionCard(title = "App lock") {
            if (!appLockAvailable) {
                Text(
                    "Fingerprint / face unlock is not available on this device.",
                    color = AppColors.text.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            "Lock with fingerprint / face",
                            color = AppColors.text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "Require biometrics when returning to the app. Does not log you out.",
                            color = AppColors.text.copy(alpha = 0.6f),
                            fontSize = 12.sp,
                        )
                    }
                    Switch(
                        checked = appLockEnabled,
                        onCheckedChange = onAppLockChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AppColors.onAccent,
                            checkedTrackColor = AppColors.accent,
                        ),
                    )
                }
            }
        }

        // ── Two-factor ────────────────────────────────────────────────────
        SectionCard(title = "Two-factor authentication") {
            if (isLoadingTotp) {
                CircularProgressIndicator(
                    modifier = Modifier.padding(8.dp).align(Alignment.CenterHorizontally),
                    color = AppColors.accent,
                    strokeWidth = 2.dp,
                )
            } else {
                Text(
                    if (totpEnabled) {
                        "Authenticator app is enabled. New logins need a code."
                    } else {
                        "Add an authenticator app (Google Authenticator, Aegis, etc.) for extra protection."
                    },
                    color = AppColors.text.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(10.dp))

                if (backupCodes != null) {
                    Text(
                        "Save these backup codes now — they are shown only once.",
                        color = AppColors.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(8.dp))
                    backupCodes.forEach { code ->
                        Text(
                            code,
                            color = AppColors.text,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(vertical = 2.dp),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(backupCodes.joinToString("\n")))
                            },
                        ) { Text("Copy all") }
                        Button(
                            onClick = onDismissBackupCodes,
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent),
                        ) { Text("Done") }
                    }
                } else if (setupSecret != null) {
                    Text(
                        "Add this secret to your authenticator app, then enter a code to confirm.",
                        color = AppColors.text.copy(alpha = 0.7f),
                        fontSize = 13.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        setupSecret,
                        color = AppColors.text,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    if (!setupOtpauthUrl.isNullOrBlank()) {
                        TextButton(onClick = {
                            clipboard.setText(AnnotatedString(setupOtpauthUrl))
                        }) {
                            Text("Copy otpauth URL", color = AppColors.accent, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    SecurityField(
                        value = codeField,
                        onValueChange = onCodeChange,
                        label = "Authenticator code",
                        password = false,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onConfirmSetup,
                            enabled = !isBusy && codeField.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent),
                        ) {
                            if (isBusy) CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.height(18.dp))
                            else Text("Confirm")
                        }
                        TextButton(onClick = onCancelSetup, enabled = !isBusy) {
                            Text("Cancel", color = AppColors.textMuted)
                        }
                    }
                } else if (!totpEnabled) {
                    SecurityField(
                        value = passwordField,
                        onValueChange = onPasswordChange,
                        label = "Account password",
                        password = true,
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onStartSetup,
                        enabled = !isBusy && passwordField.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent),
                    ) {
                        if (isBusy) CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.height(18.dp))
                        else Text("Set up authenticator")
                    }
                } else {
                    SecurityField(
                        value = passwordField,
                        onValueChange = onPasswordChange,
                        label = "Account password",
                        password = true,
                    )
                    Spacer(Modifier.height(8.dp))
                    SecurityField(
                        value = codeField,
                        onValueChange = onCodeChange,
                        label = "Authenticator or backup code",
                        password = false,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onDisable,
                            enabled = !isBusy && passwordField.isNotBlank() && codeField.isNotBlank(),
                        ) { Text("Disable 2FA") }
                        OutlinedButton(
                            onClick = onRegenerateBackupCodes,
                            enabled = !isBusy && codeField.isNotBlank(),
                        ) { Text("New backup codes") }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(errorMessage, color = AppColors.error, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.surface, RoundedCornerShape(14.dp))
            .border(1.dp, AppColors.border, RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            title,
            color = AppColors.text,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(4.dp))
        content()
    }
}

@Composable
private fun SecurityField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    password: Boolean,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AppColors.accent,
            unfocusedBorderColor = AppColors.border,
            focusedTextColor = AppColors.text,
            unfocusedTextColor = AppColors.text,
            focusedLabelColor = AppColors.accent,
            unfocusedLabelColor = AppColors.textMuted,
            cursorColor = AppColors.accent,
        ),
    )
}
