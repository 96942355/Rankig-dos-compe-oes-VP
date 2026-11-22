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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.santrirank.mcdfbx.R
import com.aistudio.santrirank.mcdfbx.model.*
import com.aistudio.santrirank.mcdfbx.ui.SantriRankViewModel
import com.aistudio.santrirank.mcdfbx.ui.theme.*
import com.aistudio.santrirank.mcdfbx.ui.theme.CampeaoColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamAndNotesScreen(
    onLogout: () -> Unit,
    viewModel: SantriRankViewModel
) {
    val colaboradores by viewModel.colaboradores.collectAsStateWithLifecycle()
    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val isAdmin = currentRole == UsuarioRole.ADMIN
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var abaSelecionada by remember { mutableStateOf("Equipe") }
    var busca by remember { mutableStateOf("") }

    Box(
        modifier = Modifier.fillMaxSize().background(CampeaoColors.surface)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text(text = stringResource(R.string.nav_team), style = MaterialTheme.typography.titleLarge, color = CampeaoColors.ink) },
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
                    text = stringResource(R.string.nav_team),
                    style = MaterialTheme.typography.titleLarge,
                    color = CampeaoColors.ink
                )
                Spacer(modifier = Modifier.height(16.dp))

                TextField(
                    value = busca,
                    onValueChange = { busca = it },
                    label = { Text("Buscar colaborador") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(items = colaboradores.filter { it.nome.contains(busca, ignoreCase = true) }, key = { it.id.toString() }) { c ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .background(CampeaoColors.card, AbsoluteRoundedCornerShape(8.dp))
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(12.dp)) {
                                Text(text = c.nome, style = MaterialTheme.typography.bodyLarge, color = CampeaoColors.ink)
                                Text(text = "${c.cargo} • ${c.setor}", style = MaterialTheme.typography.bodySmall, color = CampeaoColors.muted)
                                Text(text = "${c.codigoSantri} • ${c.situacao}", style = MaterialTheme.typography.bodySmall, color = CampeaoColors.muted)
                            }
                        }
                    }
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
