package com.trianglz.movieapp.domain.usecase.movie

import com.trianglz.movieapp.domain.model.MovieDetail
import com.trianglz.movieapp.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow

class ObserveMovieDetailUseCase(
    private val repository: MovieRepository,
) {
    operator fun invoke(id: Int): Flow<MovieDetail?> = repository.observeMovieDetail(id)
}
