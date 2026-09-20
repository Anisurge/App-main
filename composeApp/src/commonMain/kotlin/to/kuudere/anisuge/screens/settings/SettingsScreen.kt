package com.r3ap3redit.anisurgex.screens.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.foundation.layout.PaddingValues
import com.r3ap3redit.anisurgex.ui.OfflineState
import com.r3ap3redit.anisurgex.ui.AppToastHost
import com.r3ap3redit.anisurgex.ui.AppToastKind
import com.r3ap3redit.anisurgex.ui.showAppToast
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.scale
import androidx.compose.ui.zIndex
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material.icons.filled.Explicit
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import com.r3ap3redit.anisurgex.player.ColorPreset
import com.r3ap3redit.anisurgex.player.PlayerEnhancementOptions
import com.r3ap3redit.anisurgex.player.PlayerEnhancementSettings
import com.r3ap3redit.anisurgex.player.ShaderCost
import com.r3ap3redit.anisurgex.player.ShaderPreset
import com.r3ap3redit.anisurgex.player.PlayerUtilitySettings
import com.r3ap3redit.anisurgex.platform.isAndroidPlatform
import com.r3ap3redit.anisurgex.platform.isDesktopPlatform
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import com.r3ap3redit.anisurgex.ui.safeClearFocus
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.ic_discord
import anisurge.composeapp.generated.resources.ic_telegram
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.graphics.painter.Painter

import com.r3ap3redit.anisurgex.data.models.Comment
import com.r3ap3redit.anisurgex.data.models.StorageInfo
import com.r3ap3redit.anisurgex.data.models.AnimeFolderInfo
import com.r3ap3redit.anisurgex.data.models.catalogServers
import com.r3ap3redit.anisurgex.data.models.extensionServers
import com.r3ap3redit.anisurgex.data.models.isServerVisibleInSettings
import com.r3ap3redit.anisurgex.data.models.hidesServer
import com.r3ap3redit.anisurgex.data.repository.ServerRepository
import com.r3ap3redit.anisurgex.platform.AppVersion
import com.r3ap3redit.anisurgex.platform.AppBuildNumber
import com.r3ap3redit.anisurgex.platform.PlatformName
import com.r3ap3redit.anisurgex.platform.isDesktopPlatform
import com.r3ap3redit.anisurgex.ui.ConfirmDialog
import com.r3ap3redit.anisurgex.i18n.AppStrings
import com.r3ap3redit.anisurgex.i18n.AppLocale
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.screens.settings.SettingsTab
import com.r3ap3redit.anisurgex.platform.DiscordLoginDialog
import com.r3ap3redit.anisurgex.platform.openUrl
import com.r3ap3redit.anisurgex.utils.rememberDownloadDirectoryPicker
import com.r3ap3redit.anisurgex.theme.AppThemeId
import com.r3ap3redit.anisurgex.theme.AppUiMetrics
import com.r3ap3redit.anisurgex.theme.AppColors
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import io.ktor.client.call.body
import io.ktor.client.request.get

// ── Colors ── theme-driven (see theme/AppColors.kt) ──────────────────────────────
private val BG: Color get() = AppColors.background
private val BG_CARD: Color get() = AppColors.surface
private val BG_HOVER: Color get() = AppColors.surfaceVariant
private val BORDER: Color get() = AppColors.border
private val MUTED: Color get() = AppColors.textMuted
private val TEXT: Color get() = AppColors.text
private val SETTINGS_SIDEBAR_W = 280.dp
private val SETTINGS_CONTENT_MAX = 740.dp
private val SETTINGS_CARD_R = 22.dp
private val SETTINGS_ICON_R = 14.dp
/** Content pane background (dynamic theme / AMOLED pure black). */
private val SETTINGS_SHEET: Color
    get() = AppColors.background
private val SETTINGS_GROUP: Color
    get() = if (AppColors.background == Color.Black) Color(0xFF0B0B0B) else AppColors.surface
private val SETTINGS_GROUP_BORDER: Color
    get() = if (AppColors.background == Color.Black) Color(0x33FFFFFF) else AppColors.border

/** Stable accent colours for nav / list icon badges (inspired by modern settings UIs). */
private fun settingsIconColor(tab: SettingsTab): Color = when (tab) {
    is SettingsTab.Profile -> Color(0xFF8B5CF6)
    is SettingsTab.Shop -> Color(0xFFEC4899)
    is SettingsTab.Berries -> Color(0xFFF59E0B)
    is SettingsTab.Level -> Color(0xFFEAB308)
    is SettingsTab.Servers -> Color(0xFF3B82F6)
    is SettingsTab.Extensions -> Color(0xFF06B6D4)
    is SettingsTab.Preferences -> Color(0xFFA855F7)
    is SettingsTab.Appearance -> Color(0xFF6366F1)
    is SettingsTab.Sync -> Color(0xFF14B8A6)
    is SettingsTab.Backup -> Color(0xFF0EA5E9)
    is SettingsTab.Discord -> Color(0xFF5865F2)
    is SettingsTab.Community -> Color(0xFFF43F5E)
    is SettingsTab.Storage -> Color(0xFF64748B)
    is SettingsTab.Status -> Color(0xFF22C55E)
    is SettingsTab.Sessions -> Color(0xFF0EA5E9)
    is SettingsTab.Security -> Color(0xFFEF4444)
    is SettingsTab.Notifications -> Color(0xFFF97316)
    is SettingsTab.Developer -> Color(0xFF94A3B8)
    is SettingsTab.Connect -> Color(0xFF8B5CF6)
}

private fun settingsNavSubtitle(tab: SettingsTab): String = when (tab) {
    is SettingsTab.Profile -> "Account, photo, frames"
    is SettingsTab.Shop -> "Frames and stickers"
    is SettingsTab.Berries -> "Balance, claim, redeem"
    is SettingsTab.Level -> "XP, ranks, perks"
    is SettingsTab.Servers -> "Stream source order"
    is SettingsTab.Extensions -> "Third-party sources"
    is SettingsTab.Preferences -> "Playback and language"
    is SettingsTab.Appearance -> "Theme and layout"
    is SettingsTab.Sync -> "MAL and AniList"
    is SettingsTab.Backup -> "Export and restore"
    is SettingsTab.Discord -> "RPC and channel"
    is SettingsTab.Community -> "Posts and leaderboard"
    is SettingsTab.Storage -> "Downloads and cache"
    is SettingsTab.Status -> "Service health"
    is SettingsTab.Sessions -> "Signed-in devices"
    is SettingsTab.Security -> "Lock and 2FA"
    is SettingsTab.Notifications -> "Episode alerts"
    is SettingsTab.Developer -> "Debug capture"
    is SettingsTab.Connect -> "Linked accounts"
}

/**
 * Redesigned page header: large colored icon tile + title stack.
 * Visually distinct from the old plain text titles.
 */
@Composable
internal fun SettingsPageHeader(
    title: String,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    icon: ImageVector? = null,
    iconColor: Color? = null,
    modifier: Modifier = Modifier,
) {
    val tint = iconColor ?: AppColors.accent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier.weight(1f).padding(end = if (trailing != null) 12.dp else 0.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SETTINGS_GROUP)
                        .border(0.5.dp, SETTINGS_GROUP_BORDER, RoundedCornerShape(12.dp)),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TEXT,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(tint.copy(alpha = 0.35f), tint.copy(alpha = 0.12f)),
                            ),
                        )
                        .border(0.5.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    color = TEXT,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.6).sp,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        subtitle,
                        color = MUTED,
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }
        trailing?.invoke()
    }
}

/**
 * Skeuomorphic x Neumorphic Segment Control:
 * - Recessed dark trough (#0A0B11) with inset border
 * - Extruded tactile 3D active pill with drop shadow and specular rim
 */
@Composable
internal fun SettingsSegmentControl(
    options: List<Pair<String, String>>,
    selectedKey: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = AppColors.accent,
) {
    val troughShape = RoundedCornerShape(12.dp)
    val segmentShape = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 42.dp)
            .height(42.dp)
            .clip(troughShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF090A10),
                        Color(0xFF141520),
                    )
                )
            )
            .border(
                BorderStroke(
                    0.75.dp,
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF050508),
                            Color(0x22FFFFFF),
                        )
                    )
                ),
                troughShape,
            )
            .padding(3.5.dp),
    ) {
        options.forEach { (key, label) ->
            val selected = key == selectedKey
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .then(
                        if (selected) {
                            Modifier
                                .shadow(
                                    elevation = 3.dp,
                                    shape = segmentShape,
                                    ambientColor = Color.Black.copy(alpha = 0.6f),
                                    spotColor = Color.Black.copy(alpha = 0.7f)
                                )
                                .clip(segmentShape)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0xFF2A2C3C),
                                            Color(0xFF1B1C28),
                                        )
                                    )
                                )
                                .border(
                                    BorderStroke(
                                        0.75.dp,
                                        Brush.verticalGradient(
                                            listOf(
                                                Color(0x55FFFFFF),
                                                Color(0x10FFFFFF),
                                            )
                                        )
                                    ),
                                    segmentShape,
                                )
                        } else {
                            Modifier.clip(segmentShape).background(Color.Transparent)
                        }
                    )
                    .clickable { onSelect(key) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    color = if (selected) Color.White else MUTED,
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

/** Colored rounded icon badge used across settings nav + rows with tactile depth. */
@Composable
internal fun SettingsIconBadge(
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 36.dp,
    iconSize: androidx.compose.ui.unit.Dp = 18.dp,
    useBeli: Boolean = false,
) {
    val shape = RoundedCornerShape(SETTINGS_ICON_R)
    Box(
        modifier = modifier
            .size(size)
            .shadow(2.dp, shape, ambientColor = Color.Black.copy(alpha = 0.4f), spotColor = Color.Black.copy(alpha = 0.5f))
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xEB141726),
                        Color(0xF8080910),
                    )
                )
            )
            .border(
                BorderStroke(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(
                            color.copy(alpha = 0.70f),
                            Color.White.copy(alpha = 0.10f),
                        )
                    )
                ),
                shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (useBeli) {
            BerryIcon(size = iconSize, color = color)
        } else {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

private const val ANISURGE_STATUS_URL = "https://status.anisurge.lol/"
private const val ANISURGE_DISCORD_URL = "https://discord.gg/yR4T2dbeCx"
private const val ANISURGE_TELEGRAM_URL = "https://t.me/anisurge"
private val PREMIUM_BENEFITS = listOf(
    "No chat cooldown",
    "50-episode season downloads",
    "Faster parallel downloads",
    "300 Berries per purchase",
    "Lifetime animated/MP4 PFP",
    "Premium chat badge and gradient name",
    "40% off shop items",
)

// ── Data ────────────────────────────────────────────────────────────────────────
data class SettingsNavItem(
    val tab: SettingsTab,
    val label: String,
    val icon: ImageVector,
    /** Berries tab uses the Beli mark (฿) instead of [icon]. */
    val useBeliIcon: Boolean = false,
    val accent: Color = Color.Unspecified,
    val subtitle: String = "",
) {
    val iconColor: Color
        get() = if (accent != Color.Unspecified) accent else settingsIconColor(tab)
    val detailSubtitle: String
        get() = subtitle.ifBlank { settingsNavSubtitle(tab) }
}

@Composable
private fun SupportAndGiveawaysSection(modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(SETTINGS_GROUP)
            .border(1.dp, SETTINGS_GROUP_BORDER, RoundedCornerShape(22.dp))
            .padding(16.dp),
    ) {
        Text(
            "Community & Support",
            color = TEXT,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            "Official updates, feature requests & giveaways",
            color = MUTED,
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 2.dp),
        )

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Discord Pill
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF5865F2).copy(alpha = 0.18f))
                    .border(1.dp, Color(0xFF5865F2).copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .clickable { uriHandler.openUri(ANISURGE_DISCORD_URL) }
                    .padding(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(Res.drawable.ic_discord),
                            contentDescription = "Discord",
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Discord",
                            color = TEXT,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFF5865F2),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Telegram Pill
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF24A1DE).copy(alpha = 0.18f))
                    .border(1.dp, Color(0xFF24A1DE).copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .clickable { uriHandler.openUri(ANISURGE_TELEGRAM_URL) }
                    .padding(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(Res.drawable.ic_telegram),
                            contentDescription = "Telegram",
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Telegram",
                            color = TEXT,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFF24A1DE),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SupportBrandLinkRow(
    icon: Painter,
    label: String,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(14.dp))
            Text(
                label,
                color = TEXT,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MUTED,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** Stable AnimatedContent key so detail tab survives until the exit transition finishes. */
private sealed class MobileSettingsTarget {
    data object List : MobileSettingsTarget()
    data object Account : MobileSettingsTarget()
    data class Detail(val tab: SettingsTab) : MobileSettingsTarget()
}

// ── Main Screen ─────────────────────────────────────────────────────────────────
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onLogout: () -> Unit,
    onRefresh: () -> Unit = {},
    isLoggingOut: Boolean = false,
    initialTab: SettingsTab? = null,
    onExit: () -> Unit = {},
    onOpenHomeLayout: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val strings = LocalAppStrings.current
    val snackbarHostState = remember { SnackbarHostState() }
    val uriHandler = LocalUriHandler.current
    var selectedTab by remember { mutableStateOf<SettingsTab>(initialTab ?: SettingsTab.Profile) }
    var showSettingsSearch by remember { mutableStateOf(false) }
    var highlightedSearchEntry by remember { mutableStateOf<SettingsSearchEntry?>(null) }

    LaunchedEffect(initialTab) {
        if (initialTab != null) {
            selectedTab = initialTab
        }
    }



    LaunchedEffect(uiState.errorMessage, uiState.successMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showAppToast(
                message = localizedSettingsMessage(it, strings),
                kind = AppToastKind.Error,
            )
            viewModel.clearMessages()
        }
        uiState.successMessage?.let {
            snackbarHostState.showAppToast(
                message = localizedSettingsMessage(it, strings),
                kind = AppToastKind.Success,
            )
            viewModel.clearMessages()
            // Refresh global session on success for security/profile stuff
            if (it.contains("Password", ignoreCase = true) ||
                it.contains("Profile", ignoreCase = true)
            ) {
                onRefresh()
            }
        }
    }

    LaunchedEffect(selectedTab) {
        viewModel.onTabSelected(selectedTab)
    }


    val navItems = buildList {
        fun item(tab: SettingsTab, label: String, icon: ImageVector, useBeli: Boolean = false) =
            SettingsNavItem(
                tab = tab,
                label = label,
                icon = icon,
                useBeliIcon = useBeli,
                accent = settingsIconColor(tab),
                subtitle = settingsNavSubtitle(tab),
            )
        add(item(SettingsTab.Profile, strings.profile, Icons.Default.Person))
        add(item(SettingsTab.Shop, "Store", Icons.Default.ShoppingBag))
        add(item(SettingsTab.Berries, "Berries", Icons.Default.Star, useBeli = true))
        add(item(SettingsTab.Level, "Level", Icons.Default.EmojiEvents))
        add(item(SettingsTab.Servers, strings.servers, Icons.Default.Dns))
        add(item(SettingsTab.Extensions, "Extensions", Icons.Default.Extension))
        add(item(SettingsTab.Preferences, strings.preferences, Icons.Default.Settings))
        add(item(SettingsTab.Appearance, strings.appearance, Icons.Default.Visibility))
        add(item(SettingsTab.Sync, strings.sync, Icons.Default.Sync))
        add(item(SettingsTab.Backup, "Backup & Restore", Icons.Default.Storage))
        add(item(SettingsTab.Discord, "Discord", Icons.Default.Link))
        // Community — not ready yet
        // add(item(SettingsTab.Community, "Community", Icons.Default.Sync))
        add(item(SettingsTab.Storage, strings.storage, Icons.Default.Storage))
        add(item(SettingsTab.Status, "Status", Icons.Default.Info))
        add(item(SettingsTab.Sessions, strings.sessions, Icons.Default.Devices))
        add(item(SettingsTab.Notifications, strings.notifications, Icons.Default.Notifications))
        add(item(SettingsTab.Developer, "Developer", Icons.Default.BugReport))
    }

    Scaffold(
        snackbarHost = {
            AppToastHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = if (uiState.floatingBottomNav) 88.dp else 16.dp),
            )
        },
        containerColor = BG,
        contentWindowInsets = WindowInsets(0)
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val isLargeScreen = maxWidth >= 900.dp
            val isUltraWide = maxWidth >= 1400.dp

            if (isLargeScreen) {
                // Desktop: Pure Bento Grid Dashboard (No sidebar!)
                val isShopTab = selectedTab is SettingsTab.Shop
                val isExtensionsTab = selectedTab is SettingsTab.Extensions
                val isDashboard = selectedTab is SettingsTab.Profile && !uiState.showProfileAccount
                val scrollState = rememberScrollState()

                val desktopCanvasGradient = Brush.verticalGradient(
                    listOf(
                        Color(0xFF0E0F19),
                        Color(0xFF0A0B12),
                        Color(0xFF06070B),
                    )
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(desktopCanvasGradient)
                        .then(
                            if (!isShopTab && !isExtensionsTab) Modifier.verticalScroll(scrollState) else Modifier,
                        ),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = if (isDashboard || isShopTab || isExtensionsTab) 1440.dp else 1180.dp)
                            .fillMaxWidth()
                            .then(if (isShopTab || isExtensionsTab) Modifier.fillMaxSize() else Modifier)
                            .padding(horizontal = if (isUltraWide) 44.dp else 28.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        // Desktop Settings Header with Liquid Glass Navigation Dock
                        val currentNavItem = if (uiState.showProfileAccount) {
                            SettingsNavItem(
                                tab = SettingsTab.Profile,
                                label = "Account & Profile",
                                icon = Icons.Default.Person,
                                accent = Color(0xFF8B5CF6),
                                subtitle = "Manage your username, bio, photo and security",
                            )
                        } else {
                            navItems.find { it.tab == selectedTab }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            // Left: Header Title & Subtitle
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = if (isDashboard) "Settings" else (currentNavItem?.label ?: "Settings"),
                                    color = AppColors.text,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.5).sp,
                                )
                                Text(
                                    text = if (isDashboard) {
                                        "Manage your account, playback, sources and preferences"
                                    } else {
                                        currentNavItem?.detailSubtitle ?: "Configuration & options"
                                    },
                                    color = AppColors.textMuted,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 1.dp),
                                )
                            }

                            // Center: Liquid Glass Settings Navigation Dock
                            SettingsTopDock(
                                selectedTab = selectedTab,
                                showProfileAccount = uiState.showProfileAccount,
                                onTabSelect = { tab ->
                                    selectedTab = tab
                                    viewModel.onTabSelected(tab)
                                    viewModel.closeProfileAccount()
                                },
                                onOverview = {
                                    selectedTab = SettingsTab.Profile
                                    viewModel.onTabSelected(SettingsTab.Profile)
                                    viewModel.closeProfileAccount()
                                },
                                onOpenAccount = {
                                    selectedTab = SettingsTab.Profile
                                    viewModel.openProfileAccount()
                                },
                            )

                            // Right: Liquid Glass Berries & Search Pills
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                // Berries Pill
                                val userCoins = uiState.userProfile?.coins ?: 0
                                Row(
                                    modifier = Modifier
                                        .shadow(6.dp, CircleShape, spotColor = Color.Black.copy(alpha = 0.5f))
                                        .clip(CircleShape)
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color(0xEB141726),
                                                    Color(0xF8080910),
                                                )
                                            )
                                        )
                                        .border(
                                            BorderStroke(
                                                1.dp,
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color(0xFFFBBF24).copy(alpha = 0.70f),
                                                        Color(0xFFF59E0B).copy(alpha = 0.25f),
                                                    )
                                                )
                                            ),
                                            CircleShape
                                        )
                                        .clickable {
                                            selectedTab = SettingsTab.Berries
                                            viewModel.onTabSelected(SettingsTab.Berries)
                                            viewModel.closeProfileAccount()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Text("฿", color = Color(0xFFFBBF24), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(
                                        "$userCoins",
                                        color = Color.White,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }

                                // Pro Badge
                                if (uiState.userProfile?.isPremium == true) {
                                    Box(
                                        modifier = Modifier
                                            .shadow(4.dp, CircleShape)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color(0xFFFBBF24), Color(0xFFD97706))
                                                )
                                            )
                                            .border(0.75.dp, Color.White.copy(alpha = 0.60f), CircleShape)
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("PRO ✨", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }

                                // Search Pill
                                Row(
                                    modifier = Modifier
                                        .shadow(6.dp, CircleShape, spotColor = Color.Black.copy(alpha = 0.5f))
                                        .clip(CircleShape)
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color(0xEB141726),
                                                    Color(0xF8080910),
                                                )
                                            )
                                        )
                                        .border(
                                            BorderStroke(
                                                1.dp,
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color.White.copy(alpha = 0.24f),
                                                        Color.White.copy(alpha = 0.08f),
                                                        Color.White.copy(alpha = 0.03f),
                                                        Color.White.copy(alpha = 0.14f),
                                                    )
                                                )
                                            ),
                                            CircleShape
                                        )
                                        .clickable { showSettingsSearch = true }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                ) {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = "Search",
                                        tint = Color.White.copy(alpha = 0.65f),
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        "Search…",
                                        color = Color.White.copy(alpha = 0.65f),
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }
                        }

                        // Sub-tab Breadcrumb Indicator when not on Overview dashboard
                        if (!isDashboard) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                val backInter = remember { MutableInteractionSource() }
                                val backHovered by backInter.collectIsHoveredAsState()
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(if (backHovered) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.08f))
                                        .border(
                                            0.75.dp,
                                            if (backHovered) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.16f),
                                            CircleShape
                                        )
                                        .clickable(
                                            interactionSource = backInter,
                                            indication = null,
                                            onClick = {
                                                selectedTab = SettingsTab.Profile
                                                viewModel.onTabSelected(SettingsTab.Profile)
                                                if (uiState.showProfileAccount) {
                                                    viewModel.closeProfileAccount()
                                                }
                                            }
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back to Overview",
                                        tint = if (backHovered) Color.White else AppColors.textMuted,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }

                                Text(
                                    "Overview",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = AppColors.textMuted,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable {
                                            selectedTab = SettingsTab.Profile
                                            viewModel.onTabSelected(SettingsTab.Profile)
                                            if (uiState.showProfileAccount) {
                                                viewModel.closeProfileAccount()
                                            }
                                        }
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                )

                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.30f),
                                    modifier = Modifier.size(13.dp),
                                )

                                if (currentNavItem != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color(0xEB141726),
                                                        Color(0xF8080910),
                                                    )
                                                )
                                            )
                                            .border(
                                                BorderStroke(
                                                    1.dp,
                                                    Brush.verticalGradient(
                                                        listOf(
                                                            currentNavItem.iconColor.copy(alpha = 0.65f),
                                                            Color.White.copy(alpha = 0.08f),
                                                        )
                                                    )
                                                ),
                                                CircleShape
                                            )
                                            .padding(horizontal = 10.dp, vertical = 3.dp),
                                    ) {
                                        if (currentNavItem.useBeliIcon) {
                                            Text("฿", color = currentNavItem.iconColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        } else {
                                            Icon(currentNavItem.icon, contentDescription = null, tint = currentNavItem.iconColor, modifier = Modifier.size(13.dp))
                                        }
                                        Text(currentNavItem.label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        highlightedSearchEntry?.takeIf { it.tab == selectedTab }?.let { entry ->
                            SettingsSearchHighlight(
                                entry = entry,
                                onDismiss = { highlightedSearchEntry = null },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                            )
                        }

                        SettingsContent(
                            selectedTab = selectedTab,
                            uiState = uiState,
                            navItems = navItems,
                            onLogout = onLogout,
                            viewModel = viewModel,
                            onOpenHomeLayout = onOpenHomeLayout,
                            isLoggingOut = isLoggingOut,
                            onTabSelect = { tab ->
                                selectedTab = tab
                                viewModel.onTabSelected(tab)
                            },
                            modifier = Modifier
                                .then(
                                    if (isShopTab || isExtensionsTab) {
                                        Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                    } else {
                                        Modifier.fillMaxWidth()
                                    },
                                )
                                .padding(
                                    top = 0.dp,
                                    bottom = if (isShopTab || isExtensionsTab) 24.dp else 160.dp,
                                ),
                        )
                    }
                }
            } else {
                // Mobile: List menu with navigation to detail screens
                val showProfileAccount = uiState.showProfileAccount
                val showDetail = uiState.mobileSettingsDetailTab
                val mobileTarget = when {
                    showProfileAccount -> MobileSettingsTarget.Account
                    showDetail != null -> MobileSettingsTarget.Detail(showDetail)
                    else -> MobileSettingsTarget.List
                }

                AnimatedContent(
                    targetState = mobileTarget,
                    transitionSpec = {
                        fadeIn(tween(200)) togetherWith fadeOut(tween(200))
                    },
                    label = "mobile_settings",
                ) { screen ->
                    when (screen) {
                        MobileSettingsTarget.Account -> MobileProfileAccountDetail(
                            uiState = uiState,
                            viewModel = viewModel,
                            onBack = { viewModel.closeProfileAccount() },
                        )

                        is MobileSettingsTarget.Detail -> MobileSettingsDetail(
                            tab = screen.tab,
                            navItems = navItems,
                            uiState = uiState,
                            onBack = { viewModel.closeMobileSettingsDetail() },
                            onLogout = onLogout,
                            viewModel = viewModel,
                            onOpenHomeLayout = onOpenHomeLayout,
                        )

                        MobileSettingsTarget.List -> MobileSettingsList(
                            navItems = navItems.filter { it.tab != SettingsTab.Profile },
                            uiState = uiState,
                            onLogout = onLogout,
                            isLoggingOut = isLoggingOut,
                            onBuyPremium = { viewModel.startPremiumCheckout(uriHandler::openUri) },
                            onRetry = { viewModel.refresh() },
                            onProfileClick = { viewModel.openProfileAccount() },
                            onSearchClick = { showSettingsSearch = true },
                            onItemClick = {
                                viewModel.openMobileSettingsDetail(it)
                                viewModel.onTabSelected(it)
                            },
                        )
                    }
                }
            }
            if (!isLargeScreen) {
                highlightedSearchEntry?.let { entry ->
                    SettingsSearchHighlight(
                        entry = entry,
                        onDismiss = { highlightedSearchEntry = null },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 62.dp, start = 16.dp, end = 16.dp)
                            .zIndex(4f),
                    )
                }
            }
        }

        if (showSettingsSearch) {
            SettingsSearchDialog(
                onDismiss = { showSettingsSearch = false },
                onSelect = { entry ->
                    showSettingsSearch = false
                    highlightedSearchEntry = entry
                    selectedTab = entry.tab
                    viewModel.onTabSelected(entry.tab)
                    if (entry.tab == SettingsTab.Profile) {
                        viewModel.openProfileAccount()
                    } else {
                        viewModel.openMobileSettingsDetail(entry.tab)
                    }
                },
            )
        }

        // Confirmation Dialogs
        if (uiState.showClearCacheConfirm) {
            ConfirmDialog(
                title = strings.clearFontCache,
                message = strings.clearFontCacheMessage,
                confirmLabel = strings.clear,
                onConfirm = {
                    viewModel.setShowClearCacheConfirm(false)
                    viewModel.clearFontCache()
                },
                onDismiss = { viewModel.setShowClearCacheConfirm(false) }
            )
        }

        uiState.deleteAnimeId?.let { animeId ->
            ConfirmDialog(
                title = strings.deleteDownloads,
                message = strings.deleteDownloadsMessage(uiState.deleteAnimeTitle ?: strings.thisAnime),
                confirmLabel = strings.delete,
                onConfirm = {
                    viewModel.setDeleteAnime(null, null)
                    viewModel.deleteAnimeDownloads(animeId)
                },
                onDismiss = { viewModel.setDeleteAnime(null, null) }
            )
        }
    }
}

@Composable
private fun SettingsSearchHighlight(
    entry: SettingsSearchEntry,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(AppColors.accent.copy(alpha = 0.14f))
            .border(1.dp, AppColors.accent.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Default.Search, contentDescription = null, tint = AppColors.accent)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(entry.title, color = TEXT, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text("Opened in ${entry.category}", color = MUTED, fontSize = 11.sp)
        }
        IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = MUTED)
        }
    }
}

private fun localizedSettingsMessage(message: String, strings: AppStrings): String = when (message) {
    "Settings saved successfully" -> strings.preferencesSavedSuccessfully
    "Failed to save settings" -> strings.failedToSavePreferences
    "Failed to load settings" -> strings.failedToLoadPreferences
    "Failed to load user profile" -> strings.failedToLoadUserProfile
    "Server priority saved" -> strings.serverPrioritySaved
    "Reset to default priority" -> strings.resetToDefaultPriority
    else -> message
}

