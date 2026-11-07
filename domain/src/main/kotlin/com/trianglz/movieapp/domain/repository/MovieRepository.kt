package com.trianglz.movieapp.domain.repository

import androidx.paging.PagingData
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.domain.model.MovieDetail
import com.trianglz.movieapp.domain.model.SearchSummary
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    fun getMovies(): Flow<PagingData<Movie>>

    /**
     * [onSummary] is called, possibly from a background thread, each time the first page of this search
     * is resolved, either from the network or from the offline cache.
     */
    fun searchMovies(
        query: String,
        onSummary: (SearchSummary) -> Unit,
    ): Flow<PagingData<Movie>>

    fun observeMovieDetail(id: Int): Flow<MovieDetail?>

    suspend fun refreshMovieDetail(id: Int): Result<Unit>

    /**
     * Overwrites the cached copies of [movie] (list row, detail and trending) with its title and rating, and with
     * its poster and release year when they are not null. The overview only applies to the list row and the detail.
     * Returns true when the movie was cached anywhere, false when it is not cached at all.
     */
    suspend fun updateCachedMovie(movie: Movie): Result<Boolean>
}
