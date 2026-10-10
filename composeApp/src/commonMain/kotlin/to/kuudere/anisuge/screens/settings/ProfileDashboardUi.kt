package com.r3ap3redit.anisurgex.screens.settings

import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.chat_bg
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.data.models.UserProfile
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.ProfileAvatar
import org.jetbrains.compose.resources.painterResource

// ── Color Constants matching the Discord/Custom Anime Profile theme ────────
private val ProfileCanvasBg = Color(0xFF0B0A11)
private val ProfileCardBg = Color(0xFF13121C)
private val ProfileCardBorder = Color(0xFF262436)
private val ProfileOnlineGreen = Color(0xFF22C55E)
private val ProfileAccentCyan = Color(0xFF38BDF8)
private val ProfileGoldAccent = Color(0xFFF59E0B)

/**
 * Modern Anime Profile Cover Banner with subtle bottom fade.
 */
@Composable
internal fun ProfileCoverBanner(
    coverUrl: String?,
    height: Int = 180,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height.dp)
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
    ) {
        if (!coverUrl.isNullOrBlank()) {
            AsyncImage(
                model = coverUrl,
                contentDescription = "Profile Cover",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Image(
                painter = painterResource(Res.drawable.chat_bg),
                contentDescription = "Profile Banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Cinematic gradient wash
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.20f),
                            Color.Black.copy(alpha = 0.40f),
                            ProfileCanvasBg.copy(alpha = 0.95f),
                        ),
                    ),
                ),
        )
    }
}

/**
 * Real user badges derived from genuine account properties.
 */
internal data class ProfileBadge(
    val label: String,
    val color: Color,
    val icon: ImageVector? = null,
)

internal fun resolveUserBadges(user: UserProfile?): List<ProfileBadge> {
    if (user == null) return listOf(ProfileBadge("GUEST", Color(0xFF94A3B8), Icons.Rounded.Person))
    return buildList {
        if (user.isDev) {
            add(ProfileBadge("DEVELOPER", Color(0xFFA855F7), Icons.Rounded.Code))
        }
        if (user.isStaff) {
            add(ProfileBadge("STAFF", Color(0xFFEF4444), Icons.Rounded.Shield))
        }
        if (user.isPremium) {
            val planLabel = user.premiumPlan?.uppercase()?.takeIf { it.isNotBlank() } ?: "PRO"
            add(ProfileBadge(planLabel, ProfileGoldAccent, Icons.Rounded.WorkspacePremium))
        }
        if (!user.rankTitle.isNullOrBlank()) {
            add(ProfileBadge(user.rankTitle, ProfileAccentCyan, Icons.Rounded.MilitaryTech))
        }
        if (!user.rankTier.isNullOrBlank()) {
            val tierColor = when (user.rankTier.lowercase()) {
                "diamond" -> Color(0xFF38BDF8)
                "gold" -> Color(0xFFF59E0B)
                "silver" -> Color(0xFF94A3B8)
                "bronze" -> Color(0xFFD97706)
                else -> Color(0xFF10B981)
            }
            add(ProfileBadge(user.rankTier.uppercase(), tierColor, Icons.Rounded.EmojiEvents))
        }
        if (user.reanimeConnected) {
            add(ProfileBadge("REANIME", Color(0xFFE11D48), Icons.Rounded.Sync))
        }
        if (user.discordConnected) {
            add(ProfileBadge("DISCORD", Color(0xFF5865F2), Icons.Rounded.Chat))
        }
        if (user.isEmailVerified == true) {
            add(ProfileBadge("VERIFIED", Color(0xFF22C55E), Icons.Rounded.Verified))
        }
        if (isEmpty()) {
            add(ProfileBadge("MEMBER", Color(0xFF94A3B8), Icons.Rounded.Person))
        }
    }
}

/**
 * Colorful Glowing Badge Pill.
 */
@Composable
internal fun ProfileBadgePill(
    text: String,
    accentColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = accentColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(12.dp))
            }
            Text(
                text = text,
                color = accentColor,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
            )
        }
    }
}

/**
 * Left-side action pill buttons stack for real Anisurge actions.
 */
