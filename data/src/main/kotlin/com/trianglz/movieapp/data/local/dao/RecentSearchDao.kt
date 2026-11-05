package com.trianglz.movieapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.trianglz.movieapp.data.local.entity.RecentSearchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentSearchDao {
    @Query("SELECT term FROM recent_searches ORDER BY searchedAt DESC LIMIT :limit")
    fun observe(limit: Int): Flow<List<String>>

    @Upsert
    suspend fun upsert(entity: RecentSearchEntity)

    @Query(
        "DELETE FROM recent_searches WHERE term NOT IN " +
            "(SELECT term FROM recent_searches ORDER BY searchedAt DESC LIMIT :keep)",
    )
    suspend fun trim(keep: Int)
}
