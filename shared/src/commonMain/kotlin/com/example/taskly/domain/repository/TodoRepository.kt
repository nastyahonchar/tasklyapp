package com.example.taskly.domain.repository

import com.example.taskly.domain.common.ApiResult
import com.example.taskly.domain.model.TodoPage

interface TodoRepository {
    suspend fun getTodos(limit: Int, skip: Int): ApiResult<TodoPage>
}