@Composable
internal fun ProfileActionButtonsColumn(
    onEditProfile: () -> Unit,
    onTabSelect: (SettingsTab) -> Unit,
    coins: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.width(170.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ProfileActionButton(
            label = "Edit Profile",
            icon = Icons.Rounded.Edit,
            onClick = onEditProfile,
        )
        ProfileActionButton(
            label = "Appearance",
            icon = Icons.Rounded.Palette,
            onClick = { onTabSelect(SettingsTab.Appearance) },
        )
        ProfileActionButton(
            label = "Store",
            icon = Icons.Rounded.ShoppingBag,
            onClick = { onTabSelect(SettingsTab.Shop) },
        )
        ProfileActionButton(
            label = "Berries",
            icon = Icons.Rounded.MonetizationOn,
            badge = "฿$coins",
            badgeColor = ProfileGoldAccent,
            onClick = { onTabSelect(SettingsTab.Berries) },
        )
        ProfileActionButton(
            label = "Community",
            icon = Icons.Rounded.Forum,
            onClick = { onTabSelect(SettingsTab.Community) },
        )
    }
}

/**
 * Sleek Dark Action Button Pill.
 */
@Composable
internal fun ProfileActionButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    badge: String? = null,
    badgeColor: Color = Color(0xFFEC4899),
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF161522),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(15.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            if (badge != null) {
                Surface(
                    shape = CircleShape,
                    color = badgeColor,
                ) {
                    Text(
                        text = badge,
                        color = Color.Black,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

/**
 * Real Stat Counter Tile.
 */
@Composable
internal fun ProfileStatCounterTile(
    icon: ImageVector,
    iconColor: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF13121E),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.07f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = iconColor.copy(alpha = 0.16f),
                modifier = Modifier.size(34.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(17.dp))
                }
            }
            Column {
                Text(
                    text = value,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = label,
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Level & XP Progress Bar using genuine user level and experience points.
 */
@Composable
internal fun ProfileLevelProgressBar(
    level: Int,
    xp: Long,
    xpToNext: Int,
    modifier: Modifier = Modifier,
) {
    val totalRequired = if (xpToNext > 0) xp + xpToNext else xp.coerceAtLeast(1)
    val fraction = if (totalRequired > 0) (xp.toFloat() / totalRequired.toFloat()).coerceIn(0f, 1f) else 0f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF141320))
            .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)), RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.ElectricBolt, contentDescription = null, tint = ProfileGoldAccent, modifier = Modifier.size(16.dp))
                Text("Level $level", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                if (xpToNext > 0) "$xpToNext XP to Level ${level + 1}" else "$xp Total XP",
                color = Color.White.copy(alpha = 0.60f),
                fontSize = 11.5.sp,
            )
        }

        // Glowing progress track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFFFDF7D), ProfileGoldAccent, Color(0xFFF97316)),
                        ),
                    ),
            )
        }
    }
}

/**
 * Real About Me Card with bio, website link, and location.
 */
