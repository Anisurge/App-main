package com.r3ap3redit.anisurgex.screens.profiles

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.r3ap3redit.anisurgex.AppComponent
import com.r3ap3redit.anisurgex.data.models.PlaybackHandoff
import com.r3ap3redit.anisurgex.data.services.ViewingFeaturesException
import com.r3ap3redit.anisurgex.data.services.ViewingProfileContext
import com.r3ap3redit.anisurgex.data.services.ViewingScope
import com.r3ap3redit.anisurgex.i18n.LocalAppStrings
import com.r3ap3redit.anisurgex.platform.AppLockController
import com.r3ap3redit.anisurgex.screens.watch.HandoffActionButton
import com.r3ap3redit.anisurgex.screens.watch.HandoffNotice
import com.r3ap3redit.anisurgex.screens.watch.HandoffPlaybackPreview
import com.r3ap3redit.anisurgex.screens.watch.handoffPlaybackTime
import com.r3ap3redit.anisurgex.screens.watch.validHandoffPosition
import com.r3ap3redit.anisurgex.theme.MizukiUi
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlin.math.ceil
import kotlin.time.TimeSource

@Composable
fun HandoffReceiver(enabled: Boolean, onAccept: (PlaybackHandoff) -> Unit) {
    val context by ViewingProfileContext.state.collectAsState()
    val appLocked by AppLockController.needsUnlock.collectAsState()
    val expected = remember(context.generation) { ViewingProfileContext.snapshotExpectation() }
    if (!enabled || appLocked || context.offlineMode || expected == null || !ViewingProfileContext.isCurrent(expected)) return
    // Removing this keyed session cancels requests and discards private UI state on any gate change.
    key(expected) { HandoffReceiverSession(expected, onAccept) }
}

@Composable
private fun HandoffReceiverSession(expected: ViewingScope, onAccept: (PlaybackHandoff) -> Unit) {
    val strings = LocalAppStrings.current.viewing
    val service = AppComponent.viewingFeaturesService
    val scope = rememberCoroutineScope()
    val acceptLatest by rememberUpdatedState(onAccept)
    var mounted by remember { mutableStateOf(true) }
    DisposableEffect(Unit) { onDispose { mounted = false } }
    var pending by remember { mutableStateOf<PlaybackHandoff?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var blocked by remember { mutableStateOf(false) }
    var attempt by remember { mutableStateOf(0) }
    val dismissed = remember { mutableSetOf<String>() }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val lifecycleState by lifecycle.currentStateFlow.collectAsState()
    val resumed = lifecycleState.isAtLeast(Lifecycle.State.RESUMED)
    fun current() = mounted && ViewingProfileContext.isCurrent(expected) &&
        !ViewingProfileContext.state.value.offlineMode && !AppLockController.needsUnlock.value

    LaunchedEffect(expected, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (isActive && current()) {
                val result = service.getHandoffInbox(expected)
                if (!isActive || !current()) return@repeatOnLifecycle
                result.onSuccess { inbox ->
                    val previous = pending
                    // Do not replace the user's consent target, a failed acceptance, or an expired
                    // request while it is being read. A retry always addresses the same handoff id.
                    if (!busy && (previous == null || (error == null &&
                                isHandoffCurrent(previous, Clock.System.now()) && inbox.none { it.id == previous.id }))) {
                        pending = inbox.firstOrNull { it.id !in dismissed && isHandoffCurrent(it, Clock.System.now()) }
                        error = null
                        blocked = false
                        attempt = 0
                    }
                }
                delay(10_000)
            }
        }
    }
    val handoff = pending ?: return
    val observedAt = remember(handoff.id) { Clock.System.now() }
    val elapsed = remember(handoff.id) { TimeSource.Monotonic.markNow() }
    // A backwards wall-clock adjustment must not extend a consent deadline.
    fun handoffNow() = maxOf(Clock.System.now(), observedAt + elapsed.elapsedNow())
    var now by remember(handoff.id) { mutableStateOf(handoffNow()) }
    LaunchedEffect(handoff.id) {
        while (isActive) {
            now = handoffNow()
            if (!isHandoffCurrent(handoff, now)) break
            delay(1_000)
        }
    }
    fun acceptingCurrent() = current() && pending?.id == handoff.id &&
        lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)

    LaunchedEffect(handoff.id, attempt, resumed) {
        if (!busy || attempt == 0) return@LaunchedEffect
        try {
            if (!acceptingCurrent()) return@LaunchedEffect
            now = handoffNow()
            if (!isHandoffCurrent(handoff, now)) return@LaunchedEffect
            val access = service.checkContent(handoff.animeId, expected)
            if (!isActive || !acceptingCurrent()) return@LaunchedEffect
            if (access.isFailure) {
                error = strings.handoffReceiveFailed
                return@LaunchedEffect
            }
            if (access.getOrThrow().allowed.not()) {
                error = strings.contentRestricted
                blocked = true
                return@LaunchedEffect
            }
            // Content checks can await I/O. Recheck expiry immediately before accepting.
            now = handoffNow()
            if (!isHandoffCurrent(handoff, now)) return@LaunchedEffect
            val result = service.acceptHandoff(handoff.id, expected)
            if (!isActive || !acceptingCurrent()) return@LaunchedEffect
            now = handoffNow()
            result.fold(
                onSuccess = { accepted ->
                    if (accepted.id == handoff.id && accepted.animeId == handoff.animeId &&
                        accepted.episodeId == handoff.episodeId && accepted.currentTime == handoff.currentTime &&
                        accepted.duration == handoff.duration && isHandoffCurrent(handoff, now) && isHandoffCurrent(accepted, now)) {
                        dismissed += accepted.id
                        busy = false
                        pending = null
                        acceptLatest(accepted)
                    } else {
                        error = if (!isHandoffCurrent(accepted, now)) strings.handoffExpired else strings.handoffReceiveFailed
                        blocked = true
                    }
                },
                onFailure = {
                    val code = (it as? ViewingFeaturesException)?.code
                    val unavailable = code in setOf("HANDOFF_NOT_FOUND", "HANDOFF_ALREADY_RESPONDED")
                    error = when {
                        code == "HANDOFF_EXPIRED" -> strings.handoffExpired
                        unavailable -> strings.handoffNoLongerAvailable
                        code == "CONTENT_BLOCKED" -> strings.contentRestricted
                        else -> strings.handoffReceiveFailed
                    }
                    blocked = unavailable || code == "HANDOFF_EXPIRED" || code == "CONTENT_BLOCKED"
                },
            )
        } finally {
            if (current() && pending?.id == handoff.id) busy = false
        }
    }
    fun decline() {
        if (busy || !current()) return
        dismissed += handoff.id
        pending = null
        error = null
        if (isHandoffCurrent(handoff, handoffNow())) scope.launch { service.declineHandoff(handoff.id, expected) }
    }
    if (!resumed) return
    HandoffReceiverPresentation(
        handoff, now, busy, error, blocked,
        onAccept = {
            if (!busy && !blocked && acceptingCurrent()) {
                now = handoffNow()
                if (isHandoffCurrent(handoff, now)) {
                    error = null
                    busy = true
                    attempt++
                }
            }
        },
        onDecline = ::decline,
    )
}

