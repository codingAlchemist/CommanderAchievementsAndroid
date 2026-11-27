package com.example.commanderachievements.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.commanderachievements.dao.AchievementDao
import com.example.commanderachievements.models.Achievement
import com.example.commanderachievements.navigation.AchievementDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class AchievementDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    achievementDao: AchievementDao
) : ViewModel() {
    private val _achievement = MutableStateFlow<Achievement?>(null)
    val achievement: StateFlow<Achievement?> = _achievement

    init {
        val route = savedStateHandle.toRoute<AchievementDetailRoute>()
        viewModelScope.launch {
            _achievement.value = achievementDao.getById(route.achievementId)
        }
    }
}
