package com.example.taskly.ui.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskly.domain.model.Category
import com.example.taskly.domain.model.SavedTodo
import com.example.taskly.domain.usecase.AddCategoryUseCase
import com.example.taskly.domain.usecase.DeleteCategoryUseCase
import com.example.taskly.domain.usecase.ObserveCategoriesUseCase
import com.example.taskly.domain.usecase.ObserveSavedTodosUseCase
import com.example.taskly.domain.usecase.RemoveSavedTodoUseCase
import com.example.taskly.domain.usecase.SetSavedTodoCategoryUseCase
import com.example.taskly.domain.usecase.SetSavedTodoCompletedUseCase
import com.example.taskly.domain.usecase.SetSavedTodoNoteUseCase
import com.example.taskly.ui.home.TodoFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SavedState(
    val items: List<SavedTodo> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null,
    val statusFilter: TodoFilter = TodoFilter.ALL,
    val totalCount: Int = 0,
    val doneCount: Int = 0,
)

sealed interface SavedIntent {
    data class SelectCategory(val id: Long?) : SavedIntent
    data class SelectStatus(val filter: TodoFilter) : SavedIntent
    data class ToggleCompleted(val id: Int, val completed: Boolean) : SavedIntent
    data class Remove(val id: Int) : SavedIntent
    data class SaveNote(val id: Int, val summary: String, val details: String) : SavedIntent
    data class SetCategory(val id: Int, val categoryId: Long?) : SavedIntent
    data class AddCategory(val name: String) : SavedIntent
    data class DeleteCategory(val id: Long) : SavedIntent
}

class SavedViewModel(
    observeSavedTodos: ObserveSavedTodosUseCase,
    observeCategories: ObserveCategoriesUseCase,
    private val removeSavedTodo: RemoveSavedTodoUseCase,
    private val setCompleted: SetSavedTodoCompletedUseCase,
    private val setCategory: SetSavedTodoCategoryUseCase,
    private val setNote: SetSavedTodoNoteUseCase,
    private val addCategory: AddCategoryUseCase,
    private val deleteCategory: DeleteCategoryUseCase,
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<Long?>(null)
    private val selectedStatus = MutableStateFlow(TodoFilter.ALL)

    val state: StateFlow<SavedState> = combine(
        observeSavedTodos(),
        observeCategories(),
        selectedCategory,
        selectedStatus,
    ) { saved, categories, selected, status ->
        // якщо вибрану категорію видалили, показуємо всі
        val active = selected?.takeIf { id -> categories.any { it.id == id } }
        val byCategory = if (active == null) saved else saved.filter { it.category?.id == active }
        SavedState(
            items = byCategory.filter { status.accepts(it.completed) },
            categories = categories,
            selectedCategoryId = active,
            statusFilter = status,
            totalCount = saved.size,
            doneCount = saved.count { it.completed },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SavedState())

    fun onIntent(intent: SavedIntent) {
        when (intent) {
            is SavedIntent.SelectCategory -> selectedCategory.value = intent.id
            is SavedIntent.SelectStatus -> selectedStatus.value = intent.filter
            is SavedIntent.ToggleCompleted -> launch { setCompleted(intent.id, intent.completed) }
            is SavedIntent.Remove -> launch { removeSavedTodo(intent.id) }
            is SavedIntent.SaveNote -> launch { setNote(intent.id, intent.summary, intent.details) }
            is SavedIntent.SetCategory -> launch { setCategory(intent.id, intent.categoryId) }
            is SavedIntent.AddCategory -> launch { addCategory(intent.name) }
            is SavedIntent.DeleteCategory -> launch { deleteCategory(intent.id) }
        }
    }

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }
}

private fun TodoFilter.accepts(completed: Boolean): Boolean = when (this) {
    TodoFilter.ALL -> true
    TodoFilter.PENDING -> !completed
    TodoFilter.COMPLETED -> completed
}