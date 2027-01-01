package com.r3ap3redit.anisurgex.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import anisurge.composeapp.generated.resources.Res
import anisurge.composeapp.generated.resources.PlusJakartaSans_Variable
import org.jetbrains.compose.resources.Font

/** Typography used by the Mizuki player prototype. The bundled variable font keeps
 * mobile and desktop metrics identical and works without a network font request. */
@Composable
fun PlusJakartaSansFamily() = FontFamily(
    Font(Res.font.PlusJakartaSans_Variable, FontWeight.Normal),
    Font(Res.font.PlusJakartaSans_Variable, FontWeight.Medium),
    Font(Res.font.PlusJakartaSans_Variable, FontWeight.SemiBold),
    Font(Res.font.PlusJakartaSans_Variable, FontWeight.Bold),
    Font(Res.font.PlusJakartaSans_Variable, FontWeight.ExtraBold),
)

@Composable
fun MizukiPlayerTypography(): Typography {
    val jakarta = PlusJakartaSansFamily()
    return Typography(
        displayLarge = TextStyle(fontFamily = jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 48.sp, lineHeight = 52.sp, letterSpacing = (-1.4).sp),
        displayMedium = TextStyle(fontFamily = jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 36.sp, lineHeight = 42.sp, letterSpacing = (-1.0).sp),
        displaySmall = TextStyle(fontFamily = jakarta, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.7).sp),
        headlineLarge = TextStyle(fontFamily = jakarta, fontWeight = FontWeight.ExtraBold, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.9).sp),
        headlineMedium = TextStyle(fontFamily = jakarta, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = (-0.6).sp),
        headlineSmall = TextStyle(fontFamily = jakarta, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp, letterSpacing = (-0.4).sp),
        titleLarge = TextStyle(fontFamily = jakarta, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp, letterSpacing = (-0.4).sp),
        titleMedium = TextStyle(fontFamily = jakarta, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp, letterSpacing = (-0.2).sp),
        titleSmall = TextStyle(fontFamily = jakarta, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = (-0.1).sp),
        bodyLarge = TextStyle(fontFamily = jakarta, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
        bodyMedium = TextStyle(fontFamily = jakarta, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp),
        bodySmall = TextStyle(fontFamily = jakarta, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp),
        labelLarge = TextStyle(fontFamily = jakarta, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = (-0.1).sp),
        labelMedium = TextStyle(fontFamily = jakarta, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 17.sp),
        labelSmall = TextStyle(fontFamily = jakarta, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp),
    )
}
