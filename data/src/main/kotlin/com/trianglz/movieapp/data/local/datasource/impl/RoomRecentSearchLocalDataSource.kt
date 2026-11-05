package com.trianglz.movieapp.data.local.datasource.impl

import com.trianglz.movieapp.data.local.dao.RecentSearchDao
import com.trianglz.movieapp.data.local.datasource.contracts.RecentSearchLocalDataSource
import com.trianglz.movieapp.data.local.entity.RecentSearchEntity
import kotlinx.coroutines.flow.Flow

internal class RoomRecentSearchLocalDataSource(
    private val dao: RecentSearchDao,
) : RecentSearchLocalDataSource {
    override fun observeRecent(limit: Int): Flow<List<String>> = dao.observe(limit)

    override suspend fun save(
        term: String,
        searchedAt: Long,
        keep: Int,
    ) = dao.saveAndTrim(RecentSearchEntity(term = term, searchedAt = searchedAt), keep)
}
