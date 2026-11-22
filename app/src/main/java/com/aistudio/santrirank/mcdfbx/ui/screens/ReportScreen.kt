package com.aistudio.santrirank.mcdfbx.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.santrirank.mcdfbx.R
import com.aistudio.santrirank.mcdfbx.model.*
import com.aistudio.santrirank.mcdfbx.ui.SantriRankViewModel
import com.aistudio.santrirank.mcdfbx.ui.theme.*
import com.aistudio.santrirank.mcdfbx.ui.theme.CampeaoColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    onLogout: () -> Unit,
    viewModel: SantriRankViewModel
) {
    val colaboradores by viewModel.colaboradores.collectAsStateWithLifecycle()
    val pesos by viewModel.weights.collectAsStateWithLifecycle()
    val workspace by viewModel.workspace.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val isAdmin = currentRole == UsuarioRole.ADMIN

    val contextoLocal = LocalContext.current

    Box(
        modifier = Modifier.fillMaxSize().background(CampeaoColors.surface)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text(text = stringResource(R.string.nav_report), style = MaterialTheme.typography.titleLarge, color = CampeaoColors.ink) },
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
                    text = stringResource(R.string.nav_report),
                    style = MaterialTheme.typography.titleLarge,
                    color = CampeaoColors.ink
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (!isAdmin) {
                    Text(
                        text = "Acesso restrito ao ADM",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CampeaoColors.error
                    )
                } else {
                    // ============================================================
                    // FEATURE 1: PESOS DE PONTUAÇÃO EDITÁVEIS (ADM)
                    // ============================================================
                    Text(
                        text = "Pesos de Pontuação",
                        style = MaterialTheme.typography.titleMedium,
                        color = CampeaoColors.ink
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Base: ${pesos.ptsNota} pts | Item: ${pesos.ptsItemSku} pts | Unidade: ${pesos.ptsUnidade} pts | m³: ${pesos.ptsM3} pts",
                        style = MaterialTheme.typography.bodySmall,
                        color = CampeaoColors.muted
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // ============================================================
                    // FEATURE 2: ESTORNO DE NOTA (ADM)
                    // ============================================================
                    Text(
                        text = "Estorno de Nota",
                        style = MaterialTheme.typography.titleMedium,
                        color = CampeaoColors.ink
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { },
                        enabled = false,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Estornar Última Nota (simulado)")
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // ============================================================
                    // FEATURE 3: BACKUP LOCAL CRIPTOGRAFADO (ADM)
                    // ============================================================
                    Text(
                        text = "Backup / Restauração",
                        style = MaterialTheme.typography.titleMedium,
                        color = CampeaoColors.ink
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val arquivo = viewModel.backupDatabase()
                            if (arquivo != null) {
                                viewModel.setError("Backup salvo em: ${arquivo.absolutePath}")
                            } else {
                                viewModel.setError("Falha ao criar backup")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Criar Backup Criptografado")
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    // ============================================================
                    // FEATURE 4: TROCA OBRIGATÓRIA DE SENHA (PRIMEIRO ACESSO)
                    // ============================================================
                    Text(
                        text = "Primeiro Acesso",
                        style = MaterialTheme.typography.titleMedium,
                        color = CampeaoColors.ink
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Gerenciada automaticamente no fluxo de login",
                        style = MaterialTheme.typography.bodySmall,
                        color = CampeaoColors.muted
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }

                // Lista de colaboradores
                Text(
                    text = "Colaboradores",
                    style = MaterialTheme.typography.titleMedium,
                    color = CampeaoColors.ink
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(items = colaboradores, key = { it.id.toString() }) { c ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .background(CampeaoColors.card, AbsoluteRoundedCornerShape(8.dp))
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(12.dp)) {
                                Text(text = c.nome, style = MaterialTheme.typography.bodyMedium, color = CampeaoColors.ink)
                                Text(text = "${c.cargo} • ${c.setor}", style = MaterialTheme.typography.bodySmall, color = CampeaoColors.muted)
                                Text(text = "Pontos: ${c.pontosAjusteAdm}", style = MaterialTheme.typography.bodySmall, color = CampeaoColors.muted)
                            }
                        }
                    }
                }

                if (loading) {
                    Spacer(modifier = Modifier.height(16.dp))
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                }
                if (error != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = error.toString(),
                        style = MaterialTheme.typography.bodySmall,
                        color = CampeaoColors.error
                    )
                }
            }
        }
    }
}
