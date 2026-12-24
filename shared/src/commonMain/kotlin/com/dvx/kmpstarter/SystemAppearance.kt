package com.dvx.kmpstarter

import androidx.compose.runtime.Composable
import com.dvx.kmpstarter.settings.ThemeMode

/** Ajusta las barras del sistema para que sus iconos se lean con el tema elegido. */
@Composable
internal expect fun SystemAppearance(
    theme: ThemeMode,
    darkTheme: Boolean,
)
