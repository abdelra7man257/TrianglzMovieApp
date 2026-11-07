package com.trianglz.movieapp.domain.error

sealed class AppException(
    message: String? = null,
    cause: Throwable? = null,
) : Exception(message, cause) {
    sealed class Network(
        cause: Throwable?,
    ) : AppException(cause = cause) {
        class NoConnection(
            cause: Throwable? = null,
        ) : Network(cause)

        class Timeout(
            cause: Throwable? = null,
        ) : Network(cause)
    }

    sealed class Http(
        val code: Int,
        message: String?,
        val errorBody: ApiError? = null,
    ) : AppException(message) {
        class Unauthorized(
            message: String?,
            errorBody: ApiError? = null,
        ) : Http(HTTP_UNAUTHORIZED, message, errorBody)

        class Forbidden(
            message: String?,
            errorBody: ApiError? = null,
        ) : Http(HTTP_FORBIDDEN, message, errorBody)

        class NotFound(
            message: String?,
            errorBody: ApiError? = null,
        ) : Http(HTTP_NOT_FOUND, message, errorBody)

        class Client(
            code: Int,
            message: String?,
            errorBody: ApiError? = null,
        ) : Http(code, message, errorBody)

        class Server(
            code: Int,
            message: String?,
        ) : Http(code, message)
    }

    class Serialization(
        cause: Throwable? = null,
    ) : AppException(cause = cause)

    class Unknown(
        cause: Throwable? = null,
    ) : AppException(cause = cause)
}

private const val HTTP_UNAUTHORIZED = 401
private const val HTTP_FORBIDDEN = 403
private const val HTTP_NOT_FOUND = 404
