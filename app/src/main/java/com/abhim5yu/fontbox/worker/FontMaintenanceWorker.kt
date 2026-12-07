package com.abhim5yu.fontbox.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.abhim5yu.fontbox.data.local.FontDao
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Daily background job that prunes library entries whose backing font file has
 * gone missing (e.g. internal storage was cleared outside the app).
 */
@HiltWorker
class FontMaintenanceWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val dao: FontDao
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            dao.observeAllOnce().forEach { font ->
                if (!File(font.filePath).exists()) dao.delete(font.id)
            }
            Result.success()
        } catch (t: Throwable) {
            Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "fontbox_maintenance"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<FontMaintenanceWorker>(1, TimeUnit.DAYS)
                .setConstraints(Constraints.Builder().setRequiresBatteryNotLow(true).build())
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
