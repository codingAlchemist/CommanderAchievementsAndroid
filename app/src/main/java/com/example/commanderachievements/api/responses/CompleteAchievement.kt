package com.example.commanderachievements.api.responses

import kotlinx.serialization.Serializable

@Serializable
data class CompleteAchievement(
    val success: Boolean? = false,
    val playerId: String? = null,
    val achievementId: String? = null,
    val completedAchievements: List<String>? = emptyList(),
    val points: Int? = null,
    val message: String? = null
)