@Composable
private fun SettingsSearchDialog(
    onDismiss: () -> Unit,
    onSelect: (SettingsSearchEntry) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val results = remember(query) { searchSettings(query) }
    val focusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val focusManager = LocalFocusManager.current

    // Category → color mapping for result icons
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
                .padding(horizontal = 16.dp, vertical = 48.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (AppColors.background == Color.Black) Color(0xFF111111) else AppColors.surface)
                    .border(1.dp, AppColors.border, RoundedCornerShape(24.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // ── Pill search field ──────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(27.dp))
                        .background(AppColors.surfaceVariant)
                        .border(1.dp, AppColors.border, RoundedCornerShape(27.dp))
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = AppColors.accent,
                        modifier = Modifier.size(22.dp),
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
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(AppColors.border)
                                .clickable { query = "" },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = AppColors.textMuted,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(AppColors.border.copy(alpha = 0.5f))
                                .clickable { focusManager.safeClearFocus(force = true); onDismiss() }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Text("Esc", color = AppColors.textMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // ── Results / hint ─────────────────────────────────────────
                if (query.isBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "QUICK ACCESS",
                            color = AppColors.textMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
                        )
                        listOf(
                            "player" to Icons.Default.PlayArrow,
                            "appearance" to Icons.Default.Palette,
                            "downloads" to Icons.Default.Download,
                            "servers" to Icons.Default.Dns,
                        ).forEach { (kw, icon) ->
                            val col = categoryColor(kw)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { query = kw }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(col.copy(alpha = 0.16f)),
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
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = AppColors.textMuted,
                                    modifier = Modifier.size(16.dp),
                                )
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
                            Icons.Default.SearchOff,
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
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            "${results.size} RESULT${if (results.size != 1) "S" else ""}",
                            color = AppColors.textMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
                        )
                        results.forEach { entry ->
                            val col = categoryColor(entry.category)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AppColors.surfaceVariant.copy(alpha = 0.6f))
                                    .clickable { onSelect(entry) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(col.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Default.Settings,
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
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(col.copy(alpha = 0.12f))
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
        kotlinx.coroutines.delay(100)
        try { focusRequester.requestFocus() } catch (_: Exception) {}
    }
}

@Composable
private fun SettingsNavLeadingIcon(
    item: SettingsNavItem,
    tint: Color,
    size: androidx.compose.ui.unit.Dp,
) {
    if (item.useBeliIcon) {
        BerryIcon(size = size, color = tint)
    } else {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size),
        )
    }
}

// ── Sidebar ─────────────────────────────────────────────────────────────────────
@Composable
private fun Sidebar(
    navItems: List<SettingsNavItem>,
    selectedTab: SettingsTab,
    onTabSelect: (SettingsTab) -> Unit,
    uiState: SettingsUiState,
    onLogout: () -> Unit,
    isLoggingOut: Boolean,
    onBuyPremium: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val uriHandler = LocalUriHandler.current
    val scroll = rememberScrollState()
    val displayPlatform = PlatformName
        .let { p ->
            if (p.lowercase() == "macos") "macOS"
            else p.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }

    val accountTabs = setOf(
        SettingsTab.Profile, SettingsTab.Shop, SettingsTab.Berries, SettingsTab.Level,
    )
    val appTabs = setOf(
        SettingsTab.Servers, SettingsTab.Extensions, SettingsTab.Preferences, SettingsTab.Appearance,
    )
    val dataTabs = setOf(
        SettingsTab.Sync, SettingsTab.Backup, SettingsTab.Discord, SettingsTab.Storage, SettingsTab.Status,
    )
    val securityTabs = setOf(
        SettingsTab.Sessions, SettingsTab.Security, SettingsTab.Notifications, SettingsTab.Developer,
    )

    fun groupItems(tabs: Set<SettingsTab>) = navItems.filter { it.tab in tabs }

    val railBg = if (AppColors.isDark) {
        Color(0xFF0A0A0E)
    } else {
        BG_HOVER.copy(alpha = 0.72f)
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(railBg)
            .padding(horizontal = 12.dp, vertical = 14.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scroll),
        ) {
            SettingsSidebarProfile(
                uiState = uiState,
                onOpenProfile = { onTabSelect(SettingsTab.Profile) },
            )

            Spacer(Modifier.height(14.dp))

            SettingsNavGroup(title = "Account", items = groupItems(accountTabs), selectedTab, onTabSelect)
            SettingsNavGroup(title = "App", items = groupItems(appTabs), selectedTab, onTabSelect)
            SettingsNavGroup(title = "Data", items = groupItems(dataTabs), selectedTab, onTabSelect)
            SettingsNavGroup(title = "System", items = groupItems(securityTabs), selectedTab, onTabSelect)

            Spacer(Modifier.height(10.dp))
            SupportAndGiveawaysSection(modifier = Modifier.padding(vertical = 4.dp))

            if (uiState.userProfile?.isPremium != true) {
                PremiumSidebarRow(uiState = uiState, onBuyPremium = onBuyPremium)
            }

            SettingsSidebarAction(
                icon = Icons.Default.Favorite,
                label = "Donate",
                color = Color(0xFFE91E63),
                onClick = { uriHandler.openUri("https://anisurge.lol/donate") },
            )
            SettingsSidebarAction(
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                label = strings.logout,
                color = Color(0xFFE50914),
                loading = isLoggingOut,
                onClick = onLogout,
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        HorizontalDivider(color = BORDER, thickness = 0.5.dp)
        AppStatsSection(
            version = "$AppVersion+$AppBuildNumber",
            platform = displayPlatform,
            userId = uiState.userProfile?.id ?: "Not logged in",
            modifier = Modifier.padding(start = 4.dp, top = 10.dp, bottom = 2.dp),
        )
    }
}

@Composable
private fun SettingsSidebarProfile(
    uiState: SettingsUiState,
    onOpenProfile: () -> Unit,
) {
    val user = uiState.userProfile
    val name = user?.displayName?.takeIf { it.isNotBlank() }
        ?: user?.username?.takeIf { it.isNotBlank() }
        ?: "Guest"
    val email = user?.email?.takeIf { it.isNotBlank() } ?: "Not signed in"
    val accent = AppColors.accent

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        accent.copy(alpha = 0.22f),
                        Color(0xFF141420),
                    ),
                ),
            )
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenProfile)
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (user != null) {
                com.r3ap3redit.anisurgex.ui.ProfileAvatar(
                    url = user.effectiveAvatar,
                    avatarSize = 44.dp,
                    frameUrl = user.equippedFrameUrl,
                    frameCacheKey = user.equippedFrameItemId,
                    showBundledTestFrame = false,
                    contentDescription = name,
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Person, null, tint = accent, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    name,
                    color = TEXT,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    email,
                    color = MUTED,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 1.dp),
                )
            }
            Icon(
                Icons.Default.Settings,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun SettingsNavGroup(
    title: String,
    items: List<SettingsNavItem>,
    selectedTab: SettingsTab,
    onTabSelect: (SettingsTab) -> Unit,
) {
    if (items.isEmpty()) return
    Text(
        title.uppercase(),
        color = MUTED,
        fontSize = 10.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(start = 8.dp, top = 14.dp, bottom = 6.dp),
    )
    items.forEach { item ->
        SettingsNavRow(
            item = item,
            selected = selectedTab == item.tab,
            onClick = { onTabSelect(item.tab) },
        )
    }
}

@Composable
private fun SettingsNavRow(
    item: SettingsNavItem,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bg by animateColorAsState(
        targetValue = when {
            selected -> item.iconColor.copy(alpha = 0.22f)
            else -> Color.Transparent
        },
        animationSpec = tween(140),
        label = "settings_nav_bg",
    )
    val borderColor = if (selected) item.iconColor.copy(alpha = 0.45f) else Color.Transparent
    val labelColor = if (selected) TEXT else MUTED

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingsIconBadge(
            icon = item.icon,
            color = item.iconColor,
            size = 34.dp,
            iconSize = 17.dp,
            useBeli = item.useBeliIcon,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            item.label,
            color = labelColor,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Box(
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(item.iconColor)
            )
        }
    }
}

@Composable
private fun SettingsSidebarAction(
    icon: ImageVector,
    label: String,
    color: Color,
    loading: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = !loading, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (loading) {
            Box(
                Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(SETTINGS_ICON_R))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    color = color,
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                )
            }
        } else {
            SettingsIconBadge(icon = icon, color = color, size = 32.dp, iconSize = 16.dp)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(label, color = color, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun PremiumSidebarRow(
    uiState: SettingsUiState,
    onBuyPremium: () -> Unit,
) {
    if (uiState.userProfile?.isPremium == true) return
    SettingsSidebarAction(
        icon = Icons.Default.WorkspacePremium,
        label = "Buy Premium",
        color = Color(0xFFFFD54F),
        loading = uiState.isStartingPremiumCheckout,
        onClick = onBuyPremium,
    )
}

@Composable
private fun AppStatItem(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 3.dp)) {
        Text(label.uppercase(), color = MUTED, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp)
        Text(
            value,
            color = TEXT.copy(alpha = 0.85f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AppStatsSection(
    version: String,
    platform: String,
    userId: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(vertical = 8.dp)) {
        Text(
            "App Stats",
            color = MUTED,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.2.sp,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        AppStatItem("Client Version", version)
        AppStatItem("Platform", platform)
        AppStatItem("User ID", userId)
    }
}

// ── Mobile Settings List ───────────────────────────────────────────────────────
@Composable
private fun MobileSettingsList(
    navItems: List<SettingsNavItem>,
    uiState: SettingsUiState,
    onLogout: () -> Unit,
    onItemClick: (SettingsTab) -> Unit,
    onProfileClick: () -> Unit = {},
    isLoggingOut: Boolean = false,
    onBuyPremium: () -> Unit,
    onRetry: () -> Unit = {},
    onSearchClick: () -> Unit = {},
) {
    val uriHandler = LocalUriHandler.current
    var showLogoutConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BG)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "Settings",
                color = AppColors.text,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Berries Balance Pill
                uiState.userProfile?.let { user ->
                    Row(
                        modifier = Modifier
                            .shadow(2.dp, RoundedCornerShape(999.dp))
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF1B1C27), Color(0xFF111218))
                                )
                            )
                            .border(0.75.dp, Color(0xFFFFD54F).copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                            .clickable { onItemClick(SettingsTab.Berries) }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text("฿", color = Color(0xFFFFD54F), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "${user.coins}",
                            color = AppColors.text,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Search Glass Button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x22FFFFFF),
                                    Color(0x0EFFFFFF),
                                )
                            )
                        )
                        .border(
                            BorderStroke(
                                0.75.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x40FFFFFF),
                                        Color(0x12FFFFFF),
                                    )
                                )
                            ),
                            CircleShape
                        )
                        .clickable(onClick = onSearchClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Search settings",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
        }

        // Profile Card at the Top
        if (uiState.isOffline && uiState.userProfile == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(BG_CARD)
                    .padding(20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.WifiOff,
                        contentDescription = null,
                        tint = MUTED,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Internet connection lost", color = MUTED, fontSize = 14.sp)
                    TextButton(onClick = onRetry) {
                        Text("Retry", color = TEXT, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else if (uiState.userProfile != null) {
            ProfileSummaryCard(
                user = uiState.userProfile,
                onClick = onProfileClick,
                showChevron = true,
            )
        } else if (uiState.isLoadingProfile) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = AppColors.accent, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            }
        }

        // iOS Bento Widgets Grid (Store, Berries, Servers, Playback)
        IosSettingsBentoGrid(
            uiState = uiState,
            onItemClick = onItemClick,
        )

        // Quick Controls Circle Row (Theme, Sync, Level, Storage, Status)
        IosQuickControlsRow(
            onItemClick = onItemClick,
        )

        if (uiState.userProfile?.isPremium != true) {
            MobileSettingsItem(
                icon = Icons.Default.WorkspacePremium,
                label = "Buy Premium",
                tint = Color(0xFFFFD54F),
                isLoading = uiState.isStartingPremiumCheckout,
                onClick = onBuyPremium,
            )
        }
        PremiumBenefitsDropdown()

        // ── Grouped Categorized Navigation Cards ──
        val accountGroup = navItems.filter {
            it.tab in listOf(SettingsTab.Shop, SettingsTab.Berries, SettingsTab.Level, SettingsTab.Sessions)
        }
        val playbackGroup = navItems.filter {
            it.tab in listOf(SettingsTab.Preferences, SettingsTab.Servers, SettingsTab.Extensions, SettingsTab.Sync)
        }
        val appGroup = navItems.filter {
            it.tab in listOf(SettingsTab.Appearance, SettingsTab.Storage, SettingsTab.Backup, SettingsTab.Discord)
        }
        val systemGroup = navItems.filter {
            it.tab in listOf(SettingsTab.Status, SettingsTab.Notifications, SettingsTab.Developer)
        }

        if (accountGroup.isNotEmpty()) {
            Text(
                "Account & Rewards",
                color = TEXT,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp),
            )
            MobileSettingsCardGroup(items = accountGroup, onItemClick = onItemClick)
        }

        if (playbackGroup.isNotEmpty()) {
            Text(
                "Playback & Streaming",
                color = TEXT,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp),
            )
            MobileSettingsCardGroup(items = playbackGroup, onItemClick = onItemClick)
        }

        if (appGroup.isNotEmpty()) {
            Text(
                "Customization",
                color = TEXT,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp),
            )
            MobileSettingsCardGroup(items = appGroup, onItemClick = onItemClick)
        }

        if (systemGroup.isNotEmpty()) {
            Text(
                "System & Info",
                color = TEXT,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp),
            )
            MobileSettingsCardGroup(items = systemGroup, onItemClick = onItemClick)
        }

        SupportAndGiveawaysSection()

        // Logout
        MobileSettingsItem(
            icon = Icons.AutoMirrored.Filled.ExitToApp,
            label = "Logout",
            tint = Color(0xFFE50914),
            onClick = { showLogoutConfirm = true },
            isLoading = isLoggingOut,
        )

        MobileSettingsItem(
            icon = Icons.Default.Favorite,
            label = "Donate",
            tint = Color(0xFFE91E63),
            onClick = { uriHandler.openUri("https://anisurge.lol/donate") },
        )

        HorizontalDivider(thickness = 0.5.dp, color = BORDER)

        // App Stats
        val displayPlatform = PlatformName
            .let { p ->
                if (p.lowercase() == "macos") "macOS"
                else p.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }

        AppStatsSection(
            version = "$AppVersion+$AppBuildNumber",
            platform = displayPlatform,
            userId = uiState.userProfile?.id ?: "Not logged in",
        )

        Spacer(modifier = Modifier.height(100.dp))
    }

    if (showLogoutConfirm) {
        ConfirmDialog(
            title = "Log Out",
            message = "Are you sure you want to log out of Anisurge?",
            confirmLabel = "Log Out",
            onConfirm = {
                showLogoutConfirm = false
                onLogout()
            },
            onDismiss = { showLogoutConfirm = false },
        )
    }
}

@Composable
private fun MobileSettingsCardGroup(
    items: List<SettingsNavItem>,
    onItemClick: (SettingsTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = Color.Black.copy(alpha = 0.55f),
                spotColor = Color.Black.copy(alpha = 0.75f),
            )
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF161722),
                        Color(0xFF11121A),
                    ),
                ),
            )
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.16f),
                        Color.White.copy(alpha = 0.03f),
                    ),
                ),
                RoundedCornerShape(20.dp),
            ),
    ) {
        items.forEachIndexed { index, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onItemClick(item.tab) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .shadow(2.dp, RoundedCornerShape(10.dp), ambientColor = Color.Black.copy(alpha = 0.45f))
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    item.iconColor.copy(alpha = 0.22f),
                                    Color(0xFF0F1017),
                                ),
                            ),
                        )
                        .border(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    item.iconColor.copy(alpha = 0.45f),
                                    item.iconColor.copy(alpha = 0.12f),
                                ),
                            ),
                            RoundedCornerShape(10.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (item.useBeliIcon) {
                        Text(
                            "฿",
                            color = item.iconColor,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    } else {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = item.iconColor,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        item.label,
                        color = TEXT,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (!item.detailSubtitle.isNullOrBlank()) {
                        Text(
                            item.detailSubtitle,
                            color = MUTED,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 1.dp),
                        )
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MUTED.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp),
                )
            }

            if (index < items.lastIndex) {
                SettingsRowDivider(
                    modifier = Modifier.padding(start = 58.dp, end = 12.dp),
                )
            }
        }
    }
}

// ── iOS Bento Grid Widgets (Inspired by iOS Widget Grid UI) ────────────────
@Composable
private fun IosSettingsBentoGrid(
    uiState: SettingsUiState,
    onItemClick: (SettingsTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val user = uiState.userProfile
    val isDark = AppColors.isDark
    val shopAccent = Color(0xFF8B5CF6)
    val berriesAccent = Color(0xFFF59E0B)
    val playbackAccent = Color(0xFF3B82F6)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Left Column: Tall Featured Bento Widget (Store & Cosmetics)
        Box(
            modifier = Modifier
                .weight(1f)
                .height(216.dp)
                .shadow(
                    elevation = 7.dp,
                    shape = RoundedCornerShape(24.dp),
                    ambientColor = Color.Black.copy(alpha = 0.55f),
                    spotColor = Color.Black.copy(alpha = 0.75f),
                )
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            shopAccent.copy(alpha = if (isDark) 0.22f else 0.12f),
                            Color(0xFF13141D),
                        ),
                    ),
                )
                .border(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(
                            shopAccent.copy(alpha = 0.55f),
                            Color.White.copy(alpha = 0.05f),
                        ),
                    ),
                    RoundedCornerShape(24.dp),
                )
                .clickable { onItemClick(SettingsTab.Shop) }
                .padding(16.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .shadow(2.dp, RoundedCornerShape(12.dp), ambientColor = Color.Black.copy(alpha = 0.45f))
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        shopAccent.copy(alpha = 0.35f),
                                        Color(0xFF0F1017),
                                    ),
                                ),
                            )
                            .border(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        shopAccent.copy(alpha = 0.6f),
                                        shopAccent.copy(alpha = 0.15f),
                                    ),
                                ),
                                RoundedCornerShape(12.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.ShoppingBag,
                            contentDescription = null,
                            tint = shopAccent,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .shadow(2.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.45f))
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xEB141726),
                                        Color(0xF8080910),
                                    ),
                                ),
                            )
                            .border(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.24f),
                                        Color.White.copy(alpha = 0.06f),
                                    ),
                                ),
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = AppColors.textMuted,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Column {
                    Text(
                        "Store &\nCosmetics",
                        color = AppColors.text,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 21.sp,
                        letterSpacing = (-0.3).sp,
                    )
                    Text(
                        "Frames & Stickers",
                        color = AppColors.textMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 3.dp),
                    )
                }
            }
        }

        // Right Column: Stacked 2 Bento Widgets
        Column(
            modifier = Modifier
                .weight(1f)
                .height(216.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top Right: Berries & Rewards
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = Color.Black.copy(alpha = 0.5f),
                        spotColor = Color.Black.copy(alpha = 0.7f),
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                berriesAccent.copy(alpha = if (isDark) 0.20f else 0.10f),
                                Color(0xFF13141D),
                            ),
                        ),
                    )
                    .border(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                berriesAccent.copy(alpha = 0.5f),
                                Color.White.copy(alpha = 0.05f),
                            ),
                        ),
                        RoundedCornerShape(20.dp),
                    )
                    .clickable { onItemClick(SettingsTab.Berries) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .shadow(2.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.45f))
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            berriesAccent.copy(alpha = 0.35f),
                                            Color(0xFF0F1017),
                                        ),
                                    ),
                                )
                                .border(
                                    1.dp,
                                    Brush.verticalGradient(
                                        listOf(
                                            berriesAccent.copy(alpha = 0.6f),
                                            berriesAccent.copy(alpha = 0.15f),
                                        ),
                                    ),
                                    CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "฿",
                                color = berriesAccent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = AppColors.textMuted,
                            modifier = Modifier.size(16.dp),
                        )
                    }

                    Column {
                        Text(
                            "Berries & Rewards",
                            color = AppColors.text,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            "฿ ${user?.coins ?: 0} • Claim Daily",
                            color = Color(0xFFFFD54F),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 1.dp),
                        )
                    }
                }
            }

            // Bottom Right: Playback & Audio
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = Color.Black.copy(alpha = 0.5f),
                        spotColor = Color.Black.copy(alpha = 0.7f),
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                playbackAccent.copy(alpha = if (isDark) 0.20f else 0.10f),
                                Color(0xFF13141D),
                            ),
                        ),
                    )
                    .border(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                playbackAccent.copy(alpha = 0.5f),
                                Color.White.copy(alpha = 0.05f),
                            ),
                        ),
                        RoundedCornerShape(20.dp),
                    )
                    .clickable { onItemClick(SettingsTab.Preferences) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .shadow(2.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.45f))
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            playbackAccent.copy(alpha = 0.35f),
                                            Color(0xFF0F1017),
                                        ),
                                    ),
                                )
                                .border(
                                    1.dp,
                                    Brush.verticalGradient(
                                        listOf(
                                            playbackAccent.copy(alpha = 0.6f),
                                            playbackAccent.copy(alpha = 0.15f),
                                        ),
                                    ),
                                    CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = playbackAccent,
                                modifier = Modifier.size(16.dp),
                            )
                        }

                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = AppColors.textMuted,
                            modifier = Modifier.size(16.dp),
                        )
                    }

                    Column {
                        Text(
                            "Playback & Audio",
                            color = AppColors.text,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            "Auto-skip, subs & speed",
                            color = AppColors.textMuted,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 1.dp),
                        )
                    }
                }
            }
        }
    }
}

// ── Quick Controls Circle Row ────────────────────────────────────────────────
@Composable
private fun IosQuickControlsRow(
    onItemClick: (SettingsTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val quickItems = remember {
        listOf(
            Triple(SettingsTab.Appearance, "Theme", Pair(Icons.Default.Visibility, Color(0xFFA855F7))),
            Triple(SettingsTab.Sync, "Sync", Pair(Icons.Default.Sync, Color(0xFF14B8A6))),
            Triple(SettingsTab.Level, "Level", Pair(Icons.Default.EmojiEvents, Color(0xFFEAB308))),
            Triple(SettingsTab.Storage, "Storage", Pair(Icons.Default.Storage, Color(0xFF0EA5E9))),
            Triple(SettingsTab.Status, "Status", Pair(Icons.Default.Info, Color(0xFF22C55E))),
        )
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            "Quick Controls",
            color = AppColors.text,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.3).sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 10.dp),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            quickItems.forEach { (tab, label, iconInfo) ->
                val (icon, bgTint) = iconInfo
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onItemClick(tab) }
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .shadow(
                                elevation = 4.dp,
                                shape = CircleShape,
                                ambientColor = Color.Black.copy(alpha = 0.55f),
                                spotColor = Color.Black.copy(alpha = 0.75f),
                            )
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF222433),
                                        Color(0xFF13141D),
                                    ),
                                ),
                            )
                            .border(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        bgTint.copy(alpha = 0.6f),
                                        Color.White.copy(alpha = 0.08f),
                                    ),
                                ),
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(bgTint.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                icon,
                                contentDescription = label,
                                tint = bgTint,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Text(
                        label,
                        color = AppColors.text,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MobileSettingsItem(
    icon: ImageVector,
    label: String,
    useBeliIcon: Boolean = false,
    tint: Color = TEXT,
    isLoading: Boolean = false,
    onClick: () -> Unit,
    subtitle: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .shadow(
                elevation = 5.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = Color.Black.copy(alpha = 0.5f),
                spotColor = Color.Black.copy(alpha = 0.7f),
            )
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF161722),
                        Color(0xFF11121A),
                    ),
                ),
            )
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.16f),
                        Color.White.copy(alpha = 0.03f),
                    ),
                ),
                RoundedCornerShape(20.dp),
            )
            .clickable(
                onClick = if (isLoading) ({}) else onClick,
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isLoading) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    color = tint,
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                )
            }
        } else {
            SettingsIconBadge(
                icon = icon,
                color = tint,
                size = 40.dp,
                iconSize = 20.dp,
                useBeli = useBeliIcon,
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                label,
                color = TEXT,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    color = MUTED,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 1.dp),
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MUTED,
            modifier = Modifier.size(20.dp),
        )
    }
}

// ── iOS Inline Mobile Header (Pinned at Top) ──────────────────────────────────────────
@Composable
private fun IosPageHeader(
    title: String,
    subtitle: String = "",
    icon: ImageVector? = null,
    useBeliIcon: Boolean = false,
    iconColor: Color = AppColors.accent,
    onBack: () -> Unit,
    trailingContent: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xF511131E),
                        Color(0xEB0A0B12),
                    )
                )
            )
            .statusBarsPadding(),
    ) {
        // Subtle top gloss sheen line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.15f),
                            Color.White.copy(alpha = 0.05f),
                            Color.Transparent,
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Left: Back Button + Title Section
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp),
            ) {
                // Tactile Circular Glass Back Button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x22FFFFFF),
                                    Color(0x0EFFFFFF),
                                )
                            )
                        )
                        .border(
                            BorderStroke(
                                0.75.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x40FFFFFF),
                                        Color(0x12FFFFFF),
                                    )
                                )
                            ),
                            CircleShape
                        )
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(17.dp),
                    )
                }

                // Illuminated Icon Well
                if (icon != null || useBeliIcon) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        iconColor.copy(alpha = 0.24f),
                                        iconColor.copy(alpha = 0.08f),
                                    )
                                )
                            )
                            .border(
                                BorderStroke(
                                    0.75.dp,
                                    Brush.verticalGradient(
                                        listOf(
                                            iconColor.copy(alpha = 0.50f),
                                            iconColor.copy(alpha = 0.15f),
                                        )
                                    )
                                ),
                                RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (useBeliIcon) {
                            Text(
                                "฿",
                                color = iconColor,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        } else if (icon != null) {
                            Icon(
                                icon,
                                contentDescription = null,
                                tint = iconColor,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                // Title & Subtitle Stack
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            color = AppColors.textMuted.copy(alpha = 0.85f),
                            fontSize = 11.5.sp,
                            letterSpacing = (-0.1).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 0.5.dp),
                        )
                    }
                }
            }

            // Trailing actions if any
            if (trailingContent != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(start = 8.dp),
                ) {
                    trailingContent()
                }
            }
        }

        // Bottom hairline border separator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.6.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.16f),
                            Color.White.copy(alpha = 0.06f),
                            Color.Transparent,
                        )
                    )
                )
        )
    }
}

