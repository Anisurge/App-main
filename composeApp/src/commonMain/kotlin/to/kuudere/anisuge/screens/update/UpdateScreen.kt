package com.r3ap3redit.anisurgex.screens.update

import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.logo
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import com.r3ap3redit.anisurgex.ui.CircularProgressIndicator
import com.r3ap3redit.anisurgex.ui.Icon
import com.r3ap3redit.anisurgex.ui.LinearProgressIndicator
import com.r3ap3redit.anisurgex.ui.Text
import com.r3ap3redit.anisurgex.ui.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.AppUpdateProgress
import com.r3ap3redit.anisurgex.platform.AppUpdater
import com.r3ap3redit.anisurgex.platform.BindAppUpdater
import com.r3ap3redit.anisurgex.platform.UpdatePhase
import com.r3ap3redit.anisurgex.platform.isAndroidTvPlatform
import com.r3ap3redit.anisurgex.platform.isDesktopPlatform
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.theme.Muted
import com.r3ap3redit.anisurgex.ui.MizukiOpenUiMotion
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.mizukiPressFeedback
import com.r3ap3redit.anisurgex.ui.MizukiSquircleShape
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import com.r3ap3redit.anisurgex.ui.tvFocusableClick
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import org.jetbrains.compose.resources.painterResource
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.ArrowRight
import com.composables.icons.lucide.Download

internal fun organizedReleaseNotes(raw: List<String>): List<String> =
    raw.map { line ->
        line.trim()
            .removePrefix("•")
            .removePrefix("-")
            .removePrefix("*")
            .trim()
    }.filter { note ->
        note.isNotBlank() && note.any { it.isLetterOrDigit() }
    }

