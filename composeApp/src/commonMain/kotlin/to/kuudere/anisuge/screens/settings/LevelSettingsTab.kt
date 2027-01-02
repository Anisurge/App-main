package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.LinearProgressIndicator
import com.r3ap3redit.anisurgex.ui.Text
import com.r3ap3redit.anisurgex.ui.TextField
import com.r3ap3redit.anisurgex.ui.TextFieldDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Bookmark
import com.composables.icons.lucide.Calendar
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.MessageCircle
import com.composables.icons.lucide.Palette
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.RefreshCw
import com.composables.icons.lucide.Trophy
import com.r3ap3redit.anisurgex.data.services.LevelLeaderboardEntry
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.LevelRankTag
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.RankTier
import com.r3ap3redit.anisurgex.ui.rankRoadmap
import com.r3ap3redit.anisurgex.ui.rankTitleForLevel
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

private val XP_COLOR = Color(0xFFBF80FF)
private val DAILY_COLOR = Color(0xFF4ADE80)
private val GOLD_COLOR = Color(0xFFFFD54F)
private val LOCKED_COLOR get() = AppColors.surfaceVariant

private data class PerkItem(val level: Int, val title: String, val desc: String)

private data class XpSource(val icon: ImageVector, val title: String, val subtitle: String)

private val XP_SOURCES = listOf(
    XpSource(Lucide.MessageCircle, "Chat Message", "+10 XP · per message"),
    XpSource(Lucide.Play, "Watch Episode", "+75 XP · once per episode"),
    XpSource(Lucide.Calendar, "Daily Login", "+15 XP · once per day"),
    XpSource(Lucide.Trophy, "Game Win", "+10 XP · per win"),
    XpSource(Lucide.Bookmark, "Add Watchlist", "+5 XP · once per anime"),
)

private val PERKS = listOf(
    PerkItem(3, "Custom Name Color", "Unlock color presets"),
    PerkItem(5, "50 Berries", "Bonus reward"),
    PerkItem(10, "Chat Image Upload", "Send images in community chat"),
    PerkItem(20, "Free Name Color", "Unlimited color picker"),
    PerkItem(35, "200 Berries + Frame", "Rare cosmetic"),
    PerkItem(40, "Reduced Cooldown", "15s chat cooldown (legacy)"),
    PerkItem(45, "Animated Glow", "Profile effect"),
    PerkItem(50, "Legendary Frame", "Veteran badge"),
)

