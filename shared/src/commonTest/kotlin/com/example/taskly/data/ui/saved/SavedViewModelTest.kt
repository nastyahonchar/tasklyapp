package com.example.taskly.ui.saved

import com.example.taskly.ViewModelTest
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
import com.example.taskly.fake.FakeCategoryRepository
import com.example.taskly.fake.FakeSavedTodoRepository
import com.example.taskly.ui.home.TodoFilter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

class SavedViewModelTest : ViewModelTest() {

    private val saved = FakeSavedTodoRepository()
    private val categories = FakeCategoryRepository()

    private val home = Category(id = 1, name = "Home")
    private val work = Category(id = 2, name = "Work")

    private fun todo(id: Int, completed: Boolean = false, category: Category? = null) = SavedTodo(
        id = id, title = "Todo $id", completed = completed, userId = 1,
        category = category, noteSummary = "", noteDetails = "",
    )

    private fun createViewModel() = SavedViewModel(
        observeSavedTodos = ObserveSavedTodosUseCase(saved),
        observeCategories = ObserveCategoriesUseCase(categories),
        removeSavedTodo = RemoveSavedTodoUseCase(saved),
        setCompleted = SetSavedTodoCompletedUseCase(saved),
        setCategory = SetSavedTodoCategoryUseCase(saved),
        setNote = SetSavedTodoNoteUseCase(saved),
        addCategory = AddCategoryUseCase(categories),
        deleteCategory = DeleteCategoryUseCase(categories),
    )

    private fun TestScope.createCollectedViewModel(): SavedViewModel {
        val viewModel = createViewModel()
        backgroundScope.launch { viewModel.state.collect {} }
        advanceUntilIdle()
        return viewModel
    }

    private fun seed() {
        categories.categories.value = listOf(home, work)
        saved.todos.value = listOf(
            todo(1, completed = false, category = home),
            todo(2, completed = true, category = home),
            todo(3, completed = false, category = work),
            todo(4, completed = true, category = null),
        )
    }

    @Test
    fun defaultStateShowsEverythingWithCounters() = runTest {
        seed()
        val viewModel = createCollectedViewModel()

        val state = viewModel.state.value

        assertEquals(listOf(1, 2, 3, 4), state.items.map { it.id })
        assertEquals(4, state.totalCount)
        assertEquals(2, state.doneCount)
        assertEquals(listOf(home, work), state.categories)
    }

    @Test
    fun categoryFilterKeepsOnlyThatCategory() = runTest {
        seed()
        val viewModel = createCollectedViewModel()

        viewModel.onIntent(SavedIntent.SelectCategory(home.id))
        advanceUntilIdle()

        assertEquals(listOf(1, 2), viewModel.state.value.items.map { it.id })
        assertEquals(home.id, viewModel.state.value.selectedCategoryId)
        assertEquals(4, viewModel.state.value.totalCount)
    }

    @Test
    fun statusFilterSplitsPendingAndCompleted() = runTest {
        seed()
        val viewModel = createCollectedViewModel()

        viewModel.onIntent(SavedIntent.SelectStatus(TodoFilter.PENDING))
        advanceUntilIdle()
        assertEquals(listOf(1, 3), viewModel.state.value.items.map { it.id })

        viewModel.onIntent(SavedIntent.SelectStatus(TodoFilter.COMPLETED))
        advanceUntilIdle()
        assertEquals(listOf(2, 4), viewModel.state.value.items.map { it.id })
    }

    @Test
    fun categoryAndStatusFiltersAreCombined() = runTest {
        seed()
        val viewModel = createCollectedViewModel()

        viewModel.onIntent(SavedIntent.SelectCategory(home.id))
        viewModel.onIntent(SavedIntent.SelectStatus(TodoFilter.COMPLETED))
        advanceUntilIdle()

        assertEquals(listOf(2), viewModel.state.value.items.map { it.id })
    }

    @Test
    fun deletingSelectedCategoryFallsBackToAll() = runTest {
        seed()
        val viewModel = createCollectedViewModel()
        viewModel.onIntent(SavedIntent.SelectCategory(home.id))
        advanceUntilIdle()

        categories.categories.value = listOf(work)
        advanceUntilIdle()

        assertNull(viewModel.state.value.selectedCategoryId)
        assertEquals(4, viewModel.state.value.items.size)
    }

    @Test
    fun intentsAreDelegatedToRepositories() = runTest {
        val viewModel = createViewModel()

        viewModel.onIntent(SavedIntent.ToggleCompleted(id = 1, completed = true))
        viewModel.onIntent(SavedIntent.Remove(id = 2))
        viewModel.onIntent(SavedIntent.SetCategory(id = 3, categoryId = 9L))
        viewModel.onIntent(SavedIntent.SaveNote(id = 4, summary = "Title", details = "Details"))
        viewModel.onIntent(SavedIntent.DeleteCategory(id = 5L))
        advanceUntilIdle()

        assertEquals(listOf(1 to true), saved.completedCalls)
        assertEquals(listOf(2), saved.removedIds)
        assertEquals<List<Pair<Int, Long?>>>(listOf(3 to 9L), saved.categoryCalls)
        assertEquals(listOf(Triple(4, "Title", "Details")), saved.noteCalls)
        assertEquals(listOf(5L), categories.deletedIds)
    }

    @Test
    fun categoryNameIsTrimmedAndBlankNameIsIgnored() = runTest {
        val viewModel = createViewModel()

        viewModel.onIntent(SavedIntent.AddCategory("  Study  "))
        viewModel.onIntent(SavedIntent.AddCategory("   "))
        advanceUntilIdle()

        assertEquals(listOf("Study"), categories.added)
    }
}