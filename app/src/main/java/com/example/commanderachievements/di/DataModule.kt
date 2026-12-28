package com.example.commanderachievements.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.commanderachievements.dao.AchievementDao
import com.example.commanderachievements.dao.CompletedAchievementDao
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
        )
            .addMigrations(MIGRATION_1_2)
            .fallbackToDestructiveMigration(false)
            .build()
    }

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `CompletedAchievement` (" +
                    "`id` TEXT NOT NULL, " +
                    "`title` TEXT NOT NULL, " +
                    "`description` TEXT NOT NULL, " +
                    "`rarity` TEXT NOT NULL, " +
                    "`category` TEXT NOT NULL, " +
                    "`points` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`id`))"
            )
        }
    }

    @Provides
    fun provideAchievementDao(database: AchievementDatabase): AchievementDao {
        return database.achievementDao()
    }

    @Provides
    fun provideCompletedAchievementDao(database: AchievementDatabase): CompletedAchievementDao {
        return database.completedAchievementDao()
    }
}