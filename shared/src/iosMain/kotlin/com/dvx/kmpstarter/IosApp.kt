package com.dvx.kmpstarter

import com.dvx.kmpstarter.di.initKoin
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask

/** Se llama una vez desde Swift, antes de mostrar la UI. DataStore crea la carpeta si no existe. */
fun startApp(
    environment: String,
    versionName: String,
    buildNumber: String,
) = initKoin(
    config =
        AppConfig(
            environment = AppEnvironment.fromId(environment),
            versionName = versionName,
            buildNumber = buildNumber,
        ),
    filesDirectory =
        NSSearchPathForDirectoriesInDomains(NSApplicationSupportDirectory, NSUserDomainMask, true).first() as String,
)
