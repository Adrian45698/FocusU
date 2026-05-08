package com.example.focusu

import android.app.Application
import androidx.work.*
import com.example.focusu.data.FocusRepository
import com.example.focusu.data.db.FocusDatabase
import com.example.focusu.workers.ReminderWorker
import com.example.focusu.workers.TaskReminderWorker
import java.util.concurrent.TimeUnit

class FocusApp : Application() {

    val database by lazy { FocusDatabase.getDatabase(this) }
    val repository by lazy { FocusRepository(database.focusDao()) }

    override fun onCreate() {
        super.onCreate()
        configurarRecordatorios()
    }

    private fun configurarRecordatorios() {
        val workManager = WorkManager.getInstance(this)

        // Recordatorio cada 8 horas
        val reminderRequest = PeriodicWorkRequestBuilder<ReminderWorker>(8, TimeUnit.HOURS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.NOT_REQUIRED).build())
            .build()

        workManager.enqueueUniquePeriodicWork(
            "PeriodicReminder",
            ExistingPeriodicWorkPolicy.KEEP,
            reminderRequest
        )

        // Revisión de tareas diarias (cada 24 horas)
        val taskReminderRequest = PeriodicWorkRequestBuilder<TaskReminderWorker>(1, TimeUnit.DAYS)
            .build()

        workManager.enqueueUniquePeriodicWork(
            "TaskReminder",
            ExistingPeriodicWorkPolicy.KEEP,
            taskReminderRequest
        )
    }
}