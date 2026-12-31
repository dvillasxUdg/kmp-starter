package com.dvx.kmpstarter.di

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.dvx.kmpstarter.AppConfig
import com.dvx.kmpstarter.books.BookDetailsViewModel
import com.dvx.kmpstarter.books.BooksApi
import com.dvx.kmpstarter.books.BooksRepository
import com.dvx.kmpstarter.books.OPEN_LIBRARY_URL
import com.dvx.kmpstarter.books.OfflineBooksRepository
import com.dvx.kmpstarter.books.OpenLibraryApi
import com.dvx.kmpstarter.books.SearchViewModel
import com.dvx.kmpstarter.books.local.AppDatabase
import com.dvx.kmpstarter.network.createHttpClient
import com.dvx.kmpstarter.settings.DataStoreSettingsRepository
import com.dvx.kmpstarter.settings.SettingsRepository
import com.dvx.kmpstarter.settings.SettingsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import okio.Path.Companion.toPath
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

private const val SETTINGS_FILE = "settings.preferences_pb"

/** [filesDirectory] es la carpeta privada de la app; [database] abre el archivo de cada plataforma. */
internal fun initKoin(
    config: AppConfig,
    filesDirectory: String,
    database: () -> RoomDatabase.Builder<AppDatabase>,
) {
    startKoin {
        modules(
            appModule,
            module {
                single { config }
                single<SettingsRepository> {
                    DataStoreSettingsRepository(
                        PreferenceDataStoreFactory.createWithPath { "$filesDirectory/$SETTINGS_FILE".toPath() },
                    )
                }
                single<BooksApi> {
                    OpenLibraryApi(
                        createHttpClient(
                            baseUrl = OPEN_LIBRARY_URL,
                            userAgent = "KmpStarter/${config.versionName}",
                        ),
                    )
                }
                single {
                    // La misma versión de SQLite en todos los dispositivos.
                    database()
                        .setDriver(BundledSQLiteDriver())
                        .setQueryCoroutineContext(Dispatchers.IO)
                        .build()
                }
            },
        )
    }
}

/** Lo que no depende de la plataforma; las pruebas también lo usan. */
internal val appModule =
    module {
        single { CoroutineScope(SupervisorJob() + Dispatchers.Default) }
        single<BooksRepository> { OfflineBooksRepository(api = get(), dao = get<AppDatabase>().booksDao()) }
        viewModelOf(::SettingsViewModel)
        viewModelOf(::SearchViewModel)
        viewModel { (id: String) -> BookDetailsViewModel(id = id, repository = get(), appScope = get()) }
    }
