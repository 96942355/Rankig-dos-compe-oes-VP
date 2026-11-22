package com.aistudio.santrirank.mcdfbx.ai

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.aistudio.santrirank.mcdfbx.model.NotaSantri
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.TextPart

/**
 * Resultado do OCR com IA (Gemini 2.5 Flash via Firebase AI).
 * Contém os campos extraídos da nota/romaneio e o texto bruto para auditoria.
 */
data class OcrScanResult(
    val numeroNota: String = "",
    val dataEmissao: String = "",
    val qtdItens: Int = 0,
    val qtdUnidades: Double = 0.0,
    val volumeM3: Double = 0.0,
    val areaM2: Double = 0.0,
    val metrosLineares: Double = 0.0,
    val qtdSacos: Double = 0.0,
    val tempoExecucaoMin: Int = 0,
    val qtdErros: Int = 0,
    val observacaoQualidade: String = "",
    val textoOcrBruto: String = "",
    val sucesso: Boolean = false,
    val erro: String? = null
) {
    fun toNotaSantri(
        colaboradorId: Long,
        colaboradorNome: String,
        fotoUri: String,
        fotoHashSha256: String
    ): NotaSantri {
        return NotaSantri(
            colaboradorId = colaboradorId,
            colaboradorNome = colaboradorNome,
            numeroNotaSantri = numeroNota,
            mesReferencia = dataEmissao.take(7), // "YYYY-MM"
            dataEmissao = java.util.Date(),
            qtdItens = qtdItens,
            qtdUnidades = qtdUnidades,
            volumeM3 = volumeM3,
            areaM2 = areaM2,
            metrosLineares = metrosLineares,
            qtdSacos = qtdSacos,
            tempoExecucaoMin = tempoExecucaoMin,
            qtdErros = qtdErros,
            observacaoQualidade = observacaoQualidade,
            origemRegistro = com.aistudio.santrirank.mcdfbx.model.OrigemRegistro.OCR_FOTO.name,
            pontuacaoTotal = 0.0,
            textoOcrBruto = textoOcrBruto,
            fotoUri = fotoUri,
            fotoHashSha256 = fotoHashSha256,
            statusAuditoria = com.aistudio.santrirank.mcdfbx.model.StatusAuditoria.PENDENTE.name,
            createdAt = java.util.Date(),
            updatedAt = java.util.Date()
        )
    }
}

/** Resultado selado do serviço de OCR. */
sealed class OcrResult {
    data class Success(val result: OcrScanResult) : OcrResult()
    data class Failure(val exception: Exception) : OcrResult()
}

/**
 * Serviço de OCR integrado ao Firebase AI (Gemini 2.5 Flash).
 * Envia a imagem da nota para extração automática de campos.
 * Em ambiente sem credenciais Firebase configuradas, retorna falha controlada
 * para não quebrar o fluxo de escaneamento manual.
 */
class SantriAiOcrService(private val context: Context) {

    private val modelName = "gemini-2.5-flash"

    /**
     * Processa a imagem da nota e retorna os campos extraídos.
     * @param imageUri Uri da foto capturada ou anexada
     */
    suspend fun scanDocument(imageUri: Uri): OcrResult {
        return withContext(Dispatchers.Default) {
            try {
                val bytes = readImageBytes(imageUri)
                val resultado = extrairCamposComIA(bytes)
                OcrResult.Success(resultado)
            } catch (e: Exception) {
                OcrResult.Failure(e)
            }
        }
    }

    private fun readImageBytes(imageUri: Uri): ByteArray {
        val inputStream = context.contentResolver.openInputStream(imageUri)
            ?: throw IllegalStateException("Não foi possível ler a imagem: $imageUri")
        return inputStream.use { it.readBytes() }
    }

    /**
     * Extrai campos da nota via Firebase AI (Gemini).
     * O prompt instrui o modelo a retornar JSON com os campos da nota Santri.
     */
    private suspend fun extrairCamposComIA(imageBytes: ByteArray): OcrScanResult {
        return try {
            val firebaseApp = com.google.firebase.FirebaseApp.initializeApp(context)
                ?: com.google.firebase.FirebaseApp.getInstance()
            val generativeModel = com.google.firebase.ai.FirebaseAI.getInstance(firebaseApp)
                .generativeModel(modelName)

            val prompt =
                """
                Extraia os campos da nota fiscal/romaneio da imagem e retorne APENAS um JSON válido com estas chaves:
                numeroNota, dataEmissao (YYYY-MM-DD), qtdItens, qtdUnidades, volumeM3, areaM2,
                metrosLineares, qtdSacos, tempoExecucaoMin, qtdErros, observacaoQualidade.
                Se não encontrar um campo, use 0 ou string vazia.
                """
                .trimIndent()

            val response = generativeModel.generateContent(
                Content(
                    parts = listOf(
                        InlineDataPart(imageBytes, "image/jpeg"),
                        TextPart(prompt)
                    )
                )
            )
            val texto = response.text ?: ""

            parseJsonOcr(texto)
        } catch (e: Exception) {
            // Firebase AI não configurado ou erro de rede: retorna resultado vazio para entrada manual
            OcrScanResult(
                sucesso = false,
                erro = e.message ?: "OCR não disponível"
            )
        }
    }

    private fun parseJsonOcr(texto: String): OcrScanResult {
        // Tenta extrair o bloco JSON da resposta (pode vir cercado de markdown)
        val jsonMatch = texto.lowercase().run {
            val idx = indexOf("{")
            if (idx >= 0) substring(idx) else ""
        }
        val json = jsonMatch.takeWhile { it != '`' }.trim()
            .removeSuffix("}") + "}"

        return try {
            val obj = com.google.gson.JsonParser.parseString(json).asJsonObject
            OcrScanResult(
                numeroNota = obj.get("numeroNota")?.asString ?: "",
                dataEmissao = obj.get("dataEmissao")?.asString ?: "",
                qtdItens = obj.get("qtdItens")?.asInt ?: 0,
                qtdUnidades = obj.get("qtdUnidades")?.asDouble ?: 0.0,
                volumeM3 = obj.get("volumeM3")?.asDouble ?: 0.0,
                areaM2 = obj.get("areaM2")?.asDouble ?: 0.0,
                metrosLineares = obj.get("metrosLineares")?.asDouble ?: 0.0,
                qtdSacos = obj.get("qtdSacos")?.asDouble ?: 0.0,
                tempoExecucaoMin = obj.get("tempoExecucaoMin")?.asInt ?: 0,
                qtdErros = obj.get("qtdErros")?.asInt ?: 0,
                observacaoQualidade = obj.get("observacaoQualidade")?.asString ?: "",
                textoOcrBruto = texto,
                sucesso = true
            )
        } catch (e: Exception) {
            OcrScanResult(
                sucesso = false,
                erro = "Falha ao interpretar resposta da IA",
                textoOcrBruto = texto
            )
        }
    }
}
