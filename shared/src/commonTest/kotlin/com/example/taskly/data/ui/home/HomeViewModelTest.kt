package com.example.taskly.ui.home

import app.cash.turbine.test
import com.example.taskly.ViewModelTest
import com.example.taskly.domain.common.ApiError
import com.example.taskly.domain.common.ApiResult
import com.example.taskly.domain.model.Todo
import com.example.taskly.domain.usecase.GetCurrentUserUseCase
import com.example.taskly.domain.usecase.GetTodosPageUseCase
import com.example.taskly.domain.usecase.IsLoggedInUseCase
import com.example.taskly.domain.usecase.IsOnboardingCompletedUseCase
import com.example.taskly.domain.usecase.LogoutUseCase
import com.example.taskly.domain.usecase.ObserveSavedIdsUseCase
import com.example.taskly.domain.usecase.SetOnboardingCompletedUseCase
import com.example.taskly.domain.usecase.ToggleSavedTodoUseCase
import com.example.taskly.fake.FakeAuthRepository
import com.example.taskly.fake.FakeOnboardingRepository
import com.example.taskly.fake.FakeSavedTodoRepository
import com.example.taskly.fake.FakeTodoRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

class HomeViewModelTest : ViewModelTest() {

    private val onboarding = FakeOnboardingRepository(completed = true)
    private val auth = FakeAuthRepository()
    private val todos = FakeTodoRepository()
    private val saved = FakeSavedTodoRepository()

    private fun createViewModel() = HomeViewModel(
        isOnboardingCompleted = IsOnboardingCompletedUseCase(onboarding),
        setOnboardingCompleted = SetOnboardingCompletedUseCase(onboarding),
        isLoggedIn = IsLoggedInUseCase(auth),
        getCurrentUser = GetCurrentUserUseCase(auth),
        logout = LogoutUseCase(auth),
        getTodosPage = GetTodosPageUseCase(todos),
        observeSavedIds = ObserveSavedIdsUseCase(saved),
        toggleSavedTodo = ToggleSavedTodoUseCase(saved),
    )

    @Test
    fun notCompletedOnboardingSendsUserToOnboarding() = runTest {
        onboarding.completed = false
        val viewModel = createViewModel()

        viewModel.effects.test {
            viewModel.onIntent(HomeIntent.CheckSession)

            assertEquals(HomeEffect.NavigateToOnboarding, awaitItem())
        }
    }

    @Test
    fun loggedOutUserIsSentToAuth() = runTest {
        auth.loggedIn = false
        val viewModel = createViewModel()

        viewModel.effects.test {
            viewModel.onIntent(HomeIntent.CheckSession)

            assertEquals(HomeEffect.NavigateToAuth, awaitItem())
        }
    }

    @Test
    fun loggedInUserIsLoadedIntoState() = runTest {
        val viewModel = createViewModel()

        viewModel.onIntent(HomeIntent.CheckSession)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertFalse(state.isChecking)
        assertEquals("Emily", state.userName)
        assertEquals("emilys", state.username)
        assertEquals("emily@example.com", state.email)
    }

    @Test
    fun rejectedTokenLogsOutAndSendsToAuth() = runTest {
        auth.userResult = ApiResult.Failure(ApiError.InvalidCredentials)
        val viewModel = createViewModel()

        viewModel.effects.test {
            viewModel.onIntent(HomeIntent.CheckSession)

            assertEquals(HomeEffect.NavigateToAuth, awaitItem())
        }
        assertEquals(1, auth.logoutCalls)
        assertEquals(HomeState(), viewModel.state.value)
    }

    @Test
    fun networkErrorWhileLoadingUserDoesNotLogOut() = runTest {
        auth.userResult = ApiResult.Failure(ApiError.Network)
        val viewModel = createViewModel()

        viewModel.effects.test {
            viewModel.onIntent(HomeIntent.CheckSession)
            advanceUntilIdle()

            expectNoEvents()
        }
        assertEquals(0, auth.logoutCalls)
        assertFalse(viewModel.state.value.isChecking)
    }

    @Test
    fun signOutClearsSessionAndNavigatesToAuth() = runTest {
        val viewModel = createViewModel()

        viewModel.effects.test {
            viewModel.onIntent(HomeIntent.SignOut)

            assertEquals(HomeEffect.NavigateToAuth, awaitItem())
        }
        assertEquals(1, auth.logoutCalls)
    }

    @Test
    fun showOnboardingAgainResetsFlagAndNavigates() = runTest {
        val viewModel = createViewModel()

        viewModel.effects.test {
            viewModel.onIntent(HomeIntent.ShowOnboardingAgain)

            assertEquals(HomeEffect.NavigateToOnboarding, awaitItem())
        }
        assertFalse(onboarding.completed)
    }

    @Test
    fun savedIdsFollowTheRepository() = runTest {
        val viewModel = createViewModel()
        backgroundScope.launch { viewModel.savedIds.collect {} }
        advanceUntilIdle()
        assertTrue(viewModel.savedIds.value.isEmpty())

        saved.savedIds.value = setOf(1, 2)
        advanceUntilIdle()

        assertEquals(setOf(1, 2), viewModel.savedIds.value)
    }

    @Test
    fun toggleSavedIsDelegatedToRepository() = runTest {
        val viewModel = createViewModel()
        val todo = Todo(id = 5, title = "Watch a movie", completed = false, userId = 1)

        viewModel.onToggleSaved(todo)
        advanceUntilIdle()

        assertEquals(listOf(todo), saved.toggled)
    }
}