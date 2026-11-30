package com.example.taskly.data.todo.model.response

import kotlinx.serialization.Serializable

@Serializable
data class TodoResponse(val id: Int, val todo: String, val completed: Boolean, val userId: Int)