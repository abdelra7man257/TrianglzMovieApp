package com.trianglz.movieapp.domain.usecase.search

import com.trianglz.movieapp.domain.repository.RecentSearchesRepository
import kotlinx.coroutines.flow.Flow

class ObserveRecentSearchesUseCase(
    private val repository: RecentSearchesRepository,
) {
    operator fun invoke(): Flow<List<String>> = repository.observeRecent()
}
