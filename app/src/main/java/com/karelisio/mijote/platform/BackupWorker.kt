package com.karelisio.mijote.platform

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.karelisio.mijote.MijoteApp
import java.util.concurrent.TimeUnit

/** Daily automatic backup (v1 ran it at launch): skipped when the last one is recent or the cookbook empty. */
class BackupWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val container = (applicationContext as MijoteApp).container
        // The v1 data must have been brought over first (the worker may start the process).
        if (!container.awaitReady()) return Result.retry()
        return try {
            container.backups.runAutoBackupIfDue()
            Result.success()
        } catch (e: Exception) {
            Log.e("Mijote", "automatic backup failed", e)
            Result.retry()
        }
    }

    companion object {
        private const val NAME = "daily-backup"

        /** Once a day, when storage is not low; an already scheduled work is kept. */
        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<BackupWorker>(1, TimeUnit.DAYS)
                .setConstraints(Constraints.Builder().setRequiresStorageNotLow(true).build())
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }
}
