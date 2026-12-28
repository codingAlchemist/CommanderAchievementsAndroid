package com.example.commanderachievements.api

import com.example.commanderachievements.api.requests.CompleteAchievementRequest
import com.example.commanderachievements.api.requests.LoginRequest
import com.example.commanderachievements.api.responses.CompleteAchievement
import com.example.commanderachievements.models.Achievement
import com.example.commanderachievements.models.Player
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    //region Login
    @POST("player/login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<Player>
    //endregion

    //region achievements
    @GET("achievements")
    suspend fun getAchievements(): Response<Array<Achievement>>

    @POST("player/{playerId}/achievements")
    suspend fun completeAchievement(@Path("playerID") playerId: String, @Body request: CompleteAchievementRequest): Response<CompleteAchievement>
    //endregion

}