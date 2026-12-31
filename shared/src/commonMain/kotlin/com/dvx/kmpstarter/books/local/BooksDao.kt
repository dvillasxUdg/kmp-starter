package com.dvx.kmpstarter.books.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

private const val SAVED_SEARCHES = 20

@Dao
interface BooksDao {
    @Query("SELECT * FROM searches WHERE `query` = :query")
    fun observeSearch(query: String): Flow<SearchEntity?>

    @Query("SELECT * FROM searches WHERE `query` = :query")
    suspend fun getSearch(query: String): SearchEntity?

    @Query(
        """
        SELECT books.* FROM search_results
        JOIN books ON books.id = search_results.bookId
        WHERE search_results.`query` = :query
        ORDER BY search_results.position
        """,
    )
    suspend fun getSearchBooks(query: String): List<BookEntity>

    @Query(
        """
        SELECT books.*,
            book_descriptions.bookId IS NOT NULL AS hasDescription,
            book_descriptions.text AS description,
            COALESCE(library.isFavorite, 0) AS isFavorite,
            COALESCE(library.note, '') AS note
        FROM books
        LEFT JOIN book_descriptions ON book_descriptions.bookId = books.id
        LEFT JOIN library ON library.bookId = books.id
        WHERE books.id = :id
        """,
    )
    fun observeBook(id: String): Flow<BookDetailsRow?>

    @Query(
        """
        SELECT books.* FROM library
        JOIN books ON books.id = library.bookId
        ORDER BY library.updatedAt DESC
        """,
    )
    fun observeLibrary(): Flow<List<BookEntity>>

    @Query("SELECT * FROM library WHERE bookId = :id")
    suspend fun getLibraryEntry(id: String): LibraryEntity?

    @Upsert
    suspend fun upsertBooks(books: List<BookEntity>)

    @Upsert
    suspend fun upsertDescription(description: DescriptionEntity)

    @Upsert
    suspend fun upsertSearch(search: SearchEntity)

    /** Conserva la primera posición si la API repite un libro entre páginas. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertResults(results: List<SearchResultEntity>)

    @Upsert
    suspend fun upsertLibraryEntry(entry: LibraryEntity)

    @Query("DELETE FROM library WHERE bookId = :id")
    suspend fun deleteLibraryEntry(id: String)

    @Query("DELETE FROM search_results WHERE `query` = :query")
    suspend fun deleteResults(query: String)

    @Query("SELECT COALESCE(MAX(position), -1) FROM search_results WHERE `query` = :query")
    suspend fun lastPosition(query: String): Int

    @Query(
        """
        DELETE FROM searches WHERE `query` NOT IN
            (SELECT `query` FROM searches ORDER BY updatedAt DESC LIMIT $SAVED_SEARCHES)
        """,
    )
    suspend fun deleteOldSearches()

    @Query(
        """
        DELETE FROM books
        WHERE id NOT IN (SELECT bookId FROM search_results) AND id NOT IN (SELECT bookId FROM library)
        """,
    )
    suspend fun deleteUnusedBooks()

    /** Guarda una página; la primera reemplaza lo anterior y limpia la caché vieja. */
    @Transaction
    suspend fun savePage(
        search: SearchEntity,
        books: List<BookEntity>,
    ) {
        upsertBooks(books)
        upsertSearch(search)
        val isFirstPage = search.lastPage == 1
        if (isFirstPage) deleteResults(search.query)
        val start = lastPosition(search.query) + 1
        insertResults(books.mapIndexed { index, book -> SearchResultEntity(search.query, book.id, start + index) })
        if (isFirstPage) {
            deleteOldSearches()
            deleteUnusedBooks()
        }
    }

    @Transaction
    suspend fun saveDetails(
        book: BookEntity,
        description: DescriptionEntity,
    ) {
        upsertBooks(listOf(book))
        upsertDescription(description)
    }

    @Transaction
    suspend fun updateLibrary(
        id: String,
        updatedAt: Long,
        change: (LibraryEntity) -> LibraryEntity,
    ) {
        val current = getLibraryEntry(id) ?: LibraryEntity(id, isFavorite = false, note = "", updatedAt = updatedAt)
        val updated = change(current).copy(updatedAt = updatedAt)
        if (updated.isFavorite || updated.note.isNotBlank()) upsertLibraryEntry(updated) else deleteLibraryEntry(id)
    }
}
