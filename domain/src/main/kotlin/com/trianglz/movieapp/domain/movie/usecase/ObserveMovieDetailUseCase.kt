package com.trianglz.movieapp.domain.movie.usecase

import com.trianglz.movieapp.domain.movie.MovieDetail
import com.trianglz.movieapp.domain.movie.MovieRepository
import kotlinx.coroutines.flow.Flow

class ObserveMovieDetailUseCase(
    private val repository: MovieRepository,
) {
    operator fun invoke(id: Int): Flow<MovieDetail?> = repository.observeMovieDetail(id)
}
