package com.aistudio.santrirank.mcdfbx.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Campeão da Construção Color Palette
private val CampeaoGreen = Color(0xFF15803D)
private val CampeaoGreenDark = Color(0xFF166534)
private val CampeaoGreenSoft = Color(0xFFF0FDF4)
private val CampeaoAmber = Color(0xFFB45309)
private val CampeaoAmberLight = Color(0xFFD97706)
private val CampeaoAmberSoft = Color(0xFFFFFBEB)
private val CampeaoGold = Color(0xFFCA8A04)
private val CampeaoSurface = Color(0xFFF7F8FA)
private val CampeaoCard = Color(0xFFFFFFFF)
private val CampeaoLine = Color(0xFFE6E8EC)
private val CampeaoInk = Color(0xFF111827)
private val CampeaoMuted = Color(0xFF6B7280)
private val CampeaoSubtle = Color(0xFF9CA3AF)

private val LightColorScheme = lightColorScheme(
    primary = CampeaoGreenDark,
    onPrimary = Color.White,
    primaryContainer = CampeaoGreenSoft,
    onPrimaryContainer = CampeaoGreenDark,
    secondary = CampeaoAmber,
    onSecondary = Color.White,
    secondaryContainer = CampeaoAmberSoft,
    onSecondaryContainer = CampeaoAmber,
    tertiary = CampeaoGold,
    onTertiary = Color.White,
    surface = CampeaoCard,
    onSurface = CampeaoInk,
    surfaceVariant = CampeaoSurface,
    onSurfaceVariant = CampeaoMuted,
    outline = CampeaoLine,
    outlineVariant = CampeaoSubtle,
    background = CampeaoSurface,
    onBackground = CampeaoInk,
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEF2F2),
    onErrorContainer = Color(0xFFDC2626)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF4ADE80),
    onPrimary = Color(0xFF052E16),
    primaryContainer = Color(0xFF14532D),
    onPrimaryContainer = Color(0xFFD9FDD3),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF451A03),
    secondaryContainer = Color(0xFF78350F),
    onSecondaryContainer = Color(0xFFFFF3D4),
    tertiary = Color(0xFFFDE047),
    onTertiary = Color(0xFF422006),
    surface = Color(0xFF1F2937),
    onSurface = Color(0xFFF9FAFB),
    surfaceVariant = Color(0xFF374151),
    onSurfaceVariant = Color(0xFFD1D5DB),
    outline = Color(0xFF4B5563),
    outlineVariant = Color(0xFF6B7280),
    background = Color(0xFF111827),
    onBackground = Color(0xFFF9FAFB),
    error = Color(0xFFF87171),
    onError = Color(0xFF7F1D1D),
    errorContainer = Color(0xFF991B1B),
    onErrorContainer = Color(0xFFFECACA)
)

@Composable
fun SantriRankTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}

// Custom Typography using system fonts (Plus Jakarta Sans / Inter equivalent)
val Typography = androidx.compose.material3.Typography(
    displayLarge = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        fontSize = 32.sp,
        letterSpacing = 0.sp
    ),
    displayMedium = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        fontSize = 28.sp,
        letterSpacing = 0.sp
    ),
    displaySmall = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = 0.sp
    ),
    headlineLarge = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        fontSize = 22.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
        fontSize = 18.sp,
        letterSpacing = 0.01.sp
    ),
    headlineSmall = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
        fontSize = 16.sp,
        letterSpacing = 0.01.sp
    ),
    titleLarge = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        fontSize = 14.sp,
        letterSpacing = 0.01.sp
    ),
    titleMedium = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.02.sp
    ),
    titleSmall = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 0.03.sp
    ),
    bodyLarge = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
        fontSize = 16.sp,
        letterSpacing = 0.01.sp
    ),
    bodyMedium = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
        fontSize = 14.sp,
        letterSpacing = 0.02.sp
    ),
    bodySmall = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
        fontSize = 12.sp,
        letterSpacing = 0.03.sp
    ),
    labelLarge = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
        fontSize = 14.sp,
        letterSpacing = 0.01.sp
    ),
    labelMedium = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.02.sp
    ),
    labelSmall = androidx.compose.material3.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 0.03.sp
    )
)

// Custom Shapes
val Shapes = androidx.compose.material3.Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(32.dp)
)

// Extension properties for easy access to custom colors
val androidx.compose.material3.ColorScheme.campeaoGreen: Color
    get() = CampeaoGreen

val androidx.compose.material3.ColorScheme.campeaoGreenDark: Color
    get() = CampeaoGreenDark

val androidx.compose.material3.ColorScheme.campeaoGreenSoft: Color
    get() = CampeaoGreenSoft

val androidx.compose.material3.ColorScheme.campeaoAmber: Color
    get() = CampeaoAmber

val androidx.compose.material3.ColorScheme.campeaoAmberSoft: Color
    get() = CampeaoAmberSoft

val androidx.compose.material3.ColorScheme.campeaoGold: Color
    get() = CampeaoGold

val androidx.compose.material3.ColorScheme.campeaoSurface: Color
    get() = CampeaoSurface

val androidx.compose.material3.ColorScheme.campeaoLine: Color
    get() = CampeaoLine

val androidx.compose.material3.ColorScheme.campeaoMuted: Color
    get() = CampeaoMuted

val androidx.compose.material3.ColorScheme.campeaoSubtle: Color
    get() = CampeaoSubtle

// Podium colors
val androidx.compose.material3.ColorScheme.podiumGoldStart: Color
    get() = Color(0xFFFFFDF7)

val androidx.compose.material3.ColorScheme.podiumGoldEnd: Color
    get() = Color(0xFFFFFBEB)

val androidx.compose.material3.ColorScheme.podiumGoldBorder: Color
    get() = Color(0xFFFDE68A)

val androidx.compose.material3.ColorScheme.podiumCrownStart: Color
    get() = Color(0xFFF9FEFB)

val androidx.compose.material3.ColorScheme.podiumCrownEnd: Color
    get() = Color(0xFFF0FDF4)

val androidx.compose.material3.ColorScheme.podiumCrownBorder: Color
    get() = Color(0xFFBBF7D0)

val androidx.compose.material3.ColorScheme.podiumBronzeStart: Color
    get() = Color(0xFFFFFDFB)

val androidx.compose.material3.ColorScheme.podiumBronzeEnd: Color
    get() = Color(0xFFFFF7ED)

val androidx.compose.material3.ColorScheme.podiumBronzeBorder: Color
    get() = Color(0xFFFED7AA)