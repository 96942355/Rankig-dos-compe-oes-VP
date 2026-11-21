package com.aistudio.santrirank.mcdfbx.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.santrirank.mcdfbx.ui.theme.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    viewModel: SantriRankViewModel = viewModel(),
    onEmployeeSelect: () -> Unit
) {
    val context = LocalContext.current
    val scanPhotoUri by viewModel.scanPhotoUri.collectAsStateWithLifecycle()
    val scanObservation by viewModel.scanObservation.collectAsStateWithLifecycle()
    val ocrResult by viewModel.ocrResult.collectAsStateWithLifecycle()
    val selectedEmployeeId by viewModel.selectedEmployeeId.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val colaboradores = viewModel.colaboradoresFlow.collectAsStateWithLifecycle(emptyList())

    // Photo pickers
    val takePhotoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            // The photo is saved to the URI we provided
        }
    }
    
    val pickImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { viewModel.setScanPhotoUri(it) }
    }

    var photoUri by mutableStateOf<Uri?>(scanPhotoUri)
    var observation by mutableStateOf(scanObservation)

    Box(modifier = Modifier.fillMaxSize().background(SantriRankTheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = SantriDimensions.BottomNavHeight + 16.dp),
            verticalArrangement = Arrangement.spacedBy(SantriDimensions.MediumSpacing)
        ) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(SantriDimensions.ScreenPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.scanner_title),
                    style = SantriTextStyles.TitleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = stringResource(R.string.scanner_subtitle),
                    style = SantriTextStyles.BodySmall.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant)
                )
            }

            // Photo Section
            PhotoSection(
                photoUri = photoUri,
                onTakePhoto = {
                    val file = createImageFile(context)
                    val uri = androidx.core.content.FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                    photoUri = uri
                    viewModel.setScanPhotoUri(uri)
                    takePhotoLauncher.launch(uri)
                },
                onAttachPhoto = {
                    pickImageLauncher.launch(androidx.activity.result.PickVisualMediaRequest(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onRemovePhoto = {
                    photoUri = null
                    viewModel.setScanPhotoUri(null)
                },
                onOcrResult = ocrResult
            )

            // Employee Selector
            if (colaboradores.value.isNotEmpty()) {
                EmployeeSelector(
                    colaboradores = colaboradores.value,
                    selectedId = selectedEmployeeId,
                    onSelect = { id -> viewModel.setSelectedEmployeeId(id) },
                    onClick = onEmployeeSelect
                )
            }

            // OCR Result Preview
            ocrResult?.let { result ->
                OcrResultCard(
                    result = result,
                    onConfirm = { viewModel.confirmOcrPoints() },
                    isLoading = isLoading
                )
            }

            // Observation Field
            ObservationField(
                text = observation,
                onTextChange = { text ->
                    observation = text
                    viewModel.setScanObservation(text)
                }
            )

            // Submit Button
            SubmitButton(
                enabled = photoUri != null && !isLoading,
                onClick = { viewModel.scanDocument() },
                isLoading = isLoading
            )
        }
    }
}

