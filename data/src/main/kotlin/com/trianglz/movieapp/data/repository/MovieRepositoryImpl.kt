package com.trianglz.movieapp.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.trianglz.movieapp.data.local.AppDatabase
import com.trianglz.movieapp.data.local.dao.MovieDao
import com.trianglz.movieapp.data.local.dao.MovieDetailDao
import com.trianglz.movieapp.data.mapper.toDomain
import com.trianglz.movieapp.data.mapper.toEntity
import com.trianglz.movieapp.data.mapper.toPartialDetail
import com.trianglz.movieapp.data.paging.MovieRemoteMediator
import com.trianglz.movieapp.data.paging.PAGE_SIZE
import com.trianglz.movieapp.data.paging.SearchPagingSource
import com.trianglz.movieapp.data.remote.contracts.TmdbApi
import com.trianglz.movieapp.domain.movie.Movie
import com.trianglz.movieapp.domain.movie.MovieDetail
import com.trianglz.movieapp.domain.movie.MovieRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.concurrent.atomic.AtomicLong

@OptIn(ExperimentalPagingApi::class)
internal class MovieRepositoryImpl(
    private val api: TmdbApi,
    private val database: AppDatabase,
    private val movieDao: MovieDao,
    private val movieDetailDao: MovieDetailDao,
) : MovieRepository {
    private val pagingConfig = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false)
    private val latestSearch = AtomicLong()
    private val offlineSearchResults = MutableStateFlow(false)

    override val isOfflineSearchResults: StateFlow<Boolean> = offlineSearchResults

    override fun getMovies(): Flow<PagingData<Movie>> =
        Pager(
            config = pagingConfig,
            remoteMediator = MovieRemoteMediator(api, database),
            pagingSourceFactory = { movieDao.pagingSource() },
        ).flow.map { data -> data.map { it.toDomain() } }

    override fun searchMovies(query: String): Flow<PagingData<Movie>> {
        val searchId = latestSearch.incrementAndGet()
        offlineSearchResults.value = false
        return Pager(config = pagingConfig) {
            SearchPagingSource(api, movieDao, query) { offline ->
                if (latestSearch.get() == searchId) offlineSearchResults.value = offline
            }
        }.flow
    }

    override fun observeMovieDetail(id: Int): Flow<MovieDetail?> =
        combine(
            movieDetailDao.observe(id),
            movieDao.observeById(id),
        ) { detail, listRow -> detail?.toDomain() ?: listRow?.toPartialDetail() }

    override suspend fun refreshMovieDetail(id: Int): Result<Unit> =
        api.getMovieDetail(id).map { movieDetailDao.upsert(it.toEntity()) }
}
