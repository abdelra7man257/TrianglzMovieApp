package com.trianglz.movieapp.data.datasource.local.contracts

import com.trianglz.movieapp.data.local.entity.MovieDetailEntity
import kotlinx.coroutines.flow.Flow

internal interface MovieDetailLocalDataSource {
    fun observeDetail(id: Int): Flow<MovieDetailEntity?>

    suspend fun upsertDetail(detail: MovieDetailEntity)
}
