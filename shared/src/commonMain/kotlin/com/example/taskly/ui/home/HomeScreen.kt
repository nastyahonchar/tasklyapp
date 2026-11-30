package com.example.taskly.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.example.taskly.domain.common.ApiError
import com.example.taskly.domain.model.Todo
import com.example.taskly.ui.common.isTwoPaneLayout
import com.example.taskly.ui.common.messageRes
import com.example.taskly.ui.home.paging.TodoLoadException
import org.jetbrains.compose.resources.stringResource
import taskly.shared.generated.resources.*

@Composable
fun HomeScreen(
    userName: String,
    todos: LazyPagingItems<Todo>,
    filter: TodoFilter,
    onFilterSelected: (TodoFilter) -> Unit,
    onResetOnboarding: () -> Unit,
    onSignOut: () -> Unit,
) {
    var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }
    val selectedTodo = selectedId?.let { id -> todos.itemSnapshotList.items.firstOrNull { it.id == id } }
    val twoPane = isTwoPaneLayout()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) { Icon(Icons.Default.Add, contentDescription = null) }
        },
        bottomBar = { HomeBottomBar(compact = twoPane) },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            if (twoPane) {
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        HomeHeader(userName, onRefresh = { todos.refresh() }, onResetOnboarding, onSignOut)
                    }
                    Row(Modifier.weight(1f).fillMaxWidth()) {
                        TodoListPane(
                            modifier = Modifier.weight(0.45f).fillMaxHeight(),
                            userName = userName,
                            showHeader = false,
                            todos = todos,
                            filter = filter,
                            onFilterSelected = onFilterSelected,
                            selectedId = selectedId,
                            onTodoClick = { selectedId = it },
                            onResetOnboarding = onResetOnboarding,
                            onSignOut = onSignOut,
                        )
                        TodoDetailPane(
                            modifier = Modifier.weight(0.55f).fillMaxHeight(),
                            todo = selectedTodo,
                            showBack = false,
                            onBack = {},
                        )
                    }
                }
            } else if (selectedId == null) {
                TodoListPane(
                    modifier = Modifier.fillMaxSize(),
                    userName = userName,
                    showHeader = true,
                    todos = todos,
                    filter = filter,
                    onFilterSelected = onFilterSelected,
                    selectedId = null,
                    onTodoClick = { selectedId = it },
                    onResetOnboarding = onResetOnboarding,
                    onSignOut = onSignOut,
                )
            } else {
                TodoDetailPane(
                    modifier = Modifier.fillMaxSize(),
                    todo = selectedTodo,
                    showBack = true,
                    onBack = { selectedId = null },
                )
            }
        }
    }
}

@Composable
private fun TodoListPane(
    modifier: Modifier,
    userName: String,
    showHeader: Boolean,
    todos: LazyPagingItems<Todo>,
    filter: TodoFilter,
    onFilterSelected: (TodoFilter) -> Unit,
    selectedId: Int?,
    onTodoClick: (Int) -> Unit,
    onResetOnboarding: () -> Unit,
    onSignOut: () -> Unit,
) {
    val refresh = todos.loadState.refresh

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showHeader) {
            item(key = "header") {
                HomeHeader(userName, onRefresh = { todos.refresh() }, onResetOnboarding, onSignOut)
            }
        }
        item(key = "filters") { FilterRow(selected = filter, onSelected = onFilterSelected) }

        when {
            refresh is LoadState.Loading && todos.itemCount == 0 ->
                item(key = "refresh_loading") { CenteredProgress() }
            refresh is LoadState.Loading ->
                item(key = "refresh_progress") {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }
            refresh is LoadState.Error && todos.itemCount == 0 ->
                item(key = "refresh_error") { ErrorRow(refresh.error, onRetry = { todos.retry() }) }
            refresh is LoadState.NotLoading && todos.itemCount == 0 ->
                item(key = "empty") {
                    Text(
                        stringResource(Res.string.todos_empty),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            else -> Unit
        }

        items(count = todos.itemCount, key = todos.itemKey { it.id }) { index ->
            todos[index]?.let { todo ->
                TodoCard(todo = todo, selected = todo.id == selectedId, onClick = { onTodoClick(todo.id) })
            }
        }

        when (val append = todos.loadState.append) {
            is LoadState.Loading -> item(key = "append_loading") { CenteredProgress() }
            is LoadState.Error -> item(key = "append_error") {
                ErrorRow(append.error, onRetry = { todos.retry() })
            }
            is LoadState.NotLoading -> Unit
        }
    }
}

