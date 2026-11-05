package com.trianglz.movieapp.data.datasource.remote.contracts

import com.trianglz.movieapp.data.remote.dto.MovieDetailDto
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.data.remote.dto.PagedResponseDto

internal interface MovieRemoteDataSource {
    suspend fun getPopularMovies(page: Int): Result<PagedResponseDto<MovieDto>>

    suspend fun searchMovies(
        query: String,
        page: Int,
    ): Result<PagedResponseDto<MovieDto>>

    suspend fun getMovieDetail(id: Int): Result<MovieDetailDto>
}
