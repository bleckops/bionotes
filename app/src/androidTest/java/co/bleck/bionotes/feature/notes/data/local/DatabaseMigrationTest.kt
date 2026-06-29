package co.bleck.bionotes.feature.notes.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseMigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    fun migration1To2AddsProtectionFavoriteAndAttachmentColumns() {
        helper.createDatabase(TEST_DB, 1).apply {
            execSQL(
                """
                CREATE TABLE IF NOT EXISTS notes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    title TEXT NOT NULL,
                    content TEXT NOT NULL,
                    createdAt INTEGER NOT NULL,
                    updatedAt INTEGER NOT NULL
                )
                """.trimIndent()
            )
            execSQL(
                """
                INSERT INTO notes (id, title, content, createdAt, updatedAt)
                VALUES (1, 'Title', 'Content', 100, 200)
                """.trimIndent()
            )
            close()
        }

        val migratedDatabase = helper.runMigrationsAndValidate(TEST_DB, 2, true, MIGRATION_1_2)

        migratedDatabase.query(
            "SELECT isFavorite, isProtected, drawingPath, imagePath FROM notes WHERE id = 1"
        ).use { cursor ->
            cursor.moveToFirst()

            assertEquals(0, cursor.getInt(cursor.getColumnIndexOrThrow("isFavorite")))
            assertEquals(0, cursor.getInt(cursor.getColumnIndexOrThrow("isProtected")))
            assertNull(cursor.getString(cursor.getColumnIndexOrThrow("drawingPath")))
            assertNull(cursor.getString(cursor.getColumnIndexOrThrow("imagePath")))
        }
        migratedDatabase.close()
    }

    private companion object {
        const val TEST_DB = "migration-test"
    }
}
