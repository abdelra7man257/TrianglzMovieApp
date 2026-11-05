package com.trianglz.movieapp.domain.usecase.search

import com.trianglz.movieapp.domain.repository.MovieRepository
import kotlinx.coroutines.flow.StateFlow

class ObserveOfflineSearchUseCase(
    private val repository: MovieRepository,
) {
    operator fun invoke(): StateFlow<Boolean> = repository.isOfflineSearchResults
}
