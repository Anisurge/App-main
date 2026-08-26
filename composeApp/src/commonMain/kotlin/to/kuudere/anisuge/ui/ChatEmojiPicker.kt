package com.r3ap3redit.anisurgex.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.ChatEmojiCatalog
import com.r3ap3redit.anisurgex.data.models.EmojiCategory
import com.r3ap3redit.anisurgex.data.models.EmojiItem
import com.r3ap3redit.anisurgex.data.models.Sticker
import com.r3ap3redit.anisurgex.theme.AppColors
import kotlinx.coroutines.launch

private val PickerSheetBg = Color(0xF214141E)
private val PickerElevatedBg = Color(0xFF1C1C28)
private val PickerBorderColor = Color.White.copy(alpha = 0.12f)
private val AccentGold = Color(0xFFFFD54F)

enum class ChatMediaPickerTab(val label: String) {
    EMOJIS("Emojis"),
    STICKERS("Stickers"),
}

/**
 * Unified Chat Media & Custom Emoji Picker Dialog.
 * Supports searching all emojis, categorized browsing, favorites customization,
 * quick reactions configuration, and animated stickers.
 */
@Composable
fun ChatMediaPickerDialog(
    initialTab: ChatMediaPickerTab = ChatMediaPickerTab.EMOJIS,
    isReactionPicker: Boolean = false,
    stickers: List<Sticker> = emptyList(),
    isLoadingStickers: Boolean = false,
    stickerError: String? = null,
    coins: Int = 0,
    isPremium: Boolean = false,
    purchasingStickerId: String? = null,
    onRefreshStickers: () -> Unit = {},
    onDismiss: () -> Unit,
    onPurchaseSticker: (Sticker) -> Unit = {},
    onSelectSticker: (Sticker) -> Unit = {},
    onSelectEmoji: (String) -> Unit,
) {
    val settingsStore = AppComponent.settingsStore
    val scope = rememberCoroutineScope()

    val favoriteEmojis by settingsStore.chatFavoriteEmojisFlow.collectAsState(initial = emptyList())
    val recentEmojis by settingsStore.chatRecentEmojisFlow.collectAsState(initial = emptyList())
    val customReactions by settingsStore.chatCustomReactionsFlow.collectAsState(initial = emptyList())

    var activeTab by remember { mutableStateOf(initialTab) }
    var selectedCategory by remember { mutableStateOf<EmojiCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showCustomizeSheet by remember { mutableStateOf(false) }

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
                .background(Color.Black.copy(alpha = 0.62f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(min = 320.dp, max = 460.dp)
                    .fillMaxWidth(0.92f)
                    .padding(vertical = 20.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1C1C28), Color(0xFF13131C)),
                        ),
                    )
                    .border(0.75.dp, PickerBorderColor, RoundedCornerShape(26.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .padding(horizontal = 18.dp, vertical = 16.dp)
                    .height(520.dp),
            ) {
                // ── Header: Tab Switcher (Emojis | Stickers) + Close ──────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (isReactionPicker) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                "React with Emoji",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.3).sp,
                            )
                        }
                    } else {
                        // Tab Capsule Switcher
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .border(0.5.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(999.dp))
                                .padding(3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ChatMediaPickerTab.values().forEach { tab ->
                                val selected = activeTab == tab
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(
                                            if (selected) Color(0xFF7C3AED) else Color.Transparent,
                                        )
                                        .clickable { activeTab = tab }
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        tab.label,
                                        color = if (selected) Color.White else Color.White.copy(alpha = 0.65f),
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (activeTab == ChatMediaPickerTab.EMOJIS || isReactionPicker) {
                            IconButton(
                                onClick = { showCustomizeSheet = true },
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.06f)),
                            ) {
                                Icon(
                                    Icons.Default.Settings,
                                    contentDescription = "Customize Emojis",
                                    tint = AccentGold,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }

                        if (activeTab == ChatMediaPickerTab.STICKERS && !isReactionPicker) {
                            IconButton(
                                onClick = onRefreshStickers,
                                enabled = !isLoadingStickers,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.06f)),
                            ) {
                                if (isLoadingStickers) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(15.dp),
                                        strokeWidth = 2.dp,
                                        color = AppColors.accent,
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Refresh,
                                        contentDescription = "Refresh Stickers",
                                        tint = Color.White.copy(alpha = 0.75f),
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.06f)),
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.White.copy(alpha = 0.75f),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // ── Tab Content ───────────────────────────────────────────────
                if (activeTab == ChatMediaPickerTab.EMOJIS || isReactionPicker) {
                    EmojiPickerTabContent(
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        selectedCategory = selectedCategory,
                        onSelectCategory = { selectedCategory = it },
                        favoriteEmojis = favoriteEmojis,
                        recentEmojis = recentEmojis,
                        customReactions = customReactions,
                        onSelectEmoji = { emoji ->
                            scope.launch { settingsStore.addChatRecentEmoji(emoji) }
                            onSelectEmoji(emoji)
                            if (isReactionPicker) onDismiss()
                        },
                        onOpenCustomize = { showCustomizeSheet = true },
                    )
                } else {
                    StickerPickerTabContent(
                        stickers = stickers,
                        isLoading = isLoadingStickers,
                        error = stickerError,
                        coins = coins,
                        isPremium = isPremium,
                        purchasingStickerId = purchasingStickerId,
                        onPurchase = onPurchaseSticker,
                        onSelect = { sticker ->
                            onSelectSticker(sticker)
                            onDismiss()
                        },
                    )
                }
            }
        }
    }

    if (showCustomizeSheet) {
        CustomizeEmojisDialog(
            customReactions = customReactions,
            favoriteEmojis = favoriteEmojis,
            onDismiss = { showCustomizeSheet = false },
            onSaveReactions = { emojis ->
                scope.launch { settingsStore.setChatCustomReactions(emojis) }
            },
            onSaveFavorites = { emojis ->
                scope.launch { settingsStore.setChatFavoriteEmojis(emojis) }
            },
            onResetReactions = {
                scope.launch { settingsStore.resetChatCustomReactions() }
            },
        )
    }
}

