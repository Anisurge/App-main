package com.r3ap3redit.anisurgex.screens.info

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.ktor.client.HttpClient
import io.ktor.client.request.head
import io.ktor.client.request.header
import io.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.MizukiSquircleShape
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import com.r3ap3redit.anisurgex.utils.formatFloat
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

internal fun formatBytesOneDecimalPreferredUnit(bytes: Long): String =
    when {
        bytes <= 0L -> "—"
        bytes >= 1024L * 1024 * 1024 -> "${formatFloat(bytes.toDouble() / (1024 * 1024 * 1024), 1)} GB"
        bytes >= 1024L * 1024 -> "${formatFloat(bytes.toDouble() / (1024 * 1024), 1)} MB"
        else -> "${formatFloat(bytes.toDouble() / 1024, 0)} KB"
    }

/** Progressive MP4 options: concurrent HEAD for size, Download triggers [onDownloadRequested]. */
@Composable
fun DirectMp4QualityPicker(
    httpClient: HttpClient,
    options: List<Triple<String, String, Map<String, String>>>,
    modifier: Modifier = Modifier,
    onDownloadRequested: (url: String, headers: Map<String, String>, quality: String) -> Unit,
) {
    val sizeByQuality = remember { mutableStateMapOf<String, String>() }
    val loadingByQuality = remember { mutableStateMapOf<String, Boolean>() }

    LaunchedEffect(options.map { "${it.first}\u001f${it.second}" }.joinToString("|")) {
        sizeByQuality.clear()
        loadingByQuality.clear()
        if (options.isEmpty()) return@LaunchedEffect
        options.forEach { (q, _, _) ->
            loadingByQuality[q] = true
        }
        // Sequential HEAD avoids piling buffers on OkHttp / reduces OOM risk on tight heaps.
        withContext(Dispatchers.Default) {
            options.forEach { (qualityLabel, url, hdrs) ->
                val display: String =
                    try {
                        val response = httpClient.head(url) {
                            hdrs.forEach { (k, v) -> header(k, v) }
                        }
                        val len = response.headers["Content-Length"]?.toLongOrNull()
                        if (response.status.isSuccess() && len != null && len > 0L) {
                            formatBytesOneDecimalPreferredUnit(len)
                        } else {
                            "—"
                        }
                    } catch (_: Exception) {
                        "—"
                    }
                withContext(Dispatchers.Main) {
                    sizeByQuality[qualityLabel] = display
                    loadingByQuality.remove(qualityLabel)
                }
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Quality (MP4)", color = AppColors.textMuted, fontSize = 14.sp)
        // Non-lazy Column: nested LazyColumn inside ModalBottomSheet often measures to 0 height.
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val reduceMotion = rememberMizukiReduceMotion()
            options.forEachIndexed { index, (quality, url, hdrs) ->
                val sizeText = sizeByQuality[quality]
                val stillLoading = loadingByQuality.containsKey(quality)
                val interaction = remember { MutableInteractionSource() }
                val hovered by interaction.collectIsHoveredAsState()
                val rowBg by animateColorAsState(
                    targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
                    animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                    label = "mp4QualityBg",
                )
                val btnInteraction = remember { MutableInteractionSource() }
                val btnHovered by btnInteraction.collectIsHoveredAsState()
                val btnBg by animateColorAsState(
                    targetValue = if (btnHovered) AppColors.accent.copy(alpha = 0.88f) else AppColors.accent,
                    animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                    label = "mp4QualityBtn",
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .mizukiCardEntrance(index, key = quality, reduceMotion = reduceMotion)
                        .squircleBackground(color = rowBg, cornerRadius = 14.dp)
                        .squircleClip(cornerRadius = 14.dp)
                        .hoverable(interaction)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            quality,
                            color = AppColors.text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (stillLoading && sizeText == null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("…", color = AppColors.textMuted, fontSize = 13.sp)
                                Spacer(Modifier.size(8.dp))
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    color = AppColors.textMuted,
                                    strokeWidth = 2.dp,
                                )
                            }
                        } else {
                            Text(
                                sizeText ?: "…",
                                color = AppColors.textMuted,
                                fontSize = 13.sp,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .padding(start = 8.dp)
                            .mizukiPressFeedback(btnInteraction, pressedScale = 0.96f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                            .squircleBackground(color = btnBg, cornerRadius = 12.dp)
                            .squircleClip(cornerRadius = 12.dp)
                            .hoverable(btnInteraction)
                            .tvFocusableClick(
                                shape = MizukiSquircleShape(12.dp),
                                interactionSource = btnInteraction,
                                onClick = { onDownloadRequested(url, hdrs, quality) },
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("Download", color = AppColors.onAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
