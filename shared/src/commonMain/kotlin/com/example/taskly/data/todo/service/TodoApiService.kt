package com.example.taskly.data.todo.service

import com.example.taskly.data.todo.model.response.TodosResponse
import com.example.taskly.domain.common.ApiResult

interface TodoApiService {
    suspend fun getTodos(limit: Int, skip: Int): ApiResult<TodosResponse>
}