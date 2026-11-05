package com.trianglz.movieapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.trianglz.movieapp.data.local.entity.TrendingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrendingDao {
    @Query("SELECT * FROM trending ORDER BY rank ASC")
    fun observe(): Flow<List<TrendingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<TrendingEntity>)

    @Query("DELETE FROM trending")
    suspend fun clearAll()
}