// ── Mobile Settings Detail ─────────────────────────────────────────────────────
@Composable
private fun MobileSettingsDetail(
    tab: SettingsTab,
    navItems: List<SettingsNavItem>,
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    viewModel: SettingsViewModel,
    onOpenHomeLayout: () -> Unit,
) {
    val navItem = navItems.find { it.tab == tab }
    val uriHandler = LocalUriHandler.current
    val pickPfp = com.r3ap3redit.anisurgex.platform.rememberProfileImagePicker(viewModel::onCustomPfpPicked)
    val isShopTab = tab is SettingsTab.Shop
    val isExtensionsTab = tab is SettingsTab.Extensions
    var exSortDialog by remember { mutableStateOf(false) }
    var exRuntimeDialog by remember { mutableStateOf(false) }
    var exRepoDialog by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(BG)
    ) {
        // Pinned Top Header (Always visible, never disappears on scroll)
        IosPageHeader(
            title = navItem?.label ?: "",
            subtitle = navItem?.tab?.let { settingsNavSubtitle(it) } ?: "",
            icon = navItem?.icon ?: Icons.Default.Settings,
            useBeliIcon = navItem?.useBeliIcon ?: false,
            iconColor = navItem?.tab?.let { settingsIconColor(it) } ?: AppColors.accent,
            onBack = onBack,
            trailingContent = if (isExtensionsTab) {
                {
                    ExtensionsSettingsButton(
                        Icons.AutoMirrored.Filled.Sort,
                        "Sort",
                        onClick = { exSortDialog = true },
                    )
                    ExtensionsSettingsButton(Icons.Default.Build, "Runtime", onClick = { exRuntimeDialog = true })
                    ExtensionsSettingsButton(Icons.Default.Settings, "Repos", onClick = { exRepoDialog = true })
                }
            } else null,
        )

        // Content Area fills the rest of the screen viewport
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(
                    if (!isShopTab && !isExtensionsTab) Modifier.verticalScroll(rememberScrollState()) else Modifier,
                )
                .padding(horizontal = if (isExtensionsTab) 0.dp else 20.dp)
                .padding(top = 8.dp, bottom = 32.dp),
        ) {
                when (tab) {
                    is SettingsTab.Profile -> MobileProfileContent(
                        uiState = uiState,
                        onRetry = { viewModel.refresh() },
                        onPickCustomPfp = pickPfp,
                        onEquipFrame = viewModel::equipShopFrame,
                        onEditProfile = viewModel::openProfileAccount,
                        onBuyPremium = { viewModel.startPremiumCheckout(uriHandler::openUri) },
                    )

                    is SettingsTab.Shop -> ShopSettingsTab(
                        uiState = uiState,
                        onRefresh = viewModel::loadShop,
                        onLoadMore = viewModel::loadMoreShop,
                        onKindChange = viewModel::setShopKind,
                        onPurchase = viewModel::purchaseShopItem,
                        modifier = Modifier.fillMaxSize(),
                        showPageHeader = false,
                    )

                    is SettingsTab.Berries -> BerriesSettingsTab(
                        uiState = uiState,
                        onCodeChange = viewModel::setRedeemCodeDraft,
                        onRedeem = viewModel::redeemShopCode,
                        onClaimDaily = viewModel::claimDailyReward,
                        onBuyPremium = { viewModel.startBerryPurchase(uriHandler::openUri) },
                        showPageHeader = false,
                    )

                    is SettingsTab.Level -> LevelSettingsTab(
                        uiState = uiState,
                        onClearClaimResult = viewModel::clearLevelClaimResult,
                        onRefresh = { viewModel.onTabSelected(SettingsTab.Level) },
                        onSaveNameColor = viewModel::saveNameColor,
                        onOpenNameColorPicker = { viewModel.setNameColorPickerOpen(true) },
                        showPageHeader = false,
                    )

                    is SettingsTab.Preferences -> MobilePreferencesContent(
                        uiState = uiState,
                        onAutoPlayChange = viewModel::setAutoPlay,
                        onAutoNextChange = viewModel::setAutoNext,
                        onSkipIntroChange = viewModel::setSkipIntro,
                        onSkipOutroChange = viewModel::setSkipOutro,
                        onIncludeHentaiChange = viewModel::setIncludeHentai,
                        onDefaultLangChange = viewModel::setDefaultLang,
                        onRememberAudioLangChange = viewModel::setRememberAudioLang,
                        onSyncPercentageChange = viewModel::setSyncPercentage,
                        onSubtitleSizeChange = viewModel::setSubtitleSize,
                        onDownloadPathChange = viewModel::setDownloadPath,
                        onAppLocaleChange = viewModel::setAppLocale,
                        onPlayerEnhancementsChange = viewModel::setPlayerEnhancements,
                        onResetPlayerEnhancements = viewModel::resetPlayerEnhancements,
                        onPlayerUtilitiesChange = viewModel::setPlayerUtilities,
                        onResetPlayerUtilities = viewModel::resetPlayerUtilities,
                        onSave = viewModel::saveSettings
                    )

                    is SettingsTab.Appearance -> AppearanceTab(
                        uiState = uiState,
                        onFloatingBottomNavChange = viewModel::setFloatingBottomNav,
                        onLiquidGlassBottomNavChange = viewModel::setLiquidGlassBottomNav,
                        onQuickActionMenuChange = viewModel::setQuickActionMenu,
                        onPreferRomajiAnimeTitlesChange = viewModel::setPreferRomajiAnimeTitles,
                        onShowFullAnimeTitlesChange = viewModel::setShowFullAnimeTitles,
                        onLegacyScheduleUiChange = viewModel::setLegacyScheduleUi,
                        onThemeSelected = viewModel::setThemeId,
                        onOpenHomeLayout = onOpenHomeLayout,
                        onCompactCardsChange = viewModel::setCompactCards,
                        onShowScoreBadgesChange = viewModel::setShowScoreBadges,
                        onHomeDesignChange = viewModel::setHomeDesign,
                        showPageHeader = false,
                    )

                    is SettingsTab.Sync -> SyncTab(
                        uiState = uiState,
                        onConnectMal = { viewModel.connectMal { url -> openUrl(url) } },
                        onDisconnectMal = viewModel::disconnectMal,
                        onConnectAnilist = { viewModel.connectAnilist { url -> openUrl(url) } },
                        onDisconnectAnilist = viewModel::disconnectAnilist,
                        onImportFromMAL = viewModel::importLibraryFromMal,
                        onImportFromAniList = viewModel::importLibraryFromAniList,
                        onSyncToMAL = viewModel::syncAllToMAL,
                        onSyncToAniList = viewModel::syncAllToAniList,
                        onAutoSyncChange = viewModel::setTrackerAutoSync,
                        showPageHeader = false,
                    )

                    is SettingsTab.Backup -> BackupTab(
                        uiState = uiState,
                        onCreateBackup = viewModel::createBackup,
                        onRestoreBackup = viewModel::restoreBackup,
                        onBackupError = viewModel::reportBackupError,
                        showPageHeader = false,
                    )

                    is SettingsTab.Connect -> ConnectTab(
                        uiState = uiState,
                        onConnectReanime = viewModel::connectReanime,
                        onDisconnectReanime = viewModel::disconnectReanime,
                        onConnectDiscord = { viewModel.connectDiscordAccount { url -> openUrl(url) } },
                        onDisconnectDiscord = viewModel::disconnectDiscordAccount,
                        onRefreshProfile = viewModel::loadUserProfile,
                        onSyncLibrary = viewModel::syncLibraryWithReanime,
                        onImportReanime = viewModel::importLibraryFromReanime,
                        onExportReanime = viewModel::exportLibraryToReanime,
                        onConnectLunar = { viewModel.connectLunar { url -> openUrl(url) } },
                        onDisconnectLunar = viewModel::disconnectLunar,
                        onImportLunar = viewModel::importLibraryFromLunar,
                        onExportLunar = viewModel::exportLibraryToLunar,
                        showPageHeader = false,
                    )

                    is SettingsTab.Discord -> {
                        DiscordRichPresenceTab(
                            uiState = uiState,
                            onConnect = { viewModel.setDiscordRichPresence(true) },
                            onDisconnect = { viewModel.setDiscordRichPresence(false) },
                            onStartLogin = viewModel::startDiscordLogin,
                            onRefreshConnection = viewModel::refreshDiscordConnection,
                            onConnectDiscordChannel = { viewModel.connectDiscordAccount { url -> openUrl(url) } },
                            onDisconnectDiscordChannel = viewModel::disconnectDiscordAccount,
                            showPageHeader = false,
                        )
                        if (uiState.showDiscordLoginDialog) {
                            DiscordLoginDialog(
                                onDismiss = viewModel::dismissDiscordLogin,
                                onToken = {
                                    viewModel.dismissDiscordLogin()
                                    viewModel.saveDiscordToken(it)
                                },
                            )
                        }
                    }

                    is SettingsTab.Community -> {
                        Box(Modifier.fillMaxSize())
                    }

                    is SettingsTab.Storage -> MobileStorageContent(
                        uiState = uiState,
                        onRefresh = viewModel::loadStorageInfo,
                        onClearFontCache = { viewModel.setShowClearCacheConfirm(true) },
                        onDeleteAnime = { id, title ->
                            viewModel.setDeleteAnime(id, title)
                        },
                        formatBytes = viewModel::formatBytes,
                        formatBytesCompact = viewModel::formatBytesCompact
                    )

                    is SettingsTab.Servers -> MobileServersContent(
                        uiState = uiState,
                        onReorder = viewModel::updateServerPriority,
                        onSave = viewModel::saveServerPriority,
                        onReset = viewModel::resetServerPriority,
                        onServerVisibilityChange = viewModel::setServerVisible,
                        onRename = viewModel::setServerLabel,
                    )

                    is SettingsTab.Status -> StatusTab(
                        onOpenStatus = { uriHandler.openUri(ANISURGE_STATUS_URL) },
                        showPageHeader = false,
                    )

                    is SettingsTab.Extensions -> ExtensionsSettings(
                        modifier = Modifier.fillMaxSize(),
                        sortDialogVisible = exSortDialog,
                        onSortDialogVisibleChange = { exSortDialog = it },
                        runtimeDialogVisible = exRuntimeDialog,
                        onRuntimeDialogVisibleChange = { exRuntimeDialog = it },
                        repoDialogVisible = exRepoDialog,
                        onRepoDialogVisibleChange = { exRepoDialog = it },
                        showPageHeader = false,
                    )

                    is SettingsTab.Notifications -> NotificationsTab(
                        enabled = uiState.notificationsEnabled,
                        newEpisodes = uiState.notificationsNewEpisode,
                        reminderMinutes = uiState.notificationReminderMinutes,
                        hasChanges = uiState.hasNotificationPrefsChanges,
                        onEnabledChange = viewModel::setNotificationsEnabled,
                        onNewEpisodesChange = viewModel::setNotificationsNewEpisode,
                        onReminderMinutesChange = viewModel::setNotificationReminderMinutes,
                        onSave = viewModel::saveNotificationPreferences,
                        showPageHeader = false,
                    )

                    is SettingsTab.Sessions -> SessionsTab(
                        sessions = uiState.authSessions,
                        isLoading = uiState.isLoadingAuthSessions,
                        revokingId = uiState.revokingSessionId,
                        isRevokingOthers = uiState.isRevokingOtherSessions,
                        onRefresh = viewModel::loadAuthSessions,
                        onRevoke = viewModel::revokeAuthSession,
                        onRevokeOthers = viewModel::revokeOtherAuthSessions,
                        showPageHeader = false,
                    )

                    is SettingsTab.Security -> SecurityTab(
                        appLockAvailable = uiState.appLockAvailable,
                        appLockEnabled = uiState.appLockEnabled,
                        onAppLockChange = viewModel::setAppLockEnabled,
                        totpEnabled = uiState.totpEnabled,
                        isLoadingTotp = uiState.isLoadingTotp,
                        isBusy = uiState.isTotpBusy,
                        setupSecret = uiState.totpSetupSecret,
                        setupOtpauthUrl = uiState.totpSetupOtpauthUrl,
                        backupCodes = uiState.totpBackupCodes,
                        passwordField = uiState.totpPasswordField,
                        codeField = uiState.totpCodeField,
                        onPasswordChange = viewModel::onTotpPasswordChange,
                        onCodeChange = viewModel::onTotpCodeChange,
                        onStartSetup = viewModel::startTotpSetup,
                        onConfirmSetup = viewModel::confirmTotpSetup,
                        onCancelSetup = viewModel::cancelTotpSetup,
                        onDisable = viewModel::disableTotp,
                        onRegenerateBackupCodes = viewModel::regenerateTotpBackupCodes,
                        onDismissBackupCodes = viewModel::dismissTotpBackupCodes,
                        errorMessage = uiState.totpErrorMessage,
                        showPageHeader = false,
                    )

                    is SettingsTab.Developer -> DeveloperTab(
                        debugCaptureEnabled = uiState.debugCaptureEnabled,
                        debugLogCount = uiState.debugLogCount,
                        debugEventCount = uiState.debugEventCount,
                        onCaptureToggle = viewModel::setDebugCaptureEnabled,
                        feedbackWhatDidYouDo = uiState.debugFeedbackWhatDidYouDo,
                        feedbackWhatWasExpected = uiState.debugFeedbackWhatWasExpected,
                        feedbackWhatActuallyHappened = uiState.debugFeedbackWhatActuallyHappened,
                        showFeedbackDialog = uiState.debugShowFeedbackDialog,
                        isSubmitting = uiState.debugIsSubmitting,
                        onWhatDidYouDoChange = viewModel::setDebugFeedbackWhatDidYouDo,
                        onWhatWasExpectedChange = viewModel::setDebugFeedbackWhatWasExpected,
                        onWhatActuallyHappenedChange = viewModel::setDebugFeedbackWhatActuallyHappened,
                        onDismissFeedback = viewModel::dismissDebugFeedbackDialog,
                        onSubmitFeedback = viewModel::submitDebugSession,
                        showPageHeader = false,
                    )
                }
            }
        }
    }

@Composable
private fun ExtensionsSettingsButton(icon: ImageVector, contentDesc: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0x22FFFFFF),
                        Color(0x0EFFFFFF),
                    )
                )
            )
            .border(
                BorderStroke(
                    0.65.dp,
                    Brush.verticalGradient(
                        listOf(
                            Color(0x35FFFFFF),
                            Color(0x10FFFFFF),
                        )
                    )
                ),
                RoundedCornerShape(9.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDesc, tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(16.dp))
    }
}

// ── Content ─────────────────────────────────────────────────────────────────────
@Composable
private fun SettingsContent(
    selectedTab: SettingsTab,
    uiState: SettingsUiState,
    navItems: List<SettingsNavItem>,
    onLogout: () -> Unit,
    viewModel: SettingsViewModel,
    onOpenHomeLayout: () -> Unit,
    onTabSelect: (SettingsTab) -> Unit = {},
    isLoggingOut: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    Box(modifier = modifier.fillMaxSize()) {
        when (selectedTab) {
            is SettingsTab.Profile -> ProfileTab(
                uiState = uiState,
                onRetry = { viewModel.refresh() },
                onPickCustomPfp = viewModel::onCustomPfpPicked,
                onOpenAccount = viewModel::openProfileAccount,
                onCloseAccount = viewModel::closeProfileAccount,
                onUsernameChange = viewModel::setUsernameDraft,
                onSaveUsername = viewModel::saveUsername,
                onBioChange = viewModel::setBioDraft,
                onWebsiteChange = viewModel::setWebsiteDraft,
                onSaveProfileDetails = viewModel::saveProfileDetails,
                onCurrentPasswordChange = viewModel::setCurrentPassword,
                onNewPasswordChange = viewModel::setNewPassword,
                onConfirmPasswordChange = viewModel::setConfirmPassword,
                onChangePassword = viewModel::changePassword,
                onEquipFrame = viewModel::equipShopFrame,
                onChatProfilePrivacyChange = viewModel::setChatProfilePrivate,
                onBuyPremium = { viewModel.startPremiumCheckout(uriHandler::openUri) },
                onTabSelect = onTabSelect,
                onLogout = onLogout,
                isLoggingOut = isLoggingOut,
            )

            is SettingsTab.Shop -> ShopSettingsTab(
                uiState = uiState,
                onRefresh = viewModel::loadShop,
                onLoadMore = viewModel::loadMoreShop,
                onKindChange = viewModel::setShopKind,
                onPurchase = viewModel::purchaseShopItem,
                modifier = modifier.fillMaxSize(),
            )

            is SettingsTab.Berries -> BerriesSettingsTab(
                uiState = uiState,
                onCodeChange = viewModel::setRedeemCodeDraft,
                onRedeem = viewModel::redeemShopCode,
                onClaimDaily = viewModel::claimDailyReward,
                onBuyPremium = { viewModel.startBerryPurchase(uriHandler::openUri) },
            )

            is SettingsTab.Level -> LevelSettingsTab(
                uiState = uiState,
                onClearClaimResult = viewModel::clearLevelClaimResult,
                onRefresh = { viewModel.onTabSelected(SettingsTab.Level) },
                onSaveNameColor = viewModel::saveNameColor,
                onOpenNameColorPicker = { viewModel.setNameColorPickerOpen(true) },
            )

            is SettingsTab.Preferences -> PreferencesTab(
                uiState = uiState,
                onAutoPlayChange = viewModel::setAutoPlay,
                onAutoNextChange = viewModel::setAutoNext,
                onSkipIntroChange = viewModel::setSkipIntro,
                onSkipOutroChange = viewModel::setSkipOutro,
                onIncludeHentaiChange = viewModel::setIncludeHentai,
                onDefaultLangChange = viewModel::setDefaultLang,
                onRememberAudioLangChange = viewModel::setRememberAudioLang,
                onSyncPercentageChange = viewModel::setSyncPercentage,
                onSubtitleSizeChange = viewModel::setSubtitleSize,
                onDownloadPathChange = viewModel::setDownloadPath,
                onAppLocaleChange = viewModel::setAppLocale,
                onPlayerEnhancementsChange = viewModel::setPlayerEnhancements,
                onResetPlayerEnhancements = viewModel::resetPlayerEnhancements,
                onPlayerUtilitiesChange = viewModel::setPlayerUtilities,
                onResetPlayerUtilities = viewModel::resetPlayerUtilities,
                onSave = viewModel::saveSettings
            )

            is SettingsTab.Appearance -> AppearanceTab(
                uiState = uiState,
                onFloatingBottomNavChange = viewModel::setFloatingBottomNav,
                onLiquidGlassBottomNavChange = viewModel::setLiquidGlassBottomNav,
                onQuickActionMenuChange = viewModel::setQuickActionMenu,
                onPreferRomajiAnimeTitlesChange = viewModel::setPreferRomajiAnimeTitles,
                onShowFullAnimeTitlesChange = viewModel::setShowFullAnimeTitles,
                onLegacyScheduleUiChange = viewModel::setLegacyScheduleUi,
                onThemeSelected = viewModel::setThemeId,
                onOpenHomeLayout = onOpenHomeLayout,
                onCompactCardsChange = viewModel::setCompactCards,
                onShowScoreBadgesChange = viewModel::setShowScoreBadges,
                onHomeDesignChange = viewModel::setHomeDesign,
            )

            is SettingsTab.Sync -> SyncTab(
                uiState = uiState,
                onConnectMal = { viewModel.connectMal { url -> openUrl(url) } },
                onDisconnectMal = viewModel::disconnectMal,
                onConnectAnilist = { viewModel.connectAnilist { url -> openUrl(url) } },
                onDisconnectAnilist = viewModel::disconnectAnilist,
                onImportFromMAL = viewModel::importLibraryFromMal,
                onImportFromAniList = viewModel::importLibraryFromAniList,
                onSyncToMAL = viewModel::syncAllToMAL,
                onSyncToAniList = viewModel::syncAllToAniList,
                onAutoSyncChange = viewModel::setTrackerAutoSync,
            )

            is SettingsTab.Backup -> BackupTab(
                uiState = uiState,
                onCreateBackup = viewModel::createBackup,
                onRestoreBackup = viewModel::restoreBackup,
                onBackupError = viewModel::reportBackupError,
            )

            is SettingsTab.Connect -> ConnectTab(
                uiState = uiState,
                onConnectReanime = viewModel::connectReanime,
                onDisconnectReanime = viewModel::disconnectReanime,
                onConnectDiscord = { viewModel.connectDiscordAccount { url -> openUrl(url) } },
                onDisconnectDiscord = viewModel::disconnectDiscordAccount,
                onRefreshProfile = viewModel::loadUserProfile,
                onSyncLibrary = viewModel::syncLibraryWithReanime,
                onImportReanime = viewModel::importLibraryFromReanime,
                onExportReanime = viewModel::exportLibraryToReanime,
                onConnectLunar = { viewModel.connectLunar { url -> openUrl(url) } },
                onDisconnectLunar = viewModel::disconnectLunar,
                onImportLunar = viewModel::importLibraryFromLunar,
                onExportLunar = viewModel::exportLibraryToLunar,
            )

            is SettingsTab.Discord -> {
                DiscordRichPresenceTab(
                    uiState = uiState,
                    onConnect = { viewModel.setDiscordRichPresence(true) },
                    onDisconnect = { viewModel.setDiscordRichPresence(false) },
                    onStartLogin = viewModel::startDiscordLogin,
                    onRefreshConnection = viewModel::refreshDiscordConnection,
                    onConnectDiscordChannel = { viewModel.connectDiscordAccount { url -> openUrl(url) } },
                    onDisconnectDiscordChannel = viewModel::disconnectDiscordAccount,
                )
                if (uiState.showDiscordLoginDialog) {
                    DiscordLoginDialog(
                        onDismiss = viewModel::dismissDiscordLogin,
                        onToken = {
                            viewModel.dismissDiscordLogin()
                            viewModel.saveDiscordToken(it)
                        },
                    )
                }
            }

            is SettingsTab.Community -> {
                Box(Modifier.fillMaxSize())
                /* CommunityTab(
                    uiState = uiState,
                    onRefresh = viewModel::refreshCommunity,
                    onSortChange = viewModel::setCommunitySort,
                    onCategoryChange = viewModel::setCommunityCategory,
                    onLeaderboardPeriodChange = viewModel::setCommunityLeaderboardPeriod,
                    onLoadMore = viewModel::loadMoreCommunityPosts,
                    onVote = viewModel::voteCommunityPost,
                    onDraftTitleChange = viewModel::setCommunityDraftTitle,
                    onDraftContentChange = viewModel::setCommunityDraftContent,
                    onDraftCategoryChange = viewModel::setCommunityDraftCategory,
                    onDraftFlairChange = viewModel::setCommunityDraftFlair,
                    onDraftSpoilerChange = viewModel::setCommunityDraftSpoiler,
                    onCreatePost = viewModel::createCommunityPost,
                    onOpenPost = viewModel::openCommunityPostDetail,
                    onDismissPostDetail = viewModel::dismissCommunityPostDetail,
                    onCommentDraftChange = viewModel::setCommunityDetailCommentDraft,
                    onCommentSpoilerChange = viewModel::setCommunityDetailCommentSpoiler,
                    onSubmitComment = viewModel::submitCommunityPostComment,
                    onImageClick = viewModel::showCommunityFullscreenImage,
                    onDismissFullscreenImage = viewModel::dismissCommunityFullscreenImage,
                ) */
            }

            is SettingsTab.Storage -> StorageTab(
                uiState = uiState,
                onRefresh = viewModel::loadStorageInfo,
                onClearFontCache = { viewModel.setShowClearCacheConfirm(true) },
                onDeleteAnime = { id, title ->
                    viewModel.setDeleteAnime(id, title)
                },
                formatBytes = viewModel::formatBytes,
                formatBytesCompact = viewModel::formatBytesCompact
            )

            is SettingsTab.Servers -> ServersTab(
                uiState = uiState,
                onReorder = viewModel::updateServerPriority,
                onSave = viewModel::saveServerPriority,
                onReset = viewModel::resetServerPriority,
                onServerVisibilityChange = viewModel::setServerVisible,
                onRename = viewModel::setServerLabel,
            )

            is SettingsTab.Status -> StatusTab(onOpenStatus = { uriHandler.openUri(ANISURGE_STATUS_URL) })

            is SettingsTab.Extensions -> ExtensionsSettings(
                modifier = Modifier.fillMaxSize(),
                showPageHeader = true,
            )

            is SettingsTab.Notifications -> NotificationsTab(
                enabled = uiState.notificationsEnabled,
                newEpisodes = uiState.notificationsNewEpisode,
                reminderMinutes = uiState.notificationReminderMinutes,
                hasChanges = uiState.hasNotificationPrefsChanges,
                onEnabledChange = viewModel::setNotificationsEnabled,
                onNewEpisodesChange = viewModel::setNotificationsNewEpisode,
                onReminderMinutesChange = viewModel::setNotificationReminderMinutes,
                onSave = viewModel::saveNotificationPreferences
            )

            is SettingsTab.Sessions -> SessionsTab(
                sessions = uiState.authSessions,
                isLoading = uiState.isLoadingAuthSessions,
                revokingId = uiState.revokingSessionId,
                isRevokingOthers = uiState.isRevokingOtherSessions,
                onRefresh = viewModel::loadAuthSessions,
                onRevoke = viewModel::revokeAuthSession,
                onRevokeOthers = viewModel::revokeOtherAuthSessions,
            )

            is SettingsTab.Security -> SecurityTab(
                appLockAvailable = uiState.appLockAvailable,
                appLockEnabled = uiState.appLockEnabled,
                onAppLockChange = viewModel::setAppLockEnabled,
                totpEnabled = uiState.totpEnabled,
                isLoadingTotp = uiState.isLoadingTotp,
                isBusy = uiState.isTotpBusy,
                setupSecret = uiState.totpSetupSecret,
                setupOtpauthUrl = uiState.totpSetupOtpauthUrl,
                backupCodes = uiState.totpBackupCodes,
                passwordField = uiState.totpPasswordField,
                codeField = uiState.totpCodeField,
                onPasswordChange = viewModel::onTotpPasswordChange,
                onCodeChange = viewModel::onTotpCodeChange,
                onStartSetup = viewModel::startTotpSetup,
                onConfirmSetup = viewModel::confirmTotpSetup,
                onCancelSetup = viewModel::cancelTotpSetup,
                onDisable = viewModel::disableTotp,
                onRegenerateBackupCodes = viewModel::regenerateTotpBackupCodes,
                onDismissBackupCodes = viewModel::dismissTotpBackupCodes,
                errorMessage = uiState.totpErrorMessage,
            )

            is SettingsTab.Developer -> DeveloperTab(
                debugCaptureEnabled = uiState.debugCaptureEnabled,
                debugLogCount = uiState.debugLogCount,
                debugEventCount = uiState.debugEventCount,
                onCaptureToggle = viewModel::setDebugCaptureEnabled,
                feedbackWhatDidYouDo = uiState.debugFeedbackWhatDidYouDo,
                feedbackWhatWasExpected = uiState.debugFeedbackWhatWasExpected,
                feedbackWhatActuallyHappened = uiState.debugFeedbackWhatActuallyHappened,
                showFeedbackDialog = uiState.debugShowFeedbackDialog,
                isSubmitting = uiState.debugIsSubmitting,
                onWhatDidYouDoChange = viewModel::setDebugFeedbackWhatDidYouDo,
                onWhatWasExpectedChange = viewModel::setDebugFeedbackWhatWasExpected,
                onWhatActuallyHappenedChange = viewModel::setDebugFeedbackWhatActuallyHappened,
                onDismissFeedback = viewModel::dismissDebugFeedbackDialog,
                onSubmitFeedback = viewModel::submitDebugSession,
            )
        }
    }
}

// ── Preferences Tab ─────────────────────────────────────────────────────────────
@Composable
private fun StatusTab(
    onOpenStatus: () -> Unit,
    showPageHeader: Boolean = true,
) {
    var isLoading by remember { mutableStateOf(true) }
    var statusTitle by remember { mutableStateOf("Checking status...") }
    var lastUpdated by remember { mutableStateOf<String?>(null) }
    var statusError by remember { mutableStateOf<String?>(null) }

    fun stripHtml(value: String): String = value
        .replace(Regex("<[^>]+>"), " ")
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace(Regex("\\s+"), " ")
        .trim()

    LaunchedEffect(Unit) {
        isLoading = true
        statusError = null
        try {
            val html = com.r3ap3redit.anisurgex.AppComponent.httpClient
                .get("${ANISURGE_STATUS_URL}overview")
                .body<String>()
            statusTitle = Regex("<h1[^>]*>(.*?)</h1>", RegexOption.DOT_MATCHES_ALL)
                .find(html)
                ?.groupValues
                ?.getOrNull(1)
                ?.let(::stripHtml)
                ?.takeIf { it.isNotBlank() }
                ?: "Status unavailable"
            lastUpdated = Regex("Last updated on ([^<]+)")
                .find(html)
                ?.groupValues
                ?.getOrNull(1)
                ?.let(::stripHtml)
        } catch (e: Exception) {
            statusTitle = "Status unavailable"
            statusError = e.message ?: "Could not load status"
        } finally {
            isLoading = false
        }
    }

    val isHealthy = statusTitle.contains("operational", ignoreCase = true) ||
            statusTitle.contains("online", ignoreCase = true) ||
            statusTitle.contains("all systems", ignoreCase = true) ||
            (statusTitle.contains("up", ignoreCase = true) &&
                !statusTitle.contains("unavailable", ignoreCase = true))
    val statusColor = when {
        isLoading -> AppColors.accent
        isHealthy -> Color(0xFF4ADE80)
        statusError != null -> Color(0xFFF87171)
        else -> Color(0xFFFBBF24)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        SettingCard(
            title = "API health",
            description = "Live status from Better Stack",
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(statusColor),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(statusTitle, color = TEXT, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        lastUpdated?.let { stamp ->
                            val clean = stamp
                                .removePrefix("Last updated on ")
                                .removePrefix("Last updated ")
                                .trim()
                            Text(clean, color = MUTED, fontSize = 11.sp)
                        }
                        statusError?.let { Text(it, color = Color(0xFFF87171), fontSize = 12.sp) }
                    }
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = AppColors.accent,
                        )
                    }
                }
                OutlinedButton(
                    onClick = onOpenStatus,
                    border = BorderStroke(0.5.dp, BORDER),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TEXT),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Open status page")
                }
            }
        }
    }
}

@Composable
private fun AppearanceTab(
    uiState: SettingsUiState,
    onFloatingBottomNavChange: (Boolean) -> Unit,
    onLiquidGlassBottomNavChange: (Boolean) -> Unit,
    onQuickActionMenuChange: (Boolean) -> Unit,
    onPreferRomajiAnimeTitlesChange: (Boolean) -> Unit,
    onShowFullAnimeTitlesChange: (Boolean) -> Unit,
    onLegacyScheduleUiChange: (Boolean) -> Unit,
    onThemeSelected: (AppThemeId) -> Unit,
    onOpenHomeLayout: () -> Unit,
    onCompactCardsChange: (Boolean) -> Unit,
    onShowScoreBadgesChange: (Boolean) -> Unit,
    onHomeDesignChange: (String) -> Unit,
    showPageHeader: Boolean = false,
) {
    val strings = LocalAppStrings.current
    val design = uiState.homeDesign.ifBlank { "classic" }
    val homeDesigns = listOf(
        "classic" to "Classic",
        "expanded" to "Expanded",
        "minimalistic" to "Minimalistic",
        "neo" to "Neo",
    )
    val designCaption = when (design) {
        "expanded" -> "Large hero carousel with full details"
        "minimalistic" -> "Clean pager hero + sleek cards"
        "neo" -> "Premium banner, stats, and rich carousels"
        else -> "Standard hero carousel and traditional rows"
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        SettingCard(
            title = "Theme",
            description = "Dantotsu / ReDantotsu also apply matching layout style",
            modifier = Modifier.fillMaxWidth(),
        ) {
            ThemeDropdown(current = uiState.themeId, onSelect = onThemeSelected)
        }

        SettingCard(
            title = strings.animeTitlesDisplay,
            description = strings.animeTitlesDisplayDescription,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SettingsToggleRow(
                    title = strings.animeTitlesPreferJapanese,
                    checked = uiState.preferRomajiAnimeTitles,
                    onCheckedChange = onPreferRomajiAnimeTitlesChange,
                    caption = "Romaji / Japanese-style titles when available",
                )
                HorizontalDivider(color = BORDER, thickness = 0.5.dp)
                SettingsToggleRow(
                    title = strings.animeTitlesShowFull,
                    checked = uiState.showFullAnimeTitles,
                    onCheckedChange = onShowFullAnimeTitlesChange,
                    caption = strings.animeTitlesShowFullDescription,
                )
            }
        }

        SettingCard(
            title = "Home screen",
            description = "Layout, quick actions, and schedule",
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                var homeDesignExpanded by remember { mutableStateOf(false) }
                @OptIn(ExperimentalMaterial3Api::class)
                ExposedDropdownMenuBox(
                    expanded = homeDesignExpanded,
                    onExpandedChange = { homeDesignExpanded = it },
                ) {
                    OutlinedTextField(
                        value = homeDesigns.firstOrNull { it.first == design }?.second ?: "Classic",
                        onValueChange = {},
                        readOnly = true,
                        singleLine = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = homeDesignExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppColors.accent,
                            unfocusedBorderColor = BORDER,
                            focusedTextColor = TEXT,
                            unfocusedTextColor = TEXT,
                            focusedContainerColor = BG_HOVER.copy(alpha = 0.35f),
                            unfocusedContainerColor = BG_HOVER.copy(alpha = 0.25f),
                        ),
                    )
                    ExposedDropdownMenu(
                        expanded = homeDesignExpanded,
                        onDismissRequest = { homeDesignExpanded = false },
                    ) {
                        homeDesigns.forEach { (value, label) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    onHomeDesignChange(value)
                                    homeDesignExpanded = false
                                },
                                leadingIcon = if (design == value) {
                                    { Icon(Icons.Default.Check, null, tint = AppColors.accent) }
                                } else null,
                            )
                        }
                    }
                }
                Text(designCaption, color = MUTED, fontSize = 12.sp, lineHeight = 16.sp)

                HorizontalDivider(color = BORDER, thickness = 0.5.dp)

                SettingsToggleRow(
                    title = "Quick action menu",
                    checked = uiState.quickActionMenu,
                    onCheckedChange = onQuickActionMenuChange,
                    caption = if (uiState.quickActionMenu) {
                        "Compact menu for Surge2Gether, downloads, and notifications"
                    } else {
                        "Separate toolbar buttons for downloads and Surge2Gether"
                    },
                )

                Button(
                    onClick = onOpenHomeLayout,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppColors.accent,
                        contentColor = AppColors.onAccent,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(strings.homeLayout, fontWeight = FontWeight.SemiBold)
                }

                HorizontalDivider(color = BORDER, thickness = 0.5.dp)

                SettingsToggleRow(
                    title = "Old schedule layout",
                    checked = uiState.legacyScheduleUi,
                    onCheckedChange = onLegacyScheduleUiChange,
                    caption = if (uiState.legacyScheduleUi) {
                        "Classic compact calendar list"
                    } else {
                        "New release-guide calendar layout"
                    },
                )
            }
        }

        SettingCard(
            title = "Cards & badges",
            description = "Media cards in lists and rows",
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SettingsToggleRow(
                    title = "Compact media cards",
                    checked = uiState.compactCards,
                    onCheckedChange = onCompactCardsChange,
                    caption = "Smaller rounded cards with corner score",
                )
                HorizontalDivider(color = BORDER, thickness = 0.5.dp)
                SettingsToggleRow(
                    title = "Score badges",
                    checked = uiState.showScoreBadges,
                    onCheckedChange = onShowScoreBadgesChange,
                    caption = "Show score on anime cards",
                )
            }
        }

        SettingCard(
            title = strings.mobileNavigation,
            description = strings.mobileNavigationDescription,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SettingsToggleRow(
                    title = strings.floatingBottomNavigation,
                    checked = uiState.floatingBottomNav,
                    onCheckedChange = onFloatingBottomNavChange,
                    caption = when {
                        !uiState.floatingBottomNav -> strings.currentStyleNormalBar
                        uiState.liquidGlassBottomNav -> strings.currentStyleLiquidGlass
                        else -> strings.currentStyleFloatingPill
                    },
                )
                HorizontalDivider(color = BORDER, thickness = 0.5.dp)
                SettingsToggleRow(
                    title = strings.liquidGlassFloatingStyle,
                    checked = uiState.floatingBottomNav && uiState.liquidGlassBottomNav,
                    onCheckedChange = onLiquidGlassBottomNavChange,
                    enabled = uiState.floatingBottomNav,
                    caption = "Frosted floating pill style on mobile",
                )
            }
        }
    }
}

