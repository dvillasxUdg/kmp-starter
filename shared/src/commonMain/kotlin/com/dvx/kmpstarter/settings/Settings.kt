package com.dvx.kmpstarter.settings

enum class ThemeMode {
    System,
    Light,
    Dark,
}

/** [tag] es null cuando se sigue el idioma del sistema. */
enum class AppLanguage(
    val tag: String?,
    val nativeName: String?,
) {
    System(tag = null, nativeName = null),
    English(tag = "en", nativeName = "English"),
    Spanish(tag = "es", nativeName = "Español"),
}

data class Settings(
    val theme: ThemeMode = ThemeMode.System,
    val language: AppLanguage = AppLanguage.System,
)