/**
 * Emojis Browsing and Searching Tab Content
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun EmojiPickerTabContent(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategory: EmojiCategory?,
    onSelectCategory: (EmojiCategory?) -> Unit,
    favoriteEmojis: List<String>,
    recentEmojis: List<String>,
    customReactions: List<String>,
    onSelectEmoji: (String) -> Unit,
    onOpenCustomize: () -> Unit,
) {
    val settingsStore = AppComponent.settingsStore
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    // ── Search Bar ────────────────────────────────────────────────────────────
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(0.5.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Default.Search,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.45f),
            modifier = Modifier.size(17.dp),
        )
        Spacer(Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (searchQuery.isEmpty()) {
                Text(
                    "Search emojis (e.g. smile, anime, fire, heart)…",
                    color = Color.White.copy(alpha = 0.35f),
                    fontSize = 13.sp,
                )
            }
            BasicTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 13.sp,
                ),
                cursorBrush = SolidColor(AppColors.accent),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (searchQuery.isNotEmpty()) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Clear",
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier
                    .size(16.dp)
                    .clickable { onSearchQueryChange("") },
            )
        }
    }

    Spacer(Modifier.height(10.dp))

    // ── Quick Favorites Ribbon ────────────────────────────────────────────────
    if (searchQuery.isBlank()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text("⭐", fontSize = 12.sp)
                Text(
                    "Favorites & Quick",
                    color = AccentGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                "Customize",
                color = AppColors.accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onOpenCustomize() }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }

        Spacer(Modifier.height(6.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(favoriteEmojis.take(16)) { emoji ->
                val interactionSource = remember { MutableInteractionSource() }
                val hovered by interactionSource.collectIsHoveredAsState()
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (hovered) Color.White.copy(alpha = 0.15f)
                            else Color.White.copy(alpha = 0.06f),
                        )
                        .border(
                            0.5.dp,
                            if (hovered) AccentGold.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.08f),
                            RoundedCornerShape(10.dp),
                        )
                        .hoverable(interactionSource)
                        .clickable { onSelectEmoji(emoji) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(emoji, fontSize = 20.sp)
                }
            }
            item {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(0.5.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                        .clickable { onOpenCustomize() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add custom emoji",
                        tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // ── Category Selector Pills ───────────────────────────────────────────
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            item {
                val isAll = selectedCategory == null
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (isAll) Color(0xFF7C3AED).copy(alpha = 0.35f)
                            else Color.White.copy(alpha = 0.05f),
                        )
                        .border(
                            0.5.dp,
                            if (isAll) Color(0xFF9D67FF) else Color.White.copy(alpha = 0.08f),
                            RoundedCornerShape(999.dp),
                        )
                        .clickable { onSelectCategory(null) }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "✨ All",
                        color = if (isAll) Color.White else Color.White.copy(alpha = 0.70f),
                        fontSize = 12.sp,
                        fontWeight = if (isAll) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }

            if (recentEmojis.isNotEmpty()) {
                item {
                    val isRecent = selectedCategory == EmojiCategory.RECENT
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (isRecent) Color(0xFF7C3AED).copy(alpha = 0.35f)
                                else Color.White.copy(alpha = 0.05f),
                            )
                            .border(
                                0.5.dp,
                                if (isRecent) Color(0xFF9D67FF) else Color.White.copy(alpha = 0.08f),
                                RoundedCornerShape(999.dp),
                            )
                            .clickable { onSelectCategory(EmojiCategory.RECENT) }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "🕒 Recent",
                            color = if (isRecent) Color.White else Color.White.copy(alpha = 0.70f),
                            fontSize = 12.sp,
                            fontWeight = if (isRecent) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                }
            }

            items(EmojiCategory.values().filter { it != EmojiCategory.RECENT && it != EmojiCategory.FAVORITES }) { category ->
                val isSelected = selectedCategory == category
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (isSelected) Color(0xFF7C3AED).copy(alpha = 0.35f)
                            else Color.White.copy(alpha = 0.05f),
                        )
                        .border(
                            0.5.dp,
                            if (isSelected) Color(0xFF9D67FF) else Color.White.copy(alpha = 0.08f),
                            RoundedCornerShape(999.dp),
                        )
                        .clickable { onSelectCategory(category) }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "${category.iconEmoji} ${category.label}",
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.70f),
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
    }

    // ── Main Emojis Grid ──────────────────────────────────────────────────────
    val displayedEmojis: List<EmojiItem> = remember(searchQuery, selectedCategory, recentEmojis, favoriteEmojis) {
        when {
            searchQuery.isNotBlank() -> ChatEmojiCatalog.search(searchQuery)
            selectedCategory == EmojiCategory.RECENT -> recentEmojis.map {
                EmojiItem(it, "recent", EmojiCategory.RECENT)
            }
            selectedCategory == EmojiCategory.FAVORITES -> favoriteEmojis.map {
                EmojiItem(it, "favorite", EmojiCategory.FAVORITES)
            }
            selectedCategory != null -> ChatEmojiCatalog.getByCategory(selectedCategory)
            else -> ChatEmojiCatalog.EMOJI_LIST
        }
    }

    if (displayedEmojis.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                if (searchQuery.isNotBlank()) "No emojis found for \"$searchQuery\"" else "No emojis in this category.",
                color = Color.White.copy(alpha = 0.45f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            )
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(42.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(displayedEmojis, key = { "${it.emoji}_${it.category}" }) { item ->
                var menuExpanded by remember { mutableStateOf(false) }
                val interactionSource = remember { MutableInteractionSource() }
                val hovered by interactionSource.collectIsHoveredAsState()
                val isFav = favoriteEmojis.contains(item.emoji)

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (hovered) Color.White.copy(alpha = 0.14f)
                            else Color.White.copy(alpha = 0.04f),
                        )
                        .border(
                            0.5.dp,
                            if (hovered) AppColors.accent.copy(alpha = 0.40f) else Color.Transparent,
                            RoundedCornerShape(10.dp),
                        )
                        .hoverable(interactionSource)
                        .combinedClickable(
                            onClick = { onSelectEmoji(item.emoji) },
                            onLongClick = { menuExpanded = true },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(item.emoji, fontSize = 22.sp)

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier
                            .background(Color(0xFF20202E))
                            .border(0.5.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (isFav) "Remove from Favorites" else "⭐ Add to Favorites",
                                    color = if (isFav) Color(0xFFFF8A80) else AccentGold,
                                    fontSize = 13.sp,
                                )
                            },
                            onClick = {
                                scope.launch { settingsStore.toggleChatFavoriteEmoji(item.emoji) }
                                menuExpanded = false
                            },
                        )
                        DropdownMenuItem(
                            text = {
                                Text("⚡ Add to Quick Reactions", color = Color.White, fontSize = 13.sp)
                            },
                            onClick = {
                                val updated = (listOf(item.emoji) + (customReactions - item.emoji)).take(8)
                                scope.launch { settingsStore.setChatCustomReactions(updated) }
                                menuExpanded = false
                            },
                        )
                        DropdownMenuItem(
                            text = {
                                Text("📋 Copy Emoji", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                            },
                            onClick = {
                                clipboardManager.setText(AnnotatedString(item.emoji))
                                menuExpanded = false
                            },
                        )
                    }
                }
            }
        }
    }
}

/**
 * Sticker Tab Picker Content
 */
