package com.r3ap3redit.anisurgex.screens.reels

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.EmojiEmotions
import kotlinx.coroutines.launch
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import com.r3ap3redit.anisurgex.screens.watch.LocalMizukiHazeState
import com.r3ap3redit.anisurgex.ui.liquidGlassSurface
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

    val rise = remember { Animatable(1f) }
    LaunchedEffect(Unit) { rise.animateTo(0f, tween(durationMillis = 280, easing = FastOutSlowInEasing)) }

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
        val sideSheet = maxWidth >= 900.dp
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

        val sheetShape = if (sideSheet) {
            RoundedCornerShape(24.dp)
        } else {
            RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        }
        Column(
            Modifier
                .align(if (sideSheet) Alignment.CenterEnd else Alignment.BottomCenter)
                .then(
                    if (sideSheet) {
                        Modifier
                            .padding(end = 16.dp, top = 16.dp, bottom = 16.dp)
                            .width(380.dp)
                            .fillMaxHeight()
                    } else {
                        Modifier.fillMaxWidth().fillMaxHeight(0.88f)
                    },
                )
                .graphicsLayer {
                    if (sideSheet) translationX = rise.value * size.width
                    else translationY = rise.value * size.height
                }
                .shadow(28.dp, sheetShape, clip = false)
                .liquidGlassSurface(
                    shape = sheetShape,
                    hazeState = LocalMizukiHazeState.current,
                    fillAlpha = 0.90f,
                    specularAlpha = 0.14f,
                    blurRadius = 32.dp,
                )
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
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (state.commentCount > 0) "Comments · ${state.commentCount}" else "Comments",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.2).sp,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.Close, "Close comments", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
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
                    items(thread, key = { it.first.id }) { (comment, indented) ->
                        ReelCommentRow(
                            comment = comment,
                            indented = indented,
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
                        IconButton(onClick = { replyTo = null }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Filled.Close, "Cancel reply", tint = Muted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                imageUrl?.let { url ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(model = url, contentDescription = "Attached image", modifier = Modifier.size(42.dp).clip(RoundedCornerShape(8.dp)))
                        Spacer(Modifier.width(8.dp))
                        Text("Image attached", color = Muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { imageUrl = null }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Filled.Close, "Remove image", tint = Muted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                imageError?.let { Text(it, color = Color(0xFFFF6B81), fontSize = 12.sp) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onLoadStickers(); showStickers = true }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Outlined.EmojiEmotions, "Stickers", tint = Color.White)
                    }
                    IconButton(onClick = pickImage, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Filled.Image, "Image", tint = Color.White)
                    }
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it.take(1000) },
                        placeholder = { Text("Add a comment…", color = Muted, fontSize = 14.sp) },
                        textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                        singleLine = true,
                        shape = RoundedCornerShape(22.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { send() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.White.copy(alpha = 0.35f),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                            cursorColor = Color.White,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (state.submitting) Color.White.copy(alpha = 0.2f) else Color.White)
                            .clickable(enabled = !state.submitting, onClick = send),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (state.submitting) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = Color.Black, modifier = Modifier.size(19.dp))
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
    playAvatarVideo: Boolean,
    onDelete: (String) -> Unit,
    onLike: (String) -> Unit,
    onReply: (ReelComment) -> Unit,
) {
    val name = comment.displayName?.takeIf { it.isNotBlank() }
        ?: comment.username?.takeIf { it.isNotBlank() }
        ?: "user"
    Row(
        Modifier.fillMaxWidth().padding(start = if (indented) 52.dp else 16.dp, end = 16.dp, top = 7.dp, bottom = 7.dp),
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
                    modifier = Modifier.padding(top = 6.dp).size(160.dp).clip(RoundedCornerShape(12.dp)),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                Icon(
                    if (comment.liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    "Like",
                    tint = if (comment.liked) Color(0xFFFF4D6A) else Muted,
                    modifier = Modifier.size(16.dp).clickable { onLike(comment.id) },
                )
                if (comment.likeCount > 0) {
                    Text(
                        comment.likeCount.toString(),
                        color = Muted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
                Text(
                    "Reply",
                    color = Muted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(start = 14.dp).clickable { onReply(comment) },
                )
            }
        }
        if (comment.isMine) {
            IconButton(onClick = { onDelete(comment.id) }, modifier = Modifier.size(28.dp)) {
                Icon(
                    Icons.Filled.Delete,
                    "Delete comment",
                    tint = Muted,
                    modifier = Modifier.size(16.dp),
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
