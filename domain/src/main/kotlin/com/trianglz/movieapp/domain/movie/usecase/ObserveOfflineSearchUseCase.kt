package com.trianglz.movieapp.domain.movie.usecase

import com.trianglz.movieapp.domain.movie.MovieRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveOfflineSearchUseCase(
    private val repository: MovieRepository,
) {
    operator fun invoke(): StateFlow<Boolean> = repository.isOfflineSearchResults
}
