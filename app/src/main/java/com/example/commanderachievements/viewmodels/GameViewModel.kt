package com.example.commanderachievements.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.commanderachievements.api.NetworkResult
import com.example.commanderachievements.dao.AchievementDao
import com.example.commanderachievements.di.ApiRepositoryInterface
import com.example.commanderachievements.models.Achievement
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

internal fun selectAchievements(
    available: List<Achievement>,
    current: List<Achievement>,
    random: Random = Random.Default
): List<Achievement> {
    val currentIds = current.mapTo(mutableSetOf()) { it.id }
    val (newAchievements, previousAchievements) = available.distinctBy { it.id }
        .partition { it.id !in currentIds }
    return (newAchievements.shuffled(random) + previousAchievements.shuffled(random)).take(3)
}

@HiltViewModel
class GameViewModel @Inject constructor(
    private val repository: ApiRepositoryInterface,
    private val achievementDao: AchievementDao
) : ViewModel() {
    private val _randomAchievements = MutableStateFlow<List<Achievement>>(emptyList())
    val randomAchievements: StateFlow<List<Achievement>> = _randomAchievements
    private val selectionMutex = Mutex()

    private suspend fun selectRandomAchievements() {
        selectionMutex.withLock {
            _randomAchievements.value = selectAchievements(
                available = achievementDao.getAll(),
                current = _randomAchievements.value
            )
        }
    }

    fun refreshRandomAchievements() {
        viewModelScope.launch {
            selectRandomAchievements()
        }
    }

    fun replaceSavedAchievements() {
        viewModelScope.launch {
            achievementDao.deleteAll()
            fetchAndStoreAchievements()
        }
    }

    fun ensureAchievementsAvailableOnStart() {
        viewModelScope.launch {
            if (achievementDao.getAll().isEmpty()) {
                fetchAndStoreAchievements()
            } else {
                selectRandomAchievements()
            }
        }
    }

    private val _loadError = MutableStateFlow<String?>(null)
    val loadError: StateFlow<String?> = _loadError

    private suspend fun fetchAndStoreAchievements() {
        when (val result = repository.getAchievements().first()) {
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

        selectRandomAchievements()
    }
}
