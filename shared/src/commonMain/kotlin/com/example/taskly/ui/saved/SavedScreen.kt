package com.example.taskly.ui.saved

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.taskly.domain.model.Category
import com.example.taskly.domain.model.SavedTodo
import com.example.taskly.ui.common.BookmarkButton
import com.example.taskly.ui.common.DetailPane
import com.example.taskly.ui.common.ListDetailLayout
import com.example.taskly.ui.common.TodoFilterChips
import com.example.taskly.ui.home.TodoFilter
import org.jetbrains.compose.resources.stringResource
import taskly.shared.generated.resources.*

@Composable
fun SavedScreen(state: SavedState, onIntent: (SavedIntent) -> Unit) {
    var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }
    val selected = selectedId?.let { id -> state.items.firstOrNull { it.id == id } }

    ListDetailLayout(
        hasSelection = selectedId != null,
        header = {
            Text(
                text = stringResource(Res.string.saved_title, state.totalCount),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        list = { modifier ->
            SavedListPane(
                modifier = modifier,
                state = state,
                selectedId = selectedId,
                onSelect = { selectedId = it },
                onIntent = onIntent,
            )
        },
        detail = { modifier, showBack ->
            SavedDetailPane(
                modifier = modifier,
                todo = selected,
                categories = state.categories,
                showBack = showBack,
                onBack = { selectedId = null },
                onIntent = onIntent,
            )
        },
    )
}

@Composable
private fun SavedListPane(
    modifier: Modifier,
    state: SavedState,
    selectedId: Int?,
    onSelect: (Int) -> Unit,
    onIntent: (SavedIntent) -> Unit,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.totalCount == 0) {
            item(key = "empty") {
                Text(
                    stringResource(Res.string.saved_empty),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            item(key = "focus") { FocusCard(done = state.doneCount, total = state.totalCount) }
            item(key = "filters") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TodoFilterChips(
                        selected = state.statusFilter,
                        onSelect = { onIntent(SavedIntent.SelectStatus(it)) },
                    )
                    CategoryDropdown(
                        categories = state.categories,
                        selectedId = state.selectedCategoryId,
                        totalCount = state.totalCount,
                        onSelect = { onIntent(SavedIntent.SelectCategory(it)) },
                    )
                }
            }
            if (state.items.isEmpty()) {
                item(key = "filtered_empty") {
                    Text(
                        stringResource(Res.string.todos_empty),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        items(state.items, key = { it.id }) { todo ->
            SavedCard(
                todo = todo,
                selected = todo.id == selectedId,
                onClick = { onSelect(todo.id) },
                onToggleCompleted = { onIntent(SavedIntent.ToggleCompleted(todo.id, !todo.completed)) },
                onRemove = { onIntent(SavedIntent.Remove(todo.id)) },
            )
        }
    }
}

@Composable
private fun FocusCard(done: Int, total: Int) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(Res.string.daily_focus), style = MaterialTheme.typography.labelSmall)
                Text(
                    stringResource(Res.string.completed_of, done, total),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            LinearProgressIndicator(
                progress = { if (total == 0) 0f else done.toFloat() / total },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.secondaryContainer,
            )
        }
    }
}

@Composable
private fun CategoryDropdown(
    categories: List<Category>,
    selectedId: Long?,
    totalCount: Int,
    onSelect: (Long?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val currentName = categories.firstOrNull { it.id == selectedId }?.name
        ?: stringResource(Res.string.filter_all)

    Box {
        FilterChip(
            selected = selectedId != null,
            onClick = { expanded = true },
            label = { Text("${stringResource(Res.string.category_label)}: $currentName") },
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
        ) {
            DropdownMenuItem(
                text = { Text("${stringResource(Res.string.filter_all)} ($totalCount)") },
                onClick = { onSelect(null); expanded = false },
            )
            categories.forEach { category ->
                DropdownMenuItem(
                    text = { Text("${category.name} (${category.todoCount})") },
                    onClick = { onSelect(category.id); expanded = false },
                )
            }
        }
    }
}

@Composable
private fun SavedCard(
    todo: SavedTodo,
    selected: Boolean,
    onClick: () -> Unit,
    onToggleCompleted: () -> Unit,
    onRemove: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected || todo.completed) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(
            Modifier.padding(start = 4.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = todo.completed, onCheckedChange = { onToggleCompleted() })
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    todo.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (todo.completed) TextDecoration.LineThrough else null,
                )
                if (todo.noteSummary.isNotEmpty()) {
                    Text(
                        todo.noteSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (todo.category != null) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            todo.category.name,
                            Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
            BookmarkButton(saved = true, onClick = onRemove)
        }
    }
}

@Composable
private fun SavedDetailPane(
    modifier: Modifier,
    todo: SavedTodo?,
    categories: List<Category>,
    showBack: Boolean,
    onBack: () -> Unit,
    onIntent: (SavedIntent) -> Unit,
) {
    var showCategoriesDialog by rememberSaveable { mutableStateOf(false) }

    DetailPane(modifier = modifier, hasContent = todo != null, showBack = showBack, onBack = onBack) {
        if (todo != null) {
            Text(
                stringResource(Res.string.todo_number, todo.id),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(todo.title, style = MaterialTheme.typography.headlineMedium)
            Text(
                stringResource(Res.string.todo_author, todo.userId),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(Res.string.category_label),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { showCategoriesDialog = true }) {
                    Text(stringResource(Res.string.categories_manage))
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = todo.category == null,
                    onClick = { onIntent(SavedIntent.SetCategory(todo.id, null)) },
                    label = { Text(stringResource(Res.string.category_none)) },
                )
                categories.forEach { category ->
                    FilterChip(
                        selected = todo.category?.id == category.id,
                        onClick = { onIntent(SavedIntent.SetCategory(todo.id, category.id)) },
                        label = { Text(category.name) },
                    )
                }
            }

            var summary by remember(todo.id, todo.noteSummary) { mutableStateOf(todo.noteSummary) }
            var details by remember(todo.id, todo.noteDetails) { mutableStateOf(todo.noteDetails) }
            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it },
                label = { Text(stringResource(Res.string.note_summary_label)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            OutlinedTextField(
                value = details,
                onValueChange = { details = it },
                label = { Text(stringResource(Res.string.note_details_label)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
            )
            Button(
                onClick = { onIntent(SavedIntent.SaveNote(todo.id, summary, details)) },
                enabled = summary.trim() != todo.noteSummary || details.trim() != todo.noteDetails,
            ) { Text(stringResource(Res.string.note_save)) }
        }
    }

    if (showCategoriesDialog) {
        CategoriesDialog(
            categories = categories,
            onAdd = { onIntent(SavedIntent.AddCategory(it)) },
            onDelete = { onIntent(SavedIntent.DeleteCategory(it)) },
            onDismiss = { showCategoriesDialog = false },
        )
    }
}

@Composable
private fun CategoriesDialog(
    categories: List<Category>,
    onAdd: (String) -> Unit,
    onDelete: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        title = { Text(stringResource(Res.string.categories_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(stringResource(Res.string.category_new_hint)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onAdd(name); name = "" },
                        enabled = name.isNotBlank(),
                    ) { Text(stringResource(Res.string.category_add)) }
                }
                categories.forEach { category ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${category.name} (${category.todoCount})", Modifier.weight(1f))
                        IconButton(onClick = { onDelete(category.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(Res.string.category_delete))
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.close)) } },
    )
}