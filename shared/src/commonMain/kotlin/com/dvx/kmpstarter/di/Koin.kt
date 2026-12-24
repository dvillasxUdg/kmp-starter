package com.dvx.kmpstarter.di

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.dvx.kmpstarter.AppConfig
import com.dvx.kmpstarter.books.BookDetailsViewModel
import com.dvx.kmpstarter.books.BooksRepository
import com.dvx.kmpstarter.books.OPEN_LIBRARY_URL
import com.dvx.kmpstarter.books.OpenLibraryRepository
import com.dvx.kmpstarter.books.SearchViewModel
import com.dvx.kmpstarter.network.createHttpClient
import com.dvx.kmpstarter.settings.DataStoreSettingsRepository
import com.dvx.kmpstarter.settings.SettingsRepository
import com.dvx.kmpstarter.settings.SettingsViewModel
import okio.Path.Companion.toPath
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

private const val SETTINGS_FILE = "settings.preferences_pb"

/** [filesDirectory] es la carpeta privada de la app en cada plataforma. */
internal fun initKoin(
    config: AppConfig,
    filesDirectory: String,
) {
    startKoin {
        modules(
            module {
                single { config }
                single<SettingsRepository> {
                    DataStoreSettingsRepository(
                        PreferenceDataStoreFactory.createWithPath { "$filesDirectory/$SETTINGS_FILE".toPath() },
                    )
                }
                single<BooksRepository> {
                    OpenLibraryRepository(
                        createHttpClient(
                            baseUrl = OPEN_LIBRARY_URL,
                            userAgent = "KmpStarter/${config.versionName}",
                        ),
                    )
                }
                viewModelOf(::SettingsViewModel)
                viewModelOf(::SearchViewModel)
                viewModel { (id: String) -> BookDetailsViewModel(id, get()) }
            },
        )
    }
}
