package com.r3ap3redit.anisurgex.screens.settings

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.RefreshCw
import com.composables.icons.lucide.ShoppingBag
import com.r3ap3redit.anisurgex.data.models.BffShopItem
import com.r3ap3redit.anisurgex.data.models.StickerMessage
import com.r3ap3redit.anisurgex.screens.home.LocalNavDockLayout
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.ProfileAvatar
import com.r3ap3redit.anisurgex.ui.StickerMedia
import kotlinx.coroutines.flow.distinctUntilChanged
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
fun ShopSettingsTab(
    uiState: SettingsUiState,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onKindChange: (String) -> Unit,
    onPurchase: (String) -> Unit,
    modifier: Modifier = Modifier,
    showPageHeader: Boolean = false,
) {
    val gridState = rememberLazyGridState()

    LaunchedEffect(
        gridState,
        uiState.shopCatalog.size,
        uiState.shopCatalogHasMore,
        uiState.isLoadingShop,
        uiState.isLoadingMoreShop,
    ) {
        snapshotFlow {
            val info = gridState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            val total = info.totalItemsCount
            Triple(lastVisible, total, gridState.canScrollForward)
        }
            .distinctUntilChanged()
            .collect { (lastVisible, total, canScrollForward) ->
                if (
                    canScrollForward &&
                    total > 0 &&
                    lastVisible >= total - 3 &&
                    uiState.shopCatalogHasMore &&
                    !uiState.isLoadingShop &&
                    !uiState.isLoadingMoreShop
                ) {
                    onLoadMore()
                }
            }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 175.dp),
        state = gridState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = LocalNavDockLayout.current.contentClearance),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            ShopHeader(
                balance = uiState.shopCoins,
                kind = uiState.shopKind,
                onKindChange = onKindChange,
                onRefresh = onRefresh,
                isRefreshing = uiState.isLoadingShop,
                showPageHeader = showPageHeader,
            )
        }

        when {
            uiState.isLoadingShop && uiState.shopCatalog.isEmpty() -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = AppColors.accent)
                    }
                }
            }
            uiState.shopCatalog.isEmpty() -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        if (uiState.shopKind == "sticker") "No stickers in the store yet." else "No frames in the store yet.",
                        color = AppColors.textMuted,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                    )
                }
            }
            else -> {
                items(
                    items = uiState.shopCatalog,
                    key = { it.id },
                ) { item ->
                    ShopItemCard(
                        item = item,
                        pfpUrl = uiState.userProfile?.effectiveAvatar,
                        kind = uiState.shopKind,
                        balance = uiState.shopCoins,
                        isPurchasing = uiState.shopPurchasingId == item.id,
                        onPurchase = { onPurchase(item.id) },
                    )
                }

                if (uiState.shopCatalogHasMore || uiState.isLoadingMoreShop) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        ShopLoadMoreFooter(
                            isLoading = uiState.isLoadingMoreShop,
                            shown = uiState.shopCatalog.size,
                            total = uiState.shopCatalogTotal,
                            onLoadMore = onLoadMore,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopHeader(
    balance: Int,
    kind: String,
    onKindChange: (String) -> Unit,
    onRefresh: () -> Unit,
    isRefreshing: Boolean,
    showPageHeader: Boolean = false,
) {
    val isStickers = kind == "sticker"
    val headerIconColor = if (AppColors.isDark) Color(0xFFEC4899) else AppColors.accent

    Column(modifier = Modifier.fillMaxWidth()) {
        if (showPageHeader) {
            SettingsPageHeader(
                title = if (isStickers) "Stickers" else "Store",
                subtitle = if (isStickers) "For chat and comments" else "APNG frames for profile & chat",
                icon = Lucide.ShoppingBag,
                iconColor = headerIconColor,
                trailing = {
                    ShopRefreshButton(isRefreshing = isRefreshing, onRefresh = onRefresh, size = 38)
                },
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .settingsCardEntrance(0)
                .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
                .squircleClip(cornerRadius = MizukiShape.CardRadius)
                .padding(16.dp),
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("฿", color = Color(0xFFFACC15), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "${formatBerries(balance)} Berries",
                            color = AppColors.text,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    ShopRefreshButton(isRefreshing = isRefreshing, onRefresh = onRefresh, size = 34)
                }

                Spacer(Modifier.height(14.dp))

                SettingsSegmentControl(
                    options = listOf("avatar_frame" to "Frames", "sticker" to "Stickers"),
                    selectedKey = if (isStickers) "sticker" else "avatar_frame",
                    onSelect = onKindChange,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun ShopRefreshButton(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    size: Int,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surfaceVariant.copy(alpha = 0.75f),
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "shopRefreshBg",
    )
    Box(
        modifier = Modifier
            .size(size.dp)
            .settingsPressFeedback(inter, 0.92f, 1.04f)
            .clip(CircleShape)
            .background(bg)
            .hoverable(inter, enabled = !isRefreshing)
            .clickable(enabled = !isRefreshing, interactionSource = inter, indication = null, onClick = onRefresh),
        contentAlignment = Alignment.Center,
    ) {
        if (isRefreshing) {
            CircularProgressIndicator(
                modifier = Modifier.size((size / 2).dp),
                color = AppColors.accent,
                strokeWidth = 2.dp,
            )
        } else {
            Icon(
                Lucide.RefreshCw,
                contentDescription = "Refresh store",
                tint = AppColors.text,
                modifier = Modifier.size((size / 2).dp),
            )
        }
    }
}

@Composable
private fun ShopLoadMoreFooter(
    isLoading: Boolean,
    shown: Int,
    total: Int,
    onLoadMore: () -> Unit,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = AppColors.accent,
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp,
            )
        } else {
            val inter = remember { MutableInteractionSource() }
            val hovered by inter.collectIsHoveredAsState()
            val bg by animateColorAsState(
                targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
                animationSpec = SettingsMotion.colorSpec(reduceMotion),
                label = "shopLoadMoreBg",
            )
            Box(
                Modifier
                    .settingsPressFeedback(inter, 0.95f, 1.02f)
                    .clip(CircleShape)
                    .background(bg)
                    .hoverable(inter)
                    .clickable(interactionSource = inter, indication = null, onClick = onLoadMore)
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("Load More", color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        if (total > 0) {
            Text(
                "Showing $shown of $total",
                color = AppColors.textMuted,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 6.dp),
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun berryLabel(amount: Int): String {
    return "${formatBerries(amount)} ฿"
}

@Composable
private fun ShopItemCard(
    item: BffShopItem,
    pfpUrl: String?,
    kind: String,
    balance: Int,
    isPurchasing: Boolean,
    onPurchase: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val canAfford = balance >= item.priceCoins
    val originalPrice = item.priceCoinsOriginal?.takeIf { it > item.priceCoins }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
            .squircleClip(cornerRadius = MizukiShape.CardRadius)
            .padding(12.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = MizukiShape.MediaRadius)
                    .squircleClip(cornerRadius = MizukiShape.MediaRadius)
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (kind == "sticker" || item.kind == "sticker") {
                    StickerMedia(
                        sticker = StickerMessage(
                            id = item.id,
                            name = item.name,
                            mediaType = item.mediaType,
                            assetUrl = item.assetUrl,
                            thumbnailUrl = item.thumbnailUrl,
                        ),
                        size = 76.dp,
                        modifier = Modifier.padding(4.dp),
                    )
                } else {
                    ProfileAvatar(
                        url = pfpUrl,
                        avatarSize = 56.dp,
                        frameUrl = item.assetUrl,
                        frameCacheKey = item.id,
                        playVideo = false,
                        contentDescription = item.name,
                        modifier = Modifier.padding(4.dp),
                    )
                }
                if (originalPrice != null) {
                    val pct = (100 - (item.priceCoins * 100 / originalPrice)).coerceIn(1, 99)
                    Text(
                        "-$pct%",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .clip(MizukiShape.Pill)
                            .background(Color(0xFFEF4444))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                item.name,
                color = AppColors.text,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    berryLabel(item.priceCoins),
                    color = Color(0xFFFACC15),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clip(MizukiShape.Pill)
                        .background(Color(0xFFFACC15).copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                )
                if (originalPrice != null) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        berryLabel(originalPrice),
                        color = AppColors.textMuted,
                        fontSize = 11.sp,
                        textDecoration = TextDecoration.LineThrough,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            when {
                item.owned -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(Color(0xFF22C55E).copy(alpha = 0.16f))
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "Owned",
                            color = if (AppColors.isDark) Color(0xFF4ADE80) else Color(0xFF16A34A),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                        )
                    }
                }
                !canAfford -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(AppColors.surfaceVariant)
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "Need ${formatBerries(item.priceCoins - balance)} ฿ more",
                            color = AppColors.textMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                else -> {
                    val buyInter = remember { MutableInteractionSource() }
                    val buyHovered by buyInter.collectIsHoveredAsState()
                    val buyBg by animateColorAsState(
                        targetValue = if (buyHovered) AppColors.accent.copy(alpha = 0.90f) else AppColors.accent,
                        animationSpec = SettingsMotion.colorSpec(reduceMotion),
                        label = "shopBuyBg",
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .settingsPressFeedback(buyInter, 0.95f, 1.02f)
                            .squircleBackground(color = buyBg, cornerRadius = MizukiShape.ControlRadius)
                            .squircleClip(cornerRadius = MizukiShape.ControlRadius)
                            .hoverable(buyInter, enabled = !isPurchasing)
                            .clickable(
                                enabled = !isPurchasing,
                                interactionSource = buyInter,
                                indication = null,
                                onClick = onPurchase,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isPurchasing) {
                            CircularProgressIndicator(
                                color = AppColors.onAccent,
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(
                                "Get",
                                color = AppColors.onAccent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}
