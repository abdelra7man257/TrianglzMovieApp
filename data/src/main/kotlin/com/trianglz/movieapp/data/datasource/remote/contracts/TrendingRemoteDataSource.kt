package com.trianglz.movieapp.data.datasource.remote.contracts

import com.trianglz.movieapp.data.remote.dto.GenreListDto
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.data.remote.dto.PagedResponseDto

internal interface TrendingRemoteDataSource {
    suspend fun getTrendingMovies(releasedSince: String): Result<PagedResponseDto<MovieDto>>

    suspend fun getGenres(): Result<GenreListDto>
}
