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
import java.awt.Frame
import java.awt.GraphicsEnvironment
import java.awt.Point
import java.awt.Rectangle
import java.awt.Window as AwtWindow

val LocalWindowScope = staticCompositionLocalOf<WindowScope> {
    error("LocalWindowScope not provided")
}

/** Last floating (normal) bounds so restore after maximize is reliable on Linux. */
private var savedFloatingBounds: Rectangle? = null

private fun AwtWindow.asFrame(): Frame? = this as? Frame

/** True if the window is maximized via Compose placement *or* AWT extended state (Linux often desyncs these). */
internal fun isWindowMaximized(window: AwtWindow, windowState: WindowState): Boolean {
    if (windowState.placement == WindowPlacement.Maximized) return true
    if (windowState.placement == WindowPlacement.Fullscreen) return true
    val frame = window.asFrame() ?: return false
    return (frame.extendedState and Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH
}

internal fun saveFloatingBounds(window: AwtWindow) {
    if (window.width > 0 && window.height > 0) {
        savedFloatingBounds = Rectangle(window.x, window.y, window.width, window.height)
    }
}

/**
 * Restore to a normal floating window. Uses AWT + Compose state so Linux/Wayland
 * doesn't leave placement=Maximized while the frame is already free-floating.
 */
internal fun restoreFloatingWindow(window: AwtWindow, windowState: WindowState) {
    val frame = window.asFrame()
    val bounds = savedFloatingBounds
    try {
        if (frame != null) {
            frame.extendedState = Frame.NORMAL
        }
    } catch (_: Exception) {
    }
    // Prefer AWT pixel bounds — do not map raw pixels into Compose Dp (breaks HiDPI).
    windowState.placement = WindowPlacement.Floating
    windowState.isMinimized = false
    if (bounds != null && bounds.width > 200 && bounds.height > 150) {
        try {
            window.setBounds(bounds)
        } catch (_: Exception) {
        }
    }
}

/**
 * Maximize using AWT extended state (works for undecorated frames on Linux)
 * and keep Compose WindowState in sync.
 */
internal fun maximizeWindow(window: AwtWindow, windowState: WindowState) {
    saveFloatingBounds(window)
    val frame = window.asFrame()
    try {
        if (frame != null) {
            // Prefer screen-work-area maximize for undecorated windows (more reliable than
            // MAXIMIZED_BOTH alone on some Linux WMs).
            val ge = GraphicsEnvironment.getLocalGraphicsEnvironment()
            val screen = ge.defaultScreenDevice.defaultConfiguration.bounds
            val insets = try {
                java.awt.Toolkit.getDefaultToolkit().getScreenInsets(ge.defaultScreenDevice.defaultConfiguration)
            } catch (_: Exception) {
                java.awt.Insets(0, 0, 0, 0)
            }
            frame.extendedState = Frame.MAXIMIZED_BOTH
            // Some undecorated frames need an explicit bounds set after extendedState.
            try {
                frame.setBounds(
                    screen.x + insets.left,
                    screen.y + insets.top,
                    screen.width - insets.left - insets.right,
                    screen.height - insets.top - insets.bottom,
                )
            } catch (_: Exception) {
            }
        }
    } catch (_: Exception) {
    }
    windowState.placement = WindowPlacement.Maximized
    windowState.isMinimized = false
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
                    // maximize first so free-move matches actual window mode (Linux bug).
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
 * empty states, hero banners, and light artwork (Fedora/Linux screenshots showed
 * bare white icons vanishing into the background).
 */
@Composable
actual fun WindowManagementButtons(
    onClose: () -> Unit,
    modifier: Modifier
) {
    val windowState = LocalWindowState.current
    val window = LocalWindowScope.current.window
    val iconTint = Color.White.copy(alpha = 0.92f)
    val maximized = isWindowMaximized(window, windowState)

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
                try {
                    windowState.isMinimized = true
                    window.asFrame()?.let { frame ->
                        frame.extendedState = frame.extendedState or Frame.ICONIFIED
                    }
                } catch (_: Exception) {
                    windowState.isMinimized = true
                }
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
