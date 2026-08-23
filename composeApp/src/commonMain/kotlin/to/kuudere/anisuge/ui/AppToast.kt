package com.r3ap3redit.anisurgex.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.theme.AppColors

/**
 * Unified toast surface for the whole app — berries rewards, auth errors, settings
 * confirmations, extension installs, arcade results and announcement feedback all
 * render through [AppToastCard] so they share one visual language.
 */
enum class AppToastKind {
    /** Positive confirmation (saved, claimed, installed…). */
    Success,

    /** Failure / destructive outcome. */
    Error,

    /** Neutral information. */
    Info,

    /** Berries earned / spent — gold treatment with the Beli mark. */
    Berries,

    /** In-flight work (uploading, sending…). */
    Loading,
}

/** Beli / Berries currency mark. */
private const val BELI_GLYPH = "฿"

/**
 * [SnackbarVisuals] carrying the toast [kind] and an optional bold [title] line so
 * `SnackbarHostState` based screens can show the redesigned toast without losing styling.
 */
data class AppToastVisuals(
    override val message: String,
    val kind: AppToastKind = AppToastKind.Info,
    val title: String? = null,
    override val duration: SnackbarDuration = SnackbarDuration.Short,
    override val actionLabel: String? = null,
    override val withDismissAction: Boolean = false,
) : SnackbarVisuals

/**
 * Show a toast styled by [kind]. Falls back to [inferAppToastKind] when the caller only
 * has a message string (most legacy call sites).
 */
suspend fun SnackbarHostState.showAppToast(
    message: String,
    kind: AppToastKind = inferAppToastKind(message),
    title: String? = null,
    duration: SnackbarDuration = SnackbarDuration.Short,
) {
    showSnackbar(
        AppToastVisuals(
            message = message,
            kind = kind,
            title = title,
            duration = duration,
        )
    )
}

/** Best-effort kind detection for plain message strings. */
fun inferAppToastKind(message: String): AppToastKind {
    val m = message.lowercase()
    if (m.contains("berries") || m.contains(BELI_GLYPH) || m.contains("beli")) {
        return if (m.contains("lost") || m.contains("not enough") || m.contains("no prize")) {
            AppToastKind.Error
        } else {
            AppToastKind.Berries
        }
    }
    val errorWords = listOf(
        "fail", "error", "could not", "couldn't", "cannot", "can't", "invalid",
        "denied", "wrong", "unable", "missing", "crashed", "expired", "no ",
    )
    if (errorWords.any { m.contains(it) }) return AppToastKind.Error
    val loadingWords = listOf("ing…", "ing...", "sending", "uploading", "loading", "installing")
    if (loadingWords.any { m.contains(it) }) return AppToastKind.Loading
    val successWords = listOf(
        "success", "saved", "copied", "added", "claimed", "sent", "posted", "updated",
        "connected", "installed", "removed", "won", "correct", "complete", "attached",
        "enabled", "disabled", "restored",
    )
    if (successWords.any { m.contains(it) }) return AppToastKind.Success
    return AppToastKind.Info
}

private data class ToastPalette(val accent: Color, val glow: Color)

@Composable
private fun paletteFor(kind: AppToastKind): ToastPalette = when (kind) {
    AppToastKind.Success -> ToastPalette(Color(0xFF4ADE80), Color(0xFF22C55E))
    AppToastKind.Error -> ToastPalette(Color(0xFFF87171), Color(0xFFEF4444))
    AppToastKind.Berries -> ToastPalette(Color(0xFFFFD54F), Color(0xFFFFB300))
    AppToastKind.Loading -> ToastPalette(AppColors.accent, AppColors.accent)
    AppToastKind.Info -> ToastPalette(AppColors.accent, AppColors.accent)
}

/**
 * The redesigned toast: glass card, kind-tinted rail + icon chip, optional bold title,
 * spring entrance and tap-to-dismiss.
 */
