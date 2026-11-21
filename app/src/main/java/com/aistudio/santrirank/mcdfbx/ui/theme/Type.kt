package com.aistudio.santrirank.mcdfbx.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.QrCodeScanner

object SantriDimensions {
    val ScreenPadding = 16.dp
    val CardPadding = 16.dp
    val SmallSpacing = 8.dp
    val MediumSpacing = 16.dp
    val LargeSpacing = 24.dp
    val XLSpacing = 32.dp
    
    val BorderRadiusSmall = 8.dp
    val BorderRadiusMedium = 12.dp
    val BorderRadiusLarge = 16.dp
    val BorderRadiusXL = 24.dp
    val BorderRadiusXXL = 32.dp
    
    val AvatarSizeSmall = 32.dp
    val AvatarSizeMedium = 40.dp
    val AvatarSizeLarge = 48.dp
    val AvatarSizeXL = 64.dp
    
    val IconSizeSmall = 16.dp
    val IconSizeMedium = 20.dp
    val IconSizeLarge = 24.dp
    val IconSizeXL = 32.dp
    
    val BottomNavHeight = 72.dp
    val TopBarHeight = 56.dp
}

object SantriColors {
    // Status colors
    val ApprovedBackground = Color(0xFFF0FDF4)
    val ApprovedText = Color(0xFF166534)
    val PendingBackground = Color(0xFFFFFBEB)
    val PendingText = Color(0xFFB45309)
    val ReversedBackground = Color(0xFFFEF2F2)
    val ReversedText = Color(0xFFDC2626)
    
    // Chart colors
    val ChartBlue = Color(0xFF60A5FA)
    val ChartRed = Color(0xFFDC2626)
    val ChartYellow = Color(0xFFFACC15)
    val ChartYellowDark = Color(0xFF854D0E)
    val ChartBlueDark = Color(0xFF1E40AF)
    
    // Tier colors
    val TierMestre = Color(0xFFCA8A04)
    val TierOuro = Color(0xFF15803D)
    val TierPrata = Color(0xFF6B7280)
    val TierBronze = Color(0xFFCA401C)
}

object SantriTextStyles {
    val TitleLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 22.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        letterSpacing = 0.sp
    )
    
    val TitleMedium = androidx.compose.ui.text.TextStyle(
        fontSize = 16.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
        letterSpacing = 0.01.sp
    )
    
    val TitleSmall = androidx.compose.ui.text.TextStyle(
        fontSize = 14.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        letterSpacing = 0.01.sp
    )
    
    val BodyLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 16.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
        letterSpacing = 0.01.sp
    )
    
    val BodyMedium = androidx.compose.ui.text.TextStyle(
        fontSize = 14.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
        letterSpacing = 0.02.sp
    )
    
    val BodySmall = androidx.compose.ui.text.TextStyle(
        fontSize = 12.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
        letterSpacing = 0.03.sp
    )
    
    val LabelLarge = androidx.compose.ui.text.TextStyle(
        fontSize = 14.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
        letterSpacing = 0.01.sp
    )
    
    val LabelMedium = androidx.compose.ui.text.TextStyle(
        fontSize = 12.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        letterSpacing = 0.02.sp
    )
    
    val LabelSmall = androidx.compose.ui.text.TextStyle(
        fontSize = 11.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        letterSpacing = 0.03.sp
    )
    
    val Caption = androidx.compose.ui.text.TextStyle(
        fontSize = 10.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Normal,
        letterSpacing = 0.04.sp
    )
}

enum class SantriTab(
    val labelRes: Int,
    val icon: ImageVector,
    val route: String
) {
    RANKING(0, Icons.Filled.EmojiEvents, "ranking"),
    ESCANEAR(0, Icons.Filled.QrCodeScanner, "scanner"),
    EQUIPE(0, Icons.Filled.Groups, "equipe"),
    RELATORIO(0, Icons.Filled.Assessment, "relatorio");
}

enum class RankingPeriod(val label: String, val factor: Double) {
    HOJE("Hoje", 0.22),
    SEMANA("Semana", 1.0),
    MES("Mês", 3.85);
}

enum class ReportWindow(val label: String) {
    SEMESTER("Jan–Jun"),
    QUARTER("Últ. 3M");
}

enum class ReportSector(val label: String, val key: String) {
    GERAL("Geral Madeireira", "geral"),
    PATIO("Pátio & Corte", "patio"),
    EXPEDICAO("Expedição", "expedicao"),
    BALCAO("Balcão Brasília", "balcao");
}