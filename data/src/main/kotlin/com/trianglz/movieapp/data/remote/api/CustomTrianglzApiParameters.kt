package com.trianglz.movieapp.data.remote.api

internal object CustomTrianglzApiEndpoint {
    const val MOVIES = "api/movies"
    const val SEARCH_MOVIES = "api/movies/search"

    fun movieDetail(movieId: Int) = "api/movies/$movieId"
}

internal object CustomTrianglzApiQueryParameter {
    const val PAGE = "page"
    const val PAGE_SIZE = "size"
    const val SEARCH_QUERY = "query"
}
