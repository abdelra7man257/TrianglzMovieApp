package com.trianglz.movieapp.data.datasource.local.contracts

import kotlinx.coroutines.flow.Flow

internal interface RecentSearchLocalDataSource {
    fun observeRecent(limit: Int): Flow<List<String>>

    suspend fun save(
        term: String,
        searchedAt: Long,
        keep: Int,
    )
}
