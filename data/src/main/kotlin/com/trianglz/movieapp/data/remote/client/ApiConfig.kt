package com.trianglz.movieapp.data.remote.client

enum class ApiSource { TMDB, CUSTOM_TRIANGLZ_API }

data class ApiConfig(
    val source: ApiSource,
    val baseUrl: String,
    val accessToken: String,
    val isDebug: Boolean,
)
