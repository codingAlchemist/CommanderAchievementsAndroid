package com.example.commanderachievements.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.commanderachievements.api.NetworkResult
import com.example.commanderachievements.dao.AchievementDao
import com.example.commanderachievements.di.ApiRepositoryInterface
import com.example.commanderachievements.models.Achievement
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class GameViewModel @Inject constructor(
    private val repository: ApiRepositoryInterface,
    private val achievementDao: AchievementDao
) : ViewModel() {
    private val _randomAchievements = MutableStateFlow<List<Achievement>>(emptyList())
    val randomAchievements: StateFlow<List<Achievement>> = _randomAchievements

    suspend fun getRandomAchievements(): List<Achievement> =
        achievementDao.getAll().shuffled().take(3)

    fun refreshRandomAchievements() {
        viewModelScope.launch {
            _randomAchievements.value = getRandomAchievements()
        }
    }

    private val _loadError = MutableStateFlow<String?>(null)
    val loadError: StateFlow<String?> = _loadError

    init {
        viewModelScope.launch {
            repository.getAchievements().collect { result ->
                when (result) {
                    is NetworkResult.Success -> {
                        val loadedAchievements = result.data
                        if (loadedAchievements != null) {
                            achievementDao.insertAll(loadedAchievements.toList())
                            _loadError.value = null
                        } else {
                            _loadError.value = "The achievements response was empty."
                        }
                    }

                    is NetworkResult.Error -> {
                        _loadError.value = result.message ?: "Failed to load achievements."
                    }
                }
                _randomAchievements.value = getRandomAchievements()
            }
        }
    }
}
