package com.abhim5yu.fontbox.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FontDao {
    @Query("SELECT * FROM fonts ORDER BY name ASC")
    fun observeAll(): Flow<List<FontEntity>>

    @Query("SELECT * FROM fonts")
    suspend fun observeAllOnce(): List<FontEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(font: FontEntity)

    @Query("DELETE FROM fonts WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM fonts WHERE id = :id")
    suspend fun getById(id: String): FontEntity?

    @Query("SELECT COUNT(*) FROM fonts WHERE fileName = :fileName AND sizeBytes = :size")
    suspend fun countDuplicates(fileName: String, size: Long): Int
}
