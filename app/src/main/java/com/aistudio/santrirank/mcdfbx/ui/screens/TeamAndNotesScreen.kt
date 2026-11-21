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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.santrirank.mcdfbx.R
import com.aistudio.santrirank.mcdfbx.ui.SantriRankViewModel
import com.aistudio.santrirank.mcdfbx.ui.theme.EquipeTab
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriColors
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriDimensions
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriRankTheme
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriTextStyles
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamAndNotesScreen(
    viewModel: SantriRankViewModel = viewModel(),
    onProfileClick: (String) -> Unit
) {
    val equipeTab by viewModel.equipeTab.collectAsStateWithLifecycle()
    val colaboradores = viewModel.colaboradoresFlow.collectAsStateWithLifecycle(emptyList())
    val notas = viewModel.notasFlow.collectAsStateWithLifecycle(emptyList())
    val newNoteText by viewModel.newNoteText.collectAsStateWithLifecycle()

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
                    text = stringResource(R.string.equipe_title),
                    style = SantriTextStyles.TitleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = stringResource(R.string.equipe_subtitle),
                    style = SantriTextStyles.BodySmall.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant)
                )
            }

            // Tab Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SantriDimensions.ScreenPadding),
                horizontalArrangement = Arrangement.Center
            ) {
                SegmentedButton(
                    selectedIndex = EquipeTab.values().indexOfFirst { it == equipeTab },
                    onClick = { index -> viewModel.setEquipeTab(EquipeTab.values()[index]) },
                    modifier = Modifier.height(40.dp),
                    singleChoice = true
                ) {
                    EquipeTab.values().forEach { tab ->
                        SegmentedButtonItem(
                            label = { 
                                Text(
                                    text = when (tab) {
                                        EquipeTab.EQUIPE -> stringResource(R.string.equipe_tab_team)
                                        EquipeTab.NOTAS -> stringResource(R.string.equipe_tab_notes)
                                    },
                                    style = SantriTextStyles.LabelSmall
                                )
                            },
                            selected = tab == equipeTab,
                            colors = androidx.compose.material3.SegmentedButtonDefaults.segmentedButtonItemColors(
                                selectedContainerColor = SantriRankTheme.colorScheme.primary,
                                selectedContentColor = SantriRankTheme.colorScheme.onPrimary,
                                unselectedContainerColor = SantriRankTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                unselectedContentColor = SantriRankTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }

            // Content
            when (equipeTab) {
                EquipeTab.EQUIPE -> TeamTab(
                    colaboradores = colaboradores.value,
                    onProfileClick = onProfileClick
                )
                EquipeTab.NOTAS -> NotesTab(
                    notas = notas.value,
                    newNoteText = newNoteText,
                    onTextChange = { viewModel.setNewNoteText(it) },
                    onSave = { viewModel.saveNote() }
                )
            }
        }
    }
}

@Composable
fun TeamTab(
    colaboradores: List<com.aistudio.santrirank.mcdfbx.model.Colaborador>,
    onProfileClick: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(SantriDimensions.ScreenPadding),
        elevation = 0.dp,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = SantriRankTheme.colorScheme.surface,
            contentColor = SantriRankTheme.colorScheme.onSurface
        ),
        shape = RoundedCornerShape(SantriDimensions.BorderRadiusXL),
        border = androidx.compose.ui.graphics.BorderStroke(1.dp, SantriRankTheme.colorScheme.outline)
    ) {
        LazyColumn(
            modifier = Modifier.padding(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            items(colaboradores.filter { it.ativo && it.situacao == "ATIVO" }) { emp ->
                TeamMemberRow(
                    colaborador = emp,
                    onClick = { onProfileClick(emp.id) }
                )
                if (emp != colaboradores.filter { it.ativo && it.situacao == "ATIVO" }.last()) {
                    androidx.compose.foundation.layout.Divider(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        color = SantriRankTheme.colorScheme.outlineVariant,
                        thickness = 0.5.dp
                    )
                }
            }
        }
    }
}

