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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.santrirank.mcdfbx.R
import com.aistudio.santrirank.mcdfbx.ui.SantriRankViewModel
import com.aistudio.santrirank.mcdfbx.ui.theme.ReportSector
import com.aistudio.santrirank.mcdfbx.ui.theme.ReportWindow
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriColors
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriDimensions
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriRankTheme
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriTextStyles
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.StrokeCap

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    viewModel: SantriRankViewModel = viewModel()
) {
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val reportSector by viewModel.reportSector.collectAsStateWithLifecycle()
    val reportWindow by viewModel.reportWindow.collectAsStateWithLifecycle()
    val visibleSeries by viewModel.visibleSeries.collectAsStateWithLifecycle()
    val auditFilterEmployeeId by viewModel.auditFilterEmployeeId.collectAsStateWithLifecycle()
    val admMetaSemanal by viewModel.admMetaSemanal.collectAsStateWithLifecycle()
    val admAuditStatus by viewModel.admAuditStatus.collectAsStateWithLifecycle()
    val colaboradores = viewModel.colaboradoresFlow.collectAsStateWithLifecycle(emptyList())

    if (!isAdmin) {
        RestrictedAccessScreen(onSwitchToAdmin = { viewModel.switchToAdmin() })
        return
    }

    val reportData = getReportData(reportSector)
    val months = getMonths(reportWindow, reportData)
    val seriesA = getSeriesA(reportWindow, reportData)
    val seriesB = getSeriesB(reportWindow, reportData)
    val seriesC = getSeriesC(reportWindow, reportData)

    val totalPoints = seriesA.sum()
    val totalVolume = seriesB.sum()
    val ocrEfficiency = reportData.ocrEfficiency
    val auditedReceipts = reportData.auditedReceipts

    Box(modifier = Modifier.fillMaxSize().background(SantriRankTheme.colorScheme.background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = SantriDimensions.BottomNavHeight + 16.dp),
            verticalArrangement = Arrangement.spacedBy(SantriDimensions.MediumSpacing)
        ) {
            // Header
            HeaderSection()

            // Window Selector
            WindowSelector(
                currentWindow = reportWindow,
                onWindowChange = { viewModel.setReportWindow(it) }
            )

            // Sector Chips
            SectorChips(
                currentSector = reportSector,
                onSectorChange = { viewModel.setReportSector(it) }
            )

            // KPI Cards
            KpiCards(
                totalPoints = totalPoints,
                totalVolume = totalVolume,
                ocrEfficiency = ocrEfficiency
            )

            // Chart
            ChartCard(
                months = months,
                seriesA = seriesA,
                seriesB = seriesB,
                seriesC = seriesC,
                visibleSeries = visibleSeries,
                onSeriesToggle = { key -> viewModel.toggleSeries(key) },
                sectorLabel = reportSector.label
            )

            // Audit Section
            AuditSection(
                colaboradores = colaboradores.value,
                auditFilterEmployeeId = auditFilterEmployeeId,
                auditStatus = admAuditStatus,
                onFilterChange = { viewModel.setAuditFilterEmployeeId(it) },
                onToggleStatus = { viewModel.toggleAuditStatus(it) },
                onBonus = { viewModel.adjustBonus(it, 50.0) }
            )

            // Meta Control
            MetaControl(
                currentMeta = admMetaSemanal,
                onChange = { viewModel.updateMetaSemanal(it) }
            )

            // Export Buttons
            ExportButtons(
                onCsvExport = { viewModel.exportReport("CSV") },
                onPdfExport = { viewModel.exportReport("PDF") }
            )
        }
    }
}

