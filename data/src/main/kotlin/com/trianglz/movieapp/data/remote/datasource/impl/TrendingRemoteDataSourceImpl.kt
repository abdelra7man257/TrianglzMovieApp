package com.trianglz.movieapp.data.remote.datasource.impl

import com.trianglz.movieapp.data.remote.api.contracts.MovieApi
import com.trianglz.movieapp.data.remote.datasource.contracts.TrendingRemoteDataSource

internal class TrendingRemoteDataSourceImpl(
    private val api: MovieApi,
) : TrendingRemoteDataSource {
    override suspend fun getTrendingMovies(releasedSince: String) = api.discoverTrending(releasedSince)

    override suspend fun getGenres() = api.getGenres()
}
