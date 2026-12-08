package com.abhim5yu.fontbox.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey val id: String,
    val name: String,
    val fontIds: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

class FontIdListConverter {
    @TypeConverter
    fun fromList(list: List<String>): String = list.joinToString(",")

    @TypeConverter
    fun toList(value: String): List<String> = if (value.isBlank()) emptyList() else value.split(",")
}
