package com.example.commanderachievements.di

import android.content.Context
import androidx.room.Room
import com.example.commanderachievements.dao.AchievementDao
import com.example.commanderachievements.persistance.AchievementDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AchievementDatabase {
        return Room.databaseBuilder(
            context,
            AchievementDatabase::class.java,
            "achievement_database"
        ).build()
    }

    @Provides
    fun provideAchievementDao(database: AchievementDatabase): AchievementDao {
        return database.achievementDao()
    }
}