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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.santrirank.mcdfbx.ui.theme.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradient
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.santrirank.mcdfbx.R
import com.aistudio.santrirank.mcdfbx.ui.SantriRankViewModel
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriColors
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriDimensions
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriRankTheme
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriTab
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriTextStyles
import com.aistudio.santrirank.mcdfbx.ui.theme.RankingPeriod
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.SingleChoiceSegmentedButtonRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankingScreen(
    viewModel: SantriRankViewModel = viewModel(),
    onProfileClick: (String) -> Unit
) {
    val rankingPeriod by viewModel.rankingPeriod.collectAsStateWithLifecycle()
    val ranking by viewModel.rankingFlow.collectAsStateWithLifecycle(emptyList())
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()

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
                    text = stringResource(R.string.ranking_title),
                    style = SantriTextStyles.TitleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = stringResource(R.string.ranking_subtitle),
                    style = SantriTextStyles.BodySmall.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant)
                )
            }

            // Period Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SantriDimensions.ScreenPadding),
                horizontalArrangement = Arrangement.Center
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val periods = RankingPeriod.values()
                    periods.forEachIndexed { index, period ->
                        SegmentedButton(
                            selected = period == rankingPeriod,
                            onClick = { viewModel.setRankingPeriod(period) },
                            shape = androidx.compose.material3.SegmentedButtonDefaults.itemShape(index = index, count = periods.size)
                        ) {
                            Text(text = period.label, style = SantriTextStyles.LabelSmall)
                        }
                    }
                }
            }

            // Content
            if (isLoading) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(SantriDimensions.LargeSpacing)
                        .align(Alignment.CenterHorizontally)
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SantriDimensions.ScreenPadding)
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(SantriDimensions.MediumSpacing)
                ) {
                    // Top 3 Podium
                    if (ranking.size >= 1) {
                        PodiumSection(ranking = ranking.take(3), onProfileClick = onProfileClick)
                    }

                    // Rest of ranking
                    if (ranking.size > 3) {
                        RankingListSection(
                            ranking = ranking.drop(3),
                            startPosition = 4,
                            onProfileClick = onProfileClick
                        )
                    } else if (ranking.isEmpty()) {
                        EmptyRankingState()
                    }
                }
            }
        }
    }
}

@Composable
fun PodiumSection(
    ranking: List<com.aistudio.santrirank.mcdfbx.ui.RankingEntry>,
    onProfileClick: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SantriDimensions.SmallSpacing)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Destaques", style = SantriTextStyles.LabelMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.05.sp
            ))
            Text(text = "Top 3", style = SantriTextStyles.LabelSmall.copy(
                color = SantriRankTheme.colorScheme.onSurfaceVariant
            ))
        }

        // Podium layout: 2nd, 1st, 3rd
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            // 2nd place (left)
            if (ranking.size >= 2) {
                PodiumCard(
                    entry = ranking[1],
                    position = 2,
                    modifier = Modifier.weight(1f, fill = false).height(132.dp),
                    onClick = { onProfileClick(ranking[1].colaborador.id) }
                )
            }

            // 1st place (center, taller)
            if (ranking.size >= 1) {
                PodiumCard(
                    entry = ranking[0],
                    position = 1,
                    modifier = Modifier.weight(1f, fill = false).height(162.dp),
                    onClick = { onProfileClick(ranking[0].colaborador.id) }
                )
            }

            // 3rd place (right)
            if (ranking.size >= 3) {
                PodiumCard(
                    entry = ranking[2],
                    position = 3,
                    modifier = Modifier.weight(1f, fill = false).height(124.dp),
                    onClick = { onProfileClick(ranking[2].colaborador.id) }
                )
            }
        }
    }
}

@Composable
fun PodiumCard(
    entry: com.aistudio.santrirank.mcdfbx.ui.RankingEntry,
    position: Int,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val style = when (position) {
        1 -> PodiumStyle.Gold
        2 -> PodiumStyle.Crown
        3 -> PodiumStyle.Bronze
        else -> PodiumStyle.Bronze
    }

    androidx.compose.material3.Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = style.colors,
        shape = RoundedCornerShape(SantriDimensions.BorderRadiusXL),
        border = androidx.compose.foundation.BorderStroke(1.dp, style.accentColor.copy(alpha = 0.5f)),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top row: badge + icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = style.badgeText,
                    style = SantriTextStyles.LabelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (position == 1) SantriRankTheme.colorScheme.campeaoAmber else SantriRankTheme.colorScheme.onSurfaceVariant
                    )
                )
                if (position == 2) {
                    Text(
                        text = "Prata",
                        style = SantriTextStyles.LabelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = SantriRankTheme.colorScheme.campeaoGreenDark
                        )
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = style.accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Center: Avatar + Name
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val avatarSize = when (position) {
                    1 -> 48.dp
                    2 -> 40.dp
                    3 -> 36.dp
                    else -> 36.dp
                }

                Box(
                    modifier = Modifier.size(avatarSize),
                    contentAlignment = Alignment.Center
                ) {
                    if (position == 1) {
                        // Crown icon on top for 1st place
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = SantriRankTheme.colorScheme.campeaoAmber,
                            modifier = Modifier
                                .size(20.dp)
                                .align(Alignment.TopCenter)
                                .offset(y = (-avatarSize.value / 2 + 10).dp)
                        )
                    }
                    
                    Text(
                        text = getInitials(entry.colaborador.nome),
                        style = SantriTextStyles.TitleMedium.copy(
                            fontSize = when (position) { 1 -> 16.sp; 2 -> 14.sp; else -> 12.sp },
                            fontWeight = FontWeight.Bold,
                            color = SantriRankTheme.colorScheme.onSurface
                        )
                    )
                }

                Text(
                    text = entry.colaborador.nome.split(" ")[0],
                    style = SantriTextStyles.BodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = when (position) { 1 -> 14.sp; else -> 12.sp }
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = entry.colaborador.cargo.split(" ")[0],
                    style = SantriTextStyles.LabelSmall.copy(
                        color = SantriRankTheme.colorScheme.onSurfaceVariant,
                        fontSize = when (position) { 1 -> 11.sp; else -> 10.sp }
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Bottom: Points
            Text(
                text = "${entry.totalPontos.toInt().formatWithCommas()} pts",
                style = SantriTextStyles.LabelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = style.accentColor,
                    fontSize = when (position) { 1 -> 14.sp; else -> 12.sp }
                )
            )
        }
    }
}

