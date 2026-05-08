package com.example.focusu.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusu.services.FocusService
import kotlinx.coroutines.delay

@Composable
fun FocusScreen(onConfigurarApps: () -> Unit = {}) {
    val context = LocalContext.current
    var tiempoRestante by remember { mutableStateOf(25 * 60) }
    var corriendo by remember { mutableStateOf(false) }
    var sesionesCompletadas by remember { mutableStateOf(0) }
    var enDescanso by remember { mutableStateOf(false) }
    val duracionPomodoro = 25 * 60
    val duracionDescanso = 5 * 60

    LaunchedEffect(corriendo, enDescanso) {
        if (corriendo && !enDescanso) {
            startFocusService(context)
        } else {
            stopFocusService(context)
        }
    }

    LaunchedEffect(corriendo) {
        while (corriendo && tiempoRestante > 0) {
            delay(1000)
            tiempoRestante--
        }
        if (tiempoRestante == 0 && corriendo) {
            corriendo = false
            if (!enDescanso) {
                sesionesCompletadas++
                enDescanso = true
                tiempoRestante = duracionDescanso
            } else {
                enDescanso = false
                tiempoRestante = duracionPomodoro
            }
        }
    }

    val pulseAnim = rememberInfiniteTransition(label = "pulse")
    val scale by pulseAnim.animateFloat(
        initialValue = 1f,
        targetValue = if (corriendo) 1.04f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val minutos = tiempoRestante / 60
    val segundos = tiempoRestante % 60
    val progreso = if (!enDescanso)
        tiempoRestante.toFloat() / duracionPomodoro
    else
        tiempoRestante.toFloat() / duracionDescanso

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (enDescanso) "☕ Descanso" else "🎯 Modo Focus",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onConfigurarApps) {
                Icon(Icons.Default.Settings, contentDescription = "Configurar Apps")
            }
        }

        Text(
            text = if (enDescanso) "Tómate un respiro" else "Concéntrate, tú puedes",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.Start)
        )

        Box(contentAlignment = Alignment.Center) {
            CircularProgressIndicator(
                progress = { progreso },
                modifier = Modifier.size(240.dp).scale(scale),
                strokeWidth = 10.dp,
                color = if (enDescanso)
                    MaterialTheme.colorScheme.tertiary
                else
                    MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "%02d:%02d".format(minutos, segundos),
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (enDescanso) "descanso" else "pomodoro",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            FilledTonalButton(
                onClick = {
                    corriendo = false
                    enDescanso = false
                    tiempoRestante = duracionPomodoro
                },
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = "Reiniciar")
            }

            Button(
                onClick = { corriendo = !corriendo },
                modifier = Modifier.height(56.dp).width(140.dp),
                shape = CircleShape
            ) {
                Icon(
                    if (corriendo) Icons.Filled.Close else Icons.Filled.PlayArrow,
                    contentDescription = if (corriendo) "Pausar" else "Iniciar",
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (corriendo) "Pausar" else "Iniciar",
                    fontSize = 16.sp
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$sesionesCompletadas",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Sesiones hoy",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${sesionesCompletadas * 25}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Minutos enfocado",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "¿Cómo funciona el Pomodoro?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("🎯 25 minutos de concentración total", fontSize = 13.sp)
                Text("☕ 5 minutos de descanso", fontSize = 13.sp)
                Text("🔄 Repite el ciclo", fontSize = 13.sp)
            }
        }
    }
}

private fun startFocusService(context: Context) {
    val intent = Intent(context, FocusService::class.java)
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
        context.startForegroundService(intent)
    } else {
        context.startService(intent)
    }
}

private fun stopFocusService(context: Context) {
    context.stopService(Intent(context, FocusService::class.java))
}