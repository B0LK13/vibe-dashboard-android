package com.vibecoding.android.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vibecoding.android.domain.repository.CloudSyncPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val Context.cloudSyncDataStore: DataStore<Preferences> by preferencesDataStore(name = "cloud_sync_preferences")

@Singleton
class CloudSyncPreferencesImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : CloudSyncPreferences {

    private val dataStore: DataStore<Preferences> = context.cloudSyncDataStore

    override suspend fun isEnabled(): Boolean {
        val preferences = dataStore.data.first()
        return preferences[KEY_ENABLED] ?: false
    }

    override suspend fun setEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_ENABLED] = enabled
        }
    }

    override suspend fun getEndpoint(): String? {
        val preferences = dataStore.data.first()
        return preferences[KEY_ENDPOINT]
    }

    override suspend fun setEndpoint(endpoint: String) {
        dataStore.edit { preferences ->
            preferences[KEY_ENDPOINT] = endpoint
        }
    }

    companion object {
        private val KEY_ENABLED = booleanPreferencesKey("cloud_sync_enabled")
        private val KEY_ENDPOINT = stringPreferencesKey("cloud_sync_endpoint")
    }
}
