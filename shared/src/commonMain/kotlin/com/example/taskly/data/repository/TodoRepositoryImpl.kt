package com.example.taskly.data.repository

import com.example.taskly.data.todo.service.TodoApiService
import com.example.taskly.domain.common.ApiResult
import com.example.taskly.domain.common.map
import com.example.taskly.domain.model.Todo
import com.example.taskly.domain.model.TodoPage
import com.example.taskly.domain.repository.TodoRepository

class TodoRepositoryImpl(private val api: TodoApiService) : TodoRepository {

    override suspend fun getTodos(limit: Int, skip: Int): ApiResult<TodoPage> =
        api.getTodos(limit, skip).map { response ->
            TodoPage(
                items = response.todos.map {
                    Todo(id = it.id, title = it.todo, completed = it.completed, userId = it.userId)
                },
                total = response.total,
                skip = response.skip,
            )
        }
}
