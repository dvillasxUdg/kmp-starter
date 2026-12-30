package com.dvx.kmpstarter.books

import com.dvx.kmpstarter.UiTest
import com.dvx.kmpstarter.createTestDatabase
import com.dvx.kmpstarter.network.ApiError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlin.time.Instant

class OfflineBooksRepositoryTest : UiTest() {
    private val api = FakeBooksApi(pages = listOf(listOf(book("1"), book("2")), listOf(book("2"), book("3"))))
    private val database by lazy { createTestDatabase(Dispatchers.Default) }
    private val repository by lazy { OfflineBooksRepository(api, database.booksDao(), TickingClock()) }

    @AfterTest
    fun close() = database.close()

    @Test
    fun searchIsSavedAndReadWithoutConnection() =
        runTest {
            assertNull(repository.observeSearch("quijote").first())
            assertNull(repository.refreshSearch(" Quijote "))

            api.error = ApiError.Connection
            assertEquals(ApiError.Connection, repository.refreshSearch("quijote"))
            assertEquals(listOf("1", "2"), searchIds("QUIJOTE"))
        }

    @Test
    fun nextPageIsAppendedInOrderAndRefreshStartsOver() =
        runTest {
            repository.refreshSearch("quijote")
            repository.loadNextPage("quijote")
            assertEquals(listOf("1", "2", "3"), searchIds("quijote"))

            // Ya no hay más páginas: no consulta la red.
            repository.loadNextPage("quijote")
            assertEquals(2, api.searches.size)

            repository.refreshSearch("quijote")
            assertEquals(listOf("1", "2"), searchIds("quijote"))
        }

    @Test
    fun searchingAgainKeepsTheDescription() =
        runTest {
            repository.refreshSearch("quijote")
            assertNull(details("1").description)

            repository.refreshBook("1")
            repository.refreshSearch("quijote")
            assertEquals("Descripción de Libro 1", details("1").description?.text)
        }

    @Test
    fun favoritesAndNotesWorkWithoutConnection() =
        runTest {
            repository.refreshSearch("quijote")
            api.error = ApiError.Connection

            repository.setFavorite("1", true)
            repository.setNote("1", "Leer en enero")
            repository.setNote("2", "Prestado")
            assertEquals(listOf("2", "1"), libraryIds())
            assertEquals(true to "Leer en enero", details("1").let { it.isFavorite to it.note })

            // Quitar el favorito conserva la nota; sin ambos, sale de la biblioteca.
            repository.setFavorite("1", false)
            assertEquals("Leer en enero", details("1").note)
            repository.setNote("1", " ")
            assertEquals(listOf("2"), libraryIds())
        }

    @Test
    fun cleaningOldSearchesKeepsTheLibrary() =
        runTest {
            repository.refreshSearch("quijote")
            repository.setFavorite("1", true)

            api.pages = listOf(listOf(book("9")))
            repeat(20) { repository.refreshSearch("búsqueda $it") }

            assertNull(repository.observeSearch("quijote").first())
            assertNull(repository.observeBook("2").first())
            assertEquals(listOf("1"), libraryIds())
        }

    private suspend fun searchIds(query: String) =
        assertNotNull(repository.observeSearch(query).first()).books.map { it.id }

    private suspend fun libraryIds() = repository.observeLibrary().first().map { it.id }

    private suspend fun details(id: String) = assertNotNull(repository.observeBook(id).first())
}

/** Avanza en cada lectura para que el orden por fecha sea predecible. */
private class TickingClock : Clock {
    private var millis = 0L

    override fun now(): Instant = Instant.fromEpochMilliseconds(++millis)
}
