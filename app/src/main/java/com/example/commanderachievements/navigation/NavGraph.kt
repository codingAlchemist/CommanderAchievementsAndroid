package com.example.commanderachievements.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.commanderachievements.viewmodels.SessionViewModel
import com.example.commanderachievements.views.AchievementDetailView
import com.example.commanderachievements.views.CompletedAchievementsView
import com.example.commanderachievements.views.GameView
import com.example.commanderachievements.views.BluetoothLobbyView
import com.example.commanderachievements.views.LoginView
import com.example.commanderachievements.views.PlayerView
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
object LoginRoute

@Serializable
object HomeRoute

@Serializable
object GameRoute

@Serializable
data class LobbyRoute(val hosting: Boolean)

@Serializable
data class AchievementDetailRoute(val achievementId: String)

@Serializable
object CompletedAchievementsRoute

@Composable
fun NavGraph(sessionViewModel: SessionViewModel = hiltViewModel()) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    var startDestination by remember { mutableStateOf<Any?>(null) }

    LaunchedEffect(Unit) {
        startDestination = if (sessionViewModel.isLoggedIn()) HomeRoute else LoginRoute
    }

    val start = startDestination ?: return

    val onLogout: () -> Unit = {
        scope.launch {
            sessionViewModel.logout()
            navController.navigate(LoginRoute) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = start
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
            PlayerView(
                onSoloGameClick = { navController.navigate(GameRoute) },
                onHostGameClick = { navController.navigate(LobbyRoute(hosting = true)) },
                onJoinGameClick = { navController.navigate(LobbyRoute(hosting = false)) },
                onCompletedAchievementsClick = { navController.navigate(CompletedAchievementsRoute) },
                onLogoutClick = onLogout
            )
        }

        composable<GameRoute> {
            GameView(
                onAchievementClick = { achievement ->
                    navController.navigate(AchievementDetailRoute(achievement.id))
                },
                onLogoutClick = onLogout
            )
        }

        composable<LobbyRoute> { entry ->
            val route = entry.toRoute<LobbyRoute>()
            BluetoothLobbyView(hosting = route.hosting, onBackClick = { navController.popBackStack() })
        }

        composable<AchievementDetailRoute> {
            AchievementDetailView(
                onBackClick = { navController.popBackStack() },
                onCompleteClick = { navController.popBackStack() }
            )
        }

        composable<CompletedAchievementsRoute> {
            CompletedAchievementsView(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
