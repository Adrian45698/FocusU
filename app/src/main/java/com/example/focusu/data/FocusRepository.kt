package com.example.focusu.data

import com.example.focusu.data.db.AppBloqueada
import com.example.focusu.data.db.Clase
import com.example.focusu.data.db.FocusDao
import com.example.focusu.data.db.SesionFocus
import com.example.focusu.data.db.Tarea
import kotlinx.coroutines.flow.Flow

class FocusRepository(private val dao: FocusDao) {

    // --- Tareas ---
    val todasLasTareas: Flow<List<Tarea>> = dao.obtenerTodasLasTareas()
    val tareasPendientes: Flow<List<Tarea>> = dao.obtenerTareasPendientes()

    suspend fun insertarTarea(tarea: Tarea) = dao.insertarTarea(tarea)
    suspend fun actualizarTarea(tarea: Tarea) = dao.actualizarTarea(tarea)
    suspend fun eliminarTarea(tarea: Tarea) = dao.eliminarTarea(tarea)

    // --- Clases ---
    val todasLasClases: Flow<List<Clase>> = dao.obtenerTodasLasClases()

    fun clasesPorDia(dia: Int): Flow<List<Clase>> = dao.obtenerClasesPorDia(dia)

    suspend fun insertarClase(clase: Clase) = dao.insertarClase(clase)
    suspend fun eliminarClase(clase: Clase) = dao.eliminarClase(clase)

    // --- Sesiones Focus ---
    val sesiones: Flow<List<SesionFocus>> = dao.obtenerSesiones()

    suspend fun insertarSesion(sesion: SesionFocus) = dao.insertarSesion(sesion)

    // --- Apps Bloqueadas ---
    val appsBloqueadas: Flow<List<AppBloqueada>> = dao.obtenerAppsBloqueadas()

    suspend fun insertarAppBloqueada(app: AppBloqueada) = dao.insertarAppBloqueada(app)
    suspend fun eliminarAppBloqueada(app: AppBloqueada) = dao.eliminarAppBloqueada(app)
}