@Composable
private fun StickerPickerTabContent(
    stickers: List<Sticker>,
    isLoading: Boolean,
    error: String?,
    coins: Int,
    isPremium: Boolean,
    purchasingStickerId: String?,
    onPurchase: (Sticker) -> Unit,
    onSelect: (Sticker) -> Unit,
) {
    var filter by remember { mutableStateOf(StickerPickerFilter.FREE) }
    val filteredStickers = remember(stickers, filter) {
        stickers.filter { it.matchesPickerFilter(filter) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        StickerPickerFilterRow(
            selected = filter,
            onSelect = { filter = it },
        )

        Spacer(Modifier.height(10.dp))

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
                            color = Color.White.copy(alpha = 0.45f),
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
                            color = Color.White.copy(alpha = 0.45f),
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

        Spacer(Modifier.height(10.dp))

        // Balance Footer
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .border(0.5.dp, AccentGold.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "Berries Balance",
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 12.sp,
            )
            Text(
                "฿ $coins",
                color = AccentGold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

/**
 * Customize Emojis Dialog (Reactions + Pinned Favorites)
 */
@Composable
fun CustomizeEmojisDialog(
    customReactions: List<String>,
    favoriteEmojis: List<String>,
    onDismiss: () -> Unit,
    onSaveReactions: (List<String>) -> Unit,
    onSaveFavorites: (List<String>) -> Unit,
    onResetReactions: () -> Unit,
) {
    var editableReactions by remember(customReactions) { mutableStateOf(customReactions) }
    var editableFavorites by remember(favoriteEmojis) { mutableStateOf(favoriteEmojis) }
    var customInput by remember { mutableStateOf("") }
    var activeSubtab by remember { mutableStateOf(0) } // 0 = Reactions, 1 = Favorites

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
                .background(Color.Black.copy(alpha = 0.75f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(min = 320.dp, max = 440.dp)
                    .fillMaxWidth(0.92f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF181824))
                    .border(0.75.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .padding(20.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        "Customize Chat Emojis",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f)),
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Mode Tabs (Quick Reactions | Pinned Favorites)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .padding(3.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (activeSubtab == 0) Color(0xFF7C3AED) else Color.Transparent)
                            .clickable { activeSubtab = 0 }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "⚡ Reactions (${editableReactions.size}/8)",
                            color = if (activeSubtab == 0) Color.White else Color.White.copy(alpha = 0.65f),
                            fontSize = 12.sp,
                            fontWeight = if (activeSubtab == 0) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (activeSubtab == 1) Color(0xFF7C3AED) else Color.Transparent)
                            .clickable { activeSubtab = 1 }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "⭐ Favorites (${editableFavorites.size})",
                            color = if (activeSubtab == 1) Color.White else Color.White.copy(alpha = 0.65f),
                            fontSize = 12.sp,
                            fontWeight = if (activeSubtab == 1) FontWeight.Bold else FontWeight.Medium,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Custom Emoji / Kaomoji Input Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(0.5.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicTextField(
                        value = customInput,
                        onValueChange = { customInput = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = Color.White,
                            fontSize = 14.sp,
                        ),
                        modifier = Modifier.weight(1f).padding(vertical = 6.dp),
                        decorationBox = { innerTextField ->
                            if (customInput.isEmpty()) {
                                Text(
                                    "Type or paste custom emoji / symbol…",
                                    color = Color.White.copy(alpha = 0.35f),
                                    fontSize = 12.sp,
                                )
                            }
                            innerTextField()
                        },
                    )
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (customInput.isNotBlank()) Color(0xFF7C3AED)
                                else Color.White.copy(alpha = 0.10f)
                            )
                            .clickable(enabled = customInput.isNotBlank()) {
                                val trimmed = customInput.trim()
                                if (trimmed.isNotEmpty()) {
                                    if (activeSubtab == 0) {
                                        if (!editableReactions.contains(trimmed) && editableReactions.size < 8) {
                                            editableReactions = editableReactions + trimmed
                                            onSaveReactions(editableReactions)
                                        }
                                    } else {
                                        if (!editableFavorites.contains(trimmed)) {
                                            editableFavorites = editableFavorites + trimmed
                                            onSaveFavorites(editableFavorites)
                                        }
                                    }
                                    customInput = ""
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "+ Add",
                            color = if (customInput.isNotBlank()) Color.White else Color.White.copy(alpha = 0.45f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                if (activeSubtab == 0) {
                    Text(
                        "These 8 emojis appear in quick reaction strips on messages:",
                        color = Color.White.copy(alpha = 0.60f),
                        fontSize = 11.sp,
                    )

                    Spacer(Modifier.height(8.dp))

                    // Current Reactions 8-slot Grid
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.fillMaxWidth().height(116.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(editableReactions) { emoji ->
                            Box(
                                modifier = Modifier
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .border(0.5.dp, Color(0xFF7C3AED).copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(emoji, fontSize = 22.sp)
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(3.dp)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFE53935))
                                        .clickable {
                                            if (editableReactions.size > 1) {
                                                editableReactions = editableReactions - emoji
                                                onSaveReactions(editableReactions)
                                            }
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Remove",
                                        tint = Color.White,
                                        modifier = Modifier.size(10.dp),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Quick add from popular recommendations
                    Text(
                        "Tap to quickly add to reactions:",
                        color = Color.White.copy(alpha = 0.50f),
                        fontSize = 11.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    val suggestions = listOf("👍", "❤️", "😂", "😮", "😢", "🔥", "👏", "🎉", "💀", "😭", "✨", "🌸", "💖", "🫡", "💯", "🥺", "🍙", "🍜", "⚡", "👑", "💎")
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(suggestions) { sugg ->
                            val alreadyIn = editableReactions.contains(sugg)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (alreadyIn) Color(0xFF7C3AED).copy(alpha = 0.35f) else Color.White.copy(alpha = 0.06f))
                                    .border(0.5.dp, if (alreadyIn) Color(0xFF9D67FF) else Color.White.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (!alreadyIn && editableReactions.size < 8) {
                                            editableReactions = editableReactions + sugg
                                            onSaveReactions(editableReactions)
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(sugg, fontSize = 18.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Reset to Default Button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .clickable {
                                onResetReactions()
                                editableReactions = com.r3ap3redit.anisurgex.data.models.DEFAULT_CHAT_REACTIONS
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            Icons.Default.RestartAlt,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.70f),
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Reset Reactions to Default",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                        )
                    }
                } else {
                    // Pinned Favorites List
                    Text(
                        "Pinned favorite emojis for quick one-tap insertion in chat:",
                        color = Color.White.copy(alpha = 0.60f),
                        fontSize = 11.sp,
                    )

                    Spacer(Modifier.height(10.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(42.dp),
                        modifier = Modifier.fillMaxWidth().height(160.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(editableFavorites) { emoji ->
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .border(0.5.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(emoji, fontSize = 20.sp)
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(2.dp)
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFE53935))
                                        .clickable {
                                            editableFavorites = editableFavorites - emoji
                                            onSaveFavorites(editableFavorites)
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Remove",
                                        tint = Color.White,
                                        modifier = Modifier.size(9.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Done Button (Vibrant Gradient, No Theme Clash)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF7C3AED), Color(0xFF6366F1))
                            )
                        )
                        .clickable { onDismiss() }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "Done",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
