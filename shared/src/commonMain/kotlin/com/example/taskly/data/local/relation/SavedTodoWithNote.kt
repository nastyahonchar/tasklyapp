package com.example.taskly.data.local.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import com.example.taskly.data.local.entity.SavedTodoEntity
import com.example.taskly.data.local.entity.TodoNoteEntity

data class SavedTodoWithNote(
    @Embedded val todo: SavedTodoEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["todo_id"])
    val note: TodoNoteEntity?,
)
