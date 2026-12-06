package com.example.taskly.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import com.example.taskly.domain.model.Todo
import com.example.taskly.ui.common.isTwoPaneLayout
import com.example.taskly.ui.profile.ProfileScreen
import com.example.taskly.ui.saved.SavedRoute
import org.jetbrains.compose.resources.stringResource
import taskly.shared.generated.resources.*

enum class HomeTab { NETWORK, SAVED, PROFILE }

@Composable
fun HomeScreen(
    state: HomeState,
    todos: LazyPagingItems<Todo>,
    filter: TodoFilter,
    savedIds: Set<Int>,
    onFilterSelected: (TodoFilter) -> Unit,
    onToggleSaved: (Todo) -> Unit,
    onResetOnboarding: () -> Unit,
    onSignOut: () -> Unit,
) {
    var tabIndex by rememberSaveable { mutableStateOf(0) }
    val tab = HomeTab.entries[tabIndex]

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            HomeBottomBar(
                selected = tab,
                onSelect = { tabIndex = it.ordinal },
                compact = isTwoPaneLayout(),
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (tab) {
                HomeTab.NETWORK -> TodosScreen(
                    userName = state.userName,
                    todos = todos,
                    filter = filter,
                    savedIds = savedIds,
                    onFilterSelected = onFilterSelected,
                    onToggleSaved = onToggleSaved,
                )
                HomeTab.SAVED -> SavedRoute()
                HomeTab.PROFILE -> ProfileScreen(
                    username = state.username,
                    firstName = state.userName,
                    email = state.email,
                    onResetOnboarding = onResetOnboarding,
                    onSignOut = onSignOut,
                )
            }
        }
    }
}

private data class TabItem(val tab: HomeTab, val label: String, val icon: ImageVector)

@Composable
private fun HomeBottomBar(selected: HomeTab, onSelect: (HomeTab) -> Unit, compact: Boolean) {
    val items = listOf(
        TabItem(HomeTab.NETWORK, stringResource(Res.string.nav_network), Icons.Default.Cloud),
        TabItem(HomeTab.SAVED, stringResource(Res.string.nav_saved), Icons.Default.Bookmark),
        TabItem(HomeTab.PROFILE, stringResource(Res.string.nav_profile), Icons.Default.Person),
    )
    if (compact) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(
                Modifier.fillMaxWidth().navigationBarsPadding().height(56.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    IconButton(onClick = { onSelect(item.tab) }, modifier = Modifier.weight(1f)) {
                        Icon(
                            item.icon,
                            contentDescription = item.label,
                            tint = if (selected == item.tab) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    } else {
        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            items.forEach { item ->
                NavigationBarItem(
                    selected = selected == item.tab,
                    onClick = { onSelect(item.tab) },
                    icon = { Icon(item.icon, contentDescription = null) },
                    label = { Text(item.label) },
                )
            }
        }
    }
}