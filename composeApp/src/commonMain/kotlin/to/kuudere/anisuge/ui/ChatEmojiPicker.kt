package com.r3ap3redit.anisurgex.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import com.composables.icons.lucide.Clock
import com.composables.icons.lucide.Image
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Plus
import com.composables.icons.lucide.RefreshCw
import com.composables.icons.lucide.RotateCcw
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.Settings
import com.composables.icons.lucide.Smile
import com.composables.icons.lucide.Star
import com.composables.icons.lucide.X
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.platform.isAndroidTvPlatform
import com.r3ap3redit.anisurgex.data.models.ChatEmojiCatalog
import com.r3ap3redit.anisurgex.data.models.EmojiCategory
import com.r3ap3redit.anisurgex.data.models.EmojiItem
import com.r3ap3redit.anisurgex.data.models.Sticker
import com.r3ap3redit.anisurgex.theme.AppColors
import kotlinx.coroutines.launch

private fun Modifier.pickerActivate(
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    cornerRadius: Dp = 14.dp,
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

private val PickerSheetBg get() = AppColors.surface.copy(alpha = 0.95f)
private val PickerElevatedBg get() = AppColors.surfaceVariant.copy(alpha = 0.90f)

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
    var customReactInput by remember { mutableStateOf("") }
    var showCustomizeSheet by remember { mutableStateOf(false) }
    val compact = with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.width.toDp() < 600.dp
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        ),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.68f))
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
                    .padding(
                        start = 0.dp,
                        end = 0.dp,
                        top = 16.dp,
                        bottom = 0.dp,
                    )
                    .squircleClip(cornerRadius = 28.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(AppColors.surfaceVariant.copy(alpha = 0.95f), PickerSheetBg, AppColors.background),
                        ),
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = if (compact) 14.dp else 22.dp, vertical = 14.dp),
            ) {
                Box(
                    Modifier.align(Alignment.CenterHorizontally).width(36.dp).height(4.dp)
                        .clip(CircleShape).background(AppColors.text.copy(alpha = 0.28f)),
                )
                Spacer(Modifier.height(10.dp))
                // ── Header: Tab Switcher (Emojis | Stickers) + Close ──────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (isReactionPicker) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    "React with Emoji",
                                    color = AppColors.text,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.3).sp,
                                )
                            }
                            Text(
                                "Pick, search, or type any custom emoji/symbol",
                                color = AppColors.text.copy(alpha = 0.50f),
                                fontSize = 11.5.sp,
                            )
                        }
                    } else {
                        Column {
                            Text(
                                "Media & Attachments",
                                color = AppColors.text,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                "Emoji and sticker library",
                                color = AppColors.text.copy(alpha = 0.50f),
                                fontSize = 11.5.sp,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (activeTab == ChatMediaPickerTab.EMOJIS || isReactionPicker) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .squircleBackground(color = AppColors.text.copy(alpha = 0.08f), cornerRadius = 14.dp)
                                    .squircleClip(cornerRadius = 14.dp)
                                    .pickerActivate(cornerRadius = 14.dp) { showCustomizeSheet = true },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Lucide.Settings,
                                    contentDescription = "Customize Emojis",
                                    tint = AppColors.accent,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }

                        if (activeTab == ChatMediaPickerTab.STICKERS && !isReactionPicker) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .squircleBackground(color = AppColors.text.copy(alpha = 0.06f), cornerRadius = 14.dp)
                                    .squircleClip(cornerRadius = 14.dp)
                                    .pickerActivate(
                                        enabled = !isLoadingStickers,
                                        cornerRadius = 14.dp,
                                        onClick = onRefreshStickers,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isLoadingStickers) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(15.dp),
                                        strokeWidth = 2.dp,
                                        color = AppColors.accent,
                                    )
                                } else {
                                    Icon(
                                        Lucide.RefreshCw,
                                        contentDescription = "Refresh Stickers",
                                        tint = AppColors.text.copy(alpha = 0.75f),
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .squircleBackground(color = AppColors.text.copy(alpha = 0.08f), cornerRadius = 14.dp)
                                .squircleClip(cornerRadius = 14.dp)
                                .pickerActivate(cornerRadius = 14.dp, onClick = onDismiss),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Lucide.X,
                                contentDescription = "Close",
                                tint = AppColors.text.copy(alpha = 0.85f),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (!isReactionPicker) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ChatMediaPickerTab.values().forEach { tab ->
                            val selected = activeTab == tab
                            val tabInteraction = remember(tab) { MutableInteractionSource() }
                            val reduceMotion = rememberMizukiReduceMotion()
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .mizukiPressFeedback(tabInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                                    .squircleBackground(
                                        color = if (selected) AppColors.accent else AppColors.text.copy(alpha = 0.06f),
                                        cornerRadius = 14.dp,
                                    )
                                    .squircleClip(cornerRadius = 14.dp)
                                    .hoverable(tabInteraction)
                                    .pickerActivate(interactionSource = tabInteraction, cornerRadius = 14.dp) { activeTab = tab }
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    if (tab == ChatMediaPickerTab.EMOJIS) Lucide.Smile else Lucide.Image,
                                    contentDescription = null,
                                    tint = if (selected) AppColors.onAccent else AppColors.text.copy(alpha = 0.68f),
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    tab.label,
                                    color = if (selected) AppColors.onAccent else AppColors.text.copy(alpha = 0.68f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                // ── Direct Custom Emoji / Kaomoji Instant Input ───────────────
                if (isReactionPicker || activeTab == ChatMediaPickerTab.EMOJIS) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BasicTextField(
                            value = customReactInput,
                            onValueChange = { customReactInput = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = AppColors.text,
                                fontSize = 13.5.sp,
                            ),
                            cursorBrush = SolidColor(AppColors.accent),
                            modifier = Modifier.weight(1f).padding(vertical = 6.dp),
                            decorationBox = { innerTextField ->
                                if (customReactInput.isEmpty()) {
                                    Text(
                                        if (isReactionPicker) "Type or paste custom emoji / symbol / kaomoji…"
                                        else "Type or paste custom emoji to insert…",
                                        color = AppColors.text.copy(alpha = 0.35f),
                                        fontSize = 12.sp,
                                    )
                                }
                                innerTextField()
                            },
                        )
                        if (customReactInput.isNotBlank()) {
                            Spacer(Modifier.width(6.dp))
                            val insertInteraction = remember { MutableInteractionSource() }
                            val reduceMotion = rememberMizukiReduceMotion()
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .mizukiPressFeedback(insertInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                                    .squircleBackground(color = AppColors.accent, cornerRadius = 12.dp)
                                    .squircleClip(cornerRadius = 12.dp)
                                    .hoverable(insertInteraction)
                                    .pickerActivate(interactionSource = insertInteraction, cornerRadius = 12.dp) {
                                        val trimmed = customReactInput.trim()
                                        if (trimmed.isNotEmpty()) {
                                            scope.launch { settingsStore.addChatRecentEmoji(trimmed) }
                                            onSelectEmoji(trimmed)
                                            customReactInput = ""
                                            if (isReactionPicker) onDismiss()
                                        }
                                    }
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    if (isReactionPicker) "React" else "Insert",
                                    color = AppColors.onAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                }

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

    val scope = rememberCoroutineScope()

    // ── Search Bar ────────────────────────────────────────────────────────────
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .squircleBackground(color = AppColors.text.copy(alpha = 0.05f), cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Lucide.Search,
            contentDescription = null,
            tint = AppColors.text.copy(alpha = 0.45f),
            modifier = Modifier.size(17.dp),
        )
        Spacer(Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (searchQuery.isEmpty()) {
                Text(
                    "Search emojis (e.g. smile, anime, fire, heart, kaomoji)…",
                    color = AppColors.text.copy(alpha = 0.35f),
                    fontSize = 13.sp,
                )
            }
            BasicTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = AppColors.text,
                    fontSize = 13.sp,
                ),
                cursorBrush = SolidColor(AppColors.accent),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (searchQuery.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .pickerActivate(cornerRadius = 12.dp) { onSearchQueryChange("") },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Lucide.X,
                    contentDescription = "Clear",
                    tint = AppColors.text.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp),
                )
            }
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
                Icon(Lucide.Star, contentDescription = null, tint = AppColors.accent, modifier = Modifier.size(14.dp))
                Text(
                    "Favorites & Quick",
                    color = AppColors.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            val customizeInteraction = remember { MutableInteractionSource() }
            val reduceMotion = rememberMizukiReduceMotion()
            Row(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .mizukiPressFeedback(customizeInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                    .squircleBackground(color = AppColors.accent.copy(alpha = 0.12f), cornerRadius = 12.dp)
                    .squircleClip(cornerRadius = 12.dp)
                    .hoverable(customizeInteraction)
                    .pickerActivate(interactionSource = customizeInteraction, cornerRadius = 12.dp) { onOpenCustomize() }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Lucide.Settings, contentDescription = null, tint = AppColors.accent, modifier = Modifier.size(14.dp))
                Text(
                    "Customize Slots",
                    color = AppColors.accent,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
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
                        .height(44.dp)
                        .widthIn(min = 44.dp)
                        .squircleBackground(
                            color = if (hovered) AppColors.text.copy(alpha = 0.15f)
                            else AppColors.text.copy(alpha = 0.06f),
                            cornerRadius = 10.dp,
                        )
                        .squircleClip(cornerRadius = 10.dp)
                        .hoverable(interactionSource)
                        .pickerActivate(interactionSource = interactionSource, cornerRadius = 10.dp) { onSelectEmoji(emoji) }
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(emoji, fontSize = if (emoji.length > 2) 14.sp else 20.sp)
                }
            }
            item {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .squircleBackground(color = AppColors.text.copy(alpha = 0.05f), cornerRadius = 10.dp)
                        .squircleClip(cornerRadius = 10.dp)
                        .pickerActivate(cornerRadius = 10.dp) { onOpenCustomize() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Lucide.Plus,
                        contentDescription = "Add custom emoji",
                        tint = AppColors.text.copy(alpha = 0.75f),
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
                        .heightIn(min = 44.dp)
                        .squircleBackground(
                            color = if (isAll) AppColors.accent else AppColors.text.copy(alpha = 0.05f),
                            cornerRadius = 14.dp,
                        )
                        .squircleClip(cornerRadius = 14.dp)
                        .pickerActivate(cornerRadius = 14.dp) { onSelectCategory(null) }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "All",
                        color = if (isAll) AppColors.onAccent else AppColors.text.copy(alpha = 0.70f),
                        fontSize = 12.sp,
                        fontWeight = if (isAll) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }

            if (recentEmojis.isNotEmpty()) {
                item {
                    val isRecent = selectedCategory == EmojiCategory.RECENT
                    Row(
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .squircleBackground(
                                color = if (isRecent) AppColors.accent else AppColors.text.copy(alpha = 0.05f),
                                cornerRadius = 14.dp,
                            )
                            .squircleClip(cornerRadius = 14.dp)
                            .pickerActivate(cornerRadius = 14.dp) { onSelectCategory(EmojiCategory.RECENT) }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            Lucide.Clock,
                            contentDescription = null,
                            tint = if (isRecent) AppColors.onAccent else AppColors.text.copy(alpha = 0.70f),
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            "Recent",
                            color = if (isRecent) AppColors.onAccent else AppColors.text.copy(alpha = 0.70f),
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
                        .heightIn(min = 44.dp)
                        .squircleBackground(
                            color = if (isSelected) AppColors.accent else AppColors.text.copy(alpha = 0.05f),
                            cornerRadius = 14.dp,
                        )
                        .squircleClip(cornerRadius = 14.dp)
                        .pickerActivate(cornerRadius = 14.dp) { onSelectCategory(category) }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        category.label,
                        color = if (isSelected) AppColors.onAccent else AppColors.text.copy(alpha = 0.70f),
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
                color = AppColors.text.copy(alpha = 0.45f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            )
        }
    } else {
        val isKaomojiCategory = selectedCategory == EmojiCategory.KAOMOJI
        if (isKaomojiCategory) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(110.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(displayedEmojis, key = { "${it.emoji}_${it.category}" }) { item ->
                    var menuExpanded by remember { mutableStateOf(false) }
                    val interactionSource = remember { MutableInteractionSource() }
                    val hovered by interactionSource.collectIsHoveredAsState()
                    val isFav = favoriteEmojis.contains(item.emoji)

                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .squircleBackground(
                                color = if (hovered) AppColors.text.copy(alpha = 0.14f)
                                else AppColors.text.copy(alpha = 0.05f),
                                cornerRadius = 12.dp,
                            )
                            .squircleClip(cornerRadius = 12.dp)
                            .hoverable(interactionSource)
                            .then(
                                if (isAndroidTvPlatform) {
                                    Modifier.pickerActivate(interactionSource = interactionSource, cornerRadius = 12.dp) {
                                        onSelectEmoji(item.emoji)
                                    }
                                } else {
                                    Modifier.combinedClickable(
                                        onClick = { onSelectEmoji(item.emoji) },
                                        onLongClick = { menuExpanded = true },
                                    )
                                },
                            )
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            item.emoji,
                            color = AppColors.text,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )

                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            modifier = Modifier
                                .background(PickerElevatedBg),
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (isFav) "Remove from Favorites" else "Add to Favorites",
                                        color = if (isFav) AppColors.error else AppColors.accent,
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
                                    Text("Add to Quick Reactions", color = AppColors.text, fontSize = 13.sp)
                                },
                                onClick = {
                                    val updated = (listOf(item.emoji) + (customReactions - item.emoji)).take(8)
                                    scope.launch { settingsStore.setChatCustomReactions(updated) }
                                    menuExpanded = false
                                },
                            )
                            DropdownMenuItem(
                                text = {
                                    Text("Copy Emoji", color = AppColors.text.copy(alpha = 0.85f), fontSize = 13.sp)
                                },
                                onClick = {
                                    com.r3ap3redit.anisurgex.platform.copyToClipboard(item.emoji)
                                    menuExpanded = false
                                },
                            )
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(44.dp),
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
                            .size(44.dp)
                            .squircleBackground(
                                color = if (hovered) AppColors.text.copy(alpha = 0.14f)
                                else AppColors.text.copy(alpha = 0.04f),
                                cornerRadius = 10.dp,
                            )
                            .squircleClip(cornerRadius = 10.dp)
                            .hoverable(interactionSource)
                            .then(
                                if (isAndroidTvPlatform) {
                                    Modifier.pickerActivate(interactionSource = interactionSource, cornerRadius = 10.dp) {
                                        onSelectEmoji(item.emoji)
                                    }
                                } else {
                                    Modifier.combinedClickable(
                                        onClick = { onSelectEmoji(item.emoji) },
                                        onLongClick = { menuExpanded = true },
                                    )
                                },
                            )
                            .padding(2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            item.emoji,
                            fontSize = if (item.emoji.length > 2) 13.sp else 22.sp,
                            maxLines = 1,
                        )

                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            modifier = Modifier
                                .background(PickerElevatedBg),
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (isFav) "Remove from Favorites" else "Add to Favorites",
                                        color = if (isFav) AppColors.error else AppColors.accent,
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
                                    Text("Add to Quick Reactions", color = AppColors.text, fontSize = 13.sp)
                                },
                                onClick = {
                                    val updated = (listOf(item.emoji) + (customReactions - item.emoji)).take(8)
                                    scope.launch { settingsStore.setChatCustomReactions(updated) }
                                    menuExpanded = false
                                },
                            )
                            DropdownMenuItem(
                                text = {
                                    Text("Copy Emoji", color = AppColors.text.copy(alpha = 0.85f), fontSize = 13.sp)
                                },
                                onClick = {
                                    com.r3ap3redit.anisurgex.platform.copyToClipboard(item.emoji)
                                    menuExpanded = false
                                },
                            )
                        }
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

        Spacer(Modifier.height(10.dp))

        // Balance Footer
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .squircleBackground(color = AppColors.text.copy(alpha = 0.05f), cornerRadius = 12.dp)
                .squircleClip(cornerRadius = 12.dp)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "Berries Balance",
                color = AppColors.text.copy(alpha = 0.55f),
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

/**
 * Customize Emojis Dialog (Reactions + Pinned Favorites + Kaomojis)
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
    var activeSubtab by remember { mutableStateOf(0) } // 0 = Reactions, 1 = Favorites, 2 = Kaomojis

    val suggestions = listOf("👍", "❤️", "😂", "😮", "😢", "🔥", "👏", "🎉", "💀", "😭", "✨", "🌸", "💖", "🫡", "💯", "🥺", "🍙", "🍜", "⚡", "👑", "💎")

    val popularKaomojis = listOf(
        "(◕‿◕✿)", "(｡♥‿♥｡)", "ʕ•ᴥ•ʔ", "(づ｡◕‿‿◕｡)づ",
        "٩(ˊᗜˋ*)و", "(ง'̀-'́)ง", "¯\\_(ツ)_/¯", "(˵ •̀ ᴗ - ˵ ) ✧",
        "(=^･ω･^=)", "(*/ω＼*)", "(⁄ ⁄•⁄ω⁄•⁄ ⁄)", "(ﾉ◕ヮ◕)ﾉ*:･ﾟ✧",
        "＼(＾▽＾)／", "⊂(・ヮ・⊂)", "(•̀o•́)ง", "(╥﹏╥)",
    )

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
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
                    .squircleClip(cornerRadius = 28.dp)
                    .background(PickerSheetBg)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                Box(
                    Modifier.align(Alignment.CenterHorizontally).width(36.dp).height(4.dp)
                        .clip(CircleShape).background(AppColors.text.copy(alpha = 0.28f)),
                )
                Spacer(Modifier.height(10.dp))
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            "Customize Chat Emojis",
                            color = AppColors.text,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "Configure your quick reactions and favorite library",
                            color = AppColors.text.copy(alpha = 0.45f),
                            fontSize = 11.sp,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .squircleBackground(color = AppColors.text.copy(alpha = 0.08f), cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp)
                            .pickerActivate(cornerRadius = 14.dp, onClick = onDismiss),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Lucide.X,
                            contentDescription = "Close",
                            tint = AppColors.text.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Mode Tabs (Reactions | Favorites | Kaomojis)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .squircleBackground(color = AppColors.surface, cornerRadius = 12.dp)
                        .squircleClip(cornerRadius = 12.dp)
                        .padding(3.dp),
                ) {
                    val tabs = listOf(
                        "Reactions (${editableReactions.size}/8)",
                        "Favorites (${editableFavorites.size})",
                        "Kaomoji",
                    )
                    tabs.forEachIndexed { index, label ->
                        val isSelected = activeSubtab == index
                        val tabInteraction = remember(index) { MutableInteractionSource() }
                        val reduceMotion = rememberMizukiReduceMotion()
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .mizukiPressFeedback(tabInteraction, pressedScale = 0.97f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                                .squircleBackground(
                                    color = if (isSelected) AppColors.accent else Color.Transparent,
                                    cornerRadius = 10.dp,
                                )
                                .squircleClip(cornerRadius = 10.dp)
                                .hoverable(tabInteraction)
                                .pickerActivate(interactionSource = tabInteraction, cornerRadius = 10.dp) { activeSubtab = index },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                label,
                                color = if (isSelected) AppColors.onAccent else AppColors.text.copy(alpha = 0.65f),
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Custom Emoji / Kaomoji Input Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .squircleBackground(color = AppColors.surface, cornerRadius = 12.dp)
                        .squircleClip(cornerRadius = 12.dp)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicTextField(
                        value = customInput,
                        onValueChange = { customInput = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = AppColors.text,
                            fontSize = 13.5.sp,
                        ),
                        cursorBrush = SolidColor(AppColors.accent),
                        modifier = Modifier.weight(1f).padding(vertical = 6.dp),
                        decorationBox = { innerTextField ->
                            if (customInput.isEmpty()) {
                                Text(
                                    "Type or paste any custom emoji / symbol…",
                                    color = AppColors.text.copy(alpha = 0.35f),
                                    fontSize = 12.sp,
                                )
                            }
                            innerTextField()
                        },
                    )
                    Spacer(Modifier.width(6.dp))
                    val addInteraction = remember { MutableInteractionSource() }
                    val reduceMotion = rememberMizukiReduceMotion()
                    Box(
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .mizukiPressFeedback(addInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                            .squircleBackground(
                                color = if (customInput.isNotBlank()) AppColors.accent else AppColors.text.copy(alpha = 0.08f),
                                cornerRadius = 12.dp,
                            )
                            .squircleClip(cornerRadius = 12.dp)
                            .hoverable(addInteraction)
                            .pickerActivate(
                                enabled = customInput.isNotBlank(),
                                interactionSource = addInteraction,
                                cornerRadius = 12.dp,
                            ) {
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
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (activeSubtab == 0) "Add to Reacts" else "Add to Favs",
                            color = if (customInput.isNotBlank()) AppColors.onAccent else AppColors.text.copy(alpha = 0.40f),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                when (activeSubtab) {
                    0 -> {
                        // ── Tab 0: Reactions 8-slot Grid ──────────────────────────
                        Text(
                            "These 8 emojis appear in quick reaction strips on messages:",
                            color = AppColors.text.copy(alpha = 0.60f),
                            fontSize = 11.sp,
                        )

                        Spacer(Modifier.height(8.dp))

                        // Current Reactions 8-slot Grid (4x2)
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier.fillMaxWidth().height(140.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(8) { index ->
                                val emoji = editableReactions.getOrNull(index)
                                if (emoji != null) {
                                    Box(
                                        modifier = Modifier
                                            .height(64.dp)
                                            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
                                            .squircleClip(cornerRadius = 14.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(emoji, fontSize = if (emoji.length > 2) 13.sp else 22.sp)
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(44.dp)
                                                .pickerActivate(cornerRadius = 10.dp) {
                                                    if (editableReactions.size > 1) {
                                                        editableReactions = editableReactions - emoji
                                                        onSaveReactions(editableReactions)
                                                    }
                                                },
                                            contentAlignment = Alignment.TopEnd,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(3.dp)
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(AppColors.error),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    Lucide.X,
                                                    contentDescription = "Remove",
                                                    tint = AppColors.onAccent,
                                                    modifier = Modifier.size(10.dp),
                                                )
                                            }
                                        }
                                        Text(
                                            "${index + 1}",
                                            color = AppColors.text.copy(alpha = 0.35f),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.align(Alignment.BottomStart).padding(4.dp),
                                        )
                                    }
                                } else {
                                    // Empty Slot
                                    Box(
                                        modifier = Modifier
                                            .height(64.dp)
                                            .squircleBackground(color = AppColors.text.copy(alpha = 0.03f), cornerRadius = 14.dp)
                                            .squircleClip(cornerRadius = 14.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            "+ Slot ${index + 1}",
                                            color = AppColors.text.copy(alpha = 0.30f),
                                            fontSize = 10.sp,
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Quick add from popular recommendations
                        Text(
                            "Tap to quickly add to reactions:",
                            color = AppColors.text.copy(alpha = 0.50f),
                            fontSize = 11.sp,
                        )
                        Spacer(Modifier.height(6.dp))
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(suggestions) { sugg ->
                                val alreadyIn = editableReactions.contains(sugg)
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .squircleBackground(
                                            color = if (alreadyIn) AppColors.accent.copy(alpha = 0.20f) else AppColors.text.copy(alpha = 0.06f),
                                            cornerRadius = 10.dp,
                                        )
                                        .squircleClip(cornerRadius = 10.dp)
                                        .pickerActivate(cornerRadius = 10.dp) {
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

                        Spacer(Modifier.height(10.dp))

                        // Reset to Default Button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 44.dp)
                                .squircleBackground(color = AppColors.text.copy(alpha = 0.05f), cornerRadius = 12.dp)
                                .squircleClip(cornerRadius = 12.dp)
                                .pickerActivate(cornerRadius = 12.dp) {
                                    onResetReactions()
                                    editableReactions = com.r3ap3redit.anisurgex.data.models.DEFAULT_CHAT_REACTIONS
                                }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                Lucide.RotateCcw,
                                contentDescription = null,
                                tint = AppColors.text.copy(alpha = 0.70f),
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Reset Reactions to Default",
                                color = AppColors.text.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                            )
                        }
                    }
                    1 -> {
                        // ── Tab 1: Pinned Favorites List ──────────────────────────
                        Text(
                            "Pinned favorite emojis for quick one-tap insertion in chat:",
                            color = AppColors.text.copy(alpha = 0.60f),
                            fontSize = 11.sp,
                        )

                        Spacer(Modifier.height(8.dp))

                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(56.dp),
                            modifier = Modifier.fillMaxWidth().height(170.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(editableFavorites) { emoji ->
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 10.dp)
                                        .squircleClip(cornerRadius = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(emoji, fontSize = if (emoji.length > 2) 13.sp else 20.sp)
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(44.dp)
                                            .pickerActivate(cornerRadius = 10.dp) {
                                                editableFavorites = editableFavorites - emoji
                                                onSaveFavorites(editableFavorites)
                                            },
                                        contentAlignment = Alignment.TopEnd,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(2.dp)
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(AppColors.error),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                Lucide.X,
                                                contentDescription = "Remove",
                                                tint = AppColors.onAccent,
                                                modifier = Modifier.size(9.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        // ── Tab 2: Kaomojis Library ───────────────────────────────
                        Text(
                            "Tap any Japanese Kaomoji to add to quick reactions or favorites:",
                            color = AppColors.text.copy(alpha = 0.60f),
                            fontSize = 11.sp,
                        )

                        Spacer(Modifier.height(8.dp))

                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(110.dp),
                            modifier = Modifier.fillMaxWidth().height(170.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(popularKaomojis) { kaomoji ->
                                val inReactions = editableReactions.contains(kaomoji)
                                val inFavs = editableFavorites.contains(kaomoji)
                                Box(
                                    modifier = Modifier
                                        .height(44.dp)
                                        .squircleBackground(
                                            color = if (inReactions) AppColors.accent.copy(alpha = 0.20f)
                                            else AppColors.surfaceVariant,
                                            cornerRadius = 12.dp,
                                        )
                                        .squircleClip(cornerRadius = 12.dp)
                                        .pickerActivate(cornerRadius = 12.dp) {
                                            if (!inReactions && editableReactions.size < 8) {
                                                editableReactions = editableReactions + kaomoji
                                                onSaveReactions(editableReactions)
                                            } else if (!inFavs) {
                                                editableFavorites = editableFavorites + kaomoji
                                                onSaveFavorites(editableFavorites)
                                            }
                                        }
                                        .padding(horizontal = 6.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        kaomoji,
                                        color = AppColors.text,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Done Button (Vibrant Gradient, explicit background and text)
                val doneInteraction = remember { MutableInteractionSource() }
                val reduceMotion = rememberMizukiReduceMotion()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .mizukiPressFeedback(doneInteraction, pressedScale = 0.96f, hoveredScale = 1.02f, reduceMotion = reduceMotion)
                        .squircleBackground(color = AppColors.accent, cornerRadius = 14.dp)
                        .squircleClip(cornerRadius = 14.dp)
                        .hoverable(doneInteraction)
                        .pickerActivate(interactionSource = doneInteraction, cornerRadius = 14.dp, onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "Done",
                        color = AppColors.onAccent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