@Composable
internal fun HandoffReceiverPresentation(
    handoff: PlaybackHandoff, now: Instant, busy: Boolean, error: String?, blocked: Boolean,
    onAccept: () -> Unit, onDecline: () -> Unit,
) {
    val strings = LocalAppStrings.current.viewing
    val expired = !isHandoffCurrent(handoff, now)
    val canAccept = !expired && !blocked
    AlertDialog(
        onDismissRequest = { if (!busy) onDecline() },
        modifier = Modifier.widthIn(max = 520.dp),
        shape = MizukiUi.CornerContainer,
        containerColor = MizukiUi.SurfaceGrouped,
        titleContentColor = MizukiUi.LabelPrimary,
        textContentColor = MizukiUi.LabelSecondary,
        title = { Text(strings.handoffIncoming, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HandoffPlaybackPreview(handoff.title, handoff.episodeId.removePrefix("ep-").toIntOrNull() ?: 0, handoff.currentTime, handoff.duration)
                if (expired) HandoffNotice(strings.handoffExpired, isError = true)
                else {
                    error?.let { HandoffNotice(it, isError = true) }
                    if (!blocked) Text(strings.handoffExpiresIn(handoffPlaybackTime(handoffRemainingSeconds(handoff, now).toDouble())))
                }
                if (busy) LinearProgressIndicator(Modifier.fillMaxWidth(), color = MizukiUi.Blue, trackColor = MizukiUi.SurfaceInteractive)
            }
        },
        confirmButton = {
            if (canAccept) HandoffActionButton(
                label = if (busy) strings.handoffReceiving else if (error != null) strings.retry else strings.handoffAccept,
                onClick = onAccept, enabled = !busy, primary = true, busy = busy,
                icon = if (error != null) Icons.Rounded.Refresh else Icons.Rounded.PlayArrow,
            ) else HandoffActionButton(strings.close, onDecline, enabled = !busy)
        },
        dismissButton = { if (canAccept) HandoffActionButton(strings.handoffDecline, onDecline, enabled = !busy) },
    )
}

internal fun handoffRemainingSeconds(handoff: PlaybackHandoff, now: Instant): Long =
    runCatching { ceil((Instant.parse(handoff.expiresAt) - now).inWholeMilliseconds / 1_000.0).toLong().coerceAtLeast(0L) }.getOrDefault(0L)

internal fun isHandoffCurrent(handoff: PlaybackHandoff, now: Instant): Boolean =
    runCatching { Instant.parse(handoff.expiresAt) > now }.getOrDefault(false) &&
        validHandoffPosition(handoff.currentTime, handoff.duration) &&
        handoff.episodeId.removePrefix("ep-").toIntOrNull()?.let { it > 0 } == true
