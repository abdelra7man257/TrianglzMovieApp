package com.trianglz.movieapp.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Query
import com.trianglz.movieapp.data.local.entity.MovieEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM movies ORDER BY position ASC")
    fun pagingSource(): PagingSource<Int, MovieEntity>

    @Query("SELECT * FROM movies WHERE id = :id")
    fun observeById(id: Int): Flow<MovieEntity?>

    @Query(
        "UPDATE movies SET title = :title, overview = :overview, posterPath = COALESCE(:posterPath, posterPath), " +
            "releaseYear = COALESCE(:releaseYear, releaseYear), rating = :rating WHERE id = :id",
    )
    suspend fun updateFields(
        id: Int,
        title: String,
        overview: String,
        posterPath: String?,
        releaseYear: Int?,
        rating: Double,
    ): Int

    @Query(
        "SELECT * FROM movies WHERE title LIKE :pattern ESCAPE '\\' ORDER BY position ASC LIMIT :limit",
    )
    suspend fun searchByTitle(
        pattern: String,
        limit: Int,
    ): List<MovieEntity>
}
