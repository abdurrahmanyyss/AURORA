package com.aurora.data.repository

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.preferencesDataStore
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class SettingsRepositoryImpl(private val context: Context) : SettingsRepository {

    private val dataStore = context.preferencesDataStore(name = "aurora_settings")

    override suspend fun getString(key: String, defaultValue: String): String {
        return dataStore.data
            .map { preferences -> preferences[stringPreferencesKey(key)] ?: defaultValue }
            .first()
    }

    override suspend fun putString(key: String, value: String) {
        dataStore.edit { preferences ->
            preferences[stringPreferencesKey(key)] = value
        }
    }

    override suspend fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return dataStore.data
            .map { preferences -> preferences[booleanPreferencesKey(key)] ?: defaultValue }
            .first()
    }

    override suspend fun putBoolean(key: String, value: Boolean) {
        dataStore.edit { preferences ->
            preferences[booleanPreferencesKey(key)] = value
        }
    }

    override suspend fun getInt(key: String, defaultValue: Int): Int {
        return dataStore.data
            .map { preferences -> preferences[intPreferencesKey(key)] ?: defaultValue }
            .first()
    }

    override suspend fun putInt(key: String, value: Int) {
        dataStore.edit { preferences ->
            preferences[intPreferencesKey(key)] = value
        }
    }

    override suspend fun getLong(key: String, defaultValue: Long): Long {
        return dataStore.data
            .map { preferences -> preferences[longPreferencesKey(key)] ?: defaultValue }
            .first()
    }

    override suspend fun putLong(key: String, value: Long) {
        dataStore.edit { preferences ->
            preferences[longPreferencesKey(key)] = value
        }
    }
}