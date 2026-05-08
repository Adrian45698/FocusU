package com.example.focusu.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusDao {

    // --- Tareas ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTarea(tarea: Tarea)

    @Update
    suspend fun actualizarTarea(tarea: Tarea)

    @Delete
    suspend fun eliminarTarea(tarea: Tarea)

    @Query("SELECT * FROM tareas ORDER BY fechaEntrega ASC")
    fun obtenerTodasLasTareas(): Flow<List<Tarea>>

    @Query("SELECT * FROM tareas WHERE completada = 0 ORDER BY fechaEntrega ASC")
    fun obtenerTareasPendientes(): Flow<List<Tarea>>

    // --- Clases ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarClase(clase: Clase)

    @Delete
    suspend fun eliminarClase(clase: Clase)

    @Query("SELECT * FROM clases ORDER BY diaSemana ASC, horaInicio ASC")
    fun obtenerTodasLasClases(): Flow<List<Clase>>

    @Query("SELECT * FROM clases WHERE diaSemana = :dia ORDER BY horaInicio ASC")
    fun obtenerClasesPorDia(dia: Int): Flow<List<Clase>>

    // --- Sesiones Focus ---
    @Insert
    suspend fun insertarSesion(sesion: SesionFocus)

    @Query("SELECT * FROM sesiones_focus ORDER BY fecha DESC")
    fun obtenerSesiones(): Flow<List<SesionFocus>>

    // --- Apps Bloqueadas ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarAppBloqueada(app: AppBloqueada)

    @Delete
    suspend fun eliminarAppBloqueada(app: AppBloqueada)

    @Query("SELECT * FROM apps_bloqueadas")
    fun obtenerAppsBloqueadas(): Flow<List<AppBloqueada>>
}