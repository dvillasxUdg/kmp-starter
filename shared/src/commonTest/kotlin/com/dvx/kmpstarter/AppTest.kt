package com.dvx.kmpstarter

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import com.dvx.kmpstarter.books.BooksApi
import com.dvx.kmpstarter.books.FakeBooksApi
import com.dvx.kmpstarter.books.book
import com.dvx.kmpstarter.books.local.AppDatabase
import com.dvx.kmpstarter.di.appModule
import com.dvx.kmpstarter.network.ApiError
import com.dvx.kmpstarter.settings.AppLanguage
import com.dvx.kmpstarter.settings.Settings
import com.dvx.kmpstarter.settings.SettingsRepository
import com.dvx.kmpstarter.settings.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.koin.mp.KoinPlatform.getKoin
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class AppTest : UiTest() {
    private val repository = FakeSettingsRepository(Settings(language = AppLanguage.English))
    private val books = FakeBooksApi(pages = listOf(listOf(book("OL1W", title = "Don Quijote"))))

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
            onNodeWithText("Libros").assertIsDisplayed()
        }

    @Test
    fun savesTheSelectedTheme() =
        runApp {
            onNodeWithContentDescription("Settings").performClick()
            onNodeWithText("Dark").performClick()
            onNodeWithText("Dark").assertIsSelected()
            assertEquals(ThemeMode.Dark, repository.settings.value.theme)
        }

    @Test
    fun opensABookAndKeepsTheSearchOnReturn() =
        runApp {
            searchFor("quijote")
            onNodeWithText("Don Quijote").performClick()
            waitUntilExactlyOneExists(hasText("Descripción de Don Quijote"), TIMEOUT_MS)

            onNodeWithContentDescription("Back").performClick()
            waitUntilExactlyOneExists(hasText("Don Quijote"))
        }

    @Test
    fun recoversFromAConnectionError() {
        books.error = ApiError.Connection
        runApp {
            onNode(hasSetTextAction()).performTextInput("quijote")
            waitUntilExactlyOneExists(hasText("Try again"), TIMEOUT_MS)

            books.error = null
            onNodeWithText("Try again").performClick()
            waitUntilExactlyOneExists(hasText("Don Quijote"), TIMEOUT_MS)
        }
    }

    @Test
    fun savesFavoritesAndNotesInAirplaneMode() =
        runApp {
            searchFor("quijote")
            books.error = ApiError.Connection

            // La descripción falta, pero el libro ya está guardado y se puede usar.
            onNodeWithText("Don Quijote").performClick()
            waitUntilExactlyOneExists(hasContentDescription("Add to favorites"), TIMEOUT_MS)
            onNodeWithContentDescription("Add to favorites").performClick()
            waitUntilExactlyOneExists(hasContentDescription("Remove from favorites"), TIMEOUT_MS)
            onNode(hasSetTextAction()).performTextInput("Leer en enero")

            onNodeWithContentDescription("Back").performClick()
            waitUntilExactlyOneExists(hasContentDescription("Clear search"), TIMEOUT_MS)
            onNodeWithContentDescription("Clear search").performClick()
            waitUntilExactlyOneExists(hasText("Your library"), TIMEOUT_MS)

            onNodeWithText("Don Quijote").performClick()
            waitUntilExactlyOneExists(hasText("Leer en enero"), TIMEOUT_MS)
        }

    private fun ComposeUiTest.searchFor(text: String) {
        onNode(hasSetTextAction()).performTextInput(text)
        waitUntilExactlyOneExists(hasText("Don Quijote"), TIMEOUT_MS)
    }

    private fun runApp(block: suspend ComposeUiTest.() -> Unit) =
        runComposeUiTest {
            startKoin {
                modules(
                    appModule,
                    module {
                        single { AppConfig(AppEnvironment.Dev, "1.0.0", "1") }
                        single<SettingsRepository> { repository }
                        single<BooksApi> { books }
                        single { createTestDatabase(Dispatchers.Default) }
                    },
                )
            }
            setContent { App() }
            waitForIdle()
            block()
            getKoin().get<AppDatabase>().close()
        }

    private companion object {
        const val TIMEOUT_MS = 5_000L
    }
}

private class FakeSettingsRepository(
    initial: Settings,
) : SettingsRepository {
    override val settings = MutableStateFlow(initial)

    override suspend fun setTheme(theme: ThemeMode) = settings.update { it.copy(theme = theme) }

    override suspend fun setLanguage(language: AppLanguage) = settings.update { it.copy(language = language) }
}
