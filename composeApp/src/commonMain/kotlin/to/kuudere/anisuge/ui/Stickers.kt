package com.r3ap3redit.anisurgex.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.RefreshCw
import com.composables.icons.lucide.X
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.r3ap3redit.anisurgex.data.models.Sticker
import com.r3ap3redit.anisurgex.data.models.StickerMessage
import com.r3ap3redit.anisurgex.platform.isAndroidTvPlatform
import com.r3ap3redit.anisurgex.theme.AppColors

internal enum class StickerPickerFilter(val label: String) {
    FREE("Free"),
    PAID("Paid"),
    PRO("Pro"),
}

internal fun Sticker.matchesPickerFilter(filter: StickerPickerFilter): Boolean = when (filter) {
    StickerPickerFilter.FREE -> accessMode.equals("free", ignoreCase = true)
    StickerPickerFilter.PAID -> accessMode.equals("sell", ignoreCase = true)
    StickerPickerFilter.PRO -> accessMode.equals("pro", ignoreCase = true)
}

private fun Modifier.stickerActivate(
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    cornerRadius: Dp = 12.dp,
    onClick: () -> Unit,
): Modifier = if (isAndroidTvPlatform) {
    tvFocusableClick(
        enabled = enabled,
        shape = MizukiSquircleShape(cornerRadius),
        interactionSource = interactionSource,
        onClick = onClick,
    )
} else if (interactionSource != null) {
    clickable(
        enabled = enabled,
        interactionSource = interactionSource,
        indication = null,
        onClick = onClick,
    )
} else {
    clickable(enabled = enabled, onClick = onClick)
}

private val PickerSheet get() = AppColors.surface.copy(alpha = 0.95f)
private val PickerElevated get() = AppColors.surfaceVariant.copy(alpha = 0.90f)

@Composable
fun StickerMedia(
    sticker: StickerMessage,
    modifier: Modifier = Modifier,
    size: Dp = 132.dp,
    playAnimation: Boolean = true,
) {
    val assetUrl = resolveProfileMediaUrl(sticker.assetUrl)
    val thumbUrl = resolveProfileMediaUrl(sticker.thumbnailUrl)
    val videoUrl = assetUrl?.takeIf {
        sticker.mediaType.equals("webm", ignoreCase = true) || isProfileVideoUrl(it)
    }
    // Still image wins. Transparent WebM decodes as a black box in ExoPlayer, so a
    // thumbnail / PNG / APNG / GIF / WebP is what actually shows in the picker and chat.
    val imageUrl = thumbUrl ?: assetUrl?.takeUnless { videoUrl != null }

    Box(
        modifier = modifier
            .size(size)
            .squircleClip(cornerRadius = 14.dp)
            .background(Color.Transparent),
        contentAlignment = Alignment.Center,
    ) {
        when {
            !imageUrl.isNullOrBlank() -> {
                AnimatedProfileOverlay(
                    url = imageUrl,
                    contentDescription = sticker.name,
                    isPlaying = true,
                    modifier = Modifier.matchParentSize().padding(6.dp),
                )
            }
            !videoUrl.isNullOrBlank() && playAnimation -> {
                ProfileVideoAvatar(
                    url = videoUrl,
                    modifier = Modifier.matchParentSize(),
                    contentDescription = sticker.name,
                )
            }
            else -> {
                Text(
                    sticker.name.ifBlank { "Sticker" },
                    color = AppColors.textMuted,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(8.dp),
                )
            }
        }
    }
}

@Composable
fun StickerInline(
    sticker: StickerMessage,
    modifier: Modifier = Modifier,
    playAnimation: Boolean = true,
) {
    StickerMedia(
        sticker = sticker,
        modifier = modifier.widthIn(max = 180.dp),
        size = 150.dp,
        playAnimation = playAnimation,
    )
}

