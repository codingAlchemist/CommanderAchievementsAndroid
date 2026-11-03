package com.example.commanderachievements.models

import kotlinx.serialization.Serializable

@Serializable
data class Player(
    val id: String? = "",
    val playerName: String? = "",
    val email: String? = "",
    val discordUsername: String? = "",
    val deckName: String? = "",
    val commander: String? = "",
    val points: Int? = 0,
    val createdAt: String? = "",
    val absent: Boolean? = false,
    val completedAchievements: List<String>? = emptyList(),
    val deckList: List<String>? = emptyList(),
    val requiresPasswordSetup: Boolean? = false,
    val passwordNeedsReset: Boolean? = false,
)
