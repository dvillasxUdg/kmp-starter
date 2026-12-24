package com.dvx.kmpstarter.network

import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.ContentConvertException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

sealed interface ApiResult<out T> {
    data class Success<T>(
        val value: T,
    ) : ApiResult<T>

    data class Failure(
        val error: ApiError,
    ) : ApiResult<Nothing>
}

enum class ApiError {
    /** Sin internet, tiempo agotado o conexión interrumpida. */
    Connection,
    NotFound,
    Server,
    InvalidResponse,
}

/** Convierte los fallos esperados de red en [ApiError]; los demás son errores de programación y se propagan. */
suspend fun <T> apiCall(block: suspend () -> T): ApiResult<T> =
    try {
        ApiResult.Success(block())
    } catch (e: ResponseException) {
        val notFound = e.response.status == HttpStatusCode.NotFound
        ApiResult.Failure(if (notFound) ApiError.NotFound else ApiError.Server)
    } catch (_: IOException) {
        ApiResult.Failure(ApiError.Connection)
    } catch (_: SerializationException) {
        ApiResult.Failure(ApiError.InvalidResponse)
    } catch (_: ContentConvertException) {
        ApiResult.Failure(ApiError.InvalidResponse)
    } catch (_: NoTransformationFoundException) {
        ApiResult.Failure(ApiError.InvalidResponse)
    }
