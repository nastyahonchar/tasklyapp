package com.example.taskly.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.example.taskly.data.local.entity.TodoNoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoNoteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: TodoNoteEntity): Long

    @Query("DELETE FROM todo_notes WHERE todo_id = :todoId")
    suspend fun deleteByTodoId(todoId: Int): Int

    @Query("SELECT * FROM todo_notes")
    fun observeAll(): Flow<List<TodoNoteEntity>>
}
