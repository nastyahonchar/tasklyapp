package com.example.taskly.domain.repository

import com.example.taskly.domain.model.SavedTodo
import com.example.taskly.domain.model.Todo
import kotlinx.coroutines.flow.Flow

interface SavedTodoRepository {
    fun observeSavedTodos(): Flow<List<SavedTodo>>
    fun observeSavedIds(): Flow<Set<Int>>
    suspend fun toggleSaved(todo: Todo)
    suspend fun remove(id: Int)
    suspend fun setCompleted(id: Int, completed: Boolean)
    suspend fun setCategory(id: Int, categoryId: Long?)
    suspend fun setNote(id: Int, summary: String, details: String)
}