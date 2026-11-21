package com.aistudio.santrirank.mcdfbx.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "colaboradores")
data class Colaborador(
    @PrimaryKey val id: String = "",
    val userId: String = "default",
    val nome: String = "",
    val codigoSantri: String = "",
    val senhaAcesso: String = "",
    val cargo: String = "",
    val setor: String = "",
    val situacao: String = "ATIVO",
    val ativo: Boolean = true,
    val pontosSemana: Int = 0,
    val volumeM3: Double = 0.0,
    val pesoKg: Int = 0,
    val notas: Int = 0,
    val tier: String = "Bronze",
    val diasTrabalhados: Int = 0,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

@Entity(tableName = "notas_santri")
data class NotaSantri(
    @PrimaryKey val id: String = "",
    val userId: String = "default",
    val numeroNotaSantri: String = "",
    val mesReferencia: String = "",
    val colaboradorId: String = "",
    val colaboradorNome: String = "",
    val dataEmissao: String = "",
    val qtdItens: Int = 0,
    val qtdUnidades: Double = 0.0,
    val volumeM3: Double = 0.0,
    val areaM2: Double = 0.0,
    val metrosLineares: Double = 0.0,
    val qtdSacos: Double = 0.0,
    val tempoExecucaoMin: Double = 0.0,
    val qtdErros: Int = 0,
    val observacaoQualidade: String = "",
    val origemRegistro: String = "MANUAL",
    val pontuacaoTotal: Double = 0.0,
    val textoOcrBruto: String = "",
    val fotoUri: String = "",
    val statusAuditoria: String = "PENDENTE",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
) {
    companion object {
        fun create(
            userId: String,
            numeroNotaSantri: String,
            mesReferencia: String,
            colaboradorId: String,
            colaboradorNome: String,
            dataEmissao: String,
            qtdItens: Int,
            qtdUnidades: Double,
            volumeM3: Double,
            areaM2: Double,
            metrosLineares: Double,
            qtdSacos: Double,
            tempoExecucaoMin: Double,
            qtdErros: Int,
            observacaoQualidade: String,
            origemRegistro: String,
            pontuacaoTotal: Double,
            textoOcrBruto: String,
            fotoUri: String
        ): NotaSantri {
            val now = System.currentTimeMillis()
            return NotaSantri(
                id = UUID.randomUUID().toString(),
                userId = userId,
                numeroNotaSantri = numeroNotaSantri,
                mesReferencia = mesReferencia,
                colaboradorId = colaboradorId,
                colaboradorNome = colaboradorNome,
                dataEmissao = dataEmissao,
                qtdItens = qtdItens,
                qtdUnidades = qtdUnidades,
                volumeM3 = volumeM3,
                areaM2 = areaM2,
                metrosLineares = metrosLineares,
                qtdSacos = qtdSacos,
                tempoExecucaoMin = tempoExecucaoMin,
                qtdErros = qtdErros,
                observacaoQualidade = observacaoQualidade,
                origemRegistro = origemRegistro,
                pontuacaoTotal = pontuacaoTotal,
                textoOcrBruto = textoOcrBruto,
                fotoUri = fotoUri,
                statusAuditoria = "PENDENTE",
                createdAt = now,
                updatedAt = now
            )
        }
    }
}

@Entity(tableName = "scoring_weights")
data class ScoringWeights(
    @PrimaryKey val id: String = "default",
    val ptsNota: Double = 1.0,
    val ptsItemSku: Double = 0.5,
    val ptsUnidade: Double = 0.1,
    val ptsM3: Double = 50.0,
    val ptsM2: Double = 5.0,
    val ptsMl: Double = 2.0,
    val ptsSaco: Double = 3.0,
    val bonusMixItens: Double = 10.0,
    val bonusCargaM3: Double = 20.0,
    val penalidadeErro: Double = 15.0,
    val metaDiariaPontos: Double = 360.0
)

@Entity(tableName = "user_workspace")
data class UserWorkspace(
    @PrimaryKey val id: String = "workspace",
    val userId: String = "default",
    val companyName: String = "",
    val managerPin: String = ""
)

@Entity(tableName = "app_users")
data class AppUser(
    @PrimaryKey val username: String = "",
    val password: String = "",
    val role: String = "OPERADOR"
)