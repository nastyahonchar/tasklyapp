package com.example.taskly.data.todo.service

import com.example.taskly.data.network.BASE_URL
import com.example.taskly.data.network.LIMIT_PARAM
import com.example.taskly.data.network.SKIP_PARAM
import com.example.taskly.data.network.TODOS_PATH
import com.example.taskly.data.network.safeRequest
import com.example.taskly.data.todo.model.response.TodosResponse
import com.example.taskly.domain.common.ApiResult
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class AppTodoApiService(private val client: HttpClient) : TodoApiService {

    override suspend fun getTodos(limit: Int, skip: Int): ApiResult<TodosResponse> =
        client.safeRequest<TodosResponse> {
            get("$BASE_URL$TODOS_PATH") {
                parameter(LIMIT_PARAM, limit)
                parameter(SKIP_PARAM, skip)
            }
        }
}