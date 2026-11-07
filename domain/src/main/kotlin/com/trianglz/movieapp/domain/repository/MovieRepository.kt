package com.trianglz.movieapp.domain.repository

import androidx.paging.PagingData
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.domain.model.MovieDetail
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface MovieRepository {
    fun getMovies(): Flow<PagingData<Movie>>

    fun searchMovies(query: String): Flow<PagingData<Movie>>

    val isOfflineSearchResults: StateFlow<Boolean>

    val searchTotalResults: StateFlow<Int?>

    fun observeMovieDetail(id: Int): Flow<MovieDetail?>

    suspend fun refreshMovieDetail(id: Int): Result<Unit>

    suspend fun updateCachedMovie(movie: Movie): Result<Boolean>
}
