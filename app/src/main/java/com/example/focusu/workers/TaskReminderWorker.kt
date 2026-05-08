package com.example.focusu.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.focusu.FocusApp
import com.example.focusu.MainActivity
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class TaskReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val repository = (applicationContext as FocusApp).repository
        val tareas = repository.tareasPendientes.first()
        val hoy = LocalDate.now()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

        tareas.forEach { tarea ->
            try {
                val fechaTarea = LocalDate.parse(tarea.fechaEntrega, formatter)
                // Avisar si la tarea es mañana
                if (fechaTarea.minusDays(1) == hoy) {
                    showTaskNotification(tarea.titulo, tarea.tipo)
                }
            } catch (e: Exception) {
                // Formato de fecha inválido o error al parsear
            }
        }

        return Result.success()
    }

    private fun showTaskNotification(titulo: String, tipo: String) {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "task_reminder_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Recordatorios de Tareas",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val mensaje = if (tipo.lowercase() == "parcial") "¡Mañana tienes un parcial!" else "¡Mañana vence una tarea!"

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(mensaje)
            .setContentText("No olvides revisar: $titulo")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(titulo.hashCode(), notification)
    }
}
