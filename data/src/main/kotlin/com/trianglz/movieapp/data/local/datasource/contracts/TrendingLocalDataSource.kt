package com.trianglz.movieapp.data.local.datasource.contracts

import com.trianglz.movieapp.data.local.entity.TrendingEntity
import com.trianglz.movieapp.domain.model.Movie
import kotlinx.coroutines.flow.Flow

internal interface TrendingLocalDataSource {
    fun observeTrending(): Flow<List<TrendingEntity>>

    suspend fun update(movie: Movie): Boolean

    suspend fun replaceAll(items: List<TrendingEntity>)
}