data class PodiumStyleData(
    val colors: androidx.compose.material3.CardColors,
    val badgeText: String,
    val accentColor: Color
)

object PodiumStyle {
    val Gold = PodiumStyleData(
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = SantriRankTheme.colorScheme.podiumGoldStart,
            contentColor = SantriRankTheme.colorScheme.onSurface
        ),
        badgeText = "1º LÍDER",
        accentColor = SantriRankTheme.colorScheme.campeaoAmber
    )

    val Crown = PodiumStyleData(
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = SantriRankTheme.colorScheme.podiumCrownStart,
            contentColor = SantriRankTheme.colorScheme.onSurface
        ),
        badgeText = "2º",
        accentColor = SantriRankTheme.colorScheme.campeaoGreenDark
    )

    val Bronze = PodiumStyleData(
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = SantriRankTheme.colorScheme.podiumBronzeStart,
            contentColor = SantriRankTheme.colorScheme.onSurface
        ),
        badgeText = "3º",
        accentColor = SantriRankTheme.colorScheme.campeaoAmberLight
    )
}

@Composable
fun RankingListSection(
    ranking: List<com.aistudio.santrirank.mcdfbx.ui.RankingEntry>,
    startPosition: Int,
    onProfileClick: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SantriDimensions.SmallSpacing)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Perfis", style = SantriTextStyles.LabelMedium.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.05.sp
            ))
            Text(text = "Pontuação", style = SantriTextStyles.LabelSmall.copy(
                color = SantriRankTheme.colorScheme.onSurfaceVariant
            ))
        }

        androidx.compose.material3.Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = SantriRankTheme.colorScheme.surface,
                contentColor = SantriRankTheme.colorScheme.onSurface
            ),
            shape = RoundedCornerShape(SantriDimensions.BorderRadiusXL),
            border = androidx.compose.foundation.BorderStroke(1.dp, SantriRankTheme.colorScheme.outline)
        ) {
            LazyColumn(
                modifier = Modifier.padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
            ) {
                itemsIndexed(ranking) { index, entry ->
                    RankingRow(
                        entry = entry,
                        position = startPosition + index,
                        onClick = { onProfileClick(entry.colaborador.id) }
                    )
                    if (index < ranking.lastIndex) {
                        androidx.compose.material3.HorizontalDivider(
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

@Composable
fun RankingRow(
    entry: com.aistudio.santrirank.mcdfbx.ui.RankingEntry,
    position: Int,
    onClick: () -> Unit
) {
    androidx.compose.material3.TextButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
            contentColor = SantriRankTheme.colorScheme.onSurface
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Position + Avatar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "$position",
                    style = SantriTextStyles.LabelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = SantriRankTheme.colorScheme.onSurfaceVariant
                    )
                )

                Box(
                    modifier = Modifier.size(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = getInitials(entry.colaborador.nome),
                        style = SantriTextStyles.LabelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = SantriRankTheme.colorScheme.onSurface
                        )
                    )
                }
            }

            // Name + Cargo
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = entry.colaborador.nome,
                    style = SantriTextStyles.BodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = entry.colaborador.cargo,
                    style = SantriTextStyles.LabelSmall.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Points + Chevron
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${entry.totalPontos.toInt().formatWithCommas()}",
                    style = SantriTextStyles.LabelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = SantriRankTheme.colorScheme.campeaoGreenDark
                    )
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = null,
                    tint = SantriRankTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyRankingState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(SantriDimensions.LargeSpacing),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SantriDimensions.MediumSpacing)
    ) {
        Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = null,
            tint = SantriRankTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.size(64.dp)
        )
        Text(
            text = "Nenhum colaborador no ranking",
            style = SantriTextStyles.TitleMedium.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant)
        )
        Text(
            text = "Adicione colaboradores e notas para ver o ranking",
            style = SantriTextStyles.BodyMedium.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant),
            textAlign = TextAlign.Center
        )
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

private fun Int.formatWithCommas(): String = java.text.NumberFormat.getNumberInstance(java.util.Locale.getDefault()).format(this)