package com.photoorganizer.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.photoorganizer.model.FolderEntity
import com.photoorganizer.model.PhotoEntity
import com.photoorganizer.model.PhotoTagCrossRef
import com.photoorganizer.model.TagEntity

@Database(
    entities = [FolderEntity::class, PhotoEntity::class, TagEntity::class, PhotoTagCrossRef::class],
    version = 3,
    exportSchema = false
)
abstract class PhotoOrganizerDatabase : RoomDatabase() {
    abstract fun folderDao(): FolderDao
    abstract fun photoDao(): PhotoDao
    abstract fun tagDao(): TagDao

    companion object {
        @Volatile
        private var INSTANCE: PhotoOrganizerDatabase? = null

        fun getDatabase(context: Context): PhotoOrganizerDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PhotoOrganizerDatabase::class.java,
                    "photo_organizer.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addMigrations(MIGRATION_2_3)
                    .build()

                INSTANCE = instance
                instance
            }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_tags_normalizedName " +
                        "ON tags(normalizedName)"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE tags ADD COLUMN isLocation INTEGER NOT NULL DEFAULT 0")
                database.execSQL("DROP INDEX IF EXISTS index_tags_normalizedName")
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_tags_normalizedName_isLocation " +
                        "ON tags(normalizedName, isLocation)"
                )
            }
        }
    }
}
