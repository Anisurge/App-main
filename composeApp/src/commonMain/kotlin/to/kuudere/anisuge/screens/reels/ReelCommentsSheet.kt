package com.r3ap3redit.anisurgex.screens.reels

import com.r3ap3redit.anisurgex.ui.MizukiSquircleShape
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import com.composables.icons.lucide.Heart
import com.composables.icons.lucide.Image
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Send
import com.composables.icons.lucide.Smile
import com.composables.icons.lucide.Trash2
import com.composables.icons.lucide.X
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import kotlinx.coroutines.launch
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.OutlinedTextField
import com.r3ap3redit.anisurgex.ui.OutlinedTextFieldDefaults
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.r3ap3redit.anisurgex.data.models.ReelComment
import com.r3ap3redit.anisurgex.platform.ChatImagePick
import com.r3ap3redit.anisurgex.platform.rememberChatImagePicker
import com.r3ap3redit.anisurgex.ui.ChatDecoratedAvatar
import com.r3ap3redit.anisurgex.ui.StickerInline
import com.r3ap3redit.anisurgex.ui.StickerPickerDialog
import com.r3ap3redit.anisurgex.ui.isProfileVideoUrl
import com.r3ap3redit.anisurgex.ui.resolveProfileMediaUrl
import com.r3ap3redit.anisurgex.platform.PlatformBackHandler
import com.r3ap3redit.anisurgex.utils.LinkDetection
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

private val SheetBg = Color(0xFF16161A)
private val Muted = Color.White.copy(alpha = 0.55f)

/**
 * Instagram-style comments panel: a tall sheet that rises from the bottom of the
 * reel screen. Lives in the normal composition (not a dialog window) so the
 * keyboard insets reach it — the list scrolls while the composer stays visible
 * directly above the keyboard.
 */
