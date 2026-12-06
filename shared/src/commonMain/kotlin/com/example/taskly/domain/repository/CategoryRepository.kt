package com.example.taskly.domain.repository

import com.example.taskly.domain.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>
    suspend fun add(name: String)
    suspend fun delete(id: Long)
}
