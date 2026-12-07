package com.example.taskly.domain.model

data class SavedTodo(
    val id: Int,
    val title: String,
    val completed: Boolean,
    val userId: Int,
    val category: Category?,
    val noteSummary: String,
    val noteDetails: String,
)
