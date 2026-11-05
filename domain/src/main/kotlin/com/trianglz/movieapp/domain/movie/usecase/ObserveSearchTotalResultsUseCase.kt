package com.trianglz.movieapp.domain.movie.usecase

import com.trianglz.movieapp.domain.movie.MovieRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveSearchTotalResultsUseCase(
    private val repository: MovieRepository,
) {
    operator fun invoke(): StateFlow<Int?> = repository.searchTotalResults
}
