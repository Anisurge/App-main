package com.r3ap3redit.anisurgex.platform

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

/**
 * When true, [DesktopFixedWindowChrome] is already drawn at the app root.
 * Per-screen non-flat [WindowManagementButtons] no-op so −□× are not duplicated
 * inside scrollable headers.
 */
val LocalDesktopFixedChromeActive = compositionLocalOf { false }

/**
 * Global top-end window chrome that stays fixed above all page content.
 * Use once at the app root so − □ × never scroll away or vanish when switching tabs.
 * No-op on mobile; hide on watch/player routes that draw their own flat chrome.
 */
@Composable
fun BoxScope.DesktopFixedWindowChrome(
    onClose: () -> Unit,
    visible: Boolean = true,
) {
    if (!isDesktopPlatform || !visible) return
    DraggableWindowArea(
        modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(top = 10.dp, end = 12.dp)
            .zIndex(2000f),
    ) {
        WindowManagementButtons(
            onClose = onClose,
            force = true,
        )
    }
}
