package com.trianglz.movieapp.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.trianglz.movieapp.data.local.entity.MovieEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM movies WHERE language = :language ORDER BY position ASC")
    fun pagingSource(language: String): PagingSource<Int, MovieEntity>

    @Query("SELECT * FROM movies WHERE id = :id AND language = :language")
    fun observeById(
        id: Int,
        language: String,
    ): Flow<MovieEntity?>

    @Query(
        "SELECT * FROM movies WHERE language = :language AND title LIKE :pattern ESCAPE '\\' " +
            "ORDER BY position ASC LIMIT :limit",
    )
    suspend fun searchByTitle(
        language: String,
        pattern: String,
        limit: Int,
    ): List<MovieEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(movies: List<MovieEntity>)

    @Query("DELETE FROM movies")
    suspend fun clearAll()
}
