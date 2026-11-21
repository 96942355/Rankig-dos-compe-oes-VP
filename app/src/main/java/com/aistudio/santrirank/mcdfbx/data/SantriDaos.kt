package com.aistudio.santrirank.mcdfbx.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Transaction
import com.aistudio.santrirank.mcdfbx.model.AppUser
import com.aistudio.santrirank.mcdfbx.model.Colaborador
import com.aistudio.santrirank.mcdfbx.model.NotaSantri
import com.aistudio.santrirank.mcdfbx.model.ScoringWeights
import com.aistudio.santrirank.mcdfbx.model.UserWorkspace
import kotlinx.coroutines.flow.Flow

@Dao
interface ColaboradorDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(colaboradores: List<Colaborador>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(colaborador: Colaborador): Long

    @Update
    suspend fun update(colaborador: Colaborador): Int

    @Delete
    suspend fun delete(colaborador: Colaborador): Int

    @Query("DELETE FROM colaboradores WHERE userId = :userId")
    suspend fun deleteByUserId(userId: String): Int

    @Query("SELECT * FROM colaboradores WHERE userId = :userId AND ativo = 1 ORDER BY nome ASC")
    fun getAllByUserId(userId: String): Flow<List<Colaborador>>

    @Query("SELECT * FROM colaboradores WHERE userId = :userId AND ativo = 1 AND situacao = 'ATIVO' ORDER BY nome ASC")
    fun getActiveByUserId(userId: String): Flow<List<Colaborador>>

    @Query("SELECT * FROM colaboradores WHERE id = :id")
    suspend fun getById(id: String): Colaborador?

    @Query("SELECT * FROM colaboradores WHERE codigoSantri = :codigo AND senhaAcesso = :senha AND userId = :userId")
    suspend fun findByCredentials(codigo: String, senha: String, userId: String): Colaborador?

    @Query("SELECT * FROM colaboradores WHERE userId = :userId ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getLatestUpdated(userId: String): Colaborador?
}

@Dao
interface NotaSantriDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notas: List<NotaSantri>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(nota: NotaSantri): Long

    @Update
    suspend fun update(nota: NotaSantri): Int

    @Delete
    suspend fun delete(nota: NotaSantri): Int

    @Query("DELETE FROM notas_santri WHERE userId = :userId")
    suspend fun deleteByUserId(userId: String): Int

    @Query("SELECT * FROM notas_santri WHERE userId = :userId ORDER BY createdAt DESC")
    fun getAllByUserId(userId: String): Flow<List<NotaSantri>>

    @Query("SELECT * FROM notas_santri WHERE userId = :userId AND statusAuditoria = 'APROVADA' ORDER BY createdAt DESC")
    fun getApprovedByUserId(userId: String): Flow<List<NotaSantri>>

    @Query("SELECT * FROM notas_santri WHERE colaboradorId = :colaboradorId ORDER BY createdAt DESC")
    fun getByColaboradorId(colaboradorId: String): Flow<List<NotaSantri>>

    @Query("SELECT * FROM notas_santri WHERE numeroNotaSantri = :numero AND userId = :userId")
    suspend fun findByNumeroNota(numero: String, userId: String): NotaSantri?

    @Query("SELECT * FROM notas_santri WHERE id = :id")
    suspend fun getById(id: String): NotaSantri?

    @Query("SELECT COUNT(*) FROM notas_santri WHERE userId = :userId AND statusAuditoria = 'APROVADA'")
    suspend fun countApprovedByUserId(userId: String): Int

    @Query("SELECT SUM(volumeM3) FROM notas_santri WHERE userId = :userId AND statusAuditoria = 'APROVADA'")
    suspend fun sumVolumeByUserId(userId: String): Double?

    @Query("SELECT SUM(pontuacaoTotal) FROM notas_santri WHERE userId = :userId AND statusAuditoria = 'APROVADA'")
    suspend fun sumPointsByUserId(userId: String): Double?
}

@Dao
interface ScoringWeightsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(weights: ScoringWeights): Long

    @Update
    suspend fun update(weights: ScoringWeights): Int

    @Query("SELECT * FROM scoring_weights WHERE id = 'default'")
    fun getDefault(): Flow<ScoringWeights?>

    @Query("SELECT * FROM scoring_weights WHERE id = 'default'")
    suspend fun getDefaultSync(): ScoringWeights?
}

@Dao
interface UserWorkspaceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(workspace: UserWorkspace): Long

    @Update
    suspend fun update(workspace: UserWorkspace): Int

    @Query("SELECT * FROM user_workspace WHERE id = 'workspace'")
    fun getWorkspace(): Flow<UserWorkspace?>

    @Query("SELECT * FROM user_workspace WHERE id = 'workspace'")
    suspend fun getWorkspaceSync(): UserWorkspace?
}

@Dao
interface AppUserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: AppUser): Long

    @Update
    suspend fun update(user: AppUser): Int

    @Delete
    suspend fun delete(user: AppUser): Int

    @Query("SELECT * FROM app_users WHERE username = :username")
    suspend fun findByUsername(username: String): AppUser?

    @Query("SELECT * FROM app_users WHERE username = :username AND password = :password")
    suspend fun findByCredentials(username: String, password: String): AppUser?

    @Query("SELECT * FROM app_users")
    fun getAll(): Flow<List<AppUser>>
}