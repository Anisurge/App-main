package com.r3ap3redit.anisurgex.screens.aichat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.data.models.AiChatAnimeCard
import com.r3ap3redit.anisurgex.data.models.AiChatUiMessage
import com.r3ap3redit.anisurgex.data.services.selectReplyAnimeCard
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import com.r3ap3redit.anisurgex.screens.chat.ChatSquircleShape
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Send
import com.composables.icons.lucide.Sparkles
import com.composables.icons.lucide.Trash2

// ── Palette ───────────────────────────────────────────────────────────────────

private val AiAccent      get() = AppColors.accent
private val AiAccentLight get() = AppColors.accent
private val UserBubble    get() = AppColors.surfaceVariant
private val AiBubble      get() = AppColors.surface
private val AiBubbleBorder get() = Color.Transparent
private val TextPrimary   get() = AppColors.text
private val TextSecondary get() = AppColors.textMuted
private val Surface       get() = AppColors.surface
private val TopBarBg      get() = AppColors.background.copy(alpha = 0.94f)

// ── Screen ────────────────────────────────────────────────────────────────────

@Composable
fun AiChatScreen(
    viewModel: AiChatViewModel,
    onBack: () -> Unit,
    onAnimeClick: (animeId: String) -> Unit = {},
    onAction: (url: String) -> Unit = {},
    onExit: () -> Unit = {},
) {
    val state = viewModel.state
    val listState = rememberLazyListState()
    var inputText by remember { mutableStateOf("") }
    val reduceMotion = rememberMizukiReduceMotion()

    // Auto-scroll on new message / streaming update
    val messageCount = state.messages.size
    LaunchedEffect(messageCount, state.streamingText) {
        if (state.messages.isNotEmpty() || state.streaming) {
            val totalItems = state.messages.size + if (state.streaming) 1 else 0
            if (totalItems > 0) listState.animateScrollToItem(totalItems - 1)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(AppColors.backgroundGradient)
    ) {
        // Subtle radial glow
        Box(
            Modifier
                .size(300.dp)
                .align(Alignment.TopEnd)
                .background(
                    Brush.radialGradient(
                        listOf(AiAccent.copy(alpha = 0.12f), Color.Transparent),
                        radius = 400f,
                    )
                )
        )

        BoxWithConstraints(Modifier.fillMaxSize()) {
        val contentMax = if (maxWidth >= 600.dp) 720.dp else 2000.dp
        Column(Modifier.fillMaxSize()) {
            // ── Top Bar ───────────────────────────────────────────────────────
            AiChatTopBar(
                onBack = onBack,
                onClear = { viewModel.clearHistory() },
                reduceMotion = reduceMotion,
                onExit = onExit,
            )

            // ── Messages List (centered column on tablet and desktop) ─────────
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter,
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = contentMax),
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (state.messages.isEmpty() && !state.streaming) {
                        item {
                            WelcomeCard(
                                reduceMotion = reduceMotion,
                                onSuggestionClick = { suggestion ->
                                    viewModel.sendMessage(suggestion)
                                },
                            )
                        }
                    }

                    itemsIndexed(state.messages, key = { _, it -> it.id }) { index, msg ->
                        MessageBubble(
                            msg = msg,
                            index = index,
                            reduceMotion = reduceMotion,
                            onAnimeClick = onAnimeClick,
                            onAction = onAction,
                        )
                    }

                    if (state.streaming) {
                        item(key = "streaming") {
                            StreamingBubble(text = state.streamingText, reduceMotion = reduceMotion)
                        }
                    }
                }
            }

            // ── Error Banner ──────────────────────────────────────────────────
            AnimatedVisibility(
                visible = state.error != null,
                enter = fadeIn(MizukiOpenUiMotion.floatSpec(180, reduceMotion)),
                exit = fadeOut(MizukiOpenUiMotion.floatSpec(140, reduceMotion)),
            ) {
                state.error?.let { err ->
                    com.r3ap3redit.anisurgex.ui.AppToastBand(
                        message = err,
                        kind = com.r3ap3redit.anisurgex.ui.AppToastKind.Error,
                        onDismiss = viewModel::clearError,
                    )
                }
            }

            // ── Input Bar ─────────────────────────────────────────────────────
            AiChatInput(
                value = inputText,
                onValueChange = {
                    inputText = it
                    if (state.error != null) viewModel.clearError()
                },
                enabled = !state.streaming,
                reduceMotion = reduceMotion,
                contentMax = contentMax,
                onSend = {
                    val msg = inputText.trim()
                    if (msg.isNotEmpty()) {
                        viewModel.sendMessage(msg)
                        inputText = ""
                    }
                },
            )
        }
        }
    }
}

