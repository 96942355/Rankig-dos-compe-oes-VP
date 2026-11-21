package com.aistudio.santrirank.mcdfbx.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.santrirank.mcdfbx.data.SantriRepository
import com.aistudio.santrirank.mcdfbx.model.Colaborador
import com.aistudio.santrirank.mcdfbx.model.NotaSantri
import com.aistudio.santrirank.mcdfbx.model.ScoringWeights
import com.aistudio.santrirank.mcdfbx.model.UserWorkspace
import com.aistudio.santrirank.mcdfbx.ui.theme.RankingPeriod
import com.aistudio.santrirank.mcdfbx.ui.theme.ReportSector
import com.aistudio.santrirank.mcdfbx.ui.theme.ReportWindow
import com.aistudio.santrirank.mcdfbx.ui.theme.SantriTab
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

class SantriRankViewModel @Inject constructor(
    private val repository: SantriRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {
    // Authentication state
    private val _currentUser = MutableStateFlow<Colaborador?>(null)
    val currentUser: StateFlow<Colaborador?> = _currentUser
    
    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin
    
    private val _userId = MutableStateFlow("default")
    val userId: StateFlow<String> = _userId
    
    // UI State
    private val _rankingPeriod = MutableStateFlow(RankingPeriod.SEMANA)
    val rankingPeriod: StateFlow<RankingPeriod> = _rankingPeriod
    
    private val _selectedTab = MutableStateFlow(SantriTab.RANKING)
    val selectedTab: StateFlow<SantriTab> = _selectedTab
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage
    
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage
    
    // Scanner state
    private val _scanPhotoUri = MutableStateFlow<android.net.Uri?>(null)
    val scanPhotoUri: StateFlow<android.net.Uri?> = _scanPhotoUri
    
    private val _scanObservation = MutableStateFlow("")
    val scanObservation: StateFlow<String> = _scanObservation
    
    private val _ocrResult = MutableStateFlow<com.aistudio.santrirank.mcdfbx.ai.OcrScanResult?>(null)
    val ocrResult: StateFlow<com.aistudio.santrirank.mcdfbx.ai.OcrScanResult?> = _ocrResult
    
    private val _selectedEmployeeId = MutableStateFlow<String?>(null)
    val selectedEmployeeId: StateFlow<String?> = _selectedEmployeeId
    
    // Reports state
    private val _reportSector = MutableStateFlow(ReportSector.GERAL)
    val reportSector: StateFlow<ReportSector> = _reportSector
    
    private val _reportWindow = MutableStateFlow(ReportWindow.SEMESTER)
    val reportWindow: StateFlow<ReportWindow> = _reportWindow
    
    private val _visibleSeries = MutableStateFlow(mapOf(
        "volume" to true,
        "meta" to true,
        "entregas" to true
    ))
    val visibleSeries: StateFlow<Map<String, Boolean>> = _visibleSeries
    
    private val _auditFilterEmployeeId = MutableStateFlow<String>("all")
    val auditFilterEmployeeId: StateFlow<String> = _auditFilterEmployeeId
    
    private val _admMetaSemanal = MutableStateFlow(2200.0)
    val admMetaSemanal: StateFlow<Double> = _admMetaSemanal
    
    private val _admAuditStatus = MutableStateFlow<Map<String, String>>(mapOf())
    val admAuditStatus: StateFlow<Map<String, String>> = _admAuditStatus
    
    // Notes state
    private val _equipeTab = MutableStateFlow(EquipeTab.EQUIPE)
    val equipeTab: StateFlow<EquipeTab> = _equipeTab
    
    private val _newNoteText = MutableStateFlow("")
    val newNoteText: StateFlow<String> = _newNoteText
    
    // Data flows
    val colaboradoresFlow = repository.getActiveColaboradoresFlow(_userId.value)
    
    val notasFlow = repository.getApprovedNotasFlow(_userId.value)
    
    val weightsFlow = repository.getWeightsFlow()
    
    val workspaceFlow = repository.getWorkspaceFlow()
    
    // Combined ranking data
    val rankingFlow = combine(colaboradoresFlow, notasFlow, weightsFlow) { colaboradores, notas, weights ->
        val w = weights ?: ScoringWeights()
        buildRanking(colaboradores, notas, w, _rankingPeriod.value.factor)
    }
    
    // Init
    init {
        loadDefaults()
    }
    
    private fun loadDefaults() {
        viewModelScope.launch {
            try {
                repository.seedIfEmpty()
                val workspace = repository.getWorkspace()
                _admMetaSemanal.value = workspace.managerPin.toDoubleOrNull() ?: 2200.0
            } catch (e: Exception) {
                // Use default
            }
        }
    }
    
    // Authentication
    fun authenticateColaborador(codigo: String, senha: String, isAdminLogin: Boolean) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                if (isAdminLogin) {
                    // Admin login with username/password
                    val user = repository.authenticateAdmin(codigo, senha)
                    if (user != null) {
                        _isAdmin.value = true
                        _userId.value = "default"
                        _currentUser.value = null
                        showToast("Sessão ADM iniciada")
                    } else {
                        _errorMessage.value = "Credenciais de administrador inválidas"
                    }
                } else {
                    // Colaborador login
                    val colaborador = repository.authenticateColaborador(codigo, senha, _userId.value)
                    if (colaborador != null) {
                        _currentUser.value = colaborador
                        _isAdmin.value = false
                        showToast("Sessão de Operador iniciada")
                    } else {
                        _errorMessage.value = "Matrícula ou senha incorretas"
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Erro ao autenticar: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun logout() {
        _currentUser.value = null
        _isAdmin.value = false
        _scanPhotoUri.value = null
        _scanObservation.value = ""
        _ocrResult.value = null
        _selectedTab.value = SantriTab.RANKING
    }
    
    fun switchToAdmin() {
        _isAdmin.value = true
        _currentUser.value = null
        _selectedTab.value = SantriTab.RELATORIO
        showToast("Modo Administrador (ADM) ativado")
    }
    
    fun switchToOperator() {
        _isAdmin.value = false
        _selectedTab.value = SantriTab.RANKING
        showToast("Modo Operador ativado")
    }
    
    // Ranking
    fun setRankingPeriod(period: RankingPeriod) {
        _rankingPeriod.value = period
    }
    
    fun setSelectedTab(tab: SantriTab) {
        if (tab == SantriTab.RELATORIO && !_isAdmin.value) {
            showToast("Acesso restrito: apenas administradores")
            return
        }
        _selectedTab.value = tab
    }
    
    private fun buildRanking(
        colaboradores: List<Colaborador>,
        notas: List<NotaSantri>,
        weights: ScoringWeights,
        periodFactor: Double
    ): List<RankingEntry> {
        val notasAprovadas = notas.filter { it.statusAuditoria == "APROVADA" }
        val notasPorColaborador = notasAprovadas.groupBy { it.colaboradorId }
        
        return colaboradores
            .filter { it.ativo && it.situacao == "ATIVO" }
            .mapNotNull { colaborador ->
                val notasColab = notasPorColaborador[colaborador.id] ?: emptyList()
                if (notasColab.isEmpty()) return@mapNotNull null
                
                val totalPontos = (notasColab.sumOf { it.pontuacaoTotal } * periodFactor)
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
                    posicao = 0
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
    
    // Scanner
    fun setScanPhotoUri(uri: android.net.Uri?) {
        _scanPhotoUri.value = uri
    }
    
    fun setScanObservation(text: String) {
        _scanObservation.value = text
    }
    
    fun scanDocument() {
        _scanPhotoUri.value?.let { uri ->
            viewModelScope.launch {
                _isLoading.value = true
                val result = repository.scanDocument(uri)
                _isLoading.value = false
                
                when (result) {
                    is com.aistudio.santrirank.mcdfbx.ai.Result.Success -> {
                        _ocrResult.value = result.value
                        showToast("OCR concluído com sucesso")
                    }
                    is com.aistudio.santrirank.mcdfbx.ai.Result.Failure -> {
                        _errorMessage.value = "Falha no OCR: ${result.error.message}"
                    }
                }
            }
        }
    }
    
    fun confirmOcrPoints() {
        _ocrResult.value?.let { ocr ->
            _selectedEmployeeId.value?.let { empId ->
                viewModelScope.launch {
                    _isLoading.value = true
                    
                    val colaborador = repository.getColaboradorById(empId)
                    if (colaborador != null) {
                        val weights = repository.getWeights()
                        val breakdown = com.aistudio.santrirank.mcdfbx.model.SantriScoreCalculator.calculate(
                            ocr.qtdItens,
                            ocr.qtdUnidades,
                            ocr.volumeM3,
                            ocr.areaM2,
                            ocr.metrosLineares,
                            ocr.qtdSacos,
                            weights,
                            0
                        )
                        
                        val nota = NotaSantri.create(
                            userId = _userId.value,
                            numeroNotaSantri = ocr.numeroPedidoOuNota,
                            mesReferencia = android.text.format.DateFormat.format("MM/yyyy", System.currentTimeMillis()).toString(),
                            colaboradorId = colaborador.id,
                            colaboradorNome = colaborador.nome,
                            dataEmissao = ocr.dataEmissao,
                            qtdItens = ocr.qtdItens,
                            qtdUnidades = ocr.qtdUnidades,
                            volumeM3 = ocr.volumeM3,
                            areaM2 = ocr.areaM2,
                            metrosLineares = ocr.metrosLineares,
                            qtdSacos = ocr.qtdSacos,
                            tempoExecucaoMin = 0.0,
                            qtdErros = 0,
                            observacaoQualidade = _scanObservation.value,
                            origemRegistro = "OCR_FOTO",
                            pontuacaoTotal = breakdown.total,
                            textoOcrBruto = ocr.textoOcrBruto,
                            fotoUri = _scanPhotoUri.value.toString()
                        )
                        
                        repository.insertNota(nota)
                        
                        // Update colaborador stats
                        val updatedColab = colaborador.copy(
                            pontosSemana = colaborador.pontosSemana + breakdown.total.toInt(),
                            volumeM3 = colaborador.volumeM3 + ocr.volumeM3,
                            pesoKg = colaborador.pesoKg + (ocr.qtdUnidades * 100).toInt(), // rough estimate
                            notas = colaborador.notas + 1,
                            updatedAt = System.currentTimeMillis()
                        )
                        repository.updateColaborador(updatedColab)
                        
                        clearScanner()
                        setSelectedTab(SantriTab.RANKING)
                        showToast("+${breakdown.total} pts adicionados para ${colaborador.nome}")
                    }
                    _isLoading.value = false
                }
            }
        }
    }
    
    fun clearScanner() {
        _scanPhotoUri.value = null
        _scanObservation.value = ""
        _ocrResult.value = null
        _selectedEmployeeId.value = null
    }
    
    fun setSelectedEmployeeId(id: String?) {
        _selectedEmployeeId.value = id
    }
    
    // Reports
    fun setReportSector(sector: ReportSector) {
        _reportSector.value = sector
    }
    
    fun setReportWindow(window: ReportWindow) {
        _reportWindow.value = window
    }
    
    fun toggleSeries(seriesKey: String) {
        _visibleSeries.value = _visibleSeries.value.toMutableMap().apply {
            this[seriesKey] = !this.getOrDefault(seriesKey, true)
            if (values.none { it }) {
                this[seriesKey] = true // Prevent all hidden
            }
        }
    }
    
    fun setAuditFilterEmployeeId(id: String) {
        _auditFilterEmployeeId.value = id
    }
    
    fun toggleAuditStatus(employeeId: String) {
        val current = _admAuditStatus.value[employeeId] ?: "APROVADO"
        val newStatus = if (current == "APROVADO") "PENDENTE" else "APROVADO"
        _admAuditStatus.value = _admAuditStatus.value.toMutableMap().apply {
            this[employeeId] = newStatus
        }
        showToast("Status de auditoria atualizado para $newStatus")
    }
    
    fun adjustBonus(employeeId: String, bonus: Double) {
        viewModelScope.launch {
            val colaborador = repository.getColaboradorById(employeeId)
            if (colaborador != null) {
                val updated = colaborador.copy(
                    pontosSemana = colaborador.pontosSemana + bonus.toInt(),
                    updatedAt = System.currentTimeMillis()
                )
                repository.updateColaborador(updated)
                showToast("Bônus ADM de +${bonus.toInt()} pts aplicado a ${colaborador.nome}")
            }
        }
    }
    
    fun updateMetaSemanal(delta: Double) {
        _admMetaSemanal.value = (_admMetaSemanal.value + delta).coerceAtLeast(800.0)
        showToast("Meta semanal ajustada para ${_admMetaSemanal.value.toInt()} pts")
    }
    
    fun exportReport(format: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = if (format == "CSV") {
                    com.aistudio.santrirank.mcdfbx.export.ReportExporter.exportCsv(
                        context = context,
                        repository = repository,
                        userId = _userId.value,
                        sectorFilter = _reportSector.value.key,
                        dateRange = if (_reportWindow.value == ReportWindow.QUARTER) "quarter" else "semester"
                    )
                } else {
                    com.aistudio.santrirank.mcdfbx.export.ReportExporter.exportPdf(
                        context = context,
                        repository = repository,
                        userId = _userId.value,
                        sectorFilter = _reportSector.value.key,
                        dateRange = if (_reportWindow.value == ReportWindow.QUARTER) "quarter" else "semester"
                    )
                }
                
                if (result.success) {
                    showToast("Relatório $format exportado: ${result.fileName}")
                } else {
                    _errorMessage.value = result.errorMessage
                }
            } catch (e: Exception) {
                _errorMessage.value = "Erro ao exportar: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // Equipe & Notes
    fun setEquipeTab(tab: EquipeTab) {
        _equipeTab.value = tab
    }
    
    fun setNewNoteText(text: String) {
        _newNoteText.value = text
    }
    
    fun saveNote() {
        if (_newNoteText.value.isNotBlank()) {
            val nota = NotaSantri.create(
                userId = _userId.value,
                numeroNotaSantri = "OBS-${System.currentTimeMillis()}",
                mesReferencia = android.text.format.DateFormat.format("MM/yyyy", System.currentTimeMillis()).toString(),
                colaboradorId = _currentUser.value?.id ?: "system",
                colaboradorNome = _currentUser.value?.nome ?: "Sistema",
                dataEmissao = android.text.format.DateFormat.format("dd/MM/yyyy", System.currentTimeMillis()).toString(),
                qtdItens = 0,
                qtdUnidades = 0.0,
                volumeM3 = 0.0,
                areaM2 = 0.0,
                metrosLineares = 0.0,
                qtdSacos = 0.0,
                tempoExecucaoMin = 0.0,
                qtdErros = 0,
                observacaoQualidade = _newNoteText.value,
                origemRegistro = "MANUAL",
                pontuacaoTotal = 0.0,
                textoOcrBruto = "",
                fotoUri = ""
            )
            
            viewModelScope.launch {
                repository.insertNota(nota)
                _newNoteText.value = ""
                showToast("Observação adicionada")
            }
        }
    }
    
    // CSV Import
    fun importCsv(csvContent: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.importCsv(csvContent, _userId.value)
            _isLoading.value = false
            
            if (result.imported > 0) {
                showToast("${result.imported} notas importadas (${result.skipped} ignoradas)")
            } else {
                _errorMessage.value = "Nenhuma nota importada: ${result.message}"
            }
        }
    }
    
    // Toast helper
    private fun showToast(message: String) {
        _toastMessage.value = message
        viewModelScope.launch {
            kotlinx.coroutines.delay(2800)
            if (_toastMessage.value == message) {
                _toastMessage.value = null
            }
        }
    }
    
    fun dismissToast() {
        _toastMessage.value = null
    }
    
    fun dismissError() {
        _errorMessage.value = null
    }
}

data class RankingEntry(
    val colaborador: Colaborador,
    val totalPontos: Double,
    val totalVolumeM3: Double,
    val totalNotas: Int,
    val totalItens: Int,
    val tier: String,
    val posicao: Int
)

enum class EquipeTab { EQUIPE, NOTAS }