package com.trianglz.movieapp.domain.usecase.movie

import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.domain.repository.MovieRepository

class UpdateCachedMovieUseCase(
    private val repository: MovieRepository,
) {
    suspend operator fun invoke(movie: Movie): Result<Boolean> = repository.updateCachedMovie(movie)
}
