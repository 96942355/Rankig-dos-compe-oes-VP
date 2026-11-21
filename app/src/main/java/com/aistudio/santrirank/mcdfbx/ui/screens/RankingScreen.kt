package com.aistudio.santrirank.mcdfbx.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.santrirank.mcdfbx.R
import com.aistudio.santrirank.mcdfbx.model.*
import com.aistudio.santrirank.mcdfbx.ui.SantriRankViewModel
import com.aistudio.santrirank.mcdfbx.ui.theme.*
import com.aistudio.santrirank.mcdfbx.ui.theme.CampeaoColors
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankingScreen(
    onLogout: () -> Unit,
    viewModel: SantriRankViewModel = hiltViewModel()
) {
    val colaboradores by viewModel.colaboradores.collectAsStateWithLifecycle()
    val notas by viewModel.notas.collectAsStateWithLifecycle()
    val pesos by viewModel.weights.collectAsStateWithLifecycle()
    val ranking = viewModel.calcularRanking()
    val isAdmin by viewModel.currentRole.collectAsStateWithLifecycle().map { it == UsuarioRole.ADMIN }

    var periodo by remember { mutableStateOf("Mês") }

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
                    colors = TopAppBarDefaults.smallTopAppBarColors(containerColor = CampeaoColors.transparent),
                    elevation = 0.dp,
                    actions = {
                        IconButton(onClick = onLogout) {
                            Icon(Icons.Default.Logout, contentDescription = "Sair", tint = CampeaoColors.muted)
                        }
                    }
                )
            }
        ) { padding ->
            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                // Subtítulo da unidade
                Text(
                    text = stringResource(R.string.ranking_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CampeaoColors.muted
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Seletor de período
                SegmentedButton(
                    selected = periodo,
                    onValueChange = { periodo = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SegmentedButtonOption(
                        value = stringResource(R.string.ranking_period_today),
                        label = { Text(stringResource(R.string.ranking_period_today)) }
                    )
                    SegmentedButtonOption(
                        value = stringResource(R.string.ranking_period_week),
                        label = { Text(stringResource(R.string.ranking_period_week)) }
                    )
                    SegmentedButtonOption(
                        value = stringResource(R.string.ranking_period_month),
                        label = { Text(stringResource(R.string.ranking_period_month)) }
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))

                // ============================================================
                // PÓDIO TOP 3
                // ============================================================
                Text(
                    text = "Top 3 — Pódio",
                    style = MaterialTheme.typography.titleMedium,
                    color = CampeaoColors.ink
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 3º lugar (bronze)
                    if (ranking.size >= 3) {
                        PodiumCard(
                            posicao = 3,
                            entry = ranking[2],
                            cor = CampeaoColors.bronze,
                            corSoft = CampeaoColors.bronzeSoft
                        )
                    }
                    // 2º lugar (verde suave)
                    if (ranking.size >= 2) {
                        PodiumCard(
                            posicao = 2,
                            entry = ranking[1],
                            cor = CampeaoColors.green,
                            corSoft = CampeaoColors.greenSoft
                        )
                    }
                    // 1º lugar (dourado + coroa)
                    if (ranking.size >= 1) {
                        PodiumCard(
                            posicao = 1,
                            entry = ranking[0],
                            cor = CampeaoColors.gold,
                            corSoft = CampeaoColors.goldSoft,
                            isLider = true
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))

                // ============================================================
                // TABELA DE LINHAS POR PERFIL
                // ============================================================
                Text(
                    text = "Classificação Geral",
                    style = MaterialTheme.typography.titleMedium,
                    color = CampeaoColors.ink
                )
                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedShape(12.dp),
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
                                onClick = { /* abre modal de detalhes */ },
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

/**
 * Card do pódio: posição, avatar com iniciais, nome, cargo, pontuação.
 * O 1º lugar recebe coroa acima do avatar e borda dourada.
 */
@Composable
private fun PodiumCard(
    posicao: Int,
    entry: RankingEntry,
    cor: Color,
    corSoft: Color,
    isLider: Boolean = false
) {
    Column(
        modifier = Modifier
            .size(140.dp, 200.dp)
            .background(corSoft)
            .border(
                BorderStroke(
                    if (isLider) 3.dp else 1.dp,
                    if (isLider) CampeaoColors.gold else cor
                ),
                RoundedShape(16.dp)
            )
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Coroa acima do avatar (apenas 1º lugar)
        if (isLider) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .align(Alignment.TopCenter)
                    .clip(CircleShape)
                    .background(CampeaoColors.gold),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Today, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        // Avatar com iniciais
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(cor)
                .align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = entry.avatarIniciais,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isLider) stringResource(R.string.ranking_leader) else "#$posicao",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
            color = if (isLider) CampeaoColors.gold else cor
        )
        Text(
            text = entry.nome,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = CampeaoColors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = entry.cargo,
            style = MaterialTheme.typography.bodySmall,
            color = CampeaoColors.muted
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${entry.pontos.toInt()} pts",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = CampeaoColors.greenDark
        )
    }
}

/**
 * Linha do ranking: posição, avatar, nome, cargo, pontuação.
 * Toque abre ModalBottomSheet com métricas completas.
 */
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
