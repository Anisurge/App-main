package com.r3ap3redit.anisurgex.screens.reels

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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

private val PageBg = Color(0xFF101014)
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
    entries: List<ReelUploadEntry>,
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit,
    bottomInset: Dp = 0.dp,
    modifier: Modifier = Modifier,
) {
    var raw by remember { mutableStateOf("") }
    val cleaned = remember(raw) { cleanInstagramLink(raw) }

    Column(
        modifier
            .fillMaxSize()
            .background(PageBg)
            .statusBarsPadding(),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 8.dp, end = 18.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                "Back",
                tint = Color.White,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onDismiss)
                    .padding(8.dp),
            )
            Text(
                "Uploads",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp),
            )
        }

        OutlinedTextField(
            value = raw,
            onValueChange = { raw = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
            placeholder = { Text("instagram.com/reel/…", color = Muted, fontSize = 14.sp) },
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
        if (raw.isNotBlank() && cleaned == null) {
            Text(
                "That is not an Instagram reel or profile link.",
                color = FailedRed,
                fontSize = 12.5.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
            )
        }
        val enabled = cleaned != null
        Text(
            "Add to Tsuki",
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

        if (entries.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(bottom = bottomInset), contentAlignment = Alignment.Center) {
                Text("No uploads yet.", color = Muted, fontSize = 13.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = bottomInset + 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(entries, key = { it.id }) { entry ->
                    UploadRow(entry)
                }
            }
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
                entry.url.substringAfter("instagram.com/").trim('/'),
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

private data class CleanLink(val url: String, val kind: String)

private fun cleanInstagramLink(raw: String): CleanLink? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null
    val noTrack = trimmed.substringBefore('?').substringBefore('#')
    val withSlash = if (noTrack.endsWith("/")) noTrack else "$noTrack/"
    val reel = Regex("""https?://(?:www\.)?instagram\.com/(?:reel|reels|p)/[A-Za-z0-9_-]{5,}/""", RegexOption.IGNORE_CASE)
    if (reel.matches(withSlash)) return CleanLink(withSlash, "reel")
    val profile = Regex("""https?://(?:www\.)?instagram\.com/(?!reel/|reels/|p/|tv/|stories/|explore/)[A-Za-z0-9._]+/(?:reels?/)?""", RegexOption.IGNORE_CASE)
    if (profile.matches(withSlash)) return CleanLink(withSlash, "profile")
    return null
}
