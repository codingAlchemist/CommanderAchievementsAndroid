package com.example.commanderachievements.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.commanderachievements.models.Achievement
import kotlinx.coroutines.flow.Flow

@Dao
interface AchievementDao {
    @Query("SELECT * from achievement")
    suspend fun getAll(): List<Achievement>

    @Query("SELECT * from achievement WHERE id = :id")
    suspend fun getById(id: String): Achievement?

    @Query("SELECT * from achievement")
    fun observeAll(): Flow<List<Achievement>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(achievement: Achievement)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(achievements: List<Achievement>)

    @Query("DELETE FROM achievement")
    suspend fun deleteAll()

    @Delete
    suspend fun delete(achievement: Achievement)
}