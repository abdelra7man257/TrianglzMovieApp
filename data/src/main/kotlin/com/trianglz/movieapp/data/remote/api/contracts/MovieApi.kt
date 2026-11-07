package com.trianglz.movieapp.data.remote.api.contracts

import com.trianglz.movieapp.data.remote.dto.GenreListDto
import com.trianglz.movieapp.data.remote.dto.MovieDetailDto
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.data.remote.dto.PagedResponseDto

internal interface MovieApi {
    suspend fun discoverMovies(page: Int): Result<PagedResponseDto<MovieDto>>

    suspend fun discoverTrending(releasedSince: String): Result<PagedResponseDto<MovieDto>>

    suspend fun getGenres(): Result<GenreListDto>

    suspend fun searchMovies(
        query: String,
        page: Int,
    ): Result<PagedResponseDto<MovieDto>>

    suspend fun getMovieDetail(id: Int): Result<MovieDetailDto>
}
