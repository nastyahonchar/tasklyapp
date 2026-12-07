package com.example.taskly.fake

import com.example.taskly.domain.common.ApiResult
import com.example.taskly.domain.model.User
import com.example.taskly.domain.repository.AuthRepository
import kotlinx.coroutines.CompletableDeferred

class FakeAuthRepository : AuthRepository {

    var loginResult: ApiResult<Unit> = ApiResult.Success(Unit)
    var userResult: ApiResult<User> = ApiResult.Success(User("emilys", "Emily", "emily@example.com"))
    var loggedIn: Boolean = true

    var loginGate: CompletableDeferred<Unit>? = null

    val loginCalls = mutableListOf<Pair<String, String>>()
    var logoutCalls = 0

    override suspend fun login(username: String, password: String): ApiResult<Unit> {
        loginCalls += username to password
        loginGate?.await()
        return loginResult
    }

    override suspend fun refresh(): ApiResult<Unit> = ApiResult.Success(Unit)

    override suspend fun getCurrentUser(): ApiResult<User> = userResult

    override suspend fun isLoggedIn(): Boolean = loggedIn

    override suspend fun logout() {
        logoutCalls++
        loggedIn = false
    }
}