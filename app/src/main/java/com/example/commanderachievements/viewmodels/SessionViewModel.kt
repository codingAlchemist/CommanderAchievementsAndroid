package com.example.commanderachievements.viewmodels

import androidx.lifecycle.ViewModel
import com.example.commanderachievements.preferences.PreferenceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    suspend fun isLoggedIn(): Boolean =
        runCatching { preferenceManager.playerFlow.first() != null }.getOrDefault(false)

    suspend fun logout() = preferenceManager.clearPlayer()
}
