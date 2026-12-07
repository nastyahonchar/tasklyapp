package com.example.taskly.data.repository

import com.example.taskly.data.local.dao.CategoryDao
import com.example.taskly.data.local.dao.SavedTodoDao
import com.example.taskly.data.local.dao.TodoNoteDao
import com.example.taskly.data.local.entity.TodoNoteEntity
import com.example.taskly.data.local.mapper.toDomain
import com.example.taskly.data.local.mapper.toEntity
import com.example.taskly.domain.model.SavedTodo
import com.example.taskly.domain.model.Todo
import com.example.taskly.domain.repository.SavedTodoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class SavedTodoRepositoryImpl(
    private val savedTodoDao: SavedTodoDao,
    private val todoNoteDao: TodoNoteDao,
    private val categoryDao: CategoryDao,
) : SavedTodoRepository {

    override fun observeSavedTodos(): Flow<List<SavedTodo>> =
        combine(savedTodoDao.observeSavedTodosWithNote(), categoryDao.observeAll()) { todos, categories ->
            val byId = categories.associateBy { it.id }
            todos.map { item -> item.toDomain(item.todo.categoryId?.let { byId[it] }) }
        }

    override fun observeSavedIds(): Flow<Set<Int>> =
        savedTodoDao.observeIds().map { it.toSet() }

    override suspend fun toggleSaved(todo: Todo) {
        savedTodoDao.toggle(todo.toEntity())
    }

    override suspend fun remove(id: Int) {
        savedTodoDao.deleteById(id)
    }

    override suspend fun setCompleted(id: Int, completed: Boolean) {
        savedTodoDao.setCompleted(id, completed)
    }

    override suspend fun setCategory(id: Int, categoryId: Long?) {
        savedTodoDao.setCategory(id, categoryId)
    }

    override suspend fun setNote(id: Int, summary: String, details: String) {
        val title = summary.trim()
        val rest = details.trim()
        if (title.isEmpty() && rest.isEmpty()) todoNoteDao.deleteByTodoId(id)
        else todoNoteDao.insert(TodoNoteEntity(todoId = id, summary = title, details = rest))
    }
}
