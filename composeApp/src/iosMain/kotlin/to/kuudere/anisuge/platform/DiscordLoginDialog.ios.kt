package com.r3ap3redit.anisurgex.platform

import com.r3ap3redit.anisurgex.ui.AlertDialog
import com.r3ap3redit.anisurgex.ui.Text
import com.r3ap3redit.anisurgex.ui.TextButton
import androidx.compose.runtime.Composable

@Composable
actual fun DiscordLoginDialog(
    onDismiss: () -> Unit,
    onToken: (token: String) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Discord Rich Presence") },
        text = { Text("Discord Rich Presence is not available on iOS.") },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK")
            }
        },
    )
}
