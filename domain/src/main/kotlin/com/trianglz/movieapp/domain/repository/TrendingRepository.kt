package com.trianglz.movieapp.domain.repository

import com.trianglz.movieapp.domain.model.TrendingMovie
import kotlinx.coroutines.flow.Flow

interface TrendingRepository {
    fun observeTrending(): Flow<List<TrendingMovie>>

    suspend fun refreshTrending(): Result<Unit>
}
