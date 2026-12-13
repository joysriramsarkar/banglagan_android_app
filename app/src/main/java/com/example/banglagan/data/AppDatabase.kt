package com.example.banglagan.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Song::class], version = 3, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {

    abstract fun songDao(): SongDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * v1 -> v2: সার্ভার সিঙ্কের জন্য external_id কলাম (+ unique index)।
         * পুরনো লোকাল গানগুলো অপরিবর্তিত থাকে (external_id = null)।
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE songs ADD COLUMN external_id TEXT")
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_songs_external_id " +
                        "ON songs(external_id)"
                )
            }
        }

        /**
         * v2 -> v3: গুণমান/অধিকার ক্ষেত্র — copyright ও verification status।
         * বিদ্যমান সব সারি অপরিবর্তিত থাকে (নতুন কলামে null)।
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE songs ADD COLUMN copyright_status TEXT")
                db.execSQL("ALTER TABLE songs ADD COLUMN verification_status TEXT")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bangla_song_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
