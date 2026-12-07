package com.example.taskly.data.local

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import org.junit.Rule

/**
 * Створює базу старої версії зі схем `shared/schemas`, виконує міграції
 * і дає Room перевірити, що отримана схема збігається з очікуваною.
 * Рядки вставляємо чистим SQL: DAO завжди працюють із найновішою схемою.
 */
class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        schemaDirectoryPath = Path.of("schemas"),
        databasePath = Files.createTempDirectory("migration-test").resolve("test.db"),
        driver = BundledSQLiteDriver(),
        databaseClass = AppDatabase::class,
        databaseFactory = { AppDatabaseConstructor.initialize() },
    )

    @Test
    fun migrate1To2_oldRowsGetDefaultSavedAt() = runTest {
        helper.createDatabase(1).apply {
            execSQL("INSERT INTO saved_todos (id, title, completed, user_id, category_id) VALUES (1, 'Watch a movie', 0, 5, NULL)")
            execSQL("INSERT INTO saved_todos (id, title, completed, user_id, category_id) VALUES (2, 'Memorize a poem', 1, 7, NULL)")
            close()
        }

        val connection = helper.runMigrationsAndValidate(2)

        // дані збереглися, а нова колонка отримала значення за замовчуванням
        connection.querySingleRow("SELECT title, completed, user_id, saved_at FROM saved_todos WHERE id = 1") {
            assertEquals("Watch a movie", getText(0))
            assertEquals(0, getLong(1))
            assertEquals(5, getLong(2))
            assertEquals(0, getLong(3))
        }
        connection.querySingleRow("SELECT COUNT(*) FROM saved_todos WHERE saved_at = 0") {
            assertEquals(2, getLong(0))
        }
        connection.close()
    }

    @Test
    fun migrate2To3_renamedColumnKeepsData() = runTest {
        helper.createDatabase(2).apply {
            execSQL("INSERT INTO saved_todos (id, title, completed, user_id, category_id, saved_at) VALUES (1, 'Watch a movie', 0, 5, NULL, 1000)")
            execSQL("INSERT INTO saved_todos (id, title, completed, user_id, category_id, saved_at) VALUES (2, 'Memorize a poem', 1, 7, NULL, 2000)")
            close()
        }

        val connection = helper.runMigrationsAndValidate(3)

        connection.querySingleRow("SELECT title, is_done, saved_at FROM saved_todos WHERE id = 1") {
            assertEquals("Watch a movie", getText(0))
            assertEquals(0, getLong(1))
            assertEquals(1000, getLong(2))
        }
        connection.querySingleRow("SELECT title, is_done, saved_at FROM saved_todos WHERE id = 2") {
            assertEquals("Memorize a poem", getText(0))
            assertEquals(1, getLong(1))
            assertEquals(2000, getLong(2))
        }
        connection.close()
    }
}

internal fun SQLiteConnection.querySingleRow(sql: String, block: androidx.sqlite.SQLiteStatement.() -> Unit) {
    prepare(sql).use { statement ->
        assertTrue(statement.step(), "Expected a row for: $sql")
        statement.block()
    }
}
