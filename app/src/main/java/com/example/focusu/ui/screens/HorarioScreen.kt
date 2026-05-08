package com.example.focusu.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.focusu.FocusApp
import com.example.focusu.data.db.Clase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HorarioViewModel(
    private val repository: com.example.focusu.data.FocusRepository
) : ViewModel() {
    val clases = repository.todasLasClases.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    fun agregarClase(clase: Clase) = viewModelScope.launch { repository.insertarClase(clase) }
    fun eliminarClase(clase: Clase) = viewModelScope.launch { repository.eliminarClase(clase) }
}

class HorarioViewModelFactory(
    private val repository: com.example.focusu.data.FocusRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return HorarioViewModel(repository) as T
    }
}

val diasSemana = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes")
val coloresMateria = listOf("#4A90D9", "#E85D26", "#2ECC71", "#9B59B6", "#F39C12", "#1ABC9C")

@Composable
fun HorarioScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as FocusApp
    val viewModel: HorarioViewModel = viewModel(
        factory = HorarioViewModelFactory(app.repository)
    )

    val clases by viewModel.clases.collectAsState()
    var mostrarDialogo by remember { mutableStateOf(false) }
    var diaSeleccionado by remember { mutableStateOf(1) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mostrarDialogo = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar clase")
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
                Text("Horario", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    diasSemana.forEachIndexed { index, dia ->
                        FilterChip(
                            selected = diaSeleccionado == index + 1,
                            onClick = { diaSeleccionado = index + 1 },
                            label = { Text(dia.take(3), fontSize = 12.sp) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = diasSemana[diaSeleccionado - 1],
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            val clasesDia = clases.filter { it.diaSemana == diaSeleccionado }

            if (clasesDia.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No hay clases este día\nToca + para agregar",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                items(clasesDia) { clase ->
                    ClaseCard(clase = clase, onEliminar = { viewModel.eliminarClase(clase) })
                }
            }
        }
    }

    if (mostrarDialogo) {
        AgregarClaseDialogo(
            onDismiss = { mostrarDialogo = false },
            onAgregar = { materia, salon, dia, inicio, fin, color ->
                viewModel.agregarClase(
                    Clase(
                        materia = materia,
                        salon = salon,
                        diaSemana = dia,
                        horaInicio = inicio,
                        horaFin = fin,
                        color = color
                    )
                )
                mostrarDialogo = false
            }
        )
    }
}

@Composable
fun ClaseCard(clase: Clase, onEliminar: () -> Unit) {
    val color = try { Color(android.graphics.Color.parseColor(clase.color)) }
    catch (e: Exception) { MaterialTheme.colorScheme.primary }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(80.dp)
                    .background(color)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            ) {
                Text(clase.materia, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("📍 ${clase.salon}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("🕐 ${clase.horaInicio} - ${clase.horaFin}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = Color.Red)
            }
        }
    }
}

@Composable
fun AgregarClaseDialogo(
    onDismiss: () -> Unit,
    onAgregar: (String, String, Int, String, String, String) -> Unit
) {
    var materia by remember { mutableStateOf("") }
    var salon by remember { mutableStateOf("") }
    var diaSeleccionado by remember { mutableStateOf(1) }
    var horaInicio by remember { mutableStateOf("") }
    var horaFin by remember { mutableStateOf("") }
    var colorSeleccionado by remember { mutableStateOf(coloresMateria[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva clase") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = materia,
                    onValueChange = { materia = it },
                    label = { Text("Materia") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = salon,
                    onValueChange = { salon = it },
                    label = { Text("Salón") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = horaInicio,
                    onValueChange = { horaInicio = it },
                    label = { Text("Hora inicio (ej: 08:00)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = horaFin,
                    onValueChange = { horaFin = it },
                    label = { Text("Hora fin (ej: 10:00)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Día:", fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    diasSemana.forEachIndexed { index, dia ->
                        FilterChip(
                            selected = diaSeleccionado == index + 1,
                            onClick = { diaSeleccionado = index + 1 },
                            label = { Text(dia.take(3), fontSize = 11.sp) }
                        )
                    }
                }
                Text("Color:", fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    coloresMateria.forEach { color ->
                        val c = try { Color(android.graphics.Color.parseColor(color)) }
                        catch (e: Exception) { Color.Gray }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(c, RoundedCornerShape(50))
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) { colorSeleccionado = color }
                        ) {
                            if (colorSeleccionado == color) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .background(Color.White, RoundedCornerShape(50))
                                        .align(Alignment.Center)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (materia.isNotBlank() && salon.isNotBlank()) {
                        onAgregar(materia, salon, diaSeleccionado, horaInicio, horaFin, colorSeleccionado)
                    }
                }
            ) { Text("Agregar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}