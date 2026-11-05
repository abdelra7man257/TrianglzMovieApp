package com.trianglz.movieapp.data.datasource.local.impl

import androidx.room.withTransaction
import com.trianglz.movieapp.data.datasource.local.contracts.RecentSearchLocalDataSource
import com.trianglz.movieapp.data.local.AppDatabase
import com.trianglz.movieapp.data.local.entity.RecentSearchEntity
import kotlinx.coroutines.flow.Flow

internal class RoomRecentSearchLocalDataSource(
    private val database: AppDatabase,
) : RecentSearchLocalDataSource {
    private val dao = database.recentSearchDao()

    override fun observeRecent(limit: Int): Flow<List<String>> = dao.observe(limit)

    override suspend fun save(
        term: String,
        searchedAt: Long,
        keep: Int,
    ) {
        database.withTransaction {
            dao.upsert(RecentSearchEntity(term = term, searchedAt = searchedAt))
            dao.trim(keep)
        }
    }
}
