package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.r3ap3redit.anisurgex.theme.AppColors
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.distinctUntilChanged
import com.r3ap3redit.anisurgex.data.models.BffShopItem
import com.r3ap3redit.anisurgex.data.models.StickerMessage
import com.r3ap3redit.anisurgex.ui.ProfileAvatar
import com.r3ap3redit.anisurgex.ui.StickerMedia

private val BG_CARD: Color get() = AppColors.surface
private val BG_HOVER: Color get() = AppColors.surfaceVariant
private val BORDER: Color get() = AppColors.border
private val TEXT: Color get() = AppColors.text
private val MUTED: Color get() = AppColors.textMuted
private val ACCENT: Color get() = AppColors.accent
private val SHOP_CARD_R = 16.dp

@Composable
fun ShopSettingsTab(
    uiState: SettingsUiState,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onKindChange: (String) -> Unit,
    onPurchase: (String) -> Unit,
    modifier: Modifier = Modifier,
    /** False on mobile detail — outer bar already shows title + back. */
    showPageHeader: Boolean = true,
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
        // Wider min keeps 3–5 columns on desktop instead of 8 cramped tiles
        columns = GridCells.Adaptive(minSize = 200.dp),
        state = gridState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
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
                        CircularProgressIndicator(color = Color.White)
                    }
                }
            }
            uiState.shopCatalog.isEmpty() -> {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        if (uiState.shopKind == "sticker") {
                            "No stickers in the store yet."
                        } else {
                            "No frames in the store yet."
                        },
                        color = MUTED,
                        modifier = Modifier.padding(top = 8.dp, bottom = 8.dp),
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
    showPageHeader: Boolean = true,
) {
    val isStickers = kind == "sticker"
    Column(modifier = Modifier.fillMaxWidth()) {
        if (showPageHeader) {
            SettingsPageHeader(
                title = if (isStickers) "Stickers" else "Store",
                subtitle = if (isStickers) "For chat and comments" else "Frames for profile and chat",
                icon = Icons.Default.ShoppingBag,
                iconColor = Color(0xFFEC4899),
                trailing = {
                    IconButton(
                        onClick = onRefresh,
                        enabled = !isRefreshing,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(0.5.dp, BORDER, RoundedCornerShape(10.dp))
                            .background(BG_CARD),
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = ACCENT,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Refresh store",
                                tint = MUTED,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                },
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BerryIcon(size = 18.dp)
            Text(
                "${formatBerries(balance)} Berries",
                color = ShopBerryGoldDim,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.weight(1f))
            // Refresh lives here when page header is hidden (mobile detail chrome).
            if (!showPageHeader) {
                IconButton(
                    onClick = onRefresh,
                    enabled = !isRefreshing,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(0.5.dp, BORDER, RoundedCornerShape(10.dp))
                        .background(BG_CARD),
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = ACCENT,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Refresh store",
                            tint = MUTED,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        SettingsSegmentControl(
            options = listOf(
                "avatar_frame" to "Frames",
                "sticker" to "Stickers",
            ),
            selectedKey = if (isStickers) "sticker" else "avatar_frame",
            onSelect = onKindChange,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ShopLoadMoreFooter(
    isLoading: Boolean,
    shown: Int,
    total: Int,
    onLoadMore: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = ACCENT,
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.dp,
            )
        } else {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .border(0.5.dp, BORDER, RoundedCornerShape(10.dp))
                    .clickable(onClick = onLoadMore)
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("Load more", color = MUTED, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }
        if (total > 0) {
            Text(
                "Showing $shown of $total",
                color = MUTED,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 6.dp),
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun berryLabel(amount: Int): String {
    val word = if (amount == 1) "Berry" else "Berries"
    return "${formatBerries(amount)} $word"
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
    val canAfford = balance >= item.priceCoins
    val originalPrice = item.priceCoinsOriginal?.takeIf { it > item.priceCoins }
    val discountPercent = item.premiumDiscountPercent?.takeIf { it > 0 }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(SHOP_CARD_R))
            .background(BG_CARD)
            .border(0.5.dp, BORDER, RoundedCornerShape(SHOP_CARD_R))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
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
                size = 72.dp,
                modifier = Modifier.padding(4.dp),
            )
        } else {
            ProfileAvatar(
                url = pfpUrl,
                avatarSize = 52.dp,
                frameUrl = item.assetUrl,
                frameCacheKey = item.id,
                showBundledTestFrame = false,
                playVideo = false,
                contentDescription = item.name,
                modifier = Modifier.padding(4.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            item.name,
            color = TEXT,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        if (item.description.isNotBlank()) {
            Text(
                item.description,
                color = MUTED,
                fontSize = 11.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(),
        ) {
            BerryIcon(size = 16.dp)
            Text(
                " ${berryLabel(item.priceCoins)}",
                color = ShopBerryGoldDim,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (originalPrice != null) {
                Text(
                    " ${berryLabel(originalPrice)}",
                    color = MUTED,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = TextDecoration.LineThrough,
                )
            }
        }
        if (discountPercent != null) {
            Text(
                "$discountPercent% Premium discount",
                color = Color(0xFFFFD54F),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 3.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        when {
            item.owned -> {
                Text(
                    "Owned",
                    color = Color(0xFF81C784),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                )
            }
            !canAfford -> {
                Text(
                    "Need more Berries",
                    color = MUTED,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                )
            }
            else -> {
                Button(
                    onClick = onPurchase,
                    enabled = !isPurchasing,
                    colors = ButtonDefaults.buttonColors(containerColor = ACCENT),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (isPurchasing) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text("Buy", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
