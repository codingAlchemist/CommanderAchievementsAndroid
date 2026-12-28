package com.example.commanderachievements.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Achievement(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val rarity: String,
    val category: String,
    val points: Int,
    val reward: String
)
