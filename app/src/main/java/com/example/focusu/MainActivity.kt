package com.example.focusu

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.focusu.navigation.NavGraph
import com.example.focusu.navigation.Screen
import com.example.focusu.ui.theme.FocusUTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FocusUTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                var mostrarDialogoUsage by remember { mutableStateOf(!tienePermisosUsage()) }
                var mostrarDialogoOverlay by remember { mutableStateOf(!tienePermisosOverlay()) }

                if (mostrarDialogoUsage) {
                    AlertDialog(
                        onDismissRequest = { mostrarDialogoUsage = false },
                        title = { Text("Permiso de Uso") },
                        text = { Text("Necesitamos acceso a las estadísticas de uso para saber qué apps bloquear.") },
                        confirmButton = {
                            Button(onClick = {
                                solicitarPermisosUsage()
                                mostrarDialogoUsage = false
                            }) { Text("Ir a Ajustes") }
                        },
                        dismissButton = {
                            TextButton(onClick = { mostrarDialogoUsage = false }) { Text("Ahora no") }
                        }
                    )
                } else if (mostrarDialogoOverlay) {
                    AlertDialog(
                        onDismissRequest = { mostrarDialogoOverlay = false },
                        title = { Text("Permiso de Superposición") },
                        text = { Text("Para que el bloqueo sea efectivo y la app vuelva al frente, necesitamos permiso para mostrarse sobre otras apps.") },
                        confirmButton = {
                            Button(onClick = {
                                solicitarPermisosOverlay()
                                mostrarDialogoOverlay = false
                            }) { Text("Conceder") }
                        },
                        dismissButton = {
                            TextButton(onClick = { mostrarDialogoOverlay = false }) { Text("Ahora no") }
                        }
                    )
                }

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                                label = { Text("Inicio") },
                                selected = currentRoute == Screen.Home.route,
                                onClick = { navController.navigate(Screen.Home.route) }
                            )
                            NavigationBarItem(
                                icon = { Icon(Icons.Filled.List, contentDescription = "Tareas") },
                                label = { Text("Tareas") },
                                selected = currentRoute == Screen.Tareas.route,
                                onClick = { navController.navigate(Screen.Tareas.route) }
                            )
                            NavigationBarItem(
                                icon = { Icon(Icons.Filled.DateRange, contentDescription = "Horario") },
                                label = { Text("Horario") },
                                selected = currentRoute == Screen.Horario.route,
                                onClick = { navController.navigate(Screen.Horario.route) }
                            )
                            NavigationBarItem(
                                icon = { Icon(Icons.Filled.Star, contentDescription = "Focus") },
                                label = { Text("Focus") },
                                selected = currentRoute == Screen.Focus.route,
                                onClick = { navController.navigate(Screen.Focus.route) }
                            )
                        }
                    }
                ) { innerPadding ->
                    NavGraph(
                        navController = navController,
                        innerPadding = innerPadding
                    )
                }
            }
        }
    }

    private fun tienePermisosUsage(): Boolean {
        val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), packageName)
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun solicitarPermisosUsage() {
        startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
    }

    private fun tienePermisosOverlay(): Boolean {
        return Settings.canDrawOverlays(this)
    }

    private fun solicitarPermisosOverlay() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        startActivity(intent)
    }
}
