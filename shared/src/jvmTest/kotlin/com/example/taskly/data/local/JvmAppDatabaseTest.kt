package com.example.taskly.data.local

import androidx.room3.Room

class JvmAppDatabaseTest : AppDatabaseTest() {

    override fun createDatabase(): AppDatabase =
        Room.inMemoryDatabaseBuilder<AppDatabase>().buildForTests()
}