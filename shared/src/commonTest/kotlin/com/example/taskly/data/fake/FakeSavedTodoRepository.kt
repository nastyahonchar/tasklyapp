package com.example.taskly.fake

import com.example.taskly.domain.model.SavedTodo
import com.example.taskly.domain.model.Todo
import com.example.taskly.domain.repository.SavedTodoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSavedTodoRepository : SavedTodoRepository {

    val todos = MutableStateFlow<List<SavedTodo>>(emptyList())
    val savedIds = MutableStateFlow<Set<Int>>(emptySet())

    val toggled = mutableListOf<Todo>()
    val removedIds = mutableListOf<Int>()
    val completedCalls = mutableListOf<Pair<Int, Boolean>>()
    val categoryCalls = mutableListOf<Pair<Int, Long?>>()
    val noteCalls = mutableListOf<Triple<Int, String, String>>()

    override fun observeSavedTodos(): Flow<List<SavedTodo>> = todos

    override fun observeSavedIds(): Flow<Set<Int>> = savedIds

    override suspend fun toggleSaved(todo: Todo) {
        toggled += todo
    }

    override suspend fun remove(id: Int) {
        removedIds += id
    }

    override suspend fun setCompleted(id: Int, completed: Boolean) {
        completedCalls += id to completed
    }

    override suspend fun setCategory(id: Int, categoryId: Long?) {
        categoryCalls += id to categoryId
    }

    override suspend fun setNote(id: Int, summary: String, details: String) {
        noteCalls += Triple(id, summary, details)
    }
}