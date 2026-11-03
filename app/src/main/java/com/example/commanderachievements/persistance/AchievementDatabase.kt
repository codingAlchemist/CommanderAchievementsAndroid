package com.example.commanderachievements.persistance

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.commanderachievements.dao.AchievementDao
import com.example.commanderachievements.models.Achievement

@Database(entities = [Achievement::class], version = 1, exportSchema = false)
abstract class AchievementDatabase: RoomDatabase() {
    abstract fun achievementDao(): AchievementDao
}