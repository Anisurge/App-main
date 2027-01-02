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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Download
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Palette
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.SearchX
import com.composables.icons.lucide.Server
import com.composables.icons.lucide.Settings
import com.composables.icons.lucide.X
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.ui.safeClearFocus
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
internal fun SettingsSearchHighlight(
    entry: SettingsSearchEntry,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dismissInteraction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .squircleBackground(color = AppColors.accent.copy(alpha = 0.16f), cornerRadius = 14.dp)
            .squircleClip(cornerRadius = 14.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Lucide.Search, contentDescription = null, tint = AppColors.accent, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(entry.title, color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text("Opened in ${entry.category}", color = AppColors.textMuted, fontSize = 11.sp)
        }
        Box(
            modifier = Modifier
                .size(44.dp)
                .settingsPressFeedback(dismissInteraction, pressedScale = 0.92f, hoveredScale = 1.06f)
                .clip(CircleShape)
                .background(AppColors.surfaceVariant.copy(alpha = 0.7f))
                .hoverable(dismissInteraction)
                .clickable(
                    interactionSource = dismissInteraction,
                    indication = null,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Lucide.X, contentDescription = "Dismiss", tint = AppColors.textMuted, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
internal fun SettingsSearchDialog(
    onDismiss: () -> Unit,
    onSelect: (SettingsSearchEntry) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val results = remember(query) { searchSettings(query) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val reduceMotion = rememberSettingsReduceMotion()

    val categoryColor: (String) -> Color = { cat ->
        when {
            cat.contains("Player", ignoreCase = true)     -> Color(0xFF3B82F6)
            cat.contains("Appearance", ignoreCase = true) -> Color(0xFF8B5CF6)
            cat.contains("Download", ignoreCase = true)   -> Color(0xFF10B981)
            cat.contains("Server", ignoreCase = true)     -> Color(0xFFF59E0B)
            cat.contains("Profile", ignoreCase = true)    -> Color(0xFFEC4899)
            cat.contains("Backup", ignoreCase = true)     -> Color(0xFF06B6D4)
            cat.contains("Security", ignoreCase = true)   -> Color(0xFFEF4444)
            cat.contains("Discord", ignoreCase = true)    -> Color(0xFF5865F2)
            else                                           -> AppColors.accent
        }
    }

    Dialog(
        onDismissRequest = { focusManager.safeClearFocus(force = true); onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .settingsCardEntrance(0)
                    .squircleBackground(color = AppColors.surface, cornerRadius = MizukiShape.SheetRadius)
                    .squircleClip(cornerRadius = MizukiShape.SheetRadius)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 999.dp)
                        .squircleClip(cornerRadius = 999.dp)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        Lucide.Search,
                        contentDescription = null,
                        tint = AppColors.accent,
                        modifier = Modifier.size(20.dp),
                    )
                    Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                "Search settings…",
                                color = AppColors.textMuted,
                                fontSize = 16.sp,
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                            textStyle = TextStyle(
                                color = AppColors.text,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            singleLine = true,
                            cursorBrush = SolidColor(AppColors.accent),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        )
                    }
                    if (query.isNotEmpty()) {
                        val clearInteraction = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .settingsPressFeedback(clearInteraction, pressedScale = 0.92f, hoveredScale = 1.05f)
                                .clip(CircleShape)
                                .background(AppColors.text.copy(alpha = 0.12f))
                                .hoverable(clearInteraction)
                                .clickable(
                                    interactionSource = clearInteraction,
                                    indication = null,
                                    onClick = { query = "" },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Lucide.X,
                                contentDescription = "Clear",
                                tint = AppColors.textMuted,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    } else {
                        val escInteraction = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .settingsPressFeedback(escInteraction, pressedScale = 0.94f, hoveredScale = 1.03f)
                                .squircleBackground(color = AppColors.text.copy(alpha = 0.08f), cornerRadius = 8.dp)
                                .squircleClip(cornerRadius = 8.dp)
                                .hoverable(escInteraction)
                                .clickable(
                                    interactionSource = escInteraction,
                                    indication = null,
                                    onClick = {
                                        focusManager.safeClearFocus(force = true)
                                        onDismiss()
                                    },
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Text("Esc", color = AppColors.textMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (query.isBlank()) {
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val twoCol = maxWidth >= 480.dp
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "QUICK ACCESS",
                            color = AppColors.textMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
                        )
                        val shortcuts = listOf(
                            "player" to Lucide.Play,
                            "appearance" to Lucide.Palette,
                            "downloads" to Lucide.Download,
                            "servers" to Lucide.Server,
                        )
                        shortcuts.chunked(if (twoCol) 2 else 1).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                            rowItems.forEach { (kw, icon) ->
                            val col = categoryColor(kw)
                            val rowInteraction = remember { MutableInteractionSource() }
                            val hovered by rowInteraction.collectIsHoveredAsState()
                            val rowBg by animateColorAsState(
                                targetValue = if (hovered) AppColors.surfaceVariant else Color.Transparent,
                                animationSpec = SettingsMotion.colorSpec(reduceMotion),
                                label = "searchQuickAccessBg",
                            )
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 44.dp)
                                    .settingsPressFeedback(rowInteraction, pressedScale = 0.985f, hoveredScale = 1.008f)
                                    .squircleBackground(color = rowBg, cornerRadius = 12.dp)
                                    .squircleClip(cornerRadius = 12.dp)
                                    .hoverable(rowInteraction)
                                    .clickable(
                                        interactionSource = rowInteraction,
                                        indication = null,
                                        onClick = { query = kw },
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .squircleBackground(color = col.copy(alpha = 0.16f), cornerRadius = 10.dp)
                                        .squircleClip(cornerRadius = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(icon, contentDescription = null, tint = col, modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    kw.replaceFirstChar { it.uppercase() },
                                    color = AppColors.text,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Spacer(Modifier.weight(1f))
                                Icon(
                                    Lucide.ChevronRight,
                                    contentDescription = null,
                                    tint = AppColors.textMuted,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            }
                            if (twoCol && rowItems.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                    }
                } else if (results.isEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Lucide.SearchX,
                            contentDescription = null,
                            tint = AppColors.textMuted,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("No matching settings for \"$query\"", color = AppColors.textMuted, fontSize = 13.sp)
                    }
                } else {
                    Column(
                        modifier = Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            "${results.size} RESULT${if (results.size != 1) "S" else ""}",
                            color = AppColors.textMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
                        )
                        results.forEach { entry ->
                            val col = categoryColor(entry.category)
                            val rowInteraction = remember { MutableInteractionSource() }
                            val hovered by rowInteraction.collectIsHoveredAsState()
                            val rowBg by animateColorAsState(
                                targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surfaceVariant.copy(alpha = 0.62f),
                                animationSpec = SettingsMotion.colorSpec(reduceMotion),
                                label = "searchResultBg",
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .settingsPressFeedback(rowInteraction, pressedScale = 0.985f, hoveredScale = 1.008f)
                                    .squircleBackground(color = rowBg, cornerRadius = 14.dp)
                                    .squircleClip(cornerRadius = 14.dp)
                                    .hoverable(rowInteraction)
                                    .clickable(
                                        interactionSource = rowInteraction,
                                        indication = null,
                                        onClick = { onSelect(entry) },
                                    )
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .squircleBackground(color = col.copy(alpha = 0.16f), cornerRadius = 10.dp)
                                        .squircleClip(cornerRadius = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Lucide.Settings,
                                        contentDescription = null,
                                        tint = col,
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        entry.title,
                                        color = AppColors.text,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        entry.category,
                                        color = col,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(top = 1.dp),
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .squircleBackground(color = col.copy(alpha = 0.14f), cornerRadius = 8.dp)
                                        .squircleClip(cornerRadius = 8.dp)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Text("Go →", color = col, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        delay(100)
        try { focusRequester.requestFocus() } catch (_: Exception) {}
    }
}
