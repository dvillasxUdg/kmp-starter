package com.dvx.kmpstarter

import androidx.room3.Room
import com.dvx.kmpstarter.books.local.AppDatabase
import com.dvx.kmpstarter.books.local.DATABASE_FILE
import com.dvx.kmpstarter.di.initKoin
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

/** Se llama una vez desde Swift, antes de mostrar la UI. */
fun startApp(
    environment: String,
    versionName: String,
    buildNumber: String,
) {
    val directory = applicationSupportDirectory()
    initKoin(
        config =
            AppConfig(
                environment = AppEnvironment.fromId(environment),
                versionName = versionName,
                buildNumber = buildNumber,
            ),
        filesDirectory = directory,
        database = { Room.databaseBuilder<AppDatabase>("$directory/$DATABASE_FILE") },
    )
}

/** iOS no crea esta carpeta por defecto, y SQLite falla si no existe. */
@OptIn(ExperimentalForeignApi::class)
private fun applicationSupportDirectory(): String {
    val url =
        NSFileManager.defaultManager.URLForDirectory(
            directory = NSApplicationSupportDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = true,
            error = null,
        )
    return checkNotNull(url?.path) { "No se pudo abrir la carpeta de datos de la app" }
}
