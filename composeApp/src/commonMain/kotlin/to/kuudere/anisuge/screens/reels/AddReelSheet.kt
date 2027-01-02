package com.r3ap3redit.anisurgex.screens.reels

import com.r3ap3redit.anisurgex.ui.MizukiSquircleShape
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.OutlinedTextField
import com.r3ap3redit.anisurgex.ui.OutlinedTextFieldDefaults
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.composables.icons.lucide.Link
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Upload
import com.composables.icons.lucide.X
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

private val FailedRed = Color(0xFFFF6B81)
private val DoneGreen = Color(0xFF8EE4A8)

enum class ReelUploadStatus { Uploading, Failed, Done }

data class ReelUploadEntry(
    val id: Long,
    val url: String,
    val status: ReelUploadStatus,
    val detail: String,
    val thumbUrl: String? = null,
)

/**
 * Borderless dark cinema upload modal built on Miuix squircles + Lucide icons.
 */
@Composable
fun AddReelPage(
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit,
    uploads: List<ReelUploadEntry>,
    bottomInset: Dp = 0.dp,
    modifier: Modifier = Modifier,
) {
    var raw by remember { mutableStateOf("") }
    val cleaned = remember(raw) { cleanReelLink(raw) }
    val reduceMotion = rememberMizukiReduceMotion()
    val closeInteraction = remember { MutableInteractionSource() }
    val importInteraction = remember { MutableInteractionSource() }

    Box(
        modifier
            .fillMaxSize()
            .imePadding()
            .navigationBarsPadding()
            .background(Color.Black.copy(alpha = 0.68f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .padding(horizontal = 20.dp, vertical = 28.dp)
                .padding(bottom = bottomInset)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.90f)
                .mizukiCardEntrance(index = 0, key = "addReelModal", reduceMotion = reduceMotion)
                .squircleBackground(color = AppColors.surface, cornerRadius = 28.dp)
                .squircleClip(cornerRadius = 28.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(top = 8.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Upload reel",
                        color = AppColors.text,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.4).sp,
                    )
                    Text(
                        "Paste an Instagram or TikTok link to import into Tsuki.",
                        color = AppColors.textMuted,
                        fontSize = 12.5.sp,
                    )
                }
                Box(
                    Modifier
                        .size(44.dp)
                        .mizukiPressFeedback(closeInteraction, reduceMotion = reduceMotion)
                        .clip(CircleShape)
                        .background(AppColors.surfaceVariant)
                        .hoverable(closeInteraction)
                        .tvFocusableClick(
                            shape = CircleShape,
                            interactionSource = closeInteraction,
                            onClick = onDismiss,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Lucide.X, "Close upload", tint = AppColors.text, modifier = Modifier.size(16.dp))
                }
            }

            OutlinedTextField(
                value = raw,
                onValueChange = { next ->
                    raw = cleanReelLink(next)?.url ?: next
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                leadingIcon = {
                    Icon(Lucide.Link, null, tint = AppColors.textMuted, modifier = Modifier.size(17.dp))
                },
                placeholder = { Text("Instagram or TikTok link", color = AppColors.textDim, fontSize = 14.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
                shape = MizukiSquircleShape(999.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = AppColors.text,
                    unfocusedTextColor = AppColors.text,
                    focusedContainerColor = AppColors.surfaceVariant,
                    unfocusedContainerColor = AppColors.surfaceVariant,
                    focusedBorderColor = AppColors.text.copy(alpha = 0.28f),
                    unfocusedBorderColor = Color.Transparent,
                    cursorColor = AppColors.accent,
                ),
            )

            if (raw.isNotBlank() && cleaned == null) {
                Text(
                    if (isTikTokProfileLink(raw)) {
                        "TikTok profiles don't work yet. Paste a video link."
                    } else {
                        "That is not an Instagram account or reel link, or a TikTok video link."
                    },
                    color = FailedRed,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                )
            } else {
                Text(
                    "Supports Instagram reels/profiles and single TikTok videos.",
                    color = AppColors.textDim,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                )
            }

            val enabled = cleaned != null
            val importBg by animateColorAsState(
                targetValue = if (enabled) AppColors.accent else AppColors.surfaceVariant,
                animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                label = "addReelImportBg",
            )
            val importFg by animateColorAsState(
                targetValue = if (enabled) AppColors.onAccent else AppColors.textDim,
                animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                label = "addReelImportFg",
            )
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .fillMaxWidth()
                    .height(48.dp)
                    .mizukiPressFeedback(importInteraction, reduceMotion = reduceMotion)
                    .squircleClip(cornerRadius = 999.dp)
                    .background(importBg)
                    .hoverable(importInteraction)
                    .tvFocusableClick(
                        enabled = enabled,
                        shape = MizukiSquircleShape(999.dp),
                        interactionSource = importInteraction,
                        onClick = {
                            cleaned?.url?.let { url ->
                                onSubmit(url)
                                raw = ""
                            }
                        },
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    Lucide.Upload,
                    null,
                    tint = importFg,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Import",
                    color = importFg,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }

            if (uploads.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 190.dp).padding(top = 6.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    itemsIndexed(uploads, key = { _, it -> it.id }) { index, entry ->
                        UploadRow(entry = entry, index = index, reduceMotion = reduceMotion)
                    }
                }
            }

            SharedQueueView(
                url = "https://uploader.n92app.me/queue",
                modifier = Modifier.weight(1f).fillMaxWidth().padding(top = 6.dp, bottom = 10.dp),
            )
        }
    }
}

