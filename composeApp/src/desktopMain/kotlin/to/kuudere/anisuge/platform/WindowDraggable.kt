package com.r3ap3redit.anisurgex.platform

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.FilterNone
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowScope
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.zIndex
import java.awt.EventQueue
import java.awt.Frame
import java.awt.GraphicsEnvironment
import java.awt.Point
import java.awt.Rectangle
import java.awt.Window as AwtWindow

val LocalWindowScope = staticCompositionLocalOf<WindowScope> {
    error("LocalWindowScope not provided")
}

/** Last floating (normal) bounds so restore after maximize is reliable. */
private var savedFloatingBounds: Rectangle? = null

/**
 * True when we maximized via work-area bounds without Compose [WindowPlacement.Maximized].
 * Compose Maximized + AWT MAXIMIZED_BOTH fight on Windows/Wine (wrong size, console strip).
 */
private var workAreaMaximized: Boolean = false

private fun AwtWindow.asFrame(): Frame? = this as? Frame

private fun isWindowsOs(): Boolean =
    System.getProperty("os.name").orEmpty().lowercase().contains("win")

/** Screen work area (full screen minus taskbar/dock insets). */
private fun workAreaBounds(): Rectangle {
    val ge = GraphicsEnvironment.getLocalGraphicsEnvironment()
    val gc = ge.defaultScreenDevice.defaultConfiguration
    val screen = gc.bounds
    val insets = try {
        java.awt.Toolkit.getDefaultToolkit().getScreenInsets(gc)
    } catch (_: Exception) {
        java.awt.Insets(0, 0, 0, 0)
    }
    return Rectangle(
        screen.x + insets.left,
        screen.y + insets.top,
        (screen.width - insets.left - insets.right).coerceAtLeast(400),
        (screen.height - insets.top - insets.bottom).coerceAtLeast(300),
    )
}

