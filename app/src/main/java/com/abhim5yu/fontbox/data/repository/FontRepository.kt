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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest
import java.util.UUID
import java.util.zip.ZipInputStream
import javax.inject.Inject
import javax.inject.Singleton

private val FONT_EXTENSIONS = setOf("ttf", "otf", "woff", "woff2")

@Singleton
class FontRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: FontDao,
    private val settings: SettingsRepository
) {
    val fonts: Flow<List<FontEntity>> = dao.observeAll()

    /** Always maintained regardless of the picked folder — Compose's Font(File) needs a real java.io.File. */
    private val cacheDir: File
        get() = File(context.filesDir, "fonts").apply { mkdirs() }

    suspend fun importFont(uri: Uri): Result<FontEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val displayName = queryDisplayName(uri) ?: uri.lastPathSegment ?: "font"
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Could not open $displayName")
            importBytes(displayName, bytes).getOrThrow()
        }
    }

    /** Imports every TTF/OTF/WOFF/WOFF2 entry inside the zip; anything else inside it is skipped. */
    suspend fun importZip(uri: Uri): Result<List<FontEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            val imported = mutableListOf<FontEntity>()
            val errors = mutableListOf<String>()
            context.contentResolver.openInputStream(uri)?.use { input ->
                ZipInputStream(input).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        val entryName = entry.name.substringAfterLast('/')
                        val ext = entryName.substringAfterLast('.', "").lowercase()
                        if (!entry.isDirectory && ext in FONT_EXTENSIONS) {
                            val bytes = zip.readBytes()
                            importBytes(entryName, bytes)
                                .onSuccess { imported += it }
                                .onFailure { errors += "$entryName: ${it.message}" }
                        }
                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                }
            } ?: error("Could not open the zip file")
            if (imported.isEmpty() && errors.isNotEmpty()) error(errors.joinToString())
            imported
        }
    }

    private suspend fun importBytes(displayName: String, bytes: ByteArray): Result<FontEntity> = runCatching {
        val ext = displayName.substringAfterLast('.', "").lowercase()
        require(ext in FONT_EXTENSIONS) { "$displayName is not a TTF, OTF, WOFF or WOFF2 file" }

        val hash = sha256(bytes)
        if (dao.observeAllOnce().any { it.contentHash == hash }) {
            error("$displayName is already in your library")
        }

        val id = UUID.randomUUID().toString()
        val cacheFile = File(cacheDir, "$id.$ext")
        cacheFile.writeBytes(bytes)

        // If a folder is picked, the canonical copy moves there; the cache copy above still
        // backs in-app rendering since SAF doesn't hand back a java.io.File.
        val folderUriString = settings.folderUri.first()
        val folderFileUri = folderUriString?.let { writeToFolder(it, displayName, bytes) }

        val entity = FontEntity(
            id = id,
            name = displayName.substringBeforeLast('.'),
            fileName = displayName,
            filePath = cacheFile.absolutePath,
            sizeBytes = bytes.size.toLong(),
            contentHash = hash,
            folderUri = folderFileUri?.toString()
        )
        dao.upsert(entity)
        entity
    }

    private fun writeToFolder(folderUriString: String, fileName: String, bytes: ByteArray): Uri? = runCatching {
        val dir = DocumentFile.fromTreeUri(context, Uri.parse(folderUriString)) ?: return@runCatching null
        val newFile = dir.createFile("application/octet-stream", fileName) ?: return@runCatching null
        context.contentResolver.openOutputStream(newFile.uri)?.use { it.write(bytes) }
        newFile.uri
    }.getOrNull()

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    suspend fun rename(id: String, newName: String) {
        val font = dao.getById(id) ?: return
        dao.upsert(font.copy(name = newName))
    }

    suspend fun toggleFavorite(font: FontEntity) {
        dao.upsert(font.copy(isFavorite = !font.isFavorite))
    }

    suspend fun delete(font: FontEntity) = withContext(Dispatchers.IO) {
        File(font.filePath).delete()
        font.folderUri?.let { uriString ->
            runCatching { DocumentFile.fromSingleUri(context, Uri.parse(uriString))?.delete() }
        }
        dao.delete(font.id)
    }

    /** Groups saved fonts by identical content hash; each inner list is one duplicate group (size > 1), oldest first. */
    suspend fun findDuplicateGroups(): List<List<FontEntity>> =
        dao.observeAllOnce()
            .filter { it.contentHash.isNotEmpty() }
            .groupBy { it.contentHash }
            .values
            .filter { it.size > 1 }
            .map { group -> group.sortedBy { it.addedAt } }

    /** Deletes every duplicate in each group except the oldest copy. Returns how many were removed. */
    suspend fun removeDuplicates(): Int = withContext(Dispatchers.IO) {
        val groups = findDuplicateGroups()
        var removed = 0
        groups.forEach { group -> group.drop(1).forEach { delete(it); removed++ } }
        removed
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