@Composable
private fun TodoDetailPane(
    modifier: Modifier,
    todo: Todo?,
    showBack: Boolean,
    onBack: () -> Unit,
) {
    if (todo == null) {
        Column(modifier = modifier.padding(24.dp)) {
            if (showBack) BackButton(onBack)
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    stringResource(Res.string.select_todo),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    } else {
        Column(
            modifier = modifier
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (showBack) BackButton(onBack)
            Text(
                stringResource(Res.string.todo_number, todo.id),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(todo.title, style = MaterialTheme.typography.headlineMedium)
            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                Text(
                    stringResource(
                        if (todo.completed) Res.string.todo_status_done else Res.string.todo_status_active
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

@Composable
private fun BackButton(onBack: () -> Unit) {
    TextButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(stringResource(Res.string.back))
    }
}

@Composable
private fun HomeHeader(
    userName: String,
    onRefresh: () -> Unit,
    onResetOnboarding: () -> Unit,
    onSignOut: () -> Unit,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = if (userName.isBlank()) stringResource(Res.string.greeting_no_name)
            else stringResource(Res.string.greeting, userName),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onRefresh) {
            Icon(Icons.Default.Sync, contentDescription = null)
        }
        IconButton(onClick = onResetOnboarding) {
            Icon(Icons.Default.Refresh, contentDescription = stringResource(Res.string.show_onboarding))
        }
        IconButton(onClick = onSignOut) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = stringResource(Res.string.sign_out))
        }
    }
}

@Composable
private fun FilterRow(selected: TodoFilter, onSelected: (TodoFilter) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TodoFilter.entries.forEach { item ->
            FilterChip(
                selected = selected == item,
                onClick = { onSelected(item) },
                label = {
                    Text(
                        stringResource(
                            when (item) {
                                TodoFilter.ALL -> Res.string.filter_all
                                TodoFilter.PENDING -> Res.string.filter_pending
                                TodoFilter.COMPLETED -> Res.string.filter_completed
                            }
                        )
                    )
                },
            )
        }
    }
}

@Composable
private fun TodoCard(todo: Todo, selected: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected || todo.completed) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Checkbox(checked = todo.completed, onCheckedChange = null)
            Spacer(Modifier.width(8.dp))
            Text(
                todo.title,
                style = MaterialTheme.typography.titleMedium,
                textDecoration = if (todo.completed) TextDecoration.LineThrough else null,
            )
        }
    }
}

@Composable
private fun CenteredProgress() {
    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorRow(error: Throwable, onRetry: () -> Unit) {
    val apiError = (error as? TodoLoadException)?.error ?: ApiError.Unknown
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            stringResource(apiError.messageRes()),
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onRetry) { Text(stringResource(Res.string.retry)) }
    }
}

@Composable
private fun HomeBottomBar(compact: Boolean) {
    var selected by remember { mutableStateOf(0) }
    val items: List<Pair<String, ImageVector>> = listOf(
        stringResource(Res.string.nav_tasks) to Icons.Default.CheckCircle,
        stringResource(Res.string.nav_calendar) to Icons.Default.DateRange,
        stringResource(Res.string.nav_statistics) to Icons.Default.Star,
        stringResource(Res.string.nav_settings) to Icons.Default.Settings,
    )
    if (compact) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(
                Modifier.fillMaxWidth().navigationBarsPadding().height(56.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { i, (label, icon) ->
                    IconButton(onClick = { selected = i }, modifier = Modifier.weight(1f)) {
                        Icon(
                            icon,
                            contentDescription = label,
                            tint = if (selected == i) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    } else {
        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            items.forEachIndexed { i, (label, icon) ->
                NavigationBarItem(
                    selected = selected == i,
                    onClick = { selected = i },
                    icon = { Icon(icon, contentDescription = null) },
                    label = { Text(label) },
                )
            }
        }
    }
}