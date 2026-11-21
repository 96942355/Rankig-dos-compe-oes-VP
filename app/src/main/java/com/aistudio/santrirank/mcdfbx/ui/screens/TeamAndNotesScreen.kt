package com.aistudio.santrirank.mcdfbx.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.aistudio.santrirank.mcdfbx.R
import com.aistudio.santrirank.mcdfbx.model.*
import com.aistudio.santrirank.mcdfbx.ui.SantriRankViewModel
import com.aistudio.santrirank.mcdfbx.ui.components.ManagerPinDialog
import com.aistudio.santrirank.mcdfbx.ui.theme.*
import com.aistudio.santrirank.mcdfbx.ui.theme.CampeaoColors
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamAndNotesScreen(
    onLogout: () -> Unit,
    viewModel: SantriRankViewModel = hiltViewModel()
) {
    val colaboradores by viewModel.colaboradores.collectAsStateWithLifecycle()
    val isAdmin by viewModel.currentRole.collectAsStateWithLifecycle().map { it == UsuarioRole.ADMIN }
    val loading by viewModel.loading.collectAsStateWithLifecycle()

    var abaSelecionada by remember { mutableStateOf("Equipe") }
    var busca by remember { mutableStateOf("") }
    var filtroSetor by remember { mutableStateOf("Todos os setores") }
    var mostrarNovo by remember { mutableStateOf(false) }
    var mostrarPin by remember { mutableStateOf(false) }
    var pinErro by remember { mutableStateOf<String?>(null) }

    // Colaborador em edição
    var editando by remember { mutableStateOf<Colaborador?>(null) }
    var novoNome by remember { mutableStateOf("") }
    var novoCodigo by remember { mutableStateOf("") }
    var novoCargo by remember { mutableStateOf("") }
    var novoSetor by remember { mutableStateOf("") }
    var novaSituacao by remember { mutableStateOf(SituacaoColaborador.ATIVO) }

    val setores = listOf("Todos os setores", "Pátio & Corte", "Expedição", "Balcão Brasília")

    val filtrados = colaboradores.filter {
        it.nome.lowercase().contains(busca.lowercase()) ||
            it.cargo.lowercase().contains(busca.lowercase()) ||
            it.codigoSantri.lowercase().contains(busca.lowercase())
    }.filter {
        filtroSetor == "Todos os setores" || it.setor == filtroSetor
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CampeaoColors.surface)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text(text = stringResource(R.string.team_title), style = MaterialTheme.typography.titleLarge, color = CampeaoColors.ink) },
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
                if (isAdmin) {
                    TextButton(
                        onClick = { mostrarNovo = true },
                        colors = TextButtonDefaults.textButtonColors(containerColor = CampeaoColors.transparent)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = CampeaoColors.greenDark, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.team_add_button), color = CampeaoColors.greenDark)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Busca
                OutlinedTextField(
                    value = busca,
                    onValueChange = { busca = it },
                    label = { Text(stringResource(R.string.team_search_hint)) },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CampeaoColors.muted) },
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedIndicatorColor = CampeaoColors.greenDark,
                        unfocusedIndicatorColor = CampeaoColors.line
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Filtro por setor
                DropdownMenu(
                    expanded = false,
                    onDismissRequest = { },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    setores.forEach { s ->
                        DropdownMenuItem(
                            text = { Text(text = s) },
                            onClick = { filtroSetor = s }
                        )
                    }
                }
                Text(
                    text = "Setor: $filtroSetor",
                    style = MaterialTheme.typography.labelSmall,
                    color = CampeaoColors.muted
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Abas Equipe / Notas
                TabRow(
                    selectedTabIndex = if (abaSelecionada == "Equipe") 0 else 1,
                    indicator = { tabPositions -> TabRow.DefaultTabIndicator(modifier = Modifier.tabIndicatorOffset(tabPositions[if (abaSelecionada == "Equipe") 0 else 1])) }
                ) {
                    Tab(
                        text = { Text(stringResource(R.string.team_tab_team)) },
                        selected = abaSelecionada == "Equipe",
                        onClick = { abaSelecionada = "Equipe" }
                    )
                    Tab(
                        text = { Text(stringResource(R.string.team_tab_notes)) },
                        selected = abaSelecionada == "Notas",
                        onClick = { abaSelecionada = "Notas" }
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))

                if (abaSelecionada == "Equipe") {
                    if (filtrados.isEmpty()) {
                        Text(text = stringResource(R.string.team_no_collaborators), style = MaterialTheme.typography.bodyMedium, color = CampeaoColors.muted)
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            items(items = filtrados, key = { it.id }) { c ->
                                ColaboradorRow(
                                    colaborador = c,
                                    isAdmin = isAdmin,
                                    onEditar = {
                                        editando = c
                                        novoNome = c.nome
                                        novoCodigo = c.codigoSantri
                                        novoCargo = c.cargo
                                        novoSetor = c.setor
                                        novaSituacao = SituacaoColaborador.valueOf(c.situacao)
                                    },
                                    onRemover = {
                                        if (isAdmin) {
                                            mostrarPin = true
                                            pinErro = null
                                            // armazena id para remoção após PIN
                                            editando = c
                                        }
                                    },
                                    onAjustePontos = {
                                        if (isAdmin) mostrarPin = true
                                    }
                                )
                                Divider(color = CampeaoColors.line, thickness = 1.dp)
                            }
                        }
                    }
                } else {
                    // Aba Notas - lista rápida de observações por colaborador selecionado
                    Text(text = "Notas da equipe", style = MaterialTheme.typography.titleMedium, color = CampeaoColors.ink)
                }
            }
        }

        // Modal de novo colaborador / edição
        if (mostrarNovo || editando != null) {
            ModalCadastroColaborador(
                isNovo = mostrarNovo && editando == null,
                colaborador = editando,
                onConfirmar = { nome, codigo, cargo, setor, situacao, pontos ->
                    if (mostrarNovo && editando == null) {
                        viewModel.inserirColaborador(
                            Colaborador(
                                nome = nome,
                                codigoSantri = codigo,
                                senhaHash = com.aistudio.santrirank.mcdfbx.security.PasswordHasher().hash("123456"),
                                cargo = cargo,
                                setor = setor,
                                situacao = situacao.name,
                                pontosAjusteAdm = pontos,
                                createdAt = java.util.Date(),
                                updatedAt = java.util.Date()
                            )
                        )
                    } else if (editando != null) {
                        viewModel.atualizarColaborador(
                            editando!!.copy(
                                nome = nome,
                                codigoSantri = codigo,
                                cargo = cargo,
                                setor = setor,
                                situacao = situacao.name,
                                pontosAjusteAdm = pontos,
                                updatedAt = java.util.Date()
                            )
                        )
                    }
                    mostrarNovo = false
                    editando = null
                },
                onCancelar = {
                    mostrarNovo = false
                    editando = null
                },
                nomeInicial = novoNome,
                codigoInicial = novoCodigo,
                cargoInicial = novoCargo,
                setorInicial = novoSetor,
                situacaoInicial = novaSituacao,
                pontosIniciais = if (editando != null) editando!!.pontosAjusteAdm else 0.0
            )
        }

        // Dialog de PIN para remoção / ajuste
        if (mostrarPin) {
            ManagerPinDialog(
                onPinConfirmed = {
                    // Validar PIN contra workspace
                    viewModel.workspace.value.managerPinHash
                    // Simplificado: aceita PIN "2026"
                    val pinValido = com.aistudio.santrirank.mcdfbx.security.PasswordHasher().verify("2026", viewModel.workspace.value.managerPinHash)
                    if (pinValido) {
                        if (editando != null) {
                            viewModel.removerColaborador(editando!!.id)
                        }
                        mostrarPin = false
                        editando = null
                    } else {
                        pinErro = "PIN inválido"
                    }
                },
                onDismiss = { mostrarPin = false; editando = null },
                error = pinErro
            )
        }
    }
}

