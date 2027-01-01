package com.r3ap3redit.anisurgex.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.CircleCheck
import com.composables.icons.lucide.Clock
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Pause
import com.composables.icons.lucide.Play
import com.composables.icons.lucide.Trash2
import com.composables.icons.lucide.X
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.r3ap3redit.anisurgex.platform.isAndroidTvPlatform
import com.r3ap3redit.anisurgex.theme.AppColors
import kotlinx.coroutines.delay

data class WatchlistOption(
    val label: String,
    val icon: ImageVector,
    val display: String = label.lowercase().replaceFirstChar { it.uppercase() },
)

val WATCHLIST_OPTIONS = listOf(
    WatchlistOption("WATCHING", Lucide.Play, "Watching"),
    WatchlistOption("PLANNING", Lucide.Clock, "Planning"),
    WatchlistOption("COMPLETED", Lucide.CircleCheck, "Completed"),
    WatchlistOption("PAUSED", Lucide.Pause, "Paused"),
    WatchlistOption("DROPPED", Lucide.X, "Dropped"),
    WatchlistOption("Remove", Lucide.Trash2, "Remove from list"),
)

/**
 * Centered “Add to list” dialog for TV + phone.
 * Fixed width card, clear rows, no crushed layout / broken hint wrapping.
 */
