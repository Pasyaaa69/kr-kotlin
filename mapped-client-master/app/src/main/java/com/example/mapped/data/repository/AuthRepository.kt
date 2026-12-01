package com.example.mapped.data.repository

import com.example.mapped.data.network.ApiService
import com.example.mapped.utils.TokenManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    suspend fun register(username: String, password: String): ApiResult<Unit> {
        return try {
            val success = apiService.register(username, password)
            if (success) {
                ApiResult.Success(Unit)
            } else {
                ApiResult.Error("Ошибка регистрации")
            }
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Неизвестная ошибка")
        }
    }

    suspend fun login(username: String, password: String): ApiResult<String> {
        return try {
            val token = apiService.login(username, password)
            if (token != null) {
                tokenManager.saveToken(token)
                ApiResult.Success(token)
            } else {
                ApiResult.Error("Неверный логин или пароль")
            }
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Ошибка подключения к серверу")
        }
    }

    suspend fun logout() {
        tokenManager.clearToken()
    }

    suspend fun isAuthenticated(): Boolean {
        return tokenManager.getToken() != null
    }

    suspend fun getCurrentToken(): String? {
        return tokenManager.getToken()
    }

    // Для реактивных запросов с Flow
    fun loginFlow(username: String, password: String): Flow<ApiResult<String>> = flow {
        emit(ApiResult.Loading)
        val result = login(username, password)
        emit(result)
    }

    fun registerFlow(username: String, password: String): Flow<ApiResult<Unit>> = flow {
        emit(ApiResult.Loading)
        val result = register(username, password)
        emit(result)
    }
}
