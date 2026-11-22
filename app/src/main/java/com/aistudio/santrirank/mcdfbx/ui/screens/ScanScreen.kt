package com.aistudio.santrirank.mcdfbx.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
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
fun ScanScreen(
    onLogout: () -> Unit,
    viewModel: SantriRankViewModel
) {
    val colaboradores by viewModel.colaboradores.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var selectedColab by remember { mutableStateOf<Colaborador?>(null) }
    var isProcessing by remember { mutableStateOf(false) }

    val contextoLocal = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CampeaoColors.surface)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text(text = stringResource(R.string.scan_title), style = MaterialTheme.typography.titleLarge, color = CampeaoColors.ink) },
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
                    text = stringResource(R.string.scan_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CampeaoColors.muted
                )
                Spacer(modifier = Modifier.height(16.dp))

                DropdownMenu(
                    expanded = selectedColab == null,
                    onDismissRequest = { },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DropdownMenuItem(
                        text = { Text(text = "Selecione o colaborador") },
                        onClick = { }
                    )
                    colaboradores.forEach { c ->
                        DropdownMenuItem(
                            text = { Text(text = "${c.nome} (${c.codigoSantri})") },
                            onClick = {
                                selectedColab = c
                            }
                        )
                    }
                }
                if (selectedColab == null) {
                    Text(
                        text = "Selecione o colaborador",
                        style = MaterialTheme.typography.labelSmall,
                        color = CampeaoColors.muted
                    )
                } else {
                    Text(
                        text = "Colaborador: ${selectedColab?.nome}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CampeaoColors.greenDark
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (selectedColab == null) return@Button
                        isProcessing = true
                    },
                    enabled = !isProcessing && selectedColab != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedColab != null) CampeaoColors.greenDark else CampeaoColors.muted,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Text(text = "Registrar Nota (simulado)")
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
