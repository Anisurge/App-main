package com.r3ap3redit.anisurgex.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Platform-specific Cast button.
 * Android: renders MediaRouteButton to Chromecast devices.
 * Desktop/iOS: no-op composable (returns nothing).
 */
@Composable
expect fun CastButton(modifier: Modifier = Modifier)