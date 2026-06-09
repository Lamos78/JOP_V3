package com.luigi.jewelprov3.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "jewelpro_settings")

/**
 * Repository for global configuration values using Jetpack DataStore.
 * Optimized for Samsung Tab A6 (API 27).
 */
class SettingsRepository(private val context: Context) {

    private object PreferencesKeys {
        val GOLD_FIXING = doublePreferencesKey("gold_fixing")
        val DEFAULT_ROUNDING = stringPreferencesKey("default_rounding")
    }

    /**
     * Observable flow for gold fixing (Price of 24kt pure gold per gram).
     */
    val goldFixing: Flow<Double> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.GOLD_FIXING] ?: 0.0
        }

    /**
     * Observable flow for default rounding method.
     * Defaults to "PSYCHO_09" as per V3 specifications.
     */
    val defaultRounding: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[PreferencesKeys.DEFAULT_ROUNDING] ?: "PSYCHO_09"
        }

    /**
     * Update the gold fixing rate.
     */
    suspend fun updateGoldFixing(fixing: Double) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.GOLD_FIXING] = fixing
        }
    }

    /**
     * Update the default rounding method.
     */
    suspend fun updateDefaultRounding(rounding: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DEFAULT_ROUNDING] = rounding
        }
    }
}
