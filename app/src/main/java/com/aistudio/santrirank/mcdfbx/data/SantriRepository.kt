package com.aistudio.santrirank.mcdfbx.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.aistudio.santrirank.mcdfbx.ai.OcrScanResult
import com.aistudio.santrirank.mcdfbx.ai.SantriAiOcrService
import com.aistudio.santrirank.mcdfbx.model.AppUser
import com.aistudio.santrirank.mcdfbx.model.Colaborador
import com.aistudio.santrirank.mcdfbx.model.NotaSantri
import com.aistudio.santrirank.mcdfbx.model.ScoringWeights
import com.aistudio.santrirank.mcdfbx.model.SantriScoreCalculator
import com.aistudio.santrirank.mcdfbx.model.UserWorkspace
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class SantriRepository(
    private val context: Context,
    private val database: SantriDatabase
) {

    private val colaboradorDao = database.colaboradorDao()
    private val notaDao = database.notaSantriDao()
    private val weightsDao = database.scoringWeightsDao()
    private val workspaceDao = database.userWorkspaceDao()
    private val userDao = database.appUserDao()
    private val ocrService = SantriAiOcrService.getInstance(context)

    // Colaboradores
    fun getColaboradoresFlow(userId: String) = colaboradorDao.getAllByUserId(userId)
    fun getActiveColaboradoresFlow(userId: String) = colaboradorDao.getActiveByUserId(userId)

    suspend fun getColaboradorById(id: String): Colaborador? = colaboradorDao.getById(id)
    suspend fun findColaboradorByCredentials(codigo: String, senha: String, userId: String): Colaborador? =
        colaboradorDao.findByCredentials(codigo, senha, userId)

    suspend fun insertColaborador(colaborador: Colaborador) = colaboradorDao.insert(colaborador)
    suspend fun insertColaboradores(colaboradores: List<Colaborador>) = colaboradorDao.insertAll(colaboradores)
    suspend fun updateColaborador(colaborador: Colaborador) = colaboradorDao.update(colaborador)
    suspend fun deleteColaborador(colaborador: Colaborador) = colaboradorDao.delete(colaborador)
    suspend fun deleteColaboradoresByUserId(userId: String) = colaboradorDao.deleteByUserId(userId)

    // Notas
    fun getNotasFlow(userId: String) = notaDao.getAllByUserId(userId)
    fun getApprovedNotasFlow(userId: String) = notaDao.getApprovedByUserId(userId)
    fun getNotasByColaboradorFlow(colaboradorId: String) = notaDao.getByColaboradorId(colaboradorId)

    suspend fun getNotaById(id: String): NotaSantri? = notaDao.getById(id)
    suspend fun findNotaByNumero(numero: String, userId: String): NotaSantri? = notaDao.findByNumeroNota(numero, userId)

    suspend fun insertNota(nota: NotaSantri) = notaDao.insert(nota)
    suspend fun insertNotas(notas: List<NotaSantri>) = notaDao.insertAll(notas)
    suspend fun updateNota(nota: NotaSantri) = notaDao.update(nota)
    suspend fun deleteNota(nota: NotaSantri) = notaDao.delete(nota)
    suspend fun deleteNotasByUserId(userId: String) = notaDao.deleteByUserId(userId)

    suspend fun countApprovedNotas(userId: String) = notaDao.countApprovedByUserId(userId)
    suspend fun sumApprovedVolume(userId: String) = notaDao.sumVolumeByUserId(userId) ?: 0.0
    suspend fun sumApprovedPoints(userId: String) = notaDao.sumPointsByUserId(userId) ?: 0.0

    // Scoring Weights
    fun getWeightsFlow() = weightsDao.getDefault()
    
    suspend fun getWeights(): ScoringWeights {
        return weightsDao.getDefaultSync() ?: ScoringWeights().also { weightsDao.insert(it) }
    }

    suspend fun updateWeights(weights: ScoringWeights) = weightsDao.update(weights)

    // User Workspace
    fun getWorkspaceFlow() = workspaceDao.getWorkspace()
    
    suspend fun getWorkspace(): UserWorkspace {
        return workspaceDao.getWorkspaceSync() ?: UserWorkspace(
            userId = "default",
            companyName = "Madeireira Campeão da Construção",
            managerPin = "1234"
        ).also { workspaceDao.insert(it) }
    }

    suspend fun updateWorkspace(workspace: UserWorkspace) = workspaceDao.update(workspace)

    // App Users
    suspend fun findUserByUsername(username: String): AppUser? = userDao.findByUsername(username)
    suspend fun findUserByCredentials(username: String, password: String): AppUser? = 
        userDao.findByCredentials(username, password)
    fun getAllUsersFlow() = userDao.getAll()
    suspend fun insertUser(user: AppUser) = userDao.insert(user)
    suspend fun updateUser(user: AppUser) = userDao.update(user)
    suspend fun deleteUser(user: AppUser) = userDao.delete(user)

    // Authentication
    suspend fun authenticateColaborador(codigoSantri: String, senha: String, userId: String): Colaborador? {
        return colaboradorDao.findByCredentials(codigoSantri, senha, userId)
    }

    suspend fun authenticateAdmin(username: String, password: String): AppUser? {
        return userDao.findByCredentials(username, password).also { user ->
            if (user != null && user.role != "ADMIN") {
                throw SecurityException("Acesso negado: usuário não é administrador")
            }
        }
    }

    // OCR
    suspend fun scanDocument(imageUri: Uri) = ocrService.scanDocument(imageUri)

    // CSV Import
    suspend fun importCsv(csvContent: String, userId: String): ImportResult {
        return withContext(Dispatchers.IO) {
            val lines = csvContent.lines().toList()
            if (lines.isEmpty()) return@withContext ImportResult(0, 0, "Arquivo vazio")

            val headers = parseCsvLine(lines[0]).map { it.trim().lowercase(Locale.getDefault()) }
            val columnMap = buildColumnMap(headers)
            
            if (!columnMap.containsKey("nota") || !columnMap.containsKey("colaborador")) {
                return@withContext ImportResult(0, 0, "Headers obrigatórios não encontrados: nota, colaborador")
            }

            val colaboradores = getColaboradoresSync(userId).associateBy { it.codigoSantri }
            val weights = getWeights()
            var imported = 0
            var skipped = 0
            val errors = mutableListOf<String>()

            database.withTransaction {
                for (line in lines.drop(1)) {
                    if (line.trim().isEmpty()) continue

                    val values = parseCsvLine(line)
                    if (values.size < headers.size) {
                        skipped++
                        continue
                    }

                    fun valueAt(key: String): String? = columnMap[key]?.let { values.getOrNull(it) }

                    val numeroNota = values[columnMap["nota"]!!]?.trim() ?: ""
                    val colaboradorCodigo = values[columnMap["colaborador"]!!]?.trim() ?: ""

                    if (numeroNota.isEmpty() || colaboradorCodigo.isEmpty()) {
                        skipped++
                        continue
                    }

                    val existingNota = notaDao.findByNumeroNota(numeroNota, userId)
                    if (existingNota != null) {
                        skipped++
                        continue
                    }

                    val colaborador = colaboradores[colaboradorCodigo]
                    if (colaborador == null) {
                        errors.add("Colaborador não encontrado: $colaboradorCodigo")
                        skipped++
                        continue
                    }

                    val qtdItens = valueAt("itens")?.toIntOrNull() ?: 0
                    val qtdUnidades = valueAt("unidades")?.toDoubleOrNull() ?: 0.0
                    val volumeM3 = valueAt("volume")?.toDoubleOrNull() ?: 0.0
                    val areaM2 = valueAt("area")?.toDoubleOrNull() ?: 0.0
                    val metrosLineares = valueAt("metros")?.toDoubleOrNull() ?: 0.0
                    val qtdSacos = valueAt("sacos")?.toDoubleOrNull() ?: 0.0
                    val qtdErros = valueAt("erros")?.toIntOrNull() ?: 0
                    val observacao = valueAt("obs") ?: ""
                    val dataEmissao = valueAt("data") ?: SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                    val mesReferencia = SimpleDateFormat("MM/yyyy", Locale.getDefault()).format(Date())

                    val breakdown = SantriScoreCalculator.calculate(
                        qtdItens, qtdUnidades, volumeM3, areaM2, metrosLineares, qtdSacos,
                        weights, qtdErros
                    )

                    val nota = NotaSantri.create(
                        userId = userId,
                        numeroNotaSantri = numeroNota,
                        mesReferencia = mesReferencia,
                        colaboradorId = colaborador.id,
                        colaboradorNome = colaborador.nome,
                        dataEmissao = dataEmissao,
                        qtdItens = qtdItens,
                        qtdUnidades = qtdUnidades,
                        volumeM3 = volumeM3,
                        areaM2 = areaM2,
                        metrosLineares = metrosLineares,
                        qtdSacos = qtdSacos,
                        tempoExecucaoMin = 0.0,
                        qtdErros = qtdErros,
                        observacaoQualidade = observacao,
                        origemRegistro = "IMPORT_CSV",
                        pontuacaoTotal = breakdown.total,
                        textoOcrBruto = "",
                        fotoUri = ""
                    )

                    notaDao.insert(nota)
                    imported++
                }
            }

            ImportResult(imported, skipped, if (errors.isEmpty()) "Sucesso" else errors.joinToString("; "))
        }
    }

    private suspend fun getColaboradoresSync(userId: String): List<Colaborador> {
        return colaboradorDao.getAllByUserId(userId).first()
    }

    private fun parseCsvLine(line: String): List<String> {
        val delimiter = if (line.count { it == ';' } > line.count { it == ',' }) ';' else ','
        return line.split(delimiter).map { it.trim().removeSurrounding("\"") }
    }

    private fun buildColumnMap(headers: List<String>): Map<String, Int> {
        val map = mutableMapOf<String, Int>()
        headers.forEachIndexed { index, header ->
            when {
                header.contains("nota") || header.contains("pedido") || header.contains("romaneio") -> map["nota"] = index
                header.contains("colaborador") || header.contains("matricula") || header.contains("funcionario") -> map["colaborador"] = index
                header.contains("item") || header.contains("sku") -> map["itens"] = index
                header.contains("unid") || header.contains("qtd") || header.contains("quantidade") -> map["unidades"] = index
                header.contains("volume") || header.contains("m3") || header.contains("m³") -> map["volume"] = index
                header.contains("área") || header.contains("area") || header.contains("m2") || header.contains("m²") -> map["area"] = index
                header.contains("metro") || header.contains("linear") -> map["metros"] = index
                header.contains("saco") || header.contains("embal") || header.contains("pac") -> map["sacos"] = index
                header.contains("erro") -> map["erros"] = index
                header.contains("obs") || header.contains("observa") -> map["obs"] = index
                header.contains("data") -> map["data"] = index
            }
        }
        return map
    }

    // Export
    data class ExportData(
        val colaboradores: List<Colaborador>,
        val notas: List<NotaSantri>,
        val weights: ScoringWeights,
        val workspace: UserWorkspace
    )

    suspend fun getExportData(userId: String): ExportData {
        val colaboradores = getColaboradoresSync(userId)
        val notas = notaDao.getAllByUserId(userId).first()
        val weights = getWeights()
        val workspace = getWorkspace()
        return ExportData(colaboradores, notas, weights, workspace)
    }

    data class ImportResult(
        val imported: Int,
        val skipped: Int,
        val message: String
    )

    // Seed data para demonstração inicial
    suspend fun seedIfEmpty() {
        val existentes = colaboradorDao.getAllByUserId("default").first()
        if (existentes.isNotEmpty()) return

        val colaboradores = listOf(
            Colaborador(
                userId = "default",
                nome = "Carlos Silva",
                codigoSantri = "MAT-101",
                senhaAcesso = "1234",
                cargo = "Líder de Pátio",
                setor = "Pátio & Corte",
                situacao = "ATIVO",
                ativo = true,
                pontosSemana = 4200,
                volumeM3 = 185.5,
                pesoKg = 78,
                notas = 14,
                tier = "Ouro",
                diasTrabalhados = 22,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            Colaborador(
                userId = "default",
                nome = "Ana Pereira",
                codigoSantri = "MAT-102",
                senhaAcesso = "1234",
                cargo = "Operadora de Empilhadeira",
                setor = "Expedição",
                situacao = "ATIVO",
                ativo = true,
                pontosSemana = 3800,
                volumeM3 = 162.0,
                pesoKg = 65,
                notas = 12,
                tier = "Ouro",
                diasTrabalhados = 21,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            Colaborador(
                userId = "default",
                nome = "João Santos",
                codigoSantri = "MAT-103",
                senhaAcesso = "1234",
                cargo = "Auxiliar de Estoque",
                setor = "Balcão Brasília",
                situacao = "ATIVO",
                ativo = true,
                pontosSemana = 2100,
                volumeM3 = 89.0,
                pesoKg = 82,
                notas = 8,
                tier = "Prata",
                diasTrabalhados = 20,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            Colaborador(
                userId = "default",
                nome = "Mariana Costa",
                codigoSantri = "MAT-104",
                senhaAcesso = "1234",
                cargo = "Conferente",
                setor = "Pátio & Corte",
                situacao = "ATIVO",
                ativo = true,
                pontosSemana = 1650,
                volumeM3 = 67.5,
                pesoKg = 60,
                notas = 6,
                tier = "Bronze",
                diasTrabalhados = 18,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            Colaborador(
                userId = "default",
                nome = "Roberto Lima",
                codigoSantri = "MAT-105",
                senhaAcesso = "1234",
                cargo = "Motorista",
                setor = "Expedição",
                situacao = "ATIVO",
                ativo = true,
                pontosSemana = 950,
                volumeM3 = 45.0,
                pesoKg = 90,
                notas = 4,
                tier = "Bronze",
                diasTrabalhados = 15,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        )
        colaboradorDao.insertAll(colaboradores)

        // Nota administrativa (ADM)
        val appUser = AppUser(
            username = "ADM-001",
            password = "admin123",
            role = "ADMIN"
        )
        userDao.insert(appUser)

        val userOp = AppUser(
            username = "MAT-101",
            password = "1234",
            role = "OPERADOR"
        )
        userDao.insert(userOp)
    }
}