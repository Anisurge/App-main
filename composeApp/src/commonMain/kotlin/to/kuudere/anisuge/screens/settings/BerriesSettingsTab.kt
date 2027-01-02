package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.OutlinedTextField
import com.r3ap3redit.anisurgex.ui.OutlinedTextFieldDefaults
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.ArrowUpRight
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Star
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.MizukiSquircleShape
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
fun BerriesSettingsTab(
    uiState: SettingsUiState,
    onCodeChange: (String) -> Unit,
    onRedeem: () -> Unit,
    onClaimDaily: () -> Unit,
    onBuyPremium: () -> Unit,
    onBuyPremiumTrial: () -> Unit = {},
    onBuyWallpaperTrial: () -> Unit = {},
    onSaveStreak: () -> Unit = {},
    onRestoreStreak: () -> Unit = {},
    onGiftUsernameChange: (String) -> Unit = {},
    onGiftKindChange: (String) -> Unit = {},
    onGiftItem: (String) -> Unit = {},
    showPageHeader: Boolean = false,
) {
    val reduceMotion = rememberSettingsReduceMotion()

    val animatedCoins by animateIntAsState(
        targetValue = uiState.shopCoins,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 800, easing = FastOutSlowInEasing),
        label = "coinsRoll",
    )

    val infiniteTransition = rememberInfiniteTransition(label = "berriesPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "symbolPulse",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (showPageHeader) {
            SettingsPageHeader(
                title = "Berries",
                subtitle = "Cosmetic currency — earn, top up, or redeem",
                icon = Lucide.Star,
                iconColor = Color(0xFFF59E0B),
            )
        }

        SettingsAdaptiveColumns(
            left = {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .settingsCardEntrance(0)
                .squircleBackground(color = AppColors.surface, cornerRadius = 22.dp)
                .squircleClip(cornerRadius = 22.dp)
                .padding(22.dp),
        ) {
            Column {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val stackBalance = maxWidth < 420.dp
                    val balanceRow: @Composable (Modifier) -> Unit = { rowModifier ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = rowModifier,
                        ) {
                            Text(
                                BELI_SYMBOL,
                                color = AppColors.accent,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.graphicsLayer {
                                    if (uiState.rewardsCanClaimDaily && !reduceMotion) {
                                        scaleX = pulseScale
                                        scaleY = pulseScale
                                    }
                                },
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                formatBerries(animatedCoins),
                                color = AppColors.text,
                                fontSize = if (stackBalance) 30.sp else 36.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    val streakPill: @Composable () -> Unit = {
                        if (uiState.rewardsLoginStreak > 0) {
                            Box(
                                modifier = Modifier
                                    .squircleBackground(color = AppColors.accent.copy(alpha = 0.16f), cornerRadius = 999.dp)
                                    .squircleClip(cornerRadius = 999.dp)
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    "${uiState.rewardsLoginStreak} day streak",
                                    color = AppColors.accent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                    if (stackBalance) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            balanceRow(Modifier.fillMaxWidth())
                            streakPill()
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            balanceRow(Modifier.weight(1f).padding(end = 8.dp))
                            streakPill()
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                val claimEnabled = uiState.rewardsCanClaimDaily && !uiState.isClaimingDailyReward
                val claimInter = remember { MutableInteractionSource() }
                val claimHovered by claimInter.collectIsHoveredAsState()
                val claimBg by animateColorAsState(
                    targetValue = when {
                        !claimEnabled -> AppColors.surfaceVariant.copy(alpha = 0.7f)
                        claimHovered -> AppColors.accent.copy(alpha = 0.90f)
                        else -> AppColors.accent
                    },
                    animationSpec = SettingsMotion.colorSpec(reduceMotion),
                    label = "claimDailyBg",
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .then(if (claimEnabled) Modifier.settingsPressFeedback(claimInter, 0.96f, 1.015f) else Modifier)
                        .squircleBackground(color = claimBg, cornerRadius = MizukiShape.MediaRadius)
                        .squircleClip(cornerRadius = MizukiShape.MediaRadius)
                        .hoverable(claimInter, enabled = claimEnabled)
                        .tvFocusableClick(
                            enabled = claimEnabled,
                            shape = MizukiSquircleShape(MizukiShape.MediaRadius),
                            interactionSource = claimInter,
                            onClick = onClaimDaily,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (uiState.isClaimingDailyReward) {
                        CircularProgressIndicator(
                            color = AppColors.onAccent,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.5.dp,
                        )
                    } else if (uiState.rewardsCanClaimDaily) {
                        Text(
                            "Claim Daily Berries (+${uiState.rewardsNextDaily})",
                            color = AppColors.onAccent,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                Lucide.Check,
                                contentDescription = null,
                                tint = AppColors.textDim,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                "Daily Claimed Today",
                                color = AppColors.textDim,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                            )
                        }
                    }
                }
            }
        }
            },
            right = {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth < 520.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    BerriesEarnTile(Modifier.fillMaxWidth().settingsCardEntrance(1))
                    BerriesTopUpTile(Modifier.fillMaxWidth().settingsCardEntrance(2), onBuyPremium)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    BerriesEarnTile(Modifier.weight(1f).settingsCardEntrance(1))
                    BerriesTopUpTile(Modifier.weight(1f).settingsCardEntrance(2), onBuyPremium)
                }
            }
        }

        // Redeem Promo Code
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .settingsCardEntrance(3)
                .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
                .squircleClip(cornerRadius = MizukiShape.CardRadius)
                .padding(20.dp),
        ) {
            Column {
                Text(
                    "Redeem Promo Code",
                    color = AppColors.text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Enter a promotional code to add Berries instantly to your balance.",
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 14.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = uiState.redeemCodeDraft,
                        onValueChange = onCodeChange,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("LAUNCH-2026", color = AppColors.textDim, fontSize = 13.sp) },
                        singleLine = true,
                        enabled = !uiState.isRedeemingCode,
                        shape = SettingsFieldShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = AppColors.text,
                            unfocusedTextColor = AppColors.text,
                            focusedBorderColor = AppColors.accent,
                            unfocusedBorderColor = Color.Transparent,
                            cursorColor = AppColors.accent,
                            focusedContainerColor = AppColors.surfaceVariant,
                            unfocusedContainerColor = AppColors.surfaceVariant,
                        ),
                    )
                    val canRedeem = uiState.redeemCodeDraft.isNotBlank() && !uiState.isRedeemingCode
                    val redeemInter = remember { MutableInteractionSource() }
                    val redeemBg by animateColorAsState(
                        targetValue = if (canRedeem) AppColors.accent else AppColors.surfaceVariant,
                        animationSpec = SettingsMotion.colorSpec(reduceMotion),
                        label = "redeemBtnBg",
                    )
                    Box(
                        modifier = Modifier
                            .height(50.dp)
                            .then(if (canRedeem) Modifier.settingsPressFeedback(redeemInter, 0.95f, 1.02f) else Modifier)
                            .squircleBackground(color = redeemBg, cornerRadius = MizukiShape.ControlRadius)
                            .squircleClip(cornerRadius = MizukiShape.ControlRadius)
                            .hoverable(redeemInter, enabled = canRedeem)
                            .tvFocusableClick(
                                enabled = canRedeem,
                                shape = MizukiSquircleShape(MizukiShape.ControlRadius),
                                interactionSource = redeemInter,
                                onClick = onRedeem,
                            )
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (uiState.isRedeemingCode) {
                            CircularProgressIndicator(
                                color = AppColors.onAccent,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(
                                "Redeem",
                                color = if (canRedeem) AppColors.onAccent else AppColors.textDim,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                            )
                        }
                    }
                }
            }
        }
            },
        )

        BerriesSpendSection(
            uiState = uiState,
            onBuyPremiumTrial = onBuyPremiumTrial,
            onBuyWallpaperTrial = onBuyWallpaperTrial,
            onSaveStreak = onSaveStreak,
            onRestoreStreak = onRestoreStreak,
            onGiftUsernameChange = onGiftUsernameChange,
            onGiftKindChange = onGiftKindChange,
            onGiftItem = onGiftItem,
        )
    }
}

