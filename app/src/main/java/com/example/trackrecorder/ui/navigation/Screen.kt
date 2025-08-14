package com.example.trackrecorder.ui.navigation

sealed class Screen(val route: String) {
    object MainScreen : Screen("main_screen")
    object HistoryScreen : Screen("history_screen")
    object MapScreen : Screen("map_screen/{trackId}") {
        fun createRoute(trackId: Long) = "map_screen/$trackId"
    }
    object SettingsScreen : Screen("settings_screen")
}
