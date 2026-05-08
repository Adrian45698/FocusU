package com.example.focusu.services

import android.app.*
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.focusu.FocusApp
import com.example.focusu.MainActivity
import com.example.focusu.data.FocusRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first

class FocusService : Service() {

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)
    private lateinit var repository: FocusRepository
    private val TAG = "FocusService"

    override fun onBind(p0: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Servicio creado")
        repository = (applicationContext as FocusApp).repository
        crearCanalNotificacion()
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Modo Focus Activo")
            .setContentText("Estamos protegiendo tu concentración")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setOngoing(true)
            .build()
        
        startForeground(NOTIFICATION_ID, notification)
        iniciarMonitoreo()
    }

    private fun iniciarMonitoreo() {
        serviceScope.launch {
            while (isActive) {
                try {
                    verificarAppEnPrimerPlano()
                } catch (e: Exception) {
                    Log.e(TAG, "Error monitoreando: ${e.message}")
                }
                delay(500) // Reducir a 500ms para mayor rapidez
            }
        }
    }

    private suspend fun verificarAppEnPrimerPlano() {
        val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val time = System.currentTimeMillis()
        
        // Consultar los últimos 5 segundos para no perder eventos
        val events = usageStatsManager.queryEvents(time - 5000, time)
        var lastPackage: String? = null
        val event = UsageEvents.Event()
        
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            // ACTIVITY_RESUMED es el evento clave cuando una app pasa al frente
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                lastPackage = event.packageName
            }
        }

        // Si la app al frente no es la nuestra, verificamos si está bloqueada
        if (lastPackage != null && lastPackage != packageName) {
            val appsBloqueadas = repository.appsBloqueadas.first().map { it.packageName }
            if (appsBloqueadas.contains(lastPackage)) {
                Log.d(TAG, "¡Detección positiva! Bloqueando app: $lastPackage")
                bloquearApp()
            }
        }
    }

    private fun bloquearApp() {
        Log.d(TAG, "Ejecutando bloqueo de app...")
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra("BLOQUEADO", true)
        }
        
        // Intentar lanzar la actividad varias veces si es necesario
        startActivity(intent)
        
        // Opcional: Lanzar un PendingIntent para forzar la visibilidad
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        try {
            pendingIntent.send()
        } catch (e: Exception) {
            Log.e(TAG, "Error enviando PendingIntent: ${e.message}")
        }
    }

    private fun crearCanalNotificacion() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Focus Service Channel",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
    }

    companion object {
        private const val CHANNEL_ID = "FocusServiceChannel"
        private const val NOTIFICATION_ID = 1
    }
}
