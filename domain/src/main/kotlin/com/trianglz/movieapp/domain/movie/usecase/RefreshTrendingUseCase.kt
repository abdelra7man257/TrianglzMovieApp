package com.trianglz.movieapp.domain.movie.usecase

import com.trianglz.movieapp.domain.movie.TrendingRepository

class RefreshTrendingUseCase(
    private val repository: TrendingRepository,
) {
    suspend operator fun invoke(): Result<Unit> = repository.refreshTrending()
}