@Composable
private fun ThemePresetChip(
    theme: AppThemeId,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) AppColors.accent else BG_HOVER)
            .border(
                width = 1.dp,
                color = if (selected) AppColors.accent else BORDER,
                shape = RoundedCornerShape(999.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(themePreviewColor(theme))
                .border(1.dp, Color.Black.copy(alpha = 0.18f), CircleShape)
        )
        Text(
            theme.label,
            color = if (selected) AppColors.onAccent else TEXT,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun themePreviewColor(theme: AppThemeId): Color = when (theme) {
    AppThemeId.Light -> Color(0xFFF5F6F8)
    AppThemeId.Default -> Color.White
    AppThemeId.Amoled -> Color(0xFF2A2A2A)
    AppThemeId.Purple -> Color(0xFFBF80FF)
    AppThemeId.Red -> Color(0xFFE50914)
    AppThemeId.Ocean -> Color(0xFF38BDF8)
    AppThemeId.Midnight -> Color(0xFF818CF8)
    AppThemeId.HighContrast -> Color(0xFFFFFF00)
    AppThemeId.Dantotsu -> Color(0xFF91A6FF)
    AppThemeId.ReDantotsu -> Color(0xFF0091FF)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeDropdown(
    current: AppThemeId,
    onSelect: (AppThemeId) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = current.label,
            onValueChange = {},
            readOnly = true,
            label = { Text("App theme") },
            leadingIcon = {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(themePreviewColor(current))
                        .border(1.dp, Color.Black.copy(alpha = 0.18f), CircleShape)
                )
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AppColors.accent,
                unfocusedBorderColor = BORDER,
                focusedLabelColor = AppColors.accent,
            )
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            AppThemeId.entries.forEach { theme ->
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(themePreviewColor(theme))
                                    .border(1.dp, Color.Black.copy(alpha = 0.15f), CircleShape)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    theme.label,
                                    color = TEXT,
                                    fontSize = 14.sp,
                                    fontWeight = if (theme == current) FontWeight.SemiBold else FontWeight.Medium
                                )
                                Text(
                                    theme.description,
                                    color = MUTED,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (theme == current) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = AppColors.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        onSelect(theme)
                        expanded = false
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}


@Composable
private fun SyncTab(
    uiState: SettingsUiState,
    onConnectMal: () -> Unit,
    onDisconnectMal: () -> Unit,
    onConnectAnilist: () -> Unit,
    onDisconnectAnilist: () -> Unit,
    onImportFromMAL: () -> Unit,
    onImportFromAniList: () -> Unit,
    onSyncToMAL: () -> Unit,
    onSyncToAniList: () -> Unit,
    onAutoSyncChange: (Boolean) -> Unit,
    showPageHeader: Boolean = true,
) {
    val strings = LocalAppStrings.current
    Column(modifier = Modifier.fillMaxWidth()) {
        TrackingSection(
            uiState = uiState,
            onConnectMal = onConnectMal,
            onDisconnectMal = onDisconnectMal,
            onConnectAnilist = onConnectAnilist,
            onDisconnectAnilist = onDisconnectAnilist,
        )

        val autoSyncAvailable = uiState.malConnected || uiState.anilistConnected
        SettingCard(
            title = "Automatic tracking sync",
            description = if (autoSyncAvailable) {
                "Mirror list changes and completed episodes to connected trackers"
            } else {
                "Connect MAL or AniList to enable automatic tracker sync"
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth().alpha(if (autoSyncAvailable) 1f else 0.45f)) {
                if (uiState.trackerAutoSyncBusy) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = AppColors.accent)
                        Text("Syncing…", color = TEXT, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                } else {
                    SettingsToggleRow(
                        title = if (uiState.trackerAutoSync) "Auto sync on" else "Auto sync off",
                        checked = uiState.trackerAutoSync,
                        onCheckedChange = onAutoSyncChange,
                        enabled = autoSyncAvailable && !uiState.isOffline,
                        caption = buildString {
                            append(if (uiState.malConnected) "MAL connected" else "MAL not connected")
                            append("  ·  ")
                            append(if (uiState.anilistConnected) "AniList connected" else "AniList not connected")
                        },
                    )
                }
                if (uiState.trackerPendingCount > 0) {
                    Text(
                        "${uiState.trackerPendingCount} pending change${if (uiState.trackerPendingCount == 1) "" else "s"} will retry automatically.",
                        color = Color(0xFFFFC857),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }
                uiState.trackerLastSuccessAt?.let { timestamp ->
                    Text(
                        "Last successful sync: ${
                            kotlinx.datetime.Instant.fromEpochMilliseconds(timestamp)
                        }",
                        color = MUTED,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                if (uiState.trackerAutoSyncBusy) {
                    val total = uiState.watchHistoryTotal
                    val progress = if (total > 0) {
                        (uiState.watchHistoryCurrent.toFloat() / total).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        color = AppColors.accent,
                        trackColor = BORDER,
                    )
                    Text(
                        uiState.watchHistoryDetail ?: "Merging connected libraries...",
                        color = MUTED,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                uiState.trackerMalError?.let {
                    Text(it, color = Color(0xFFFF8A80), fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                }
                uiState.trackerAnilistError?.let {
                    Text(it, color = Color(0xFFFF8A80), fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }

        val trackingBusy =
            uiState.isSyncingMal ||
                    uiState.isSyncingAnilist ||
                    uiState.isImportingMal ||
                    uiState.isImportingAnilist ||
                    uiState.isOffline
        SettingCard(
            title = "Import & export",
            description = "Pull lists in or push progress out",
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TrackerSyncButton(
                        label = "Import MAL",
                        loading = uiState.isImportingMal,
                        enabled = uiState.malConnected && !trackingBusy,
                        onClick = onImportFromMAL,
                        modifier = Modifier.weight(1f),
                    )
                    TrackerSyncButton(
                        label = "Import AniList",
                        loading = uiState.isImportingAnilist,
                        enabled = uiState.anilistConnected && !trackingBusy,
                        onClick = onImportFromAniList,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TrackerSyncButton(
                        label = "Sync to MAL",
                        loading = uiState.isSyncingMal,
                        enabled = uiState.malConnected && !trackingBusy,
                        onClick = onSyncToMAL,
                        modifier = Modifier.weight(1f),
                    )
                    TrackerSyncButton(
                        label = "Sync to AniList",
                        loading = uiState.isSyncingAnilist,
                        enabled = uiState.anilistConnected && !trackingBusy,
                        onClick = onSyncToAniList,
                        modifier = Modifier.weight(1f),
                    )
                }

                if (uiState.isImportingMal || uiState.isImportingAnilist) {
                    val total = uiState.trackingImportTotal
                    val progress = if (total > 0) {
                        (uiState.trackingImportCurrent.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF6C4AB6),
                        trackColor = BORDER.copy(alpha = 0.3f),
                    )
                    Text(
                        text = if (total > 0) {
                            "Importing ${uiState.trackingImportCurrent} / $total"
                        } else {
                            "Preparing import..."
                        },
                        color = MUTED,
                        fontSize = 12.sp,
                    )
                    uiState.trackingImportDetail?.takeIf { it.isNotBlank() }?.let { detail ->
                        Text(
                            text = detail,
                            color = TEXT,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

    }
}

@Composable
private fun BackupTab(
    uiState: SettingsUiState,
    onCreateBackup: ((String, String) -> Unit) -> Unit,
    onRestoreBackup: (String) -> Unit,
    onBackupError: (String) -> Unit,
    showPageHeader: Boolean = true,
) {
    val backupFiles = com.r3ap3redit.anisurgex.platform.rememberBackupFileActions(
        onImport = onRestoreBackup,
        onError = onBackupError,
    )
    Column(modifier = Modifier.fillMaxWidth()) {
        if (!backupFiles.supported) {
            Text("Backup files are not supported on this platform yet.", color = MUTED)
            return@Column
        }
        SettingCard(
            title = "Your Anisurge data",
            description = "Sessions and integration tokens are never included",
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = {
                            onCreateBackup { fileName, content ->
                                backupFiles.export(fileName, content)
                            }
                        },
                        enabled = !uiState.isBackupBusy,
                        modifier = Modifier.weight(1f).height(42.dp),
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.accent,
                            contentColor = AppColors.onAccent,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                    ) {
                        Icon(Icons.Default.Storage, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Create", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                    OutlinedButton(
                        onClick = backupFiles.import,
                        enabled = !uiState.isBackupBusy,
                        modifier = Modifier.weight(1f).height(42.dp),
                        shape = RoundedCornerShape(11.dp),
                        border = BorderStroke(0.5.dp, BORDER),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TEXT),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Restore", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
                if (uiState.isBackupBusy) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = AppColors.accent,
                        trackColor = BORDER,
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackerSyncButton(
    label: String,
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(0.5.dp, if (enabled) AppColors.accent.copy(alpha = 0.45f) else BORDER),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = if (enabled) TEXT else MUTED,
            disabledContentColor = MUTED.copy(alpha = 0.55f),
        ),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = AppColors.accent,
                strokeWidth = 2.dp,
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

@Composable
private fun CommunityTab(
    uiState: SettingsUiState,
    onRefresh: () -> Unit,
    onSortChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onLeaderboardPeriodChange: (String) -> Unit,
    onLoadMore: () -> Unit,
    onVote: (String, Int) -> Unit,
    onDraftTitleChange: (String) -> Unit,
    onDraftContentChange: (String) -> Unit,
    onDraftCategoryChange: (String) -> Unit,
    onDraftFlairChange: (String) -> Unit,
    onDraftSpoilerChange: (Boolean) -> Unit,
    onCreatePost: () -> Unit,
    onOpenPost: (String) -> Unit,
    onDismissPostDetail: () -> Unit,
    onCommentDraftChange: (String) -> Unit,
    onCommentSpoilerChange: (Boolean) -> Unit,
    onSubmitComment: () -> Unit,
    onImageClick: (String) -> Unit,
    onDismissFullscreenImage: () -> Unit,
) {
    val sortOptions = listOf("hot", "new", "top", "old")
    val periodOptions = listOf("all", "weekly", "monthly")

    uiState.communityFullscreenImageUrl?.let { url ->
        CommunityFullscreenMediaDialog(imageUrl = url, onDismiss = onDismissFullscreenImage)
    }

    uiState.communityDetailPostId?.let { pid ->
        CommunityPostDetailDialog(
            uiState = uiState,
            postId = pid,
            onDismiss = onDismissPostDetail,
            onVote = onVote,
            onCommentDraftChange = onCommentDraftChange,
            onCommentSpoilerChange = onCommentSpoilerChange,
            onSubmitComment = onSubmitComment,
            onImageClick = onImageClick,
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SettingCard(
                title = "Online",
                description = "Users online now",
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    "${uiState.communityStats?.onlineCount ?: 0}",
                    color = TEXT,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            SettingCard(
                title = "Members",
                description = "Community members",
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    "${uiState.communityStats?.members ?: 0}",
                    color = TEXT,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            SettingCard(
                title = "Unread",
                description = "Unread community posts",
                modifier = Modifier.weight(1f),
            ) {
                Text("${uiState.communityUnreadCount}", color = TEXT, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingCard(
            title = "Filters",
            description = "Sort and category",
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    sortOptions.forEach { option ->
                        val selected = uiState.communitySort == option
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) Color.White else BG_CARD)
                                .border(1.dp, if (selected) Color.White else BORDER, RoundedCornerShape(999.dp))
                                .clickable { onSortChange(option) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                option.uppercase(),
                                color = if (selected) Color.Black else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(onClick = onRefresh) {
                        Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Refresh", maxLines = 1, softWrap = false)
                    }
                }

                val categories = listOf("all") + uiState.communityCategories.map { it.slug }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { slug ->
                        val selected = uiState.communityCategory == slug
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) BG_HOVER else BG_CARD)
                                .border(
                                    1.dp,
                                    if (selected) TEXT.copy(alpha = 0.38f) else BORDER,
                                    RoundedCornerShape(999.dp)
                                )
                                .clickable { onCategoryChange(slug) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(slug, color = TEXT, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingCard(
            title = "Create Post",
            description = "Requires logged-in account",
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = uiState.communityDraftTitle,
                    onValueChange = onDraftTitleChange,
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = uiState.communityDraftContent,
                    onValueChange = onDraftContentChange,
                    label = { Text("Content") },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    maxLines = 6,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = uiState.communityDraftCategory,
                        onValueChange = onDraftCategoryChange,
                        label = { Text("Category slug") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = uiState.communityDraftFlair,
                        onValueChange = onDraftFlairChange,
                        label = { Text("Flair") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SkeuoSwitch(
                        checked = uiState.communityDraftSpoiler,
                        onCheckedChange = onDraftSpoilerChange,
                    )
                    Text("Mark as spoiler", color = TEXT, fontSize = 13.sp)
                }
                Button(
                    onClick = onCreatePost,
                    enabled = !uiState.isCreatingCommunityPost,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (uiState.isCreatingCommunityPost) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = AppColors.onAccent
                        )
                    } else {
                        Text("Create Community Post")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingCard(
            title = "Leaderboard",
            description = "Top aura contributors",
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    periodOptions.forEach { option ->
                        val selected = uiState.communityLeaderboardPeriod == option
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) Color.White else BG_CARD)
                                .border(1.dp, if (selected) Color.White else BORDER, RoundedCornerShape(999.dp))
                                .clickable { onLeaderboardPeriodChange(option) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                option.uppercase(),
                                color = if (selected) Color.Black else Color.White,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
                if (uiState.communityLeaderboard.isEmpty()) {
                    Text("No leaderboard data.", color = MUTED, fontSize = 13.sp)
                } else {
                    uiState.communityLeaderboard.take(10).forEach { user ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "#${user.rank} ${user.displayName ?: user.name}",
                                color = TEXT,
                                fontSize = 13.sp
                            )
                            Text("${user.aura} aura", color = MUTED, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SettingCard(
                title = "Posts",
                description = "Community feed",
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (uiState.isLoadingCommunity) {
                        Box(Modifier.fillMaxWidth().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = AppColors.accent, strokeWidth = 2.dp)
                        }
                    } else if (uiState.communityPosts.isEmpty()) {
                        Text("No posts found.", color = MUTED, fontSize = 13.sp)
                    } else {
                        uiState.communityPosts.forEach { post ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(BG_HOVER)
                                    .border(1.dp, BORDER, RoundedCornerShape(10.dp))
                                    .clickable { onOpenPost(post.id) }
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(post.title, color = TEXT, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                CommunityPostContent(
                                    rawContent = post.content,
                                    onMediaClick = onImageClick,
                                )
                                Text(
                                    "${post.category} • ${post.comments} comments • ${post.views} views • ${post.time ?: ""}",
                                    color = MUTED,
                                    fontSize = 11.sp,
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val voting = uiState.isVotingCommunityPostIds.contains(post.id)
                                    OutlinedButton(
                                        onClick = { onVote(post.id, 1) },
                                        enabled = !voting,
                                    ) { Text("▲ ${post.votes}") }
                                    OutlinedButton(
                                        onClick = { onVote(post.id, -1) },
                                        enabled = !voting,
                                    ) { Text("▼") }
                                    OutlinedButton(
                                        onClick = { onVote(post.id, 0) },
                                        enabled = !voting,
                                    ) { Text("Clear vote") }
                                }
                            }
                        }
                    }
                    if (uiState.communityHasMore) {
                        Button(
                            onClick = onLoadMore,
                            enabled = !uiState.isLoadingCommunityMore,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (uiState.isLoadingCommunityMore) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = AppColors.onAccent
                                )
                            } else {
                                Text("Load More")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunityFullscreenMediaDialog(
    imageUrl: String,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.background),
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Fullscreen media",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = AppColors.text)
            }
        }
    }
}

@Composable
private fun CommunityPostDetailDialog(
    uiState: SettingsUiState,
    postId: String,
    onDismiss: () -> Unit,
    onVote: (String, Int) -> Unit,
    onCommentDraftChange: (String) -> Unit,
    onCommentSpoilerChange: (Boolean) -> Unit,
    onSubmitComment: () -> Unit,
    onImageClick: (String) -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val post = uiState.communityDetailPost
        val voting = uiState.isVotingCommunityPostIds.contains(postId)
        val loggedIn = uiState.userProfile != null

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = AppColors.background,
        ) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TEXT,
                        )
                    }
                    Column(Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            "Post",
                            color = TEXT,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                HorizontalDivider(color = BORDER)

                if (post == null) {
                    Box(
                        Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (uiState.isLoadingCommunityDetail) {
                            CircularProgressIndicator(color = AppColors.accent, strokeWidth = 2.dp)
                        } else {
                            Text("Post could not be loaded.", color = MUTED, fontSize = 14.sp)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(post.title, color = TEXT, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    "${post.category}${post.flair?.let { " • $it" } ?: ""} • ${post.comments} comments • ${post.views} views • ${post.time ?: ""}",
                                    color = MUTED,
                                    fontSize = 11.sp,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { onVote(postId, 1) }, enabled = !voting) {
                                        Text("▲ ${post.votes}")
                                    }
                                    OutlinedButton(
                                        onClick = { onVote(postId, -1) },
                                        enabled = !voting
                                    ) { Text("▼") }
                                    OutlinedButton(
                                        onClick = { onVote(postId, 0) },
                                        enabled = !voting
                                    ) { Text("Clear vote") }
                                }
                                CommunityPostContent(
                                    rawContent = post.content,
                                    maxBodyLines = 10_000,
                                    previewImageCap = 10_000,
                                    onMediaClick = onImageClick,
                                )
                            }
                        }

                        item {
                            Text(
                                "Comments (${uiState.communityDetailComments.size})",
                                color = TEXT,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        items(uiState.communityDetailComments, key = { it.id }) { c ->
                            CommunityCommentCard(comment = c, onMediaClick = onImageClick)
                        }
                    }
                }

                if (!loggedIn) {
                    Text(
                        "Log in to reply to this post.",
                        color = MUTED,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                } else if (post != null) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(BG_HOVER)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = uiState.communityDetailCommentDraft,
                            onValueChange = onCommentDraftChange,
                            label = { Text("Write a comment") },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp, max = 140.dp),
                            maxLines = 5,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SkeuoSwitch(
                                checked = uiState.communityDetailCommentSpoiler,
                                onCheckedChange = onCommentSpoilerChange,
                            )
                            Text("Spoiler", color = TEXT, fontSize = 13.sp)
                        }
                        Button(
                            onClick = onSubmitComment,
                            enabled = !uiState.isPostingCommunityComment && uiState.communityDetailCommentDraft.isNotBlank(),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (uiState.isPostingCommunityComment) {
                                CircularProgressIndicator(
                                    Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = AppColors.onAccent,
                                )
                            } else {
                                Text("Post comment")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunityCommentCard(
    comment: Comment,
    onMediaClick: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(BG_HOVER)
            .border(1.dp, BORDER, RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val name = comment.authorDisplayName?.takeIf { it.isNotBlank() } ?: comment.author.orEmpty()
        Text(name, color = TEXT, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text(comment.created_at ?: "", color = MUTED, fontSize = 10.sp)
        CommunityPostContent(
            rawContent = comment.content,
            maxBodyLines = 10_000,
            previewImageCap = 10_000,
            onMediaClick = onMediaClick,
        )
    }
}

private val markdownImageRegex = Regex("!\\[[^\\]]*\\]\\(([^)\\s]+)\\)")
private val bareImageUrlRegex = Regex("""https?://\S+\.(?:png|jpe?g|gif|webp)(?:\?\S*)?""", RegexOption.IGNORE_CASE)

@Composable
private fun CommunityPostContent(
    rawContent: String,
    maxBodyLines: Int = 6,
    previewImageCap: Int = 3,
    onMediaClick: ((String) -> Unit)? = null,
) {
    if (rawContent.isBlank()) return

    val markdownImageMatches = markdownImageRegex.findAll(rawContent).map { it.groupValues[1] }.toList()
    val bareImageMatches = bareImageUrlRegex.findAll(rawContent).map { it.value }.toList()
    val imageUrls = (markdownImageMatches + bareImageMatches).distinct()

    val textWithoutMarkdownImages = markdownImageRegex.replace(rawContent, "")
    val cleanedText = imageUrls.fold(textWithoutMarkdownImages) { acc, url ->
        acc.replace(url, "")
    }.trim()

    val bodyUnlimited = maxBodyLines >= 1000

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (cleanedText.isNotBlank()) {
            Text(
                cleanedText,
                color = TEXT.copy(alpha = 0.75f),
                fontSize = 12.sp,
                maxLines = if (bodyUnlimited) Int.MAX_VALUE else maxBodyLines,
                overflow = if (bodyUnlimited) TextOverflow.Visible else TextOverflow.Ellipsis,
            )
        }

        val shownImages = if (previewImageCap >= 1000) imageUrls else imageUrls.take(previewImageCap)
        shownImages.forEach { imageUrl ->
            val base = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, BORDER, RoundedCornerShape(10.dp))
            AsyncImage(
                model = imageUrl,
                contentDescription = "Community media",
                contentScale = ContentScale.Crop,
                modifier =
                    if (onMediaClick != null) base.clickable { onMediaClick(imageUrl) } else base,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PreferencesTab(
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
    onResetPlayerUtilities: () -> Unit,
    onSave: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val launchDirectoryPicker = rememberDownloadDirectoryPicker { path ->
        path?.let {
            com.r3ap3redit.anisurgex.platform.persistFolderPermission(path)
            onDownloadPathChange(path)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        SettingCard(
            title = strings.defaultAudioLanguage,
            description = strings.defaultAudioLanguageDescription,
            modifier = Modifier.fillMaxWidth()
        ) {
            SettingsInlineRow(
                title = "Preferred Audio Track",
                caption = "Default audio language shown first when opening episodes",
                icon = Icons.Default.Headphones,
                iconColor = Color(0xFFA855F7),
            ) {
                SubDubDefaultSelector(
                    dubSelected = uiState.settings.defaultLang,
                    onSelect = onDefaultLangChange,
                )
            }
            SettingsRowDivider()
            SettingsToggleRow(
                title = "Remember Sub/Dub choice",
                caption = "Skip the audio format prompt and play your preferred track directly",
                checked = uiState.rememberAudioLang,
                onCheckedChange = onRememberAudioLangChange,
                icon = Icons.Default.History,
                iconColor = Color(0xFF8B5CF6),
            )
        }

        SettingCard(
            title = strings.appLanguage,
            description = strings.appLanguageDescription,
            modifier = Modifier.fillMaxWidth()
        ) {
            SettingsInlineRow(
                title = "Interface Language",
                caption = strings.systemDefaultEnglishFallback,
                icon = Icons.Default.Translate,
                iconColor = Color(0xFF10B981),
            ) {
                AppLanguageSelector(
                    selectedLocale = uiState.appLocale,
                    onLocaleSelected = onAppLocaleChange,
                    modifier = Modifier.widthIn(min = 200.dp, max = 280.dp),
                    showFallbackHint = false,
                )
            }
        }

        SettingCard(
            title = "Playback & Automation",
            description = "Auto-play, next episode, and skip ranges",
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                SettingsToggleRow(
                    title = strings.autoPlay,
                    caption = strings.autoPlayDescription,
                    checked = uiState.settings.autoPlay,
                    onCheckedChange = onAutoPlayChange,
                    icon = Icons.Default.PlayCircle,
                    iconColor = Color(0xFF3B82F6),
                )
                SettingsRowDivider()
                SettingsToggleRow(
                    title = strings.autoNext,
                    caption = strings.autoNextDescription,
                    checked = uiState.settings.autoNext,
                    onCheckedChange = onAutoNextChange,
                    icon = Icons.Default.SkipNext,
                    iconColor = Color(0xFF6366F1),
                )
                SettingsRowDivider()
                SettingsToggleRow(
                    title = strings.skipIntro,
                    caption = strings.skipIntroDescription,
                    checked = uiState.settings.skipIntro,
                    onCheckedChange = onSkipIntroChange,
                    icon = Icons.Default.FastForward,
                    iconColor = Color(0xFFF59E0B),
                )
                SettingsRowDivider()
                SettingsToggleRow(
                    title = strings.skipOutro,
                    caption = strings.skipOutroDescription,
                    checked = uiState.settings.skipOutro,
                    onCheckedChange = onSkipOutroChange,
                    icon = Icons.Default.LastPage,
                    iconColor = Color(0xFFF97316),
                )
                SettingsRowDivider()
                SettingsToggleRow(
                    title = strings.includeHentai,
                    caption = strings.includeHentaiDescription,
                    checked = uiState.includeHentai,
                    onCheckedChange = onIncludeHentaiChange,
                    icon = Icons.Default.Explicit,
                    iconColor = Color(0xFFEC4899),
                )
            }
        }

        SettingCard(
            title = strings.watchProgressSync,
            description = strings.watchProgressSyncDescription,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SettingsInlineRow(
                    title = "Completion Threshold",
                    caption = "Episode is marked as watched when video reaches this threshold",
                    icon = Icons.Default.CheckCircle,
                    iconColor = Color(0xFF06B6D4),
                ) {
                    Box(
                        modifier = Modifier
                            .shadow(2.dp, RoundedCornerShape(8.dp))
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF06B6D4).copy(alpha = 0.25f),
                                        Color(0xFF06B6D4).copy(alpha = 0.10f),
                                    )
                                )
                            )
                            .border(0.75.dp, Color(0xFF06B6D4).copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    ) {
                        Text(
                            "${uiState.settings.syncPercentage.toInt()}%",
                            color = Color(0xFF06B6D4),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                SkeuoSlider(
                    value = uiState.settings.syncPercentage.toFloat(),
                    onValueChange = { onSyncPercentageChange(kotlin.math.round(it).toInt()) },
                    valueRange = 50f..100f,
                    activeColor = Color(0xFF06B6D4),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Presets:", color = MUTED, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(70, 80, 85, 90, 95).forEach { preset ->
                            val active = uiState.settings.syncPercentage.toInt() == preset
                            SkeuoPresetChip(
                                label = "$preset%",
                                active = active,
                                activeColor = Color(0xFF06B6D4),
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
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SettingsInlineRow(
                    title = "Caption Text Scale",
                    caption = "Adjust caption font scale for embedded and external subtitles",
                    icon = Icons.Default.TextFields,
                    iconColor = Color(0xFFA855F7),
                ) {
                    Box(
                        modifier = Modifier
                            .shadow(2.dp, RoundedCornerShape(8.dp))
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFFA855F7).copy(alpha = 0.25f),
                                        Color(0xFFA855F7).copy(alpha = 0.10f),
                                    )
                                )
                            )
                            .border(0.75.dp, Color(0xFFA855F7).copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    ) {
                        Text(
                            "${uiState.subtitleSize}%",
                            color = Color(0xFFA855F7),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                SkeuoSlider(
                    value = uiState.subtitleSize.toFloat(),
                    onValueChange = { onSubtitleSizeChange(kotlin.math.round(it).toInt()) },
                    valueRange = 60f..200f,
                    activeColor = Color(0xFFA855F7),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Presets:", color = MUTED, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                activeColor = Color(0xFFA855F7),
                                onClick = { onSubtitleSizeChange(size) },
                            )
                        }
                    }
                }
            }
        }

        if (isAndroidPlatform || isDesktopPlatform) {
            SettingCard(
                title = "Player enhancements",
                description = "Global defaults for Anime4K, color, and mpv rendering. Player changes remain session-only.",
                modifier = Modifier.fillMaxWidth(),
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
                modifier = Modifier.fillMaxWidth(),
            ) {
                GlobalPlayerUtilitySettings(
                    settings = uiState.playerUtilities,
                    onChange = onPlayerUtilitiesChange,
                    onReset = onResetPlayerUtilities,
                )
            }
        }

        // Download Path Section - Full Width
        SettingCard(
            title = strings.downloadPath,
            description = strings.downloadPathDescription,
            modifier = Modifier.fillMaxWidth()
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
                icon = Icons.Default.Folder,
                iconColor = Color(0xFF10B981),
            ) {
                if (!fixedAndroidDownloadPath) {
                    Button(
                        onClick = { launchDirectoryPicker() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF10B981).copy(alpha = 0.16f),
                            contentColor = Color(0xFF10B981),
                        ),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.5.dp, Color(0xFF10B981).copy(alpha = 0.4f)),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Change folder", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Trigger Test Crash button (only for debugging)
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { throw RuntimeException("Test Crash triggered by user in Settings") },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF4444),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Trigger Test Crash", fontWeight = FontWeight.Bold)
        }

        // Save Button
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onSave,
            enabled = uiState.hasSettingsChanges && !uiState.isSaving,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (uiState.hasSettingsChanges) AppColors.accent else BG_CARD,
                contentColor = if (uiState.hasSettingsChanges) AppColors.onAccent else MUTED,
                disabledContainerColor = BG_CARD,
                disabledContentColor = MUTED
            ),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.align(Alignment.End)
        ) {
            if (uiState.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = AppColors.onAccent,
                    strokeWidth = 2.dp
                )
            } else {
                Text(strings.saveChanges, fontWeight = FontWeight.Medium)
            }
        }
    }
}

// ── Skeuomorphism x Neumorphism Tactile Components ──────────────────────────

/**
 * Skeuomorphic x Neumorphic tactile switch:
 * - Recessed capsule well (dark cavity when OFF, illuminated neon track when ON)
 * - Beveled inner shadow rim
 * - Raised 3D tactile circular knob with specular rim and ambient drop shadow
 * - Glowing center indicator LED
 */
@Composable
internal fun SkeuoSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    activeColor: Color = Color(0xFFF59E0B),
) {
    val trackWidth = 48.dp
    val trackHeight = 28.dp
    val thumbSize = 22.dp
    val padding = 3.dp
    val maxOffset = trackWidth - thumbSize - (padding * 2)

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) maxOffset else 0.dp,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "switch_thumb",
    )

    val shape = CircleShape

    Box(
        modifier = modifier
            .width(trackWidth)
            .height(trackHeight)
            .then(
                if (checked) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = shape,
                        spotColor = Color(0xFFF59E0B).copy(alpha = 0.65f),
                        ambientColor = Color(0xFFF59E0B).copy(alpha = 0.35f),
                    )
                } else Modifier
            )
            .clip(shape)
            .background(
                if (checked) {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFFFBBF24),
                            Color(0xFFF59E0B),
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xEB141726),
                            Color(0xF8080910),
                        )
                    )
                }
            )
            .border(
                BorderStroke(
                    1.dp,
                    if (checked) {
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.55f),
                                Color(0xFFFBBF24).copy(alpha = 0.80f),
                                Color(0xFFF59E0B),
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.24f),
                                Color.White.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.03f),
                                Color.White.copy(alpha = 0.14f),
                            )
                        )
                    }
                ),
                shape,
            )
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(padding),
        contentAlignment = Alignment.CenterStart,
    ) {
        // High-contrast Liquid Glass Thumb
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(thumbSize)
                .shadow(
                    elevation = if (checked) 2.dp else 4.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.5f),
                    spotColor = Color.Black.copy(alpha = 0.7f),
                )
                .clip(CircleShape)
                .background(
                    if (checked) {
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF1E2130),
                                Color(0xFF090A10),
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFFF1F5F9),
                                Color(0xFFCBD5E1),
                            )
                        )
                    }
                )
                .border(
                    BorderStroke(
                        0.75.dp,
                        if (checked) {
                            Color.White.copy(alpha = 0.18f)
                        } else {
                            Color.White.copy(alpha = 0.65f)
                        }
                    ),
                    CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFBBF24))
                )
            }
        }
    }
}

/**
 * Liquid Glass Tactile Slider (Desktop Dock UI/UX):
 * - Obsidian liquid glass trench with specular hairline border
 * - Glowing vibrant neon amber liquid fill
 * - Smooth liquid glass circular disc thumb with amber core
 */
@Composable
internal fun SkeuoSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    activeColor: Color = Color(0xFFF59E0B),
    enabled: Boolean = true,
) {
    val rangeSpan = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.001f)
    val fraction = ((value - valueRange.start) / rangeSpan).coerceIn(0f, 1f)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        val totalWidth = maxWidth
        val thumbSize = 22.dp
        val trackHeight = 8.dp
        val density = LocalDensity.current
        val maxPx = with(density) { (totalWidth - thumbSize).toPx() }
        val thumbOffsetDp = (totalWidth - thumbSize) * fraction

        val trackShape = CircleShape

        // Liquid Glass Trench Track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .clip(trackShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xEB141726),
                            Color(0xF8080910),
                        )
                    )
                )
                .border(
                    BorderStroke(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.22f),
                                Color.White.copy(alpha = 0.06f),
                            )
                        )
                    ),
                    trackShape,
                )
                .pointerInput(enabled, rangeSpan) {
                    if (!enabled) return@pointerInput
                    detectTapGestures { offset ->
                        val tapFraction = (offset.x / size.width).coerceIn(0f, 1f)
                        val newValue = valueRange.start + (tapFraction * rangeSpan)
                        onValueChange(newValue)
                    }
                },
        ) {
            // Radiant amber liquid fill
            if (fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .clip(trackShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFFFBBF24),
                                    Color(0xFFF59E0B),
                                )
                            )
                        )
                )
            }
        }

        // Liquid Glass Thumb
        Box(
            modifier = Modifier
                .offset(x = thumbOffsetDp)
                .size(thumbSize)
                .shadow(
                    elevation = 6.dp,
                    shape = CircleShape,
                    ambientColor = Color.Black.copy(alpha = 0.5f),
                    spotColor = Color(0xFFF59E0B).copy(alpha = 0.6f),
                )
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFFFFFFFF),
                            Color(0xFFE2E8F0),
                        )
                    )
                )
                .border(
                    BorderStroke(1.dp, Color.White),
                    CircleShape,
                )
                .pointerInput(enabled, rangeSpan, maxPx) {
                    if (!enabled) return@pointerInput
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val currentPx = maxPx * fraction
                        val newPx = (currentPx + dragAmount.x).coerceIn(0f, maxPx)
                        val newFraction = if (maxPx > 0f) newPx / maxPx else 0f
                        val newValue = valueRange.start + (newFraction * rangeSpan)
                        onValueChange(newValue)
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF59E0B))
            )
        }
    }
}

