package com.dvx.kmpstarter

import android.content.Context
import androidx.room3.Room
import com.dvx.kmpstarter.books.local.AppDatabase
import com.dvx.kmpstarter.books.local.DATABASE_FILE
import com.dvx.kmpstarter.di.initKoin

fun startApp(
    context: Context,
    config: AppConfig,
) = initKoin(
    config = config,
    filesDirectory = context.filesDir.absolutePath,
    database = {
        Room.databaseBuilder<AppDatabase>(context, context.getDatabasePath(DATABASE_FILE).absolutePath)
    },
)
