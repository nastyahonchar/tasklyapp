package com.example.taskly.data.repository

import com.example.taskly.data.todo.mapper.toDomain
import com.example.taskly.data.todo.service.TodoApiService
import com.example.taskly.domain.common.ApiResult
import com.example.taskly.domain.common.map
import com.example.taskly.domain.model.TodoPage
import com.example.taskly.domain.repository.TodoRepository

class TodoRepositoryImpl(private val api: TodoApiService) : TodoRepository {

    override suspend fun getTodos(limit: Int, skip: Int): ApiResult<TodoPage> =
        api.getTodos(limit, skip).map { it.toDomain() }
}