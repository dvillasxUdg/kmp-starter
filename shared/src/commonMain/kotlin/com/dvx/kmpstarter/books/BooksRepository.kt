package com.dvx.kmpstarter.books

import com.dvx.kmpstarter.network.ApiError
import kotlinx.coroutines.flow.Flow

/**
 * La lectura siempre sale de la base local, así que funciona sin conexión.
 * Las funciones que consultan la red devuelven el error, o null si todo salió bien.
 */
interface BooksRepository {
    /** Emite null si la búsqueda nunca se ha guardado. */
    fun observeSearch(query: String): Flow<SearchResults?>

    suspend fun refreshSearch(query: String): ApiError?

    suspend fun loadNextPage(query: String): ApiError?

    /** Emite null si el libro no está guardado. */
    fun observeBook(id: String): Flow<BookDetails?>

    suspend fun refreshBook(id: String): ApiError?

    /** Libros favoritos o con notas, del más reciente al más antiguo. */
    fun observeLibrary(): Flow<List<Book>>

    suspend fun setFavorite(
        id: String,
        isFavorite: Boolean,
    )

    suspend fun setNote(
        id: String,
        note: String,
    )
}
