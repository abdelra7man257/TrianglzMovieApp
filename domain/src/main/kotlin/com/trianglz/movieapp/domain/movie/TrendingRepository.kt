package com.trianglz.movieapp.domain.movie

import kotlinx.coroutines.flow.Flow

interface TrendingRepository {
    /** Emits the cached trending movies first, in rank order, and again after each successful refresh. */
    fun observeTrending(): Flow<List<TrendingMovie>>

    /** A failed refresh keeps the cached movies. */
    suspend fun refreshTrending(): Result<Unit>
}
