package com.dvx.kmpstarter.books

import com.dvx.kmpstarter.network.ApiResult

interface BooksRepository {
    /** [page] empieza en 1. */
    suspend fun search(
        query: String,
        page: Int,
    ): ApiResult<BookPage>

    suspend fun details(id: String): ApiResult<BookDetails>
}
