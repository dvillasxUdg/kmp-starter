package com.dvx.kmpstarter.books

import com.dvx.kmpstarter.network.ApiError
import com.dvx.kmpstarter.network.ApiResult
import com.dvx.kmpstarter.network.createHttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class OpenLibraryRepositoryTest {
    @Test
    fun readsSearchResults() =
        runTest {
            val repository =
                repository { request ->
                    assertEquals("/search.json", request.url.encodedPath)
                    assertEquals("don quijote", request.url.parameters["q"])
                    assertEquals("2", request.url.parameters["page"])
                    json(
                        """{"numFound": 41, "extra": true, "docs": [
                            {"key": "/works/OL1W", "title": "Quijote", "author_name": ["Cervantes"],
                             "first_publish_year": 1605, "cover_i": 7},
                            {"key": "/works/OL2W", "title": "Sin datos"}]}""",
                    )
                }

            val expected =
                BookPage(
                    books =
                        listOf(
                            Book("OL1W", "Quijote", listOf("Cervantes"), firstPublishYear = 1605, coverId = 7),
                            Book("OL2W", "Sin datos", emptyList(), firstPublishYear = null, coverId = null),
                        ),
                    hasMore = true,
                )
            assertEquals(ApiResult.Success(expected), repository.search("don quijote", page = 2))
        }

    @Test
    fun lastPageHasNoMore() =
        runTest {
            val repository = repository { json("""{"numFound": 20, "docs": [{"key": "/works/OL1W", "title": "A"}]}""") }
            assertEquals(false, assertIs<ApiResult.Success<BookPage>>(repository.search("abc", 1)).value.hasMore)
        }

    @Test
    fun readsBothDescriptionFormats() =
        runTest {
            assertEquals("Texto", description(""""Texto""""))
            assertEquals("Texto", description("""{"type": "/type/text", "value": "Texto"}"""))
            assertEquals(null, description("null"))
        }

    @Test
    fun distinguishesErrors() =
        runTest {
            assertEquals(ApiError.Connection, error { throw IOException("sin red") })
            assertEquals(ApiError.Server, error { respondError(HttpStatusCode.ServiceUnavailable) })
            assertEquals(ApiError.NotFound, error { respondError(HttpStatusCode.NotFound) })
            assertEquals(ApiError.InvalidResponse, error { json("""{"docs": "no es una lista"}""") })
            assertEquals(ApiError.InvalidResponse, error { respond("<html></html>", headers = type("text/html")) })
        }

    private suspend fun description(value: String): String? {
        val repository =
            repository { request ->
                if (request.url.encodedPath == "/works/OL1W.json") {
                    json("""{"title": "A", "description": $value}""")
                } else {
                    json("""{"numFound": 1, "docs": [{"key": "/works/OL1W", "title": "A"}]}""")
                }
            }
        return assertIs<ApiResult.Success<BookDetails>>(repository.details("OL1W")).value.description
    }

    private suspend fun error(handler: MockRequestHandleScope.(HttpRequestData) -> HttpResponseData): ApiError =
        assertIs<ApiResult.Failure>(repository(handler).search("abc", 1)).error

    private fun repository(handler: MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        OpenLibraryRepository(
            createHttpClient(baseUrl = OPEN_LIBRARY_URL, userAgent = "test", engine = MockEngine { handler(it) }),
        )

    private fun MockRequestHandleScope.json(body: String) = respond(body, headers = type("application/json"))

    private fun type(value: String) = headersOf(HttpHeaders.ContentType, value)
}
