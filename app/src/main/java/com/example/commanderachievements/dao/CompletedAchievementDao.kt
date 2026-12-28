package com.example.commanderachievements.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.commanderachievements.models.CompletedAchievement
import kotlinx.coroutines.flow.Flow

@Dao
interface  CompletedAchievementDao {
    @Query("SELECT * from completedAchievement")
    suspend fun getAll(): List<CompletedAchievement>

    @Query("SELECT * from completedAchievement WHERE id = :id")
    suspend fun getById(id: String): CompletedAchievement?

    @Query("SELECT * from completedAchievement")
    fun observeAll(): Flow<List<CompletedAchievement>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(completedAchievement: CompletedAchievement)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(completedAchievements: List<CompletedAchievement>)
}