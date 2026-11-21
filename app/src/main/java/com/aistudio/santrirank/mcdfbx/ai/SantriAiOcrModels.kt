package com.aistudio.santrirank.mcdfbx.ai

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

data class OcrError(
    val code: String,
    val message: String,
    val recoverable: Boolean = true
)