package com.abhim5yu.fontbox.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fonts")
data class FontEntity(
    @PrimaryKey val id: String,
    val name: String,
    val fileName: String,
    /** Path to this app's private cache copy, used for Compose's Font(File) rendering. */
    val filePath: String,
    val sizeBytes: Long,
    /** SHA-256 of the font bytes; used to recognise duplicates even across renames. */
    val contentHash: String = "",
    /** Content URI of the copy inside the user-picked folder (data/repository/SettingsRepository), if one is set. */
    val folderUri: String? = null,
    val isFavorite: Boolean = false,
    val addedAt: Long = System.currentTimeMillis()
)
