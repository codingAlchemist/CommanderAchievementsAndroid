package com.example.commanderachievements.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.commanderachievements.dao.CompletedAchievementDao
import com.example.commanderachievements.models.CompletedAchievement
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class CompletedAchievementsViewModel @Inject constructor(
    completedAchievementDao: CompletedAchievementDao
) : ViewModel() {
    val completedAchievements: StateFlow<List<CompletedAchievement>> =
        completedAchievementDao.observeAll().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}