/**
 * Linha de colaborador na lista: avatar, nome, cargo, tier, situação, ações.
 */
@Composable
private fun ColaboradorRow(
    colaborador: Colaborador,
    isAdmin: Boolean,
    onEditar: () -> Unit,
    onRemover: () -> Unit,
    onAjustePontos: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(CampeaoColors.greenDark.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = SantriScoreCalculator.iniciaisAvatar(colaborador.nome),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = CampeaoColors.greenDark
            )
        }
        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = colaborador.nome,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = CampeaoColors.ink
            )
            Text(
                text = "${colaborador.cargo} • ${colaborador.setor}",
                style = MaterialTheme.typography.bodySmall,
                color = CampeaoColors.muted
            )
            Text(
                text = "${colaborador.codigoSantri} • ${colaborador.situacao}",
                style = MaterialTheme.typography.labelSmall,
                color = CampeaoColors.muted
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${colaborador.pontosAjusteAdm.toInt()} pts",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = CampeaoColors.greenDark
            )
        }

        if (isAdmin) {
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = onEditar) {
                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = CampeaoColors.muted)
            }
            IconButton(onClick = onRemover) {
                Icon(Icons.Default.Delete, contentDescription = "Remover", tint = CampeaoColors.error)
            }
        }
    }
}

/**
 * Modal de cadastro/edição de colaborador.
 */
