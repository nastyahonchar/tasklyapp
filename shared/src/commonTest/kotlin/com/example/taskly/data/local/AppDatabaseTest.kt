package com.example.taskly.data.local

import app.cash.turbine.test
import com.example.taskly.data.local.entity.CategoryEntity
import com.example.taskly.data.local.entity.SavedTodoEntity
import com.example.taskly.data.repository.CategoryRepositoryImpl
import com.example.taskly.data.repository.SavedTodoRepositoryImpl
import com.example.taskly.domain.model.Todo
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

abstract class AppDatabaseTest {

    abstract fun createDatabase(): AppDatabase

    private lateinit var database: AppDatabase
    private lateinit var savedRepository: SavedTodoRepositoryImpl
    private lateinit var categoryRepository: CategoryRepositoryImpl

    @BeforeTest
    fun setUp() {
        database = createDatabase()
        savedRepository = SavedTodoRepositoryImpl(
            savedTodoDao = database.savedTodoDao(),
            todoNoteDao = database.todoNoteDao(),
            categoryDao = database.categoryDao(),
        )
        categoryRepository = CategoryRepositoryImpl(database.categoryDao())
    }

    @AfterTest
    fun tearDown() {
        database.close()
    }

    private fun entity(id: Int, savedAt: Long = 0, categoryId: Long? = null) = SavedTodoEntity(
        id = id, title = "Todo $id", completed = false, userId = 1, categoryId = categoryId, savedAt = savedAt,
    )

    private val movie = Todo(id = 1, title = "Watch a movie", completed = true, userId = 5)

    @Test
    fun savedTodosAreSortedNewestFirstThenByIdDescending() = runTest {
        val dao = database.savedTodoDao()
        dao.insert(entity(1, savedAt = 100))
        dao.insert(entity(2, savedAt = 300))
        dao.insert(entity(3, savedAt = 200))
        dao.insert(entity(4, savedAt = 0))
        dao.insert(entity(5, savedAt = 0))

        val ids = savedRepository.observeSavedTodos().first().map { it.id }

        assertEquals(listOf(2, 3, 1, 5, 4), ids)
    }

    @Test
    fun toggleSavesAndThenRemovesTheTodo() = runTest {
        savedRepository.toggleSaved(movie)
        assertEquals(setOf(1), savedRepository.observeSavedIds().first())

        savedRepository.toggleSaved(movie)
        assertTrue(savedRepository.observeSavedIds().first().isEmpty())
    }

    @Test
    fun savedCopyStartsNotCompletedEvenIfOriginalWasDone() = runTest {
        savedRepository.toggleSaved(movie)

        val saved = savedRepository.observeSavedTodos().first().single()

        assertFalse(saved.completed)
        assertEquals("Watch a movie", saved.title)
        assertEquals(5, saved.userId)
    }

    @Test
    fun insertingSameIdTwiceIgnoresTheSecondOne() = runTest {
        val dao = database.savedTodoDao()

        dao.insert(entity(1))
        val second = dao.insert(entity(1))

        assertEquals(-1L, second)
        assertEquals(1, dao.count(1))
    }

    @Test
    fun setCompletedUpdatesTheRenamedColumn() = runTest {
        database.savedTodoDao().insert(entity(1))

        savedRepository.setCompleted(1, true)

        assertTrue(savedRepository.observeSavedTodos().first().single().completed)
    }

    @Test
    fun foreignKeyToMissingCategoryIsRejected() = runTest {
        assertFails { database.savedTodoDao().insert(entity(1, categoryId = 999)) }
    }

    @Test
    fun deletingCategoryKeepsTodoAndClearsItsCategory() = runTest {
        val categoryId = database.categoryDao().insert(CategoryEntity(name = "Home"))
        database.savedTodoDao().insert(entity(1, categoryId = categoryId))

        categoryRepository.delete(categoryId)

        val todo = savedRepository.observeSavedTodos().first().single()
        assertNull(todo.category)
    }

    @Test
    fun deletingTodoDeletesItsNote() = runTest {
        database.savedTodoDao().insert(entity(1))
        savedRepository.setNote(1, "Title", "Details")
        assertEquals(1, database.todoNoteDao().observeAll().first().size)

        savedRepository.remove(1)

        assertTrue(database.todoNoteDao().observeAll().first().isEmpty())
    }

    @Test
    fun categoryNameMustBeUnique() = runTest {
        categoryRepository.add("Home")
        categoryRepository.add("Home")

        assertEquals(listOf("Home"), categoryRepository.observeCategories().first().map { it.name })
    }

    @Test
    fun categoryTodoCountIsCalculatedByDatabase() = runTest {
        val home = database.categoryDao().insert(CategoryEntity(name = "Home"))
        database.categoryDao().insert(CategoryEntity(name = "Work"))
        database.savedTodoDao().insert(entity(1, categoryId = home))
        database.savedTodoDao().insert(entity(2, categoryId = home))

        val counts = categoryRepository.observeCategories().first().associate { it.name to it.todoCount }

        assertEquals(mapOf("Home" to 2, "Work" to 0), counts)
    }

    @Test
    fun noteIsTrimmedAndStoredAsSummaryAndDetails() = runTest {
        database.savedTodoDao().insert(entity(1))

        savedRepository.setNote(1, "  Comedy  ", "  With friends  ")

        val saved = savedRepository.observeSavedTodos().first().single()
        assertEquals("Comedy", saved.noteSummary)
        assertEquals("With friends", saved.noteDetails)
    }

    @Test
    fun blankNoteDeletesTheRow() = runTest {
        database.savedTodoDao().insert(entity(1))
        savedRepository.setNote(1, "Comedy", "With friends")

        savedRepository.setNote(1, "   ", "   ")

        assertTrue(database.todoNoteDao().observeAll().first().isEmpty())
        assertEquals("", savedRepository.observeSavedTodos().first().single().noteSummary)
    }

    @Test
    fun savingNoteTwiceReplacesTheOldOne() = runTest {
        database.savedTodoDao().insert(entity(1))

        savedRepository.setNote(1, "First", "")
        savedRepository.setNote(1, "Second", "")

        val notes = database.todoNoteDao().observeAll().first()
        assertEquals(listOf("Second"), notes.map { it.summary })
    }

    @Test
    fun savedIdsFlowEmitsOnEveryChange() = runTest {
        savedRepository.observeSavedIds().distinctUntilChanged().test {
            assertTrue(awaitItem().isEmpty())

            savedRepository.toggleSaved(movie)
            assertEquals(setOf(1), awaitItem())

            savedRepository.toggleSaved(movie)
            assertTrue(awaitItem().isEmpty())
        }
    }
}