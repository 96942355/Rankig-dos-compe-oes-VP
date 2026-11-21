package com.aistudio.santrirank.mcdfbx.export

import android.content.Context
import android.net.Uri
import android.os.Environment
import com.aistudio.santrirank.mcdfbx.data.SantriRepository
import com.aistudio.santrirank.mcdfbx.model.Colaborador
import com.aistudio.santrirank.mcdfbx.model.NotaSantri
import com.aistudio.santrirank.mcdfbx.model.ScoringWeights
import com.aistudio.santrirank.mcdfbx.model.UserWorkspace
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {

    data class ExportResult(
        val success: Boolean,
        val fileUri: Uri? = null,
        val fileName: String = "",
        val errorMessage: String? = null
    )

    private const val CSV_DELIMITER = ";"
    private const val DATE_FORMAT = "dd/MM/yyyy HH:mm:ss"
    private const val FILE_DATE_FORMAT = "yyyyMMdd_HHmmss"

    @Suppress("UNUSED_PARAMETER")
    suspend fun exportCsv(
        context: Context,
        repository: SantriRepository,
        userId: String,
        sectorFilter: String = "all",
        dateRange: String = "semester"
    ): ExportResult {
        return withContext(Dispatchers.IO) {
            try {
                val exportData = repository.getExportData(userId)
                var colaboradores = exportData.colaboradores
                var notas = exportData.notas

                // Apply sector filter
                if (sectorFilter != "all") {
                    colaboradores = colaboradores.filter { it.setor.lowercase().contains(sectorFilter.lowercase()) }
                    val colaboradorIds = colaboradores.map { it.id }.toSet()
                    notas = notas.filter { it.colaboradorId in colaboradorIds }
                }

                // Apply date range filter
                if (dateRange == "quarter") {
                    val threeMonthsAgo = System.currentTimeMillis() - (90L * 24 * 60 * 60 * 1000)
                    notas = notas.filter { it.createdAt >= threeMonthsAgo }
                }

                val fileName = "relatorio_santri_${SimpleDateFormat(FILE_DATE_FORMAT, Locale.getDefault()).format(Date())}.csv"
                val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)
                file.parentFile?.mkdirs()

                val writer = OutputStreamWriter(FileOutputStream(file), "UTF-8")
                
                try {
                    // Header: Informações da Empresa
                    writer.write("Madeireira Campeão da Construção\n")
                    writer.write("Relatório de Auditoria SantriRank\n")
                    writer.write("Gerado em: ${SimpleDateFormat(DATE_FORMAT, Locale.getDefault()).format(Date())}\n")
                    writer.write("Filtro Setor: ${sectorFilter}\n")
                    writer.write("Filtro Período: ${dateRange}\n")
                    writer.write("\n")

                    // KPIs Summary
                    val totalPoints = notas.filter { it.statusAuditoria == "APROVADA" }.sumOf { it.pontuacaoTotal }
                    val totalVolume = notas.filter { it.statusAuditoria == "APROVADA" }.sumOf { it.volumeM3 }
                    val totalNotas = notas.count { it.statusAuditoria == "APROVADA" }
                    val ocrEfficiency = calculateOcrEfficiency(notas)
                    
                    writer.write("RESUMO GERAL\n")
                    writer.write("Pontos Auditados${CSV_DELIMITER}${String.format(Locale.getDefault(), "%.2f", totalPoints)}\n")
                    writer.write("Volume Total (m³)${CSV_DELIMITER}${String.format(Locale.getDefault(), "%.2f", totalVolume)}\n")
                    writer.write("Notas Aprovadas${CSV_DELIMITER}$totalNotas\n")
                    writer.write("Eficiência OCR${CSV_DELIMITER}$ocrEfficiency%\n")
                    writer.write("\n")

                    // Ranking por Colaborador
                    writer.write("RANKING POR COLABORADOR\n")
                    writer.write("Posição${CSV_DELIMITER}Nome${CSV_DELIMITER}Cargo${CSV_DELIMITER}Setor${CSV_DELIMITER}Tier${CSV_DELIMITER}Pontos Totais${CSV_DELIMITER}Volume (m³)${CSV_DELIMITER}Notas${CSV_DELIMITER}Itens${CSV_DELIMITER}% Meta\n")
                    
                    val ranking = buildRanking(colaboradores, notas, exportData.weights)
                    ranking.forEach { entry ->
                        writer.write("${entry.posicao}${CSV_DELIMITER}${entry.colaborador.nome}${CSV_DELIMITER}${entry.colaborador.cargo}${CSV_DELIMITER}${entry.colaborador.setor}${CSV_DELIMITER}${entry.tier}${CSV_DELIMITER}${String.format(Locale.getDefault(), "%.2f", entry.totalPontos)}${CSV_DELIMITER}${String.format(Locale.getDefault(), "%.2f", entry.totalVolumeM3)}${CSV_DELIMITER}${entry.totalNotas}${CSV_DELIMITER}${entry.totalItens}${CSV_DELIMITER}${calculateMetaPercentage(entry.totalPontos, exportData.weights.metaDiariaPontos)}%\n")
                    }
                    writer.write("\n")

                    // Detalhes das Notas
                    writer.write("DETALHE DAS NOTAS\n")
                    writer.write("Nº Nota${CSV_DELIMITER}Mês Ref.${CSV_DELIMITER}Colaborador${CSV_DELIMITER}Data Emissão${CSV_DELIMITER}Itens${CSV_DELIMITER}Unidades${CSV_DELIMITER}Volume (m³)${CSV_DELIMITER}Área (m²)${CSV_DELIMITER}Metros Lin.${CSV_DELIMITER}Sacos${CSV_DELIMITER}Erros${CSV_DELIMITER}Origem${CSV_DELIMITER}Pontuação${CSV_DELIMITER}Status Auditoria${CSV_DELIMITER}Observação\n")
                    
                    notas.sortedByDescending { it.createdAt }.forEach { nota ->
                        writer.write("${nota.numeroNotaSantri}${CSV_DELIMITER}${nota.mesReferencia}${CSV_DELIMITER}${nota.colaboradorNome}${CSV_DELIMITER}${nota.dataEmissao}${CSV_DELIMITER}${nota.qtdItens}${CSV_DELIMITER}${String.format(Locale.getDefault(), "%.2f", nota.qtdUnidades)}${CSV_DELIMITER}${String.format(Locale.getDefault(), "%.2f", nota.volumeM3)}${CSV_DELIMITER}${String.format(Locale.getDefault(), "%.2f", nota.areaM2)}${CSV_DELIMITER}${String.format(Locale.getDefault(), "%.2f", nota.metrosLineares)}${CSV_DELIMITER}${String.format(Locale.getDefault(), "%.2f", nota.qtdSacos)}${CSV_DELIMITER}${nota.qtdErros}${CSV_DELIMITER}${nota.origemRegistro}${CSV_DELIMITER}${String.format(Locale.getDefault(), "%.2f", nota.pontuacaoTotal)}${CSV_DELIMITER}${nota.statusAuditoria}${CSV_DELIMITER}${nota.observacaoQualidade}\n")
                    }

                    ExportResult(
                        success = true,
                        fileUri = Uri.fromFile(file),
                        fileName = fileName
                    )
                } finally {
                    writer.close()
                }
            } catch (e: Exception) {
                ExportResult(
                    success = false,
                    errorMessage = "Erro ao exportar CSV: ${e.message}"
                )
            }
        }
    }

    @Suppress("UNUSED_PARAMETER")
    suspend fun exportPdf(
        context: Context,
        repository: SantriRepository,
        userId: String,
        sectorFilter: String = "all",
        dateRange: String = "semester"
    ): ExportResult {
        // PDF export would require a PDF library like iText or PDFDocument
        // For now, return a placeholder - in production implement with Android PDFDocument API
        return withContext(Dispatchers.IO) {
            try {
                val fileName = "relatorio_santri_${SimpleDateFormat(FILE_DATE_FORMAT, Locale.getDefault()).format(Date())}.pdf"
                val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)
                file.parentFile?.mkdirs()
                
                // Create a simple PDF using Android's PDFDocument
                // This is a placeholder implementation
                val pdfDocument = android.graphics.pdf.PdfDocument()
                val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas
                
                val paint = android.graphics.Paint()
                paint.color = android.graphics.Color.BLACK
                paint.textSize = 12f
                paint.isAntiAlias = true
                
                var y = 50f
                canvas.drawText("Madeireira Campeão da Construção", 50f, y, paint)
                y += 20f
                canvas.drawText("Relatório de Auditoria SantriRank", 50f, y, paint)
                y += 20f
                canvas.drawText("Gerado em: ${SimpleDateFormat(DATE_FORMAT, Locale.getDefault()).format(Date())}", 50f, y, paint)
                y += 30f
                
                pdfDocument.finishPage(page)
                pdfDocument.writeTo(FileOutputStream(file))
                pdfDocument.close()
                
                ExportResult(
                    success = true,
                    fileUri = Uri.fromFile(file),
                    fileName = fileName
                )
            } catch (e: Exception) {
                ExportResult(
                    success = false,
                    errorMessage = "Erro ao exportar PDF: ${e.message}"
                )
            }
        }
    }

    data class RankingRow(
        val posicao: Int,
        val colaborador: Colaborador,
        val tier: String,
        val totalPontos: Double,
        val totalVolumeM3: Double,
        val totalNotas: Int,
        val totalItens: Int
    )

    @Suppress("UNUSED_PARAMETER")
    private fun buildRanking(
        colaboradores: List<Colaborador>,
        notas: List<NotaSantri>,
        weights: ScoringWeights
    ): List<RankingRow> {
        val notasAprovadas = notas.filter { it.statusAuditoria == "APROVADA" }
        val notasPorColaborador = notasAprovadas.groupBy { it.colaboradorId }

        return colaboradores
            .filter { it.ativo && it.situacao == "ATIVO" }
            .mapNotNull { colaborador ->
                val notasColab = notasPorColaborador[colaborador.id] ?: emptyList()
                if (notasColab.isEmpty()) return@mapNotNull null

                val totalPontos = notasColab.sumOf { it.pontuacaoTotal }
                val totalVolumeM3 = notasColab.sumOf { it.volumeM3 }
                val totalNotas = notasColab.size
                val totalItens = notasColab.sumOf { it.qtdItens }
                val tier = calculateTier(totalPontos)

                RankingRow(
                    posicao = 0,
                    colaborador = colaborador,
                    tier = tier,
                    totalPontos = totalPontos,
                    totalVolumeM3 = totalVolumeM3,
                    totalNotas = totalNotas,
                    totalItens = totalItens
                )
            }
            .sortedWith(
                compareByDescending<RankingRow> { it.totalPontos }
                    .thenByDescending { it.totalVolumeM3 }
                    .thenByDescending { it.totalNotas }
                    .thenByDescending { it.totalItens }
            )
            .mapIndexed { index, row -> row.copy(posicao = index + 1) }
    }

    private fun calculateTier(pontos: Double): String {
        return when {
            pontos >= 5000 -> "Mestre"
            pontos >= 3000 -> "Ouro"
            pontos >= 1500 -> "Prata"
            else -> "Bronze"
        }
    }

    private fun calculateMetaPercentage(pontos: Double, metaDiaria: Double): Int {
        val metaSemanal = metaDiaria * 6
        return (pontos / metaSemanal * 100).toInt().coerceAtMost(100)
    }

    private fun calculateOcrEfficiency(notas: List<NotaSantri>): String {
        val ocrNotas = notas.count { it.origemRegistro == "OCR_FOTO" }
        val totalNotas = notas.count { it.statusAuditoria == "APROVADA" }
        if (totalNotas == 0) return "0,0"
        val efficiency = (ocrNotas.toDouble() / totalNotas * 100)
        return String.format(Locale.getDefault(), "%.1f", efficiency).replace(".", ",")
    }
}