/**
 * Liquid Glass Preset Pill (Desktop Dock UI/UX):
 * - Active: Amber glowing pill with high-contrast text and specular amber highlight
 * - Inactive: Frosted translucent obsidian pill with specular hairline border and hover spring physics
 */
@Composable
internal fun SkeuoPresetChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    activeColor: Color = Color(0xFFF59E0B),
    modifier: Modifier = Modifier,
) {
    val chipShape = CircleShape
    val inter = remember { MutableInteractionSource() }
    val isHovered by inter.collectIsHoveredAsState()

    val lift by animateDpAsState(
        targetValue = if (isHovered && !active) (-1.5).dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "chip_lift",
    )

    Box(
        modifier = modifier
            .offset(y = lift)
            .shadow(
                elevation = if (active) 8.dp else if (isHovered) 4.dp else 1.dp,
                shape = chipShape,
                ambientColor = if (active) Color(0xFFF59E0B).copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.4f),
                spotColor = if (active) Color(0xFFF59E0B).copy(alpha = 0.70f) else Color.Black.copy(alpha = 0.6f),
            )
            .clip(chipShape)
            .background(
                if (active) {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFFFBBF24),
                            Color(0xFFF59E0B),
                        )
                    )
                } else if (isHovered) {
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.16f),
                            Color.White.copy(alpha = 0.06f),
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xEB141726),
                            Color(0xF8080910),
                        )
                    )
                }
            )
            .border(
                BorderStroke(
                    1.dp,
                    if (active) {
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.55f),
                                Color(0xFFFBBF24).copy(alpha = 0.80f),
                                Color(0xFFF59E0B),
                            )
                        )
                    } else if (isHovered) {
                        BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)).brush
                    } else {
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.22f),
                                Color.White.copy(alpha = 0.06f),
                            )
                        )
                    }
                ),
                chipShape,
            )
            .hoverable(inter)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (active) Color.Black else if (isHovered) Color.White else AppColors.textMuted,
            fontSize = 12.sp,
            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
            letterSpacing = (-0.1).sp,
        )
    }
}

// ── Setting Card Component (Skeuomorphism x Neumorphism) ─────────────────────
@Composable
private fun SettingCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardShape = RoundedCornerShape(20.dp)

    Column(modifier = modifier.padding(bottom = 22.dp)) {
        // Modern Header with glowing amber accent pill and clean typography
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .shadow(4.dp, CircleShape, spotColor = AppColors.accent)
                    .clip(CircleShape)
                    .background(AppColors.accent),
            )
            Text(
                title,
                color = Color.White,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.2).sp,
            )
        }
        if (description.isNotBlank()) {
            Text(
                description,
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 6.dp, bottom = 10.dp),
            )
        }
        // Liquid Glass Card Slab matching the Desktop Dock
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = cardShape,
                    ambientColor = Color.Black.copy(alpha = 0.45f),
                    spotColor = Color.Black.copy(alpha = 0.70f),
                )
                .clip(cardShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xEB141726),
                            Color(0xF20D0F18),
                            Color(0xF8080910),
                        )
                    )
                )
                .border(
                    BorderStroke(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.22f),
                                Color.White.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.03f),
                                Color.White.copy(alpha = 0.12f),
                            )
                        )
                    ),
                    cardShape,
                )
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                content()
            }
        }
    }
}

/** Subtle hairline glass divider between rows inside a [SettingCard] group. */
@Composable
internal fun SettingsRowDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        color = Color.White.copy(alpha = 0.07f),
        thickness = 0.75.dp
    )
}

@Composable
private fun SubDubDefaultSelector(
    dubSelected: Boolean,
    onSelect: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val troughShape = RoundedCornerShape(12.dp)
    val pillShape = RoundedCornerShape(10.dp)

    // Inset Recessed Well
    Row(
        modifier = modifier
            .clip(troughShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0A0B11),
                        Color(0xFF141520),
                    )
                )
            )
            .border(
                BorderStroke(
                    0.75.dp,
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF050508),
                            Color(0x22FFFFFF),
                        )
                    )
                ),
                troughShape,
            )
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf("sub" to "Sub", "dub" to "Dub").forEach { (key, label) ->
            val isSelected = if (key == "dub") dubSelected else !dubSelected
            Box(
                modifier = Modifier
                    .then(
                        if (isSelected) {
                            Modifier
                                .shadow(
                                    elevation = 3.dp,
                                    shape = pillShape,
                                    ambientColor = Color.Black.copy(alpha = 0.6f),
                                    spotColor = Color.Black.copy(alpha = 0.7f),
                                )
                                .clip(pillShape)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0xFFA855F7),
                                            Color(0xFF7C3AED),
                                        )
                                    )
                                )
                                .border(
                                    BorderStroke(
                                        0.75.dp,
                                        Brush.verticalGradient(
                                            listOf(
                                                Color(0x60FFFFFF),
                                                Color(0x10FFFFFF),
                                            )
                                        )
                                    ),
                                    pillShape,
                                )
                        } else {
                            Modifier
                                .clip(pillShape)
                                .background(Color.Transparent)
                        }
                    )
                    .clickable { onSelect(key == "dub") }
                    .padding(horizontal = 18.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    color = if (isSelected) Color.White else MUTED,
                    fontSize = 12.5.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                )
            }
        }
    }
}

/**
 * Settings list row: title (+ optional caption) on the left, tactile [SkeuoSwitch] on the right.
 * Optional colored icon badge for modern visual hierarchy.
 */
@Composable
internal fun SettingsToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    caption: String? = null,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    iconColor: Color = AppColors.accent,
    modifier: Modifier = Modifier,
) {
    val inter = remember { MutableInteractionSource() }
    val isHovered by inter.collectIsHoveredAsState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isHovered) Color(0x0CFFFFFF) else Color.Transparent)
            .hoverable(inter)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            // Inset Tactile Well for the Icon
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF0B0C12),
                                Color(0xFF161722),
                            )
                        )
                    )
                    .border(
                        BorderStroke(
                            0.75.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF06070B),
                                    iconColor.copy(alpha = 0.35f),
                                )
                            )
                        ),
                        RoundedCornerShape(11.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = if (enabled) TEXT else MUTED.copy(alpha = 0.55f),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 17.sp,
            )
            if (!caption.isNullOrBlank()) {
                Text(
                    caption,
                    color = MUTED.copy(alpha = 0.8f),
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        // Tactile 3D SkeuoSwitch
        SkeuoSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            activeColor = iconColor,
        )
    }
}

/**
 * Modern settings inline row: colored icon tile on the left, title (+ optional caption),
 * and custom trailing control (e.g. segmented pill, dropdown, badge, or button) on the right.
 */
@Composable
internal fun SettingsInlineRow(
    title: String,
    caption: String? = null,
    icon: ImageVector? = null,
    iconColor: Color = AppColors.accent,
    modifier: Modifier = Modifier,
    trailingContent: @Composable () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF0B0C12),
                                Color(0xFF161722),
                            )
                        )
                    )
                    .border(
                        BorderStroke(
                            0.75.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF06070B),
                                    iconColor.copy(alpha = 0.35f),
                                )
                            )
                        ),
                        RoundedCornerShape(11.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f, fill = true),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                title,
                color = TEXT,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 17.sp,
            )
            if (!caption.isNullOrBlank()) {
                Text(
                    caption,
                    color = MUTED.copy(alpha = 0.8f),
                    fontSize = 11.5.sp,
                    lineHeight = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        Box(
            modifier = Modifier.wrapContentSize(),
            contentAlignment = Alignment.CenterEnd,
        ) {
            trailingContent()
        }
    }
}

@Composable
private fun SettingToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    enabled: Boolean = true,
) {
    SettingsToggleRow(
        title = label,
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
    )
}

@Composable
private fun GlobalEnhancementSettings(
    settings: PlayerEnhancementSettings,
    onChange: (PlayerEnhancementSettings) -> Unit,
    onReset: () -> Unit,
) {
    var pendingShader by remember { mutableStateOf<ShaderPreset?>(null) }
    var showAdvanced by remember { mutableStateOf(false) }

    pendingShader?.let { preset ->
        AlertDialog(
            onDismissRequest = { pendingShader = null },
            title = { Text("Use ${preset.cost.label} shader?") },
            text = { Text("This mode can increase heat and battery use and may drop frames on some devices.") },
            confirmButton = {
                TextButton(onClick = {
                    onChange(settings.copy(shaderPreset = preset.id))
                    pendingShader = null
                }) { Text("Use shader") }
            },
            dismissButton = {
                TextButton(onClick = { pendingShader = null }) { Text("Cancel") }
            },
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                    Text(label, color = TEXT, fontSize = 13.sp)
                    Text(current.toString(), color = MUTED, fontSize = 12.sp)
                }
                SkeuoSlider(
                    value = current.toFloat(),
                    onValueChange = { raw ->
                        val value = raw.toInt()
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

        SettingToggle(settings.deband, { onChange(settings.copy(deband = it)) }, "Debanding")
        SettingsChoice(
            "Interpolation mode",
            settings.interpolationMode,
            listOf(
                "off" to "Off",
                "auto" to "Auto",
                "60" to "60fps",
                "90" to "90fps",
                "120" to "120fps",
            ),
        ) { onChange(settings.copy(interpolationMode = it)) }
        if (settings.interpolationMode != "off") {
            SettingsChoice(
                "Interpolation quality",
                settings.interpolationQuality,
                listOf(
                    "oversample" to "Fast",
                    "mitchell" to "Balanced",
                    "spline36" to "Quality",
                    "ginseng" to "Best",
                ),
            ) { onChange(settings.copy(interpolationQuality = it)) }
            if (settings.interpolationMode == "auto") {
                Text(
                    "Uses extra GPU — recommended for powerful devices",
                    color = MUTED,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp),
                )
            } else {
                Text(
                    "Explicit FPS targets are heavy — use Auto on mobile",
                    color = MUTED,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp),
                )
            }
        }
        SettingToggle(settings.temporalDither, { onChange(settings.copy(temporalDither = it)) }, "Temporal dithering")

        TextButton(onClick = { showAdvanced = !showAdvanced }) {
            Icon(
                if (showAdvanced) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
            )
            Spacer(Modifier.width(6.dp))
            Text("Advanced rendering")
        }

        if (showAdvanced) {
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
                PlayerEnhancementOptions.ditherDepths.map { it to it }) {
                onChange(settings.copy(ditherDepth = it))
            }
            SettingsChoice(
                "Tone mapping",
                settings.toneMapping,
                PlayerEnhancementOptions.toneMappings.map { it to it }) {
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

        OutlinedButton(onClick = onReset, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.RestartAlt, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Reset enhancements")
        }
    }
}

@Composable
private fun GlobalPlayerUtilitySettings(
    settings: PlayerUtilitySettings,
    onChange: (PlayerUtilitySettings) -> Unit,
    onReset: () -> Unit,
) {
    var showSubtitleStyle by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
            color = MUTED,
            fontSize = 12.sp,
            lineHeight = 17.sp,
        )

        TextButton(onClick = { showSubtitleStyle = !showSubtitleStyle }) {
            Icon(
                if (showSubtitleStyle) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
            )
            Spacer(Modifier.width(6.dp))
            Text("Subtitle style")
        }

        if (showSubtitleStyle) {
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
            SettingsUtilityIntSlider("Outline width", settings.subtitleOutlineWidth, 0..10) {
                onChange(settings.copy(subtitleOutlineWidth = it))
            }
            SettingsUtilityIntSlider("Subtitle opacity", settings.subtitleOpacity, 10..100) {
                onChange(settings.copy(subtitleOpacity = it))
            }
            SettingsUtilityIntSlider("Background opacity", settings.subtitleBackgroundOpacity, 0..100) {
                onChange(settings.copy(subtitleBackgroundOpacity = it))
            }
            SettingsUtilityIntSlider("Bottom margin", settings.subtitleBottomMargin, 0..25) {
                onChange(settings.copy(subtitleBottomMargin = it))
            }
        }

        OutlinedButton(onClick = onReset, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.RestartAlt, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Reset player utilities")
        }
    }
}

@Composable
private fun SettingsUtilityDelaySlider(
    label: String,
    value: Double,
    onValueChange: (Double) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = TEXT, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF090A10))
                    .border(0.5.dp, Color(0x25FFFFFF), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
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
    onValueChange: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = TEXT, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF090A10))
                    .border(0.5.dp, Color(0x25FFFFFF), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    value.toString(),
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
    var expanded by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, BORDER),
        ) {
            Text(
                label,
                color = TEXT,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Start,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                selected,
                color = MUTED,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 180.dp),
            )
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = MUTED)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            values.forEach { (id, title) ->
                DropdownMenuItem(
                    text = { Text(title) },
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
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(modifier = Modifier.wrapContentWidth()) {
            val inter = remember { MutableInteractionSource() }
            val isHovered by inter.collectIsHoveredAsState()
            val buttonShape = RoundedCornerShape(12.dp)

            Row(
                modifier = Modifier
                    .shadow(3.dp, buttonShape, ambientColor = Color.Black.copy(alpha = 0.5f))
                    .clip(buttonShape)
                    .background(
                        Brush.verticalGradient(
                            if (isHovered) {
                                listOf(Color(0xFF26283B), Color(0xFF181A28))
                            } else {
                                listOf(Color(0xFF1F2132), Color(0xFF131420))
                            }
                        )
                    )
                    .border(
                        BorderStroke(
                            0.85.dp,
                            Brush.verticalGradient(
                                if (isHovered) {
                                    listOf(Color(0x60FFFFFF), Color(0x18FFFFFF))
                                } else {
                                    listOf(Color(0x35FFFFFF), Color(0x0AFFFFFF))
                                }
                            )
                        ),
                        buttonShape
                    )
                    .clickable(
                        interactionSource = inter,
                        indication = null,
                        onClick = { expanded = true }
                    )
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981))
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

                val arrowRotation by animateFloatAsState(
                    targetValue = if (expanded) 180f else 0f,
                    animationSpec = tween(durationMillis = 200),
                    label = "arrow_rot",
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = if (isHovered) AppColors.text else AppColors.textMuted,
                    modifier = Modifier
                        .size(18.dp)
                        .graphicsLayer { rotationZ = arrowRotation },
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF1A1C2B),
                                Color(0xFF11121C),
                            )
                        )
                    )
                    .border(
                        BorderStroke(0.85.dp, Color(0x30FFFFFF)),
                        RoundedCornerShape(14.dp)
                    ),
            ) {
                AppLocale.entries.forEach { locale ->
                    val isSelected = locale == selectedLocale
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    locale.nativeName,
                                    color = if (isSelected) Color.White else AppColors.text,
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
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color(0xFF10B981),
                                        modifier = Modifier.size(14.dp),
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
                color = MUTED,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            )
        }
    }
}


// ── About Tab (Desktop) ─────────────────────────────────────────────────────────
@Composable
private fun AboutTab() {
    Column(modifier = Modifier.fillMaxWidth()) {
        SettingCard(
            title = "Anisuge",
            description = "v$AppVersion",
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Anisuge is a Kuudere client for streaming anime content.",
                    color = TEXT,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
                Text(
                    "Anonymous device metrics (install id, platform, app version) may be sent to help improve the app. No account or personal data is included. An opt-out setting may be added later.",
                    color = MUTED,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
        }

        SettingCard(
            title = "App Stats",
            description = "Current build and host telemetry",
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                DesktopAboutStatRow("Hostname", "Project.R")
                SettingsRowDivider(modifier = Modifier.padding(vertical = 10.dp))
                DesktopAboutStatRow("Version", AppVersion)
            }
        }
    }
}

@Composable
private fun DesktopAboutStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = MUTED, fontSize = 14.sp)
        Text(value, color = TEXT, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}


// ── Mobile Content Composables ──────────────────────────────────────────────────