@Composable
fun TeamMemberRow(
    colaborador: com.aistudio.santrirank.mcdfbx.model.Colaborador,
    onClick: () -> Unit
) {
    androidx.compose.material3.TextButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        contentColor = SantriRankTheme.colorScheme.onSurface
    ) {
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
                    modifier = Modifier.size(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = getInitials(colaborador.nome),
                        style = SantriTextStyles.LabelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = SantriRankTheme.colorScheme.onSurface
                        )
                    )
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = colaborador.nome,
                        style = SantriTextStyles.BodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = colaborador.cargo,
                        style = SantriTextStyles.LabelSmall.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Tier Badge
                TierBadge(tier = colaborador.tier)
                Icon(
                    imageVector = Icons.Default.ArrowDropRight,
                    contentDescription = null,
                    tint = SantriRankTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun TierBadge(tier: String) {
    val (bgColor, textColor) = when (tier) {
        "Mestre" -> SantriRankTheme.colorScheme.campeaoAmberSoft to SantriRankTheme.colorScheme.campeaoAmber
        "Ouro" -> SantriRankTheme.colorScheme.campeaoGreenSoft to SantriRankTheme.colorScheme.campeaoGreenDark
        "Prata" -> SantriRankTheme.colorScheme.surfaceVariant to SantriRankTheme.colorScheme.onSurfaceVariant
        "Bronze" -> Color(0xFFFFF7ED) to Color(0xFFCA401C)
        else -> SantriRankTheme.colorScheme.surfaceVariant to SantriRankTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .background(bgColor)
            .clip(RoundedCornerShape(SantriDimensions.BorderRadiusMedium))
    ) {
        Text(
            text = tier,
            style = SantriTextStyles.LabelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = textColor
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun NotesTab(
    notas: List<com.aistudio.santrirank.mcdfbx.model.NotaSantri>,
    newNoteText: String,
    onTextChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(SantriDimensions.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(SantriDimensions.MediumSpacing)
    ) {
        // New Note Input
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = 0.dp,
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = SantriRankTheme.colorScheme.surface,
                contentColor = SantriRankTheme.colorScheme.onSurface
            ),
            shape = RoundedCornerShape(SantriDimensions.BorderRadiusXL),
            border = androidx.compose.ui.graphics.BorderStroke(1.dp, SantriRankTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier.padding(SantriDimensions.CardPadding),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.TextField(
                    value = newNoteText,
                    onValueChange = onTextChange,
                    placeholder = { Text(text = stringResource(R.string.equipe_new_note_hint), style = SantriTextStyles.BodyMedium) },
                    modifier = Modifier.weight(1f, fill = true),
                    singleLine = true,
                    colors = androidx.compose.material3.TextFieldDefaults.textFieldColors(
                        focusedContainerColor = SantriRankTheme.colorScheme.surface,
                        unfocusedContainerColor = SantriRankTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        focusedBorderColor = SantriRankTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(SantriDimensions.BorderRadiusLarge)
                )
                Button(
                    onClick = onSave,
                    enabled = newNoteText.isNotBlank(),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = SantriRankTheme.colorScheme.primary,
                        contentColor = SantriRankTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(SantriDimensions.BorderRadiusXL)
                ) {
                    Text(text = stringResource(R.string.equipe_save_note), style = SantriTextStyles.LabelMedium)
                }
            }
        }

        // Notes List
        Card(
            modifier = Modifier.fillMaxWidth().weight(1f),
            elevation = 0.dp,
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = SantriRankTheme.colorScheme.surface,
                contentColor = SantriRankTheme.colorScheme.onSurface
            ),
            shape = RoundedCornerShape(SantriDimensions.BorderRadiusXL),
            border = androidx.compose.ui.graphics.BorderStroke(1.dp, SantriRankTheme.colorScheme.outline)
        ) {
            if (notas.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(SantriDimensions.SmallSpacing)
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = SantriRankTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f), modifier = Modifier.size(48.dp))
                        Text(text = "Nenhuma observação", style = SantriTextStyles.TitleMedium.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant))
                        Text(text = "Adicione observações da equipe", style = SantriTextStyles.BodySmall.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant))
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    items(notas) { nota ->
                        NoteRow(nota = nota)
                        if (nota != notas.last()) {
                            androidx.compose.foundation.layout.Divider(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                color = SantriRankTheme.colorScheme.outlineVariant,
                                thickness = 0.5.dp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoteRow(nota: com.aistudio.santrirank.mcdfbx.model.NotaSantri) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = nota.colaboradorNome,
                    style = SantriTextStyles.LabelMedium.copy(fontWeight = FontWeight.Bold, color = SantriRankTheme.colorScheme.campeaoGreenDark)
                )
                Text(
                    text = nota.mesReferencia,
                    style = SantriTextStyles.LabelSmall.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant)
                )
            }
            Text(
                text = nota.numeroNotaSantri,
                style = SantriTextStyles.LabelSmall.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = nota.observacaoQualidade,
                style = SantriTextStyles.BodySmall.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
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