@Composable
fun StickerPickerDialog(
    stickers: List<Sticker>,
    isLoading: Boolean,
    error: String?,
    coins: Int = 0,
    isPremium: Boolean = false,
    purchasingStickerId: String? = null,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit,
    onPurchase: (Sticker) -> Unit = {},
    onSelect: (Sticker) -> Unit,
) {
    var filter by remember { mutableStateOf(StickerPickerFilter.FREE) }
    val filteredStickers = remember(stickers, filter) {
        stickers.filter { it.matchesPickerFilter(filter) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.58f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
                    .squircleClip(cornerRadius = 28.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(AppColors.surfaceVariant.copy(alpha = 0.95f), PickerSheet, AppColors.background),
                        ),
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .navigationBarsPadding()
                    .padding(18.dp),
            ) {
                // Header
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Stickers",
                        color = AppColors.text,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp,
                        modifier = Modifier.weight(1f),
                    )
                    val reduceMotion = rememberMizukiReduceMotion()
                    val refreshInteraction = remember { MutableInteractionSource() }
                    val closeInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .mizukiPressFeedback(refreshInteraction, pressedScale = 0.94f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                            .squircleBackground(color = AppColors.text.copy(alpha = 0.06f), cornerRadius = 12.dp)
                            .squircleClip(cornerRadius = 12.dp)
                            .hoverable(refreshInteraction)
                            .stickerActivate(
                                enabled = !isLoading,
                                interactionSource = refreshInteraction,
                                cornerRadius = 12.dp,
                                onClick = onRefresh,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = AppColors.accent,
                            )
                        } else {
                            Icon(
                                Lucide.RefreshCw,
                                contentDescription = "Refresh",
                                tint = AppColors.text.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Spacer(Modifier.size(6.dp))
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .mizukiPressFeedback(closeInteraction, pressedScale = 0.94f, hoveredScale = 1.03f, reduceMotion = reduceMotion)
                            .squircleBackground(color = AppColors.text.copy(alpha = 0.06f), cornerRadius = 12.dp)
                            .squircleClip(cornerRadius = 12.dp)
                            .hoverable(closeInteraction)
                            .stickerActivate(
                                interactionSource = closeInteraction,
                                cornerRadius = 12.dp,
                                onClick = onDismiss,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Lucide.X,
                            contentDescription = "Close",
                            tint = AppColors.text.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                StickerPickerFilterRow(
                    selected = filter,
                    onSelect = { filter = it },
                )

                Spacer(Modifier.height(12.dp))

                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        isLoading && stickers.isEmpty() -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = AppColors.accent, strokeWidth = 2.dp)
                            }
                        }
                        stickers.isEmpty() -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    error ?: "No stickers yet.",
                                    color = AppColors.text.copy(alpha = 0.45f),
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                        filteredStickers.isEmpty() -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    when (filter) {
                                        StickerPickerFilter.FREE -> "No free stickers"
                                        StickerPickerFilter.PAID -> "No paid stickers"
                                        StickerPickerFilter.PRO -> "No Pro stickers"
                                    },
                                    color = AppColors.text.copy(alpha = 0.45f),
                                    fontSize = 13.sp,
                                )
                            }
                        }
                        else -> {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(92.dp),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(2.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                items(filteredStickers, key = { it.id }) { sticker ->
                                    StickerPickerTile(
                                        sticker = sticker,
                                        isPremium = isPremium,
                                        coins = coins,
                                        isPurchasing = purchasingStickerId == sticker.id,
                                        purchaseBusy = purchasingStickerId != null,
                                        onSelect = onSelect,
                                        onPurchase = onPurchase,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Footer balance
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .squircleBackground(color = AppColors.text.copy(alpha = 0.05f), cornerRadius = 14.dp)
                        .squircleClip(cornerRadius = 14.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        "Balance",
                        color = AppColors.text.copy(alpha = 0.5f),
                        fontSize = 12.sp,
                    )
                    Text(
                        "฿ $coins",
                        color = AppColors.accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
internal fun StickerPickerTile(
    sticker: Sticker,
    isPremium: Boolean,
    coins: Int,
    isPurchasing: Boolean,
    purchaseBusy: Boolean,
    onSelect: (Sticker) -> Unit,
    onPurchase: (Sticker) -> Unit,
) {
    val canUse = sticker.canUseSticker(isPremium)
    val canBuy = sticker.accessMode.equals("sell", ignoreCase = true) && !sticker.owned
    val lockLabel = when {
        canUse -> null
        sticker.accessMode.equals("pro", ignoreCase = true) -> "PRO"
        canBuy -> "฿${sticker.priceCoins}"
        else -> "LOCKED"
    }

    val reduceMotion = rememberMizukiReduceMotion()
    val tileInteraction = remember { MutableInteractionSource() }
    val buyInteraction = remember { MutableInteractionSource() }
    val hovered by tileInteraction.collectIsHoveredAsState()
    val tileBg by animateColorAsState(
        targetValue = if (hovered && canUse) AppColors.surfaceVariant else PickerElevated,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "stickerTileBg",
    )
    val buyEnabled = !purchaseBusy && coins >= sticker.priceCoins
    val buyBg by animateColorAsState(
        targetValue = if (buyEnabled) AppColors.accent else AppColors.text.copy(alpha = 0.08f),
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "stickerBuyBg",
    )
    val buyFg by animateColorAsState(
        targetValue = if (buyEnabled) AppColors.onAccent else AppColors.text.copy(alpha = 0.35f),
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "stickerBuyFg",
    )

    Column(
        modifier = Modifier
            .mizukiPressFeedback(tileInteraction, pressedScale = 0.97f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
            .squircleBackground(color = tileBg, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .hoverable(tileInteraction)
            .then(
                if (canUse) {
                    Modifier.stickerActivate(
                        interactionSource = tileInteraction,
                        cornerRadius = 16.dp,
                        onClick = { onSelect(sticker) },
                    )
                } else {
                    Modifier
                },
            )
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.BottomCenter) {
            StickerMedia(sticker.toMessage(), size = 72.dp)
            lockLabel?.let {
                Text(
                    it,
                    color = AppColors.text,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .squircleClip(cornerRadius = 10.dp)
                        .background(
                            if (it == "PRO") AppColors.accent.copy(alpha = 0.85f)
                            else Color.Black.copy(alpha = 0.72f),
                        )
                        .padding(horizontal = 4.dp, vertical = 3.dp),
                    maxLines = 1,
                )
            }
        }
        Text(
            sticker.name,
            color = AppColors.text.copy(alpha = 0.88f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
        )
        if (canBuy) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .height(44.dp)
                    .mizukiPressFeedback(buyInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                    .squircleBackground(color = buyBg, cornerRadius = 10.dp)
                    .squircleClip(cornerRadius = 10.dp)
                    .hoverable(buyInteraction)
                    .stickerActivate(
                        enabled = buyEnabled,
                        interactionSource = buyInteraction,
                        cornerRadius = 10.dp,
                        onClick = { onPurchase(sticker) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    when {
                        isPurchasing -> "…"
                        coins < sticker.priceCoins -> "Need ฿"
                        else -> "Buy"
                    },
                    color = buyFg,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
internal fun StickerPickerFilterRow(
    selected: StickerPickerFilter,
    onSelect: (StickerPickerFilter) -> Unit,
) {
    val reduceMotion = rememberMizukiReduceMotion()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .squircleBackground(color = AppColors.text.copy(alpha = 0.06f), cornerRadius = 12.dp)
            .squircleClip(cornerRadius = 12.dp)
            .padding(3.dp),
    ) {
        StickerPickerFilter.entries.forEach { option ->
            val isSelected = option == selected
            val interaction = remember { MutableInteractionSource() }
            val chipBg by animateColorAsState(
                targetValue = if (isSelected) AppColors.accent else Color.Transparent,
                animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                label = "stickerFilterBg",
            )
            val chipFg by animateColorAsState(
                targetValue = if (isSelected) AppColors.onAccent else AppColors.text.copy(alpha = 0.65f),
                animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                label = "stickerFilterFg",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .mizukiPressFeedback(interaction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                    .squircleBackground(color = chipBg, cornerRadius = 9.dp)
                    .squircleClip(cornerRadius = 9.dp)
                    .hoverable(interaction)
                    .stickerActivate(interactionSource = interaction, cornerRadius = 9.dp) { onSelect(option) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option.label,
                    color = chipFg,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                )
            }
        }
    }
}

fun Sticker.canUseSticker(isPremium: Boolean): Boolean = when (accessMode) {
    "free" -> true
    "pro" -> isPremium
    "sell" -> owned
    else -> owned
}
