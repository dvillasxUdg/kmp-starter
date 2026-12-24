package com.dvx.kmpstarter

import androidx.compose.ui.window.ComposeUIViewController
import com.dvx.kmpstarter.settings.ThemeMode
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIViewController

@Suppress("ktlint:standard:function-naming")
fun MainViewController(): UIViewController {
    lateinit var controller: UIViewController
    controller =
        ComposeUIViewController {
            App(onThemeChange = { theme, _ -> controller.overrideUserInterfaceStyle = theme.toInterfaceStyle() })
        }
    return controller
}

private fun ThemeMode.toInterfaceStyle(): UIUserInterfaceStyle =
    when (this) {
        ThemeMode.System -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
        ThemeMode.Light -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
        ThemeMode.Dark -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
    }
