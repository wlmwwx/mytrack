package com.example.trackrecorder.ui.map

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.trackrecorder.data.settings.MapProvider
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    navController: NavController,
    viewModel: MapViewModel = hiltViewModel()
) {
    val trackWithPoints by viewModel.trackWithPoints.collectAsState()
    val mapProvider by viewModel.mapProvider.collectAsState()
    val annotations by viewModel.annotations.collectAsState()
    val cameraPositionState = rememberCameraPositionState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Track Detail") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(padding)

        var showAnnotationDialog by remember { mutableStateOf(false) }
        var newAnnotationLatLng by remember { mutableStateOf<LatLng?>(null) }

        if (showAnnotationDialog && newAnnotationLatLng != null) {
            AddAnnotationDialog(
                onDismiss = { showAnnotationDialog = false },
                onSave = { note ->
                    viewModel.addAnnotation(
                        latitude = newAnnotationLatLng!!.latitude,
                        longitude = newAnnotationLatLng!!.longitude,
                        note = note
                    )
                    showAnnotationDialog = false
                }
            )
        }

        when (mapProvider) {
            MapProvider.GOOGLE -> {
                GoogleMap(
                    modifier = modifier,
                    cameraPositionState = cameraPositionState,
                    uiSettings = MapUiSettings(zoomControlsEnabled = true),
                    onMapLongClick = { latLng ->
                        newAnnotationLatLng = latLng
                        showAnnotationDialog = true
                    }
                ) {
                    trackWithPoints?.let {
                        val points = it.points.map { point -> LatLng(point.latitude, point.longitude) }
                        if (points.size > 1) {
                            Polyline(
                                points = points,
                                color = Color.Red,
                                width = 10f
                            )
                            // Move camera to show the whole track
                            LaunchedEffect(points) {
                                val boundsBuilder = LatLngBounds.builder()
                                for (point in points) {
                                    boundsBuilder.include(point)
                                }
                                cameraPositionState.move(
                                    CameraUpdateFactory.newLatLngBounds(
                                        boundsBuilder.build(),
                                        100 // padding in pixels
                                    )
                                )
                            }
                        }
                    }
                    annotations.forEach { annotation ->
                        Marker(
                            state = MarkerState(position = LatLng(annotation.latitude, annotation.longitude)),
                            title = annotation.note,
                            snippet = "Annotated on ${java.text.SimpleDateFormat("MMM dd, yyyy").format(java.util.Date(annotation.timestamp))}"
                        )
                    }
                }
            }
            MapProvider.GAODE -> {
                trackWithPoints?.let {
                    GaodeMap(
                        modifier = modifier,
                        points = it.points,
                        annotations = annotations,
                        onMapLongClick = { latLng ->
                            newAnnotationLatLng = LatLng(latLng.latitude, latLng.longitude)
                            showAnnotationDialog = true
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AddAnnotationDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Annotation") },
        text = {
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Enter your note") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(note) },
                enabled = note.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
