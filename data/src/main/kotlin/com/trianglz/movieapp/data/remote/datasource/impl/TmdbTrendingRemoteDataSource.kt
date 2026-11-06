package com.trianglz.movieapp.data.remote.datasource.impl

import com.trianglz.movieapp.data.remote.api.contracts.TmdbApi
import com.trianglz.movieapp.data.remote.datasource.contracts.TrendingRemoteDataSource

internal class TmdbTrendingRemoteDataSource(
    private val api: TmdbApi,
) : TrendingRemoteDataSource {
    override suspend fun getTrendingMovies(releasedSince: String) = api.discoverTrending(releasedSince)

    override suspend fun getGenres() = api.getGenres()
}
