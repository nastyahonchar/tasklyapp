package com.example.taskly.data.local.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import com.example.taskly.data.local.entity.CategoryEntity
import com.example.taskly.data.local.entity.SavedTodoEntity

data class CategoryWithTodos(
    @Embedded val category: CategoryEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["category_id"])
    val todos: List<SavedTodoEntity>,
)
