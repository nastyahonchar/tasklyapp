package com.example.taskly.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import com.example.taskly.domain.common.ApiError
import com.example.taskly.domain.common.ApiResult
import com.example.taskly.domain.model.Todo
import com.example.taskly.domain.usecase.GetCurrentUserUseCase
import com.example.taskly.domain.usecase.GetTodosPageUseCase
import com.example.taskly.domain.usecase.IsLoggedInUseCase
import com.example.taskly.domain.usecase.IsOnboardingCompletedUseCase
import com.example.taskly.domain.usecase.ObserveSavedIdsUseCase
import com.example.taskly.domain.usecase.LogoutUseCase
import com.example.taskly.domain.usecase.SetOnboardingCompletedUseCase
import com.example.taskly.domain.usecase.ToggleSavedTodoUseCase
import com.example.taskly.ui.home.paging.TodoPagingSource
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TODOS_PAGE_SIZE = 20

data class HomeState(
    val isChecking: Boolean = true,
    val userName: String = "",
    val username: String = "",
    val email: String = "",
)

sealed interface HomeIntent {
    data object CheckSession : HomeIntent
    data object ShowOnboardingAgain : HomeIntent
    data object SignOut : HomeIntent
}

sealed interface HomeEffect {
    data object NavigateToOnboarding : HomeEffect
    data object NavigateToAuth : HomeEffect
}

class HomeViewModel(
    private val isOnboardingCompleted: IsOnboardingCompletedUseCase,
    private val setOnboardingCompleted: SetOnboardingCompletedUseCase,
    private val isLoggedIn: IsLoggedInUseCase,
    private val getCurrentUser: GetCurrentUserUseCase,
    private val logout: LogoutUseCase,
    private val getTodosPage: GetTodosPageUseCase,
    observeSavedIds: ObserveSavedIdsUseCase,
    private val toggleSavedTodo: ToggleSavedTodoUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _effects = Channel<HomeEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private val _filter = MutableStateFlow(TodoFilter.ALL)
    val filter: StateFlow<TodoFilter> = _filter.asStateFlow()

    private val pagedTodos: Flow<PagingData<Todo>> = Pager(
        config = PagingConfig(
            pageSize = TODOS_PAGE_SIZE,
            initialLoadSize = TODOS_PAGE_SIZE,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { TodoPagingSource(getTodosPage) },
    ).flow.cachedIn(viewModelScope)

    @OptIn(ExperimentalCoroutinesApi::class)
    val todos: Flow<PagingData<Todo>> = _filter
        .flatMapLatest { f -> pagedTodos.map { data -> data.filter { f.matches(it) } } }
        .cachedIn(viewModelScope)

    fun selectFilter(filter: TodoFilter) {
        _filter.value = filter
    }

    val savedIds: StateFlow<Set<Int>> = observeSavedIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    fun onToggleSaved(todo: Todo) {
        viewModelScope.launch { toggleSavedTodo(todo) }
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.CheckSession -> checkSession()

            HomeIntent.ShowOnboardingAgain -> viewModelScope.launch {
                setOnboardingCompleted(false)
                _state.value = HomeState()
                _effects.send(HomeEffect.NavigateToOnboarding)
            }

            HomeIntent.SignOut -> viewModelScope.launch {
                logout()
                _state.value = HomeState()
                _effects.send(HomeEffect.NavigateToAuth)
            }
        }
    }

    private fun checkSession() {
        viewModelScope.launch {
            _state.update { it.copy(isChecking = true) }
            when {
                !isOnboardingCompleted() -> _effects.send(HomeEffect.NavigateToOnboarding)
                !isLoggedIn() -> _effects.send(HomeEffect.NavigateToAuth)
                else -> {
                    _state.update { it.copy(isChecking = false) }
                    loadUser()
                }
            }
        }
    }

    private suspend fun loadUser() {
        when (val result = getCurrentUser()) {
            is ApiResult.Success -> _state.update {
                it.copy(
                    userName = result.data.firstName,
                    username = result.data.username,
                    email = result.data.email,
                )
            }
            is ApiResult.Failure -> if (result.error == ApiError.InvalidCredentials) {
                logout()
                _state.value = HomeState()
                _effects.send(HomeEffect.NavigateToAuth)
            }
        }
    }
}