package com.r3ap3redit.anisurgex.player

import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.cast.framework.CastContext
import com.google.android.material.cast.MediaRouteButton

@Composable
actual fun CastButton(modifier: Modifier) {
    val context = LocalContext.current
    val castOk = try {
        CastContext.getSharedInstance(context); true
    } catch (_: Exception) {
        false
    }
    if (!castOk) return

    AndroidView(
        factory = { ctx ->
            MediaRouteButton(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                )
            }
        },
        modifier = modifier,
    )
}