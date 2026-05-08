package com.example.focusu.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.focusu.FocusApp
import com.example.focusu.data.db.Tarea
import com.example.focusu.ui.TareaViewModel
import com.example.focusu.ui.TareaViewModelFactory

@Composable
fun TareasScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as FocusApp
    val viewModel: TareaViewModel = viewModel(
        factory = TareaViewModelFactory(app.repository)
    )

    val todasLasTareas by viewModel.todasLasTareas.collectAsState()
    var mostrarDialogo by remember { mutableStateOf(false) }
    var filtro by remember { mutableStateOf("todas") }

    val tareasFiltradas = when (filtro) {
        "pendientes" -> todasLasTareas.filter { !it.completada }
        "completadas" -> todasLasTareas.filter { it.completada }
        "parciales" -> todasLasTareas.filter { it.tipo == "parcial" }
        "trabajos" -> todasLasTareas.filter { it.tipo == "trabajo" }
        else -> todasLasTareas
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mostrarDialogo = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar tarea")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Mis tareas",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "todas" to "Todas",
                        "pendientes" to "Pendientes",
                        "parciales" to "Parciales",
                        "trabajos" to "Trabajos",
                        "completadas" to "Hechas"
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = filtro == key,
                            onClick = { filtro = key },
                            label = { Text(label, fontSize = 12.sp) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (tareasFiltradas.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(56.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No hay tareas aquí",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                items(tareasFiltradas) { tarea ->
                    TareaCardCompleta(
                        tarea = tarea,
                        onCompletar = { viewModel.completarTarea(tarea) },
                        onEliminar = { viewModel.eliminarTarea(tarea) }
                    )
                }
            }
        }
    }

    if (mostrarDialogo) {
        AgregarTareaDialogo(
            onDismiss = { mostrarDialogo = false },
            onAgregar = { titulo, materia, tipo, fecha ->
                viewModel.agregarTarea(
                    Tarea(
                        titulo = titulo,
                        materia = materia,
                        tipo = tipo,
                        fechaEntrega = fecha
                    )
                )
                mostrarDialogo = false
            }
        )
    }
}

@Composable
fun TareaCardCompleta(
    tarea: Tarea,
    onCompletar: () -> Unit,
    onEliminar: () -> Unit
) {
    val colorFondo = when {
        tarea.completada -> MaterialTheme.colorScheme.surfaceVariant
        tarea.tipo == "parcial" -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.secondaryContainer
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = colorFondo)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (tarea.tipo == "parcial") "📝 Parcial" else "📋 Trabajo",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (tarea.completada) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "✅ Completada",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tarea.titulo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = tarea.materia,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "📅 ${tarea.fechaEntrega}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (!tarea.completada) {
                    IconButton(onClick = onCompletar) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = "Completar",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                IconButton(onClick = onEliminar) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Eliminar",
                        tint = Color.Red
                    )
                }
            }
        }
    }
}