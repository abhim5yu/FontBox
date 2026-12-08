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
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.security.MessageDigest
import java.util.UUID
import java.util.zip.ZipInputStream
import javax.inject.Inject
import javax.inject.Singleton

private val FONT_EXTENSIONS = setOf("ttf", "otf", "woff", "woff2")
private const val MAX_FONT_BYTES = 32L * 1024 * 1024
private const val MAX_ZIP_TOTAL_BYTES = 128L * 1024 * 1024
private const val MAX_ZIP_ENTRIES = 500

@Singleton
class FontRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: FontDao,
    private val settings: SettingsRepository
) {
    val fonts: Flow<List<FontEntity>> = dao.observeAll()

    private val cacheDir: File
        get() = File(context.filesDir, "fonts").apply { mkdirs() }

    suspend fun importFont(uri: Uri): Result<FontEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val displayName = queryDisplayName(uri) ?: uri.lastPathSegment ?: "font"
            val bytes = context.contentResolver.openInputStream(uri)?.use {
                readBounded(it, MAX_FONT_BYTES)
            } ?: error("Could not open " + displayName)
            importBytes(displayName, bytes).getOrThrow()
        }
    }

    /** ZIP imports are bounded by entry count, per-font size and total expanded size. */
    suspend fun importZip(uri: Uri): Result<List<FontEntity>> = withContext(Dispatchers.IO) {
        runCatching {
            val imported = mutableListOf<FontEntity>()
            val errors = mutableListOf<String>()
            var totalBytes = 0L
            var entryCount = 0
            val input = context.contentResolver.openInputStream(uri) ?: error("Could not open the zip file")

            input.use {
                ZipInputStream(it).use { zip ->
                    while (true) {
                        val entry = zip.nextEntry ?: break
                        entryCount++
                        require(entryCount <= MAX_ZIP_ENTRIES) { "ZIP contains too many entries (limit: 500)" }

                        val entryName = entry.name.substringAfterLast('/').substringAfterLast(92.toChar())
                        val ext = entryName.substringAfterLast('.', "").lowercase()
                        if (!entry.isDirectory && ext in FONT_EXTENSIONS) {
                            val bytes = readBounded(zip, MAX_FONT_BYTES) { count ->
                                totalBytes += count
                                require(totalBytes <= MAX_ZIP_TOTAL_BYTES) {
                                    "ZIP expands beyond the 128 MB import limit"
                                }
                            }
                            importBytes(entryName, bytes)
                                .onSuccess { imported += it }
                                .onFailure { errors += entryName + ": " + it.message.orEmpty() }
                        }
                        zip.closeEntry()
                    }
                }
            }

            if (imported.isEmpty() && errors.isNotEmpty()) error(errors.joinToString())
            imported
        }
    }

    private suspend fun importBytes(displayName: String, bytes: ByteArray): Result<FontEntity> = runCatching {
        require(bytes.isNotEmpty()) { displayName + " is empty" }
        require(bytes.size.toLong() <= MAX_FONT_BYTES) { displayName + " exceeds the 32 MB font limit" }

        val ext = displayName.substringAfterLast('.', "").lowercase()
        require(ext in FONT_EXTENSIONS) { displayName + " is not a supported font file" }
        require(isRecognizedFont(bytes, ext)) { displayName + " does not contain a recognized font file" }

        val hash = sha256(bytes)
        if (dao.observeAllOnce().any { it.contentHash == hash }) {
            error(displayName + " is already in your library")
        }

        val id = UUID.randomUUID().toString()
        val cacheFile = File(cacheDir, "$id.$ext")
        cacheFile.writeBytes(bytes)

        try {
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
        } catch (t: Throwable) {
            cacheFile.delete()
            throw t
        }
    }

    private fun isRecognizedFont(bytes: ByteArray, extension: String): Boolean {
        if (bytes.size < 4) return false
        val signature = bytes.copyOfRange(0, 4).toString(Charsets.ISO_8859_1)
        return when (extension) {
            "ttf" -> (bytes[0] == 0.toByte() && bytes[1] == 1.toByte() && bytes[2] == 0.toByte() && bytes[3] == 0.toByte()) || signature == "true" || signature == "typ1"
            "otf" -> signature == "OTTO"
            "woff" -> signature == "wOFF"
            "woff2" -> signature == "wOF2"
            else -> false
        }
    }

    private fun readBounded(
        input: InputStream,
        limit: Long,
        onBytesRead: (Long) -> Unit = {}
    ): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var total = 0L
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            require(total <= limit) { "File exceeds the " + (limit / (1024 * 1024)) + " MB size limit" }
            onBytesRead(count.toLong())
            output.write(buffer, 0, count)
        }
        return output.toByteArray()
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
        val safeName = newName.trim()
        require(safeName.isNotEmpty()) { "Font name cannot be empty" }
        val font = dao.getById(id) ?: return
        dao.upsert(font.copy(name = safeName))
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

    suspend fun findDuplicateGroups(): List<List<FontEntity>> =
        dao.observeAllOnce()
            .filter { it.contentHash.isNotEmpty() }
            .groupBy { it.contentHash }
            .values
            .filter { it.size > 1 }
            .map { group -> group.sortedBy { it.addedAt } }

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
