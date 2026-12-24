package com.dvx.kmpstarter

enum class AppEnvironment {
    Dev,
    Prod,
    ;

    companion object {
        /** Falla al arrancar si la configuración nativa trae un valor desconocido. */
        fun fromId(id: String): AppEnvironment =
            requireNotNull(entries.find { it.name.equals(id, ignoreCase = true) }) { "Entorno desconocido: '$id'" }
    }
}

data class AppConfig(
    val environment: AppEnvironment,
    val versionName: String,
    val buildNumber: String,
) {
    val displayVersion: String =
        buildString {
            append("$versionName ($buildNumber)")
            if (environment != AppEnvironment.Prod) append(" · ${environment.name.lowercase()}")
        }
}
