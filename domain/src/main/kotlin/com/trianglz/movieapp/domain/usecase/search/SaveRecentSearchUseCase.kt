package com.trianglz.movieapp.domain.usecase.search

import com.trianglz.movieapp.domain.repository.RecentSearchesRepository

class SaveRecentSearchUseCase(
    private val repository: RecentSearchesRepository,
) {
    suspend operator fun invoke(query: String) {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty()) repository.save(trimmed)
    }
}
