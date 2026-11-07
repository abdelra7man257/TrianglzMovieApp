package com.trianglz.movieapp.data.remote.api

internal object TmdbEndpoint {
    const val DISCOVER_MOVIES = "discover/movie"
    const val SEARCH_MOVIES = "search/movie"
    const val MOVIE_GENRES = "genre/movie/list"

    fun movieDetail(movieId: Int) = "movie/$movieId"
}

internal object TmdbQueryParameter {
    const val PAGE = "page"
    const val SEARCH_QUERY = "query"
    const val INCLUDE_ADULT = "include_adult"
    const val CERTIFICATION_COUNTRY = "certification_country"
    const val MAX_CERTIFICATION = "certification.lte"
    const val SORT_BY = "sort_by"
    const val RELEASED_SINCE = "primary_release_date.gte"
    const val APPEND_TO_RESPONSE = "append_to_response"
}

internal object TmdbQueryValue {
    const val INCLUDE_ADULT = false
    const val CERTIFICATION_COUNTRY = "US"
    const val MAX_CERTIFICATION = "PG-13"
    const val SORT_BY_POPULARITY_DESCENDING = "popularity.desc"
    const val APPEND_RELEASE_DATES = "release_dates"
}
