package com.example.taskly.data.local

import androidx.room3.AutoMigration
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
    version = 4,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3, spec = Migration2To3::class),
    ],
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun savedTodoDao(): SavedTodoDao
    abstract fun categoryDao(): CategoryDao
    abstract fun todoNoteDao(): TodoNoteDao
}

@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

fun getRoomDatabase(builder: RoomDatabase.Builder<AppDatabase>): AppDatabase =
    builder
        .addMigrations(MIGRATION_3_4)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
