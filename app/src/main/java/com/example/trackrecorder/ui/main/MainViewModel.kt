package com.example.trackrecorder.ui.main

import androidx.lifecycle.ViewModel
import com.example.trackrecorder.services.LocationTrackingService
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor() : ViewModel() {

    val isTracking = LocationTrackingService.isTracking

}
