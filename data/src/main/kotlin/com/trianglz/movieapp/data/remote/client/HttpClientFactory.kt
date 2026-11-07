package com.trianglz.movieapp.data.remote.client

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.url
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

private const val LOG_TAG = "TmdbHttp"

fun createHttpClient(config: ApiConfig): HttpClient {
    val usesToken = config.source == ApiSource.TMDB
    if (usesToken && config.isDebug && config.accessToken.isBlank()) {
        Log.w(LOG_TAG, "TMDB_ACCESS_TOKEN is empty. Add it to local.properties; TMDb calls will return 401.")
    }
    return HttpClient(OkHttp) {
        expectSuccess = true

        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    coerceInputValues = true
                },
            )
        }

        install(HttpTimeout) {
            connectTimeoutMillis = HttpTimeoutMillis.CONNECT
            socketTimeoutMillis = HttpTimeoutMillis.SOCKET
            requestTimeoutMillis = HttpTimeoutMillis.REQUEST
        }

        if (config.isDebug) {
            install(Logging) {
                level = LogLevel.INFO
                sanitizeHeader { header -> header == HttpHeaders.Authorization }
                logger =
                    object : Logger {
                        override fun log(message: String) {
                            Log.d(LOG_TAG, message)
                        }
                    }
            }
        }

        defaultRequest {
            url(config.baseUrl)
            if (usesToken) bearerAuth(config.accessToken)
        }
    }
}
