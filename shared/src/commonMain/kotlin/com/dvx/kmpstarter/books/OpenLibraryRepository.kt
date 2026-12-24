package com.dvx.kmpstarter.books

import com.dvx.kmpstarter.network.ApiResult
import com.dvx.kmpstarter.network.apiCall
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

const val OPEN_LIBRARY_URL = "https://openlibrary.org/"

private const val PAGE_SIZE = 20
private const val WORK_PREFIX = "/works/"
private const val BOOK_FIELDS = "key,title,author_name,first_publish_year,cover_i"

class OpenLibraryRepository(
    private val client: HttpClient,
) : BooksRepository {
    override suspend fun search(
        query: String,
        page: Int,
    ): ApiResult<BookPage> =
        apiCall {
            val response = fetchBooks(query, page, PAGE_SIZE)
            BookPage(
                books = response.docs.map { it.toBook() },
                hasMore = response.docs.isNotEmpty() && page * PAGE_SIZE < response.numFound,
            )
        }

    override suspend fun details(id: String): ApiResult<BookDetails> =
        apiCall {
            coroutineScope {
                // La obra trae la descripción, pero no los nombres de los autores.
                val work = async { client.get("works/$id.json").body<WorkDto>() }
                val summary = async { fetchBooks(query = "key:$WORK_PREFIX$id", page = 1, limit = 1) }
                val dto = work.await()
                val book =
                    summary
                        .await()
                        .docs
                        .firstOrNull()
                        ?.toBook()
                BookDetails(
                    book =
                        book ?: Book(
                            id = id,
                            title = dto.title,
                            authors = emptyList(),
                            firstPublishYear = null,
                            coverId = dto.covers.firstOrNull { it > 0 },
                        ),
                    description = dto.description?.asText(),
                )
            }
        }

    private suspend fun fetchBooks(
        query: String,
        page: Int,
        limit: Int,
    ): SearchDto =
        client
            .get("search.json") {
                parameter("q", query)
                parameter("page", page)
                parameter("limit", limit)
                parameter("fields", BOOK_FIELDS)
            }.body()
}

@Serializable
private data class SearchDto(
    val numFound: Int,
    val docs: List<BookDto>,
)

@Serializable
private data class BookDto(
    val key: String,
    val title: String,
    @SerialName("author_name") val authors: List<String> = emptyList(),
    @SerialName("first_publish_year") val firstPublishYear: Int? = null,
    @SerialName("cover_i") val coverId: Long? = null,
) {
    fun toBook() =
        Book(
            id = key.removePrefix(WORK_PREFIX),
            title = title,
            authors = authors,
            firstPublishYear = firstPublishYear,
            coverId = coverId?.takeIf { it > 0 },
        )
}

@Serializable
private data class WorkDto(
    val title: String,
    val description: JsonElement? = null,
    val covers: List<Long> = emptyList(),
)

/** Open Library envía la descripción como texto o como `{"type": ..., "value": ...}`. */
private fun JsonElement.asText(): String? {
    val primitive = if (this is JsonObject) get("value") else this
    return (primitive as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }
}
