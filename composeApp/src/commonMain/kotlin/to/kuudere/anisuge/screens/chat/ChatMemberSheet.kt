package com.r3ap3redit.anisurgex.screens.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.data.models.ChatMemberProfile
import com.r3ap3redit.anisurgex.data.models.ChatMessage
import com.r3ap3redit.anisurgex.data.models.ChatProfileLibraryItem
import com.r3ap3redit.anisurgex.platform.isDesktopPlatform
import com.r3ap3redit.anisurgex.theme.AppColors
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import com.r3ap3redit.anisurgex.ui.BotBadge
import com.r3ap3redit.anisurgex.ui.ChatDecoratedAvatar
import com.r3ap3redit.anisurgex.ui.ChatUsernameLabel
import com.r3ap3redit.anisurgex.ui.LevelRankTag
import com.r3ap3redit.anisurgex.ui.ProBadge
import com.r3ap3redit.anisurgex.ui.RankTier
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.safeClearFocus
import com.r3ap3redit.anisurgex.ui.tvFocusableClick

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatMemberSheet(
    member: ChatMemberProfile,
    onDismiss: () -> Unit,
    onAnimeClick: (String) -> Unit = {},
    isBlocked: Boolean = false,
    onToggleBlock: (() -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val focusManager = LocalFocusManager.current
    val reduceMotion = rememberMizukiReduceMotion()
    val blockInteraction = remember { MutableInteractionSource() }
    val filteredWatchlist = member.watchlist
    val watchlistRows by remember(filteredWatchlist) {
        derivedStateOf { filteredWatchlist.chunked(2) }
    }

    LaunchedEffect(member.userId) {
        runCatching { sheetState.expand() }
    }

    val watchlistRowCount = (member.watchlist.size + 1) / 2
    val windowWidth = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.width.toDp()
    }
    val wideSheet = isDesktopPlatform || windowWidth >= 600.dp
    val desktopSheetHeight = when {
        member.isLoadingDetails -> 330.dp
        member.detailError != null || member.hidden -> 300.dp
        member.isBot -> 390.dp
        else -> (
            270 +
                (if (onToggleBlock != null) 50 else 0) +
                // Stats row is always shown; the about block only when bio/website are set.
                80 +
                (if (!member.bio.isNullOrBlank() || !member.website.isNullOrBlank()) 90 else 0) +
                if (member.watchHistory.isEmpty()) 62 else 190 +
                (watchlistRowCount.coerceAtMost(4) * 78)
            ).dp.coerceIn(410.dp, 760.dp)
    }
    ModalBottomSheet(
        onDismissRequest = {
            focusManager.safeClearFocus(force = true)
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = AppColors.surface.copy(alpha = 0.97f),
        scrimColor = Color.Black.copy(alpha = 0.68f),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (wideSheet) Modifier.height(desktopSheetHeight).widthIn(max = 560.dp)
                else Modifier.fillMaxHeight(),
            ),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .squircleClip(cornerRadius = 99.dp)
                    .background(AppColors.text.copy(alpha = 0.22f)),
            )
        },
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (wideSheet) 12.dp else 10.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 20.dp),
        ) {
            item {
                Box(Modifier.mizukiCardEntrance(index = 0, key = member.userId, reduceMotion = reduceMotion)) {
                    ProfileHeader(member, compact = true)
                }
            }

            if (onToggleBlock != null && !member.isBot) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .mizukiCardEntrance(index = 1, key = "block-${member.userId}", reduceMotion = reduceMotion)
                            .mizukiPressFeedback(blockInteraction, pressedScale = 0.98f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                            .squircleBackground(
                                color = if (isBlocked) Color(0x1AFF453A) else AppColors.text.copy(alpha = 0.05f),
                                cornerRadius = 16.dp,
                            )
                            .squircleClip(cornerRadius = 16.dp)
                            .hoverable(blockInteraction)
                            .tvFocusableClick(
                                shape = ChatSquircleShape(16.dp),
                                interactionSource = blockInteraction,
                                onClick = onToggleBlock,
                            )
                            .heightIn(min = 44.dp)
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            if (isBlocked) "Unblock this user" else "Block this user",
                            color = if (isBlocked) Color(0xFFFF453A) else AppColors.text.copy(alpha = 0.75f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(if (wideSheet) 10.dp else 4.dp)) }

            when {
                member.isLoadingDetails -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(96.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = AppColors.text,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                        )
                    }
                }

                member.detailError != null -> item {
                    Text(
                        member.detailError,
                        color = AppColors.error,
                        fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                member.hidden -> item {
                    EmptyProfileText("Watch activity hidden")
                }

                member.isBot -> item {
                    BotSupportSection()
                }

                !member.isBot -> {
                    item {
                        Box(Modifier.mizukiCardEntrance(index = 2, key = "about-${member.userId}", reduceMotion = reduceMotion)) {
                            ProfileAboutBlock(member)
                        }
                    }

                    item {
                        Box(Modifier.mizukiCardEntrance(index = 3, key = "stats-${member.userId}", reduceMotion = reduceMotion)) {
                            ProfileStatsRow(member)
                        }
                    }

                    item {
                        ProfileSectionTitle("RECENT WATCH HISTORY", "${member.watchHistory.size} recent")
                        if (member.watchHistory.isEmpty()) {
                            EmptyProfileText("No recent watch history")
                        } else {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                items(
                                    member.watchHistory,
                                    key = { "history-${it.animeId}-${it.subtitle}-${it.updatedAt ?: it.hashCode()}" },
                                ) { item ->
                                    ProfileAnimeTile(
                                        item = item,
                                        onClick = { onAnimeClick(item.animeId) },
                                    )
                                }
                            }
                        }
                    }

                    item {
                        ProfileSectionTitle(
                            "PUBLIC WATCHLIST",
                            "${member.watchlist.size} saved",
                        )
                    }

                    if (filteredWatchlist.isEmpty()) {
                        item { EmptyProfileText("No watchlist matches") }
                    } else {
                        items(
                            watchlistRows,
                            key = { row -> row.joinToString("|") { "${it.animeId}-${it.updatedAt}" } },
                            contentType = { "watchlist-grid-row" },
                        ) { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                row.forEach { item ->
                                    ProfileWatchlistTile(
                                        item = item,
                                        onClick = { onAnimeClick(item.animeId) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (row.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(4.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileHeader(
    member: ChatMemberProfile,
    compact: Boolean = false,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp, bottom = 4.dp)
            .squircleBackground(color = AppColors.surface, cornerRadius = 24.dp)
            .squircleClip(cornerRadius = 24.dp)
            .padding(horizontal = 14.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        ChatDecoratedAvatar(
            avatarUrl = member.effectiveAvatarUrl,
            frameUrl = member.avatarFrameUrl,
            outerFrameUrl = member.avatarOuterUrl,
            userId = member.userId,
            avatarSize = 84.dp,
            contentDescription = member.username,
            playVideo = true,
            animateFrames = true,
        )
        val labelMessage = ChatMessage(
            userId = member.userId,
            username = member.username,
            avatarUrl = member.effectiveAvatarUrl,
            isPremium = member.isPremium,
            isBot = member.isBot,
            nameStyle = member.nameStyle,
        )
        ChatUsernameLabel(
            message = labelMessage,
            isMine = false,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (member.isBot) BotBadge(compact = true)
            if (member.isDev) com.r3ap3redit.anisurgex.ui.DevBadge(compact = true)
            else if (member.isStaff) com.r3ap3redit.anisurgex.ui.StaffBadge(compact = true)
            if (member.isPremium) ProBadge(compact = true)
            if (!member.isBot && member.level >= 1) {
                LevelRankTag(
                    level = member.level,
                    rankTitle = member.rankTitle,
                    rankTier = RankTier.fromApi(member.rankTier, member.level),
                    showTitle = true,
                    compact = true,
                    fontSize = 10.sp,
                )
            }
        }
        if (!member.isBot) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ProfileStatPill("Berries", formatBerries(member.coins), Color(0xFFFBBF24), Modifier.weight(1f))
                ProfileStatPill("XP Level", "LVL ${member.level}", AppColors.text, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ProfileMiniStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            color = color,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        Text(
            label,
            color = AppColors.text.copy(alpha = 0.4f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun ProfileLinkChip(
    label: String,
    color: Color,
    bg: Color,
    onClick: () -> Unit,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .mizukiPressFeedback(interaction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
            .squircleBackground(color = bg, cornerRadius = 12.dp)
            .squircleClip(cornerRadius = 12.dp)
            .hoverable(interaction)
            .heightIn(min = 44.dp)
            .tvFocusableClick(
                shape = ChatSquircleShape(12.dp),
                interactionSource = interaction,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 5.dp),
    ) {
        Text(label, color = color, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ProfileStatPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .squircleBackground(color = AppColors.surfaceVariant.copy(alpha = 0.65f), cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            value,
            color = color,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            label.uppercase(),
            color = Color(0xFF64748B),
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp,
        )
    }
}

@Composable
private fun ProfileStatsRow(member: ChatMemberProfile) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surface, cornerRadius = 20.dp)
            .squircleClip(cornerRadius = 20.dp)
            .padding(vertical = 14.dp, horizontal = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProfileMiniStat("Watchlist", member.watchlist.size.toString(), AppColors.text, Modifier.weight(1f))
            Box(Modifier.width(0.6.dp).height(24.dp).background(AppColors.border))
            ProfileMiniStat("Recent", member.watchHistory.size.toString(), AppColors.text, Modifier.weight(1f))
            Box(Modifier.width(0.6.dp).height(24.dp).background(AppColors.border))
            ProfileMiniStat("XP", formatXpCompact(member.xp), AppColors.text, Modifier.weight(1f))
            Box(Modifier.width(0.6.dp).height(24.dp).background(AppColors.border))
            ProfileMiniStat("Karma", member.karmaPoints.toString(), AppColors.text, Modifier.weight(1f))
        }
    }
}

@Composable
private fun ProfileMiniStat(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            value,
            color = color,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            label.uppercase(),
            color = AppColors.text.copy(alpha = 0.5f),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun ProfileAboutBlock(member: ChatMemberProfile) {
    val uriHandler = LocalUriHandler.current
    val bio = member.bio?.takeIf { it.isNotBlank() }
    val website = member.website?.takeIf { it.isNotBlank() }
    if (bio == null && website == null) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 20.dp)
            .squircleClip(cornerRadius = 20.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                "💬",
                fontSize = 12.sp,
            )
            Text(
                "ABOUT YOU",
                color = AppColors.text.copy(alpha = 0.55f),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
            )
        }
        bio?.let {
            Text(
                it,
                color = AppColors.text.copy(alpha = 0.9f),
                fontSize = 13.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        website?.let {
            val displayUrl = it.removePrefix("https://").removePrefix("http://")
            val reduceMotion = rememberMizukiReduceMotion()
            val websiteInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .mizukiPressFeedback(websiteInteraction, pressedScale = 0.97f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                    .squircleBackground(color = Color(0xFF8B9CF8).copy(alpha = 0.15f), cornerRadius = 12.dp)
                    .squircleClip(cornerRadius = 12.dp)
                    .hoverable(websiteInteraction)
                    .heightIn(min = 44.dp)
                    .tvFocusableClick(
                        shape = ChatSquircleShape(12.dp),
                        interactionSource = websiteInteraction,
                        onClick = {
                            val target = if (it.startsWith("http://") || it.startsWith("https://")) it else "https://$it"
                            runCatching { uriHandler.openUri(target) }
                        },
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("🔗", fontSize = 11.sp)
                    Text(
                        displayUrl,
                        color = Color(0xFF8B9CF8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileSectionTitle(text: String, meta: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            color = AppColors.text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.2).sp,
        )
        meta?.let {
            Text(
                it,
                color = AppColors.text.copy(alpha = 0.4f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun EmptyProfileText(text: String) {
    Text(
        text = text,
        color = AppColors.text.copy(alpha = 0.5f),
        fontSize = 13.sp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
    )
}

@Composable
private fun ProfileAnimeTile(
    item: ChatProfileLibraryItem,
    onClick: () -> Unit,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .width(100.dp)
            .mizukiPressFeedback(interaction, pressedScale = 0.97f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
            .hoverable(interaction)
            .tvFocusableClick(
                shape = ChatSquircleShape(12.dp),
                interactionSource = interaction,
                onClick = onClick,
            ),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .squircleBackground(color = Color.White.copy(alpha = 0.08f), cornerRadius = 12.dp)
                .squircleClip(cornerRadius = 12.dp),
        ) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.title,
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                contentScale = ContentScale.Crop,
            )
            item.subtitle?.takeIf { it.isNotBlank() }?.let { ep ->
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                        .squircleClip(cornerRadius = 6.dp)
                        .background(Color.Black.copy(alpha = 0.75f))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(ep, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text(
            item.title,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 14.sp,
        )
    }
}

@Composable
private fun ProfileWatchlistTile(
    item: ChatProfileLibraryItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .height(70.dp)
            .mizukiPressFeedback(interaction, pressedScale = 0.98f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
            .squircleBackground(color = AppColors.surfaceVariant.copy(alpha = 0.65f), cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .hoverable(interaction)
            .tvFocusableClick(
                shape = ChatSquircleShape(16.dp),
                interactionSource = interaction,
                onClick = onClick,
            )
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(40.dp)
                .fillMaxHeight()
                .squircleBackground(color = Color.White.copy(alpha = 0.08f), cornerRadius = 10.dp)
                .squircleClip(cornerRadius = 10.dp),
        ) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.title,
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                contentScale = ContentScale.Crop,
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                item.title,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 14.sp,
            )
            item.subtitle?.takeIf { it.isNotBlank() }?.let { sub ->
                val upper = sub.uppercase()
                val pillBg = when (upper) {
                    "COMPLETED" -> Color(0xFF8B9CF8).copy(alpha = 0.2f)
                    "WATCHING" -> Color(0xFF4ADE80).copy(alpha = 0.2f)
                    "PLANNING" -> Color(0xFF38BDF8).copy(alpha = 0.2f)
                    else -> Color.White.copy(alpha = 0.1f)
                }
                val pillTextColor = when (upper) {
                    "COMPLETED" -> Color(0xFF8B9CF8)
                    "WATCHING" -> Color(0xFF4ADE80)
                    "PLANNING" -> Color(0xFF38BDF8)
                    else -> Color.White
                }
                Box(
                    modifier = Modifier
                        .squircleClip(cornerRadius = 6.dp)
                        .background(pillBg)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        upper,
                        color = pillTextColor,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun BotSupportSection() {
    val uriHandler = LocalUriHandler.current
    val reduceMotion = rememberMizukiReduceMotion()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.text.copy(alpha = 0.035f), cornerRadius = 18.dp)
            .squircleClip(cornerRadius = 18.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Anisurge Support & Community",
            color = AppColors.text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )

        Text(
            text = "Need help, want to suggest features, or support the project? Use the official links below to get in touch with our community and developer team.",
            color = AppColors.text.copy(alpha = 0.7f),
            fontSize = 12.sp,
            lineHeight = 16.sp,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val donateInteraction = remember { MutableInteractionSource() }
            val premiumInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .mizukiPressFeedback(donateInteraction, pressedScale = 0.97f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                    .squircleBackground(color = Color(0xFFE91E63), cornerRadius = 12.dp)
                    .squircleClip(cornerRadius = 12.dp)
                    .hoverable(donateInteraction)
                    .heightIn(min = 44.dp)
                    .tvFocusableClick(
                        shape = ChatSquircleShape(12.dp),
                        interactionSource = donateInteraction,
                        onClick = { runCatching { uriHandler.openUri("https://mizuki.to/donate") } },
                    )
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Donate", color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .mizukiPressFeedback(premiumInteraction, pressedScale = 0.97f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                    .squircleBackground(color = Color(0xFFFFD54F), cornerRadius = 12.dp)
                    .squircleClip(cornerRadius = 12.dp)
                    .hoverable(premiumInteraction)
                    .heightIn(min = 44.dp)
                    .tvFocusableClick(
                        shape = ChatSquircleShape(12.dp),
                        interactionSource = premiumInteraction,
                        onClick = { runCatching { uriHandler.openUri("https://mizuki.to") } },
                    )
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Get Premium", color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val discordInteraction = remember { MutableInteractionSource() }
            val telegramInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .mizukiPressFeedback(discordInteraction, pressedScale = 0.97f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                    .squircleBackground(color = Color(0xFF5865F2), cornerRadius = 12.dp)
                    .squircleClip(cornerRadius = 12.dp)
                    .hoverable(discordInteraction)
                    .heightIn(min = 44.dp)
                    .tvFocusableClick(
                        shape = ChatSquircleShape(12.dp),
                        interactionSource = discordInteraction,
                        onClick = { runCatching { uriHandler.openUri("https://discord.gg/yR4T2dbeCx") } },
                    )
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Discord", color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .mizukiPressFeedback(telegramInteraction, pressedScale = 0.97f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                    .squircleBackground(color = Color(0xFF24A1DE), cornerRadius = 12.dp)
                    .squircleClip(cornerRadius = 12.dp)
                    .hoverable(telegramInteraction)
                    .heightIn(min = 44.dp)
                    .tvFocusableClick(
                        shape = ChatSquircleShape(12.dp),
                        interactionSource = telegramInteraction,
                        onClick = { runCatching { uriHandler.openUri("https://t.me/anisurge") } },
                    )
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Telegram", color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun formatJoinDate(iso: String): String {
    val day = iso.substringBefore('T').ifBlank { iso }
    return day
}

private fun formatBerries(amount: Int): String {
    val n = kotlin.math.abs(amount)
    val grouped = n.toString().reversed().chunked(3).joinToString(",").reversed()
    val word = if (amount == 1) "Berry" else "Berries"
    return "$grouped $word"
}

private fun formatProfileDate(iso: String): String {
    return iso.substringBefore('T').takeIf { it.isNotBlank() } ?: iso
}

private fun formatXp(xp: Long): String {
    val n = kotlin.math.abs(xp)
    val grouped = n.toString().reversed().chunked(3).joinToString(",").reversed()
    return "$grouped XP"
}

private fun formatXpCompact(xp: Long): String {
    if (xp >= 1_000_000) return "${xp / 1_000_000}.${(xp % 1_000_000) / 100_000}M"
    if (xp >= 1_000) return "${xp / 1_000}.${(xp % 1_000) / 100}K"
    return xp.toString()
}
