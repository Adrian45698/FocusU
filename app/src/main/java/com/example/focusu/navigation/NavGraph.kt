package com.example.focusu.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.focusu.ui.screens.AppsScreen
import com.example.focusu.ui.screens.FocusScreen
import com.example.focusu.ui.screens.HomeScreen
import com.example.focusu.ui.screens.HorarioScreen
import com.example.focusu.ui.screens.TareasScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Tareas : Screen("tareas")
    object Horario : Screen("horario")
    object Focus : Screen("focus")
    object Apps : Screen("apps")
}

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    innerPadding: PaddingValues = PaddingValues()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = Modifier.padding(innerPadding)
    ) {
        composable(Screen.Home.route) { HomeScreen() }
        composable(Screen.Tareas.route) { TareasScreen() }
        composable(Screen.Horario.route) { HorarioScreen() }
        composable(Screen.Focus.route) { FocusScreen(onConfigurarApps = { navController.navigate(Screen.Apps.route) }) }
        composable(Screen.Apps.route) { AppsScreen(onBack = { navController.popBackStack() }) }
    }
}