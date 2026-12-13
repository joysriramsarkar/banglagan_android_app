package com.example.banglagan.data

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Verifies the v2 -> v3 migration preserves existing rows while adding
 * the copyright/verification columns. Schema JSONs live in
 * `app/schemas/` (exportSchema=true) and are wired as test assets.
 * Run on an emulator/device: `./gradlew connectedDebugAndroidTest`
 */
@RunWith(AndroidJUnit4::class)
class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )

    @Test
    fun migrate2To3_preservesRowsAndAddsColumns() {
        helper.createDatabase(TEST_DB, 2).use { db ->
            db.execSQL(
                "INSERT INTO songs (song_title, artist_name, genre, is_favorite, external_id) " +
                    "VALUES ('আমার সোনার বাংলা', 'রবীন্দ্রনাথ ঠাকুর', 'রবীন্দ্রসংগীত', 0, 'WORK000001')"
            )
        }

        helper.runMigrationsAndValidate(TEST_DB, 3, true, AppDatabase.MIGRATION_2_3).use { db ->
            val cursor = db.query(
                "SELECT song_title, external_id, copyright_status, verification_status " +
                    "FROM songs WHERE external_id = 'WORK000001'"
            )
            cursor.use {
                assertTrue(it.moveToFirst())
                assertEquals("আমার সোনার বাংলা", it.getString(0))
                assertEquals("WORK000001", it.getString(1))
                assertTrue(it.isNull(2))
                assertTrue(it.isNull(3))
            }
        }
    }

    companion object {
        private const val TEST_DB = "migration-test-db"
    }
}
