package com.habitflow.app.notifications

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

/**
 * Flexible reminder/background-work foundation.
 * Exact clock-time habit reminders should be scheduled with AlarmManager
 * after requesting the relevant Android permissions where applicable.
 */
class ReminderScheduler(private val context: Context) {
    fun scheduleMaintenance() {
        val request = PeriodicWorkRequestBuilder<MaintenanceWorker>(1, TimeUnit.DAYS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "habitflow-maintenance",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}

class MaintenanceWorker(
    appContext: Context,
    params: WorkerParameters
) : Worker(appContext, params) {
    override fun doWork(): Result = Result.success()
}
