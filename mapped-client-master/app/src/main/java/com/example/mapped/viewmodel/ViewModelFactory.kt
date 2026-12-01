package com.example.mapped.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mapped.data.local.HistoryDataStore
import com.example.mapped.data.network.ApiService
import com.example.mapped.data.repository.AuthRepository
import com.example.mapped.data.repository.PlansRepository
import com.example.mapped.utils.TokenManager

class ViewModelFactory(private val context: Context) : ViewModelProvider.Factory {

    private val apiService by lazy { ApiService.create() }
    private val tokenManager by lazy { TokenManager.apply { init(context) } }
    private val historyDataStore by lazy { HistoryDataStore(context) }

    private val authRepository by lazy { AuthRepository(apiService, tokenManager) }
    private val plansRepository by lazy { PlansRepository(apiService, historyDataStore) }

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(authRepository) as T
            }
            modelClass.isAssignableFrom(PlansViewModel::class.java) -> {
                PlansViewModel(
                    SavedStateHandle(),
                    plansRepository,
                    historyDataStore
                ) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
