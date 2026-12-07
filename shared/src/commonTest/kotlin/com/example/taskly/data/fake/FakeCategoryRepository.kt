package com.example.taskly.fake

import com.example.taskly.domain.model.Category
import com.example.taskly.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeCategoryRepository : CategoryRepository {

    val categories = MutableStateFlow<List<Category>>(emptyList())
    val added = mutableListOf<String>()
    val deletedIds = mutableListOf<Long>()

    override fun observeCategories(): Flow<List<Category>> = categories

    override suspend fun add(name: String) {
        added += name
        val nextId = (categories.value.maxOfOrNull { it.id } ?: 0L) + 1
        categories.value += Category(id = nextId, name = name)
    }

    override suspend fun delete(id: Long) {
        deletedIds += id
        categories.value = categories.value.filterNot { it.id == id }
    }
}