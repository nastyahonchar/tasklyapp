package com.example.taskly.data.auth.mapper

import com.example.taskly.data.auth.model.response.UserResponse
import com.example.taskly.domain.model.User
import kotlin.test.Test
import kotlin.test.assertEquals

class UserMapperTest {

    @Test
    fun userResponseIsMappedToDomain() {
        val dto = UserResponse(username = "emilys", firstName = "Emily", email = "emily@example.com")

        assertEquals(User(username = "emilys", firstName = "Emily", email = "emily@example.com"), dto.toDomain())
    }

    @Test
    fun missingEmailBecomesEmptyString() {
        val user = UserResponse(username = "emilys", firstName = "Emily").toDomain()

        assertEquals("", user.email)
    }
}