@Composable
fun WatchlistBottomSheet(
    currentFolder: String?,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val firstFocus = remember { FocusRequester() }
    val isTv = isAndroidTvPlatform

    LaunchedEffect(Unit) {
        delay(if (isTv) 140 else 60)
        runCatching { firstFocus.requestFocus() }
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
                .background(Color.Black.copy(alpha = 0.75f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .width(if (isTv) 480.dp else 360.dp)
                    .wrapContentHeight()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .squircleBackground(color = AppColors.surface, cornerRadius = 24.dp)
                    .squircleClip(cornerRadius = 24.dp)
                    .clickable(enabled = false, onClick = {})
                    .padding(horizontal = 24.dp, vertical = 24.dp),
            ) {
                Text(
                    "Add to list",
                    color = AppColors.text,
                    fontSize = if (isTv) 24.sp else 20.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (isTv) "Move with remote  ·  OK to confirm"
                    else "Choose a status for this anime",
                    color = AppColors.textMuted,
                    fontSize = 13.sp,
                    maxLines = 1,
                )
                Spacer(Modifier.height(18.dp))

                WATCHLIST_OPTIONS.forEachIndexed { index, option ->
                    val isSelected = option.label.equals(currentFolder, ignoreCase = true)
                    val isRemove = option.label == "Remove"
                    val shape = MizukiSquircleShape(14.dp)
                    val reduceMotion = rememberMizukiReduceMotion()
                    val rowInteraction = remember(option.label) { MutableInteractionSource() }
                    val rowBg by animateColorAsState(
                        targetValue = if (isSelected) AppColors.text.copy(alpha = 0.14f)
                        else AppColors.text.copy(alpha = 0.05f),
                        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                        label = "watchlistRowBg",
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isTv) 56.dp else 50.dp)
                            .padding(vertical = 3.dp)
                            .mizukiPressFeedback(rowInteraction, pressedScale = 0.98f, hoveredScale = 1.01f, reduceMotion = reduceMotion)
                            .squircleBackground(color = rowBg, cornerRadius = 14.dp)
                            .squircleClip(cornerRadius = 14.dp)
                            .hoverable(rowInteraction)
                            .then(
                                if (isTv) {
                                    Modifier.tvFocusableClick(
                                        shape = shape,
                                        focusRequester = if (index == 0) firstFocus else null,
                                        interactionSource = rowInteraction,
                                        scaleOnFocus = 1.03f,
                                        onClick = { onSelect(option.label) },
                                    )
                                } else {
                                    Modifier.clickable(
                                        interactionSource = rowInteraction,
                                        indication = null,
                                        onClick = { onSelect(option.label) },
                                    )
                                }
                            )
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .squircleBackground(
                                    color = if (isRemove) AppColors.error.copy(alpha = 0.14f)
                                    else AppColors.text.copy(alpha = 0.10f),
                                    cornerRadius = 10.dp,
                                )
                                .squircleClip(cornerRadius = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                option.icon,
                                contentDescription = null,
                                tint = if (isRemove) AppColors.error else AppColors.text,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            option.display,
                            color = if (isRemove) AppColors.error else AppColors.text,
                            fontSize = if (isTv) 16.sp else 15.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        if (isSelected) {
                            Icon(
                                Lucide.Check,
                                contentDescription = null,
                                tint = AppColors.text,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AudioLangPickerDialog(
    episodeLabel: String? = null,
    onSelectSub: (savePreference: Boolean) -> Unit,
    onSelectDub: (savePreference: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val isTv = isAndroidTvPlatform
    val subFocus = remember { FocusRequester() }
    val dubFocus = remember { FocusRequester() }
    // Off by default — only skip future Sub/Dub prompts when the user opts in.
    var savePreference by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(if (isTv) 140 else 60)
        runCatching { subFocus.requestFocus() }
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
                .background(Color.Black.copy(alpha = 0.78f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .width(if (isTv) 560.dp else 380.dp)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .squircleBackground(color = AppColors.surface, cornerRadius = 24.dp)
                    .squircleClip(cornerRadius = 24.dp)
                    .clickable(enabled = false, onClick = {})
                    .padding(horizontal = 28.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "Watch now",
                    color = AppColors.text,
                    fontSize = if (isTv) 26.sp else 22.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    episodeLabel?.let { "Episode $it  ·  pick audio" } ?: "Pick Sub or Dub",
                    color = AppColors.text.copy(alpha = 0.45f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    AudioLangCard(
                        title = "Sub",
                        subtitle = "Japanese + captions",
                        accent = Color(0xFFFFD60A),
                        focusRequester = subFocus,
                        focusProps = { right = dubFocus },
                        isTv = isTv,
                        onClick = { onSelectSub(savePreference) },
                        modifier = Modifier.weight(1f).height(if (isTv) 140.dp else 120.dp),
                    )
                    AudioLangCard(
                        title = "Dub",
                        subtitle = "English audio",
                        accent = Color(0xFF64D2FF),
                        focusRequester = dubFocus,
                        focusProps = { left = subFocus },
                        isTv = isTv,
                        onClick = { onSelectDub(savePreference) },
                        modifier = Modifier.weight(1f).height(if (isTv) 140.dp else 120.dp),
                    )
                }

                Spacer(Modifier.height(20.dp))
                val rememberInteraction = remember { MutableInteractionSource() }
                val rememberReduceMotion = rememberMizukiReduceMotion()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp)
                        .mizukiPressFeedback(rememberInteraction, pressedScale = 0.98f, hoveredScale = 1.01f, reduceMotion = rememberReduceMotion)
                        .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 14.dp)
                        .squircleClip(cornerRadius = 14.dp)
                        .hoverable(rememberInteraction)
                        .then(
                            if (isTv) {
                                Modifier.tvFocusableClick(
                                    shape = MizukiSquircleShape(14.dp),
                                    interactionSource = rememberInteraction,
                                    onClick = { savePreference = !savePreference },
                                )
                            } else {
                                Modifier.clickable(interactionSource = rememberInteraction, indication = null) { savePreference = !savePreference }
                            },
                        )
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                ) {
                    Checkbox(
                        checked = savePreference,
                        onCheckedChange = { savePreference = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = AppColors.accent,
                            uncheckedColor = AppColors.text.copy(alpha = 0.35f),
                            checkmarkColor = AppColors.onAccent,
                        ),
                    )
                    Spacer(Modifier.width(4.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Remember my choice",
                            color = AppColors.text.copy(alpha = 0.9f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            "Skip this prompt next time · change in Settings → Preferences",
                            color = AppColors.text.copy(alpha = 0.4f),
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioLangCard(
    title: String,
    subtitle: String,
    accent: Color,
    focusRequester: FocusRequester,
    focusProps: (androidx.compose.ui.focus.FocusProperties.() -> Unit)?,
    isTv: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = MizukiSquircleShape(16.dp)
    val cardInteraction = remember { MutableInteractionSource() }
    val cardReduceMotion = rememberMizukiReduceMotion()
    Column(
        modifier = modifier
            .mizukiPressFeedback(cardInteraction, pressedScale = 0.97f, hoveredScale = 1.02f, reduceMotion = cardReduceMotion)
            .squircleBackground(color = AppColors.text.copy(alpha = 0.07f), cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .hoverable(cardInteraction)
            .then(
                if (isTv) {
                    Modifier.tvFocusableClick(
                        shape = shape,
                        focusRequester = focusRequester,
                        focusProps = focusProps,
                        interactionSource = cardInteraction,
                        scaleOnFocus = 1.04f,
                        focusColor = accent,
                        onClick = onClick,
                    )
                } else {
                    Modifier.clickable(interactionSource = cardInteraction, indication = null, onClick = onClick)
                }
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            title,
            color = AppColors.text,
            fontWeight = FontWeight.Bold,
            fontSize = if (isTv) 24.sp else 20.sp,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            subtitle,
            color = AppColors.text.copy(alpha = 0.45f),
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
        )
    }
}
