package com.abhim5yu.fontbox.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

// v2: added contentHash + folderUri to FontEntity. No release has shipped yet, so
// AppModule uses fallbackToDestructiveMigration() instead of a real Migration.
// Replace that with a proper migration before this ships to a user with existing data.
@Database(entities = [FontEntity::class], version = 2, exportSchema = false)
abstract class FontBoxDatabase : RoomDatabase() {
    abstract fun fontDao(): FontDao
}
