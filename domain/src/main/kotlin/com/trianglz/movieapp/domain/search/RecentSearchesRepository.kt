package com.trianglz.movieapp.domain.search

import kotlinx.coroutines.flow.Flow

interface RecentSearchesRepository {
    /** Most recent first. */
    fun observeRecent(): Flow<List<String>>

    suspend fun save(query: String)
}
