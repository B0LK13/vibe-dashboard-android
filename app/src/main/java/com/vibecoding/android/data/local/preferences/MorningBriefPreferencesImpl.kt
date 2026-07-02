package com.vibecoding.android.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vibecoding.android.domain.repository.MorningBriefPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

private val Context.morningBriefDataStore: DataStore<Preferences> by preferencesDataStore(name = "morning_brief_preferences")

@Singleton
class MorningBriefPreferencesImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : MorningBriefPreferences {

    private val dataStore: DataStore<Preferences> = context.morningBriefDataStore

    override suspend fun isBriefShownToday(): Boolean {
        val preferences = dataStore.data.first()
        val lastShown = preferences[KEY_LAST_SHOWN_DATE]
        val today = LocalDate.now().toString()
        return lastShown == today
    }

    override suspend fun markBriefShownToday() {
        val today = LocalDate.now().toString()
        dataStore.edit { preferences ->
            preferences[KEY_LAST_SHOWN_DATE] = today
        }
    }

    companion object {
        private val KEY_LAST_SHOWN_DATE = stringPreferencesKey("last_shown_date")
    }
}
