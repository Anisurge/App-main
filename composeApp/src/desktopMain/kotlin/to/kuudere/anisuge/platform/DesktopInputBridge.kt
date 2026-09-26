package com.r3ap3redit.anisurgex.platform

import java.awt.event.MouseEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

/**
 * AWT-level input bridge for the ComposeWindow. Compose does not consume
 * extended mouse buttons, so 8-button mice (back/forward thumbs) are invisible
 * to it — we listen at the AWT window level and publish navigation intents.
 *
 * Registered once from main.kt while the window exists; [events] is collected
 * by the app root (App.kt) to drive navigateUp / forward-stack.
 */
object DesktopInputBridge {
    private val _events = MutableSharedFlow<DesktopMouseNav>(extraBufferCapacity = 8)
    val events: SharedFlow<DesktopMouseNav> = _events

    /** Wire the window's side buttons. Idempotent per window instance. */
    fun attach(window: java.awt.Window) {
        window.addMouseListener(object : java.awt.event.MouseAdapter() {
            override fun mouseReleased(e: MouseEvent) {
                // Extended buttons have no named constants — getButton() reports
                // 4 = back, 5 = forward on 8-button mice.
                when (e.button) {
                    4 -> _events.tryEmit(DesktopMouseNav.Back)
                    5 -> _events.tryEmit(DesktopMouseNav.Forward)
                }
            }
        })
    }
}
