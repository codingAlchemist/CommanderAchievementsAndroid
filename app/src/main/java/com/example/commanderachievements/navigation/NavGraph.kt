package com.example.commanderachievements.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.commanderachievements.viewmodels.GameViewModel
import com.example.commanderachievements.views.AchievementDetailView
import com.example.commanderachievements.views.GameCreationView
import com.example.commanderachievements.views.GameView
import com.example.commanderachievements.views.StartView
import kotlinx.serialization.Serializable

@Serializable
object GameRoute

@Serializable
object GameCreationRoute

@Serializable
object StartGameRoute

@Serializable
data class AchievementDetailRoute(
    val achievementId: String,
    val title: String,
    val description: String,
    val rarity: String,
    val category: String,
    val points: Int,
    val scoringPlayerID: String? = null,
    val scoringPlayerName: String = "Unknown Player",
    val reward: String,
    val isCompletedInCurrentGame: Boolean = false,
    val completedByPlayerName: String? = null
)

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    var gamePlayers by remember { mutableStateOf<List<String>>(emptyList()) }
    var gamePlayerScores by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var completedAchievementsById by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    NavHost(
        navController = navController,
        startDestination = StartGameRoute
    ) {
        composable<GameRoute> {
            GameView(
                initialPlayerNames = gamePlayers,
                initialPlayerScores = gamePlayerScores,
                completedAchievementsById = completedAchievementsById,
                onAchievementClick = { achievement, scoringPlayerID, scoringPlayerName ->
                    navController.navigate(
                        AchievementDetailRoute(
                            achievementId = achievement.id,
                            title = achievement.title,
                            description = achievement.description,
                            rarity = achievement.rarity,
                            category = achievement.category,
                            points = achievement.points,
                            scoringPlayerID = scoringPlayerID,
                            scoringPlayerName = scoringPlayerName,
                            reward = achievement.reward,
                            isCompletedInCurrentGame = completedAchievementsById.containsKey(achievement.id),
                            completedByPlayerName = completedAchievementsById[achievement.id]
                        )
                    )
                },
                onRefreshTapped = {
                    completedAchievementsById = emptyMap()
                },
                onLogoutClick = {
                    navController.navigate(GameCreationRoute) {
                        popUpTo(GameCreationRoute) { inclusive = false }
                    }
                }
            )
        }

        composable<GameCreationRoute> {
            GameCreationView(
                showBackButton = false,
                onBackClick = {},
                onStartGame = { players ->
                    gamePlayers = players
                    gamePlayerScores = emptyMap()
                    completedAchievementsById = emptyMap()
                    navController.navigate(GameRoute)
                }
            )
        }

        composable<StartGameRoute> {
            val gameViewModel: GameViewModel = hiltViewModel()
            LaunchedEffect(Unit) {
                gameViewModel.ensureAchievementsAvailableOnStart()
            }
            StartView(
                click = {
                    navController.navigate(GameCreationRoute) {
                        popUpTo(StartGameRoute) { inclusive = true }
                    }
                },
                onReplaceSavedAchievementsClick = {
                    gameViewModel.replaceSavedAchievements()
                }
            )
        }

        composable<AchievementDetailRoute> {
            AchievementDetailView(
                onBackClick = { navController.popBackStack() },
                onCompleteClick = { navController.popBackStack() },
                onAchievementCompleted = { achievementID, points, scoringPlayerID, scoringPlayerName ->
                    val playerID = scoringPlayerID?.trim().orEmpty()
                    if (points > 0 && playerID.isNotEmpty()) {
                        val currentScore = gamePlayerScores[playerID] ?: 0
                        gamePlayerScores = gamePlayerScores + (playerID to (currentScore + points))
                    }
                    if (achievementID.isNotEmpty()) {
                        completedAchievementsById = completedAchievementsById + (
                            achievementID to scoringPlayerName.ifBlank { "Unknown Player" }
                            )
                    }
                }
            )
        }
    }
}
