package com.dvx.kmpstarter.books

data class Book(
    val id: String,
    val title: String,
    val authors: List<String>,
    val firstPublishYear: Int?,
    val coverId: Long?,
)

data class BookDetails(
    val book: Book,
    val description: BookDescription?,
    val isFavorite: Boolean,
    val note: String,
)

/** Existe solo si ya se consultó el detalle; [text] es null cuando el libro no tiene descripción. */
data class BookDescription(
    val text: String?,
)

data class SearchResults(
    val books: List<Book>,
    val page: Int,
    val hasMore: Boolean,
)
