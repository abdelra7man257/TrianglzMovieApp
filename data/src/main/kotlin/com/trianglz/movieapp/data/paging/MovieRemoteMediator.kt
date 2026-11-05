package com.trianglz.movieapp.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.trianglz.movieapp.data.local.AppDatabase
import com.trianglz.movieapp.data.local.entity.MovieEntity
import com.trianglz.movieapp.data.local.entity.RemoteKeysEntity
import com.trianglz.movieapp.data.mapper.toEntity
import com.trianglz.movieapp.data.remote.contracts.TmdbApi
import com.trianglz.movieapp.data.remote.dto.MovieDto
import com.trianglz.movieapp.data.remote.dto.PagedResponseDto

@OptIn(ExperimentalPagingApi::class)
internal class MovieRemoteMediator(
    private val api: TmdbApi,
    private val database: AppDatabase,
) : RemoteMediator<Int, MovieEntity>() {
    override suspend fun initialize(): InitializeAction = InitializeAction.LAUNCH_INITIAL_REFRESH

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, MovieEntity>,
    ): MediatorResult =
        when (loadType) {
            LoadType.REFRESH -> fetch(FIRST_PAGE, clearExisting = true)
            LoadType.PREPEND -> MediatorResult.Success(endOfPaginationReached = true)
            LoadType.APPEND -> append(state)
        }

    private suspend fun append(state: PagingState<Int, MovieEntity>): MediatorResult {
        val keys =
            state.lastItemOrNull()?.let { database.remoteKeysDao().getByMovieId(it.id) }
                ?: return MediatorResult.Success(endOfPaginationReached = false)
        val nextPage = keys.nextPage ?: return MediatorResult.Success(endOfPaginationReached = true)
        return fetch(nextPage, clearExisting = false)
    }

    private suspend fun fetch(
        page: Int,
        clearExisting: Boolean,
    ): MediatorResult =
        api.discoverMovies(page).fold(
            onSuccess = { response ->
                store(page, response, clearExisting)
                MediatorResult.Success(endOfPaginationReached = page >= response.totalPages)
            },
            onFailure = { MediatorResult.Error(it) },
        )

    private suspend fun store(
        page: Int,
        response: PagedResponseDto<MovieDto>,
        clearExisting: Boolean,
    ) {
        val nextPage = if (page < response.totalPages) page + 1 else null
        val firstPosition = (page - FIRST_PAGE) * PAGE_SIZE
        val movies = response.results.mapIndexed { index, dto -> dto.toEntity(firstPosition + index) }
        val keys = movies.map { RemoteKeysEntity(movieId = it.id, nextPage = nextPage) }

        database.withTransaction {
            if (clearExisting) {
                database.remoteKeysDao().clearAll()
                database.movieDao().clearAll()
            }
            database.movieDao().insertAll(movies)
            database.remoteKeysDao().upsertAll(keys)
        }
    }
}

internal const val FIRST_PAGE = 1
internal const val PAGE_SIZE = 20
