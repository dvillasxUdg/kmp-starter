package com.dvx.kmpstarter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import platform.Foundation.NSUserDefaults

private const val LANGUAGES_KEY = "AppleLanguages"
private val LocalLanguageTag = staticCompositionLocalOf<String?> { null }

@Composable
internal actual fun provideAppLocale(tag: String?): ProvidedValue<*> {
    val defaults = NSUserDefaults.standardUserDefaults
    if (tag == null) {
        defaults.removeObjectForKey(LANGUAGES_KEY)
    } else {
        defaults.setObject(listOf(tag), LANGUAGES_KEY)
    }
    return LocalLanguageTag provides tag
}
