package com.example.taskly.data.repository

import com.example.taskly.data.local.dao.CategoryDao
import com.example.taskly.data.local.entity.CategoryEntity
import com.example.taskly.data.local.mapper.toDomain
import com.example.taskly.domain.model.Category
import com.example.taskly.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CategoryRepositoryImpl(private val categoryDao: CategoryDao) : CategoryRepository {

    override fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeCategoriesWithTodos().map { list -> list.map { it.toDomain() } }

    override suspend fun add(name: String) {
        categoryDao.insert(CategoryEntity(name = name))
    }

    override suspend fun delete(id: Long) {
        categoryDao.deleteById(id)
    }
}
