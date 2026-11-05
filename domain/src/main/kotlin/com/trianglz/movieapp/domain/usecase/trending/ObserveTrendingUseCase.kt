package com.trianglz.movieapp.domain.usecase.trending

import com.trianglz.movieapp.domain.model.TrendingMovie
import com.trianglz.movieapp.domain.repository.TrendingRepository
import kotlinx.coroutines.flow.Flow

class ObserveTrendingUseCase(
    private val repository: TrendingRepository,
) {
    operator fun invoke(): Flow<List<TrendingMovie>> = repository.observeTrending()
}
