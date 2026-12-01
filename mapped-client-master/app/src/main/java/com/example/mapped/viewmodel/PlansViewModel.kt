package com.example.mapped.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mapped.data.model.Plan
import com.example.mapped.data.local.HistoryDataStore
import com.example.mapped.data.repository.PlansRepository
import com.example.mapped.data.repository.ApiResult
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PlansViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val plansRepository: PlansRepository,
    private val historyDataStore: HistoryDataStore
) : ViewModel() {

    private val _searchQuery = savedStateHandle.getStateFlow("searchQuery", "")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _uiState = MutableStateFlow(PlansUiState())
    val uiState: StateFlow<PlansUiState> = _uiState.asStateFlow()

    val history: StateFlow<List<String>> = historyDataStore.historyFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun loadPlans() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val result = plansRepository.fetchPlans()
            when (result) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            allPlans = result.data,
                            error = null
                        )
                    }
                    performSearch(_searchQuery.value)
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
                else -> {}
            }
        }
    }

    fun updateSearchQuery(query: String) {
        savedStateHandle["searchQuery"] = query
        performSearch(query)
    }

    private fun performSearch(query: String) {
        val currentState = _uiState.value
        if (query.isBlank()) {
            _uiState.update {
                it.copy(
                    filteredPlans = currentState.allPlans,
                    searchQuery = query,
                    hasSearchResults = currentState.allPlans.isNotEmpty()
                )
            }
        } else {
            val filtered = currentState.allPlans.filter { plan ->
                plan.title.contains(query, ignoreCase = true) ||
                        plan.description.contains(query, ignoreCase = true)
            }

            _uiState.update {
                it.copy(
                    filteredPlans = filtered,
                    searchQuery = query,
                    hasSearchResults = filtered.isNotEmpty()
                )
            }

            if (filtered.isNotEmpty()) {
                viewModelScope.launch {
                    historyDataStore.addQuery(query)
                }
            }
        }
    }

    fun retryLastQuery() {
        loadPlans()
    }

    fun clearSearch() {
        updateSearchQuery("")
    }

    fun clearHistory() {
        viewModelScope.launch {
            historyDataStore.clearHistory()
        }
    }

    fun addToHistory(query: String) {
        if (query.isNotBlank()) {
            viewModelScope.launch {
                historyDataStore.addQuery(query)
            }
        }
    }

    fun refreshPlans() {
        plansRepository.clearCache()
        loadPlans()
    }
}

data class PlansUiState(
    val isLoading: Boolean = false,
    val isSearching: Boolean = false,
    val allPlans: List<Plan> = emptyList(),
    val filteredPlans: List<Plan> = emptyList(),
    val searchQuery: String = "",
    val hasSearchResults: Boolean = true,
    val error: String? = null
)