@Composable
private fun MobilePreferencesContent(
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
    onResetPlayerUtilities: () -> Unit,
    onSave: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val launchDirectoryPicker = rememberDownloadDirectoryPicker { path ->
        path?.let {
            com.r3ap3redit.anisurgex.platform.persistFolderPermission(path)
            onDownloadPathChange(path)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            strings.defaultAudioLanguage,
            color = TEXT,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            strings.defaultAudioLanguageDescription,
            color = MUTED,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )
        SubDubDefaultSelector(
            dubSelected = uiState.settings.defaultLang,
            onSelect = onDefaultLangChange,
        )
        HorizontalDivider(thickness = 0.5.dp, color = BORDER, modifier = Modifier.padding(vertical = 8.dp))
        SettingsToggleRow(
            title = "Remember Sub/Dub choice",
            checked = uiState.rememberAudioLang,
            onCheckedChange = onRememberAudioLangChange,
            caption = "Skip the Sub/Dub prompt when starting an episode",
        )

        HorizontalDivider(thickness = 1.dp, color = BORDER, modifier = Modifier.padding(vertical = 16.dp))

        Text(
            strings.appLanguage,
            color = TEXT,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            strings.appLanguageDescription,
            color = MUTED,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )
        AppLanguageSelector(
            selectedLocale = uiState.appLocale,
            onLocaleSelected = onAppLocaleChange
        )

        HorizontalDivider(thickness = 1.dp, color = BORDER, modifier = Modifier.padding(vertical = 16.dp))

        MobileSettingRow(
            title = strings.autoPlay,
            description = strings.autoPlayDescription,
            checked = uiState.settings.autoPlay,
            onCheckedChange = onAutoPlayChange
        )
        MobileSettingRow(
            title = strings.autoNext,
            description = strings.autoNextDescription,
            checked = uiState.settings.autoNext,
            onCheckedChange = onAutoNextChange
        )
        MobileSettingRow(
            title = strings.skipIntro,
            description = strings.skipIntroDescription,
            checked = uiState.settings.skipIntro,
            onCheckedChange = onSkipIntroChange
        )
        MobileSettingRow(
            title = strings.skipOutro,
            description = strings.skipOutroDescription,
            checked = uiState.settings.skipOutro,
            onCheckedChange = onSkipOutroChange
        )
        MobileSettingRow(
            title = strings.includeHentai,
            description = strings.includeHentaiDescription,
            checked = uiState.includeHentai,
            onCheckedChange = onIncludeHentaiChange
        )
        if (isAndroidPlatform || isDesktopPlatform) {
            Text("Player enhancements", color = TEXT, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(
                "Global Anime4K and mpv rendering defaults",
                color = MUTED,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )
            GlobalEnhancementSettings(
                settings = uiState.playerEnhancements,
                onChange = onPlayerEnhancementsChange,
                onReset = onResetPlayerEnhancements,
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text("Player utilities", color = TEXT, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(
                "Global subtitle styling, sync, and seek defaults",
                color = MUTED,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )
            GlobalPlayerUtilitySettings(
                settings = uiState.playerUtilities,
                onChange = onPlayerUtilitiesChange,
                onReset = onResetPlayerUtilities,
            )
            HorizontalDivider(thickness = 1.dp, color = BORDER, modifier = Modifier.padding(vertical = 16.dp))
        }

        Text(
            strings.watchProgressSync,
            color = TEXT,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            strings.watchProgressSyncDescription,
            color = MUTED,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SkeuoSlider(
                value = uiState.settings.syncPercentage.toFloat(),
                onValueChange = { onSyncPercentageChange(kotlin.math.round(it).toInt()) },
                valueRange = 50f..100f,
                activeColor = AppColors.accent,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                "${uiState.settings.syncPercentage.toInt()}%",
                color = TEXT,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        HorizontalDivider(thickness = 1.dp, color = BORDER, modifier = Modifier.padding(vertical = 16.dp))

        Text(
            strings.subtitleSize,
            color = TEXT,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            strings.subtitleSizeDescription,
            color = MUTED,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SkeuoSlider(
                value = uiState.subtitleSize.toFloat(),
                onValueChange = { onSubtitleSizeChange(kotlin.math.round(it).toInt()) },
                valueRange = 60f..200f,
                activeColor = AppColors.accent,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text("${uiState.subtitleSize}%", color = TEXT, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }

        HorizontalDivider(thickness = 1.dp, color = BORDER, modifier = Modifier.padding(vertical = 16.dp))

        Text(
            "Download Path",
            color = TEXT,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            "Custom directory for your downloaded anime files",
            color = MUTED,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(BG)
                .border(1.dp, BORDER, RoundedCornerShape(10.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val fixedAndroidDownloadPath = PlatformName == "Android"
            val isPathValid = remember(uiState.downloadPath) {
                if (fixedAndroidDownloadPath || uiState.downloadPath.isBlank()) true
                else com.r3ap3redit.anisurgex.platform.isFolderWritable(uiState.downloadPath)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (fixedAndroidDownloadPath) {
                        "Downloads/Mizuki"
                    } else if (isPathValid) {
                        com.r3ap3redit.anisurgex.platform.formatDisplayPath(uiState.downloadPath)
                    } else {
                        "Location Restricted"
                    },
                    color = if (fixedAndroidDownloadPath || uiState.downloadPath.isBlank() || !isPathValid) MUTED else TEXT,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!fixedAndroidDownloadPath && !isPathValid) {
                    Text(
                        "Choose a folder with write access.",
                        color = Color.Red.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            if (!fixedAndroidDownloadPath) {
                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "Change",
                    color = AppColors.onAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AppColors.accent)
                        .clickable { launchDirectoryPicker() }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        // Trigger Test Crash button (only for debugging)
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { throw RuntimeException("Test Crash triggered by user in Mobile Settings") },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF4444),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Trigger Test Crash", fontWeight = FontWeight.Bold)
        }

        if (uiState.hasSettingsChanges) {
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onSave,
                enabled = !uiState.isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Save Changes", fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun MobileSettingRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = TEXT, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            if (description.isNotBlank()) {
                Text(description, color = MUTED, fontSize = 12.5.sp, modifier = Modifier.padding(top = 2.dp))
            }
        }
        SkeuoSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}


// ── About Content ───────────────────────────────────────────────────────────────
@Composable
private fun MobileAboutContent() {
    Column(modifier = Modifier.fillMaxWidth()) {
        // App Icon / Logo area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // App name/logo placeholder
                Text(
                    "Anisuge",
                    color = TEXT,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "v$AppVersion",
                    color = MUTED,
                    fontSize = 14.sp
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = BORDER)

        // App Stats Section
        Text(
            "APP STATS",
            color = MUTED,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        AboutStatItem("Hostname", "Project.R")
        AboutStatItem("Version", AppVersion)

        Spacer(modifier = Modifier.height(24.dp))

        HorizontalDivider(thickness = 1.dp, color = BORDER)

        // Credits / Info
        Text(
            "ABOUT",
            color = MUTED,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        Text(
            "Anisuge is a Kuudere client for streaming anime content.",
            color = TEXT,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "Anonymous device metrics (install id, platform, app version) may be sent to help improve the app. No account or personal data is included. An opt-out setting may be added later.",
            color = MUTED,
            fontSize = 12.sp,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun AboutStatItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = MUTED, fontSize = 14.sp)
        Text(value, color = TEXT, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

// ── Helpers ─────────────────────────────────────────────────────────────────────
private fun formatRelativeTime(timestamp: String): String {
    return try {
        val instant = kotlinx.datetime.Instant.parse(timestamp)
        val now = kotlinx.datetime.Clock.System.now()
        val diff = now - instant

        when {
            diff.inWholeMinutes < 1 -> "just now"
            diff.inWholeMinutes < 60 -> "${diff.inWholeMinutes}m ago"
            diff.inWholeHours < 24 -> "${diff.inWholeHours}h ago"
            diff.inWholeDays < 30 -> "${diff.inWholeDays}d ago"
            else -> "${diff.inWholeDays / 30}mo ago"
        }
    } catch (e: Exception) {
        timestamp
    }
}

// ── Storage Tab ────────────────────────────────────────────────────────────────
@Composable
private fun StorageTab(
    uiState: SettingsUiState,
    onRefresh: () -> Unit,
    onClearFontCache: () -> Unit,
    onDeleteAnime: (String, String) -> Unit,
    formatBytes: (Long) -> String,
    formatBytesCompact: (Long) -> String,
) {
    LaunchedEffect(Unit) {
        onRefresh()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (uiState.isLoadingStorage) {
            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppColors.accent)
            }
        } else {
            val storageInfo = uiState.storageInfo
            val downloadInfo = uiState.downloadStorageInfo

            if (storageInfo != null) {
                SettingCard(
                    title = "Disk usage",
                    description = "Downloads, cache, and free space on this device",
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    StorageOverviewCard(storageInfo, formatBytes, formatBytesCompact, embedded = true)
                }

                SettingCard(
                    title = "Downloads",
                    description = if (downloadInfo != null && downloadInfo.animeFolders.isNotEmpty()) {
                        "${downloadInfo.animeFolders.size} series on disk"
                    } else {
                        "Offline episode files"
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (downloadInfo != null && downloadInfo.animeFolders.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            downloadInfo.animeFolders.forEach { anime ->
                                AnimeStorageCard(
                                    anime = anime,
                                    formatBytes = formatBytes,
                                    onDelete = { onDeleteAnime(anime.animeId, anime.title) },
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("No downloads yet", color = MUTED, fontSize = 13.sp)
                        }
                    }
                }

                SettingCard(
                    title = "Cache",
                    description = "Does not remove downloads",
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onClearFontCache,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFE50914).copy(alpha = 0.14f),
                                contentColor = Color(0xFFE50914),
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(40.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                        ) {
                            Text(
                                "Clear fonts (${formatBytesCompact(storageInfo.fontCache.size)})",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                maxLines = 1,
                            )
                        }
                        OutlinedButton(
                            onClick = onRefresh,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TEXT),
                            border = BorderStroke(0.5.dp, BORDER),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(40.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                        ) {
                            Text("Refresh", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StorageOverviewCard(
    storageInfo: StorageInfo,
    formatBytes: (Long) -> String,
    formatBytesCompact: (Long) -> String,
    embedded: Boolean = false,
) {
    val totalSpace = storageInfo.totalUsed + storageInfo.freeSpace
    val usedPercent = if (totalSpace > 0) (storageInfo.totalUsed * 100 / totalSpace).toInt() else 0

    Column(
        modifier = if (embedded) {
            Modifier.fillMaxWidth()
        } else {
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(SETTINGS_CARD_R))
                .background(BG_CARD)
                .border(0.5.dp, BORDER, RoundedCornerShape(SETTINGS_CARD_R))
                .padding(16.dp)
        },
    ) {
            if (!embedded) {
                Text(
                    "Storage usage",
                    color = TEXT,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(BG_HOVER)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    // Downloads
                    val downloadsPercent = if (storageInfo.totalUsed > 0) {
                        (storageInfo.downloads.size.toFloat() / storageInfo.totalUsed)
                    } else 0f
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(downloadsPercent.coerceAtLeast(0.01f))
                            .background(Color(0xFF3B82F6))
                    )
                    // Font Cache
                    val fontPercent = if (storageInfo.totalUsed > 0) {
                        (storageInfo.fontCache.size.toFloat() / storageInfo.totalUsed)
                    } else 0f
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(fontPercent.coerceAtLeast(0.01f))
                            .background(Color(0xFF8B5CF6))
                    )
                    // Settings
                    val settingsPercent = if (storageInfo.totalUsed > 0) {
                        (storageInfo.settings.size.toFloat() / storageInfo.totalUsed)
                    } else 0f
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(settingsPercent.coerceAtLeast(0.01f))
                            .background(Color(0xFF10B981))
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                "${formatBytes(storageInfo.totalUsed)} used of ${formatBytes(totalSpace)} ($usedPercent%)",
                color = MUTED,
                fontSize = 13.sp,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                StorageLegendItem(
                    color = Color(0xFF3B82F6),
                    label = "Downloads",
                    value = formatBytesCompact(storageInfo.downloads.size),
                )
                StorageLegendItem(
                    color = Color(0xFF8B5CF6),
                    label = "Font cache",
                    value = formatBytesCompact(storageInfo.fontCache.size),
                )
                StorageLegendItem(
                    color = Color(0xFF10B981),
                    label = "Settings",
                    value = formatBytesCompact(storageInfo.settings.size),
                )
            }
    }
}

@Composable
private fun StorageLegendItem(color: Color, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(label, color = MUTED, fontSize = 12.sp)
            Text(value, color = TEXT, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun AnimeStorageCard(
    anime: com.r3ap3redit.anisurgex.data.models.AnimeFolderInfo,
    formatBytes: (Long) -> String,
    onDelete: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(BG_CARD)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    anime.title,
                    color = TEXT,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${anime.episodeCount} episodes • ${formatBytes(anime.size)}",
                    color = MUTED,
                    fontSize = 13.sp
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color(0xFFE50914)
                )
            }
        }
    }
}

// ── Mobile Storage Content ─────────────────────────────────────────────────────
@Composable
private fun MobileStorageContent(
    uiState: SettingsUiState,
    onRefresh: () -> Unit,
    onClearFontCache: () -> Unit,
    onDeleteAnime: (String, String) -> Unit,
    formatBytes: (Long) -> String,
    formatBytesCompact: (Long) -> String,
) {
    LaunchedEffect(Unit) {
        onRefresh()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (uiState.isLoadingStorage) {
            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppColors.accent)
            }
        } else {
            val storageInfo = uiState.storageInfo
            val downloadInfo = uiState.downloadStorageInfo

            if (storageInfo != null) {
                // Storage Overview
                MobileStorageOverview(storageInfo, formatBytes, formatBytesCompact)

                Spacer(modifier = Modifier.height(24.dp))

                // Downloads Section
                if (downloadInfo != null && downloadInfo.animeFolders.isNotEmpty()) {
                    Text(
                        "Downloads (${downloadInfo.animeFolders.size} anime)",
                        color = TEXT,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    downloadInfo.animeFolders.forEach { anime ->
                        AnimeStorageCard(
                            anime = anime,
                            formatBytes = formatBytes,
                            onDelete = { onDeleteAnime(anime.animeId, anime.title) }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(BG_CARD)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No downloads yet",
                            color = MUTED,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Cache Actions
                OutlinedButton(
                    onClick = onClearFontCache,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE50914)),
                    border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                        brush = androidx.compose.ui.graphics.SolidColor(
                            Color(0xFFE50914).copy(alpha = 0.5f)
                        )
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Clear Font Cache (${formatBytesCompact(storageInfo.fontCache.size)})")
                }
            }
        }
    }
}

@Composable
private fun MobileStorageOverview(
    storageInfo: StorageInfo,
    formatBytes: (Long) -> String,
    formatBytesCompact: (Long) -> String,
) {
    val totalSpace = storageInfo.totalUsed + storageInfo.freeSpace
    val usedPercent = if (totalSpace > 0) (storageInfo.totalUsed * 100 / totalSpace).toInt() else 0

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BG_CARD)
            .padding(20.dp)
    ) {
        Column {
            Text(
                formatBytes(storageInfo.totalUsed),
                color = TEXT,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "used of ${formatBytes(totalSpace)}",
                color = MUTED,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(BG_HOVER)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(
                                if (storageInfo.totalUsed > 0)
                                    (storageInfo.downloads.size.toFloat() / storageInfo.totalUsed).coerceAtLeast(
                                        0.01f
                                    )
                                else 0.01f
                            )
                            .background(Color(0xFF3B82F6))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(
                                if (storageInfo.totalUsed > 0)
                                    (storageInfo.fontCache.size.toFloat() / storageInfo.totalUsed).coerceAtLeast(
                                        0.01f
                                    )
                                else 0.01f
                            )
                            .background(Color(0xFF8B5CF6))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(
                                if (storageInfo.totalUsed > 0)
                                    (storageInfo.settings.size.toFloat() / storageInfo.totalUsed).coerceAtLeast(
                                        0.01f
                                    )
                                else 0.01f
                            )
                            .background(Color(0xFF10B981))
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Legend
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StorageLegendItem(
                    color = Color(0xFF3B82F6),
                    label = "Downloads",
                    value = formatBytesCompact(storageInfo.downloads.size)
                )
                StorageLegendItem(
                    color = Color(0xFF8B5CF6),
                    label = "Font Cache",
                    value = formatBytesCompact(storageInfo.fontCache.size)
                )
                StorageLegendItem(
                    color = Color(0xFF10B981),
                    label = "Settings",
                    value = formatBytesCompact(storageInfo.settings.size)
                )
            }
        }
    }
}

// ── Servers Tab ────────────────────────────────────────────────────────────────
@Composable
private fun ServersPriorityList(
    uiState: SettingsUiState,
    onReorder: (List<String>) -> Unit,
    onSave: () -> Unit,
    onServerVisibilityChange: (String, Boolean) -> Unit,
    onRename: (String, String) -> Unit,
    itemHeightPx: Float,
) {
    val serverList = remember(uiState.availableServers, uiState.serverPriority) {
        ServerRepository.sortServersForSettingsDisplay(uiState.availableServers, uiState.serverPriority)
    }
    var localServerList by remember(serverList) { mutableStateOf(serverList) }
    LaunchedEffect(uiState.serverPriority, uiState.availableServers) {
        localServerList = serverList
    }
    val autoSaveReorder = { newList: List<com.r3ap3redit.anisurgex.data.models.ServerInfo> ->
        localServerList = newList
        onReorder(newList.map { it.id })
        onSave()
    }
    var draggingItemIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffset by remember { mutableStateOf(0f) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        localServerList.forEachIndexed { currentIndex, server ->
            val isDragging = draggingItemIndex == currentIndex
            val visualOffset = if (isDragging) dragOffset.dp else 0.dp
            DraggableServerItem(
                server = server,
                visible = uiState.hiddenServerIds.isServerVisibleInSettings(server),
                serverLabelOverrides = uiState.serverLabelOverrides,
                isDragging = isDragging,
                offsetY = visualOffset,
                onVisibilityChange = { checked -> onServerVisibilityChange(server.id, checked) },
                onDragStart = { draggingItemIndex = currentIndex },
                onDrag = { delta ->
                    dragOffset += delta
                    if (draggingItemIndex != null) {
                        val currentDragIndex = draggingItemIndex!!
                        val dragItems = (dragOffset / itemHeightPx).toInt()
                        val targetIndex = (currentDragIndex + dragItems).coerceIn(0, localServerList.size - 1)
                        if (targetIndex != currentDragIndex) {
                            val newList = localServerList.toMutableList()
                            val item = newList.removeAt(currentDragIndex)
                            newList.add(targetIndex, item)
                            localServerList = newList
                            draggingItemIndex = targetIndex
                            dragOffset = dragOffset - (dragItems * itemHeightPx)
                        }
                    }
                },
                onDragEnd = {
                    draggingItemIndex = null
                    dragOffset = 0f
                    autoSaveReorder(localServerList)
                },
                onMoveUp = {
                    if (currentIndex > 0) {
                        val newList = localServerList.toMutableList()
                        val item = newList.removeAt(currentIndex)
                        newList.add(currentIndex - 1, item)
                        autoSaveReorder(newList)
                    }
                },
                onMoveDown = {
                    if (currentIndex < localServerList.size - 1) {
                        val newList = localServerList.toMutableList()
                        val item = newList.removeAt(currentIndex)
                        newList.add(currentIndex + 1, item)
                        autoSaveReorder(newList)
                    }
                },
                onRename = { serverId, newLabel -> onRename(serverId, newLabel) },
            )
        }
    }
}

@Composable
private fun ServersTab(
    uiState: SettingsUiState,
    onReorder: (List<String>) -> Unit,
    onSave: () -> Unit,
    onReset: () -> Unit,
    onServerVisibilityChange: (String, Boolean) -> Unit,
    onRename: (String, String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onReset,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MUTED),
                border = BorderStroke(0.5.dp, SETTINGS_GROUP_BORDER),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            ) {
                Text("Reset to Default", fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }

        SettingCard(
            title = "Stream sources",
            description = "Higher in the list is tried first",
            modifier = Modifier.fillMaxWidth(),
        ) {
            when {
                uiState.isLoadingServers -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(140.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = AppColors.accent, strokeWidth = 2.dp)
                    }
                }
                uiState.availableServers.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("No servers available", color = MUTED, fontSize = 13.sp)
                    }
                }
                else -> {
                    ServersPriorityList(
                        uiState = uiState,
                        onReorder = onReorder,
                        onSave = onSave,
                        onServerVisibilityChange = onServerVisibilityChange,
                        onRename = onRename,
                        itemHeightPx = 48f,
                    )
                }
            }
        }
    }
}

@Composable
private fun DraggableServerItem(
    server: com.r3ap3redit.anisurgex.data.models.ServerInfo,
    visible: Boolean,
    serverLabelOverrides: Map<String, String>,
    isDragging: Boolean,
    offsetY: androidx.compose.ui.unit.Dp,
    onVisibilityChange: (Boolean) -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRename: (String, String) -> Unit,
) {
    val elevation by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isDragging) 8f else 0f,
        animationSpec = androidx.compose.animation.core.tween(150)
    )

    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isDragging) 1.02f else 1f,
        animationSpec = androidx.compose.animation.core.tween(150)
    )

    val extensionRowBg = AppColors.accent.copy(alpha = 0.14f)
    val rowBackground = when {
        isDragging -> BG_HOVER
        server.isExtensionServer -> extensionRowBg
        else -> BG_CARD
    }
    val titleColor = when {
        !visible -> TEXT.copy(alpha = 0.45f)
        server.isExtensionServer -> AppColors.accent
        else -> TEXT
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = offsetY)
            .scale(scale)
            .zIndex(if (isDragging) 1f else 0f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(rowBackground, RoundedCornerShape(0.dp))
                .then(
                    if (server.isExtensionServer && !isDragging) {
                        Modifier.background(AppColors.accent.copy(alpha = 0.08f))
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Checkbox(
                checked = visible,
                onCheckedChange = onVisibilityChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = AppColors.accent,
                    uncheckedColor = MUTED,
                    checkmarkColor = AppColors.onAccent,
                ),
                modifier = Modifier.size(20.dp),
            )
            Icon(
                imageVector = Icons.Default.DragIndicator,
                contentDescription = "Drag to reorder",
                tint = MUTED,
                modifier = Modifier
                    .size(18.dp)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { onDragStart() },
                            onDragEnd = { onDragEnd() },
                            onDragCancel = { onDragEnd() },
                            onDrag = { change, dragAmount ->
                                onDrag(dragAmount.y)
                            }
                        )
                    }
                    .clickable { /* Consume clicks */ }
            )

            Column(Modifier.weight(1f)) {
                Text(
                    server.displayName,
                    color = titleColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Rename button (edit icon)
            var showRenameDialog by remember { mutableStateOf(false) }
            if (showRenameDialog) {
                ServerRenameDialog(
                    currentLabel = serverLabelOverrides[server.id] ?: server.label,
                    originalLabel = server.label,
                    hasCustomLabel = server.id in serverLabelOverrides,
                    onConfirm = { newLabel ->
                        onRename(server.id, newLabel)
                        showRenameDialog = false
                    },
                    onReset = {
                        onRename(server.id, "")
                        showRenameDialog = false
                    },
                    onDismiss = { showRenameDialog = false },
                )
            }
            IconButton(
                onClick = { showRenameDialog = true },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Rename server",
                    tint = if (server.id in serverLabelOverrides) AppColors.accent else MUTED,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Reorder buttons (up/down arrows)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = onMoveUp,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.KeyboardArrowUp,
                        contentDescription = "Move Up",
                        tint = MUTED,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onMoveDown,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.KeyboardArrowDown,
                        contentDescription = "Move Down",
                        tint = MUTED,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

// ── Mobile Servers Content ─────────────────────────────────────────────────────
@Composable
private fun MobileServersContent(
    uiState: SettingsUiState,
    onReorder: (List<String>) -> Unit,
    onSave: () -> Unit,
    onReset: () -> Unit,
    onServerVisibilityChange: (String, Boolean) -> Unit,
    onRename: (String, String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            "Drag and drop the servers to change the order in which they are used to find streams.",
            color = MUTED,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 8.dp, top = 8.dp),
        )
        Text(
            "Uncheck any server or extension to hide it from the player. Sub and Dub share one entry — pick audio while watching.",
            color = MUTED,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 12.dp),
        )

        if (uiState.isLoadingServers) {
            Box(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        } else if (uiState.availableServers.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text("No servers available", color = MUTED)
            }
        } else {
            ServersPriorityList(
                uiState = uiState,
                onReorder = onReorder,
                onSave = onSave,
                onServerVisibilityChange = onServerVisibilityChange,
                onRename = onRename,
                itemHeightPx = 58f,
            )
        }

        // Reset button at the bottom
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedButton(
            onClick = onReset,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TEXT),
            border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                brush = androidx.compose.ui.graphics.SolidColor(
                    Color.White.copy(
                        alpha = 0.3f
                    )
                )
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Reset to Defaults", fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun ChangePfpButton(
    isUploading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Full-width card action — not a floating 65%-width pill (that looked broken on desktop).
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(SETTINGS_CARD_R))
                .background(BG_CARD)
                .border(0.5.dp, BORDER, RoundedCornerShape(SETTINGS_CARD_R))
                .clickable(enabled = !isUploading, onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isUploading) {
                CircularProgressIndicator(
                    color = TEXT,
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = MUTED,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (isUploading) "Uploading…" else "Change profile photo",
                    color = TEXT,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    "JPEG, PNG, GIF, WebP · max 2.5 MB",
                    color = MUTED,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    modifier = Modifier.padding(top = 1.dp),
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MUTED,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

// ── Profile summary / account (hero redesign) ───────────────────────────────────
@Composable
private fun ProfileSummaryCard(
    user: com.r3ap3redit.anisurgex.data.models.UserProfile,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    showChevron: Boolean = false,
    isUploadingPfp: Boolean = false,
    onChangePfp: (() -> Unit)? = null,
) {
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
    val accent = AppColors.accent
    val isDark = AppColors.isDark

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(26.dp),
                ambientColor = Color.Black.copy(alpha = 0.55f),
                spotColor = Color.Black.copy(alpha = 0.75f),
            )
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (isDark) accent.copy(alpha = 0.22f) else accent.copy(alpha = 0.12f),
                        Color(0xFF13141D),
                    ),
                ),
            )
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        accent.copy(alpha = 0.6f),
                        Color.White.copy(alpha = 0.05f),
                    ),
                ),
                RoundedCornerShape(26.dp),
            )
            .padding(20.dp),
    ) {
        // Hero Avatar & Display Info
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box {
                com.r3ap3redit.anisurgex.ui.ProfileAvatar(
                    url = user.effectiveAvatar,
                    avatarSize = 80.dp,
                    frameUrl = user.equippedFrameUrl,
                    frameCacheKey = user.equippedFrameItemId,
                    showBundledTestFrame = false,
                    contentDescription = user.displayName,
                )
                if (onChangePfp != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(accent)
                            .border(2.dp, SETTINGS_GROUP, CircleShape)
                            .clickable(enabled = !isUploadingPfp, onClick = onChangePfp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isUploadingPfp) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(13.dp),
                                strokeWidth = 1.5.dp,
                            )
                        } else {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Change photo",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.width(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        user.displayName ?: user.username ?: "Anonymous",
                        color = TEXT,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (user.isPremium) {
                        Spacer(Modifier.width(6.dp))
                        ProBadge()
                    }
                }

                // UID copy pill with vector icon
                Surface(
                    onClick = {
                        user.id?.let { uid ->
                            clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(uid))
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = AppColors.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(0.5.dp, AppColors.border),
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            "UID: ${(user.id ?: "").take(10)}…",
                            color = MUTED,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = "Copy UID",
                            tint = MUTED,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }

                if (!user.bio.isNullOrBlank()) {
                    Text(
                        user.bio,
                        color = TEXT.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }

            if (showChevron && onClick != null) {
                IconButton(
                    onClick = onClick,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(AppColors.surfaceVariant)
                        .border(0.5.dp, AppColors.border, CircleShape),
                ) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = "Account Settings",
                        tint = TEXT,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // 3-Stat Counter Pill Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(if (isDark) Color.Black.copy(alpha = 0.35f) else AppColors.surfaceVariant.copy(alpha = 0.5f))
                .border(0.5.dp, AppColors.border, RoundedCornerShape(18.dp))
                .padding(vertical = 12.dp, horizontal = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Lvl ${user.level}",
                        color = TEXT,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        "Rank Tier",
                        color = MUTED,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(24.dp)
                        .background(AppColors.border),
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${user.xp}",
                        color = TEXT,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        "Total XP",
                        color = MUTED,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(24.dp)
                        .background(AppColors.border),
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${user.coins} ฿",
                        color = Color(0xFFFFD54F),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        "Berries",
                        color = MUTED,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Quick Action Glass Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = { onClick?.invoke() },
                shape = RoundedCornerShape(12.dp),
                color = AppColors.surfaceVariant,
                border = BorderStroke(0.5.dp, AppColors.border),
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Edit", color = TEXT, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Surface(
                onClick = { onClick?.invoke() },
                shape = RoundedCornerShape(12.dp),
                color = AppColors.surfaceVariant,
                border = BorderStroke(0.5.dp, AppColors.border),
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = Color(0xFFEC4899), modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Frames", color = TEXT, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Surface(
                onClick = { onClick?.invoke() },
                shape = RoundedCornerShape(12.dp),
                color = AppColors.surfaceVariant,
                border = BorderStroke(0.5.dp, AppColors.border),
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Perks", color = TEXT, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ProfileStatChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = if (AppColors.isDark) 0.28f else 0.04f))
            .border(0.5.dp, SETTINGS_GROUP_BORDER, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(label.uppercase(), color = MUTED, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp)
        Text(value, color = accent, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PremiumProfileCard(
    uiState: SettingsUiState,
    onBuyPremium: () -> Unit,
) {
    val user = uiState.userProfile ?: return
    val expiry = user.premiumExpiresAt?.substringBefore("T")?.takeIf { it.isNotBlank() }
    val isPremium = user.isPremium
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(SETTINGS_CARD_R))
            .background(Color(0xFFFFD54F).copy(alpha = if (AppColors.isDark) 0.08f else 0.12f))
            .border(0.5.dp, Color(0xFFFFD54F).copy(alpha = 0.28f), RoundedCornerShape(SETTINGS_CARD_R))
            .then(
                if (!isPremium) {
                    Modifier.clickable(enabled = !uiState.isStartingPremiumCheckout) { onBuyPremium() }
                } else {
                    Modifier
                }
            )
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (uiState.isStartingPremiumCheckout) {
                CircularProgressIndicator(
                    color = Color(0xFFFFD54F),
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    tint = Color(0xFFFFD54F),
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (isPremium) "Premium active" else "Buy Premium",
                    color = TEXT,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    when {
                        isPremium && expiry != null -> "Expires $expiry"
                        isPremium -> "Premium downloads, chat, shop, and profile perks enabled"
                        else -> "Unlock downloads, chat perks, shop discount, and animated profile media"
                    },
                    color = MUTED,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                )
            }
            if (!isPremium) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color(0xFFFFD54F),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        // Compact benefit strip (not a wall of bullets)
        if (!isPremium) {
            Spacer(Modifier.height(8.dp))
            Text(
                PREMIUM_BENEFITS.take(3).joinToString(" · "),
                color = MUTED,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PremiumBenefitsDropdown() {
    val expanded = remember { mutableStateOf(false) }
    val gold = Color(0xFFFFD54F)
    val isDark = AppColors.isDark
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        gold.copy(alpha = if (isDark) 0.14f else 0.08f),
                        SETTINGS_GROUP,
                    ),
                ),
            )
            .border(0.75.dp, gold.copy(alpha = 0.35f), RoundedCornerShape(18.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded.value = !expanded.value }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(gold.copy(alpha = 0.18f))
                    .border(0.5.dp, gold.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    tint = gold,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Upgrade to Premium",
                        color = TEXT,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(gold)
                            .padding(horizontal = 5.dp, vertical = 1.5.dp),
                    ) {
                        Text("PRO", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
                Text(
                    "Unlock downloads, chat perks, shop discount & more",
                    color = MUTED,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 1.dp),
                )
            }
            Icon(
                imageVector = if (expanded.value) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = gold,
                modifier = Modifier.size(20.dp),
            )
        }
        AnimatedVisibility(visible = expanded.value) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                HorizontalDivider(thickness = 0.5.dp, color = gold.copy(alpha = 0.20f), modifier = Modifier.padding(bottom = 6.dp))
                PREMIUM_BENEFITS.forEach { benefit ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("✓", color = gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(
                            benefit,
                            color = TEXT,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfilePfpAndFramesSection(
    uiState: SettingsUiState,
    onPickCustomPfp: () -> Unit,
    onEquipFrame: (com.r3ap3redit.anisurgex.data.models.BffShopItem?) -> Unit,
    showPfpPicker: Boolean = true,
) {
    val user = uiState.userProfile ?: return

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (showPfpPicker) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    com.r3ap3redit.anisurgex.ui.ProfileAvatar(
                        url = user.effectiveAvatar,
                        avatarSize = 96.dp,
                        frameUrl = user.equippedFrameUrl,
                        frameCacheKey = user.equippedFrameItemId,
                        showBundledTestFrame = false,
                        contentDescription = user.displayName,
                    )
                    if (uiState.isUploadingPfp) {
                        Box(
                            Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 2.dp,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Change photo",
                    color = AppColors.accent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable(
                        enabled = !uiState.isUploadingPfp,
                        onClick = onPickCustomPfp,
                    ),
                )
                Text(
                    "JPEG, PNG, GIF, WebP max 2.5 MB · Premium video is cropped square and trimmed to 6s WebM",
                    color = MUTED,
                    fontSize = 11.sp,
                )
            }
        }

        ProfileFramePickerSection(
            user = user,
            ownedFrames = uiState.shopOwned,
            selectedItemId = user.equippedFrameItemId,
            isSaving = uiState.isSavingEquippedFrame,
            isLoadingOwned = uiState.isLoadingOwnedFrames,
            onSelectFrame = onEquipFrame,
        )
    }
}

@Composable
private fun ProfileAccountSection(
    uiState: SettingsUiState,
    onPickCustomPfp: () -> Unit,
    onUsernameChange: (String) -> Unit,
    onSaveUsername: () -> Unit,
    onBioChange: (String) -> Unit,
    onWebsiteChange: (String) -> Unit,
    onSaveProfileDetails: () -> Unit,
    onCurrentPasswordChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onChangePassword: () -> Unit,
    onEquipFrame: (com.r3ap3redit.anisurgex.data.models.BffShopItem?) -> Unit,
    onChatProfilePrivacyChange: (Boolean) -> Unit,
) {
    val user = uiState.userProfile ?: return
    val profileDetailsChanged =
        uiState.bioDraft.trim() != user.bio.orEmpty() ||
                uiState.websiteDraft.trim() != user.website.orEmpty()
    val usernameChanged = uiState.usernameDraft.trim() != (user.username ?: "") && uiState.usernameDraft.isNotBlank()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // ── 1. Hero Identity & Photo Studio Banner Card ──────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            AppColors.accent.copy(alpha = if (AppColors.isDark) 0.26f else 0.14f),
                            AppColors.surfaceVariant.copy(alpha = if (AppColors.isDark) 0.16f else 0.08f),
                            SETTINGS_GROUP,
                        ),
                    ),
                )
                .border(0.75.dp, AppColors.accent.copy(alpha = 0.35f), RoundedCornerShape(26.dp))
                .padding(22.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Large Avatar with Equipped Frame & Change Photo Badge
                Box(contentAlignment = Alignment.Center) {
                    com.r3ap3redit.anisurgex.ui.ProfileAvatar(
                        url = user.effectiveAvatar,
                        avatarSize = 96.dp,
                        frameUrl = user.equippedFrameUrl,
                        frameCacheKey = user.equippedFrameItemId,
                        showBundledTestFrame = false,
                        contentDescription = user.displayName,
                    )
                    if (uiState.isUploadingPfp) {
                        Box(
                            Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.65f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(26.dp),
                                strokeWidth = 2.5.dp,
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(AppColors.accent)
                                .border(2.dp, SETTINGS_GROUP, CircleShape)
                                .clickable(onClick = onPickCustomPfp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Change photo",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        user.displayName ?: user.username ?: "Anonymous",
                        color = TEXT,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    if (user.isPremium) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFEAB308))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        ) {
                            Text("PRO", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                Text(
                    if (uiState.isUploadingPfp) "Uploading custom photo…" else "Tap + to upload avatar (PNG, JPG, GIF max 2.5 MB)",
                    color = MUTED,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 2.dp),
                )

                Spacer(Modifier.height(18.dp))

                // 3-Column Glass Stats Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (AppColors.isDark) Color.Black.copy(alpha = 0.35f) else AppColors.surfaceVariant.copy(alpha = 0.5f))
                        .border(0.5.dp, AppColors.border, RoundedCornerShape(16.dp))
                        .padding(vertical = 12.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            user.email?.substringBefore("@") ?: "Guest",
                            color = TEXT,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                        Text(
                            "Account ID",
                            color = MUTED,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(24.dp)
                            .background(Color.White.copy(alpha = 0.12f)),
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "฿ ${user.coins}",
                            color = Color(0xFFFFD54F),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            "Berries",
                            color = MUTED,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(24.dp)
                            .background(Color.White.copy(alpha = 0.12f)),
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Lvl ${user.level}",
                            color = Color(0xFF38BDF8),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "${user.xp} XP",
                            color = MUTED,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }
        }

        // ── 2. Username & Identity Credentials Card ───────────────────────────
        SettingCard(
            title = "Username & Identity",
            description = "Change your unique username. Stays on Anisurge only and is shown across chat and profile.",
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Username", color = MUTED, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = uiState.usernameDraft,
                        onValueChange = onUsernameChange,
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text(user.username ?: "Enter username", color = MUTED) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TEXT,
                            unfocusedTextColor = TEXT,
                            focusedBorderColor = AppColors.accent,
                            unfocusedBorderColor = BORDER,
                            cursorColor = TEXT,
                            focusedContainerColor = BG_HOVER.copy(alpha = 0.35f),
                            unfocusedContainerColor = BG_HOVER.copy(alpha = 0.20f),
                        ),
                    )
                    Button(
                        onClick = onSaveUsername,
                        enabled = usernameChanged && !uiState.isSavingUsername,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.accent,
                            contentColor = AppColors.onAccent,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(52.dp),
                    ) {
                        if (uiState.isSavingUsername) {
                            CircularProgressIndicator(
                                color = AppColors.onAccent,
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text("Save", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // ── 3. Animated Frames & Cosmetics Studio ────────────────────────────
        SettingCard(
            title = "Animated Avatar Frames",
            description = "Equip an APNG frame from your collection. Equipped frames sync instantly to your profile and live chat avatar.",
            modifier = Modifier.fillMaxWidth(),
        ) {
            ProfileFramePickerSection(
                user = user,
                ownedFrames = uiState.shopOwned,
                selectedItemId = user.equippedFrameItemId,
                isSaving = uiState.isSavingEquippedFrame,
                isLoadingOwned = uiState.isLoadingOwnedFrames,
                showChrome = false,
                onSelectFrame = onEquipFrame,
            )
        }

        // ── 4. Chat Profile & About Section ──────────────────────────────────
        SettingCard(
            title = "Chat Profile & Bio",
            description = "Custom bio and links displayed when people tap your avatar in Live Chat.",
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column {
                    Text("Bio Description", color = MUTED, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = uiState.bioDraft,
                        onValueChange = onBioChange,
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Tell people what you watch, favorite genres, or build…", color = MUTED) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TEXT,
                            unfocusedTextColor = TEXT,
                            focusedBorderColor = AppColors.accent,
                            unfocusedBorderColor = BORDER,
                            cursorColor = TEXT,
                            focusedContainerColor = BG_HOVER.copy(alpha = 0.35f),
                            unfocusedContainerColor = BG_HOVER.copy(alpha = 0.20f),
                        ),
                    )
                    Text(
                        "${uiState.bioDraft.length}/280 · Optional",
                        color = MUTED,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                Column {
                    Text("Website / Social Link", color = MUTED, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = uiState.websiteDraft,
                        onValueChange = onWebsiteChange,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(Icons.Default.Link, contentDescription = null, tint = MUTED, modifier = Modifier.size(18.dp))
                        },
                        placeholder = { Text("https://your-site.com", color = MUTED) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TEXT,
                            unfocusedTextColor = TEXT,
                            focusedBorderColor = AppColors.accent,
                            unfocusedBorderColor = BORDER,
                            cursorColor = TEXT,
                            focusedContainerColor = BG_HOVER.copy(alpha = 0.35f),
                            unfocusedContainerColor = BG_HOVER.copy(alpha = 0.20f),
                        ),
                    )
                }

                if (profileDetailsChanged) {
                    Button(
                        onClick = onSaveProfileDetails,
                        enabled = !uiState.isSavingProfileDetails,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.accent,
                            contentColor = AppColors.onAccent,
                        ),
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        if (uiState.isSavingProfileDetails) {
                            CircularProgressIndicator(
                                color = AppColors.onAccent,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text("Save Profile Details", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // ── 5. Chat Profile Privacy ──────────────────────────────────────────
        SettingCard(
            title = "Chat Profile Privacy",
            description = if (user.isPremium) "Control what others see when inspecting your profile in chat." else "Premium required to toggle chat profile privacy.",
            modifier = Modifier.fillMaxWidth(),
        ) {
            SettingToggle(
                checked = user.chatProfilePrivate,
                onCheckedChange = onChatProfilePrivacyChange,
                label = "Hide watchlist on chat profile",
                enabled = user.isPremium && !uiState.isSavingChatProfilePrivacy,
            )
        }

        // ── 6. Change Password Section ───────────────────────────────────────
        SettingCard(
            title = "Change Password",
            description = "Update the password for this Anisurge account.",
            modifier = Modifier.fillMaxWidth(),
        ) {
            ChangePasswordSection(
                uiState = uiState,
                onCurrentPasswordChange = onCurrentPasswordChange,
                onNewPasswordChange = onNewPasswordChange,
                onConfirmPasswordChange = onConfirmPasswordChange,
                onChangePassword = onChangePassword,
            )
        }

        Spacer(Modifier.height(80.dp))
    }
}

@Composable
private fun ChangePasswordSection(
    uiState: SettingsUiState,
    onCurrentPasswordChange: (String) -> Unit,
    onNewPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onChangePassword: () -> Unit,
) {
    val canSubmit = uiState.currentPassword.isNotBlank() &&
            uiState.newPassword.length >= 8 &&
            uiState.confirmPassword.isNotBlank() &&
            !uiState.isChangingPassword

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsPasswordField(
            value = uiState.currentPassword,
            onValueChange = onCurrentPasswordChange,
            placeholder = "Current password",
        )
        SettingsPasswordField(
            value = uiState.newPassword,
            onValueChange = onNewPasswordChange,
            placeholder = "New password (min 8 characters)",
        )
        SettingsPasswordField(
            value = uiState.confirmPassword,
            onValueChange = onConfirmPasswordChange,
            placeholder = "Retype new password",
        )
        Button(
            onClick = onChangePassword,
            enabled = canSubmit,
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.accent,
                contentColor = AppColors.onAccent,
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(44.dp),
        ) {
            if (uiState.isChangingPassword) {
                CircularProgressIndicator(
                    color = AppColors.onAccent,
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                )
            } else {
                Text("Update Password", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SettingsPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    var passwordVisible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = MUTED) },
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                Icon(
                    imageVector = if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                    tint = MUTED,
                    modifier = Modifier.size(19.dp),
                )
            }
        },
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = TEXT,
            unfocusedTextColor = TEXT,
            focusedBorderColor = AppColors.accent,
            unfocusedBorderColor = BORDER,
            cursorColor = Color.White,
            focusedContainerColor = BG_HOVER.copy(alpha = 0.35f),
            unfocusedContainerColor = BG_HOVER.copy(alpha = 0.20f),
        ),
    )
}

@Composable
private fun MobileProfileAccountDetail(
    uiState: SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val pickPfp = com.r3ap3redit.anisurgex.platform.rememberProfileImagePicker(viewModel::onCustomPfpPicked)
    Column(
        Modifier
            .fillMaxSize()
            .background(BG)
    ) {
        IosPageHeader(
            title = "Account",
            subtitle = "Email, photo, and username stay on Anisurge only",
            icon = Icons.Default.Person,
            iconColor = settingsIconColor(SettingsTab.Profile),
            onBack = onBack,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .padding(bottom = 32.dp),
        ) {
            if (uiState.userProfile != null) {
                ProfileAccountSection(
                    uiState = uiState,
                    onPickCustomPfp = pickPfp,
                    onUsernameChange = viewModel::setUsernameDraft,
                    onSaveUsername = viewModel::saveUsername,
                    onBioChange = viewModel::setBioDraft,
                    onWebsiteChange = viewModel::setWebsiteDraft,
                    onSaveProfileDetails = viewModel::saveProfileDetails,
                    onCurrentPasswordChange = viewModel::setCurrentPassword,
                    onNewPasswordChange = viewModel::setNewPassword,
                    onConfirmPasswordChange = viewModel::setConfirmPassword,
                    onChangePassword = viewModel::changePassword,
                    onEquipFrame = viewModel::equipShopFrame,
                    onChatProfilePrivacyChange = viewModel::setChatProfilePrivate,
                )
            }
        }
    }
}

// ── Desktop Settings Floating Navigation Dock (Mizuki Liquid Glass) ──────────

private data class SettingsTopDockItem(
    val key: String,
    val label: String,
    val icon: ImageVector? = null,
    val useBeli: Boolean = false,
    val isDividerBefore: Boolean = false,
    val isSelected: Boolean = false,
    val onClick: () -> Unit,
)

@Composable
private fun SettingsTopDock(
    selectedTab: SettingsTab,
    showProfileAccount: Boolean,
    onTabSelect: (SettingsTab) -> Unit,
    onOverview: () -> Unit,
    onOpenAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDashboard = selectedTab is SettingsTab.Profile && !showProfileAccount

    val dockItems = remember(selectedTab, showProfileAccount) {
        listOf(
            SettingsTopDockItem(
                key = "overview",
                label = "Overview",
                icon = Icons.Default.GridView,
                isSelected = isDashboard,
                onClick = onOverview,
            ),
            SettingsTopDockItem(
                key = "preferences",
                label = "Preferences",
                icon = Icons.Default.Tune,
                isSelected = !showProfileAccount && selectedTab is SettingsTab.Preferences,
                onClick = { onTabSelect(SettingsTab.Preferences) },
            ),
            SettingsTopDockItem(
                key = "appearance",
                label = "Appearance",
                icon = Icons.Default.Palette,
                isSelected = !showProfileAccount && selectedTab is SettingsTab.Appearance,
                onClick = { onTabSelect(SettingsTab.Appearance) },
            ),
            SettingsTopDockItem(
                key = "servers",
                label = "Servers",
                icon = Icons.Default.Dns,
                isSelected = !showProfileAccount && selectedTab is SettingsTab.Servers,
                onClick = { onTabSelect(SettingsTab.Servers) },
            ),
            SettingsTopDockItem(
                key = "extensions",
                label = "Extensions",
                icon = Icons.Default.Extension,
                isSelected = !showProfileAccount && selectedTab is SettingsTab.Extensions,
                onClick = { onTabSelect(SettingsTab.Extensions) },
            ),
            SettingsTopDockItem(
                key = "store",
                label = "Store",
                icon = Icons.Default.ShoppingBag,
                isSelected = !showProfileAccount && selectedTab is SettingsTab.Shop,
                onClick = { onTabSelect(SettingsTab.Shop) },
            ),
            SettingsTopDockItem(
                key = "berries",
                label = "Berries",
                useBeli = true,
                isSelected = !showProfileAccount && selectedTab is SettingsTab.Berries,
                onClick = { onTabSelect(SettingsTab.Berries) },
            ),
            SettingsTopDockItem(
                key = "sync",
                label = "Sync",
                icon = Icons.Default.Sync,
                isSelected = !showProfileAccount && selectedTab is SettingsTab.Sync,
                onClick = { onTabSelect(SettingsTab.Sync) },
            ),
            SettingsTopDockItem(
                key = "storage",
                label = "Storage",
                icon = Icons.Default.Storage,
                isSelected = !showProfileAccount && selectedTab is SettingsTab.Storage,
                onClick = { onTabSelect(SettingsTab.Storage) },
            ),
            SettingsTopDockItem(
                key = "sessions",
                label = "Sessions",
                icon = Icons.Default.Devices,
                isSelected = !showProfileAccount && selectedTab is SettingsTab.Sessions,
                onClick = { onTabSelect(SettingsTab.Sessions) },
            ),
            SettingsTopDockItem(
                key = "account",
                label = "Account",
                icon = Icons.Default.Person,
                isDividerBefore = true,
                isSelected = showProfileAccount,
                onClick = onOpenAccount,
            ),
        )
    }

    val dockShape = CircleShape

    Box(
        modifier = modifier
            .shadow(
                elevation = 20.dp,
                shape = dockShape,
                spotColor = Color.Black.copy(alpha = 0.85f),
                ambientColor = Color.Black.copy(alpha = 0.50f),
            )
            .clip(dockShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xEB121522),
                        Color(0xF20B0D15),
                        Color(0xF807080E),
                    )
                )
            )
            .border(
                BorderStroke(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.28f),
                            Color.White.copy(alpha = 0.10f),
                            Color.White.copy(alpha = 0.04f),
                            Color.White.copy(alpha = 0.18f),
                        )
                    )
                ),
                dockShape,
            )
            .padding(horizontal = 6.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            dockItems.forEach { item ->
                if (item.isDividerBefore) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .width(0.75.dp)
                            .height(18.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.20f),
                                        Color.Transparent,
                                    )
                                )
                            )
                    )
                }

                SettingsDockSlot(item = item)
            }
        }
    }
}

@Composable
private fun SettingsDockSlot(
    item: SettingsTopDockItem,
    baseSize: Dp = 38.dp,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()

    val iconLift by animateDpAsState(
        targetValue = if (hovered && !item.isSelected) (-2.5).dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "settings_dock_lift",
    )
    val iconScale by animateFloatAsState(
        targetValue = when {
            hovered && !item.isSelected -> 1.10f
            item.isSelected -> 1.00f
            else -> 1.00f
        },
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "settings_dock_scale",
    )

    val slotShape = CircleShape

    val slotBg = when {
        item.isSelected -> Brush.verticalGradient(
            listOf(
                Color(0xFFFBBF24), // amber-400
                Color(0xFFF59E0B), // amber-500
            )
        )
        hovered -> Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.05f),
            )
        )
        else -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
    }

    val slotBorder = when {
        item.isSelected -> BorderStroke(
            1.dp,
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.50f),
                    Color(0xFFFBBF24).copy(alpha = 0.80f),
                    Color(0xFFF59E0B),
                )
            )
        )
        hovered -> BorderStroke(0.75.dp, Color.White.copy(alpha = 0.20f))
        else -> null
    }

    val iconTint by animateColorAsState(
        targetValue = when {
            item.isSelected -> Color.Black
            hovered -> Color.White
            else -> Color.White.copy(alpha = 0.65f)
        },
        animationSpec = tween(150),
        label = "settings_dock_tint"
    )

    Box(
        modifier = Modifier
            .size(baseSize)
            .offset(y = iconLift),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hoverable(inter)
                .then(
                    if (item.isSelected) {
                        Modifier.shadow(
                            elevation = 14.dp,
                            shape = slotShape,
                            spotColor = Color(0xFFF59E0B).copy(alpha = 0.85f),
                            ambientColor = Color(0xFFF59E0B).copy(alpha = 0.45f),
                        )
                    } else Modifier
                )
                .clip(slotShape)
                .background(slotBg)
                .then(
                    if (slotBorder != null) Modifier.border(slotBorder, slotShape)
                    else Modifier
                )
                .clickable(
                    interactionSource = inter,
                    indication = null,
                    onClick = item.onClick
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier.graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                },
                contentAlignment = Alignment.Center,
            ) {
                if (item.useBeli) {
                    Text(
                        "฿",
                        color = iconTint,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                } else if (item.icon != null) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = iconTint,
                        modifier = Modifier.size(baseSize * 0.48f),
                    )
                }
            }
        }

        // Minimalist Frosted Tooltip on Hover
        AnimatedVisibility(
            visible = hovered && !item.isSelected,
            enter = fadeIn(tween(80)) + slideInVertically(tween(80)) { it / 2 },
            exit = fadeOut(tween(60)) + slideOutVertically(tween(60)) { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = baseSize + 6.dp)
                .zIndex(20f),
        ) {
            Box(
                modifier = Modifier
                    .shadow(12.dp, CircleShape, spotColor = Color.Black.copy(0.80f))
                    .clip(CircleShape)
                    .background(Color(0xF212141F))
                    .border(0.6.dp, Color.White.copy(0.22f), CircleShape)
                    .padding(horizontal = 9.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = item.label,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = (-0.1).sp,
                    maxLines = 1,
                )
            }
        }
    }
}

