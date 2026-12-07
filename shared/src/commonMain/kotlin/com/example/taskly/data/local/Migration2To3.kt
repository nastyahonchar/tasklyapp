package com.example.taskly.data.local

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec

@RenameColumn(tableName = "saved_todos", fromColumnName = "completed", toColumnName = "is_done")
class Migration2To3 : AutoMigrationSpec
