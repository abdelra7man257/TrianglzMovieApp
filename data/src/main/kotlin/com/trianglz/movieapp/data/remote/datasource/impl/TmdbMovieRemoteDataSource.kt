package com.trianglz.movieapp.data.remote.datasource.impl

import com.trianglz.movieapp.data.remote.api.contracts.TmdbApi
import com.trianglz.movieapp.data.remote.datasource.contracts.MovieRemoteDataSource

internal class TmdbMovieRemoteDataSource(
    private val api: TmdbApi,
) : MovieRemoteDataSource {
    override suspend fun getPopularMovies(page: Int) = api.discoverMovies(page)

    override suspend fun searchMovies(
        query: String,
        page: Int,
    ) = api.searchMovies(query, page)

    override suspend fun getMovieDetail(id: Int) = api.getMovieDetail(id)
}
