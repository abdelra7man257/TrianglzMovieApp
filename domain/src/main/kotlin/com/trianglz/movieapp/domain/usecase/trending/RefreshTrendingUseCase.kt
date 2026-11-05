package com.trianglz.movieapp.domain.usecase.trending

import com.trianglz.movieapp.domain.repository.TrendingRepository

class RefreshTrendingUseCase(
    private val repository: TrendingRepository,
) {
    suspend operator fun invoke(): Result<Unit> = repository.refreshTrending()
}
