package de.ares.mobile

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

class AresWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("ares_local", Context.MODE_PRIVATE)
        prefs.edit().putLong("last_check", System.currentTimeMillis()).apply()
        appendLog(prefs, "Automatische lokale Hintergrundprüfung ausgeführt")
        return Result.success()
    }

    companion object {
        fun runOnce(context: Context) {
            val request = OneTimeWorkRequestBuilder<AresWorker>().build()
            WorkManager.getInstance(context).enqueue(request)
        }
    }
}

object AresScheduler {
    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<AresWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "ares_local_background_check",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
