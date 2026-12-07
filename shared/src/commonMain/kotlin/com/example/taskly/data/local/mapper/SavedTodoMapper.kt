package com.example.taskly.data.local.mapper

import com.example.taskly.data.local.entity.CategoryEntity
import com.example.taskly.data.local.entity.SavedTodoEntity
import com.example.taskly.data.local.relation.CategoryWithTodos
import com.example.taskly.data.local.relation.SavedTodoWithNote
import com.example.taskly.domain.model.Category
import com.example.taskly.domain.model.SavedTodo
import com.example.taskly.domain.model.Todo
import kotlin.time.Clock

fun Todo.toEntity(savedAt: Long = Clock.System.now().toEpochMilliseconds()): SavedTodoEntity =
    SavedTodoEntity(
        id = id,
        title = title,
        completed = false,
        userId = userId,
        savedAt = savedAt,
    )

fun CategoryEntity.toDomain(todoCount: Int = 0): Category =
    Category(id = id, name = name, todoCount = todoCount)

fun CategoryWithTodos.toDomain(): Category = category.toDomain(todoCount = todos.size)

fun SavedTodoWithNote.toDomain(category: CategoryEntity?): SavedTodo = SavedTodo(
    id = todo.id,
    title = todo.title,
    completed = todo.completed,
    userId = todo.userId,
    category = category?.toDomain(),
    noteSummary = note?.summary.orEmpty(),
    noteDetails = note?.details.orEmpty(),
)