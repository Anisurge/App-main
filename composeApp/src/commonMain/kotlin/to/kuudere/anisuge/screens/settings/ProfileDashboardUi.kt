package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Surface
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.chat_bg
import coil3.compose.AsyncImage
import com.composables.icons.lucide.Award
import com.composables.icons.lucide.BadgeCheck
import com.composables.icons.lucide.Calendar
import com.composables.icons.lucide.Code
import com.composables.icons.lucide.Coins
import com.composables.icons.lucide.Crown
import com.composables.icons.lucide.Heart
import com.composables.icons.lucide.Link
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.MapPin
import com.composables.icons.lucide.MessageCircle
import com.composables.icons.lucide.Palette
import com.composables.icons.lucide.Pencil
import com.composables.icons.lucide.RefreshCw
import com.composables.icons.lucide.Shield
import com.composables.icons.lucide.ShoppingBag
import com.composables.icons.lucide.Star
import com.composables.icons.lucide.Trophy
import com.composables.icons.lucide.User
import com.composables.icons.lucide.Zap
import com.r3ap3redit.anisurgex.data.models.UserProfile
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.ProfileAvatar
import org.jetbrains.compose.resources.painterResource
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

internal val ProfileOnlineGreen = Color(0xFF22C55E)
internal val ProfileGoldAccent = Color(0xFFF59E0B)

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
            .squircleClip(cornerRadius = 22.dp),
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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = if (AppColors.isDark) 0.20f else 0.10f),
                            Color.Black.copy(alpha = if (AppColors.isDark) 0.45f else 0.25f),
                            AppColors.background.copy(alpha = 0.95f),
                        ),
                    ),
                ),
        )
    }
}

internal data class ProfileBadge(
    val label: String,
    val color: Color,
    val icon: ImageVector? = null,
)

internal fun resolveUserBadges(user: UserProfile?): List<ProfileBadge> {
    if (user == null) return listOf(ProfileBadge("GUEST", AppColors.textMuted, Lucide.User))
    return buildList {
        if (user.isDev) {
            add(ProfileBadge("DEVELOPER", Color(0xFFA855F7), Lucide.Code))
        }
        if (user.isStaff) {
            add(ProfileBadge("STAFF", Color(0xFFEF4444), Lucide.Shield))
        }
        if (user.isPremium) {
            val planLabel = user.premiumPlan?.uppercase()?.takeIf { it.isNotBlank() } ?: "PRO"
            add(ProfileBadge(planLabel, ProfileGoldAccent, Lucide.Crown))
        }
        if (!user.rankTitle.isNullOrBlank()) {
            add(ProfileBadge(user.rankTitle, AppColors.accent, Lucide.Award))
        }
        if (!user.rankTier.isNullOrBlank()) {
            val tierColor = when (user.rankTier.lowercase()) {
                "diamond" -> Color(0xFF38BDF8)
                "gold" -> Color(0xFFF59E0B)
                "silver" -> Color(0xFF94A3B8)
                "bronze" -> Color(0xFFD97706)
                else -> Color(0xFF10B981)
            }
            add(ProfileBadge(user.rankTier.uppercase(), tierColor, Lucide.Trophy))
        }
        if (user.reanimeConnected) {
            add(ProfileBadge("REANIME", Color(0xFFE11D48), Lucide.RefreshCw))
        }
        if (user.discordConnected) {
            add(ProfileBadge("DISCORD", Color(0xFF5865F2), Lucide.MessageCircle))
        }
        if (user.isEmailVerified == true) {
            add(ProfileBadge("VERIFIED", Color(0xFF22C55E), Lucide.BadgeCheck))
        }
        if (isEmpty()) {
            add(ProfileBadge("MEMBER", AppColors.textMuted, Lucide.User))
        }
    }
}

