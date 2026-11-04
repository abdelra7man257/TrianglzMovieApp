package com.trianglz.movieapp.domain.movie.usecase

import androidx.paging.PagingData
import com.trianglz.movieapp.domain.movie.Movie
import com.trianglz.movieapp.domain.movie.MovieRepository
import kotlinx.coroutines.flow.Flow

class GetMoviesUseCase(
    private val repository: MovieRepository,
) {
    operator fun invoke(): Flow<PagingData<Movie>> = repository.getMovies()
}
