package com.example.trackrecorder.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.trackrecorder.data.settings.MapProvider

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val currentInterval by viewModel.locationUpdateInterval.collectAsState()
    var intervalInput by remember { mutableStateOf((currentInterval / 1000).toString()) }
    val mapProvider by viewModel.mapProvider.collectAsState()

    // Update input field if the value changes from outside
    LaunchedEffect(currentInterval) {
        intervalInput = (currentInterval / 1000).toString()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
        ) {
            Text("Location Settings", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = intervalInput,
                onValueChange = { intervalInput = it },
                label = { Text("Update Interval (seconds)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text("Map Settings", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            MapProviderSelection(
                currentProvider = mapProvider,
                onProviderSelected = { viewModel.setMapProvider(it) }
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    val intervalSeconds = intervalInput.toLongOrNull() ?: 5
                    viewModel.setLocationUpdateInterval(intervalSeconds * 1000)
                    // Consider showing a toast or snackbar on save
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Save Settings")
            }
        }
    }
}

@Composable
fun MapProviderSelection(
    currentProvider: MapProvider,
    onProviderSelected: (MapProvider) -> Unit
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onProviderSelected(MapProvider.GOOGLE) }
                .padding(vertical = 8.dp)
        ) {
            RadioButton(
                selected = currentProvider == MapProvider.GOOGLE,
                onClick = { onProviderSelected(MapProvider.GOOGLE) }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Google Maps")
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onProviderSelected(MapProvider.GAODE) }
                .padding(vertical = 8.dp)
        ) {
            RadioButton(
                selected = currentProvider == MapProvider.GAODE,
                onClick = { onProviderSelected(MapProvider.GAODE) }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Gaode Maps (AMap)")
        }
    }
}
