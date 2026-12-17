package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "joghd_session_prefs")

class SessionPreferences(private val context: Context) {
    private val KEY_USER_ID = longPreferencesKey("logged_in_user_id")
    private val KEY_DARK_MODE = booleanPreferencesKey("dark_mode_enabled")

    val loggedInUserId: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[KEY_USER_ID]?.takeIf { it > 0L }
    }

    val darkModeEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_DARK_MODE] ?: false
    }

    suspend fun setLoggedInUserId(userId: Long?) {
        context.dataStore.edit { prefs ->
            if (userId == null || userId <= 0L) {
                prefs.remove(KEY_USER_ID)
            } else {
                prefs[KEY_USER_ID] = userId
            }
        }
    }

    suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_DARK_MODE] = enabled
        }
    }
}
