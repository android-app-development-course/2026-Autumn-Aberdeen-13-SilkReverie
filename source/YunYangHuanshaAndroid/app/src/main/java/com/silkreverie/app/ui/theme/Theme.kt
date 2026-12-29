package com.silkreverie.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Paper = Color(0xFFF5F2EF)
val Ink = Color(0xFF232323)
val InkDeep = Color(0xFF191715)
val InkMute = Color(0xFF746E66)
val InkSoft = Color(0xFF4A4540)
val Hairline = Color(0xFFD8D1C8)
val Cream = Color(0xFFF4ECD8)
val Cinnabar = Color(0xFFB0491F)
val SoftPaper = Color(0xFFEBE5DC)

private val SilkColors = lightColorScheme(
    primary = Ink,
    onPrimary = Cream,
    secondary = Cinnabar,
    onSecondary = Cream,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = SoftPaper,
    onSurfaceVariant = InkSoft,
    outline = Hairline
)

private val SilkTypography = Typography(
    displayLarge = TextStyle(fontFamily = FontFamily.Serif, fontSize = 46.sp, fontWeight = FontWeight.Medium, letterSpacing = 4.sp),
    headlineLarge = TextStyle(fontFamily = FontFamily.Serif, fontSize = 30.sp, fontWeight = FontWeight.Medium, letterSpacing = 2.sp),
    headlineMedium = TextStyle(fontFamily = FontFamily.Serif, fontSize = 24.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp),
    titleLarge = TextStyle(fontFamily = FontFamily.Serif, fontSize = 20.sp, fontWeight = FontWeight.Medium),
    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 16.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 14.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp),
    labelSmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 10.sp, letterSpacing = 2.sp)
)

@Composable
fun SilkReverieTheme(content: @Composable () -> Unit) {
    // 第二阶段只提供浅色米纸主题，确保品牌色和对比度一致。
    isSystemInDarkTheme()
    MaterialTheme(colorScheme = SilkColors, typography = SilkTypography, content = content)
}
