package com.trianglz.movieapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.trianglz.movieapp.data.local.entity.MovieDetailEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDetailDao {
    @Query("SELECT * FROM movie_details WHERE id = :id")
    fun observe(id: Int): Flow<MovieDetailEntity?>

    @Upsert
    suspend fun upsert(detail: MovieDetailEntity)
}
