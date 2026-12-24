package com.dvx.kmpstarter.books

data class Book(
    val id: String,
    val title: String,
    val authors: List<String>,
    val firstPublishYear: Int?,
    val coverId: Long?,
)

data class BookPage(
    val books: List<Book>,
    val hasMore: Boolean,
)

data class BookDetails(
    val book: Book,
    val description: String?,
)
