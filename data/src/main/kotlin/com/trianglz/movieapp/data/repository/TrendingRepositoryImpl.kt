package com.trianglz.movieapp.data.repository

import com.trianglz.movieapp.data.local.datasource.contracts.TrendingLocalDataSource
import com.trianglz.movieapp.data.mapper.primaryGenreName
import com.trianglz.movieapp.data.mapper.toDomain
import com.trianglz.movieapp.data.mapper.toNameById
import com.trianglz.movieapp.data.mapper.toTrendingEntity
import com.trianglz.movieapp.data.remote.datasource.contracts.TrendingRemoteDataSource
import com.trianglz.movieapp.domain.model.TrendingMovie
import com.trianglz.movieapp.domain.repository.TrendingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private const val TRENDING_WINDOW_DAYS = 60L
private const val TRENDING_COUNT = 10

internal class TrendingRepositoryImpl(
    private val remote: TrendingRemoteDataSource,
    private val local: TrendingLocalDataSource,
) : TrendingRepository {
    override fun observeTrending(): Flow<List<TrendingMovie>> =
        local.observeTrending().map { rows -> rows.map { it.toDomain() } }

    override suspend fun refreshTrending(): Result<Unit> {
        val releasedSince = LocalDate.now().minusDays(TRENDING_WINDOW_DAYS).toString()
        val trendingPage = remote.getTrendingMovies(releasedSince).getOrElse { return Result.failure(it) }
        val genreNameById =
            remote
                .getGenres()
                .getOrNull()
                ?.toNameById()
                .orEmpty()
        val trendingRows =
            trendingPage.results.take(TRENDING_COUNT).mapIndexed { index, movieDto ->
                movieDto.toTrendingEntity(rank = index + 1, genreName = movieDto.primaryGenreName(genreNameById))
            }
        local.replaceAll(trendingRows)
        return Result.success(Unit)
    }
}
