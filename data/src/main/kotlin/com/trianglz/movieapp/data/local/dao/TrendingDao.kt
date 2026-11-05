package com.trianglz.movieapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.trianglz.movieapp.data.local.entity.TrendingEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class TrendingDao {
    @Query("SELECT * FROM trending ORDER BY rank ASC")
    abstract fun observe(): Flow<List<TrendingEntity>>

    @Transaction
    open suspend fun replaceAll(items: List<TrendingEntity>) {
        clearAll()
        insertAll(items)
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun insertAll(items: List<TrendingEntity>)

    @Query("DELETE FROM trending")
    protected abstract suspend fun clearAll()
}
