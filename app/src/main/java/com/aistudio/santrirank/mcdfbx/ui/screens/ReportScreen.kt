package com.aistudio.santrirank.mcdfbx.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.DrawScope
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawWithContent
import androidx.compose.ui.graphics.toBrush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.santrirank.mcdfbx.R
import com.aistudio.santrirank.mcdfbx.model.*
import com.aistudio.santrirank.mcdfbx.ui.SantriRankViewModel
import com.aistudio.santrirank.mcdfbx.ui.theme.*
import com.aistudio.santrirank.mcdfbx.ui.theme.CampeaoColors
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    onLogout: () -> Unit,
    viewModel: SantriRankViewModel = hiltViewModel()
) {
    val isAdmin by viewModel.currentRole.collectAsStateWithLifecycle().map { it == UsuarioRole.ADMIN }
    val colaboradores by viewModel.colaboradores.collectAsStateWithLifecycle()
    val notas by viewModel.notas.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val workspace by viewModel.workspace.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()

    if (!isAdmin) {
        ReportAcessoRestrito()
        return
    }

    var janela by remember { mutableStateOf("Últ. 3M") }
    var setorFiltro by remember { mutableStateOf("Geral Madeireira") }
    var mostrarExportar by remember { mutableStateOf(false) }
    var exportarErro by remember { mutableStateOf<String?>(null) }
    var pesosEditando by remember { mutableStateOf<ScoringWeights?>(null) }
    var mostrarBackup by remember { mutableStateOf(false) }
    var backupResultado by remember { mutableStateOf<String?>(null) }

    val setores = listOf("Geral Madeireira", "Pátio & Corte", "Expedição", "Balcão Brasília")
    val janelas = listOf("Jan–Jun", "Últ. 3M")

    // KPIs
    val totalPontos = notas.sumOf { it.pontuacaoTotal }
    val totalVolume = notas.sumOf { it.volumeM3 }
    val notasAprovadas = notas.count { it.statusAuditoria == StatusAuditoria.APROVADO.name }
    val precisaoOcr = if (notas.isNotEmpty()) (notasAprovadas.toDouble() / notas.size * 100).roundToInt() else 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CampeaoColors.surface)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text(text = stringResource(R.string.report_title), style = MaterialTheme.typography.titleLarge, color = CampeaoColors.ink) },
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
                Text(
                    text = stringResource(R.string.report_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CampeaoColors.muted
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Seletores de janela e setor
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DropdownMenu(
                        expanded = false,
                        onDismissRequest = { },
                        modifier = Modifier.width(140.dp)
                    ) {
                        janelas.forEach { j ->
                            DropdownMenuItem(
                                text = { Text(text = j) },
                                onClick = { janela = j }
                            )
                        }
                    }
                    Text(text = "Janela: $janela", style = MaterialTheme.typography.labelSmall, color = CampeaoColors.muted)

                    DropdownMenu(
                        expanded = false,
                        onDismissRequest = { },
                        modifier = Modifier.width(160.dp)
                    ) {
                        setores.forEach { s ->
                            DropdownMenuItem(
                                text = { Text(text = s) },
                                onClick = { setorFiltro = s }
                            )
                        }
                    }
                    Text(text = "Setor: $setorFiltro", style = MaterialTheme.typography.labelSmall, color = CampeaoColors.muted)
                }
                Spacer(modifier = Modifier.height(16.dp))

                // 3 KPIs compactos
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    KpiCard(
                        titulo = stringResource(R.string.report_kpi_points_audited),
                        valor = totalPontos.toInt().toString(),
                        cor = CampeaoColors.greenDark
                    )
                    KpiCard(
                        titulo = stringResource(R.string.report_kpi_volume_stock),
                        valor = "${totalVolume.toInt()} m³",
                        cor = CampeaoColors.amber
                    )
                    KpiCard(
                        titulo = stringResource(R.string.report_kpi_ocr_precision),
                        valor = "$precisaoOcr%",
                        cor = CampeaoColors.gold
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))

                // Gráfico comparativo multi-série (Canvas)
                Text(
                    text = "Desempenho por Mês",
                    style = MaterialTheme.typography.titleMedium,
                    color = CampeaoColors.ink
                )
                Spacer(modifier = Modifier.height(12.dp))
                MultiSeriesChart(
                    pontos = totalPontos,
                    volume = totalVolume,
                    entregas = notas.size
                )
                Spacer(modifier = Modifier.height(20.dp))

                // Controle de meta semanal
                Text(
                    text = stringResource(R.string.report_meta_weekly),
                    style = MaterialTheme.typography.titleMedium,
                    color = CampeaoColors.ink
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Meta atual: ${workspace.metaSemanalUnidade.toInt()} pts",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CampeaoColors.ink
                    )
                    Row {
                        IconButton(
                            onClick = { viewModel.alterarMetaSemanal(workspace.metaSemanalUnidade - 50) },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = CampeaoColors.transparent)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = null, tint = CampeaoColors.ink)
                        }
                        IconButton(
                            onClick = { viewModel.alterarMetaSemanal(workspace.metaSemanalUnidade + 50) },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = CampeaoColors.transparent)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = CampeaoColors.ink)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))

                // Pesos de Pontuação editáveis (ADM)
                Text(
                    text = "Pesos de Pontuação",
                    style = MaterialTheme.typography.titleMedium,
                    color = CampeaoColors.ink
                )
                Spacer(modifier = Modifier.height(8.dp))
                val pesosAtuais by viewModel.weights.collectAsStateWithLifecycle()
                var wNota by remember { mutableStateOf(pesosAtuais.ptsNota.toString()) }
                var wItem by remember { mutableStateOf(pesosAtuais.ptsItemSku.toString()) }
                var wUnidade by remember { mutableStateOf(pesosAtuais.ptsUnidade.toString()) }
                var wM3 by remember { mutableStateOf(pesosAtuais.ptsM3.toString()) }
                var wM2 by remember { mutableStateOf(pesosAtuais.ptsM2.toString()) }
                var wMl by remember { mutableStateOf(pesosAtuais.ptsMl.toString()) }
                var wSaco by remember { mutableStateOf(pesosAtuais.ptsSaco.toString()) }
                var wBonusMix by remember { mutableStateOf(pesosAtuais.bonusMixItens.toString()) }
                var wBonusCarga by remember { mutableStateOf(pesosAtuais.bonusCargaM3.toString()) }
                var wPenalidade by remember { mutableStateOf(pesosAtuais.penalidadeErro.toString()) }

                LaunchedEffect(pesosAtuais) {
                    wNota = pesosAtuais.ptsNota.toString()
                    wItem = pesosAtuais.ptsItemSku.toString()
                    wUnidade = pesosAtuais.ptsUnidade.toString()
                    wM3 = pesosAtuais.ptsM3.toString()
                    wM2 = pesosAtuais.ptsM2.toString()
                    wMl = pesosAtuais.ptsMl.toString()
                    wSaco = pesosAtuais.ptsSaco.toString()
                    wBonusMix = pesosAtuais.bonusMixItens.toString()
                    wBonusCarga = pesosAtuais.bonusCargaM3.toString()
                    wPenalidade = pesosAtuais.penalidadeErro.toString()
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CampeaoColors.card),
                    border = BorderStroke(1.dp, CampeaoColors.line)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Ajuste quanto vale cada item de uma nota Santri. Alterações valem imediatamente para o ranking.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CampeaoColors.muted
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Pts por Nota", style = MaterialTheme.typography.labelSmall, color = CampeaoColors.muted)
                                OutlinedTextField(
                                    value = wNota,
                                    onValueChange = { wNota = it },
                                    singleLine = true,
                                    modifier = Modifier.width(80.dp),
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.foundation.text.KeyboardType.Number),
                                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedIndicatorColor = CampeaoColors.greenDark, unfocusedIndicatorColor = CampeaoColors.line)
                                )
                            }
                            Column {
                                Text("Pts Item/SKU", style = MaterialTheme.typography.labelSmall, color = CampeaoColors.muted)
                                OutlinedTextField(
                                    value = wItem,
                                    onValueChange = { wItem = it },
                                    singleLine = true,
                                    modifier = Modifier.width(80.dp),
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.foundation.text.KeyboardType.Number),
                                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedIndicatorColor = CampeaoColors.greenDark, unfocusedIndicatorColor = CampeaoColors.line)
                                )
                            }
                            Column {
                                Text("Pts Unidade", style = MaterialTheme.typography.labelSmall, color = CampeaoColors.muted)
                                OutlinedTextField(
                                    value = wUnidade,
                                    onValueChange = { wUnidade = it },
                                    singleLine = true,
                                    modifier = Modifier.width(80.dp),
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.foundation.text.KeyboardType.Number),
                                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedIndicatorColor = CampeaoColors.greenDark, unfocusedIndicatorColor = CampeaoColors.line)
                                )
                            }
                            Column {
                                Text("Pts m³", style = MaterialTheme.typography.labelSmall, color = CampeaoColors.muted)
                                OutlinedTextField(
                                    value = wM3,
                                    onValueChange = { wM3 = it },
                                    singleLine = true,
                                    modifier = Modifier.width(80.dp),
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.foundation.text.KeyboardType.Number),
                                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedIndicatorColor = CampeaoColors.greenDark, unfocusedIndicatorColor = CampeaoColors.line)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Pts m²", style = MaterialTheme.typography.labelSmall, color = CampeaoColors.muted)
                                OutlinedTextField(
                                    value = wM2,
                                    onValueChange = { wM2 = it },
                                    singleLine = true,
                                    modifier = Modifier.width(80.dp),
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.foundation.text.KeyboardType.Number),
                                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedIndicatorColor = CampeaoColors.greenDark, unfocusedIndicatorColor = CampeaoColors.line)
                                )
                            }
                            Column {
                                Text("Pts m linear", style = MaterialTheme.typography.labelSmall, color = CampeaoColors.muted)
                                OutlinedTextField(
                                    value = wMl,
                                    onValueChange = { wMl = it },
                                    singleLine = true,
                                    modifier = Modifier.width(80.dp),
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.foundation.text.KeyboardType.Number),
                                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedIndicatorColor = CampeaoColors.greenDark, unfocusedIndicatorColor = CampeaoColors.line)
                                )
                            }
                            Column {
                                "Pts Saco"
                            }
                            Column {
                                OutlinedTextField(
                                    value = wSaco,
                                    onValueChange = { wSaco = it },
                                    singleLine = true,
                                    modifier = Modifier.width(80.dp),
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.foundation.text.KeyboardType.Number),
                                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedIndicatorColor = CampeaoColors.greenDark, unfocusedIndicatorColor = CampeaoColors.line)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Bônus Mix (≥10 itens)", style = MaterialTheme.typography.labelSmall, color = CampeaoColors.muted)
                                OutlinedTextField(
                                    value = wBonusMix,
                                    onValueChange = { wBonusMix = it },
                                    singleLine = true,
                                    modifier = Modifier.width(100.dp),
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.foundation.text.KeyboardType.Number),
                                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedIndicatorColor = CampeaoColors.greenDark, unfocusedIndicatorColor = CampeaoColors.line)
                                )
                            }
                            Column {
                                Text("Bônus Carga (≥2 m³)", style = MaterialTheme.typography.labelSmall, color = CampeaoColors.muted)
                                OutlinedTextField(
                                    value = wBonusCarga,
                                    onValueChange = { wBonusCarga = it },
                                    singleLine = true,
                                    modifier = Modifier.width(100.dp),
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.foundation.text.KeyboardType.Number),
                                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedIndicatorColor = CampeaoColors.greenDark, unfocusedIndicatorColor = CampeaoColors.line)
                                )
                            }
                            Column {
                                Text("Penalidade Erro", style = MaterialTheme.typography.labelSmall, color = CampeaoColors.muted)
                                OutlinedTextField(
                                    value = wPenalidade,
                                    onValueChange = { wPenalidade = it },
                                    singleLine = true,
                                    modifier = Modifier.width(100.dp),
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.foundation.text.KeyboardType.Number),
                                    colors = TextFieldDefaults.outlinedTextFieldColors(focusedIndicatorColor = CampeaoColors.greenDark, unfocusedIndicatorColor = CampeaoColors.line)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                try {
                                    val novos = ScoringWeights(
                                        ptsNota = wNota.toDoubleOrNull() ?: pesosAtuais.ptsNota,
                                        ptsItemSku = wItem.toDoubleOrNull() ?: pesosAtuais.ptsItemSku,
                                        ptsUnidade = wUnidade.toDoubleOrNull() ?: pesosAtuais.ptsUnidade,
                                        ptsM3 = wM3.toDoubleOrNull() ?: pesosAtuais.ptsM3,
                                        ptsM2 = wM2.toDoubleOrNull() ?: pesosAtuais.ptsM2,
                                        ptsMl = wMl.toDoubleOrNull() ?: pesosAtuais.ptsMl,
                                        ptsSaco = wSaco.toDoubleOrNull() ?: pesosAtuais.ptsSaco,
                                        bonusMixItens = wBonusMix.toDoubleOrNull() ?: pesosAtuais.bonusMixItens,
                                        bonusCargaM3 = wBonusCarga.toDoubleOrNull() ?: pesosAtuais.bonusCargaM3,
                                        penalidadeErro = wPenalidade.toDoubleOrNull() ?: pesosAtuais.penalidadeErro,
                                        metaDiariaPontos = pesosAtuais.metaDiariaPontos
                                    )
                                    viewModel.salvarPesosPontuacao(novos)
                                } catch (e: Exception) {
                                    // silencioso
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CampeaoColors.greenDark, contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Salvar Pesos e Recalcular Ranking", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))

                // Conferência por colaborador (aprovação/revisão)
                Text(
                    text = "Conferência de Notas",
                    style = MaterialTheme.typography.titleMedium,
                    color = CampeaoColors.ink
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    items(items = notas.take(10), key = { it.id }) { n ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = n.numeroNotaSantri,
                                style = MaterialTheme.typography.bodySmall,
                                color = CampeaoColors.ink
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "${n.pontuacaoTotal.toInt()} pts",
                                style = MaterialTheme.typography.bodySmall,
                                color = CampeaoColors.muted
                            )
                            SegmentedButton(
                                selected = n.statusAuditoria,
                                onValueChange = { viewModel.aprovarOuRevisarNota(n.id, it) },
                                modifier = Modifier.width(130.dp)
                            ) {
                                SegmentedButtonOption(
                                    value = StatusAuditoria.APROVADO.name,
                                    label = { Text(stringResource(R.string.report_status_approved)) }
                                )
                                SegmentedButtonOption(
                                    value = StatusAuditoria.REVISAR.name,
                                    label = { Text(stringResource(R.string.report_status_review)) }
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { viewModel.estornarNota(n.id, "Estorno manual via relatório") },
                                colors = ButtonDefaults.buttonColors(containerColor = CampeaoColors.error, contentColor = Color.White),
                                modifier = Modifier.width(70.dp).height(32.dp)
                            ) {
                                Text(text = "Estornar", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp))
                            }
                        }
                        Divider(color = CampeaoColors.line, thickness = 1.dp)
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))

                // Exportação
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = {
                            mostrarExportar = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CampeaoColors.greenDark,
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = stringResource(R.string.report_export_csv))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            mostrarExportar = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CampeaoColors.amber,
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = stringResource(R.string.report_export_pdf))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            mostrarBackup = true
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CampeaoColors.gold,
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = "Backup Banco")
                    }
                }
                if (exportarErro != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = exportarErro, style = MaterialTheme.typography.bodySmall, color = CampeaoColors.error)
                }
                if (backupResultado != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = backupResultado, style = MaterialTheme.typography.bodySmall, color = CampeaoColors.greenDark)
                }

                // Log de auditoria recente
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Trilha de Auditoria",
                    style = MaterialTheme.typography.titleMedium,
                    color = CampeaoColors.ink
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    items(items = auditLogs.take(10), key = { it.id }) { log ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = log.actorUsername,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = CampeaoColors.ink
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = log.actionType,
                                style = MaterialTheme.typography.bodySmall,
                                color = CampeaoColors.muted
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = SimpleDateFormat("dd/MM HH:mm", java.util.Locale.getDefault()).format(log.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = CampeaoColors.muted
                            )
                        }
                        Divider(color = CampeaoColors.line, thickness = 1.dp)
                    }
                }
            }
        }

        // Dialog de exportação
        if (mostrarExportar) {
            AlertDialog(
                onDismissRequest = { mostrarExportar = false },
                title = { Text("Exportar Relatório") },
                text = { Text("Escolha o formato de exportação.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            try {
                                val colaboradorIds = colaboradores.map { it.id }
                                // Exporta CSV via ReportExporter
                                val contextoLocal = LocalContext.current
                                val uri = com.aistudio.santrirank.mcdfbx.export.ReportExporter.exportarCsv(
                                    contextoLocal,
                                    colaboradores,
                                    notas,
                                    viewModel.weights.value,
                                    "Janela: $janela, Setor: $setorFiltro"
                                )
                                viewModel.insertAuditLog(
                                    actor = viewModel.currentUser.value ?: "sistema",
                                    action = TipoAcaoAuditoria.EXPORTACAO_RELATORIO,
                                    targetId = 0,
                                    previous = "",
                                    novo = "CSV",
                                    reason = "Exportação de relatório CSV"
                                )
                                mostrarExportar = false
                            } catch (e: Exception) {
                                exportarErro = stringResource(R.string.report_export_error)
                            }
                        }
                    ) {
                        Text(text = "CSV")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            try {
                                val contextoLocal = LocalContext.current
                                val uri = com.aistudio.santrirank.mcdfbx.export.ReportExporter.exportarPdf(
                                    contextoLocal,
                                    colaboradores,
                                    notas,
                                    viewModel.weights.value,
                                    "Janela: $janela, Setor: $setorFiltro"
                                )
                                viewModel.insertAuditLog(
                                    actor = viewModel.currentUser.value ?: "sistema",
                                    action = TipoAcaoAuditoria.EXPORTACAO_RELATORIO,
                                    targetId = 0,
                                    previous = "",
                                    novo = "PDF",
                                    reason = "Exportação de relatório PDF"
                                )
                                mostrarExportar = false
                            } catch (e: Exception) {
                                exportarErro = stringResource(R.string.report_export_error)
                            }
                        }
                    ) {
                        Text(text = "PDF")
                    }
                }
            )
        }
        // Dialog de Backup Seguro
        if (mostrarBackup) {
            AlertDialog(
                onDismissRequest = { mostrarBackup = false },
                title = { Text("Backup Seguro do Banco") },
                text = { Text("O banco de dados local será exportado criptografado para a pasta de Downloads do aparelho. Guarde esse arquivo para restaurar em outro celular.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            try {
                                val arquivo = viewModel.backupDatabase()
                                if (arquivo != null) {
                                    backupResultado = "Backup salvo em: ${arquivo.absolutePath}"
                                } else {
                                    backupResultado = "Falha ao criar backup"
                                }
                                mostrarBackup = false
                            } catch (e: Exception) {
                                backupResultado = "Erro: ${e.message}"
                                mostrarBackup = false
                            }
                        }
                    ) {
                        Text(text = "Exportar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarBackup = false }) {
                        Text(text = "Cancelar")
                    }
                }
            )
        }
    }
}

