package com.example.commanderachievements.persistance

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.commanderachievements.dao.AchievementDao
import com.example.commanderachievements.dao.CompletedAchievementDao
import com.example.commanderachievements.models.Achievement
import com.example.commanderachievements.models.CompletedAchievement

@Database(entities = [Achievement::class, CompletedAchievement::class], version = 2, exportSchema = false)
abstract class AchievementDatabase: RoomDatabase() {
    abstract fun achievementDao(): AchievementDao

    abstract fun completedAchievementDao(): CompletedAchievementDao
}