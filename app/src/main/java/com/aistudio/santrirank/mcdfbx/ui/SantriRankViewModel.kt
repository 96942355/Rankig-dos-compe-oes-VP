package com.aistudio.santrirank.mcdfbx.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.santrirank.mcdfbx.data.SantriRepository
import com.aistudio.santrirank.mcdfbx.model.*
import com.aistudio.santrirank.mcdfbx.security.AuthSession
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.Date

/**
 * ViewModel com StateFlow reativo e ações ADM/Operador.
 * Expõe estado de autenticação, ranking, colaboradores, notas e auditoria.
 */
class SantriRankViewModel(
    private val app: Application,
    private val repository: SantriRepository
) : AndroidViewModel(app) {

    private val authSession = AuthSession(app)

    // =========================================================================
    // ESTADO DE AUTENTICAÇÃO
    // =========================================================================

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    private val _currentUser = MutableStateFlow<String?>(null)
    val currentUser: StateFlow<String?> = _currentUser.asStateFlow()

    private val _currentRole = MutableStateFlow<UsuarioRole?>(null)
    val currentRole: StateFlow<UsuarioRole?> = _currentRole.asStateFlow()

    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired: StateFlow<Boolean> = _sessionExpired.asStateFlow()

    private val _primeiroAcesso = MutableStateFlow(false)
    val primeiroAcesso: StateFlow<Boolean> = _primeiroAcesso.asStateFlow()

    // =========================================================================
    // ESTADO DE DADOS
    // =========================================================================

    private val _colaboradores = MutableStateFlow<List<Colaborador>>(emptyList())
    val colaboradores: StateFlow<List<Colaborador>> = _colaboradores.asStateFlow()

    private val _notas = MutableStateFlow<List<NotaSantri>>(emptyList())
    val notas: StateFlow<List<NotaSantri>> = _notas.asStateFlow()

    private val _ranking = MutableStateFlow<List<RankingEntry>>(emptyList())
    val ranking: StateFlow<List<RankingEntry>> = _ranking.asStateFlow()

    private val _weights = MutableStateFlow<ScoringWeights>(ScoringWeights())
    val weights: StateFlow<ScoringWeights> = _weights.asStateFlow()

    private val _workspace = MutableStateFlow<UserWorkspace>(UserWorkspace())
    val workspace: StateFlow<UserWorkspace> = _workspace.asStateFlow()

    private val _auditLogs = MutableStateFlow<List<AuditLog>>(emptyList())
    val auditLogs: StateFlow<List<AuditLog>> = _auditLogs.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun setError(message: String?) {
        _error.value = message
    }

    init {
        viewModelScope.launch {
            _loading.value = true
            try {
                repository.seedIfEmpty()
                carregarDados()
                _isAuthenticated.value = authSession.isAuthenticated()
                _currentUser.value = authSession.currentUsername()
                _currentRole.value = authSession.currentRole()
            } finally {
                _loading.value = false
            }
        }
    }

    private fun carregarDados() = viewModelScope.launch {
        try {
            _colaboradores.value = repository.getActiveColaboradores()
            _notas.value = repository.getAllNotas()
            _weights.value = repository.getScoringWeights()
            _workspace.value = repository.getUserWorkspace()
            _auditLogs.value = repository.getRecentAuditLogs(50)
            _ranking.value = calcularRanking()
        } catch (e: Exception) {
            _error.value = e.message
        }
    }

    /** Recalcula o ranking com base nos colaboradores e notas atuais. */
    fun calcularRanking(): List<RankingEntry> {
        val colList = _colaboradores.value
        val notasList = _notas.value
        val pesos = _weights.value
        val notasPorColab = notasList.groupBy { it.colaboradorId }
        return colList.map { c ->
            val colNotas = (notasPorColab[c.id] ?: emptyList()).filter {
                it.statusAuditoria == StatusAuditoria.APROVADO.name
            }
            val pontos = colNotas.sumOf { it.pontuacaoTotal } + c.pontosAjusteAdm
            val volume = colNotas.sumOf { it.volumeM3 }
            RankingEntry(
                posicao = 0,
                colaboradorId = c.id,
                nome = c.nome,
                cargo = c.cargo,
                setor = c.setor,
                situacao = c.situacao,
                pontos = pontos,
                volumeM3 = volume,
                qtdNotas = colNotas.size,
                tier = SantriScoreCalculator.tierFor(pontos),
                avatarIniciais = SantriScoreCalculator.iniciaisAvatar(c.nome)
            )
        }.sortedByDescending { it.pontos }.withIndex().map { (i, e) ->
            e.copy(posicao = i + 1)
        }
    }

    // =========================================================================
    // AUTOENTICAÇÃO
    // =========================================================================

    fun login(username: String, password: String) = viewModelScope.launch {
        _loading.value = true
        try {
            val resultado = repository.authenticate(username, password)
            when (resultado) {
                is AuthResult.Success -> {
                    authSession.start(resultado.username, resultado.role, "token_${System.currentTimeMillis()}")
                    _isAuthenticated.value = true
                    _currentUser.value = resultado.username
                    _currentRole.value = resultado.role
                    _primeiroAcesso.value = resultado.primeiroAcesso
                    authSession.touch()
                    carregarDados()
                }
                is AuthResult.Error -> _error.value = resultado.message
                is AuthResult.Locked -> _error.value = "Conta bloqueada. Tente novamente em ${resultado.secondsRemaining}s"
            }
        } finally {
            _loading.value = false
        }
    }

    fun logout() = viewModelScope.launch {
        authSession.clear()
        _isAuthenticated.value = false
        _currentUser.value = null
        _currentRole.value = null
    }

    fun isAdmin(): Boolean = _currentRole.value == UsuarioRole.ADMIN

    fun refreshSession() {
        authSession.touch()
        if (System.currentTimeMillis() - authSession.token().let { if (it == null) 0L else 1L } > 0) {
            // sessão ativa
        }
    }

    fun verificarSessaoExpirada(): Boolean {
        val expirada = !authSession.isAuthenticated() && authSession.currentUsername() == null
        _sessionExpired.value = expirada
        return expirada
    }

    // =========================================================================
    // AÇÕES ADM / OPERADOR
    // =========================================================================

    fun inserirColaborador(c: Colaborador) = viewModelScope.launch {
        _loading.value = true
        try {
            val id = repository.insertColaborador(c)
            repository.insertAuditLog(
                actor = _currentUser.value ?: "sistema",
                action = TipoAcaoAuditoria.CADASTRO_COLABORADOR,
                targetId = id,
                previous = "",
                novo = c.nome,
                reason = "Cadastro de novo colaborador"
            )
            carregarDados()
        } finally {
            _loading.value = false
        }
    }

    fun atualizarColaborador(c: Colaborador) = viewModelScope.launch {
        _loading.value = true
        try {
            repository.updateColaborador(c)
            repository.insertAuditLog(
                actor = _currentUser.value ?: "sistema",
                action = TipoAcaoAuditoria.EDICAO_COLABORADOR,
                targetId = c.id,
                previous = "",
                novo = c.nome,
                reason = "Edição de dados do perfil"
            )
            carregarDados()
        } finally {
            _loading.value = false
        }
    }

    fun removerColaborador(id: Long) = viewModelScope.launch {
        _loading.value = true
        try {
            val c = repository.getColaboradorById(id)
            repository.deleteColaborador(id)
            repository.insertAuditLog(
                actor = _currentUser.value ?: "sistema",
                action = TipoAcaoAuditoria.REMOCAO_COLABORADOR,
                targetId = id,
                previous = c?.nome ?: "",
                novo = "",
                reason = "Remoção de colaborador"
            )
            carregarDados()
        } finally {
            _loading.value = false
        }
    }

    fun ajustarPontos(colaboradorId: Long, ajuste: Double, motivo: String) = viewModelScope.launch {
        _loading.value = true
        try {
            val c = repository.getColaboradorById(colaboradorId) ?: return@launch
            val anterior = c.pontosAjusteAdm
            val atualizado = c.copy(
                pontosAjusteAdm = c.pontosAjusteAdm + ajuste,
                updatedAt = Date()
            )
            repository.updateColaborador(atualizado)
            repository.insertAuditLog(
                actor = _currentUser.value ?: "sistema",
                action = TipoAcaoAuditoria.AJUSTE_PONTOS,
                targetId = colaboradorId,
                previous = anterior.toString(),
                novo = atualizado.pontosAjusteAdm.toString(),
                reason = motivo
            )
            carregarDados()
        } finally {
            _loading.value = false
        }
    }

    fun aprovarOuRevisarNota(notaId: Long, status: String) = viewModelScope.launch {
        _loading.value = true
        try {
            val n =             repository.getNotaById(notaId)
            if (n == null) return@launch
            val anterior = n.statusAuditoria
            val atualizada = n.copy(statusAuditoria = status, updatedAt = Date())
            repository.updateNota(atualizada)
            repository.insertAuditLog(
                actor = _currentUser.value ?: "sistema",
                action = if (status == StatusAuditoria.APROVADO.name) TipoAcaoAuditoria.APROVACAO_NOTA else TipoAcaoAuditoria.REVISAO_NOTA,
                targetId = notaId,
                previous = anterior,
                novo = status,
                reason = "Auditoria de nota"
            )
            carregarDados()
        } finally {
            _loading.value = false
        }
    }

    fun concederBonusRapido(colaboradorId: Long) = viewModelScope.launch {
        _loading.value = true
        try {
            val c = repository.getColaboradorById(colaboradorId) ?: return@launch
            val anterior = c.pontosAjusteAdm
            val atualizado = c.copy(
                pontosAjusteAdm = c.pontosAjusteAdm + 50.0,
                updatedAt = Date()
            )
            repository.updateColaborador(atualizado)
            repository.insertAuditLog(
                actor = _currentUser.value ?: "sistema",
                action = TipoAcaoAuditoria.BONUS_RAPIDO,
                targetId = colaboradorId,
                previous = anterior.toString(),
                novo = atualizado.pontosAjusteAdm.toString(),
                reason = "Bônus rápido +50 pts"
            )
            carregarDados()
        } finally {
            _loading.value = false
        }
    }

    fun alterarMetaSemanal(novaMeta: Double) = viewModelScope.launch {
        _loading.value = true
        try {
            val w = repository.getUserWorkspace()
            val anterior = w.metaSemanalUnidade
            val atualizada = w.copy(metaSemanalUnidade = novaMeta)
            repository.saveUserWorkspace(atualizada)
            repository.insertAuditLog(
                actor = _currentUser.value ?: "sistema",
                action = TipoAcaoAuditoria.ALTERACAO_META_SEMANAL,
                targetId = w.id,
                previous = anterior.toString(),
                novo = novaMeta.toString(),
                reason = "Alteração de meta semanal da unidade"
            )
            carregarDados()
        } finally {
            _loading.value = false
        }
    }

    fun inserirObservacao(colaboradorId: Long, autor: String, titulo: String, detalhe: String) = viewModelScope.launch {
        _loading.value = true
        try {
            repository.insertObservacao(
                ObservacaoEquipe(
                    colaboradorId = colaboradorId,
                    autorNome = autor,
                    titulo = titulo,
                    detalhe = detalhe,
                    createdAt = Date()
                )
            )
            carregarDados()
        } finally {
            _loading.value = false
        }
    }

    // =========================================================================
    // PESOS DE PONTUAÇÃO EDITÁVEIS (ADM)
    // =========================================================================

    fun salvarPesosPontuacao(novosPesos: ScoringWeights) = viewModelScope.launch {
        _loading.value = true
        try {
            repository.saveScoringWeights(novosPesos)
            _weights.value = novosPesos
            _ranking.value = calcularRanking()
            repository.insertAuditLog(
                actor = _currentUser.value ?: "sistema",
                action = TipoAcaoAuditoria.ALTERACAO_META_SEMANAL,
                targetId = 0,
                previous = "",
                novo = "pesos atualizados",
                reason = "Edição dos pesos de pontuação (ScoringWeights)"
            )
        } finally {
            _loading.value = false
        }
    }

    // =========================================================================
    // ESTORNO DE NOTA (ADM)
    // =========================================================================

    fun estornarNota(notaId: Long, motivo: String) = viewModelScope.launch {
        _loading.value = true
        try {
            repository.estornarNota(notaId, motivo, _currentUser.value ?: "sistema")
            carregarDados()
        } finally {
            _loading.value = false
        }
    }

    // =========================================================================
    // TROCA DE SENHA PRIMEIRO ACESSO
    // =========================================================================

    /** Verifica se o usuário logado está no primeiro acesso (deve criar senha própria). */
    val estaNoPrimeiroAcesso: StateFlow<Boolean> = _primeiroAcesso

    fun trocarSenhaPrimeiroAcesso(username: String, novaSenha: String) = viewModelScope.launch {
        _loading.value = true
        try {
            repository.trocarSenhaPrimeiroAcesso(username, novaSenha)
            _error.value = null
            _primeiroAcesso.value = false
        } catch (e: Exception) {
            _error.value = e.message
        } finally {
            _loading.value = false
        }
    }

    fun concluirPrimeiroAcesso(username: String) = viewModelScope.launch {
        try {
            repository.concluirPrimeiroAcesso(username)
            _primeiroAcesso.value = false
        } catch (e: Exception) {
            _error.value = e.message
        }
    }

    // =========================================================================
    // BACKUP / RESTAURAÇÃO CRIPTOGRAFADO (ADM)
    // =========================================================================

    fun backupDatabase(): java.io.File? = runBlocking {
        repository.backupDatabase(app.applicationContext)
    }

    fun restaurarDatabase(arquivo: java.io.File): Boolean = runBlocking {
        repository.restaurarDatabase(app.applicationContext, arquivo)
    }

    // =========================================================================
    // SESSÃO / TIMEOUT
    // =========================================================================

    fun touchSession() = authSession.touch()

    fun getAuthSession(): AuthSession = authSession
}
