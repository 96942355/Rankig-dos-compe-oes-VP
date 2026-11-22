package com.aistudio.santrirank.mcdfbx.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.aistudio.santrirank.mcdfbx.R

@Composable
fun SantriRankTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

private fun lightColorScheme() = androidx.compose.material3.lightColorScheme(
    primary = Color(0xFF166534),
    secondary = Color(0xFF15803D),
    background = Color(0xFFF7F8FA),
    surface = Color(0xFFF7F8FA),
    error = Color(0xFFB91C1C)
)

private fun darkColorScheme() = androidx.compose.material3.darkColorScheme(
    primary = Color(0xFF15803D),
    secondary = Color(0xFF166534),
    background = Color(0xFF111827),
    surface = Color(0xFF111827),
    error = Color(0xFFF87171)
)
