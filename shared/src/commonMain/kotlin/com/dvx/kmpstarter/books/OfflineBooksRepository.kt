package com.dvx.kmpstarter.books

import com.dvx.kmpstarter.books.local.BookDetailsRow
import com.dvx.kmpstarter.books.local.BookEntity
import com.dvx.kmpstarter.books.local.BooksDao
import com.dvx.kmpstarter.books.local.DescriptionEntity
import com.dvx.kmpstarter.books.local.SearchEntity
import com.dvx.kmpstarter.network.ApiError
import com.dvx.kmpstarter.network.ApiResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlin.time.Clock

class OfflineBooksRepository(
    private val api: BooksApi,
    private val dao: BooksDao,
    private val clock: Clock = Clock.System,
) : BooksRepository {
    /** Aplica los cambios del usuario en el orden en que se hicieron. */
    private val libraryMutex = Mutex()

    override fun observeSearch(query: String): Flow<SearchResults?> {
        val key = query.toKey()
        // Guardar una página siempre modifica la búsqueda, así que basta con observarla.
        return dao
            .observeSearch(key)
            .map { search ->
                search?.let {
                    val books = dao.getSearchBooks(key).map { book -> book.toBook() }
                    SearchResults(books, it.lastPage, it.hasMore)
                }
            }.distinctUntilChanged()
    }

    override suspend fun refreshSearch(query: String): ApiError? = fetchPage(query.toKey(), page = 1)

    override suspend fun loadNextPage(query: String): ApiError? {
        val key = query.toKey()
        val search = dao.getSearch(key)
        return if (search?.hasMore == true) fetchPage(key, search.lastPage + 1) else null
    }

    private suspend fun fetchPage(
        key: String,
        page: Int,
    ): ApiError? =
        api.search(key, page).save { result ->
            dao.savePage(
                search =
                    SearchEntity(
                        query = key,
                        lastPage = page,
                        hasMore = result.hasMore,
                        updatedAt = now(),
                    ),
                books = result.books.distinctBy { it.id }.map { it.toEntity() },
            )
        }

    override fun observeBook(id: String): Flow<BookDetails?> =
        dao.observeBook(id).map { it?.toDetails() }.distinctUntilChanged()

    override suspend fun refreshBook(id: String): ApiError? =
        api.details(id).save { result ->
            // Usa el ID solicitado: la API puede responder con el de otra obra si se fusionaron.
            dao.saveDetails(result.book.copy(id = id).toEntity(), DescriptionEntity(id, result.description))
        }

    override fun observeLibrary(): Flow<List<Book>> =
        dao.observeLibrary().map { books -> books.map { it.toBook() } }.distinctUntilChanged()

    override suspend fun setFavorite(
        id: String,
        isFavorite: Boolean,
    ) = libraryMutex.withLock { dao.updateLibrary(id, now()) { it.copy(isFavorite = isFavorite) } }

    override suspend fun setNote(
        id: String,
        note: String,
    ) = libraryMutex.withLock { dao.updateLibrary(id, now()) { it.copy(note = note) } }

    private fun now(): Long = clock.now().toEpochMilliseconds()
}

private suspend fun <T> ApiResult<T>.save(block: suspend (T) -> Unit): ApiError? =
    when (this) {
        is ApiResult.Failure -> {
            error
        }

        is ApiResult.Success -> {
            block(value)
            null
        }
    }

private fun String.toKey(): String = trim().lowercase()

private fun Book.toEntity() = BookEntity(id, title, Json.encodeToString(authors), firstPublishYear, coverId)

private fun BookEntity.toBook() = Book(id, title, Json.decodeFromString(authors), firstPublishYear, coverId)

private fun BookDetailsRow.toDetails() =
    BookDetails(
        book = book.toBook(),
        description = if (hasDescription) BookDescription(description) else null,
        isFavorite = isFavorite,
        note = note,
    )