@Composable
private fun UploadRow(entry: ReelUploadEntry, index: Int, reduceMotion: Boolean) {
    Row(
        Modifier
            .fillMaxWidth()
            .mizukiCardEntrance(index = index.coerceAtMost(6), key = entry.id, riseDistance = 8.dp, reduceMotion = reduceMotion)
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(width = 42.dp, height = 56.dp)
                .squircleClip(cornerRadius = 10.dp)
                .background(Color.White.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center,
        ) {
            val thumb = entry.thumbUrl
            if (!thumb.isNullOrBlank()) {
                AsyncImage(
                    model = thumb,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                reelLinkLabel(entry.url),
                color = AppColors.text,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val (label, color) = when (entry.status) {
                ReelUploadStatus.Uploading -> "Uploading" to AppColors.textMuted
                ReelUploadStatus.Failed -> (entry.detail.ifBlank { "Didn't upload" }) to FailedRed
                ReelUploadStatus.Done -> "Uploaded" to DoneGreen
            }
            Text(
                label,
                color = color,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (entry.status == ReelUploadStatus.Uploading) {
            CircularProgressIndicator(color = AppColors.text, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
        }
    }
}

internal data class CleanLink(val url: String, val kind: String)

private val InstagramReelLink = Regex("""https?://(?:www\.)?instagram\.com/(?:reel|reels|p)/[A-Za-z0-9_-]{5,}/""", RegexOption.IGNORE_CASE)
private val InstagramProfileLink = Regex("""https?://(?:www\.)?instagram\.com/(?!reel/|reels/|p/|tv/|stories/|explore/)[A-Za-z0-9._]+/(?:reels?/)?""", RegexOption.IGNORE_CASE)
private val TikTokVideoLink = Regex(
    """https?://(?:[a-z0-9-]+\.)?tiktok\.com/@[A-Za-z0-9._]+/(?:video|photo)/[A-Za-z0-9]{5,}/""",
    RegexOption.IGNORE_CASE,
)
private val TikTokShareLink = Regex("""https?://(?:vm|vt)\.tiktok\.com/[A-Za-z0-9]+/""", RegexOption.IGNORE_CASE)
private val TikTokProfileLink =
    Regex("""https?://(?:[a-z0-9-]+\.)?tiktok\.com/@[A-Za-z0-9._]+/""", RegexOption.IGNORE_CASE)

/** Cleans a pasted link and keeps it only when the uploader can import it. */
internal fun cleanReelLink(raw: String): CleanLink? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    val withSlash = stripTracking(trimmed)
    if (InstagramReelLink.matches(withSlash)) return CleanLink(withSlash, "reel")
    if (InstagramProfileLink.matches(withSlash)) {
        val profile = when {
            withSlash.endsWith("/reels/", ignoreCase = true) -> withSlash.dropLast(6)
            withSlash.endsWith("/reel/", ignoreCase = true) -> withSlash.dropLast(5)
            else -> withSlash
        }
        return CleanLink(profile, "profile")
    }
    if (TikTokVideoLink.matches(withSlash) || TikTokShareLink.matches(withSlash)) {
        return CleanLink(withSlash, "tiktok")
    }
    return null
}

/** The uploader imports single TikTok videos, so profile pages get their own hint. */
internal fun isTikTokProfileLink(raw: String): Boolean {
    val trimmed = raw.trim()
    return trimmed.isNotEmpty() && TikTokProfileLink.matches(stripTracking(trimmed))
}

private fun stripTracking(raw: String): String {
    val noTrack = raw.substringBefore('?').substringBefore('#')
    return if (noTrack.endsWith("/")) noTrack else "$noTrack/"
}

/** Row label: the part of a link below its host, so rows stay short. */
internal fun reelLinkLabel(url: String): String =
    url.substringAfter("://").substringAfter('/', missingDelimiterValue = "").trim('/').ifBlank { url }