@Composable
internal fun ProfileBadgePill(
    text: String,
    accentColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .squircleBackground(
                color = accentColor.copy(alpha = if (AppColors.isDark) 0.16f else 0.12f),
                cornerRadius = 8.dp,
            )
            .squircleClip(cornerRadius = 8.dp)
            .padding(horizontal = 9.dp, vertical = 4.dp),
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

@Composable
internal fun ProfileQuickPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    badge: String? = null,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val pillBg by animateColorAsState(
        targetValue = if (hovered) AppColors.accent.copy(alpha = 0.18f) else AppColors.surfaceVariant,
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "profileQuickPillBg",
    )
    Box(
        modifier = modifier
            .settingsPressFeedback(interaction, pressedScale = 0.96f, hoveredScale = 1.02f)
            .squircleBackground(color = pillBg, cornerRadius = 12.dp)
            .squircleClip(cornerRadius = 12.dp)
            .hoverable(interaction)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .heightIn(min = 44.dp)
            .padding(horizontal = 8.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = AppColors.accent,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = if (badge != null) "$label ($badge)" else label,
                color = AppColors.text,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}

@Composable
internal fun ProfileStatCounterTile(
    icon: ImageVector,
    iconColor: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .squircleBackground(color = iconColor.copy(alpha = 0.16f), cornerRadius = 10.dp)
                    .squircleClip(cornerRadius = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(17.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = value,
                    color = AppColors.text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = label,
                    color = AppColors.textMuted,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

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
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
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
                Icon(Lucide.Zap, contentDescription = null, tint = ProfileGoldAccent, modifier = Modifier.size(16.dp))
                Text("Level $level", color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                if (xpToNext > 0) "$xpToNext XP to Level ${level + 1}" else "$xp Total XP",
                color = AppColors.textMuted,
                fontSize = 11.5.sp,
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(CircleShape)
                .background(AppColors.text.copy(alpha = 0.10f)),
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

@Composable
internal fun ProfileAboutMeCard(
    bio: String?,
    website: String?,
    location: String? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 18.dp)
            .squircleClip(cornerRadius = 18.dp)
            .padding(18.dp),
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Lucide.User, contentDescription = null, tint = AppColors.accent, modifier = Modifier.size(18.dp))
                Text("About Me", color = AppColors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            if (!bio.isNullOrBlank()) {
                Text(
                    text = bio,
                    color = AppColors.text.copy(alpha = 0.88f),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
            } else {
                Text(
                    text = "No bio added yet. Tap Edit Profile to set your bio.",
                    color = AppColors.textMuted,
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
                            Icon(Lucide.Link, contentDescription = null, tint = AppColors.accent, modifier = Modifier.size(14.dp))
                            Text(
                                text = website.removePrefix("https://").removePrefix("http://"),
                                color = AppColors.accent,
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
                            Icon(Lucide.MapPin, contentDescription = null, tint = Color(0xFFF472B6), modifier = Modifier.size(14.dp))
                            Text(
                                text = location,
                                color = AppColors.textMuted,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ModernMobileProfileDashboard(
    uiState: SettingsUiState,
    onTabSelect: (SettingsTab) -> Unit,
    onOpenAccount: () -> Unit,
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
    val statusColor = if (isOnline) ProfileOnlineGreen else AppColors.textMuted
    val badges = resolveUserBadges(user)
    val editInteraction = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .settingsCardEntrance(0)
                .squircleBackground(color = AppColors.surface, cornerRadius = 22.dp)
                .squircleClip(cornerRadius = 22.dp),
        ) {
            Column(Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    ProfileCoverBanner(coverUrl = user?.chatWallpaperUrl, height = 130)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(top = 82.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        val hasFrame = !user?.equippedFrameUrl.isNullOrBlank()
                        Box(
                            modifier = if (!hasFrame) {
                                Modifier.border(2.5.dp, AppColors.background, CircleShape)
                            } else {
                                Modifier
                            },
                        ) {
                            ProfileAvatar(
                                url = user?.effectiveAvatar,
                                avatarSize = 74.dp,
                                frameUrl = user?.equippedFrameUrl,
                                frameCacheKey = user?.equippedFrameItemId,
                                contentDescription = displayName,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .padding(bottom = 6.dp)
                                .settingsPressFeedback(editInteraction, pressedScale = 0.95f, hoveredScale = 1.02f)
                                .squircleBackground(color = AppColors.surfaceVariant.copy(alpha = 0.92f), cornerRadius = 12.dp)
                                .squircleClip(cornerRadius = 12.dp)
                                .hoverable(editInteraction)
                                .clickable(
                                    interactionSource = editInteraction,
                                    indication = null,
                                    onClick = onOpenAccount,
                                )
                                .heightIn(min = 44.dp)
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    Lucide.Pencil,
                                    contentDescription = null,
                                    tint = AppColors.text,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    "Edit Profile",
                                    color = AppColors.text,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 10.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(13.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Text(
                                text = displayName,
                                color = AppColors.text,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-0.4).sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (user?.isPremium == true) {
                                Surface(
                                    shape = SettingsButtonShape,
                                    color = ProfileGoldAccent,
                                ) {
                                    Text(
                                        "PRO",
                                        color = Color.Black,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (!user?.username.isNullOrBlank() && user.username != displayName) {
                                Text(
                                    text = "@${user.username}",
                                    color = AppColors.textMuted,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                Box(Modifier.size(3.dp).clip(CircleShape).background(AppColors.textMuted.copy(alpha = 0.5f)))
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.5.dp),
                            ) {
                                Box(
                                    Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(statusColor),
                                )
                                Text(
                                    statusText,
                                    color = statusColor,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        badges.forEach { badge ->
                            ProfileBadgePill(badge.label, badge.color, icon = badge.icon)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ProfileQuickPill(
                            label = "Appearance",
                            icon = Lucide.Palette,
                            onClick = { onTabSelect(SettingsTab.Appearance) },
                            modifier = Modifier.weight(1f),
                        )
                        ProfileQuickPill(
                            label = "Store",
                            icon = Lucide.ShoppingBag,
                            onClick = { onTabSelect(SettingsTab.Shop) },
                            modifier = Modifier.weight(1f),
                        )
                        ProfileQuickPill(
                            label = "Berries",
                            icon = Lucide.Coins,
                            badge = "฿$coins",
                            onClick = { onTabSelect(SettingsTab.Berries) },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ProfileStatCounterTile(
                            icon = Lucide.Star,
                            iconColor = ProfileGoldAccent,
                            value = "Level $level",
                            label = "User Level",
                            modifier = Modifier.weight(1f),
                        )
                        ProfileStatCounterTile(
                            icon = Lucide.Coins,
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
                            icon = Lucide.Zap,
                            iconColor = Color(0xFFA855F7),
                            value = "$xp XP",
                            label = "Experience",
                            modifier = Modifier.weight(1f),
                        )
                        val joinedDate = user?.joinDate?.split("T")?.firstOrNull() ?: user?.ago
                        ProfileStatCounterTile(
                            icon = if ((user?.karmaPoints ?: 0) > 0) Lucide.Heart else Lucide.Calendar,
                            iconColor = AppColors.accent,
                            value = if ((user?.karmaPoints ?: 0) > 0) "${user?.karmaPoints} Karma" else joinedDate ?: "Active",
                            label = if ((user?.karmaPoints ?: 0) > 0) "Reputation" else "Joined",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    ProfileLevelProgressBar(
                        level = level,
                        xp = xp,
                        xpToNext = xpToNext,
                    )

                    if (!user?.bio.isNullOrBlank() || !user?.website.isNullOrBlank() || !user?.location.isNullOrBlank()) {
                        ProfileAboutMeCard(
                            bio = user.bio,
                            website = user.website,
                            location = user.location,
                        )
                    }
                }
            }
        }
    }
}
