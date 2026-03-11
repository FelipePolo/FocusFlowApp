package com.fpstudio.focusflow.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.fpstudio.focusflow.presentation.components.BottomNavBar
import com.fpstudio.focusflow.presentation.dashboard.DashboardScreen
import com.fpstudio.focusflow.presentation.focussession.ActiveSessionScreen
import com.fpstudio.focusflow.presentation.history.SessionHistoryScreen

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object ActiveSession : Screen("active_session")
    object SessionHistory : Screen("session_history")
}

@Composable
fun MainNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            // The bottom tab bar is not shown during the active session
            if (currentRoute != Screen.ActiveSession.route) {
                BottomNavBar(navController = navController, currentRoute = currentRoute)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(navController)
            }
            composable("${Screen.ActiveSession.route}/{sensitivity}") {
                ActiveSessionScreen(navController)
            }
            composable(Screen.SessionHistory.route) {
                SessionHistoryScreen(navController)
            }
        }
    }
}
