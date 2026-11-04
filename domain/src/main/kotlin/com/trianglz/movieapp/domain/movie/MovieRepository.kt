package com.trianglz.movieapp.domain.movie

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface MovieRepository {
    fun getMovies(): Flow<PagingData<Movie>>

    fun searchMovies(query: String): Flow<PagingData<Movie>>

    /** True while the latest search is answered from the local cache because the network was unavailable. */
    val isOfflineSearchResults: StateFlow<Boolean>

    /** Emits the cached detail, or null when the movie has not been cached yet. */
    fun observeMovieDetail(id: Int): Flow<MovieDetail?>

    suspend fun refreshMovieDetail(id: Int): Result<Unit>
}
