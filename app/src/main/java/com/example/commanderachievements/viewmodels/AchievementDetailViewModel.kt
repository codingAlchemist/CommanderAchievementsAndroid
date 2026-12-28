package com.example.commanderachievements.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.commanderachievements.api.NetworkResult
import com.example.commanderachievements.dao.AchievementDao
import com.example.commanderachievements.di.ApiRepositoryInterface
import com.example.commanderachievements.models.Achievement
import com.example.commanderachievements.navigation.AchievementDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class AchievementDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ApiRepositoryInterface,
    private val achievementDao: AchievementDao
) : ViewModel() {
    private val route = savedStateHandle.toRoute<AchievementDetailRoute>()
    private val _achievement = MutableStateFlow<Achievement?>(null)
    val achievement: StateFlow<Achievement?> = _achievement

    private val _isAchievementCompleted = MutableStateFlow(false)
    val isAchievementCompleted: StateFlow<Boolean> = _isAchievementCompleted

    val scoringPlayerID: String? = route.scoringPlayerID
    val scoringPlayerName: String = route.scoringPlayerName
    val completedByPlayerName: String? = route.completedByPlayerName

    init {
        viewModelScope.launch {
            val routeAchievement = Achievement(
                id = route.achievementId,
                title = route.title,
                description = route.description,
                rarity = route.rarity,
                category = route.category,
                points = route.points,
                reward = route.reward
            )
            _achievement.value = if (routeAchievement.title.isNotBlank()) {
                routeAchievement
            } else {
                achievementDao.getById(route.achievementId)
            }
            _isAchievementCompleted.value = route.isCompletedInCurrentGame
        }
    }

    suspend fun completeAchievement(): Result<Unit> {
        _achievement.value ?: return Result.failure(
            IllegalStateException("Achievement not loaded")
        )
        return runCatching {
            _isAchievementCompleted.value = true
        }
    }

    suspend fun refreshAchievementsFromApi(): Result<Unit> {
        return runCatching {
            when (val result = repository.getAchievements().first()) {
                is NetworkResult.Success -> {
                    val loadedAchievements = result.data
                        ?: throw IllegalStateException("The achievements response was empty.")
                    achievementDao.insertAll(loadedAchievements.toList())
                }

                is NetworkResult.Error -> {
                    throw IllegalStateException(result.message ?: "Failed to refresh achievements.")
                }
            }
        }
    }
}
