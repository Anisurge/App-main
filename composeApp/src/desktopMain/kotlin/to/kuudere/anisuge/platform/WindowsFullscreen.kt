package com.r3ap3redit.anisurgex.platform

import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import java.awt.Window

/**
 * Borderless fullscreen in a single resize. AWT's own fullscreen restores the wrong size when display
 * scaling is on, and loses the restore size of a maximized window.
 */
internal class WindowsFullscreen(private val window: Window) {
    private var savedStyle = 0
    private var savedPlacement: IntArray? = null

    fun enter() {
        if (savedPlacement != null || !window.isDisplayable) return
        val handle = Native.getComponentPointer(window)
        // WINDOWPLACEMENT and MONITORINFO are plain ints that start with their own size in bytes.
        val placement = IntArray(11).also { it[0] = 44 }
        val monitor = IntArray(10).also { it[0] = 40 }
        if (!user32.GetWindowPlacement(handle, placement)) return
        if (!user32.GetMonitorInfoW(user32.MonitorFromWindow(handle, MONITOR_NEAREST), monitor)) return
        savedStyle = user32.GetWindowLongW(handle, GWL_STYLE)
        savedPlacement = placement
        user32.SetWindowLongW(handle, GWL_STYLE, savedStyle and WS_OVERLAPPEDWINDOW.inv())
        val (_, left, top, right, bottom) = monitor
        user32.SetWindowPos(handle, null, left, top, right - left, bottom - top, SWP_NOOWNERZORDER or SWP_FRAMECHANGED)
    }

    fun exit() {
        val placement = savedPlacement ?: return
        savedPlacement = null
        if (!window.isDisplayable) return
        val handle = Native.getComponentPointer(window)
        user32.SetWindowLongW(handle, GWL_STYLE, savedStyle)
        user32.SetWindowPlacement(handle, placement)
        user32.SetWindowPos(handle, null, 0, 0, 0, 0, SWP_NOSIZE or SWP_NOMOVE or SWP_NOZORDER or SWP_NOOWNERZORDER or SWP_FRAMECHANGED)

        // AWT usually misses the resize back to maximized and keeps drawing at fullscreen size.
        val client = IntArray(4)
        val origin = IntArray(2)
        user32.GetClientRect(handle, client)
        user32.ClientToScreen(handle, origin)
        val sizeType = if (placement[SHOW_COMMAND] == SW_SHOWMAXIMIZED) SIZE_MAXIMIZED else SIZE_RESTORED
        user32.SendMessageW(handle, WM_MOVE, 0, packed(origin[0], origin[1]))
        user32.SendMessageW(handle, WM_SIZE, sizeType, packed(client[2], client[3]))
    }

    private fun packed(low: Int, high: Int): Long = (low.toLong() and 0xFFFF) or ((high.toLong() and 0xFFFF) shl 16)

    @Suppress("FunctionName")
    private interface User32 : Library {
        fun GetWindowPlacement(window: Pointer, placement: IntArray): Boolean
        fun SetWindowPlacement(window: Pointer, placement: IntArray): Boolean
        fun MonitorFromWindow(window: Pointer, flags: Int): Pointer
        fun GetMonitorInfoW(monitor: Pointer, info: IntArray): Boolean
        fun GetWindowLongW(window: Pointer, index: Int): Int
        fun SetWindowLongW(window: Pointer, index: Int, value: Int): Int
        fun SetWindowPos(window: Pointer, after: Pointer?, x: Int, y: Int, width: Int, height: Int, flags: Int): Boolean
        fun GetClientRect(window: Pointer, rect: IntArray): Boolean
        fun ClientToScreen(window: Pointer, point: IntArray): Boolean
        fun SendMessageW(window: Pointer, message: Int, wParam: Long, lParam: Long): Long
    }

    private companion object {
        val user32: User32 by lazy { Native.load("user32", User32::class.java) }
        const val MONITOR_NEAREST = 2
        const val GWL_STYLE = -16
        const val WS_OVERLAPPEDWINDOW = 0x00CF0000
        const val SHOW_COMMAND = 2
        const val SW_SHOWMAXIMIZED = 3
        const val WM_MOVE = 0x0003
        const val WM_SIZE = 0x0005
        const val SIZE_RESTORED = 0L
        const val SIZE_MAXIMIZED = 2L
        const val SWP_NOSIZE = 0x0001
        const val SWP_NOMOVE = 0x0002
        const val SWP_NOZORDER = 0x0004
        const val SWP_FRAMECHANGED = 0x0020
        const val SWP_NOOWNERZORDER = 0x0200
    }
}
