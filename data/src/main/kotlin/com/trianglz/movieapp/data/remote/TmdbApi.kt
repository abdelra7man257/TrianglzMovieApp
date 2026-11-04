package com.trianglz.movieapp.data.remote

import com.trianglz.movieapp.data.remote.dto.MovieDetailDto
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.data.remote.dto.PagedResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class TmdbApi(
    private val client: HttpClient,
) {
    suspend fun discoverMovies(page: Int): Result<PagedResponseDto<MovieDto>> =
        safeCall {
            client
                .get("discover/movie") {
                    parameter("sort_by", "popularity.desc")
                    parameter("page", page)
                }.body()
        }

    suspend fun searchMovies(
        query: String,
        page: Int,
    ): Result<PagedResponseDto<MovieDto>> =
        safeCall {
            client
                .get("search/movie") {
                    parameter("query", query)
                    parameter("page", page)
                }.body()
        }

    suspend fun getMovieDetail(id: Int): Result<MovieDetailDto> =
        safeCall {
            client.get("movie/$id").body()
        }
}
