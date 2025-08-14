package com.example.trackrecorder.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trackrecorder.data.settings.MapProvider
import com.example.trackrecorder.data.settings.SettingsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsManager: SettingsManager
) : ViewModel() {

    val locationUpdateInterval: StateFlow<Long> = settingsManager.locationUpdateIntervalFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SettingsManager.DEFAULT_UPDATE_INTERVAL
        )

    fun setLocationUpdateInterval(interval: Long) {
        viewModelScope.launch {
            settingsManager.setLocationUpdateInterval(interval)
        }
    }

    val mapProvider: StateFlow<MapProvider> = settingsManager.mapProviderFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SettingsManager.DEFAULT_MAP_PROVIDER
        )

    fun setMapProvider(provider: MapProvider) {
        viewModelScope.launch {
            settingsManager.setMapProvider(provider)
        }
    }
}
