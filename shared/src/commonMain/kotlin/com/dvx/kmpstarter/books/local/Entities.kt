package com.dvx.kmpstarter.books.local

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/** Copia local de los datos públicos de un libro. */
@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    /** Lista JSON de nombres. */
    val authors: String,
    val firstPublishYear: Int?,
    val coverId: Long?,
)

/** Va aparte de `books` para que una búsqueda no borre la descripción ya descargada. */
@Entity(
    tableName = "book_descriptions",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class DescriptionEntity(
    @PrimaryKey val bookId: String,
    val text: String?,
)

@Entity(tableName = "searches")
data class SearchEntity(
    @PrimaryKey val query: String,
    val lastPage: Int,
    val hasMore: Boolean,
    val updatedAt: Long,
)

@Entity(
    tableName = "search_results",
    primaryKeys = ["query", "bookId"],
    foreignKeys = [
        ForeignKey(
            entity = SearchEntity::class,
            parentColumns = ["query"],
            childColumns = ["query"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("bookId")],
)
data class SearchResultEntity(
    val query: String,
    val bookId: String,
    val position: Int,
)

/** Datos del usuario: no se pueden volver a descargar, así que nunca se borran al limpiar la caché. */
@Entity(tableName = "library")
data class LibraryEntity(
    @PrimaryKey val bookId: String,
    val isFavorite: Boolean,
    val note: String,
    val updatedAt: Long,
)

data class BookDetailsRow(
    @Embedded val book: BookEntity,
    val hasDescription: Boolean,
    val description: String?,
    val isFavorite: Boolean,
    val note: String,
)
