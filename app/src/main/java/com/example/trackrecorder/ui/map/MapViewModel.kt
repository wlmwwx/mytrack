package com.example.trackrecorder.ui.map

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trackrecorder.data.TrackRepository
import com.example.trackrecorder.data.local.TrackWithPoints
import com.example.trackrecorder.data.local.Annotation
import com.example.trackrecorder.data.settings.MapProvider
import com.example.trackrecorder.data.settings.SettingsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapViewModel @Inject constructor(
    private val trackRepository: TrackRepository,
    settingsManager: SettingsManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val trackId: Long = savedStateHandle.get<Long>("trackId")!!

    val trackWithPoints: StateFlow<TrackWithPoints?> = trackRepository.getTrackWithPoints(trackId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val mapProvider: StateFlow<MapProvider> = settingsManager.mapProviderFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MapProvider.GOOGLE
        )

    val annotations: StateFlow<List<Annotation>> = trackRepository.getAnnotationsForTrack(trackId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addAnnotation(latitude: Double, longitude: Double, note: String) {
        viewModelScope.launch {
            val annotation = Annotation(
                trackId = trackId,
                latitude = latitude,
                longitude = longitude,
                note = note
            )
            trackRepository.insertAnnotation(annotation)
        }
    }
}
