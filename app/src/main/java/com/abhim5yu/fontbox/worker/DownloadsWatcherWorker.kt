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

private val FONT_EXTS = setOf("ttf", "otf", "woff", "woff2")

/**
 * Periodically (every ~15 min, the WorkManager minimum) scans the public Downloads
 * collection for font files AND zip files added since the last run, and imports any
 * fonts that aren't already in the library (duplicate check is by content hash, so a
 * renamed re-download is still recognised). A zip is extracted and every font inside it
 * is imported the same way `importZip` handles a manually picked zip in Settings.
 *
 * Scoped-storage: on Android 12L and below this sees downloads added by any app via
 * READ_EXTERNAL_STORAGE. On Android 11+, the same MediaStore query only sees other
 * apps' entries once the user has granted "All files access" (MANAGE_EXTERNAL_STORAGE,
 * requested from ui/settings/SettingsScreen.kt) -- without it, this worker only sees
 * whatever FontBox's own process could already see.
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
            val (fontUris, zipUris) = queryNewDownloads(lastScanMs)
            fontUris.forEach { uri -> repository.importFont(uri) }
            zipUris.forEach { uri -> repository.importZip(uri) }
            settings.setLastDownloadsScan(nowMs)
            Result.success()
        } catch (t: Throwable) {
            Result.retry()
        }
    }

    /** Returns (font file URIs, zip file URIs) added to Downloads since [sinceMs]. */
    private fun queryNewDownloads(sinceMs: Long): Pair<List<Uri>, List<Uri>> {
        val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Downloads._ID, MediaStore.Downloads.DISPLAY_NAME)
        val selection = "${MediaStore.Downloads.DATE_ADDED} > ?"
        val args = arrayOf((sinceMs / 1000).toString())
        val fontResults = mutableListOf<Uri>()
        val zipResults = mutableListOf<Uri>()
        applicationContext.contentResolver.query(collection, projection, selection, args, null)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads.DISPLAY_NAME)
            while (cursor.moveToNext()) {
                val name = cursor.getString(nameCol) ?: continue
                val ext = name.substringAfterLast('.', "").lowercase()
                val uri = ContentUris.withAppendedId(collection, cursor.getLong(idCol))
                when (ext) {
                    in FONT_EXTS -> fontResults += uri
                    "zip" -> zipResults += uri
                }
            }
        }
        return fontResults to zipResults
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
