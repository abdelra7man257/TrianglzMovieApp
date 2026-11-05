package com.trianglz.movieapp.data.datasource.local.impl

import com.trianglz.movieapp.data.datasource.local.contracts.MovieDetailLocalDataSource
import com.trianglz.movieapp.data.local.AppDatabase
import com.trianglz.movieapp.data.local.entity.MovieDetailEntity

internal class RoomMovieDetailLocalDataSource(
    database: AppDatabase,
) : MovieDetailLocalDataSource {
    private val dao = database.movieDetailDao()

    override fun observeDetail(id: Int) = dao.observe(id)

    override suspend fun upsertDetail(detail: MovieDetailEntity) = dao.upsert(detail)
}
