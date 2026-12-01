package com.example.mapped.data.local

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("search_history")

class HistoryDataStore(private val context: Context) {
    companion object {
        private val HISTORY_KEY = stringSetPreferencesKey("history")
        private const val MAX_SIZE = 10
    }

    val historyFlow: Flow<List<String>> = context.dataStore.data.map { prefs ->
        prefs[HISTORY_KEY]?.toList() ?: emptyList()
    }

    suspend fun addQuery(query: String) {
        val current = context.dataStore.data.map { it[HISTORY_KEY]?.toList() ?: emptyList() }
        val newList = mutableListOf(query).apply {
            addAll(current.first().filter { it != query })
            if (size > MAX_SIZE) removeLast()
        }
        context.dataStore.edit { prefs ->
            prefs[HISTORY_KEY] = newList.toSet()
        }
    }

    suspend fun clearHistory() {
        context.dataStore.edit { prefs ->
            prefs.remove(HISTORY_KEY)
        }
    }
}