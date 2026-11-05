package com.trianglz.movieapp.data.datasource.local.impl

import com.trianglz.movieapp.data.datasource.local.contracts.MovieDetailLocalDataSource
import com.trianglz.movieapp.data.local.dao.MovieDetailDao
import com.trianglz.movieapp.data.local.entity.MovieDetailEntity

internal class RoomMovieDetailLocalDataSource(
    private val dao: MovieDetailDao,
) : MovieDetailLocalDataSource {
    override fun observeDetail(id: Int) = dao.observe(id)

    override suspend fun upsertDetail(detail: MovieDetailEntity) = dao.upsert(detail)
}
