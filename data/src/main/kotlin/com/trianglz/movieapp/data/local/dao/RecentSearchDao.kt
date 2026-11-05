package com.trianglz.movieapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.trianglz.movieapp.data.local.entity.RecentSearchEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class RecentSearchDao {
    @Query("SELECT term FROM recent_searches ORDER BY searchedAt DESC LIMIT :limit")
    abstract fun observe(limit: Int): Flow<List<String>>

    @Transaction
    open suspend fun saveAndTrim(
        entity: RecentSearchEntity,
        keep: Int,
    ) {
        upsert(entity)
        trim(keep)
    }

    @Upsert
    protected abstract suspend fun upsert(entity: RecentSearchEntity)

    @Query(
        "DELETE FROM recent_searches WHERE term NOT IN " +
            "(SELECT term FROM recent_searches ORDER BY searchedAt DESC LIMIT :keep)",
    )
    protected abstract suspend fun trim(keep: Int)
}
