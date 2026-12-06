package com.example.taskly.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.taskly.ui.home.TodoFilter
import org.jetbrains.compose.resources.stringResource
import taskly.shared.generated.resources.*

@Composable
fun TodoFilterChips(selected: TodoFilter, onSelect: (TodoFilter) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TodoFilter.entries.forEach { option ->
            FilterChip(
                selected = selected == option,
                onClick = { onSelect(option) },
                label = {
                    Text(
                        stringResource(
                            when (option) {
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