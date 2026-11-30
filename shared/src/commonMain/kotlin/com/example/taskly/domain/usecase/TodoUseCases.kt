package com.example.taskly.domain.usecase

import com.example.taskly.domain.common.ApiResult
import com.example.taskly.domain.model.TodoPage
import com.example.taskly.domain.repository.TodoRepository

class GetTodosPageUseCase(private val repository: TodoRepository) {
    suspend operator fun invoke(limit: Int, skip: Int): ApiResult<TodoPage> =
        repository.getTodos(limit, skip)
}