// ── Bento Nav Card Component (Liquid Glass UI/UX) ────────────────────────────
@Composable
private fun BentoSectionHeader(title: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = title.uppercase(),
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.3.sp,
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(0.75.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.12f),
                            Color.Transparent,
                        )
                    )
                )
        )
    }
}

@Composable
private fun BentoNavCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val inter = remember { MutableInteractionSource() }
    val hovered by inter.collectIsHoveredAsState()
    val cardShape = RoundedCornerShape(18.dp)

    val lift by animateDpAsState(
        targetValue = if (hovered) (-2).dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "bento_lift",
    )

    Box(
        modifier = modifier
            .offset(y = lift)
            .shadow(
                elevation = if (hovered) 14.dp else 4.dp,
                shape = cardShape,
                ambientColor = Color.Black.copy(alpha = 0.45f),
                spotColor = Color.Black.copy(alpha = 0.70f),
            )
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    if (hovered) {
                        listOf(
                            Color(0xF0181B2B),
                            Color(0xF510121F),
                            Color(0xF80A0B14),
                        )
                    } else {
                        listOf(
                            Color(0xEB141726),
                            Color(0xF20D0F18),
                            Color(0xF8080910),
                        )
                    }
                )
            )
            .border(
                BorderStroke(
                    1.dp,
                    if (hovered) {
                        Brush.verticalGradient(
                            listOf(
                                iconColor.copy(alpha = 0.80f),
                                Color.White.copy(alpha = 0.20f),
                                Color.White.copy(alpha = 0.05f),
                                iconColor.copy(alpha = 0.35f),
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.24f),
                                Color.White.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.03f),
                                Color.White.copy(alpha = 0.14f),
                            )
                        )
                    }
                ),
                cardShape,
            )
            .hoverable(inter)
            .clickable(interactionSource = inter, indication = null, onClick = onClick)
            .padding(18.dp),
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                // Inset Well for icon
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xEB121522),
                                    Color(0xF8080910),
                                )
                            )
                        )
                        .border(
                            BorderStroke(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        iconColor.copy(alpha = 0.50f),
                                        Color.White.copy(alpha = 0.08f),
                                    )
                                )
                            ),
                            RoundedCornerShape(12.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
                }

                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = if (hovered) iconColor else AppColors.textMuted.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                title,
                color = AppColors.text,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                subtitle,
                color = AppColors.textMuted,
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

// ── Desktop Bento Dashboard Component (Liquid Glass UI/UX) ──────────────────
@Composable
private fun DesktopBentoDashboard(
    uiState: SettingsUiState,
    onTabSelect: (SettingsTab) -> Unit,
    onOpenAccount: () -> Unit,
    onBuyPremium: () -> Unit,
    onLogout: () -> Unit = {},
    isLoggingOut: Boolean = false,
) {
    val user = uiState.userProfile
    val text = AppColors.text
    val muted = AppColors.textMuted
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // ROW 1: Giant Profile Hero Card (Left) + 2x2 Bento Action Tiles (Right)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Profile Hero Card (Liquid Glass Master Slab)
            val heroShape = RoundedCornerShape(20.dp)
            Box(
                modifier = Modifier
                    .weight(1.3f)
                    .shadow(
                        elevation = 16.dp,
                        shape = heroShape,
                        ambientColor = Color.Black.copy(alpha = 0.45f),
                        spotColor = Color.Black.copy(alpha = 0.70f),
                    )
                    .clip(heroShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xEB141726),
                                Color(0xF20D0F18),
                                Color(0xF8080910),
                            )
                        )
                    )
                    .border(
                        BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.28f),
                                    Color.White.copy(alpha = 0.10f),
                                    Color.White.copy(alpha = 0.04f),
                                    Color.White.copy(alpha = 0.18f),
                                )
                            )
                        ),
                        heroShape,
                    )
                    .padding(22.dp),
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        com.r3ap3redit.anisurgex.ui.ProfileAvatar(
                            url = user?.effectiveAvatar,
                            avatarSize = 64.dp,
                            frameUrl = user?.equippedFrameUrl,
                            frameCacheKey = user?.equippedFrameItemId,
                            showBundledTestFrame = false,
                            contentDescription = user?.displayName ?: "User",
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    user?.displayName ?: user?.username ?: "Guest",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (user?.isPremium == true) {
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .shadow(2.dp, RoundedCornerShape(6.dp))
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color(0xFFFBBF24),
                                                        Color(0xFFD97706),
                                                    )
                                                )
                                            )
                                            .border(0.5.dp, Color(0x60FFFFFF), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 7.dp, vertical = 2.dp),
                                    ) {
                                        Text("PRO ✨", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                            Text(
                                "UID: ${user?.id ?: "guest_user"}",
                                color = muted,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                        IconButton(
                            onClick = onOpenAccount,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(0.75.dp, Color.White.copy(alpha = 0.18f), CircleShape),
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = "Edit Profile", tint = muted, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Stats Banner (Liquid Glass Inset Well)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xEB10121E),
                                        Color(0xF8080910),
                                    )
                                )
                            )
                            .border(
                                BorderStroke(
                                    0.85.dp,
                                    Color.White.copy(alpha = 0.08f)
                                ),
                                RoundedCornerShape(14.dp),
                            )
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Lvl ${user?.level ?: 1}", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Rank Tier", color = muted, fontSize = 10.5.sp)
                        }
                        Box(Modifier.width(1.dp).height(20.dp).background(Color.White.copy(alpha = 0.08f)))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${user?.xp ?: 0}", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Total XP", color = muted, fontSize = 10.5.sp)
                        }
                        Box(Modifier.width(1.dp).height(20.dp).background(Color.White.copy(alpha = 0.08f)))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${uiState.shopCoins} ฿", color = Color(0xFFF59E0B), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Berries", color = muted, fontSize = 10.5.sp)
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Action Buttons Row (Liquid Glass Pills)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.16f),
                                            Color.White.copy(alpha = 0.06f),
                                        )
                                    )
                                )
                                .border(0.75.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(999.dp))
                                .clickable { onOpenAccount() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("✏ Edit", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.10f),
                                            Color.White.copy(alpha = 0.04f),
                                        )
                                    )
                                )
                                .border(0.75.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(999.dp))
                                .clickable { onTabSelect(SettingsTab.Shop) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("🛍 Frames", color = muted, fontWeight = FontWeight.Medium, fontSize = 12.5.sp)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.10f),
                                            Color.White.copy(alpha = 0.04f),
                                        )
                                    )
                                )
                                .border(0.75.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(999.dp))
                                .clickable { onTabSelect(SettingsTab.Level) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("★ Perks", color = muted, fontWeight = FontWeight.Medium, fontSize = 12.5.sp)
                        }
                    }
                }
            }

            // Right Block: 2x2 Bento Action Tiles (Store, Berries, Level, Sessions)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BentoNavCard(
                        title = "Store",
                        subtitle = "Frames & Stickers",
                        icon = Icons.Default.ShoppingBag,
                        iconColor = Color(0xFFEC4899),
                        onClick = { onTabSelect(SettingsTab.Shop) },
                        modifier = Modifier.weight(1f),
                    )
                    BentoNavCard(
                        title = "Berries",
                        subtitle = "Balance & Claim",
                        icon = Icons.Default.Star,
                        iconColor = Color(0xFFF59E0B),
                        onClick = { onTabSelect(SettingsTab.Berries) },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BentoNavCard(
                        title = "Level",
                        subtitle = "Rank & Leaderboard",
                        icon = Icons.Default.EmojiEvents,
                        iconColor = Color(0xFFEAB308),
                        onClick = { onTabSelect(SettingsTab.Level) },
                        modifier = Modifier.weight(1f),
                    )
                    BentoNavCard(
                        title = "Sessions",
                        subtitle = "Active Devices",
                        icon = Icons.Default.Devices,
                        iconColor = Color(0xFF8B5CF6),
                        onClick = { onTabSelect(SettingsTab.Sessions) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Section: Streaming & Interface
        BentoSectionHeader("Streaming & Interface")

        // ROW 2: App Settings Bento Row (4 Columns)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BentoNavCard(
                title = "Servers",
                subtitle = "Source Priority",
                icon = Icons.Default.Dns,
                iconColor = Color(0xFF3B82F6),
                onClick = { onTabSelect(SettingsTab.Servers) },
                modifier = Modifier.weight(1f),
            )
            BentoNavCard(
                title = "Extensions",
                subtitle = "ASX Engines & Repos",
                icon = Icons.Default.Extension,
                iconColor = Color(0xFF06B6D4),
                onClick = { onTabSelect(SettingsTab.Extensions) },
                modifier = Modifier.weight(1f),
            )
            BentoNavCard(
                title = "Preferences",
                subtitle = "Playback & Audio",
                icon = Icons.Default.Settings,
                iconColor = Color(0xFFA855F7),
                onClick = { onTabSelect(SettingsTab.Preferences) },
                modifier = Modifier.weight(1f),
            )
            BentoNavCard(
                title = "Appearance",
                subtitle = "Theme & Layout",
                icon = Icons.Default.Visibility,
                iconColor = Color(0xFF6366F1),
                onClick = { onTabSelect(SettingsTab.Appearance) },
                modifier = Modifier.weight(1f),
            )
        }

        // Section: Data & Integrations
        BentoSectionHeader("Data & Integrations")

        // ROW 3: Integration & System Bento Row (4 Columns)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BentoNavCard(
                title = "Sync",
                subtitle = "MAL & AniList",
                icon = Icons.Default.Sync,
                iconColor = Color(0xFF14B8A6),
                onClick = { onTabSelect(SettingsTab.Sync) },
                modifier = Modifier.weight(1f),
            )
            BentoNavCard(
                title = "Backup",
                subtitle = "Restore & Export",
                icon = Icons.Default.Storage,
                iconColor = Color(0xFF0EA5E9),
                onClick = { onTabSelect(SettingsTab.Backup) },
                modifier = Modifier.weight(1f),
            )
            BentoNavCard(
                title = "Discord",
                subtitle = "Rich Presence",
                icon = Icons.Default.Link,
                iconColor = Color(0xFF5865F2),
                onClick = { onTabSelect(SettingsTab.Discord) },
                modifier = Modifier.weight(1f),
            )
            BentoNavCard(
                title = "Storage",
                subtitle = "Cache & Downloads",
                icon = Icons.Default.Storage,
                iconColor = Color(0xFF64748B),
                onClick = { onTabSelect(SettingsTab.Storage) },
                modifier = Modifier.weight(1f),
            )
        }

        // Section: System & Diagnostics
        BentoSectionHeader("System & Diagnostics")

        // ROW 4: Security & Diagnostics Bento Row (4 Columns)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BentoNavCard(
                title = "Security",
                subtitle = "App Lock & Password",
                icon = Icons.Default.Security,
                iconColor = Color(0xFFEF4444),
                onClick = { onTabSelect(SettingsTab.Security) },
                modifier = Modifier.weight(1f),
            )
            BentoNavCard(
                title = "Notifications",
                subtitle = "Episode Alerts",
                icon = Icons.Default.Notifications,
                iconColor = Color(0xFFF43F5E),
                onClick = { onTabSelect(SettingsTab.Notifications) },
                modifier = Modifier.weight(1f),
            )
            BentoNavCard(
                title = "Status",
                subtitle = "Service Health",
                icon = Icons.Default.Info,
                iconColor = Color(0xFF10B981),
                onClick = { onTabSelect(SettingsTab.Status) },
                modifier = Modifier.weight(1f),
            )
            BentoNavCard(
                title = "Developer",
                subtitle = "Debug Tools & Logs",
                icon = Icons.Default.BugReport,
                iconColor = Color(0xFFE11D48),
                onClick = { onTabSelect(SettingsTab.Developer) },
                modifier = Modifier.weight(1f),
            )
        }

        // ROW 5b: Premium Card — Clean Minimal Dark
        val isPremium = uiState.userProfile?.isPremium == true
        val premiumExpiry = uiState.userProfile?.premiumExpiresAt?.substringBefore("T")?.takeIf { it.isNotBlank() }
        val premiumShape = RoundedCornerShape(16.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(premiumShape)
                .background(Color(0xFF0F0E09))
                .border(0.5.dp, Color(0xFFF59E0B).copy(alpha = 0.35f), premiumShape)
                .then(
                    if (!isPremium) Modifier.clickable(enabled = !uiState.isStartingPremiumCheckout) { onBuyPremium() }
                    else Modifier
                )
                .padding(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF59E0B).copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (uiState.isStartingPremiumCheckout) {
                        CircularProgressIndicator(
                            color = Color(0xFFF59E0B),
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            Icons.Default.WorkspacePremium,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (isPremium) "Premium Active" else "Upgrade to Premium",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        if (isPremium) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFF59E0B).copy(alpha = 0.15f))
                                    .border(0.5.dp, Color(0xFFF59E0B).copy(alpha = 0.40f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Text("PRO ✨", color = Color(0xFFF59E0B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text(
                        when {
                            isPremium && premiumExpiry != null -> "Active · Renews $premiumExpiry · Downloads, chat perks & shop discounts enabled"
                            isPremium -> "Downloads, animated profiles, chat perks & shop discounts enabled"
                            else -> "Unlock downloads, animated profiles, chat perks, shop discount & more"
                        },
                        color = muted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                    if (!isPremium) {
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Downloads", "Chat", "Shop 10%", "Animated PFP").forEach { benefit ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFF59E0B).copy(alpha = 0.10f))
                                        .border(0.5.dp, Color(0xFFF59E0B).copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 7.dp, vertical = 2.5.dp),
                                ) {
                                    Text(benefit, color = Color(0xFFF59E0B), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                if (!isPremium) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF59E0B))
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                    ) {
                        Text("Get Pro", color = Color.Black, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // ROW 6: Community & Support + Version Info + Logout / Donate (Clean Minimal Dark)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Community & Support wide card (2.5 weight)
            val supportShape = RoundedCornerShape(16.dp)
            Box(
                modifier = Modifier
                    .weight(2.5f)
                    .clip(supportShape)
                    .background(Color(0xFF0C0C0E))
                    .border(0.5.dp, Color(0x18FFFFFF), supportShape)
                    .padding(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column {
                        Text(
                            "Community & Support",
                            color = Color.White,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "Official updates, feature requests & giveaways",
                            color = muted,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Discord Pill
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF141418))
                                .border(0.5.dp, Color(0xFF5865F2).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .clickable { uriHandler.openUri(ANISURGE_DISCORD_URL) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(
                                        painter = painterResource(Res.drawable.ic_discord),
                                        contentDescription = "Discord",
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Discord", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color(0xFF5865F2),
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                        // Telegram Pill
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF141418))
                                .border(0.5.dp, Color(0xFF24A1DE).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .clickable { uriHandler.openUri(ANISURGE_TELEGRAM_URL) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(
                                        painter = painterResource(Res.drawable.ic_telegram),
                                        contentDescription = "Telegram",
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Telegram", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color(0xFF24A1DE),
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Version / App info card
            val versionShape = RoundedCornerShape(16.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(versionShape)
                    .background(Color(0xFF0C0C0E))
                    .border(0.5.dp, Color(0x18FFFFFF), versionShape)
                    .padding(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF59E0B).copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        "Anisurge v$AppVersion",
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "Build #$AppBuildNumber · ${PlatformName.replaceFirstChar { it.uppercase() }}",
                        color = muted,
                        fontSize = 10.5.sp,
                    )
                }
            }

            // Donate card
            val donateShape = RoundedCornerShape(16.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(donateShape)
                    .background(Color(0xFF0C0C0E))
                    .border(0.5.dp, Color(0x18FFFFFF), donateShape)
                    .clickable { uriHandler.openUri("https://anisurge.lol/donate") }
                    .padding(16.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFF4081).copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = null,
                            tint = Color(0xFFFF4081),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text("Donate", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    Text("Support Mizuki", color = muted, fontSize = 10.5.sp)
                }
            }
        }

        // Logout row
        val logoutShape = RoundedCornerShape(14.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(logoutShape)
                .background(Color(0xFF140809))
                .border(0.5.dp, Color(0xFFFF3B30).copy(alpha = 0.25f), logoutShape)
                .clickable(enabled = !isLoggingOut) { onLogout() }
                .padding(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFF3B30).copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isLoggingOut) {
                        CircularProgressIndicator(
                            color = Color(0xFFFF3B30),
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = null,
                            tint = Color(0xFFFF3B30),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                Column {
                    Text("Logout", color = Color(0xFFFF3B30), fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                    Text("Sign out of your account", color = muted, fontSize = 11.sp)
                }
            }
        }
    }
}

// ── Profile Tab ──────────────────────────────────────────────────────────────────
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileTab(
    uiState: SettingsUiState,
    onRetry: () -> Unit = {},
    onPickCustomPfp: (com.r3ap3redit.anisurgex.platform.ChatImagePick?) -> Unit = {},
    onOpenAccount: () -> Unit = {},
    onCloseAccount: () -> Unit = {},
    onUsernameChange: (String) -> Unit = {},
    onSaveUsername: () -> Unit = {},
    onBioChange: (String) -> Unit = {},
    onWebsiteChange: (String) -> Unit = {},
    onSaveProfileDetails: () -> Unit = {},
    onCurrentPasswordChange: (String) -> Unit = {},
    onNewPasswordChange: (String) -> Unit = {},
    onConfirmPasswordChange: (String) -> Unit = {},
    onChangePassword: () -> Unit = {},
    onEquipFrame: (com.r3ap3redit.anisurgex.data.models.BffShopItem?) -> Unit = {},
    onChatProfilePrivacyChange: (Boolean) -> Unit = {},
    onBuyPremium: () -> Unit = {},
    onTabSelect: (SettingsTab) -> Unit = {},
    onLogout: () -> Unit = {},
    isLoggingOut: Boolean = false,
) {
    val pickPfp = com.r3ap3redit.anisurgex.platform.rememberProfileImagePicker(onPickCustomPfp)
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isDesktopBento = maxWidth >= 600.dp
        Column(modifier = Modifier.fillMaxWidth()) {
        if (uiState.isOffline && uiState.userProfile == null) {
            OfflineState(
                onRetry = onRetry,
                isLoading = uiState.isLoadingProfile,
                modifier = Modifier.fillMaxWidth().height(400.dp),
            )
        } else if (uiState.isLoadingProfile && uiState.userProfile == null) {
            // Spinner only on first load — never hide a cached profile for a soft refresh.
            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppColors.accent, strokeWidth = 2.dp)
            }
        } else if (!uiState.isSignedIn || uiState.userProfile == null) {
            // Prefer signed-out CTA over raw BFF host / transport error strings.
            if (uiState.errorMessage != null && uiState.isSignedIn) {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(uiState.errorMessage, color = MUTED, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AppColors.accent,
                                contentColor = AppColors.onAccent,
                            ),
                        ) {
                            Text("Retry")
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    Text("Please log in to view your profile", color = MUTED)
                }
            }
        } else if (uiState.showProfileAccount) {
            ProfileAccountSection(
                uiState = uiState,
                onPickCustomPfp = pickPfp,
                onUsernameChange = onUsernameChange,
                onSaveUsername = onSaveUsername,
                onBioChange = onBioChange,
                onWebsiteChange = onWebsiteChange,
                onSaveProfileDetails = onSaveProfileDetails,
                onCurrentPasswordChange = onCurrentPasswordChange,
                onNewPasswordChange = onNewPasswordChange,
                onConfirmPasswordChange = onConfirmPasswordChange,
                onChangePassword = onChangePassword,
                onEquipFrame = onEquipFrame,
                onChatProfilePrivacyChange = onChatProfilePrivacyChange,
            )
        } else {
            val user = uiState.userProfile
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isDesktopBento = maxWidth >= 600.dp
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (isDesktopBento) {
                        DesktopBentoDashboard(
                            uiState = uiState,
                            onTabSelect = onTabSelect,
                            onOpenAccount = onOpenAccount,
                            onBuyPremium = onBuyPremium,
                            onLogout = onLogout,
                            isLoggingOut = isLoggingOut,
                        )
                        Spacer(Modifier.height(20.dp))
                    } else {
                        ProfileSummaryCard(
                            user = user,
                            onClick = onOpenAccount,
                            showChevron = true,
                            isUploadingPfp = uiState.isUploadingPfp,
                            onChangePfp = pickPfp,
                        )

                        Spacer(Modifier.height(12.dp))
                        PremiumProfileCard(
                            uiState = uiState,
                            onBuyPremium = onBuyPremium,
                        )

                        Spacer(Modifier.height(12.dp))
                        ChangePfpButton(
                            isUploading = uiState.isUploadingPfp,
                            onClick = pickPfp,
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
            if (!isDesktopBento) {
                SettingCard(
                    title = "Animated frames",
                    description = "Tap a frame to equip — saves instantly for profile and chat",
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ProfileFramePickerSection(
                        user = user,
                        ownedFrames = uiState.shopOwned,
                        selectedItemId = user.equippedFrameItemId,
                        isSaving = uiState.isSavingEquippedFrame,
                        isLoadingOwned = uiState.isLoadingOwnedFrames,
                        showChrome = false,
                        onSelectFrame = onEquipFrame,
                    )
                }
            }

            if (!user.bio.isNullOrBlank() || !user.website.isNullOrBlank()) {
                Spacer(Modifier.height(24.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(BG_CARD)
                        .padding(24.dp),
                ) {
                    Column {
                        Text("About", color = TEXT, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        if (!user.bio.isNullOrBlank()) {
                            Text(user.bio, color = MUTED, fontSize = 14.sp, lineHeight = 20.sp)
                        }
                        user.website?.takeIf { it.isNotBlank() }?.let {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                it.removePrefix("https://").removePrefix("http://"),
                                color = Color(0xFFBF80FF),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
            // ════════ XP moved to Level tab ════════
        }
    }
}
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TrackingSection(
    uiState: SettingsUiState,
    onConnectMal: () -> Unit,
    onDisconnectMal: () -> Unit,
    onConnectAnilist: () -> Unit,
    onDisconnectAnilist: () -> Unit,
) {
    // MAL Row
    TrackingServiceRow(
        icon = "MAL",
        connected = uiState.malConnected,
        username = uiState.malUsername,
        isLoading = uiState.isConnectingMal,
        onConnect = onConnectMal,
        onDisconnect = onDisconnectMal,
    )
    Spacer(modifier = Modifier.height(12.dp))
    // AniList Row
    TrackingServiceRow(
        icon = "AniList",
        connected = uiState.anilistConnected,
        username = uiState.anilistUsername,
        isLoading = uiState.isConnectingAnilist,
        onConnect = onConnectAnilist,
        onDisconnect = onDisconnectAnilist,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TrackingServiceRow(
    icon: String,
    connected: Boolean,
    username: String?,
    isLoading: Boolean,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val brandColor = if (icon.contains("MAL", ignoreCase = true)) Color(0xFF2E51A2) else Color(0xFF02A9FF)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = 0.45f),
                spotColor = Color.Black.copy(alpha = 0.70f),
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        if (connected) brandColor.copy(alpha = 0.18f) else Color(0xEB141726),
                        if (connected) brandColor.copy(alpha = 0.06f) else Color(0xF8080910),
                    )
                )
            )
            .border(
                BorderStroke(
                    1.dp,
                    if (connected) {
                        Brush.verticalGradient(
                            listOf(
                                brandColor.copy(alpha = 0.85f),
                                Color.White.copy(alpha = 0.20f),
                                brandColor.copy(alpha = 0.35f),
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.24f),
                                Color.White.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.03f),
                                Color.White.copy(alpha = 0.14f),
                            )
                        )
                    }
                ),
                shape,
            )
            .combinedClickable(
                onClick = { if (!connected && !isLoading) onConnect() },
                onLongClick = { if (connected) onDisconnect() }
            )
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Inset Well for Icon
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xEB121522),
                                    Color(0xF8080910),
                                )
                            )
                        )
                        .border(
                            1.dp,
                            if (connected) brandColor.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.12f),
                            RoundedCornerShape(12.dp),
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = icon.take(2),
                        color = if (connected) brandColor else Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = icon,
                            color = TEXT,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (connected) {
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF10B981).copy(alpha = 0.15f))
                                    .border(0.5.dp, Color(0xFF10B981).copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("CONNECTED", color = Color(0xFF10B981), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text(
                        text = when {
                            isLoading -> "Connecting..."
                            connected -> if (username != null) "@$username" else "Linked"
                            else -> "Tap to connect"
                        },
                        color = MUTED,
                        fontSize = 12.5.sp,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                    if (connected) {
                        Text(
                            text = "Long press to disconnect",
                            color = Color(0xFFEF4444).copy(alpha = 0.75f),
                            fontSize = 10.sp,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
            } else if (!connected) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF262838),
                                    Color(0xFF181926),
                                )
                            )
                        )
                        .border(0.75.dp, Color(0x35FFFFFF), RoundedCornerShape(999.dp))
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text("Connect", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981).copy(alpha = 0.15f))
                        .border(0.5.dp, Color(0xFF10B981).copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Connected",
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileDetailItem(label: String, value: String) {
    Column {
        Text(label, color = MUTED, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, color = TEXT, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

// ── Mobile Profile Content ───────────────────────────────────────────────────────
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MobileProfileContent(
    uiState: SettingsUiState,
    onRetry: () -> Unit = {},
    onPickCustomPfp: () -> Unit = {},
    onEquipFrame: (com.r3ap3redit.anisurgex.data.models.BffShopItem?) -> Unit = {},
    onEditProfile: () -> Unit = {},
    onBuyPremium: () -> Unit = {},
) {
    if (uiState.isOffline && uiState.userProfile == null) {
        OfflineState(
            onRetry = onRetry,
            isLoading = uiState.isLoadingProfile,
            modifier = Modifier.fillMaxWidth().height(400.dp)
        )
    } else if (uiState.isLoadingProfile && uiState.userProfile == null) {
        // First load only — re-entering Settings keeps the cached profile painted.
        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color.White)
        }
    } else if (!uiState.isSignedIn || uiState.userProfile == null) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (uiState.isSignedIn && uiState.errorMessage != null) {
                    Text(uiState.errorMessage, color = MUTED, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onRetry) { Text("Retry") }
                } else {
                    Text("Please log in to view your profile", color = MUTED)
                }
            }
        }
    } else {
        val user = uiState.userProfile!!
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    com.r3ap3redit.anisurgex.ui.ProfileAvatar(
                        url = user.effectiveAvatar,
                        avatarSize = 120.dp,
                        frameUrl = user.equippedFrameUrl,
                        frameCacheKey = user.equippedFrameItemId,
                        showBundledTestFrame = false,
                        contentDescription = user.displayName,
                    )
                    if (uiState.isUploadingPfp) {
                        Box(
                            Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(32.dp),
                                strokeWidth = 2.dp,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    user.displayName ?: user.username ?: "Anonymous",
                    color = TEXT,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                )
                user.username?.let {
                    Text("@$it", color = MUTED, fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))
                ChangePfpButton(
                    isUploading = uiState.isUploadingPfp,
                    onClick = onPickCustomPfp,
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(onClick = onEditProfile) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = TEXT,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Edit Profile", color = TEXT, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            PremiumProfileCard(
                uiState = uiState,
                onBuyPremium = onBuyPremium,
            )

            Spacer(modifier = Modifier.height(24.dp))

            val sectionCardShape = RoundedCornerShape(18.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, sectionCardShape, ambientColor = Color.Black.copy(alpha = 0.45f), spotColor = Color.Black.copy(alpha = 0.65f))
                    .clip(sectionCardShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xEB141726),
                                Color(0xF20D0F18),
                                Color(0xF8080910),
                            )
                        )
                    )
                    .border(
                        BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.24f),
                                    Color.White.copy(alpha = 0.08f),
                                    Color.White.copy(alpha = 0.03f),
                                    Color.White.copy(alpha = 0.14f),
                                )
                            )
                        ),
                        sectionCardShape
                    )
                    .padding(16.dp),
            ) {
                ProfilePfpAndFramesSection(
                    uiState = uiState,
                    onPickCustomPfp = onPickCustomPfp,
                    onEquipFrame = onEquipFrame,
                    showPfpPicker = false,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Bio
            if (!user.bio.isNullOrBlank() || !user.website.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, sectionCardShape, ambientColor = Color.Black.copy(alpha = 0.45f), spotColor = Color.Black.copy(alpha = 0.65f))
                        .clip(sectionCardShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xEB141726),
                                    Color(0xF20D0F18),
                                    Color(0xF8080910),
                                )
                            )
                        )
                        .border(
                            BorderStroke(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.24f),
                                        Color.White.copy(alpha = 0.08f),
                                        Color.White.copy(alpha = 0.03f),
                                        Color.White.copy(alpha = 0.14f),
                                    )
                                )
                            ),
                            sectionCardShape
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Text("About", color = TEXT, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (!user.bio.isNullOrBlank()) {
                            Text(user.bio, color = MUTED, fontSize = 14.sp, lineHeight = 20.sp)
                        }
                        user.website?.takeIf { it.isNotBlank() }?.let {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                it.removePrefix("https://").removePrefix("http://"),
                                color = Color(0xFFBF80FF),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Details List
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, sectionCardShape, ambientColor = Color.Black.copy(alpha = 0.45f), spotColor = Color.Black.copy(alpha = 0.65f))
                    .clip(sectionCardShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xEB141726),
                                Color(0xF20D0F18),
                                Color(0xF8080910),
                            )
                        )
                    )
                    .border(
                        BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.24f),
                                    Color.White.copy(alpha = 0.08f),
                                    Color.White.copy(alpha = 0.03f),
                                    Color.White.copy(alpha = 0.14f),
                                )
                            )
                        ),
                        sectionCardShape
                    )
            ) {
                Column {
                    MobileProfileInfoItem("Email", user.email ?: "Not provided")
                    SettingsRowDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    MobileProfileInfoItem("Berries", user.coins.toString())
                    SettingsRowDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    MobileProfileInfoItem(
                        "Joined",
                        user.joinDate?.let { it.split("T").first() } ?: user.ago ?: "Unknown")
                }
            }

        }
    }
}