@Composable
fun LevelSettingsTab(
    uiState: SettingsUiState,
    onClearClaimResult: () -> Unit,
    onRefresh: () -> Unit,
    onSaveNameColor: (String?) -> Unit = {},
    showPageHeader: Boolean = false,
) {
    val user = uiState.userProfile

    LaunchedEffect(uiState.levelClaimResult) {
        if (uiState.levelClaimResult != null) {
            kotlinx.coroutines.delay(2500)
            onClearClaimResult()
        }
    }

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
        if (showPageHeader) {
            SettingsPageHeader(
                title = "Level",
                subtitle = "XP, ranks, perks, and leaderboard",
                icon = Lucide.Trophy,
                iconColor = Color(0xFFEAB308),
                trailing = { LevelRefreshButton(onRefresh = onRefresh) },
            )
        } else {
            Row(
                Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                LevelRefreshButton(onRefresh = onRefresh)
            }
        }

        if (user == null) {
            Box(Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                Text("Please log in to view your level", color = AppColors.textMuted, fontSize = 14.sp)
            }
            return
        }

        uiState.levelClaimResult?.let { msg ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .squircleBackground(color = XP_COLOR.copy(alpha = 0.16f), cornerRadius = MizukiShape.ControlRadius)
                    .squircleClip(cornerRadius = MizukiShape.ControlRadius)
                    .padding(14.dp),
            ) {
                Text(msg, color = XP_COLOR, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SettingsAdaptiveColumns(
                left = {
                    LevelProgressCard(user, Modifier.settingsCardEntrance(0))
                    RankRoadmapCard(user.level, Modifier.settingsCardEntrance(1))
                    if (user.level >= 3 || user.level >= 20) {
                        NameColorCard(
                            currentColor = user.nameColor,
                            unlockedFree = user.level >= 20,
                            onSelect = onSaveNameColor,
                            isSaving = uiState.isSavingNameColor,
                            modifier = Modifier.settingsCardEntrance(2),
                        )
                    }
                },
                right = {
                    HowToGainXpCard(Modifier.settingsCardEntrance(3))
                    PerksCard(user.level, Modifier.settingsCardEntrance(4))
                },
            )
            LeaderboardCard(uiState.levelLeaderboard, uiState.isLoadingLevel, user.id, Modifier.settingsCardEntrance(5))
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun LevelRefreshButton(onRefresh: () -> Unit) {
    val reduceMotion = rememberSettingsReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "levelRefreshBg",
    )
    Box(
        modifier = Modifier
            .size(44.dp)
            .settingsPressFeedback(inter, 0.92f, 1.04f)
            .squircleBackground(color = bg, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .hoverable(inter)
            .clickable(interactionSource = inter, indication = null, onClick = onRefresh),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Lucide.RefreshCw, contentDescription = "Refresh", tint = AppColors.textMuted, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun LevelProgressCard(
    user: com.r3ap3redit.anisurgex.data.models.UserProfile,
    modifier: Modifier = Modifier,
) {
    val tier = RankTier.fromApi(user.rankTier, user.level)
    val title = rankTitleForLevel(user.level, user.rankTitle)
    val accent = AppColors.accent

    Box(
        modifier = modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
            .squircleClip(cornerRadius = MizukiShape.CardRadius)
            .padding(18.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .squircleBackground(color = accent.copy(alpha = 0.16f), cornerRadius = MizukiShape.ControlRadius),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("${user.level}", color = AppColors.text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Level ${user.level}",
                        color = accent,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        title,
                        color = AppColors.text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text("${user.xp} Total XP", color = AppColors.textMuted, fontSize = 12.sp, fontWeight = FontWeight.Normal)
                }

                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LevelRankTag(
                        level = user.level,
                        rankTitle = user.rankTitle,
                        rankTier = tier,
                        showTitle = false,
                        compact = false,
                        fontSize = 11.sp,
                    )
                    if (user.canSendChatImages) {
                        Box(
                            modifier = Modifier
                                .squircleBackground(color = DAILY_COLOR.copy(alpha = 0.18f), cornerRadius = 8.dp)
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                        ) {
                            Text("Chat Images", color = DAILY_COLOR, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            val totalForThisLevel = if (user.xpToNext > 0) user.xp + user.xpToNext else user.xp.coerceAtLeast(1)
            val progress = (user.xp.toFloat() / totalForThisLevel.toFloat()).coerceIn(0f, 1f)

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .squircleClip(cornerRadius = 4.dp),
                color = accent,
                trackColor = AppColors.surfaceVariant,
            )

            Spacer(Modifier.height(10.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${user.xp} XP", color = AppColors.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("${user.xpToNext} XP to Level ${user.level + 1}", color = AppColors.textMuted, fontSize = 12.sp, fontWeight = FontWeight.Normal)
            }
        }
    }
}

@Composable
private fun LevelSkeuoCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = MizukiShape.CardRadius,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surface, cornerRadius = cornerRadius)
            .squircleClip(cornerRadius = cornerRadius)
            .padding(18.dp),
    ) {
        content()
    }
}

@Composable
private fun RankRoadmapCard(currentLevel: Int, modifier: Modifier = Modifier) {
    val accent = AppColors.accent
    LevelSkeuoCard(modifier = modifier) {
        Column {
            Text("Rank Roadmap", color = AppColors.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(
                "Bronze 1–19 · Silver 20–39 · Gold 40–49 · Diamond 50+",
                color = AppColors.textMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 2.dp),
            )

            Spacer(Modifier.height(14.dp))

            rankRoadmap().forEach { (minLevel, title) ->
                val unlocked = currentLevel >= minLevel
                val tier = RankTier.fromLevel(minLevel)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .squircleBackground(
                            color = if (unlocked) accent.copy(alpha = 0.08f) else Color.Transparent,
                            cornerRadius = MizukiShape.ControlRadius,
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LevelRankTag(
                        level = minLevel,
                        rankTier = tier,
                        showTitle = false,
                        compact = true,
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            title,
                            color = if (unlocked) AppColors.text else AppColors.textMuted,
                            fontSize = 14.sp,
                            fontWeight = if (unlocked) FontWeight.Bold else FontWeight.Medium,
                        )
                        Text(
                            "Unlocks at Level $minLevel",
                            color = AppColors.textMuted,
                            fontSize = 11.sp,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(if (unlocked) DAILY_COLOR.copy(alpha = 0.2f) else AppColors.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (unlocked) "✓" else "·",
                            color = if (unlocked) DAILY_COLOR else AppColors.textMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HowToGainXpCard(modifier: Modifier = Modifier) {
    LevelSkeuoCard(modifier = modifier) {
        Column {
            Text("How to earn XP", color = AppColors.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(14.dp))
            XP_SOURCES.forEach { source -> XpSourceRow(source.icon, source.title, source.subtitle) }
        }
    }
}

@Composable
private fun XpSourceRow(icon: ImageVector, title: String, subtitle: String) {
    val accent = AppColors.accent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .squircleBackground(color = AppColors.surfaceVariant.copy(alpha = 0.65f), cornerRadius = MizukiShape.ControlRadius)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .squircleBackground(color = accent.copy(alpha = 0.16f), cornerRadius = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = AppColors.textMuted, fontSize = 11.sp, fontWeight = FontWeight.Normal)
        }
    }
}

@Composable
private fun PerksCard(currentLevel: Int, modifier: Modifier = Modifier) {
    val accent = AppColors.accent
    LevelSkeuoCard(modifier = modifier) {
        Column {
            Text("Unlocks & Perks", color = AppColors.text, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(14.dp))
            PERKS.forEach { perk ->
                val unlocked = currentLevel >= perk.level
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .squircleBackground(
                            color = if (unlocked) accent.copy(alpha = 0.08f) else Color.Transparent,
                            cornerRadius = MizukiShape.MediaRadius,
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (unlocked) accent.copy(alpha = 0.22f) else LOCKED_COLOR),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (unlocked) {
                            Text("✓", color = accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Text("${perk.level}", color = AppColors.textMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Level ${perk.level}",
                            color = if (unlocked) DAILY_COLOR else AppColors.textMuted,
                            fontSize = 11.sp,
                            fontWeight = if (unlocked) FontWeight.Bold else FontWeight.Normal,
                        )
                        Text(
                            perk.title,
                            color = if (unlocked) AppColors.text else AppColors.textMuted.copy(alpha = 0.6f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(perk.desc, color = AppColors.textMuted.copy(alpha = 0.7f), fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardCard(
    leaderboard: List<LevelLeaderboardEntry>,
    isLoading: Boolean,
    currentUserId: String?,
    modifier: Modifier = Modifier,
) {
    LevelSkeuoCard(modifier = modifier) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(GOLD_COLOR.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Lucide.Trophy,
                            contentDescription = null,
                            tint = GOLD_COLOR,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Leaderboard", color = AppColors.text, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Top community members", color = AppColors.textMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            if (isLoading && leaderboard.isEmpty()) {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = XP_COLOR, modifier = Modifier.size(28.dp))
                }
            } else if (leaderboard.isEmpty()) {
                Text(
                    "No leaderboard data yet",
                    color = AppColors.textMuted,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                )
            } else {
                val top1 = leaderboard.getOrNull(0)
                val top2 = leaderboard.getOrNull(1)
                val top3 = leaderboard.getOrNull(2)

                if (top1 != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        top2?.let { entry ->
                            LeaderboardPodiumItem(
                                entry = entry,
                                rank = 2,
                                badgeColor = Color(0xFF94A3B8),
                                avatarSize = 64.dp,
                                isMe = entry.userId == currentUserId,
                            )
                        }

                        LeaderboardPodiumItem(
                            entry = top1,
                            rank = 1,
                            badgeColor = GOLD_COLOR,
                            avatarSize = 82.dp,
                            isMe = top1.userId == currentUserId,
                        )

                        top3?.let { entry ->
                            LeaderboardPodiumItem(
                                entry = entry,
                                rank = 3,
                                badgeColor = Color(0xFFF97316),
                                avatarSize = 64.dp,
                                isMe = entry.userId == currentUserId,
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    leaderboard.drop(3).take(17).forEach { entry ->
                        val isMe = entry.userId == currentUserId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .squircleBackground(
                                    color = if (isMe) XP_COLOR.copy(alpha = 0.14f) else AppColors.surfaceVariant.copy(alpha = 0.65f),
                                    cornerRadius = MizukiShape.MediaRadius,
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(AppColors.surface),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    (entry.username ?: "U").take(1).uppercase(),
                                    color = AppColors.text,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    entry.username ?: "User",
                                    color = if (isMe) XP_COLOR else AppColors.text,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "${formatXpShort(entry.xp)} XP · Level ${entry.level}",
                                    color = GOLD_COLOR,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(top = 1.dp),
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(AppColors.surface),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "${entry.rank}",
                                    color = AppColors.text,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardPodiumItem(
    entry: LevelLeaderboardEntry,
    rank: Int,
    badgeColor: Color,
    avatarSize: Dp,
    isMe: Boolean,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(96.dp),
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(avatarSize)
                    .clip(CircleShape)
                    .background(AppColors.surfaceVariant)
                    .border(2.5.dp, badgeColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    (entry.username ?: "U").take(1).uppercase(),
                    color = AppColors.text,
                    fontSize = if (rank == 1) 24.sp else 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }

            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "$rank",
                    color = Color.Black,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        Text(
            entry.username ?: "User",
            color = if (isMe) XP_COLOR else AppColors.text,
            fontSize = if (rank == 1) 14.sp else 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )

        Text(
            formatXpShort(entry.xp),
            color = GOLD_COLOR,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun formatXpShort(xp: Long): String {
    return when {
        xp >= 1_000_000 -> "${(xp / 100_000) / 10.0}M"
        xp >= 1_000 -> "${(xp / 100) / 10.0}k"
        else -> xp.toString()
    }
}

private val NAME_COLOR_PRESETS = listOf(
    "#E50914", // Red
    "#6C4AB6", // Purple
    "#3B82F6", // Blue
    "#10B981", // Emerald
    "#F59E0B", // Amber
    "#EC4899", // Pink
    "#14B8A6", // Teal
    "#8B5CF6", // Violet
    "#F97316", // Orange
    "#06B6D4", // Cyan
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NameColorCard(
    currentColor: String?,
    unlockedFree: Boolean,
    onSelect: (String?) -> Unit,
    isSaving: Boolean,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    LevelSkeuoCard(modifier = modifier, cornerRadius = MizukiShape.CardRadius) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Lucide.Palette,
                    contentDescription = null,
                    tint = DAILY_COLOR,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("Chat name color", color = AppColors.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                if (currentColor != null) {
                    val clearInter = remember { MutableInteractionSource() }
                    Text(
                        "Clear",
                        color = AppColors.textMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .settingsPressFeedback(clearInter, 0.94f, 1.03f)
                            .squircleClip(8.dp)
                            .hoverable(clearInter)
                            .clickable(interactionSource = clearInter, indication = null) { onSelect(null) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                if (unlockedFree) "Custom color or pick a preset" else "Pick a preset color (unlock free picker at Lv.20)",
                color = AppColors.textMuted,
                fontSize = 12.sp,
            )
            Spacer(Modifier.height(14.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                NAME_COLOR_PRESETS.forEach { hex ->
                    val isSelected = currentColor?.equals(hex, ignoreCase = true) == true
                    val swatchInter = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .settingsPressFeedback(swatchInter, 0.88f, 1.08f)
                            .clip(CircleShape)
                            .background(Color(hex.toColorInt()))
                            .then(
                                if (isSelected) Modifier.border(3.dp, AppColors.text, CircleShape)
                                else Modifier
                            )
                            .hoverable(swatchInter, enabled = !isSaving)
                            .clickable(
                                enabled = !isSaving,
                                interactionSource = swatchInter,
                                indication = null,
                            ) { onSelect(hex) },
                    )
                }
            }

            if (unlockedFree) {
                Spacer(Modifier.height(14.dp))
                var hexInput by remember { mutableStateOf("") }
                val validHex = Regex("^#[0-9a-fA-F]{6}$").matches(hexInput.trim())
                val canApply = !isSaving && validHex
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TextField(
                        value = hexInput,
                        onValueChange = { hexInput = it.take(7) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        placeholder = { Text("#FF5733", color = AppColors.textMuted, fontSize = 13.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedTextColor = AppColors.text,
                            unfocusedTextColor = AppColors.text,
                            cursorColor = XP_COLOR,
                            focusedContainerColor = LOCKED_COLOR,
                            unfocusedContainerColor = LOCKED_COLOR,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                        ),
                        shape = SettingsFieldShape,
                    )
                    val applyInter = remember { MutableInteractionSource() }
                    val applyBg by animateColorAsState(
                        targetValue = if (canApply) XP_COLOR else AppColors.surfaceVariant,
                        animationSpec = SettingsMotion.colorSpec(reduceMotion),
                        label = "nameColorApplyBg",
                    )
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .then(if (canApply) Modifier.settingsPressFeedback(applyInter, 0.95f, 1.02f) else Modifier)
                            .squircleBackground(color = applyBg, cornerRadius = MizukiShape.ControlRadius)
                            .squircleClip(cornerRadius = MizukiShape.ControlRadius)
                            .hoverable(applyInter, enabled = canApply)
                            .clickable(
                                enabled = canApply,
                                interactionSource = applyInter,
                                indication = null,
                            ) {
                                val trimmed = hexInput.trim()
                                if (Regex("^#[0-9a-fA-F]{6}$").matches(trimmed)) {
                                    onSelect(trimmed)
                                }
                            }
                            .padding(horizontal = 18.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(
                                "Apply",
                                color = if (canApply) Color.White else AppColors.textDim,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun String.toColorInt(): Int {
    val hex = removePrefix("#")
    val r = hex.substring(0, 2).toInt(16)
    val g = hex.substring(2, 4).toInt(16)
    val b = hex.substring(4, 6).toInt(16)
    return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
}
