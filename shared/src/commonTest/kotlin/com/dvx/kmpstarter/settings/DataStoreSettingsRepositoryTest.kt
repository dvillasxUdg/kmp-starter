package com.dvx.kmpstarter.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okio.FileSystem
import okio.SYSTEM
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DataStoreSettingsRepositoryTest {
    private val file =
        FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "settings-${Random.nextLong().toULong()}.preferences_pb"

    @AfterTest
    fun deleteFile() = FileSystem.SYSTEM.delete(file, mustExist = false)

    @Test
    fun startsFollowingTheSystem() =
        runTest {
            withRepository { assertEquals(Settings(), settings.first()) }
        }

    @Test
    fun keepsChoicesAfterRestart() =
        runTest {
            withRepository {
                setTheme(ThemeMode.Dark)
                setLanguage(AppLanguage.Spanish)
            }
            withRepository {
                assertEquals(Settings(ThemeMode.Dark, AppLanguage.Spanish), settings.first())
            }
        }

    /** Cierra el archivo al terminar, como si la app se hubiera cerrado. */
    private suspend fun withRepository(block: suspend SettingsRepository.() -> Unit) {
        val job = Job()
        val dataStore =
            PreferenceDataStoreFactory.createWithPath(scope = CoroutineScope(Dispatchers.IO + job)) { file }
        DataStoreSettingsRepository(dataStore).block()
        job.cancelAndJoin()
    }
}