@Composable
fun AppToastCard(
    kind: AppToastKind,
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    onDismiss: (() -> Unit)? = null,
) {
    val palette = paletteFor(kind)

    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val enter by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "toast_enter",
    )

    // Berries toasts breathe a soft gold glow so rewards read as celebratory.
    val pulse = if (kind == AppToastKind.Berries) {
        val transition = rememberInfiniteTransition(label = "toast_pulse")
        transition.animateFloat(
            initialValue = 0.45f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
            label = "toast_pulse_alpha",
        ).value
    } else {
        1f
    }

    val shape = RoundedCornerShape(20.dp)

    Surface(
        shape = shape,
        color = Color.Transparent,
        shadowElevation = 14.dp,
        modifier = modifier
            .widthIn(max = 460.dp)
            .graphicsLayer {
                alpha = enter
                scaleX = 0.94f + 0.06f * enter
                scaleY = 0.94f + 0.06f * enter
            }
            .then(
                if (onDismiss != null) {
                    Modifier.pointerInput(Unit) { detectTapToDismiss(onDismiss) }
                } else {
                    Modifier
                }
            ),
    ) {
        Row(
            modifier = Modifier
                .clip(shape)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            AppColors.surface.copy(alpha = 0.97f),
                            AppColors.surfaceVariant.copy(alpha = 0.97f),
                        )
                    )
                )
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            palette.glow.copy(alpha = 0.16f * pulse),
                            Color.Transparent,
                        )
                    )
                )
                .border(
                    BorderStroke(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            listOf(
                                palette.accent.copy(alpha = 0.55f * pulse),
                                palette.accent.copy(alpha = 0.10f),
                            )
                        ),
                    ),
                    shape = shape,
                )
                .padding(start = 10.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Kind rail
            Box(
                modifier = Modifier
                    .size(width = 3.dp, height = 34.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(palette.accent, palette.glow.copy(alpha = 0.6f))
                        )
                    )
            )

            ToastIconChip(kind = kind, palette = palette, pulse = pulse)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (!title.isNullOrBlank()) {
                    Text(
                        text = title,
                        color = palette.accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = message,
                    color = if (title.isNullOrBlank()) AppColors.text else AppColors.textMuted,
                    fontSize = 13.sp,
                    fontWeight = if (title.isNullOrBlank()) FontWeight.Medium else FontWeight.Normal,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (onDismiss != null) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(AppColors.text.copy(alpha = 0.06f))
                        .pointerInput(Unit) { detectTapToDismiss(onDismiss) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Dismiss",
                        tint = AppColors.textMuted,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ToastIconChip(kind: AppToastKind, palette: ToastPalette, pulse: Float) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(palette.accent.copy(alpha = 0.18f * pulse))
            .border(1.dp, palette.accent.copy(alpha = 0.32f), RoundedCornerShape(999.dp)),
        contentAlignment = Alignment.Center,
    ) {
        when (kind) {
            AppToastKind.Berries -> Text(
                text = BELI_GLYPH,
                color = palette.accent,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            AppToastKind.Loading -> CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = palette.accent,
                strokeWidth = 2.dp,
                trackColor = palette.accent.copy(alpha = 0.18f),
                strokeCap = StrokeCap.Round,
            )
            AppToastKind.Success -> Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(18.dp),
            )
            AppToastKind.Error -> Icon(
                Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(18.dp),
            )
            AppToastKind.Info -> Icon(
                Icons.Outlined.Info,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

private suspend fun androidx.compose.ui.input.pointer.PointerInputScope.detectTapToDismiss(
    onDismiss: () -> Unit,
) {
    detectTapGestures(onTap = { onDismiss() })
}

/**
 * Drop-in replacement for `SnackbarHost` that renders [AppToastCard]. Pass [alignment]
 * to anchor the toast inside a full-size box (e.g. `Alignment.TopCenter` on the player so
 * toasts never cover subtitles).
 */
@Composable
fun AppToastHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    alignment: Alignment? = null,
) {
    val host: @Composable () -> Unit = {
        SnackbarHost(
            hostState = hostState,
            modifier = if (alignment == null) modifier else Modifier,
        ) { data ->
            val visuals = data.visuals
            val toast = visuals as? AppToastVisuals
            AppToastCard(
                kind = toast?.kind ?: inferAppToastKind(visuals.message),
                message = visuals.message,
                title = toast?.title,
                onDismiss = { data.dismiss() },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (alignment == null) {
        host()
    } else {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = alignment,
        ) {
            host()
        }
    }
}

/**
 * Inline (non-snackbar) toast band for screens that render feedback inside their own
 * layout instead of a `Scaffold` host.
 */
@Composable
fun AppToastBand(
    message: String,
    modifier: Modifier = Modifier,
    kind: AppToastKind = inferAppToastKind(message),
    title: String? = null,
    onDismiss: (() -> Unit)? = null,
) {
    Box(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
        AppToastCard(
            kind = kind,
            message = message,
            title = title,
            onDismiss = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Spacer height matching [AppToastBand] so layouts can reserve room when needed. */
internal val AppToastBandHeight = 64.dp

@Composable
internal fun AppToastBandSpacer() {
    Box(Modifier.height(AppToastBandHeight))
}
