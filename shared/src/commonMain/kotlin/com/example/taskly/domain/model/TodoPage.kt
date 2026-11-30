package com.example.taskly.domain.model

data class TodoPage(val items: List<Todo>, val total: Int, val skip: Int)