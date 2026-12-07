package com.example.taskly.data.local

import androidx.room3.Room
import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule

class MigrationTest {

    private val databasePath = Files.createTempDirectory("migration-test").resolve("test.db")

    @get:Rule
    val helper = MigrationTestHelper(
        schemaDirectoryPath = Path.of("schemas"),
        databasePath = databasePath,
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

    @Test
    fun migrate3To4_splitsNoteIntoSummaryAndDetails() = runTest {
        helper.createDatabase(3).apply {
            for (id in 1..4) {
                execSQL("INSERT INTO saved_todos (id, title, is_done, user_id, category_id, saved_at) VALUES ($id, 'Todo $id', 0, 1, NULL, 0)")
            }
            execSQL("INSERT INTO todo_notes (todo_id, content) VALUES (1, 'Buy tickets\nFriday evening\nCheck the price')")
            execSQL("INSERT INTO todo_notes (todo_id, content) VALUES (2, 'Only one line')")
            execSQL("INSERT INTO todo_notes (todo_id, content) VALUES (3, 'Poem\n\nStanza one\n\nStanza two')")
            close()
        }

        val connection = helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4))

        connection.querySingleRow("SELECT summary, details FROM todo_notes WHERE todo_id = 1") {
            assertEquals("Buy tickets", getText(0))
            assertEquals("Friday evening\nCheck the price", getText(1))
        }
        connection.querySingleRow("SELECT summary, details FROM todo_notes WHERE todo_id = 2") {
            assertEquals("Only one line", getText(0))
            assertEquals("", getText(1))
        }
        connection.querySingleRow("SELECT summary, details FROM todo_notes WHERE todo_id = 3") {
            assertEquals("Poem", getText(0))
            assertEquals("Stanza one\n\nStanza two", getText(1))
        }
        connection.querySingleRow("SELECT COUNT(*) FROM todo_notes WHERE todo_id = 4") {
            assertEquals(0, getLong(0))
        }
        connection.close()
    }

    @Test
    fun migrate3To4_keepsIdsAndRelations() = runTest {
        helper.createDatabase(3).apply {
            execSQL("INSERT INTO categories (id, name) VALUES (1, 'Home')")
            execSQL("INSERT INTO saved_todos (id, title, is_done, user_id, category_id, saved_at) VALUES (10, 'Watch a movie', 1, 5, 1, 777)")
            execSQL("INSERT INTO todo_notes (todo_id, content) VALUES (10, 'Comedy\nWith friends')")
            close()
        }

        val connection = helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4))

        connection.querySingleRow(
            "SELECT t.title, t.is_done, t.saved_at, c.name, n.todo_id, n.summary " +
                    "FROM saved_todos t " +
                    "JOIN categories c ON c.id = t.category_id " +
                    "JOIN todo_notes n ON n.todo_id = t.id WHERE t.id = 10"
        ) {
            assertEquals("Watch a movie", getText(0))
            assertEquals(1, getLong(1))
            assertEquals(777, getLong(2))
            assertEquals("Home", getText(3))
            assertEquals(10, getLong(4))
            assertEquals("Comedy", getText(5))
        }
        connection.prepare("PRAGMA foreign_key_check").use { assertTrue(!it.step(), "foreign_key_check must be empty") }
        connection.close()
    }

    @Test
    fun migrateAll_from1To4() = runTest {
        helper.createDatabase(1).apply {
            execSQL("INSERT INTO categories (id, name) VALUES (1, 'Home')")
            execSQL("INSERT INTO saved_todos (id, title, completed, user_id, category_id) VALUES (1, 'Watch a movie', 1, 5, 1)")
            execSQL("INSERT INTO saved_todos (id, title, completed, user_id, category_id) VALUES (2, 'Memorize a poem', 0, 7, NULL)")
            execSQL("INSERT INTO todo_notes (todo_id, content) VALUES (1, 'Comedy\nWith friends\nBuy popcorn')")
            close()
        }

        val connection = helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4))

        connection.querySingleRow(
            "SELECT t.title, t.is_done, t.saved_at, c.name, n.summary, n.details " +
                    "FROM saved_todos t " +
                    "LEFT JOIN categories c ON c.id = t.category_id " +
                    "LEFT JOIN todo_notes n ON n.todo_id = t.id WHERE t.id = 1"
        ) {
            assertEquals("Watch a movie", getText(0))
            assertEquals(1, getLong(1))
            assertEquals(0, getLong(2))
            assertEquals("Home", getText(3))
            assertEquals("Comedy", getText(4))
            assertEquals("With friends\nBuy popcorn", getText(5))
        }
        connection.querySingleRow("SELECT COUNT(*) FROM saved_todos") { assertEquals(2, getLong(0)) }
        connection.querySingleRow("SELECT COUNT(*) FROM todo_notes") { assertEquals(1, getLong(0)) }
        connection.close()
    }

    @Test
    fun appConfiguration_opensVersion1Database() = runTest {
        helper.createDatabase(1).apply {
            execSQL("INSERT INTO saved_todos (id, title, completed, user_id, category_id) VALUES (1, 'Watch a movie', 0, 5, NULL)")
            execSQL("INSERT INTO todo_notes (todo_id, content) VALUES (1, 'Comedy\nWith friends')")
            close()
        }

        val db = getRoomDatabase(Room.databaseBuilder<AppDatabase>(name = databasePath.toString()))
        val item = db.savedTodoDao().observeSavedTodosWithNote().first().single()
        assertEquals("Watch a movie", item.todo.title)
        assertEquals("Comedy", item.note?.summary)
        assertEquals("With friends", item.note?.details)
        db.close()
    }
}

internal fun SQLiteConnection.querySingleRow(sql: String, block: androidx.sqlite.SQLiteStatement.() -> Unit) {
    prepare(sql).use { statement ->
        assertTrue(statement.step(), "Expected a row for: $sql")
        statement.block()
    }
}
