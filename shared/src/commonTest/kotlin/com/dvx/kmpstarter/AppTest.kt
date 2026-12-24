package com.dvx.kmpstarter

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.dvx.kmpstarter.settings.AppLanguage
import com.dvx.kmpstarter.settings.Settings
import com.dvx.kmpstarter.settings.SettingsRepository
import com.dvx.kmpstarter.settings.SettingsViewModel
import com.dvx.kmpstarter.settings.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class AppTest : UiTest() {
    private val repository = FakeSettingsRepository(Settings(language = AppLanguage.English))

    @AfterTest
    fun stop() = stopKoin()

    @Test
    fun changesLanguageWithoutLeavingSettings() =
        runApp {
            onNodeWithContentDescription("Settings").performClick()
            onNodeWithText("Theme").assertIsDisplayed()

            onNodeWithText("Español").performClick()
            onNodeWithText("Tema").assertIsDisplayed()
            onNodeWithText("Español").assertIsSelected()

            onNodeWithContentDescription("Volver").performClick()
            onNodeWithText("¡Hola!").assertIsDisplayed()
        }

    @Test
    fun savesTheSelectedTheme() =
        runApp {
            onNodeWithContentDescription("Settings").performClick()
            onNodeWithText("Dark").performClick()
            onNodeWithText("Dark").assertIsSelected()
            assertEquals(ThemeMode.Dark, repository.settings.value.theme)
        }

    private fun runApp(block: suspend ComposeUiTest.() -> Unit) =
        runComposeUiTest {
            startKoin {
                modules(
                    module {
                        single { AppConfig(AppEnvironment.Dev, "1.0.0", "1") }
                        single<SettingsRepository> { repository }
                        viewModelOf(::SettingsViewModel)
                    },
                )
            }
            setContent { App() }
            waitForIdle()
            block()
        }
}

private class FakeSettingsRepository(
    initial: Settings,
) : SettingsRepository {
    override val settings = MutableStateFlow(initial)

    override suspend fun setTheme(theme: ThemeMode) = settings.update { it.copy(theme = theme) }

    override suspend fun setLanguage(language: AppLanguage) = settings.update { it.copy(language = language) }
}
