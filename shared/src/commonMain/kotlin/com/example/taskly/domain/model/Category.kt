package com.example.taskly.domain.model

data class Category(val id: Long, val name: String, val todoCount: Int = 0)
