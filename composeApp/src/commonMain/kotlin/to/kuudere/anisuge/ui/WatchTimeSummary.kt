package com.r3ap3redit.anisurgex.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.r3ap3redit.anisurgex.data.models.ViewingInsightDay
import com.r3ap3redit.anisurgex.theme.AppColors
import top.yukonga.miuix.kmp.squircle.squircleBackground
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
fun WatchTimeSummary(
    totalSeconds: Double,
    todaySeconds: Double,
    lastDays: List<ViewingInsightDay>,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    totalLabel: String = "Total watch time",
    todayLabel: String = "Today",
    dailyLabel: String = "Daily watch hours",
    hoursSuffix: String = "h",
    ink: Color = AppColors.text,
    muted: Color = AppColors.textMuted,
    card: Color = AppColors.surface,
    bar: Color = AppColors.accent,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val stacked = compact || maxWidth < 520.dp
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (stacked) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    WatchTimeMetric(totalLabel, viewingHours(totalSeconds), hoursSuffix, ink, muted, card, Modifier.fillMaxWidth())
                    WatchTimeMetric(todayLabel, viewingHours(todaySeconds), hoursSuffix, ink, muted, card, Modifier.fillMaxWidth())
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    WatchTimeMetric(totalLabel, viewingHours(totalSeconds), hoursSuffix, ink, muted, card, Modifier.weight(1f))
                    WatchTimeMetric(todayLabel, viewingHours(todaySeconds), hoursSuffix, ink, muted, card, Modifier.weight(1f))
                }
            }
            Column(
                Modifier.fillMaxWidth()
                    .squircleBackground(color = card, cornerRadius = 20.dp)
                    .squircleClip(cornerRadius = 20.dp)
                    .padding(if (compact) 12.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(dailyLabel, Modifier.semantics { heading() }, color = ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                val maximum = lastDays.maxOfOrNull { it.watchSeconds }?.coerceAtLeast(1.0) ?: 1.0
                Row(
                    Modifier.fillMaxWidth().height(if (compact) 92.dp else 112.dp),
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    lastDays.forEach { day ->
                        val hours = viewingHours(day.watchSeconds)
                        Column(
                            Modifier.weight(1f).semantics {
                                contentDescription = "${day.date}: $hours $hoursSuffix"
                            },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.BottomCenter) {
                                Box(Modifier.fillMaxSize().squircleClip(cornerRadius = 8.dp).background(muted.copy(alpha = 0.16f)))
                                if (day.watchSeconds > 0.0) {
                                    Box(
                                        Modifier.fillMaxWidth()
                                            .fillMaxHeight((day.watchSeconds / maximum).toFloat().coerceIn(0.08f, 1f))
                                            .squircleClip(cornerRadius = 8.dp)
                                            .background(bar),
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(day.date.takeLast(2), color = muted, fontSize = 10.sp, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WatchTimeMetric(
    label: String,
    value: String,
    suffix: String,
    ink: Color,
    muted: Color,
    card: Color,
    modifier: Modifier,
) {
    Column(
        modifier
            .squircleBackground(color = card, cornerRadius = 20.dp)
            .squircleClip(cornerRadius = 20.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .semantics(mergeDescendants = true) { contentDescription = "$label $value $suffix" },
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text("$value $suffix", color = ink, fontSize = 26.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.6).sp)
        Text(label, color = muted, fontSize = 13.sp)
    }
}

internal fun viewingHours(seconds: Double): String {
    val safe = if (seconds.isFinite()) seconds.coerceAtLeast(0.0) else 0.0
    val tenths = kotlin.math.round(safe / 360.0).toInt()
    val whole = tenths / 10
    val frac = tenths % 10
    return if (frac == 0) whole.toString() else "$whole.$frac"
}
