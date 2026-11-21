package com.aistudio.santrirank.mcdfbx.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.santrirank.mcdfbx.R
import com.aistudio.santrirank.mcdfbx.ui.SantriRankViewModel
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriColors
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriDimensions
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriRankTheme
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriTextStyles
import com.aistudio.santrirank.mcdfbx.ui.theme.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ProfileModal(
    viewModel: SantriRankViewModel,
    onDismiss: () -> Unit
) {
    val colaboradores = viewModel.colaboradoresFlow.collectAsStateWithLifecycle(emptyList())
    val ranking = viewModel.rankingFlow.collectAsStateWithLifecycle(emptyList())
    
    // Find the selected employee from ranking (we'd pass the ID in a real implementation)
    // For now, show the top ranked employee as example
    val topEmployee = ranking.value.firstOrNull()?.colaborador

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            shape = RoundedCornerShape(topStart = SantriDimensions.BorderRadiusXXL, topEnd = SantriDimensions.BorderRadiusXXL),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header with close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            topEmployee?.let { emp ->
                                Text(
                                    text = getInitials(emp.nome),
                                    style = SantriTextStyles.TitleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = SantriRankTheme.colorScheme.campeaoGreenDark
                                    )
                                )
                            }
                        }
                        Column {
                            topEmployee?.let { emp ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(text = emp.nome, style = SantriTextStyles.TitleMedium.copy(fontWeight = FontWeight.Bold))
                                    if (ranking.value.firstOrNull()?.colaborador?.id == emp.id) {
                                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = SantriRankTheme.colorScheme.campeaoAmber, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Text(text = "${emp.cargo} • #${ranking.value.firstOrNull()?.posicao ?: 1}", style = SantriTextStyles.LabelSmall.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant))
                            }
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fechar", tint = SantriRankTheme.colorScheme.onSurfaceVariant)
                    }
                }

                // Stats Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard(
                        label = stringResource(R.string.profile_points),
                        value = "${ranking.value.firstOrNull()?.totalPontos?.toInt()?.formatWithCommas() ?: "0"}",
                        color = SantriRankTheme.colorScheme.campeaoGreenDark,
                        backgroundColor = SantriRankTheme.colorScheme.campeaoGreenSoft,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = stringResource(R.string.profile_volume),
                        value = "${ranking.value.firstOrNull()?.totalVolumeM3?.formatDecimal() ?: "0"} m³",
                        color = SantriRankTheme.colorScheme.onSurface,
                        backgroundColor = SantriRankTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = stringResource(R.string.profile_notes),
                        value = "${ranking.value.firstOrNull()?.totalNotas ?: 0}",
                        color = SantriRankTheme.colorScheme.onSurface,
                        backgroundColor = SantriRankTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Progress Section
                topEmployee?.let { emp ->
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Nível ${emp.tier} • ${emp.setor}",
                                style = SantriTextStyles.LabelSmall.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant)
                            )
                            Text(
                                text = "${viewModel.calculateTierProgress(ranking.value.firstOrNull()?.totalPontos ?: 0.0)}%",
                                style = SantriTextStyles.LabelMedium.copy(fontWeight = FontWeight.Bold, color = SantriRankTheme.colorScheme.onSurface)
                            )
                        }
                        // Progress Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .background(SantriRankTheme.colorScheme.surfaceVariant)
                                .clip(RoundedCornerShape(SantriDimensions.BorderRadiusMedium))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(viewModel.calculateTierProgress(ranking.value.firstOrNull()?.totalPontos ?: 0.0) / 100f)
                                    .background(SantriRankTheme.colorScheme.campeaoGreen)
                                    .clip(RoundedCornerShape(SantriDimensions.BorderRadiusMedium))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(
    label: String,
    value: String,
    color: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(70.dp),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = backgroundColor,
            contentColor = color
        ),
        shape = RoundedCornerShape(SantriDimensions.BorderRadiusLarge)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = SantriTextStyles.LabelSmall.copy(color = color.copy(alpha = 0.7f)), textAlign = TextAlign.Center)
            Text(text = value, style = SantriTextStyles.TitleMedium.copy(fontWeight = FontWeight.Bold, color = color), textAlign = TextAlign.Center)
        }
    }
}

private fun getInitials(nome: String): String {
    val parts = nome.trim().split(" ").filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "CC"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0][0]}${parts.last()[0]}".uppercase()
    }
}

private fun Int.formatWithCommas(): String = java.text.NumberFormat.getNumberInstance(java.util.Locale.getDefault()).format(this)

private fun Double.formatDecimal(): String = java.text.NumberFormat.getNumberInstance(java.util.Locale.getDefault()).apply { maximumFractionDigits = 2 }.format(this)