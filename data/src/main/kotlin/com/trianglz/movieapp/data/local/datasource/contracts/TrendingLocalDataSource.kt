package com.trianglz.movieapp.data.local.datasource.contracts

import com.trianglz.movieapp.data.local.entity.TrendingEntity
import kotlinx.coroutines.flow.Flow

internal interface TrendingLocalDataSource {
    fun observeTrending(): Flow<List<TrendingEntity>>

    suspend fun replaceAll(items: List<TrendingEntity>)
}
