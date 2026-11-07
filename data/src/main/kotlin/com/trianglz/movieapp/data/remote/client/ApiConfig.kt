package com.trianglz.movieapp.data.remote.client

enum class ApiSource { TMDB, BACKEND }

data class ApiConfig(
    val source: ApiSource,
    val baseUrl: String,
    val accessToken: String,
    val isDebug: Boolean,
)