@Composable
fun UpdateScreen(
    state: UpdateState,
    onUpdateLater: () -> Unit,
    updater: AppUpdater,
) {
    val strings = LocalAppStrings.current
    val reduceMotion = rememberMizukiReduceMotion()
    var startAnimation by remember { mutableStateOf(false) }
    var isFinishing by remember { mutableStateOf(false) }
    BindAppUpdater(updater)
    val progress by updater.state.collectAsState()
    val isDownloading = progress.busy
    val updateNow = {
        when (progress.phase) {
            UpdatePhase.Ready, UpdatePhase.PermissionRequired, UpdatePhase.InstallerOpened -> updater.install()
            else -> state.artifact?.let(updater::download)
        }
        Unit
    }

    LaunchedEffect(Unit) {
        startAnimation = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = MizukiOpenUiMotion.floatSpec(360, reduceMotion),
        label = "updateFade",
    )

    LaunchedEffect(state.isUpdateAvailable) {
        if (state.isUpdateAvailable == false) {
            onUpdateLater()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        val isWide = maxWidth > 860.dp

        Box(
            modifier = Modifier
                .size(420.dp)
                .align(Alignment.TopCenter)
                .offset(y = (-180).dp)
                .blur(140.dp)
                .background(Color.White.copy(alpha = 0.06f), CircleShape),
        )
        Box(
            modifier = Modifier
                .size(280.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 80.dp, y = 80.dp)
                .blur(120.dp)
                .background(Color.White.copy(alpha = 0.04f), CircleShape),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = if (isWide) 40.dp else 20.dp, vertical = 28.dp)
                .alpha(alpha),
            contentAlignment = Alignment.Center,
        ) {
            if (state.isUpdateAvailable == null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.height(16.dp))
                    Text(strings.checkingForUpdates, color = Muted)
                }
            } else {
                val notes = remember(state.changelog) { organizedReleaseNotes(state.changelog) }
                Column(
                    modifier = Modifier
                        .widthIn(max = if (isWide) 920.dp else 520.dp)
                        .fillMaxWidth()
                        .mizukiCardEntrance(index = 0, key = "updateCard", reduceMotion = reduceMotion)
                        .squircleBackground(color = AppColors.surface, cornerRadius = 28.dp)
                        .squircleClip(cornerRadius = 28.dp)
                        .padding(if (isWide) 28.dp else 22.dp)
                        .then(if (!isWide) Modifier.verticalScroll(rememberScrollState()) else Modifier),
                ) {
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(28.dp),
                        ) {
                            UpdateOverview(
                                state = state,
                                progress = progress,
                                isFinishing = isFinishing,
                                isDownloading = isDownloading,
                                canDownload = state.artifact != null,
                                reduceMotion = reduceMotion,
                                onUpdateNow = updateNow,
                                onUpdateLater = {
                                    isFinishing = true
                                    onUpdateLater()
                                },
                                onCancel = updater::cancel,
                                onBackToApp = onUpdateLater,
                                modifier = Modifier.weight(0.92f),
                            )
                            Box(
                                Modifier
                                    .width(1.dp)
                                    .heightIn(min = 280.dp)
                                    .background(Color.White.copy(alpha = 0.08f)),
                            )
                            ReleaseNotesPanel(
                                notes = notes,
                                reduceMotion = reduceMotion,
                                modifier = Modifier.weight(1.08f),
                            )
                        }
                    } else {
                        UpdateOverview(
                            state = state,
                            progress = progress,
                            isFinishing = isFinishing,
                            isDownloading = isDownloading,
                            canDownload = state.artifact != null,
                            reduceMotion = reduceMotion,
                            onUpdateNow = updateNow,
                            onUpdateLater = {
                                isFinishing = true
                                onUpdateLater()
                            },
                            onCancel = updater::cancel,
                            onBackToApp = onUpdateLater,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(24.dp))
                        ReleaseNotesPanel(notes = notes, reduceMotion = reduceMotion, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateOverview(
    state: UpdateState,
    progress: AppUpdateProgress,
    isFinishing: Boolean,
    isDownloading: Boolean,
    canDownload: Boolean,
    reduceMotion: Boolean,
    onUpdateNow: () -> Unit,
    onUpdateLater: () -> Unit,
    onCancel: () -> Unit,
    onBackToApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val bob = if (reduceMotion) {
        0f
    } else {
        val float = rememberInfiniteTransition(label = "updateIconFloat")
        val animatedBob by float.animateFloat(
            initialValue = -4f,
            targetValue = 4f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "updateIconBob",
        )
        animatedBob
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 26.dp)
                    .squircleClip(cornerRadius = 26.dp),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(Res.drawable.logo),
                    contentDescription = "Mizuki",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(52.dp),
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 8.dp, y = 8.dp + bob.dp)
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(AppColors.accent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Lucide.Download,
                    contentDescription = null,
                    tint = AppColors.onAccent,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        Text(
            text = "LATEST RELEASE",
            color = Color.White.copy(alpha = 0.55f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = strings.newUpdateAvailable,
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 32.sp,
        )
        Spacer(Modifier.height(14.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            VersionChip(text = "v${state.currentVersion.removePrefix("v")}", emphasized = false)
            Icon(
                imageVector = Lucide.ArrowRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.45f),
                modifier = Modifier.size(14.dp),
            )
            VersionChip(text = "v${state.newVersion.removePrefix("v")}", emphasized = true)
        }

        Spacer(Modifier.height(28.dp))
        UpdateActions(
            onUpdateNow = onUpdateNow,
            progress = progress,
            onCancel = onCancel,
            canDownload = canDownload,
            onUpdateLater = onUpdateLater,
            isFinishing = isFinishing,
            isDownloading = isDownloading,
            isCritical = state.isCritical,
            reduceMotion = reduceMotion,
            onBackToApp = onBackToApp,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun VersionChip(text: String, emphasized: Boolean) {
    Text(
        text = text,
        color = if (emphasized) AppColors.onAccent else Color.White.copy(alpha = 0.78f),
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .squircleBackground(color = if (emphasized) AppColors.accent else AppColors.surfaceVariant, cornerRadius = 999.dp)
            .squircleClip(cornerRadius = 999.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
private fun ReleaseNotesPanel(
    notes: List<String>,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    Column(modifier = modifier) {
        Text(
            text = strings.whatsNew,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (notes.isEmpty()) "This release includes stability and polish updates." else "${notes.size} notes in this release",
            color = Color.White.copy(alpha = 0.48f),
            fontSize = 12.sp,
        )
        Spacer(Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 360.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (notes.isEmpty()) {
                ReleaseNoteRow(index = 1, text = "Bug fixes and performance improvements.", reduceMotion = reduceMotion)
            } else {
                notes.forEachIndexed { index, note ->
                    ReleaseNoteRow(index = index + 1, text = note, reduceMotion = reduceMotion)
                }
            }
        }
    }
}

@Composable
private fun ReleaseNoteRow(index: Int, text: String, reduceMotion: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .mizukiCardEntrance(index = (index - 1).coerceAtMost(8), key = "releaseNote-$index", riseDistance = 8.dp, reduceMotion = reduceMotion)
            .squircleBackground(color = AppColors.surfaceVariant.copy(alpha = 0.72f), cornerRadius = 16.dp)
            .squircleClip(cornerRadius = 16.dp)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = index.toString().padStart(2, '0'),
                color = Color.White.copy(alpha = 0.80f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Text(
            text = text,
            color = Color.White.copy(alpha = 0.82f),
            fontSize = 13.5.sp,
            lineHeight = 20.sp,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun UpdateActions(
    onUpdateNow: () -> Unit,
    onUpdateLater: () -> Unit,
    isFinishing: Boolean,
    isDownloading: Boolean = false,
    progress: AppUpdateProgress,
    onCancel: () -> Unit,
    canDownload: Boolean,
    isCritical: Boolean = false,
    reduceMotion: Boolean = false,
    onBackToApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val primaryEnabled = !isFinishing && !isDownloading && canDownload
    val primaryInteraction = remember { MutableInteractionSource() }
    val primaryBg by animateColorAsState(
        targetValue = if (primaryEnabled) AppColors.accent else AppColors.surfaceVariant,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "updatePrimaryBg",
    )
    val primaryFg by animateColorAsState(
        targetValue = if (primaryEnabled) AppColors.onAccent else AppColors.textMuted,
        animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
        label = "updatePrimaryFg",
    )

    Column(modifier = modifier) {
        if (progress.phase == UpdatePhase.Downloading) {
            val fraction = progress.fraction
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 16.dp)
                    .squircleClip(cornerRadius = 16.dp)
                    .padding(14.dp),
            ) {
                if (fraction != null) {
                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier.fillMaxWidth().squircleClip(cornerRadius = 999.dp),
                        color = AppColors.accent,
                        trackColor = Color.White.copy(alpha = 0.12f),
                    )
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().squircleClip(cornerRadius = 999.dp),
                        color = AppColors.accent,
                        trackColor = Color.White.copy(alpha = 0.12f),
                    )
                }
                Spacer(Modifier.height(8.dp))
                val bytes = "${progress.downloaded / (1024 * 1024)} MB"
                Text(
                    if (fraction != null) "$bytes / ${progress.total!! / (1024 * 1024)} MB · ${(fraction * 100).toInt()}%" else bytes,
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 13.sp,
                )
            }
            Spacer(Modifier.height(16.dp))
        }
        if (progress.phase == UpdatePhase.PermissionRequired) {
            Text("Allow installs from this app in Android settings to install the downloaded update.", color = Color.White)
            Spacer(Modifier.height(16.dp))
        }
        if (isDesktopPlatform && progress.phase == UpdatePhase.Ready) {
            Text("Mizuki will close, install the update and open again.", color = Color.White)
            Spacer(Modifier.height(16.dp))
        }
        progress.error?.let {
            Text(it, color = AppColors.error)
            Spacer(Modifier.height(16.dp))
        }
        if (!canDownload) {
            Text("No compatible update file is available. Please check again later.", color = Color.White)
            Spacer(Modifier.height(16.dp))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .mizukiPressFeedback(primaryInteraction, reduceMotion = reduceMotion)
                .squircleBackground(color = primaryBg, cornerRadius = 26.dp)
                .squircleClip(cornerRadius = 26.dp)
                .hoverable(primaryInteraction)
                .then(
                    if (isAndroidTvPlatform) {
                        Modifier.tvFocusableClick(
                            enabled = primaryEnabled,
                            shape = MizukiSquircleShape(26.dp),
                            interactionSource = primaryInteraction,
                            onClick = onUpdateNow,
                        )
                    } else {
                        Modifier.clickable(
                            enabled = primaryEnabled,
                            interactionSource = primaryInteraction,
                            indication = null,
                            onClick = onUpdateNow,
                        )
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = when (progress.phase) {
                    UpdatePhase.Downloading -> "Downloading update…"
                    UpdatePhase.Verifying -> "Verifying update…"
                    UpdatePhase.PermissionRequired -> "Allow installation"
                    UpdatePhase.Ready, UpdatePhase.InstallerOpened -> "Install update"
                    UpdatePhase.Error -> "Download again"
                    else -> strings.updateNow
                },
                color = primaryFg,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        if (isDownloading) {
            TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)) {
                Text("Cancel download", color = Muted)
            }
            if (!isCritical) {
                TextButton(onClick = onBackToApp, modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)) {
                    Text(strings.backToApp, color = Muted)
                }
            }
        }
        if (!isDownloading && !isCritical) {
            Spacer(Modifier.height(8.dp))
            val laterInteraction = remember { MutableInteractionSource() }
            val laterHovered by laterInteraction.collectIsHoveredAsState()
            val laterBg by animateColorAsState(
                targetValue = if (laterHovered) AppColors.surfaceVariant else AppColors.surfaceVariant.copy(alpha = 0.65f),
                animationSpec = MizukiOpenUiMotion.colorSpec(reduceMotion),
                label = "updateLaterBg",
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .mizukiPressFeedback(laterInteraction, reduceMotion = reduceMotion)
                    .squircleBackground(color = laterBg, cornerRadius = 23.dp)
                    .squircleClip(cornerRadius = 23.dp)
                    .hoverable(laterInteraction)
                    .then(
                        if (isAndroidTvPlatform) {
                            Modifier.tvFocusableClick(
                                enabled = !isFinishing,
                                shape = MizukiSquircleShape(23.dp),
                                interactionSource = laterInteraction,
                                onClick = onUpdateLater,
                            )
                        } else {
                            Modifier.clickable(
                                enabled = !isFinishing,
                                interactionSource = laterInteraction,
                                indication = null,
                                onClick = onUpdateLater,
                            )
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (isFinishing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White.copy(alpha = 0.7f),
                    )
                } else {
                    Text(
                        text = strings.maybeLater,
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}
