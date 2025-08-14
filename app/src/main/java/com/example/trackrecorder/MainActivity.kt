package com.example.trackrecorder

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.trackrecorder.services.LocationTrackingService
import com.example.trackrecorder.ui.history.HistoryScreen
import com.example.trackrecorder.ui.main.MainViewModel
import com.example.trackrecorder.ui.map.MapScreen
import com.example.trackrecorder.ui.navigation.Screen
import com.example.trackrecorder.ui.settings.SettingsScreen
import com.example.trackrecorder.ui.theme.TrackRecorderTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TrackRecorderTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Screen.MainScreen.route) {
        composable(Screen.MainScreen.route) {
            MainScreenWrapper(navController = navController)
        }
        composable(Screen.HistoryScreen.route) {
            HistoryScreen(navController = navController)
        }
        composable(
            route = Screen.MapScreen.route,
            arguments = listOf(navArgument("trackId") { type = NavType.LongType })
        ) {
            MapScreen(navController = navController)
        }
        composable(Screen.SettingsScreen.route) {
            SettingsScreen(navController = navController)
        }
    }
}

@Composable
fun MainScreenWrapper(
    navController: NavController,
    viewModel: MainViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val isTracking by viewModel.isTracking.observeAsState(initial = false)

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                sendCommandToService(context, LocationTrackingService.ACTION_START_OR_RESUME_SERVICE)
            }
        }
    )

    val onToggleTrackingClick = {
        if (isTracking) {
            sendCommandToService(context, LocationTrackingService.ACTION_STOP_SERVICE)
        } else {
            when (PackageManager.PERMISSION_GRANTED) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) -> {
                    sendCommandToService(context, LocationTrackingService.ACTION_START_OR_RESUME_SERVICE)
                }
                else -> {
                    permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
            }
        }
    }

    MainScreen(
        isTracking = isTracking,
        onToggleTracking = onToggleTrackingClick,
        onNavigateToHistory = { navController.navigate(Screen.HistoryScreen.route) },
        onNavigateToSettings = { navController.navigate(Screen.SettingsScreen.route) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    isTracking: Boolean,
    onToggleTracking: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Track Recorder") },
                actions = {
                    IconButton(onClick = onNavigateToHistory) {
                        Icon(Icons.Default.History, contentDescription = "History")
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onToggleTracking,
                modifier = Modifier.padding(16.dp)
            ) {
                Text(text = if (isTracking) "Stop Tracking" else "Start Tracking")
            }
        }
    }
}

private fun sendCommandToService(context: Context, action: String) {
    val intent = Intent(context, LocationTrackingService::class.java).also {
        it.action = action
    }
    context.startService(intent)
}
