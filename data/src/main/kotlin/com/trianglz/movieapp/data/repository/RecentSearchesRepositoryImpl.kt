package com.trianglz.movieapp.data.repository

import com.trianglz.movieapp.data.datasource.local.contracts.RecentSearchLocalDataSource
import com.trianglz.movieapp.domain.repository.RecentSearchesRepository
import kotlinx.coroutines.flow.Flow

private const val VISIBLE_COUNT = 6
private const val STORED_COUNT = 20

internal class RecentSearchesRepositoryImpl(
    private val local: RecentSearchLocalDataSource,
) : RecentSearchesRepository {
    override fun observeRecent(): Flow<List<String>> = local.observeRecent(VISIBLE_COUNT)

    override suspend fun save(query: String) = local.save(query, System.currentTimeMillis(), STORED_COUNT)
}
