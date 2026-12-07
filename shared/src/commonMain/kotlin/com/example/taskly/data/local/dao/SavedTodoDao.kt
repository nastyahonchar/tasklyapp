package com.example.taskly.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import com.example.taskly.data.local.entity.SavedTodoEntity
import com.example.taskly.data.local.relation.SavedTodoWithNote
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedTodoDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(todo: SavedTodoEntity): Long

    @Query("SELECT COUNT(*) FROM saved_todos WHERE id = :id")
    suspend fun count(id: Int): Int

    @Transaction
    suspend fun toggle(todo: SavedTodoEntity) {
        if (count(todo.id) > 0) deleteById(todo.id) else insert(todo)
    }

    @Query("DELETE FROM saved_todos WHERE id = :id")
    suspend fun deleteById(id: Int): Int

    @Query("UPDATE saved_todos SET completed = :completed WHERE id = :id")
    suspend fun setCompleted(id: Int, completed: Boolean): Int

    @Query("UPDATE saved_todos SET category_id = :categoryId WHERE id = :id")
    suspend fun setCategory(id: Int, categoryId: Long?): Int

    @Query("SELECT * FROM saved_todos ORDER BY saved_at DESC, id DESC")
    fun observeAll(): Flow<List<SavedTodoEntity>>

    @Query("SELECT id FROM saved_todos")
    fun observeIds(): Flow<List<Int>>

    @Transaction
    @Query("SELECT * FROM saved_todos ORDER BY saved_at DESC, id DESC")
    fun observeSavedTodosWithNote(): Flow<List<SavedTodoWithNote>>
}
