package com.trianglz.movieapp.data.local.datasource.impl

import com.trianglz.movieapp.data.local.dao.TrendingDao
import com.trianglz.movieapp.data.local.dao.updateFrom
import com.trianglz.movieapp.data.local.datasource.contracts.TrendingLocalDataSource
import com.trianglz.movieapp.data.local.entity.TrendingEntity
import com.trianglz.movieapp.domain.model.Movie

internal class RoomTrendingLocalDataSource(
    private val dao: TrendingDao,
) : TrendingLocalDataSource {
    override fun observeTrending() = dao.observe()

    override suspend fun update(movie: Movie) = dao.updateFrom(movie) > 0

    override suspend fun replaceAll(items: List<TrendingEntity>) = dao.replaceAll(items)
}
