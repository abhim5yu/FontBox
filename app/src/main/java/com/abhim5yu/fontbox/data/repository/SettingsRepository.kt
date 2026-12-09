package com.abhim5yu.fontbox.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.documentfile.provider.DocumentFile
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.abhim5yu.fontbox.worker.DownloadsWatcherWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore by preferencesDataStore(name = "fontbox_settings")

enum class AppThemeMode { SYSTEM, LIGHT, DARK }

/**
 * App-level preferences: the user-picked fonts folder, auto-import toggle, theme mode,
 * and default specimen text. Context stays here, not in any ViewModel, per the project's
 * Compose rules.
 */
@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val FOLDER_URI = stringPreferencesKey("fonts_folder_uri")
        val LAST_DOWNLOADS_SCAN = longPreferencesKey("last_downloads_scan")
        val AUTO_IMPORT_ENABLED = stringPreferencesKey("auto_import_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DEFAULT_PREVIEW_TEXT = stringPreferencesKey("default_preview_text")
    }

    val folderUri: Flow<String?> = context.settingsDataStore.data.map { it[Keys.FOLDER_URI] }

    /** Human-readable name of the picked folder (e.g. "Fonts"), or null if none is set or it couldn't be resolved. */
    val folderDisplayName: Flow<String?> = folderUri.map { uriString ->
        uriString?.let {
            runCatching { DocumentFile.fromTreeUri(context, Uri.parse(it))?.name }.getOrNull()
        }
    }

    val autoImportEnabled: Flow<Boolean> = context.settingsDataStore.data.map { it[Keys.AUTO_IMPORT_ENABLED] == "true" }

    val themeMode: Flow<AppThemeMode> = context.settingsDataStore.data.map {
        when (it[Keys.THEME_MODE]) {
            "light" -> AppThemeMode.LIGHT
            "dark" -> AppThemeMode.DARK
            else -> AppThemeMode.SYSTEM
        }
    }

    val defaultPreviewText: Flow<String?> = context.settingsDataStore.data.map { it[Keys.DEFAULT_PREVIEW_TEXT] }

    suspend fun setFolderUri(uri: Uri) {
        context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        )
        context.settingsDataStore.edit { it[Keys.FOLDER_URI] = uri.toString() }
    }

    suspend fun setAutoImportEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.AUTO_IMPORT_ENABLED] = if (enabled) "true" else "false" }
        if (enabled) DownloadsWatcherWorker.schedule(context) else DownloadsWatcherWorker.cancel(context)
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.settingsDataStore.edit {
            it[Keys.THEME_MODE] = when (mode) {
                AppThemeMode.LIGHT -> "light"
                AppThemeMode.DARK -> "dark"
                AppThemeMode.SYSTEM -> "system"
            }
        }
    }

    suspend fun setDefaultPreviewText(text: String) {
        context.settingsDataStore.edit { it[Keys.DEFAULT_PREVIEW_TEXT] = text }
    }

    suspend fun lastDownloadsScan(): Long =
        context.settingsDataStore.data.map { it[Keys.LAST_DOWNLOADS_SCAN] ?: 0L }.first()

    suspend fun setLastDownloadsScan(timestamp: Long) {
        context.settingsDataStore.edit { it[Keys.LAST_DOWNLOADS_SCAN] = timestamp }
    }

    /** True below Android 11 (no scoped-storage gate for this), or once "All files access" is granted. */
    fun hasAllFilesAccess(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) Environment.isExternalStorageManager() else true
}