@Composable
fun RestrictedAccessScreen(onSwitchToAdmin: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(SantriDimensions.ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SantriDimensions.LargeSpacing)
    ) {
        Box(
            modifier = Modifier.size(64.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = SantriRankTheme.colorScheme.campeaoAmber,
                modifier = Modifier.size(32.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(SantriDimensions.SmallSpacing)
        ) {
            androidx.compose.material3.Badge(
                badgeContent = {
                    Text(text = "ADM", style = SantriTextStyles.LabelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = SantriRankTheme.colorScheme.onPrimary
                    ))
                },
                colors = androidx.compose.material3.BadgeDefaults.badgeColors(
                    containerColor = SantriRankTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = stringResource(R.string.report_access_restricted),
                    style = SantriTextStyles.TitleLarge.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
            }
            
            Text(
                text = stringResource(R.string.report_access_restricted_desc),
                style = SantriTextStyles.BodyMedium.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant),
                textAlign = TextAlign.Center
            )
        }

        Button(
            onClick = onSwitchToAdmin,
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = SantriRankTheme.colorScheme.primary,
                contentColor = SantriRankTheme.colorScheme.onPrimary
            ),
            shape = RoundedCornerShape(SantriDimensions.BorderRadiusXL)
        ) {
            Text(text = stringResource(R.string.report_switch_to_admin), style = SantriTextStyles.LabelLarge)
        }
    }
}

@Composable
fun HeaderSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(SantriDimensions.ScreenPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = stringResource(R.string.report_title), style = SantriTextStyles.TitleLarge.copy(fontWeight = FontWeight.Bold))
                Box(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        .background(SantriRankTheme.colorScheme.campeaoGreenSoft)
                        .clip(RoundedCornerShape(SantriDimensions.BorderRadiusSmall))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = SantriRankTheme.colorScheme.campeaoGreenDark, modifier = Modifier.size(10.dp))
                        Text(text = "ADM", style = SantriTextStyles.LabelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = SantriRankTheme.colorScheme.campeaoGreenDark
                        ))
                    }
                }
            }
            Text(text = stringResource(R.string.report_subtitle), style = SantriTextStyles.BodySmall.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant))
        }
    }
}

@Composable
fun WindowSelector(
    currentWindow: ReportWindow,
    onWindowChange: (ReportWindow) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SantriDimensions.ScreenPadding),
        horizontalArrangement = Arrangement.Center
    ) {
        androidx.compose.material3.SegmentedButton(
            selectedIndex = ReportWindow.values().indexOfFirst { it == currentWindow },
            onClick = { index -> onWindowChange(ReportWindow.values()[index]) },
            modifier = Modifier.height(36.dp),
            singleChoice = true
        ) {
            ReportWindow.values().forEach { window ->
                SegmentedButtonItem(
                    label = { Text(text = window.label, style = SantriTextStyles.LabelSmall) },
                    selected = window == currentWindow,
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
}

@Composable
fun SectorChips(
    currentSector: ReportSector,
    onSectorChange: (ReportSector) -> Unit
) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SantriDimensions.ScreenPadding, vertical = 8.dp)
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(androidx.compose.foundation.gestures.rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ReportSector.values().forEach { sector ->
                val selected = sector == currentSector
                androidx.compose.material3.FilterChip(
                    selected = selected,
                    onClick = { onSectorChange(sector) },
                    label = { Text(text = sector.label, style = SantriTextStyles.LabelSmall) },
                    colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SantriRankTheme.colorScheme.onSurface,
                        selectedContentColor = SantriRankTheme.colorScheme.surface,
                        unselectedContainerColor = SantriRankTheme.colorScheme.surface,
                        unselectedContentColor = SantriRankTheme.colorScheme.onSurfaceVariant,
                        borderColor = if (selected) SantriRankTheme.colorScheme.onSurface else SantriRankTheme.colorScheme.outline
                    ),
                    shape = RoundedCornerShape(SantriDimensions.BorderRadiusXL)
                )
            }
        }
    }
}

@Composable
fun KpiCards(totalPoints: Double, totalVolume: Double, ocrEfficiency: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SantriDimensions.ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        KpiCard(
            label = stringResource(R.string.report_kpi_points),
            value = totalPoints.toInt().formatWithCommas(),
            iconColor = SantriRankTheme.colorScheme.campeaoGreenDark,
            backgroundColor = SantriRankTheme.colorScheme.campeaoGreenSoft
        )
        KpiCard(
            label = stringResource(R.string.report_kpi_volume),
            value = "${totalVolume.formatDecimal()} m³",
            iconColor = SantriRankTheme.colorScheme.campeaoAmber,
            backgroundColor = SantriRankTheme.colorScheme.campeaoAmberSoft
        )
        KpiCard(
            label = stringResource(R.string.report_kpi_ocr),
            value = "$ocrEfficiency%",
            iconColor = SantriRankTheme.colorScheme.primary,
            backgroundColor = SantriRankTheme.colorScheme.primaryContainer
        )
    }
}

