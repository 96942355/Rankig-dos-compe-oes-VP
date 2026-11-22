package com.aistudio.santrirank.mcdfbx.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.santrirank.mcdfbx.R
import com.aistudio.santrirank.mcdfbx.model.*
import com.aistudio.santrirank.mcdfbx.ui.SantriRankViewModel
import com.aistudio.santrirank.mcdfbx.ui.theme.*
import com.aistudio.santrirank.mcdfbx.ui.theme.CampeaoColors
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankingScreen(
    onLogout: () -> Unit,
    viewModel: SantriRankViewModel
) {
    val colaboradores by viewModel.colaboradores.collectAsStateWithLifecycle()
    val notas by viewModel.notas.collectAsStateWithLifecycle()
    val ranking = viewModel.calcularRanking()
    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val isAdmin = currentRole == UsuarioRole.ADMIN

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CampeaoColors.surface)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text(text = stringResource(R.string.ranking_title), style = MaterialTheme.typography.titleLarge, color = CampeaoColors.ink) },
                    actions = {
                        IconButton(onClick = onLogout) {
                            Icon(Icons.Filled.Close, contentDescription = "Sair", tint = CampeaoColors.muted)
                        }
                    }
                )
            }
        ) { padding ->
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                Text(
                    text = stringResource(R.string.ranking_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CampeaoColors.muted
                )
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Classificação Geral",
                    style = MaterialTheme.typography.titleMedium,
                    color = CampeaoColors.ink
                )
                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AbsoluteRoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CampeaoColors.card),
                    border = BorderStroke(1.dp, CampeaoColors.line)
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        items(items = ranking) { entry ->
                            RankingRow(
                                entry = entry,
                                onClick = { },
                                isAdmin = isAdmin
                            )
                            Divider(color = CampeaoColors.line, thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RankingRow(
    entry: RankingEntry,
    onClick: () -> Unit,
    isAdmin: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(CampeaoColors.line),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${entry.posicao}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = CampeaoColors.muted
            )
        }
        Spacer(modifier = Modifier.width(12.dp))

        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(CampeaoColors.greenDark.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = entry.avatarIniciais,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = CampeaoColors.greenDark
            )
        }
        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = entry.nome,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = CampeaoColors.ink
            )
            Text(
                text = "${entry.cargo} • ${entry.setor}",
                style = MaterialTheme.typography.bodySmall,
                color = CampeaoColors.muted
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${entry.pontos.toInt()} pts",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = CampeaoColors.ink
            )
            Text(
                text = "${entry.tier.name}",
                style = MaterialTheme.typography.bodySmall,
                color = when (entry.tier) {
                    TierColaborador.MESTRE -> CampeaoColors.gold
                    TierColaborador.OURO -> CampeaoColors.greenDark
                    TierColaborador.PRATA -> CampeaoColors.muted
                    TierColaborador.BRONZE -> CampeaoColors.bronze
                }
            )
        }
    }
}