@Composable
private fun BerriesSpendSection(
    uiState: SettingsUiState,
    onBuyPremiumTrial: () -> Unit,
    onBuyWallpaperTrial: () -> Unit,
    onSaveStreak: () -> Unit,
    onRestoreStreak: () -> Unit,
    onGiftUsernameChange: (String) -> Unit,
    onGiftKindChange: (String) -> Unit,
    onGiftItem: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Spend Berries", color = AppColors.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(
            "Trials, gifts, streak save/restore, charged on the server.",
            color = AppColors.textMuted,
            fontSize = 12.sp,
        )
        BerrySpendButton(
            title = "Premium trial · 1 day",
            subtitle = "Unlocks Premium on your account for 24 hours",
            cost = uiState.premiumTrialCost,
            enabled = !uiState.isBuyingPremiumTrial && uiState.shopCoins >= uiState.premiumTrialCost,
            busy = uiState.isBuyingPremiumTrial,
            onClick = onBuyPremiumTrial,
        )
        BerrySpendButton(
            title = "Chat background trial · 1 day",
            subtitle = if (uiState.wallpaperTrialActive || uiState.userProfile?.canUseChatWallpapers() == true) {
                "Chat backgrounds are already available"
            } else {
                "Use live chat backgrounds without full Premium"
            },
            cost = uiState.wallpaperTrialCost,
            enabled = !uiState.isBuyingWallpaperTrial &&
                uiState.userProfile?.isPremium != true &&
                uiState.shopCoins >= uiState.wallpaperTrialCost,
            busy = uiState.isBuyingWallpaperTrial,
            onClick = onBuyWallpaperTrial,
        )
        BerrySpendButton(
            title = "Save daily streak",
            subtitle = if (uiState.canSaveStreak) {
                "Keep the ${uiState.rewardsLoginStreak}-day streak after a missed day"
            } else {
                "Available when a streak of 2+ days is about to reset"
            },
            cost = uiState.streakSaveCost,
            enabled = uiState.canSaveStreak && !uiState.isSavingStreak &&
                uiState.shopCoins >= uiState.streakSaveCost,
            busy = uiState.isSavingStreak,
            onClick = onSaveStreak,
        )
        BerrySpendButton(
            title = "Restore daily streak",
            subtitle = when {
                uiState.canRestoreStreak && uiState.previousStreak != null ->
                    "Recover the ${uiState.previousStreak}-day streak from claim history"
                !uiState.streakHistoryAvailable ->
                    "Claim history does not store a previous streak"
                else -> "No previous streak is available to restore"
            },
            cost = uiState.streakRestoreCost,
            enabled = uiState.canRestoreStreak && !uiState.isRestoringStreak &&
                uiState.shopCoins >= uiState.streakRestoreCost,
            busy = uiState.isRestoringStreak,
            onClick = onRestoreStreak,
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .settingsCardEntrance(4)
                .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
                .squircleClip(cornerRadius = MizukiShape.CardRadius)
                .padding(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Gift a sticker or frame", color = AppColors.text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(
                    "Pays the shop price and grants the item to the other account.",
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                )
                OutlinedTextField(
                    value = uiState.giftUsernameDraft,
                    onValueChange = onGiftUsernameChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Recipient username", color = AppColors.textDim, fontSize = 13.sp) },
                    singleLine = true,
                    enabled = uiState.giftPurchasingId == null,
                    shape = SettingsFieldShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = AppColors.text,
                        unfocusedTextColor = AppColors.text,
                        focusedBorderColor = AppColors.accent,
                        unfocusedBorderColor = Color.Transparent,
                        cursorColor = AppColors.accent,
                        focusedContainerColor = AppColors.surfaceVariant,
                        unfocusedContainerColor = AppColors.surfaceVariant,
                    ),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GiftKindChip("Frames", uiState.giftKind != "sticker") { onGiftKindChange("avatar_frame") }
                    GiftKindChip("Stickers", uiState.giftKind == "sticker") { onGiftKindChange("sticker") }
                }
                if (uiState.isLoadingGiftCatalog) {
                    CircularProgressIndicator(color = AppColors.accent, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else if (uiState.giftCatalog.isEmpty()) {
                    Text("No giftable items loaded.", color = AppColors.textMuted, fontSize = 12.sp)
                } else {
                    uiState.giftCatalog.forEach { item ->
                        GiftCatalogRow(
                            name = item.name,
                            priceCoins = item.priceCoins,
                            busy = uiState.giftPurchasingId == item.id,
                            canGift = uiState.giftUsernameDraft.isNotBlank() &&
                                uiState.giftPurchasingId == null &&
                                uiState.shopCoins >= item.priceCoins,
                            onGift = { onGiftItem(item.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BerrySpendButton(
    title: String,
    subtitle: String,
    cost: Int,
    enabled: Boolean,
    busy: Boolean,
    onClick: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (enabled) Modifier.settingsPressFeedback(inter, 0.98f, 1.01f) else Modifier)
            .squircleBackground(
                color = if (enabled) AppColors.surface else AppColors.surfaceVariant.copy(alpha = 0.7f),
                cornerRadius = MizukiShape.CardRadius,
            )
            .squircleClip(cornerRadius = MizukiShape.CardRadius)
            .hoverable(inter, enabled = enabled)
            .tvFocusableClick(
                enabled = enabled && !busy,
                shape = MizukiSquircleShape(MizukiShape.CardRadius),
                interactionSource = inter,
                onClick = onClick,
            )
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, color = AppColors.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(subtitle, color = AppColors.textMuted, fontSize = 12.sp)
            }
            if (busy) {
                CircularProgressIndicator(color = AppColors.accent, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                Text("฿$cost", color = AppColors.accent, fontWeight = FontWeight.Black, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun GiftKindChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val inter = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .heightIn(min = 44.dp)
            .settingsPressFeedback(inter, 0.96f, 1.02f)
            .squircleBackground(
                color = if (selected) AppColors.accent.copy(alpha = 0.18f) else AppColors.surfaceVariant,
                cornerRadius = 999.dp,
            )
            .squircleClip(cornerRadius = 999.dp)
            .hoverable(inter)
            .tvFocusableClick(
                shape = MizukiSquircleShape(999.dp),
                interactionSource = inter,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = if (selected) AppColors.accent else AppColors.textMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun GiftCatalogRow(
    name: String,
    priceCoins: Int,
    busy: Boolean,
    canGift: Boolean,
    onGift: () -> Unit,
) {
    val inter = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .then(if (canGift) Modifier.settingsPressFeedback(inter, 0.985f, 1.01f) else Modifier)
            .squircleBackground(
                color = if (canGift) AppColors.surfaceVariant else AppColors.surfaceVariant.copy(alpha = 0.55f),
                cornerRadius = 14.dp,
            )
            .squircleClip(cornerRadius = 14.dp)
            .hoverable(inter, enabled = canGift)
            .tvFocusableClick(
                enabled = canGift,
                shape = MizukiSquircleShape(14.dp),
                interactionSource = inter,
                onClick = onGift,
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                name,
                color = AppColors.text,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text("฿$priceCoins", color = AppColors.textMuted, fontSize = 12.sp)
        }
        Box(
            modifier = Modifier
                .heightIn(min = 36.dp)
                .squircleBackground(
                    color = if (canGift) AppColors.accent else AppColors.surface,
                    cornerRadius = 12.dp,
                )
                .squircleClip(cornerRadius = 12.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                if (busy) "Gifting…" else "Gift",
                color = if (canGift) AppColors.onAccent else AppColors.textDim,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun BerriesEarnTile(modifier: Modifier) {
    Box(
        modifier = modifier
            .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
            .squircleClip(cornerRadius = MizukiShape.CardRadius)
            .padding(18.dp),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .squircleBackground(color = Color(0xFFF59E0B).copy(alpha = 0.16f), cornerRadius = 11.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Lucide.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text("Earn Bonus", color = AppColors.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(
                "Watch episodes & chat daily to earn up to +150 ฿",
                color = AppColors.textMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun BerriesTopUpTile(modifier: Modifier, onBuyPremium: () -> Unit) {
    val reduceMotion = rememberSettingsReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "topUpTileBg",
    )
    Box(
        modifier = modifier
            .settingsPressFeedback(inter, 0.985f, 1.01f)
            .squircleBackground(color = bg, cornerRadius = MizukiShape.CardRadius)
            .squircleClip(cornerRadius = MizukiShape.CardRadius)
            .hoverable(inter)
            .tvFocusableClick(
                shape = MizukiSquircleShape(MizukiShape.CardRadius),
                interactionSource = inter,
                onClick = onBuyPremium,
            )
            .padding(18.dp),
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .squircleBackground(color = Color(0xFFF59E0B).copy(alpha = 0.16f), cornerRadius = 11.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(BELI_SYMBOL, color = Color(0xFFF59E0B), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Icon(Lucide.ArrowUpRight, contentDescription = null, tint = AppColors.accent, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text("Top Up", color = AppColors.text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(
                "Top up for APNG frames & exclusive cosmetics",
                color = AppColors.textMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}
