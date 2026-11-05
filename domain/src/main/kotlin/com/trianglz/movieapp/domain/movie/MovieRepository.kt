package com.trianglz.movieapp.domain.movie

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface MovieRepository {
    fun getMovies(): Flow<PagingData<Movie>>

    fun searchMovies(query: String): Flow<PagingData<Movie>>

    /** True while the latest search is answered from the local cache because the network was unavailable. */
    val isOfflineSearchResults: StateFlow<Boolean>

    /** Total matches reported by the first page of the latest search, or null while unknown. */
    val searchTotalResults: StateFlow<Int?>

    /**
     * Emits the cached detail. Until the detail is fetched it emits a partial detail built from the cached
     * list row (no genres, runtime or tagline), and null when the movie is not cached at all.
     */
    fun observeMovieDetail(id: Int): Flow<MovieDetail?>

    suspend fun refreshMovieDetail(id: Int): Result<Unit>
}