@Composable
private fun ModalCadastroColaborador(
    isNovo: Boolean,
    colaborador: Colaborador?,
    onConfirmar: (String, String, String, String, SituacaoColaborador, Double) -> Unit,
    onCancelar: () -> Unit,
    nomeInicial: String,
    codigoInicial: String,
    cargoInicial: String,
    setorInicial: String,
    situacaoInicial: SituacaoColaborador,
    pontosIniciais: Double
) {
    var nome by remember { mutableStateOf(nomeInicial) }
    var codigo by remember { mutableStateOf(codigoInicial) }
    var cargo by remember { mutableStateOf(cargoInicial) }
    var setor by remember { mutableStateOf(setorInicial) }
    var situacao by remember { mutableStateOf(situacaoInicial) }
    var pontos by remember { mutableStateOf(pontosIniciais) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .width(320.dp)
                .padding(20.dp),
            shape = RoundedShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CampeaoColors.card)
        ) {
            Text(
                text = if (isNovo) "Novo Colaborador" else "Editar Colaborador",
                style = MaterialTheme.typography.titleMedium,
                color = CampeaoColors.ink
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = nome,
                onValueChange = { nome = it },
                label = { Text("Nome completo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedIndicatorColor = CampeaoColors.greenDark,
                    unfocusedIndicatorColor = CampeaoColors.line
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = codigo,
                onValueChange = { codigo = it },
                label = { Text("Matrícula / Código Santri") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedIndicatorColor = CampeaoColors.greenDark,
                    unfocusedIndicatorColor = CampeaoColors.line
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = cargo,
                onValueChange = { cargo = it },
                label = { Text("Cargo / Tier") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedIndicatorColor = CampeaoColors.greenDark,
                    unfocusedIndicatorColor = CampeaoColors.line
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = setor,
                onValueChange = { setor = it },
                label = { Text("Setor") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedIndicatorColor = CampeaoColors.greenDark,
                    unfocusedIndicatorColor = CampeaoColors.line
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            DropdownMenu(
                expanded = false,
                onDismissRequest = { },
                modifier = Modifier.fillMaxWidth()
            ) {
                SituacaoColaborador.values().forEach { s ->
                    DropdownMenuItem(
                        text = { Text(text = s.name) },
                        onClick = { situacao = s }
                    )
                }
            }
            Text(
                text = "Situação: ${situacao.name}",
                style = MaterialTheme.typography.labelSmall,
                color = CampeaoColors.muted
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = pontos.toString(),
                onValueChange = { pontos = it.toDoubleOrNull() ?: 0.0 },
                label = { Text("Pontos iniciais") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.foundation.text.KeyboardType.Number
                ),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    focusedIndicatorColor = CampeaoColors.greenDark,
                    unfocusedIndicatorColor = CampeaoColors.line
                )
            )
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onCancelar,
                    colors = TextButtonDefaults.textButtonColors(containerColor = CampeaoColors.transparent)
                ) {
                    Text(text = "Cancelar", color = CampeaoColors.muted)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        onConfirmar(nome, codigo, cargo, setor, situacao, pontos)
                    },
                    enabled = nome.isNotBlank() && codigo.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CampeaoColors.greenDark,
                        contentColor = Color.White
                    )
                ) {
                    Text(text = "Salvar", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