@Composable
fun ReelCommentsSheet(
    state: ReelCommentsState,
    onDismiss: () -> Unit,
    onLoadMore: () -> Unit,
    onSubmit: (ReelCommentDraft) -> Unit,
    onDelete: (String) -> Unit,
    onLike: (String) -> Unit = {},
    onLoadStickers: () -> Unit = {},
    onUploadImage: suspend (ChatImagePick) -> Result<String> = { Result.failure(IllegalStateException("Images are unavailable")) },
) {
    PlatformBackHandler(enabled = true, onBack = onDismiss)
    var draft by remember { mutableStateOf("") }
    var replyTo by remember { mutableStateOf<ReelComment?>(null) }
    var imageUrl by remember { mutableStateOf<String?>(null) }
    var showStickers by remember { mutableStateOf(false) }
    var imageError by remember { mutableStateOf<String?>(null) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val pickImage = rememberChatImagePicker { pick ->
        if (pick == null) return@rememberChatImagePicker
        scope.launch {
            onUploadImage(pick).fold(
                onSuccess = { imageUrl = it; imageError = null },
                onFailure = { imageError = it.message ?: "Could not upload image" },
            )
        }
    }
    val listState = rememberLazyListState()
    val playingVideoIds by remember(listState, state.comments) {
        derivedStateOf {
            listState.layoutInfo.visibleItemsInfo.asSequence()
                .mapNotNull { item -> state.comments.firstOrNull { it.id == item.key } }
                .filter { comment -> comment.avatarUrl?.let(::isProfileVideoUrl) == true }
                .take(2)
                .map { it.id }
                .toSet()
        }
    }

    val reduceMotion = rememberMizukiReduceMotion()
    val closeInteraction = remember { MutableInteractionSource() }
    val sendInteraction = remember { MutableInteractionSource() }
    val rise = remember { Animatable(if (reduceMotion) 0f else 1f) }
    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            rise.snapTo(0f)
        } else {
            rise.animateTo(0f, tween(durationMillis = MizukiOpenUiMotion.CardRiseMs, easing = MizukiOpenUiMotion.DecelEasing))
        }
    }

    // A posted comment is prepended, so pull it into view.
    LaunchedEffect(state.comments.firstOrNull()?.id) {
        if (state.comments.isNotEmpty()) listState.animateScrollToItem(0)
    }

    // Keep the draft when the post is rejected (e.g. a link from a non-staff account).
    LaunchedEffect(state.lastPostedId) {
        if (state.lastPostedId != null) {
            draft = ""
            replyTo = null
            imageUrl = null
        }
    }

    val density = LocalDensity.current
    val imePx = WindowInsets.ime.getBottom(density)
    val lift = with(density) { imePx.toDp() }

    BoxWithConstraints(Modifier.fillMaxSize().padding(bottom = lift)) {
        val sideSheet = maxWidth >= 720.dp
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.48f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
        )

        Column(
            Modifier
                .align(if (sideSheet) Alignment.CenterEnd else Alignment.BottomCenter)
                .then(
                    if (sideSheet) {
                        Modifier
                            .padding(end = 16.dp, top = 16.dp, bottom = 16.dp)
                            .width(384.dp)
                            .fillMaxHeight()
                            .squircleBackground(color = AppColors.surface, cornerRadius = 26.dp)
                            .squircleClip(cornerRadius = 26.dp)
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.88f)
                            .squircleBackground(color = AppColors.surface, cornerRadius = 26.dp)
                            .squircleClip(cornerRadius = 26.dp)
                    },
                )
                .graphicsLayer {
                    if (sideSheet) translationX = rise.value * size.width
                    else translationY = rise.value * size.height
                }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) awaitPointerEvent()
                    }
                },
        ) {
            if (!sideSheet) {
                Box(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.3f)),
                    )
                }
            }

            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "Comments",
                        color = AppColors.text,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp,
                    )
                    if (state.commentCount > 0) {
                        Text(
                            state.commentCount.toString(),
                            color = AppColors.textMuted,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .squircleClip(cornerRadius = 999.dp)
                                .background(AppColors.surfaceVariant)
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
                Box(
                    Modifier
                        .size(44.dp)
                        .mizukiPressFeedback(closeInteraction, reduceMotion = reduceMotion)
                        .clip(CircleShape)
                        .background(AppColors.surfaceVariant)
                        .hoverable(closeInteraction)
                        .tvFocusableClick(
                            shape = CircleShape,
                            interactionSource = closeInteraction,
                            onClick = onDismiss,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Lucide.X, "Close comments", tint = AppColors.textMuted, modifier = Modifier.size(16.dp))
                }
            }

            when {
                state.loading -> Box(
                    Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(26.dp))
                }

                state.comments.isEmpty() -> Column(
                    Modifier.fillMaxWidth().weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                ) {
                    Text(
                        if (state.error != null) "Couldn't load comments" else "No comments yet",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(
                        state.error ?: "Be the first to say something.",
                        color = Muted,
                        fontSize = 13.sp,
                    )
                }

                else -> LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp),
                ) {
                    val byId = state.comments.associateBy { it.id }
                    val replies = state.comments
                        .filter { !it.parentId.isNullOrBlank() && byId.containsKey(it.parentId) }
                        .groupBy { it.parentId }
                    val roots = state.comments.filter { it.parentId.isNullOrBlank() || !byId.containsKey(it.parentId) }
                    val thread = buildList {
                        for (root in roots) {
                            add(root to false)
                            replies[root.id].orEmpty().sortedBy { it.createdAt }.forEach { add(it to true) }
                        }
                    }
                    itemsIndexed(thread, key = { _, pair -> pair.first.id }) { index, (comment, indented) ->
                        ReelCommentRow(
                            comment = comment,
                            indented = indented,
                            index = index,
                            reduceMotion = reduceMotion,
                            playAvatarVideo = comment.id in playingVideoIds,
                            onDelete = onDelete,
                            onLike = onLike,
                            onReply = { replyTo = it },
                        )
                    }
                    item(key = "more") {
                        if (state.nextCursor != null) {
                            LaunchedEffect(state.nextCursor) { onLoadMore() }
                            Box(
                                Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(
                                    color = Muted,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        } else {
                            Spacer(Modifier.size(8.dp))
                        }
                    }
                }
            }

            if (state.error != null && state.comments.isNotEmpty()) {
                Text(
                    state.error,
                    color = Color(0xFFFF6B81),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                )
            }

            val send = {
                val text = draft.trim()
                if (!state.submitting && (text.isNotEmpty() || imageUrl != null)) {
                    onSubmit(ReelCommentDraft(content = text, parentId = replyTo?.id, imageUrl = imageUrl))
                }
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .then(if (imePx == 0) Modifier.navigationBarsPadding() else Modifier)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                replyTo?.let { target ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Replying to ${target.displayName ?: target.username ?: "user"}",
                            color = Muted,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Box(
                            Modifier
                                .size(44.dp)
                                .tvFocusableClick(shape = CircleShape, onClick = { replyTo = null }),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Lucide.X, "Cancel reply", tint = AppColors.textMuted, modifier = Modifier.size(15.dp))
                        }
                    }
                }
                imageUrl?.let { url ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(model = url, contentDescription = "Attached image", modifier = Modifier.size(42.dp).squircleClip(cornerRadius = 10.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Image attached", color = AppColors.textMuted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Box(
                            Modifier
                                .size(44.dp)
                                .tvFocusableClick(shape = CircleShape, onClick = { imageUrl = null }),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Lucide.X, "Remove image", tint = AppColors.textMuted, modifier = Modifier.size(15.dp))
                        }
                    }
                }
                imageError?.let { Text(it, color = Color(0xFFFF6B81), fontSize = 12.sp) }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        Modifier
                            .size(44.dp)
                            .tvFocusableClick(
                                shape = CircleShape,
                                onClick = { onLoadStickers(); showStickers = true },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Lucide.Smile, "Stickers", tint = AppColors.textMuted, modifier = Modifier.size(19.dp))
                    }
                    Box(
                        Modifier
                            .size(44.dp)
                            .tvFocusableClick(shape = CircleShape, onClick = pickImage),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Lucide.Image, "Image", tint = AppColors.textMuted, modifier = Modifier.size(19.dp))
                    }
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it.take(1000) },
                        placeholder = { Text("Add a comment…", color = AppColors.textDim, fontSize = 13.5.sp) },
                        textStyle = TextStyle(color = AppColors.text, fontSize = 13.5.sp),
                        singleLine = true,
                        shape = MizukiSquircleShape(999.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { send() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = AppColors.surfaceVariant,
                            unfocusedContainerColor = AppColors.surfaceVariant,
                            focusedBorderColor = AppColors.text.copy(alpha = 0.24f),
                            unfocusedBorderColor = Color.Transparent,
                            cursorColor = AppColors.accent,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    val sendBg by animateColorAsState(
                        targetValue = if (state.submitting) AppColors.surfaceVariant else AppColors.accent,
                        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                        label = "reelCommentSendBg",
                    )
                    Box(
                        Modifier
                            .size(44.dp)
                            .mizukiPressFeedback(sendInteraction, reduceMotion = reduceMotion)
                            .clip(CircleShape)
                            .background(sendBg)
                            .hoverable(sendInteraction)
                            .tvFocusableClick(
                                enabled = !state.submitting,
                                shape = CircleShape,
                                interactionSource = sendInteraction,
                                onClick = send,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (state.submitting) {
                            CircularProgressIndicator(color = AppColors.text, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        } else {
                            Icon(Lucide.Send, "Send", tint = AppColors.onAccent, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }
            if (showStickers) {
                StickerPickerDialog(
                    stickers = state.stickers,
                    isLoading = state.stickersLoading,
                    error = state.stickerError,
                    coins = state.stickerCoins,
                    isPremium = state.isPremium,
                    onRefresh = onLoadStickers,
                    onDismiss = { showStickers = false },
                    onSelect = { sticker ->
                        showStickers = false
                        onSubmit(
                            ReelCommentDraft(
                                content = draft.trim(),
                                parentId = replyTo?.id,
                                stickerId = sticker.id,
                                imageUrl = imageUrl,
                            ),
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun ReelCommentRow(
    comment: ReelComment,
    indented: Boolean,
    index: Int,
    reduceMotion: Boolean,
    playAvatarVideo: Boolean,
    onDelete: (String) -> Unit,
    onLike: (String) -> Unit,
    onReply: (ReelComment) -> Unit,
) {
    val name = comment.displayName?.takeIf { it.isNotBlank() }
        ?: comment.username?.takeIf { it.isNotBlank() }
        ?: "user"
    val likeInteraction = remember { MutableInteractionSource() }
    val likeTint by animateColorAsState(
        targetValue = if (comment.liked) Color(0xFFFF4D6A) else AppColors.textMuted,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "reelCommentLikeTint",
    )
    Row(
        Modifier
            .fillMaxWidth()
            .mizukiCardEntrance(index = index.coerceAtMost(8), key = comment.id, riseDistance = 6.dp, reduceMotion = reduceMotion)
            .padding(start = if (indented) 52.dp else 16.dp, end = 16.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.Top,
    ) {
        ChatDecoratedAvatar(
            avatarUrl = comment.avatarUrl,
            frameUrl = resolveProfileMediaUrl(comment.frameUrl),
            outerFrameUrl = resolveProfileMediaUrl(comment.outerUrl),
            avatarSize = 34.dp,
            contentDescription = name,
            animateFrames = true,
            playVideo = playAvatarVideo,
        )
        Column(Modifier.weight(1f).padding(start = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    name,
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(0.7f, fill = false),
                )
                Spacer(Modifier.width(6.dp))
                Text(timeAgo(comment.createdAt), color = Muted, fontSize = 11.sp)
            }
            comment.replyTo?.let { reply ->
                Text(
                    "Reply to ${reply.username ?: "user"}: ${reply.content.ifBlank { "Sticker" }}",
                    color = Muted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.size(2.dp))
            if (comment.content.isNotBlank()) {
                Text(
                    linkedCommentText(comment.content),
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 13.5.sp,
                    lineHeight = 18.sp,
                )
            }
            comment.sticker?.let { sticker ->
                val animated = sticker.mediaType.equals("webm", ignoreCase = true) ||
                    sticker.mediaType.equals("apng", ignoreCase = true) ||
                    sticker.mediaType.equals("gif", ignoreCase = true) ||
                    sticker.mediaType.equals("webp", ignoreCase = true)
                StickerInline(sticker, playAnimation = animated || sticker.thumbnailUrl.isNullOrBlank())
            }
            comment.imageUrl?.takeIf { it.isNotBlank() }?.let { url ->
                AsyncImage(
                    model = url,
                    contentDescription = "Comment image",
                    modifier = Modifier.padding(top = 6.dp).size(160.dp).squircleClip(cornerRadius = 14.dp),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                Icon(
                    Lucide.Heart,
                    "Like",
                    tint = likeTint,
                    modifier = Modifier
                        .size(44.dp)
                        .mizukiPressFeedback(likeInteraction, pressedScale = 0.88f, hoveredScale = 1.08f, reduceMotion = reduceMotion)
                        .hoverable(likeInteraction)
                        .tvFocusableClick(
                            shape = CircleShape,
                            interactionSource = likeInteraction,
                            onClick = { onLike(comment.id) },
                        )
                        .padding(14.dp),
                )
                if (comment.likeCount > 0) {
                    Text(
                        comment.likeCount.toString(),
                        color = AppColors.textMuted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
                Text(
                    "Reply",
                    color = AppColors.textMuted,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .tvFocusableClick(
                            shape = MizukiSquircleShape(12.dp),
                            onClick = { onReply(comment) },
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                )
            }
        }
        if (comment.isMine) {
            Box(
                Modifier
                    .size(44.dp)
                    .tvFocusableClick(shape = CircleShape, onClick = { onDelete(comment.id) }),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Lucide.Trash2,
                    "Delete comment",
                    tint = AppColors.textMuted,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}

private val LinkBlue = Color(0xFF6CB8FF)

/**
 * Detects the same shapes the server accepts as links (scheme, www., or a bare
 * domain with a known TLD). Only staff comments can contain them, so every match
 * here is safe to open in the browser.
 */
private fun linkedCommentText(text: String): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        val link = LinkDetection.matchAt(text, i)
        if (link != null) {
            withLink(
                LinkAnnotation.Url(
                    link.url,
                    TextLinkStyles(style = SpanStyle(color = LinkBlue, textDecoration = TextDecoration.Underline)),
                ),
            ) {
                append(link.shown)
            }
            i += link.shown.length
        } else {
            append(text[i])
            i++
        }
    }
}

private fun timeAgo(iso: String): String = runCatching {
    val minutes = (Clock.System.now() - Instant.parse(iso)).inWholeMinutes
    when {
        minutes < 1 -> "now"
        minutes < 60 -> "${minutes}m"
        minutes < 1_440 -> "${minutes / 60}h"
        minutes < 10_080 -> "${minutes / 1_440}d"
        else -> "${minutes / 10_080}w"
    }
}.getOrDefault("")
