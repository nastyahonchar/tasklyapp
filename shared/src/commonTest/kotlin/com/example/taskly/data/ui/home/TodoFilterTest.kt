package com.example.taskly.ui.home

import com.example.taskly.domain.model.Todo
import kotlin.test.Test
import kotlin.test.assertEquals

class TodoFilterTest {

    private val done = Todo(id = 1, title = "Done", completed = true, userId = 1)
    private val pending = Todo(id = 2, title = "Pending", completed = false, userId = 1)

    @Test
    fun allAcceptsEverything() {
        assertEquals(listOf(true, true), listOf(done, pending).map { TodoFilter.ALL.matches(it) })
    }

    @Test
    fun pendingAcceptsOnlyNotCompleted() {
        assertEquals(listOf(false, true), listOf(done, pending).map { TodoFilter.PENDING.matches(it) })
    }

    @Test
    fun completedAcceptsOnlyCompleted() {
        assertEquals(listOf(true, false), listOf(done, pending).map { TodoFilter.COMPLETED.matches(it) })
    }
}