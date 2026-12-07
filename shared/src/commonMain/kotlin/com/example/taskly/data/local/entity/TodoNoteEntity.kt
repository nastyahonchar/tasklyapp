package com.example.taskly.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey

@Entity(
    tableName = "todo_notes",
    foreignKeys = [
        ForeignKey(
            entity = SavedTodoEntity::class,
            parentColumns = ["id"],
            childColumns = ["todo_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class TodoNoteEntity(
    @PrimaryKey
    @ColumnInfo(name = "todo_id")
    val todoId: Int,
    val summary: String,
    val details: String,
)
