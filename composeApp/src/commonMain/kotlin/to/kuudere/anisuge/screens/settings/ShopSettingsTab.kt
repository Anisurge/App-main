package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.DropdownMenu
import com.r3ap3redit.anisurgex.ui.DropdownMenuItem
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.ArrowUpDown
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.LayoutGrid
import com.composables.icons.lucide.LayoutList
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.RefreshCw
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.ShoppingBag
import com.composables.icons.lucide.X
import com.r3ap3redit.anisurgex.data.models.BffShopItem
import com.r3ap3redit.anisurgex.data.models.StickerMessage
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.ProfileAvatar
import com.r3ap3redit.anisurgex.ui.StickerMedia
import kotlinx.coroutines.flow.distinctUntilChanged
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

private enum class ShopSort(val label: String) {
    PriceLow("Lowest to highest price"),
    PriceHigh("Highest to lowest price"),
    Newest("Newest"),
    Oldest("Oldest"),
}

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
    var query by rememberSaveable { mutableStateOf("") }
    var gridView by rememberSaveable { mutableStateOf(true) }
    var sortName by rememberSaveable { mutableStateOf(ShopSort.Newest.name) }
    val sort = ShopSort.entries.firstOrNull { it.name == sortName } ?: ShopSort.Newest
    val visibleItems = remember(uiState.shopCatalog, query, sort) {
        browseShopCatalog(uiState.shopCatalog, query, sort)
    }
    val needsFullCatalog = query.isNotBlank() || sort != ShopSort.Newest

    LaunchedEffect(
        gridState,
        visibleItems.size,
        uiState.shopCatalogHasMore,
        uiState.isLoadingShop,
        uiState.isLoadingMoreShop,
        needsFullCatalog,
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

    LaunchedEffect(
        needsFullCatalog,
        uiState.shopCatalog.size,
        uiState.shopCatalogHasMore,
        uiState.isLoadingShop,
        uiState.shopKind,
    ) {
        if (
            needsFullCatalog &&
            uiState.shopCatalogHasMore &&
            !uiState.isLoadingShop &&
            !uiState.isLoadingMoreShop &&
            uiState.shopCatalog.isNotEmpty()
        ) {
            onLoadMore()
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val compact = maxWidth < 600.dp
        val gridMinSize = if (compact) 148.dp else 175.dp
        LazyVerticalGrid(
            columns = if (gridView) GridCells.Adaptive(minSize = gridMinSize) else GridCells.Fixed(1),
            state = gridState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = settingsBottomClearance()),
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
                    query = query,
                    onQueryChange = { query = it },
                    gridView = gridView,
                    onGridViewChange = { gridView = it },
                    sort = sort,
                    onSortChange = { sortName = it.name },
                    resultCount = visibleItems.size,
                    catalogCount = uiState.shopCatalog.size,
                    catalogTotal = uiState.shopCatalogTotal,
                    compact = compact,
                    loadingFullCatalog = needsFullCatalog &&
                        (uiState.shopCatalogHasMore || uiState.isLoadingMoreShop),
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
                visibleItems.isEmpty() -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            if (needsFullCatalog && (uiState.shopCatalogHasMore || uiState.isLoadingMoreShop)) {
                                "Searching the rest of the store…"
                            } else if (uiState.shopKind == "sticker") {
                                "No stickers match that search."
                            } else {
                                "No frames match that search."
                            },
                            color = AppColors.textMuted,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                        )
                    }
                }
                else -> {
                    items(
                        items = visibleItems,
                        key = { it.id },
                    ) { item ->
                        if (gridView) {
                            ShopItemCard(
                                item = item,
                                pfpUrl = uiState.userProfile?.effectiveAvatar,
                                kind = uiState.shopKind,
                                balance = uiState.shopCoins,
                                isPurchasing = uiState.shopPurchasingId == item.id,
                                onPurchase = { onPurchase(item.id) },
                            )
                        } else {
                            ShopItemRow(
                                item = item,
                                pfpUrl = uiState.userProfile?.effectiveAvatar,
                                kind = uiState.shopKind,
                                balance = uiState.shopCoins,
                                isPurchasing = uiState.shopPurchasingId == item.id,
                                compact = compact,
                                onPurchase = { onPurchase(item.id) },
                            )
                        }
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
}

@Composable
private fun ShopHeader(
    balance: Int,
    kind: String,
    onKindChange: (String) -> Unit,
    onRefresh: () -> Unit,
    isRefreshing: Boolean,
    showPageHeader: Boolean = false,
    query: String,
    onQueryChange: (String) -> Unit,
    gridView: Boolean,
    onGridViewChange: (Boolean) -> Unit,
    sort: ShopSort,
    onSortChange: (ShopSort) -> Unit,
    resultCount: Int,
    catalogCount: Int,
    catalogTotal: Int,
    compact: Boolean,
    loadingFullCatalog: Boolean,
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
                    ShopRefreshButton(isRefreshing = isRefreshing, onRefresh = onRefresh, size = 44)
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
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("฿", color = Color(0xFFFACC15), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "${formatBerries(balance)} Berries",
                            color = AppColors.text,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    ShopRefreshButton(isRefreshing = isRefreshing, onRefresh = onRefresh, size = 44)
                }

                Spacer(Modifier.height(14.dp))

                SettingsSegmentControl(
                    options = listOf("avatar_frame" to "Frames", "sticker" to "Stickers"),
                    selectedKey = if (isStickers) "sticker" else "avatar_frame",
                    onSelect = onKindChange,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(14.dp))

                ShopSearchField(
                    query = query,
                    onQueryChange = onQueryChange,
                    placeholder = if (isStickers) "Search stickers" else "Search frames",
                )

                Spacer(Modifier.height(12.dp))

                ShopBrowseToolbar(
                    gridView = gridView,
                    onGridViewChange = onGridViewChange,
                    sort = sort,
                    onSortChange = onSortChange,
                    compact = compact,
                )

                Spacer(Modifier.height(10.dp))

                val noun = if (isStickers) "stickers" else "frames"
                val countLabel = when {
                    query.isNotBlank() -> "$resultCount matching $noun"
                    catalogTotal > 0 -> "Showing $catalogCount of $catalogTotal $noun"
                    else -> "$catalogCount $noun"
                }
                Text(
                    if (loadingFullCatalog) "$countLabel · loading remaining" else countLabel,
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                )
            }
        }

        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun ShopSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
) {
    val focusManager = LocalFocusManager.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            Lucide.Search,
            contentDescription = null,
            tint = AppColors.textMuted,
            modifier = Modifier.size(18.dp),
        )
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(placeholder, color = AppColors.textMuted, fontSize = 14.sp)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(
                    color = AppColors.text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                ),
                singleLine = true,
                cursorBrush = SolidColor(AppColors.accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            )
        }
        if (query.isNotEmpty()) {
            val clearInter = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .settingsPressFeedback(clearInter, 0.92f, 1.04f)
                    .clip(CircleShape)
                    .hoverable(clearInter)
                    .clickable(
                        interactionSource = clearInter,
                        indication = null,
                        onClick = { onQueryChange("") },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Lucide.X,
                    contentDescription = "Clear search",
                    tint = AppColors.textMuted,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun ShopBrowseToolbar(
    gridView: Boolean,
    onGridViewChange: (Boolean) -> Unit,
    sort: ShopSort,
    onSortChange: (ShopSort) -> Unit,
    compact: Boolean,
) {
    if (compact) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShopViewToggle(gridView = gridView, onGridViewChange = onGridViewChange)
                ShopSortButton(sort = sort, onSortChange = onSortChange, compact = true)
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShopViewToggle(gridView = gridView, onGridViewChange = onGridViewChange)
            ShopSortButton(sort = sort, onSortChange = onSortChange, compact = false)
        }
    }
}

