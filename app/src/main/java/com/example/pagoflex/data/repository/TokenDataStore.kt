package com.example.pagoflex.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

private const val TOKEN_KEY = "auth_token"
private val tokenKey = stringPreferencesKey(TOKEN_KEY)

class TokenDataStore(private val context: Context) {

    private val dataStore: DataStore<Preferences> = context.dataStore

    val tokenFlow: Flow<String?> = dataStore.data.map { preferences ->
        preferences[tokenKey]
    }

    suspend fun saveToken(token: String) {
        dataStore.edit { preferences ->
            preferences[tokenKey] = token
        }
    }

    suspend fun getToken(): String? = tokenFlow.first()

    fun getTokenSync(): String? {
        var result: String? = null
        runBlocking { result = tokenFlow.first() }
        return result
    }

    suspend fun clearToken() {
        dataStore.edit { preferences ->
            preferences.remove(tokenKey)
        }
    }
}