@Composable
fun PhotoSection(
    photoUri: Uri?,
    onTakePhoto: () -> Unit,
    onAttachPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onOcrResult: com.aistudio.santrirank.mcdfbx.ai.OcrScanResult?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(SantriDimensions.ScreenPadding),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = SantriRankTheme.colorScheme.surface,
            contentColor = SantriRankTheme.colorScheme.onSurface
        ),
        shape = RoundedCornerShape(SantriDimensions.BorderRadiusXXL),
        border = androidx.compose.foundation.BorderStroke(1.dp, SantriRankTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(SantriDimensions.CardPadding),
            verticalArrangement = Arrangement.spacedBy(SantriDimensions.MediumSpacing)
        ) {
            if (photoUri != null) {
                // Photo Preview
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
                            modifier = Modifier
                                .size(40.dp)
                                .background(SantriRankTheme.colorScheme.campeaoGreenSoft)
                                .clip(RoundedCornerShape(SantriDimensions.BorderRadiusMedium)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = SantriRankTheme.colorScheme.campeaoGreenDark,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Foto capturada",
                                style = SantriTextStyles.BodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = "Pronta para OCR",
                                style = SantriTextStyles.LabelSmall.copy(color = SantriRankTheme.colorScheme.campeaoGreenDark)
                            )
                        }
                    }
                    IconButton(onClick = onRemovePhoto) {
                        Icon(Icons.Default.Close, contentDescription = "Remover foto", tint = SantriRankTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                // Empty State
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(SantriDimensions.SmallSpacing)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(SantriRankTheme.colorScheme.surfaceVariant)
                            .clip(RoundedCornerShape(SantriDimensions.BorderRadiusXL)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = SantriRankTheme.colorScheme.campeaoGreenDark, modifier = Modifier.size(24.dp))
                    }
                    Text(text = stringResource(R.string.scanner_no_photo), style = SantriTextStyles.LabelLarge.copy(fontWeight = FontWeight.SemiBold))
                    Text(text = "Tire uma foto da nota ou anexe da galeria", style = SantriTextStyles.BodySmall.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant))
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onTakePhoto,
                    modifier = Modifier.weight(1f, fill = true).height(48.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = SantriRankTheme.colorScheme.primary,
                        contentColor = SantriRankTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(SantriDimensions.BorderRadiusXL)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.scanner_take_photo), style = SantriTextStyles.LabelLarge)
                    }
                }

                androidx.compose.material3.OutlinedButton(
                    onClick = onAttachPhoto,
                    modifier = Modifier.weight(1f, fill = true).height(48.dp),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                        contentColor = SantriRankTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(SantriDimensions.BorderRadiusXL)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.scanner_attach_photo), style = SantriTextStyles.LabelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun EmployeeSelector(
    colaboradores: List<com.aistudio.santrirank.mcdfbx.model.Colaborador>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(SantriDimensions.ScreenPadding),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = SantriRankTheme.colorScheme.surface,
            contentColor = SantriRankTheme.colorScheme.onSurface
        ),
        shape = RoundedCornerShape(SantriDimensions.BorderRadiusXXL),
        border = androidx.compose.foundation.BorderStroke(1.dp, SantriRankTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(SantriDimensions.CardPadding),
            verticalArrangement = Arrangement.spacedBy(SantriDimensions.SmallSpacing)
        ) {
            Text(text = "Funcionário", style = SantriTextStyles.LabelMedium.copy(fontWeight = FontWeight.Bold))
            
            androidx.compose.material3.TextButton(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                    contentColor = SantriRankTheme.colorScheme.onSurface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val selected = colaboradores.find { it.id == selectedId } ?: colaboradores.firstOrNull()
                        selected?.let { emp ->
                            Box(
                                modifier = Modifier.size(36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = getInitials(emp.nome), style = SantriTextStyles.LabelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SantriRankTheme.colorScheme.onSurface
                                ))
                            }
                            Column {
                                Text(text = emp.nome, style = SantriTextStyles.BodyMedium.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(text = emp.cargo, style = SantriTextStyles.LabelSmall.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant))
                            }
                        }
                    }
                    Icon(Icons.Default.ExpandMore, contentDescription = null, tint = SantriRankTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun OcrResultCard(
    result: com.aistudio.santrirank.mcdfbx.ai.OcrScanResult,
    onConfirm: () -> Unit,
    isLoading: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(SantriDimensions.ScreenPadding),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = SantriRankTheme.colorScheme.campeaoGreenSoft,
            contentColor = SantriRankTheme.colorScheme.campeaoGreenDark
        ),
        shape = RoundedCornerShape(SantriDimensions.BorderRadiusXXL),
        border = androidx.compose.foundation.BorderStroke(1.dp, SantriRankTheme.colorScheme.campeaoGreen.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(SantriDimensions.CardPadding),
            verticalArrangement = Arrangement.spacedBy(SantriDimensions.SmallSpacing)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "OCR Concluído", style = SantriTextStyles.LabelLarge.copy(fontWeight = FontWeight.Bold))
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SantriRankTheme.colorScheme.campeaoGreenDark)
            }

            androidx.compose.material3.HorizontalDivider(color = SantriRankTheme.colorScheme.campeaoGreen.copy(alpha = 0.3f))

            // OCR Fields Grid
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OcrFieldRow("Nº Nota/Pedido", result.numeroPedidoOuNota.ifEmpty { "—" })
                OcrFieldRow("Data Emissão", result.dataEmissao.ifEmpty { "—" })
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OcrFieldBox("Itens", "${result.qtdItens}", modifier = Modifier.weight(1f))
                    OcrFieldBox("Unidades", result.qtdUnidades.formatDecimal(), modifier = Modifier.weight(1f))
                    OcrFieldBox("Volume (m³)", result.volumeM3.formatDecimal(), modifier = Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OcrFieldBox("Área (m²)", result.areaM2.formatDecimal(), modifier = Modifier.weight(1f))
                    OcrFieldBox("Metros Lin.", result.metrosLineares.formatDecimal(), modifier = Modifier.weight(1f))
                    OcrFieldBox("Sacos", result.qtdSacos.formatDecimal(), modifier = Modifier.weight(1f))
                }
            }

            // Confirm Button
            androidx.compose.material3.Button(
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                enabled = !isLoading,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = SantriRankTheme.colorScheme.campeaoGreenDark,
                    contentColor = SantriRankTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(SantriDimensions.BorderRadiusXL)
            ) {
                if (isLoading) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = SantriRankTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(text = "Confirmar Pontos", style = SantriTextStyles.LabelLarge)
                }
            }
        }
    }
}

