package com.trianglz.movieapp.data.datasource.remote.impl

import com.trianglz.movieapp.data.datasource.remote.contracts.MovieRemoteDataSource
import com.trianglz.movieapp.data.remote.contracts.TmdbApi

internal class MovieRemoteDataSourceImpl(
    private val api: TmdbApi,
) : MovieRemoteDataSource {
    override suspend fun getPopularMovies(page: Int) = api.discoverMovies(page)

    override suspend fun searchMovies(
        query: String,
        page: Int,
    ) = api.searchMovies(query, page)

    override suspend fun getMovieDetail(id: Int) = api.getMovieDetail(id)
}
