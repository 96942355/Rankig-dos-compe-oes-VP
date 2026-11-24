package com.aistudio.santrirank.mcdfbx.ai

import org.junit.Assert.assertEquals
import org.junit.Test
import com.aistudio.santrirank.mcdfbx.model.ScoringWeights
import java.text.SimpleDateFormat
import java.util.Locale

class OcrScanResultTest {
    @Test
    fun noteUsesRecognizedIssueDateAndBrazilianReferenceMonth() {
        val note = OcrScanResult(dataEmissao = "2025-03-15").toNotaSantri(
            colaboradorId = 1,
            colaboradorNome = "Teste",
            fotoUri = "",
            fotoHashSha256 = ""
        )

        assertEquals("03/2025", note.mesReferencia)
        assertEquals(
            "2025-03-15",
            SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(note.dataEmissao)
        )
    }

    @Test
    fun invalidIssueDateFallsBackToCurrentReferenceMonth() {
        val note = OcrScanResult(dataEmissao = "2025-02-31").toNotaSantri(
            colaboradorId = 1,
            colaboradorNome = "Teste",
            fotoUri = "",
            fotoHashSha256 = ""
        )

        assertEquals(
            SimpleDateFormat("MM/yyyy", Locale("pt", "BR")).format(note.dataEmissao),
            note.mesReferencia
        )
    }

    @Test
    fun noteScoreUsesSkuWeightAdjustmentAndErrorPenalty() {
        val note = OcrScanResult(qtdItens = 10, qtdErros = 2).toNotaSantri(
            colaboradorId = 1,
            colaboradorNome = "Teste",
            fotoUri = "",
            fotoHashSha256 = "",
            weights = ScoringWeights(),
            itemWeightFactor = 1.2
        )

        assertEquals(44.0, note.pontuacaoTotal, 0.0)
    }
}
