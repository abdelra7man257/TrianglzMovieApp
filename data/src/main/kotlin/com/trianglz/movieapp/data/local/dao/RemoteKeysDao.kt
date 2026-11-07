package com.trianglz.movieapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.trianglz.movieapp.data.local.entity.RemoteKeysEntity

@Dao
interface RemoteKeysDao {
    @Query("SELECT * FROM remote_keys WHERE movieId = :movieId")
    suspend fun getByMovieId(movieId: Int): RemoteKeysEntity?
}
