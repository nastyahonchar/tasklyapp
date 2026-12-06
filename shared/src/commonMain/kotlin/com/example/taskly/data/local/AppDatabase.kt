package com.example.taskly.data.local

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.example.taskly.data.local.dao.CategoryDao
import com.example.taskly.data.local.dao.SavedTodoDao
import com.example.taskly.data.local.dao.TodoNoteDao
import com.example.taskly.data.local.entity.CategoryEntity
import com.example.taskly.data.local.entity.SavedTodoEntity
import com.example.taskly.data.local.entity.TodoNoteEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

const val DATABASE_FILE_NAME = "taskly.db"

@Database(
    entities = [SavedTodoEntity::class, CategoryEntity::class, TodoNoteEntity::class],
    version = 1,
    exportSchema = true,
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedTodoDao(): SavedTodoDao
    abstract fun categoryDao(): CategoryDao
    abstract fun todoNoteDao(): TodoNoteDao
}

// Room генерує `actual`-реалізацію для кожної платформи
@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

/** Спільна конфігурація; на платформі відрізняється лише builder (місце файлу бази). */
fun getRoomDatabase(builder: RoomDatabase.Builder<AppDatabase>): AppDatabase =
    builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