@Composable
fun KpiCard(
    label: String,
    value: String,
    iconColor: Color,
    backgroundColor: Color
) {
    Card(
        modifier = Modifier
            .weight(1f, fill = true)
            .height(80.dp),
        elevation = 0.dp,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = SantriRankTheme.colorScheme.surface,
            contentColor = SantriRankTheme.colorScheme.onSurface
        ),
        shape = RoundedCornerShape(SantriDimensions.BorderRadiusXL),
        border = androidx.compose.ui.graphics.BorderStroke(1.dp, SantriRankTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = SantriTextStyles.LabelSmall.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant), textAlign = TextAlign.Center)
            Text(text = value, style = SantriTextStyles.TitleMedium.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun ChartCard(
    months: List<String>,
    seriesA: List<Double>,
    seriesB: List<Double>,
    seriesC: List<Double>,
    visibleSeries: Map<String, Boolean>,
    onSeriesToggle: (String) -> Unit,
    sectorLabel: String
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
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(SantriDimensions.MediumSpacing)
        ) {
            // Chart Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Comparativo de desempenho (${months.firstOrNull()} a ${months.lastOrNull()})",
                        style = SantriTextStyles.LabelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(text = "Movimentação de estoque • $sectorLabel", style = SantriTextStyles.LabelSmall.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant))
                }
            }

            // Legend Toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LegendToggle(
                    label = "Volume m³",
                    color = SantriRankTheme.colorScheme.campeaoGreen,
                    visible = visibleSeries["volume"] ?: true,
                    onToggle = { onSeriesToggle("volume") }
                )
                LegendToggle(
                    label = "Meta Pts",
                    color = SantriRankTheme.colorScheme.campeaoAmber,
                    visible = visibleSeries["meta"] ?: true,
                    onToggle = { onSeriesToggle("meta") },
                    hollow = true
                )
                LegendToggle(
                    label = "Saídas",
                    color = SantriRankTheme.colorScheme.campeaoGold,
                    visible = visibleSeries["entregas"] ?: true,
                    onToggle = { onSeriesToggle("entregas") }
                )
            }

            // Chart Canvas
            ChartCanvas(
                months = months,
                seriesA = if (visibleSeries["volume"] == true) seriesA else null,
                seriesB = if (visibleSeries["meta"] == true) seriesB else null,
                seriesC = if (visibleSeries["entregas"] == true) seriesC else null
            )
        }
    }
}

@Composable
fun LegendToggle(
    label: String,
    color: Color,
    visible: Boolean,
    onToggle: () -> Unit,
    hollow: Boolean = false
) {
    androidx.compose.material3.TextButton(
        onClick = onToggle,
        modifier = Modifier
            .weight(1f, fill = true)
            .height(36.dp),
        colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
            containerColor = if (visible) color.copy(alpha = 0.1f) else Color.Transparent,
            contentColor = if (visible) color else SantriRankTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(SantriDimensions.BorderRadiusLarge)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (hollow) {
                androidx.compose.foundation.Canvas(modifier = Modifier.size(16.dp)) {
                    drawCircle(
                        color = color,
                        radius = 6.dp.toPx(),
                        center = androidx.compose.ui.geometry.Offset(size.width / 2, size.height / 2),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                    )
                }
            } else {
                Box(
                    modifier = Modifier.size(10.dp)
                        .background(color)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                )
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(6.dp))
            Text(text = label, style = SantriTextStyles.LabelSmall.copy(fontWeight = FontWeight.SemiBold))
        }
    }
}