// ── Top Bar ───────────────────────────────────────────────────────────────────

@Composable
private fun AiChatTopBar(
    onBack: () -> Unit,
    onClear: () -> Unit,
    reduceMotion: Boolean,
    onExit: () -> Unit = {},
) {
    val backInteraction = remember { MutableInteractionSource() }
    val clearInteraction = remember { MutableInteractionSource() }
    Column(
        Modifier
            .fillMaxWidth()
            .background(TopBarBg)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = if (com.r3ap3redit.anisurgex.platform.isDesktopPlatform) 110.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .mizukiPressFeedback(backInteraction, reduceMotion = reduceMotion)
                    .clip(CircleShape)
                    .background(Surface)
                    .hoverable(backInteraction)
                    .tvFocusableClick(
                        shape = CircleShape,
                        interactionSource = backInteraction,
                        onClick = onBack,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Lucide.ArrowLeft,
                    contentDescription = "Back",
                    tint = TextPrimary,
                    modifier = Modifier.size(19.dp),
                )
            }
            Spacer(Modifier.width(10.dp))

            // AI icon + title
            Box(
                Modifier
                    .size(36.dp)
                    .background(
                        Brush.linearGradient(listOf(AiAccent, AiAccentLight)),
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Lucide.Sparkles,
                    contentDescription = null,
                    tint = AppColors.onAccent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "Surge AI",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
                Text(
                    "Tsundere anime assistant in Mizuki",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .mizukiPressFeedback(clearInteraction, reduceMotion = reduceMotion)
                    .clip(CircleShape)
                    .background(Surface)
                    .hoverable(clearInteraction)
                    .tvFocusableClick(
                        shape = CircleShape,
                        interactionSource = clearInteraction,
                        onClick = onClear,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Lucide.Trash2,
                    contentDescription = "Clear chat",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}


// ── Message Bubbles ───────────────────────────────────────────────────────────

@Composable
private fun MessageBubble(
    msg: AiChatUiMessage,
    index: Int,
    reduceMotion: Boolean,
    onAnimeClick: (String) -> Unit,
    onAction: (String) -> Unit,
) {
    val isUser = msg.role == "user"
    Column(
        Modifier
            .fillMaxWidth()
            .mizukiCardEntrance(
                index = index.coerceAtMost(6),
                key = msg.id,
                riseDistance = 8.dp,
                reduceMotion = reduceMotion,
            ),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        ) {
            if (!isUser) {
                Box(
                    Modifier
                        .padding(top = 4.dp, end = 8.dp)
                        .size(28.dp)
                        .background(
                            Brush.linearGradient(listOf(AiAccent, AiAccentLight)),
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Lucide.Sparkles,
                        contentDescription = null,
                        tint = AppColors.onAccent,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }

            Box(
                Modifier
                    .weight(1f, fill = false)
                    .squircleBackground(color = if (isUser) UserBubble else AiBubble, cornerRadius = 18.dp)
                    .squircleClip(cornerRadius = 18.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                if (isUser) {
                    Text(
                        text = msg.content,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    )
                } else {
                    AiChatMarkdownText(
                        text = msg.content,
                        onAction = onAction,
                    )
                }
            }
        }

        val anime = msg.anime?.let { selectReplyAnimeCard(msg.content, listOf(it)) }
        if (!isUser && anime != null) {
            Spacer(Modifier.height(6.dp))
            AiChatAnimeCardView(
                anime = anime,
                reduceMotion = reduceMotion,
                onClick = { onAnimeClick(anime.animeId) },
            )
        }
    }
}

// ── Anime Card ────────────────────────────────────────────────────────────────

@Composable
private fun AiChatAnimeCardView(
    anime: AiChatAnimeCard,
    reduceMotion: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val cardBg by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "aiAnimeCardBg",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 36.dp)
            .mizukiPressFeedback(interaction, reduceMotion = reduceMotion)
            .squircleBackground(color = cardBg, cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .hoverable(interaction)
            .tvFocusableClick(
                shape = ChatSquircleShape(16.dp),
                interactionSource = interaction,
                onClick = onClick,
            )
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AsyncImage(
            model = anime.imageUrl,
            contentDescription = anime.title,
            modifier = Modifier
                .width(58.dp)
                .height(82.dp)
                .squircleClip(cornerRadius = 10.dp)
                .background(AppColors.surfaceVariant),
            contentScale = ContentScale.Crop,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                anime.title.ifBlank { "Anime" },
                color = TextPrimary,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
            )
            aiChatAnimeMetaLine(anime)?.let {
                Text(
                    it,
                    color = TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                )
            }
            val description = aiChatPlainDescription(anime.description)
            if (description.isNotBlank()) {
                Text(
                    description,
                    color = TextPrimary.copy(alpha = 0.74f),
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    maxLines = 3,
                )
            }
        }
    }
}

private fun aiChatAnimeMetaLine(anime: AiChatAnimeCard): String? {
    val pieces = listOfNotNull(
        anime.format?.takeIf { it.isNotBlank() },
        anime.year?.toString(),
        anime.episodes?.let { "$it eps" },
        anime.score?.let { "$it%" },
    )
    return pieces.joinToString(" / ").takeIf { it.isNotBlank() }
}

private fun aiChatPlainDescription(raw: String?): String {
    return (raw ?: "")
        .replace(Regex("<[^>]+>"), "")
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .trim()
        .take(180)
}

@Composable
private fun StreamingBubble(text: String, reduceMotion: Boolean) {
    val cursorAlpha = if (reduceMotion) {
        0.7f
    } else {
        val transition = rememberInfiniteTransition(label = "cursor")
        val animated by transition.animateFloat(
            initialValue = 1f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
            label = "cursor_alpha",
        )
        animated
    }

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
    ) {
        // AI avatar dot
        Box(
            Modifier
                .padding(top = 4.dp, end = 8.dp)
                .size(28.dp)
                .background(
                    Brush.linearGradient(listOf(AiAccent, AiAccentLight)),
                    CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Lucide.Sparkles,
                contentDescription = null,
                tint = AppColors.onAccent,
                modifier = Modifier.size(14.dp),
            )
        }

        Box(
            Modifier
                .weight(1f, fill = false)
                .squircleBackground(color = AiBubble, cornerRadius = 18.dp)
                .squircleClip(cornerRadius = 18.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            if (text.isEmpty()) {
                // Typing dots
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    repeat(3) { i ->
                        val dotAlpha = if (reduceMotion) {
                            0.65f
                        } else {
                            val animatedDot by rememberInfiniteTransition(label = "dot$i").animateFloat(
                                initialValue = 0.3f,
                                targetValue = 1f,
                                animationSpec = infiniteRepeatable(
                                    tween(400, delayMillis = i * 133),
                                    RepeatMode.Reverse,
                                ),
                                label = "dot${i}_alpha",
                            )
                            animatedDot
                        }
                        Box(
                            Modifier
                                .size(6.dp)
                                .background(AiAccentLight.copy(alpha = dotAlpha), CircleShape)
                        )
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AiChatStreamingText(
                        text = text,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Text(
                        text = "▌",
                        color = AiAccentLight.copy(alpha = cursorAlpha),
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}

// ── Welcome (minimal) ─────────────────────────────────────────────────────────

@Composable
private fun WelcomeCard(
    reduceMotion: Boolean,
    onSuggestionClick: (String) -> Unit,
) {
    val suggestions = listOf(
        "Recommend something similar to what I'm watching",
        "What's trending in anime right now?",
        "I finished my current show. What next?",
        "Tell me about a classic 90s anime",
    )

    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 48.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.mizukiCardEntrance(index = 0, key = "aiWelcomeHeader", reduceMotion = reduceMotion),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .size(56.dp)
                    .background(AiAccent.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Lucide.Sparkles,
                    contentDescription = null,
                    tint = AiAccentLight,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Surge AI",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Hmph. I'm Surge, your anime assistant in Mizuki. Ask if you need a recommendation — not that I was waiting around.",
                color = TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 360.dp),
            )
        }
        Spacer(Modifier.height(28.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
        ) {
            suggestions.forEachIndexed { index, prompt ->
                val interaction = remember { MutableInteractionSource() }
                val hovered by interaction.collectIsHoveredAsState()
                val pillBg by animateColorAsState(
                    targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surface,
                    animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                    label = "aiSuggestionBg$index",
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .mizukiCardEntrance(index = index + 1, key = prompt, riseDistance = 8.dp, reduceMotion = reduceMotion)
                        .mizukiPressFeedback(interaction, reduceMotion = reduceMotion)
                        .squircleBackground(color = pillBg, cornerRadius = 16.dp)
                        .squircleClip(cornerRadius = 16.dp)
                        .hoverable(interaction)
                        .tvFocusableClick(
                            shape = ChatSquircleShape(16.dp),
                            interactionSource = interaction,
                            onClick = { onSuggestionClick(prompt) },
                        )
                        .heightIn(min = 44.dp)
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                ) {
                    Text(
                        prompt,
                        color = TextPrimary.copy(alpha = 0.92f),
                        fontSize = 13.sp,
                        maxLines = 2,
                        lineHeight = 18.sp,
                    )
                }
            }
        }
    }
}

// ── Input Bar ─────────────────────────────────────────────────────────────────

@Composable
private fun AiChatInput(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    reduceMotion: Boolean,
    contentMax: androidx.compose.ui.unit.Dp,
    onSend: () -> Unit,
) {
    val canSend = enabled && value.isNotBlank()
    val sendInteraction = remember { MutableInteractionSource() }
    val sendBg by animateColorAsState(
        targetValue = if (canSend) AiAccent else AppColors.surfaceVariant,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "aiSendBg",
    )
    val sendTint by animateColorAsState(
        targetValue = if (canSend) AppColors.onAccent else TextSecondary,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "aiSendTint",
    )

    Column(
        Modifier
            .fillMaxWidth()
            .background(AppColors.surface.copy(alpha = 0.95f))
            .imePadding()
            .windowInsetsPadding(WindowInsets.navigationBars),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .widthIn(max = contentMax)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 18.dp)
                    .squircleClip(cornerRadius = 18.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (value.isEmpty()) {
                    Text(
                        "Ask about anime, your watchlist, or what to watch next…",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = enabled,
                    maxLines = 5,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Send,
                    ),
                    keyboardActions = KeyboardActions(onSend = { onSend() }),
                    textStyle = TextStyle(
                        color = if (enabled) TextPrimary else TextSecondary,
                        fontSize = 14.sp,
                    ),
                    cursorBrush = SolidColor(AiAccentLight),
                )
            }

            Box(
                Modifier
                    .size(48.dp)
                    .mizukiPressFeedback(sendInteraction, reduceMotion = reduceMotion)
                    .clip(CircleShape)
                    .background(sendBg)
                    .hoverable(sendInteraction)
                    .tvFocusableClick(
                        enabled = canSend,
                        shape = CircleShape,
                        interactionSource = sendInteraction,
                        onClick = onSend,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (!enabled) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = AppColors.text,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(
                        Lucide.Send,
                        contentDescription = "Send",
                        tint = sendTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
