package com.trianglz.movieapp.data.local.datasource.impl

import com.trianglz.movieapp.data.local.dao.MovieDetailDao
import com.trianglz.movieapp.data.local.datasource.contracts.MovieDetailLocalDataSource
import com.trianglz.movieapp.data.local.entity.MovieDetailEntity

internal class RoomMovieDetailLocalDataSource(
    private val dao: MovieDetailDao,
) : MovieDetailLocalDataSource {
    override fun observeDetail(id: Int) = dao.observe(id)

    override suspend fun upsertDetail(detail: MovieDetailEntity) = dao.upsert(detail)
}
