package com.trianglz.movieapp.data.datasource.remote.impl

import com.trianglz.movieapp.data.datasource.remote.contracts.TrendingRemoteDataSource
import com.trianglz.movieapp.data.remote.contracts.TmdbApi

internal class TrendingRemoteDataSourceImpl(
    private val api: TmdbApi,
) : TrendingRemoteDataSource {
    override suspend fun getTrendingMovies(releasedSince: String) = api.discoverTrending(releasedSince)

    override suspend fun getGenres() = api.getGenres()
}
