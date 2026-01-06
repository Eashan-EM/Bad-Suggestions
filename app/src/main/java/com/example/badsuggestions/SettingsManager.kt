package com.example.badsuggestions
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore

import android.content.Context
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsManager(private val context: Context) {
    val NOTIFICATIONS_ENABLED = booleanPreferencesKey("repeatedNotificationsEnabled")
    val TIME_INTERVAL = intPreferencesKey("timeInterval")
    val TIME_UNIT = stringPreferencesKey("timeUnit")

    val isNotificationsEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[NOTIFICATIONS_ENABLED] ?: false
    }

    val timeInterval: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[TIME_INTERVAL] ?: 100
    }

    val timeUnit: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[TIME_UNIT] ?: "MINUTES"
    }
    suspend fun enableNotifications(value: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[NOTIFICATIONS_ENABLED] = value
        }
    }

    suspend fun setTimeInterval(value: Int) {
        context.dataStore.edit { preferences ->
            preferences[TIME_INTERVAL] = value
        }
    }

    suspend fun setTimeUnit(value: String) {
        context.dataStore.edit { preferences ->
            preferences[TIME_UNIT] = value
        }
    }
}