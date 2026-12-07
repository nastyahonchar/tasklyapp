package com.example.taskly.domain.usecase

import com.example.taskly.domain.model.Category
import com.example.taskly.domain.model.SavedTodo
import com.example.taskly.domain.model.Todo
import com.example.taskly.domain.repository.CategoryRepository
import com.example.taskly.domain.repository.SavedTodoRepository
import kotlinx.coroutines.flow.Flow

class ObserveSavedTodosUseCase(private val repository: SavedTodoRepository) {
    operator fun invoke(): Flow<List<SavedTodo>> = repository.observeSavedTodos()
}

class ObserveSavedIdsUseCase(private val repository: SavedTodoRepository) {
    operator fun invoke(): Flow<Set<Int>> = repository.observeSavedIds()
}

class ToggleSavedTodoUseCase(private val repository: SavedTodoRepository) {
    suspend operator fun invoke(todo: Todo) = repository.toggleSaved(todo)
}

class RemoveSavedTodoUseCase(private val repository: SavedTodoRepository) {
    suspend operator fun invoke(id: Int) = repository.remove(id)
}

class SetSavedTodoCompletedUseCase(private val repository: SavedTodoRepository) {
    suspend operator fun invoke(id: Int, completed: Boolean) = repository.setCompleted(id, completed)
}

class SetSavedTodoCategoryUseCase(private val repository: SavedTodoRepository) {
    suspend operator fun invoke(id: Int, categoryId: Long?) = repository.setCategory(id, categoryId)
}

class SetSavedTodoNoteUseCase(private val repository: SavedTodoRepository) {
    suspend operator fun invoke(id: Int, summary: String, details: String) =
        repository.setNote(id, summary, details)
}

class ObserveCategoriesUseCase(private val repository: CategoryRepository) {
    operator fun invoke(): Flow<List<Category>> = repository.observeCategories()
}

class AddCategoryUseCase(private val repository: CategoryRepository) {
    suspend operator fun invoke(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) repository.add(trimmed)
    }
}

class DeleteCategoryUseCase(private val repository: CategoryRepository) {
    suspend operator fun invoke(id: Long) = repository.delete(id)
}
