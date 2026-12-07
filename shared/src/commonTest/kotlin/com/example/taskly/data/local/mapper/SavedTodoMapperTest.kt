package com.example.taskly.data.local.mapper

import com.example.taskly.data.local.entity.CategoryEntity
import com.example.taskly.data.local.entity.SavedTodoEntity
import com.example.taskly.data.local.entity.TodoNoteEntity
import com.example.taskly.data.local.relation.CategoryWithTodos
import com.example.taskly.data.local.relation.SavedTodoWithNote
import com.example.taskly.domain.model.Category
import com.example.taskly.domain.model.Todo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class SavedTodoMapperTest {

    private fun entity(id: Int = 1, completed: Boolean = false, categoryId: Long? = null) =
        SavedTodoEntity(id = id, title = "Todo $id", completed = completed, userId = 5, categoryId = categoryId, savedAt = 100)


    @Test
    fun todoIsSavedAsNotCompletedWithGivenTime() {
        val todo = Todo(id = 9, title = "Memorize a poem", completed = true, userId = 7)

        val result = todo.toEntity(savedAt = 12_345)

        assertEquals(
            SavedTodoEntity(id = 9, title = "Memorize a poem", completed = false, userId = 7, categoryId = null, savedAt = 12_345),
            result,
        )
    }

    @Test
    fun categoryEntityGetsDefaultTodoCountZero() {
        assertEquals(Category(id = 2, name = "Home", todoCount = 0), CategoryEntity(id = 2, name = "Home").toDomain())
    }

    @Test
    fun categoryWithTodosCountsItsTodos() {
        val relation = CategoryWithTodos(
            category = CategoryEntity(id = 1, name = "Work"),
            todos = listOf(entity(1, categoryId = 1), entity(2, categoryId = 1), entity(3, categoryId = 1)),
        )

        assertEquals(Category(id = 1, name = "Work", todoCount = 3), relation.toDomain())
    }

    @Test
    fun categoryWithoutTodosHasZeroCount() {
        val relation = CategoryWithTodos(category = CategoryEntity(id = 1, name = "Empty"), todos = emptyList())

        assertEquals(0, relation.toDomain().todoCount)
    }

    @Test
    fun todoWithNoteAndCategoryIsFullyMapped() {
        val relation = SavedTodoWithNote(
            todo = entity(id = 4, completed = true, categoryId = 2),
            note = TodoNoteEntity(todoId = 4, summary = "Comedy", details = "With friends"),
        )

        val result = relation.toDomain(CategoryEntity(id = 2, name = "Home"))

        assertEquals(4, result.id)
        assertEquals("Todo 4", result.title)
        assertEquals(true, result.completed)
        assertEquals(5, result.userId)
        assertEquals(Category(id = 2, name = "Home", todoCount = 0), result.category)
        assertEquals("Comedy", result.noteSummary)
        assertEquals("With friends", result.noteDetails)
    }

    @Test
    fun missingNoteBecomesEmptyStrings() {
        val result = SavedTodoWithNote(todo = entity(), note = null).toDomain(category = null)

        assertEquals("", result.noteSummary)
        assertEquals("", result.noteDetails)
    }

    @Test
    fun missingCategoryStaysNull() {
        val result = SavedTodoWithNote(todo = entity(), note = null).toDomain(category = null)

        assertNull(result.category)
        assertFalse(result.completed)
    }
}