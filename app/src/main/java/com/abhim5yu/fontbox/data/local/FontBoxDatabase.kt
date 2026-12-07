package com.abhim5yu.fontbox.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [FontEntity::class], version = 1, exportSchema = false)
abstract class FontBoxDatabase : RoomDatabase() {
    abstract fun fontDao(): FontDao
}
