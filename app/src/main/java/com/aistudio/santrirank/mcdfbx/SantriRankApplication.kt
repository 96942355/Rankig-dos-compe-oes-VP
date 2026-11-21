package com.aistudio.santrirank.mcdfbx

import android.app.Application
import androidx.room.Room
import com.aistudio.santrirank.mcdfbx.data.SantriDatabase
import com.aistudio.santrirank.mcdfbx.data.SantriRepository
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Singleton
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@HiltAndroidApp
class SantriRankApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize database
        SantriDatabase.getInstance(this)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@dagger.hilt.android.qualifiers.ApplicationContext context: android.content.Context): SantriDatabase {
        return SantriDatabase.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideRepository(
        database: SantriDatabase,
        @dagger.hilt.android.qualifiers.ApplicationContext context: android.content.Context
    ): SantriRepository {
        return SantriRepository(context, database)
    }
}