@Composable
private fun MobileProfileInfoItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = MUTED, fontSize = 14.sp)
        Text(value, color = TEXT, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun VerifiedBadge(size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = "Verified",
            tint = Color.Black,
            modifier = Modifier.size(size * 0.65f)
        )
    }
}

@Composable
private fun ProBadge() {
    com.r3ap3redit.anisurgex.ui.ProBadge()
}

@Composable
private fun DiscordRichPresenceTab(
    uiState: SettingsUiState,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onStartLogin: () -> Unit,
    onRefreshConnection: () -> Unit,
    onConnectDiscordChannel: () -> Unit,
    onDisconnectDiscordChannel: () -> Unit,
    showPageHeader: Boolean = true,
) {
    val manager = com.r3ap3redit.anisurgex.platform.DiscordRichPresenceManager
    val availability = manager.availability
    val loggedIn = !uiState.discordToken.isNullOrBlank()
    val connected = loggedIn && uiState.discordRichPresence && availability.supported

    LaunchedEffect(Unit) { onRefreshConnection() }

    Column(modifier = Modifier.fillMaxWidth()) {
        DiscordOptionCard(
            icon = painterResource(Res.drawable.ic_discord),
            title = "Connect for RPC",
            status = if (connected) "RPC connected" else "RPC not connected",
            actionLabel = if (connected) "Disconnect" else "Connect",
            action = if (!loggedIn) onStartLogin else if (connected) onDisconnect else onConnect,
            actionColor = Color(0xFF5865F2),
        )

        Spacer(Modifier.height(12.dp))

        DiscordChannelConnectionCard(
            uiState = uiState,
            onConnect = onConnectDiscordChannel,
            onDisconnect = onDisconnectDiscordChannel,
        )
    }
}

@Composable
private fun DiscordOptionCard(
    icon: Painter,
    title: String,
    status: String,
    actionLabel: String,
    action: () -> Unit,
    actionColor: Color,
) {
    SettingCard(
        title = title,
        description = "Discord desktop app must be running for rich presence",
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Image(painter = icon, contentDescription = null, modifier = Modifier.size(28.dp))
            Text(status, color = MUTED, fontSize = 12.sp, modifier = Modifier.weight(1f))
            Button(
                onClick = action,
                colors = ButtonDefaults.buttonColors(containerColor = actionColor),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(actionLabel, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun DiscordChannelConnectionCard(
    uiState: SettingsUiState,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
) {
    val connected = uiState.userProfile?.discordConnected == true

    SettingCard(
        title = "Discord channel",
        description = "Roles and account perks on the Anisurge server",
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Image(
                painter = painterResource(Res.drawable.ic_discord),
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (connected) "Connected" else "Not connected",
                    color = TEXT,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    if (connected) {
                        uiState.userProfile?.discordUsername
                            ?.takeIf { it.isNotBlank() }
                            ?.let { "@$it" }
                            ?: "Account linked"
                    } else {
                        "Link for channel access"
                    },
                    color = MUTED,
                    fontSize = 11.sp,
                )
            }
            Button(
                onClick = if (connected) onDisconnect else onConnect,
                enabled = if (connected) !uiState.isDisconnectingDiscordAccount else !uiState.isConnectingDiscordAccount,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (connected) Color(0xFFE50914) else Color(0xFF5865F2),
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            ) {
                if (uiState.isConnectingDiscordAccount || uiState.isDisconnectingDiscordAccount) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(
                        if (connected) "Disconnect" else "Connect",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ConnectTab(
    uiState: SettingsUiState,
    onConnectReanime: (String, String) -> Unit,
    onDisconnectReanime: () -> Unit,
    onConnectDiscord: () -> Unit,
    onDisconnectDiscord: () -> Unit,
    onRefreshProfile: () -> Unit,
    onSyncLibrary: () -> Unit,
    onImportReanime: () -> Unit,
    onExportReanime: () -> Unit,
    onConnectLunar: () -> Unit,
    onDisconnectLunar: () -> Unit,
    onImportLunar: () -> Unit,
    onExportLunar: () -> Unit,
    showPageHeader: Boolean = true,
) {
    var showConnectReanimeDialog by remember { mutableStateOf(false) }
    var reanimeEmail by remember { mutableStateOf("") }
    var reanimePassword by remember { mutableStateOf("") }

    LaunchedEffect(uiState.userProfile?.reanimeConnected) {
        if (uiState.userProfile?.reanimeConnected == true) {
            showConnectReanimeDialog = false
            reanimeEmail = ""
            reanimePassword = ""
        }
    }

    val focusManager = LocalFocusManager.current
    if (showConnectReanimeDialog) {
        Dialog(
            onDismissRequest = {
                if (!uiState.isConnectingReanime) {
                    focusManager.safeClearFocus(force = true)
                    showConnectReanimeDialog = false
                }
            }
        ) {
            val dialogShape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .width(360.dp)
                    .shadow(16.dp, dialogShape, ambientColor = Color.Black.copy(alpha = 0.7f), spotColor = Color.Black.copy(alpha = 0.85f))
                    .clip(dialogShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xEB141726),
                                Color(0xF20D0F18),
                                Color(0xF8080910),
                            )
                        )
                    )
                    .border(
                        BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.28f),
                                    Color.White.copy(alpha = 0.10f),
                                    Color.White.copy(alpha = 0.04f),
                                    Color.White.copy(alpha = 0.18f),
                                )
                            )
                        ),
                        dialogShape
                    )
                    .padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Connect ReAnime",
                        color = TEXT,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Text(
                        "Enter your ReAnime email/username and password to sync your library.",
                        color = MUTED,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 20.dp)
                    )

                    OutlinedTextField(
                        value = reanimeEmail,
                        onValueChange = { reanimeEmail = it },
                        placeholder = { Text("Email or Username", color = MUTED) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TEXT,
                            unfocusedTextColor = TEXT,
                            focusedBorderColor = BORDER,
                            unfocusedBorderColor = BORDER,
                            cursorColor = Color.White,
                        )
                    )

                    OutlinedTextField(
                        value = reanimePassword,
                        onValueChange = { reanimePassword = it },
                        placeholder = { Text("Password", color = MUTED) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TEXT,
                            unfocusedTextColor = TEXT,
                            focusedBorderColor = BORDER,
                            unfocusedBorderColor = BORDER,
                            cursorColor = Color.White,
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TextButton(
                            onClick = { showConnectReanimeDialog = false },
                            enabled = !uiState.isConnectingReanime,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel", color = MUTED)
                        }

                        Button(
                            onClick = { onConnectReanime(reanimeEmail, reanimePassword) },
                            enabled = !uiState.isConnectingReanime && reanimeEmail.isNotBlank() && reanimePassword.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6C4AB6)),
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            if (uiState.isConnectingReanime) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Connect", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }

    val connCardShape = RoundedCornerShape(18.dp)

    Column(modifier = Modifier.fillMaxWidth()) {
        // ReAnime Section
        Text(
            "ReAnime",
            color = TEXT,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.1).sp,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        if (uiState.userProfile?.reanimeConnected == true) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, connCardShape, ambientColor = Color.Black.copy(alpha = 0.45f), spotColor = Color.Black.copy(alpha = 0.65f))
                    .clip(connCardShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xEB141726),
                                Color(0xF20D0F18),
                                Color(0xF8080910),
                            )
                        )
                    )
                    .border(
                        BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.24f),
                                    Color.White.copy(alpha = 0.08f),
                                    Color.White.copy(alpha = 0.03f),
                                    Color.White.copy(alpha = 0.14f),
                                )
                            )
                        ),
                        connCardShape
                    )
                    .padding(18.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ServiceLogo(
                                model = "https://reanime.to/logo.png",
                                fallbackText = "RA",
                                backgroundColor = Color(0xFF6C4AB6),
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "ReAnime Account",
                                    color = TEXT,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "Connected as @${uiState.userProfile.reanimeUsername ?: uiState.userProfile.username}",
                                    color = MUTED,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Button(
                            onClick = onDisconnectReanime,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE50914)),
                            shape = RoundedCornerShape(8.dp),
                            enabled = !uiState.isDisconnectingReanime
                        ) {
                            if (uiState.isDisconnectingReanime) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Disconnect", color = Color.White, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onImportReanime,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6C4AB6)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            enabled = !uiState.isLoading && !uiState.isImportingReanime && !uiState.isExportingReanime
                        ) {
                            if (uiState.isImportingReanime) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    "Import",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Button(
                            onClick = onExportReanime,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6C4AB6)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            enabled = !uiState.isLoading && !uiState.isImportingReanime && !uiState.isExportingReanime
                        ) {
                            if (uiState.isExportingReanime) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    "Export",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    if (uiState.isImportingLunar || uiState.isExportingLunar) {
                        Spacer(modifier = Modifier.height(12.dp))
                        if (uiState.lunarSyncTotal > 0) {
                            val progress =
                                (uiState.lunarSyncCurrent.toFloat() / uiState.lunarSyncTotal.toFloat()).coerceIn(
                                    0f,
                                    1f
                                )
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth(),
                                color = Color(0xFF2196F3),
                                trackColor = Color.White.copy(alpha = 0.08f),
                            )
                            Text(
                                text = "${uiState.lunarSyncCurrent} / ${uiState.lunarSyncTotal}",
                                color = MUTED,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = Color(0xFF2196F3),
                                trackColor = Color.White.copy(alpha = 0.08f),
                            )
                        }
                        uiState.lunarSyncDetail?.trim()?.takeIf { it.isNotEmpty() }?.let { detail ->
                            Text(
                                detail,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, connCardShape, ambientColor = Color.Black.copy(alpha = 0.45f), spotColor = Color.Black.copy(alpha = 0.65f))
                    .clip(connCardShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xEB141726),
                                Color(0xF20D0F18),
                                Color(0xF8080910),
                            )
                        )
                    )
                    .border(
                        BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.24f),
                                    Color.White.copy(alpha = 0.08f),
                                    Color.White.copy(alpha = 0.03f),
                                    Color.White.copy(alpha = 0.14f),
                                )
                            )
                        ),
                        connCardShape
                    )
                    .clickable { showConnectReanimeDialog = true }
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ServiceLogo(
                            model = "https://reanime.to/logo.png",
                            fallbackText = "RA",
                            backgroundColor = BG_HOVER,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "ReAnime Account",
                                color = TEXT,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text("Not connected", color = MUTED, fontSize = 12.sp)
                        }
                    }
                    Text("Connect", color = Color(0xFFBF80FF), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "Discord",
            color = TEXT,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        if (uiState.userProfile?.discordConnected == true) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, connCardShape, ambientColor = Color.Black.copy(alpha = 0.45f), spotColor = Color.Black.copy(alpha = 0.65f))
                    .clip(connCardShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xEB141726),
                                Color(0xF20D0F18),
                                Color(0xF8080910),
                            )
                        )
                    )
                    .border(
                        BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.24f),
                                    Color.White.copy(alpha = 0.08f),
                                    Color.White.copy(alpha = 0.03f),
                                    Color.White.copy(alpha = 0.14f),
                                )
                            )
                        ),
                        connCardShape
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ServiceLogo(
                                model = null,
                                fallbackText = "D",
                                backgroundColor = Color(0xFF5865F2),
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Discord Account",
                                    color = TEXT,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "Connected${
                                        uiState.userProfile.discordUsername?.takeIf { it.isNotBlank() }
                                            ?.let { " as @$it" } ?: ""
                                    }",
                                    color = MUTED,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Button(
                            onClick = onDisconnectDiscord,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE50914)),
                            shape = RoundedCornerShape(8.dp),
                            enabled = !uiState.isDisconnectingDiscordAccount
                        ) {
                            if (uiState.isDisconnectingDiscordAccount) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Disconnect", color = Color.White, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = onRefreshProfile,
                        enabled = !uiState.isLoadingProfile,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text("Refresh connection", color = TEXT)
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, connCardShape, ambientColor = Color.Black.copy(alpha = 0.45f), spotColor = Color.Black.copy(alpha = 0.65f))
                    .clip(connCardShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xEB141726),
                                Color(0xF20D0F18),
                                Color(0xF8080910),
                            )
                        )
                    )
                    .border(
                        BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.24f),
                                    Color.White.copy(alpha = 0.08f),
                                    Color.White.copy(alpha = 0.03f),
                                    Color.White.copy(alpha = 0.14f),
                                )
                            )
                        ),
                        connCardShape
                    )
                    .clickable { if (!uiState.isConnectingDiscordAccount) onConnectDiscord() }
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ServiceLogo(
                            model = null,
                            fallbackText = "D",
                            backgroundColor = BG_HOVER,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Discord Account",
                                color = TEXT,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "Link Discord for server roles and account perks",
                                color = MUTED,
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    if (uiState.isConnectingDiscordAccount) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            "Connect",
                            color = Color(0xFF5865F2),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // LunarAnime Section
        Text(
            "LunarAnime",
            color = TEXT,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        if (uiState.lunarConnected) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, connCardShape, ambientColor = Color.Black.copy(alpha = 0.45f), spotColor = Color.Black.copy(alpha = 0.65f))
                    .clip(connCardShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xEB141726),
                                Color(0xF20D0F18),
                                Color(0xF8080910),
                            )
                        )
                    )
                    .border(
                        BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.24f),
                                    Color.White.copy(alpha = 0.08f),
                                    Color.White.copy(alpha = 0.03f),
                                    Color.White.copy(alpha = 0.14f),
                                )
                            )
                        ),
                        connCardShape
                    )
                    .padding(18.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ServiceLogo(
                                model = null,
                                fallbackText = "LA",
                                backgroundColor = Color(0xFF2196F3),
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "LunarAnime Account",
                                    color = TEXT,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "Connected as @${uiState.lunarUsername ?: "User"}",
                                    color = MUTED,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Button(
                            onClick = onDisconnectLunar,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE50914)),
                            shape = RoundedCornerShape(8.dp),
                            enabled = !uiState.isConnectingLunar
                        ) {
                            if (uiState.isConnectingLunar) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Disconnect", color = Color.White, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onImportLunar,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            enabled = !uiState.isImportingLunar && !uiState.isExportingLunar
                        ) {
                            if (uiState.isImportingLunar) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    "Import",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Button(
                            onClick = onExportLunar,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            enabled = !uiState.isImportingLunar && !uiState.isExportingLunar
                        ) {
                            if (uiState.isExportingLunar) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    "Export",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, connCardShape, ambientColor = Color.Black.copy(alpha = 0.45f), spotColor = Color.Black.copy(alpha = 0.65f))
                    .clip(connCardShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xEB141726),
                                Color(0xF20D0F18),
                                Color(0xF8080910),
                            )
                        )
                    )
                    .border(
                        BorderStroke(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.24f),
                                    Color.White.copy(alpha = 0.08f),
                                    Color.White.copy(alpha = 0.03f),
                                    Color.White.copy(alpha = 0.14f),
                                )
                            )
                        ),
                        connCardShape
                    )
                    .clickable { if (!uiState.isConnectingLunar) onConnectLunar() }
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ServiceLogo(
                            model = null,
                            fallbackText = "LA",
                            backgroundColor = BG_HOVER,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "LunarAnime Account",
                                color = TEXT,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text("Not connected", color = MUTED, fontSize = 12.sp)
                        }
                    }
                    if (uiState.isConnectingLunar) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            "Connect",
                            color = Color(0xFF2196F3),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceLogo(
    model: String?,
    fallbackText: String,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        if (!model.isNullOrBlank()) {
            var isError by remember { mutableStateOf(false) }
            if (!isError) {
                AsyncImage(
                    model = model,
                    contentDescription = fallbackText,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    onError = { isError = true }
                )
            } else {
                Text(fallbackText, color = Color.White, fontWeight = FontWeight.Bold)
            }
        } else {
            Text(fallbackText, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ServerRenameDialog(
    currentLabel: String,
    originalLabel: String,
    hasCustomLabel: Boolean,
    onConfirm: (String) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
) {
    var label by remember { mutableStateOf(currentLabel) }
    var isError by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    AlertDialog(
        onDismissRequest = { focusManager.safeClearFocus(force = true); onDismiss() },
        title = {
            Text("Rename Server", color = TEXT, fontWeight = FontWeight.Bold)
        },
        text = {
            Column {
                OutlinedTextField(
                    value = label,
                    onValueChange = {
                        label = it
                        isError = false
                    },
                    label = { Text("Server name", color = MUTED) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TEXT,
                        unfocusedTextColor = TEXT,
                        focusedBorderColor = AppColors.accent,
                        unfocusedBorderColor = MUTED.copy(alpha = 0.5f),
                        cursorColor = AppColors.accent,
                    ),
                    isError = isError,
                    supportingText = if (isError) {
                        { Text("Name cannot be empty", color = Color(0xFFF87171)) }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (hasCustomLabel) {
                    Spacer(Modifier.height(8.dp))
                    TextButton(
                        onClick = onReset,
                        modifier = Modifier.align(Alignment.Start),
                    ) {
                        Icon(
                            Icons.Default.RestartAlt,
                            contentDescription = null,
                            tint = MUTED,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Reset to default (\"${originalLabel}\")",
                            color = MUTED,
                            fontSize = 13.sp,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = label.trim()
                    if (trimmed.isEmpty()) {
                        isError = true
                    } else {
                        focusManager.safeClearFocus(force = true)
                        onConfirm(trimmed)
                    }
                },
            ) {
                Text("Rename", color = AppColors.accent, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = { focusManager.safeClearFocus(force = true); onDismiss() }) {
                Text("Cancel", color = MUTED)
            }
        },
        containerColor = BG_CARD,
        titleContentColor = TEXT,
        textContentColor = TEXT,
    )
}
