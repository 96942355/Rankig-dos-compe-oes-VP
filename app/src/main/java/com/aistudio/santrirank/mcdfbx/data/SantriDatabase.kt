package com.aistudio.santrirank.mcdfbx.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.aistudio.santrirank.mcdfbx.model.AppUser
import com.aistudio.santrirank.mcdfbx.model.Colaborador
import com.aistudio.santrirank.mcdfbx.model.NotaSantri
import com.aistudio.santrirank.mcdfbx.model.ScoringWeights
import com.aistudio.santrirank.mcdfbx.model.UserWorkspace

@Database(
    entities = [
        Colaborador::class,
        NotaSantri::class,
        ScoringWeights::class,
        UserWorkspace::class,
        AppUser::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(SantriTypeConverters::class)
abstract class SantriDatabase : RoomDatabase() {

    abstract fun colaboradorDao(): ColaboradorDao
    abstract fun notaSantriDao(): NotaSantriDao
    abstract fun scoringWeightsDao(): ScoringWeightsDao
    abstract fun userWorkspaceDao(): UserWorkspaceDao
    abstract fun appUserDao(): AppUserDao

    companion object {
        @Volatile private var INSTANCE: SantriDatabase? = null

        fun getInstance(context: Context): SantriDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SantriDatabase::class.java,
                    "santri_rank_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}