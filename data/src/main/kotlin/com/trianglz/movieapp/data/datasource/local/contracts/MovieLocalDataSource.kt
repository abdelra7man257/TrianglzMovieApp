package com.trianglz.movieapp.data.datasource.local.contracts

import androidx.paging.PagingSource
import com.trianglz.movieapp.data.local.entity.MovieEntity
import com.trianglz.movieapp.data.local.entity.RemoteKeysEntity
import kotlinx.coroutines.flow.Flow

internal interface MovieLocalDataSource {
    fun pagingSource(): PagingSource<Int, MovieEntity>

    fun observeMovie(id: Int): Flow<MovieEntity?>

    suspend fun searchByTitle(
        query: String,
        limit: Int,
    ): List<MovieEntity>

    suspend fun getRemoteKeys(movieId: Int): RemoteKeysEntity?

    /** Writes one fetched page and its remote keys atomically; [clearExisting] drops the cache first. */
    suspend fun storePage(
        movies: List<MovieEntity>,
        nextPage: Int?,
        clearExisting: Boolean,
    )
}
