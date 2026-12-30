package com.dvx.kmpstarter

import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.dvx.kmpstarter.books.local.AppDatabase
import org.robolectric.RuntimeEnvironment
import kotlin.coroutines.CoroutineContext

/** Usa el SQLite de Robolectric: el incluido en la app solo trae binarios para dispositivos. */
actual fun createTestDatabase(context: CoroutineContext): AppDatabase =
    Room
        .inMemoryDatabaseBuilder<AppDatabase>(RuntimeEnvironment.getApplication())
        .setDriver(AndroidSQLiteDriver())
        .setQueryCoroutineContext(context)
        .build()
