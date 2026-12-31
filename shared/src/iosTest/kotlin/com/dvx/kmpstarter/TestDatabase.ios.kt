package com.dvx.kmpstarter

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.dvx.kmpstarter.books.local.AppDatabase
import kotlin.coroutines.CoroutineContext

actual fun createTestDatabase(context: CoroutineContext): AppDatabase =
    Room
        .inMemoryDatabaseBuilder<AppDatabase>()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(context)
        .build()
