package com.aistudio.santrirank.mcdfbx.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.aistudio.santrirank.mcdfbx.R
import com.aistudio.santrirank.mcdfbx.ai.SantriAiOcrService
import com.aistudio.santrirank.mcdfbx.model.*
import com.aistudio.santrirank.mcdfbx.ui.SantriRankViewModel
import com.aistudio.santrirank.mcdfbx.ui.theme.*
import com.aistudio.santrirank.mcdfbx.ui.theme.CampeaoColors
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    onLogout: () -> Unit,
    viewModel: SantriRankViewModel = hiltViewModel()
) {
    val colaboradores by viewModel.colaboradores.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var imagemBytes by remember { mutableStateOf<ByteArray?>(null) }
    var ocrResult by remember { mutableStateOf<OcrScanResult?>(null) }
    var observacao by remember { mutableStateOf("") }
    var selectedColab by remember { mutableStateOf<Colaborador?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }

    val contextoLocal = LocalContext.current
    val ocrService = remember(contextoLocal) { SantriAiOcrService(contextoLocal) }

    // Lançador de câmera e galeria
    val lancarCamera = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onActivityResult = { sucesso ->
            if (sucesso) {
                // Uri salva internamente pelo Android; usamos o selectedImageUri definido antes
            }
        }
    )
    val lancarGaleria = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onActivityResult = { uri ->
            selectedImageUri = uri
            imagemBytes = null
            ocrResult = null
        }
    )

    val corSelecao = if (selectedColab != null) CampeaoColors.greenDark else CampeaoColors.muted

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
                    text = stringResource(R.string.scan_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CampeaoColors.muted
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Seletor de colaborador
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
                Spacer(modifier = Modifier.height(12.dp))

                // Botões Tirar Foto / Anexar Foto
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = {
                            // Abre câmera via intent simplificada
                            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                            val activity = contextoLocal as Activity
                            activity.startActivityForResult(intent, 1001)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CampeaoColors.greenDark,
                            contentColor = Color.White
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.scan_button_take_photo))
                        }
                    }
                    Button(
                        onClick = { lancarGaleria.launch("image/*") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CampeaoColors.surface,
                            contentColor = CampeaoColors.ink
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = CampeaoColors.ink)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.scan_button_attach_photo))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                // Preview da imagem
                if (selectedImageUri != null || imagemBytes != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth().height(160.dp),
                        shape = RoundedShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = CampeaoColors.surface),
                        border = BorderStroke(1.dp, CampeaoColors.line)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = CampeaoColors.muted, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Imagem selecionada",
                                style = MaterialTheme.typography.bodySmall,
                                color = CampeaoColors.muted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Campo de observação
                Text(
                    text = stringResource(R.string.scan_label_observation),
                    style = MaterialTheme.typography.labelMedium,
                    color = CampeaoColors.ink
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = observacao,
                    onValueChange = { observacao = it },
                    label = { Text(stringResource(R.string.scan_observation_hint)) },
                    modifier = Modifier.fillMaxWidth().height(80.dp),
                    singleLine = false,
                    maxLines = 4,
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        focusedIndicatorColor = CampeaoColors.greenDark,
                        unfocusedIndicatorColor = CampeaoColors.line
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Resultado OCR
                if (ocrResult != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = CampeaoColors.greenSoft),
                        border = BorderStroke(1.dp, CampeaoColors.green.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "OCR — Campos Extraídos",
                                style = MaterialTheme.typography.labelSmall.copy(color = CampeaoColors.greenDark),
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Número: ${ocrResult?.numeroNota ?: "—"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CampeaoColors.ink
                            )
                            Text(
                                text = "Itens: ${ocrResult?.qtdItens} | Unidades: ${ocrResult?.qtdUnidades} | Volume: ${ocrResult?.volumeM3} m³",
                                style = MaterialTheme.typography.bodySmall,
                                color = CampeaoColors.ink
                            )
                            if (ocrResult?.erro != null) {
                                Text(
                                    text = "Aviso: ${ocrResult.erro}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CampeaoColors.error
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Botão Enviar Nota
                Button(
                    onClick = {
                        if (selectedColab == null) {
                            viewModel.error.value = "Selecione um colaborador"
                            return@Button
                        }
                        if (selectedImageUri == null && imagemBytes == null) {
                            viewModel.error.value = "Selecione uma foto da nota"
                            return@Button
                        }
                        isProcessing = true
                        viewModel.viewModelScope.launch {
                            try {
                                val uri = selectedImageUri
                                if (uri != null) {
                                    val resultado = ocrService.scanDocument(uri)
                                    when (resultado) {
                                        is com.aistudio.santrirank.mcdfbx.ai.OcrResult.Success -> {
                                            ocrResult = resultado.result
                                        }
                                        is com.aistudio.santrirank.mcdfbx.ai.OcrResult.Failure -> {
                                            ocrResult = OcrScanResult(sucesso = false, erro = resultado.exception.message)
                                        }
                                    }
                                }
                                // Salvar nota no Room com pontuação calculada
                                val nota = ocrResult?.let { r ->
                                    r.toNotaSantri(
                                        colaboradorId = selectedColab!!.id,
                                        colaboradorNome = selectedColab!!.nome,
                                        fotoUri = selectedImageUri?.toString() ?: "",
                                        fotoHashSha256 = ""
                                    )
                                } ?: run {
                                    NotaSantri(
                                        colaboradorId = selectedColab!!.id,
                                        colaboradorNome = selectedColab!!.nome,
                                        numeroNotaSantri = "MANUAL-${System.currentTimeMillis()}",
                                        mesReferencia = java.time.LocalDate.now().toString(),
                                        dataEmissao = java.util.Date(),
                                        qtdItens = 0,
                                        qtdUnidades = 0.0,
                                        volumeM3 = 0.0,
                                        areaM2 = 0.0,
                                        metrosLineares = 0.0,
                                        qtdSacos = 0.0,
                                        tempoExecucaoMin = 0,
                                        qtdErros = 0,
                                        observacaoQualidade = observacao,
                                        origemRegistro = OrigemRegistro.ANEXO_GALERIA.name,
                                        pontuacaoTotal = 0.0,
                                        textoOcrBruto = "",
                                        fotoUri = selectedImageUri?.toString() ?: "",
                                        fotoHashSha256 = "",
                                        statusAuditoria = StatusAuditoria.PENDENTE.name,
                                        createdAt = java.util.Date(),
                                        updatedAt = java.util.Date()
                                    )
                                }

                                // Verifica anti-duplicidade
                                val duplicata = viewModel.repository.isNotaDuplicata(nota.numeroNotaSantri, nota.fotoHashSha256)
                                if (duplicata) {
                                    viewModel.error.value = stringResource(R.string.scan_error_duplicate)
                                    isProcessing = false
                                    return@launch
                                }

                                // Calcula pontuação
                                val pesos = viewModel.weights.value
                                val breakdown = com.aistudio.santrirank.mcdfbx.model.SantriScoreCalculator.calculate(
                                    qtdItens = nota.qtdItens,
                                    qtdUnidades = nota.qtdUnidades,
                                    volumeM3 = nota.volumeM3,
                                    areaM2 = nota.areaM2,
                                    metrosLineares = nota.metrosLineares,
                                    qtdSacos = nota.qtdSacos,
                                    weights = pesos,
                                    qtdErros = nota.qtdErros
                                )
                                val notaComPontos = nota.copy(pontuacaoTotal = breakdown.total)
                                val id = viewModel.repository.insertNota(notaComPontos)

                                viewModel.insertAuditLog(
                                    actor = viewModel.currentUser.value ?: "sistema",
                                    action = TipoAcaoAuditoria.CADASTRO_COLABORADOR,
                                    targetId = id,
                                    previous = "",
                                    novo = nota.numeroNotaSantri,
                                    reason = "Registro de nota via scanner"
                                )

                                viewModel.carregarDados()
                                showSuccess = true
                                selectedImageUri = null
                                imagemBytes = null
                                ocrResult = null
                                observacao = ""
                            } catch (e: Exception) {
                                viewModel.error.value = stringResource(R.string.scan_error_processing)
                            } finally {
                                isProcessing = false
                            }
                        }
                    },
                    enabled = !isProcessing && selectedColab != null && (selectedImageUri != null || imagemBytes != null),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedColab != null && (selectedImageUri != null || imagemBytes != null)) CampeaoColors.greenDark else CampeaoColors.muted,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    if (isProcessing) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Text(text = stringResource(R.string.scan_button_send))
                    }
                }

                if (showSuccess) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.scan_success),
                        style = MaterialTheme.typography.bodySmall,
                        color = CampeaoColors.greenDark
                    )
                }
                if (error != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = CampeaoColors.error
                    )
                }
            }
        }
    }
}
