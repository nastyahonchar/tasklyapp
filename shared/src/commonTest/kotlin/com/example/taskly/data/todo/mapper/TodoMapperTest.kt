package com.example.taskly.data.todo.mapper

import com.example.taskly.data.todo.model.response.TodoResponse
import com.example.taskly.data.todo.model.response.TodosResponse
import com.example.taskly.domain.model.Todo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TodoMapperTest {

    @Test
    fun todoResponseIsMappedToDomain() {
        val dto = TodoResponse(id = 7, todo = "Watch a movie", completed = true, userId = 3)

        assertEquals(Todo(id = 7, title = "Watch a movie", completed = true, userId = 3), dto.toDomain())
    }

    @Test
    fun todosResponseKeepsItemsOrderAndPagingInfo() {
        val dto = TodosResponse(
            todos = listOf(
                TodoResponse(id = 2, todo = "Second", completed = false, userId = 1),
                TodoResponse(id = 1, todo = "First", completed = true, userId = 1),
            ),
            total = 254,
            skip = 20,
            limit = 2,
        )

        val page = dto.toDomain()

        assertEquals(listOf(2, 1), page.items.map { it.id })
        assertEquals(254, page.total)
        assertEquals(20, page.skip)
    }

    @Test
    fun emptyResponseGivesEmptyPage() {
        val page = TodosResponse(todos = emptyList(), total = 0, skip = 0, limit = 20).toDomain()

        assertTrue(page.items.isEmpty())
        assertEquals(0, page.total)
    }
}