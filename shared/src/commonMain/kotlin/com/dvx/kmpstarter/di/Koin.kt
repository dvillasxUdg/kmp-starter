package com.dvx.kmpstarter.di

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.dvx.kmpstarter.AppConfig
import com.dvx.kmpstarter.settings.DataStoreSettingsRepository
import com.dvx.kmpstarter.settings.SettingsRepository
import com.dvx.kmpstarter.settings.SettingsViewModel
import okio.Path.Companion.toPath
import org.koin.core.context.startKoin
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
                viewModelOf(::SettingsViewModel)
            },
        )
    }
}