@Composable
fun OcrFieldRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = SantriTextStyles.LabelSmall.copy(color = SantriRankTheme.colorScheme.campeaoGreenDark.copy(alpha = 0.7f)))
        Text(text = value, style = SantriTextStyles.BodyMedium.copy(fontWeight = FontWeight.SemiBold, color = SantriRankTheme.colorScheme.campeaoGreenDark))
    }
}

@Composable
fun OcrFieldBox(label: String, value: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(12.dp)
            .background(SantriRankTheme.colorScheme.surface.copy(alpha = 0.5f))
            .clip(RoundedCornerShape(SantriDimensions.BorderRadiusMedium))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = label, style = SantriTextStyles.LabelSmall.copy(color = SantriRankTheme.colorScheme.campeaoGreenDark.copy(alpha = 0.7f)))
            Text(text = value, style = SantriTextStyles.BodyMedium.copy(fontWeight = FontWeight.Bold, color = SantriRankTheme.colorScheme.campeaoGreenDark))
        }
    }
}

@Composable
fun ObservationField(
    text: String,
    onTextChange: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(SantriDimensions.ScreenPadding),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = SantriRankTheme.colorScheme.surface,
            contentColor = SantriRankTheme.colorScheme.onSurface
        ),
        shape = RoundedCornerShape(SantriDimensions.BorderRadiusXXL),
        border = androidx.compose.foundation.BorderStroke(1.dp, SantriRankTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(SantriDimensions.CardPadding),
            verticalArrangement = Arrangement.spacedBy(SantriDimensions.SmallSpacing)
        ) {
            Text(text = stringResource(R.string.scanner_observation_label), style = SantriTextStyles.LabelMedium.copy(fontWeight = FontWeight.Bold))
            androidx.compose.material3.TextField(
                value = text,
                onValueChange = onTextChange,
                placeholder = { Text(text = stringResource(R.string.scanner_observation_hint), style = SantriTextStyles.BodyMedium) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                minLines = 3,
                colors = androidx.compose.material3.TextFieldDefaults.colors(
                    focusedContainerColor = SantriRankTheme.colorScheme.surface,
                    unfocusedContainerColor = SantriRankTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    focusedIndicatorColor = SantriRankTheme.colorScheme.primary,
                    unfocusedIndicatorColor = SantriRankTheme.colorScheme.outline
                ),
                shape = RoundedCornerShape(SantriDimensions.BorderRadiusLarge)
            )
        }
    }
}

@Composable
fun SubmitButton(
    enabled: Boolean,
    onClick: () -> Unit,
    isLoading: Boolean
) {
    androidx.compose.material3.Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(SantriDimensions.ScreenPadding)
            .height(52.dp),
        enabled = enabled,
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = if (enabled) SantriRankTheme.colorScheme.primary else SantriRankTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
            contentColor = if (enabled) SantriRankTheme.colorScheme.onPrimary else SantriRankTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(SantriDimensions.BorderRadiusXL)
    ) {
        if (isLoading) {
            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = SantriRankTheme.colorScheme.onPrimary
            )
        } else {
            Text(text = stringResource(R.string.scanner_submit), style = SantriTextStyles.LabelLarge)
        }
    }
}

private fun createImageFile(context: android.content.Context): java.io.File {
    val timeStamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.getDefault()).format(java.util.Date())
    val imageFileName = "JPEG_${timeStamp}_"
    val storageDir = context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES)
    return java.io.File.createTempFile(imageFileName, ".jpg", storageDir)
}

private fun getInitials(nome: String): String {
    val parts = nome.trim().split(" ").filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "CC"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0][0]}${parts.last()[0]}".uppercase()
    }
}

private fun Double.formatDecimal(): String = java.text.NumberFormat.getNumberInstance(java.util.Locale.getDefault()).apply { maximumFractionDigits = 2 }.format(this)

private fun String.ifEmpty(default: String): String = if (isBlank()) default else this