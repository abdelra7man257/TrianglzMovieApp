package com.trianglz.movieapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.trianglz.movieapp.data.local.entity.MovieEntity
import com.trianglz.movieapp.data.local.entity.RemoteKeysEntity

@Dao
abstract class MoviePageDao {
    @Transaction
    open suspend fun appendPage(
        movies: List<MovieEntity>,
        keys: List<RemoteKeysEntity>,
    ) {
        insertMovies(movies)
        upsertKeys(keys)
    }

    @Transaction
    open suspend fun clearAndReplacePage(
        movies: List<MovieEntity>,
        keys: List<RemoteKeysEntity>,
    ) {
        clearKeys()
        clearMovies()
        appendPage(movies, keys)
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun insertMovies(movies: List<MovieEntity>)

    @Upsert
    protected abstract suspend fun upsertKeys(keys: List<RemoteKeysEntity>)

    @Query("DELETE FROM movies")
    protected abstract suspend fun clearMovies()

    @Query("DELETE FROM remote_keys")
    protected abstract suspend fun clearKeys()
}
