package com.aistudio.santrirank.mcdfbx.model

import kotlinx.serialization.Serializable

@Serializable
data class ScoreBreakdown(
    val base: Double,
    val itensPts: Double,
    val unidadesPts: Double,
    val m3Pts: Double,
    val m2Pts: Double,
    val mlPts: Double,
    val sacosPts: Double,
    val bonusMix: Double,
    val bonusCarga: Double,
    val desconto: Double,
    val total: Double
)

@Serializable
data class RankingEntry(
    val colaborador: Colaborador,
    val totalPontos: Double,
    val totalVolumeM3: Double,
    val totalNotas: Int,
    val totalItens: Int,
    val tier: String,
    val posicao: Int
)

object SantriScoreCalculator {

    fun calculate(
        qtdItens: Int,
        qtdUnidades: Double,
        volumeM3: Double,
        areaM2: Double,
        metrosLineares: Double,
        qtdSacos: Double,
        weights: ScoringWeights,
        qtdErros: Int = 0
    ): ScoreBreakdown {
        val base = weights.ptsNota
        val itensPts = qtdItens * weights.ptsItemSku
        val unidadesPts = qtdUnidades * weights.ptsUnidade
        val m3Pts = volumeM3 * weights.ptsM3
        val m2Pts = areaM2 * weights.ptsM2
        val mlPts = metrosLineares * weights.ptsMl
        val sacosPts = qtdSacos * weights.ptsSaco
        val bonusMix = if (qtdItens >= 10) weights.bonusMixItens else 0.0
        val bonusCarga = if (volumeM3 >= 2.0) weights.bonusCargaM3 else 0.0
        val desconto = qtdErros * weights.penalidadeErro
        
        val rawTotal = base + itensPts + unidadesPts + m3Pts + m2Pts + mlPts + sacosPts + bonusMix + bonusCarga - desconto
        val total = (rawTotal.coerceAtLeast(0.0) * 100).roundToInt() / 100.0
        
        return ScoreBreakdown(
            base = base,
            itensPts = itensPts,
            unidadesPts = unidadesPts,
            m3Pts = m3Pts,
            m2Pts = m2Pts,
            mlPts = mlPts,
            sacosPts = sacosPts,
            bonusMix = bonusMix,
            bonusCarga = bonusCarga,
            desconto = desconto,
            total = total
        )
    }

    fun buildRanking(
        colaboradores: List<Colaborador>,
        notas: List<NotaSantri>,
        weights: ScoringWeights
    ): List<RankingEntry> {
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
                
                RankingEntry(
                    colaborador = colaborador,
                    totalPontos = totalPontos,
                    totalVolumeM3 = totalVolumeM3,
                    totalNotas = totalNotas,
                    totalItens = totalItens,
                    tier = tier,
                    posicao = 0 // Será preenchido após ordenação
                )
            }
            .sortedWith(
                compareByDescending<RankingEntry> { it.totalPontos }
                    .thenByDescending { it.totalVolumeM3 }
                    .thenByDescending { it.totalNotas }
                    .thenByDescending { it.totalItens }
            )
            .mapIndexed { index, entry ->
                entry.copy(posicao = index + 1)
            }
    }

    private fun calculateTier(pontos: Double): String {
        return when {
            pontos >= 5000 -> "Mestre"
            pontos >= 3000 -> "Ouro"
            pontos >= 1500 -> "Prata"
            else -> "Bronze"
        }
    }

    fun calculateTierProgress(pontos: Double): Int {
        return when {
            pontos >= 5000 -> 100
            pontos >= 3000 -> ((pontos - 3000) / 2000 * 100).toInt()
            pontos >= 1500 -> ((pontos - 1500) / 1500 * 100).toInt()
            else -> (pontos / 1500 * 100).toInt()
        }.coerceIn(0, 100)
    }

    fun getTierColor(tier: String): Int {
        return when (tier) {
            "Mestre" -> 0xFFCA8A04 // Gold
            "Ouro" -> 0xFF15803D // Green
            "Prata" -> 0xFF6B7280 // Gray
            "Bronze" -> 0xFFCA401C // Orange/Bronze
            else -> 0xFF6B7280
        }
    }
}