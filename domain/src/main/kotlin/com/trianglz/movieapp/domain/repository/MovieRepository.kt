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

    suspend fun updateCachedMovie(movie: Movie): Result<Boolean>
}
