package com.aistudio.santrirank.mcdfbx.ai

import kotlinx.serialization.Serializable

@Serializable
data class OcrScanResult(
    val numeroPedidoOuNota: String = "",
    val dataEmissao: String = "",
    val qtdItens: Int = 0,
    val qtdUnidades: Double = 0.0,
    val volumeM3: Double = 0.0,
    val areaM2: Double = 0.0,
    val metrosLineares: Double = 0.0,
    val qtdSacos: Double = 0.0,
    val textoOcrBruto: String = ""
)

@Serializable
data class OcrError(
    val code: String,
    val message: String,
    val recoverable: Boolean = true
)