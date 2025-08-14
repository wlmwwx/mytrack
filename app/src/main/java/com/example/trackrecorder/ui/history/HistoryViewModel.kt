package com.example.trackrecorder.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trackrecorder.data.TrackRepository
import com.example.trackrecorder.data.local.Track
import com.example.trackrecorder.util.GpxExporter
import com.example.trackrecorder.util.GpxImporter
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val trackRepository: TrackRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val tracks: StateFlow<List<Track>> = trackRepository.getAllTracks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _gpxExportFlow = MutableSharedFlow<String>()
    val gpxExportFlow: SharedFlow<String> = _gpxExportFlow.asSharedFlow()

    fun deleteTrack(trackId: Long) {
        viewModelScope.launch {
            trackRepository.deleteTrack(trackId)
        }
    }

    fun exportTrackToGpx(trackId: Long) {
        viewModelScope.launch {
            val trackWithPoints = trackRepository.getTrackWithPointsOnce(trackId)
            if (trackWithPoints != null) {
                val gpxString = GpxExporter.toGpxString(trackWithPoints)
                _gpxExportFlow.emit(gpxString)
            }
        }
    }

    fun importTrackFromGpx(uri: Uri) {
        viewModelScope.launch {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                val trackWithPoints = GpxImporter.fromGpxStream(inputStream)
                if (trackWithPoints != null) {
                    trackRepository.insertTrackWithPoints(trackWithPoints)
                } else {
                    // In a real app, show an error message to the user
                }
            }
        }
    }
}
