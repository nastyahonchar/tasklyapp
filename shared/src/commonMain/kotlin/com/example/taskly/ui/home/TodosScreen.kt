package com.example.taskly.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.example.taskly.domain.common.ApiError
import com.example.taskly.domain.model.Todo
import com.example.taskly.ui.common.BookmarkButton
import com.example.taskly.ui.common.DetailPane
import com.example.taskly.ui.common.ListDetailLayout
import com.example.taskly.ui.common.TodoFilterChips
import com.example.taskly.ui.common.messageRes
import com.example.taskly.ui.home.paging.TodoLoadException
import org.jetbrains.compose.resources.stringResource
import taskly.shared.generated.resources.*

@Composable
fun TodosScreen(
    userName: String,
    todos: LazyPagingItems<Todo>,
    filter: TodoFilter,
    savedIds: Set<Int>,
    onFilterSelected: (TodoFilter) -> Unit,
    onToggleSaved: (Todo) -> Unit,
) {
    var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }
    val selectedTodo = selectedId?.let { id -> todos.itemSnapshotList.items.firstOrNull { it.id == id } }

    ListDetailLayout(
        hasSelection = selectedId != null,
        header = { TodosHeader(userName, onRefresh = { todos.refresh() }) },
        list = { modifier ->
            TodoListPane(
                modifier = modifier,
                todos = todos,
                filter = filter,
                onFilterSelected = onFilterSelected,
                savedIds = savedIds,
                selectedId = selectedId,
                onTodoClick = { selectedId = it },
                onToggleSaved = onToggleSaved,
            )
        },
        detail = { modifier, showBack ->
            TodoDetailPane(
                modifier = modifier,
                todo = selectedTodo,
                saved = selectedTodo != null && selectedTodo.id in savedIds,
                showBack = showBack,
                onBack = { selectedId = null },
                onToggleSaved = onToggleSaved,
            )
        },
    )
}

@Composable
private fun TodosHeader(userName: String, onRefresh: () -> Unit) {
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
            Icon(Icons.Default.Sync, contentDescription = stringResource(Res.string.refresh_list))
        }
    }
}

@Composable
private fun TodoListPane(
    modifier: Modifier,
    todos: LazyPagingItems<Todo>,
    filter: TodoFilter,
    onFilterSelected: (TodoFilter) -> Unit,
    savedIds: Set<Int>,
    selectedId: Int?,
    onTodoClick: (Int) -> Unit,
    onToggleSaved: (Todo) -> Unit,
) {
    val refresh = todos.loadState.refresh

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "filters") { TodoFilterChips(selected = filter, onSelect = onFilterSelected) }

        when {
            refresh is LoadState.Loading && todos.itemCount == 0 ->
                item(key = "refresh_loading") { CenteredProgress() }
            refresh is LoadState.Loading ->
                item(key = "refresh_progress") { LinearProgressIndicator(Modifier.fillMaxWidth()) }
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
                TodoCard(
                    todo = todo,
                    selected = todo.id == selectedId,
                    saved = todo.id in savedIds,
                    onClick = { onTodoClick(todo.id) },
                    onToggleSaved = { onToggleSaved(todo) },
                )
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
    saved: Boolean,
    showBack: Boolean,
    onBack: () -> Unit,
    onToggleSaved: (Todo) -> Unit,
) {
    DetailPane(modifier = modifier, hasContent = todo != null, showBack = showBack, onBack = onBack) {
        if (todo != null) {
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
            Text(
                stringResource(Res.string.todo_author, todo.userId),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = { onToggleSaved(todo) }) {
                Icon(
                    if (saved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = null,
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(if (saved) Res.string.todo_saved else Res.string.save_todo))
            }
        }
    }
}

@Composable
private fun TodoCard(
    todo: Todo,
    selected: Boolean,
    saved: Boolean,
    onClick: () -> Unit,
    onToggleSaved: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(
            Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(todo.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(
                        if (todo.completed) Res.string.todo_status_done else Res.string.todo_status_active
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            BookmarkButton(saved = saved, onClick = onToggleSaved)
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