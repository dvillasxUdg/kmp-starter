package com.dvx.kmpstarter

import com.dvx.kmpstarter.books.local.AppDatabase
import kotlin.coroutines.CoroutineContext

/** Base real en memoria; [context] ejecuta las consultas. */
expect fun createTestDatabase(context: CoroutineContext): AppDatabase
