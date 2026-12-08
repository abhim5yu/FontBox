package com.abhim5yu.fontbox.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

// v3: added CollectionEntity (Collections feature). Still pre-release, no shipped user
// data, so AppModule keeps fallbackToDestructiveMigration() rather than a real Migration.
@Database(entities = [FontEntity::class, CollectionEntity::class], version = 3, exportSchema = false)
@TypeConverters(FontIdListConverter::class)
abstract class FontBoxDatabase : RoomDatabase() {
    abstract fun fontDao(): FontDao
    abstract fun collectionDao(): CollectionDao
}
