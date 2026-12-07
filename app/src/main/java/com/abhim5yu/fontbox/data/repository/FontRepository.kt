package com.abhim5yu.fontbox.data.repository

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.documentfile.provider.DocumentFile
import com.abhim5yu.fontbox.data.local.FontDao
import com.abhim5yu.fontbox.data.local.FontEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FontRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: FontDao
) {
    val fonts: Flow<List<FontEntity>> = dao.observeAll()

    private val fontsDir: File
        get() = File(context.filesDir, "fonts").apply { mkdirs() }

    suspend fun importFont(uri: Uri): Result<FontEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val displayName = queryDisplayName(uri) ?: uri.lastPathSegment ?: "font"
            val ext = displayName.substringAfterLast('.', "").lowercase()
            require(ext in setOf("ttf", "otf", "woff", "woff2")) { "$displayName is not a TTF, OTF, WOFF or WOFF2 file" }

            val id = UUID.randomUUID().toString()
            val dest = File(fontsDir, "$id.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Could not open $displayName")

            val size = dest.length()
            if (dao.countDuplicates(displayName, size) > 0) {
                dest.delete()
                error("$displayName is already in your library")
            }

            val entity = FontEntity(
                id = id,
                name = displayName.substringBeforeLast('.'),
                fileName = displayName,
                filePath = dest.absolutePath,
                sizeBytes = size
            )
            dao.upsert(entity)
            entity
        }
    }

    suspend fun rename(id: String, newName: String) {
        val font = dao.getById(id) ?: return
        dao.upsert(font.copy(name = newName))
    }

    suspend fun toggleFavorite(font: FontEntity) {
        dao.upsert(font.copy(isFavorite = !font.isFavorite))
    }

    suspend fun delete(font: FontEntity) = withContext(Dispatchers.IO) {
        File(font.filePath).delete()
        dao.delete(font.id)
    }

    private fun queryDisplayName(uri: Uri): String? {
        val resolver: ContentResolver = context.contentResolver
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) return c.getString(idx)
            }
        }
        return DocumentFile.fromSingleUri(context, uri)?.name
    }
}
