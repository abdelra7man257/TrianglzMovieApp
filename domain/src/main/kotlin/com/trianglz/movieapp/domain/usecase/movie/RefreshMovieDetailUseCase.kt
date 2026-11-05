package com.trianglz.movieapp.domain.usecase.movie

import com.trianglz.movieapp.domain.repository.MovieRepository

class RefreshMovieDetailUseCase(
    private val repository: MovieRepository,
) {
    suspend operator fun invoke(id: Int): Result<Unit> = repository.refreshMovieDetail(id)
}
