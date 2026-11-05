package com.trianglz.movieapp.domain.usecase.movie

import androidx.paging.PagingData
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow

class GetMoviesUseCase(
    private val repository: MovieRepository,
) {
    operator fun invoke(): Flow<PagingData<Movie>> = repository.getMovies()
}
