package com.abhim5yu.fontbox.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fonts")
data class FontEntity(
    @PrimaryKey val id: String,
    val name: String,
    val fileName: String,
    val filePath: String,
    val sizeBytes: Long,
    val isFavorite: Boolean = false,
    val addedAt: Long = System.currentTimeMillis()
)
