package com.trianglz.movieapp.data.remote.client

import com.trianglz.movieapp.data.remote.dto.ApiErrorDto
import com.trianglz.movieapp.domain.error.ApiError
import com.trianglz.movieapp.domain.error.AppException
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.call.body
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.ContentConvertException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import java.io.IOException
import java.nio.channels.UnresolvedAddressException

suspend inline fun <T> safeCall(crossinline block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (
        @Suppress("TooGenericExceptionCaught") e: Throwable,
    ) {
        Result.failure(e.toAppException())
    }

suspend fun Throwable.toAppException(): AppException =
    when (this) {
        is AppException -> this

        is HttpRequestTimeoutException,
        is ConnectTimeoutException,
        is SocketTimeoutException,
        is java.net.SocketTimeoutException,
        -> AppException.Network.Timeout(this)

        is UnresolvedAddressException,
        is IOException,
        -> AppException.Network.NoConnection(this)

        is ClientRequestException -> response.toClientException(message)

        is ServerResponseException -> AppException.Http.Server(response.status.value, message)

        is SerializationException,
        is ContentConvertException,
        is NoTransformationFoundException,
        -> AppException.Serialization(this)

        else -> AppException.Unknown(this)
    }

private suspend fun HttpResponse.toClientException(message: String?): AppException.Http {
    val errorBody = parseApiError()
    return when (status) {
        HttpStatusCode.Unauthorized -> AppException.Http.Unauthorized(message, errorBody)
        HttpStatusCode.Forbidden -> AppException.Http.Forbidden(message, errorBody)
        HttpStatusCode.NotFound -> AppException.Http.NotFound(message, errorBody)
        else -> AppException.Http.Client(status.value, message, errorBody)
    }
}

private suspend fun HttpResponse.parseApiError(): ApiError? =
    try {
        val dto = body<ApiErrorDto>()
        ApiError(code = dto.statusCode?.toString(), message = dto.statusMessage)
    } catch (e: CancellationException) {
        throw e
    } catch (
        @Suppress("TooGenericExceptionCaught") _: Exception,
    ) {
        null
    }
