package com.example.taskly.data.auth.mapper

import com.example.taskly.data.auth.model.response.UserResponse
import com.example.taskly.domain.model.User

fun UserResponse.toDomain(): User =
    User(username = username, firstName = firstName, email = email)