@Composable
fun ChartCanvas(
    months: List<String>,
    seriesA: List<Double>?,
    seriesB: List<Double>?,
    seriesC: List<Double>?
) {
    val allSeries = listOf(seriesA, seriesB, seriesC).filterNotNull()
    val maxY = if (allSeries.isNotEmpty()) {
        allSeries.flatten().maxOrNull()?.coerceAtLeast(1.0) ?: 12.0
    } else 12.0

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(SantriRankTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .clip(RoundedCornerShape(SantriDimensions.BorderRadiusMedium))
    ) {
        val width = size.width
        val height = size.height
        val paddingLeft = 40.dp.toPx()
        val paddingRight = 20.dp.toPx()
        val paddingTop = 20.dp.toPx()
        val paddingBottom = 30.dp.toPx()
        val plotWidth = width - paddingLeft - paddingRight
        val plotHeight = height - paddingTop - paddingBottom

        // Draw grid lines and Y axis labels
        val yTicks = (0..6).map { (it * maxY / 6) }
        yTicks.forEach { tick ->
            val y = paddingTop + plotHeight - (tick / maxY) * plotHeight
            drawLine(
                color = SantriRankTheme.colorScheme.outlineVariant,
                start = Offset(paddingLeft, y),
                end = Offset(width - paddingRight, y),
                strokeWidth = 0.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
            )
            drawText(
                text = String.format("%.0f", tick),
                color = SantriRankTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
                offset = Offset(paddingLeft - 35.dp.toPx(), y + 4.dp.toPx()),
                textAlign = androidx.compose.ui.text.style.TextAlign.Right
            )
        }

        // Draw X axis labels
        months.forEachIndexed { index, month ->
            val x = if (months.size == 1) {
                paddingLeft + plotWidth / 2
            } else {
                paddingLeft + 12.dp.toPx() + (index * (plotWidth - 24.dp.toPx()) / (months.size - 1))
            }
            drawLine(
                color = SantriRankTheme.colorScheme.outlineVariant,
                start = Offset(x, paddingTop),
                end = Offset(x, height - paddingBottom),
                strokeWidth = 0.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
            )
            drawText(
                text = month,
                color = SantriRankTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
                offset = Offset(x - 12.dp.toPx(), height - paddingBottom + 8.dp.toPx()),
                textAlign = TextAlign.Center
            )
        }

        // Draw axes
        drawLine(
            color = SantriRankTheme.colorScheme.onSurfaceVariant,
            start = Offset(paddingLeft, paddingTop),
            end = Offset(paddingLeft, height - paddingBottom),
            strokeWidth = 1.5.dp.toPx()
        )
        drawLine(
            color = SantriRankTheme.colorScheme.onSurfaceVariant,
            start = Offset(paddingLeft, height - paddingBottom),
            end = Offset(width - paddingRight, height - paddingBottom),
            strokeWidth = 1.5.dp.toPx()
        )

        // Draw series
        val seriesData = listOf(
            seriesA to SantriRankTheme.colorScheme.campeaoGreen to false,
            seriesB to SantriRankTheme.colorScheme.campeaoAmber to true,
            seriesC to SantriRankTheme.colorScheme.campeaoGold to false
        )

        seriesData.forEach { (series, color, hollow) ->
            series?.let { data ->
                val points = data.mapIndexed { i, value ->
                    val x = if (months.size == 1) {
                        paddingLeft + plotWidth / 2
                    } else {
                        paddingLeft + 12.dp.toPx() + (i * (plotWidth - 24.dp.toPx()) / (months.size - 1))
                    }
                    val y = paddingTop + plotHeight - (value / maxY) * plotHeight
                    Offset(x, y)
                }

                // Draw line
                val path = Path()
                points.forEachIndexed { i, point ->
                    if (i == 0) path.moveTo(point) else path.lineTo(point)
                }
                drawPath(
                    path = path,
                    color = color,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )

                // Draw points
                points.forEach { point ->
                    if (hollow) {
                        drawCircle(
                            color = Color.White,
                            radius = 6.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = color,
                            radius = 6.dp.toPx(),
                            center = point,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                        )
                    } else {
                        drawCircle(
                            color = color,
                            radius = 5.dp.toPx(),
                            center = point
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AuditSection(
    colaboradores: List<com.aistudio.santrirank.mcdfbx.model.Colaborador>,
    auditFilterEmployeeId: String,
    auditStatus: Map<String, String>,
    onFilterChange: (String) -> Unit,
    onToggleStatus: (String) -> Unit,
    onBonus: (String) -> Unit
) {
    val filtered = if (auditFilterEmployeeId == "all") {
        colaboradores.filter { it.ativo && it.situacao == "ATIVO" }
    } else {
        colaboradores.filter { it.id == auditFilterEmployeeId }
    }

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
        Column(
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            // Header with filter
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Auditoria & Conferência", style = SantriTextStyles.LabelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = SantriRankTheme.colorScheme.onSurfaceVariant
                ))
                
                androidx.compose.material3.DropdownMenuButton(
                    text = if (auditFilterEmployeeId == "all") "Todos" else filtered.firstOrNull()?.nome ?: "Todos",
                    onClick = { /* dropdown would go here */ },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                    trailingIcon = { /* expand icon */ }
                )
            }

            // Audit rows
            LazyColumn(
                modifier = Modifier.padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                items(filtered) { emp ->
                    AuditRow(
                        colaborador = emp,
                        status = auditStatus[emp.id] ?: "APROVADO",
                        onToggleStatus = { onToggleStatus(emp.id) },
                        onBonus = { onBonus(emp.id) }
                    )
                    if (emp != filtered.last()) {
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

@Composable
fun AuditRow(
    colaborador: com.aistudio.santrirank.mcdfbx.model.Colaborador,
    status: String,
    onToggleStatus: () -> Unit,
    onBonus: () -> Unit
) {
    val isApproved = status == "APROVADO"
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp, 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = colaborador.nome, style = SantriTextStyles.LabelMedium.copy(fontWeight = FontWeight.SemiBold))
                Box(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        .background(if (isApproved) SantriRankTheme.colorScheme.campeaoGreenSoft else SantriRankTheme.colorScheme.campeaoAmberSoft)
                        .clip(RoundedCornerShape(SantriDimensions.BorderRadiusSmall))
                ) {
                    Text(
                        text = status,
                        style = SantriTextStyles.LabelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isApproved) SantriRankTheme.colorScheme.campeaoGreenDark else SantriRankTheme.colorScheme.campeaoAmber
                        ),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
            Text(
                text = "${colaborador.pontosSemana} pts • ${colaborador.volumeM3} m³ • ${colaborador.notas} notas",
                style = SantriTextStyles.LabelSmall.copy(color = SantriRankTheme.colorScheme.onSurfaceVariant)
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = onToggleStatus,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (isApproved) SantriRankTheme.colorScheme.surface else SantriRankTheme.colorScheme.campeaoGreenDark,
                    contentColor = if (isApproved) SantriRankTheme.colorScheme.onSurfaceVariant else SantriRankTheme.colorScheme.onPrimary,
                    borderColor = if (isApproved) SantriRankTheme.colorScheme.outline else SantriRankTheme.colorScheme.campeaoGreenDark
                ),
                shape = RoundedCornerShape(SantriDimensions.BorderRadiusMedium)
            ) {
                Text(text = if (isApproved) "Revisar" else "Aprovar", style = SantriTextStyles.LabelSmall.copy(fontWeight = FontWeight.SemiBold))
            }
            
            Button(
                onClick = onBonus,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = SantriRankTheme.colorScheme.campeaoAmberSoft,
                    contentColor = SantriRankTheme.colorScheme.campeaoAmber
                ),
                shape = RoundedCornerShape(SantriDimensions.BorderRadiusMedium)
            ) {
                Text(text = "+50", style = SantriTextStyles.LabelSmall.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
fun MetaControl(
    currentMeta: Double,
    onChange: (Double) -> Unit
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
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = stringResource(R.string.report_weekly_target), style = SantriTextStyles.LabelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = SantriRankTheme.colorScheme.onSurfaceVariant
                ))
                Text(text = "${currentMeta.toInt().formatWithCommas()} pts / operador", style = SantriTextStyles.LabelLarge.copy(fontWeight = FontWeight.Bold))
            }
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = { onChange(-200.0) }) {
                    Icon(Icons.Default.Remove, contentDescription = "Diminuir meta", tint = SantriRankTheme.colorScheme.onSurface)
                }
                IconButton(onClick = { onChange(200.0) }) {
                    Icon(Icons.Default.Add, contentDescription = "Aumentar meta", tint = SantriRankTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
fun ExportButtons(
    onCsvExport: () -> Unit,
    onPdfExport: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(SantriDimensions.ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        androidx.compose.material3.OutlinedButton(
            onClick = onCsvExport,
            modifier = Modifier.weight(1f, fill = true).height(52.dp),
            colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                contentColor = SantriRankTheme.colorScheme.onSurface,
                borderColor = SantriRankTheme.colorScheme.outline
            ),
            shape = RoundedCornerShape(SantriDimensions.BorderRadiusXL)
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.report_export_csv), style = SantriTextStyles.LabelLarge)
            }
        }

        Button(
            onClick = onPdfExport,
            modifier = Modifier.weight(1f, fill = true).height(52.dp),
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
                Icon(Icons.Default.Assessment, contentDescription = null, modifier = Modifier.size(18.dp))
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.report_export_pdf), style = SantriTextStyles.LabelLarge)
            }
        }
    }
}

// Data classes for report
data class ReportData(
    val months: List<String>,
    val seriesA: List<Double>, // Volume
    val seriesB: List<Double>, // Meta
    val seriesC: List<Double>, // Entregas
    val ocrEfficiency: String,
    val auditedReceipts: Int
)

private fun getReportData(sector: ReportSector): ReportData {
    return when (sector) {
        ReportSector.GERAL -> ReportData(
            months = listOf("Jan", "Fev", "Mar", "Abr", "Mai", "Jun"),
            seriesA = listOf(6.2, 5.0, 4.6, 2.3, 9.3, 6.7),
            seriesB = listOf(0.9, 3.4, 6.7, 11.0, 7.1, 9.3),
            seriesC = listOf(3.0, 1.7, 0.9, 5.0, 0.9, 5.0),
            ocrEfficiency = "98,4",
            auditedReceipts = 234
        )
        ReportSector.PATIO -> ReportData(
            months = listOf("Jan", "Fev", "Mar", "Abr", "Mai", "Jun"),
            seriesA = listOf(5.4, 6.1, 5.8, 4.1, 8.8, 7.4),
            seriesB = listOf(1.8, 4.2, 7.5, 10.4, 8.2, 9.8),
            seriesC = listOf(2.6, 2.2, 1.5, 4.6, 2.1, 4.8),
            ocrEfficiency = "97,9",
            auditedReceipts = 112
        )
        ReportSector.EXPEDICAO -> ReportData(
            months = listOf("Jan", "Fev", "Mar", "Abr", "Mai", "Jun"),
            seriesA = listOf(7.0, 5.6, 5.1, 3.5, 9.8, 8.1),
            seriesB = listOf(1.4, 3.9, 6.1, 11.4, 7.9, 10.2),
            seriesC = listOf(3.5, 2.5, 1.8, 5.4, 1.9, 5.6),
            ocrEfficiency = "99,1",
            auditedReceipts = 78
        )
        ReportSector.BALCAO -> ReportData(
            months = listOf("Jan", "Fev", "Mar", "Abr", "Mai", "Jun"),
            seriesA = listOf(4.8, 4.4, 5.2, 3.9, 7.9, 6.9),
            seriesB = listOf(2.1, 3.8, 5.9, 9.6, 6.8, 8.7),
            seriesC = listOf(2.2, 1.9, 1.4, 4.1, 1.6, 4.3),
            ocrEfficiency = "98,0",
            auditedReceipts = 44
        )
    }
}

private fun getMonths(window: ReportWindow, data: ReportData): List<String> {
    return if (window == ReportWindow.QUARTER) data.months.drop(3) else data.months
}

private fun getSeriesA(window: ReportWindow, data: ReportData): List<Double> {
    return if (window == ReportWindow.QUARTER) data.seriesA.drop(3) else data.seriesA
}

private fun getSeriesB(window: ReportWindow, data: ReportData): List<Double> {
    return if (window == ReportWindow.QUARTER) data.seriesB.drop(3) else data.seriesB
}

private fun getSeriesC(window: ReportWindow, data: ReportData): List<Double> {
    return if (window == ReportWindow.QUARTER) data.seriesC.drop(3) else data.seriesC
}

private fun Int.formatWithCommas(): String = java.text.NumberFormat.getNumberInstance(java.util.Locale.getDefault()).format(this)

private fun Double.formatDecimal(): String = java.text.NumberFormat.getNumberInstance(java.util.Locale.getDefault()).apply { maximumFractionDigits = 2 }.format(this)