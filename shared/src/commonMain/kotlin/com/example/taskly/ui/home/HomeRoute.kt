package com.example.taskly.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.paging.compose.collectAsLazyPagingItems
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeRoute(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToAuth: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.onIntent(HomeIntent.CheckSession)
        viewModel.effects.collect { effect ->
            when (effect) {
                HomeEffect.NavigateToOnboarding -> onNavigateToOnboarding()
                HomeEffect.NavigateToAuth -> onNavigateToAuth()
            }
        }
    }

    if (state.isChecking) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
    } else {
        val todos = viewModel.todos.collectAsLazyPagingItems()
        val filter by viewModel.filter.collectAsState()
        val savedIds by viewModel.savedIds.collectAsState()
        HomeScreen(
            state = state,
            todos = todos,
            filter = filter,
            savedIds = savedIds,
            onFilterSelected = viewModel::selectFilter,
            onToggleSaved = viewModel::onToggleSaved,
            onResetOnboarding = { viewModel.onIntent(HomeIntent.ShowOnboardingAgain) },
            onSignOut = { viewModel.onIntent(HomeIntent.SignOut) },
        )
    }
}