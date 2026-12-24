package com.dvx.kmpstarter.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dvx.kmpstarter.designsystem.AppIconButton
import com.dvx.kmpstarter.designsystem.AppIcons
import com.dvx.kmpstarter.designsystem.AppScaffold
import com.dvx.kmpstarter.designsystem.InfoRow
import com.dvx.kmpstarter.designsystem.OptionRow
import com.dvx.kmpstarter.designsystem.SectionTitle
import com.dvx.kmpstarter.shared.resources.Res
import com.dvx.kmpstarter.shared.resources.action_back
import com.dvx.kmpstarter.shared.resources.option_system
import com.dvx.kmpstarter.shared.resources.settings_about
import com.dvx.kmpstarter.shared.resources.settings_language
import com.dvx.kmpstarter.shared.resources.settings_theme
import com.dvx.kmpstarter.shared.resources.settings_title
import com.dvx.kmpstarter.shared.resources.settings_version
import com.dvx.kmpstarter.shared.resources.theme_dark
import com.dvx.kmpstarter.shared.resources.theme_light
import org.jetbrains.compose.resources.stringResource

@Composable
fun SettingsScreen(
    settings: Settings,
    version: String,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onBack: () -> Unit,
) {
    AppScaffold(
        title = stringResource(Res.string.settings_title),
        navigationIcon = {
            AppIconButton(
                icon = AppIcons.back,
                contentDescription = stringResource(Res.string.action_back),
                onClick = onBack,
            )
        },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(padding),
        ) {
            SectionTitle(stringResource(Res.string.settings_theme))
            Column(modifier = Modifier.selectableGroup()) {
                ThemeMode.entries.forEach { theme ->
                    OptionRow(
                        text = theme.label(),
                        selected = theme == settings.theme,
                        onClick = { onThemeChange(theme) },
                    )
                }
            }
            SectionTitle(stringResource(Res.string.settings_language))
            Column(modifier = Modifier.selectableGroup()) {
                AppLanguage.entries.forEach { language ->
                    OptionRow(
                        text = language.nativeName ?: stringResource(Res.string.option_system),
                        selected = language == settings.language,
                        onClick = { onLanguageChange(language) },
                    )
                }
            }
            SectionTitle(stringResource(Res.string.settings_about))
            InfoRow(label = stringResource(Res.string.settings_version), value = version)
        }
    }
}

@Composable
private fun ThemeMode.label(): String =
    stringResource(
        when (this) {
            ThemeMode.System -> Res.string.option_system
            ThemeMode.Light -> Res.string.theme_light
            ThemeMode.Dark -> Res.string.theme_dark
        },
    )
