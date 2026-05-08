package com.example.focusu.ui.screens

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.focusu.FocusApp
import com.example.focusu.data.FocusRepository
import com.example.focusu.data.db.AppBloqueada
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppsViewModel(private val repository: FocusRepository) : ViewModel() {
    val appsBloqueadas = repository.appsBloqueadas.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun toggleApp(packageName: String, appName: String, isBlocked: Boolean) {
        viewModelScope.launch {
            if (isBlocked) {
                repository.eliminarAppBloqueada(AppBloqueada(packageName, appName))
            } else {
                repository.insertarAppBloqueada(AppBloqueada(packageName, appName))
            }
        }
    }
}

class AppsViewModelFactory(private val repository: FocusRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AppsViewModel(repository) as T
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as FocusApp
    val viewModel: AppsViewModel = viewModel(factory = AppsViewModelFactory(app.repository))
    
    val blockedApps by viewModel.appsBloqueadas.collectAsState()
    val installedApps = remember { getInstalledApps(context) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Apps a Bloquear") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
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
            item {
                Text(
                    "Selecciona las apps que quieres bloquear durante el modo Focus.",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(installedApps) { appInfo ->
                val isBlocked = blockedApps.any { it.packageName == appInfo.packageName }
                AppItem(
                    appName = appInfo.loadLabel(context.packageManager).toString(),
                    packageName = appInfo.packageName,
                    isBlocked = isBlocked,
                    onToggle = { viewModel.toggleApp(appInfo.packageName, appInfo.loadLabel(context.packageManager).toString(), isBlocked) }
                )
            }
        }
    }
}

@Composable
fun AppItem(appName: String, packageName: String, isBlocked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(appName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(packageName, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = isBlocked,
            onCheckedChange = { onToggle() }
        )
    }
}

private fun getInstalledApps(context: Context): List<ApplicationInfo> {
    val pm = context.packageManager
    val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
    return apps.filter { app ->
        // Filtrar apps que tienen un icono en el launcher y no son del sistema (opcional)
        pm.getLaunchIntentForPackage(app.packageName) != null && 
        app.packageName != context.packageName
    }.sortedBy { it.loadLabel(pm).toString() }
}
