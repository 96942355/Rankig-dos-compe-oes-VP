package com.aistudio.santrirank.mcdfbx.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.material3.TextStyle
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight

// Tipografia limpa (Plus Jakarta Sans / Inter com fallback do sistema)
val Typography = androidx.compose.material3.Typography(
    titleLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827)),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF111827)),
    titleSmall = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF111827)),
    bodyLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Regular, color = Color(0xFF111827)),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Regular, color = Color(0xFF111827)),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Regular, color = Color(0xFF6B7280)),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF111827)),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF6B7280)),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Regular, color = Color(0xFF6B7280))
)
