package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Info
import com.composables.icons.lucide.Lucide
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiShape
import io.ktor.client.call.body
import io.ktor.client.request.get
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

internal const val ANISURGE_STATUS_URL = "https://status.anisurge.lol/"

@Composable
internal fun StatusTab(
    onOpenStatus: () -> Unit,
    showPageHeader: Boolean = false,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    var isLoading by remember { mutableStateOf(true) }
    var statusTitle by remember { mutableStateOf("Checking status...") }
    var lastUpdated by remember { mutableStateOf<String?>(null) }
    var statusError by remember { mutableStateOf<String?>(null) }

    fun stripHtml(value: String): String = value
        .replace(Regex("<[^>]+>"), " ")
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace(Regex("\\s+"), " ")
        .trim()

    LaunchedEffect(Unit) {
        isLoading = true
        statusError = null
        try {
            val html = AppComponent.httpClient
                .get("${ANISURGE_STATUS_URL}overview")
                .body<String>()
            statusTitle = Regex("<h1[^>]*>(.*?)</h1>", RegexOption.DOT_MATCHES_ALL)
                .find(html)
                ?.groupValues
                ?.getOrNull(1)
                ?.let(::stripHtml)
                ?.takeIf { it.isNotBlank() }
                ?: "Status unavailable"
            lastUpdated = Regex(">\\s*Last updated on ([^<]+)")
                .find(html)
                ?.groupValues
                ?.getOrNull(1)
                ?.let(::stripHtml)
                ?.ifBlank { null }
        } catch (e: Exception) {
            statusTitle = "Status unavailable"
            statusError = e.message ?: "Could not load status"
        } finally {
            isLoading = false
        }
    }

    val isHealthy = statusTitle.contains("operational", ignoreCase = true) ||
        statusTitle.contains("online", ignoreCase = true) ||
        statusTitle.contains("all systems", ignoreCase = true) ||
        (statusTitle.contains("up", ignoreCase = true) &&
            !statusTitle.contains("unavailable", ignoreCase = true))
    val statusColor = when {
        isLoading -> AppColors.accent
        isHealthy -> Color(0xFF4ADE80)
        statusError != null -> Color(0xFFF87171)
        else -> Color(0xFFFBBF24)
    }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .settingsCardEntrance(0)
                .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
                .squircleClip(cornerRadius = MizukiShape.CardRadius)
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .squircleBackground(color = statusColor.copy(alpha = 0.14f), cornerRadius = 13.dp)
                    .squircleClip(cornerRadius = 13.dp),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = statusColor)
                } else {
                    Box(Modifier.size(12.dp).clip(CircleShape).background(statusColor))
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    statusTitle,
                    color = AppColors.text,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp,
                )
                lastUpdated?.let { stamp ->
                    val clean = stamp
                        .replace(Regex("(?i)^[›>\\s]*last updated(?:\\s+on)?\\s*"), "")
                        .trim()
                    Text("Updated $clean", color = AppColors.textMuted, fontSize = 12.sp)
                }
                statusError?.let {
                    Text(it, color = Color(0xFFF87171), fontSize = 12.sp)
                }
            }
        }

        val actionInteraction = remember { MutableInteractionSource() }
        val actionHovered by actionInteraction.collectIsHoveredAsState()
        val actionBg by animateColorAsState(
            targetValue = if (actionHovered) AppColors.surfaceVariant else AppColors.surface,
            animationSpec = SettingsMotion.colorSpec(reduceMotion),
            label = "statusActionBg",
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .settingsCardEntrance(1)
                .settingsPressFeedback(actionInteraction, pressedScale = 0.985f, hoveredScale = 1.01f)
                .squircleBackground(color = actionBg, cornerRadius = MizukiShape.CardRadius)
                .squircleClip(cornerRadius = MizukiShape.CardRadius)
                .hoverable(actionInteraction)
                .clickable(
                    interactionSource = actionInteraction,
                    indication = null,
                    onClick = onOpenStatus,
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .squircleBackground(color = AppColors.accent.copy(alpha = 0.16f), cornerRadius = 11.dp)
                    .squircleClip(cornerRadius = 11.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Lucide.Info, contentDescription = null, tint = AppColors.accent, modifier = Modifier.size(18.dp))
            }
            Column(Modifier.weight(1f)) {
                Text("Open status page", color = AppColors.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Live status from Better Stack", color = AppColors.textMuted, fontSize = 12.sp)
            }
            Icon(
                Lucide.ChevronRight,
                contentDescription = null,
                tint = AppColors.textMuted,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
