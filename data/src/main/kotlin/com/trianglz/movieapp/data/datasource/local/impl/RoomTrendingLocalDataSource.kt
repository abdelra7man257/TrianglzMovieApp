package com.trianglz.movieapp.data.datasource.local.impl

import androidx.room.withTransaction
import com.trianglz.movieapp.data.datasource.local.contracts.TrendingLocalDataSource
import com.trianglz.movieapp.data.local.AppDatabase
import com.trianglz.movieapp.data.local.entity.TrendingEntity

internal class RoomTrendingLocalDataSource(
    private val database: AppDatabase,
) : TrendingLocalDataSource {
    private val dao = database.trendingDao()

    override fun observeTrending() = dao.observe()

    override suspend fun replaceAll(items: List<TrendingEntity>) {
        database.withTransaction {
            dao.clearAll()
            dao.insertAll(items)
        }
    }
}
