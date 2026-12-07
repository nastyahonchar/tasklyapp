package com.example.taskly.data.local

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

val MIGRATION_3_4 = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {

        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `todo_notes_new` (" +
                    "`todo_id` INTEGER NOT NULL, " +
                    "`summary` TEXT NOT NULL, " +
                    "`details` TEXT NOT NULL, " +
                    "PRIMARY KEY(`todo_id`), " +
                    "FOREIGN KEY(`todo_id`) REFERENCES `saved_todos`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)"
        )
        connection.execSQL(
            "INSERT INTO `todo_notes_new` (`todo_id`, `summary`, `details`) " +
                    "SELECT `todo_id`, " +
                    "CASE WHEN instr(`content`, char(10)) > 0 " +
                    "THEN rtrim(substr(`content`, 1, instr(`content`, char(10)) - 1), char(13)) " +
                    "ELSE `content` END, " +
                    "CASE WHEN instr(`content`, char(10)) > 0 " +
                    "THEN ltrim(substr(`content`, instr(`content`, char(10)) + 1), char(10)) " +
                    "ELSE '' END " +
                    "FROM `todo_notes`"
        )
        connection.execSQL("DROP TABLE `todo_notes`")
        connection.execSQL("ALTER TABLE `todo_notes_new` RENAME TO `todo_notes`")
    }
}
