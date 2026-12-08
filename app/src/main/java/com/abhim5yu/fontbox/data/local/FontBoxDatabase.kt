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
        /** Adds the v2 metadata columns while preserving every v1 font row. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE fonts_new (
                        id TEXT NOT NULL,
                        name TEXT NOT NULL,
                        fileName TEXT NOT NULL,
                        filePath TEXT NOT NULL,
                        sizeBytes INTEGER NOT NULL,
                        contentHash TEXT NOT NULL,
                        folderUri TEXT,
                        isFavorite INTEGER NOT NULL,
                        addedAt INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO fonts_new (id, name, fileName, filePath, sizeBytes, contentHash, folderUri, isFavorite, addedAt)
                    SELECT id, name, fileName, filePath, sizeBytes, '', NULL, isFavorite, addedAt FROM fonts
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE fonts")
                db.execSQL("ALTER TABLE fonts_new RENAME TO fonts")
            }
        }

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
