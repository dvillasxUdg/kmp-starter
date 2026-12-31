package com.dvx.kmpstarter.books

import com.dvx.kmpstarter.network.ApiResult

data class BookPage(
    val books: List<Book>,
    val hasMore: Boolean,
)

data class RemoteBookDetails(
    val book: Book,
    val description: String?,
)

interface BooksApi {
    /** [page] empieza en 1. */
    suspend fun search(
        query: String,
        page: Int,
    ): ApiResult<BookPage>

    suspend fun details(id: String): ApiResult<RemoteBookDetails>
}
