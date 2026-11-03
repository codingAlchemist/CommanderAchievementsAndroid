package com.example.commanderachievements.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.commanderachievements.api.NetworkResult
import com.example.commanderachievements.api.requests.LoginRequest
import com.example.commanderachievements.di.ApiRepositoryInterface
import com.example.commanderachievements.models.Player
import com.example.commanderachievements.preferences.PreferenceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: ApiRepositoryInterface,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _loginResponse = MutableStateFlow<NetworkResult<Player>?>(null)
    val loginResponse: StateFlow<NetworkResult<Player>?> = _loginResponse.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun login(request: LoginRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.login(request).collect { result ->
                if (result is NetworkResult.Success && result.data != null) {
                    preferenceManager.savePlayer(result.data)
                }
                _loginResponse.value = result
                _isLoading.value = false
            }
        }
    }
}

