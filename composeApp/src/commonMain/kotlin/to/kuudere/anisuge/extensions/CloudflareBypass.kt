package com.r3ap3redit.anisurgex.extensions

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.composables.icons.lucide.Link
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.TriangleAlert
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiButton
import com.r3ap3redit.anisurgex.ui.MizukiButtonVariant
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
fun CloudflareBypassDialog(
    onDismiss: () -> Unit,
    onBypass: (url: String) -> Unit,
) {
    var url by remember { mutableStateOf("https://allanime.to") }
    val reduceMotion = rememberMizukiReduceMotion()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                )
                .padding(24.dp)
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .mizukiCardEntrance(0, reduceMotion = reduceMotion)
                    .squircleBackground(color = AppColors.surface, cornerRadius = 24.dp)
                    .squircleClip(cornerRadius = 24.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Lucide.TriangleAlert,
                        contentDescription = null,
                        tint = Color(0xFFFFA726),
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Cloudflare Bypass", color = AppColors.text, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                Text(
                    "Some extension servers require Cloudflare challenge completion. Enter the extension's base URL to solve the challenge.",
                    color = AppColors.textMuted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
                Text("Extension URL", color = AppColors.textMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
                        .squircleClip(cornerRadius = 14.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Lucide.Link, contentDescription = null, tint = AppColors.textMuted, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    BasicTextField(
                        value = url,
                        onValueChange = { url = it },
                        singleLine = true,
                        textStyle = TextStyle(color = AppColors.text, fontSize = 14.sp),
                        cursorBrush = SolidColor(AppColors.accent),
                        modifier = Modifier.weight(1f),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
                        .squircleClip(cornerRadius = 14.dp)
                        .padding(12.dp),
                ) {
                    Text(
                        "1. Tap \"Open WebView\"\n2. Complete any Cloudflare challenge\n3. Close the WebView when done\n4. Cookies will be automatically synced",
                        color = AppColors.textMuted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MizukiButton(
                        label = "Cancel",
                        onClick = onDismiss,
                        variant = MizukiButtonVariant.Secondary,
                        modifier = Modifier.weight(1f),
                        height = 44.dp,
                    )
                    MizukiButton(
                        label = "Open WebView",
                        onClick = { onBypass(url) },
                        modifier = Modifier.weight(1f),
                        height = 44.dp,
                    )
                }
            }
        }
    }
}

@Composable
fun CloudflareBypassButton(
    onBypass: () -> Unit
) {
    MizukiButton(
        label = "Cloudflare Bypass",
        onClick = onBypass,
        variant = MizukiButtonVariant.Secondary,
        modifier = Modifier.fillMaxWidth(),
        height = 44.dp,
    )
}
