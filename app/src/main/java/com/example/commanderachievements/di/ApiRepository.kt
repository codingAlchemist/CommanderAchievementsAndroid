package com.example.commanderachievements.di

import com.example.commanderachievements.api.ApiService
import com.example.commanderachievements.api.BaseApiResponse
import com.example.commanderachievements.api.NetworkResult
import com.example.commanderachievements.api.requests.CompleteAchievementRequest
import com.example.commanderachievements.api.requests.LoginRequest
import com.example.commanderachievements.api.responses.CompleteAchievement
import com.example.commanderachievements.models.Achievement
import com.example.commanderachievements.models.Player
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

interface ApiRepositoryInterface {
    suspend fun login(loginRequest: LoginRequest): Flow<NetworkResult<Player>>
    suspend fun getAchievements(): Flow<NetworkResult<Array<Achievement>>>
    suspend fun completeAchievement(achievementId: String): Flow<NetworkResult<CompleteAchievement>>
}

class ApiRepository @Inject constructor(private val apiService: ApiService) : BaseApiResponse(),
    ApiRepositoryInterface {
    override suspend fun login(loginRequest: LoginRequest): Flow<NetworkResult<Player>> {
        return flow {
            emit(safeApiCall { apiService.login(loginRequest) })
        }.flowOn(Dispatchers.IO)
    }

    //regio`n achievements
    override suspend fun getAchievements(): Flow<NetworkResult<Array<Achievement>>> {
        return flow {
            emit(safeApiCall { apiService.getAchievements() })
        }.flowOn(Dispatchers.IO)
    }
    //endregion

    override suspend fun completeAchievement(achievementId: String): Flow<NetworkResult<CompleteAchievement>> {
        return flow {
            emit(safeApiCall { apiService.completeAchievement(achievementId,
                CompleteAchievementRequest(achievementId)
            ) })
        }.flowOn(Dispatchers.IO)
    }
}
