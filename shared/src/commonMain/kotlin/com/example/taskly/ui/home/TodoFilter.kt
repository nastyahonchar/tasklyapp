package com.example.taskly.ui.home

import com.example.taskly.domain.model.Todo

enum class TodoFilter {
    ALL, PENDING, COMPLETED;

    fun matches(todo: Todo): Boolean = when (this) {
        ALL -> true
        PENDING -> !todo.completed
        COMPLETED -> todo.completed
    }
}