@Composable
private fun ShopViewToggle(
    gridView: Boolean,
    onGridViewChange: (Boolean) -> Unit,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val gridInter = remember { MutableInteractionSource() }
    val listInter = remember { MutableInteractionSource() }
    val gridTint by animateColorAsState(
        targetValue = if (gridView) AppColors.onAccent else AppColors.textMuted,
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "shopGridTint",
    )
    val listTint by animateColorAsState(
        targetValue = if (!gridView) AppColors.onAccent else AppColors.textMuted,
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "shopListTint",
    )
    Row(
        modifier = Modifier
            .height(44.dp)
            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(44.dp)
                .fillMaxHeight()
                .settingsPressFeedback(gridInter, 0.92f, 1.04f)
                .squircleBackground(color = if (gridView) AppColors.accent else Color.Transparent, cornerRadius = 11.dp)
                .squircleClip(cornerRadius = 11.dp)
                .hoverable(gridInter)
                .clickable(interactionSource = gridInter, indication = null) { onGridViewChange(true) },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Lucide.LayoutGrid, contentDescription = "Grid view", tint = gridTint, modifier = Modifier.size(18.dp))
        }
        Box(
            modifier = Modifier
                .width(44.dp)
                .fillMaxHeight()
                .settingsPressFeedback(listInter, 0.92f, 1.04f)
                .squircleBackground(color = if (!gridView) AppColors.accent else Color.Transparent, cornerRadius = 11.dp)
                .squircleClip(cornerRadius = 11.dp)
                .hoverable(listInter)
                .clickable(interactionSource = listInter, indication = null) { onGridViewChange(false) },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Lucide.LayoutList, contentDescription = "List view", tint = listTint, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun ShopSortButton(
    sort: ShopSort,
    onSortChange: (ShopSort) -> Unit,
    compact: Boolean,
) {
    var expanded by remember { mutableStateOf(false) }
    val reduceMotion = rememberSettingsReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = if (hovered || expanded) AppColors.surfaceVariant else AppColors.surfaceVariant.copy(alpha = 0.75f),
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "shopSortBg",
    )
    Box {
        Row(
            modifier = Modifier
                .height(44.dp)
                .widthIn(min = 44.dp, max = if (compact) 196.dp else 260.dp)
                .settingsPressFeedback(inter, 0.95f, 1.02f)
                .squircleBackground(color = bg, cornerRadius = 14.dp)
                .squircleClip(cornerRadius = 14.dp)
                .hoverable(inter)
                .clickable(interactionSource = inter, indication = null) { expanded = true }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                Lucide.ArrowUpDown,
                contentDescription = "Sort store",
                tint = AppColors.text,
                modifier = Modifier.size(16.dp),
            )
            Text(
                sort.label,
                color = AppColors.text,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Icon(
                Lucide.ChevronDown,
                contentDescription = null,
                tint = AppColors.textMuted,
                modifier = Modifier.size(16.dp),
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(AppColors.surface),
        ) {
            ShopSort.entries.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            option.label,
                            color = AppColors.text,
                            fontWeight = if (option == sort) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 13.sp,
                        )
                    },
                    onClick = {
                        onSortChange(option)
                        expanded = false
                    },
                    trailingIcon = if (option == sort) {
                        {
                            Icon(
                                Lucide.Check,
                                contentDescription = "Selected",
                                tint = AppColors.accent,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    } else {
                        null
                    },
                )
            }
        }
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
                    .heightIn(min = 44.dp)
                    .settingsPressFeedback(inter, 0.95f, 1.02f)
                    .squircleBackground(color = bg, cornerRadius = 999.dp)
                    .squircleClip(cornerRadius = 999.dp)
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

private fun browseShopCatalog(
    catalog: List<BffShopItem>,
    query: String,
    sort: ShopSort,
): List<BffShopItem> {
    val needle = query.trim()
    val filtered = if (needle.isEmpty()) {
        catalog
    } else {
        catalog.filter { item ->
            item.name.contains(needle, ignoreCase = true) ||
                item.description.contains(needle, ignoreCase = true) ||
                item.slug.contains(needle, ignoreCase = true)
        }
    }
    return when (sort) {
        ShopSort.Newest -> filtered
        ShopSort.Oldest -> filtered.asReversed()
        ShopSort.PriceLow -> filtered.sortedWith(
            compareBy<BffShopItem> { it.priceCoins }.thenBy { it.name.lowercase() },
        )
        ShopSort.PriceHigh -> filtered.sortedWith(
            compareByDescending<BffShopItem> { it.priceCoins }.thenBy { it.name.lowercase() },
        )
    }
}

@Composable
private fun ShopItemPreview(
    item: BffShopItem,
    pfpUrl: String?,
    kind: String,
    size: androidx.compose.ui.unit.Dp,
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
            size = size,
            modifier = Modifier.padding(4.dp),
        )
    } else {
        ProfileAvatar(
            url = pfpUrl,
            avatarSize = size,
            frameUrl = item.assetUrl,
            frameCacheKey = item.id,
            playVideo = false,
            contentDescription = item.name,
            modifier = Modifier.padding(4.dp),
        )
    }
}