/** True if the window is maximized via Compose placement *or* AWT extended state *or* work-area max. */
internal fun isWindowMaximized(window: AwtWindow, windowState: WindowState): Boolean {
    if (workAreaMaximized) return true
    if (windowState.placement == WindowPlacement.Maximized) return true
    if (windowState.placement == WindowPlacement.Fullscreen) return true
    val frame = window.asFrame() ?: return false
    return (frame.extendedState and Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH
}

internal fun saveFloatingBounds(window: AwtWindow) {
    // Don't save fullscreen/maximized as "floating"
    if (workAreaMaximized) return
    val frame = window.asFrame()
    if (frame != null && (frame.extendedState and Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH) {
        return
    }
    if (windowStatePlacementIsMax(window)) return
    if (window.width > 0 && window.height > 0) {
        savedFloatingBounds = Rectangle(window.x, window.y, window.width, window.height)
    }
}

private fun windowStatePlacementIsMax(window: AwtWindow): Boolean {
    // Best-effort: if already work-area sized, don't overwrite floating snapshot
    val wa = workAreaBounds()
    return window.width >= wa.width - 8 &&
        window.height >= wa.height - 8 &&
        kotlin.math.abs(window.x - wa.x) <= 8 &&
        kotlin.math.abs(window.y - wa.y) <= 8
}

/**
 * Restore to a normal floating window. Uses AWT + Compose state so WMs don't leave
 * placement=Maximized while the frame is already free-floating.
 */
internal fun restoreFloatingWindow(window: AwtWindow, windowState: WindowState) {
    val frame = window.asFrame()
    val bounds = savedFloatingBounds
    workAreaMaximized = false
    try {
        if (frame != null) {
            // Clear iconified + maximized bits
            frame.extendedState = Frame.NORMAL
        }
    } catch (_: Exception) {
    }
    // Always Floating — never leave Compose "Maximized" stuck (fights AWT bounds).
    windowState.placement = WindowPlacement.Floating
    windowState.isMinimized = false
    val target = if (bounds != null && bounds.width > 200 && bounds.height > 150) {
        bounds
    } else {
        // Fallback default size if we never captured floating bounds
        Rectangle(80, 80, 1280, 800)
    }
    try {
        EventQueue.invokeLater {
            try {
                if (frame != null) frame.extendedState = Frame.NORMAL
                window.setBounds(target)
                window.revalidate()
            } catch (_: Exception) {
            }
        }
    } catch (_: Exception) {
        try {
            window.setBounds(target)
        } catch (_: Exception) {
        }
    }
}

/**
 * Maximize for undecorated frames.
 *
 * Windows / Wine: do **not** set Compose [WindowPlacement.Maximized] — it desyncs size
 * with the host WM (partial screen + console strip). Instead fill the monitor work area
 * with explicit bounds and keep placement Floating, tracking [workAreaMaximized].
 *
 * Linux: work-area bounds + MAXIMIZED_BOTH (WM-friendly for undecorated frames).
 */
internal fun maximizeWindow(window: AwtWindow, windowState: WindowState) {
    saveFloatingBounds(window)
    // Exit player/Compose fullscreen first — max on top of Fullscreen desyncs chrome.
    if (windowState.placement == WindowPlacement.Fullscreen) {
        windowState.placement = WindowPlacement.Floating
    }
    windowState.isMinimized = false
    val frame = window.asFrame()
    val area = workAreaBounds()
    try {
        if (frame != null) {
            // Un-iconify if needed
            if ((frame.extendedState and Frame.ICONIFIED) != 0) {
                frame.extendedState = frame.extendedState and Frame.ICONIFIED.inv()
            }
        }

        if (isWindowsOs()) {
            // Work-area maximize only. Avoid MAXIMIZED_BOTH + Compose Maximized (Wine/DWM).
            workAreaMaximized = true
            windowState.placement = WindowPlacement.Floating
            EventQueue.invokeLater {
                try {
                    frame?.extendedState = Frame.NORMAL
                    window.setBounds(area)
                    window.revalidate()
                    // Second pass: some hosts apply wrong size on first setBounds
                    EventQueue.invokeLater {
                        try {
                            window.setBounds(area)
                        } catch (_: Exception) {
                        }
                    }
                } catch (_: Exception) {
                }
            }
        } else {
            workAreaMaximized = true
            try {
                frame?.extendedState = Frame.MAXIMIZED_BOTH
            } catch (_: Exception) {
            }
            try {
                window.setBounds(area)
            } catch (_: Exception) {
            }
            // Keep Floating so Compose doesn't re-apply a second "maximized" size.
            windowState.placement = WindowPlacement.Floating
        }
    } catch (_: Exception) {
        try {
            window.setBounds(area)
            workAreaMaximized = true
            windowState.placement = WindowPlacement.Floating
        } catch (_: Exception) {
        }
    }
}

internal fun minimizeWindow(window: AwtWindow, windowState: WindowState) {
    windowState.isMinimized = true
    val frame = window.asFrame() ?: return
    try {
        EventQueue.invokeLater {
            try {
                // Preserve maximized bit so restore-from-taskbar returns maximized.
                val state = frame.extendedState
                frame.extendedState = state or Frame.ICONIFIED
                // Windows undecorated: also use legacy setState as fallback.
                if (isWindowsOs()) {
                    try {
                        @Suppress("DEPRECATION")
                        frame.state = Frame.ICONIFIED
                    } catch (_: Exception) {
                    }
                }
            } catch (_: Exception) {
                windowState.isMinimized = true
            }
        }
    } catch (_: Exception) {
        windowState.isMinimized = true
    }
}

internal fun toggleMaximizeWindow(window: AwtWindow, windowState: WindowState) {
    if (isWindowMaximized(window, windowState)) {
        restoreFloatingWindow(window, windowState)
    } else {
        maximizeWindow(window, windowState)
    }
}

@Composable
actual fun DraggableWindowArea(
    modifier: Modifier,
    content: @Composable () -> Unit
) {
    val window = LocalWindowScope.current.window
    val windowState = LocalWindowState.current
    var dragStartPoint by remember { mutableStateOf<Point?>(null) }

    Box(
        modifier.pointerInput(Unit) {
            detectDragGestures(
                onDragStart = { _ ->
                    // If still "maximized" in state but user starts dragging, snap out of
                    // maximize first so free-move matches actual window mode.
                    if (isWindowMaximized(window, windowState)) {
                        val mouse = java.awt.MouseInfo.getPointerInfo()?.location
                        restoreFloatingWindow(window, windowState)
                        // Place window so the cursor stays near the title strip.
                        if (mouse != null) {
                            try {
                                val w = window.width.coerceAtLeast(400)
                                val x = (mouse.x - w / 2).coerceAtLeast(0)
                                val y = (mouse.y - 20).coerceAtLeast(0)
                                window.setLocation(x, y)
                            } catch (_: Exception) {
                            }
                        }
                    } else {
                        saveFloatingBounds(window)
                    }
                    dragStartPoint = java.awt.MouseInfo.getPointerInfo()?.location
                },
                onDrag = { change, _ ->
                    val currentPoint = java.awt.MouseInfo.getPointerInfo()?.location ?: return@detectDragGestures
                    dragStartPoint?.let { start ->
                        val dx = currentPoint.x - start.x
                        val dy = currentPoint.y - start.y
                        if (dx != 0 || dy != 0) {
                            // Never move while truly maximized — state should already be floating.
                            if (!isWindowMaximized(window, windowState)) {
                                window.setLocation(window.x + dx, window.y + dy)
                                dragStartPoint = currentPoint
                            }
                        }
                    }
                    change.consume()
                },
                onDragEnd = {
                    dragStartPoint = null
                    if (!isWindowMaximized(window, windowState)) {
                        saveFloatingBounds(window)
                    }
                },
                onDragCancel = {
                    dragStartPoint = null
                },
            )
        }
    ) {
        content()
    }
}

/**
 * Custom window chrome for undecorated desktop windows.
 *
 * Always draws a dark pill behind the icons so − □ × remain visible on black
 * empty states, hero banners, and light artwork.
 */
@Composable
actual fun WindowManagementButtons(
    onClose: () -> Unit,
    modifier: Modifier
) {
    val windowState = LocalWindowState.current
    val window = LocalWindowScope.current.window
    val iconTint = Color.White.copy(alpha = 0.92f)
    // Force recomposition after chrome actions (AWT state alone won't).
    var chromeEpoch by remember { mutableStateOf(0) }
    val maximized = remember(chromeEpoch, windowState.placement, windowState.isMinimized) {
        isWindowMaximized(window, windowState)
    }

    // Compact chrome — large 34dp buttons looked oversized next to page UI.
    Row(
        modifier = modifier
            .zIndex(10f)
            .padding(6.dp)
            .height(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xE6111111))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
            .padding(horizontal = 1.dp),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Minimize → taskbar only (never used for un-maximize).
        IconButton(
            onClick = {
                minimizeWindow(window, windowState)
                chromeEpoch++
            },
            modifier = Modifier.size(26.dp)
        ) {
            Icon(
                Icons.Default.Remove,
                contentDescription = "Minimize",
                tint = iconTint,
                modifier = Modifier.size(14.dp)
            )
        }

        // Maximize / Restore — use AWT + Compose so □ never "minimizes".
        IconButton(
            onClick = {
                // Leaving iconified first if needed.
                if (windowState.isMinimized) {
                    windowState.isMinimized = false
                    try {
                        window.asFrame()?.let { frame ->
                            frame.extendedState = frame.extendedState and Frame.ICONIFIED.inv()
                        }
                    } catch (_: Exception) {
                    }
                }
                toggleMaximizeWindow(window, windowState)
                chromeEpoch++
            },
            modifier = Modifier.size(26.dp)
        ) {
            Icon(
                // Overlapping squares = restore; single square = maximize.
                imageVector = if (maximized) Icons.Default.FilterNone else Icons.Default.CropSquare,
                contentDescription = if (maximized) "Restore" else "Maximize",
                tint = iconTint,
                modifier = Modifier.size(if (maximized) 12.dp else 13.dp)
            )
        }

        // Close
        IconButton(
            onClick = onClose,
            modifier = Modifier.size(26.dp)
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Close",
                tint = iconTint,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
