package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "bytemind_session")

class SessionManager(private val context: Context) {
    companion object {
        private val KEY_TOKEN = stringPreferencesKey("session_token")
        private val KEY_NIK = stringPreferencesKey("session_nik")
    }

    val tokenFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_TOKEN]?.takeIf { it.isNotBlank() }
    }

    suspend fun getToken(): String? {
        return context.dataStore.data.first()[KEY_TOKEN]?.takeIf { it.isNotBlank() }
    }

    suspend fun getSavedNik(): String {
        return context.dataStore.data.first()[KEY_NIK].orEmpty()
    }

    suspend fun saveSession(token: String, nik: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_NIK] = nik
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_TOKEN)
        }
    }
}
