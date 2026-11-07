package com.trianglz.movieapp.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.trianglz.movieapp.data.local.datasource.contracts.MovieDetailLocalDataSource
import com.trianglz.movieapp.data.local.datasource.contracts.MovieLocalDataSource
import com.trianglz.movieapp.data.mapper.toDomain
import com.trianglz.movieapp.data.mapper.toEntity
import com.trianglz.movieapp.data.mapper.toPartialDetail
import com.trianglz.movieapp.data.paging.MovieRemoteMediator
import com.trianglz.movieapp.data.paging.PAGE_SIZE
import com.trianglz.movieapp.data.paging.SearchPagingSource
import com.trianglz.movieapp.data.remote.datasource.contracts.MovieRemoteDataSource
import com.trianglz.movieapp.domain.model.Movie
import com.trianglz.movieapp.domain.model.MovieDetail
import com.trianglz.movieapp.domain.repository.MovieRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.concurrent.atomic.AtomicLong

@OptIn(ExperimentalPagingApi::class)
internal class MovieRepositoryImpl(
    private val remote: MovieRemoteDataSource,
    private val local: MovieLocalDataSource,
    private val detailLocal: MovieDetailLocalDataSource,
) : MovieRepository {
    private val pagingConfig = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false)
    private val latestSearch = AtomicLong()
    private val offlineSearchResults = MutableStateFlow(false)
    private val totalSearchResults = MutableStateFlow<Int?>(null)

    override val isOfflineSearchResults: StateFlow<Boolean> = offlineSearchResults
    override val searchTotalResults: StateFlow<Int?> = totalSearchResults

    override fun getMovies(): Flow<PagingData<Movie>> =
        Pager(
            config = pagingConfig,
            remoteMediator = MovieRemoteMediator(remote, local),
            pagingSourceFactory = { local.pagingSource() },
        ).flow.map { data -> data.map { it.toDomain() } }

    override fun searchMovies(query: String): Flow<PagingData<Movie>> {
        val searchId = latestSearch.incrementAndGet()
        offlineSearchResults.value = false
        totalSearchResults.value = null
        return Pager(config = pagingConfig) {
            SearchPagingSource(remote, local, query) { offline, total ->
                if (latestSearch.get() == searchId) {
                    offlineSearchResults.value = offline
                    totalSearchResults.value = total
                }
            }
        }.flow
    }

    override fun observeMovieDetail(id: Int): Flow<MovieDetail?> =
        combine(
            detailLocal.observeDetail(id),
            local.observeMovie(id),
        ) { detail, listRow -> detail?.toDomain() ?: listRow?.toPartialDetail() }

    override suspend fun refreshMovieDetail(id: Int): Result<Unit> =
        remote.getMovieDetail(id).map { detailLocal.upsertDetail(it.toEntity()) }

    override suspend fun updateCachedMovie(movie: Movie): Result<Boolean> =
        runCatching {
            val inList = local.update(movie)
            val inDetail = detailLocal.update(movie)
            inList || inDetail
        }.onFailure { if (it is CancellationException) throw it }
}
