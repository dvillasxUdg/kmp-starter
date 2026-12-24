package com.dvx.kmpstarter

import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.ui.platform.LocalConfiguration
import java.util.Locale

@Composable
internal actual fun provideAppLocale(tag: String?): ProvidedValue<*> {
    val locale =
        tag?.let(Locale::forLanguageTag)
            ?: Resources
                .getSystem()
                .configuration.locales[0]
    Locale.setDefault(locale)
    val configuration = Configuration(LocalConfiguration.current).apply { setLocale(locale) }
    return LocalConfiguration provides configuration
}
