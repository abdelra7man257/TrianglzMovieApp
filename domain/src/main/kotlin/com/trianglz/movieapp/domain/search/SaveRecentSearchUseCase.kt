package com.trianglz.movieapp.domain.search

class SaveRecentSearchUseCase(
    private val repository: RecentSearchesRepository,
) {
    suspend operator fun invoke(query: String) {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty()) repository.save(trimmed)
    }
}
