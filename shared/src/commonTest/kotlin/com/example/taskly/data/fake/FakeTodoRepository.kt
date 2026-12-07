package com.example.taskly.fake

import com.example.taskly.domain.common.ApiResult
import com.example.taskly.domain.model.TodoPage
import com.example.taskly.domain.repository.TodoRepository

class FakeTodoRepository : TodoRepository {

    var result: ApiResult<TodoPage> = ApiResult.Success(TodoPage(items = emptyList(), total = 0, skip = 0))

    override suspend fun getTodos(limit: Int, skip: Int): ApiResult<TodoPage> = result
}