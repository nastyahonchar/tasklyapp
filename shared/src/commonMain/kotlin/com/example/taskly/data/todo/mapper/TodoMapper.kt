package com.example.taskly.data.todo.mapper

import com.example.taskly.data.todo.model.response.TodoResponse
import com.example.taskly.data.todo.model.response.TodosResponse
import com.example.taskly.domain.model.Todo
import com.example.taskly.domain.model.TodoPage

fun TodoResponse.toDomain(): Todo =
    Todo(id = id, title = todo, completed = completed, userId = userId)

fun TodosResponse.toDomain(): TodoPage =
    TodoPage(items = todos.map { it.toDomain() }, total = total, skip = skip)