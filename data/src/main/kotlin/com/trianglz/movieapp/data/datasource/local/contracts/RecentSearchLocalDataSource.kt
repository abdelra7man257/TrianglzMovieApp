package com.trianglz.movieapp.data.datasource.local.contracts

import kotlinx.coroutines.flow.Flow

internal interface RecentSearchLocalDataSource {
    fun observeRecent(limit: Int): Flow<List<String>>

    /** Stores [term] as the latest search and drops everything beyond the [keep] most recent. */
    suspend fun save(
        term: String,
        searchedAt: Long,
        keep: Int,
    )
}