@Composable
internal fun ProfileAboutMeCard(
    bio: String?,
    website: String?,
    location: String? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ProfileCardBg,
        border = BorderStroke(1.dp, ProfileCardBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = ProfileAccentCyan, modifier = Modifier.size(18.dp))
                Text("About Me", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            if (!bio.isNullOrBlank()) {
                Text(
                    text = bio,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
            } else {
                Text(
                    text = "No bio added yet. Tap Edit Profile to set your bio.",
                    color = Color.White.copy(alpha = 0.45f),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
            }
            if (!website.isNullOrBlank() || !location.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (!website.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.Link, contentDescription = null, tint = ProfileAccentCyan, modifier = Modifier.size(14.dp))
                            Text(
                                text = website.removePrefix("https://").removePrefix("http://"),
                                color = ProfileAccentCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    if (!location.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Color(0xFFF472B6), modifier = Modifier.size(14.dp))
                            Text(
                                text = location,
                                color = Color.White.copy(alpha = 0.70f),
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full Desktop Anime Profile Dashboard (purely real data, styled to user's layout design).
 */
@Composable
internal fun ModernDesktopProfileDashboard(
    uiState: SettingsUiState,
    onTabSelect: (SettingsTab) -> Unit,
    onOpenAccount: () -> Unit,
    onBuyPremium: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val user = uiState.userProfile
    val displayName = user?.displayName?.takeIf { it.isNotBlank() }
        ?: user?.username?.takeIf { it.isNotBlank() }
        ?: user?.name?.takeIf { it.isNotBlank() }
        ?: if (uiState.isSignedIn) "User" else "Guest"
    val level = user?.level ?: 1
    val xp = user?.xp ?: 0L
    val xpToNext = user?.xpToNext ?: 0
    val coins = user?.coins ?: 0

    val isOnline = !uiState.isOffline && uiState.isSignedIn
    val statusText = when {
        uiState.isOffline -> "Offline"
        uiState.isSignedIn -> "Online"
        else -> "Guest"
    }
    val statusColor = if (isOnline) ProfileOnlineGreen else Color(0xFF94A3B8)
    val badges = resolveUserBadges(user)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Master Profile Card with Cover Banner & Layout
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ProfileCardBg,
            border = BorderStroke(1.dp, ProfileCardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.fillMaxWidth()) {
                // Cover Art Header
                ProfileCoverBanner(coverUrl = user?.chatWallpaperUrl, height = 190)

                // Main Profile Body
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(22.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    // LEFT COLUMN: Avatar + Real Action Buttons
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        // Offset Avatar with Glow
                        Box(
                            modifier = Modifier
                                .offset(y = (-40).dp)
                                .shadow(16.dp, CircleShape, ambientColor = Color(0xFF8B5CF6).copy(alpha = 0.4f)),
                        ) {
                            ProfileAvatar(
                                url = user?.effectiveAvatar,
                                avatarSize = 96.dp,
                                frameUrl = user?.equippedFrameUrl,
                                frameCacheKey = user?.equippedFrameItemId,
                                contentDescription = displayName,
                            )
                        }

                        // Action Buttons Pill Stack
                        Box(Modifier.offset(y = (-30).dp)) {
                            ProfileActionButtonsColumn(
                                onEditProfile = onOpenAccount,
                                onTabSelect = onTabSelect,
                                coins = coins,
                            )
                        }
                    }

                    // RIGHT COLUMN: Username, Real Badges, Stats, Level Progress, About Me
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        // Username + Real Status Badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = displayName,
                                color = ProfileAccentCyan,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-0.5).sp,
                            )
                            if (user?.isPremium == true) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = ProfileGoldAccent,
                                ) {
                                    Text(
                                        "PRO",
                                        color = Color.Black,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.width(4.dp))
                            Surface(
                                shape = CircleShape,
                                color = statusColor.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.40f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Box(Modifier.size(6.dp).clip(CircleShape).background(statusColor))
                                    Text(statusText, color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (!user?.username.isNullOrBlank() && user?.username != displayName) {
                            Text(
                                text = "@${user?.username}",
                                color = Color.White.copy(alpha = 0.50f),
                                fontSize = 13.sp,
                                modifier = Modifier.offset(y = (-8).dp),
                            )
                        }

                        // Real Badges Showcase
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            badges.forEach { badge ->
                                ProfileBadgePill(badge.label, badge.color, icon = badge.icon)
                            }
                        }

                        // Real Stat Counters Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ProfileStatCounterTile(
                                icon = Icons.Rounded.Star,
                                iconColor = ProfileGoldAccent,
                                value = "Level $level",
                                label = "User Level",
                                modifier = Modifier.weight(1f),
                            )
                            ProfileStatCounterTile(
                                icon = Icons.Rounded.MonetizationOn,
                                iconColor = ProfileGoldAccent,
                                value = "฿ $coins",
                                label = "Berries",
                                modifier = Modifier.weight(1f),
                            )
                            ProfileStatCounterTile(
                                icon = Icons.Rounded.Bolt,
                                iconColor = Color(0xFFA855F7),
                                value = "$xp XP",
                                label = "Experience",
                                modifier = Modifier.weight(1f),
                            )
                            val joinedDate = user?.joinDate?.split("T")?.firstOrNull() ?: user?.ago
                            ProfileStatCounterTile(
                                icon = if ((user?.karmaPoints ?: 0) > 0) Icons.Rounded.Favorite else Icons.Rounded.CalendarMonth,
                                iconColor = ProfileAccentCyan,
                                value = if ((user?.karmaPoints ?: 0) > 0) "${user?.karmaPoints} Karma" else joinedDate ?: "Active",
                                label = if ((user?.karmaPoints ?: 0) > 0) "Reputation" else "Joined",
                                modifier = Modifier.weight(1f),
                            )
                        }

                        // Real Level Progress Bar
                        ProfileLevelProgressBar(
                            level = level,
                            xp = xp,
                            xpToNext = xpToNext,
                        )

                        // Real About Me Card
                        ProfileAboutMeCard(
                            bio = user?.bio,
                            website = user?.website,
                            location = user?.location,
                        )
                    }
                }
            }
        }

        // Section Header for App Settings
        Text(
            text = "APPLICATION SETTINGS & PREFERENCES",
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.6.sp,
            modifier = Modifier.padding(top = 8.dp, start = 4.dp),
        )

        // 4-Column Bento Nav Cards for App Settings
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BentoNavCard(
                title = "Store",
                subtitle = "Frames & Cosmetics",
                icon = Icons.Rounded.ShoppingBag,
                iconColor = Color(0xFFEC4899),
                onClick = { onTabSelect(SettingsTab.Shop) },
                modifier = Modifier.weight(1f),
            )
            BentoNavCard(
                title = "Berries",
                subtitle = "Balance & Claim",
                icon = Icons.Rounded.Star,
                iconColor = Color(0xFFF59E0B),
                onClick = { onTabSelect(SettingsTab.Berries) },
                modifier = Modifier.weight(1f),
            )
            BentoNavCard(
                title = "Preferences",
                subtitle = "Playback & Audio",
                icon = Icons.Rounded.Settings,
                iconColor = Color(0xFFA855F7),
                onClick = { onTabSelect(SettingsTab.Preferences) },
                modifier = Modifier.weight(1f),
            )
            BentoNavCard(
                title = "Servers",
                subtitle = "Source Priority",
                icon = Icons.Rounded.Dns,
                iconColor = Color(0xFF3B82F6),
                onClick = { onTabSelect(SettingsTab.Servers) },
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BentoNavCard(
                title = "Appearance",
                subtitle = "Theme & Layout",
                icon = Icons.Rounded.Palette,
                iconColor = Color(0xFF6366F1),
                onClick = { onTabSelect(SettingsTab.Appearance) },
                modifier = Modifier.weight(1f),
            )
            BentoNavCard(
                title = "Extensions",
                subtitle = "ASX Repos & Scrapers",
                icon = Icons.Rounded.Extension,
                iconColor = Color(0xFF06B6D4),
                onClick = { onTabSelect(SettingsTab.Extensions) },
                modifier = Modifier.weight(1f),
            )
            BentoNavCard(
                title = "Sync",
                subtitle = "MAL & AniList",
                icon = Icons.Rounded.Sync,
                iconColor = Color(0xFF14B8A6),
                onClick = { onTabSelect(SettingsTab.Sync) },
                modifier = Modifier.weight(1f),
            )
            BentoNavCard(
                title = "Security",
                subtitle = "App Lock & Sessions",
                icon = Icons.Rounded.Security,
                iconColor = Color(0xFFEF4444),
                onClick = { onTabSelect(SettingsTab.Security) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * Mobile-Optimized Anime Profile Dashboard (purely real data, responsive).
 */
@Composable
internal fun ModernMobileProfileDashboard(
    uiState: SettingsUiState,
    onTabSelect: (SettingsTab) -> Unit,
    onOpenAccount: () -> Unit,
    onBuyPremium: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val user = uiState.userProfile
    val displayName = user?.displayName?.takeIf { it.isNotBlank() }
        ?: user?.username?.takeIf { it.isNotBlank() }
        ?: user?.name?.takeIf { it.isNotBlank() }
        ?: if (uiState.isSignedIn) "User" else "Guest"
    val level = user?.level ?: 1
    val xp = user?.xp ?: 0L
    val xpToNext = user?.xpToNext ?: 0
    val coins = user?.coins ?: 0

    val isOnline = !uiState.isOffline && uiState.isSignedIn
    val statusText = when {
        uiState.isOffline -> "Offline"
        uiState.isSignedIn -> "Online"
        else -> "Guest"
    }
    val statusColor = if (isOnline) ProfileOnlineGreen else Color(0xFF94A3B8)
    val badges = resolveUserBadges(user)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Mobile Profile Hero Card with Banner
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ProfileCardBg,
            border = BorderStroke(1.dp, ProfileCardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.fillMaxWidth()) {
                ProfileCoverBanner(coverUrl = user?.chatWallpaperUrl, height = 140)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Avatar & Username Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(y = (-30).dp)
                                .shadow(12.dp, CircleShape),
                        ) {
                            ProfileAvatar(
                                url = user?.effectiveAvatar,
                                avatarSize = 76.dp,
                                frameUrl = user?.equippedFrameUrl,
                                frameCacheKey = user?.equippedFrameItemId,
                                contentDescription = displayName,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f).offset(y = (-14).dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = displayName,
                                    color = ProfileAccentCyan,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (user?.isPremium == true) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = ProfileGoldAccent,
                                    ) {
                                        Text(
                                            "PRO",
                                            color = Color.Black,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.padding(top = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Box(Modifier.size(6.dp).clip(CircleShape).background(statusColor))
                                Text(statusText, color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Real Action buttons in a horizontal scrollable row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            onClick = onOpenAccount,
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF1E1D2E),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(Icons.Rounded.Edit, null, tint = Color.White, modifier = Modifier.size(13.dp))
                                Text("Edit Profile", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Surface(
                            onClick = { onTabSelect(SettingsTab.Appearance) },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF1E1D2E),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(Icons.Rounded.Palette, null, tint = Color.White, modifier = Modifier.size(13.dp))
                                Text("Appearance", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Surface(
                            onClick = { onTabSelect(SettingsTab.Shop) },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF1E1D2E),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(Icons.Rounded.ShoppingBag, null, tint = Color.White, modifier = Modifier.size(13.dp))
                                Text("Store", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Surface(
                            onClick = { onTabSelect(SettingsTab.Berries) },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF1E1D2E),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(Icons.Rounded.MonetizationOn, null, tint = ProfileGoldAccent, modifier = Modifier.size(13.dp))
                                Text("Berries (฿$coins)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Surface(
                            onClick = { onTabSelect(SettingsTab.Community) },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF1E1D2E),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(Icons.Rounded.Forum, null, tint = Color.White, modifier = Modifier.size(13.dp))
                                Text("Community", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    // Real Badges Showcase
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        badges.forEach { badge ->
                            ProfileBadgePill(badge.label, badge.color, icon = badge.icon)
                        }
                    }

                    // Stats Grid (2x2 on Mobile, pure real stats)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ProfileStatCounterTile(
                            icon = Icons.Rounded.Star,
                            iconColor = ProfileGoldAccent,
                            value = "Level $level",
                            label = "User Level",
                            modifier = Modifier.weight(1f),
                        )
                        ProfileStatCounterTile(
                            icon = Icons.Rounded.MonetizationOn,
                            iconColor = ProfileGoldAccent,
                            value = "฿ $coins",
                            label = "Berries",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ProfileStatCounterTile(
                            icon = Icons.Rounded.Bolt,
                            iconColor = Color(0xFFA855F7),
                            value = "$xp XP",
                            label = "Experience",
                            modifier = Modifier.weight(1f),
                        )
                        val joinedDate = user?.joinDate?.split("T")?.firstOrNull() ?: user?.ago
                        ProfileStatCounterTile(
                            icon = if ((user?.karmaPoints ?: 0) > 0) Icons.Rounded.Favorite else Icons.Rounded.CalendarMonth,
                            iconColor = ProfileAccentCyan,
                            value = if ((user?.karmaPoints ?: 0) > 0) "${user?.karmaPoints} Karma" else joinedDate ?: "Active",
                            label = if ((user?.karmaPoints ?: 0) > 0) "Reputation" else "Joined",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Real Level Progress Bar
                    ProfileLevelProgressBar(
                        level = level,
                        xp = xp,
                        xpToNext = xpToNext,
                    )

                    // Real About Me
                    ProfileAboutMeCard(
                        bio = user?.bio,
                        website = user?.website,
                        location = user?.location,
                    )
                }
            }
        }
    }
}
