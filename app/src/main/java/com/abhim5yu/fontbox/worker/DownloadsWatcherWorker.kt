package com.abhim5yu.fontbox.worker

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.abhim5yu.fontbox.data.repository.FontRepository
import com.abhim5yu.fontbox.data.repository.SettingsRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

/**
 * Periodically (every ~15 min, the WorkManager minimum) scans the public Downloads
 * collection for font files added since the last run and imports any that aren't
 * already in the library (duplicate check is by content hash, so a renamed re-download
 * is still recognised).
 *
 * Scoped-storage caveat: on Android 12L and below this sees downloads added by any app
 * (READ_EXTERNAL_STORAGE, see AndroidManifest.xml). On Android 13+ there is no
 * non-sensitive permission that grants visibility into other apps' MediaStore.Downloads
 * entries — only MANAGE_EXTERNAL_STORAGE does, which this app does not request. So on 13+
 * this worker reliably sees only files FontBox's own process could see (e.g. downloads the
 * user saved via a share action into this app), not everything another app saves silently.
 */
@HiltWorker
class DownloadsWatcherWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val repository: FontRepository,
    private val settings: SettingsRepository
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        if (!settings.autoImportEnabled.first()) return Result.success()
        return try {
            val lastScanMs = settings.lastDownloadsScan()
            val nowMs = System.currentTimeMillis()
            queryNewDownloads(lastScanMs).forEach { uri -> repository.importFont(uri) }
            settings.setLastDownloadsScan(nowMs)
            Result.success()
        } catch (t: Throwable) {
            Result.retry()
        }
    }

    private fun queryNewDownloads(sinceMs: Long): List<Uri> {
        val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Downloads._ID, MediaStore.Downloads.DISPLAY_NAME)
        val selection = "${MediaStore.Downloads.DATE_ADDED} > ?"
        val args = arrayOf((sinceMs / 1000).toString())
        val results = mutableListOf<Uri>()
        applicationContext.contentResolver.query(collection, projection, selection, args, null)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads.DISPLAY_NAME)
            while (cursor.moveToNext()) {
                val name = cursor.getString(nameCol) ?: continue
                val ext = name.substringAfterLast('.', "").lowercase()
                if (ext in setOf("ttf", "otf", "woff", "woff2")) {
                    results += ContentUris.withAppendedId(collection, cursor.getLong(idCol))
                }
            }
        }
        return results
    }

    companion object {
        private const val WORK_NAME = "fontbox_downloads_watcher"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<DownloadsWatcherWorker>(15, TimeUnit.MINUTES)
                .setConstraints(Constraints.Builder().setRequiresBatteryNotLow(true).build())
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
