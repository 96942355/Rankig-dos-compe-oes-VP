package com.aistudio.santrirank.mcdfbx.data

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.aistudio.santrirank.mcdfbx.model.*
import com.aistudio.santrirank.mcdfbx.security.LoginGuard
import com.aistudio.santrirank.mcdfbx.security.PasswordHasher
import kotlinx.coroutines.withContext
import java.util.*

/**
 * Repositório único que expõe CRUD completo, seed inicial, autenticação segura,
 * anti-duplicidade de notas, ajuste ADM e importação CSV.
 * Todas as operações de escrita/leitura são suspend functions chamadas do ViewModel.
 */
class SantriRepository private constructor(
    private val colaboradorDao: ColaboradorDao,
    private val notaSantriDao: NotaSantriDao,
    private val observacaoEquipeDao: ObservacaoEquipeDao,
    private val auditLogDao: AuditLogDao,
    private val scoringWeightsDao: ScoringWeightsDao,
    private val userWorkspaceDao: UserWorkspaceDao,
    private val appUserDao: AppUserDao
) {

    companion object {
        @Volatile private var INSTANCE: SantriRepository? = null

        fun getInstance(context: Context): SantriRepository {
            return INSTANCE ?: synchronized(this) {
                val db = SantriDatabase.getDatabase(context)
                SantriRepository(
                    db.colaboradorDao(),
                    db.notaSantriDao(),
                    db.observacaoEquipeDao(),
                    db.auditLogDao(),
                    db.scoringWeightsDao(),
                    db.userWorkspaceDao(),
                    db.appUserDao()
                ).also { INSTANCE = it }
            }
        }
    }

    // =========================================================================
    // COLABORADORES
    // =========================================================================

    suspend fun getAllColaboradores(): List<Colaborador> = colaboradorDao.getAll()

    suspend fun getActiveColaboradores(): List<Colaborador> = colaboradorDao.getActive()

    suspend fun searchColaboradores(query: String): List<Colaborador> =
        colaboradorDao.search("%$query%")

    suspend fun getColaboradorById(id: Long): Colaborador? = colaboradorDao.findById(id)

    suspend fun insertColaborador(colaborador: Colaborador): Long =
        colaboradorDao.insert(colaborador)

    suspend fun updateColaborador(colaborador: Colaborador): Int =
        colaboradorDao.update(colaborador)

    suspend fun deleteColaborador(id: Long) = colaboradorDao.deleteById(id)

    // =========================================================================
    // NOTAS SANTRI
    // =========================================================================

    suspend fun getAllNotas(): List<NotaSantri> = notaSantriDao.getAll()

    suspend fun getNotasByColaborador(colaboradorId: Long): List<NotaSantri> =
        notaSantriDao.getByColaborador(colaboradorId)

    suspend fun getNotasByStatus(status: String): List<NotaSantri> =
        notaSantriDao.getByStatus(status)

    suspend fun getNotasByDateRange(start: Long, end: Long): List<NotaSantri> =
        notaSantriDao.getByDateRange(start, end)

    suspend fun insertNota(nota: NotaSantri): Long = notaSantriDao.insert(nota)

    suspend fun updateNota(nota: NotaSantri): Int = notaSantriDao.update(nota)

    suspend fun getNotaById(id: Long): NotaSantri? = notaSantriDao.findById(id)

    /** Verifica anti-duplicidade antes de salvar uma nova nota. */
    suspend fun isNotaDuplicata(numeroNota: String, fotoHash: String): Boolean {
        val existentes = notaSantriDao.getAll()
        return existentes.any { it.numeroNotaSantri == numeroNota } ||
            existentes.any { it.fotoHashSha256.isNotEmpty() && it.fotoHashSha256 == fotoHash }
    }

    // =========================================================================
    // OBSERVAÇÕES DA EQUIPE
    // =========================================================================

    suspend fun getObservacoesByColaborador(colaboradorId: Long): List<ObservacaoEquipe> =
        observacaoEquipeDao.getByColaborador(colaboradorId)

    suspend fun insertObservacao(obs: ObservacaoEquipe): Long =
        observacaoEquipeDao.insert(obs)

    // =========================================================================
    // AUDIT LOG
    // =========================================================================

    suspend fun insertAuditLog(
        actor: String,
        action: TipoAcaoAuditoria,
        targetId: Long,
        previous: String,
        novo: String,
        reason: String
    ): Long {
        return auditLogDao.insert(
            AuditLog(
                actorUsername = actor,
                actionType = action.name,
                targetId = targetId,
                previousValue = previous,
                newValue = novo,
                reason = reason,
                createdAt = Date()
            )
        )
    }

    suspend fun getRecentAuditLogs(limit: Int = 50): List<AuditLog> =
        auditLogDao.getRecent(limit)

    // =========================================================================
    // PESOS E WORKSPACE
    // =========================================================================

    suspend fun getScoringWeights(): ScoringWeights =
        scoringWeightsDao.getLatest() ?: ScoringWeights()

    suspend fun saveScoringWeights(weights: ScoringWeights): Long =
        scoringWeightsDao.insert(weights)

    suspend fun getUserWorkspace(): UserWorkspace =
        userWorkspaceDao.getLatest() ?: UserWorkspace()

    suspend fun saveUserWorkspace(workspace: UserWorkspace): Long =
        userWorkspaceDao.insert(workspace)

    // =========================================================================
    // AUTENTICAÇÃO SEGURA
    // =========================================================================

    suspend fun authenticate(username: String, password: String): com.aistudio.santrirank.mcdfbx.model.AuthResult {
        val user = appUserDao.findByUsername(username) ?: return com.aistudio.santrirank.mcdfbx.model.AuthResult.Error("Usuário não encontrado")

        val lockSeconds = LoginGuard().isLocked(user)
        if (lockSeconds != null) {
            return com.aistudio.santrirank.mcdfbx.model.AuthResult.Locked(lockSeconds)
        }

        val senhaValida = PasswordHasher.verify(password, user.passwordHash)
        if (!senhaValida) {
            val atualizado = LoginGuard().registerFailure(user)
            appUserDao.update(atualizado)
            return com.aistudio.santrirank.mcdfbx.model.AuthResult.Error("Senha inválida")
        }

        val role = UsuarioRole.valueOf(user.role)
        val resetado = LoginGuard().reset(user)
        appUserDao.update(resetado)
        return com.aistudio.santrirank.mcdfbx.model.AuthResult.Success(username, role, user.primeiroAcesso)
    }

    suspend fun getUserRole(username: String): UsuarioRole? {
        val user = appUserDao.findByUsername(username)
        return if (user != null) UsuarioRole.valueOf(user.role) else null
    }

    // =========================================================================
    // SEED INICIAL (primeira execução)
    // =========================================================================

    suspend fun seedIfEmpty() {
        if (colaboradorDao.getAll().isNotEmpty()) return

        val pesos = ScoringWeights(
            ptsNota = 10.0, ptsItemSku = 2.0, ptsUnidade = 1.0, ptsM3 = 50.0,
            ptsM2 = 5.0, ptsMl = 3.0, ptsSaco = 4.0,
            bonusMixItens = 20.0, bonusCargaM3 = 30.0, penalidadeErro = 5.0,
            metaDiariaPontos = 100.0
        )
        scoringWeightsDao.insert(pesos)

        val workspace = UserWorkspace(
            userId = "workspace_001",
            companyName = "Madeireira Campeão da Construção • Brasília-DF",
            managerPinHash = PasswordHasher.hash("2026"),
            metaSemanalUnidade = 500.0
        )
        userWorkspaceDao.insert(workspace)

        // ADM-001 (ADMIN, senha Campeao@2026)
        val admin = AppUser(
            username = "ADM-001",
            passwordHash = PasswordHasher.hash("Campeao@2026"),
            role = UsuarioRole.ADMIN.name
        )
        appUserDao.insert(admin)

        // MAT-104 (OPERADOR, senha 1042026)
        val operador = AppUser(
            username = "MAT-104",
            passwordHash = PasswordHasher.hash("1042026"),
            role = UsuarioRole.OPERADOR.name
        )
        appUserDao.insert(operador)

        // Colaboradores reais da unidade Brasília-DF
        val nomes = listOf(
            "Rafael Souza", "Camila Ferreira", "Lucas Mendes", "Juliana Rocha",
            "Bruno Almeida", "Patrícia Lima", "Diego Costa"
        )
        val codigos = listOf("MAT-001", "MAT-002", "MAT-003", "MAT-004", "MAT-005", "MAT-006", "MAT-007")
        val cargos = listOf("Mestre", "Ouro", "Prata", "Ouro", "Prata", "Bronze", "Bronze")
        val setores = listOf("Pátio & Corte", "Expedição", "Balcão Brasília", "Pátio & Corte", "Expedição", "Balcão Brasília", "Pátio & Corte")
        val situacoes = listOf("ATIVO", "ATIVO", "ATIVO", "ATIVO", "ATIVO", "FERIAS", "ATIVO")

        val colaboradores = nomes.indices.map { i ->
            Colaborador(
                userId = codigos[i],
                nome = nomes[i],
                codigoSantri = codigos[i],
                senhaHash = PasswordHasher.hash("123456"),
                cargo = cargos[i],
                setor = setores[i],
                situacao = situacoes[i],
                diasTrabalhados = (20 + i * 3),
                pontosAjusteAdm = (i * 50.0),
                ativo = true,
                createdAt = Date(),
                updatedAt = Date()
            )
        }
        colaboradorDao.insertAll(colaboradores)

        // Notas de exemplo para popular o ranking
        val agora = System.currentTimeMillis()
        val notas = mutableListOf<NotaSantri>()
        for (i in colaboradores.indices) {
            for (j in 0 until 3) {
                notas.add(NotaSantri(
                    userId = codigos[i],
                    numeroNotaSantri = "NF-${codigos[i]}-${j + 1}00",
                    mesReferencia = "11/2026",
                    colaboradorId = colaboradores[i].id,
                    colaboradorNome = nomes[i],
                    dataEmissao = Date(agora - (j * 86400000)),
                    qtdItens = 8 + (i * 2) + j,
                    qtdUnidades = (15.0 + i * 3.0 + j),
                    volumeM3 = (1.5 + i * 0.5 + j * 0.3),
                    areaM2 = (20.0 + i * 5.0),
                    metrosLineares = (10.0 + i * 2.0),
                    qtdSacos = (5.0 + i * 1.0),
                    tempoExecucaoMin = (120 + i * 10),
                    qtdErros = if (i == 6) 2 else 0,
                    observacaoQualidade = "Nota de exemplo $j",
                    origemRegistro = "OCR_FOTO",
                    pontuacaoTotal = 0.0, // será recalculado
                    textoOcrBruto = "Texto OCR bruto da nota $j",
                    fotoUri = "",
                    fotoHashSha256 = "",
                    statusAuditoria = "APROVADO",
                    createdAt = Date(agora - (j * 86400000)),
                    updatedAt = Date(agora - (j * 86400000))
                ))
            }
        }
        notaSantriDao.insertAll(notas)
    }

    suspend fun clearAllData() {
        colaboradorDao.deleteAll()
        notaSantriDao.deleteAll()
        observacaoEquipeDao.deleteAll()
        auditLogDao.deleteAll()
        scoringWeightsDao.deleteAll()
        userWorkspaceDao.deleteAll()
        appUserDao.deleteAll()
    }

    // =========================================================================
    // ESTORNO DE NOTA (ADM)
    // =========================================================================

    /** Estorna uma nota: remove seus pontos do colaborador, registra motivo e auditoria. */
    suspend fun estornarNota(notaId: Long, motivo: String, actor: String) {
        val nota = notaSantriDao.findById(notaId) ?: return
        val anteriorStatus = nota.statusAuditoria
        val anteriorPontos = nota.pontuacaoTotal

        // Marca nota como estornada e zera pontuação
        val estornada = nota.copy(
            statusAuditoria = com.aistudio.santrirank.mcdfbx.model.StatusAuditoria.REVISAR.name,
            pontuacaoTotal = 0.0,
            updatedAt = Date()
        )
        notaSantriDao.update(estornada)

        // Desconta os pontos do colaborador (ajuste ADM negativo)
        val c = colaboradorDao.findById(nota.colaboradorId)
        if (c != null) {
            val pontosAntes = c.pontosAjusteAdm
            val atualizado = c.copy(
                pontosAjusteAdm = (c.pontosAjusteAdm - anteriorPontos).coerceAtLeast(0.0),
                updatedAt = Date()
            )
            colaboradorDao.update(atualizado)
        }

        // Auditoria
        auditLogDao.insert(
            com.aistudio.santrirank.mcdfbx.model.AuditLog(
                actorUsername = actor,
                actionType = TipoAcaoAuditoria.REVISAO_NOTA.name,
                targetId = notaId,
                previousValue = "status=$anteriorStatus pontos=$anteriorPontos",
                newValue = "status=REVISAR pontos=0 motivo=$motivo",
                reason = "Estorno de nota: $motivo",
                createdAt = Date()
            )
        )
    }

    // =========================================================================
    // TROCA DE SENHA PRIMEIRO ACESSO
    // =========================================================================

    /** Altera a senha de um usuário no primeiro acesso e marca o flag como concluído. */
    suspend fun trocarSenhaPrimeiroAcesso(username: String, novaSenha: String) {
        val user = appUserDao.findByUsername(username) ?: return
        val atualizado = user.copy(
            passwordHash = PasswordHasher.hash(novaSenha),
            primeiroAcesso = false
        )
        appUserDao.update(atualizado)
    }

    /** Marca o primeiro acesso como concluído (sem alterar senha). */
    suspend fun concluirPrimeiroAcesso(username: String) {
        val user = appUserDao.findByUsername(username) ?: return
        val atualizado = user.copy(primeiroAcesso = false)
        appUserDao.update(atualizado)
    }

    // =========================================================================
    // BACKUP / RESTAURAÇÃO CRIPTOGRAFADO DO BANCO (ADM)
    // =========================================================================

    /** Exporta o arquivo do banco Room criptografado para o diretório de Downloads. */
    suspend fun backupDatabase(context: android.content.Context): java.io.File? {
        val dbFile = context.getDatabasePath("santri_ranking.db")
        if (!dbFile.exists()) return null
        val pastaDownloads = context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS)
        val arquivoSaida = java.io.File(pastaDownloads, "backup_santri_${java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.getDefault()).format(java.util.Date())}.enc")
        try {
            criptografarArquivo(dbFile, arquivoSaida, "SantriBackup2026!")
            return arquivoSaida
        } catch (e: Exception) {
            return null
        }
    }

    /** Restaura o banco a partir de um arquivo de backup criptografado. */
    suspend fun restaurarDatabase(context: android.content.Context, arquivo: java.io.File): Boolean {
        val dbFile = context.getDatabasePath("santri_ranking.db")
        try {
            descriptografarArquivo(arquivo, dbFile, "SantriBackup2026!")
            return true
        } catch (e: Exception) {
            return false
        }
    }

    private fun criptografarArquivo(origem: java.io.File, destino: java.io.File, senha: String) {
        val chave = javax.crypto.spec.SecretKeySpec(senha.toByteArray(Charsets.UTF_8), "AES")
        val cifrador = javax.crypto.Cipher.getInstance("AES/ECB/PKCS5Padding")
        cifrador.init(javax.crypto.Cipher.ENCRYPT_MODE, chave)
        java.io.FileInputStream(origem).use { entrada ->
            destino.outputStream().use { saida ->
                saida.write(cifrador.doFinal(entrada.readBytes()))
            }
        }
    }

    private fun descriptografarArquivo(origem: java.io.File, destino: java.io.File, senha: String) {
        val chave = javax.crypto.spec.SecretKeySpec(senha.toByteArray(Charsets.UTF_8), "AES")
        val cifrador = javax.crypto.Cipher.getInstance("AES/ECB/PKCS5Padding")
        cifrador.init(javax.crypto.Cipher.DECRYPT_MODE, chave)
        origem.inputStream().use { entrada ->
            destino.outputStream().use { saida -> saida.write(cifrador.doFinal(entrada.readBytes())) }
        }
    }
}
