package com.example.mapped.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("auth")

object TokenManager {
    private lateinit var appContext: Context
    private val TOKEN_KEY = stringPreferencesKey("token")

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    suspend fun saveToken(token: String) {
        appContext.dataStore.edit { preferences ->
            preferences[TOKEN_KEY] = token
        }
    }

    suspend fun clearToken() {
        appContext.dataStore.edit { preferences ->
            preferences.remove(TOKEN_KEY)
        }
    }

    suspend fun getToken(): String? {
        return appContext.dataStore.data.map { preferences ->
            preferences[TOKEN_KEY]
        }.first()
    }

    fun getTokenSync(): String? {
        return runBlocking {
            getToken()
        }
    }

    fun getTokenFlow(): Flow<String?> {
        return appContext.dataStore.data.map { preferences ->
            preferences[TOKEN_KEY]
        }
    }

    fun isAuthenticatedSync(): Boolean {
        return runBlocking {
            getToken() != null
        }
    }
}
