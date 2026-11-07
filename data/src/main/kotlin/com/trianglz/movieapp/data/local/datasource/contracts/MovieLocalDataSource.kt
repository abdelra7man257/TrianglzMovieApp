package com.trianglz.movieapp.data.local.datasource.contracts

import androidx.paging.PagingSource
import com.trianglz.movieapp.data.local.entity.MovieEntity
import com.trianglz.movieapp.data.local.entity.RemoteKeysEntity
import com.trianglz.movieapp.domain.model.Movie
import kotlinx.coroutines.flow.Flow

internal interface MovieLocalDataSource {
    fun pagingSource(): PagingSource<Int, MovieEntity>

    fun observeMovie(id: Int): Flow<MovieEntity?>

    suspend fun searchByTitle(
        query: String,
        limit: Int,
    ): List<MovieEntity>

    suspend fun update(movie: Movie): Boolean

    suspend fun getRemoteKeys(movieId: Int): RemoteKeysEntity?

    suspend fun storePage(
        movies: List<MovieEntity>,
        nextPage: Int?,
        clearExisting: Boolean,
    )
}
