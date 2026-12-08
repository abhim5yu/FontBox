package com.abhim5yu.fontbox.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [FontEntity::class, CollectionEntity::class], version = 3, exportSchema = false)
@TypeConverters(FontIdListConverter::class)
abstract class FontBoxDatabase : RoomDatabase() {
    abstract fun fontDao(): FontDao
    abstract fun collectionDao(): CollectionDao

    companion object {
        /** Version 2 already contains fonts; version 3 adds collections without touching font data. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS collections (
                        id TEXT NOT NULL,
                        name TEXT NOT NULL,
                        fontIds TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
            }
        }
    }
}
