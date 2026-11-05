package com.trianglz.movieapp.domain.movie.usecase

import com.trianglz.movieapp.domain.movie.TrendingMovie
import com.trianglz.movieapp.domain.movie.TrendingRepository
import kotlinx.coroutines.flow.Flow

class ObserveTrendingUseCase(
    private val repository: TrendingRepository,
) {
    operator fun invoke(): Flow<List<TrendingMovie>> = repository.observeTrending()
}
