package com.studytracker.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {
    companion object {
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DEFAULT_DURATION = intPreferencesKey("default_duration")
        val LAST_SESSION_ID = intPreferencesKey("last_session_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[NOTIFICATIONS_ENABLED] ?: true }

    val defaultDuration: Flow<Int> = context.dataStore.data
        .map { it[DEFAULT_DURATION] ?: 25 }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setDefaultDuration(minutes: Int) {
        context.dataStore.edit { it[DEFAULT_DURATION] = minutes }
    }

    suspend fun setLastSessionId(id: Int) {
        context.dataStore.edit { it[LAST_SESSION_ID] = id }
    }
}
