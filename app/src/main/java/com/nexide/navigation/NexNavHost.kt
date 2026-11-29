package com.nexide.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nexide.ui.screens.*

@Composable
fun NexNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = NexRoutes.DASHBOARD) {
        composable(NexRoutes.DASHBOARD) { DashboardScreen() }
        composable(NexRoutes.PROJECTS) { ProjectsScreen() }
        composable(NexRoutes.BUILD) { BuildScreen() }
        composable(NexRoutes.SETTINGS) { SettingsScreen() }
    }
}