/**
 * Tela de acesso restrito para operadores.
 */
@Composable
private fun ReportAcessoRestrito() {
    Box(
        modifier = Modifier.fillMaxSize().background(CampeaoColors.surface),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Lock, contentDescription = null, tint = CampeaoColors.muted, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.report_access_restricted),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CampeaoColors.ink
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.report_access_msg),
                style = MaterialTheme.typography.bodyMedium,
                color = CampeaoColors.muted
            )
        }
    }
}

/**
 * Card de KPI compacto.
 */
@Composable
private fun KpiCard(titulo: String, valor: String, cor: Color) {
    Card(
        modifier = Modifier.weight(1f).padding(4.dp),
        shape = RoundedShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CampeaoColors.card),
        border = BorderStroke(1.dp, CampeaoColors.line)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = valor,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = cor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = titulo,
                style = MaterialTheme.typography.labelMedium,
                color = CampeaoColors.muted
            )
        }
    }
}

/**
 * Gráfico comparativo multi-série interativo (Canvas).
 * 3 séries: Volume (azul sólido), Meta Pts (vermelho vazado centro branco), Entregas (amarelo sólido).
 */
@Composable
private fun MultiSeriesChart(
    pontos: Double,
    volume: Double,
    entregas: Int
) {
    val pontosSeries = listOf(volume, pontos * 0.1, entregas.toDouble() * 5)
    val maxValor = pontosSeries.maxOrNull() ?: 1.0
    val largura = 340f
    val altura = 200f
    val padding = 40f
    val areaLargura = largura - padding * 2
    val areaAltura = altura - padding * 2

    Canvas(
        modifier = Modifier
            .size(largura.dp, altura.dp)
            .clipToBounds()
            .border(BorderStroke(1.dp, CampeaoColors.line), RoundedShape(12.dp)),
        onDraw = {
            // Grade pontilhada
            val gridColor = CampeaoColors.line.copy(alpha = 0.5f)
            for (i in 0..4) {
                val y = padding + (areaAltura / 4 * i)
                drawLine(
                    start = Offset(padding, y),
                    end = Offset(padding + areaLargura, y),
                    color = gridColor,
                    strokeWidth = 0.5f,
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
                )
                drawText(
                    text = "${(maxValor * i / 4).roundToInt()}",
                    style = androidx.compose.material3.LocalTextStyle.current.copy(fontSize = 10.sp, color = CampeaoColors.muted),
                    topLeft = Offset(2f, y - 6f)
                )
            }

            // Eixos com setas
            drawLine(
                start = Offset(padding, padding),
                end = Offset(padding, padding + areaAltura),
                color = CampeaoColors.ink,
                strokeWidth = 1.5f
            )
            drawLine(
                start = Offset(padding, padding + areaAltura),
                end = Offset(padding + areaLargura, padding + areaAltura),
                color = CampeaoColors.ink,
                strokeWidth = 1.5f
            )

            // Desenha 3 séries
            val cores = listOf(
                Color(0xFF2563EB), // Volume azul sólido
                Color(0xFFDC2626), // Meta Pts vermelho
                Color(0xFFCA8A04)  // Entregas amarelo
            )

            for (serieIdx in cores.indices) {
                val valor = pontosSeries[serieIdx]
                val xFinal = padding + areaLargura * 0.7f
                val yFinal = padding + areaAltura - (valor / maxValor) * areaAltura * 0.8f

                // Linha pontilhada de pico
                drawLine(
                    start = Offset(padding, padding + areaAltura),
                    end = Offset(xFinal, yFinal),
                    color = cores[serieIdx],
                    strokeWidth = 2f,
                    pathEffect = if (serieIdx == 1) androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f) else null
                )

                // Ponto no final
                drawCircle(
                    color = cores[serieIdx],
                    center = Offset(xFinal, yFinal),
                    radius = 5f
                )

                // Centro branco para série vazada (Meta Pts)
                if (serieIdx == 1) {
                    drawCircle(
                        color = CampeaoColors.card,
                        center = Offset(xFinal, yFinal),
                        radius = 2f
                    )
                }
            }

            // Legenda clicável
            val legendas = listOf("Volume", "Meta Pts", "Entregas")
            for (i in legendas.indices) {
                val lx = padding + i * 100f
                drawCircle(
                    color = cores[i],
                    center = Offset(lx, padding + areaAltura + 16f),
                    radius = 6f
                )
                drawText(
                    text = legendas[i],
                    style = androidx.compose.material3.LocalTextStyle.current.copy(fontSize = 10.sp, color = CampeaoColors.muted),
                    topLeft = Offset(lx + 10f, padding + areaAltura + 10f)
                )
            }
        }
    )
}