@Composable
private fun ShopDiscountBadge(item: BffShopItem, modifier: Modifier = Modifier) {
    val originalPrice = item.priceCoinsOriginal?.takeIf { it > item.priceCoins } ?: return
    val pct = (100 - (item.priceCoins * 100 / originalPrice)).coerceIn(1, 99)
    Text(
        "-$pct%",
        color = Color.White,
        fontSize = 10.sp,
        fontWeight = FontWeight.ExtraBold,
        modifier = modifier
            .squircleBackground(color = Color(0xFFEF4444), cornerRadius = 999.dp)
            .squircleClip(cornerRadius = 999.dp)
            .padding(horizontal = 7.dp, vertical = 2.dp),
    )
}

@Composable
private fun ShopPriceRow(item: BffShopItem, centered: Boolean) {
    val originalPrice = item.priceCoinsOriginal?.takeIf { it > item.priceCoins }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            berryLabel(item.priceCoins),
            color = Color(0xFFFACC15),
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier
                .squircleBackground(color = Color(0xFFFACC15).copy(alpha = 0.14f), cornerRadius = 999.dp)
                .squircleClip(cornerRadius = 999.dp)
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
}

@Composable
private fun ShopPurchaseAction(
    item: BffShopItem,
    balance: Int,
    isPurchasing: Boolean,
    onPurchase: () -> Unit,
    modifier: Modifier = Modifier,
    fillWidth: Boolean = true,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val canAfford = balance >= item.priceCoins
    val actionModifier = modifier
        .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
        .height(44.dp)

    when {
        item.owned -> {
            Box(
                modifier = actionModifier
                    .squircleBackground(color = Color(0xFF22C55E).copy(alpha = 0.16f), cornerRadius = MizukiShape.ControlRadius)
                    .squircleClip(cornerRadius = MizukiShape.ControlRadius)
                    .padding(horizontal = 12.dp),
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
                modifier = actionModifier
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = MizukiShape.ControlRadius)
                    .squircleClip(cornerRadius = MizukiShape.ControlRadius)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Need ${formatBerries(item.priceCoins - balance)} ฿ more",
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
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
                modifier = actionModifier
                    .settingsPressFeedback(buyInter, 0.95f, 1.02f)
                    .squircleBackground(color = buyBg, cornerRadius = MizukiShape.ControlRadius)
                    .squircleClip(cornerRadius = MizukiShape.ControlRadius)
                    .hoverable(buyInter, enabled = !isPurchasing)
                    .clickable(
                        enabled = !isPurchasing,
                        interactionSource = buyInter,
                        indication = null,
                        onClick = onPurchase,
                    )
                    .padding(horizontal = 16.dp),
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
                ShopItemPreview(
                    item = item,
                    pfpUrl = pfpUrl,
                    kind = kind,
                    size = if (kind == "sticker" || item.kind == "sticker") 76.dp else 56.dp,
                )
                ShopDiscountBadge(
                    item = item,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                )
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
            ShopPriceRow(item = item, centered = true)
            Spacer(Modifier.height(12.dp))
            ShopPurchaseAction(
                item = item,
                balance = balance,
                isPurchasing = isPurchasing,
                onPurchase = onPurchase,
            )
        }
    }
}

@Composable
private fun ShopItemRow(
    item: BffShopItem,
    pfpUrl: String?,
    kind: String,
    balance: Int,
    isPurchasing: Boolean,
    compact: Boolean,
    onPurchase: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.CardRadius)
            .squircleClip(cornerRadius = MizukiShape.CardRadius)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = MizukiShape.MediaRadius)
                .squircleClip(cornerRadius = MizukiShape.MediaRadius),
            contentAlignment = Alignment.Center,
        ) {
            ShopItemPreview(
                item = item,
                pfpUrl = pfpUrl,
                kind = kind,
                size = if (kind == "sticker" || item.kind == "sticker") 48.dp else 40.dp,
            )
            ShopDiscountBadge(
                item = item,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                item.name,
                color = AppColors.text,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (item.description.isNotBlank() && !compact) {
                Text(
                    item.description,
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            ShopPriceRow(item = item, centered = false)
        }
        ShopPurchaseAction(
            item = item,
            balance = balance,
            isPurchasing = isPurchasing,
            onPurchase = onPurchase,
            fillWidth = false,
            modifier = Modifier.widthIn(min = 88.dp, max = if (compact) 132.dp else 168.dp),
        )
    }
}
