package com.r3ap3redit.anisurgex.screens.reels

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.screens.watch.LocalMizukiHazeState
import com.r3ap3redit.anisurgex.ui.liquidGlassSurface

private val PageBg = Color(0xFF050506)
private val Muted = Color.White.copy(alpha = 0.55f)
private val FailedRed = Color(0xFFFF8A80)

enum class ReelUploadStatus { Uploading, Failed, Done }

data class ReelUploadEntry(
    val id: Long,
    val url: String,
    val status: ReelUploadStatus,
    val detail: String,
    val thumbUrl: String? = null,
)

/**
 * Full-screen upload history. The paste field sits under the title so the
 * floating nav never covers it. The list is the session history.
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

    Box(
        modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.58f))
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
            .shadow(32.dp, RoundedCornerShape(28.dp), clip = false)
            .liquidGlassSurface(
                shape = RoundedCornerShape(28.dp),
                hazeState = LocalMizukiHazeState.current,
                fillAlpha = 0.92f,
                specularAlpha = 0.16f,
                blurRadius = 34.dp,
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
            .padding(top = 8.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 18.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Upload reel",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Paste an Instagram or TikTok link to import.",
                    color = Muted,
                    fontSize = 12.sp,
                )
            }
            Icon(
                Icons.Filled.Close,
                "Close upload",
                tint = Color.White,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onDismiss)
                    .padding(8.dp),
            )
        }

        OutlinedTextField(
            value = raw,
            onValueChange = { next ->
                // Share links carry tracking queries (?lqvp=, ?is_from_webapp=). Keep the clean URL in the field.
                raw = cleanReelLink(next)?.url ?: next
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
            placeholder = { Text("Instagram or TikTok link", color = Muted, fontSize = 14.sp) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color.White.copy(alpha = 0.7f),
                unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                cursorColor = Color.White,
            ),
        )
        Text(
            "Paste an Instagram account or reel link, or a TikTok video link.",
            color = Muted,
            fontSize = 12.5.sp,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
        )
        if (raw.isNotBlank() && cleaned == null) {
            Text(
                if (isTikTokProfileLink(raw)) {
                    "TikTok profiles don't work yet. Paste a video link."
                } else {
                    "That is not an Instagram account or reel link, or a TikTok video link."
                },
                color = FailedRed,
                fontSize = 12.5.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
            )
        }
        val enabled = cleaned != null
        Text(
            "Import",
            color = if (enabled) Color.Black else Color.Black.copy(alpha = 0.35f),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(if (enabled) Color.White else Color.White.copy(alpha = 0.35f))
                .clickable(enabled = enabled) {
                    val url = cleaned?.url ?: return@clickable
                    onSubmit(url)
                    raw = ""
                }
                .padding(vertical = 12.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )

        if (uploads.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 180.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(uploads, key = { it.id }) { UploadRow(it) }
            }
        }

        SharedQueueView(
            url = "https://uploader.n92app.me/queue",
            modifier = Modifier.weight(1f).fillMaxWidth().padding(bottom = 8.dp),
        )
    }
    }
}

@Composable
private fun UploadRow(entry: ReelUploadEntry) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(width = 42.dp, height = 56.dp)
                .clip(RoundedCornerShape(8.dp))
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
        Column(Modifier.weight(1f)) {
            Text(
                reelLinkLabel(entry.url),
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            val (label, color) = when (entry.status) {
                ReelUploadStatus.Uploading -> "Uploading" to Muted
                ReelUploadStatus.Failed -> (entry.detail.ifBlank { "Didn't upload" }) to FailedRed
                ReelUploadStatus.Done -> "Uploaded" to Color(0xFF8EE4A8)
            }
            Text(label, color = color, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        if (entry.status == ReelUploadStatus.Uploading) {
            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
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
    if (InstagramProfileLink.matches(withSlash)) return CleanLink(withSlash, "profile")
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
