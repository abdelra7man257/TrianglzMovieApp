package com.trianglz.movieapp.data.repository

import com.trianglz.movieapp.data.datasource.local.contracts.TrendingLocalDataSource
import com.trianglz.movieapp.data.datasource.remote.contracts.TrendingRemoteDataSource
import com.trianglz.movieapp.data.mapper.toDomain
import com.trianglz.movieapp.data.mapper.toTrendingEntity
import com.trianglz.movieapp.domain.model.TrendingMovie
import com.trianglz.movieapp.domain.repository.TrendingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private const val TRENDING_WINDOW_DAYS = 60L
private const val TRENDING_COUNT = 10

/** TMDb's own trending endpoint ignores the certification filter, so trending is built from discover. */
internal class TrendingRepositoryImpl(
    private val remote: TrendingRemoteDataSource,
    private val local: TrendingLocalDataSource,
) : TrendingRepository {
    override fun observeTrending(): Flow<List<TrendingMovie>> =
        local.observeTrending().map { rows -> rows.map { it.toDomain() } }

    override suspend fun refreshTrending(): Result<Unit> {
        val since = LocalDate.now().minusDays(TRENDING_WINDOW_DAYS).toString()
        val page = remote.getTrendingMovies(since).getOrElse { return Result.failure(it) }
        val genres =
            remote
                .getGenres()
                .getOrNull()
                ?.genres
                .orEmpty()
                .associate { it.id to it.name }
        val rows =
            page.results.take(TRENDING_COUNT).mapIndexed { index, dto ->
                dto.toTrendingEntity(rank = index + 1, genreName = dto.genreIds.firstNotNullOfOrNull { genres[it] })
            }
        local.replaceAll(rows)
        return Result.success(Unit)
    }
}
