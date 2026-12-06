package com.example.taskly.ui.saved

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SavedRoute(viewModel: SavedViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    SavedScreen(state = state, onIntent = viewModel::onIntent)
}
