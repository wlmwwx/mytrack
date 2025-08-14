package com.example.trackrecorder.ui.history

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.trackrecorder.data.local.Track
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    navController: NavController,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val tracks by viewModel.tracks.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var gpxContentToSave by remember { mutableStateOf<String?>(null) }

    val fileSaverLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/gpx+xml"),
        onResult = { uri ->
            uri?.let {
                scope.launch {
                    gpxContentToSave?.let { content ->
                        context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                            outputStream.write(content.toByteArray())
                        }
                    }
                    gpxContentToSave = null
                }
            }
        }
    )

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            uri?.let {
                viewModel.importTrackFromGpx(it)
            }
        }
    )

    LaunchedEffect(Unit) {
        viewModel.gpxExportFlow.collectLatest { gpxString ->
            gpxContentToSave = gpxString
            val fileName = "track_${System.currentTimeMillis()}.gpx"
            fileSaverLauncher.launch(fileName)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("History") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { filePickerLauncher.launch(arrayOf("application/gpx+xml", "text/xml")) }) {
                        Icon(Icons.Default.Upload, contentDescription = "Import Track")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(tracks) { track ->
                TrackItem(
                    track = track,
                    onDelete = { viewModel.deleteTrack(track.id) },
                    onExport = { viewModel.exportTrackToGpx(track.id) },
                    onItemClick = { trackId ->
                        navController.navigate(com.example.trackrecorder.ui.navigation.Screen.MapScreen.createRoute(trackId))
                    }
                )
            }
        }
    }
}

@Composable
fun TrackItem(
    track: Track,
    onDelete: () -> Unit,
    onExport: () -> Unit,
    onItemClick: (Long) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onItemClick(track.id) },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Track from ${formatTimestamp(track.startTime)}",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "Duration: ${formatDuration(track.endTime, track.startTime)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Row {
                IconButton(onClick = onExport) {
                    Icon(Icons.Default.Share, contentDescription = "Export Track")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Track")
                }
            }
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

private fun formatDuration(endTime: Long?, startTime: Long): String {
    if (endTime == null) return "In progress"
    val durationMillis = endTime - startTime
    val seconds = (durationMillis / 1000) % 60
    val minutes = (durationMillis / (1000 * 60)) % 60
    val hours = (durationMillis / (1000 * 60 * 60))
    return String.format("%02d:%02d:%02d", hours, minutes, seconds)
}
