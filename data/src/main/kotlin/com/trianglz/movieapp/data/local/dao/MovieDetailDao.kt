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

    @Query(
        "UPDATE movie_details SET title = :title, overview = :overview, " +
            "posterPath = COALESCE(:posterPath, posterPath), releaseYear = COALESCE(:releaseYear, releaseYear), " +
            "rating = :rating WHERE id = :id",
    )
    suspend fun updateFields(
        id: Int,
        title: String,
        overview: String,
        posterPath: String?,
        releaseYear: Int?,
        rating: Double,
    ): Int

    @Upsert
    suspend fun upsert(detail: MovieDetailEntity)
}
