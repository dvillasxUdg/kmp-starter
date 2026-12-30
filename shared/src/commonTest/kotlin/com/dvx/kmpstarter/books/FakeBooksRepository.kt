package com.dvx.kmpstarter.books

import com.dvx.kmpstarter.network.ApiError
import com.dvx.kmpstarter.network.ApiResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Guarda en memoria para probar los ViewModel con tiempo simulado. */
class FakeBooksRepository(
    private val api: FakeBooksApi,
) : BooksRepository {
    val saved = MutableStateFlow<Map<String, SearchResults>>(emptyMap())

    override fun observeSearch(query: String): Flow<SearchResults?> = saved.map { it[query] }

    override suspend fun refreshSearch(query: String): ApiError? = fetch(query, page = 1, previous = emptyList())

    override suspend fun loadNextPage(query: String): ApiError? {
        val current = saved.value.getValue(query)
        return fetch(query, current.page + 1, current.books)
    }

    private suspend fun fetch(
        query: String,
        page: Int,
        previous: List<Book>,
    ): ApiError? =
        when (val result = api.search(query, page)) {
            is ApiResult.Failure -> {
                result.error
            }

            is ApiResult.Success -> {
                saved.update {
                    it + (
                        query to
                            SearchResults(
                                previous + result.value.books,
                                page,
                                result.value.hasMore,
                            )
                    )
                }
                null
            }
        }

    override fun observeBook(id: String): Flow<BookDetails?> = flowOf(null)

    override suspend fun refreshBook(id: String): ApiError? = null

    override fun observeLibrary(): Flow<List<Book>> = flowOf(emptyList())

    override suspend fun setFavorite(
        id: String,
        isFavorite: Boolean,
    ) = Unit

    override suspend fun setNote(
        id: String,
        note: String,
    ) = Unit
}
