package com.trianglz.movieapp.domain.movie.usecase

import com.trianglz.movieapp.domain.movie.MovieRepository

class RefreshMovieDetailUseCase(
    private val repository: MovieRepository,
) {
    suspend operator fun invoke(id: Int): Result<Unit> = repository.refreshMovieDetail(id)
}
