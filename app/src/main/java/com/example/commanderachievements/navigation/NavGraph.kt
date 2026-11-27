package com.example.commanderachievements.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.commanderachievements.views.AchievementDetailView
import com.example.commanderachievements.views.GameView
import com.example.commanderachievements.views.LoginView
import com.example.commanderachievements.views.PlayerView
import kotlinx.serialization.Serializable

@Serializable
object LoginRoute

@Serializable
object HomeRoute

@Serializable
object GameRoute

@Serializable
data class AchievementDetailRoute(val achievementId: String)

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = LoginRoute
    ) {
        composable<LoginRoute> {
            LoginView(
                onLoginSuccess = {
                    navController.navigate(HomeRoute) {
                        popUpTo(LoginRoute) { inclusive = true }
                    }
                }
            )
        }
        
        composable<HomeRoute> {
            PlayerView(onSoloGameClick = { navController.navigate(GameRoute) })
        }

        composable<GameRoute> {
            GameView(
                onAchievementClick = { achievement ->
                    navController.navigate(AchievementDetailRoute(achievement.id))
                }
            )
        }

        composable<AchievementDetailRoute> {
            AchievementDetailView()
        }
    }
}
