package com.example.mapped.ui.screens

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mapped.ui.components.HistoryList
import com.example.mapped.ui.components.PlanCard
import com.example.mapped.ui.components.SearchBar
import com.example.mapped.ui.components.ThemeSwitch
import com.example.mapped.ui.theme.LocalDarkTheme
import com.example.mapped.viewmodel.PlansViewModel
import com.example.mapped.viewmodel.ViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlansScreen(navController: NavController) {
    val context = LocalContext.current
    val viewModel: PlansViewModel = viewModel(factory = ViewModelFactory(context))
    val uiState by viewModel.uiState.collectAsState()
    val history by viewModel.history.collectAsState()
    val darkTheme = LocalDarkTheme.current
    var isHistoryVisible by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Производственные планы") },
                actions = {
                    ThemeSwitch(isDark = darkTheme.value) { darkTheme.value = it }
                    IconButton(onClick = { viewModel.refreshPlans() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            SearchBar(
                query = uiState.searchQuery,
                onQueryChange = { viewModel.updateSearchQuery(it) },
                onClear = { viewModel.clearSearch() },
                onFocus = { isHistoryVisible = history.isNotEmpty() }
            )

            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                uiState.error != null -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(uiState.error!!, color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.retryLastQuery() }) {
                            Text("Обновить")
                        }
                    }
                }
                isHistoryVisible && uiState.searchQuery.isEmpty() && history.isNotEmpty() -> {
                    HistoryList(
                        history = history,
                        onItemClick = { query ->
                            viewModel.updateSearchQuery(query)
                            isHistoryVisible = false
                        },
                        onClearHistory = { viewModel.clearHistory() }
                    )
                }
                !uiState.hasSearchResults && uiState.searchQuery.isNotEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Нет результатов поиска")
                    }
                }
                else -> {
                    LazyColumn {
                        items(uiState.filteredPlans) { plan ->
                            PlanCard(
                                plan = plan,
                                onClick = { viewModel.addToHistory(plan.title) }
                            )
                        }
                    }
                }
            }
        }
    }
}
