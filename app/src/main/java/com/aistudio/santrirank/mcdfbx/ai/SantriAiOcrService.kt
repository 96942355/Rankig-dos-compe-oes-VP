package com.aistudio.santrirank.mcdfbx.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.google.firebase.vertexai.FirebaseVertexAI
import com.google.firebase.vertexai.GenerativeModel
import com.google.firebase.vertexai.ktx.generateContent
import com.google.firebase.vertexai.type.Content
import com.google.firebase.vertexai.type.GenerativeModelFutures
import com.aistudio.santrirank.mcdfbx.model.NotaSantri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.concurrent.Executors

class SantriAiOcrService private constructor(
    private val context: Context,
    private val model: GenerativeModel
) {

    companion object {
        private const val TAG = "SantriAiOcrService"
        private const val MAX_IMAGE_DIMENSION = 1024
        private const val JPEG_QUALITY = 80
        
        @Volatile private var INSTANCE: SantriAiOcrService? = null
        
        fun getInstance(context: Context): SantriAiOcrService {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildInstance(context).also { INSTANCE = it }
            }
        }
        
        private fun buildInstance(context: Context): SantriAiOcrService {
            val firebaseVertexAI = FirebaseVertexAI.getInstance()
            val model = firebaseVertexAI.generativeModel("gemini-1.5-flash")
            return SantriAiOcrService(context.applicationContext, model)
        }
    }

    suspend fun scanDocument(imageUri: Uri): Result<OcrScanResult> {
        return try {
            val bitmap = withContext(Dispatchers.IO) {
                loadAndResizeBitmap(imageUri)
            }
            
            val base64Image = bitmapToBase64(bitmap)
            
            val prompt = buildOcrPrompt()
            
            val generativeModel = GenerativeModelFutures.from(model)
            val content = Content.fromParts(
                com.google.firebase.vertexai.type.Part.fromText(prompt),
                com.google.firebase.vertexai.type.Part.fromInlineData("image/jpeg", base64Image.toByteArray())
            )
            
            val response = withContext(Dispatchers.IO) {
                generativeModel.generateContent(content).get()
            }
            
            val text = response.text ?: ""
            Log.d(TAG, "OCR Response: $text")
            
            val result = parseOcrResponse(text)
            Result.success(result)
            
        } catch (e: Exception) {
            Log.e(TAG, "OCR Error", e)
            Result.failure(OcrError("OCR_FAILED", e.message ?: "Erro desconhecido no OCR"))
        }
    }

    private fun loadAndResizeBitmap(uri: Uri): Bitmap {
        val inputStream: InputStream = context.contentResolver.openInputStream(uri)!!
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeStream(inputStream, null, options)
        inputStream.close()
        
        val scale = calculateScale(options.outWidth, options.outHeight)
        options.inJustDecodeBounds = false
        options.inSampleSize = scale
        options.inPreferredConfig = Bitmap.Config.ARGB_8888
        
        val inputStream2: InputStream = context.contentResolver.openInputStream(uri)!!
        val bitmap = BitmapFactory.decodeStream(inputStream2, null, options)
        inputStream2.close()
        
        return bitmap
    }

    private fun calculateScale(width: Int, height: Int): Int {
        val maxDim = max(width, height)
        var scale = 1
        while (maxDim / scale > MAX_IMAGE_DIMENSION) {
            scale *= 2
        }
        return scale
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, outputStream)
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }

    private fun buildOcrPrompt(): String {
        return """
            Você é um especialista em OCR para notas fiscais e romaneios de madeireira.
            Extraia os seguintes campos da imagem e retorne APENAS um JSON válido:
            
            {
                "numeroPedidoOuNota": "string - número da nota fiscal, pedido ou romaneio",
                "dataEmissao": "string - data no formato DD/MM/YYYY",
                "qtdItens": "int - quantidade de itens/SKUs diferentes",
                "qtdUnidades": "double - quantidade total de unidades",
                "volumeM3": "double - volume total em metros cúbicos (m³)",
                "areaM2": "double - área total em metros quadrados (m²)",
                "metrosLineares": "double - metros lineares totais",
                "qtdSacos": "double - quantidade de sacos/embalagens",
                "textoOcrBruto": "string - texto completo extraído para auditoria"
            }
            
            Regras:
            - Se um campo não for encontrado, use 0 para números e "" para strings
            - volumeM3, areaM2, metrosLineares podem vir de campos como "Volume", "Área", "Metragem"
            - qtdSacos pode vir de "Sacarias", "Embalagens", "PAC", "SC"
            - Procure por padrões brasileiros de nota fiscal (NF-e, NFe, Danfe, Romaneio)
            - A data pode estar como "Data Emissão", "Dt. Emissão", "Emissão"
            - Retorne APENAS o JSON, sem markdown, sem explicações
        """.trimIndent()
    }

    private fun parseOcrResponse(text: String): OcrScanResult {
        val cleanedText = text
            .trim()
            .replace("```json", "")
            .replace("```", "")
            .trim()
        
        try {
            // Simple JSON parsing without Moshi for now
            val json = android.util.JsonReader(java.io.StringReader(cleanedText))
            json.beginObject()
            
            var numero = ""
            var data = ""
            var qtdItens = 0
            var qtdUnidades = 0.0
            var volumeM3 = 0.0
            var areaM2 = 0.0
            var metrosLineares = 0.0
            var qtdSacos = 0.0
            var textoBruto = ""
            
            while (json.hasNext()) {
                val name = json.nextName()
                when (name) {
                    "numeroPedidoOuNota" -> numero = json.nextString()
                    "dataEmissao" -> data = json.nextString()
                    "qtdItens" -> qtdItens = json.nextInt()
                    "qtdUnidades" -> qtdUnidades = json.nextDouble()
                    "volumeM3" -> volumeM3 = json.nextDouble()
                    "areaM2" -> areaM2 = json.nextDouble()
                    "metrosLineares" -> metrosLineares = json.nextDouble()
                    "qtdSacos" -> qtdSacos = json.nextDouble()
                    "textoOcrBruto" -> textoBruto = json.nextString()
                    else -> json.skipValue()
                }
            }
            json.endObject()
            json.close()
            
            return OcrScanResult(
                numeroPedidoOuNota = numero,
                dataEmissao = data,
                qtdItens = qtdItens,
                qtdUnidades = qtdUnidades,
                volumeM3 = volumeM3,
                areaM2 = areaM2,
                metrosLineares = metrosLineares,
                qtdSacos = qtdSacos,
                textoOcrBruto = textoBruto
            )
        } catch (e: Exception) {
            // Fallback: try regex extraction from raw text
            return extractWithRegex(text)
        }
    }

    private fun extractWithRegex(text: String): OcrScanResult {
        val patterns = mapOf(
            "numero" to """(?i)(?:NF-?e|NFe|Danfe|Romaneio|Pedido|Nota)[\s:]*([A-Z0-9\.\-/]+)""".toRegex(),
            "data" to """(?i)(?:Data|Dt\.?|Emissão)[\s:]*(\d{2}[\/\-]\d{2}[\/\-]\d{4})""".toRegex(),
            "volume" to """(?i)(?:Volume|m³|m3)[\s:]*([\d.,]+)""".toRegex(),
            "area" to """(?i)(?:Área|Area|m²|m2)[\s:]*([\d.,]+)""".toRegex(),
            "metros" to """(?i)(?:Metros?|Linear|ml)[\s:]*([\d.,]+)""".toRegex(),
            "sacos" to """(?i)(?:Sacarias?|Sacos?|Embalagens?|PAC|SC)[\s:]*([\d.,]+)""".toRegex()
        )
        
        fun extractDouble(pattern: Regex, default: Double = 0.0): Double {
            return pattern.find(text)?.groupValues?.get(1)?.replace(",", ".")?.toDoubleOrNull() ?: default
        }
        
        fun extractInt(pattern: Regex, default: Int = 0): Int {
            return pattern.find(text)?.groupValues?.get(1)?.toIntOrNull() ?: default
        }
        
        fun extractString(pattern: Regex, default: String = ""): String {
            return pattern.find(text)?.groupValues?.get(1) ?: default
        }
        
        return OcrScanResult(
            numeroPedidoOuNota = extractString(patterns["numero"]!!),
            dataEmissao = extractString(patterns["data"]!!),
            qtdItens = extractInt("""(?i)(?:Itens?|SKUs?|Produtos?)[\s:]*(\d+)""".toRegex()),
            qtdUnidades = extractDouble("""(?i)(?:Unidades?|Qtd|Quantidade)[\s:]*([\d.,]+)""".toRegex()),
            volumeM3 = extractDouble(patterns["volume"]!!),
            areaM2 = extractDouble(patterns["area"]!!),
            metrosLineares = extractDouble(patterns["metros"]!!),
            qtdSacos = extractDouble(patterns["sacos"]!!),
            textoOcrBruto = text
        )
    }
}

sealed class Result<out T> {
    data class Success<out T>(val value: T) : Result<T>()
    data class Failure(val error: OcrError) : Result<Nothing>()
    
    companion object {
        fun <T> success(value: T): Result<T> = Success(value)
        fun <T> failure(error: OcrError): Result<T> = Failure(error)
    }
    
    fun isSuccess(): Boolean = this is Success<*>
    fun isFailure(): Boolean = this is Failure
    
    fun getOrNull(): T? = when (this) {
        is Success -> value
        is Failure -> null
    }
    
    fun getErrorOrNull(): OcrError? = when (this) {
        is Failure -> error
        is Success -> null
    }
}