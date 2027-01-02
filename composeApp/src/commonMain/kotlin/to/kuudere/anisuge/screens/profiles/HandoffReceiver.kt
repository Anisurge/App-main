package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import com.r3ap3redit.anisurgex.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.PlaybackHandoff
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.AppLockController
import com.r3ap3redit.anisurgex.screens.watch.handoffPlaybackTime
import com.r3ap3redit.anisurgex.theme.AppColors
import com.r3ap3redit.anisurgex.ui.MizukiButton
import com.r3ap3redit.anisurgex.ui.MizukiButtonVariant
import com.r3ap3redit.anisurgex.ui.mizukiCardEntrance
import com.r3ap3redit.anisurgex.ui.rememberMizukiReduceMotion
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.Instant

/** A handoff can only be accepted while it is unexpired and describes a coherent playback position. */
internal fun isHandoffCurrent(handoff: PlaybackHandoff, now: Instant): Boolean {
    val expiresAt = runCatching { Instant.parse(handoff.expiresAt) }.getOrNull() ?: return false
    if (now >= expiresAt) return false
    if (handoff.currentTime.isNaN() || handoff.currentTime.isInfinite() || handoff.currentTime < 0.0) return false
    if (handoff.duration.isNaN() || handoff.duration.isInfinite() || handoff.duration <= 0.0) return false
    if (handoff.currentTime > handoff.duration) return false
    val episode = handoff.episodeId.removePrefix("ep-").toIntOrNull() ?: return false
    return episode > 0
}

/** Display rounds the remaining time up; the deadline itself is exclusive. */
internal fun handoffRemainingSeconds(handoff: PlaybackHandoff, now: Instant): Long {
    val expiresAt = runCatching { Instant.parse(handoff.expiresAt) }.getOrNull() ?: return 0L
    val remainingMs = expiresAt.toEpochMilliseconds() - now.toEpochMilliseconds()
    if (remainingMs <= 0L) return 0L
    return (remainingMs + 999) / 1000
}

/**
 * Polls the account handoff inbox and offers "continue on this device" when another
 * live session of the same account sends playback over.
 */
@Composable
fun HandoffReceiver(
    enabled: Boolean,
    onAccept: (PlaybackHandoff) -> Unit,
    service: com.r3ap3redit.anisurgex.data.services.ViewingFeaturesService = AppComponent.viewingFeaturesService,
) {
    val strings = LocalAppStrings.current.viewing
    val scope = rememberCoroutineScope()
    var inbox by remember { mutableStateOf<List<PlaybackHandoff>>(emptyList()) }
    var respondingTo by remember { mutableStateOf<String?>(null) }
    var accepted by remember { mutableStateOf<PlaybackHandoff?>(null) }
    var declinedId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(enabled) {
        if (!enabled) return@LaunchedEffect
        var lastHeartbeatAt = 0L
        while (isActive) {
            // Accepting a handoff requires a device heartbeat inside the server's
            // 2-minute TTL; renew ours well before it lapses so this device stays
            // a valid target, and poll gently — handoffs live for 5 minutes.
            val nowMs = Clock.System.now().toEpochMilliseconds()
            if (nowMs - lastHeartbeatAt >= 90_000) {
                service.heartbeat()
                lastHeartbeatAt = nowMs
            }
            val result = service.getHandoffInbox()
            if (result.isSuccess) inbox = result.getOrDefault(emptyList())
            delay(15_000)
        }
    }

    val now = Clock.System.now()
    val current = inbox.filter { isHandoffCurrent(it, now) && it.id != declinedId && it.id != accepted?.id }
    val pending = current.firstOrNull { it.id != respondingTo } ?: current.firstOrNull() ?: return

    fun respond(handoff: PlaybackHandoff, action: String) {
        if (respondingTo != null) return
        respondingTo = handoff.id
        scope.launch {
            try {
                val result = if (action == "accepted") service.acceptHandoff(handoff.id) else service.declineHandoff(handoff.id).let {
                    if (it.isSuccess) Result.success(handoff) else Result.failure(it.exceptionOrNull()!!)
                }
                if (action == "accepted" && result.isSuccess) {
                    accepted = handoff
                    inbox = emptyList()
                    onAccept(handoff)
                } else if (action == "declined" && result.isSuccess) {
                    declinedId = handoff.id
                }
            } finally {
                respondingTo = null
            }
        }
    }

    val reduceMotion = rememberMizukiReduceMotion()
    Dialog(
        onDismissRequest = {
            respond(pending, "declined")
        },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.72f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { respond(pending, "declined") },
                )
                .padding(24.dp)
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .mizukiCardEntrance(0, reduceMotion = reduceMotion)
                    .squircleBackground(color = AppColors.surface, cornerRadius = 24.dp)
                    .squircleClip(cornerRadius = 24.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(strings.handoffTitle, color = AppColors.text, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Column(
                    Modifier.fillMaxWidth()
                        .squircleBackground(color = AppColors.surfaceVariant, cornerRadius = 18.dp)
                        .squircleClip(cornerRadius = 18.dp)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(pending.title, color = AppColors.text, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text(
                        strings.handoffIncoming,
                        color = AppColors.textMuted,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                    )
                    Text(
                        strings.handoffResumeAt(handoffPlaybackTime(pending.currentTime)),
                        color = AppColors.text,
                    )
                    Text(
                        strings.handoffExpiresIn("${handoffRemainingSeconds(pending, now)}s"),
                        color = AppColors.textMuted,
                        fontSize = 12.sp,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MizukiButton(
                        label = strings.handoffDecline,
                        onClick = { respond(pending, "declined") },
                        variant = MizukiButtonVariant.Secondary,
                        enabled = respondingTo == null,
                        modifier = Modifier.weight(1f),
                        height = 44.dp,
                    )
                    MizukiButton(
                        label = if (respondingTo == pending.id) "…" else strings.handoffAccept,
                        onClick = { respond(pending, "accepted") },
                        enabled = respondingTo == null && !AppLockController.needsUnlock.value,
                        modifier = Modifier.weight(1f),
                        height = 44.dp,
                    )
                }
            }
        }
    }
}
