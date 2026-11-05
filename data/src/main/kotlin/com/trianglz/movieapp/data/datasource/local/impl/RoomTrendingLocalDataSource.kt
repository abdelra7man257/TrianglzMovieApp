package com.trianglz.movieapp.data.datasource.local.impl

import com.trianglz.movieapp.data.datasource.local.contracts.TrendingLocalDataSource
import com.trianglz.movieapp.data.local.dao.TrendingDao
import com.trianglz.movieapp.data.local.entity.TrendingEntity

internal class RoomTrendingLocalDataSource(
    private val dao: TrendingDao,
) : TrendingLocalDataSource {
    override fun observeTrending() = dao.observe()

    override suspend fun replaceAll(items: List<TrendingEntity>) = dao.replaceAll(items)
}
