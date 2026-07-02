package com.vibecoding.android.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.vibecoding.android.presentation.screens.DashboardScreen
import com.vibecoding.android.presentation.screens.JournalScreen
import com.vibecoding.android.presentation.screens.ObjectivesScreen
import com.vibecoding.android.presentation.screens.TrackerScreen
import com.vibecoding.android.presentation.screens.GoalsScreen
import com.vibecoding.android.presentation.screens.TelemetrySettingsScreen
import com.vibecoding.android.presentation.screens.VaultScreen

sealed class Screen(val route: String) {
    data object Tracker : Screen("tracker")
    data object Journal : Screen("journal")
    data object Vault : Screen("vault")
    data object Dashboard : Screen("dashboard")
    data object Goals : Screen("goals")
    data object Objectives : Screen("objectives")
    data object Telemetry : Screen("telemetry")
}

@Composable
fun VibeNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Tracker.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Tracker.route) { TrackerScreen() }
        composable(Screen.Journal.route) { JournalScreen() }
        composable(Screen.Vault.route) { VaultScreen() }
        composable(Screen.Dashboard.route) { DashboardScreen() }
        composable(Screen.Goals.route) { GoalsScreen() }
        composable(Screen.Objectives.route) { ObjectivesScreen() }
        composable(Screen.Telemetry.route) { TelemetrySettingsScreen() }
    }
}
