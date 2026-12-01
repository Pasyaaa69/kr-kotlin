package com.example.mapped.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mapped.data.repository.ApiResult
import com.example.mapped.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val authState = _authState.asStateFlow()

    fun register(username: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading

            val result = authRepository.register(username, password)
            when (result) {
                is ApiResult.Success -> {
                    _authState.value = AuthUiState.Success("Регистрация успешна")
                }
                is ApiResult.Error -> {
                    _authState.value = AuthUiState.Error(result.message)
                }
                else -> {}
            }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading

            val result = authRepository.login(username, password)
            when (result) {
                is ApiResult.Success -> {
                    _authState.value = AuthUiState.Success("Вход выполнен")
                }
                is ApiResult.Error -> {
                    _authState.value = AuthUiState.Error(result.message)
                }
                else -> {}
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _authState.value = AuthUiState.Unauthenticated
        }
    }

    fun resetState() {
        _authState.value = AuthUiState.Idle
    }

    suspend fun checkAuthentication(): Boolean {
        // Используем синхронный метод
        return authRepository.isAuthenticated()
    }
}

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val message: String) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
    object Unauthenticated : AuthUiState()
}