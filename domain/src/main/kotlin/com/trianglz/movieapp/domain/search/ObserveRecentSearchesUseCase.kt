package com.trianglz.movieapp.domain.search

import kotlinx.coroutines.flow.Flow

class ObserveRecentSearchesUseCase(
    private val repository: RecentSearchesRepository,
) {
    operator fun invoke(): Flow<List<String>> = repository.observeRecent()
}
