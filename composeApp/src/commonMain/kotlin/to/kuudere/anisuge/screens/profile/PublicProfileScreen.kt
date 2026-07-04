package to.kuudere.anisuge.screens.profile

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import to.kuudere.anisuge.data.models.WatchlistEntry

private val BG = Color(0xFF0F0F1A)
private val BG_CARD = Color(0xFF1A1A2E)
private val TEXT = Color.White
private val MUTED = Color(0xFF8888AA)
private val ACCENT = Color(0xFFBF80FF)

@Composable
fun PublicProfileScreen(
    username: String,
    viewModel: PublicProfileViewModel,
    onBack: () -> Unit = {},
    onAnimeClick: (String) -> Unit = {},
) {
    val state = viewModel.uiState.value

    LaunchedEffect(username) {
        viewModel.loadProfile(username)
    }

    Column(Modifier.fillMaxSize().background(BG)) {
        // Top bar
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.clip(CircleShape).clickable(onClick = onBack).padding(8.dp)
            ) {
                androidx.compose.material3.Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TEXT,
                )
            }
            Text(
                state.profile?.displayName ?: state.profile?.username ?: username,
                color = TEXT,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f).padding(start = 8.dp),
            )
        }

        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ACCENT, modifier = Modifier.size(32.dp))
            }
        } else if (state.error != null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(state.error!!, color = MUTED, fontSize = 14.sp)
                }
            }
        } else if (state.profile != null) {
            val profile = state.profile

            if (profile.isPrivate) {
                // Private profile
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        androidx.compose.material3.Icon(
                            Icons.Default.Lock,
                            contentDescription = null,
                            tint = MUTED,
                            modifier = Modifier.size(48.dp),
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("This profile is private", color = MUTED, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Profile header
                    item {
                        ProfileHeader(profile = profile)
                    }

                    // Watchlist folder chips
                    item {
                        val folders = listOf(null to "All", "WATCHING" to "Watching", "COMPLETED" to "Completed", "PLANNING" to "Planning", "PAUSED" to "Paused", "DROPPED" to "Dropped")
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            folders.forEach { (value, label) ->
                                val isSelected = state.selectedFolder == value
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isSelected) ACCENT.copy(alpha = 0.2f) else BG_CARD)
                                        .clickable { viewModel.loadWatchlist(username, value) }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                ) {
                                    Text(
                                        label,
                                        color = if (isSelected) ACCENT else MUTED,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                }
                            }
                        }
                    }

                    // Watchlist entries
                    if (state.isLoadingWatchlist) {
                        item {
                            Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = ACCENT, modifier = Modifier.size(24.dp))
                            }
                        }
                    } else if (state.watchlist.isEmpty()) {
                        item {
                            Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                                Text("No anime in this list", color = MUTED, fontSize = 13.sp)
                            }
                        }
                    } else {
                        items(state.watchlist, key = { it.animeId }) { entry ->
                            WatchlistEntryCard(entry, onClick = { onAnimeClick(entry.animeId) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileHeader(profile: to.kuudere.anisuge.data.services.PublicProfile) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BG_CARD).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Avatar
        Box(
            Modifier.size(64.dp).clip(CircleShape).background(ACCENT.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center,
        ) {
            if (profile.avatar.isNullOrBlank()) {
                androidx.compose.material3.Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = ACCENT,
                    modifier = Modifier.size(32.dp),
                )
            } else {
                AsyncImage(
                    model = profile.avatar,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }

        Spacer(Modifier.width(16.dp))

        Column(Modifier.weight(1f)) {
            Text(
                profile.displayName ?: profile.username,
                color = TEXT,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                "@${profile.username}",
                color = MUTED,
                fontSize = 13.sp,
            )
            if (!profile.bio.isNullOrBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    profile.bio,
                    color = TEXT.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(8.dp))
            Row {
                if (!profile.joinDate.isNullOrBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Icon(
                            Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = MUTED,
                            modifier = Modifier.size(12.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Joined ${profile.joinDate.take(10)}", color = MUTED, fontSize = 11.sp)
                    }
                }
                if (!profile.website.isNullOrBlank()) {
                    Spacer(Modifier.width(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Icon(
                            Icons.Default.Language,
                            contentDescription = null,
                            tint = MUTED,
                            modifier = Modifier.size(12.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(profile.website, color = ACCENT, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun WatchlistEntryCard(entry: WatchlistEntry, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(BG_CARD)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Cover image
        val imageUrl = entry.anime?.imageUrl ?: ""
        if (imageUrl.isNotBlank()) {
            Box(
                Modifier.size(48.dp, 64.dp).clip(RoundedCornerShape(6.dp)).background(Color.White.copy(alpha = 0.05f)),
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
            Spacer(Modifier.width(12.dp))
        }

        Column(Modifier.weight(1f)) {
            Text(
                entry.anime?.displayTitle ?: entry.animeId,
                color = TEXT,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (entry.folder.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                val folderColor = when (entry.folder.uppercase()) {
                    "WATCHING" -> Color(0xFF4CAF50)
                    "COMPLETED" -> Color(0xFF2196F3)
                    "PLANNING" -> Color(0xFFFF9800)
                    "PAUSED" -> Color(0xFFFFEB3B)
                    "DROPPED" -> Color(0xFFF44336)
                    else -> MUTED
                }
                Box(
                    Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(folderColor.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        entry.folder.replaceFirstChar { it.uppercase() },
                        color = folderColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
