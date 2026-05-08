package com.example.focusu.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "tareas")
data class Tarea(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val titulo: String,
    val materia: String,
    val tipo: String,        // "trabajo" o "parcial"
    val fechaEntrega: String,
    val completada: Boolean = false,
    val prioridad: Int = 0   // 0=normal, 1=urgente
)

@Entity(tableName = "clases")
data class Clase(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val materia: String,
    val salon: String,
    val diaSemana: Int,      // 1=lunes, 2=martes ... 5=viernes
    val horaInicio: String,  // formato "08:00"
    val horaFin: String,     // formato "10:00"
    val color: String        // color para identificar la materia
)

@Entity(tableName = "sesiones_focus")
data class SesionFocus(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val duracionMinutos: Int,
    val fecha: String,
    val completada: Boolean = false
)

@Entity(tableName = "apps_bloqueadas")
data class AppBloqueada(
    @PrimaryKey
    val packageName: String,
    val appName: String
)