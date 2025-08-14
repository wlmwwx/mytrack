package com.example.trackrecorder.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class MapProvider {
    GOOGLE, GAODE
}

@Singleton
class SettingsManager @Inject constructor(@ApplicationContext private val context: Context) {

    companion object {
        val KEY_LOCATION_UPDATE_INTERVAL = longPreferencesKey("location_update_interval")
        val KEY_MAP_PROVIDER = stringPreferencesKey("map_provider")
        const val DEFAULT_UPDATE_INTERVAL = 5000L
        val DEFAULT_MAP_PROVIDER = MapProvider.GOOGLE
    }

    val locationUpdateIntervalFlow: Flow<Long> = context.dataStore.data
        .map { preferences ->
            preferences[KEY_LOCATION_UPDATE_INTERVAL] ?: DEFAULT_UPDATE_INTERVAL
        }

    suspend fun setLocationUpdateInterval(interval: Long) {
        context.dataStore.edit { settings ->
            settings[KEY_LOCATION_UPDATE_INTERVAL] = interval
        }
    }

    val mapProviderFlow: Flow<MapProvider> = context.dataStore.data
        .map { preferences ->
            MapProvider.valueOf(
                preferences[KEY_MAP_PROVIDER] ?: DEFAULT_MAP_PROVIDER.name
            )
        }

    suspend fun setMapProvider(provider: MapProvider) {
        context.dataStore.edit { settings ->
            settings[KEY_MAP_PROVIDER] = provider.name
        }
    }
}
