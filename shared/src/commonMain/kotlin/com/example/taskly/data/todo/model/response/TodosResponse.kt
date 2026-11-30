package com.example.taskly.data.todo.model.response

import kotlinx.serialization.Serializable

@Serializable
data class TodosResponse(val todos: List<TodoResponse>, val total: Int, val skip: Int, val limit: Int)