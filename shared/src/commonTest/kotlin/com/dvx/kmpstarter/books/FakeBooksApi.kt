package com.dvx.kmpstarter.books

import com.dvx.kmpstarter.network.ApiError
import com.dvx.kmpstarter.network.ApiResult

/** Devuelve [pages] por número de página, empezando en 1; [error] simula fallos como el modo avión. */
class FakeBooksApi(
    var pages: List<List<Book>> = emptyList(),
    var error: ApiError? = null,
) : BooksApi {
    val searches = mutableListOf<Pair<String, Int>>()

    override suspend fun search(
        query: String,
        page: Int,
    ): ApiResult<BookPage> {
        searches += query to page
        error?.let { return ApiResult.Failure(it) }
        return ApiResult.Success(BookPage(pages.getOrElse(page - 1) { emptyList() }, hasMore = page < pages.size))
    }

    override suspend fun details(id: String): ApiResult<RemoteBookDetails> {
        error?.let { return ApiResult.Failure(it) }
        val book = pages.flatten().find { it.id == id } ?: return ApiResult.Failure(ApiError.NotFound)
        return ApiResult.Success(RemoteBookDetails(book, description = "Descripción de ${book.title}"))
    }
}

fun book(
    id: String,
    title: String = "Libro $id",
) = Book(id = id, title = title, authors = listOf("Autor"), firstPublishYear = 1999, coverId = null)
