package com.dvx.kmpstarter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.uikit.LocalUIViewController
import com.dvx.kmpstarter.settings.ThemeMode
import platform.UIKit.UIUserInterfaceStyle

@Composable
internal actual fun SystemAppearance(
    theme: ThemeMode,
    darkTheme: Boolean,
) {
    val controller = LocalUIViewController.current
    LaunchedEffect(controller, theme) {
        controller.overrideUserInterfaceStyle =
            when (theme) {
                ThemeMode.System -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
                ThemeMode.Light -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
                ThemeMode.Dark -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
            }
    }
}
