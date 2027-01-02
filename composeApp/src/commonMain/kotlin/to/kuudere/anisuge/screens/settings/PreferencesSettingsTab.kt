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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import com.r3ap3redit.anisurgex.ui.DropdownMenu
import com.r3ap3redit.anisurgex.ui.DropdownMenuItem
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.ArrowRightToLine
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.CircleCheck
import com.composables.icons.lucide.CirclePlay
import com.composables.icons.lucide.Copy
import com.composables.icons.lucide.FastForward
import com.composables.icons.lucide.Folder
import com.composables.icons.lucide.Headphones
import com.composables.icons.lucide.History
import com.composables.icons.lucide.Languages
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.RotateCcw
import com.composables.icons.lucide.ShieldAlert
import com.composables.icons.lucide.SkipForward
import com.composables.icons.lucide.Type
import com.r3ap3redit.anisurgex.i18n.AppLocale
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.PlatformName
import com.r3ap3redit.anisurgex.platform.isAndroidPlatform
import com.r3ap3redit.anisurgex.platform.isDesktopPlatform
import com.r3ap3redit.anisurgex.player.ColorPreset
import com.r3ap3redit.anisurgex.player.PlayerEnhancementOptions
import com.r3ap3redit.anisurgex.player.PlayerEnhancementSettings
import com.r3ap3redit.anisurgex.player.PlayerUtilitySettings
import com.r3ap3redit.anisurgex.player.ShaderCost
import com.r3ap3redit.anisurgex.player.ShaderPreset
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.ConfirmDialog
import com.r3ap3redit.anisurgex.ui.MizukiShape
import com.r3ap3redit.anisurgex.utils.isDebugBuild
import com.r3ap3redit.anisurgex.utils.rememberDownloadDirectoryPicker
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PreferencesTab(
    uiState: SettingsUiState,
    onAutoPlayChange: (Boolean) -> Unit,
    onAutoNextChange: (Boolean) -> Unit,
    onSkipIntroChange: (Boolean) -> Unit,
    onSkipOutroChange: (Boolean) -> Unit,
    onIncludeHentaiChange: (Boolean) -> Unit,
    onDefaultLangChange: (Boolean) -> Unit,
    onRememberAudioLangChange: (Boolean) -> Unit = {},
    onSyncPercentageChange: (Int) -> Unit,
    onSubtitleSizeChange: (Int) -> Unit,
    onDownloadPathChange: (String) -> Unit,
    onAppLocaleChange: (AppLocale) -> Unit,
    onPlayerEnhancementsChange: (PlayerEnhancementSettings) -> Unit,
    onResetPlayerEnhancements: () -> Unit,
    onPlayerUtilitiesChange: (PlayerUtilitySettings) -> Unit,
    onSave: () -> Unit,
    onShareNowPlayingChange: (Boolean) -> Unit,
    onRotateNowPlayingKey: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val reduceMotion = rememberSettingsReduceMotion()
    val launchDirectoryPicker = rememberDownloadDirectoryPicker { path ->
        path?.let {
            com.r3ap3redit.anisurgex.platform.persistFolderPermission(path)
            onDownloadPathChange(path)
        }
    }

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val wide = maxWidth >= 720.dp
        val gap = 16.dp
        val cardMod = if (wide) Modifier.width((maxWidth - gap) / 2) else Modifier.fillMaxWidth()
        Column(modifier = Modifier.fillMaxWidth()) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(0.dp),
            maxItemsInEachRow = if (wide) 2 else 1,
        ) {
        SettingCard(
            title = strings.defaultAudioLanguage,
            description = strings.defaultAudioLanguageDescription,
            modifier = cardMod,
            entranceIndex = 0,
        ) {
            SettingsInlineRow(
                title = "Preferred Audio Track",
                caption = "Default audio language shown first when opening episodes",
                icon = Lucide.Headphones,
                iconColor = Color(0xFFA855F7),
            ) {
                SettingsSegmentControl(
                    options = listOf("sub" to "Sub", "dub" to "Dub"),
                    selectedKey = if (uiState.settings.defaultLang) "dub" else "sub",
                    onSelect = { key -> onDefaultLangChange(key == "dub") },
                    modifier = Modifier.width(172.dp),
                )
            }
            SettingsRowDivider()
            SettingsToggleRow(
                title = "Remember Sub/Dub choice",
                caption = "Skip the audio format prompt and play your preferred track directly",
                checked = uiState.rememberAudioLang,
                onCheckedChange = onRememberAudioLangChange,
                icon = Lucide.History,
                iconColor = Color(0xFF8B5CF6),
            )
        }

        SettingCard(
            title = strings.appLanguage,
            description = strings.appLanguageDescription,
            modifier = cardMod,
            entranceIndex = 1,
        ) {
            SettingsInlineRow(
                title = "Interface Language",
                caption = strings.systemDefaultEnglishFallback,
                icon = Lucide.Languages,
                iconColor = Color(0xFF10B981),
            ) {
                AppLanguageSelector(
                    selectedLocale = uiState.appLocale,
                    onLocaleSelected = onAppLocaleChange,
                    modifier = Modifier.widthIn(max = 280.dp),
                    showFallbackHint = false,
                )
            }
        }

        SettingCard(
            title = "Playback & Automation",
            description = "Auto-play, next episode, and skip ranges",
            modifier = cardMod,
            entranceIndex = 2,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                SettingsToggleRow(
                    title = strings.autoPlay,
                    caption = strings.autoPlayDescription,
                    checked = uiState.settings.autoPlay,
                    onCheckedChange = onAutoPlayChange,
                    icon = Lucide.CirclePlay,
                    iconColor = Color(0xFF3B82F6),
                )
                SettingsRowDivider()
                SettingsToggleRow(
                    title = strings.autoNext,
                    caption = strings.autoNextDescription,
                    checked = uiState.settings.autoNext,
                    onCheckedChange = onAutoNextChange,
                    icon = Lucide.SkipForward,
                    iconColor = Color(0xFF6366F1),
                )
                SettingsRowDivider()
                SettingsToggleRow(
                    title = strings.skipIntro,
                    caption = strings.skipIntroDescription,
                    checked = uiState.settings.skipIntro,
                    onCheckedChange = onSkipIntroChange,
                    icon = Lucide.FastForward,
                    iconColor = Color(0xFFF59E0B),
                )
                SettingsRowDivider()
                SettingsToggleRow(
                    title = strings.skipOutro,
                    caption = strings.skipOutroDescription,
                    checked = uiState.settings.skipOutro,
                    onCheckedChange = onSkipOutroChange,
                    icon = Lucide.ArrowRightToLine,
                    iconColor = Color(0xFFF97316),
                )
                SettingsRowDivider()
                SettingsToggleRow(
                    title = strings.includeHentai,
                    caption = strings.includeHentaiDescription,
                    checked = uiState.includeHentai,
                    onCheckedChange = onIncludeHentaiChange,
                    icon = Lucide.ShieldAlert,
                    iconColor = Color(0xFFEC4899),
                )
            }
        }

        SettingCard(
            title = strings.watchProgressSync,
            description = strings.watchProgressSyncDescription,
            modifier = cardMod,
            entranceIndex = 3,
        ) {
            Column(
                modifier = Modifier.padding(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SettingsInlineRow(
                    title = "Completion Threshold",
                    caption = "Episode is marked as watched when video reaches this threshold",
                    icon = Lucide.CircleCheck,
                    iconColor = Color(0xFF06B6D4),
                ) {
                    Box(
                        modifier = Modifier
                            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 10.dp)
                            .squircleClip(cornerRadius = 10.dp)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    ) {
                        Text(
                            "${uiState.settings.syncPercentage.toInt()}%",
                            color = AppColors.text,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                SkeuoSlider(
                    value = uiState.settings.syncPercentage.toFloat(),
                    onValueChange = { onSyncPercentageChange(kotlin.math.round(it).toInt()) },
                    valueRange = 50f..100f,
                    activeColor = AppColors.accent,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                )

                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "Presets",
                        color = AppColors.textMuted,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(70, 80, 85, 90, 95).forEach { preset ->
                            val active = uiState.settings.syncPercentage.toInt() == preset
                            SkeuoPresetChip(
                                label = "$preset%",
                                active = active,
                                activeColor = AppColors.accent,
                                onClick = { onSyncPercentageChange(preset) },
                            )
                        }
                    }
                }
            }
        }

        SettingCard(
            title = strings.subtitleSize,
            description = strings.subtitleSizeDescription,
            modifier = cardMod,
            entranceIndex = 4,
        ) {
            Column(
                modifier = Modifier.padding(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SettingsInlineRow(
                    title = "Caption Text Scale",
                    caption = "Adjust caption font scale for embedded and external subtitles",
                    icon = Lucide.Type,
                    iconColor = Color(0xFFA855F7),
                ) {
                    Box(
                        modifier = Modifier
                            .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 10.dp)
                            .squircleClip(cornerRadius = 10.dp)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    ) {
                        Text(
                            "${uiState.subtitleSize}%",
                            color = AppColors.text,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                SkeuoSlider(
                    value = uiState.subtitleSize.toFloat(),
                    onValueChange = { onSubtitleSizeChange(kotlin.math.round(it).toInt()) },
                    valueRange = 60f..200f,
                    activeColor = AppColors.accent,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                )

                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "Presets",
                        color = AppColors.textMuted,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(
                            80 to "80%",
                            100 to "100%",
                            120 to "120%",
                            140 to "140%",
                        ).forEach { (size, label) ->
                            val active = uiState.subtitleSize == size
                            SkeuoPresetChip(
                                label = label,
                                active = active,
                                activeColor = AppColors.accent,
                                onClick = { onSubtitleSizeChange(size) },
                            )
                        }
                    }
                }
            }
        }

        SettingCard(
            title = "External player",
            description = "Choose an installed player for this device",
            modifier = cardMod,
            entranceIndex = 5,
        ) {
            ExternalPlayerPreferences()
        }

        if (isAndroidPlatform || isDesktopPlatform) {
            SettingCard(
                title = "Player enhancements",
                description = "Global defaults for Anime4K, color, and mpv rendering. Player changes remain session-only.",
                modifier = cardMod,
                entranceIndex = 6,
            ) {
                GlobalEnhancementSettings(
                    settings = uiState.playerEnhancements,
                    onChange = onPlayerEnhancementsChange,
                    onReset = onResetPlayerEnhancements,
                )
            }

            SettingCard(
                title = "Player utilities",
                description = "Global subtitle styling, sync, and double-tap seek defaults.",
                modifier = cardMod,
                entranceIndex = 6,
            ) {
                GlobalPlayerUtilitySettings(
                    settings = uiState.playerUtilities,
                    onChange = onPlayerUtilitiesChange,
                )
            }
        }

        SettingCard(
            title = strings.downloadPath,
            description = strings.downloadPathDescription,
            modifier = cardMod,
            entranceIndex = 6,
        ) {
            val fixedAndroidDownloadPath = PlatformName == "Android"
            val isPathValid = remember(uiState.downloadPath) {
                if (fixedAndroidDownloadPath || uiState.downloadPath.isBlank()) true
                else com.r3ap3redit.anisurgex.platform.isFolderWritable(uiState.downloadPath)
            }

            SettingsInlineRow(
                title = "Download Location",
                caption = if (fixedAndroidDownloadPath) {
                    "Downloads/Mizuki"
                } else if (isPathValid) {
                    com.r3ap3redit.anisurgex.platform.formatDisplayPath(uiState.downloadPath)
                } else {
                    strings.locationUnavailable
                },
                icon = Lucide.Folder,
                iconColor = Color(0xFF10B981),
            ) {
                if (!fixedAndroidDownloadPath) {
                    val folderInter = remember { MutableInteractionSource() }
                    val folderHovered by folderInter.collectIsHoveredAsState()
                    val folderBg by animateColorAsState(
                        targetValue = if (folderHovered) AppColors.accent.copy(alpha = 0.22f) else AppColors.accent.copy(alpha = 0.14f),
                        animationSpec = SettingsMotion.colorSpec(reduceMotion),
                        label = "folderBtnBg",
                    )
                    Row(
                        modifier = Modifier
                            .settingsPressFeedback(folderInter, 0.95f, 1.02f)
                            .squircleBackground(color = folderBg, cornerRadius = MizukiShape.ControlRadius)
                            .squircleClip(cornerRadius = MizukiShape.ControlRadius)
                            .hoverable(folderInter)
                            .clickable(interactionSource = folderInter, indication = null) { launchDirectoryPicker() }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Lucide.Folder, contentDescription = null, tint = AppColors.accent, modifier = Modifier.size(16.dp))
                        Text(
                            "Change folder",
                            color = AppColors.accent,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        if (isDebugBuild()) {
            Spacer(modifier = Modifier.height(12.dp))
            val crashInter = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsPressFeedback(crashInter, 0.97f, 1.01f)
                    .squircleBackground(color = Color(0xFFFF4444), cornerRadius = MizukiShape.ControlRadius)
                    .squircleClip(cornerRadius = MizukiShape.ControlRadius)
                    .hoverable(crashInter)
                    .clickable(interactionSource = crashInter, indication = null) {
                        throw RuntimeException("Test Crash triggered by user in Settings")
                    }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("Trigger Test Crash", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        NowPlayingSettingsCard(
            uiState = uiState,
            onShareNowPlayingChange = onShareNowPlayingChange,
            onRotateNowPlayingKey = onRotateNowPlayingKey,
            modifier = cardMod,
        )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Playback changes apply immediately.",
            color = AppColors.textMuted,
            fontSize = 12.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
        )
        }
    }
}

@Composable
private fun NowPlayingSettingsCard(
    uiState: SettingsUiState,
    onShareNowPlayingChange: (Boolean) -> Unit,
    onRotateNowPlayingKey: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    val reduceMotion = rememberSettingsReduceMotion()
    var copied by remember { mutableStateOf<String?>(null) }
    val username = uiState.userProfile?.username?.takeIf { it.isNotBlank() }
    val publicUrl = username?.let {
        "${com.r3ap3redit.anisurgex.data.services.AnisurgeApi.resolvedBaseUrl}/v1/users/$it/now-playing"
    }
    val privateUrl = uiState.nowPlayingKey?.let { key -> publicUrl?.let { "$it?key=$key" } }

    fun copy(label: String, value: String) {
        com.r3ap3redit.anisurgex.platform.copyToClipboard(value)
        copied = label
    }

    SettingCard(
        title = "Now playing",
        description = "Off by default. Turn it on to show what you are watching on a public link.",
        modifier = modifier,
        entranceIndex = 6,
    ) {
        SettingsToggleRow(
            title = if (uiState.shareNowPlaying) "Sharing on" else "Sharing off",
            checked = uiState.shareNowPlaying,
            onCheckedChange = onShareNowPlayingChange,
            enabled = uiState.isSignedIn && !uiState.nowPlayingBusy && !uiState.isOffline,
            caption = "Updates about every 12 seconds while a video is open. Leaving the player clears it.",
        )
        publicUrl?.let { url ->
            CopyLine("Public link", url, copied == "public") { copy("public", url) }
        }
        uiState.nowPlayingKey?.let { key ->
            CopyLine("Private key", key, copied == "key") { copy("key", key) }
            Text(
                "The key is optional. A site can add ?key= to read your status while Sharing is off. It cannot change your account.",
                color = AppColors.textMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        privateUrl?.let { url ->
            CopyLine("Private link", url, copied == "private") { copy("private", url) }
        }
        if (uiState.isSignedIn) {
            Spacer(Modifier.height(10.dp))
            val rotateInter = remember { MutableInteractionSource() }
            val rotateHovered by rotateInter.collectIsHoveredAsState()
            val rotateBg by animateColorAsState(
                targetValue = if (rotateHovered) AppColors.surfaceVariant else AppColors.surfaceVariant.copy(alpha = 0.65f),
                animationSpec = SettingsMotion.colorSpec(reduceMotion),
                label = "rotateKeyBg",
            )
            Box(
                modifier = Modifier
                    .settingsPressFeedback(rotateInter, 0.95f, 1.02f)
                    .squircleBackground(color = rotateBg, cornerRadius = 10.dp)
                    .squircleClip(cornerRadius = 10.dp)
                    .hoverable(rotateInter)
                    .clickable(
                        enabled = !uiState.nowPlayingBusy,
                        interactionSource = rotateInter,
                        indication = null,
                        onClick = onRotateNowPlayingKey,
                    )
                    .heightIn(min = 44.dp)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    "New key",
                    color = if (!uiState.nowPlayingBusy) AppColors.accent else AppColors.textDim,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun CopyLine(
    label: String,
    value: String,
    justCopied: Boolean,
    onCopy: () -> Unit,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = when {
            justCopied -> AppColors.accent.copy(alpha = 0.12f)
            hovered -> AppColors.surfaceVariant
            else -> AppColors.surfaceVariant.copy(alpha = 0.55f)
        },
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "copyLineBg",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .settingsPressFeedback(inter, 0.985f, 1.01f)
            .squircleBackground(color = bg, cornerRadius = MizukiShape.ControlRadius)
            .squircleClip(cornerRadius = MizukiShape.ControlRadius)
            .hoverable(inter)
            .clickable(interactionSource = inter, indication = null, onClick = onCopy)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                if (justCopied) "$label copied" else "$label · tap to copy",
                color = if (justCopied) AppColors.accent else AppColors.textMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                value,
                color = AppColors.text,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = if (justCopied) Lucide.Check else Lucide.Copy,
            contentDescription = "Copy $label",
            tint = if (justCopied) AppColors.accent else AppColors.textMuted,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun GlobalEnhancementSettings(
    settings: PlayerEnhancementSettings,
    onChange: (PlayerEnhancementSettings) -> Unit,
    onReset: () -> Unit,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    var pendingShader by remember { mutableStateOf<ShaderPreset?>(null) }
    var showAdvanced by remember { mutableStateOf(false) }

    pendingShader?.let { preset ->
        ConfirmDialog(
            title = "Use ${preset.cost.label} shader?",
            message = "This mode can increase heat and battery use and may drop frames on some devices.",
            confirmLabel = "Use shader",
            dismissLabel = "Cancel",
            isDanger = false,
            onConfirm = {
                onChange(settings.copy(shaderPreset = preset.id))
                pendingShader = null
            },
            onDismiss = { pendingShader = null },
        )
    }

    Column(
        modifier = Modifier.padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SettingsChoice(
            label = "Anime4K shader",
            selected = ShaderPreset.fromId(settings.shaderPreset).label,
            values = ShaderPreset.entries.map { it.id to "${it.label} • ${it.cost.label}" },
        ) { id ->
            val preset = ShaderPreset.fromId(id)
            if (preset.cost == ShaderCost.HEAVY || preset.cost == ShaderCost.VERY_HEAVY) {
                pendingShader = preset
            } else {
                onChange(settings.copy(shaderPreset = preset.id))
            }
        }

        SettingsChoice(
            label = "Color preset",
            selected = ColorPreset.fromId(settings.colorPreset).label,
            values = ColorPreset.entries.filter { it != ColorPreset.CUSTOM }.map { it.id to it.label },
        ) { id ->
            onChange(settings.withColorPreset(ColorPreset.fromId(id)))
        }

        listOf(
            "Brightness" to settings.brightness,
            "Contrast" to settings.contrast,
            "Saturation" to settings.saturation,
            "Gamma" to settings.gamma,
            "Hue" to settings.hue,
        ).forEach { (label, current) ->
            Column {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text(current.toString(), color = AppColors.textMuted, fontSize = 12.sp)
                }
                SkeuoSlider(
                    value = current.toFloat(),
                    onValueChange = { raw ->
                        val value = kotlin.math.round(raw).toInt()
                        val updated = when (label) {
                            "Brightness" -> settings.copy(brightness = value)
                            "Contrast" -> settings.copy(contrast = value)
                            "Saturation" -> settings.copy(saturation = value)
                            "Gamma" -> settings.copy(gamma = value)
                            else -> settings.copy(hue = value)
                        }
                        onChange(updated.copy(colorPreset = ColorPreset.CUSTOM.id))
                    },
                    valueRange = -100f..100f,
                    activeColor = AppColors.accent,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }

        SettingsToggleRow(
            title = "Debanding",
            checked = settings.deband,
            onCheckedChange = { onChange(settings.copy(deband = it)) },
        )
        SettingsChoice(
            label = "Interpolation mode",
            selected = settings.interpolationMode,
            values = listOf(
                "off" to "Off",
                "auto" to "Auto",
                "60" to "60fps",
                "90" to "90fps",
                "120" to "120fps",
            ),
        ) { onChange(settings.copy(interpolationMode = it)) }

        SettingsExpandableContent(visible = settings.interpolationMode != "off") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SettingsChoice(
                    label = "Interpolation quality",
                    selected = settings.interpolationQuality,
                    values = listOf(
                        "oversample" to "Fast",
                        "mitchell" to "Balanced",
                        "spline36" to "Quality",
                        "ginseng" to "Best",
                    ),
                ) { onChange(settings.copy(interpolationQuality = it)) }
                Text(
                    text = if (settings.interpolationMode == "auto") {
                        "Uses extra GPU — recommended for powerful devices"
                    } else {
                        "Explicit FPS targets are heavy — use Auto on mobile"
                    },
                    color = AppColors.textMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp),
                )
            }
        }

        SettingsToggleRow(
            title = "Temporal dithering",
            checked = settings.temporalDither,
            onCheckedChange = { onChange(settings.copy(temporalDither = it)) },
        )

        PreferencesDisclosureRow(
            title = "Advanced rendering",
            expanded = showAdvanced,
            onToggle = { showAdvanced = !showAdvanced },
        )

        SettingsExpandableContent(visible = showAdvanced) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SettingsChoice("Upscaling", settings.scale, PlayerEnhancementOptions.scalers.map { it to it }) {
                    onChange(settings.copy(scale = it))
                }
                SettingsChoice("Chroma scaling", settings.cscale, PlayerEnhancementOptions.scalers.map { it to it }) {
                    onChange(settings.copy(cscale = it))
                }
                SettingsChoice("Downscaling", settings.dscale, PlayerEnhancementOptions.downscalers.map { it to it }) {
                    onChange(settings.copy(dscale = it))
                }
                SettingsChoice(
                    "Dither depth",
                    settings.ditherDepth,
                    PlayerEnhancementOptions.ditherDepths.map { it to it },
                ) {
                    onChange(settings.copy(ditherDepth = it))
                }
                SettingsChoice(
                    "Tone mapping",
                    settings.toneMapping,
                    PlayerEnhancementOptions.toneMappings.map { it to it },
                ) {
                    onChange(settings.copy(toneMapping = it))
                }
                SettingsChoice("Video sync", settings.videoSync, PlayerEnhancementOptions.videoSyncModes.map { it to it }) {
                    onChange(settings.copy(videoSync = it))
                }
                SettingsChoice(
                    "Decoder",
                    if (settings.decoder == "no") "Software" else "Auto",
                    listOf("auto" to "Auto", "no" to "Software"),
                ) {
                    onChange(settings.copy(decoder = it))
                }
            }
        }

        PreferencesResetButton(
            label = "Reset enhancements",
            onClick = onReset,
            reduceMotion = reduceMotion,
        )
    }
}

@Composable
private fun GlobalPlayerUtilitySettings(
    settings: PlayerUtilitySettings,
    onChange: (PlayerUtilitySettings) -> Unit,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    var showSubtitleStyle by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SettingsUtilityDelaySlider("Subtitle delay", settings.subtitleDelaySeconds) {
            onChange(settings.copy(subtitleDelaySeconds = it))
        }
        SettingsUtilityDelaySlider("Audio delay", settings.audioDelaySeconds) {
            onChange(settings.copy(audioDelaySeconds = it))
        }
        SettingsChoice(
            label = "Double-tap seek",
            selected = "${settings.doubleTapSeekSeconds} seconds",
            values = PlayerUtilitySettings.seekDurations.map { it.toString() to "$it seconds" },
        ) { onChange(settings.copy(doubleTapSeekSeconds = it.toInt())) }
        SettingsChoice(
            label = "Playback buffer",
            selected = PlayerUtilitySettings.bufferLabel(settings.playbackBufferMb),
            values = PlayerUtilitySettings.bufferSizesMb.map {
                it.toString() to PlayerUtilitySettings.bufferLabel(it)
            },
        ) { onChange(settings.copy(playbackBufferMb = it.toInt())) }
        Text(
            "A larger buffer can reduce interruptions on unstable connections, but uses more memory.",
            color = AppColors.textMuted,
            fontSize = 12.sp,
            lineHeight = 17.sp,
        )

        PreferencesDisclosureRow(
            title = "Subtitle style",
            expanded = showSubtitleStyle,
            onToggle = { showSubtitleStyle = !showSubtitleStyle },
            trailingLabel = if (showSubtitleStyle) "Hide" else "Show",
        )

        SettingsExpandableContent(visible = showSubtitleStyle) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SubtitleStylePreview(settings)
                SettingsChoice(
                    "Font",
                    settings.subtitleFont,
                    PlayerUtilitySettings.fonts.map { it to it },
                ) { onChange(settings.copy(subtitleFont = it)) }
                SettingsChoice(
                    "Text color",
                    PlayerUtilitySettings.colors.firstOrNull { it.first == settings.subtitleColor }?.second
                        ?: settings.subtitleColor,
                    PlayerUtilitySettings.colors,
                ) { onChange(settings.copy(subtitleColor = it)) }
                SettingsChoice(
                    "Outline color",
                    PlayerUtilitySettings.colors.firstOrNull { it.first == settings.subtitleOutlineColor }?.second
                        ?: settings.subtitleOutlineColor,
                    PlayerUtilitySettings.colors,
                ) { onChange(settings.copy(subtitleOutlineColor = it)) }
                SettingsChoice(
                    "Background color",
                    PlayerUtilitySettings.colors.firstOrNull { it.first == settings.subtitleBackgroundColor }?.second
                        ?: settings.subtitleBackgroundColor,
                    PlayerUtilitySettings.colors,
                ) { onChange(settings.copy(subtitleBackgroundColor = it)) }
                SettingsChoice(
                    "Alignment",
                    subtitleChoiceLabel(
                        settings.subtitleHorizontalAlignment,
                        subtitleHorizontalAlignmentChoices,
                    ),
                    subtitleHorizontalAlignmentChoices,
                ) { onChange(settings.copy(subtitleHorizontalAlignment = it)) }
                SettingsToggleRow(
                    title = "Bold subtitles",
                    checked = settings.subtitleBold,
                    onCheckedChange = { onChange(settings.copy(subtitleBold = it)) },
                    caption = "Use a heavier subtitle weight",
                )
                SettingsUtilityIntSlider("Outline width", settings.subtitleOutlineWidth, 0..10) {
                    onChange(settings.copy(subtitleOutlineWidth = it))
                }
                SettingsUtilityIntSlider("Subtitle opacity", settings.subtitleOpacity, 10..100, "%") {
                    onChange(settings.copy(subtitleOpacity = it))
                }
                SettingsUtilityIntSlider("Background opacity", settings.subtitleBackgroundOpacity, 0..100, "%") {
                    onChange(settings.copy(subtitleBackgroundOpacity = it))
                }
                SettingsUtilityIntSlider("Line spacing", settings.subtitleLineSpacing, 0..20, " px") {
                    onChange(settings.copy(subtitleLineSpacing = it))
                }
                SettingsUtilityIntSlider("Maximum subtitle width", settings.subtitleMaxWidthPercent, 50..100, "%") {
                    onChange(settings.copy(subtitleMaxWidthPercent = it))
                }
                SettingsChoice(
                    "Background mode",
                    subtitleChoiceLabel(settings.subtitleBackgroundMode, subtitleBackgroundModeChoices),
                    subtitleBackgroundModeChoices,
                ) { onChange(settings.copy(subtitleBackgroundMode = it)) }
                SettingsChoice(
                    "Shadow",
                    subtitleChoiceLabel(settings.subtitleShadow, subtitleShadowChoices),
                    subtitleShadowChoices,
                ) { onChange(settings.copy(subtitleShadow = it)) }
                SettingsUtilityIntSlider("Vertical position from bottom", settings.subtitleBottomMargin, 0..25, "%") {
                    onChange(settings.copy(subtitleBottomMargin = it))
                }
                PreferencesResetButton(
                    label = "Reset subtitle style",
                    onClick = { onChange(settings.resetSubtitleAppearance()) },
                    reduceMotion = reduceMotion,
                )
            }
        }
    }
}

@Composable
private fun PreferencesDisclosureRow(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    trailingLabel: String? = null,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surfaceVariant.copy(alpha = 0.65f),
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "disclosureRowBg",
    )
    val rotation = rememberChevronRotation(expanded, reduceMotion)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .settingsPressFeedback(inter, 0.985f, 1.01f)
            .squircleBackground(color = bg, cornerRadius = MizukiShape.ControlRadius)
            .squircleClip(cornerRadius = MizukiShape.ControlRadius)
            .hoverable(inter)
            .clickable(interactionSource = inter, indication = null, onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            title,
            color = AppColors.accent,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        if (trailingLabel != null) {
            Text(trailingLabel, color = AppColors.textMuted, fontSize = 12.sp)
        }
        Icon(
            imageVector = Lucide.ChevronDown,
            contentDescription = null,
            tint = AppColors.accent,
            modifier = Modifier
                .size(16.dp)
                .graphicsLayer { rotationZ = rotation },
        )
    }
}

@Composable
private fun PreferencesResetButton(
    label: String,
    onClick: () -> Unit,
    reduceMotion: Boolean,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = if (hovered) AppColors.surfaceVariant else AppColors.surfaceVariant.copy(alpha = 0.65f),
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "resetBtnBg",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .settingsPressFeedback(inter, 0.97f, 1.01f)
            .squircleBackground(color = bg, cornerRadius = MizukiShape.ControlRadius)
            .squircleClip(cornerRadius = MizukiShape.ControlRadius)
            .hoverable(inter)
            .clickable(interactionSource = inter, indication = null, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Lucide.RotateCcw, contentDescription = null, tint = AppColors.text, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

private val subtitleHorizontalAlignmentChoices = listOf(
    PlayerUtilitySettings.SUBTITLE_ALIGNMENT_LEFT to "Left",
    PlayerUtilitySettings.SUBTITLE_ALIGNMENT_CENTER to "Center",
    PlayerUtilitySettings.SUBTITLE_ALIGNMENT_RIGHT to "Right",
)
private val subtitleBackgroundModeChoices = listOf(
    PlayerUtilitySettings.SUBTITLE_BACKGROUND_NONE to "None",
    PlayerUtilitySettings.SUBTITLE_BACKGROUND_OUTLINE to "Outline",
    PlayerUtilitySettings.SUBTITLE_BACKGROUND_BOX to "Box",
)
private val subtitleShadowChoices = listOf(
    PlayerUtilitySettings.SUBTITLE_SHADOW_OFF to "Off",
    PlayerUtilitySettings.SUBTITLE_SHADOW_SOFT to "Soft",
    PlayerUtilitySettings.SUBTITLE_SHADOW_STRONG to "Strong",
)

private fun subtitleChoiceLabel(value: String, choices: List<Pair<String, String>>): String =
    choices.firstOrNull { it.first == value }?.second ?: value

private fun subtitlePreviewColor(value: String, fallback: Color): Color {
    val hex = value.removePrefix("#")
    return if (hex.length == 6) {
        hex.toLongOrNull(16)?.let {
            Color(
                red = ((it shr 16) and 0xFF).toInt(),
                green = ((it shr 8) and 0xFF).toInt(),
                blue = (it and 0xFF).toInt(),
            )
        } ?: fallback
    } else {
        fallback
    }
}

@Composable
private fun SubtitleStylePreview(settings: PlayerUtilitySettings) {
    val alignment = when (settings.subtitleHorizontalAlignment) {
        PlayerUtilitySettings.SUBTITLE_ALIGNMENT_LEFT -> Alignment.BottomStart
        PlayerUtilitySettings.SUBTITLE_ALIGNMENT_RIGHT -> Alignment.BottomEnd
        else -> Alignment.BottomCenter
    }
    val textAlign = when (settings.subtitleHorizontalAlignment) {
        PlayerUtilitySettings.SUBTITLE_ALIGNMENT_LEFT -> TextAlign.Start
        PlayerUtilitySettings.SUBTITLE_ALIGNMENT_RIGHT -> TextAlign.End
        else -> TextAlign.Center
    }
    val textColor = subtitlePreviewColor(settings.subtitleColor, AppColors.text)
        .copy(alpha = settings.subtitleOpacity.coerceIn(10, 100) / 100f)
    val backgroundColor = subtitlePreviewColor(settings.subtitleBackgroundColor, Color.Black)
        .copy(alpha = settings.subtitleBackgroundOpacity.coerceIn(0, 100) / 100f)
    val outlineColor = subtitlePreviewColor(settings.subtitleOutlineColor, Color.Black)
    val shadow = when (settings.subtitleShadow) {
        PlayerUtilitySettings.SUBTITLE_SHADOW_STRONG ->
            Shadow(Color.Black.copy(alpha = 0.9f), Offset(2f, 3f), 5f)
        PlayerUtilitySettings.SUBTITLE_SHADOW_SOFT ->
            Shadow(Color.Black.copy(alpha = 0.65f), Offset(1f, 2f), 3f)
        else -> if (
            settings.subtitleBackgroundMode == PlayerUtilitySettings.SUBTITLE_BACKGROUND_OUTLINE &&
            settings.subtitleOutlineWidth > 0
        ) {
            Shadow(
                outlineColor.copy(alpha = 0.95f),
                Offset.Zero,
                settings.subtitleOutlineWidth.coerceIn(1, 10).toFloat(),
            )
        } else {
            null
        }
    }
    val previewWidth = settings.subtitleMaxWidthPercent.coerceIn(50, 100) / 100f
    val textModifier = Modifier.fillMaxWidth(previewWidth).let { base ->
        when (settings.subtitleBackgroundMode) {
            PlayerUtilitySettings.SUBTITLE_BACKGROUND_BOX -> base
                .squircleClip(cornerRadius = 8.dp)
                .background(backgroundColor)
                .padding(horizontal = 8.dp, vertical = 4.dp)
            else -> base.padding(horizontal = 8.dp, vertical = 4.dp)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Preview", color = AppColors.text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .squircleClip(cornerRadius = MizukiShape.MediaRadius)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFFDDD8CF), Color(0xFF777B82), AppColors.surfaceVariant),
                    ),
                ),
        ) {
            Text(
                text = "This is how subtitles will look.\nA second line shows spacing and width.",
                color = textColor,
                fontSize = 16.sp,
                lineHeight = (19 + settings.subtitleLineSpacing.coerceIn(0, 20)).sp,
                fontWeight = if (settings.subtitleBold) FontWeight.Bold else FontWeight.Normal,
                textAlign = textAlign,
                style = TextStyle(shadow = shadow),
                modifier = textModifier
                    .align(alignment)
                    .offset(y = -(settings.subtitleBottomMargin.coerceIn(0, 25) * 2).dp),
            )
        }
        Text(
            "Visual sample only; player rendering can vary by platform and subtitle track.",
            color = AppColors.textMuted,
            fontSize = 11.sp,
            lineHeight = 15.sp,
        )
    }
}

@Composable
private fun SettingsUtilityDelaySlider(
    label: String,
    value: Double,
    onValueChange: (Double) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, color = AppColors.text, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
            Box(
                modifier = Modifier
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 8.dp)
                    .squircleClip(cornerRadius = 8.dp)
                    .padding(horizontal = 9.dp, vertical = 3.dp),
            ) {
                Text(
                    "${if (value > 0) "+" else ""}${((value * 10).toInt() / 10.0)}s",
                    color = AppColors.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        SkeuoSlider(
            value = value.toFloat(),
            onValueChange = { onValueChange((it * 10).toInt() / 10.0) },
            valueRange = -10f..10f,
            activeColor = AppColors.accent,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        )
    }
}

@Composable
private fun SettingsUtilityIntSlider(
    label: String,
    value: Int,
    range: IntRange,
    valueSuffix: String = "",
    onValueChange: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, color = AppColors.text, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
            Box(
                modifier = Modifier
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 8.dp)
                    .squircleClip(cornerRadius = 8.dp)
                    .padding(horizontal = 9.dp, vertical = 3.dp),
            ) {
                Text(
                    "$value$valueSuffix",
                    color = AppColors.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        SkeuoSlider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            activeColor = AppColors.accent,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        )
    }
}

@Composable
private fun SettingsChoice(
    label: String,
    selected: String,
    values: List<Pair<String, String>>,
    onSelected: (String) -> Unit,
) {
    val reduceMotion = rememberSettingsReduceMotion()
    var expanded by remember { mutableStateOf(false) }
    val inter = remember { MutableInteractionSource() }
    val isHovered by inter.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = if (isHovered || expanded) AppColors.surfaceVariant else AppColors.surfaceVariant.copy(alpha = 0.65f),
        animationSpec = SettingsMotion.colorSpec(reduceMotion),
        label = "choiceRowBg",
    )
    val rotation = rememberChevronRotation(expanded, reduceMotion)

    Box(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .settingsPressFeedback(inter, 0.985f, 1.01f)
                .squircleBackground(color = bg, cornerRadius = MizukiShape.ControlRadius)
                .squircleClip(cornerRadius = MizukiShape.ControlRadius)
                .hoverable(inter)
                .clickable(interactionSource = inter, indication = null) { expanded = true }
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                label,
                color = AppColors.text,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    selected,
                    color = AppColors.textMuted,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 180.dp),
                )
                Icon(
                    Lucide.ChevronDown,
                    contentDescription = null,
                    tint = AppColors.textMuted,
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer { rotationZ = rotation },
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(AppColors.surfaceVariant),
        ) {
            values.forEach { (id, title) ->
                DropdownMenuItem(
                    text = { Text(title, color = AppColors.text) },
                    onClick = {
                        onSelected(id)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun AppLanguageSelector(
    selectedLocale: AppLocale,
    onLocaleSelected: (AppLocale) -> Unit,
    modifier: Modifier = Modifier,
    showFallbackHint: Boolean = true,
) {
    val strings = LocalAppStrings.current
    val reduceMotion = rememberSettingsReduceMotion()
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(modifier = Modifier.wrapContentWidth()) {
            val inter = remember { MutableInteractionSource() }
            val isHovered by inter.collectIsHoveredAsState()
            val bg by animateColorAsState(
                targetValue = if (isHovered || expanded) AppColors.surfaceVariant else AppColors.surfaceVariant.copy(alpha = 0.72f),
                animationSpec = SettingsMotion.colorSpec(reduceMotion),
                label = "langSelectorBg",
            )
            val arrowRotation = rememberChevronRotation(expanded, reduceMotion)

            Row(
                modifier = Modifier
                    .settingsPressFeedback(inter, 0.96f, 1.015f)
                    .squircleBackground(color = bg, cornerRadius = MizukiShape.ControlRadius)
                    .squircleClip(cornerRadius = MizukiShape.ControlRadius)
                    .hoverable(inter)
                    .clickable(
                        interactionSource = inter,
                        indication = null,
                        onClick = { expanded = true },
                    )
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981)),
                )

                Text(
                    text = "${selectedLocale.nativeName} (${selectedLocale.displayName})",
                    color = AppColors.text,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )

                Icon(
                    imageVector = Lucide.ChevronDown,
                    contentDescription = null,
                    tint = if (isHovered) AppColors.text else AppColors.textMuted,
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer { rotationZ = arrowRotation },
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(AppColors.surfaceVariant),
            ) {
                AppLocale.entries.forEach { locale ->
                    val isSelected = locale == selectedLocale
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    locale.nativeName,
                                    color = AppColors.text,
                                    fontSize = 13.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                )
                                if (locale.nativeName != locale.displayName) {
                                    Text(
                                        locale.displayName,
                                        color = AppColors.textMuted,
                                        fontSize = 11.5.sp,
                                    )
                                }
                            }
                        },
                        leadingIcon = if (isSelected) {
                            {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF10B981).copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Lucide.Check,
                                        contentDescription = null,
                                        tint = Color(0xFF10B981),
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                        } else null,
                        onClick = {
                            expanded = false
                            onLocaleSelected(locale)
                        },
                    )
                }
            }
        }

        if (showFallbackHint) {
            Text(
                strings.systemDefaultEnglishFallback,
                color = AppColors.textMuted,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            )
        }
    }
}
