package com.example.taskly.data.local

import androidx.room3.Room
import androidx.room3.RoomDatabase
import java.io.File

fun getDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> {
    val dbFile = File(appDataDir(), DATABASE_FILE_NAME)
    return Room.databaseBuilder<AppDatabase>(name = dbFile.absolutePath)
}

private fun appDataDir(): File =
    File(System.getProperty("user.home"), ".taskly").apply { mkdirs() }
