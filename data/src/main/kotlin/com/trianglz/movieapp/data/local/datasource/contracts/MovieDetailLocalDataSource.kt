package com.trianglz.movieapp.data.local.datasource.contracts

import com.trianglz.movieapp.data.local.entity.MovieDetailEntity
import com.trianglz.movieapp.domain.model.Movie
import kotlinx.coroutines.flow.Flow

internal interface MovieDetailLocalDataSource {
    fun observeDetail(id: Int): Flow<MovieDetailEntity?>

    suspend fun update(movie: Movie): Boolean

    suspend fun upsertDetail(detail: MovieDetailEntity)
}
