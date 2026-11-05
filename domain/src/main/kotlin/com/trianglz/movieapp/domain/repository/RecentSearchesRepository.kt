package com.trianglz.movieapp.domain.repository

import kotlinx.coroutines.flow.Flow

interface RecentSearchesRepository {
    fun observeRecent(): Flow<List<String>>

    suspend fun save(query: String)
}
