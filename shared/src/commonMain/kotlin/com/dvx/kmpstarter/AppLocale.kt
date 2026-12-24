package com.dvx.kmpstarter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.key

/** Aplica [tag] como idioma de la app; null usa el idioma del sistema. */
@Composable
internal expect fun provideAppLocale(tag: String?): ProvidedValue<*>

@Composable
internal fun AppLocale(
    tag: String?,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(provideAppLocale(tag)) {
        // Los textos no se vuelven a leer solos al cambiar el idioma.
        key(tag) { content() }
    }
}
